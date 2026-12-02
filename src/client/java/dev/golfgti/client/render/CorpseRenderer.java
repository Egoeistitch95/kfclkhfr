package dev.golfgti.client.render;

import com.mojang.authlib.GameProfile;
import dev.golfgti.entity.CorpseEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * Draws a body as the creature it was: a copy of it made from what the corpse carries, dead and fallen over as the
 * game shows the dying, turned over and over while it flies, flattened by what has driven over it, and with its
 * blood spreading on the ground where it has come to rest.
 */
public class CorpseRenderer extends EntityRenderer<CorpseEntity> {
	private static final Identifier WHITE = Identifier.ofVanilla("textures/misc/white.png");
	private static final Object NONE = new Object();
	private final EntityRenderDispatcher dispatcher;

	public CorpseRenderer(EntityRendererFactory.Context context) {
		super(context);
		this.dispatcher = context.getRenderDispatcher();
	}

	private static Entity drawn(CorpseEntity corpse) {
		if (corpse.drawn instanceof Entity made) {
			return made;
		}
		if (corpse.drawn == NONE || !(corpse.getWorld() instanceof ClientWorld world)) {
			return null;
		}
		Entity made = null;
		try {
			if (corpse.player().isPresent()) {
				made = new OtherClientPlayerEntity(world, new GameProfile(corpse.player().get(), corpse.playerName()));
			} else if (corpse.body().isEmpty()) {
				// Not told yet who it was
				return null;
			} else {
				made = EntityType.getEntityFromNbt(corpse.body(), world).orElse(null);
			}
		} catch (RuntimeException e) {
			made = null;
		}
		if (made instanceof LivingEntity living) {
			living.deathTime = 20;
			living.hurtTime = 0;
			living.setYaw(0f);
			living.setPitch(0f);
			living.prevYaw = 0f;
			living.prevPitch = 0f;
			living.bodyYaw = 0f;
			living.prevBodyYaw = 0f;
			living.headYaw = 0f;
			living.prevHeadYaw = 0f;
		}
		corpse.drawn = made != null ? made : NONE;
		return made;
	}

	@Override
	public void render(CorpseEntity corpse, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		float squash = corpse.squash();
		if (corpse.onRoad()) {
			float spread = corpse.blood() * (0.35f + 0.9f * Math.min(1f, (corpse.age + tickDelta) / 300f)) + squash * 0.5f;
			pool(corpse, matrices, vertexConsumers, spread, light);
		}
		Entity body = drawn(corpse);
		if (body != null) {
			body.setPosition(corpse.getX(), corpse.getY(), corpse.getZ());
			body.prevX = body.lastRenderX = corpse.getX();
			body.prevY = body.lastRenderY = corpse.getY();
			body.prevZ = body.lastRenderZ = corpse.getZ();
			matrices.push();
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-corpse.getYaw()));
			// Fallen over, it lies to one side of where it stood: brought back over the spot
			matrices.translate(-body.getHeight() / 2f, 0f, 0f);
			float tumble = MathHelper.lerp(tickDelta, corpse.prevTumble, corpse.tumble) % 360f;
			if (tumble != 0f) {
				float middle = Math.min(body.getHeight(), body.getWidth()) / 2f;
				matrices.translate(0f, middle, 0f);
				matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(tumble));
				matrices.translate(0f, -middle, 0f);
			}
			matrices.scale(1f + 0.25f * squash, 1f - 0.82f * squash, 1f + 0.25f * squash);
			this.dispatcher.render(body, 0, 0, 0, 0f, 1f, matrices, vertexConsumers, light);
			matrices.pop();
		}
	}

	/** A ragged pool, the same for a body every time it is drawn. */
	private static void pool(CorpseEntity corpse, MatrixStack matrices, VertexConsumerProvider vertexConsumers, float spread, int light) {
		if (spread < 0.05f) {
			return;
		}
		VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE));
		MatrixStack.Entry entry = matrices.peek();
		int points = 10;
		long seed = corpse.getId() * 0x9E3779B97F4A7C15L;
		float[] reach = new float[points + 1];
		for (int i = 0; i < points; i++) {
			seed = seed * 6364136223846793005L + 1442695040888963407L;
			reach[i] = spread * (0.7f + 0.3f * ((seed >>> 40) & 0xFFFF) / 65535f);
		}
		reach[points] = reach[0];
		for (int i = 0; i < points; i++) {
			float a = MathHelper.TAU * i / points;
			float b = MathHelper.TAU * (i + 1) / points;
			float ax = MathHelper.cos(a) * reach[i];
			float az = MathHelper.sin(a) * reach[i];
			float bx = MathHelper.cos(b) * reach[i + 1];
			float bz = MathHelper.sin(b) * reach[i + 1];
			point(buffer, entry, 0f, 0f, light);
			point(buffer, entry, ax, az, light);
			point(buffer, entry, bx, bz, light);
			point(buffer, entry, bx, bz, light);
		}
	}

	private static void point(VertexConsumer buffer, MatrixStack.Entry entry, float x, float z, int light) {
		buffer.vertex(entry, x, 0.02f, z).color(96, 4, 4, 225).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0f, 1f, 0f);
	}

	@Override
	public Identifier getTexture(CorpseEntity entity) {
		return WHITE;
	}
}
