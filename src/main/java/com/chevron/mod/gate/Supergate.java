package com.chevron.mod.gate;

import com.chevron.mod.ChevronConfig;
import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Large supergate multiblock: a square ring of frame blocks around a supergate core. */
public final class Supergate {
    public static final int CHEVRONS = 9;

    public static boolean isCore(BlockState state) {
        return state.is(ModBlocks.SUPERGATE.get());
    }

    public static int radius() {
        return ChevronConfig.SUPERGATE_RADIUS.get();
    }

    public static Direction facing(BlockState state) {
        return state.getValue(StargateBlock.FACING);
    }

    /** True when every frame block around the core is present at the configured radius. */
    public static boolean isComplete(Level level, BlockPos corePos) {
        if (level == null || !(level.getBlockState(corePos).getBlock() instanceof StargateBlock)) {
            return false;
        }
        Direction facing = facing(level.getBlockState(corePos));
        Direction perp = facing.getClockWise();
        int r = radius();
        for (int i = -r; i <= r; i++) {
            for (int j = -r; j <= r; j++) {
                if (Math.max(Math.abs(i), Math.abs(j)) != r) {
                    continue;
                }
                BlockPos p = corePos.offset(perp.getStepX() * i, j, perp.getStepZ() * i);
                if (!level.getBlockState(p).is(ModBlocks.SUPERGATE_FRAME.get())) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Places the configured frame ring around a placed supergate core. Returns the number of frame blocks. */
    public static int buildFrame(ServerLevel level, BlockPos corePos, Direction facing) {
        Direction perp = facing.getClockWise();
        int r = radius();
        int placed = 0;
        for (int i = -r; i <= r; i++) {
            for (int j = -r; j <= r; j++) {
                if (Math.max(Math.abs(i), Math.abs(j)) != r) {
                    continue;
                }
                BlockPos p = corePos.offset(perp.getStepX() * i, j, perp.getStepZ() * i);
                level.setBlock(p, ModBlocks.SUPERGATE_FRAME.get().defaultBlockState(), 3);
                placed++;
            }
        }
        return placed;
    }

    public static int frameBlockCount() {
        int r = radius();
        return 8 * r;
    }

    private Supergate() {
    }
}
