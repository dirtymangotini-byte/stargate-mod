package com.chevron.mod.compat;

import net.neoforged.neoforge.energy.EnergyStorage;

/**
 * NeoForge Energy (FE) buffer used by Chevron power blocks. Uses the standard
 * NeoForge EnergyStorage so any FE-compatible mod can read, fill or drain it.
 */
public final class ChevronEnergyStorage extends EnergyStorage {
    public ChevronEnergyStorage(int capacity, int maxReceive, int maxExtract) {
        super(capacity, maxReceive, maxExtract, 0);
    }

    /** Adds energy without the receive limit, for internal generation. Returns the amount added. */
    public int addEnergy(int amount) {
        if (amount <= 0) {
            return 0;
        }
        int added = Math.min(capacity - energy, amount);
        energy += added;
        return added;
    }

    /** Removes energy without the extract limit, for charging items. Returns the amount used. */
    public int useEnergy(int amount) {
        if (amount <= 0) {
            return 0;
        }
        int used = Math.min(energy, amount);
        energy -= used;
        return used;
    }

    public void setEnergy(int amount) {
        energy = Math.max(0, Math.min(capacity, amount));
    }
}
