package com.arcana.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BossRenderState extends LivingEntityRenderState {
    public int attack = -1;
    public float attackProgress;
    public boolean struck;
}
