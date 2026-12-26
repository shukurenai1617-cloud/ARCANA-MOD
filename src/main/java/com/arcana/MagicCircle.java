package com.arcana;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Flat, rotating spell circles drawn with coloured dust: two rings and a star. */
public final class MagicCircle {
    public static final int GOLD = 0xFFC845, CRIMSON = 0xFF2244, CYAN = 0x35E0FF,
            VIOLET = 0xB060FF, GREEN = 0x55FF99, ORANGE = 0xFF7A18;

    public static void draw(ServerLevel world, Vec3 at, double radius, int color, int points, double spin) {
        DustParticleOptions dust = new DustParticleOptions(color, radius > 6 ? 2.5f : 0.8f);
        double gap = radius > 6 ? 0.9 : 0.25;
        ring(world, dust, at, radius, gap);
        ring(world, dust, at, radius * 0.82, gap);
        // a star: join every second or third corner
        int step = points > 6 ? 3 : 2;
        for (int i = 0; i < points; i++) {
            Vec3 a = corner(at, radius * 0.82, spin + Math.PI * 2 * i / points);
            Vec3 b = corner(at, radius * 0.82, spin + Math.PI * 2 * (i + step) / points);
            int n = (int) (a.distanceTo(b) / gap) + 1;
            for (int k = 0; k < n; k++) dot(world, dust, a.lerp(b, (double) k / n));
            ring(world, dust, corner(at, radius * 0.91, spin - Math.PI * 2 * i / points), radius * 0.07, gap);
        }
    }

    private static Vec3 corner(Vec3 c, double r, double angle) {
        return c.add(Math.cos(angle) * r, 0, Math.sin(angle) * r);
    }

    private static void ring(ServerLevel world, DustParticleOptions dust, Vec3 c, double r, double gap) {
        int n = Math.max(6, (int) (Math.PI * 2 * r / gap));
        for (int i = 0; i < n; i++) dot(world, dust, corner(c, r, Math.PI * 2 * i / n));
    }

    private static void dot(ServerLevel world, DustParticleOptions dust, Vec3 p) {
        // the two "true" flags keep far-away circles visible
        world.sendParticles(dust, true, true, p.x, p.y, p.z, 1, 0, 0, 0, 0);
    }
}
