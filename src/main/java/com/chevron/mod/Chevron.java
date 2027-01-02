package com.chevron.mod;

import com.chevron.mod.entity.AsgardEntity;
import com.chevron.mod.entity.GoauldMobs;
import com.chevron.mod.entity.MalpEntity;
import com.chevron.mod.entity.OriPriorEntity;
import com.chevron.mod.entity.ReplicatorEntity;
import com.chevron.mod.entity.TokraEntity;
import com.chevron.mod.entity.WraithEntity;
import com.chevron.mod.entity.WraithQueenEntity;
import com.chevron.mod.network.ChevronNetwork;
import com.chevron.mod.registry.ModArmorMaterials;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModEntities;
import com.chevron.mod.registry.ModItems;
import com.chevron.mod.registry.ModMenus;
import com.chevron.mod.registry.ModSounds;
import com.chevron.mod.registry.ModTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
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
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, ChevronConfig.SPEC);
        ModGameRules.init();
        ModBlocks.BLOCKS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        com.chevron.mod.registry.ModFluids.FLUID_TYPES.register(modEventBus);
        com.chevron.mod.registry.ModFluids.FLUIDS.register(modEventBus);
        com.chevron.mod.registry.ModFluids.FLUID_BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModTabs.TABS.register(modEventBus);
        com.chevron.mod.registry.ModVillagers.POIS.register(modEventBus);
        com.chevron.mod.registry.ModVillagers.PROFESSIONS.register(modEventBus);
        modEventBus.addListener(ChevronNetwork::register);
        modEventBus.addListener(Chevron::onEntityAttributes);
        modEventBus.addListener(Chevron::onSpawnPlacements);
        modEventBus.addListener(Chevron::registerCapabilities);

        NeoForge.EVENT_BUS.addListener(com.chevron.mod.command.ChevronCommands::register);
        NeoForge.EVENT_BUS.addListener(SelfTest::onServerStarted);
        NeoForge.EVENT_BUS.addListener(com.chevron.mod.block.entity.CityShieldBlockEntity::onProjectileImpact);
        NeoForge.EVENT_BUS.addListener(com.chevron.mod.worldgen.WorldGateSites::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(com.chevron.mod.registry.ModVillagers::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(com.chevron.mod.world.WorldRules::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.chevron.mod.world.WorldRules::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(Chevron::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(Chevron::onPlayerDrops);
        NeoForge.EVENT_BUS.addListener(Chevron::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(com.chevron.mod.endgame.EndgameEvents::onLogin);
        NeoForge.EVENT_BUS.addListener(com.chevron.mod.endgame.EndgameEvents::onClone);
        NeoForge.EVENT_BUS.addListener(com.chevron.mod.endgame.EndgameEvents::onRespawn);
        NeoForge.EVENT_BUS.addListener(com.chevron.mod.endgame.EndgameEvents::onTick);
        com.chevron.mod.api.ChevronApiHooks.init();
        LOGGER.info("Chevron {} loaded: Stargate mod for Minecraft 1.21.1, NeoForge 21.1.269", modContainer.getModInfo().getVersion());
    }

    private static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player && !player.level().isClientSide) {
            com.chevron.mod.item.ArmorSetBonus.tick(player);
        }
    }

    private static void onPlayerDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
                || !com.chevron.mod.gate.GateOptions.preserveInventoryEnabled()) {
            return;
        }
        java.util.List<net.minecraft.world.item.ItemStack> stacks = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.item.ItemEntity drop : event.getDrops()) {
            if (drop != null && !drop.getItem().isEmpty()) {
                stacks.add(drop.getItem().copy());
            }
        }
        if (!stacks.isEmpty()) {
            com.chevron.mod.gate.GateOptions.preserveDrops(player, stacks);
            event.setCanceled(true);
            event.getDrops().clear();
        }
    }

    private static void onPlayerRespawn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            com.chevron.mod.gate.GateOptions.restorePreserved(player);
        }
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.GATE_INTERFACE.get(),
                (anInterface, side) -> anInterface.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.DEFENCE_TURRET.get(),
                (turret, side) -> turret.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.NAQUADAH_GENERATOR.get(),
                (generator, side) -> generator.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.REACTOR_CONTROLLER.get(),
                (reactor, side) -> reactor.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.POWER_RELAY.get(),
                (relay, side) -> relay.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.DIALING_COMPUTER.get(),
                (computer, side) -> computer.getEnergyStorage());
    }

    private static void onSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.JAFFA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.FIRST_PRIME.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SYSTEM_LORD.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.WRAITH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.WRAITH_QUEEN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.TOKRA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> true, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.REPLICATOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ASGARD.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> true, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ORI_PRIOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PACK_BEAST.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> true, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SAND_LIZARD.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> true, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PYRAMID_WARDEN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 12, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ARENA_BOSS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 12, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.MALP.get(), MalpEntity.createAttributes().build());
        event.put(ModEntities.JAFFA.get(), GoauldMobs.createAttributes(30.0, 4.0, 0.30).build());
        event.put(ModEntities.FIRST_PRIME.get(), GoauldMobs.createAttributes(46.0, 6.0, 0.32).build());
        event.put(ModEntities.SYSTEM_LORD.get(), GoauldMobs.createAttributes(100.0, 8.0, 0.32).build());
        event.put(ModEntities.TOKRA.get(), TokraEntity.createAttributes().build());
        event.put(ModEntities.REPLICATOR.get(), ReplicatorEntity.createAttributes().build());
        event.put(ModEntities.WRAITH.get(), GoauldMobs.createAttributes(40.0, 5.0, 0.32).build());
        event.put(ModEntities.WRAITH_QUEEN.get(), GoauldMobs.createAttributes(100.0, 8.0, 0.30).build());
        event.put(ModEntities.ASGARD.get(), AsgardEntity.createAttributes().build());
        event.put(ModEntities.ORI_PRIOR.get(), GoauldMobs.createAttributes(80.0, 6.0, 0.28).build());
        event.put(ModEntities.PACK_BEAST.get(), com.chevron.mod.entity.PackBeastEntity.createAttributes().build());
        event.put(ModEntities.SAND_LIZARD.get(), com.chevron.mod.entity.SandLizardEntity.createAttributes().build());
        event.put(ModEntities.PYRAMID_WARDEN.get(), GoauldMobs.createAttributes(140.0, 9.0, 0.32).build());
        event.put(ModEntities.ARENA_BOSS.get(), GoauldMobs.createAttributes(180.0, 10.0, 0.34).build());
    }
}
