package com.chevron.mod.gate;

import com.chevron.mod.ChevronConfig;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.block.entity.ZpmHubBlockEntity;
import com.chevron.mod.item.ZpmItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * Optional gate energy model. Off by default. When on, dialling pays an open cost
 * and the origin gate pays a sustain cost each tick while the wormhole is open.
 * Cost scales with within-dimension distance tier, cross-dimension travel and
 * eight or nine symbol addresses. ZPM Hubs near a gate can pay in place of the gate buffer.
 */
public final class GateEnergy {
    public enum PayFrom {
        ORIGIN,
        DESTINATION,
        BOTH
    }

    public static boolean enabled() {
        return ChevronConfig.GATE_ENERGY_MODEL.get();
    }

    public static PayFrom payFrom() {
        return ChevronConfig.GATE_ENERGY_PAY_FROM.get();
    }

    public static double symbolMultiplier(int symbols) {
        if (symbols >= 9) {
            return ChevronConfig.GATE_ENERGY_NINE_SYMBOL_MULTIPLIER.get();
        }
        if (symbols == 8) {
            return ChevronConfig.GATE_ENERGY_EIGHT_SYMBOL_MULTIPLIER.get();
        }
        return 1.0;
    }

    public static double distanceMultiplier(double distance, boolean sameDimension) {
        if (!sameDimension) {
            return ChevronConfig.GATE_ENERGY_CROSS_DIM_MULTIPLIER.get();
        }
        if (distance <= ChevronConfig.GATE_ENERGY_CLOSE_DISTANCE.get()) {
            return ChevronConfig.GATE_ENERGY_CLOSE_MULTIPLIER.get();
        }
        if (distance <= ChevronConfig.GATE_ENERGY_FAR_DISTANCE.get()) {
            return ChevronConfig.GATE_ENERGY_MID_MULTIPLIER.get();
        }
        return ChevronConfig.GATE_ENERGY_FAR_MULTIPLIER.get();
    }

    public static int multiplierPercent(double distance, boolean sameDimension, int symbols) {
        return (int) Math.round(distanceMultiplier(distance, sameDimension)
                * symbolMultiplier(symbols) * 100.0);
    }

    /** Base cost scaled by distance tier, dimension and symbol count. */
    public static int scaledCost(int baseCost, double distance, boolean sameDimension, int symbols) {
        if (baseCost <= 0) {
            return 0;
        }
        return Math.max(0, (int) Math.round(baseCost * distanceMultiplier(distance, sameDimension)
                * symbolMultiplier(symbols)));
    }

    public static int openCost(ServerLevel origin, BlockPos originPos, ServerLevel dest, BlockPos destPos, int symbols) {
        if (!enabled()) {
            return 0;
        }
        boolean same = origin == dest;
        double distance = same ? Math.sqrt(originPos.distSqr(destPos)) : 0.0;
        return scaledCost(ChevronConfig.GATE_ENERGY_OPEN_COST.get(), distance, same, symbols);
    }

    /** Sustain cost per tick for an open wormhole. */
    public static int sustainCost(ServerLevel origin, BlockPos originPos, ServerLevel dest, BlockPos destPos, int symbols) {
        if (!enabled()) {
            return 0;
        }
        boolean same = origin == dest;
        double distance = same ? Math.sqrt(originPos.distSqr(destPos)) : 0.0;
        return scaledCost(ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.get(), distance, same, symbols);
    }

    public static int hubFe(ServerLevel level, BlockPos gatePos) {
        ZpmHubBlockEntity hub = ZpmHubBlockEntity.nearest(level, gatePos, ChevronConfig.GATE_ENERGY_HUB_RANGE.get());
        return hub == null ? 0 : hub.availableFe();
    }

    public static int available(ServerLevel level, BlockPos gatePos, StargateBlockEntity gate) {
        return gate.getGateEnergy() + hubFe(level, gatePos);
    }

    public static void drain(ServerLevel level, BlockPos gatePos, StargateBlockEntity gate, int amount) {
        int left = amount;
        int fromGate = Math.min(left, gate.getGateEnergy());
        gate.useGateEnergy(fromGate);
        left -= fromGate;
        if (left > 0) {
            ZpmHubBlockEntity hub = ZpmHubBlockEntity.nearest(level, gatePos, ChevronConfig.GATE_ENERGY_HUB_RANGE.get());
            if (hub != null) {
                hub.drawFe(left);
            }
        }
    }

