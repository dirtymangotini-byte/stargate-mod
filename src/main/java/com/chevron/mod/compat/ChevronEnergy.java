package com.chevron.mod.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Pushes FE from a Chevron block into adjacent NeoForge Energy (FE) receivers.
 * Works with any FE cable, machine or battery from other mods, and with vanilla-neighbour
 * blocks that expose the FE capability. No other mod is required at build or run time.
 */
public final class ChevronEnergy {
    public static void push(Level level, BlockPos pos, IEnergyStorage source, int maxPerTick) {
        int budget = Math.min(maxPerTick, source.getEnergyStored());
        if (budget <= 0) {
            return;
        }
        for (Direction dir : Direction.values()) {
            if (budget <= 0) {
                break;
            }
            BlockPos target = pos.relative(dir);
            if (!level.isLoaded(target)) {
                continue;
            }
            IEnergyStorage receiver = level.getCapability(Capabilities.EnergyStorage.BLOCK, target, dir.getOpposite());
            if (receiver == null || receiver == source) {
                continue;
            }
            int accepted = receiver.receiveEnergy(budget, true);
            if (accepted <= 0) {
                continue;
            }
            int moved = source.extractEnergy(accepted, false);
            budget -= moved;
        }
    }

    private ChevronEnergy() {
    }
}
