package com.chevron.mod.compat;

import com.chevron.mod.Chevron;
import com.chevron.mod.gate.GateNetwork;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * Loads Chevron data-pack files:
 * chevron/gate_address, chevron/galaxy, chevron/address_region (region), chevron/symbols,
 * chevron/point_of_origin, chevron/address_table, chevron/variant and chevron/gate_generation.
 */
@EventBusSubscriber(modid = Chevron.MOD_ID)
public final class ChevronDataReload {
    private static final Gson GSON = new Gson();

    private ChevronDataReload() {
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new Listener("chevron/gate_address", null));
        event.addListener(new Listener("chevron/galaxy", (id, obj) -> GateNetwork.putGalaxy(
                id.getPath(), str(obj, "name", id.getPath()), str(obj, "symbolSet", "milky_way"),
                str(obj, "pointOfOrigin", "earth"))));
        event.addListener(new Listener("chevron/address_region", (id, obj) -> {
            Set<String> dimensions = new LinkedHashSet<>();
            if (obj.has("dimensions") && obj.get("dimensions").isJsonArray()) {
                JsonArray array = obj.getAsJsonArray("dimensions");
                for (JsonElement element : array) {
                    dimensions.add(element.getAsString());
                }
            } else if (obj.has("dimension")) {
                dimensions.add(obj.get("dimension").getAsString());
            }
            GateNetwork.putRegion(id.getPath(), str(obj, "galaxy", GateNetwork.MILKY_WAY), dimensions,
                    str(obj, "pointOfOrigin", "earth"), str(obj, "addressTable", "milky_way"));
        }));
        event.addListener(new Listener("chevron/symbols", (id, obj) -> {
            int count = obj.has("count") ? obj.get("count").getAsInt()
                    : obj.has("symbols") && obj.get("symbols").isJsonArray()
                    ? obj.getAsJsonArray("symbols").size() : 39;
            GateNetwork.putSymbolSet(id.getPath(), count);
        }));
        event.addListener(new Listener("chevron/point_of_origin", (id, obj) -> GateNetwork.putPointOfOrigin(
                str(obj, "galaxy", id.getPath()), str(obj, "glyph", str(obj, "symbol", "0")))));
        event.addListener(new Listener("chevron/address_table", (id, obj) -> {
            if (!obj.has("symbols") || !obj.get("symbols").isJsonArray()) {
                return;
            }
            JsonArray array = obj.getAsJsonArray("symbols");
            int[] symbols = new int[array.size()];
            for (int i = 0; i < symbols.length; i++) {
                symbols[i] = array.get(i).getAsInt();
            }
            GateNetwork.putAddressTable(id.getPath(), str(obj, "galaxy", GateNetwork.MILKY_WAY), symbols,
                    str(obj, "dimension", Level.OVERWORLD.location().toString()), str(obj, "name", id.getPath()));
        }));
        event.addListener(new Listener("chevron/variant", (id, obj) -> GateNetwork.putVariant(
                id.getPath(), str(obj, "gateType", "milky_way"), str(obj, "galaxy", GateNetwork.MILKY_WAY),
                str(obj, "region", ""))));
        event.addListener(new Listener("chevron/gate_generation", (id, obj) -> GateNetwork.putGateGeneration(
                id.getPath(), str(obj, "galaxy", GateNetwork.MILKY_WAY), str(obj, "region", ""),
                obj.has("weight") ? obj.get("weight").getAsInt() : 1,
                !obj.has("hasDhd") || obj.get("hasDhd").getAsBoolean())));
    }

    private static String str(JsonObject obj, String key, String fallback) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : fallback;
    }

    private static final class Listener extends SimpleJsonResourceReloadListener {
        private final String folder;
        private final BiConsumer<ResourceLocation, JsonObject> consumer;

        Listener(String folder, BiConsumer<ResourceLocation, JsonObject> consumer) {
            super(GSON, folder);
            this.folder = folder;
            this.consumer = consumer;
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager resourceManager,
                             ProfilerFiller profiler) {
            if (consumer == null) {
                applyGateAddresses(map);
                return;
            }
            GateNetwork.clearCategory(folder.substring("chevron/".length()));
            map.forEach((id, json) -> {
                try {
                    consumer.accept(id, json.getAsJsonObject());
                } catch (RuntimeException e) {
                    Chevron.LOGGER.warn("Skipped bad Chevron data pack file {}: {}", id, e.getMessage());
                }
            });
        }

        private void applyGateAddresses(Map<ResourceLocation, JsonElement> map) {
            ExtraGateAddresses.clear();
            map.forEach((id, json) -> {
                try {
                    JsonObject obj = json.getAsJsonObject();
                    ResourceLocation dimId = ResourceLocation.parse(obj.get("dimension").getAsString());
                    JsonElement symbolsEl = obj.get("symbols");
                    if (symbolsEl == null || !symbolsEl.isJsonArray()) {
                        return;
                    }
                    int[] symbols = new int[symbolsEl.getAsJsonArray().size()];
                    if (symbols.length < 7 || symbols.length > 9) {
                        return;
                    }
                    for (int i = 0; i < symbols.length; i++) {
                        int value = symbolsEl.getAsJsonArray().get(i).getAsInt();
                        if (value < 0 || value >= 39) {
                            return;
                        }
                        symbols[i] = value;
                    }
                    String name = obj.has("name") ? obj.get("name").getAsString() : id.getPath();
                    ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, dimId);
                    ExtraGateAddresses.add(id, dimension, symbols, name);
                } catch (RuntimeException e) {
                    Chevron.LOGGER.warn("Skipped bad gate address data pack file {}: {}", id, e.getMessage());
                }
            });
        }
    }
}
