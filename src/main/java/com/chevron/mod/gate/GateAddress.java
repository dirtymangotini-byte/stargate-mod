package com.chevron.mod.gate;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Arrays;

/**
 * A Stargate address with seven, eight or nine symbols. Symbols are zero-based glyph indexes (0..38).
 */
public record GateAddress(String id, ResourceKey<Level> dimension, int[] symbols) {
    public GateAddress {
        if (symbols.length < 7 || symbols.length > 9) {
            throw new IllegalArgumentException("A Stargate address has 7, 8 or 9 symbols");
        }
        symbols = symbols.clone();
    }

    public boolean requiresZpm() {
        return symbols.length == 9;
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
