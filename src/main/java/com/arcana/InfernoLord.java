package com.arcana;

import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class InfernoLord extends ArcanaBoss {
    public InfernoLord(EntityType<? extends InfernoLord> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400)
                .add(Attributes.ATTACK_DAMAGE, 12)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.SCALE, 2.4);
    }

    @Override
    protected int circleColor() {
        return MagicCircle.ORANGE;
    }

    @Override
    protected void strike(ServerLevel world, LivingEntity target, int which) {
        if (which == 0) volley(world, target);
        else if (which == 1) slam(world);
        else meteors(world, target);
    }

    private void fireball(ServerLevel world, Vec3 from, Vec3 dir) {
        LargeFireball ball = new LargeFireball(world, this, dir, 1);
        ball.setPos(from.x, from.y, from.z);
        world.addFreshEntity(ball);
    }

    private void volley(ServerLevel world, LivingEntity target) {
        Vec3 start = getEyePosition();
        Vec3 aim = target.getBoundingBox().getCenter().subtract(start).normalize();
        for (int i = -2; i <= 2; i++) {
            Vec3 dir = aim.yRot(i * 0.2f);
            fireball(world, start.add(dir.scale(2)), dir);
        }
        WandItem.sound(world, start, SoundEvents.BLAZE_SHOOT, 2f, 0.6f);
    }

    /** Fists hit the ground: a ring of fire throws players back. */
    private void slam(ServerLevel world) {
        for (int r = 2; r <= 10; r += 2) {
            for (int i = 0; i < r * 8; i++) {
                double a = Math.PI * 2 * i / (r * 8);
                world.sendParticles(ParticleTypes.FLAME, getX() + Math.cos(a) * r, getY() + 0.2,
                        getZ() + Math.sin(a) * r, 2, 0.1, 0.2, 0.1, 0.02);
            }
        }
        for (ServerPlayer p : world.players()) {
            if (p.isCreative() || p.isSpectator() || p.distanceTo(this) > 11) continue;
            Vec3 away = p.position().subtract(position()).normalize().scale(1.5);
            p.setDeltaMovement(away.x, 0.9, away.z);
            p.hurtMarked = true;
            p.igniteForSeconds(5);
            p.hurtServer(world, world.damageSources().mobAttack(this), 10f);
        }
        WandItem.sound(world, position(), SoundEvents.WITHER_SPAWN, 1.5f, 1.4f);
    }

    private void meteors(ServerLevel world, LivingEntity target) {
        for (int i = 0; i < 8; i++) {
            Vec3 from = target.position().add(getRandom().nextInt(13) - 6, 18 + i, getRandom().nextInt(13) - 6);
            fireball(world, from, new Vec3(0, -1, 0));
        }
        WandItem.sound(world, target.position(), SoundEvents.BLAZE_SHOOT, 3f, 0.4f);
    }
}
