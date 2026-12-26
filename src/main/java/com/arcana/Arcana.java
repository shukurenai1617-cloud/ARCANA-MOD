package com.arcana;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class Arcana implements ModInitializer {
    public static final String ID = "arcana";
    /** Set to false to stop the Cataclysm and fireballs from destroying blocks. */
    public static final boolean BREAK_BLOCKS = true;

    private static final List<Item> ITEMS = new ArrayList<>();

    public static EntityType<InfernoLord> INFERNO_LORD;
    public static EntityType<VoidColossus> VOID_COLOSSUS;
    public static Item TELEPORT_WAND;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitialize() {
        INFERNO_LORD = entity("inferno_lord", EntityType.Builder.<InfernoLord>of(InfernoLord::new, MobCategory.MONSTER)
                .sized(1.25f, 2.15f).eyeHeight(1.88f).fireImmune().clientTrackingRange(10));
        VOID_COLOSSUS = entity("void_colossus", EntityType.Builder.<VoidColossus>of(VoidColossus::new, MobCategory.MONSTER)
                .sized(1.5f, 2.32f).eyeHeight(2.03f).fireImmune().clientTrackingRange(10));
        FabricDefaultAttributeRegistry.register(INFERNO_LORD, InfernoLord.attributes());
        FabricDefaultAttributeRegistry.register(VOID_COLOSSUS, VoidColossus.attributes());

        item("fireball_wand", p -> new WandItem(p, WandItem.Kind.FIREBALL));
        item("beam_wand", p -> new WandItem(p, WandItem.Kind.BEAM));
        TELEPORT_WAND = item("teleport_wand", p -> new WandItem(p, WandItem.Kind.TELEPORT));
        item("movement_wand", p -> new WandItem(p, WandItem.Kind.MOVEMENT));
        item("cataclysm_staff", p -> new WandItem(p, WandItem.Kind.CATACLYSM));
        item("inferno_sigil", p -> new SummonItem(p, () -> INFERNO_LORD));
        item("void_heart", p -> new SummonItem(p, () -> VOID_COLOSSUS));

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("tab"), FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.arcana"))
                .icon(() -> new ItemStack(ITEMS.get(4)))
                .displayItems((params, output) -> ITEMS.forEach(output::accept))
                .build());

        TeleportNet.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> Cataclysm.tick());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Cataclysm.clear());
    }

    private static Item item(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        Item made = factory.apply(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.EPIC));
        Registry.register(BuiltInRegistries.ITEM, key, made);
        ITEMS.add(made);
        return made;
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> entity(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }
}
