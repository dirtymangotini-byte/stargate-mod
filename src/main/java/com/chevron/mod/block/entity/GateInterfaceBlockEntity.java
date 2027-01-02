package com.chevron.mod.block.entity;

import com.chevron.mod.ChevronConfig;
import com.chevron.mod.block.GateInterfaceBlock;
import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.gate.GateSignal;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Gate Interface block entity. Faces a gate, holds FE and computes one of seven redstone
 * or comparator signals. Also backs the optional computer bridges.
 */
public final class GateInterfaceBlockEntity extends BlockEntity {
    public enum Mode {
        SEGMENT, CHEVRON, WORMHOLE, IRIS, ROTATION, INCOMING, POWER
    }

    private static final int MAX_EVENTS = 16;
    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(
            ChevronConfig.INTERFACE_CAPACITY.get(), 0, 0);
    private Mode mode = Mode.SEGMENT;
    private final Deque<String> events = new ArrayDeque<>();
    private int dialCooldown;
    private int irisCooldown;
    private int disconnectCooldown;
    private String lastState = "";
    private int lastIris = -1;

    public GateInterfaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GATE_INTERFACE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GateInterfaceBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        if (be.dialCooldown > 0) {
            be.dialCooldown--;
        }
        if (be.irisCooldown > 0) {
            be.irisCooldown--;
        }
        if (be.disconnectCooldown > 0) {
            be.disconnectCooldown--;
        }
        int room = be.energy.getMaxEnergyStored() - be.energy.getEnergyStored();
        if (room > 0) {
            int pulled = ChevronEnergy.pull(level, pos, room, false);
            if (pulled > 0) {
                be.energy.addEnergy(pulled);
                be.setChanged();
            }
        }
        BlockPos gp = be.gatePos();
        if (gp != null && level.getBlockEntity(gp) instanceof StargateBlockEntity gate) {
            String stateName = gate.getState().name() + (gate.isIncoming() ? "_INCOMING" : "");
            if (!stateName.equals(be.lastState)) {
                if (!be.lastState.isEmpty()) {
                    be.pushEvent("state " + stateName.toLowerCase());
                }
                be.lastState = stateName;
            }
            if (gate.getIrisOpenness() != be.lastIris) {
                if (be.lastIris >= 0) {
                    be.pushEvent("iris " + gate.getIrisOpenness());
                }
                be.lastIris = gate.getIrisOpenness();
            }
        }
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode == null ? Mode.SEGMENT : mode;
        setChanged();
    }

    public void cycleMode() {
        Mode[] values = Mode.values();
        setMode(values[(mode.ordinal() + 1) % values.length]);
    }

    public BlockPos gatePos() {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof GateInterfaceBlock)) {
            return null;
        }
        Direction facing = state.getValue(GateInterfaceBlock.FACING);
        for (int i = 1; i <= ChevronConfig.INTERFACE_RANGE.get(); i++) {
            BlockPos p = worldPosition.relative(facing, i);
            if (level != null && level.getBlockState(p).getBlock() instanceof StargateBlock) {
                return p;
            }
        }
        return null;
    }

    public int computeSignal(Level lvl) {
        Level use = lvl == null ? level : lvl;
        if (use == null) {
            return 0;
        }
        BlockPos gp = gatePos();
        if (gp == null || !(use.getBlockEntity(gp) instanceof StargateBlockEntity gate)) {
            return 0;
        }
        int value = switch (mode) {
            case SEGMENT -> Math.min(15, (int) Math.round(gate.getLockedChevrons() * 15.0 / 9.0));
            case CHEVRON -> switch (gate.getState()) {
                case IDLE -> 0;
                case DIALING -> Math.min(14, 1 + gate.getLockedChevrons() * 2);
                case OPENING -> 14;
                case ACTIVE -> 15;
            };
            case WORMHOLE -> GateSignal.value(gate.getState(), gate.isIncoming(), gate.isIrisClosed());
            case IRIS -> gate.getIrisOpenness();
            case ROTATION -> switch (gate.getBlockState().getValue(StargateBlock.FACING)) {
                case NORTH -> 0;
                case EAST -> 5;
                case SOUTH -> 10;
                case WEST -> 15;
                default -> 0;
            };
            case INCOMING -> gate.isIncoming() ? 15 : (gate.getState() == GateState.IDLE ? 0 : 5);
            case POWER -> {
                int cap = Math.max(1, ChevronConfig.GATE_CAPACITY.get());
                yield Math.max(0, Math.min(15, (int) Math.round(gate.getGateEnergy() * 15.0 / cap)));
            }
        };
        return Math.max(0, Math.min(15, value));
    }

    public void pushEvent(String event) {
        events.addFirst(event);
        while (events.size() > MAX_EVENTS) {
            events.removeLast();
        }
    }

    public String pollEvent() {
        return events.pollFirst();
    }

    public List<String> events() {
        return new ArrayList<>(events);
    }

    public int dialCooldown() {
        return dialCooldown;
    }

    public void startDialCooldown() {
        dialCooldown = ChevronConfig.INTERFACE_DIAL_COOLDOWN.get();
    }

    public int irisCooldown() {
        return irisCooldown;
    }

    public void startIrisCooldown() {
        irisCooldown = ChevronConfig.INTERFACE_IRIS_COOLDOWN.get();
    }

    public int disconnectCooldown() {
        return disconnectCooldown;
    }

    public void startDisconnectCooldown() {
        disconnectCooldown = ChevronConfig.INTERFACE_DISCONNECT_COOLDOWN.get();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("Energy"));
        try {
            mode = Mode.valueOf(tag.getString("Mode"));
        } catch (IllegalArgumentException e) {
            mode = Mode.SEGMENT;
        }
        dialCooldown = tag.getInt("DialCooldown");
        irisCooldown = tag.getInt("IrisCooldown");
        disconnectCooldown = tag.getInt("DisconnectCooldown");
        lastState = tag.getString("LastState");
        lastIris = tag.getInt("LastIris");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putString("Mode", mode.name());
        tag.putInt("DialCooldown", dialCooldown);
        tag.putInt("IrisCooldown", irisCooldown);
        tag.putInt("DisconnectCooldown", disconnectCooldown);
        tag.putString("LastState", lastState);
        tag.putInt("LastIris", lastIris);
    }
}
