package com.chevron.mod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for Chevron, the Stargate mod for Minecraft 1.21.1 on NeoForge.
 */
@Mod(Chevron.MOD_ID)
public final class Chevron {
    public static final String MOD_ID = "chevron";
    public static final Logger LOGGER = LoggerFactory.getLogger("Chevron");

    public Chevron(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Chevron loaded: Stargate mod for Minecraft 1.21.1, NeoForge 21.1.269");
    }
}
