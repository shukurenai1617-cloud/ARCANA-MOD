package com.arcana.client;

import com.arcana.TeleportNet;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Pick a dimension, then pick the spot: click the area map or type coordinates. */
public class TeleportScreen extends Screen {
    private static final int[] RANGES = {500, 5000, 50000};
    private final List<String> dimensions;
    private int dimension = 0;
    private int range = 1;
    private EditBox x, y, z;

    public TeleportScreen(List<String> dimensions) {
        super(Component.literal("Teleport Wand"));
        this.dimensions = dimensions;
    }

    @Override
    protected void init() {
        int left = width / 2 - 155;
        int top = height / 2 - 80;

        addRenderableWidget(Button.builder(label(), b -> {
            dimension = (dimension + 1) % dimensions.size();
            b.setMessage(label());
        }).bounds(left, top, 310, 20).build());

        x = box(left + 20, top + 30, "X", minecraft.player.getBlockX() + "");
        y = box(left + 20, top + 55, "Y", "");
        z = box(left + 20, top + 80, "Z", minecraft.player.getBlockZ() + "");

        addRenderableWidget(Button.builder(Component.literal("Range: " + RANGES[range]), b -> {
            range = (range + 1) % RANGES.length;
            b.setMessage(Component.literal("Range: " + RANGES[range]));
        }).bounds(left, top + 105, 130, 20).build());

        // 5x5 area map centred on 0,0. Top row is north (negative Z).
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                int dx = col - 2, dz = row - 2;
                String text = dx == 0 && dz == 0 ? "0" : (dz < 0 ? "N" : dz > 0 ? "S" : "") + (dx < 0 ? "W" : dx > 0 ? "E" : "");
                addRenderableWidget(Button.builder(Component.literal(text), b -> {
                    x.setValue("" + dx * RANGES[range] / 2);
                    z.setValue("" + dz * RANGES[range] / 2);
                }).bounds(left + 180 + col * 26, top + 28 + row * 20, 25, 19).build());
            }
        }

        addRenderableWidget(Button.builder(Component.literal("TELEPORT"), b -> go())
                .bounds(left, top + 138, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                .bounds(left + 160, top + 138, 150, 20).build());
    }

    private Component label() {
        return Component.literal("Dimension: " + dimensions.get(dimension) + "  (click to change)");
    }

    private EditBox box(int bx, int by, String name, String value) {
        EditBox box = new EditBox(font, bx, by, 110, 20, Component.literal(name));
        box.setValue(value);
        return addRenderableWidget(box);
    }

    private void go() {
        try {
            boolean auto = y.getValue().isBlank();
            ClientPlayNetworking.send(new TeleportNet.Go(dimensions.get(dimension),
                    Integer.parseInt(x.getValue().trim()),
                    auto ? 0 : Integer.parseInt(y.getValue().trim()),
                    Integer.parseInt(z.getValue().trim()), auto));
            onClose();
        } catch (NumberFormatException e) {
            minecraft.player.sendOverlayMessage(Component.literal("Coordinates must be whole numbers"));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 155;
        int top = height / 2 - 80;
        graphics.centeredText(font, title, width / 2, top - 14, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("X"), left + 8, top + 36, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Y"), left + 8, top + 61, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Z"), left + 8, top + 86, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Leave Y empty = land on ground"), width / 2, top + 164, 0xFFAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
