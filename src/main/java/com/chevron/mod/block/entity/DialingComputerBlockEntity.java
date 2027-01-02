package com.chevron.mod.block.entity;

import com.chevron.mod.ChevronConfig;
import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.DialingComputerBlock;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.network.ChevronNetwork;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dialing computer block entity. Stores FE and the last dialled address. A rising redstone
 * signal dials the stored address (or Abydos when none is stored) and pays the FE cost.
 * Losing the signal closes the gate it dialled.
 */
public class DialingComputerBlockEntity extends BlockEntity {
    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(
            ChevronConfig.RELAY_CAPACITY.get(),
            ChevronConfig.RELAY_TRANSFER.get(),
            0);
    private String storedId = "";
    private String storedCsv = "";
    private boolean lastSignal;
    private String lastStatus = "";

    public DialingComputerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DIALING_COMPUTER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DialingComputerBlockEntity computer) {
        if (level.isClientSide) {
            return;
        }
        boolean signal = level.hasNeighborSignal(pos);
        if (signal != computer.lastSignal) {
            computer.lastSignal = signal;
            if (signal) {
                computer.dialFromRedstone(level, pos);
            } else {
                computer.closeFromRedstone(level, pos);
            }
            computer.setChanged();
        }
        boolean lit = computer.energy.getEnergyStored() > 0;
        if (state.hasProperty(DialingComputerBlock.POWERED)
                && state.getValue(DialingComputerBlock.POWERED) != lit) {
            level.setBlock(pos, state.setValue(DialingComputerBlock.POWERED, lit), 3);
        }
    }

    public void setStoredAddress(GateAddress address) {
        this.storedId = address.id();
        this.storedCsv = address.csv();
        this.setChanged();
    }

    private GateAddress storedAddress() {
        if (storedCsv.isBlank()) {
            return null;
        }
        if (!storedId.isBlank()) {
            GateAddress known = GateAddresses.byId(storedId);
            if (known != null && known.csv().equals(storedCsv)) {
                return known;
            }
        }
        return ChevronNetwork.resolveAddress(GateAddresses.parse(storedCsv));
    }

    private void dialFromRedstone(Level level, BlockPos pos) {
        BlockPos gatePos = DhdBlock.findGate(level, pos, 6);
        if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
            lastStatus = "no_gate";
            return;
        }
        GateAddress address = storedAddress();
        if (address == null) {
            address = level.getGameRules().getBoolean(com.chevron.mod.ModGameRules.RANDOM_DIALING)
                    ? randomAddress(level) : GateAddresses.ABYDOS;
        }
        int cost = ChevronConfig.COMPUTER_DIAL_COST.get();
        if (energy.getEnergyStored() < cost) {
            lastStatus = "no_fe";
            return;
        }
        String failure = gate.startDial(address, address.symbols(), null);
        if (failure != null) {
            lastStatus = failure;
            return;
        }
        energy.useEnergy(cost);
        GateSavedData.get((net.minecraft.server.level.ServerLevel) level).addHistory(address);
        lastStatus = "dialled";
        level.playSound(null, pos, com.chevron.mod.registry.ModSounds.MANUAL_PAGE.get(),
                net.minecraft.sounds.SoundSource.BLOCKS, 0.6F, 0.8F);
    }

    /** Picks a random unknown seven-symbol address (generated world). */
    public static GateAddress randomAddress(Level level) {
        int[] symbols = new int[7];
        for (int attempt = 0; attempt < 20; attempt++) {
            for (int i = 0; i < 7; i++) {
                symbols[i] = level.random.nextInt(GateAddresses.SYMBOL_COUNT);
            }
            if (GateAddresses.bySymbols(symbols) == null) {
                break;
            }
        }
        return ChevronNetwork.resolveAddress(symbols);
    }

    private void closeFromRedstone(Level level, BlockPos pos) {
        BlockPos gatePos = DhdBlock.findGate(level, pos, 6);
        if (gatePos != null && level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate
                && gate.getState() != GateState.IDLE) {
            gate.close(true, true);
            lastStatus = "closed";
        }
    }

    public String getLastStatus() {
        return lastStatus;
    }

    public String getStoredCsv() {
        return storedCsv;
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("Energy"));
        storedId = tag.getString("StoredId");
        storedCsv = tag.getString("StoredCsv");
        lastSignal = tag.getBoolean("LastSignal");
        lastStatus = tag.getString("LastStatus");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putString("StoredId", storedId);
        tag.putString("StoredCsv", storedCsv);
        tag.putBoolean("LastSignal", lastSignal);
        tag.putString("LastStatus", lastStatus);
    }
}
