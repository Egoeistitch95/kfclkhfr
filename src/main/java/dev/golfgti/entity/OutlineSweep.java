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

/** Pure box-sweep maths for outline collision. */
final class OutlineSweep {
	private OutlineSweep() {
	}

	/** How far of a move along one axis is left before any of these boxes, already shifted this far, meets any of those. */
	static double sweep(List<Box> mine, List<Box> theirs, boolean alongX, double move, double shiftX, double shiftZ) {
		final double slack = 1.0e-7;
		for (Box a : mine) {
			if (move == 0) {
				return 0;
			}
			double minX = a.minX + shiftX;
			double maxX = a.maxX + shiftX;
			double minZ = a.minZ + shiftZ;
			double maxZ = a.maxZ + shiftZ;
			for (Box b : theirs) {
				if (a.maxY <= b.minY + slack || a.minY >= b.maxY - slack) {
					continue;
				}
				if (alongX) {
					if (maxZ <= b.minZ + slack || minZ >= b.maxZ - slack) {
						continue;
					}
					if (move > 0 && b.minX >= maxX - slack) {
						move = Math.min(move, Math.max(0, b.minX - maxX));
					} else if (move < 0 && b.maxX <= minX + slack) {
						move = Math.max(move, Math.min(0, b.maxX - minX));
					}
				} else {
					if (maxX <= b.minX + slack || minX >= b.maxX - slack) {
						continue;
					}
					if (move > 0 && b.minZ >= maxZ - slack) {
						move = Math.min(move, Math.max(0, b.minZ - maxZ));
					} else if (move < 0 && b.maxZ <= minZ + slack) {
						move = Math.max(move, Math.min(0, b.maxZ - minZ));
					}
				}
			}
		}
		return move;
	}

	static boolean overlaps(List<Box> mine, List<Box> theirs, double dx, double dz) {
		final double inset = 0.1;
		for (Box a : mine) {
			for (Box b : theirs) {
				if (a.minX + dx + inset < b.maxX && a.maxX + dx - inset > b.minX && a.minZ + dz + inset < b.maxZ && a.maxZ + dz - inset > b.minZ
						&& a.minY < b.maxY && a.maxY > b.minY) {
					return true;
				}
			}
		}
		return false;
	}
}
