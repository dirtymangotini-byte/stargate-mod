package com.chevron.mod.block.entity;

import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Liquidizer. Turns raw naquadah into liquid naquadah in its internal tank. */
public final class LiquidizerBlockEntity extends BlockEntity {
    public static final int CAPACITY = 4000;
    public static final int RAW_PER_LIQUID = 1;
    public static final int LIQUID_PER_RAW = 250;
    public static final int TICKS_PER_RAW = 40;
    private int raw;
    private int tank;
    private int progress;

    public LiquidizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIQUIDIZER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LiquidizerBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        if (be.raw > 0 && be.tank + LIQUID_PER_RAW <= CAPACITY) {
            be.progress++;
            if (be.progress >= TICKS_PER_RAW) {
                be.progress = 0;
                be.raw -= RAW_PER_LIQUID;
                be.tank += LIQUID_PER_RAW;
                be.setChanged();
            }
        } else if (be.progress != 0) {
            be.progress = 0;
            be.setChanged();
        }
    }

    public int addRaw(int count) {
        int room = 16 - raw;
        int added = Math.max(0, Math.min(room, count));
        raw += added;
        if (added > 0) {
            setChanged();
        }
        return added;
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

    public int getRaw() {
        return raw;
    }

    public int getTank() {
        return tank;
    }

    public int getProgress() {
        return progress;
    }

    public boolean isRunning() {
        return progress > 0;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        raw = tag.getInt("Raw");
        tank = tag.getInt("Tank");
        progress = tag.getInt("Progress");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Raw", raw);
        tag.putInt("Tank", tank);
        tag.putInt("Progress", progress);
    }
}
