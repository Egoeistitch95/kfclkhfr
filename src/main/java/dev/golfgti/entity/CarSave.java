package dev.golfgti.entity;

import dev.golfgti.GolfGti;
import dev.golfgti.block.HeadlightGlowBlock;
import dev.golfgti.net.CarActionPayload;
import dev.golfgti.tuning.Tuning;
import dev.golfgti.net.CarImpactPayload;
import dev.golfgti.net.CrashFxPayload;
import java.util.UUID;
import java.util.HashMap;
import dev.golfgti.net.CarStatePayload;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.TransparentBlock;
import net.minecraft.entity.Dismounting;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.DyeItem;
import net.minecraft.item.MaceItem;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import static dev.golfgti.entity.GolfEntity.*;

/** Save data: the car's NBT. */
final class CarSave {
	private final GolfEntity car;

	CarSave(GolfEntity car) {
		this.car = car;
	}

	void write(NbtCompound nbt) {
		nbt.putBoolean("EngineRunning", car.getEngineState() == ENGINE_RUNNING);
		nbt.putInt("Lights", car.getLights());
		nbt.putInt("Switches", car.getFlags() & ~F_HORN);
		nbt.putInt("Gear", car.gear);
		nbt.putInt("Color", car.getColor());
		nbt.putFloat("Fuel", car.getFuel());
		nbt.putFloat("Odometer", car.getOdometer());
		nbt.putLong("Damage", car.getDataTracker().get(DAMAGE));
		nbt.putInt("BrokenParts", car.getParts());
		nbt.putFloat("EngineHealth", car.getEngineHealth());
		nbt.putInt("FireAge", car.fireAge);
		nbt.putInt("Fuse", car.fuse);
		nbt.putFloat("Char", car.getChar());
		nbt.putFloat("Roll", car.roll);
		nbt.putInt("Loose", car.getLoose());
		nbt.putInt("Belts", car.getDataTracker().get(BELTS));
		nbt.putLong("Mods", car.getDataTracker().get(MODS));
		nbt.putFloat("Temp", car.tempExact);
		nbt.putFloat("TyreWear", car.tyreWearExact);
		nbt.putFloat("PadWear", car.padWearExact);
		if (car.owner != null) {
			nbt.putUuid("Owner", car.owner);
			if (car.ownerName != null) {
				nbt.putString("OwnerName", car.ownerName);
			}
		}
		if (car.keyId != null) {
			nbt.putUuid("KeyId", car.keyId);
		}
		nbt.putFloat("Dirt", car.dirtExact);
		nbt.putInt("Scrapes", car.getDataTracker().get(SCRAPES));
		nbt.putString("RadioTrack", car.getRadioTrack());
		nbt.putInt("RadioVolume", car.getRadioVolume());
		nbt.putInt("RadioPosition", car.getRadioPosition());
		nbt.put("Trunk", car.trunk.toNbtList(car.getRegistryManager()));
		car.machinery.write(nbt);
	}

	void read(NbtCompound nbt) {
		car.getDataTracker().set(ENGINE, nbt.getBoolean("EngineRunning") ? ENGINE_RUNNING : ENGINE_OFF);
		car.getDataTracker().set(LIGHTS, MathHelper.clamp(nbt.getInt("Lights"), 0, 2));
		if (nbt.contains("Switches", NbtElement.INT_TYPE)) {
			car.getDataTracker().set(car.FLAGS, nbt.getInt("Switches"));
		}
		car.gear = MathHelper.clamp(nbt.getInt("Gear"), -1, car.spec.topGear);
		car.getDataTracker().set(GEAR, car.gear);
		if (nbt.contains("Color", NbtElement.INT_TYPE)) {
			car.getDataTracker().set(COLOR, nbt.getInt("Color"));
		}
		if (nbt.contains("Fuel", NbtElement.FLOAT_TYPE)) {
			car.getDataTracker().set(FUEL, MathHelper.clamp(nbt.getFloat("Fuel"), 0f, car.spec.tank));
		}
		car.getDataTracker().set(ODOMETER, nbt.getFloat("Odometer"));
		car.getDataTracker().set(DAMAGE, nbt.getLong("Damage") & 0xFFFFFFFFFFFFFFL);
		car.getDataTracker().set(PARTS, nbt.getInt("BrokenParts"));
		if (nbt.contains("EngineHealth", NbtElement.FLOAT_TYPE)) {
			car.getDataTracker().set(ENGINE_HEALTH, MathHelper.clamp(nbt.getFloat("EngineHealth"), 0f, 1f));
		}
		car.fireAge = nbt.getInt("FireAge");
		car.fuse = nbt.contains("Fuse", NbtElement.INT_TYPE) ? nbt.getInt("Fuse") : -1;
		car.getDataTracker().set(CHAR, MathHelper.clamp(nbt.getFloat("Char"), 0f, 1f));
		// A car saved in mid-roll is put down on whichever side was nearer
		car.roll = Math.abs(MathHelper.wrapDegrees(nbt.getFloat("Roll"))) > 90f ? 180f : 0f;
		car.getDataTracker().set(ROLL, car.roll);
		car.getDataTracker().set(LOOSE, nbt.getInt("Loose"));
		car.getDataTracker().set(BELTS, nbt.getInt("Belts") & 15);
		car.getDataTracker().set(MODS, Tuning.fits(car.spec) ? nbt.getLong("Mods") : 0L);
		car.tempExact = MathHelper.clamp(nbt.getFloat("Temp"), 0f, 1.3f);
		car.tyreWearExact = MathHelper.clamp(nbt.getFloat("TyreWear"), 0f, 1f);
		car.padWearExact = MathHelper.clamp(nbt.getFloat("PadWear"), 0f, 1f);
		car.getDataTracker().set(PAD_WEAR, car.padWearExact);
		car.owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
		car.ownerName = car.owner != null && nbt.contains("OwnerName") ? nbt.getString("OwnerName") : null;
		car.keyId = nbt.containsUuid("KeyId") ? nbt.getUuid("KeyId") : null;
		car.dirtExact = MathHelper.clamp(nbt.getFloat("Dirt"), 0f, 1f);
		car.getDataTracker().set(TEMP, Math.min(1f, car.tempExact));
		car.getDataTracker().set(TYRE_WEAR, car.tyreWearExact);
		car.getDataTracker().set(DIRT, car.dirtExact);
		car.getDataTracker().set(SCRAPES, nbt.getInt("Scrapes") & 0xFFFFFF);
		if (nbt.contains("RadioVolume", NbtElement.INT_TYPE)) {
			car.setRadio(nbt.getString("RadioTrack"), nbt.getInt("RadioVolume"), false, Math.max(0, nbt.getInt("RadioPosition")), null);
		}
		car.trunk.readNbtList(nbt.getList("Trunk", NbtElement.COMPOUND_TYPE), car.getRegistryManager());
		car.machinery.read(nbt);
	}
}
