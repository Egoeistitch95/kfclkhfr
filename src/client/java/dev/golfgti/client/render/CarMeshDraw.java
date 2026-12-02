package dev.golfgti.client.render;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

import static dev.golfgti.client.render.CarMesh.*;

/** Draws the selected car model: parts, lamp, paint and glass overlays, grime and flat tyres. */
final class CarMeshDraw {
	private CarMeshDraw() {
	}

	public static void draw(String part, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
		draw(part, entry, consumer, light, overlay, r, g, b, a, ALL, false);
	}

	/**
	 * Draws the lamp overlays of a part in the given quadrants. The front indicators live in the bumper: with it
	 * gone, the overlays low down on the nose are left out.
	 */
	public static void drawLamps(String part, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, float strength, int quadrants, boolean frontBumperLost) {
		draw(part, entry, consumer, light, overlay, strength, strength, strength, 1f, quadrants, frontBumperLost);
	}

	/** Lamp overlays lit by a bulb of some colour. */
	public static void drawLamps(String part, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, float r, float g, float b, int quadrants, boolean frontBumperLost) {
		draw(part, entry, consumer, light, overlay, r, g, b, 1f, quadrants, frontBumperLost);
	}

	// What the paint shop lays over the paint: finishes, mapped by where and which way a face lies, and liveries
	public static final int OVER_FLAKE = 0;
	public static final int OVER_CHROME = 1;
	public static final int OVER_FLAT = 2;
	public static final int OVER_PEARL = 3;
	/** Stripes laid from above, nose to tail. */
	public static final int OVER_STRIPES = 4;
	/** Artwork down each flank: the texture's upper half for the right-hand side, its lower half for the left. */
	public static final int OVER_SIDE = 5;
	public static final int OVER_ROOF = 6;

	public static void drawOverlay(String part, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, int kind, float r, float g, float b, float a) {
		float[] data = part(part);
		if (data == null) {
			return;
		}
		float length = Math.max(1f, current.nose - current.tail);
		for (int q = 0; q + QUAD_FLOATS <= data.length; q += QUAD_FLOATS) {
			if (hidden(part, data, q)) {
				continue;
			}
			float ny = data[q + 21];
			float ax = Math.abs(data[q + 20]);
			float ay = Math.abs(ny);
			float az = Math.abs(data[q + 22]);
			boolean flank = ax >= ay && ax >= az;
			if (kind == OVER_STRIPES && (flank || ny < -0.3f) || kind == OVER_SIDE && !flank || kind == OVER_ROOF && ny < 0.8f) {
				continue;
			}
			boolean skip = false;
			for (int v = 0; v < 4; v++) {
				float x = data[q + v * 5];
				float y = data[q + v * 5 + 1];
				float z = data[q + v * 5 + 2];
				float alpha = a;
				float u = 0.5f;
				float w = 0.5f;
				switch (kind) {
					case OVER_FLAKE -> {
						u = (flank ? z : x) * 3.1f;
						w = (flank || az >= ay ? -y : z) * 3.1f;
					}
					case OVER_CHROME -> {
						// Faces that look up show the sky, flanks the horizon and the road under it
						u = (flank ? z : x) * 0.21f + y * 0.07f;
						w = Math.min(0.98f, Math.max(0.02f, 0.47f - ny * 0.36f + (1.15f - y) * 0.11f));
					}
					case OVER_PEARL -> alpha = a * Math.min(1f, 0.2f + 0.8f * Math.max(0f, ny) + 0.3f * ax);
					case OVER_STRIPES -> {
						u = (x + 1f) * 0.5f;
						w = z * 0.5f;
					}
					case OVER_SIDE -> {
						float along = (z - current.tail) / length;
						float down = Math.min(1f, Math.max(0f, (1.70f - y) / 1.5f));
						u = x > 0f ? 1f - along : along;
						w = (x > 0f ? 0.5f : 0f) + 0.5f * Math.min(0.998f, Math.max(0.002f, down));
					}
					case OVER_ROOF -> {
						skip |= y < current.top - 0.09f;
						u = x * 0.75f;
						w = z * 0.75f;
					}
					default -> {
					}
				}
				CUSTOM_U[v] = u;
				CUSTOM_V[v] = w;
				CUSTOM_A[v] = alpha;
			}
			if (!skip) {
				emit(data, q, entry, consumer, light, overlay, r, g, b, 255, null, true);
			}
		}
	}

