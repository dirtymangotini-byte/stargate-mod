package com.chevron.mod;

import net.minecraft.world.level.GameRules;

/** Game rules added by Chevron. */
public final class ModGameRules {
    /** When true, redstone dialling with no stored address picks a random unknown address. */
    public static final GameRules.Key<GameRules.BooleanValue> RANDOM_DIALING =
            GameRules.register("chevronRandomDialing", GameRules.Category.MISC, GameRules.BooleanValue.create(false));

    public static void init() {
        // Loading this class registers the rule.
    }

    private ModGameRules() {
    }
}
