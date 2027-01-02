package com.chevron.mod.gate;

import com.chevron.mod.block.entity.GateInterfaceBlockEntity;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.compat.FtbQuestsCompat;
import com.chevron.mod.network.ChevronNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Small stable bridge shared by the ComputerCraft peripheral and the optional
 * OpenComputers module. Methods: address, status, energy, iris, dial, disconnect.
 * Every state-changing call has a cooldown and pushes an event to the interface queue.
 */
public final class GateComputerBridge {
    private static final String RATE_LIMITED = "rate_limited";
    private final GateInterfaceBlockEntity anInterface;

    public GateComputerBridge(GateInterfaceBlockEntity anInterface) {
        this.anInterface = anInterface;
    }

    public static String[] methodNames() {
        return new String[]{"address", "status", "energy", "iris", "dial", "disconnect"};
    }

    public String address() {
        StargateBlockEntity gate = gate();
        if (gate == null) {
            return "no_gate";
        }
        int[] symbols = gate.getDialSymbols();
        if (symbols == null || symbols.length == 0) {
            return "idle";
        }
        return GateAddresses.csv(symbols);
    }

    public String status() {
        StargateBlockEntity gate = gate();
        if (gate == null) {
            return "no_gate";
        }
        return gate.getState().name().toLowerCase() + (gate.isIncoming() ? "_incoming" : "");
    }

    public int energy() {
        return anInterface.getEnergyStorage().getEnergyStored();
    }

    public String iris(String action) {
        StargateBlockEntity gate = gate();
        if (gate == null) {
            return "no_gate";
        }
        String act = action == null ? "state" : action.trim().toLowerCase();
        if (act.equals("state") || act.equals("get")) {
            return String.valueOf(gate.getIrisOpenness());
        }
        if (!act.equals("open") && !act.equals("close")) {
            return "bad_action";
        }
        if (anInterface.irisCooldown() > 0) {
            return RATE_LIMITED;
        }
        boolean close = act.equals("close");
        gate.setIrisOpenness(close ? 0 : 15);
        anInterface.startIrisCooldown();
        anInterface.pushEvent("iris " + gate.getIrisOpenness());
        return "ok";
    }

    public String dial(String address) {
        StargateBlockEntity gate = gate();
        if (gate == null) {
            return "no_gate";
        }
        if (anInterface.dialCooldown() > 0) {
            return RATE_LIMITED;
        }
        GateAddress target = resolve(address);
        if (target == null) {
            return "bad_address";
        }
        String failure = gate.startDial(target, target.symbols(), null);
        if (failure != null) {
            anInterface.pushEvent("dial failed " + failure);
            return failure;
        }
        if (gate.getLevel() instanceof ServerLevel serverLevel) {
            GateSavedData.get(serverLevel).addHistory(target);
            FtbQuestsCompat.onDial(serverLevel, gate.getBlockPos(), target.id());
        }
        anInterface.startDialCooldown();
        anInterface.pushEvent("dial ok " + target.id());
        return "ok";
    }

    public String disconnect() {
        StargateBlockEntity gate = gate();
        if (gate == null) {
            return "no_gate";
        }
        if (anInterface.disconnectCooldown() > 0) {
            return RATE_LIMITED;
        }
        if (gate.getState() == GateState.IDLE) {
            return "idle";
        }
        gate.close(true, true);
        anInterface.startDisconnectCooldown();
        anInterface.pushEvent("disconnect ok");
        return "ok";
    }

    public String call(String method, Object... args) {
        return switch (method == null ? "" : method) {
            case "address" -> address();
            case "status" -> status();
            case "energy" -> String.valueOf(energy());
            case "iris" -> iris(args.length > 0 ? String.valueOf(args[0]) : "state");
            case "dial" -> dial(args.length > 0 ? String.valueOf(args[0]) : "");
            case "disconnect" -> disconnect();
            default -> "unknown_method";
        };
    }

    private StargateBlockEntity gate() {
        Level level = anInterface.getLevel();
        BlockPos gp = anInterface.gatePos();
        if (level != null && gp != null && level.getBlockEntity(gp) instanceof StargateBlockEntity gate) {
            return gate;
        }
        return null;
    }

    private static GateAddress resolve(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        GateAddress known = GateAddresses.byId(raw.trim().toLowerCase());
        if (known != null) {
            return known;
        }
        int[] symbols = GateAddresses.parse(raw);
        if (!GateAddresses.validSymbols(symbols)) {
            return null;
        }
        GateAddress direct = GateAddresses.bySymbols(symbols);
        return direct != null ? direct : ChevronNetwork.resolveAddress(symbols);
    }
}
