package com.chevron.mod.compat;

import com.chevron.mod.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Optional compatibility bridge for TaCZ (Timeless and Classics Zero).
 * TaCZ is not required. When it is installed, the Chevron P90 and MP5 look up the
 * matching TaCZ gun definition and use its fire-rate value for real automatic fire.
 * Every call is guarded, so the guns still work as plain Chevron items when TaCZ is
 * missing. No TaCZ code or assets are copied; TaCZ is used as an optional dependency only.
 */
public final class TaczCompat {
    public static final String MOD_ID = "tacz";

    public static boolean isLoaded() {
        try {
            return ModList.get() != null && ModList.get().isLoaded(MOD_ID);
        } catch (Throwable t) {
            return false;
        }
    }

    /** TaCZ gun id for one of our firearms, or null for other items. */
    public static String gunIdFor(ItemStack stack) {
        if (stack == null) {
            return null;
        }
        if (stack.is(ModItems.P90.get())) {
            return "tacz:p90";
        }
        if (stack.is(ModItems.MP5.get())) {
            return "tacz:mp5a5";
        }
        return null;
    }

    /**
     * Fire interval in ticks from the matching TaCZ gun definition, or -1 when TaCZ
     * is not installed or has no matching gun entry.
     */
    public static int fireIntervalTicks(ItemStack stack) {
        if (!isLoaded()) {
            return -1;
        }
        String gunId = gunIdFor(stack);
        if (gunId == null) {
            return -1;
        }
        try {
            ResourceLocation id = ResourceLocation.parse(gunId);
            Class<?> api = Class.forName("com.tacz.guns.api.TimelessAPI");
            Method lookup = api.getMethod("getCommonGunIndex", ResourceLocation.class);
            Object result = lookup.invoke(null, id);
            if (!(result instanceof Optional<?> optional) || optional.isEmpty()) {
                return -1;
            }
            Object index = optional.get();
            Object data = index.getClass().getMethod("getGunData").invoke(index);
            for (String name : new String[]{"getRoundsPerMinute", "getFireRate", "getRpm"}) {
                try {
                    Object value = data.getClass().getMethod(name).invoke(data);
                    if (value instanceof Number number && number.doubleValue() > 0.0) {
                        return Math.max(1, (int) Math.round(1200.0 / number.doubleValue()));
                    }
                } catch (NoSuchMethodException ignored) {
                    // Try the next known getter name.
                }
            }
        } catch (Throwable ignored) {
            // TaCZ API changed or is not ready: fall back to plain Chevron gun behaviour.
        }
        return -1;
    }

    private TaczCompat() {
    }
}
