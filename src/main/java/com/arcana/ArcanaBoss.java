package com.arcana;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Shared boss brain: warn with an animation, then strike a second later. */
public abstract class ArcanaBoss extends Monster {
    public static final int WINDUP = 20;
    public static final int ATTACK_LENGTH = 40;
    private static final byte FIRST_EVENT = 100;

    /** Client side: which attack is animating (0-2) and when it began. */
    public int animAttack = -1;
    public int animStart;

    private final ServerBossEvent bar;
    private int attack = -1;
    private int attackTicks;
    private int rest = 60;
    private int next;

    protected ArcanaBoss(EntityType<? extends ArcanaBoss> type, Level level, BossEvent.BossBarColor color) {
        super(type, level);
        bar = new ServerBossEvent(Mth.createInsecureUUID(getRandom()), Component.translatable(type.getDescriptionId()),
                color, BossEvent.BossBarOverlay.NOTCHED_10);
    }

    /** Called once, when the windup animation reaches the hit. */
    protected abstract void strike(ServerLevel world, LivingEntity target, int which);

    protected abstract int circleColor();

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep(ServerLevel world) {
        super.customServerAiStep(world);
        bar.setProgress(getHealth() / getMaxHealth());
        LivingEntity target = getTarget();
        if (attack >= 0) {
            getNavigation().stop();
            if (attackTicks < WINDUP && attackTicks % 4 == 0) {
                MagicCircle.draw(world, position().add(0, 0.15, 0), 4, circleColor(), 8, attackTicks * 0.1);
            }
            if (++attackTicks == WINDUP && target != null && target.isAlive()) strike(world, target, attack);
            if (attackTicks >= ATTACK_LENGTH) {
                attack = -1;
                rest = getHealth() < getMaxHealth() / 2 ? 20 : 60; // enraged
            }
        } else if (target != null && --rest <= 0) {
            attack = next;
            next = (next + 1) % 3;
            attackTicks = 0;
            world.broadcastEntityEvent(this, (byte) (FIRST_EVENT + attack));
            WandItem.sound(world, position(), SoundEvents.BEACON_ACTIVATE, 2f, 0.5f);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id >= FIRST_EVENT && id < FIRST_EVENT + 3) {
            animAttack = id - FIRST_EVENT;
            animStart = tickCount;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }
}
