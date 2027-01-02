package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.block.entity.CityShieldBlockEntity;
import com.chevron.mod.block.entity.DhdBlockEntity;
import com.chevron.mod.block.entity.DialingComputerBlockEntity;
import com.chevron.mod.block.entity.PowerRelayBlockEntity;
import com.chevron.mod.block.entity.IrisControlBlockEntity;
import com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity;
import com.chevron.mod.block.entity.ReactorControllerBlockEntity;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Chevron.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StargateBlockEntity>> STARGATE =
            BLOCK_ENTITIES.register("stargate", () -> BlockEntityType.Builder
                    .of(StargateBlockEntity::new, ModBlocks.STARGATE.get(), ModBlocks.PEGASUS_STARGATE.get(),
                            ModBlocks.UNIVERSE_STARGATE.get(), ModBlocks.TOLLAN_STARGATE.get(),
                            ModBlocks.CLASSIC_STARGATE.get(), ModBlocks.ORLIN_GATE.get(), ModBlocks.SUPERGATE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CityShieldBlockEntity>> CITY_SHIELD_CORE =
            BLOCK_ENTITIES.register("city_shield_core", () -> BlockEntityType.Builder
                    .of(CityShieldBlockEntity::new, ModBlocks.CITY_SHIELD_CORE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NaquadahGeneratorBlockEntity>> NAQUADAH_GENERATOR =
            BLOCK_ENTITIES.register("naquadah_generator", () -> BlockEntityType.Builder
                    .of(NaquadahGeneratorBlockEntity::new, ModBlocks.NAQUADAH_GENERATOR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReactorControllerBlockEntity>> REACTOR_CONTROLLER =
            BLOCK_ENTITIES.register("reactor_controller", () -> BlockEntityType.Builder
                    .of(ReactorControllerBlockEntity::new, ModBlocks.REACTOR_CONTROLLER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IrisControlBlockEntity>> IRIS_CONTROL =
            BLOCK_ENTITIES.register("iris_control", () -> BlockEntityType.Builder
                    .of(IrisControlBlockEntity::new, ModBlocks.IRIS_CONTROL.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransportRingsBlockEntity>> TRANSPORT_RINGS =
            BLOCK_ENTITIES.register("transport_rings", () -> BlockEntityType.Builder
                    .of(TransportRingsBlockEntity::new, ModBlocks.TRANSPORT_RINGS.get(), ModBlocks.ANCIENT_RINGS.get(),
                            ModBlocks.GOAULD_RINGS.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DialingComputerBlockEntity>> DIALING_COMPUTER =
            BLOCK_ENTITIES.register("dialing_computer", () -> BlockEntityType.Builder
                    .of(DialingComputerBlockEntity::new, ModBlocks.DIALING_COMPUTER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerRelayBlockEntity>> POWER_RELAY =
            BLOCK_ENTITIES.register("power_relay", () -> BlockEntityType.Builder
                    .of(PowerRelayBlockEntity::new, ModBlocks.POWER_RELAY.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DhdBlockEntity>> DHD =
    BLOCK_ENTITIES.register("dhd", () -> BlockEntityType.Builder
            .of(DhdBlockEntity::new, ModBlocks.DHD.get(), ModBlocks.PUDDLE_JUMPER_DHD.get())
            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.chevron.mod.block.entity.LiquidizerBlockEntity>> LIQUIDIZER =
            BLOCK_ENTITIES.register("liquidizer", () -> BlockEntityType.Builder
                    .of(com.chevron.mod.block.entity.LiquidizerBlockEntity::new, ModBlocks.LIQUIDIZER.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.chevron.mod.block.entity.CrystallizerBlockEntity>> CRYSTALLIZER =
            BLOCK_ENTITIES.register("crystallizer", () -> BlockEntityType.Builder
                    .of(com.chevron.mod.block.entity.CrystallizerBlockEntity::new, ModBlocks.CRYSTALLIZER.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.chevron.mod.block.entity.ArcFurnaceBlockEntity>> ARC_FURNACE =
            BLOCK_ENTITIES.register("arc_furnace", () -> BlockEntityType.Builder
                    .of(com.chevron.mod.block.entity.ArcFurnaceBlockEntity::new, ModBlocks.ARC_FURNACE.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.chevron.mod.block.entity.ZpmHubBlockEntity>> ZPM_HUB =
            BLOCK_ENTITIES.register("zpm_hub", () -> BlockEntityType.Builder
                    .of(com.chevron.mod.block.entity.ZpmHubBlockEntity::new, ModBlocks.ZPM_HUB.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.chevron.mod.block.entity.GateInterfaceBlockEntity>> GATE_INTERFACE =
            BLOCK_ENTITIES.register("gate_interface", () -> BlockEntityType.Builder
                    .of(com.chevron.mod.block.entity.GateInterfaceBlockEntity::new, ModBlocks.GATE_INTERFACE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.chevron.mod.block.entity.ControlChairBlockEntity>> CONTROL_CHAIR =
            BLOCK_ENTITIES.register("control_chair", () -> BlockEntityType.Builder
                    .of(com.chevron.mod.block.entity.ControlChairBlockEntity::new, ModBlocks.CONTROL_CHAIR.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.chevron.mod.block.entity.DungeonRunBlockEntity>> DUNGEON_RUN =
            BLOCK_ENTITIES.register("dungeon_run", () -> BlockEntityType.Builder
                    .of(com.chevron.mod.block.entity.DungeonRunBlockEntity::new, ModBlocks.DUNGEON_RUN.get())
                    .build(null));


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.chevron.mod.block.entity.DefenceTurretBlockEntity>> DEFENCE_TURRET =
            BLOCK_ENTITIES.register("defence_turret", () -> BlockEntityType.Builder
                    .of(com.chevron.mod.block.entity.DefenceTurretBlockEntity::new, ModBlocks.DEFENCE_TURRET.get())
                    .build(null));

    private ModBlockEntities() {
    }
}
