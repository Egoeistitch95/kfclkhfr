package dev.golfgti.village;

import com.mojang.datafixers.util.Pair;
import dev.golfgti.GolfGti;
import dev.golfgti.entity.MachineryRegistry;
import dev.golfgti.block.DealerDeskBlock;
import dev.golfgti.block.TyreStackBlock;
import dev.golfgti.block.VillageDecorBlock;
import dev.golfgti.mixin.StructurePoolAccessor;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.object.builder.v1.villager.VillagerProfessionBuilder;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerProfession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The car dealership and the Golf Customs workshop in the villages: the two jobs (a dealer, who sells the
 * fleet, and a mechanic, who sells workshop supplies), their workstations, and the injection of the two
 * buildings into the vanilla house pools of all five village types.
 */
public final class Village {
	static final Logger LOGGER = LoggerFactory.getLogger("golfgti/village");
	/** The village types the buildings are made for: their directory under data/golfgti/structure/village. */
	public static final String[] TYPES = {"plains", "desert", "savanna", "snowy", "taiga"};
	public static final String[] BUILDINGS = {"dealership", "customs"};
	/** Weight in a house pool whose vanilla entries add up to about 70 to 90. */
	public static final int WEIGHT = 4;
	/** The pool elements of the two buildings, by identity, with the building each one is. Replaced whole at server start. */
	private static volatile Map<StructurePoolElement, String> buildingElements = Map.of();

	public static final Block DEALER_DESK = Registry.register(Registries.BLOCK, GolfGti.id("dealer_desk"),
			new DealerDeskBlock(AbstractBlock.Settings.create().strength(2.5f).sounds(BlockSoundGroup.WOOD)));
	public static final Item DEALER_DESK_ITEM = Registry.register(Registries.ITEM, GolfGti.id("dealer_desk"), new BlockItem(DEALER_DESK, new Item.Settings()));

	// The furniture of the two buildings. Boxes are for a block facing north, as its model is drawn.
	public static final Block DEALERSHIP_SIGN = Registry.register(Registries.BLOCK, GolfGti.id("dealership_sign"),
			new VillageDecorBlock(metal().luminance(state -> 12), true, new double[][] {{0, 3, 13, 16, 13, 16}}));
	public static final Item DEALERSHIP_SIGN_ITEM = Registry.register(Registries.ITEM, GolfGti.id("dealership_sign"), new BlockItem(DEALERSHIP_SIGN, new Item.Settings()));
	public static final Block PRICE_BOARD = Registry.register(Registries.BLOCK, GolfGti.id("price_board"),
			new VillageDecorBlock(metal(), true, new double[][] {{2, 0, 6, 14, 15, 10}}));
	public static final Item PRICE_BOARD_ITEM = Registry.register(Registries.ITEM, GolfGti.id("price_board"), new BlockItem(PRICE_BOARD, new Item.Settings()));
	public static final Block KEY_CABINET = Registry.register(Registries.BLOCK, GolfGti.id("key_cabinet"),
			new VillageDecorBlock(metal(), false, new double[][] {{3, 3, 12, 13, 13, 16}}));
	public static final Item KEY_CABINET_ITEM = Registry.register(Registries.ITEM, GolfGti.id("key_cabinet"), new BlockItem(KEY_CABINET, new Item.Settings()));
	public static final Block SHOWROOM_TILE = Registry.register(Registries.BLOCK, GolfGti.id("showroom_tile"),
			new Block(AbstractBlock.Settings.create().strength(1.8f, 6.0f).sounds(BlockSoundGroup.STONE)));
	public static final Item SHOWROOM_TILE_ITEM = Registry.register(Registries.ITEM, GolfGti.id("showroom_tile"), new BlockItem(SHOWROOM_TILE, new Item.Settings()));
	public static final Block TYRE_STACK = Registry.register(Registries.BLOCK, GolfGti.id("tyre_stack"),
			new TyreStackBlock(AbstractBlock.Settings.create().strength(0.8f).sounds(BlockSoundGroup.WOOL).nonOpaque()));
	public static final Item TYRE_STACK_ITEM = Registry.register(Registries.ITEM, GolfGti.id("tyre_stack"), new BlockItem(TYRE_STACK, new Item.Settings()));
	public static final Block TOOL_CHEST = Registry.register(Registries.BLOCK, GolfGti.id("tool_chest"),
			new VillageDecorBlock(metal(), false, new double[][] {{1, 0, 3, 15, 15, 14}}));
	public static final Item TOOL_CHEST_ITEM = Registry.register(Registries.ITEM, GolfGti.id("tool_chest"), new BlockItem(TOOL_CHEST, new Item.Settings()));
	public static final Block OIL_DRUM = Registry.register(Registries.BLOCK, GolfGti.id("oil_drum"),
			new VillageDecorBlock(metal(), false, new double[][] {{2, 0, 2, 14, 16, 14}}));
	public static final Item OIL_DRUM_ITEM = Registry.register(Registries.ITEM, GolfGti.id("oil_drum"), new BlockItem(OIL_DRUM, new Item.Settings()));
	public static final Block TRAFFIC_CONE = Registry.register(Registries.BLOCK, GolfGti.id("traffic_cone"),
			new VillageDecorBlock(AbstractBlock.Settings.create().strength(0.4f).sounds(BlockSoundGroup.WOOL).nonOpaque(), false,
					new double[][] {{3, 0, 3, 13, 1, 13}, {5, 1, 5, 11, 8, 11}, {7, 8, 7, 9, 14, 9}}));
	public static final Item TRAFFIC_CONE_ITEM = Registry.register(Registries.ITEM, GolfGti.id("traffic_cone"), new BlockItem(TRAFFIC_CONE, new Item.Settings()));
	public static final Block ROLLER_SHUTTER = Registry.register(Registries.BLOCK, GolfGti.id("roller_shutter"),
			new VillageDecorBlock(metal(), false, new double[][] {{0, 0, 7, 16, 16, 9}}));
	public static final Item ROLLER_SHUTTER_ITEM = Registry.register(Registries.ITEM, GolfGti.id("roller_shutter"), new BlockItem(ROLLER_SHUTTER, new Item.Settings()));

