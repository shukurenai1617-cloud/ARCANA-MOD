package com.arcana;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public class SummonItem extends Item {
    private final Supplier<? extends EntityType<? extends Mob>> type;

    public SummonItem(Properties props, Supplier<? extends EntityType<? extends Mob>> type) {
        super(props);
        this.type = type;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel world)) return InteractionResult.SUCCESS;
        Mob boss = type.get().create(world, EntitySpawnReason.TRIGGERED);
        if (boss == null) return InteractionResult.FAIL;
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize().scale(8);
        boss.snapTo(player.getX() + flat.x, player.getY() + 1, player.getZ() + flat.z);
        boss.setPersistenceRequired();
        world.addFreshEntity(boss);
        WandItem.sound(world, boss.position(), SoundEvents.WITHER_SPAWN, 3f, 0.7f);
        if (!player.isCreative()) player.getItemInHand(hand).shrink(1);
        return InteractionResult.SUCCESS;
    }
}
