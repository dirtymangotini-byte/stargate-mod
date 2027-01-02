package com.chevron.mod.command;

import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.block.entity.CityShieldBlockEntity;
import com.chevron.mod.block.entity.IrisControlBlockEntity;
import com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity;
import com.chevron.mod.block.entity.ReactorControllerBlockEntity;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.gate.Abydos;
import com.chevron.mod.gate.Celestis;
import com.chevron.mod.gate.Chulak;
import com.chevron.mod.gate.Cimmeria;
import com.chevron.mod.gate.Dakara;
import com.chevron.mod.gate.Destiny;
import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GatePower;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateTravel;
import com.chevron.mod.gate.Langara;
import com.chevron.mod.gate.Lantea;
import com.chevron.mod.gate.Othala;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModItems;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jetbrains.annotations.Nullable;
import java.util.List;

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
                            String addressArg = StringArgumentType.getString(ctx, "address");
                            GateAddress address = GateAddresses.byId(addressArg);
                            if (address == null && addressArg.equalsIgnoreCase("random")) {
                                if (!player.serverLevel().getGameRules().getBoolean(com.chevron.mod.ModGameRules.RANDOM_DIALING)) {
                                    ctx.getSource().sendFailure(Component.translatable("message.chevron.random_disabled"));
                                    return 0;
                                }
                                address = com.chevron.mod.block.entity.DialingComputerBlockEntity.randomAddress(player.serverLevel());
                            }
                            if (address == null) {
                                int[] noteSymbols = GateAddresses.parse(addressArg);
                                if (GateAddresses.validSymbols(noteSymbols)) {
                                    address = com.chevron.mod.network.ChevronNetwork.resolveAddress(noteSymbols);
                                }
                            }
                            if (address == null) {
                                ctx.getSource().sendFailure(Component.translatable("message.chevron.unknown_address"));
                                return 0;
                            }
                            ItemStack zpm = null;
                            if (address.requiresZpm()) {
                                zpm = GatePower.findChargedZpm(player);
                                if (zpm == null) {
                                    ctx.getSource().sendFailure(Component.translatable("message.chevron.needs_zpm"));
                                    return 0;
                                }
                            }
                            String failure = gate.startDial(address, address.symbols(), player);
                            if (failure != null) {
                                ctx.getSource().sendFailure(Component.translatable(failure));
                                return 0;
                            }
                            if (zpm != null) {
                                GatePower.drainZpm(zpm);
                            }
                            GateSavedData commandSaved = GateSavedData.get(player.serverLevel());
                            commandSaved.addHistory(address);
                            if (GateAddresses.isShowWorld(address.id())) {
                                commandSaved.discover(address.id());
                                commandSaved.setLastWorldId(address.id());
                            } else {
                                com.chevron.mod.gate.GeneratedWorlds.Planet planet =
                                        com.chevron.mod.gate.GeneratedWorlds.fromSymbols(address.symbols());
                                commandSaved.storeGenerated(planet);
                                commandSaved.discover(planet.key());
                                commandSaved.setLastWorldId(planet.key());
                            }
                            GateAddress finalAddress = address;
                            ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.dialling",
                                    Component.literal(commandSaved.displayName(finalAddress.id()))), false);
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
                        })))
                // ---- Gate access control ----
                .then(Commands.literal("gate")
                        .then(Commands.literal("allow")
                                .then(Commands.argument("player", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    GateAccessTarget target = gateForCommand(ctx.getSource());
                                    if (target == null) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.no_gate_nearby"));
                                        return 0;
                                    }
                                    if (!GateSavedData.get(target.level()).isOwnerOrOp(target.level(), target.pos(), player)) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.gate_not_owner"));
                                        return 0;
                                    }
                                    String name = StringArgumentType.getString(ctx, "player");
                                    GateSavedData.get(target.level()).allow(target.level(), target.pos(), name);
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.gate_allowed", name), true);
                                    return 1;
                                })))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("player", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    GateAccessTarget target = gateForCommand(ctx.getSource());
                                    if (target == null) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.no_gate_nearby"));
                                        return 0;
                                    }
                                    if (!GateSavedData.get(target.level()).isOwnerOrOp(target.level(), target.pos(), player)) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.gate_not_owner"));
                                        return 0;
                                    }
                                    String name = StringArgumentType.getString(ctx, "player");
                                    boolean removed = GateSavedData.get(target.level()).removeAllowed(target.level(), target.pos(), name);
                                    ctx.getSource().sendSuccess(() -> Component.translatable(removed
                                            ? "message.chevron.gate_removed" : "message.chevron.gate_not_allowed", name), true);
                                    return removed ? 1 : 0;
                                })))
                        .then(Commands.literal("lockdown")
                                .then(Commands.argument("state", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    GateAccessTarget target = gateForCommand(ctx.getSource());
                                    if (target == null) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.no_gate_nearby"));
                                        return 0;
                                    }
                                    if (!GateSavedData.get(target.level()).isOwnerOrOp(target.level(), target.pos(), player)) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.gate_not_owner"));
                                        return 0;
                                    }
                                    String state = StringArgumentType.getString(ctx, "state");
                                    boolean lock = state.equalsIgnoreCase("on") || state.equalsIgnoreCase("true");
                                    if (!lock && !state.equalsIgnoreCase("off") && !state.equalsIgnoreCase("false")) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.gate_lockdown_usage"));
                                        return 0;
                                    }
                                    GateSavedData.get(target.level()).setLocked(target.level(), target.pos(), lock);
                                    ctx.getSource().sendSuccess(() -> Component.translatable(lock
                                            ? "message.chevron.gate_lockdown_on" : "message.chevron.gate_lockdown_off"), true);
                                    return 1;
                                })))
                        .then(Commands.literal("info").executes(ctx -> {
                            GateAccessTarget target = gateForCommand(ctx.getSource());
                            if (target == null) {
                                ctx.getSource().sendFailure(Component.translatable("message.chevron.no_gate_nearby"));
                                return 0;
                            }
                            GateSavedData saved = GateSavedData.get(target.level());
                            String owner = saved.getOwnerName(target.level(), target.pos());
                            boolean locked = saved.isLocked(target.level(), target.pos());
                            String allowed = String.join(", ", saved.getAllowed(target.level(), target.pos()));
                            ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.gate_info",
                                    owner == null ? Component.translatable("message.chevron.gate_no_owner") : owner,
                                    locked,
                                    allowed.isBlank() ? Component.translatable("message.chevron.gate_no_players") : allowed), false);
                            return 1;
                        }))
                        .then(Commands.literal("list").executes(ctx -> {
                            MinecraftServer server = ctx.getSource().getServer();
                            GateSavedData saved = GateSavedData.get(ctx.getSource().getLevel());
                            int count = 0;
                            for (ServerLevel level : server.getAllLevels()) {
                                for (BlockPos pos : saved.positions(level)) {
                                    if (!(level.getBlockEntity(pos) instanceof StargateBlockEntity gate)) {
                                        continue;
                                    }
                                    count++;
                                    if (count <= 20) {
                                        final int index = count;
                                        String owner = saved.getOwnerName(level, pos);
                                        boolean locked = saved.isLocked(level, pos);
                                        String dim = level.dimension().location().toString();
                                        ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.gate_list_entry",
                                                index, dim, pos.toShortString(),
                                                owner == null ? Component.translatable("message.chevron.gate_no_owner") : owner,
                                                Component.translatable(locked ? "message.chevron.gate_locked_yes" : "message.chevron.gate_locked_no"),
                                                gate.getState().name()), false);
                                    }
                                }
                            }
                            final int total = count;
                            if (total == 0) {
                                ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.gate_list_empty"), false);
                            } else {
                                ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.gate_list_header", total), false);
                            }
                            return count;
                        }))
                        .then(Commands.literal("return").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            if (GateTravel.returnToPrevious(player)) {
                                ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.gate_returned"), true);
                                return 1;
                            }
                            ctx.getSource().sendFailure(Component.translatable("message.chevron.gate_no_previous"));
                            return 0;
                        }))
                        .then(Commands.literal("log").executes(ctx -> {
                            List<String> log = GateSavedData.get(ctx.getSource().getLevel()).log();
                            ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.gate_log_header", log.size()), false);
                            if (log.isEmpty()) {
                                ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.gate_log_empty"), false);
                                return 0;
                            }
                            for (int i = 0; i < Math.min(10, log.size()); i++) {
                                final String line = log.get(i);
                                ctx.getSource().sendSuccess(() -> Component.literal(line), false);
                            }
                            return 1;
                        })))
                // ---- Admin test helpers ----
                .then(Commands.literal("fe")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                    int count = fillNearbyFe(player.serverLevel(), player.blockPosition(), 8, amount);
                                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.admin_fe", count, amount), false);
                                    return count > 0 ? 1 : 0;
                                })))
                .then(Commands.literal("shield")
                        .then(Commands.literal("guest")
                                .then(Commands.literal("add")
                                        .then(Commands.argument("player", StringArgumentType.word()).executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            CityShieldBlockEntity shield = nearbyShield(player.serverLevel(), player.blockPosition());
                                            if (shield == null) {
                                                ctx.getSource().sendFailure(Component.translatable("message.chevron.shield_not_found"));
                                                return 0;
                                            }
                                            if (!shield.canControl(player)) {
                                                ctx.getSource().sendFailure(Component.translatable("message.chevron.shield_guest_denied"));
                                                return 0;
                                            }
                                            String name = StringArgumentType.getString(ctx, "player");
                                            shield.addGuest(name);
                                            ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.shield_guest_added", name), true);
                                            return 1;
                                        })))
                                .then(Commands.literal("remove")
                                        .then(Commands.argument("player", StringArgumentType.word()).executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            CityShieldBlockEntity shield = nearbyShield(player.serverLevel(), player.blockPosition());
                                            if (shield == null) {
                                                ctx.getSource().sendFailure(Component.translatable("message.chevron.shield_not_found"));
                                                return 0;
                                            }
                                            if (!shield.canControl(player)) {
                                                ctx.getSource().sendFailure(Component.translatable("message.chevron.shield_guest_denied"));
                                                return 0;
                                            }
                                            String name = StringArgumentType.getString(ctx, "player");
                                            boolean removed = shield.removeGuest(name);
                                            ctx.getSource().sendSuccess(() -> Component.translatable(removed
                                                    ? "message.chevron.shield_guest_removed" : "message.chevron.shield_guest_missing", name), true);
                                            return removed ? 1 : 0;
                                        })))
                                .then(Commands.literal("list").executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    CityShieldBlockEntity shield = nearbyShield(player.serverLevel(), player.blockPosition());
                                    if (shield == null) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.shield_not_found"));
                                        return 0;
                                    }
                                    String guests = String.join(", ", shield.getGuests());
                                    ctx.getSource().sendSuccess(() -> Component.literal("Shield owner=" + (shield.getOwnerName() == null ? "none" : shield.getOwnerName())
                                            + ", guests=" + (guests.isBlank() ? "none" : guests)
                                            + ", keepLoaded=" + shield.isKeepLoaded()), false);
                                    return 1;
                                })))
                        .then(Commands.literal("keep")
                                .then(Commands.argument("state", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    CityShieldBlockEntity shield = nearbyShield(player.serverLevel(), player.blockPosition());
                                    if (shield == null) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.shield_not_found"));
                                        return 0;
                                    }
                                    if (!shield.canControl(player)) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.shield_guest_denied"));
                                        return 0;
                                    }
                                    String state = StringArgumentType.getString(ctx, "state");
                                    boolean keep = state.equalsIgnoreCase("on") || state.equalsIgnoreCase("true");
                                    shield.setKeepLoaded(keep);
                                    ctx.getSource().sendSuccess(() -> Component.translatable(keep
                                            ? "message.chevron.shield_keep_on" : "message.chevron.shield_keep_off"), true);
                                    return 1;
                                }))))
                .then(Commands.literal("zpm").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ItemStack held = player.getMainHandItem();
                    if (!held.is(ModItems.ZPM.get())) {
                        ctx.getSource().sendFailure(Component.translatable("message.chevron.admin_no_zpm"));
                        return 0;
                    }
                    ZpmItem.addCharge(held, ZpmItem.MAX_CHARGE);
                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.admin_zpm"), false);
                    return 1;
                }))
                .then(Commands.literal("rig").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    buildRig(player.serverLevel(), player.blockPosition());
                    ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.admin_rig"), false);
                    return 1;
                }))
                .then(Commands.literal("rig_model").executes(ctx -> {
                    // Headless model test: place one landmark structure in the overworld for structure checks.
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    BlockPos pos = player.blockPosition().offset(24, 0, 24);
                    com.chevron.mod.gate.GateSites.ensure(player.serverLevel(), "abydos", pos, Direction.SOUTH);
                    ctx.getSource().sendSuccess(() -> Component.literal("Placed model landmark at " + pos.toShortString()), false);
                    return 1;
                }))
                // ---- v0.20.0 network, power audit and operator gate tools ----
                .then(Commands.literal("network")
                        .then(Commands.literal("query").executes(ctx -> {
                            ServerLevel level = ctx.getSource().getLevel();
                            ServerPlayer player = ctx.getSource().getPlayer();
                            String dim = level.dimension().location().toString();
                            String galaxy = com.chevron.mod.gate.GateNetwork.galaxyOf(level.dimension());
                            String region = com.chevron.mod.gate.GateNetwork.regionOf(level.dimension());
                            BlockPos around = player == null ? BlockPos.containing(ctx.getSource().getPosition()) : player.blockPosition();
                            BlockPos gatePos = DhdBlock.findGate(level, around, 16);
                            String gateInfo = gatePos == null ? "none" : gatePos.toShortString();
                            ctx.getSource().sendSuccess(() -> Component.literal("Network: "
                                    + com.chevron.mod.gate.GateNetwork.summary() + "; dimension=" + dim
                                    + ", galaxy=" + galaxy + " (" + com.chevron.mod.gate.GateNetwork.galaxyName(galaxy)
                                    + "), region=" + region + ", pointOfOrigin="
                                    + com.chevron.mod.gate.GateNetwork.pointOfOrigin(galaxy)
                                    + ", nearbyGate=" + gateInfo), false);
                            return 1;
                        }))
                        .then(Commands.literal("list").executes(ctx -> {
                            for (com.chevron.mod.gate.GateNetwork.Galaxy galaxy : com.chevron.mod.gate.GateNetwork.galaxies()) {
                                String line = "Galaxy " + galaxy.id() + " | " + galaxy.name() + " | symbols="
                                        + galaxy.symbolSet() + " | origin=" + galaxy.pointOfOrigin();
                                ctx.getSource().sendSuccess(() -> Component.literal(line), false);
                            }
                            for (com.chevron.mod.gate.GateNetwork.Region region : com.chevron.mod.gate.GateNetwork.regions()) {
                                String line = "Region " + region.id() + " | galaxy=" + region.galaxy()
                                        + " | dimensions=" + String.join(",", region.dimensions())
                                        + " | table=" + region.addressTable();
                                ctx.getSource().sendSuccess(() -> Component.literal(line), false);
                            }
                            return com.chevron.mod.gate.GateNetwork.galaxies().size()
                                    + com.chevron.mod.gate.GateNetwork.regions().size();
                        }))
                        .then(Commands.literal("rebuild").executes(ctx -> {
                            GateSavedData saved = GateSavedData.get(ctx.getSource().getLevel());
                            int gates = com.chevron.mod.gate.GateNetwork.rebuild(ctx.getSource().getServer(), saved);
                            ctx.getSource().sendSuccess(() -> Component.literal("Network rebuilt: " + gates + " gate(s), "
                                    + com.chevron.mod.gate.GateNetwork.summary()), true);
                            return Math.max(1, gates);
                        })))
                .then(Commands.literal("power")
                        .then(Commands.literal("audit").executes(ctx -> {
                            int[] counts = new int[5];
                            int total = 0;
                            int hubCharge = 0;
                            java.util.Set<BlockPos> seenHubs = new java.util.HashSet<>();
                            int zpmOnly = 0;
                            for (ServerLevel lvl : ctx.getSource().getServer().getAllLevels()) {
                                GateSavedData saved = GateSavedData.get(lvl);
                                zpmOnly += saved.countZpmOnly();
                                for (BlockPos pos : saved.positions(lvl)) {
                                    if (lvl.getBlockEntity(pos) instanceof StargateBlockEntity gate) {
                                        counts[0]++;
                                        total += gate.getGateEnergy();
                                        var hub = com.chevron.mod.block.entity.ZpmHubBlockEntity.nearest(lvl, pos,
                                                com.chevron.mod.ChevronConfig.GATE_ENERGY_HUB_RANGE.get());
                                        if (hub != null && seenHubs.add(hub.getBlockPos())) {
                                            counts[2]++;
                                            hubCharge += hub.totalCharge();
                                        }
                                    }
                                }
                                for (BlockPos pos : saved.positions(lvl)) {
                                    com.chevron.mod.block.entity.DhdBlockEntity dhd =
                                            com.chevron.mod.block.entity.DhdBlockEntity.findDhdForGate(lvl, pos);
                                    if (dhd != null) {
                                        counts[1]++;
                                        total += dhd.getDhdEnergy();
                                    }
                                }
                            }
                            final int gateCount = counts[0];
                            final int dhdCount = counts[1];
                            final int hubCount = counts[2];
                            final int stored = total;
                            final int hubTotalCharge = hubCharge;
                            final int zpmOnlyGates = zpmOnly;
                            String model = com.chevron.mod.gate.GateEnergy.modelSummary();
                            String line = "Power audit: gates=" + gateCount + ", gateBufferFE=" + stored
                                    + ", linkedDhd=" + dhdCount
                                    + ", gateDialCost=" + com.chevron.mod.ChevronConfig.GATE_DIAL_FE_COST.get()
                                    + ", dhdCapacity=" + com.chevron.mod.ChevronConfig.DHD_CAPACITY.get()
                                    + ", zpmHubs=" + hubCount + ", hubChargeUnits=" + hubTotalCharge
                                    + ", zpmOnlyGates=" + zpmOnlyGates + ", " + model;
                            ctx.getSource().sendSuccess(() -> Component.literal(line), false);
                            return 1;
                        })))
                .then(Commands.literal("gate")
                        .then(Commands.literal("scan")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> gateScan(ctx.getSource(), 64)))
                        .then(Commands.literal("nearest")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> {
                                    ServerLevel level = ctx.getSource().getLevel();
                                    BlockPos around = BlockPos.containing(ctx.getSource().getPosition());
                                    BlockPos best = null;
                                    double bestDist = Double.MAX_VALUE;
                                    for (BlockPos pos : GateSavedData.get(level).positions(level)) {
                                        double d = pos.distSqr(around);
                                        if (d < bestDist) {
                                            bestDist = d;
                                            best = pos;
                                        }
                                    }
                                    if (best == null) {
                                        ctx.getSource().sendFailure(Component.translatable("message.chevron.no_target_gate"));
                                        return 0;
                                    }
                                    final BlockPos found = best;
                                    final double dist = Math.sqrt(bestDist);
                                    ctx.getSource().sendSuccess(() -> Component.literal("Nearest gate: "
                                            + found.toShortString() + " in " + level.dimension().location()
                                            + ", distance=" + String.format("%.1f", dist)), false);
                                    return 1;
                                }))
                        .then(Commands.literal("teleport")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> gateTeleport(ctx.getSource(), ""))
                                .then(Commands.argument("world", StringArgumentType.word()).executes(ctx ->
                                        gateTeleport(ctx.getSource(), StringArgumentType.getString(ctx, "world"))))))
                .then(Commands.literal("debug")
                        .then(Commands.literal("givebook").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            player.getInventory().add(new ItemStack(ModItems.ADDRESS_BOOK.get()));
                            player.getInventory().add(new ItemStack(ModItems.PORTABLE_DIALER.get()));
                            player.getInventory().add(new ItemStack(ModItems.GATE_MANUAL.get()));
                            for (GateAddress address : GateAddresses.SHOW_WORLDS) {
                                ItemStack note = com.chevron.mod.item.AddressNoteItem.withAddress(address.symbols(),
                                        new java.util.Random(player.getRandom().nextLong()));
                                if (!player.getInventory().add(note)) {
                                    player.drop(note, false);
                                }
                            }
                            player.inventoryMenu.broadcastChanges();
                            ctx.getSource().sendSuccess(() -> Component.translatable("message.chevron.debug_givebook"), false);
                            return 1;
                        })))
                .then(Commands.literal("selftest").executes(ctx ->
                        com.chevron.mod.LiveSelfTest.run(ctx.getSource()))));
    }

    /**
     * Sets the FE buffers of Chevron machines in a cube around a point. Returns the number changed.
     */
    public static int fillNearbyFe(ServerLevel level, BlockPos centre, int radius, int amount) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius, -radius, -radius), centre.offset(radius, radius, radius))) {
            BlockEntity be = level.getBlockEntity(pos);
            ChevronEnergyStorage storage = null;
            if (be instanceof NaquadahGeneratorBlockEntity generator) {
                storage = generator.getEnergyStorage();
            } else if (be instanceof ReactorControllerBlockEntity reactor) {
                storage = reactor.getEnergyStorage();
            } else if (be instanceof TransportRingsBlockEntity rings) {
                storage = rings.getEnergyStorage();
            } else if (be instanceof IrisControlBlockEntity iris) {
                storage = iris.getEnergyStorage();
            } else if (be instanceof CityShieldBlockEntity shield) {
                storage = shield.getEnergyStorage();
            }
            if (storage != null) {
                storage.setEnergy(Math.min(amount, storage.getMaxEnergyStored()));
                be.setChanged();
                count++;
            }
        }
        return count;
    }

    /**
     * Builds a small FE and machine test rig on a stone floor at the given position.
     */
    public static void buildRig(ServerLevel level, BlockPos centre) {
        for (int dx = -4; dx <= 5; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos floor = centre.offset(dx, -1, dz);
                if (level.getBlockState(floor).isAir() || !level.getBlockState(floor).isSolidRender(level, floor)) {
                    level.setBlock(floor, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                }
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos clear = centre.offset(dx, dy, dz);
                    if (!level.getBlockState(clear).isAir()) {
                        level.setBlock(clear, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        BlockState base = ModBlocks.NAQUADAH_GENERATOR.get().defaultBlockState();
        level.setBlock(centre.offset(-3, 0, 0), base, 3);
        if (level.getBlockEntity(centre.offset(-3, 0, 0)) instanceof NaquadahGeneratorBlockEntity generator) {
            generator.addFuel(6000);
        }
        level.setBlock(centre.offset(-2, 0, 0), ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState(), 3);
        level.setBlock(centre.offset(0, 0, 0), ModBlocks.TRANSPORT_RINGS.get().defaultBlockState(), 3);
        level.setBlock(centre.offset(4, 0, 0), ModBlocks.TRANSPORT_RINGS.get().defaultBlockState(), 3);
        level.setBlock(centre.offset(-3, 0, 2), ModBlocks.IRIS_CONTROL.get().defaultBlockState(), 3);
        level.setBlock(centre.offset(-1, 0, 2), ModBlocks.CITY_SHIELD_CORE.get().defaultBlockState(), 3);
    }

    @Nullable
    private static CityShieldBlockEntity nearbyShield(ServerLevel level, BlockPos around) {
        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    if (level.getBlockEntity(around.offset(dx, dy, dz)) instanceof CityShieldBlockEntity shield) {
                        return shield;
                    }
                }
            }
        }
        return null;
    }

    private record GateAccessTarget(ServerLevel level, BlockPos pos) {
    }

    @Nullable
    private static GateAccessTarget gateForCommand(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        BlockPos around;
        try {
            around = source.getPlayerOrException().blockPosition();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException ex) {
            around = BlockPos.containing(source.getPosition());
        }
        BlockPos gatePos = DhdBlock.findGate(level, around, 16);
        return gatePos == null ? null : new GateAccessTarget(level, gatePos);
    }

    @Nullable
    private static int gateScan(CommandSourceStack source, int radius) {
        ServerLevel level = source.getLevel();
        BlockPos around = BlockPos.containing(source.getPosition());
        int count = 0;
        for (BlockPos pos : GateSavedData.get(level).positions(level)) {
            if (pos.distSqr(around) > (double) radius * radius) {
                continue;
            }
            if (!(level.getBlockEntity(pos) instanceof StargateBlockEntity gate)) {
                continue;
            }
            count++;
            final int index = count;
            String line = "Scan #" + index + " " + pos.toShortString() + " state=" + gate.getState()
                    + " fe=" + gate.getGateEnergy() + " galaxy="
                    + com.chevron.mod.gate.GateNetwork.galaxyOf(level.dimension());
            source.sendSuccess(() -> Component.literal(line), false);
        }
        final int total = count;
        if (total == 0) {
            source.sendFailure(Component.translatable("message.chevron.no_target_gate"));
        } else {
            source.sendSuccess(() -> Component.literal("Gate scan within " + radius + " blocks: " + total), false);
        }
        return total;
    }

    private static int gateTeleport(CommandSourceStack source, String world) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        MinecraftServer server = source.getServer();
        ServerLevel target = null;
        if (world == null || world.isBlank()) {
            target = player.serverLevel();
        } else {
            for (ServerLevel lvl : server.getAllLevels()) {
                if (lvl.dimension().location().getPath().equalsIgnoreCase(world)
                        || lvl.dimension().location().toString().equalsIgnoreCase(world)) {
                    target = lvl;
                    break;
                }
            }
        }
        if (target == null) {
            source.sendFailure(Component.translatable("message.chevron.unknown_address"));
            return 0;
        }
        BlockPos gatePos = null;
        double bestDist = Double.MAX_VALUE;
        BlockPos around = player.blockPosition();
        for (BlockPos pos : GateSavedData.get(target).positions(target)) {
            double d = pos.distSqr(around);
            if (d < bestDist) {
                bestDist = d;
                gatePos = pos;
            }
        }
        if (gatePos == null || target.getBlockState(gatePos).isAir()) {
            gatePos = DhdBlock.findGate(target, around, 16);
        }
        if (gatePos == null) {
            source.sendFailure(Component.translatable("message.chevron.no_target_gate"));
            return 0;
        }
        Direction facing = target.getBlockState(gatePos).getValue(StargateBlock.FACING);
        boolean moved = GateTravel.arriveAt(player, target, gatePos, facing);
        if (moved) {
            final String where = target.dimension().location().toString() + " " + gatePos.toShortString();
            source.sendSuccess(() -> Component.literal("Operator teleport to gate " + where), false);
            return 1;
        }
        return 0;
    }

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
