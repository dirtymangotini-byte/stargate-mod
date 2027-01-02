package com.chevron.mod.gate;

import com.chevron.mod.block.entity.DhdBlockEntity;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Power checks for dialling. Nine-chevron addresses need a charged ZPM in the player
 * inventory and use 10% of its charge. A gate dial cost can be paid from the gate FE
 * buffer and the linked DHD buffer; an efficiency crystal halves the cost.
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
        drainZpm(stack, ZPM_COST);
    }

    /** Finds a ZPM with at least the requested charge units. */
    public static ItemStack findZpmWithCharge(ServerPlayer player, int units) {
        if (player == null) {
            return null;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.ZPM.get()) && ZpmItem.getCharge(stack) >= units) {
                return stack;
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(ModItems.ZPM.get()) && ZpmItem.getCharge(offhand) >= units) {
            return offhand;
        }
        return null;
    }

    public static void drainZpm(ItemStack stack, int units) {
        stack.setDamageValue(Math.min(stack.getMaxDamage(), stack.getDamageValue() + units));
    }

    /** Pays a ZPM cost in charge units from the dialler's ZPM or a nearby ZPM Hub. */
    public static boolean payZpmCost(ServerPlayer dialler, ServerLevel level, BlockPos gatePos, int units) {
        ItemStack zpm = dialler == null ? null : findZpmWithCharge(dialler, units);
        if (zpm != null) {
            drainZpm(zpm, units);
            return true;
        }
        var hub = com.chevron.mod.block.entity.ZpmHubBlockEntity.nearest(level, gatePos,
                com.chevron.mod.ChevronConfig.GATE_ENERGY_HUB_RANGE.get());
        int neededFe = units * com.chevron.mod.compat.ZpmCharging.fePerChargeUnit();
        if (hub != null && hub.canPay(neededFe)) {
            hub.drawFe(neededFe);
            return true;
        }
        return false;
    }

    /** Pays one dial cost from the gate buffer, then from the linked DHD buffer. */
    public static boolean payDialCost(ServerLevel level, BlockPos gatePos, StargateBlockEntity gate, int baseCost) {
        DhdBlockEntity dhd = DhdBlockEntity.findDhdForGate(level, gatePos);
        int cost = baseCost;
        if (dhd != null && dhd.hasEfficiencyCrystal()) {
            cost = Math.max(1, baseCost / 2);
        }
        int available = gate.getGateEnergy() + (dhd == null ? 0 : dhd.getDhdEnergy());
        if (available < cost) {
            return false;
        }
        int left = cost;
        int fromGate = Math.min(left, gate.getGateEnergy());
        gate.useGateEnergy(fromGate);
        left -= fromGate;
        if (left > 0 && dhd != null) {
            dhd.useBufferEnergy(left);
        }
        return true;
    }

    private GatePower() {
    }
}
