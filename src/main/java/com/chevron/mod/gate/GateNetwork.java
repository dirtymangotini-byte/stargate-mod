package com.chevron.mod.gate;

import com.chevron.mod.ChevronConfig;
import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Chevron gate network model: galaxies, regions, galaxy membership of each dimension and
 * the seven, eight and nine symbol travel rules. Data packs can add galaxies, regions,
 * symbol sets, points of origin, address tables, gate variants and gate generation rules.
 */
public final class GateNetwork {
    public static final String MILKY_WAY = "milky_way";
    public static final String PEGASUS = "pegasus";
    public static final String ORI = "ori";
    public static final String UNIVERSE = "universe";

    public enum GateKind {
        MILKY_WAY(39, true, true, true),
        PEGASUS(36, true, true, false),
        UNIVERSE(36, false, true, true),
        TOLLAN(38, true, true, false),
        CLASSIC(39, true, false, false);

        public final int symbolLimit;
        public final boolean allowSeven;
        public final boolean allowEight;
        public final boolean allowNine;

        GateKind(int symbolLimit, boolean allowSeven, boolean allowEight, boolean allowNine) {
            this.symbolLimit = symbolLimit;
            this.allowSeven = allowSeven;
            this.allowEight = allowEight;
            this.allowNine = allowNine;
        }

        public boolean allows(int length) {
            if (length > symbolLimit) {
                return false;
            }
            return switch (length) {
                case 7 -> allowSeven;
                case 8 -> allowEight;
                case 9 -> allowNine;
                default -> false;
            };
        }

        public static GateKind of(BlockState state) {
            if (state.is(ModBlocks.PEGASUS_STARGATE.get())) {
                return PEGASUS;
            }
            if (state.is(ModBlocks.UNIVERSE_STARGATE.get())) {
                return UNIVERSE;
            }
            if (state.is(ModBlocks.TOLLAN_STARGATE.get())) {
                return TOLLAN;
            }
            if (state.is(ModBlocks.CLASSIC_STARGATE.get())) {
                return CLASSIC;
            }
            return MILKY_WAY;
        }

        public String id() {
            return name().toLowerCase();
        }
    }

    public record Galaxy(String id, String name, String symbolSet, String pointOfOrigin) {
    }

    public record Region(String id, String galaxy, Set<String> dimensions, String pointOfOrigin, String addressTable) {
    }

    public record SymbolSet(String id, int count) {
    }

    public record AddressTable(String id, String galaxy, int[] symbols, String dimension, String name) {
    }

    public record Variant(String id, String gateType, String galaxy, String region) {
    }

    public record GateGeneration(String id, String galaxy, String region, int weight, boolean hasDhd) {
    }

    private static final Map<String, Galaxy> GALAXIES = new LinkedHashMap<>();
    private static final Map<String, Region> REGIONS = new LinkedHashMap<>();
    private static final Map<String, String> DIMENSION_GALAXY = new LinkedHashMap<>();
    private static final Map<String, String> DIMENSION_REGION = new LinkedHashMap<>();
    private static final Map<String, SymbolSet> SYMBOL_SETS = new LinkedHashMap<>();
    private static final Map<String, String> POINTS_OF_ORIGIN = new LinkedHashMap<>();
    private static final Map<String, AddressTable> ADDRESS_TABLES = new LinkedHashMap<>();
    private static final Map<String, Variant> VARIANTS = new LinkedHashMap<>();
    private static final Map<String, GateGeneration> GENERATION = new LinkedHashMap<>();
    private static final Set<String> DATAPACK_GALAXIES = new LinkedHashSet<>();
    private static final Set<String> DATAPACK_REGIONS = new LinkedHashSet<>();
    private static final Map<String, Galaxy> BASE_GALAXIES = new LinkedHashMap<>();
    private static final Map<String, Region> BASE_REGIONS = new LinkedHashMap<>();
    private static final Map<String, String> BASE_DIM_GALAXY = new LinkedHashMap<>();
    private static final Map<String, String> BASE_DIM_REGION = new LinkedHashMap<>();
    private static long rebuildCount;

