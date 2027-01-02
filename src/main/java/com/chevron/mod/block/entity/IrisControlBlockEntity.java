package com.chevron.mod.block.entity;

import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Small FE buffer for the iris control console. It pulls FE from an adjacent FE source
 * once per tick at that source's transfer rate. An iris move costs 1,000 FE from this buffer.
 */
public final class IrisControlBlockEntity extends BlockEntity {
    public static final int MAX_TIER = 3;
    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(com.chevron.mod.ChevronConfig.IRIS_CAPACITY.get(), 0, 0);
    private int tier;

    public IrisControlBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.IRIS_CONTROL.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, IrisControlBlockEntity console) {
        if (level.isClientSide) {
            return;
        }
        int room = console.energy.getMaxEnergyStored() - console.energy.getEnergyStored();
        if (room > 0) {
            int pulled = ChevronEnergy.pull(level, pos, room, false);
            if (pulled > 0) {
                console.energy.addEnergy(pulled);
                console.setChanged();
            }
        }
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = Math.max(0, Math.min(MAX_TIER, tier));
        setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("Energy"));
        tier = Math.max(0, Math.min(MAX_TIER, tag.getInt("Tier")));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Tier", tier);
    }
}
