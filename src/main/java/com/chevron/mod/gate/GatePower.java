package com.chevron.mod.gate;

import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Power check for nine-chevron addresses. They need a charged ZPM in the player inventory
 * and use 10% of its charge when the gate starts dialling.
 */
public final class GatePower {
    public static final int ZPM_COST = ZpmItem.MAX_CHARGE / 10;

    /**
     * Finds a ZPM in the player's inventory with enough charge, or returns null.
     */
    public static ItemStack findChargedZpm(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.ZPM.get()) && ZpmItem.getCharge(stack) >= ZPM_COST) {
                return stack;
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(ModItems.ZPM.get()) && ZpmItem.getCharge(offhand) >= ZPM_COST) {
            return offhand;
        }
        return null;
    }

    public static void drainZpm(ItemStack stack) {
        stack.setDamageValue(Math.min(stack.getMaxDamage(), stack.getDamageValue() + ZPM_COST));
    }

    private GatePower() {
    }
}
