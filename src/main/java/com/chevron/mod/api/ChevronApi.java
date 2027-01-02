package com.chevron.mod.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.function.Function;

/**
 * Small, stable addon entry point for Chevron. This class uses only Java types.
 * Register worlds, gates, villager trades and galaxy record lines, and listen to
 * the documented events. With nothing registered, Chevron behaves exactly as before.
 */
public final class ChevronApi {
    private static final Map<String, WorldDef> WORLDS = new LinkedHashMap<>();
    private static final Map<String, GateDef> GATES = new LinkedHashMap<>();
    private static final List<TradeDef> TRADES = new ArrayList<>();
    private static final Map<String, RecordDef> RECORDS = new LinkedHashMap<>();
    private static final Map<Event, List<Listener>> LISTENERS = new EnumMap<>(Event.class);
    private static boolean loaded;

    private ChevronApi() {
    }

    /** A world known to Chevron. {@code dimension} is a full resource id such as chevron:abydos. */
    public record WorldDef(String id, String dimension, String displayName, String galaxy, String region) {
    }

    /** A dialable gate address. {@code symbols} are 7, 8 or 9 numbers in the range 0..38. */
    public record GateDef(String id, String worldId, String dimension, String displayName, int[] symbols) {
        public GateDef {
            symbols = symbols.clone();
        }

        @Override
        public int[] symbols() {
            return symbols.clone();
        }
    }

    /** A villager trade. {@code profession} is a full id such as chevron:traveler or minecraft:farmer. */
    public record TradeDef(String profession, int level, String costItem, int costCount, String resultItem, int resultCount) {
    }

    /** One extra line in the galaxy record book. The function receives the player UUID string. */
    public record RecordDef(String key, String label, Function<String, String> value) {
    }

    /** Documented events. The detail text is event-specific and safe to show in a log. */
    public enum Event {
        GATE_TRAVEL,
        TREASURE_TAKEN,
        RAID_STARTED,
        GENE_ROLLED,
        DUNGEON_RUN_STARTED,
        GALAXY_RECORD_READ
    }

    /** Event listener. {@code playerId} is the player UUID string, or empty for global events. */
    public interface Listener {
        void onEvent(Event event, String playerId, String detail);
    }

    public static void registerWorld(WorldDef world) {
        WORLDS.put(world.id(), world);
    }

    public static void registerGate(GateDef gate) {
        GATES.put(gate.id(), gate);
    }

    public static void registerTrade(TradeDef trade) {
        TRADES.add(trade);
    }

    public static void registerGalaxyRecord(RecordDef record) {
        RECORDS.put(record.key(), record);
    }

    public static void on(Event event, Listener listener) {
        LISTENERS.computeIfAbsent(event, key -> new ArrayList<>()).add(listener);
    }

    public static void fire(Event event, String playerId, String detail) {
        for (Listener listener : LISTENERS.getOrDefault(event, List.of())) {
            try {
                listener.onEvent(event, playerId == null ? "" : playerId, detail == null ? "" : detail);
            } catch (RuntimeException ignored) {
                // An addon must not break the base mod.
            }
        }
    }

    public static WorldDef world(String id) {
        return WORLDS.get(id);
    }

    public static GateDef gate(String id) {
        return GATES.get(id);
    }

    public static GateDef gateBySymbols(int[] symbols) {
        for (GateDef gate : GATES.values()) {
            if (Arrays.equals(gate.symbols(), symbols)) {
                return gate;
            }
        }
        return null;
    }

    public static List<WorldDef> worlds() {
        return List.copyOf(WORLDS.values());
    }

    public static List<GateDef> gates() {
        return List.copyOf(GATES.values());
    }

    public static List<TradeDef> trades() {
        return List.copyOf(TRADES);
    }

    public static List<RecordDef> galaxyRecords() {
        return List.copyOf(RECORDS.values());
    }

    public static List<String> extraGalaxyLines(String playerUuid) {
        List<String> lines = new ArrayList<>();
        for (RecordDef record : RECORDS.values()) {
            String value = record.value().apply(playerUuid);
            lines.add(record.label() + ": " + (value == null ? "none" : value));
        }
        return lines;
    }

    /** Registers one addon instance directly. */
    public static void register(ChevronAddon addon) {
        addon.register(new ChevronApi());
    }

    /** Loads addons declared with META-INF/services. Safe to call more than once. */
    public static void loadAddons() {
        if (loaded) {
            return;
        }
        loaded = true;
        for (ChevronAddon addon : ServiceLoader.load(ChevronAddon.class)) {
            register(addon);
        }
    }

    /** Clears all registrations. Used by tests to check the no-addon baseline. */
    public static void clearForTests() {
        WORLDS.clear();
        GATES.clear();
        TRADES.clear();
        RECORDS.clear();
        LISTENERS.clear();
    }

    public static Map<String, WorldDef> worldMap() {
        return Collections.unmodifiableMap(WORLDS);
    }
}
