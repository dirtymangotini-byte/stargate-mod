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
 * The Cimmeria gate world, home of the Tok'ra in this phase. Terrain comes from a flat
 * world preset in the data pack; this class prepares the fixed gate and its DHD.
 */
public final class Cimmeria {
    public static final ResourceKey<Level> DIMENSION =
            ResourceKey.create(Registries.DIMENSION,
                    ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "cimmeria"));

    public static final int SURFACE_Y = 68;
    public static final BlockPos GATE_SITE = new BlockPos(64, SURFACE_Y, 64);
    public static final Direction GATE_FACING = Direction.SOUTH;

    public static boolean isCimmeria(ResourceKey<Level> dimension) {
        return DIMENSION.equals(dimension);
    }

    public static BlockPos dhdSite(BlockPos gatePos, Direction facing) {
        int sideX = -facing.getStepZ();
        int sideZ = facing.getStepX();
        return gatePos.offset(facing.getStepX() * 2 + sideX, 0, facing.getStepZ() * 2 + sideZ);
    }

    /**
     * Builds the fixed Cimmeria gate and DHD if they are missing, then returns the gate base.
     */
    public static BlockPos ensureGate(ServerLevel level) {
        BlockPos gatePos = GateTerrain.ensureGate(level, GATE_SITE, GATE_FACING, Blocks.GRASS_BLOCK, false);
        GateSites.ensure(level, GateSites.CIMMERIA, gatePos, GATE_FACING);
        com.chevron.mod.world.WorldStructures.ensure(level, "cimmeria", gatePos, GATE_FACING);
        GateSavedData.get(level).register(level.dimension(), gatePos);
        return gatePos;
    }

    private Cimmeria() {
    }
}
