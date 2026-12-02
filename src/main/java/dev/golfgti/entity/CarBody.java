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

/** Collision outline, mass and hit-part cells of the body, with torn-off pieces. */
final class CarBody {
	private final GolfEntity car;

	CarBody(GolfEntity car) {
		this.car = car;
	}

	void refreshBody() {
		int key = TornBody.sections(car.getDataTracker().get(PARTS));
		if (key != car.bodyKey || car.bodyOutline == null) {
			car.bodyKey = key;
			car.bodyOutline = TornBody.outline(car.spec, key);
			car.bodyMass = TornBody.mass(car.spec, key);
			car.bodyCells = HitParts.layout(car.bodyOutline);
		}
	}

	/** The outline of what is left of the vehicle: whole, or with the torn sections gone. */
	public List<double[]> outline() {
		refreshBody();
		return car.bodyOutline;
	}

	public double outlineNose() {
		List<double[]> outline = outline();
		return outline.get(outline.size() - 1)[1];
	}

	public double outlineTail() {
		return outline().get(0)[0];
	}

	/** The slice of the remaining outline at this distance along the vehicle; beyond its ends, the last one. */
	public double[] sliceAt(double along) {
		List<double[]> outline = outline();
		double tail = outlineTail();
		int index = (int) Math.floor((along - tail) / (outlineNose() - tail) * outline.size());
		return outline.get(Math.max(0, Math.min(outline.size() - 1, index)));
	}

	/** Mass in kilograms of what is left of the vehicle: torn sections took their share with them. */
	public double mass() {
		refreshBody();
		return car.bodyMass;
	}

	/** The cells that make up the vehicle's hit area, in its own frame. */
	public HitParts.Cell[] hitCells() {
		refreshBody();
		return car.bodyCells;
	}

	/** Server: keeps one hit cell entity per cell, made again whenever the shape of the vehicle changes. */
	void tickHitParts() {
		refreshBody();
		boolean intact = car.hitPartsKey == car.bodyKey && car.hitParts.size() == car.bodyCells.length;
		for (int i = 0; intact && i < car.hitParts.size(); i++) {
			intact = !car.hitParts.get(i).isRemoved();
		}
		if (intact) {
			return;
		}
		discardHitParts();
		car.hitPartsKey = car.bodyKey;
		for (int i = 0; i < car.bodyCells.length; i++) {
			HitPartEntity part = new HitPartEntity(GolfGti.HIT_PART, car.getWorld());
			part.attach(car, i);
			part.follow();
			car.getWorld().spawnEntity(part);
			car.hitParts.add(part);
		}
	}

	void discardHitParts() {
		for (HitPartEntity part : car.hitParts) {
			part.discard();
		}
		car.hitParts.clear();
	}

	/** A blow, shot or explosion on a hit cell lands on the vehicle; a blast that reaches several cells counts once. */
	public boolean damageThroughPart(DamageSource source, float amount) {
		if (source.isIn(DamageTypeTags.IS_EXPLOSION)) {
			if (car.lastBlast == source) {
				return true;
			}
			car.lastBlast = source;
		}
		return car.interaction.damage(source, amount);
	}
}
