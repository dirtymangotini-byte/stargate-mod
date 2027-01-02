package com.chevron.mod.client;

import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.menu.DhdMenu;
import com.chevron.mod.network.CloseGatePayload;
import com.chevron.mod.network.DialGatePayload;
import com.chevron.mod.network.GateAccessPayload;
import com.chevron.mod.network.RenameWorldPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Arrays;
import java.util.List;

/**
 * Dialling computer for the DHD, dialing computer and address book: 39 glyph keys, nine
 * symbol slots, discovered worlds, recent addresses, world naming, clear/backspace,
 * Dial and Close. Show worlds only appear after the player finds or dials the address.
 */
public final class DhdScreen extends Screen implements MenuAccess<DhdMenu> {
    public static final int WIDTH = 700;
    public static final int HEIGHT = 260;
    private static final int GLYPH_SIZE = 18;

    private static List<GateSavedData.HistoryEntry> history = List.of();
    private static List<GateSavedData.DiscoveryEntry> worlds = List.of();
    private static String currentWorldId = "";
    private static String accessOwner = "";
    private static boolean accessLocked = false;
    private static String accessAllowed = "";

    private EditBox accessName;
    private String accessNameValue = "";
    private EditBox worldName;
    private String worldNameValue = "";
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

    /** Updates the discovered worlds list and current world from the server. */
    public static void setDiscovery(String entries, String currentId) {
        worlds = GateSavedData.parseDiscovery(entries);
        if (currentId != null && !currentId.isEmpty()) {
            currentWorldId = currentId;
        }
        if (Minecraft.getInstance().screen instanceof DhdScreen screen) {
            screen.rebuild();
        }
    }

    /** Updates the gate access summary from the server and refreshes an open screen. */
    public static void setAccess(String owner, boolean locked, String allowed) {
        accessOwner = owner == null ? "" : owner;
        accessLocked = locked;
        accessAllowed = allowed == null ? "" : allowed;
        if (Minecraft.getInstance().screen instanceof DhdScreen screen) {
            screen.rebuild();
        }
    }

    public static List<GateSavedData.DiscoveryEntry> discoveredWorlds() {
        return worlds;
    }

    public static String currentWorldId() {
        return currentWorldId;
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
        int left = 0;
        int top = 0;

        int addressX = left + 16;
        int addressY = top + 22;
        int perRow = 10;
        for (int i = 0; i < Math.min(10, worlds.size()); i++) {
            GateSavedData.DiscoveryEntry entry = worlds.get(i);
            int col = i % perRow;
            int row = i / perRow;
            addRenderableWidget(Button.builder(Component.literal(entry.name()), button -> selectWorld(entry))
                    .bounds(left + 9 + col * 62, addressY + row * 22, 60, 20).build());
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
                    .bounds(left + 372 + i * 63, top + 152, 60, 20).build());
        }

        accessName = new EditBox(font, left + 20, top + 182, 96, 18, Component.translatable("label.chevron.gate_player"));
        accessName.setMaxLength(16);
        accessName.setHint(Component.translatable("label.chevron.gate_player"));
        accessName.setResponder(value -> accessNameValue = value);
        accessName.setValue(accessNameValue);
        addRenderableWidget(accessName);
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.gate_allow"), button -> sendAccess(0))
                .bounds(left + 120, top + 182, 58, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.gate_remove"), button -> sendAccess(1))
                .bounds(left + 181, top + 182, 62, 18).build());
        addRenderableWidget(Button.builder(Component.translatable(accessLocked
                        ? "button.chevron.gate_unlock" : "button.chevron.gate_lock"), button -> sendAccess(2))
                .bounds(left + 246, top + 182, 66, 18).build());

