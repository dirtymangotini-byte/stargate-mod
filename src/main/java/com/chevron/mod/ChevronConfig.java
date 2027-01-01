package com.chevron.mod;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config for Chevron FE values. Server owners can change FE costs, capacities
 * and rates in config/chevron-common.toml. Defaults match the documented values.
 */
public final class ChevronConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue GENERATOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue GENERATOR_CAPACITY;
    public static final ModConfigSpec.IntValue GENERATOR_PUSH_PER_TICK;
    public static final ModConfigSpec.IntValue GENERATOR_RECEIVE_PER_TICK;

    public static final ModConfigSpec.IntValue REACTOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue REACTOR_CAPACITY;
    public static final ModConfigSpec.IntValue REACTOR_PUSH_PER_TICK;
    public static final ModConfigSpec.IntValue REACTOR_RECEIVE_PER_TICK;

    public static final ModConfigSpec.IntValue ZPM_FE_PER_UNIT;

    public static final ModConfigSpec.IntValue RINGS_CAPACITY;
    public static final ModConfigSpec.IntValue RINGS_TELEPORT_COST;

    public static final ModConfigSpec.IntValue IRIS_CAPACITY;
    public static final ModConfigSpec.IntValue IRIS_MOVE_COST;

    public static final ModConfigSpec.IntValue SHIELD_CAPACITY;
    public static final ModConfigSpec.IntValue SHIELD_RAISE_COST;
    public static final ModConfigSpec.IntValue SHIELD_DRAIN_PER_SECOND;

    public static final ModConfigSpec.IntValue GATE_OPEN_SECONDS;
    public static final ModConfigSpec.IntValue SHIP_HULL_HEALTH;
    public static final ModConfigSpec.IntValue SHIP_CRASH_DAMAGE;
    public static final ModConfigSpec.IntValue SHIP_SHIELD_BASE;
    public static final ModConfigSpec.IntValue SHIP_SHIELD_REGEN_DELAY;
    public static final ModConfigSpec.IntValue SHIP_SHIELD_REGEN_PER_SECOND;
    public static final ModConfigSpec.IntValue REACTOR_MAX_HEAT;
    public static final ModConfigSpec.IntValue RELAY_CAPACITY;
    public static final ModConfigSpec.IntValue RELAY_TRANSFER;
    public static final ModConfigSpec.IntValue COMPUTER_DIAL_COST;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        GENERATOR_FE_PER_TICK = builder.comment("FE made per tick by a fuelled Naquadah Generator.")
                .defineInRange("generatorFePerTick", 40, 1, 1_000_000);
        GENERATOR_CAPACITY = builder.comment("Naquadah Generator FE buffer size.")
                .defineInRange("generatorCapacity", 100_000, 1, 2_000_000_000);
        GENERATOR_PUSH_PER_TICK = builder.comment("Max FE a generator pushes to neighbours each tick.")
                .defineInRange("generatorPushPerTick", 80, 1, 2_000_000_000);
        GENERATOR_RECEIVE_PER_TICK = builder.comment("Max FE a generator accepts from other mods each tick.")
                .defineInRange("generatorReceivePerTick", 1_000, 0, 2_000_000_000);

        REACTOR_FE_PER_TICK = builder.comment("FE made per tick by an online Naquadah Reactor.")
                .defineInRange("reactorFePerTick", 400, 1, 1_000_000);
        REACTOR_CAPACITY = builder.comment("Naquadah Reactor FE buffer size.")
                .defineInRange("reactorCapacity", 1_000_000, 1, 2_000_000_000);
        REACTOR_PUSH_PER_TICK = builder.comment("Max FE a reactor pushes to neighbours each tick.")
                .defineInRange("reactorPushPerTick", 400, 1, 2_000_000_000);
        REACTOR_RECEIVE_PER_TICK = builder.comment("Max FE a reactor accepts from other mods each tick.")
                .defineInRange("reactorReceivePerTick", 4_000, 0, 2_000_000_000);

        ZPM_FE_PER_UNIT = builder.comment("FE needed for 0.1% of ZPM charge.")
                .defineInRange("zpmFePerUnit", 200, 1, 1_000_000);

        RINGS_CAPACITY = builder.comment("Transport Rings FE buffer size.")
                .defineInRange("ringsCapacity", 20_000, 1, 2_000_000_000);
        RINGS_TELEPORT_COST = builder.comment("FE cost of one Transport Rings teleport.")
                .defineInRange("ringsTeleportCost", 5_000, 0, 2_000_000_000);

        IRIS_CAPACITY = builder.comment("Iris Control FE buffer size.")
                .defineInRange("irisCapacity", 5_000, 1, 2_000_000_000);
        IRIS_MOVE_COST = builder.comment("FE cost of one iris move.")
                .defineInRange("irisMoveCost", 1_000, 0, 2_000_000_000);

        SHIELD_CAPACITY = builder.comment("City Shield Core FE buffer size.")
                .defineInRange("shieldCapacity", 100_000, 1, 2_000_000_000);
        SHIELD_RAISE_COST = builder.comment("FE cost to raise the city shield.")
                .defineInRange("shieldRaiseCost", 10_000, 0, 2_000_000_000);
        GATE_OPEN_SECONDS = builder.comment("Seconds an open gate stays open before it closes. 0 means it never closes on its own.")
                .defineInRange("gateOpenSeconds", 30, 0, 3600);
        SHIP_HULL_HEALTH = builder.comment("Base hull health of a ship, scaled by ship size.")
                .defineInRange("shipHullHealth", 100, 10, 100000);
        SHIP_CRASH_DAMAGE = builder.comment("Hull damage from one fast crash.")
                .defineInRange("shipCrashDamage", 8, 0, 100000);
        SHIP_SHIELD_BASE = builder.comment("Base shield points of a ship, scaled by ship size.")
                .defineInRange("shipShieldBase", 50, 0, 100000);
        SHIP_SHIELD_REGEN_DELAY = builder.comment("Ticks after a shield hit before it starts to recharge.")
                .defineInRange("shipShieldRegenDelay", 80, 0, 100000);
        SHIP_SHIELD_REGEN_PER_SECOND = builder.comment("Shield points recharged each second after the delay.")
                .defineInRange("shipShieldRegenPerSecond", 10, 0, 100000);
        REACTOR_MAX_HEAT = builder.comment("Heat at which the reactor overheats and goes offline.")
                .defineInRange("reactorMaxHeat", 100, 10, 100000);
        RELAY_CAPACITY = builder.comment("FE buffer size of a Power Relay.")
                .defineInRange("relayCapacity", 5_000, 1, 2_000_000_000);
        RELAY_TRANSFER = builder.comment("FE a Power Relay moves to each neighbour per tick.")
                .defineInRange("relayTransfer", 200, 1, 2_000_000_000);
        COMPUTER_DIAL_COST = builder.comment("FE a Dialing Computer takes per dial.")
                .defineInRange("computerDialCost", 500, 0, 2_000_000_000);
        SHIELD_DRAIN_PER_SECOND = builder.comment("FE drained per second while the city shield is raised.")
                .defineInRange("shieldDrainPerSecond", 100, 0, 2_000_000_000);
        SPEC = builder.build();
    }

    private ChevronConfig() {
    }
}