    /** Pays a cost from the chosen payer side(s). */
    public static boolean pay(int cost, ServerLevel originLevel, BlockPos originPos, StargateBlockEntity originGate,
                              ServerLevel destLevel, BlockPos destPos, StargateBlockEntity destGate) {
        if (cost <= 0) {
            return true;
        }
        int originAvail = available(originLevel, originPos, originGate);
        int destAvail = destLevel != null && destGate != null && destPos != null
                ? available(destLevel, destPos, destGate) : 0;
        switch (payFrom()) {
            case ORIGIN -> {
                if (originAvail < cost) {
                    return false;
                }
                drain(originLevel, originPos, originGate, cost);
                return true;
            }
            case DESTINATION -> {
                if (destAvail < cost) {
                    return false;
                }
                drain(destLevel, destPos, destGate, cost);
                return true;
            }
            default -> {
                if (originAvail + destAvail < cost) {
                    return false;
                }
                int fromOrigin = Math.min(cost, originAvail);
                if (fromOrigin > 0) {
                    drain(originLevel, originPos, originGate, fromOrigin);
                }
                int left = cost - fromOrigin;
                if (left > 0) {
                    drain(destLevel, destPos, destGate, left);
                }
                return true;
            }
        }
    }

    /** Pay the open cost when a dial starts. Returns true when paid or the model is off. */
    public static boolean payOpen(ServerLevel originLevel, BlockPos originPos, StargateBlockEntity originGate,
                                  ServerLevel destLevel, BlockPos destPos, StargateBlockEntity destGate, int symbols) {
        int cost = openCost(originLevel, originPos, destLevel, destPos, symbols);
        return pay(cost, originLevel, originPos, originGate, destLevel, destPos, destGate);
    }

    /**
     * Pays one tick of sustain cost for an active outgoing wormhole. Returns false
     * when the chosen payer cannot pay, so the gate must close.
     */
    public static boolean paySustain(ServerLevel level, BlockPos pos, StargateBlockEntity gate) {
        int cost = gate.getSustainCost();
        if (cost <= 0) {
            return true;
        }
        BlockPos partnerPos = gate.getLinkPos();
        var partnerDim = gate.getLinkDim();
        if (partnerPos == null || partnerDim == null) {
            return true;
        }
        ServerLevel destLevel = level.getServer().getLevel(partnerDim);
        StargateBlockEntity partner = destLevel != null
                && destLevel.getBlockEntity(partnerPos) instanceof StargateBlockEntity other ? other : null;
        return pay(cost, level, pos, gate, destLevel, partnerPos, partner);
    }

    /** Text shown in the gate screen and printed by /chevron power audit. */
    public static String audit(ServerLevel level, BlockPos gatePos, StargateBlockEntity gate) {
        int hubFe = hubFe(level, gatePos);
        return "Power: model=" + (enabled() ? "on" : "off")
                + " pay=" + payFrom().name().toLowerCase()
                + " gateFE=" + gate.getGateEnergy() + "/" + ChevronConfig.GATE_CAPACITY.get()
                + " hubFE=" + hubFe
                + " open=" + ChevronConfig.GATE_ENERGY_OPEN_COST.get()
                + " sustain=" + ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.get() + "/t"
                + " activeSustain=" + gate.getSustainCost() + "/t";
    }

    public static String modelSummary() {
        return "model=" + (enabled() ? "on" : "off")
                + ", payFrom=" + payFrom().name().toLowerCase()
                + ", openCost=" + ChevronConfig.GATE_ENERGY_OPEN_COST.get()
                + ", sustainPerTick=" + ChevronConfig.GATE_ENERGY_SUSTAIN_PER_TICK.get()
                + ", closeTier=" + ChevronConfig.GATE_ENERGY_CLOSE_DISTANCE.get()
                + ", farTier=" + ChevronConfig.GATE_ENERGY_FAR_DISTANCE.get()
                + ", multipliers=" + ChevronConfig.GATE_ENERGY_CLOSE_MULTIPLIER.get() + "/"
                + ChevronConfig.GATE_ENERGY_MID_MULTIPLIER.get() + "/"
                + ChevronConfig.GATE_ENERGY_FAR_MULTIPLIER.get()
                + ", crossDim=" + ChevronConfig.GATE_ENERGY_CROSS_DIM_MULTIPLIER.get()
                + ", symbols8=" + ChevronConfig.GATE_ENERGY_EIGHT_SYMBOL_MULTIPLIER.get()
                + ", symbols9=" + ChevronConfig.GATE_ENERGY_NINE_SYMBOL_MULTIPLIER.get();
    }

    /** True when a ZPM has enough charge to pay the ZPM cost. */
    public static boolean hasZpm(ServerLevel level, BlockPos gatePos, StargateBlockEntity gate, ItemStack stack) {
        if (isUsableZpm(stack) && ZpmItem.getCharge(stack) >= GatePower.ZPM_COST) {
            return true;
        }
        ZpmHubBlockEntity hub = ZpmHubBlockEntity.nearest(level, gatePos, ChevronConfig.GATE_ENERGY_HUB_RANGE.get());
        return hub != null && hub.totalCharge() >= GatePower.ZPM_COST;
    }

    public static boolean isUsableZpm(ItemStack stack) {
        return !stack.isEmpty() && stack.is(com.chevron.mod.registry.ModItems.ZPM.get());
    }

    private GateEnergy() {
    }
}
