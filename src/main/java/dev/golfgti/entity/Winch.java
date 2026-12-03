package dev.golfgti.entity;

import dev.golfgti.GolfGti;
import dev.golfgti.tuning.Tuning;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Vector3f;
import static dev.golfgti.entity.GolfEntity.*;

/**
 * The winch in the front bumper. The driver hooks its line onto the block they are looking at; the drum then reels
 * in by itself, engine running or not, and drags the vehicle towards the hook: across a bog, out of a river, and up
 * and over a ledge its wheels cannot climb. The server owns the line (where it is hooked on, when it lets go); the
 * pull is part of the driving physics, so it is worked out where those are, on the driver's client.
 */
final class Winch {
	/** How far the line reaches, in blocks. */
	static final double REACH = 32.0;
	/** The speed the drum reels in at, in blocks a tick (2 m/s). */
	static final double REEL = 0.1;
	/** The most speed the line adds in a tick: a winch pulls hard, but it does not jerk. */
	static final double PULL = 0.05;
	/** How fast the nose is hauled up a face it is pulled against, in blocks a tick. */
	static final double LIFT = 0.16;
	/** With the hook this near the drum there is no line left to reel in. */
	static final double HOME = 1.6;
	/** How many blocks above the one hooked the line looks for an edge to run over. */
	private static final int EDGE_SEARCH = 3;

	private final GolfEntity car;

	Winch(GolfEntity car) {
		this.car = car;
	}

	/** A winch is fitted as standard, or comes with the workshop's winch bumper; it goes with the bumper if that is lost. */
	boolean fitted() {
		boolean has = car.spec.winch || Tuning.offroader(car.spec) && Tuning.Slot.FRONT_BUMPER.of(car.getMods()) == Tuning.WINCH_BUMPER;
		return has && !car.isBroken(P_BUMPER_F) && !car.isLoose(L_BUMPER_F) && !car.isBroken(P_FRONT_CLIP);
	}

	boolean attached() {
		return !Float.isNaN(car.getDataTracker().get(WINCH_TOP));
	}

	Vec3d anchor() {
		Vector3f at = car.getDataTracker().get(WINCH);
		return new Vec3d(at.x, at.y, at.z);
	}

	/** Where the line leaves the bumper. */
	Vec3d hook() {
		double yaw = Math.toRadians(car.getYaw());
		return new Vec3d(car.getX() - Math.sin(yaw) * car.spec.nose, car.getY() + car.spec.wheelRadius * 1.9, car.getZ() + Math.cos(yaw) * car.spec.nose);
	}

