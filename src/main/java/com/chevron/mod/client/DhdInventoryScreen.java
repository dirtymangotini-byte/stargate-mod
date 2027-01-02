package com.chevron.mod.client;

import com.chevron.mod.menu.DhdInventoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Screen for the DHD crystal and fuel inventory. */
public final class DhdInventoryScreen extends AbstractContainerScreen<DhdInventoryMenu> {
    public DhdInventoryScreen(DhdInventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 194;
        this.imageHeight = 164;
        this.inventoryLabelY = 62;
        this.titleLabelY = 6;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x - 2, y - 2, x + imageWidth + 2, y + imageHeight + 2, 0xFF5DA9E9);
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xF00A1624);
        for (int i = 0; i < 5; i++) {
            int sx = x + 22 + i * 34 + (i == 4 ? 32 : 0);
            if (i == 4) {
                sx = x + 158;
            }
            graphics.fill(sx, y + 18, sx + 18, y + 36, 0xFF06111D);
            graphics.fill(sx, y + 18, sx + 18, y + 19, 0xFF2D668F);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
