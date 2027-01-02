package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Chevron.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> GATE_DIAL = register("gate_dial");
    public static final DeferredHolder<SoundEvent, SoundEvent> GATE_CHEVRON = register("gate_chevron");
    public static final DeferredHolder<SoundEvent, SoundEvent> GATE_OPEN = register("gate_open");
    public static final DeferredHolder<SoundEvent, SoundEvent> GATE_CLOSE = register("gate_close");
    public static final DeferredHolder<SoundEvent, SoundEvent> GATE_TRAVEL = register("gate_travel");
    public static final DeferredHolder<SoundEvent, SoundEvent> RINGS_TELEPORT = register("rings_teleport");
    public static final DeferredHolder<SoundEvent, SoundEvent> RINGS_ANCIENT = register("rings_ancient");
    public static final DeferredHolder<SoundEvent, SoundEvent> RINGS_GOAULD = register("rings_goauld");
    public static final DeferredHolder<SoundEvent, SoundEvent> STAFF_FIRE = register("staff_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZAT_FIRE = register("zat_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZAT_DISINTEGRATE = register("zat_disintegrate");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEALING = register("healing");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUN_P90 = register("gun_p90");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUN_MP5 = register("gun_mp5");
    public static final DeferredHolder<SoundEvent, SoundEvent> ASGARD_BEAM = register("asgard_beam");
    public static final DeferredHolder<SoundEvent, SoundEvent> GATE_INCOMING = register("gate_incoming");
    public static final DeferredHolder<SoundEvent, SoundEvent> GATE_SHUTDOWN = register("gate_shutdown");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHIP_ENGINE = register("ship_engine");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHIELD_HIT = register("shield_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRENADE_EXPLODE = register("grenade_explode");
    public static final DeferredHolder<SoundEvent, SoundEvent> MANUAL_PAGE = register("manual_page");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    private ModSounds() {
    }
}
