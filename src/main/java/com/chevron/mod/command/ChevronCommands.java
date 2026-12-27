package com.chevron.mod.command;

import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.gate.Abydos;
import com.chevron.mod.gate.Celestis;
import com.chevron.mod.gate.Chulak;
import com.chevron.mod.gate.Destiny;
import com.chevron.mod.gate.Cimmeria;
import com.chevron.mod.gate.Dakara;
import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GatePower;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateTravel;
import com.chevron.mod.gate.Langara;
import com.chevron.mod.gate.Lantea;
import com.chevron.mod.gate.Othala;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jetbrains.annotations.Nullable;

public final class ChevronCommands {
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("chevron")
                .then(Commands.literal("dial")
                        .then(Commands.argument("address", StringArgumentType.word()).executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            StargateBlockEntity gate = nearbyGate(player);
                            if (gate == null) {
                                ctx.getSource().sendFailure(Component.translatable("message.chevron.no_gate_nearby"));
                                return 0;
                            }
                            GateAddress address = GateAddresses.byId(StringArgumentType.getString(ctx, "address"));
                            if (address == null) {
                                ctx.getSource().sendFailure(Component.translatable("message.chevron.unknown_address"));
                                return 0;
                            }
                            net.minecraft.world.item.ItemStack zpm = null;
                            if (address.requiresZpm()) {
                                zpm = GatePower.findChargedZpm(player);
                                if (zpm == null) {
                                    ctx.getSource().sendFailure(Component.translatable("message.chevron.needs_zpm"));
                                    return 0;
                                }
                            }
                            String failure = gate.startDial(address, address.symbols());
                            if (failure != null) {
                                ctx.getSource().sendFailure(Component.translatable(failure));
                                return 0;
                            }
                            if (zpm != null) {
                                GatePower.drainZpm(zpm);
                            }
                            ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.dialling", address.displayName()), false);
                            return 1;
                        })))
                .then(Commands.literal("close").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    StargateBlockEntity gate = nearbyGate(player);
                    if (gate == null) {
                        ctx.getSource().sendFailure(Component.translatable("message.chevron.no_gate_nearby"));
                        return 0;
                    }
                    gate.close(true, true);
                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.gate_closed"), true);
                    return 1;
                }))
                .then(Commands.literal("iris").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    StargateBlockEntity gate = nearbyGate(player);
                    if (gate == null) {
                        ctx.getSource().sendFailure(Component.translatable("message.chevron.no_gate_nearby"));
                        return 0;
                    }
                    gate.toggleIris();
                    ctx.getSource().sendSuccess(() -> Component.translatable(gate.isIrisClosed()
                            ? "message.chevron.iris_closed" : "message.chevron.iris_open"), true);
                    return 1;
                }))
                .then(Commands.literal("tp")
                        .then(Commands.argument("world", StringArgumentType.word()).executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String world = StringArgumentType.getString(ctx, "world");
                            MinecraftServer server = ctx.getSource().getServer();
                            if (world.equalsIgnoreCase("abydos")) {
                                ServerLevel abydos = server.getLevel(Abydos.DIMENSION);
                                if (abydos == null) {
                                    ctx.getSource().sendFailure(Component.literal("Abydos is not loaded."));
                                    return 0;
                                }
                                BlockPos gatePos = Abydos.ensureGate(abydos);
                                if (GateTravel.arriveAt(player, abydos, gatePos, Abydos.GATE_FACING)) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.abydos")), false);
                                    return 1;
                                }
                            } else if (world.equalsIgnoreCase("chulak")) {
                                ServerLevel chulak = server.getLevel(Chulak.DIMENSION);
                                if (chulak == null) {
                                    ctx.getSource().sendFailure(Component.literal("Chulak is not loaded."));
                                    return 0;
                                }
                                BlockPos gatePos = Chulak.ensureGate(chulak);
                                if (GateTravel.arriveAt(player, chulak, gatePos, Chulak.GATE_FACING)) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.chulak")), false);
                                    return 1;
                                }
                            } else if (world.equalsIgnoreCase("dakara")) {
                                ServerLevel dakara = server.getLevel(Dakara.DIMENSION);
                                if (dakara == null) {
                                    ctx.getSource().sendFailure(Component.literal("Dakara is not loaded."));
                                    return 0;
                                }
                                BlockPos gatePos = Dakara.ensureGate(dakara);
                                if (GateTravel.arriveAt(player, dakara, gatePos, Dakara.GATE_FACING)) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.dakara")), false);
                                    return 1;
                                }
                            } else if (world.equalsIgnoreCase("cimmeria")) {
                                ServerLevel cimmeria = server.getLevel(Cimmeria.DIMENSION);
                                if (cimmeria == null) {
                                    ctx.getSource().sendFailure(Component.literal("Cimmeria is not loaded."));
                                    return 0;
                                }
                                BlockPos gatePos = Cimmeria.ensureGate(cimmeria);
                                if (GateTravel.arriveAt(player, cimmeria, gatePos, Cimmeria.GATE_FACING)) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.cimmeria")), false);
                                    return 1;
                                }
                            } else if (world.equalsIgnoreCase("langara")) {
                                ServerLevel langara = server.getLevel(Langara.DIMENSION);
                                if (langara == null) {
                                    ctx.getSource().sendFailure(Component.literal("Langara is not loaded."));
                                    return 0;
                                }
                                BlockPos gatePos = Langara.ensureGate(langara);
                                if (GateTravel.arriveAt(player, langara, gatePos, Langara.GATE_FACING)) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.langara")), false);
                                    return 1;
                                }
                            } else if (world.equalsIgnoreCase("lantea")) {
                                ServerLevel lantea = server.getLevel(Lantea.DIMENSION);
                                if (lantea == null) {
                                    ctx.getSource().sendFailure(Component.literal("Lantea is not loaded."));
                                    return 0;
                                }
                                BlockPos gatePos = Lantea.ensureGate(lantea);
                                if (GateTravel.arriveAt(player, lantea, gatePos, Lantea.GATE_FACING)) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.lantea")), false);
                                    return 1;
                                }
                            } else if (world.equalsIgnoreCase("othala")) {
                                ServerLevel othala = server.getLevel(Othala.DIMENSION);
                                if (othala == null) {
                                    ctx.getSource().sendFailure(Component.literal("Othala is not loaded."));
                                    return 0;
                                }
                                BlockPos gatePos = Othala.ensureGate(othala);
                                if (GateTravel.arriveAt(player, othala, gatePos, Othala.GATE_FACING)) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.othala")), false);
                                    return 1;
                                }
                            } else if (world.equalsIgnoreCase("celestis")) {
                                ServerLevel celestis = server.getLevel(Celestis.DIMENSION);
                                if (celestis == null) {
                                    ctx.getSource().sendFailure(Component.literal("Celestis is not loaded."));
                                    return 0;
                                }
                                BlockPos gatePos = Celestis.ensureGate(celestis);
                                if (GateTravel.arriveAt(player, celestis, gatePos, Celestis.GATE_FACING)) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.celestis")), false);
                                    return 1;
                                }
                            } else if (world.equalsIgnoreCase("destiny")) {
                                ServerLevel destiny = server.getLevel(Destiny.DIMENSION);
                                if (destiny == null) {
                                    ctx.getSource().sendFailure(Component.literal("Destiny is not loaded."));
                                    return 0;
                                }
                                BlockPos gatePos = Destiny.ensureGate(destiny);
                                if (GateTravel.arriveAt(player, destiny, gatePos, Destiny.GATE_FACING)) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.destiny")), false);
                                    return 1;
                                }
                            } else if (world.equalsIgnoreCase("overworld")) {
                                ServerLevel overworld = server.overworld();
                                BlockPos gatePos = GateSavedData.get(overworld).find(overworld);
                                if (gatePos == null) {
                                    ctx.getSource().sendFailure(Component.translatable("message.chevron.no_target_gate"));
                                    return 0;
                                }
                                if (GateTravel.arriveAt(player, overworld, gatePos, overworld.getBlockState(gatePos).getValue(StargateBlock.FACING))) {
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.travelled", Component.translatable("address.chevron.overworld")), false);
                                    return 1;
                                }
                            } else {
                                ctx.getSource().sendFailure(Component.translatable("message.chevron.unknown_address"));
                            }
                            return 0;
                        }))));
    }

    @Nullable
    private static StargateBlockEntity nearbyGate(ServerPlayer player) {
        BlockPos gatePos = DhdBlock.findGate(player.serverLevel(), player.blockPosition(), 16);
        if (gatePos != null && player.serverLevel().getBlockEntity(gatePos) instanceof StargateBlockEntity gate) {
            return gate;
        }
        return null;
    }

    private ChevronCommands() {
    }
}
