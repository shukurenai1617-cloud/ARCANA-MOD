package com.arcana;

import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class VoidColossus extends Zombie {
    private final ServerBossEvent bar = new ServerBossEvent(Mth.createInsecureUUID(getRandom()),
            Component.translatable("entity.arcana.void_colossus"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);

    public VoidColossus(EntityType<? extends VoidColossus> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 700)
                .add(Attributes.ATTACK_DAMAGE, 18)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.SCALE, 3.0)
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

    /** Gravity slam: drags nearby players in and hurts them. */
    private void attack(ServerLevel world, LivingEntity target) {
        for (ServerPlayer p : world.players()) {
            if (p.isCreative() || p.isSpectator() || p.distanceTo(this) > 24) continue;
            Vec3 pull = position().subtract(p.position()).normalize().scale(1.4);
            p.setDeltaMovement(pull.x, 0.7, pull.z);
            p.syncVelocity = true;
            p.hurtServer(world, world.damageSources().indirectMagic(this, this), 7f);
        }
        world.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 3, getZ(), 300, 4, 3, 4, 0.4);
        WandItem.sound(world, position(), SoundEvents.ENDER_DRAGON_GROWL, 2f, 0.7f);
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
