package com.chevron.mod.api;

import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Minecraft-side bridge for the pure Java {@link ChevronApi}. */
public final class ChevronApiHooks {
    private ChevronApiHooks() {
    }

    public static void init() {
        ChevronApi.loadAddons();
    }

    public static Optional<GateAddress> gate(String id) {
        ChevronApi.GateDef def = ChevronApi.gate(id);
        return def == null ? Optional.empty() : Optional.of(toAddress(def));
    }

    public static Optional<GateAddress> gateBySymbols(int[] symbols) {
        ChevronApi.GateDef def = ChevronApi.gateBySymbols(symbols);
        return def == null ? Optional.empty() : Optional.of(toAddress(def));
    }

    private static GateAddress toAddress(ChevronApi.GateDef def) {
        ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(def.dimension()));
        return new GateAddress(def.id(), dimension, def.symbols());
    }

    public static String displayName(String id) {
        ChevronApi.GateDef def = ChevronApi.gate(id);
        return def == null ? null : def.displayName();
    }

    public static List<ChevronApi.TradeDef> tradesFor(String professionId) {
        List<ChevronApi.TradeDef> out = new ArrayList<>();
        for (ChevronApi.TradeDef trade : ChevronApi.trades()) {
            if (trade.profession().equalsIgnoreCase(professionId)) {
                out.add(trade);
            }
        }
        return out;
    }

    public static void geneRolled(Player player, boolean carrier) {
        ChevronApi.fire(ChevronApi.Event.GENE_ROLLED, player.getUUID().toString(), "carrier=" + carrier);
    }

    public static void gateTravel(Player player, ResourceKey<Level> destination) {
        ChevronApi.fire(ChevronApi.Event.GATE_TRAVEL, player.getUUID().toString(), destination.location().toString());
    }

    public static void treasureTaken(Player player, String treasure) {
        ChevronApi.fire(ChevronApi.Event.TREASURE_TAKEN, player.getUUID().toString(), treasure);
    }

    public static void raidStarted(Player player, String where) {
        ChevronApi.fire(ChevronApi.Event.RAID_STARTED, player == null ? "" : player.getUUID().toString(), where);
    }

    public static void dungeonRun(Player player, String title) {
        ChevronApi.fire(ChevronApi.Event.DUNGEON_RUN_STARTED, player == null ? "" : player.getUUID().toString(), title);
    }

    public static void galaxyRecordRead(Player player) {
        ChevronApi.fire(ChevronApi.Event.GALAXY_RECORD_READ, player == null ? "" : player.getUUID().toString(), "summary");
    }

    public static List<String> extraGalaxyLines(Player player) {
        return ChevronApi.extraGalaxyLines(player.getUUID().toString());
    }

    public static String apiSymbols(int[] symbols) {
        return GateAddresses.csv(symbols);
    }
}
