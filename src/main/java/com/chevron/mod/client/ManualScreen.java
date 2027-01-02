package com.chevron.mod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** In-game field manual screen with short pages and Previous/Next buttons. */
public final class ManualScreen extends Screen {
    private static final int PAGES = 8;
    private int page;
    private Button prevButton;
    private Button nextButton;

    public ManualScreen(int page) {
        super(Component.translatable("container.chevron.gate_manual"));
        this.page = Math.max(0, Math.min(PAGES - 1, page));
    }

    @Override
    protected void init() {
        int bottom = height - 52;
        prevButton = addRenderableWidget(Button.builder(Component.translatable("manual.chevron.prev"), button -> turn(-1))
                .bounds(width / 2 - 110, bottom, 70, 20).build());
        nextButton = addRenderableWidget(Button.builder(Component.translatable("manual.chevron.next"), button -> turn(1))
                .bounds(width / 2 + 40, bottom, 70, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(width / 2 - 35, bottom + 24, 70, 20).build());
        updateButtons();
    }

    private void turn(int delta) {
        int next = Math.max(0, Math.min(PAGES - 1, page + delta));
        if (next != page) {
            page = next;
            updateButtons();
            play();
        }
    }

    private void updateButtons() {
        if (prevButton != null) {
            prevButton.active = page > 0;
        }
        if (nextButton != null) {
            nextButton.active = page < PAGES - 1;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, 30, 0xFFFFFF);
        int y = 64;
        for (int line = 0; line < 5; line++) {
            Component text = Component.translatable("manual.chevron.page" + page + ".line" + line);
            if (!text.getString().isBlank()) {
                graphics.drawCenteredString(font, text, width / 2, y, 0xDDDDDD);
            }
            y += 18;
        }
        graphics.drawCenteredString(font, Component.literal(EndgameClient.geneLine()), width / 2, height - 92, 0x9FFFD0);
        graphics.drawCenteredString(font, Component.literal(EndgameClient.huntLine()), width / 2, height - 80, 0xFFE08A);
        graphics.drawCenteredString(font, Component.translatable("manual.chevron.page_number", page + 1, PAGES),
                width / 2, height - 66, 0xAAAAAA);
    }

    private void play() {
        if (minecraft != null && minecraft.player != null) {
            minecraft.player.playSound(com.chevron.mod.registry.ModSounds.MANUAL_PAGE.get(), 0.6F, 1.0F);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 262) {
            turn(1);
            return true;
        }
        if (keyCode == 263) {
            turn(-1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