	// The shopkeepers the buildings come with
	public static final EntityType<CarDealerEntity> CAR_DEALER = Registry.register(Registries.ENTITY_TYPE, GolfGti.id("car_dealer"),
			EntityType.Builder.<CarDealerEntity>create(CarDealerEntity::new, SpawnGroup.MISC).dimensions(0.6f, 1.9f).eyeHeight(1.62f).maxTrackingRange(10).build("car_dealer"));
	public static final EntityType<MechanicEntity> GARAGE_MECHANIC = Registry.register(Registries.ENTITY_TYPE, GolfGti.id("garage_mechanic"),
			EntityType.Builder.<MechanicEntity>create(MechanicEntity::new, SpawnGroup.MISC).dimensions(0.6f, 1.9f).eyeHeight(1.62f).maxTrackingRange(10).build("garage_mechanic"));
	public static final Item CAR_DEALER_SPAWN_EGG = Registry.register(Registries.ITEM, GolfGti.id("car_dealer_spawn_egg"),
			new SpawnEggItem(CAR_DEALER, 0x1E2A4E, 0xB41E28, new Item.Settings()));
	public static final Item GARAGE_MECHANIC_SPAWN_EGG = Registry.register(Registries.ITEM, GolfGti.id("garage_mechanic_spawn_egg"),
			new SpawnEggItem(GARAGE_MECHANIC, 0x2454A0, 0xF08C1E, new Item.Settings()));

	/** Everything of the village work that goes into the creative tab, in the order shown. */
	public static final List<Item> ITEMS = List.of(DEALER_DESK_ITEM, DEALERSHIP_SIGN_ITEM, PRICE_BOARD_ITEM, KEY_CABINET_ITEM, SHOWROOM_TILE_ITEM,
			TYRE_STACK_ITEM, TOOL_CHEST_ITEM, OIL_DRUM_ITEM, TRAFFIC_CONE_ITEM, ROLLER_SHUTTER_ITEM, CAR_DEALER_SPAWN_EGG, GARAGE_MECHANIC_SPAWN_EGG);

