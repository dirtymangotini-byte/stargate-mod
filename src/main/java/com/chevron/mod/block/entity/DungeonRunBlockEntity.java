package com.chevron.mod.block.entity;

import com.chevron.mod.endgame.DungeonRuns;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Stores the address and seed of a seeded dungeon-run block. */
public final class DungeonRunBlockEntity extends BlockEntity {
    private String addressId = "abydos";
    private long seed = 1L;

    public DungeonRunBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DUNGEON_RUN.get(), pos, state);
    }

    public String addressId() {
        return addressId;
    }

    public long seed() {
        return seed;
    }

    public void setAddress(String addressId) {
        if (addressId != null && !addressId.isBlank()) {
            this.addressId = addressId;
            setChanged();
        }
    }

    public void setSeed(long seed) {
        this.seed = seed;
        setChanged();
    }

    public DungeonRuns.Run run() {
        return DungeonRuns.generate(addressId, seed);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("AddressId")) {
            addressId = tag.getString("AddressId");
        }
        seed = tag.getLong("RunSeed");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("AddressId", addressId);
        tag.putLong("RunSeed", seed);
    }
}
