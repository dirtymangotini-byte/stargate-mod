package com.chevron.mod.block.entity;

import com.chevron.mod.endgame.GeneTrait;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Control chair with its own power supply. It recharges from ambient zero-point
 * energy and spends 500 FE of its own buffer for each dial.
 */
public final class ControlChairBlockEntity extends BlockEntity {
    public static final int CAPACITY = 4000;
    public static final int DIAL_COST = 500;
    public static final int RECHARGE = 10;
    private int energy = CAPACITY;

    public ControlChairBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONTROL_CHAIR.get(), pos, state);
    }

    public int energy() {
        return energy;
    }

    public void setEnergy(int value) {
        energy = Math.max(0, Math.min(CAPACITY, value));
        setChanged();
    }

    public void recharge() {
        if (energy < CAPACITY) {
            energy = Math.min(CAPACITY, energy + RECHARGE);
            setChanged();
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ControlChairBlockEntity chair) {
        if (!level.isClientSide) {
            chair.recharge();
        }
    }

    /** Uses the chair: gene carriers only, own power, dials the hidden expedition address. */
    public static boolean useChair(ServerLevel level, BlockPos pos, ServerPlayer player) {
        GateSavedData saved = GateSavedData.get(level);
        saved.discover("ancient_outpost");
        if (!GeneTrait.canUseGeneLocked(player)) {
            player.displayClientMessage(Component.translatable("message.chevron.gene_locked"), true);
            return false;
        }
        if (!(level.getBlockEntity(pos) instanceof ControlChairBlockEntity chair)) {
            return false;
        }
        BlockPos gatePos = com.chevron.mod.block.DhdBlock.findGate(level, pos, 12);
        if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof com.chevron.mod.block.entity.StargateBlockEntity gate)) {
            player.displayClientMessage(Component.translatable("message.chevron.chair_no_gate"), true);
            return false;
        }
        if (chair.energy < DIAL_COST) {
            player.displayClientMessage(Component.translatable("message.chevron.chair_no_power"), true);
            return false;
        }
        String result = gate.startDial(GateAddresses.EXPEDITION, GateAddresses.EXPEDITION.symbols(), player);
        if (result != null && !result.isEmpty()) {
            player.displayClientMessage(Component.translatable(result), true);
            return false;
        }
        chair.energy -= DIAL_COST;
        chair.setChanged();
        saved.discover(GateAddresses.EXPEDITION.id());
        player.displayClientMessage(Component.translatable("message.chevron.chair_dialled"), false);
        return true;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy = tag.getInt("Energy");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy);
    }
}
