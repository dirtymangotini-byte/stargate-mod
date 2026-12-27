package com.chevron.mod.block.entity;

import com.chevron.mod.block.NaquadahGeneratorBlock;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class NaquadahGeneratorBlockEntity extends BlockEntity {
    private int fuelTicks;

    public NaquadahGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NAQUADAH_GENERATOR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, NaquadahGeneratorBlockEntity generator) {
        if (level.isClientSide) {
            return;
        }
        if (generator.fuelTicks > 0) {
            generator.fuelTicks--;
            if (generator.fuelTicks == 0 && state.getValue(NaquadahGeneratorBlock.LIT)) {
                level.setBlock(pos, state.setValue(NaquadahGeneratorBlock.LIT, false), 3);
            }
            generator.setChanged();
        }
    }

    public int getFuelTicks() {
        return fuelTicks;
    }

    public int getFuelSeconds() {
        return (fuelTicks + 19) / 20;
    }

    public boolean isLit() {
        return fuelTicks > 0;
    }

    public void addFuel(int ticks) {
        fuelTicks += ticks;
        if (level != null) {
            BlockState state = getBlockState();
            if (!state.getValue(NaquadahGeneratorBlock.LIT)) {
                level.setBlock(worldPosition, state.setValue(NaquadahGeneratorBlock.LIT, true), 3);
            }
        }
        setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fuelTicks = tag.getInt("FuelTicks");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FuelTicks", fuelTicks);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
