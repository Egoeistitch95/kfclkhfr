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

/** Gearbox: torque curve, gear ratios, gate and shift logic, engine power. */
final class Gearbox {
	private final GolfEntity car;

	Gearbox(GolfEntity car) {
		this.car = car;
	}

	double torqueAt(double rpm) {
		double[][] own = car.spec.curve;
		if (own != null) {
			for (int i = 1; i < own.length; i++) {
				if (rpm <= own[i][0]) {
					return own[i - 1][1] + (own[i][1] - own[i - 1][1]) * (rpm - own[i - 1][0]) / (own[i][0] - own[i - 1][0]);
				}
			}
			return 0;
		}
		rpm /= car.spec.rev;
		for (int i = 1; i < TORQUE_CURVE.length; i++) {
			if (rpm <= TORQUE_CURVE[i][0]) {
				float[] a = TORQUE_CURVE[i - 1];
				float[] b = TORQUE_CURVE[i];
				return (a[1] + (b[1] - a[1]) * (rpm - a[0]) / (b[0] - a[0])) * car.spec.torque;
			}
		}
		return 0;
	}

	/** Pumping and friction losses with the throttle closed, in N·m. */
	double engineBrakeTorque(double rpm) {
		return (18 + 0.011 * rpm / car.spec.rev) * car.spec.torque;
	}

	double maxSteerAngle(double absSpeed, double grip) {
		// Full lock when slow; at speed the wheel only turns a little past the tyres' grip limit
		return Math.min(car.spec.maxSteer, Math.atan(1.3 * Math.max(grip, 0.3) * G * car.spec.wheelbase / Math.max(absSpeed * absSpeed, 1.0)));
	}

	double totalRatio(int g) {
		return g == 0 ? 0 : (g < 0 ? -car.spec.reverse : car.spec.ratios[g]) * car.spec.finalDrive * Tuning.finalDrive(car.getMods());
	}

	/** Whether the lever will go into the given gear right now. */
	public int gearGate(int target) {
		if (target == 0 || target == car.gear) {
			return GATE_OPEN;
		}
		if (target > car.spec.topGear) {
			// A slot this gearbox does not have
			return GATE_BAULKED;
		}
		if (car.isManualClutch() && car.clutch > 0.35f) {
			return GATE_NEEDS_CLUTCH;
		}
		if (target < 0 && car.speed > 1.5f || target > 0 && car.speed < -1.5f) {
			return GATE_BAULKED;
		}
		if (target > 0 && Math.abs(car.speed) / car.spec.tire * RPM_PER_RAD * totalRatio(target) > car.spec.rpm(7200)) {
			return GATE_BAULKED;
		}
		return GATE_OPEN;
	}

	/** Puts the gear lever into a gear, if the box will take it. Called on the simulating side. */
	public boolean selectGear(int gear) {
		if (gear > car.spec.topGear) {
			return false;
		}
		int target = MathHelper.clamp(gear, -1, car.spec.topGear);
		if (target == car.gear || gearGate(target) != GATE_OPEN) {
			return false;
		}
		car.gear = target;
		car.shiftTimer = target != 0 && Math.abs(car.speed) > 1 ? 0.22 * Tuning.shiftTime(car.getMods()) : 0.05;
		car.autoShiftCooldown = 0.6;
		return true;
	}

	void autoShift(boolean running) {
		float absSpeed = Math.abs(car.speed);
		if (car.gear <= 0) {
			boolean wantsForward = car.gear == 0 ? car.inThrottle > 0 : car.inThrottle > 0 && absSpeed < 0.5f;
			if (wantsForward) {
				car.gear = 1;
				car.reverseHold = 0;
			} else if (car.gear == 0 && car.inBrake > 0 && absSpeed < 0.5f && ++car.reverseHold > 8) {
				car.gear = -1;
			}
			return;
		}
		if (car.inBrake > 0 && car.inThrottle == 0 && absSpeed < 0.3f) {
			if (++car.reverseHold > 8) {
				car.gear = -1;
			}
			return;
		}
		car.reverseHold = 0;
		if (!running || car.autoShiftCooldown > 0) {
			return;
		}
		if (car.gear < car.spec.topGear && car.rpm > car.spec.rpm(2600 + 3900 * car.throttle)) {
			selectGear(car.gear + 1);
		} else if (car.gear > 1) {
			double lowerRpm = car.rpm * car.spec.ratios[car.gear - 1] / car.spec.ratios[car.gear];
			if (car.rpm < car.spec.rpm(1500) || car.throttle > 0.9f && car.rpm < car.spec.rpm(3200) && lowerRpm < car.spec.rpm(5600)) {
				selectGear(car.gear - 1);
			}
		}
	}

	/** Stalling and bump starting come from the driving physics, so the simulating side asks for them. */
	public void handleEngineRequest(int action) {
		if (action == CarActionPayload.STALL && car.isEngineRunning()) {
			car.getDataTracker().set(ENGINE, ENGINE_OFF);
			car.playSound(GolfGti.STALL, 0.9f, 1.0f);
		} else if (action == CarActionPayload.BUMP_START && car.getEngineState() == ENGINE_OFF && car.getFuel() > 0f && car.getEngineHealth() > 0.05f
				&& Math.abs(car.speed) > 1.5f && car.getFluidHeight(FluidTags.WATER) < 0.9 && !car.isBroken(P_FIRE)) {
			car.getDataTracker().set(ENGINE, ENGINE_RUNNING);
		}
	}

	/** Share of its torque a damaged engine still delivers this tick; a badly hurt one misfires. */
	double enginePower() {
		float health = car.getEngineHealth();
		if (health <= 0.05f) {
			return 0;
		}
		double power = 0.3 + 0.7 * health;
		if (health < 0.55f && car.getRandom().nextFloat() < (0.55f - health) * 0.6f) {
			power *= 0.1;
		}
		return power;
	}
}
