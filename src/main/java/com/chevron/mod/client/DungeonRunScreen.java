package com.chevron.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Clear result screen for a seeded dungeon run. */
public final class DungeonRunScreen extends Screen {
    private final String data;
    private final String runTitle;

    public DungeonRunScreen(String data, String title) {
        super(Component.translatable("screen.chevron.dungeon_run"));
        this.data = data;
        this.runTitle = title;
    }

    public String data() {
        return data;
    }

    public String runTitle() {
        return runTitle;
    }

    public static void open(String data, String title) {
        Minecraft.getInstance().setScreen(new DungeonRunScreen(data, title));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(width / 2 - 45, Math.min(height - 32, 222), 90, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xCC141018);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelW = Math.min(360, width - 20);
        int panelH = Math.min(190, height - 20);
        int x = (width - panelW) / 2;
        int y = Math.max(6, (height - panelH) / 2 - 8);
        graphics.fill(x - 2, y - 2, x + panelW + 2, y + panelH + 2, 0xFF5a3a1a);
        graphics.fill(x, y, x + panelW, y + panelH, 0xFF1d140c);
        graphics.drawCenteredString(font, title, width / 2, y + 6, 0xFFFFc86e);
        List<String> lines = new ArrayList<>();
        for (String raw : data.split("\n")) {
            if (raw.isBlank() || raw.equals("Seeded Dungeon Run")) {
                continue;
            }
            lines.add(raw);
        }
        int textY = y + 20;
        for (String line : lines) {
            if (textY > y + panelH - 10) {
                break;
            }
            boolean result = line.startsWith("Result:");
            graphics.drawString(font, line, x + 8, textY, result ? 0xFF8CFF9A : 0xFFF2E6D0, false);
            textY += 11;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