	/** The winch key: hooks the line onto what the driver is looking at, or lets it go. */
	void toggle(ServerPlayerEntity player) {
		if (attached()) {
			release(player, "golfgti.msg.winch_off");
			return;
		}
		if (!fitted()) {
			player.sendMessage(Text.translatable("golfgti.msg.winch_none"), true);
			return;
		}
		World world = car.getWorld();
		Vec3d eye = player.getEyePos();
		Vec3d to = eye.add(player.getRotationVec(1f).multiply(REACH));
		BlockHitResult hit = world.raycast(new RaycastContext(eye, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
		if (hit.getType() != HitResult.Type.BLOCK) {
			player.sendMessage(Text.translatable("golfgti.msg.winch_far"), true);
			return;
		}
		Vec3d at = hit.getPos();
		double yaw = Math.toRadians(car.getYaw());
		double ahead = (at.x - car.getX()) * -Math.sin(yaw) + (at.z - car.getZ()) * Math.cos(yaw);
		if (ahead < car.spec.nose + HOME) {
			player.sendMessage(Text.translatable("golfgti.msg.winch_ahead"), true);
			return;
		}
		car.getDataTracker().set(WINCH, new Vector3f((float) at.x, (float) at.y, (float) at.z));
		car.getDataTracker().set(WINCH_TOP, edgeAbove(world, hit.getBlockPos()));
		car.playSound(GolfGti.BELT, 1.0f, 0.6f);
		player.sendMessage(Text.translatable("golfgti.msg.winch_on"), true);
	}

	/**
	 * The height the vehicle may be hauled up to once it has reached the hook: the top of the hooked block, or of the
	 * edge a little above it that the line runs over. A hook with no edge within reach above it (a tree trunk, a
	 * cliff) gives none: the vehicle is drawn up to it, over whatever ledge lies between, and stops there.
	 */
	static float edgeAbove(World world, BlockPos hooked) {
		for (int up = 1; up <= EDGE_SEARCH + 1; up++) {
			BlockPos above = hooked.up(up);
			if (world.getBlockState(above).getCollisionShape(world, above).isEmpty()) {
				return hooked.getY() + up;
			}
		}
		return Float.NEGATIVE_INFINITY;
	}

	void release(ServerPlayerEntity player, String message) {
		car.getDataTracker().set(WINCH_TOP, Float.NaN);
		car.playSound(GolfGti.BELT, 0.9f, 0.8f);
		if (player != null) {
			player.sendMessage(Text.translatable(message), true);
		}
	}

	void serverTick() {
		if (!attached()) {
			return;
		}
		ServerPlayerEntity driver = car.getControllingPassenger() instanceof ServerPlayerEntity player ? player : null;
		Vec3d at = anchor();
		Vec3d hook = hook();
		double flat = Math.hypot(at.x - hook.x, at.z - hook.z);
		float top = car.getDataTracker().get(WINCH_TOP);
		BlockPos hooked = BlockPos.ofFloored(at.x, at.y - 1.0e-3, at.z);
		World world = car.getWorld();
		boolean gone = world.getBlockState(hooked).getCollisionShape(world, hooked).isEmpty()
				&& world.getBlockState(BlockPos.ofFloored(at)).getCollisionShape(world, BlockPos.ofFloored(at)).isEmpty();
		if (!fitted() || gone || hook.distanceTo(at) > REACH + 8 || car.isOverturned()) {
			release(driver, "golfgti.msg.winch_snap");
		} else if (flat < HOME && !(car.getY() < top - 0.02)) {
			release(driver, "golfgti.msg.winch_done");
		} else if (car.age % 8 == 0) {
			// The pawl clicking over the drum
			car.playSound(GolfGti.SWITCH, 0.35f, 1.7f);
		}
	}

	/** The speed the line adds along its own direction to a vehicle already moving at this speed along it. */
	static double reelIn(double along) {
		return MathHelper.clamp(REEL - along, 0, PULL);
	}

	/** The line's pull on this tick's movement: towards the hook, and the nose swung round to face it. */
	Vec3d pull(Vec3d motion) {
		if (!attached()) {
			return motion;
		}
		Vec3d at = anchor();
		Vec3d hook = hook();
		double dx = at.x - hook.x;
		double dz = at.z - hook.z;
		double flat = Math.hypot(dx, dz);
		if (flat < 0.3) {
			return motion;
		}
		double ux = dx / flat;
		double uz = dz / flat;
		float bearing = (float) Math.toDegrees(Math.atan2(-ux, uz));
		car.setYaw(CarPhysics.approach(car.getYaw(), bearing, 1.5f));
		double add = flat > HOME * 0.5 ? reelIn(motion.x * ux + motion.z * uz) : 0;
		return motion.add(ux * add, 0, uz * add);
	}

	/**
	 * Pulled against a face it cannot drive up, the vehicle is hauled up it: on the way, as high as the hook itself;
	 * at the hook, over the edge the line runs over, if there is one.
	 */
	Vec3d lift(Vec3d wanted, Vec3d limited) {
		if (!attached()) {
			return limited;
		}
		boolean blocked = car.horizontalCollision || limited.x != wanted.x || limited.z != wanted.z;
		Vec3d at = anchor();
		Vec3d hook = hook();
		boolean onTheWay = Math.hypot(at.x - hook.x, at.z - hook.z) > HOME + 0.4;
		double top = onTheWay ? Math.max(at.y, car.getDataTracker().get(WINCH_TOP)) : car.getDataTracker().get(WINCH_TOP);
		if (blocked && car.getY() < top + 0.02) {
			return new Vec3d(limited.x, Math.max(limited.y, LIFT), limited.z);
		}
		return limited;
	}
}
