package com.chevron.mod.compat;

import com.chevron.mod.block.entity.GateInterfaceBlockEntity;
import com.chevron.mod.gate.GateComputerBridge;
import net.neoforged.fml.ModList;

/**
 * Optional ComputerCraft (CC:Tweaked) bridge. It compiles with no CC classes and stays
 * off when ComputerCraft is absent. When present, the interface exposes a peripheral
 * named "chevron_gate" with the stable methods address, status, energy, iris, dial and
 * disconnect through GateComputerBridge. Events are queued on the interface.
 */
public final class ComputerCraftCompat {
    public static final String MOD_ID = "computercraft";
    public static final String PERIPHERAL_TYPE = "chevron_gate";

    public static boolean isLoaded() {
        try {
            return ModList.get() != null && ModList.get().isLoaded(MOD_ID);
        } catch (Throwable t) {
            return false;
        }
    }

    public static String[] methodNames() {
        return GateComputerBridge.methodNames();
    }

    /** Safe call used by the peripheral adapter and by the self-test. */
    public static String call(GateInterfaceBlockEntity anInterface, String method, Object... args) {
        if (anInterface == null) {
            return "no_gate";
        }
        return new GateComputerBridge(anInterface).call(method, args);
    }

    private ComputerCraftCompat() {
    }
}
