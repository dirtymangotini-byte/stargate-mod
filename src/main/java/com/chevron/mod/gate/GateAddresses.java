package com.chevron.mod.gate;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;

/**
 * Known gate addresses. All symbol numbers are original Chevron choices.
 * Show planet addresses are hardcoded here. Unknown seven- or eight-symbol
 * addresses resolve to a deterministic generated world.
 */
public final class GateAddresses {
    public static final int SYMBOL_COUNT = 39;
    public static final int ADDRESS_LENGTH = 7;
    public static final int MAX_ADDRESS_LENGTH = 9;

    public static final GateAddress ABYDOS = new GateAddress("abydos", Abydos.DIMENSION,
            new int[]{26, 8, 13, 31, 5, 22, 35});
    public static final GateAddress CHULAK = new GateAddress("chulak", Chulak.DIMENSION,
            new int[]{4, 19, 33, 2, 27, 11, 36});
    public static final GateAddress DAKARA = new GateAddress("dakara", Dakara.DIMENSION,
            new int[]{12, 30, 6, 21, 37, 15, 1});
    public static final GateAddress CIMMERIA = new GateAddress("cimmeria", Cimmeria.DIMENSION,
            new int[]{7, 25, 34, 14, 39, 5, 18});
    public static final GateAddress LANGARA = new GateAddress("langara", Langara.DIMENSION,
            new int[]{10, 22, 35, 8, 28, 16, 3});
    public static final GateAddress LANTEA = new GateAddress("lantea", Lantea.DIMENSION,
            new int[]{11, 27, 36, 5, 20, 31, 14});
    // Othala uses an eight-symbol address.
    public static final GateAddress OTHALA = new GateAddress("othala", Othala.DIMENSION,
            new int[]{4, 18, 31, 9, 24, 37, 12, 6});
    public static final GateAddress CELESTIS = new GateAddress("celestis", Celestis.DIMENSION,
            new int[]{2, 23, 38, 13, 29, 6, 19});
    // Destiny uses a nine-symbol address and needs a charged ZPM in the dialler's inventory.
    public static final GateAddress DESTINY = new GateAddress("destiny", Destiny.DIMENSION,
            new int[]{1, 14, 26, 8, 33, 19, 5, 30, 22});
    public static final GateAddress OVERWORLD = new GateAddress("overworld", Level.OVERWORLD,
            new int[]{3, 17, 29, 9, 38, 12, 24});
    // v0.25.0 rule worlds.
    public static final GateAddress IGNIS = new GateAddress("ignis", com.chevron.mod.world.Ignis.DIMENSION,
            new int[]{13, 35, 7, 28, 21, 2, 37});
    public static final GateAddress TEMPEST = new GateAddress("tempest", com.chevron.mod.world.Tempest.DIMENSION,
            new int[]{8, 31, 16, 36, 23, 4, 29});

    // v0.26.0 endgame sites and the hidden expedition address.
    public static final GateAddress OUTPOST = new GateAddress("ancient_outpost", Abydos.DIMENSION,
            new int[]{15, 34, 9, 24, 6, 37, 20});
    public static final GateAddress DORMANT_SHIP = new GateAddress("dormant_ship", Lantea.DIMENSION,
            new int[]{5, 28, 14, 36, 2, 21, 33});
    public static final GateAddress EXPEDITION = new GateAddress("expedition", com.chevron.mod.world.Expedition.DIMENSION,
            new int[]{9, 32, 17, 6, 25, 38, 13});

    /** The show worlds a player starts without knowledge of. */
    public static final List<GateAddress> SHOW_WORLDS = List.of(ABYDOS, CHULAK, DAKARA, CIMMERIA,
            LANGARA, LANTEA, OTHALA, CELESTIS, DESTINY);

    public static final List<GateAddress> ALL = List.of(ABYDOS, CHULAK, DAKARA, CIMMERIA, LANGARA,
            LANTEA, OTHALA, CELESTIS, DESTINY, OVERWORLD, IGNIS, TEMPEST, OUTPOST, DORMANT_SHIP, EXPEDITION);

