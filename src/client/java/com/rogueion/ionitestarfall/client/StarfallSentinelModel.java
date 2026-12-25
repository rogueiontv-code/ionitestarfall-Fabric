package com.rogueion.ionitestarfall.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class StarfallSentinelModel extends EntityModel<StarfallSentinelRenderState> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;
	private final ModelPart shards;

	public StarfallSentinelModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.leftArm = root.getChild("left_arm");
		this.rightArm = root.getChild("right_arm");
		this.leftLeg = root.getChild("left_leg");
		this.rightLeg = root.getChild("right_leg");
		this.shards = root.getChild("shards");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create()
						.texOffs(48, 0).addBox(-10, -6, -5, 20, 14, 11)
						.texOffs(32, 45).addBox(-6, 8, -4, 12, 5, 8)
						.texOffs(0, 61).addBox(-3, -3, -6, 6, 6, 1)
						.texOffs(72, 45).addBox(-8, -13, 2, 3, 8, 3)
						.texOffs(98, 45).addBox(4, -11, 3, 3, 6, 3)
						.texOffs(84, 45).addBox(-2, -9, 5, 4, 7, 3),
				PartPose.offset(0, 0, 0));
		root.addOrReplaceChild("head", CubeListBuilder.create()
						.texOffs(56, 27).addBox(-4, -8, -4, 8, 8, 8),
				PartPose.offset(0, -6, -3));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create()
						.texOffs(0, 0).addBox(-3, -2, -3, 6, 21, 6)
						.texOffs(88, 27).addBox(-4, 19, -4, 8, 8, 8),
				PartPose.offset(13, -3, 0));
		root.addOrReplaceChild("right_arm", CubeListBuilder.create()
						.texOffs(24, 0).addBox(-3, -2, -3, 6, 21, 6)
						.texOffs(0, 45).addBox(-4, 19, -4, 8, 8, 8),
				PartPose.offset(-13, -3, 0));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create()
						.texOffs(0, 27).addBox(-3, 0, -3, 7, 11, 7),
				PartPose.offset(5, 13, 0));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create()
						.texOffs(28, 27).addBox(-4, 0, -3, 7, 11, 7),
				PartPose.offset(-5, 13, 0));
		root.addOrReplaceChild("shards", CubeListBuilder.create()
						.texOffs(14, 61).addBox(17, -8, -2, 3, 3, 3)
						.texOffs(110, 45).addBox(-21, -4, 0, 4, 4, 4)
						.texOffs(26, 61).addBox(-2, -12, 17, 3, 3, 3)
						.texOffs(38, 61).addBox(0, 2, -19, 2, 2, 2),
				PartPose.offset(0, 0, 0));
		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(StarfallSentinelRenderState state) {
		super.setupAnim(state);

		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;

		// Slow, heavy walk.
		float swing = Mth.cos(state.walkAnimationPos * 0.4F) * state.walkAnimationSpeed;
		leftLeg.xRot = swing;
		rightLeg.xRot = -swing;
		leftArm.xRot = -swing * 0.6F;
		rightArm.xRot = swing * 0.6F;

		// Two-handed overhead swing.
		if (state.attackProgress > 0.0F) {
			float raise = -2.4F * Mth.sin(state.attackProgress * Mth.PI);
			leftArm.xRot = raise;
			rightArm.xRot = raise;
		}

		shards.yRot = state.ageInTicks * 0.05F;
		shards.y = Mth.sin(state.ageInTicks * 0.1F);
	}
}
