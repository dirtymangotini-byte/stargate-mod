package com.chevron.mod.gate;

import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Small original landmark structures built near the fixed gate of each gate world.
 * They use only Chevron blocks and vanilla blocks. Each build is guarded by a marker
 * block so it is made once per world.
 */
public final class GateSites {
    public static final String ABYDOS = "abydos";
    public static final String CHULAK = "chulak";
    public static final String DAKARA = "dakara";
    public static final String CIMMERIA = "cimmeria";
    public static final String LANGARA = "langara";
    public static final String LANTEA = "lantea";
    public static final String OTHALA = "othala";
    public static final String CELESTIS = "celestis";
    public static final String DESTINY = "destiny";

    /** Builds the landmark for a gate world if it is not there yet. */
    public static void ensure(ServerLevel level, String world, BlockPos gatePos, Direction facing) {
        BlockPos base = gatePos.offset(10, 0, -4);
        switch (world) {
            case ABYDOS -> ruin(level, base, Blocks.SMOOTH_SANDSTONE, ModBlocks.ABYDOS_SANDSTONE.get());
            case DAKARA -> temple(level, base, Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE);
            case LANGARA -> ruin(level, base, Blocks.STONE_BRICKS, Blocks.IRON_BLOCK);
            case CHULAK -> hall(level, base, Blocks.STONE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.GLOWSTONE);
            case CIMMERIA -> hall(level, base, Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.GLOWSTONE);
            case OTHALA -> hall(level, base, Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_PILLAR, Blocks.SEA_LANTERN);
            case CELESTIS -> hall(level, base, Blocks.STONE_BRICKS, Blocks.QUARTZ_PILLAR, Blocks.SHROOMLIGHT);
            case DESTINY -> hall(level, base, Blocks.DEEPSLATE_TILES, ModBlocks.SHIP_HULL.get(), Blocks.SEA_LANTERN);
            case LANTEA -> tower(level, base);
            default -> {
            }
        }
    }

    /** Sandstone or stone ruin: a low platform with broken pillars and a lintel. */
    public static void ruin(ServerLevel level, BlockPos base, Block pillar, Block deck) {
        if (isBuilt(level, base, deck)) {
            return;
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                set(level, base.offset(dx, -1, dz), deck.defaultBlockState());
            }
        }
        set(level, base.offset(-3, -1, -3), Blocks.CHISELED_SANDSTONE.defaultBlockState());
        for (int[] corner : new int[][]{{-3, -3}, {3, -3}, {3, 3}}) {
            pillar(level, base.offset(corner[0], 0, corner[1]), 3, pillar);
        }
        pillar(level, base.offset(-3, 0, 3), 1, pillar);
        for (int dx = -3; dx <= 3; dx++) {
            set(level, base.offset(dx, 3, -3), pillar.defaultBlockState());
        }
        set(level, base.offset(0, 0, 0), Blocks.CHISELED_SANDSTONE.defaultBlockState());
        set(level, base.offset(0, 1, 0), ModBlocks.SGC_LIGHT.get().defaultBlockState());
    }

    /** Temple arch with two tall pillars and an altar block. */
    public static void temple(ServerLevel level, BlockPos base, Block pillar, Block trim) {
        if (isBuilt(level, base, pillar)) {
            return;
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                set(level, base.offset(dx, -1, dz), pillar.defaultBlockState());
            }
        }
        pillar(level, base.offset(-2, 0, 0), 5, pillar);
        pillar(level, base.offset(2, 0, 0), 5, pillar);
        for (int dx = -2; dx <= 2; dx++) {
            set(level, base.offset(dx, 5, 0), trim.defaultBlockState());
        }
        set(level, base.offset(0, 0, 0), ModBlocks.NAQUADAH_BLOCK.get().defaultBlockState());
        set(level, base.offset(0, 1, 0), ModBlocks.SGC_LIGHT.get().defaultBlockState());
        set(level, base.offset(0, 4, 0), trim.defaultBlockState());
    }

    /** Open-roofed hall with pillars, a back wall and a light. */
    public static void hall(ServerLevel level, BlockPos base, Block floor, Block pillar, Block light) {
        if (isBuilt(level, base, floor)) {
            return;
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                set(level, base.offset(dx, -1, dz), floor.defaultBlockState());
            }
        }
        for (int[] corner : new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}}) {
            pillar(level, base.offset(corner[0], 0, corner[1]), 4, pillar);
        }
        for (int dx = -3; dx <= 3; dx++) {
            set(level, base.offset(dx, 3, -3), pillar.defaultBlockState());
        }
        for (int dy = 0; dy < 3; dy++) {
            set(level, base.offset(0, dy, -3), pillar.defaultBlockState());
        }
        set(level, base.offset(0, 3, 0), light.defaultBlockState());
        set(level, base.offset(0, 0, 0), floor.defaultBlockState());
    }

    /** Atlantis-style stone tower over the sea. */
    public static void tower(ServerLevel level, BlockPos base) {
        BlockState wall = ModBlocks.ATLANTIS_WALL.get().defaultBlockState();
        BlockState floor = ModBlocks.ATLANTIS_FLOOR.get().defaultBlockState();
        BlockState light = ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState();
        if (isBuilt(level, base, floor.getBlock())) {
            return;
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -1; dy <= 0; dy++) {
                    set(level, base.offset(dx, dy, dz), Blocks.STONE.defaultBlockState());
                }
            }
        }
        for (int dy = 1; dy <= 7; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    boolean edge = dx == -2 || dx == 2 || dz == -2 || dz == 2;
                    if (dy == 7) {
                        set(level, base.offset(dx, dy, dz), floor);
                    } else if (edge && dy >= 3 && dy <= 4 && Math.abs(dx) < 2 && Math.abs(dz) < 2) {
                        set(level, base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                    } else if (edge) {
                        set(level, base.offset(dx, dy, dz), wall);
                    }
                }
            }
        }
        set(level, base.offset(0, 8, 0), light);
        set(level, base.offset(0, 7, 0), light);
        set(level, base.offset(2, 1, 0), Blocks.AIR.defaultBlockState());
        set(level, base.offset(2, 2, 0), Blocks.AIR.defaultBlockState());
        set(level, base.offset(-2, 1, 0), Blocks.AIR.defaultBlockState());
        set(level, base.offset(-2, 2, 0), Blocks.AIR.defaultBlockState());
    }

    private static boolean isBuilt(ServerLevel level, BlockPos base, Block marker) {
        return level.getBlockState(base.offset(0, -1, 0)).is(marker);
    }

    private static void pillar(ServerLevel level, BlockPos pos, int height, Block block) {
        for (int dy = 0; dy < height; dy++) {
            set(level, pos.above(dy), block.defaultBlockState());
        }
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    private GateSites() {
    }
}