    /** Gate worlds that unknown addresses can reach (Destiny stays nine-symbol only). */
    private static final ResourceKey<Level>[] UNKNOWN_WORLDS = GeneratedWorlds.UNKNOWN_WORLDS;

    public static GateAddress byId(String id) {
        for (GateAddress address : ALL) {
            if (address.id().equalsIgnoreCase(id)) {
                return address;
            }
        }
        return com.chevron.mod.api.ChevronApiHooks.gate(id).orElse(null);
    }

    public static GateAddress bySymbols(int[] symbols) {
        for (GateAddress address : ALL) {
            if (address.matches(symbols)) {
                return address;
            }
        }
        return com.chevron.mod.api.ChevronApiHooks.gateBySymbols(symbols).orElse(null);
    }

    /**
     * Finds the dial destination for a symbol list. Show addresses match exactly.
     * Any other valid seven- or eight-symbol address maps to a generated world by a stable hash.
     * Returns null for invalid symbol lists and for unknown nine-symbol addresses.
     */
    public static GateAddress resolve(int[] symbols) {
        if (!validSymbols(symbols)) {
            return null;
        }
        GateAddress known = bySymbols(symbols);
        if (known != null) {
            return known;
        }
        for (com.chevron.mod.compat.ExtraGateAddresses.Entry entry : com.chevron.mod.compat.ExtraGateAddresses.all()) {
            if (Arrays.equals(entry.symbols(), symbols)) {
                return new GateAddress(entry.id().getPath(), entry.dimension(), symbols);
            }
        }
        if (symbols.length == 9) {
            return null;
        }
        GeneratedWorlds.Planet planet = GeneratedWorlds.fromSymbols(symbols);
        return new GateAddress(planet.key(), planet.dimension(), symbols);
    }

    public static GateAddress forDimension(ResourceKey<Level> dimension) {
        for (GateAddress address : ALL) {
            if (address.dimension().equals(dimension)) {
                return address;
            }
        }
        return null;
    }

    public static boolean isShowWorld(String id) {
        return byId(id) != null;
    }

    public static String csv(int[] symbols) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < symbols.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(symbols[i]);
        }
        return builder.toString();
    }

    public static String formatSymbols(int[] symbols) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < symbols.length; i++) {
            if (i > 0) {
                builder.append('-');
            }
            builder.append(String.format("%02d", symbols[i] + 1));
        }
        return builder.toString();
    }

    public static String englishName(String id) {
        return switch (id) {
            case "abydos" -> "Abydos";
            case "chulak" -> "Chulak";
            case "dakara" -> "Dakara";
            case "cimmeria" -> "Cimmeria";
            case "langara" -> "Langara";
            case "lantea" -> "Lantea";
            case "othala" -> "Othala";
            case "celestis" -> "Celestis";
            case "destiny" -> "Destiny";
            case "ignis" -> "Ignis";
            case "tempest" -> "Tempest";
            case "overworld" -> "Overworld";
            case "ancient_outpost" -> "Ancient Outpost";
            case "dormant_ship" -> "Dormant Ship Dock";
            case "expedition" -> "Lost Expedition Site";
            default -> {
                String apiName = com.chevron.mod.api.ChevronApiHooks.displayName(id);
                yield apiName == null ? id : apiName;
            }
        };
    }

    public static boolean validSymbols(int[] symbols) {
        if (symbols == null || symbols.length < ADDRESS_LENGTH || symbols.length > MAX_ADDRESS_LENGTH) {
            return false;
        }
        for (int symbol : symbols) {
            if (symbol < 0 || symbol >= SYMBOL_COUNT) {
                return false;
            }
        }
        return true;
    }

    public static int[] parse(String csv) {
        if (csv == null || csv.isBlank()) {
            return new int[0];
        }
        String[] parts = csv.split(",");
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                result[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException ex) {
                return new int[0];
            }
        }
        return result;
    }

    private GateAddresses() {
    }
}
