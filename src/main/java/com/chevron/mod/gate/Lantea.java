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
 * The Lantea gate world: an ocean with a stone platform for the gate and DHD.
 * Terrain comes from a flat world preset in the data pack; this class builds the platform,
 * fixed gate and DHD.
 */
public final class Lantea {
    public static final ResourceKey<Level> DIMENSION =
            ResourceKey.create(Registries.DIMENSION,
                    ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "lantea"));

    public static final int SURFACE_Y = 67;
    public static final BlockPos GATE_SITE = new BlockPos(64, SURFACE_Y, 64);
    public static final Direction GATE_FACING = Direction.SOUTH;

    public static boolean isLantea(ResourceKey<Level> dimension) {
        return DIMENSION.equals(dimension);
    }

    public static BlockPos dhdSite(BlockPos gatePos, Direction facing) {
        int sideX = -facing.getStepZ();
        int sideZ = facing.getStepX();
        return gatePos.offset(facing.getStepX() * 2 + sideX, 0, facing.getStepZ() * 2 + sideZ);
    }

    /**
     * Builds the Lantea platform, gate and DHD if they are missing, then returns the gate base.
     */
    public static BlockPos ensureGate(ServerLevel level) {
        BlockPos gatePos = GATE_SITE;
        BlockPos dhdPos = dhdSite(gatePos, GATE_FACING);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                BlockPos floor = gatePos.offset(x, -1, z);
                if (!level.getBlockState(floor).is(Blocks.STONE) && !level.getBlockState(floor).is(ModBlocks.STARGATE.get())) {
                    level.setBlock(floor, Blocks.STONE.defaultBlockState(), 2);
                }
            }
        }
        if (!level.getBlockState(gatePos).is(ModBlocks.STARGATE.get())
                && !level.getBlockState(gatePos).is(ModBlocks.PEGASUS_STARGATE.get())) {
            for (int x = -3; x <= 4; x++) {
                for (int y = 0; y <= 4; y++) {
                    for (int z = -3; z <= 6; z++) {
                        BlockPos p = gatePos.offset(x, y, z);
                        if (p.equals(dhdPos)) {
                            continue;
                        }
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
            level.setBlock(gatePos, ModBlocks.STARGATE.get().defaultBlockState()
                    .setValue(StargateBlock.FACING, GATE_FACING), 3);
        }
        if (!level.getBlockState(dhdPos).is(ModBlocks.DHD.get())) {
            level.setBlock(dhdPos, ModBlocks.DHD.get().defaultBlockState(), 3);
        }
        GateSites.ensure(level, GateSites.LANTEA, gatePos, GATE_FACING);
        GateSavedData.get(level).register(level.dimension(), gatePos);
        return gatePos;
    }

    private Lantea() {
    }
}
