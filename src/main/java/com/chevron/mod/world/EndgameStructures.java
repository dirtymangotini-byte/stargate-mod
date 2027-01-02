package com.chevron.mod.world;

import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gene-locked world sites. The Ancient outpost holds the control chair in Abydos.
 * The dormant ship dock holds a sleeping ship in Lantea.
 */
public final class EndgameStructures {
    private EndgameStructures() {
    }

    public static BlockPos chairPosFor(BlockPos gatePos) {
        return gatePos.offset(10, 0, -6);
    }

    public static BlockPos outpostBaseFor(BlockPos gatePos) {
        return gatePos.offset(10, 0, -6);
    }

    public static BlockPos shipDockBaseFor(BlockPos gatePos) {
        return gatePos.offset(-10, 0, -6);
    }

    /**
     * Builds a small Ancient outpost east of the Abydos gate with a control chair.
     * The chair dials the expedition site from its own power supply. Gene carrier only.
     */
    public static BlockPos ensureOutpost(ServerLevel level, BlockPos gatePos, Direction facing) {
        BlockPos base = outpostBaseFor(gatePos);
        Block marker = Blocks.CHISELED_QUARTZ_BLOCK;
        if (level.getBlockState(base.below()).is(marker)) {
            return base;
        }
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = -1; dy <= 6; dy++) {
                    BlockState state = Blocks.AIR.defaultBlockState();
                    if (dy == -1) {
                        state = ModBlocks.ATLANTIS_FLOOR.get().defaultBlockState();
                    } else if (dy == 0 && (Math.abs(dx) == 5 || Math.abs(dz) == 5)) {
                        if (dx == 0 && dz == 5) {
                            state = Blocks.AIR.defaultBlockState();
                        } else {
                            state = ModBlocks.ATLANTIS_WALL.get().defaultBlockState();
                        }
                    } else if (dy > 0 && (Math.abs(dx) == 5 || Math.abs(dz) == 5)) {
                        state = ModBlocks.ATLANTIS_WALL.get().defaultBlockState();
                    } else if (dy == 5 && (Math.abs(dx) <= 4 && Math.abs(dz) <= 4)) {
                        state = ModBlocks.ATLANTIS_WALL.get().defaultBlockState();
                    }
                    level.setBlock(base.offset(dx, dy, dz), state, 2);
                }
            }
        }
        level.setBlock(base, ModBlocks.CONTROL_CHAIR.get().defaultBlockState()
                .setValue(com.chevron.mod.block.ControlChairBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(base.offset(-3, 0, -3), ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState(), 3);
        level.setBlock(base.offset(3, 0, -3), ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState(), 3);
        level.setBlock(base.below(), marker.defaultBlockState(), 3);
        return base;
    }

    /**
     * Builds a landing dock west of the Lantea gate and parks a dormant ship above it.
     * Only a gene carrier can wake the ship. It then flies and can pass gates like any ship.
     */
    public static BlockPos ensureDormantDock(ServerLevel level, BlockPos gatePos, Direction facing) {
        BlockPos base = shipDockBaseFor(gatePos);
        Block marker = Blocks.PRISMARINE_BRICKS;
        if (level.getBlockState(base.below()).is(marker)) {
            return base;
        }
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                level.setBlock(base.offset(dx, -1, dz), ModBlocks.ATLANTIS_FLOOR.get().defaultBlockState(), 2);
                for (int dy = 0; dy <= 4; dy++) {
                    boolean pillar = (Math.abs(dx) == 5 || Math.abs(dz) == 5) && (dx == 0 || dz == 0);
                    level.setBlock(base.offset(dx, dy, dz), pillar ? ModBlocks.ATLANTIS_WALL.get().defaultBlockState()
                            : Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        level.setBlock(base.offset(-4, 0, -4), ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState(), 3);
        level.setBlock(base.offset(4, 0, 4), ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState(), 3);
        level.setBlock(base.offset(0, -1, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(base.below(), marker.defaultBlockState(), 3);
        if (level.getEntitiesOfClass(com.chevron.mod.entity.ShipEntity.class,
                new net.minecraft.world.phys.AABB(base).inflate(24.0)).isEmpty()) {
            com.chevron.mod.entity.ShipEntity ship = ModEntities.DORMANT_SHIP.get().create(level);
            if (ship != null) {
                ship.setKind(com.chevron.mod.entity.ShipKind.ALKESH);
                ship.setDormant(true);
                ship.setPos(base.getX() + 0.5, base.getY() + 4.0, base.getZ() + 0.5);
                level.addFreshEntity(ship);
            }
        }
        return base;
    }

    public static boolean hasDormantShipNear(ServerLevel level, BlockPos pos) {
        for (com.chevron.mod.entity.ShipEntity ship : level.getEntitiesOfClass(com.chevron.mod.entity.ShipEntity.class,
                new net.minecraft.world.phys.AABB(pos).inflate(32.0))) {
            if (ship.isDormant()) {
                return true;
            }
        }
        return false;
    }
}