        worldName = new EditBox(font, left + 20, top + 206, 140, 18, Component.translatable("label.chevron.world_name"));
        worldName.setMaxLength(24);
        worldName.setHint(Component.translatable("label.chevron.world_name"));
        worldName.setResponder(value -> worldNameValue = value);
        worldName.setValue(worldNameValue);
        addRenderableWidget(worldName);
        addRenderableWidget(Button.builder(Component.translatable("button.chevron.rename_world"), button -> renameWorld())
                .bounds(left + 164, top + 206, 70, 18).build());
    }

    private void renameWorld() {
        String id = currentWorldId;
        String name = worldName == null ? "" : worldName.getValue();
        if (id == null || id.isEmpty()) {
            status = Component.translatable("message.chevron.world_not_discovered");
            return;
        }
        PacketDistributor.sendToServer(new RenameWorldPayload(id, name));
        worldNameValue = name;
        status = Component.translatable("message.chevron.world_name_sent", name);
    }

    private void sendAccess(int action) {
        String name = accessName == null ? "" : accessName.getValue();
        PacketDistributor.sendToServer(new GateAccessPayload(menu.getAnchor(), menu.isBook(), action, name));
        status = Component.translatable("message.chevron.gate_access_sent");
    }

    private static Component historyLabel(GateSavedData.HistoryEntry entry) {
        GateAddress known = GateAddresses.byId(entry.id());
        if (known != null) {
            return Component.literal(nameOf(entry.id(), known.displayName().getString()));
        }
        for (GateSavedData.DiscoveryEntry world : worlds) {
            if (world.id().equals(entry.id())) {
                return Component.literal(world.name());
            }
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

    private static String nameOf(String id, String fallback) {
        for (GateSavedData.DiscoveryEntry world : worlds) {
            if (world.id().equals(id)) {
                return world.name();
            }
        }
        return fallback;
    }

    private void selectHistory(GateSavedData.HistoryEntry entry) {
        int[] symbols = GateAddresses.parse(entry.csv());
        if (!GateAddresses.validSymbols(symbols)) {
            return;
        }
        Arrays.fill(selected, -1);
        System.arraycopy(symbols, 0, selected, 0, Math.min(symbols.length, selected.length));
        GateAddress known = GateAddresses.byId(entry.id());
        currentWorldId = entry.id();
        status = Component.translatable("message.chevron.address_loaded", historyLabel(entry));
        if (known == null) {
            syncWorldNameBox();
        } else {
            syncWorldNameBox();
        }
    }

    private void selectWorld(GateSavedData.DiscoveryEntry entry) {
        int[] symbols = GateAddresses.parse(entry.csv());
        if (!GateAddresses.validSymbols(symbols)) {
            return;
        }
        Arrays.fill(selected, -1);
        System.arraycopy(symbols, 0, selected, 0, Math.min(symbols.length, selected.length));
        currentWorldId = entry.id();
        status = Component.translatable("message.chevron.address_loaded", entry.name());
        syncWorldNameBox();
    }

    private void syncWorldNameBox() {
        String name = "";
        for (GateSavedData.DiscoveryEntry world : worlds) {
            if (world.id().equals(currentWorldId)) {
                name = world.name();
                break;
            }
        }
        worldNameValue = name;
        if (worldName != null) {
            worldName.setValue(name);
        }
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
        int count = 0;
        while (count < selected.length && selected[count] >= 0) {
            count++;
        }
        for (int i = count; i < selected.length; i++) {
            if (selected[i] >= 0) {
                status = Component.translatable("message.chevron.address_incomplete");
                return;
            }
        }
        if (count < GateAddresses.ADDRESS_LENGTH) {
            status = Component.translatable("message.chevron.address_incomplete");
            return;
        }
        StringBuilder csv = new StringBuilder();
        for (int i = 0; i < count; i++) {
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

    /** Scale that fits the 700x260 canvas into the current GUI size. */
    private float uiScale() {
        return Math.min(1.0F, Math.min(width / (float) WIDTH, height / (float) HEIGHT));
    }

    private float offsetX() {
        return (width - WIDTH * uiScale()) / 2.0F;
    }

    private float offsetY() {
        return (height - HEIGHT * uiScale()) / 2.0F;
    }

    private double logicalX(double x) {
        return (x - offsetX()) / uiScale();
    }

    private double logicalY(double y) {
        return (y - offsetY()) / uiScale();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(logicalX(mouseX), logicalY(mouseY), button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return super.mouseReleased(logicalX(mouseX), logicalY(mouseY), button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        float scale = uiScale();
        return super.mouseDragged(logicalX(mouseX), logicalY(mouseY), button, dragX / scale, dragY / scale);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return super.mouseScrolled(logicalX(mouseX), logicalY(mouseY), scrollX, scrollY);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = 0;
        int top = 0;
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, 0xFF5DA9E9);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xF00A1624);
        graphics.fill(left + 8, top + HEIGHT - 30, left + WIDTH - 8, top + HEIGHT - 8, 0xFF07111C);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x99000000);
        float scale = uiScale();
        float offsetX = offsetX();
        float offsetY = offsetY();
        int logicalMouseX = (int) Math.floor(logicalX(mouseX));
        int logicalMouseY = (int) Math.floor(logicalY(mouseY));
        graphics.pose().pushPose();
        graphics.pose().translate(offsetX, offsetY, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        super.render(graphics, logicalMouseX, logicalMouseY, partialTick);
        int left = 0;
        int top = 0;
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
        if (worlds.isEmpty()) {
            graphics.drawString(font, Component.translatable("label.chevron.worlds_unknown"), left + 20, top + 12, 0xFF8FA6BA, false);
        }
        if (!history.isEmpty()) {
            graphics.drawString(font, Component.translatable("label.chevron.recent"), left + 372, top + 142, 0xFF8FC7EA, false);
        }
        Component ownerText = accessOwner.isBlank()
                ? Component.translatable("message.chevron.gate_no_owner") : Component.literal(accessOwner);
        Component allowedText = accessAllowed.isBlank()
                ? Component.translatable("message.chevron.gate_no_players") : Component.literal(accessAllowed);
        graphics.drawString(font, Component.translatable("label.chevron.gate_access_summary",
                ownerText, accessLocked, allowedText), left + 322, top + 187, 0xFF8FC7EA, false);
        String currentName = "";
        for (GateSavedData.DiscoveryEntry world : worlds) {
            if (world.id().equals(currentWorldId)) {
                currentName = world.name();
                break;
            }
        }
        graphics.drawString(font, currentName.isEmpty()
                        ? Component.translatable("label.chevron.world_none")
                        : Component.translatable("label.chevron.world_current", currentName),
                left + 240, top + 210, 0xFFFFD070, false);
        graphics.drawCenteredString(font, status, left + WIDTH / 2, top + HEIGHT - 23, 0xFFFFD070);
        graphics.pose().popPose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