	/** Draws the quads of a part that lie in the given quadrants of the car. */
	private static void draw(String part, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a, int quadrants, boolean noBumperLamps) {
		float[] data = part(part);
		if (data == null || quadrants == 0) {
			return;
		}
		int alpha = (int) (a * 255f);
		for (int q = 0; q + QUAD_FLOATS <= data.length; q += QUAD_FLOATS) {
			if (hidden(part, data, q)) {
				continue;
			}
			if (quadrants != ALL) {
				boolean left = data[q] + data[q + 10] > 0;
				boolean front = data[q + 2] + data[q + 12] > 0;
				if ((quadrants & (front ? left ? FRONT_LEFT : FRONT_RIGHT : left ? REAR_LEFT : REAR_RIGHT)) == 0) {
					continue;
				}
			}
			if (noBumperLamps && data[q + 2] + data[q + 12] > 2f * bumperLampZ && data[q + 1] + data[q + 11] < 1.3f) {
				continue;
			}
			emit(data, q, entry, consumer, light, overlay, r, g, b, alpha, null);
		}
	}

	/**
	 * Draws the chosen window panes of a glass part. With {@code cracks} the texture coordinates are replaced so
	 * that the shattered-glass texture is stretched over each whole pane.
	 */
	public static void drawGlass(String part, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, float shade, int panes, boolean cracks) {
		drawGlass(part, entry, consumer, light, overlay, shade, 1f, panes, cracks);
	}

	public static void drawGlass(String part, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, float shade, float alpha, int panes, boolean cracks) {
		float[] data = part(part);
		if (data == null || panes == 0) {
			return;
		}
		for (int q = 0; q + QUAD_FLOATS <= data.length; q += QUAD_FLOATS) {
			if (hidden(part, data, q)) {
				continue;
			}
			int pane = paneOf(data, q);
			if ((panes & pane) != 0) {
				emit(data, q, entry, consumer, light, overlay, shade, shade, shade, (int) (alpha * 255f), cracks ? paneBounds[Integer.numberOfTrailingZeros(pane)] : null);
			}
		}
	}

	// Grime laid over the paint with its own repeating texture
	public static final int GRIME_DIRT = 0;
	public static final int GRIME_SCRAPES = 1;
	public static final int GRIME_BLOOD = 2;
	/** Where the mesh being drawn ends, for what is spattered on its nose and tail. */
	public static float frontZ = 2.3f;
	public static float rearZ = -2.3f;

	private static float smooth(float t) {
		t = Math.max(0f, Math.min(1f, t));
		return t * t * (3f - 2f * t);
	}

	/**
	 * Draws mud (level in {@code a}) or scraped paint (roof, left and right levels in {@code a, b, c}) over a painted
	 * part. Each vertex gets its own opacity from where it is on the car; the texture is mapped by position.
	 */
	public static void drawGrime(String part, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, int kind, float a, float b, float c) {
		float[] data = part(part);
		if (data == null) {
			return;
		}
		for (int q = 0; q + QUAD_FLOATS <= data.length; q += QUAD_FLOATS) {
			if (hidden(part, data, q)) {
				continue;
			}
			float nx = Math.abs(data[q + 20]);
			float ny = Math.abs(data[q + 21]);
			float nz = Math.abs(data[q + 22]);
			float most = 0f;
			for (int v = 0; v < 4; v++) {
				float x = data[q + v * 5];
				float y = data[q + v * 5 + 1];
				float z = data[q + v * 5 + 2];
				float alpha;
				if (kind == GRIME_DIRT) {
					// Thick along the sills and behind the wheels, thinning out towards the roof
					alpha = a * (1f - smooth((y - 0.5f) / 0.8f)) + Math.max(0f, a - 0.7f) * 0.8f;
				} else if (kind == GRIME_BLOOD) {
					// On the nose (a), up over the bonnet and the windscreen (b), and on the tail (c)
					float front = a * smooth((z - (frontZ - 1.2f)) / 0.9f);
					float top = b * smooth((y - 0.7f) / 0.3f) * smooth((z - (frontZ - 3.0f)) / 1.2f);
					float rear = c * smooth((rearZ + 1.2f - z) / 0.9f);
					alpha = Math.max(front, Math.max(top, rear)) * 1.5f;
				} else {
					alpha = Math.max(a * smooth((y - 1.4f) / 0.2f), (x > 0f ? b : c) * smooth((Math.abs(x) - 0.75f) / 0.15f));
				}
				CUSTOM_A[v] = Math.min(1f, alpha);
				most = Math.max(most, alpha);
				if (nx >= ny && nx >= nz) {
					CUSTOM_U[v] = z * 0.5f;
					CUSTOM_V[v] = -y * 0.5f;
				} else if (nz >= ny) {
					CUSTOM_U[v] = x * 0.5f;
					CUSTOM_V[v] = -y * 0.5f;
				} else {
					CUSTOM_U[v] = z * 0.5f;
					CUSTOM_V[v] = x * 0.5f;
				}
			}
			if (most > 0.03f) {
				if (kind == GRIME_BLOOD) {
					// Twice over: thicker than road dirt, and darker
					emit(data, q, entry, consumer, light, overlay, 0.55f, 0f, 0f, 255, null, true);
					emit(data, q, entry, consumer, light, overlay, 0.55f, 0f, 0f, 255, null, true);
				} else {
					emit(data, q, entry, consumer, light, overlay, 1f, 1f, 1f, 255, null, true);
				}
			}
		}
	}

