package com.chevron.mod.gate;

import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Terrain helpers shared by the gate worlds. Finds the ground at the fixed gate site,
 * flattens a platform there, and builds the gate and DHD once.
 */
public final class GateTerrain {
    public static final int MIN_Y = 20;
    public static final int MAX_Y = 200;

    /** Returns the existing gate at the site if there is one, else the ground height at the site. */
    public static BlockPos locateGate(ServerLevel level, BlockPos site) {
        BlockPos existing = findExistingGate(level, site);
        if (existing != null) {
            return existing;
        }
        int height = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, site.getX(), site.getZ());
        int y = Math.max(MIN_Y, Math.min(MAX_Y, height));
        return new BlockPos(site.getX(), y, site.getZ());
    }

    /** Finds an existing gate block in the site column. */
    public static BlockPos findExistingGate(ServerLevel level, BlockPos site) {
        for (int y = MIN_Y - 5; y <= MAX_Y + 5; y++) {
            BlockPos pos = new BlockPos(site.getX(), y, site.getZ());
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.STARGATE.get()) || state.is(ModBlocks.PEGASUS_STARGATE.get())) {
                return pos;
            }
        }
        return null;
    }

    public static BlockPos dhdSite(BlockPos gatePos, Direction facing) {
        int sideX = -facing.getStepZ();
        int sideZ = facing.getStepX();
        return gatePos.offset(facing.getStepX() * 2 + sideX, 0, facing.getStepZ() * 2 + sideZ);
    }

    /**
     * Builds a flattened platform, gate and DHD at the fixed site on the local ground.
     * If wide is true the platform is larger (used for the ocean world Lantea).
     */
    public static BlockPos ensureGate(ServerLevel level, BlockPos site, Direction facing, Block surface, boolean wide) {
        BlockPos gatePos = locateGate(level, site);
        BlockPos dhdPos = dhdSite(gatePos, facing);
        boolean hasGate = level.getBlockState(gatePos).is(ModBlocks.STARGATE.get())
                || level.getBlockState(gatePos).is(ModBlocks.PEGASUS_STARGATE.get());

        if (!hasGate) {
            int radius = wide ? 5 : 3;
            // Flatten the floor and fill a small foundation below it.
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius - 1; dz <= radius + 2; dz++) {
                    BlockPos floor = gatePos.offset(dx, -1, dz);
                    set(level, floor, surface.defaultBlockState());
                    for (int dy = 2; dy <= 4; dy++) {
                        BlockPos below = gatePos.offset(dx, -dy, dz);
                        if (level.getBlockState(below).isAir() || !level.getBlockState(below).isSolid()) {
                            set(level, below, surface.defaultBlockState());
                        }
                    }
                }
            }
            // Clear room for the gate ring and walkway.
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 6; dz++) {
                    for (int dy = 0; dy <= 6; dy++) {
                        BlockPos p = gatePos.offset(dx, dy, dz);
                        if (p.getY() <= gatePos.getY() + 1 && dz >= -3 && dz <= 5 && Math.abs(dx) <= 3) {
                            // Keep floor intact, clear above it.
                        }
                        set(level, p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
            // Restore the floor under the cleared volume.
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius - 1; dz <= radius + 2; dz++) {
                    set(level, gatePos.offset(dx, -1, dz), surface.defaultBlockState());
                }
            }
            set(level, gatePos, ModBlocks.STARGATE.get().defaultBlockState().setValue(StargateBlock.FACING, facing));
        }

        if (!level.getBlockState(dhdPos).is(ModBlocks.DHD.get())) {
            if (!level.getBlockState(dhdPos.below()).isSolid()) {
                set(level, dhdPos.below(), surface.defaultBlockState());
            }
            set(level, dhdPos, ModBlocks.DHD.get().defaultBlockState());
        }
        return gatePos;
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    private GateTerrain() {
    }
}
