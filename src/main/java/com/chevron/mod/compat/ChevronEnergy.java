package com.chevron.mod.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Helper methods for NeoForge Energy (FE). Pushes FE from Chevron producers into
 * adjacent receivers, and lets Chevron machines pull FE from adjacent sources
 * (cables, batteries, generators or other FE blocks) when one is connected.
 *
 * Every pull or push calls extractEnergy or receiveEnergy at most once per source per
 * call, so the source's own transfer limit is always respected. Machines that need more
 * than one call worth of FE use their own buffer and pull again on later ticks.
 */
public final class ChevronEnergy {
    /** Pushes FE from a Chevron block into adjacent NeoForge Energy receivers. */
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
            if (moved <= 0) {
                continue;
            }
            // Actually deposit the moved FE. The simulation above only checked room.
            int inserted = receiver.receiveEnergy(moved, false);
            if (inserted < moved) {
                // Put back anything the receiver did not take, as far as it will accept.
                source.receiveEnergy(moved - inserted, false);
            }
            budget -= inserted;
        }
    }

    /**
     * True when at least one adjacent block exposes an FE capability that can give power
     * (a cable, battery, generator or other FE source).
     */
    public static boolean hasAdjacentFeSource(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos target = pos.relative(dir);
            if (!level.isLoaded(target)) {
                continue;
            }
            IEnergyStorage source = level.getCapability(Capabilities.EnergyStorage.BLOCK, target, dir.getOpposite());
            if (source != null && source.canExtract()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns how much FE can be pulled from adjacent FE sources in one pull, up to
     * maxAmount. This respects each source's per-call transfer limit and changes no state.
     */
    public static int availableAdjacentFe(Level level, BlockPos pos, int maxAmount) {
        return pull(level, pos, maxAmount, true);
    }

    /**
     * Pulls up to amount FE from adjacent FE sources with one extract call per source.
     * Returns the amount moved (or, when simulate is true, the amount that could be moved).
     * It never repeats a call, so a source's transfer rate is respected.
     */
    public static int pull(Level level, BlockPos pos, int amount, boolean simulate) {
        int remaining = amount;
        int pulled = 0;
        for (Direction dir : Direction.values()) {
            if (remaining <= 0) {
                break;
            }
            BlockPos target = pos.relative(dir);
            if (!level.isLoaded(target)) {
                continue;
            }
            IEnergyStorage source = level.getCapability(Capabilities.EnergyStorage.BLOCK, target, dir.getOpposite());
            if (source == null || !source.canExtract()) {
                continue;
            }
            int got = source.extractEnergy(remaining, simulate);
            if (got > 0) {
                remaining -= got;
                pulled += got;
            }
        }
        return pulled;
    }

    /**
     * Takes exactly amount FE from adjacent FE sources in one pull. Returns false and
     * takes nothing when the adjacent sources cannot supply the full amount in one pull
     * (for example when their transfer limit is lower than the cost).
     */
    public static boolean consumeAdjacentFe(Level level, BlockPos pos, int amount) {
        if (amount <= 0) {
            return true;
        }
        if (pull(level, pos, amount, true) < amount) {
            return false;
        }
        return pull(level, pos, amount, false) == amount;
    }

    private ChevronEnergy() {
    }
}
