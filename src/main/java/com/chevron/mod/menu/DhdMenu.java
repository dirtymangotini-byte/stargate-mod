package com.chevron.mod.menu;

import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.entity.DhdBlockEntity;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.item.PortableDialerItem;
import com.chevron.mod.network.GateAccessStatePayload;
import com.chevron.mod.network.GateHistoryPayload;
import com.chevron.mod.network.GateSettingsStatePayload;
import com.chevron.mod.network.PortableStatePayload;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Menu marker for the DHD / address book / dialing computer / portable dialer screen.
 * The actual dial request is sent as a payload.
 */
public final class DhdMenu extends AbstractContainerMenu {
    private final BlockPos anchor;
    private final boolean book;
    private final boolean portable;

    public DhdMenu(int containerId, BlockPos anchor, boolean book) {
        this(containerId, anchor, book, false);
    }

    public DhdMenu(int containerId, BlockPos anchor, boolean book, boolean portable) {
        super(ModMenus.DHD.get(), containerId);
        this.anchor = anchor;
        this.book = book;
        this.portable = portable;
    }

    public BlockPos getAnchor() {
        return anchor;
    }

    public boolean isBook() {
        return book;
    }

    public boolean isPortable() {
        return portable;
    }

    public static void open(ServerPlayer player, BlockPos anchor, boolean book) {
        Component title;
        if (book) {
            title = Component.translatable("container.chevron.address_book");
        } else if (player.serverLevel().getBlockState(anchor).is(ModBlocks.PUDDLE_JUMPER_DHD.get())) {
            title = Component.translatable("container.chevron.puddle_jumper_dhd");
        } else if (player.serverLevel().getBlockState(anchor).is(ModBlocks.DIALING_COMPUTER.get())) {
            title = Component.translatable("container.chevron.dialing_computer");
        } else {
            title = Component.translatable("container.chevron.dhd");
        }
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new DhdMenu(id, anchor, book, false), title),
                buffer -> {
                    buffer.writeBlockPos(anchor);
                    buffer.writeBoolean(book);
                    buffer.writeBoolean(false);
                });
        sendScreenData(player, anchor, book, null);
    }

    public static void openPortable(ServerPlayer player, BlockPos anchor, List<PortableDialerItem.SavedEntry> entries) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new DhdMenu(id, anchor, true, true),
                Component.translatable("container.chevron.portable_dialer")), buffer -> {
            buffer.writeBlockPos(anchor);
            buffer.writeBoolean(true);
            buffer.writeBoolean(true);
        });
        sendScreenData(player, anchor, true, PortableDialerItem.encode(entries));
    }

    private static void sendScreenData(ServerPlayer player, BlockPos anchor, boolean book, String portableData) {
        try {
            ServerLevel level = player.serverLevel();
            GateSavedData saved = GateSavedData.get(level);
            PacketDistributor.sendToPlayer(player, new com.chevron.mod.network.DiscoveryPayload(
                    saved.discoveryCsv(), saved.lastWorldId()));
            PacketDistributor.sendToPlayer(player, new GateHistoryPayload(
                    GateSavedData.historyCsv(saved.history())));
            if (portableData != null) {
                PacketDistributor.sendToPlayer(player, new PortableStatePayload(portableData));
            }
            BlockPos gatePos = gateForMenu(level, anchor, book, player);
            String owner = gatePos == null ? null : saved.getOwnerName(level, gatePos);
            String allowed = gatePos == null ? "" : String.join(", ", saved.getAllowed(level, gatePos));
            PacketDistributor.sendToPlayer(player, new GateAccessStatePayload(
                    owner == null ? "" : owner,
                    gatePos != null && saved.isLocked(level, gatePos), allowed));
            sendSettingsState(player, level, gatePos);
        } catch (RuntimeException ignored) {
            // History and state are optional UI data.
        }
    }

    /** Sends the per-gate settings and linked DHD upgrade state to the screen. */
    public static void sendSettingsState(ServerPlayer player, ServerLevel level, BlockPos gatePos) {
        GateSavedData saved = GateSavedData.get(level);
        boolean oneWay = false;
        boolean filter = false;
        boolean autoClose = false;
        int range = com.chevron.mod.ChevronConfig.DHD_BASE_RANGE.get();
        boolean extended = false;
        boolean efficiency = false;
        boolean rangeCrystal = false;
        boolean zpmOnly = false;
        String audit = "Power: no linked gate";
        if (gatePos != null) {
            oneWay = saved.isOneWay(level, gatePos);
            filter = saved.isAddressFilter(level, gatePos);
            zpmOnly = saved.isZpmOnly(level, gatePos);
            DhdBlockEntity dhd = DhdBlockEntity.findDhdForGate(level, gatePos);
            if (dhd != null) {
                autoClose = dhd.hasAutoCloseCrystal();
                range = dhd.linkRange();
                extended = dhd.hasExtendedCrystal();
                efficiency = dhd.hasEfficiencyCrystal();
                rangeCrystal = dhd.hasRangeCrystal();
            }
            if (level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate) {
                if (gate.getAutoCloseTicks() > 0) {
                    autoClose = true;
                }
                audit = com.chevron.mod.gate.GateEnergy.audit(level, gatePos, gate);
            }
        } else if (level.getBlockEntity(player.blockPosition()) instanceof DhdBlockEntity dhd) {
            range = dhd.linkRange();
        }
        PacketDistributor.sendToPlayer(player, new GateSettingsStatePayload(
                oneWay, filter, autoClose, range, extended, efficiency, rangeCrystal, zpmOnly, audit));
    }

    /** Finds the gate linked to a DHD anchor (range comes from the DHD crystal) or near a book user. */
    public static BlockPos gateForMenu(ServerLevel level, BlockPos anchor, boolean book, ServerPlayer player) {
        if (book) {
            return DhdBlock.findGate(level, player.blockPosition(), 8);
        }
        if (level.getBlockState(anchor).is(ModBlocks.DHD.get()) || level.getBlockState(anchor).is(ModBlocks.PUDDLE_JUMPER_DHD.get())) {
            int range = DhdBlockEntity.dialRangeAt(level, anchor);
            BlockPos linked = DhdBlockEntity.linkedGate(level, anchor, range);
            return linked != null ? linked : DhdBlock.findGate(level, anchor, range);
        }
        return DhdBlock.findGate(level, anchor, 6);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (book) {
            return true;
        }
        return (player.level().getBlockState(anchor).is(ModBlocks.DHD.get())
                || player.level().getBlockState(anchor).is(ModBlocks.PUDDLE_JUMPER_DHD.get())
                || player.level().getBlockState(anchor).is(ModBlocks.DIALING_COMPUTER.get()))
                && player.distanceToSqr(anchor.getCenter()) <= 100.0;
    }
}
