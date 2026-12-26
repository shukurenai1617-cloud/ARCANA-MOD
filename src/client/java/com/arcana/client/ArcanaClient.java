package com.arcana.client;

import com.arcana.Arcana;
import com.arcana.TeleportNet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ZombieRenderer;

public class ArcanaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Vanilla zombie models, scaled up by each boss's SCALE attribute.
        EntityRendererRegistry.register(Arcana.INFERNO_LORD, ZombieRenderer::new);
        EntityRendererRegistry.register(Arcana.VOID_COLOSSUS, ZombieRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(TeleportNet.Open.TYPE, (payload, context) ->
                context.client().gui.setScreen(new TeleportScreen(payload.dimensions())));
    }
}
