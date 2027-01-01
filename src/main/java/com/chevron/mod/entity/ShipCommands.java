package com.chevron.mod.entity;

import com.chevron.mod.Chevron;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;

/** Ship commands: /chevron ship recall and /chevron ship repair. */
@EventBusSubscriber(modid = Chevron.MOD_ID)
public final class ShipCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("chevron").then(Commands.literal("ship")
                .then(Commands.literal("recall").executes(ctx -> recall(ctx.getSource())))
                .then(Commands.literal("repair")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> repair(ctx.getSource())))));
    }

    private static int recall(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        List<ShipEntity> ships = level.getEntitiesOfClass(ShipEntity.class, player.getBoundingBox().inflate(128.0), ShipEntity::isAlive);
        if (ships.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.chevron.ship_no_ship"), true);
            return 0;
        }
        ShipEntity best = ships.get(0);
        double bestDist = best.distanceToSqr(player);
        for (ShipEntity ship : ships) {
            double d = ship.distanceToSqr(player);
            if (d < bestDist) {
                best = ship;
                bestDist = d;
            }
        }
        best.ejectPassengers();
        best.setDeltaMovement(Vec3.ZERO);
        best.teleportTo(player.getX() + 4.0, player.getY() + 1.0, player.getZ() + 4.0);
        player.displayClientMessage(Component.translatable("message.chevron.ship_recalled"), true);
        return 1;
    }

    private static int repair(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        List<ShipEntity> ships = level.getEntitiesOfClass(ShipEntity.class, player.getBoundingBox().inflate(32.0), ShipEntity::isAlive);
        int count = 0;
        for (ShipEntity ship : ships) {
            if (ship.repair(ship.getMaxHull())) {
                count++;
            }
        }
        final int repaired = count;
        player.displayClientMessage(Component.translatable("message.chevron.ship_repaired_all", repaired), true);
        return count;
    }

    private ShipCommands() {
    }
}
