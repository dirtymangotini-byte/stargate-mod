package com.chevron.mod.compat;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Extra gate addresses loaded from data packs at data/&lt;namespace&gt;/chevron/gate_address/*.json.
 * Shape: {"dimension": "chevron:abydos", "symbols": [7 symbols 0..38], "name": "Optional name"}.
 */
public final class ExtraGateAddresses {
    public record Entry(ResourceLocation id, ResourceKey<Level> dimension, int[] symbols, String name) {
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    public static void clear() {
        ENTRIES.clear();
    }

    public static void add(ResourceLocation id, ResourceKey<Level> dimension, int[] symbols, String name) {
        ENTRIES.add(new Entry(id, dimension, symbols.clone(), name));
    }

    public static List<Entry> all() {
        return Collections.unmodifiableList(ENTRIES);
    }

    private ExtraGateAddresses() {
    }
}
