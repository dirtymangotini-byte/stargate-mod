package com.chevron.mod.block.entity;

import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Crystallizer. Grows one crystal from liquid naquadah every few seconds. */
public final class CrystallizerBlockEntity extends BlockEntity {
    public static final int CAPACITY = 2000;
    public static final int LIQUID_PER_CRYSTAL = 250;
    public static final int TICKS_PER_CRYSTAL = 60;
    public static final int MAX_CRYSTALS = 8;
    private int tank;
    private int crystals;
    private int progress;

    public CrystallizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRYSTALLIZER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CrystallizerBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        if (be.tank >= LIQUID_PER_CRYSTAL && be.crystals < MAX_CRYSTALS) {
            be.progress++;
            if (be.progress >= TICKS_PER_CRYSTAL) {
                be.progress = 0;
                be.tank -= LIQUID_PER_CRYSTAL;
                be.crystals++;
                be.setChanged();
            }
        } else if (be.progress != 0) {
            be.progress = 0;
            be.setChanged();
        }
    }

    public int addFluid(int mb) {
        int room = CAPACITY - tank;
        int added = Math.max(0, Math.min(room, mb));
        tank += added;
        if (added > 0) {
            setChanged();
        }
        return added;
    }

    public int drainFluid(int mb) {
        int out = Math.max(0, Math.min(tank, mb));
        if (out > 0) {
            tank -= out;
            setChanged();
        }
        return out;
    }

    public int takeCrystals(int want) {
        int out = Math.max(0, Math.min(crystals, want));
        crystals -= out;
        if (out > 0) {
            setChanged();
        }
        return out;
    }

    public int getTank() {
        return tank;
    }

    public int getCrystals() {
        return crystals;
    }

    public int getProgress() {
        return progress;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank = tag.getInt("Tank");
        crystals = tag.getInt("Crystals");
        progress = tag.getInt("Progress");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Tank", tank);
        tag.putInt("Crystals", crystals);
        tag.putInt("Progress", progress);
    }
}
