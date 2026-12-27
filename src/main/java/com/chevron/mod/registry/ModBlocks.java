package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.StargateBlock;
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
