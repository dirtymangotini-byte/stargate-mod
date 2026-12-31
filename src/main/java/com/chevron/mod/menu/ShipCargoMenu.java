package com.chevron.mod.menu;

import com.chevron.mod.entity.ShipEntity;
import com.chevron.mod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 27-slot cargo hold menu for a ship. Open it with Shift-right-click on a ship.
 */
public final class ShipCargoMenu extends AbstractContainerMenu {
    public static final int SLOTS = 27;
    private final Container container;
    private final int entityId;

    public ShipCargoMenu(int containerId, Inventory inventory, Container container, int entityId) {
        super(ModMenus.SHIP_CARGO.get(), containerId);
        this.container = container;
        this.entityId = entityId;
        container.startOpen(inventory.player);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(container, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    public Container getContainer() {
        return container;
    }

    public int getEntityId() {
        return entityId;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < SLOTS) {
                if (!moveItemStackTo(stack, SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, 0, SLOTS, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getEntity(entityId) instanceof ShipEntity ship
                && player.distanceToSqr(ship) <= 100.0;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }

    public static void open(net.minecraft.server.level.ServerPlayer player, ShipEntity ship) {
        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                        (id, inventory, p) -> new ShipCargoMenu(id, inventory, ship.getCargo(), ship.getId()),
                        net.minecraft.network.chat.Component.translatable("container.chevron.ship_cargo")),
                buffer -> buffer.writeInt(ship.getId()));
    }

    public static ShipCargoMenu client(int id, Inventory inventory, int entityId) {
        return new ShipCargoMenu(id, inventory, new SimpleContainer(SLOTS), entityId);
    }
}
