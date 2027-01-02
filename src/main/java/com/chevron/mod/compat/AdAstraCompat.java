package com.chevron.mod.compat;

import com.chevron.mod.entity.ShipEntity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

import java.util.Locale;

/**
 * Optional Ad Astra bridge. It compiles soft and is off when Ad Astra is absent.
 * When present: ship cabins keep their passengers safe on worlds with no air, and
 * Chevron gate worlds map to Ad Astra planet ids for navigation. With Ad Astra absent
 * all helpers return safe defaults and the game still loads and runs.
 */
public final class AdAstraCompat {
    public static final String MOD_ID = "ad_astra";

    public static boolean isLoaded() {
        try {
            return ModList.get() != null && ModList.get().isLoaded(MOD_ID);
        } catch (Throwable t) {
            return false;
        }
    }

    /** True when the dimension is an Ad Astra space dimension with no breathable air. */
    public static boolean isNoAirWorld(Level level) {
        if (level == null) {
            return false;
        }
        ResourceLocation id = level.dimension().location();
        String path = id.getPath().toLowerCase(Locale.ROOT);
        return id.getNamespace().equals("ad_astra") || (id.getNamespace().equals("minecraft") && path.equals("the_end"))
                || path.contains("moon") || path.contains("mars") || path.contains("venus") || path.contains("orbit");
    }

    /**
     * Keeps ship cabin passengers safe on a no-air world when Ad Astra is loaded.
     * Returns true when life support was applied.
     */
    public static boolean protectCabin(ServerPlayer passenger, ShipEntity ship) {
        if (!isLoaded() || passenger == null || ship == null || !(passenger.level() instanceof ServerLevel level)) {
            return false;
        }
        if (!isNoAirWorld(level)) {
            return false;
        }
        if (ship.getControllingPassenger() == passenger || ship.getPassengers().contains(passenger)) {
            passenger.setAirSupply(passenger.getMaxAirSupply());
            return true;
        }
        return false;
    }

    /** Applies cabin life support to every passenger of a ship. Returns how many were protected. */
    public static int tickShipCabin(ShipEntity ship) {
        if (!isLoaded() || ship == null || !(ship.level() instanceof ServerLevel)) {
            return 0;
        }
        int protectedCount = 0;
        for (var passenger : ship.getPassengers()) {
            if (passenger instanceof ServerPlayer player && protectCabin(player, ship)) {
                protectedCount++;
            }
        }
        return protectedCount;
    }

    /**
     * Maps a Chevron gate world to an Ad Astra planet id when that mod is loaded.
     * Returns null when Ad Astra is absent or the world has no mapping.
     */
    public static ResourceLocation mapWorld(ResourceKey<Level> dimension) {
        if (!isLoaded() || dimension == null) {
            return null;
        }
        String path = dimension.location().getPath().toLowerCase(Locale.ROOT);
        String target = switch (path) {
            case "abydos" -> "ad_astra:mars";
            case "chulak" -> "ad_astra:mercury";
            case "lantea" -> "ad_astra:earth_orbit";
            case "dakara" -> "ad_astra:moon";
            case "langara" -> "ad_astra:venus";
            case "othala" -> "ad_astra:glacio";
            case "celestis" -> "ad_astra:earth_orbit";
            default -> null;
        };
        return target == null ? null : ResourceLocation.tryParse(target);
    }

    private AdAstraCompat() {
    }
}