    static {
        SYMBOL_SETS.put("milky_way", new SymbolSet("milky_way", 39));
        SYMBOL_SETS.put("pegasus", new SymbolSet("pegasus", 36));
        POINTS_OF_ORIGIN.put("milky_way", "3");
        POINTS_OF_ORIGIN.put("pegasus", "1");
        addGalaxy(new Galaxy(MILKY_WAY, "Milky Way", "milky_way", "earth"));
        addGalaxy(new Galaxy(PEGASUS, "Pegasus", "pegasus", "lantea"));
        addGalaxy(new Galaxy(ORI, "Ori Galaxy", "milky_way", "celestis"));
        addGalaxy(new Galaxy(UNIVERSE, "Universe", "milky_way", "destiny"));
        addRegion(new Region("abydos_region", MILKY_WAY, Set.of(dimId(Abydos.DIMENSION)), "abydos", "milky_way"));
        addRegion(new Region("chulak_region", MILKY_WAY, Set.of(dimId(Chulak.DIMENSION)), "chulak", "milky_way"));
        addRegion(new Region("dakara_region", MILKY_WAY, Set.of(dimId(Dakara.DIMENSION)), "dakara", "milky_way"));
        addRegion(new Region("cimmeria_region", MILKY_WAY, Set.of(dimId(Cimmeria.DIMENSION)), "cimmeria", "milky_way"));
        addRegion(new Region("langara_region", MILKY_WAY, Set.of(dimId(Langara.DIMENSION)), "langara", "milky_way"));
        addRegion(new Region("earth_region", MILKY_WAY, Set.of(dimId(Level.OVERWORLD)), "earth", "milky_way"));
        addRegion(new Region("lantea_region", PEGASUS, Set.of(dimId(Lantea.DIMENSION)), "lantea", "pegasus"));
        addRegion(new Region("othala_region", PEGASUS, Set.of(dimId(Othala.DIMENSION)), "othala", "pegasus"));
        addRegion(new Region("celestis_region", ORI, Set.of(dimId(Celestis.DIMENSION)), "celestis", "milky_way"));
        addRegion(new Region("destiny_region", UNIVERSE, Set.of(dimId(Destiny.DIMENSION)), "destiny", "universe"));
        addRegion(new Region("ignis_region", MILKY_WAY, Set.of(dimId(com.chevron.mod.world.Ignis.DIMENSION)), "ignis", "milky_way"));
        addRegion(new Region("tempest_region", MILKY_WAY, Set.of(dimId(com.chevron.mod.world.Tempest.DIMENSION)), "tempest", "milky_way"));
        addRegion(new Region("expedition_region", MILKY_WAY, Set.of(dimId(com.chevron.mod.world.Expedition.DIMENSION)), "expedition", "milky_way"));
        BASE_GALAXIES.putAll(GALAXIES);
        BASE_REGIONS.putAll(REGIONS);
        BASE_DIM_GALAXY.putAll(DIMENSION_GALAXY);
        BASE_DIM_REGION.putAll(DIMENSION_REGION);
    }

    /** Clears one data pack category before that category reloads. */
    public static void clearCategory(String category) {
        switch (category) {
            case "galaxy" -> {
                GALAXIES.clear();
                GALAXIES.putAll(BASE_GALAXIES);
                DATAPACK_GALAXIES.clear();
            }
            case "address_region" -> {
                REGIONS.clear();
                REGIONS.putAll(BASE_REGIONS);
                DIMENSION_GALAXY.clear();
                DIMENSION_GALAXY.putAll(BASE_DIM_GALAXY);
                DIMENSION_REGION.clear();
                DIMENSION_REGION.putAll(BASE_DIM_REGION);
                DATAPACK_REGIONS.clear();
            }
            case "address_table" -> ADDRESS_TABLES.clear();
            case "variant" -> VARIANTS.clear();
            case "gate_generation" -> GENERATION.clear();
            default -> {
            }
        }
    }

    private static String dimId(ResourceKey<Level> key) {
        return key.location().toString();
    }

    private static void addGalaxy(Galaxy galaxy) {
        GALAXIES.put(galaxy.id(), galaxy);
    }

    private static void addRegion(Region region) {
        REGIONS.put(region.id(), region);
        for (String dim : region.dimensions()) {
            DIMENSION_GALAXY.put(dim, region.galaxy());
            DIMENSION_REGION.put(dim, region.id());
        }
    }

    /** Data pack galaxy entry: {"id": "...", "name": "...", "symbolSet": "...", "pointOfOrigin": "..."}. */
    public static void putGalaxy(String id, String name, String symbolSet, String pointOfOrigin) {
        DATAPACK_GALAXIES.add(id);
        addGalaxy(new Galaxy(id, name == null || name.isBlank() ? id : name,
                symbolSet == null ? MILKY_WAY : symbolSet,
                pointOfOrigin == null ? "earth" : pointOfOrigin));
        rebuildCount++;
    }