	/**
	 * Draws the tyre of a punctured wheel: turned by {@code spin} radians, then squashed flat against the ground
	 * {@code sag} below where its tread would be. Returns false if the mesh has no separate tyre.
	 */
	public static boolean drawFlatTyre(MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay, float spin, float sag, float shade) {
		float[] data = part("tyre");
		if (data == null) {
			return false;
		}
		Matrix4f matrix = entry.getPositionMatrix();
		float cos = (float) Math.cos(spin);
		float sin = (float) Math.sin(spin);
		float floor = -(anchor("wheel_radius")[0] - sag);
		int tone = (int) (shade * 255f);
		for (int q = 0; q + QUAD_FLOATS <= data.length; q += QUAD_FLOATS) {
			float ny = data[q + 21] * cos - data[q + 22] * sin;
			float nz = data[q + 21] * sin + data[q + 22] * cos;
			for (int v = 0; v < 4; v++) {
				int i = q + v * 5;
				float x = data[i];
				float y = data[i + 1] * cos - data[i + 2] * sin;
				float z = data[i + 1] * sin + data[i + 2] * cos;
				if (y < floor + sag) {
					// The carcass bulges sideways where it is pressed against the road
					x += Math.signum(x) * 0.04f * Math.min(1f, (floor + sag - y) / sag);
					y = Math.max(y, floor);
				}
				consumer.vertex(matrix, x, y, z).color(tone, tone, tone, 255).texture(data[i + 3], data[i + 4]).overlay(overlay).light(light)
						.normal(entry, data[q + 20], ny, nz);
			}
		}
		return true;
	}

	private static final float[] POS = new float[12];
	private static final float[] SHADE = new float[4];
	private static final float[] CUSTOM_U = new float[4];
	private static final float[] CUSTOM_V = new float[4];
	private static final float[] CUSTOM_A = new float[4];

	private static void emit(float[] data, int q, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay,
			float r, float g, float b, int alpha, float[] pane) {
		emit(data, q, entry, consumer, light, overlay, r, g, b, alpha, pane, false);
	}

	private static void emit(float[] data, int q, MatrixStack.Entry entry, VertexConsumer consumer, int light, int overlay,
			float r, float g, float b, int alpha, float[] pane, boolean custom) {
		Matrix4f matrix = entry.getPositionMatrix();
		float nx = data[q + 20];
		float ny = data[q + 21];
		float nz = data[q + 22];
		CrashDeform crash = deform;
		for (int v = 0; v < 4; v++) {
			int i = q + v * 5;
			if (crash != null) {
				crash.apply(data[i], data[i + 1], data[i + 2]);
				POS[v * 3] = crash.x;
				POS[v * 3 + 1] = crash.y;
				POS[v * 3 + 2] = crash.z;
				SHADE[v] = crash.shade;
			} else {
				POS[v * 3] = data[i];
				POS[v * 3 + 1] = data[i + 1];
				POS[v * 3 + 2] = data[i + 2];
				SHADE[v] = 1f;
			}
		}
		if (crash != null) {
			// Crumpled panels catch the light differently: take the normal of the bent face
			float ax = POS[3] - POS[0];
			float ay = POS[4] - POS[1];
			float az = POS[5] - POS[2];
			float bx = POS[6] - POS[0];
			float by = POS[7] - POS[1];
			float bz = POS[8] - POS[2];
			float cx = ay * bz - az * by;
			float cy = az * bx - ax * bz;
			float cz = ax * by - ay * bx;
			float length = (float) Math.sqrt(cx * cx + cy * cy + cz * cz);
			if (length > 1.0e-6f) {
				float sign = cx * nx + cy * ny + cz * nz < 0 ? -1f / length : 1f / length;
				nx = cx * sign;
				ny = cy * sign;
				nz = cz * sign;
			}
		}
		for (int v = 0; v < 4; v++) {
			int i = q + v * 5;
			float u = data[i + 3];
			float w = data[i + 4];
			if (pane != null) {
				boolean side = Math.abs(data[q + 20]) > 0.7f;
				u = (data[i + (side ? 2 : 0)] - pane[0]) / (pane[1] - pane[0]);
				w = 1f - (data[i + 1] - pane[2]) / (pane[3] - pane[2]);
			}
			if (custom) {
				u = CUSTOM_U[v];
				w = CUSTOM_V[v];
			}
			float shade = SHADE[v] * 255f;
			consumer.vertex(matrix, POS[v * 3], POS[v * 3 + 1], POS[v * 3 + 2])
					.color((int) (r * shade), (int) (g * shade), (int) (b * shade), custom ? (int) (CUSTOM_A[v] * 255f) : alpha)
					.texture(u, w)
					.overlay(overlay)
					.light(light)
					.normal(entry, nx, ny, nz);
		}
	}
}
