package com.arcana.client;

import com.arcana.Arcana;
import com.arcana.TeleportNet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import com.arcana.InfernoLord;
import com.arcana.VoidColossus;

public class ArcanaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLayerLocation inferno = new ModelLayerLocation(Arcana.id("inferno_lord"), "main");
        ModelLayerLocation colossus = new ModelLayerLocation(Arcana.id("void_colossus"), "main");
        ModelLayerRegistry.registerModelLayer(inferno, InfernoModel::layer);
        ModelLayerRegistry.registerModelLayer(colossus, VoidModel::layer);
        EntityRendererRegistry.register(Arcana.INFERNO_LORD, context ->
                new BossRenderer<InfernoLord>(context, new InfernoModel(context.bakeLayer(inferno)), "inferno_lord"));
        EntityRendererRegistry.register(Arcana.VOID_COLOSSUS, context ->
                new BossRenderer<VoidColossus>(context, new VoidModel(context.bakeLayer(colossus)), "void_colossus"));
        ClientPlayNetworking.registerGlobalReceiver(TeleportNet.Open.TYPE, (payload, context) ->
                context.client().gui.setScreen(new TeleportScreen(payload.dimensions())));
    }
}
