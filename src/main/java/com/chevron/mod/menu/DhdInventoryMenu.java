package com.chevron.mod.menu;

import com.chevron.mod.block.entity.DhdBlockEntity;
import com.chevron.mod.registry.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** DHD inventory menu: four crystal slots and one fuel slot, plus the player inventory. */
public final class DhdInventoryMenu extends AbstractContainerMenu {
    private final Container dhd;
    private final DhdBlockEntity blockEntity;

    public DhdInventoryMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(id, inventory, inventory.player.level().getBlockEntity(buffer.readBlockPos()) instanceof DhdBlockEntity be
                ? be : null);
    }

    public DhdInventoryMenu(int id, Inventory inventory, DhdBlockEntity blockEntity) {
        super(ModMenus.DHD_INVENTORY.get(), id);
        this.blockEntity = blockEntity;
        this.dhd = blockEntity == null ? new SimpleContainer(DhdBlockEntity.SLOT_COUNT) : blockEntity.getContainer();
        // Crystal slots 0..3 then fuel slot 4.
        for (int i = 0; i < 4; i++) {
            addSlot(new Slot(dhd, i, 26 + i * 34, 22));
        }
        addSlot(new Slot(dhd, DhdBlockEntity.SLOT_FUEL, 162, 22));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 12 + col * 20, 72 + row * 20));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 12 + col * 20, 132));
        }
    }

    public DhdBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < DhdBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(stack, DhdBlockEntity.SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, DhdBlockEntity.SLOT_COUNT, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity != null
                && player.distanceToSqr(blockEntity.getBlockPos().getCenter()) <= 64.0;
    }
}
