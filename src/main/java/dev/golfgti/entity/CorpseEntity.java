package dev.golfgti.entity;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

/**
 * Whoever a vehicle kills does not vanish in a puff of smoke: the body is thrown down the road with the speed the
 * blow gave it, tumbles, slides to rest and lies there in its blood. A body that comes down on a bonnet or a roof
 * rides there until the car turns or brakes from under it; one that lies in the road is run over by whatever comes
 * next, flatter each time, and the blade of a bulldozer shoves it along. It lies for ten minutes, or until someone
 * clears it away with a blow.
 */
public class CorpseEntity extends Entity {
	/** The creature as it was saved when it died, by which each client draws it. Empty for a player. */
	private static final TrackedData<NbtCompound> BODY = DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.NBT_COMPOUND);
	private static final TrackedData<Optional<UUID>> PLAYER = DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
	private static final TrackedData<String> PLAYER_NAME = DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.STRING);
	/** How far it has been flattened (0 to 1), and how much blood it has left on the ground (0 to 1). */
	private static final TrackedData<Float> SQUASH = DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.FLOAT);
	private static final TrackedData<Float> BLOOD = DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.FLOAT);
	/** The height of the vehicle's surface it lies on, above the vehicle's own position; negative on the ground. */
	private static final TrackedData<Float> RIDES = DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.FLOAT);

	/** Which part of a body this is by itself (0 for the body), and which parts the body has lost. */
	private static final TrackedData<Integer> PIECE = DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> MISSING = DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.INTEGER);
	public static final int HEAD = 1;
	public static final int ARM_R = 2;
	public static final int ARM_L = 4;
	public static final int LEG_R = 8;
	public static final int LEG_L = 16;
	/** No part in particular: a piece of flesh. */
	public static final int CHUNK = 32;
	/** What is left on the road when the body is gone. */
	public static final int STAIN = 64;

	private static final int LIFETIME = 12000;
	private static final float BLOOD_RED = 0.42f;

	private double weight = 80;
	private int crushedAt = -100;
	private int lerpSteps;
	private double lerpX;
	private double lerpY;
	private double lerpZ;
	/** Client: the tumbling of a body in flight, and the creature it is drawn as. */
	public float tumble;
	public float prevTumble;
	public Object drawn;

	public CorpseEntity(EntityType<? extends CorpseEntity> type, World world) {
		super(type, world);
	}

	/** Leaves the body of someone a vehicle has just killed, moving as the blow sent them. */
	public static void leave(LivingEntity dead, Vec3d velocity, float blood, float violence) {
		if (!(dead.getWorld() instanceof ServerWorld world) || dead.getWidth() > 4f) {
			return;
		}
		CorpseEntity corpse = new CorpseEntity(MachineryRegistry.CORPSE, world);
		if (dead instanceof PlayerEntity player) {
			corpse.dataTracker.set(PLAYER, Optional.of(player.getUuid()));
			corpse.dataTracker.set(PLAYER_NAME, player.getGameProfile().getName());
		} else {
			NbtCompound saved = new NbtCompound();
			if (!dead.saveSelfNbt(saved)) {
				return;
			}
			// Only what it takes to draw it
			for (String key : new String[] {"UUID", "Brain", "Attributes", "Offers", "Passengers", "Inventory", "Items", "leash", "Leash", "Gossips",
					"active_effects", "Motion", "Pos", "Rotation", "SleepingX", "SleepingY", "SleepingZ"}) {
				saved.remove(key);
			}
			saved.putShort("DeathTime", (short) 0);
			saved.putShort("HurtTime", (short) 0);
			saved.putFloat("Health", 0f);
			corpse.dataTracker.set(BODY, saved);
			// The creature itself dies unseen, so that what it drops and the experience it gives are as ever
			dead.setInvisible(true);
		}
		// From some 70 km/h a body does not stay in one piece, and at 100 it loses most of what can come off
		int torn = 0;
		int chunks = 0;
		if (!dead.isBaby() && !(dead instanceof PlayerEntity player && player.isCreative())) {
			int[] limbs = dead instanceof MerchantEntity || dead instanceof WitchEntity ? new int[] {HEAD, ARM_R, LEG_R, LEG_L} : new int[] {HEAD, ARM_R, ARM_L, LEG_R, LEG_L};
			int count = violence >= 27f ? 2 + world.random.nextInt(3) : violence >= 20f ? 1 + world.random.nextInt(2) : 0;
			for (int i = 0; i < count; i++) {
				torn |= limbs[world.random.nextInt(limbs.length)];
			}
			chunks = MathHelper.clamp((int) ((violence - 14f) / 5f), 0, 4);
		}
		corpse.weight = Impact.bodyMass(dead.getWidth(), dead.getHeight(), 0);
		corpse.dataTracker.set(MISSING, torn);
		corpse.dataTracker.set(BLOOD, MathHelper.clamp(blood + (torn != 0 ? 0.3f : 0f), 0.2f, 1f));
		corpse.refreshPositionAndAngles(dead.getX(), dead.getY(), dead.getZ(), dead.getYaw(), 0f);
		corpse.setVelocity(velocity);
		world.spawnEntity(corpse);
		for (int part = HEAD; part <= LEG_L; part <<= 1) {
			if ((torn & part) != 0) {
				corpse.shed(world, dead, part, velocity);
			}
		}
		for (int i = 0; i < chunks; i++) {
			corpse.shed(world, dead, CHUNK, velocity);
		}
		if (torn != 0) {
			bleed(world, dead.getPos().add(0, dead.getHeight() * 0.6, 0), 10);
			world.playSound(null, dead.getX(), dead.getY(), dead.getZ(), SoundEvents.ENTITY_TURTLE_EGG_BREAK, dead.getSoundCategory(), 1f, 0.5f);
		}
	}

	/** What is torn off flies on by itself, a little apart from the rest. */
	private void shed(ServerWorld world, LivingEntity dead, int part, Vec3d velocity) {
		CorpseEntity piece = new CorpseEntity(MachineryRegistry.CORPSE, world);
		piece.dataTracker.set(BODY, body().copy());
		piece.dataTracker.set(PLAYER, player());
		piece.dataTracker.set(PLAYER_NAME, playerName());
		piece.dataTracker.set(PIECE, part);
		piece.dataTracker.set(BLOOD, part == CHUNK ? 0.15f : 0.3f);
		piece.weight = part == CHUNK ? 2 : 7;
		piece.refreshPositionAndAngles(dead.getX(), dead.getY() + dead.getHeight() * (part == HEAD ? 0.85 : 0.5), dead.getZ(), world.random.nextFloat() * 360f, 0f);
		double keep = 0.6 + world.random.nextDouble() * 0.6;
		piece.setVelocity(velocity.x * keep + (world.random.nextDouble() - 0.5) * 0.5, Math.max(0, velocity.y) + 0.15 + world.random.nextDouble() * 0.35,
				velocity.z * keep + (world.random.nextDouble() - 0.5) * 0.5);
		world.spawnEntity(piece);
	}

	/** Blood where someone was hit: the harder, the more of it. */
	public static void bleed(World at, Vec3d where, double amount) {
		if (!(at instanceof ServerWorld world) || amount <= 0) {
			return;
		}
		int drops = MathHelper.clamp((int) (amount * 6), 2, 60);
		world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.getDefaultState()), where.x, where.y, where.z, drops, 0.25, 0.25, 0.25, 0.12);
		world.spawnParticles(new DustParticleEffect(new Vector3f(BLOOD_RED, 0f, 0f), 1.4f), where.x, where.y, where.z, drops / 2 + 1, 0.3, 0.3, 0.3, 0.02);
	}

	public NbtCompound body() {
		return this.dataTracker.get(BODY);
	}

	public Optional<UUID> player() {
		return this.dataTracker.get(PLAYER);
	}

	public String playerName() {
		return this.dataTracker.get(PLAYER_NAME);
	}

	public int piece() {
		return this.dataTracker.get(PIECE);
	}

	public int missing() {
		return this.dataTracker.get(MISSING);
	}

	public float squash() {
		return this.dataTracker.get(SQUASH);
	}

	public float blood() {
		return this.dataTracker.get(BLOOD);
	}

	/** Whether it lies on the ground, where its blood runs out round it, and not on a vehicle or in the air. */
	public boolean onRoad() {
		return piece() == STAIN || isOnGround() && this.dataTracker.get(RIDES) < 0f;
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		builder.add(BODY, new NbtCompound());
		builder.add(PLAYER, Optional.empty());
		builder.add(PLAYER_NAME, "");
		builder.add(SQUASH, 0f);
		builder.add(BLOOD, 0.5f);
		builder.add(RIDES, -1f);
		builder.add(PIECE, 0);
		builder.add(MISSING, 0);
	}

	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient) {
			if (this.lerpSteps > 0) {
				double t = 1.0 / this.lerpSteps;
				setPosition(MathHelper.lerp(t, getX(), this.lerpX), MathHelper.lerp(t, getY(), this.lerpY), MathHelper.lerp(t, getZ(), this.lerpZ));
				this.lerpSteps--;
			}
			double dx = getX() - this.prevX;
			double dy = getY() - this.prevY;
			double dz = getZ() - this.prevZ;
			float moved = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
			this.prevTumble = this.tumble;
			// Thrown, it turns over and over; lying on a car that drives on, or at rest, it does not
			if (moved > 0.08f && this.dataTracker.get(RIDES) < 0f) {
				this.tumble += 8f + moved * 30f;
			} else {
				float rest = Math.round(this.tumble / 360f) * 360f;
				this.tumble += MathHelper.clamp(rest - this.tumble, -25f, 25f);
			}
			return;
		}
		if (piece() == STAIN) {
			stain();
			return;
		}
		if (this.age > (piece() == CHUNK ? LIFETIME / 5 : LIFETIME)) {
			fade();
			return;
		}
		// Where something was torn off, it goes on bleeding for a while
		if (this.age < 160 && this.age % 6 == 0 && (missing() != 0 || piece() != 0 && piece() != CHUNK)) {
			bleed(getWorld(), getPos().add(0, 0.25, 0), 1);
		}
		GolfEntity under = null;
		double top = 0;
		for (GolfEntity car : getWorld().getEntitiesByClass(GolfEntity.class, getBoundingBox().expand(9.0, 3.0, 9.0), Entity::isAlive)) {
			double yaw = Math.toRadians(car.getYaw());
			double fx = -Math.sin(yaw);
			double fz = Math.cos(yaw);
			double along = (getX() - car.getX()) * fx + (getZ() - car.getZ()) * fz;
			double across = (getX() - car.getX()) * fz - (getZ() - car.getZ()) * fx;
			if (along > car.outlineNose() || along < car.outlineTail()) {
				continue;
			}
			double[] slice = car.sliceAt(along);
			if (Math.abs(across) > slice[2]) {
				continue;
			}
			double feet = getY() - car.getY();
			if (feet >= slice[3] - 0.7 && feet <= slice[3] + 0.6) {
				// Come down on the bonnet, the roof or the load
				under = car;
				top = slice[3];
			} else if (feet < 0.5 && isOnGround() && this.age > 4) {
				beneath(car, across);
			}
		}
		Vec3d velocity = getVelocity();
		if (under != null && velocity.y <= 0.05) {
			// It lies on the car and is carried, held by no more than its own weight on the paint
			double carX = under.getX() - under.prevX;
			double carZ = under.getZ() - under.prevZ;
			double vx = velocity.x + MathHelper.clamp(carX - velocity.x, -0.02, 0.02);
			double vz = velocity.z + MathHelper.clamp(carZ - velocity.z, -0.02, 0.02);
			setVelocity(vx, 0, vz);
			setPosition(getX() + vx, under.getY() + top, getZ() + vz);
			setOnGround(true);
			this.dataTracker.set(RIDES, (float) top);
			// It bleeds onto the car it lies on
			if (this.age < 300 && this.age % 10 == 0 && piece() != CHUNK) {
				under.addBlood(GolfEntity.BLOOD_TOP, 0.03f);
			}
			return;
		}
		this.dataTracker.set(RIDES, -1f);
		Vec3d wanted = new Vec3d(velocity.x, velocity.y - 0.07, velocity.z);
		if (isTouchingWater()) {
			wanted = new Vec3d(wanted.x * 0.8, Math.max(wanted.y, -0.04), wanted.z * 0.8);
		}
		setVelocity(wanted);
		Vec3d free = OutlineSweep.limitLoose(this, wanted);
		move(MovementType.SELF, free);
		Vec3d after = getVelocity();
		// A body does not bounce: what it hits takes nearly all its speed, and it leaves some of itself there
		boolean struck = free.x != wanted.x || free.z != wanted.z || after.x == 0 && wanted.x != 0 || after.z == 0 && wanted.z != 0;
		double vx = free.x != wanted.x || after.x == 0 && wanted.x != 0 ? -wanted.x * 0.12 : after.x;
		double vz = free.z != wanted.z || after.z == 0 && wanted.z != 0 ? -wanted.z * 0.12 : after.z;
		double vy = after.y;
		double speed = Math.sqrt(wanted.x * wanted.x + wanted.z * wanted.z);
		if (struck && speed > 0.25) {
			bleed(getWorld(), getPos().add(0, 0.4, 0), speed * 8);
			playSound(SoundEvents.ENTITY_PLAYER_BIG_FALL, 0.8f, 0.7f);
		}
		if (isOnGround()) {
			if (wanted.y < -0.3) {
				// Landing
				bleed(getWorld(), getPos().add(0, 0.2, 0), -wanted.y * 6);
				playSound(SoundEvents.ENTITY_PLAYER_BIG_FALL, 0.7f, 0.8f);
			}
			vy = wanted.y < -0.35 ? -wanted.y * 0.18 : 0;
			vx *= 0.74;
			vz *= 0.74;
			// Sliding, it leaves a smear behind it
			if (speed > 0.12 && this.age % 2 == 0 && getWorld() instanceof ServerWorld world) {
				world.spawnParticles(new DustParticleEffect(new Vector3f(BLOOD_RED, 0f, 0f), 1.2f), getX(), getY() + 0.1, getZ(), 2, 0.15, 0.02, 0.15, 0);
			}
		} else {
			vx *= 0.985;
			vz *= 0.985;
		}
		setVelocity(Math.abs(vx) < 0.003 ? 0 : vx, vy, Math.abs(vz) < 0.003 ? 0 : vz);
	}

	/** When the body goes, its blood stays on the road. */
	private void fade() {
		if (piece() == 0 && isOnGround() && this.dataTracker.get(RIDES) < 0f) {
			this.dataTracker.set(PIECE, STAIN);
			this.age = 0;
			setVelocity(Vec3d.ZERO);
		} else {
			discard();
		}
	}

	/** A stain dries where it is; rain washes it away, and while it is fresh, tyres that cross it carry some of it off. */
	private void stain() {
		if (getWorld().hasRain(getBlockPos().up())) {
			this.age += 9;
		}
		if (this.age > LIFETIME) {
			discard();
			return;
		}
		if (this.age < 1200 && this.age % 4 == 0) {
			for (GolfEntity car : getWorld().getEntitiesByClass(GolfEntity.class, getBoundingBox().expand(0.6, 0.5, 0.6), Entity::isAlive)) {
				if (Math.abs(car.getSpeed()) > 1f) {
					car.addBlood(GolfEntity.BLOOD_WHEELS, 0.06f);
				}
			}
		}
	}

	/** A vehicle is over the body: the blade shoves it along, a wheel flattens it, and a low floor drags it. */
	private void beneath(GolfEntity car, double across) {
		double carX = car.getX() - car.prevX;
		double carZ = car.getZ() - car.prevZ;
		double moving = Math.sqrt(carX * carX + carZ * carZ);
		if (moving < 0.04) {
			return;
		}
		if (car.smash.isBladeDown()) {
			setVelocity(carX * 1.02, getVelocity().y, carZ * 1.02);
			return;
		}
		if (this.age - this.crushedAt < 14) {
			return;
		}
		boolean wheel = car.spec.tracked ? Math.abs(across) > car.spec.track - 0.6 : Math.abs(Math.abs(across) - car.spec.track) < 0.55;
		if (!wheel) {
			if (car.spec.wheelRadius < 0.45f) {
				// Caught under a low car and dragged a little way
				setVelocity(carX * 0.5, getVelocity().y, carZ * 0.5);
			}
			return;
		}
		this.crushedAt = this.age;
		car.addBlood(GolfEntity.BLOOD_WHEELS, piece() == CHUNK ? 0.08f : 0.35f);
		float was = squash();
		float now = Math.min(1f, was + (float) MathHelper.clamp(car.effectiveMass() / 6000, 0.12, 1.0));
		this.dataTracker.set(SQUASH, now);
		this.dataTracker.set(BLOOD, Math.min(1f, blood() + 0.25f));
		bleed(getWorld(), getPos().add(0, 0.2, 0), 3 + now * 8);
		playSound(SoundEvents.BLOCK_SLIME_BLOCK_BREAK, 1f, 0.6f);
		playSound(SoundEvents.ENTITY_GENERIC_BIG_FALL, 0.6f, 0.5f);
		// The car feels the bump by how much the body weighs against it
		double drag = Math.min(0.6, this.weight / car.effectiveMass() * moving * 20);
		car.crash.shove(-carX / moving * drag, -carZ / moving * drag, 0f);
		if (now >= 1f && was < 1f && piece() == 0) {
			// Nothing left that holds together
			playSound(SoundEvents.ENTITY_TURTLE_EGG_BREAK, 1f, 0.5f);
			bleed(getWorld(), getPos().add(0, 0.3, 0), 10);
			for (int i = 0, bones = 1 + this.random.nextInt(2); i < bones; i++) {
				ItemEntity bone = new ItemEntity(getWorld(), getX(), getY() + 0.3, getZ(), new ItemStack(Items.BONE));
				bone.setVelocity(carX * 0.6 + (this.random.nextDouble() - 0.5) * 0.3, 0.25 + this.random.nextDouble() * 0.15, carZ * 0.6 + (this.random.nextDouble() - 0.5) * 0.3);
				bone.setPickupDelay(40);
				getWorld().spawnEntity(bone);
			}
		}
		setVelocity(carX * 0.25, 0, carZ * 0.25);
	}

	@Override
	public boolean canHit() {
		return !isRemoved() && piece() != STAIN;
	}

	@Override
	public boolean isAttackable() {
		return true;
	}

	/** A blow from a player clears it away. */
	@Override
	public boolean damage(DamageSource source, float amount) {
		if (getWorld().isClient || isRemoved() || piece() == STAIN || !(source.getAttacker() instanceof PlayerEntity)) {
			return false;
		}
		bleed(getWorld(), getPos().add(0, 0.3, 0), 2);
		playSound(SoundEvents.BLOCK_SLIME_BLOCK_BREAK, 0.7f, 0.9f);
		fade();
		return true;
	}

	@Override
	public Box getVisibilityBoundingBox() {
		return getBoundingBox().expand(2.5);
	}

	@Override
	public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int interpolationSteps) {
		this.lerpX = x;
		this.lerpY = y;
		this.lerpZ = z;
		this.lerpSteps = Math.max(interpolationSteps, 3);
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		this.dataTracker.set(BODY, nbt.getCompound("Body"));
		this.dataTracker.set(PLAYER, nbt.containsUuid("Player") ? Optional.of(nbt.getUuid("Player")) : Optional.empty());
		this.dataTracker.set(PLAYER_NAME, nbt.getString("PlayerName"));
		this.dataTracker.set(SQUASH, nbt.getFloat("Squash"));
		this.dataTracker.set(BLOOD, nbt.getFloat("Blood"));
		this.dataTracker.set(PIECE, nbt.getInt("Piece"));
		this.dataTracker.set(MISSING, nbt.getInt("Missing"));
		this.weight = nbt.contains("Weight") ? nbt.getDouble("Weight") : 80;
		this.age = nbt.getInt("Age");
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.put("Body", body());
		player().ifPresent(uuid -> nbt.putUuid("Player", uuid));
		nbt.putString("PlayerName", playerName());
		nbt.putFloat("Squash", squash());
		nbt.putFloat("Blood", blood());
		nbt.putInt("Piece", piece());
		nbt.putInt("Missing", missing());
		nbt.putDouble("Weight", this.weight);
		nbt.putInt("Age", this.age);
	}
}
