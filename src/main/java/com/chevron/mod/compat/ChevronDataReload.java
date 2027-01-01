package com.chevron.mod.compat;

import com.chevron.mod.Chevron;
import com.google.gson.Gson;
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
import java.util.Map;

/** Loads data-pack gate addresses from data/&lt;namespace&gt;/chevron/gate_address/*.json. */
@EventBusSubscriber(modid = Chevron.MOD_ID)
public final class ChevronDataReload {
    private static final Gson GSON = new Gson();

    private ChevronDataReload() {
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new Listener());
    }

    private static final class Listener extends SimpleJsonResourceReloadListener {
        Listener() {
            super(GSON, "chevron/gate_address");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager resourceManager,
                             ProfilerFiller profiler) {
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
