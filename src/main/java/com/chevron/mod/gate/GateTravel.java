package com.chevron.mod.gate;

import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Set;

/**
 * Moves entities through an open wormhole and prepares the arrival area.
 */
public final class GateTravel {
    private static final String COOLDOWN_TAG = "chevron_gate_until";

    public static void tick(StargateBlockEntity gate) {
        if (!(gate.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (gate.getState() != GateState.ACTIVE || gate.isIrisClosed()) {
            return;
        }
        BlockPos linkPos = gate.getLinkPos();
        ResourceKey<Level> linkDim = gate.getLinkDim();
        if (linkPos == null || linkDim == null) {
            return;
        }
        ServerLevel target = level.getServer().getLevel(linkDim);
        if (target == null) {
            return;
        }
        if (!(target.getBlockEntity(linkPos) instanceof StargateBlockEntity destination)
                || destination.getState() != GateState.ACTIVE
                || destination.isIrisClosed()) {
            return;
        }

        Direction facing = gate.getBlockState().getValue(StargateBlock.FACING);
        BlockPos base = gate.getBlockPos();
        double centerX = base.getX() + 0.5;
        double centerZ = base.getZ() + 0.5;
        double nx = facing.getStepX();
        double nz = facing.getStepZ();
        AABB search = new AABB(centerX - 3.0, base.getY() - 0.5, centerZ - 3.0,
                centerX + 3.0, base.getY() + 5.0, centerZ + 3.0);
        List<Entity> entities = level.getEntitiesOfClass(Entity.class, search,
                entity -> entity.isAlive() && !entity.isSpectator());

        for (Entity entity : entities) {
            double dx = entity.getX() - centerX;
            double dz = entity.getZ() - centerZ;
            double along = dx * nx + dz * nz;
            double side = dx * (-nz) + dz * nx;
            double above = entity.getY() - base.getY();
            boolean inHorizon = along > -0.4 && along < 1.8
                    && Math.abs(side) < 1.35
                    && above > 0.1 && above < 3.6;
            if (!inHorizon) {
                continue;
            }
            if (entity.getPersistentData().getLong(COOLDOWN_TAG) > level.getGameTime()) {
                continue;
            }
            Direction exitFacing = destination.getBlockState().getValue(StargateBlock.FACING);
            BlockPos exitBase = destination.getBlockPos();
            double exitX = exitBase.getX() + 0.5 + exitFacing.getStepX() * 2.2;
            double exitY = exitBase.getY() + 0.05;
            double exitZ = exitBase.getZ() + 0.5 + exitFacing.getStepZ() * 2.2;
            prepareLanding(target, exitBase, exitFacing, exitX, exitY, exitZ);
            entity.getPersistentData().putLong(COOLDOWN_TAG, target.getGameTime() + 80L);
            boolean moved = entity.teleportTo(target, exitX, exitY, exitZ, Set.of(), exitFacing.toYRot(), 0.0F);
            if (moved) {
                entity.getPersistentData().putLong(COOLDOWN_TAG, target.getGameTime() + 80L);
                level.playSound(null, base, ModSounds.GATE_TRAVEL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                target.playSound(null, exitBase, ModSounds.GATE_TRAVEL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
    }

    public static void prepareLanding(ServerLevel level, BlockPos gateBase, Direction gateFacing,
                                      double landingX, double landingY, double landingZ) {
        BlockPos feet = BlockPos.containing(landingX, landingY + 0.1, landingZ);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos p = feet.offset(dx, dy, dz);
                    if (level.getBlockState(p).is(ModBlocks.STARGATE.get()) || level.getBlockState(p).is(ModBlocks.DHD.get())) {
                        continue;
                    }
                    if (!level.getBlockState(p).isAir()) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                BlockPos floor = feet.offset(dx, -1, dz);
                if (level.getBlockState(floor).isAir()) {
                    level.setBlock(floor, ModBlocks.NAQUADAH_BLOCK.get().defaultBlockState(), 2);
                }
            }
        }
    }

    /**
     * Sends a player to the front of a gate. Used by the /chevron tp command.
     */
    public static boolean arriveAt(ServerPlayer player, ServerLevel target, BlockPos gateBase, Direction facing) {
        BlockPos floor = gateBase.below();
        if (!target.getBlockState(floor).isSolidRender(target, floor)) {
            target.setBlock(floor, ModBlocks.NAQUADAH_BLOCK.get().defaultBlockState(), 2);
        }
        double x = gateBase.getX() + 0.5 + facing.getStepX() * 2.2;
        double y = gateBase.getY() + 0.05;
        double z = gateBase.getZ() + 0.5 + facing.getStepZ() * 2.2;
        prepareLanding(target, gateBase, facing, x, y, z);
        player.getPersistentData().putLong(COOLDOWN_TAG, target.getGameTime() + 80L);
        return player.teleportTo(target, x, y, z, Set.of(), facing.toYRot(), 0.0F);
    }

    private GateTravel() {
    }
}
