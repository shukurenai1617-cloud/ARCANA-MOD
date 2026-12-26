package com.arcana;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class TeleportNet {
    /** Server to client: open the menu with the list of dimensions. */
    public record Open(List<String> dimensions) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(Arcana.id("open_teleport"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Open::dimensions, Open::new);

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    /** Client to server: go there. y is ignored when autoY is true. */
    public record Go(String dimension, int x, int y, int z, boolean autoY) implements CustomPacketPayload {
        public static final Type<Go> TYPE = new Type<>(Arcana.id("teleport"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Go> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Go::dimension,
                ByteBufCodecs.VAR_INT, Go::x,
                ByteBufCodecs.VAR_INT, Go::y,
                ByteBufCodecs.VAR_INT, Go::z,
                ByteBufCodecs.BOOL, Go::autoY,
                Go::new);

        @Override
        public Type<Go> type() {
            return TYPE;
        }
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(Open.TYPE, Open.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Go.TYPE, Go.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Go.TYPE, (go, context) -> teleport(context.player(), go));
    }

    static void open(ServerPlayer player) {
        List<String> names = new ArrayList<>();
        for (ServerLevel level : player.level().getServer().getAllLevels()) {
            names.add(level.dimension().identifier().toString());
        }
        ServerPlayNetworking.send(player, new Open(names));
    }

    private static void teleport(ServerPlayer player, Go go) {
        // Never trust the client: they must really be holding the wand.
        if (!player.getItemInHand(InteractionHand.MAIN_HAND).is(Arcana.TELEPORT_WAND)
                && !player.getItemInHand(InteractionHand.OFF_HAND).is(Arcana.TELEPORT_WAND)) return;
        Identifier id = Identifier.tryParse(go.dimension());
        if (id == null) return;
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);
        ServerLevel world = player.level().getServer().getLevel(key);
        if (world == null) return;

        var border = world.getWorldBorder();
        int x = (int) Math.max(border.getMinX() + 1, Math.min(border.getMaxX() - 2, go.x()));
        int z = (int) Math.max(border.getMinZ() + 1, Math.min(border.getMaxZ() - 2, go.z()));
        world.getChunk(x >> 4, z >> 4);
        int y = go.autoY() ? findGround(world, x, z)
                : Math.max(world.getMinY() + 1, Math.min(world.getMaxY() - 2, go.y()));

        player.stopRiding();
        player.teleportTo(world, x + 0.5, y, z + 0.5, Set.of(), player.getYRot(), player.getXRot(), false);
        player.resetFallDistance();
        MagicCircle.draw(world, player.position().add(0, 0.1, 0), 2.5, MagicCircle.VIOLET, 8, 0);
        world.sendParticles(ParticleTypes.REVERSE_PORTAL, x + 0.5, y + 1, z + 0.5, 120, 0.5, 1, 0.5, 0.2);
        WandItem.sound(world, player.position(), SoundEvents.ENDERMAN_TELEPORT, 1f, 1f);
        player.sendOverlayMessage(Component.literal("Teleported to " + x + " " + y + " " + z));
    }

    private static boolean safe(ServerLevel world, BlockPos feet) {
        return world.getBlockState(feet.below()).blocksMotion()
                && world.getBlockState(feet.below()).getFluidState().isEmpty()
                && world.getBlockState(feet).isAir()
                && world.getBlockState(feet.above()).isAir();
    }

    private static int findGround(ServerLevel world, int x, int z) {
        if (world.dimensionType().hasCeiling()) { // Nether: search under the roof
            int top = world.getMinY() + world.dimensionType().logicalHeight() - 3;
            for (int y = top; y > world.getMinY() + 1; y--) {
                if (safe(world, new BlockPos(x, y, z))) return y;
            }
            return platform(world, x, 70, z);
        }
        int y = world.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        if (y <= world.getMinY()) return platform(world, x, 70, z); // void, e.g. the End
        if (!world.getBlockState(new BlockPos(x, y - 1, z)).getFluidState().isEmpty()) {
            return platform(world, x, y + 1, z); // over water or lava
        }
        return y;
    }

    /** Builds a small obsidian pad with breathing room so nobody arrives in lava or the void. */
    private static int platform(ServerLevel world, int x, int y, int z) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                world.setBlockAndUpdate(new BlockPos(x + dx, y - 1, z + dz), Blocks.OBSIDIAN.defaultBlockState());
                for (int dy = 0; dy < 3; dy++) {
                    world.setBlockAndUpdate(new BlockPos(x + dx, y + dy, z + dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
        return y;
    }
}
