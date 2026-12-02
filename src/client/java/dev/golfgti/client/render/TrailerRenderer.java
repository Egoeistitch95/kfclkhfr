package dev.golfgti.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.golfgti.GolfGti;
import dev.golfgti.entity.GolfEntity;
import dev.golfgti.entity.TrailerEntity;
import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Quaternionf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The car trailer, drawn from the mesh tools/gen_trailer.py generates (models/entity/car_trailer.json): chassis, deck,
 * mudguards, drawbar and the rest as they stand; two wheels that turn with the distance run; two ramps that lie
 * out behind when empty and stand up against the tail when a car is aboard; a jockey wheel that folds away once it is
 * hitched; and lamp overlays lit from the vehicle towing it.
 */
public class TrailerRenderer extends EntityRenderer<TrailerEntity> {
	private static final Logger LOGGER = LoggerFactory.getLogger("golfgti");
	private static final Identifier TEXTURE = GolfGti.id("textures/entity/car_trailer.png");
	private static final Identifier MODEL = GolfGti.id("models/entity/car_trailer.json");
	private static final int NO_OVERLAY = OverlayTexture.DEFAULT_UV;
	private static final int FULL_BRIGHT = LightmapTextureManager.MAX_LIGHT_COORDINATE;
	private static final int QUAD_FLOATS = 23;
	// Parts the renderer places itself; every other part is drawn where it stands, the lamp overlays apart
	private static final String WHEEL_L = "wheel_l";
	private static final String WHEEL_R = "wheel_r";
	private static final String RAMP_L = "ramp_l";
	private static final String RAMP_R = "ramp_r";
	private static final String JOCKEY = "jockey";

	private static final Map<String, float[]> PARTS = new HashMap<>();
	private static final Map<String, float[]> ANCHORS = new HashMap<>();
	private static ResourceManager loadedFor;

	public TrailerRenderer(EntityRendererFactory.Context context) {
		super(context);
		this.shadowRadius = 1.6f;
	}

	@Override
	public Identifier getTexture(TrailerEntity entity) {
		return TEXTURE;
	}

