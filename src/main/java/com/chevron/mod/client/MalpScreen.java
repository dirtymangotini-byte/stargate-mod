package com.chevron.mod.client;

import com.chevron.mod.network.MalpCommandPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** MALP remote control screen: move, turn, stop and scan. */
public final class MalpScreen extends Screen {
    private static final int WIDTH = 260;
    private static final int HEIGHT = 150;

    public MalpScreen() {
        super(Component.translatable("container.chevron.malp_remote"));
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.malp_forward"),
                        b -> send(1))
                .bounds(left + 90, top + 28, 80, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.malp_left"),
                        b -> send(3))
                .bounds(left + 40, top + 52, 60, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.malp_stop"),
                        b -> send(0))
                .bounds(left + 105, top + 52, 50, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.malp_right"),
                        b -> send(4))
                .bounds(left + 160, top + 52, 60, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.malp_back"),
                        b -> send(2))
                .bounds(left + 90, top + 76, 80, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.malp_scan"),
                        b -> send(5))
                .bounds(left + 40, top + 104, 80, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(left + 140, top + 104, 80, 20).build());
    }

    private void send(int action) {
        PacketDistributor.sendToServer(new MalpCommandPayload(action));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x99000000);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, 0xFF5DA9E9);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xF00A1624);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        graphics.drawCenteredString(font, title, left + WIDTH / 2, top + 8, 0xFFBFE6FF);
        graphics.drawCenteredString(font, Component.translatable("label.chevron.malp_hint"),
                left + WIDTH / 2, top + 134, 0xFF8FC7EA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
