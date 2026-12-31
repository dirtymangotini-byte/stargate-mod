package com.chevron.mod.client;

import com.chevron.mod.menu.ShipCargoMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Simple cargo hold screen for ships. Draws a panel without a texture.
 */
public final class ShipCargoScreen extends AbstractContainerScreen<ShipCargoMenu> {
    public ShipCargoScreen(ShipCargoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 186;
        this.inventoryLabelY = 73;
        this.titleLabelY = 7;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = leftPos;
        int top = topPos;
        graphics.fill(left, top, left + imageWidth, top + imageHeight, 0xFF0A1624);
        graphics.fill(left, top, left + imageWidth, top + 1, 0xFF5DA9E9);
        graphics.fill(left, top + imageHeight - 1, left + imageWidth, top + imageHeight, 0xFF5DA9E9);
        graphics.fill(left, top, left + 1, top + imageHeight, 0xFF5DA9E9);
        graphics.fill(left + imageWidth - 1, top, left + imageWidth, top + imageHeight, 0xFF5DA9E9);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int x = left + 8 + col * 18;
                int y = top + 18 + row * 18;
                graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF1E3448);
            }
        }
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 9; col++) {
                int x = left + 8 + col * 18;
                int y = top + (row < 3 ? 84 : 142) + row * 18 - (row < 3 ? 0 : 26);
                graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF1E3448);
            }
        }
    }
}
