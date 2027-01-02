package com.chevron.mod.menu;

import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import com.chevron.mod.network.RingStatePayload;
import com.chevron.mod.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** Marker menu for the Transport Rings pairing screen. */
public final class RingMenu extends AbstractContainerMenu {
    private final BlockPos anchor;

    public RingMenu(int containerId, BlockPos anchor) {
        super(ModMenus.RING.get(), containerId);
        this.anchor = anchor;
    }

    public BlockPos getAnchor() {
        return anchor;
    }

    public static void open(ServerPlayer player, BlockPos anchor) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new RingMenu(id, anchor),
                Component.translatable("container.chevron.rings_pairing")),
                buffer -> buffer.writeBlockPos(anchor));
        sendState(player, anchor);
    }

    public static void sendState(ServerPlayer player, BlockPos anchor) {
        if (player.serverLevel().getBlockEntity(anchor) instanceof TransportRingsBlockEntity rings) {
            PacketDistributor.sendToPlayer(player, new RingStatePayload(rings.stateData(), anchor));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(anchor.getCenter()) <= 256.0;
    }
}
