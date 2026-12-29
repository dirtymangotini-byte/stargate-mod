package com.chevron.mod.compat;

import com.chevron.mod.item.ZpmItem;
import net.minecraft.world.item.ItemStack;

/**
 * Converts FE into ZPM charge. One charge unit is 0.1% of a ZPM and costs 200 FE.
 * So 10% (one Destiny dial) costs 20,000 FE and a full ZPM costs 200,000 FE.
 */
public final class ZpmCharging {
    public static final int FE_PER_CHARGE_UNIT = 200;
    public static final int CHARGE_UNITS_PER_PERCENT = 10;

    /**
     * Charges a ZPM from an FE buffer. Returns the number of charge units (0.1% steps) added.
     */
    public static int charge(ChevronEnergyStorage energy, ItemStack zpm) {
        int missing = ZpmItem.MAX_CHARGE - ZpmItem.getCharge(zpm);
        if (missing <= 0 || energy.getEnergyStored() < FE_PER_CHARGE_UNIT) {
            return 0;
        }
        int units = Math.min(missing, energy.getEnergyStored() / FE_PER_CHARGE_UNIT);
        if (units <= 0) {
            return 0;
        }
        int added = ZpmItem.addCharge(zpm, units);
        energy.useEnergy(added * FE_PER_CHARGE_UNIT);
        return added;
    }

    private ZpmCharging() {
    }
}
