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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class InfernoLord extends Zombie {
    private final ServerBossEvent bar = new ServerBossEvent(Mth.createInsecureUUID(getRandom()),
            Component.translatable("entity.arcana.inferno_lord"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);

    public InfernoLord(EntityType<? extends InfernoLord> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 400)
                .add(Attributes.ATTACK_DAMAGE, 12)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.SCALE, 2.4)
                .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0);
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    protected void customServerAiStep(ServerLevel world) {
        super.customServerAiStep(world);
        bar.setProgress(getHealth() / getMaxHealth());
        boolean enraged = getHealth() < getMaxHealth() / 2;
        LivingEntity target = getTarget();
        if (target != null && tickCount % (enraged ? 40 : 80) == 0) {
            attack(world, target);
        }
    }

    /** Fireball volley. */
    private void attack(ServerLevel world, LivingEntity target) {
        Vec3 start = getEyePosition();
        Vec3 aim = target.getBoundingBox().getCenter().subtract(start).normalize();
        for (int i = -1; i <= 1; i++) {
            Vec3 dir = aim.yRot(i * 0.25f);
            LargeFireball ball = new LargeFireball(world, this, dir, 1);
            ball.setPos(start.x + dir.x * 2, start.y, start.z + dir.z * 2);
            world.addFreshEntity(ball);
        }
        WandItem.sound(world, start, SoundEvents.BLAZE_SHOOT, 2f, 0.6f);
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
