package com.arcana;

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

public class VoidColossus extends ArcanaBoss {
    public VoidColossus(EntityType<? extends VoidColossus> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 700)
                .add(Attributes.ATTACK_DAMAGE, 18)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.SCALE, 3.0);
    }

    @Override
    protected int circleColor() {
        return MagicCircle.VIOLET;
    }

    @Override
    protected void strike(ServerLevel world, LivingEntity target, int which) {
        if (which == 0) pull(world);
        else if (which == 1) beam(world, target);
        else blink(world, target);
    }

    private void pull(ServerLevel world) {
        for (ServerPlayer p : world.players()) {
            if (p.isCreative() || p.isSpectator() || p.distanceTo(this) > 24) continue;
            Vec3 in = position().subtract(p.position()).normalize().scale(1.4);
            p.setDeltaMovement(in.x, 0.7, in.z);
            p.hurtMarked = true;
            p.hurtServer(world, world.damageSources().indirectMagic(this, this), 7f);
        }
        world.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 3, getZ(), 300, 4, 3, 4, 0.4);
        WandItem.sound(world, position(), SoundEvents.ENDER_DRAGON_GROWL, 2f, 0.7f);
    }

    private void beam(ServerLevel world, LivingEntity target) {
        Vec3 from = getEyePosition();
        Vec3 line = target.getBoundingBox().getCenter().subtract(from);
        for (double d = 0; d < 1; d += 0.02) {
            Vec3 p = from.add(line.scale(d));
            world.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y, p.z, 6, 0.2, 0.2, 0.2, 0.02);
            world.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        if (hasLineOfSight(target)) target.hurtServer(world, world.damageSources().indirectMagic(this, this), 16f);
        WandItem.sound(world, from, SoundEvents.ENDERMAN_TELEPORT, 3f, 0.4f);
    }

    /** Teleports beside the target and crushes everything close. */
    private void blink(ServerLevel world, LivingEntity target) {
        world.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 3, getZ(), 150, 1, 3, 1, 0.2);
        teleportTo(target.getX() + 4, target.getY(), target.getZ() + 4);
        world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1, getZ(), 2, 1, 0, 1, 0);
        for (ServerPlayer p : world.players()) {
            if (!p.isCreative() && !p.isSpectator() && p.distanceTo(this) < 6) {
                p.hurtServer(world, world.damageSources().mobAttack(this), 12f);
            }
        }
        WandItem.sound(world, position(), SoundEvents.ENDERMAN_TELEPORT, 2f, 0.6f);
    }
}
