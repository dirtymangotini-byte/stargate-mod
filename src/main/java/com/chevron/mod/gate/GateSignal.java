package com.chevron.mod.gate;

import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Redstone comparator signal for a Stargate, DHD or Dialing Computer.
 * 0 = idle, 3 = dialling, 5 = incoming, 6 = kawoosh opening, 10 = active, 15 = active with iris closed.
 */
public final class GateSignal {
    public static int value(GateState state, boolean incoming, boolean irisClosed) {
        return switch (state) {
            case IDLE -> 0;
            case DIALING -> incoming ? 5 : 3;
            case OPENING -> 6;
            case ACTIVE -> irisClosed ? 15 : 10;
        };
    }

    public static int atGate(Level level, BlockPos gatePos) {
        if (gatePos != null && level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate) {
            return value(gate.getState(), gate.isIncoming(), gate.isIrisClosed());
        }
        return 0;
    }

    public static int near(Level level, BlockPos around, int radius) {
        return atGate(level, DhdBlock.findGate(level, around, radius));
    }

    private GateSignal() {
    }
}
