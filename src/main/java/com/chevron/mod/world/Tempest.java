package com.chevron.mod.world;

import com.chevron.mod.Chevron;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateSites;
import com.chevron.mod.gate.GateTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * Tempest, the storm rule world. It has one clear hazard: lightning strikes on
 * any player who stands under open sky.
 */
public final class Tempest {
    public static final ResourceKey<Level> DIMENSION =
            ResourceKey.create(Registries.DIMENSION,
                    ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "tempest"));
    public static final int SURFACE_Y = 68;
    public static final BlockPos GATE_SITE = new BlockPos(64, SURFACE_Y, 64);
    public static final Direction GATE_FACING = Direction.SOUTH;

    public static boolean isTempest(ResourceKey<Level> dimension) {
        return DIMENSION.equals(dimension);
    }

    public static BlockPos ensureGate(ServerLevel level) {
        BlockPos gatePos = GateTerrain.ensureGate(level, GATE_SITE, GATE_FACING, Blocks.STONE_BRICKS, false);
        GateSites.ensure(level, "tempest", gatePos, GATE_FACING);
        WorldStructures.ensure(level, "tempest", gatePos, GATE_FACING);
        GateSavedData.get(level).register(level.dimension(), gatePos);
        return gatePos;
    }

    private Tempest() {
    }
}
