package com.chevron.mod.client;

import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.menu.DhdMenu;
import com.chevron.mod.network.CloseGatePayload;
import com.chevron.mod.network.DialGatePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Arrays;
import java.util.List;

/**
 * Dialling computer for the DHD, dialing computer and address book: 39 glyph keys, seven
 * symbol slots, saved addresses, recent addresses, clear/backspace, Dial and Close.
 */
public final class DhdScreen extends Screen implements MenuAccess<DhdMenu> {
    private static final int WIDTH = 700;
    private static final int HEIGHT = 204;
    private static final int GLYPH_SIZE = 18;

    private static List<GateSavedData.HistoryEntry> history = List.of();

    private final DhdMenu menu;
    private final int[] selected = {-1, -1, -1, -1, -1, -1, -1, -1, -1};
    private Component status = Component.empty();

    public DhdScreen(DhdMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
    }

    /** Updates the recent address list from the server and refreshes an open screen. */
    public static void setHistory(String data) {
        history = GateSavedData.parseHistory(data);
        if (Minecraft.getInstance().screen instanceof DhdScreen screen) {
            screen.rebuild();
        }
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    @Override
    public DhdMenu getMenu() {
        return menu;
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;

        int addressX = left + 16;
        int addressY = top + 22;
        int perRow = 10;
        for (int i = 0; i < GateAddresses.ALL.size(); i++) {
            GateAddress address = GateAddresses.ALL.get(i);
            int col = i % perRow;
            int row = i / perRow;
            addRenderableWidget(Button.builder(address.displayName(), button -> selectAddress(address))
                    .bounds(left + 9 + col * 57, addressY + row * 22, 54, 20).build());
        }

        for (int symbol = 0; symbol < GateAddresses.SYMBOL_COUNT; symbol++) {
            final int value = symbol;
            int col = symbol % 13;
            int row = symbol / 13;
            addRenderableWidget(Button.builder(Component.literal(String.format("%02d", symbol + 1)),
                            button -> appendSymbol(value))
                    .bounds(left + 20 + col * 20, top + 84 + row * 20, GLYPH_SIZE, GLYPH_SIZE).build());
        }

        addRenderableWidget(Button.builder(Component.translatable("button.chevron.clear"), button -> {
                    Arrays.fill(selected, -1);
                    status = Component.translatable("message.chevron.address_cleared");
                })
                .bounds(left + 20, top + 152, 80, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.backspace"), button -> backspace())
                .bounds(left + 106, top + 152, 84, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.dial"), button -> dial())
                .bounds(left + 196, top + 152, 84, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.close_gate"), button -> closeGate())
                .bounds(left + 286, top + 152, 70, 20).build());

        for (int i = 0; i < Math.min(5, history.size()); i++) {
            final GateSavedData.HistoryEntry entry = history.get(i);
            addRenderableWidget(Button.builder(historyLabel(entry), button -> selectHistory(entry))
                    .bounds(left + 380 + i * 57, top + 152, 54, 20).build());
        }
    }

    private static Component historyLabel(GateSavedData.HistoryEntry entry) {
        GateAddress known = GateAddresses.byId(entry.id());
        if (known != null) {
            return known.displayName();
        }
        int[] symbols = GateAddresses.parse(entry.csv());
        if (symbols.length == 0) {
            return Component.literal("?");
        }
        StringBuilder csv = new StringBuilder();
        for (int i = 0; i < Math.min(3, symbols.length); i++) {
            if (i > 0) {
                csv.append('-');
            }
            csv.append(String.format("%02d", symbols[i] + 1));
        }
        if (symbols.length > 3) {
            csv.append("...");
        }
        return Component.literal(csv.toString());
    }

    private void selectHistory(GateSavedData.HistoryEntry entry) {
        int[] symbols = GateAddresses.parse(entry.csv());
        if (!GateAddresses.validSymbols(symbols)) {
            return;
        }
        Arrays.fill(selected, -1);
        System.arraycopy(symbols, 0, selected, 0, Math.min(symbols.length, selected.length));
        status = Component.translatable("message.chevron.address_loaded", historyLabel(entry));
    }

    private void selectAddress(GateAddress address) {
        Arrays.fill(selected, -1);
        int[] symbols = address.symbols();
        System.arraycopy(symbols, 0, selected, 0, Math.min(symbols.length, selected.length));
        status = Component.translatable("message.chevron.address_loaded", address.displayName());
    }

    private void appendSymbol(int symbol) {
        for (int i = 0; i < selected.length; i++) {
            if (selected[i] < 0) {
                selected[i] = symbol;
                status = Component.empty();
                return;
            }
        }
        status = Component.translatable("message.chevron.address_full");
    }

    private void backspace() {
        for (int i = selected.length - 1; i >= 0; i--) {
            if (selected[i] >= 0) {
                selected[i] = -1;
                return;
            }
        }
    }

    private void dial() {
        for (int value : selected) {
            if (value < 0) {
                status = Component.translatable("message.chevron.address_incomplete");
                return;
            }
        }
        StringBuilder csv = new StringBuilder();
        for (int i = 0; i < selected.length; i++) {
            if (i > 0) {
                csv.append(',');
            }
            csv.append(selected[i]);
        }
        PacketDistributor.sendToServer(new DialGatePayload(menu.getAnchor(), menu.isBook(), csv.toString()));
        status = Component.translatable("message.chevron.dial_request_sent");
    }

    private void closeGate() {
        PacketDistributor.sendToServer(new CloseGatePayload(menu.getAnchor(), menu.isBook()));
        status = Component.translatable("message.chevron.close_request_sent");
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x99000000);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, 0xFF5DA9E9);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xF00A1624);
        graphics.fill(left + 8, top + HEIGHT - 30, left + WIDTH - 8, top + HEIGHT - 8, 0xFF07111C);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        graphics.drawCenteredString(font, title, left + WIDTH / 2, top + 7, 0xFFBFE6FF);
        graphics.drawString(font, Component.translatable("label.chevron.selected_address"), left + 20, top + 48, 0xFF8FC7EA, false);
        for (int i = 0; i < selected.length; i++) {
            int x = left + 20 + i * 36;
            graphics.fill(x, top + 59, x + 32, top + 76, 0xFF06111D);
            graphics.fill(x, top + 59, x + 32, top + 60, 0xFF2D668F);
            graphics.fill(x, top + 75, x + 32, top + 76, 0xFF2D668F);
            String text = selected[i] < 0 ? "--" : String.format("%02d", selected[i] + 1);
            graphics.drawCenteredString(font, text, x + 16, top + 64, selected[i] < 0 ? 0xFF4B6880 : 0xFFFFD070);
        }
        graphics.drawString(font, Component.translatable("label.chevron.glyphs"), left + 20, top + 76, 0xFF8FC7EA, false);
        if (!history.isEmpty()) {
            graphics.drawString(font, Component.translatable("label.chevron.recent"), left + 380, top + 142, 0xFF8FC7EA, false);
        }
        graphics.drawCenteredString(font, status, left + WIDTH / 2, top + HEIGHT - 23, 0xFFFFD070);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
