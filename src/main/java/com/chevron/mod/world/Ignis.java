package com.chevron.mod.world;

import com.chevron.mod.Chevron;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateTerrain;
import com.chevron.mod.gate.GateSites;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * Ignis, the lava rule world. It looks calm until a player takes the forge treasure;
 * then the record turns the world hostile and Jaffa raids arrive.
 */
public final class Ignis {
    public static final ResourceKey<Level> DIMENSION =
            ResourceKey.create(Registries.DIMENSION,
                    ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "ignis"));
    public static final int SURFACE_Y = 68;
    public static final BlockPos GATE_SITE = new BlockPos(64, SURFACE_Y, 64);
    public static final Direction GATE_FACING = Direction.SOUTH;

    public static boolean isIgnis(ResourceKey<Level> dimension) {
        return DIMENSION.equals(dimension);
    }

    public static BlockPos ensureGate(ServerLevel level) {
        BlockPos gatePos = GateTerrain.ensureGate(level, GATE_SITE, GATE_FACING, Blocks.MAGMA_BLOCK, false);
        GateSites.ensure(level, "ignis", gatePos, GATE_FACING);
        WorldStructures.ensure(level, "ignis", gatePos, GATE_FACING);
        GateSavedData.get(level).register(level.dimension(), gatePos);
        return gatePos;
    }

    private Ignis() {
    }
}
