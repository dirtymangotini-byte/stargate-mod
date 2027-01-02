package com.chevron.mod.menu;

import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.network.GateAccessStatePayload;
import com.chevron.mod.network.GateHistoryPayload;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Menu marker for the DHD / address book / dialing computer screen. The actual dial request
 * is sent as a payload.
 */
public final class DhdMenu extends AbstractContainerMenu {
    private final BlockPos anchor;
    private final boolean book;

    public DhdMenu(int containerId, BlockPos anchor, boolean book) {
        super(ModMenus.DHD.get(), containerId);
        this.anchor = anchor;
        this.book = book;
    }

    public BlockPos getAnchor() {
        return anchor;
    }

    public boolean isBook() {
        return book;
    }

    public static void open(ServerPlayer player, BlockPos anchor, boolean book) {
        Component title;
        if (book) {
            title = Component.translatable("container.chevron.address_book");
        } else if (player.serverLevel().getBlockState(anchor).is(ModBlocks.DIALING_COMPUTER.get())) {
            title = Component.translatable("container.chevron.dialing_computer");
        } else {
            title = Component.translatable("container.chevron.dhd");
        }
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new DhdMenu(id, anchor, book), title),
                buffer -> {
                    buffer.writeBlockPos(anchor);
                    buffer.writeBoolean(book);
                });
        try {
            GateSavedData saved = GateSavedData.get(player.serverLevel());
            PacketDistributor.sendToPlayer(player, new com.chevron.mod.network.DiscoveryPayload(
                    saved.discoveryCsv(), saved.lastWorldId()));
            PacketDistributor.sendToPlayer(player, new GateHistoryPayload(
                    GateSavedData.historyCsv(saved.history())));
            BlockPos gatePos = book
                    ? DhdBlock.findGate(player.serverLevel(), player.blockPosition(), 8)
                    : DhdBlock.findGate(player.serverLevel(), anchor, 6);
            String owner = gatePos == null ? null : saved.getOwnerName(player.serverLevel(), gatePos);
            String allowed = gatePos == null ? "" : String.join(", ", saved.getAllowed(player.serverLevel(), gatePos));
            PacketDistributor.sendToPlayer(player, new GateAccessStatePayload(
                    owner == null ? "" : owner,
                    gatePos != null && saved.isLocked(player.serverLevel(), gatePos), allowed));
        } catch (RuntimeException ignored) {
            // History and access state are optional UI data.
        }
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
                || player.level().getBlockState(anchor).is(ModBlocks.DIALING_COMPUTER.get()))
                && player.distanceToSqr(anchor.getCenter()) <= 100.0;
    }
}