	private static void ensureLoaded(ResourceManager manager) {
		if (manager == loadedFor) {
			return;
		}
		loadedFor = manager;
		PARTS.clear();
		ANCHORS.clear();
		try (Reader reader = manager.openAsReader(MODEL)) {
			JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
			for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("parts").entrySet()) {
				PARTS.put(entry.getKey(), floats(entry.getValue().getAsJsonArray()));
			}
			for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("anchors").entrySet()) {
				JsonElement value = entry.getValue();
				ANCHORS.put(entry.getKey(), value.isJsonArray() ? floats(value.getAsJsonArray()) : new float[] {value.getAsFloat()});
			}
		} catch (Exception e) {
			LOGGER.error("Could not load trailer mesh {}", MODEL, e);
		}
	}

	private static float[] floats(JsonArray array) {
		float[] out = new float[array.size()];
		for (int i = 0; i < out.length; i++) {
			out[i] = array.get(i).getAsFloat();
		}
		return out;
	}

	@Override
	public void render(TrailerEntity trailer, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
		ensureLoaded(MinecraftClient.getInstance().getResourceManager());
		if (PARTS.isEmpty()) {
			return;
		}
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.lerpAngleDegrees(tickDelta, trailer.prevYaw, trailer.getYaw())));
		VertexConsumer out = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
		for (Map.Entry<String, float[]> part : PARTS.entrySet()) {
			String name = part.getKey();
			if (name.startsWith("lt_") || name.equals(WHEEL_L) || name.equals(WHEEL_R) || name.equals(RAMP_L) || name.equals(RAMP_R) || name.equals(JOCKEY)) {
				continue;
			}
			draw(part.getValue(), matrices.peek(), out, light, 1f);
		}

		float spin = MathHelper.lerp(tickDelta, trailer.prevWheelSpin, trailer.wheelSpin);
		for (String name : new String[] {WHEEL_L, WHEEL_R}) {
			placed(name, matrices, out, light, RotationAxis.POSITIVE_X.rotation(spin));
		}
		// Ramps swing from lying out behind (down angle) to standing at the tail (up angle); a positive turn lifts the foot
		float up = MathHelper.lerp(tickDelta, trailer.prevRamp, trailer.ramp);
		float down = ANCHORS.getOrDefault("ramp_down_deg", new float[] {-20f})[0];
		float raised = ANCHORS.getOrDefault("ramp_up_deg", new float[] {90f})[0];
		float angle = MathHelper.lerp(up, down, raised);
		for (String name : new String[] {RAMP_L, RAMP_R}) {
			placed(name, matrices, out, light, RotationAxis.POSITIVE_X.rotationDegrees(angle));
		}
		placed(JOCKEY, matrices, out, light, RotationAxis.POSITIVE_X.rotationDegrees(trailer.isHitched() ? 90f : 0f));

		if (trailer.isHitched()) {
			GolfEntity tractor = tractorOf(trailer);
			if (tractor != null) {
				drawLamps(tractor, matrices.peek(), consumers.getBuffer(RenderLayer.getEyes(TEXTURE)));
			}
		}
		matrices.pop();
	}

	/** Draws a part turned about its anchor. */
	private static void placed(String name, MatrixStack matrices, VertexConsumer out, int light, Quaternionf turn) {
		float[] data = PARTS.get(name);
		float[] at = ANCHORS.get(name);
		if (data == null || at == null) {
			return;
		}
		matrices.push();
		matrices.translate(at[0], at[1], at[2]);
		matrices.multiply(turn);
		draw(data, matrices.peek(), out, light, 1f);
		matrices.pop();
	}

	/** The vehicle whose hitch this trailer hangs on: the nearest one that can tow, around the drawbar's tip. */
	private static GolfEntity tractorOf(TrailerEntity trailer) {
		Vec3d tip = new Vec3d(0, 0.6, TrailerEntity.DRAWBAR).rotateY((float) -Math.toRadians(trailer.getYaw())).add(trailer.getPos());
		List<GolfEntity> near = trailer.getWorld().getEntitiesByClass(GolfEntity.class, trailer.getBoundingBox().expand(8), car -> TrailerEntity.canTow(car.spec));
		GolfEntity best = null;
		double bestDistance = 9;
		for (GolfEntity car : near) {
			double d = car.bodyToWorld(0, 0.6, car.spec.tail - 0.15).squaredDistanceTo(tip);
			if (d < bestDistance) {
				bestDistance = d;
				best = car;
			}
		}
		return best;
	}

	private static void drawLamps(GolfEntity car, MatrixStack.Entry entry, VertexConsumer glow) {
		if (car.getLights() >= GolfEntity.LIGHTS_PARKING) {
			draw(PARTS.get("lt_park"), entry, glow, FULL_BRIGHT, 0.75f);
		}
		if (car.hasDriveFlag(GolfEntity.D_BRAKE)) {
			draw(PARTS.get("lt_brake"), entry, glow, FULL_BRIGHT, 1f);
		}
		if (car.isBlinkLit()) {
			if (car.isSignalling(true)) {
				draw(PARTS.get("lt_left"), entry, glow, FULL_BRIGHT, 1f);
			}
			if (car.isSignalling(false)) {
				draw(PARTS.get("lt_right"), entry, glow, FULL_BRIGHT, 1f);
			}
		}
	}

	private static void draw(float[] data, MatrixStack.Entry entry, VertexConsumer out, int light, float strength) {
		if (data == null) {
			return;
		}
		int c = (int) (strength * 255f);
		for (int q = 0; q + QUAD_FLOATS <= data.length; q += QUAD_FLOATS) {
			for (int v = 0; v < 4; v++) {
				int i = q + v * 5;
				out.vertex(entry.getPositionMatrix(), data[i], data[i + 1], data[i + 2])
						.color(c, c, c, 255)
						.texture(data[i + 3], data[i + 4])
						.overlay(NO_OVERLAY)
						.light(light)
						.normal(entry, data[q + 20], data[q + 21], data[q + 22]);
			}
		}
	}
}
