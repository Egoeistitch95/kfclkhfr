package dev.golfgti.client.render;

import dev.golfgti.client.mixin.QuadrupedEntityModelAccessor;
import dev.golfgti.entity.CorpseEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.QuadrupedEntityModel;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;

/**
 * Draws a body without the parts it has lost, or one of those parts by itself, by hiding the rest of the creature's
 * own model for the length of one drawing. Two-legged and four-legged models and those built from named parts are
 * known; of any other creature nothing is hidden, and its pieces are drawn as flesh.
 */
public final class Dismember {
	private static final String[] REST = {"body", "arms", "hat", "tail", "neck", "upper_body", "mane", "torso", "jacket", "nose", "left_ear", "right_ear"};
	private static final List<ModelPart> HIDDEN = new ArrayList<>();
	private static int missing;
	private static int only;

	private Dismember() {
	}

	/** The next creature drawn is without these parts. */
	public static void whole(int parts) {
		missing = parts;
		only = 0;
	}

	/** Of the next creature drawn there is only this part. */
	public static void piece(int part) {
		only = part;
		missing = 0;
	}

	public static void done() {
		missing = 0;
		only = 0;
	}

	/** Called once the model is posed. */
	public static void apply(EntityModel<?> model) {
		if (missing == 0 && only == 0) {
			return;
		}
		for (Map.Entry<Integer, List<ModelPart>> entry : parts(model).entrySet()) {
			int part = entry.getKey();
			if (only != 0 ? part != only : (missing & part) != 0) {
				for (ModelPart hide : entry.getValue()) {
					if (hide.visible) {
						hide.visible = false;
						HIDDEN.add(hide);
					}
				}
			}
		}
	}

	/** Called once the creature is drawn: the model is shared with the living. */
	public static void restore() {
		for (ModelPart part : HIDDEN) {
			part.visible = true;
		}
		HIDDEN.clear();
	}

	/** The part of this model that a piece is drawn as, or null if the model has none such. */
	public static ModelPart find(EntityModel<?> model, int part) {
		List<ModelPart> found = parts(model).get(part);
		return found == null || found.isEmpty() ? null : found.get(0);
	}

	private static Map<Integer, List<ModelPart>> parts(EntityModel<?> model) {
		Map<Integer, List<ModelPart>> parts = new HashMap<>();
		if (model instanceof BipedEntityModel<?> biped) {
			put(parts, CorpseEntity.HEAD, biped.head, biped.hat);
			put(parts, CorpseEntity.ARM_R, biped.rightArm);
			put(parts, CorpseEntity.ARM_L, biped.leftArm);
			put(parts, CorpseEntity.LEG_R, biped.rightLeg);
			put(parts, CorpseEntity.LEG_L, biped.leftLeg);
			put(parts, 0, biped.body);
			if (model instanceof PlayerEntityModel<?> player) {
				put(parts, CorpseEntity.ARM_R, player.rightSleeve);
				put(parts, CorpseEntity.ARM_L, player.leftSleeve);
				put(parts, CorpseEntity.LEG_R, player.rightPants);
				put(parts, CorpseEntity.LEG_L, player.leftPants);
				put(parts, 0, player.jacket);
			}
		} else if (model instanceof QuadrupedEntityModel<?>) {
			QuadrupedEntityModelAccessor legs = (QuadrupedEntityModelAccessor) model;
			put(parts, CorpseEntity.HEAD, legs.golfgti$head());
			put(parts, CorpseEntity.ARM_R, legs.golfgti$rightFrontLeg());
			put(parts, CorpseEntity.ARM_L, legs.golfgti$leftFrontLeg());
			put(parts, CorpseEntity.LEG_R, legs.golfgti$rightHindLeg());
			put(parts, CorpseEntity.LEG_L, legs.golfgti$leftHindLeg());
			put(parts, 0, legs.golfgti$body());
		} else if (model instanceof SinglePartEntityModel<?> single) {
			ModelPart root = single.getPart();
			named(parts, root, CorpseEntity.HEAD, "head");
			named(parts, root, CorpseEntity.ARM_R, "right_arm", "right_front_leg", "right_wing");
			named(parts, root, CorpseEntity.ARM_L, "left_arm", "left_front_leg", "left_wing");
			named(parts, root, CorpseEntity.LEG_R, "right_leg", "right_hind_leg");
			named(parts, root, CorpseEntity.LEG_L, "left_leg", "left_hind_leg");
			named(parts, root, 0, REST);
			// Folded arms are one part: they go with the right one
			if (!root.hasChild("right_arm") && root.hasChild("arms")) {
				parts.get(0).remove(root.getChild("arms"));
				put(parts, CorpseEntity.ARM_R, root.getChild("arms"));
			}
		}
		return parts;
	}

	private static void named(Map<Integer, List<ModelPart>> parts, ModelPart root, int part, String... names) {
		parts.computeIfAbsent(part, key -> new ArrayList<>());
		for (String name : names) {
			if (root.hasChild(name)) {
				put(parts, part, root.getChild(name));
			}
		}
	}

	private static void put(Map<Integer, List<ModelPart>> parts, int part, ModelPart... found) {
		List<ModelPart> list = parts.computeIfAbsent(part, key -> new ArrayList<>());
		for (ModelPart one : found) {
			list.add(one);
		}
	}
}