    /** Data pack region entry: {"id": "...", "galaxy": "...", "dimensions": [...], "pointOfOrigin": "...", "addressTable": "..."}. */
    public static void putRegion(String id, String galaxy, Set<String> dimensions, String pointOfOrigin, String addressTable) {
        DATAPACK_REGIONS.add(id);
        addRegion(new Region(id, galaxy == null ? MILKY_WAY : galaxy, Set.copyOf(dimensions),
                pointOfOrigin == null ? "earth" : pointOfOrigin, addressTable == null ? "milky_way" : addressTable));
        rebuildCount++;
    }

    public static void putSymbolSet(String id, int count) {
        SYMBOL_SETS.put(id, new SymbolSet(id, Math.max(1, Math.min(64, count))));
    }

    public static void putPointOfOrigin(String galaxy, String glyph) {
        POINTS_OF_ORIGIN.put(galaxy, glyph);
    }

    public static void putAddressTable(String id, String galaxy, int[] symbols, String dimension, String name) {
        if (symbols == null || symbols.length < 7 || symbols.length > 9) {
            return;
        }
        ADDRESS_TABLES.put(id, new AddressTable(id, galaxy, symbols.clone(), dimension, name));
    }

    public static void putVariant(String id, String gateType, String galaxy, String region) {
        VARIANTS.put(id, new Variant(id, gateType, galaxy, region));
    }

    public static void putGateGeneration(String id, String galaxy, String region, int weight, boolean hasDhd) {
        GENERATION.put(id, new GateGeneration(id, galaxy, region, Math.max(1, weight), hasDhd));
    }

    /** Clears all data pack additions, then the next reload adds them again. */
    public static void clearDatapack() {
        for (String id : DATAPACK_GALAXIES) {
            GALAXIES.remove(id);
        }
        for (String id : DATAPACK_REGIONS) {
            REGIONS.remove(id);
        }
        DATAPACK_GALAXIES.clear();
        DATAPACK_REGIONS.clear();
        ADDRESS_TABLES.clear();
        VARIANTS.clear();
        GENERATION.clear();
    }

    /** Galaxy id for a dimension. Generated worlds map by a stable hash. */
    public static String galaxyOf(ResourceKey<Level> dimension) {
        String id = dimId(dimension);
        String galaxy = DIMENSION_GALAXY.get(id);
        if (galaxy != null) {
            return galaxy;
        }
        if (GeneratedWorlds.isGeneratedDimension(dimension)) {
            int hash = Math.floorMod(id.hashCode(), 3);
            return hash == 0 ? MILKY_WAY : hash == 1 ? PEGASUS : ORI;
        }
        return MILKY_WAY;
    }

    public static String regionOf(ResourceKey<Level> dimension) {
        String region = DIMENSION_REGION.get(dimId(dimension));
        if (region != null) {
            return region;
        }
        String galaxy = galaxyOf(dimension);
        return "datapack_" + galaxy + "_" + dimension.location().getPath();
    }

    public static String galaxyName(String id) {
        Galaxy galaxy = GALAXIES.get(id);
        return galaxy == null ? id : galaxy.name();
    }

    public static Galaxy galaxy(String id) {
        return GALAXIES.get(id);
    }

    public static Region region(String id) {
        return REGIONS.get(id);
    }

    public static List<Galaxy> galaxies() {
        return List.copyOf(GALAXIES.values());
    }

    public static List<Region> regions() {
        return List.copyOf(REGIONS.values());
    }

    public static SymbolSet symbolSet(String id) {
        return SYMBOL_SETS.get(id);
    }

    public static String pointOfOrigin(String galaxy) {
        return POINTS_OF_ORIGIN.getOrDefault(galaxy, "earth");
    }

    public static Map<String, AddressTable> addressTables() {
        return Map.copyOf(ADDRESS_TABLES);
    }

    public static Map<String, Variant> variants() {
        return Map.copyOf(VARIANTS);
    }

    public static Map<String, GateGeneration> generation() {
        return Map.copyOf(GENERATION);
    }

    public static long rebuildCount() {
        return rebuildCount;
    }

