package com.chevron.mod.block.entity;

import com.chevron.mod.block.NaquadahGeneratorBlock;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.compat.ZpmCharging;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Naquadah generator. Burns naquadah fuel to make NeoForge Energy (FE), pushes FE to
 * adjacent FE receivers and can charge a held ZPM with its FE buffer.
 */
public final class NaquadahGeneratorBlockEntity extends BlockEntity {
    private int fuelTicks;
    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(
            com.chevron.mod.ChevronConfig.GENERATOR_CAPACITY.get(),
            com.chevron.mod.ChevronConfig.GENERATOR_RECEIVE_PER_TICK.get(),
            com.chevron.mod.ChevronConfig.GENERATOR_PUSH_PER_TICK.get());

    public NaquadahGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NAQUADAH_GENERATOR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, NaquadahGeneratorBlockEntity generator) {
        if (level.isClientSide) {
            return;
        }
        int before = generator.energy.getEnergyStored();
        if (generator.fuelTicks > 0) {
            generator.fuelTicks--;
            generator.energy.addEnergy(com.chevron.mod.ChevronConfig.GENERATOR_FE_PER_TICK.get());
            if (generator.fuelTicks == 0 && state.getValue(NaquadahGeneratorBlock.LIT)) {
                level.setBlock(pos, state.setValue(NaquadahGeneratorBlock.LIT, false), 3);
            }
        }
        ChevronEnergy.push(level, pos, generator.energy, com.chevron.mod.ChevronConfig.GENERATOR_PUSH_PER_TICK.get());
        if (generator.energy.getEnergyStored() != before || generator.fuelTicks > 0) {
            generator.setChanged();
        }
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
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

    /**
     * Charges the held ZPM from this generator's FE buffer.
     */
    public void chargeZpm(ItemStack zpm, Player player) {
        if (ZpmItem.getCharge(zpm) >= ZpmItem.MAX_CHARGE) {
            player.displayClientMessage(Component.translatable("message.chevron.reactor_zpm_full"), true);
            return;
        }
        int added = ZpmCharging.charge(energy, zpm);
        if (added <= 0) {
            player.displayClientMessage(Component.translatable("message.chevron.zpm_needs_energy",
                    com.chevron.mod.ChevronConfig.ZPM_FE_PER_UNIT.get()), true);
            return;
        }
        setChanged();
        player.displayClientMessage(Component.translatable("message.chevron.reactor_zpm_recharged",
                ZpmItem.getChargePercent(zpm)), true);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fuelTicks = tag.getInt("FuelTicks");
        energy.setEnergy(tag.getInt("Energy"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FuelTicks", fuelTicks);
        tag.putInt("Energy", energy.getEnergyStored());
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
