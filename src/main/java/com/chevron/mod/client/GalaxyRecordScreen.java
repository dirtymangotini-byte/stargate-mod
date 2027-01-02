package com.chevron.mod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Readable galaxy record screen, opened from the galaxy record book. */
public final class GalaxyRecordScreen extends Screen {
    private final String data;

    public GalaxyRecordScreen(String data) {
        super(Component.translatable("screen.chevron.galaxy_record"));
        this.data = data == null ? "" : data;
    }

    public String data() {
        return data;
    }

    /** Opens the galaxy record screen on the client thread. */
    public static void open(String data) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new GalaxyRecordScreen(data));
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(width / 2 - 45, Math.min(height - 32, 220), 90, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xCC0a1018);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelW = Math.min(340, width - 20);
        int panelH = Math.min(160, height - 20);
        int x = (width - panelW) / 2;
        int y = Math.max(6, (height - panelH) / 2 - 8);
        graphics.fill(x - 2, y - 2, x + panelW + 2, y + panelH + 2, 0xFF1a2a3a);
        graphics.fill(x, y, x + panelW, y + panelH, 0xFF0d1a26);
        graphics.drawCenteredString(font, title, width / 2, y + 6, 0xFF7fe0d0);
        List<String> lines = new ArrayList<>();
        for (String raw : data.split("\n")) {
            if (raw.isBlank() || raw.equals("Galaxy Record")) {
                continue;
            }
            for (String part : wrap(raw, panelW - 12)) {
                lines.add(part);
            }
        }
        int textY = y + 20;
        for (String line : lines) {
            if (textY > y + panelH - 10) {
                break;
            }
            graphics.drawString(font, line, x + 8, textY, 0xFFe8f4ff, false);
            textY += 10;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private List<String> wrap(String text, int maxWidth) {
        List<String> out = new ArrayList<>();
        String rest = text;
        while (font.width(rest) > maxWidth && rest.length() > 4) {
            int cut = rest.length();
            while (cut > 1 && font.width(rest.substring(0, cut)) > maxWidth) {
                cut--;
            }
            int space = rest.lastIndexOf(' ', cut);
            if (space > 2) {
                cut = space;
            }
            out.add(rest.substring(0, cut));
            rest = rest.substring(cut).trim();
        }
        if (!rest.isEmpty()) {
            out.add(rest);
        }
        return out;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
