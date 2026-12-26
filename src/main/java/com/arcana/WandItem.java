package com.arcana;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class WandItem extends Item {
    public enum Kind { FIREBALL, BEAM, TELEPORT, MOVEMENT, CATACLYSM }

    private final Kind kind;

    public WandItem(Properties props, Kind kind) {
        super(props);
        this.kind = kind;
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
        if (!(level instanceof ServerLevel world) || !(user instanceof ServerPlayer player)) {
            return InteractionResult.SUCCESS;
        }
        int cooldown = switch (kind) {
            case FIREBALL -> fireball(world, player);
            case BEAM -> beam(world, player);
            case TELEPORT -> { TeleportNet.open(player); yield 10; }
            case MOVEMENT -> move(world, player);
            case CATACLYSM -> Cataclysm.cast(world, player) ? 1200 : 20;
        };
        if (kind != Kind.TELEPORT) {
            int color = switch (kind) {
                case FIREBALL -> MagicCircle.ORANGE;
                case BEAM -> MagicCircle.CYAN;
                case MOVEMENT -> MagicCircle.GREEN;
                default -> MagicCircle.GOLD;
            };
            MagicCircle.draw(world, player.position().add(0, 0.1, 0), 1.8, color, 6, player.tickCount * 0.1);
        }
        player.getCooldowns().addCooldown(stack, cooldown);
        return InteractionResult.SUCCESS;
    }

    static void sound(ServerLevel world, Vec3 at, SoundEvent sound, float volume, float pitch) {
        world.playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    private int fireball(ServerLevel world, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        LargeFireball ball = new LargeFireball(world, player, look.scale(1.5), Arcana.BREAK_BLOCKS ? 3 : 0);
        Vec3 start = player.getEyePosition().add(look.scale(1.8));
        ball.setPos(start.x, start.y, start.z);
        world.addFreshEntity(ball);
        sound(world, start, SoundEvents.BLAZE_SHOOT, 1.0f, 0.8f);
        return 15;
    }

    private int beam(ServerLevel world, ServerPlayer player) {
        Vec3 from = player.getEyePosition();
        Vec3 to = player.pick(48, 0f, false).getLocation();
        Vec3 line = to.subtract(from);
        double length = line.length();
        Vec3 dir = line.normalize();
        for (double d = 1.5; d < length; d += 0.4) {
            Vec3 p = from.add(dir.scale(d));
            world.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
            world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 2, 0.12, 0.12, 0.12, 0.01);
        }
        world.sendParticles(ParticleTypes.EXPLOSION, to.x, to.y, to.z, 3, 0.4, 0.4, 0.4, 0.0);
        for (LivingEntity target : world.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.5),
                e -> e != player && e.isAlive())) {
            Vec3 center = target.getBoundingBox().getCenter();
            double along = Math.max(0, Math.min(length, center.subtract(from).dot(dir)));
            if (center.distanceTo(from.add(dir.scale(along))) <= 0.8 + target.getBbWidth() / 2) {
                target.hurtServer(world, world.damageSources().indirectMagic(player, player), 14.0f);
            }
        }
        sound(world, from, SoundEvents.BEACON_ACTIVATE, 1.0f, 1.8f);
        return 20;
    }

    /** Right-click: dash where you look. Sneak + right-click: huge leap. */
    private int move(ServerLevel world, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 push = player.isShiftKeyDown()
                ? new Vec3(look.x * 0.6, 2.2, look.z * 0.6)
                : look.scale(2.6).add(0, 0.25, 0);
        player.setDeltaMovement(push);
        player.hurtMarked = true;
        player.resetFallDistance();
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120, 0));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 2));
        world.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(), 40, 0.5, 0.5, 0.5, 0.15);
        sound(world, player.position(), SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.0f, 0.7f);
        return 20;
    }
}
