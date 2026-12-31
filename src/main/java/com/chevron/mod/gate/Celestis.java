package com.chevron.mod.gate;

import com.chevron.mod.Chevron;
import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * The Celestis gate world, home of the Ori Priors in this phase. Terrain comes from a flat
 * world preset in the data pack; this class prepares the fixed gate and its DHD.
 */
public final class Celestis {
    public static final ResourceKey<Level> DIMENSION =
            ResourceKey.create(Registries.DIMENSION,
                    ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "celestis"));

    public static final int SURFACE_Y = 68;
    public static final BlockPos GATE_SITE = new BlockPos(64, SURFACE_Y, 64);
    public static final Direction GATE_FACING = Direction.SOUTH;

    public static boolean isCelestis(ResourceKey<Level> dimension) {
        return DIMENSION.equals(dimension);
    }

    public static BlockPos dhdSite(BlockPos gatePos, Direction facing) {
        int sideX = -facing.getStepZ();
        int sideZ = facing.getStepX();
        return gatePos.offset(facing.getStepX() * 2 + sideX, 0, facing.getStepZ() * 2 + sideZ);
    }

    /**
     * Builds the fixed Celestis gate and DHD if they are missing, then returns the gate base.
     */
    public static BlockPos ensureGate(ServerLevel level) {
        BlockPos gatePos = GATE_SITE;
        BlockPos dhdPos = dhdSite(gatePos, GATE_FACING);
        if (!level.getBlockState(gatePos).is(ModBlocks.STARGATE.get())) {
            for (int x = -2; x <= 3; x++) {
                for (int y = 0; y <= 4; y++) {
                    for (int z = -2; z <= 5; z++) {
                        BlockPos p = gatePos.offset(x, y, z);
                        if (p.equals(dhdPos)) {
                            continue;
                        }
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
            for (int x = -2; x <= 3; x++) {
                for (int z = -2; z <= 5; z++) {
                    BlockPos floor = gatePos.offset(x, -1, z);
                    if (level.getBlockState(floor).isAir()) {
                        level.setBlock(floor, Blocks.STONE_BRICKS.defaultBlockState(), 2);
                    }
                }
            }
            level.setBlock(gatePos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(StargateBlock.FACING, GATE_FACING), 3);
        }
        if (!level.getBlockState(dhdPos).is(ModBlocks.DHD.get())) {
            if (level.getBlockState(dhdPos.below()).isAir()) {
                level.setBlock(dhdPos.below(), Blocks.STONE_BRICKS.defaultBlockState(), 2);
            }
            level.setBlock(dhdPos, ModBlocks.DHD.get().defaultBlockState(), 3);
        }
        GateSites.ensure(level, GateSites.CELESTIS, gatePos, GATE_FACING);
        GateSavedData.get(level).register(level.dimension(), gatePos);
        return gatePos;
    }

    private Celestis() {
    }
}
