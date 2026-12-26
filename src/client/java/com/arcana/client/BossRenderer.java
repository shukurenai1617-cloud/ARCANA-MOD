package com.arcana.client;

import com.arcana.Arcana;
import com.arcana.ArcanaBoss;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class BossRenderer<T extends ArcanaBoss> extends MobRenderer<T, BossRenderState, EntityModel<BossRenderState>> {
    private final Identifier texture;

    public BossRenderer(EntityRendererProvider.Context context, EntityModel<BossRenderState> model, String name) {
        super(context, model, 0.7f);
        texture = Arcana.id("textures/entity/" + name + ".png");
    }

    @Override
    public BossRenderState createRenderState() {
        return new BossRenderState();
    }

    @Override
    public void extractRenderState(T boss, BossRenderState state, float partialTick) {
        super.extractRenderState(boss, state, partialTick);
        float age = boss.tickCount - boss.animStart + partialTick;
        boolean active = boss.animAttack >= 0 && age < ArcanaBoss.ATTACK_LENGTH;
        state.attack = active ? boss.animAttack : -1;
        state.struck = age >= ArcanaBoss.WINDUP;
        // ease in over half a second, ease out at the end
        state.attackProgress = active ? Math.max(0, Math.min(1, Math.min(age, ArcanaBoss.ATTACK_LENGTH - age) / 10f)) : 0;
    }

    @Override
    public Identifier getTextureLocation(BossRenderState state) {
        return texture;
    }
}
