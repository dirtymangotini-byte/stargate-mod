package com.chevron.mod.compat;

import com.chevron.mod.block.entity.GateInterfaceBlockEntity;
import com.chevron.mod.gate.GateComputerBridge;

/**
 * Module object returned by OpenComputersCompat only when OpenComputers is loaded.
 * It keeps the same small stable method set as the ComputerCraft peripheral.
 */
public final class OpenComputersModule {
    private final GateComputerBridge bridge;

    public OpenComputersModule(GateInterfaceBlockEntity anInterface) {
        this.bridge = new GateComputerBridge(anInterface);
    }

    public String address() {
        return bridge.address();
    }

    public String status() {
        return bridge.status();
    }

    public int energy() {
        return bridge.energy();
    }

    public String iris(String action) {
        return bridge.iris(action);
    }

    public String dial(String address) {
        return bridge.dial(address);
    }

    public String disconnect() {
        return bridge.disconnect();
    }
}
