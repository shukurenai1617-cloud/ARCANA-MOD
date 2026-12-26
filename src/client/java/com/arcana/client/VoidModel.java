package com.arcana.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class VoidModel extends EntityModel<BossRenderState> {
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart crown;
    private final ModelPart armL;
    private final ModelPart armR;
    private final ModelPart tail;
    private final ModelPart orbit;

    private final ModelPart pupil0;

    public VoidModel(ModelPart root) {
        super(root);
        body = root.getChild("body");
        head = root.getChild("head");
        crown = root.getChild("head").getChild("crown");
        armL = root.getChild("arm_l");
        armR = root.getChild("arm_r");
        tail = root.getChild("tail");
        orbit = root.getChild("orbit");
        pupil0 = head.getChild("pupil0");
    }

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();
        PartDefinition body = parts.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7f, -7f, -4f, 14f, 8f, 8f).texOffs(44, 0).addBox(-4f, 1f, -3f, 8f, 6f, 6f).texOffs(72, 0).addBox(-2f, -5f, -5f, 4f, 4f, 1f),
                PartPose.offset(0f, 4f, 0f));
        PartDefinition head = parts.addOrReplaceChild("head", CubeListBuilder.create().texOffs(82, 0).addBox(-5f, -9f, -4f, 10f, 9f, 8f),
                PartPose.offset(0f, -4f, 0f));
        PartDefinition crown = head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(118, 0).addBox(-7f, -3f, -1f, 2f, 6f, 2f).texOffs(0, 17).addBox(5f, -3f, -1f, 2f, 6f, 2f).texOffs(8, 17).addBox(-1f, -5f, -1f, 2f, 4f, 2f),
                PartPose.offset(0f, -10f, 0f));
        PartDefinition arm_l = parts.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(16, 17).addBox(0f, -3f, -3f, 5f, 5f, 6f).texOffs(38, 17).addBox(0f, 6f, -3f, 6f, 9f, 6f).texOffs(62, 17).addBox(1f, 15f, -2f, 2f, 4f, 4f),
                PartPose.offset(12f, -1f, 0f));
        PartDefinition arm_r = parts.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(74, 17).addBox(-5f, -3f, -3f, 5f, 5f, 6f).texOffs(96, 17).addBox(-6f, 6f, -3f, 6f, 9f, 6f).texOffs(0, 32).addBox(-3f, 15f, -2f, 2f, 4f, 4f),
                PartPose.offset(-12f, -1f, 0f));
        PartDefinition tail = parts.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 32).addBox(-3f, 0f, -2f, 6f, 4f, 4f).texOffs(32, 32).addBox(-2f, 5f, -1f, 4f, 3f, 3f).texOffs(46, 32).addBox(-1f, 9f, -1f, 2f, 2f, 2f),
                PartPose.offset(0f, 12f, 0f));
        PartDefinition orbit = parts.addOrReplaceChild("orbit", CubeListBuilder.create().texOffs(54, 32).addBox(-18f, -2f, -2f, 4f, 4f, 4f).texOffs(70, 32).addBox(14f, -2f, -2f, 4f, 4f, 4f).texOffs(86, 32).addBox(-2f, -2f, 14f, 4f, 4f, 4f).texOffs(102, 32).addBox(-2f, -2f, -18f, 4f, 4f, 4f),
                PartPose.offset(0f, 2f, 0f));
        head.addOrReplaceChild("pupil0", CubeListBuilder.create().texOffs(0, 120).addBox(-1.0f, -1.5f, -0.5f, 2f, 3f, 1f),
                PartPose.offset(0f, -4.5f, -3.8f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(BossRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float speed = state.walkAnimationSpeed;
        float bob = Mth.sin(t * 0.08f) * 1.5f;
        body.y += bob;
        head.y += bob;
        body.xRot = speed * 0.3f;
        tail.y += bob;
        tail.xRot = 0.2f + speed * 0.8f + Mth.sin(t * 0.1f) * 0.15f;
        armL.y += Mth.sin(t * 0.08f + 1.5f) * 2f;
        armR.y += Mth.sin(t * 0.08f + 3.0f) * 2f;
        orbit.yRot = t * 0.05f;
        crown.yRot = Mth.sin(t * 0.05f) * 0.3f;
        float p = state.attackProgress;
        if (state.attack == 0) {          // pull: arms spread, shards spin up
            armL.zRot = -1.5f * p;
            armR.zRot = 1.5f * p;
            orbit.yRot = t * (state.struck ? 0.9f : 0.4f);
        } else if (state.attack == 1) {   // beam: hands forward, head charges
            armL.xRot = -1.5f * p;
            armR.xRot = -1.5f * p;
            head.z -= 3f * p;
        } else if (state.attack == 2) {   // blink: fold inward, then burst
            float fold = state.struck ? -1.0f : 0.8f;
            armL.zRot = fold * p;
            armR.zRot = -fold * p;
            body.yRot = p * 3.14f;
        }
        // eyes dart around, and lock forward while attacking
        float calm = 1f - state.attackProgress;
        float lookX = Mth.sin(t * 0.09f) * Mth.sin(t * 0.023f) * 1.8f * calm;
        float lookY = Mth.sin(t * 0.057f) * 0.9f * calm;
        pupil0.x += lookX;
        pupil0.y += lookY;
    }
}
