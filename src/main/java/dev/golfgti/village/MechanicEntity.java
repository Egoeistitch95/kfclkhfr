package dev.golfgti.village;

import dev.golfgti.GolfGti;
import dev.golfgti.entity.MachineryRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;
import net.minecraft.world.World;

/** The mechanic of the village garage: he sells spares, workshop equipment and the garage's furniture. */
public class MechanicEntity extends MerchantEntity {
	/** He is not a villager with a day's stock: what he sells does not run out. */
	private static final int STOCK = 100000;

	public MechanicEntity(EntityType<? extends MechanicEntity> type, World world) {
		super(type, world);
		setPersistent();
	}

	@Override
	protected void initGoals() {
		ShopNpc.goals(this, this.goalSelector);
	}

	@Override
	protected void fillRecipes() {
		TradeOfferList offers = getOffers();
		offers.add(sell(4, GolfGti.FUEL_CANISTER, 2));
		offers.add(sell(8, GolfGti.SPARE_WHEEL, 1));
		offers.add(sell(6, GolfGti.BRAKE_PADS, 2));
		offers.add(sell(4, GolfGti.COOLANT, 2));
		offers.add(sell(14, GolfGti.TYRE_SET, 1));
		offers.add(sell(10, GolfGti.JACK, 1));
		offers.add(sell(12, MachineryRegistry.TOW_ROPE, 1));
		offers.add(sell(2, Village.TYRE_STACK_ITEM, 3));
		offers.add(sell(2, Village.TRAFFIC_CONE_ITEM, 4));
		offers.add(sell(3, Village.OIL_DRUM_ITEM, 1));
		offers.add(sell(6, Village.TOOL_CHEST_ITEM, 1));
		offers.add(sell(4, Village.ROLLER_SHUTTER_ITEM, 6));
		offers.add(sell(24, GolfGti.FUEL_PUMP_ITEM, 1));
		offers.add(sell(32, GolfGti.CUSTOMS_WORKBENCH_ITEM, 1));
		offers.add(sell(16, GolfGti.CUSTOMS_SIGN_ITEM, 1));
	}

	private static TradeOffer sell(int emeralds, Item item, int count) {
		return new TradeOffer(new TradedItem(Items.EMERALD, emeralds), new ItemStack(item, count), STOCK, 0, 0f);
	}

	@Override
	protected void afterUsing(TradeOffer offer) {
	}

	@Override
	public boolean isLeveledMerchant() {
		return false;
	}

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!isAlive() || hasCustomer() || player.isSpectator()) {
			return super.interactMob(player, hand);
		}
		if (!getWorld().isClient && !getOffers().isEmpty()) {
			setCustomer(player);
			sendOffers(player, getDisplayName(), 1);
		}
		return ActionResult.success(getWorld().isClient);
	}

	@Override
	public PassiveEntity createChild(ServerWorld world, PassiveEntity mate) {
		return null;
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		ShopNpc.keepHome(this);
	}

	@Override
	public boolean isInvulnerableTo(DamageSource source) {
		return ShopNpc.immune(source) || super.isInvulnerableTo(source);
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	public boolean canBeLeashed() {
		return false;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		ShopNpc.write(this, nbt);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		ShopNpc.read(this, nbt);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return hasCustomer() ? SoundEvents.ENTITY_VILLAGER_TRADE : SoundEvents.ENTITY_VILLAGER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_VILLAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_VILLAGER_DEATH;
	}

	@Override
	protected SoundEvent getTradingSound(boolean sold) {
		return sold ? SoundEvents.ENTITY_VILLAGER_YES : SoundEvents.ENTITY_VILLAGER_NO;
	}

	@Override
	public SoundEvent getYesSound() {
		return SoundEvents.ENTITY_VILLAGER_YES;
	}
}
