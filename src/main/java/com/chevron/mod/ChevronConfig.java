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

    public static final ModConfigSpec.IntValue IRIS_BASIC_MAX_HEAT, IRIS_ADVANCED_MAX_HEAT, IRIS_HEAT_PER_MOVE, IRIS_COOL_PER_SECOND, IRIS_OPEN_THRESHOLD;
    public static final ModConfigSpec.IntValue INTERFACE_CAPACITY, INTERFACE_RANGE, INTERFACE_DIAL_COOLDOWN, INTERFACE_IRIS_COOLDOWN, INTERFACE_DISCONNECT_COOLDOWN;
    public static final ModConfigSpec.BooleanValue RETURN_TO_PREVIOUS, PRESERVE_INVENTORY;

    // ---- v0.24.0 transit: ships, rings and supergates ----
    public static final ModConfigSpec.IntValue PJ_DHD_RANGE;
    public static final ModConfigSpec.BooleanValue SHIP_CLOAK_ENABLED;
    public static final ModConfigSpec.IntValue SHIP_CLOAK_CHARGE_PER_SECOND;
    public static final ModConfigSpec.IntValue RINGS_LINK_LIMIT;
    public static final ModConfigSpec.BooleanValue RINGS_GLYPH_DIALING;
    public static final ModConfigSpec.IntValue SUPERGATE_RADIUS;
    public static final ModConfigSpec.IntValue SUPERGATE_ZPM_COST;
    public static final ModConfigSpec.IntValue SUPERGATE_CLOSE_TICKS;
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

    // ---- v0.20.0 network, travel rules and DHD depth ----
    public static final ModConfigSpec.BooleanValue GATE_ALLOW_CROSS_TYPE;
    public static final ModConfigSpec.BooleanValue GATE_ALLOW_EIGHT_CROSS_TYPE;
    public static final ModConfigSpec.BooleanValue GATE_ALLOW_EIGHT_SAME_GALAXY;
    public static final ModConfigSpec.BooleanValue GATE_ALLOW_SEVEN_FROM_EARTH;
    public static final ModConfigSpec.BooleanValue GATE_ALLOW_SAME_WORLD;
    public static final ModConfigSpec.BooleanValue GATE_ONE_WAY;
    public static final ModConfigSpec.BooleanValue GATE_PREFERRED_ENABLED;
    public static final ModConfigSpec.BooleanValue GATE_CHUNK_LOAD;
    public static final ModConfigSpec.BooleanValue IRIS_BLOCKS_DIAL;
    public static final ModConfigSpec.IntValue GATE_DIAL_FE_COST;
    public static final ModConfigSpec.IntValue GATE_CAPACITY;
    public static final ModConfigSpec.IntValue DHD_BASE_RANGE;
    public static final ModConfigSpec.IntValue DHD_RANGE_CRYSTAL;
    public static final ModConfigSpec.IntValue DHD_CAPACITY;
    public static final ModConfigSpec.IntValue DHD_TRANSFER_PER_TICK;
    public static final ModConfigSpec.IntValue DHD_AUTO_CLOSE_SECONDS;
    public static final ModConfigSpec.IntValue PORTABLE_DIALER_SAVES;

    // ---- v0.22.0 optional gate energy model ----
    public static final ModConfigSpec.BooleanValue GATE_ENERGY_MODEL;
    public static final ModConfigSpec.IntValue GATE_ENERGY_OPEN_COST;
    public static final ModConfigSpec.IntValue GATE_ENERGY_SUSTAIN_PER_TICK;
    public static final ModConfigSpec.IntValue GATE_ENERGY_CLOSE_DISTANCE;
    public static final ModConfigSpec.IntValue GATE_ENERGY_FAR_DISTANCE;
    public static final ModConfigSpec.DoubleValue GATE_ENERGY_CLOSE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATE_ENERGY_MID_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATE_ENERGY_FAR_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATE_ENERGY_CROSS_DIM_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATE_ENERGY_EIGHT_SYMBOL_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATE_ENERGY_NINE_SYMBOL_MULTIPLIER;
    public static final ModConfigSpec.EnumValue<com.chevron.mod.gate.GateEnergy.PayFrom> GATE_ENERGY_PAY_FROM;
    public static final ModConfigSpec.IntValue GATE_ENERGY_HUB_RANGE;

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
        GATE_ALLOW_CROSS_TYPE = builder.comment("Allow dialling between a Milky Way gate and a Pegasus gate.")
                .define("allowCrossGateType", true);
        GATE_ALLOW_EIGHT_CROSS_TYPE = builder.comment("Allow an eight-symbol address between different gate types.")
                .define("allowEightCrossGateType", true);
        GATE_ALLOW_EIGHT_SAME_GALAXY = builder.comment("Allow an eight-symbol address inside one galaxy. Default false: eight symbols mean another galaxy.")
                .define("allowEightSameGalaxy", false);
        GATE_ALLOW_SEVEN_FROM_EARTH = builder.comment("Allow seven-symbol dialling from the Overworld to another galaxy (Lantea).")
                .define("allowSevenFromEarth", true);
        GATE_ALLOW_SAME_WORLD = builder.comment("Allow a gate to dial its own dimension. Default false.")
                .define("allowSameWorld", false);
        GATE_ONE_WAY = builder.comment("Make wormholes one-way by default: travel only from dialler to target.")
                .define("oneWayTravel", false);
        GATE_PREFERRED_ENABLED = builder.comment("Pick a preferred gate when several gates share an address (DHD nearby, then most used).")
                .define("preferredGate", true);
        GATE_CHUNK_LOAD = builder.comment("Force-load the destination gate chunk before travel starts.")
                .define("chunkLoadDestination", true);
        IRIS_BLOCKS_DIAL = builder.comment("A closed destination iris rejects the dial with an iris_closed feedback code.")
                .define("irisBlocksDial", true);
        GATE_DIAL_FE_COST = builder.comment("FE cost of one gate dial. 0 means free. Paid from the gate buffer or a linked DHD.")
                .defineInRange("gateDialFeCost", 0, 0, 2_000_000_000);
        GATE_CAPACITY = builder.comment("Stargate FE buffer size.")
                .defineInRange("gateCapacity", 10_000, 1, 2_000_000_000);
        DHD_BASE_RANGE = builder.comment("DHD to gate link range in blocks without a range crystal.")
                .defineInRange("dhdBaseRange", 6, 1, 64);
        DHD_RANGE_CRYSTAL = builder.comment("DHD to gate link range in blocks with a range crystal.")
                .defineInRange("dhdRangeCrystal", 16, 1, 64);
        DHD_CAPACITY = builder.comment("DHD FE buffer size.")
                .defineInRange("dhdCapacity", 20_000, 1, 2_000_000_000);
        DHD_TRANSFER_PER_TICK = builder.comment("FE a DHD feeds into its gate each tick. An efficiency crystal doubles this.")
                .defineInRange("dhdTransferPerTick", 100, 1, 2_000_000_000);
        DHD_AUTO_CLOSE_SECONDS = builder.comment("Seconds an auto-close crystal keeps a wormhole open.")
                .defineInRange("dhdAutoCloseSeconds", 10, 1, 3600);
        PORTABLE_DIALER_SAVES = builder.comment("Maximum saved addresses in a Portable Dialer.")
                .defineInRange("portableDialerSaves", 5, 1, 16);

        builder.push("gateEnergy");
        GATE_ENERGY_MODEL = builder.comment("Optional gate energy model. False by default: gates dial and stay open without power cost.")
                .define("gateEnergyModel", false);
        GATE_ENERGY_OPEN_COST = builder.comment("Base FE cost to open a wormhole when the gate energy model is on.")
                .defineInRange("gateEnergyOpenCost", 50, 0, 2_000_000_000);
        GATE_ENERGY_SUSTAIN_PER_TICK = builder.comment("Base FE cost each tick while a wormhole is open. The gate closes when it cannot pay.")
                .defineInRange("gateEnergySustainPerTick", 1, 0, 1_000_000);
        GATE_ENERGY_CLOSE_DISTANCE = builder.comment("Within-dimension distance in blocks for the close tier multiplier.")
                .defineInRange("gateEnergyCloseDistance", 256, 0, 30_000_000);
        GATE_ENERGY_FAR_DISTANCE = builder.comment("Within-dimension distance in blocks where the far tier starts. Between close and far uses the mid tier.")
                .defineInRange("gateEnergyFarDistance", 1024, 0, 30_000_000);
        GATE_ENERGY_CLOSE_MULTIPLIER = builder.comment("Cost multiplier for a close within-dimension dial.")
                .defineInRange("gateEnergyCloseMultiplier", 1.0, 0.0, 100.0);
        GATE_ENERGY_MID_MULTIPLIER = builder.comment("Cost multiplier for a mid-distance within-dimension dial.")
                .defineInRange("gateEnergyMidMultiplier", 2.0, 0.0, 100.0);
        GATE_ENERGY_FAR_MULTIPLIER = builder.comment("Cost multiplier for a far within-dimension dial.")
                .defineInRange("gateEnergyFarMultiplier", 4.0, 0.0, 100.0);
        GATE_ENERGY_CROSS_DIM_MULTIPLIER = builder.comment("Cost multiplier for a cross-dimension dial.")
                .defineInRange("gateEnergyCrossDimensionMultiplier", 2.0, 0.0, 100.0);
        GATE_ENERGY_EIGHT_SYMBOL_MULTIPLIER = builder.comment("Cost multiplier for an eight-symbol address.")
                .defineInRange("gateEnergyEightSymbolMultiplier", 2.0, 0.0, 100.0);
        GATE_ENERGY_NINE_SYMBOL_MULTIPLIER = builder.comment("Cost multiplier for a nine-symbol address.")
                .defineInRange("gateEnergyNineSymbolMultiplier", 4.0, 0.0, 100.0);
        GATE_ENERGY_PAY_FROM = builder.comment("Which gate pays the energy model cost: ORIGIN, DESTINATION or BOTH.")
                .defineEnum("gateEnergyPayFrom", com.chevron.mod.gate.GateEnergy.PayFrom.ORIGIN);
        GATE_ENERGY_HUB_RANGE = builder.comment("Range in blocks for a ZPM Hub to supply a gate.")
                .defineInRange("gateEnergyHubRange", 8, 1, 32);
        builder.pop();

        IRIS_BASIC_MAX_HEAT = builder.comment("Heat a tier 1 iris emitter can take before it burns out. Lower means the cheap iris wears out sooner.")
                .defineInRange("irisBasicMaxHeat", 16, 1, 10000);
        IRIS_ADVANCED_MAX_HEAT = builder.comment("Heat a tier 2 iris emitter can take before it burns out.")
                .defineInRange("irisAdvancedMaxHeat", 64, 1, 10000);
        IRIS_HEAT_PER_MOVE = builder.comment("Heat added to the gate iris each time it moves.")
                .defineInRange("irisHeatPerMove", 2, 0, 1000);
        IRIS_COOL_PER_SECOND = builder.comment("Heat removed from an idle gate iris each second.")
                .defineInRange("irisCoolPerSecond", 1, 0, 1000);
        IRIS_OPEN_THRESHOLD = builder.comment("Iris openness (0 closed to 15 open) at or above which travel is open.")
                .defineInRange("irisOpenThreshold", 8, 1, 15);
        INTERFACE_CAPACITY = builder.comment("Gate Interface FE buffer size.")
                .defineInRange("interfaceCapacity", 10_000, 1, 2_000_000_000);
        INTERFACE_RANGE = builder.comment("How many blocks in front of a Gate Interface it looks for a gate.")
                .defineInRange("interfaceRange", 8, 1, 32);
        INTERFACE_DIAL_COOLDOWN = builder.comment("Ticks between computer bridge dial calls.")
                .defineInRange("interfaceDialCooldown", 20, 1, 12000);
        INTERFACE_IRIS_COOLDOWN = builder.comment("Ticks between computer bridge iris changes.")
                .defineInRange("interfaceIrisCooldown", 10, 1, 12000);
        INTERFACE_DISCONNECT_COOLDOWN = builder.comment("Ticks between computer bridge disconnect calls.")
                .defineInRange("interfaceDisconnectCooldown", 10, 1, 12000);
        RETURN_TO_PREVIOUS = builder.comment("Server option: remember a traveller's position before a gate trip so /chevron gate return sends them back.")
                .define("returnToPrevious", true);
        PRESERVE_INVENTORY = builder.comment("Server option: keep a player's inventory on death and give it back after respawn.")
                .define("preserveInventory", false);
        PJ_DHD_RANGE = builder.comment("Puddle Jumper DHD link range in blocks. Larger than a normal DHD so it can dial from inside the ship.")
                .defineInRange("puddleJumperDhdRange", 32, 1, 128);
        SHIP_CLOAK_ENABLED = builder.comment("Allow ships to use the optional cloak mode with a ZPM power cost.")
                .define("shipCloakEnabled", true);
        SHIP_CLOAK_CHARGE_PER_SECOND = builder.comment("ZPM charge units (each 200 FE) a cloaked ship drains per second.")
                .defineInRange("shipCloakChargePerSecond", 1, 1, 1000);
        RINGS_LINK_LIMIT = builder.comment("Maximum linked partner rings per Transport Rings platform.")
                .defineInRange("ringsLinkLimit", 4, 1, 16);
        RINGS_GLYPH_DIALING = builder.comment("Optional ring glyph-address mode: a Ring Remote with a stored address is needed to dial. Off means basic use needs no address.")
                .define("ringsGlyphDialing", false);
        SUPERGATE_RADIUS = builder.comment("Supergate ring multiblock half-size in blocks. The frame is a square ring at this distance around the core.")
                .defineInRange("supergateRadius", 5, 2, 12);
        SUPERGATE_ZPM_COST = builder.comment("ZPM charge units (each 200 FE) a supergate dial costs. Default 100 = 10 percent.")
                .defineInRange("supergateZpmCost", 100, 1, 1000);
        SUPERGATE_CLOSE_TICKS = builder.comment("Ticks a supergate takes to close after shutdown starts (slow close).")
                .defineInRange("supergateCloseTicks", 100, 1, 1200);
        SPEC = builder.build();
    }

    private ChevronConfig() {
    }
}
