package com.chevron.mod.compat;

import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Optional FTB Quests bridge. Quest packs can listen for the entry point names listed in
 * entryPoints(). The bridge records events for a traveller and stays off when FTB Quests
 * is absent. It never loads an FTB class directly, so the game runs without that mod.
 */
public final class FtbQuestsCompat {
    public static final String MOD_ID = "ftbquests";
    private static final Map<UUID, List<String>> EVENTS = new HashMap<>();
    private static boolean testMode;

    public static void setTestMode(boolean on) {
        testMode = on;
    }

    public static boolean isLoaded() {
        try {
            return ModList.get() != null && ModList.get().isLoaded(MOD_ID);
        } catch (Throwable t) {
            return false;
        }
    }

    public static String[] entryPoints() {
        return new String[]{"chevron:gate_built", "chevron:gate_dialled", "chevron:gate_travel",
                "chevron:iris_moved", "chevron:iris_emitter", "chevron:shield_raised", "chevron:gdo_used"};
    }

    public static void record(ServerPlayer player, String event) {
        if (!isLoaded() && !testMode) {
            return;
        }
        if (player == null || event == null) {
            return;
        }
        EVENTS.computeIfAbsent(player.getUUID(), key -> new ArrayList<>()).add(event);
    }

    public static void clearEvents() {
        EVENTS.clear();
    }

    public static List<String> events(ServerPlayer player) {
        if (player == null) {
            return List.of();
        }
        return Collections.unmodifiableList(EVENTS.getOrDefault(player.getUUID(), List.of()));
    }

    public static void onDial(ServerLevel level, BlockPos pos, String addressId) {
        if (level == null) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) < 64.0 * 64.0) {
                record(player, "chevron:gate_dialled:" + addressId);
            }
        }
    }

    public static void onTravel(ServerPlayer player, String dimension) {
        record(player, "chevron:gate_travel:" + dimension);
    }

    public static void onIris(ServerLevel level, BlockPos pos, int openness) {
        if (level == null) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) < 64.0 * 64.0) {
                record(player, "chevron:iris_moved:" + openness);
            }
        }
    }

    public static void onShield(ServerLevel level, BlockPos pos, boolean active) {
        if (level == null) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) < 64.0 * 64.0) {
                record(player, "chevron:shield_raised:" + active);
            }
        }
    }

    private FtbQuestsCompat() {
    }
}
