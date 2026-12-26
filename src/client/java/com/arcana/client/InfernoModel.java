package com.arcana.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class InfernoModel extends EntityModel<BossRenderState> {
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart armL;
    private final ModelPart armR;
    private final ModelPart legL;
    private final ModelPart legR;
    private final ModelPart orbit;

    private final ModelPart pupil0;
    private final ModelPart pupil1;

    public InfernoModel(ModelPart root) {
        super(root);
        body = root.getChild("body");
        head = root.getChild("head");
        armL = root.getChild("arm_l");
        armR = root.getChild("arm_r");
        legL = root.getChild("leg_l");
        legR = root.getChild("leg_r");
        orbit = root.getChild("orbit");
        pupil0 = head.getChild("pupil0");
        pupil1 = head.getChild("pupil1");
    }

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();
        PartDefinition body = parts.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6f, -6f, -3f, 12f, 11f, 6f).texOffs(36, 0).addBox(-4f, 5f, -2f, 8f, 4f, 4f).texOffs(60, 0).addBox(-2f, -3f, -4f, 4f, 5f, 1f),
                PartPose.offset(0f, 4f, 0f));
        PartDefinition head = parts.addOrReplaceChild("head", CubeListBuilder.create().texOffs(70, 0).addBox(-4f, -8f, -4f, 8f, 8f, 8f),
                PartPose.offset(0f, -2f, 0f));
        PartDefinition horn_l = head.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(102, 0).addBox(0f, -1f, -1f, 5f, 2f, 2f).texOffs(116, 0).addBox(3f, -6f, -1f, 2f, 5f, 2f),
                PartPose.offset(4f, -6f, 0f));
        PartDefinition horn_r = head.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(0, 17).addBox(-5f, -1f, -1f, 5f, 2f, 2f).texOffs(14, 17).addBox(-5f, -6f, -1f, 2f, 5f, 2f),
                PartPose.offset(-4f, -6f, 0f));
        PartDefinition arm_l = parts.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(22, 17).addBox(-1f, -3f, -3f, 6f, 7f, 6f).texOffs(46, 17).addBox(0f, 4f, -2f, 4f, 8f, 4f).texOffs(62, 17).addBox(-1f, 12f, -3f, 6f, 6f, 6f),
                PartPose.offset(8f, 0f, 0f));
        PartDefinition arm_r = parts.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(86, 17).addBox(-5f, -3f, -3f, 6f, 7f, 6f).texOffs(110, 17).addBox(-4f, 4f, -2f, 4f, 8f, 4f).texOffs(0, 30).addBox(-5f, 12f, -3f, 6f, 6f, 6f),
                PartPose.offset(-8f, 0f, 0f));
        PartDefinition leg_l = parts.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(24, 30).addBox(-2f, 0f, -2f, 5f, 11f, 5f),
                PartPose.offset(3f, 13f, 0f));
        PartDefinition leg_r = parts.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(44, 30).addBox(-3f, 0f, -2f, 5f, 11f, 5f),
                PartPose.offset(-3f, 13f, 0f));
        PartDefinition orbit = parts.addOrReplaceChild("orbit", CubeListBuilder.create().texOffs(64, 30).addBox(-14f, -1f, -1f, 3f, 3f, 3f).texOffs(76, 30).addBox(11f, -1f, -1f, 3f, 3f, 3f).texOffs(88, 30).addBox(-1f, -1f, 11f, 3f, 3f, 3f),
                PartPose.offset(0f, -4f, 0f));
        head.addOrReplaceChild("pupil0", CubeListBuilder.create().texOffs(0, 120).addBox(-0.5f, -0.5f, -0.5f, 1f, 1f, 1f),
                PartPose.offset(-2f, -5f, -3.8f));
        head.addOrReplaceChild("pupil1", CubeListBuilder.create().texOffs(0, 120).addBox(-0.5f, -0.5f, -0.5f, 1f, 1f, 1f),
                PartPose.offset(2f, -5f, -3.8f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(BossRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float walk = state.walkAnimationPos * 0.6f;
        float speed = state.walkAnimationSpeed;
        legL.xRot = Mth.cos(walk) * speed;
        legR.xRot = -legL.xRot;
        armL.xRot = -legL.xRot * 0.8f;
        armR.xRot = -legR.xRot * 0.8f;
        armL.zRot = -0.1f - Mth.sin(t * 0.07f) * 0.08f;
        armR.zRot = -armL.zRot;
        body.y += Mth.sin(t * 0.1f) * 0.5f;
        orbit.yRot = t * 0.15f;
        float p = state.attackProgress;
        if (state.attack == 0) {          // volley: arms thrust forward
            armL.xRot = -1.6f * p;
            armR.xRot = -1.6f * p;
        } else if (state.attack == 1) {   // slam: raise high, then smash
            float lift = state.struck ? -0.4f : -2.9f;
            armL.xRot = lift * p;
            armR.xRot = lift * p;
            body.xRot = state.struck ? 0.5f * p : -0.2f * p;
        } else if (state.attack == 2) {   // meteors: arms to the sky
            armL.zRot = -2.6f * p;
            armR.zRot = 2.6f * p;
            head.xRot = -0.7f * p;
            orbit.yRot = t * 0.6f;
        }
        // eyes dart around, and lock forward while attacking
        float calm = 1f - state.attackProgress;
        float lookX = Mth.sin(t * 0.09f) * Mth.sin(t * 0.023f) * 0.5f * calm;
        float lookY = Mth.sin(t * 0.057f) * 0.4f * calm;
        pupil0.x += lookX;
        pupil0.y += lookY;
        pupil1.x += lookX;
        pupil1.y += lookY;
    }
}
