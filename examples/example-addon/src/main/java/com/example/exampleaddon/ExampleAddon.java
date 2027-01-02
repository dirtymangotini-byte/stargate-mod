package com.example.exampleaddon;

import com.chevron.mod.api.ChevronAddon;
import com.chevron.mod.api.ChevronApi;

/** Small working addon. It registers one world, gate, trade, record line and event listener. */
public final class ExampleAddon implements ChevronAddon {
    public static final String WORLD_ID = "example_world";

    @Override
    public void register(ChevronApi api) {
        api.registerWorld(new ChevronApi.WorldDef(
                WORLD_ID, "chevron:abydos", "Example World", "milky_way", "milky_way"));
        api.registerGate(new ChevronApi.GateDef(
                WORLD_ID, WORLD_ID, "chevron:abydos", "Example World",
                new int[]{2, 4, 6, 8, 10, 12, 14}));
        api.registerTrade(new ChevronApi.TradeDef(
                "chevron:traveler", 1, "minecraft:emerald", 4, "chevron:notebook", 1));
        api.registerGalaxyRecord(new ChevronApi.RecordDef(
                "example_visits", "Example visits", playerId -> "1"));
        api.on(ChevronApi.Event.GATE_TRAVEL,
                (event, playerId, detail) -> System.out.println("Example addon saw gate travel to " + detail));
    }
}
