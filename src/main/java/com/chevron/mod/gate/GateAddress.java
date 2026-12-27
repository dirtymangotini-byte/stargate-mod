package com.chevron.mod.gate;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Arrays;

/**
 * A Stargate address with seven or eight symbols. Symbols are zero-based glyph indexes (0..38).
 */
public record GateAddress(String id, ResourceKey<Level> dimension, int[] symbols) {
    public GateAddress {
        if (symbols.length != 7 && symbols.length != 8) {
            throw new IllegalArgumentException("A Stargate address has 7 or 8 symbols");
        }
        symbols = symbols.clone();
    }

    @Override
    public int[] symbols() {
        return symbols.clone();
    }

    public boolean matches(int[] candidate) {
        return Arrays.equals(symbols, candidate);
    }

    public String csv() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < symbols.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(symbols[i]);
        }
        return builder.toString();
    }

    public Component displayName() {
        return Component.translatable("address.chevron." + id);
    }
}
