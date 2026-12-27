package com.chevron.mod.menu;

import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * Menu marker for the DHD / address book screen. The actual dial request is sent as a payload.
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
        Component title = Component.translatable(book ? "container.chevron.address_book" : "container.chevron.dhd");
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new DhdMenu(id, anchor, book), title),
                buffer -> {
                    buffer.writeBlockPos(anchor);
                    buffer.writeBoolean(book);
                });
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
        return player.level().getBlockState(anchor).is(ModBlocks.DHD.get())
                && player.distanceToSqr(anchor.getCenter()) <= 100.0;
    }
}
