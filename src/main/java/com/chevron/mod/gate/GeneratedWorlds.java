package com.chevron.mod.gate;

import com.chevron.mod.Chevron;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.Arrays;

/**
 * Deterministic generated worlds for addresses that are not show addresses.
 * The same 7- or 8-symbol address always gives the same world name, dimension,
 * civilization, era and biome.
 */
public final class GeneratedWorlds {
    public static final String[] CIVILIZATIONS = {"wraith_cull", "jaffa_garrison", "goauld_outpost", "free_humans", "ori"};
    public static final String[] ERAS = {"stone", "bronze", "iron", "gunpowder", "industrial", "ww2"};
    public static final String[] BIOMES = {"plains", "desert", "taiga", "savanna", "swamp", "snowy"};

    /** Gate worlds that unknown addresses can reach (Destiny stays nine-symbol only). */
    public static final ResourceKey<Level>[] UNKNOWN_WORLDS = new ResourceKey[]{
            Abydos.DIMENSION, Chulak.DIMENSION, Dakara.DIMENSION, Cimmeria.DIMENSION,
            Langara.DIMENSION, Lantea.DIMENSION, Othala.DIMENSION, Celestis.DIMENSION
    };

    public record Planet(String key, ResourceKey<Level> dimension, int[] symbols,
                         String civilization, String era, String biome, String defaultName) {
        public String csv() {
            return GateAddresses.csv(symbols);
        }

        public Component civilizationName() {
            return Component.translatable("planet.chevron.civ." + civilization);
        }

        public Component eraName() {
            return Component.translatable("planet.chevron.era." + era);
        }

        public Component biomeName() {
            return Component.translatable("planet.chevron.biome." + biome);
        }

        public Component describe() {
            return Component.translatable("message.chevron.planet_lore", defaultName,
                    civilizationName(), eraName(), biomeName());
        }
    }

    public static Planet fromSymbols(int[] symbols) {
        int hash = Arrays.hashCode(symbols);
        ResourceKey<Level> dimension = UNKNOWN_WORLDS[Math.floorMod(hash, UNKNOWN_WORLDS.length)];
        String civ = CIVILIZATIONS[Math.floorMod(hash >>> 3, CIVILIZATIONS.length)];
        String era = ERAS[Math.floorMod(hash >>> 7, ERAS.length)];
        String biome = BIOMES[Math.floorMod(hash >>> 11, BIOMES.length)];
        String key = "gen_" + Integer.toHexString(hash) + "_" + symbols.length;
        int designation = Math.floorMod(hash >>> 5, 8) + 2;
        int number = Math.floorMod(hash >>> 13, 900) + 100;
        String name = "P" + designation + "X-" + number;
        return new Planet(key, dimension, symbols, civ, era, biome, name);
    }

    public static ResourceKey<Level> overworld() {
        return Level.OVERWORLD;
    }

    /** True for the eight gate worlds that unknown addresses can reach. */
    public static boolean isGeneratedDimension(ResourceKey<Level> dimension) {
        for (ResourceKey<Level> key : UNKNOWN_WORLDS) {
            if (key.equals(dimension)) {
                return true;
            }
        }
        return false;
    }

    public static ResourceLocation idOf(String path) {
        return ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, path);
    }

    private GeneratedWorlds() {
    }
}
