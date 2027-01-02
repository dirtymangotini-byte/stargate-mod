package com.chevron.mod.compat;

import com.chevron.mod.block.entity.GateInterfaceBlockEntity;
import net.neoforged.fml.ModList;

/**
 * Optional OpenComputers bridge. The module class is only loaded when OpenComputers is
 * present. With the mod absent every call returns null or false, so the game still runs.
 */
public final class OpenComputersCompat {
    public static final String MOD_ID = "opencomputers";

    public static boolean isLoaded() {
        try {
            return ModList.get() != null && ModList.get().isLoaded(MOD_ID);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Returns a module only when OpenComputers is loaded, otherwise null. */
    public static Object createModule(GateInterfaceBlockEntity anInterface) {
        if (!isLoaded() || anInterface == null) {
            return null;
        }
        try {
            Class<?> cls = Class.forName("com.chevron.mod.compat.OpenComputersModule");
            return cls.getConstructor(GateInterfaceBlockEntity.class).newInstance(anInterface);
        } catch (Throwable t) {
            return null;
        }
    }

    public static String[] methodNames() {
        return new String[]{"address", "status", "energy", "iris", "dial", "disconnect"};
    }

    private OpenComputersCompat() {
    }
}
