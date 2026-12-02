package dev.golfgti.client.render;

import dev.golfgti.entity.GolfEntity;
import dev.golfgti.tuning.Tuning;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import static dev.golfgti.client.render.GolfRenderer.FULL_BRIGHT;
import static dev.golfgti.client.render.GolfRenderer.NO_OVERLAY;

/** Draws the additive lamp overlays: parking, beams, brake, reverse and indicator lamps. */
final class CarLamps {
	private boolean frontBumperLost;
	/** Where a bike's fork has turned to: its lamps are in parts named <lamp>_fork. */
	private MatrixStack.Entry fork;

	/** Additive overlays for every lamp that is lit, plus the headlight beams. */
	void drawLamps(GolfEntity car, MatrixStack.Entry body, VertexConsumer glow, int light, MatrixStack.Entry pods, MatrixStack.Entry fork) {
		this.fork = fork;
		int lights = car.getLights();
		boolean blink = car.isBlinkLit();
		int bulb = Tuning.LAMP_COLORS[Tuning.Slot.HEADLIGHTS.of(car.getMods())];
		this.frontBumperLost = car.isBroken(GolfEntity.P_BUMPER_F) || car.isLoose(GolfEntity.L_BUMPER_F);
		// A smashed lamp cluster stays dark
		int intact = (car.isBroken(GolfEntity.P_HEAD_L) ? 0 : CarMesh.FRONT_LEFT) | (car.isBroken(GolfEntity.P_HEAD_R) ? 0 : CarMesh.FRONT_RIGHT)
				| (car.isBroken(GolfEntity.P_TAIL_L) ? 0 : CarMesh.REAR_LEFT) | (car.isBroken(GolfEntity.P_TAIL_R) ? 0 : CarMesh.REAR_RIGHT);
		if (lights >= GolfEntity.LIGHTS_PARKING) {
			lamp("lt_park", body, glow, 0.75f, intact);
			lamp("lt_dash", body, glow, 0.55f, CarMesh.ALL);
		}
		if (lights == GolfEntity.LIGHTS_LOW) {
			lamp("lt_low", body, glow, 1f, intact, bulb);
			if (pods != null) {
				lamp("pod_lt", pods, glow, 1f, intact, bulb);
			}
		}
		if (car.isHighBeamOn()) {
			lamp("lt_high", body, glow, 1f, intact, bulb);
		}
		if (car.hasDriveFlag(GolfEntity.D_BRAKE)) {
			lamp("lt_brake", body, glow, 1f, intact);
		}
		if (car.isReverseLightOn()) {
			lamp("lt_rev", body, glow, 1f, intact);
		}
		if (blink && car.isSignalling(true)) {
			lamp("lt_left", body, glow, 1f, intact);
		}
		if (blink && car.isSignalling(false)) {
			lamp("lt_right", body, glow, 1f, intact);
		}
		if (lights == GolfEntity.LIGHTS_LOW) {
			// Beams are faint in daylight and strong in the dark
			float sky = LightmapTextureManager.getSkyLightCoordinates(light) / 15f;
			float day = car.getWorld() instanceof ClientWorld world ? world.getSkyBrightness(1f) : 1f;
			float strength = 0.10f + 0.34f * (1f - sky * day);
			lamp("beam_low", body, glow, strength, intact, bulb);
			if (car.isHighBeamOn()) {
				lamp("beam_high", body, glow, strength, intact, bulb);
			}
		}
	}

	private void lamp(String part, MatrixStack.Entry body, VertexConsumer glow, float strength, int quadrants, int bulb) {
		CarMeshDraw.drawLamps(part, body, glow, FULL_BRIGHT, NO_OVERLAY, strength * (bulb >> 16 & 255) / 255f, strength * (bulb >> 8 & 255) / 255f, strength * (bulb & 255) / 255f,
				quadrants, this.frontBumperLost);
		if (this.fork != null && body != this.fork && CarMesh.has(part + "_fork")) {
			lamp(part + "_fork", this.fork, glow, strength, quadrants, bulb);
		}
	}

	private void lamp(String part, MatrixStack.Entry body, VertexConsumer glow, float strength, int quadrants) {
		CarMeshDraw.drawLamps(part, body, glow, FULL_BRIGHT, NO_OVERLAY, strength, quadrants, this.frontBumperLost);
		if (this.fork != null && body != this.fork && CarMesh.has(part + "_fork")) {
			lamp(part + "_fork", this.fork, glow, strength, quadrants);
		}
	}
}
