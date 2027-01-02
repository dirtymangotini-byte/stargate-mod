package com.chevron.mod.gate;

import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.entity.ShipEntity;
import net.minecraft.network.chat.Component;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Set;

/**
 * Moves entities, ships and other vehicles through an open wormhole and prepares the arrival area.
 */
public final class GateTravel {
    private static final String COOLDOWN_TAG = "chevron_gate_until";

    public static void tick(StargateBlockEntity gate) {
        if (!(gate.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (gate.getState() != GateState.ACTIVE || gate.isIrisClosed() || gate.isReturnBlocked()) {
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
                || destination.getState() != GateState.ACTIVE) {
            return;
        }
        if (destination.isIrisClosed()) {
            if (level.getGameTime() % 40 == 0) {
                for (ServerPlayer near : level.getPlayers(p -> p.distanceToSqr(
                        gate.getBlockPos().getX() + 0.5, gate.getBlockPos().getY() + 1.5,
                        gate.getBlockPos().getZ() + 0.5) < 36.0)) {
                    near.displayClientMessage(DialFeedback.IRIS_CLOSED.message(), true);
                }
            }
            return;
        }

        Direction facing = gate.getBlockState().getValue(StargateBlock.FACING);
        BlockPos base = gate.getBlockPos();
        double centerX = base.getX() + 0.5;
        double centerZ = base.getZ() + 0.5;
        double nx = facing.getStepX();
        double nz = facing.getStepZ();
        double halfWidth = horizonHalfWidth(gate);
        double height = horizonHeight(gate);
        double searchRadius = halfWidth + 2.0;
        AABB search = new AABB(centerX - searchRadius, base.getY() - 0.5, centerZ - searchRadius,
                centerX + searchRadius, base.getY() + height + 1.5, centerZ + searchRadius);
        List<Entity> entities = level.getEntitiesOfClass(Entity.class, search,
                entity -> entity.isAlive() && !entity.isSpectator() && !(entity instanceof ShipEntity)
                        && entity.getPassengers().isEmpty() && entity.getVehicle() == null);

        GateSavedData access = GateSavedData.get(level);
        for (Entity entity : entities) {
            if (entity instanceof ServerPlayer traveller
                    && (!access.canUse(level, base, traveller) || !access.canUse(target, linkPos, traveller))) {
                if (traveller.tickCount % 40 == 0) {
                    traveller.displayClientMessage(Component.translatable("message.chevron.gate_locked"), true);
                }
                continue;
            }
            if ((gate.isShieldActive() || destination.isShieldActive())
                    && !(entity instanceof ServerPlayer bypasser && gate.hasBypass(bypasser))) {
                if (entity instanceof ServerPlayer blocked && blocked.tickCount % 40 == 0) {
                    blocked.displayClientMessage(Component.translatable("message.chevron.shield_blocked"), true);
                }
                continue;
            }
            double dx = entity.getX() - centerX;
            double dz = entity.getZ() - centerZ;
            double along = dx * nx + dz * nz;
            double side = dx * (-nz) + dz * nx;
            double above = entity.getY() - base.getY();
            boolean inHorizon = along > -0.4 && along < 1.8
                    && Math.abs(side) < halfWidth
                    && above > 0.1 && above < height;
            if (!inHorizon) {
                continue;
            }
            if (entity.getPersistentData().getLong(COOLDOWN_TAG) > level.getGameTime()) {
                continue;
            }
            Direction exitFacing = destination.getBlockState().getValue(StargateBlock.FACING);
            BlockPos exitBase = destination.getBlockPos();
            double exitOffset = 2.2 + (destination.isSupergate() ? Supergate.radius() * 0.5 : 0.0);
            double exitX = exitBase.getX() + 0.5 + exitFacing.getStepX() * exitOffset;
            double exitY = exitBase.getY() + 0.05;
            double exitZ = exitBase.getZ() + 0.5 + exitFacing.getStepZ() * exitOffset;
            prepareLanding(target, exitBase, exitFacing, exitX, exitY, exitZ);
            if (entity instanceof ServerPlayer traveller) {
                GateOptions.rememberPrevious(traveller);
            }
            entity.getPersistentData().putLong(COOLDOWN_TAG, target.getGameTime() + 80L);
            boolean moved = entity.teleportTo(target, exitX, exitY, exitZ, Set.of(), exitFacing.toYRot(), 0.0F);
            if (moved) {
                if (entity instanceof ServerPlayer traveller) {
                    com.chevron.mod.compat.FtbQuestsCompat.onTravel(traveller, target.dimension().location().toString());
                    com.chevron.mod.world.WorldRules.onGateUsed(traveller, target);
                }
                entity.getPersistentData().putLong(COOLDOWN_TAG, target.getGameTime() + 80L);
                gate.ripple();
                destination.ripple();
                String who = entity.getName().getString();
                access.addLog("Travel " + who + " from " + level.dimension().location() + " " + base.toShortString()
                        + " to " + target.dimension().location() + " " + exitBase.toShortString());
                level.playSound(null, base, ModSounds.GATE_TRAVEL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                target.playSound(null, exitBase, ModSounds.GATE_TRAVEL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }

        // Other vehicles (boats, minecarts and mod vehicles) with a player rider: simple bounding box check at the horizon.
        List<Entity> vehicles = level.getEntitiesOfClass(Entity.class, search,
                e -> e.isAlive() && !e.isSpectator() && !(e instanceof ServerPlayer) && !(e instanceof LivingEntity)
                        && !e.getPassengers().isEmpty()
                        && e.getPassengers().stream().anyMatch(p -> p instanceof ServerPlayer));
        for (Entity vehicle : vehicles) {
            ServerPlayer rider = null;
            for (Entity passenger : vehicle.getPassengers()) {
                if (passenger instanceof ServerPlayer player) {
                    rider = player;
                    break;
                }
            }
            if (rider != null) {
                tryVehicleTravel(vehicle, level, rider);
            }
        }
    }

    public static double horizonHalfWidth(StargateBlockEntity gate) {
        return gate.isSupergate() ? Supergate.radius() + 0.5 : 1.35;
    }

    public static double horizonHeight(StargateBlockEntity gate) {
        return gate.isSupergate() ? Supergate.radius() * 2.0 + 1.0 : 3.6;
    }

    /** Sends a traveller back to the position saved before their last gate trip. */
    public static boolean returnToPrevious(ServerPlayer player) {
        return GateOptions.returnToPrevious(player);
    }

    public static void prepareLanding(ServerLevel level, BlockPos gateBase, Direction gateFacing,
                                      double landingX, double landingY, double landingZ) {
        prepareLanding(level, gateBase, gateFacing, landingX, landingY, landingZ, 1);
    }

    public static void prepareLanding(ServerLevel level, BlockPos gateBase, Direction gateFacing,
                                      double landingX, double landingY, double landingZ, int radius) {
        BlockPos feet = BlockPos.containing(landingX, landingY + 0.1, landingZ);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = 0; dy <= Math.max(2, radius); dy++) {
                    BlockPos p = feet.offset(dx, dy, dz);
                    if (level.getBlockState(p).is(ModBlocks.STARGATE.get())
                            || level.getBlockState(p).is(ModBlocks.SUPERGATE.get())
                            || level.getBlockState(p).is(ModBlocks.PEGASUS_STARGATE.get())
                            || level.getBlockState(p).is(ModBlocks.DHD.get())
                            || level.getBlockState(p).is(ModBlocks.PUDDLE_JUMPER_DHD.get())) {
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

    /** Moves any piloted Chevron ship through an open gate, with its riders, to the linked gate. */
    public static boolean tryShipTravel(ShipEntity ship, ServerLevel level) {
        ServerPlayer pilot = ship.getControllingPassenger() instanceof ServerPlayer controlling ? controlling : null;
        if (pilot == null) {
            for (Entity passenger : ship.getPassengers()) {
                if (passenger instanceof ServerPlayer player) {
                    pilot = player;
                    break;
                }
            }
        }
        if (pilot == null) {
            return false;
        }
        return tryVehicleTravel(ship, level, pilot);
    }

    /**
     * Moves any vehicle (a Chevron ship or another mod's vehicle) through an open gate when its
     * bounding box touches the event horizon. All riders arrive on the far side.
     */
    public static boolean tryVehicleTravel(Entity vehicle, ServerLevel level, ServerPlayer pilot) {
        if (vehicle == null || pilot == null) {
            return false;
        }
        if (vehicle.getPersistentData().getLong(COOLDOWN_TAG) > level.getGameTime()) {
            return false;
        }
        for (BlockPos gatePos : GateSavedData.get(level).positions(level)) {
            if (!(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
                continue;
            }
            if (gate.getState() != GateState.ACTIVE || gate.isIrisClosed() || gate.isReturnBlocked()
                    || gate.getLinkPos() == null || gate.getLinkDim() == null) {
                continue;
            }
            if (!GateSavedData.get(level).canUse(level, gatePos, pilot)) {
                if (pilot.tickCount % 40 == 0) {
                    pilot.displayClientMessage(Component.translatable("message.chevron.gate_locked"), true);
                }
                continue;
            }
            if (gate.isShieldActive() && !gate.hasBypass(pilot)) {
                if (pilot.tickCount % 40 == 0) {
                    pilot.displayClientMessage(Component.translatable("message.chevron.shield_blocked"), true);
                }
                continue;
            }
            Direction facing = gate.getBlockState().getValue(StargateBlock.FACING);
            double centerX = gatePos.getX() + 0.5;
            double centerZ = gatePos.getZ() + 0.5;
            double nx = facing.getStepX();
            double nz = facing.getStepZ();
            double dx = vehicle.getX() - centerX;
            double dz = vehicle.getZ() - centerZ;
            double along = dx * nx + dz * nz;
            double side = dx * (-nz) + dz * nx;
            double halfWidth = horizonHalfWidth(gate);
            double height = horizonHeight(gate);
            double reach = halfWidth + vehicle.getBbWidth() * 0.35;
            double depth = 1.9 + vehicle.getBbWidth() * 0.25;
            AABB bb = vehicle.getBoundingBox();
            double[] xs = {bb.minX - centerX, bb.maxX - centerX};
            double[] zs = {bb.minZ - centerZ, bb.maxZ - centerZ};
            double minAlong = Double.MAX_VALUE;
            double maxAlong = -Double.MAX_VALUE;
            for (double cx : xs) {
                for (double cz : zs) {
                    double a = cx * nx + cz * nz;
                    minAlong = Math.min(minAlong, a);
                    maxAlong = Math.max(maxAlong, a);
                }
            }
            double aboveMin = bb.minY - gatePos.getY();
            double aboveMax = bb.maxY - gatePos.getY();
            boolean inHorizon = maxAlong > -depth && minAlong < depth
                    && Math.abs(side) < reach
                    && aboveMax > 0.2 && aboveMin < height + vehicle.getBbHeight();
            if (!inHorizon) {
                continue;
            }
            ServerLevel target = level.getServer().getLevel(gate.getLinkDim());
            if (target == null) {
                continue;
            }
            BlockPos destPos = gate.getLinkPos();
            if (!(target.getBlockEntity(destPos) instanceof StargateBlockEntity destination)
                    || destination.getState() != GateState.ACTIVE || destination.isIrisClosed()) {
                continue;
            }
            if (!GateSavedData.get(target).canUse(target, destPos, pilot)) {
                if (pilot.tickCount % 40 == 0) {
                    pilot.displayClientMessage(Component.translatable("message.chevron.gate_locked"), true);
                }
                continue;
            }
            if (destination.isShieldActive() && !gate.hasBypass(pilot)) {
                if (pilot.tickCount % 40 == 0) {
                    pilot.displayClientMessage(Component.translatable("message.chevron.shield_blocked"), true);
                }
                continue;
            }
            Direction exitFacing = destination.getBlockState().getValue(StargateBlock.FACING);
            double exitReach = (destination.isSupergate() ? Supergate.radius() + 2.0 : 3.2)
                    + vehicle.getBbWidth() * 0.4;
            double exitX = destPos.getX() + 0.5 + exitFacing.getStepX() * exitReach;
            double exitY = destPos.getY() + 1.0;
            double exitZ = destPos.getZ() + 0.5 + exitFacing.getStepZ() * exitReach;
            int clearRadius = Math.max(1, (int) Math.ceil(vehicle.getBbWidth() / 2.0));
            prepareLanding(target, destPos, exitFacing, exitX, exitY, exitZ, clearRadius);
            for (int dy = 1; dy <= 3; dy++) {
                for (int ox = -clearRadius; ox <= clearRadius; ox++) {
                    for (int oz = -clearRadius; oz <= clearRadius; oz++) {
                        BlockPos p = BlockPos.containing(exitX + ox, exitY + dy, exitZ + oz);
                        if (!target.getBlockState(p).isAir() && !target.getBlockState(p).is(ModBlocks.STARGATE.get())
                                && !target.getBlockState(p).is(ModBlocks.SUPERGATE.get())
                                && !target.getBlockState(p).is(ModBlocks.PEGASUS_STARGATE.get())) {
                            target.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }
            List<Entity> riders = List.copyOf(vehicle.getPassengers());
            if (!vehicle.teleportTo(target, exitX, exitY, exitZ, Set.of(), exitFacing.toYRot(), 0.0F)) {
                continue;
            }
            for (Entity rider : riders) {
                if (!rider.isRemoved()) {
                    rider.teleportTo(target, exitX, exitY + 0.35, exitZ, Set.of(), exitFacing.toYRot(), 0.0F);
                }
            }
            vehicle.getPersistentData().putLong(COOLDOWN_TAG, target.getGameTime() + 100L);
            for (Entity rider : riders) {
                rider.getPersistentData().putLong(COOLDOWN_TAG, target.getGameTime() + 100L);
            }
            gate.ripple();
            destination.ripple();
            String name = vehicle instanceof ShipEntity ship ? ship.getKind().displayName() : vehicle.getName().getString();
            GateSavedData.get(level).addLog("Vehicle " + name + " from "
                    + level.dimension().location() + " " + gatePos.toShortString() + " to "
                    + target.dimension().location() + " " + destPos.toShortString());
            vehicle.setDeltaMovement(0.0, 0.05, 0.0);
            level.playSound(null, gatePos, ModSounds.GATE_TRAVEL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            target.playSound(null, destPos, ModSounds.GATE_TRAVEL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            pilot.displayClientMessage(Component.translatable("message.chevron.ship_travelled", name), true);
            return true;
        }
        return false;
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
        if (target.getBlockEntity(gateBase) instanceof StargateBlockEntity gate) {
            gate.ripple();
        }
        return player.teleportTo(target, x, y, z, Set.of(), facing.toYRot(), 0.0F);
    }

    private GateTravel() {
    }
}
