package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.block.BlastDoorBlock;
import com.chevron.mod.block.CityShieldCoreBlock;
import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.DialingComputerBlock;
import com.chevron.mod.block.PowerRelayBlock;
import com.chevron.mod.block.IrisControlBlock;
import com.chevron.mod.block.NaquadahGeneratorBlock;
import com.chevron.mod.block.ReactorControllerBlock;
import com.chevron.mod.block.ShipCoreBlock;
import com.chevron.mod.entity.ShipKind;
import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.block.TransportRingsBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Chevron.MOD_ID);

    public static final DeferredBlock<StargateBlock> STARGATE = BLOCKS.register("stargate",
            () -> new StargateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .noCollission()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 11 : 0)));

    public static final DeferredBlock<StargateBlock> PEGASUS_STARGATE = BLOCKS.register("pegasus_stargate",
            () -> new StargateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .noCollission()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 11 : 0)));

    public static final DeferredBlock<DhdBlock> DHD = BLOCKS.register("dhd",
            () -> new DhdBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> 7)));

    public static final DeferredBlock<Block> NAQUADAH_ORE = BLOCKS.register("naquadah_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final DeferredBlock<Block> DEEPSLATE_NAQUADAH_ORE = BLOCKS.register("deepslate_naquadah_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE)));

    public static final DeferredBlock<Block> NAQUADRIA_ORE = BLOCKS.register("naquadria_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final DeferredBlock<Block> TRINIUM_ORE = BLOCKS.register("trinium_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.5F, 4.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final DeferredBlock<Block> DEEPSLATE_TRINIUM_ORE = BLOCKS.register("deepslate_trinium_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(5.0F, 4.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE)));

    public static final DeferredBlock<Block> RAW_NAQUADAH_BLOCK = metalBlock("raw_naquadah_block", MapColor.COLOR_GRAY, 4.0F);
    public static final DeferredBlock<Block> NAQUADAH_BLOCK = metalBlock("naquadah_block", MapColor.COLOR_BLACK, 6.0F);
    public static final DeferredBlock<Block> NAQUADRIA_BLOCK = metalBlock("naquadria_block", MapColor.COLOR_PURPLE, 7.0F);
    public static final DeferredBlock<Block> TRINIUM_BLOCK = metalBlock("trinium_block", MapColor.QUARTZ, 6.0F);

    public static final DeferredBlock<Block> ABYDOS_SAND = BLOCKS.register("abydos_sand",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)));

    public static final DeferredBlock<Block> ABYDOS_SANDSTONE = BLOCKS.register("abydos_sandstone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(1.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    // ---- SGC base, power and machines ----
    public static final DeferredBlock<Block> SGC_WALL = sgcBlock("sgc_wall", 3.0F);
    public static final DeferredBlock<Block> SGC_FLOOR = sgcBlock("sgc_floor", 3.0F);

    public static final DeferredBlock<Block> SGC_LIGHT = BLOCKS.register("sgc_light",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.0F)
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 15)));

    public static final DeferredBlock<BlastDoorBlock> SGC_BLAST_DOOR = BLOCKS.register("sgc_blast_door",
            () -> new BlastDoorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(6.0F, 1200.0F)
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<IrisControlBlock> IRIS_CONTROL = BLOCKS.register("iris_control",
            () -> new IrisControlBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<NaquadahGeneratorBlock> NAQUADAH_GENERATOR = BLOCKS.register("naquadah_generator",
            () -> new NaquadahGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 10 : 0)));

    public static final DeferredBlock<Block> REACTOR_CASING = BLOCKS.register("reactor_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 15.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<Block> REACTOR_CORE = BLOCKS.register("reactor_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 15.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 6)));

    public static final DeferredBlock<ReactorControllerBlock> REACTOR_CONTROLLER = BLOCKS.register("reactor_controller",
            () -> new ReactorControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 15.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(ReactorControllerBlock.ACTIVE) ? 13 : 3)));

    public static final DeferredBlock<TransportRingsBlock> TRANSPORT_RINGS = BLOCKS.register("transport_rings",
            () -> new TransportRingsBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 20.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(TransportRingsBlock.ACTIVE) ? 10 : 0)));

    // ---- Ships ----
    public static final DeferredBlock<Block> SHIP_HULL = BLOCKS.register("ship_hull",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 20.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<ShipCoreBlock> DEATH_GLIDER_CORE = shipCore("death_glider_core", ShipKind.DEATH_GLIDER);
    public static final DeferredBlock<ShipCoreBlock> ALKESH_CORE = shipCore("alkesh_core", ShipKind.ALKESH);
    public static final DeferredBlock<ShipCoreBlock> HAATAK_CORE = shipCore("haatak_core", ShipKind.HAATAK);
    public static final DeferredBlock<ShipCoreBlock> PUDDLE_JUMPER_CORE = shipCore("puddle_jumper_core", ShipKind.PUDDLE_JUMPER);
    public static final DeferredBlock<ShipCoreBlock> WRAITH_DART_CORE = shipCore("wraith_dart_core", ShipKind.WRAITH_DART);
    public static final DeferredBlock<ShipCoreBlock> HIVE_SHIP_CORE = shipCore("hive_ship_core", ShipKind.HIVE_SHIP);
    public static final DeferredBlock<ShipCoreBlock> DAEDALUS_CORE = shipCore("daedalus_core", ShipKind.DAEDALUS);

    // ---- Pegasus / Atlantis ----
    public static final DeferredBlock<Block> IGNIS_TREASURE = BLOCKS.register("ignis_treasure",
            () -> new com.chevron.mod.block.IgnisTreasureBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(4.0F, 60.0F)
                    .lightLevel(state -> 10)
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<Block> ATLANTIS_WALL = atlantisBlock("atlantis_wall", 4.0F, MapColor.COLOR_LIGHT_BLUE);
    public static final DeferredBlock<Block> ATLANTIS_FLOOR = atlantisBlock("atlantis_floor", 4.0F, MapColor.COLOR_GRAY);

    public static final DeferredBlock<Block> ATLANTIS_LIGHT = BLOCKS.register("atlantis_light",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.5F)
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 15)));

    public static final DeferredBlock<CityShieldCoreBlock> CITY_SHIELD_CORE = BLOCKS.register("city_shield_core",
            () -> new CityShieldCoreBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 20.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(CityShieldCoreBlock.ACTIVE) ? 13 : 4)));

    public static final DeferredBlock<DialingComputerBlock> DIALING_COMPUTER = BLOCKS.register("dialing_computer",
            () -> new DialingComputerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(DialingComputerBlock.POWERED) ? 9 : 5)));

    public static final DeferredBlock<com.chevron.mod.block.CartoucheBlock> CARTOUCHE = BLOCKS.register("cartouche",
            () -> new com.chevron.mod.block.CartoucheBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(3.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 4)));

    public static final DeferredBlock<PowerRelayBlock> POWER_RELAY = BLOCKS.register("power_relay",
            () -> new PowerRelayBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(PowerRelayBlock.LIT) ? 10 : 3)));

    // ---- v0.21.0: gate families, frames and Orlin gate ----
    public static final DeferredBlock<StargateBlock> UNIVERSE_STARGATE = BLOCKS.register("universe_stargate",
            () -> new StargateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .noCollission()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 11 : 0)));

    public static final DeferredBlock<StargateBlock> TOLLAN_STARGATE = BLOCKS.register("tollan_stargate",
            () -> new StargateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .noCollission()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 11 : 0)));

    public static final DeferredBlock<StargateBlock> CLASSIC_STARGATE = BLOCKS.register("classic_stargate",
            () -> new StargateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .noCollission()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 11 : 0)));

    public static final DeferredBlock<StargateBlock> ORLIN_GATE = BLOCKS.register("orlin_gate",
            () -> new StargateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CLAY)
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.DECORATED_POT)
                    .noOcclusion()
                    .noCollission()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 8 : 0)));

    public static final DeferredBlock<com.chevron.mod.block.GateFrameBlock> GATE_FRAME = BLOCKS.register("gate_frame",
            () -> new com.chevron.mod.block.GateFrameBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    public static final DeferredBlock<Block> GATE_CAMOUFLAGE = BLOCKS.register("gate_camouflage",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    // ---- v0.21.0: naquadah and trinium building family ----
    public static final DeferredBlock<Block> NAQUADAH_CHISELLED = BLOCKS.register("naquadah_chiselled",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 12.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<net.minecraft.world.level.block.StairBlock> NAQUADAH_STAIRS = BLOCKS.register("naquadah_stairs",
            () -> new net.minecraft.world.level.block.StairBlock(ModBlocks.NAQUADAH_BLOCK.get().defaultBlockState(),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 12.0F)
                            .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<net.minecraft.world.level.block.SlabBlock> NAQUADAH_SLAB = BLOCKS.register("naquadah_slab",
            () -> new net.minecraft.world.level.block.SlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> NAQUADAH_PILLAR = BLOCKS.register("naquadah_pillar",
            () -> new net.minecraft.world.level.block.RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> NAQUADAH_LAMP = BLOCKS.register("naquadah_lamp",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.0F, 8.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 14)));
    public static final DeferredBlock<Block> TRINIUM_CHISELLED = BLOCKS.register("trinium_chiselled",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(5.0F, 12.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<net.minecraft.world.level.block.StairBlock> TRINIUM_STAIRS = BLOCKS.register("trinium_stairs",
            () -> new net.minecraft.world.level.block.StairBlock(ModBlocks.TRINIUM_BLOCK.get().defaultBlockState(),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(5.0F, 12.0F)
                            .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<net.minecraft.world.level.block.SlabBlock> TRINIUM_SLAB = BLOCKS.register("trinium_slab",
            () -> new net.minecraft.world.level.block.SlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> TRINIUM_PILLAR = BLOCKS.register("trinium_pillar",
            () -> new net.minecraft.world.level.block.RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> TRINIUM_LAMP = BLOCKS.register("trinium_lamp",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.0F, 8.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 14)));

    // ---- v0.22.0: industry, power and ZPMs ----
    public static final DeferredBlock<com.chevron.mod.block.LiquidizerBlock> LIQUIDIZER = BLOCKS.register("liquidizer",
            () -> new com.chevron.mod.block.LiquidizerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(4.0F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<com.chevron.mod.block.CrystallizerBlock> CRYSTALLIZER = BLOCKS.register("crystallizer",
            () -> new com.chevron.mod.block.CrystallizerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(4.0F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<com.chevron.mod.block.ArcFurnaceBlock> ARC_FURNACE = BLOCKS.register("arc_furnace",
            () -> new com.chevron.mod.block.ArcFurnaceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<com.chevron.mod.block.ZpmHubBlock> ZPM_HUB = BLOCKS.register("zpm_hub",
            () -> new com.chevron.mod.block.ZpmHubBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 7)));
    public static final DeferredBlock<com.chevron.mod.block.CrystalGeodeBlock> CRYSTAL_GEODE = BLOCKS.register("crystal_geode",
            () -> new com.chevron.mod.block.CrystalGeodeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 5)));

    public static final DeferredBlock<com.chevron.mod.block.GateInterfaceBlock> GATE_INTERFACE = BLOCKS.register("gate_interface",
            () -> new com.chevron.mod.block.GateInterfaceBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).strength(3.5F, 12.0F).requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).lightLevel(state -> 4)));

    // ---- v0.24.0: transit, rings and supergates ----
    public static final DeferredBlock<StargateBlock> SUPERGATE = BLOCKS.register("supergate",
            () -> new StargateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(8.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .noCollission()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 13 : 0)));
    public static final DeferredBlock<com.chevron.mod.block.SupergateFrameBlock> SUPERGATE_FRAME = BLOCKS.register("supergate_frame",
            () -> new com.chevron.mod.block.SupergateFrameBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).strength(6.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<TransportRingsBlock> ANCIENT_RINGS = BLOCKS.register("ancient_rings",
            () -> new TransportRingsBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).strength(3.5F, 10.0F).requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).lightLevel(state -> state.getValue(TransportRingsBlock.ACTIVE) ? 11 : 2),
                    TransportRingsBlock.RingStyle.ANCIENT));
    public static final DeferredBlock<TransportRingsBlock> GOAULD_RINGS = BLOCKS.register("goauld_rings",
            () -> new TransportRingsBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE).strength(3.5F, 10.0F).requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).lightLevel(state -> state.getValue(TransportRingsBlock.ACTIVE) ? 11 : 2),
                    TransportRingsBlock.RingStyle.GOAULD));
    public static final DeferredBlock<com.chevron.mod.block.RingPanelBlock> RING_PANEL = BLOCKS.register("ring_panel",
            () -> new com.chevron.mod.block.RingPanelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).strength(3.0F, 8.0F).requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).lightLevel(state -> 5)));
    public static final DeferredBlock<DhdBlock> PUDDLE_JUMPER_DHD = BLOCKS.register("puddle_jumper_dhd",
            () -> new DhdBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).strength(3.5F, 1200.0F).sound(SoundType.METAL)
                    .noOcclusion().lightLevel(state -> 9)));

    // ---- v0.21.0: Egyptian decor ----
    public static final DeferredBlock<com.chevron.mod.block.FacingBlock> EGYPTIAN_STATUE = BLOCKS.register("egyptian_statue",
            () -> new com.chevron.mod.block.FacingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SAND)
                    .strength(2.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion()));
    public static final DeferredBlock<Block> EGYPTIAN_BRAZIER = BLOCKS.register("egyptian_brazier",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0F, 4.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 13)));
    public static final DeferredBlock<com.chevron.mod.block.FacingBlock> EGYPTIAN_SARCOPHAGUS = BLOCKS.register("egyptian_sarcophagus",
            () -> new com.chevron.mod.block.FacingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .strength(3.5F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));

    // ---- v0.26.0: endgame and API ----
    public static final DeferredBlock<com.chevron.mod.block.ControlChairBlock> CONTROL_CHAIR = BLOCKS.register("control_chair",
            () -> new com.chevron.mod.block.ControlChairBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).strength(4.0F, 30.0F).sound(SoundType.METAL)
                    .noOcclusion().lightLevel(state -> 7)));
    public static final DeferredBlock<com.chevron.mod.block.ExpeditionBeaconBlock> EXPEDITION_BEACON_ONE = BLOCKS.register("expedition_beacon_one",
            () -> new com.chevron.mod.block.ExpeditionBeaconBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 10.0F).sound(SoundType.METAL)
                    .lightLevel(state -> 9), 1));
    public static final DeferredBlock<com.chevron.mod.block.ExpeditionBeaconBlock> EXPEDITION_BEACON_TWO = BLOCKS.register("expedition_beacon_two",
            () -> new com.chevron.mod.block.ExpeditionBeaconBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 10.0F).sound(SoundType.METAL)
                    .lightLevel(state -> 9), 2));
    public static final DeferredBlock<com.chevron.mod.block.ExpeditionBeaconBlock> EXPEDITION_BEACON_THREE = BLOCKS.register("expedition_beacon_three",
            () -> new com.chevron.mod.block.ExpeditionBeaconBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 10.0F).sound(SoundType.METAL)
                    .lightLevel(state -> 9), 3));
    public static final DeferredBlock<com.chevron.mod.block.ExpeditionRestBlock> EXPEDITION_REST = BLOCKS.register("expedition_rest",
            () -> new com.chevron.mod.block.ExpeditionRestBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).strength(2.5F, 6.0F).sound(SoundType.STONE).lightLevel(state -> 8)));
    public static final DeferredBlock<com.chevron.mod.block.ExpeditionCacheBlock> EXPEDITION_CACHE = BLOCKS.register("expedition_cache",
            () -> new com.chevron.mod.block.ExpeditionCacheBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD).strength(4.0F, 20.0F).sound(SoundType.METAL).lightLevel(state -> 11)));
    public static final DeferredBlock<com.chevron.mod.block.DungeonRunBlock> DUNGEON_RUN = BLOCKS.register("dungeon_run",
            () -> new com.chevron.mod.block.DungeonRunBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE).strength(3.5F, 12.0F).sound(SoundType.STONE)
                    .noOcclusion().lightLevel(state -> 7)));


    // ---- v0.27.0: FE defence turret and Lantean decor ----
    public static final DeferredBlock<com.chevron.mod.block.DefenceTurretBlock> DEFENCE_TURRET = BLOCKS.register("defence_turret",
            () -> new com.chevron.mod.block.DefenceTurretBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(4.0F, 15.0F).requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).lightLevel(state -> state.getValue(com.chevron.mod.block.DefenceTurretBlock.LIT) ? 9 : 0)));
    public static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> LANTEAN_PILLAR = BLOCKS.register("lantean_pillar",
            () -> new net.minecraft.world.level.block.RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4.0F, 12.0F).requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));
    public static final DeferredBlock<Block> LANTEAN_GLASS = BLOCKS.register("lantean_glass",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.8F)
                    .sound(SoundType.GLASS).noOcclusion().lightLevel(state -> 6)));
    public static final DeferredBlock<Block> LANTEAN_TILE = BLOCKS.register("lantean_tile",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5F, 12.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));

    private static DeferredBlock<Block> atlantisBlock(String name, float strength, MapColor color) {
        return BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(strength, 12.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)));
    }

    private static DeferredBlock<ShipCoreBlock> shipCore(String name, ShipKind kind) {
        return BLOCKS.register(name, () -> new ShipCoreBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.GOLD)
                .strength(5.0F, 20.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .lightLevel(state -> 7), kind));
    }

    private static DeferredBlock<Block> sgcBlock(String name, float strength) {
        return BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_LIGHT_GRAY)
                .strength(strength, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)));
    }

    private static DeferredBlock<Block> metalBlock(String name, MapColor color, float strength) {
        return BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(strength, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)));
    }

    private ModBlocks() {
    }
}
