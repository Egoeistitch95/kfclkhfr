package dev.golfgti.client.render;

import dev.golfgti.GolfGti;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelPartNames;
import net.minecraft.entity.mob.MobEntity;

/**
 * The two shopkeepers: a man's figure with what marks his trade built on. The salesman wears a jacket open over
 * his tie and carries a clipboard; the mechanic has a peaked cap, a tool belt and a spanner in his hand. The
 * figure is drawn in the top half of the 64x64 sheet and the additions below it (see tools/gen_village_blocks.py).
 */
public class ShopNpcModel<T extends MobEntity> extends BipedEntityModel<T> {
	public static final EntityModelLayer DEALER = new EntityModelLayer(GolfGti.id("car_dealer"), "main");
	public static final EntityModelLayer MECHANIC = new EntityModelLayer(GolfGti.id("garage_mechanic"), "main");

	/** @param toolHand true if he holds something in his right hand, false for the left */
	public ShopNpcModel(ModelPart root, boolean toolHand) {
		super(root);
		// The arm that carries something is held as it would hold an item
		if (toolHand) {
			this.rightArmPose = ArmPose.ITEM;
		} else {
			this.leftArmPose = ArmPose.ITEM;
		}
	}

	public static TexturedModelData dealer() {
		ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0f);
		ModelPartData root = data.getRoot();
		ModelPartData body = root.getChild(EntityModelPartNames.BODY);
		body.addChild("jacket", ModelPartBuilder.create().uv(0, 32).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, new Dilation(0.3f)), ModelTransform.NONE);
		body.addChild("tie", ModelPartBuilder.create().uv(26, 32).cuboid(-1.0f, 0.4f, -2.7f, 2.0f, 7.0f, 1.0f, new Dilation(-0.2f)), ModelTransform.NONE);
		root.getChild(EntityModelPartNames.LEFT_ARM).addChild("clipboard",
				ModelPartBuilder.create().uv(34, 32).cuboid(-1.0f, 5.5f, -3.2f, 4.0f, 5.0f, 1.0f), ModelTransform.NONE);
		return TexturedModelData.of(data, 64, 64);
	}

	public static TexturedModelData mechanic() {
		ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0f);
		ModelPartData root = data.getRoot();
		root.getChild(EntityModelPartNames.HEAD).addChild("cap_peak",
				ModelPartBuilder.create().uv(0, 32).cuboid(-4.0f, -6.0f, -7.0f, 8.0f, 1.0f, 3.0f), ModelTransform.NONE);
		ModelPartData body = root.getChild(EntityModelPartNames.BODY);
		body.addChild("belt", ModelPartBuilder.create().uv(0, 37).cuboid(-4.5f, 9.0f, -2.5f, 9.0f, 2.0f, 5.0f), ModelTransform.NONE);
		body.addChild("pouch", ModelPartBuilder.create().uv(30, 37).cuboid(2.0f, 10.0f, -3.5f, 2.0f, 3.0f, 1.0f), ModelTransform.NONE);
		ModelPartData arm = root.getChild(EntityModelPartNames.RIGHT_ARM);
		arm.addChild("spanner", ModelPartBuilder.create().uv(0, 45).cuboid(-1.5f, 8.5f, -8.0f, 1.0f, 1.0f, 7.0f), ModelTransform.NONE);
		arm.addChild("spanner_jaw", ModelPartBuilder.create().uv(18, 45).cuboid(-2.5f, 8.0f, -10.0f, 3.0f, 2.0f, 2.0f), ModelTransform.NONE);
		return TexturedModelData.of(data, 64, 64);
	}
}
