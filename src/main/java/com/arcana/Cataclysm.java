package com.arcana;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** The game-breaking spell: 4s of warning rings, a pillar from the sky, then expanding blasts. */
public final class Cataclysm {
    private static final double RADIUS = 32;
    private static final List<Cast> ACTIVE = new ArrayList<>();

    private static final class Cast {
        final ServerLevel world;
        final ServerPlayer caster;
        final Vec3 center;
        int age;

        Cast(ServerLevel world, ServerPlayer caster, Vec3 center) {
            this.world = world;
            this.caster = caster;
            this.center = center;
        }
    }

    public static boolean cast(ServerLevel world, ServerPlayer player) {
        HitResult hit = player.pick(120, 0f, false);
        if (hit.getType() == HitResult.Type.MISS) {
            player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Aim at the ground!"));
            return false;
        }
        ACTIVE.add(new Cast(world, player, hit.getLocation()));
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 300, 4));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0));
        WandItem.sound(world, hit.getLocation(), SoundEvents.WITHER_SPAWN, 8f, 0.5f);
        return true;
    }

    public static void clear() {
        ACTIVE.clear();
    }

    public static void tick() {
        ACTIVE.removeIf(c -> {
            step(c);
            return ++c.age > 160;
        });
    }

    private static void ring(Cast c, net.minecraft.core.particles.ParticleOptions type, double radius, double height, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points + c.age * 0.05;
            c.world.sendParticles(type, c.center.x + Math.cos(a) * radius, c.center.y + height,
                    c.center.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    private static void step(Cast c) {
        ServerLevel w = c.world;
        Vec3 o = c.center;
        int t = c.age;
        if (t <= 140 && t % 4 == 0) { // stacked spell circles, counter-rotating
            MagicCircle.draw(w, o.add(0, 0.2, 0), 18, MagicCircle.CRIMSON, 8, t * 0.03);
            MagicCircle.draw(w, o.add(0, 25, 0), 12, MagicCircle.GOLD, 6, -t * 0.05);
            MagicCircle.draw(w, o.add(0, 40, 0), 8, MagicCircle.VIOLET, 5, t * 0.08);
        }
        if (t < 80) { // charge up
            if (t % 2 == 0) {
                ring(c, ParticleTypes.SOUL_FIRE_FLAME, RADIUS * (1 - t / 90.0), 0.3, 90);
                ring(c, ParticleTypes.END_ROD, 14, 45, 60);
                ring(c, ParticleTypes.REVERSE_PORTAL, 8, 30, 40);
                w.sendParticles(ParticleTypes.REVERSE_PORTAL, o.x, o.y + 2, o.z, 80, 3, 3, 3, 0.3);
            }
            if (t % 20 == 0) WandItem.sound(w, o, SoundEvents.BEACON_ACTIVATE, 8f, 0.5f + t / 80f);
        } else if (t < 100) { // pillar from the sky
            for (int y = 0; y < 60; y += 2) {
                w.sendParticles(ParticleTypes.END_ROD, o.x, o.y + y, o.z, 8, 1.2, 1, 1.2, 0.02);
                w.sendParticles(ParticleTypes.FLAME, o.x, o.y + y, o.z, 8, 2, 1, 2, 0.05);
            }
            if (t % 5 == 0) lightning(w, o);
        } else if (t == 100) { // impact
            boom(c, o, 14f);
            w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, o.x, o.y + 4, o.z, 20, 8, 4, 8, 0);
            WandItem.sound(w, o, SoundEvents.ENDER_DRAGON_GROWL, 10f, 0.5f);
            for (LivingEntity e : w.getEntitiesOfClass(LivingEntity.class, new AABB(o, o).inflate(RADIUS),
                    e -> e != c.caster && e.isAlive())) {
                e.hurtServer(w, w.damageSources().indirectMagic(c.caster, c.caster), 150f);
            }
        } else if (t <= 140 && t % 8 == 0) { // shockwaves
            double r = (t - 100) * 0.7;
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2 * i / 6 + t;
                Vec3 p = o.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                boom(c, p, 5f);
                lightning(w, p);
            }
            ring(c, ParticleTypes.EXPLOSION, r + 3, 1, 48);
        } else if (t > 140 && t % 2 == 0) { // aftermath
            w.sendParticles(ParticleTypes.LARGE_SMOKE, o.x, o.y + 6, o.z, 150, 10, 6, 10, 0.05);
        }
    }

    private static void boom(Cast c, Vec3 p, float power) {
        c.world.explode(c.caster, p.x, p.y, p.z, power, Arcana.BREAK_BLOCKS,
                Arcana.BREAK_BLOCKS ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
    }

    private static void lightning(ServerLevel w, Vec3 p) {
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(w, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return;
        bolt.snapTo(p.x, p.y, p.z);
        bolt.setVisualOnly(true);
        w.addFreshEntity(bolt);
    }
}