    /** Rebuilds the network index from saved gates and returns the gate count. */
    public static int rebuild(MinecraftServer server, GateSavedData saved) {
        rebuildCount++;
        int count = 0;
        for (ServerLevel level : server.getAllLevels()) {
            for (BlockPos pos : saved.positions(level)) {
                if (level.getBlockEntity(pos) instanceof StargateBlockEntity) {
                    count++;
                }
            }
        }
        saved.addLog("Network rebuild: " + count + " gate(s), " + GALAXIES.size() + " galax(ies), "
                + REGIONS.size() + " region(s)");
        return count;
    }

    public static String summary() {
        return "galaxies=" + GALAXIES.size() + ", regions=" + REGIONS.size()
                + ", symbolSets=" + SYMBOL_SETS.size() + ", addressTables=" + ADDRESS_TABLES.size()
                + ", variants=" + VARIANTS.size() + ", generation=" + GENERATION.size();
    }

    /**
     * Checks the symbol count and gate type pair rules. Returns null when the pair is valid,
     * or the feedback code that explains the failure. Caller checks ZPM for nine symbols.
     */
    public static DialFeedback validate(GateKind sourceKind, GateKind targetKind,
                                        ResourceKey<Level> sourceDim, ResourceKey<Level> targetDim,
                                        int length) {
        if (length < 7 || length > 9) {
            return DialFeedback.INVALID_ADDRESS;
        }
        if (!sourceKind.allows(length) || !targetKind.allows(length)) {
            return DialFeedback.GATE_TYPE_MISMATCH;
        }
        if (sourceDim.equals(targetDim) && !ChevronConfig.GATE_ALLOW_SAME_WORLD.get()) {
            return DialFeedback.SAME_WORLD;
        }
        boolean crossType = sourceKind != targetKind;
        if (crossType && !ChevronConfig.GATE_ALLOW_CROSS_TYPE.get()) {
            return DialFeedback.GATE_TYPE_MISMATCH;
        }
        String sourceGalaxy = galaxyOf(sourceDim);
        String targetGalaxy = galaxyOf(targetDim);
        if (length == 9) {
            return null;
        }
        if (targetGalaxy.equals(UNIVERSE)) {
            return DialFeedback.NINE_CHEVRON_ONLY;
        }
        if (length == 8) {
            if (crossType && !ChevronConfig.GATE_ALLOW_EIGHT_CROSS_TYPE.get()) {
                return DialFeedback.GATE_TYPE_MISMATCH;
            }
            if (sourceGalaxy.equals(targetGalaxy) && !ChevronConfig.GATE_ALLOW_EIGHT_SAME_GALAXY.get()) {
                return DialFeedback.EIGHT_SAME_GALAXY;
            }
            return null;
        }
        // Seven symbols: same galaxy, or Earth dials out to another galaxy when enabled.
        boolean earth = sourceDim.equals(Level.OVERWORLD);
        if (!sourceGalaxy.equals(targetGalaxy) && !(earth && ChevronConfig.GATE_ALLOW_SEVEN_FROM_EARTH.get())) {
            return DialFeedback.WRONG_GALAXY;
        }
        return null;
    }

    /**
     * Picks the preferred gate when several registered gates share an address. Score is
     * usage count, then a DHD close by, then the gate the address layout points at.
     */
    public static BlockPos pickPreferred(ServerLevel targetLevel, GateSavedData saved,
                                         @Nullable BlockPos fallback, @Nullable BlockPos sourcePos,
                                         @Nullable ResourceKey<Level> sourceDim) {
        if (!ChevronConfig.GATE_PREFERRED_ENABLED.get()) {
            return fallback;
        }
        BlockPos best = null;
        int bestScore = Integer.MIN_VALUE;
        List<BlockPos> candidates = new ArrayList<>(saved.positions(targetLevel));
        if (fallback != null && !candidates.contains(fallback)) {
            candidates.add(fallback);
        }
        for (BlockPos pos : candidates) {
            if (sourcePos != null && sourceDim != null
                    && targetLevel.dimension().equals(sourceDim) && pos.equals(sourcePos)) {
                continue;
            }
            if (!(targetLevel.getBlockEntity(pos) instanceof StargateBlockEntity gate)
                    || gate.getState() != GateState.IDLE) {
                continue;
            }
            int score = saved.usage(targetLevel, pos);
            boolean dhd = DhdBlock.findGate(targetLevel, pos, 6) != null;
            if (dhd) {
                score += 2;
            }
            if (pos.equals(fallback)) {
                score += 1;
            }
            if (score > bestScore) {
                bestScore = score;
                best = pos;
            }
        }
        return best == null ? fallback : best;
    }

    private GateNetwork() {
    }
}
