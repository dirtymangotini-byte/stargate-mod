package com.chevron.mod.client;

import com.chevron.mod.menu.RingMenu;
import com.chevron.mod.network.RingActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** Pairing screen for Transport Rings: link nearby rings and edit the access list. */
public final class RingPairScreen extends AbstractContainerScreen<RingMenu> {
    private static String stateData = "";
    private static BlockPos stateAnchor = BlockPos.ZERO;

    private final BlockPos anchor;
    public final List<Button> linkButtons = new ArrayList<>();
    public EditBox guestField;
    public Button addGuestButton;
    public Button removeGuestButton;
    private String owner = "";
    private String style = "";
    private String address = "";
    private boolean dimensional;
    private int limit = 4;
    private String guests = "";
    private final List<RingRow> rows = new ArrayList<>();

    public record RingRow(BlockPos pos, boolean linked, String style, String address) {
    }

    public RingPairScreen(RingMenu menu, net.minecraft.world.entity.player.Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 0;
        this.imageHeight = 0;
        this.anchor = menu.getAnchor();
        parse(stateData);
    }

    public static void setState(String data, BlockPos anchor) {
        stateData = data == null ? "" : data;
        stateAnchor = anchor == null ? BlockPos.ZERO : anchor;
        if (net.minecraft.client.Minecraft.getInstance().screen instanceof RingPairScreen screen
                && screen.anchor.equals(stateAnchor)) {
            screen.parse(stateData);
            screen.rebuildWidgets();
        }
    }

    public List<RingRow> rows() {
        return rows;
    }

    public String owner() {
        return owner;
    }

    public boolean dimensional() {
        return dimensional;
    }

    public String address() {
        return address;
    }

    public String guests() {
        return guests;
    }

    private void parse(String data) {
        rows.clear();
        if (data == null || data.isBlank()) {
            return;
        }
        String[] lines = data.split("\n");
        String[] meta = lines[0].split("\\|", -1);
        owner = meta.length > 0 ? meta[0] : "";
        style = meta.length > 1 ? meta[1] : "";
        address = meta.length > 2 ? meta[2] : "";
        dimensional = meta.length > 3 && Boolean.parseBoolean(meta[3]);
        limit = meta.length > 4 ? parseInt(meta[4], 4) : 4;
        guests = meta.length > 5 ? meta[5] : "";
        for (int i = 1; i < lines.length; i++) {
            String[] parts = lines[i].split("\\|", -1);
            if (parts.length < 6) {
                continue;
            }
            rows.add(new RingRow(new BlockPos(parseInt(parts[0], 0), parseInt(parts[1], 0), parseInt(parts[2], 0)),
                    Boolean.parseBoolean(parts[3]), parts[4], parts[5]));
        }
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    protected void init() {
        super.init();
        linkButtons.clear();
        int panelW = 340;
        int left = width / 2 - panelW / 2;
        int top = Math.max(10, height / 2 - 95);
        int y = top + 56;
        for (RingRow row : rows) {
            if (linkButtons.size() >= 3) {
                break;
            }
            String label = (row.linked() ? "Unlink " : "Link ") + row.style() + " " + row.pos().toShortString();
            Button button = Button.builder(Component.literal(label), b -> {
                PacketDistributor.sendToServer(new RingActionPayload(anchor, 1,
                        row.pos().getX() + "," + row.pos().getY() + "," + row.pos().getZ()));
            }).bounds(left + 20, y, 300, 20).build();
            linkButtons.add(button);
            addRenderableWidget(button);
            y += 24;
        }
        guestField = new EditBox(font, left + 20, top + 146, 130, 20, Component.literal("Guest name"));
        guestField.setMaxLength(32);
        addRenderableWidget(guestField);
        addGuestButton = Button.builder(Component.literal("Add guest"), b -> {
            if (guestField != null && !guestField.getValue().isBlank()) {
                PacketDistributor.sendToServer(new RingActionPayload(anchor, 2, guestField.getValue().trim()));
                guestField.setValue("");
            }
        }).bounds(left + 154, top + 146, 70, 20).build();
        addRenderableWidget(addGuestButton);
        removeGuestButton = Button.builder(Component.literal("Remove"), b -> {
            if (guestField != null && !guestField.getValue().isBlank()) {
                PacketDistributor.sendToServer(new RingActionPayload(anchor, 3, guestField.getValue().trim()));
                guestField.setValue("");
            }
        }).bounds(left + 228, top + 146, 70, 20).build();
        addRenderableWidget(removeGuestButton);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(0, 0, width, height, 0xC0101C2C);
        int panelW = 340;
        int panelH = 190;
        int left = width / 2 - panelW / 2;
        int top = Math.max(10, height / 2 - 95);
        graphics.fill(left, top, left + panelW, top + panelH, 0xF00A1624);
        graphics.fill(left, top, left + panelW, top + 1, 0xFF5DA9E9);
        graphics.fill(left, top + panelH - 1, left + panelW, top + panelH, 0xFF5DA9E9);
        graphics.drawCenteredString(font, Component.translatable("container.chevron.rings_pairing"), width / 2, top + 6, 0xFFFFFF);
        graphics.drawString(font, "Ring " + anchor.toShortString() + "  style=" + style + "  address=" + address
                + "  dimensional=" + (dimensional ? "ON" : "OFF"), left + 20, top + 18, 0x9FD0FF, false);
        graphics.drawString(font, "Owner: " + (owner.isBlank() ? "public" : owner) + "  links limit: " + limit
                + "  guests: " + (guests.isBlank() ? "none" : guests), left + 20, top + 30, 0xCCE6FF, false);
        graphics.drawString(font, "Nearby rings (same dimension, 16 blocks):", left + 20, top + 44, 0xC0D8EE, false);
        graphics.drawString(font, "Access list (owner and listed guests can use; empty list is public):",
                left + 20, top + 132, 0xC0D8EE, false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // The pairing panel draws its own title and labels.
    }

}
