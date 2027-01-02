package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Liquid naquadah fluid, its source and flowing forms, and its world block. */
public final class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Chevron.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, Chevron.MOD_ID);
    public static final DeferredRegister.Blocks FLUID_BLOCKS =
            DeferredRegister.createBlocks(Chevron.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> LIQUID_NAQUADAH_TYPE =
            FLUID_TYPES.register("liquid_naquadah", () -> new FluidType(FluidType.Properties.create()
                    .density(1400).viscosity(1200).canConvertToSource(false)));
    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_NAQUADAH_SOURCE =
            FLUIDS.register("liquid_naquadah", () -> new BaseFlowingFluid.Source(properties()));
    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_NAQUADAH_FLOWING =
            FLUIDS.register("flowing_liquid_naquadah", () -> new BaseFlowingFluid.Flowing(properties()));
    public static final DeferredBlock<LiquidBlock> LIQUID_NAQUADAH_BLOCK = FLUID_BLOCKS.register("liquid_naquadah",
            () -> new LiquidBlock(LIQUID_NAQUADAH_SOURCE.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).replaceable().noCollission().strength(100.0F).noLootTable()
                    .pushReaction(PushReaction.DESTROY)));

    private static BaseFlowingFluid.Properties properties() {
        return new BaseFlowingFluid.Properties(
                LIQUID_NAQUADAH_TYPE, LIQUID_NAQUADAH_SOURCE, LIQUID_NAQUADAH_FLOWING)
                .bucket(ModItems.LIQUID_NAQUADAH_BUCKET).block(LIQUID_NAQUADAH_BLOCK)
                .slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(10);
    }

    private ModFluids() {
    }
}