	private static AbstractBlock.Settings metal() {
		return AbstractBlock.Settings.create().strength(2.0f, 6.0f).sounds(BlockSoundGroup.METAL).nonOpaque();
	}

	private static final Identifier DEALER_ID = GolfGti.id("dealer");
	private static final Identifier MECHANIC_ID = GolfGti.id("mechanic");
	static {
		PointOfInterestHelper.register(DEALER_ID, 1, 1, DEALER_DESK);
		PointOfInterestHelper.register(MECHANIC_ID, 1, 1, GolfGti.CUSTOMS_WORKBENCH);
	}
	public static final VillagerProfession DEALER = Registry.register(Registries.VILLAGER_PROFESSION, DEALER_ID,
			VillagerProfessionBuilder.create().id(DEALER_ID).workstation(RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, DEALER_ID))
					.workSound(SoundEvents.ENTITY_VILLAGER_WORK_CARTOGRAPHER).build());
	public static final VillagerProfession MECHANIC = Registry.register(Registries.VILLAGER_PROFESSION, MECHANIC_ID,
			VillagerProfessionBuilder.create().id(MECHANIC_ID).workstation(RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, MECHANIC_ID))
					.workSound(SoundEvents.ENTITY_VILLAGER_WORK_TOOLSMITH).build());

	private Village() {
	}

	public static void init() {
		Dealership.init();
		FabricDefaultAttributeRegistry.register(CAR_DEALER, ShopNpc.attributes());
		FabricDefaultAttributeRegistry.register(GARAGE_MECHANIC, ShopNpc.attributes());
		ServerLifecycleEvents.SERVER_STARTING.register(Village::injectIntoPools);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> VillageCommand.register(dispatcher));
		UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (!(entity instanceof VillagerEntity villager) || !isDealer(villager) || player.isSpectator() || villager.isBaby()) {
				return ActionResult.PASS;
			}
			if (hand == Hand.MAIN_HAND && !world.isClient && player instanceof ServerPlayerEntity server) {
				Dealership.open(server, villager);
			}
			return ActionResult.SUCCESS;
		});
		registerMechanicTrades();
	}

	/** Whoever sells cars: the car shop's own salesman, or a grown villager who has taken the job at a dealer's desk. */
	public static boolean sellsCars(Entity entity) {
		return entity.isAlive() && (entity instanceof CarDealerEntity || entity instanceof VillagerEntity villager && isDealer(villager) && !villager.isBaby());
	}

	public static boolean isDealer(VillagerEntity villager) {
		return villager.getVillagerData().getProfession() == DEALER;
	}

	/** Adds both buildings to the vanilla house pool of each village type. A pool that is missing (another mod removed it) is skipped. */
	private static void injectIntoPools(MinecraftServer server) {
		Registry<StructurePool> pools = server.getRegistryManager().get(RegistryKeys.TEMPLATE_POOL);
		Map<StructurePoolElement, String> elements = new IdentityHashMap<>();
		for (String type : TYPES) {
			StructurePool pool = pools.get(Identifier.ofVanilla("village/" + type + "/houses"));
			if (pool == null) {
				LOGGER.warn("No house pool for village type {}: dealership and customs not added", type);
				continue;
			}
			StructurePoolAccessor access = (StructurePoolAccessor) pool;
			List<Pair<StructurePoolElement, Integer>> counts = new ArrayList<>(access.golfgti$getElementCounts());
			for (String building : BUILDINGS) {
				String location = GolfGti.id("village/" + type + "/" + building).toString();
				Optional<StructurePoolElement> present = counts.stream().map(Pair::getFirst).filter(e -> e.toString().contains(location)).findFirst();
				if (present.isPresent()) {
					elements.put(present.get(), building);
					continue;
				}
				StructurePoolElement element = StructurePoolElement.ofLegacySingle(location).apply(StructurePool.Projection.RIGID);
				counts.add(Pair.of(element, WEIGHT));
				elements.put(element, building);
				for (int i = 0; i < WEIGHT; i++) {
					access.golfgti$getElements().add(element);
				}
			}
			access.golfgti$setElementCounts(counts);
			LOGGER.info("Added the dealership and the Golf Customs workshop to village/{}/houses (weight {} each)", type, WEIGHT);
		}
		buildingElements = elements;
	}

	/**
	 * Reorders what a house plot will try, so that a village gets one of each building: a building the village
	 * lacks is tried before the vanilla houses (few plots are big enough for it, so it cannot wait its turn),
	 * and one it already has is left out.
	 *
	 * @param candidates the pool's elements in the order the generator drew them
	 * @param placed the pieces of the structure so far
	 */
	public static List<StructurePoolElement> buildingsFirst(List<StructurePoolElement> candidates, List<?> placed) {
		Map<StructurePoolElement, String> ours = buildingElements;
		if (ours.isEmpty() || candidates.stream().noneMatch(ours::containsKey)) {
			return candidates;
		}
		Set<String> built = new HashSet<>();
		for (Object piece : placed) {
			if (piece instanceof PoolStructurePiece pooled) {
				String building = ours.get(pooled.getPoolElement());
				if (building != null) {
					built.add(building);
				}
			}
		}
		List<StructurePoolElement> first = new ArrayList<>();
		List<StructurePoolElement> rest = new ArrayList<>(candidates.size());
		for (StructurePoolElement element : candidates) {
			String building = ours.get(element);
			if (building == null) {
				rest.add(element);
			} else if (!built.contains(building) && !first.contains(element)) {
				first.add(element);
			}
		}
		first.addAll(rest);
		return first;
	}

	/** The mechanic sells workshop supplies; he starts at level 1 and offers more as he is traded with. */
	private static void registerMechanicTrades() {
		for (Ware ware : mechanicStock()) {
			if (ware.level() > 0) {
				TradeOfferHelper.registerVillagerOffers(MECHANIC, ware.level(), factories -> factories.add((entity, random) ->
						new TradeOffer(new TradedItem(Items.EMERALD, ware.emeralds()), new ItemStack(ware.item(), ware.count()), ware.maxUses(), ware.xp(), 0.05f)));
			}
		}
	}

	/**
	 * One line of the garage's price list, shared by the mechanic villager and the garage's own mechanic.
	 *
	 * @param level the villager level that unlocks it; 0 for what only the garage's mechanic sells
	 */
	record Ware(int emeralds, Item item, int count, int level, int maxUses, int xp) {
	}

	static List<Ware> mechanicStock() {
		return List.of(
				new Ware(4, GolfGti.FUEL_CANISTER, 2, 1, 16, 2),
				new Ware(8, GolfGti.SPARE_WHEEL, 1, 1, 8, 3),
				new Ware(6, GolfGti.BRAKE_PADS, 2, 2, 12, 5),
				new Ware(4, GolfGti.COOLANT, 2, 2, 12, 5),
				new Ware(14, GolfGti.TYRE_SET, 1, 3, 8, 10),
				new Ware(10, GolfGti.JACK, 1, 3, 4, 10),
				new Ware(12, MachineryRegistry.TOW_ROPE, 1, 0, 0, 0),
				new Ware(2, TYRE_STACK_ITEM, 3, 0, 0, 0),
				new Ware(2, TRAFFIC_CONE_ITEM, 4, 0, 0, 0),
				new Ware(3, OIL_DRUM_ITEM, 1, 0, 0, 0),
				new Ware(6, TOOL_CHEST_ITEM, 1, 0, 0, 0),
				new Ware(4, ROLLER_SHUTTER_ITEM, 6, 0, 0, 0),
				new Ware(24, GolfGti.FUEL_PUMP_ITEM, 1, 4, 3, 15),
				new Ware(32, GolfGti.CUSTOMS_WORKBENCH_ITEM, 1, 4, 3, 15),
				new Ware(16, GolfGti.CUSTOMS_SIGN_ITEM, 1, 5, 3, 30));
	}
}
