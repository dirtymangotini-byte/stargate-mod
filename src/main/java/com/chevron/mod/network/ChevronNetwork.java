package com.chevron.mod.network;

import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.entity.DialingComputerBlockEntity;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.client.DhdScreen;
import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GatePower;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ChevronNetwork {
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(DialGatePayload.TYPE, DialGatePayload.STREAM_CODEC, ChevronNetwork::handleDial);
        event.registrar("1").playToServer(CloseGatePayload.TYPE, CloseGatePayload.STREAM_CODEC, ChevronNetwork::handleClose);
        event.registrar("1").playToServer(ReloadGunPayload.TYPE, ReloadGunPayload.STREAM_CODEC, ChevronNetwork::handleReload);
        event.registrar("1").playToServer(ShipFirePayload.TYPE, ShipFirePayload.STREAM_CODEC, ChevronNetwork::handleShipFire);
        event.registrar("1").playToServer(MalpCommandPayload.TYPE, MalpCommandPayload.STREAM_CODEC, ChevronNetwork::handleMalpCommand);
        event.registrar("1").playToServer(GateAccessPayload.TYPE, GateAccessPayload.STREAM_CODEC, ChevronNetwork::handleGateAccess);
        event.registrar("1").playToClient(GateHistoryPayload.TYPE, GateHistoryPayload.STREAM_CODEC, ChevronNetwork::handleHistory);
        event.registrar("1").playToClient(GateAccessStatePayload.TYPE, GateAccessStatePayload.STREAM_CODEC, ChevronNetwork::handleAccessState);
        event.registrar("1").playToClient(DiscoveryPayload.TYPE, DiscoveryPayload.STREAM_CODEC, ChevronNetwork::handleDiscovery);
        event.registrar("1").playToServer(RenameWorldPayload.TYPE, RenameWorldPayload.STREAM_CODEC, ChevronNetwork::handleRenameWorld);
    }

    private static void handleDiscovery(DiscoveryPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                DhdScreen.setDiscovery(payload.entries(), payload.currentId());
            }
        });
    }

    private static void handleRenameWorld(RenameWorldPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            GateSavedData saved = GateSavedData.get(level);
            String id = payload.worldId() == null ? "" : payload.worldId();
            if (!saved.isDiscovered(id)) {
                player.displayClientMessage(Component.translatable("message.chevron.world_not_discovered"), true);
                return;
            }
            String name = payload.name() == null ? "" : payload.name().trim();
            if (name.isEmpty() || name.length() > 24) {
                player.displayClientMessage(Component.translatable("message.chevron.world_name_invalid"), true);
                return;
            }
            saved.setWorldName(id, name);
            saved.setLastWorldId(id);
            player.displayClientMessage(Component.translatable("message.chevron.world_named", name), true);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                    new DiscoveryPayload(saved.discoveryCsv(), id));
        });
    }

    private static void handleHistory(GateHistoryPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                DhdScreen.setHistory(payload.data());
            }
        });
    }

    private static void handleAccessState(GateAccessStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                DhdScreen.setAccess(payload.owner(), payload.locked(), payload.allowed());
            }
        });
    }

    private static void handleMalpCommand(MalpCommandPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            com.chevron.mod.entity.MalpEntity malp =
                    com.chevron.mod.item.MalpRemoteItem.findInHand(level, player);
            if (malp == null) {
                player.displayClientMessage(Component.translatable("message.chevron.malp_missing"), true);
                return;
            }
            if (malp.distanceToSqr(player) > 256.0 * 256.0) {
                player.displayClientMessage(Component.translatable("message.chevron.malp_out_of_range"), true);
                return;
            }
            if (payload.action() == 5) {
                com.chevron.mod.item.MalpRemoteItem.scan(level, player, malp);
                return;
            }
            malp.applyRemote(payload.action());
            if (payload.action() == 0) {
                player.displayClientMessage(Component.translatable("message.chevron.malp_stopped"), true);
            }
        });
    }

    private static void handleGateAccess(GateAccessPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            BlockPos gatePos;
            if (payload.book()) {
                gatePos = DhdBlock.findGate(level, player.blockPosition(), 8);
            } else if (level.getBlockState(payload.anchor()).is(ModBlocks.DHD.get())
                    || level.getBlockState(payload.anchor()).is(ModBlocks.DIALING_COMPUTER.get())) {
                gatePos = DhdBlock.findGate(level, payload.anchor(), 6);
            } else {
                gatePos = null;
            }
            if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
                player.displayClientMessage(Component.translatable("message.chevron.no_gate_nearby"), true);
                return;
            }
            GateSavedData saved = GateSavedData.get(level);
            if (!saved.isOwnerOrOp(level, gatePos, player)) {
                player.displayClientMessage(Component.translatable("message.chevron.gate_not_owner"), true);
                return;
            }
            String actionName = payload.playerName() == null ? "" : payload.playerName().trim();
            switch (payload.action()) {
                case 0 -> {
                    if (actionName.isBlank() || actionName.length() > 16) {
                        player.displayClientMessage(Component.translatable("message.chevron.gate_name_invalid"), true);
                        return;
                    }
                    saved.allow(level, gatePos, actionName);
                    player.displayClientMessage(Component.translatable("message.chevron.gate_allowed", actionName), true);
                }
                case 1 -> {
                    if (actionName.isBlank()) {
                        player.displayClientMessage(Component.translatable("message.chevron.gate_name_invalid"), true);
                        return;
                    }
                    boolean removed = saved.removeAllowed(level, gatePos, actionName);
                    player.displayClientMessage(Component.translatable(removed
                            ? "message.chevron.gate_removed" : "message.chevron.gate_not_allowed", actionName), true);
                }
                case 2 -> {
                    boolean lock = !saved.isLocked(level, gatePos);
                    saved.setLocked(level, gatePos, lock);
                    player.displayClientMessage(Component.translatable(lock
                            ? "message.chevron.gate_lockdown_on" : "message.chevron.gate_lockdown_off"), true);
                }
                default -> {
                }
            }
            String owner = saved.getOwnerName(level, gatePos);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new GateAccessStatePayload(
                    owner == null ? "" : owner, saved.isLocked(level, gatePos),
                    String.join(", ", saved.getAllowed(level, gatePos))));
        });
    }

    private static void handleDial(DialGatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            BlockPos gatePos;
            DialingComputerBlockEntity computer = null;
            if (payload.book()) {
                gatePos = DhdBlock.findGate(level, player.blockPosition(), 8);
            } else {
                if (level.getBlockState(payload.anchor()).is(ModBlocks.DIALING_COMPUTER.get())) {
                    gatePos = DhdBlock.findGate(level, payload.anchor(), 6);
                    if (level.getBlockEntity(payload.anchor()) instanceof DialingComputerBlockEntity be) {
                        computer = be;
                    }
                } else if (level.getBlockState(payload.anchor()).is(ModBlocks.DHD.get())) {
                    gatePos = DhdBlock.findGate(level, payload.anchor(), 6);
                } else {
                    player.displayClientMessage(Component.translatable("message.chevron.no_gate_nearby"), true);
                    return;
                }
            }
            if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
                player.displayClientMessage(Component.translatable("message.chevron.no_gate_nearby"), true);
                return;
            }
            int[] symbols = GateAddresses.parse(payload.symbolsCsv());
            if (!GateAddresses.validSymbols(symbols)) {
                player.displayClientMessage(Component.translatable("message.chevron.invalid_address"), true);
                return;
            }
            GateAddress address = resolveAddress(symbols);
            if (address == null) {
                player.displayClientMessage(Component.translatable(symbols.length == 9
                        ? "message.chevron.invalid_nine_chevron" : "message.chevron.no_gate_answers"), true);
                return;
            }
            if (computer != null) {
                int cost = com.chevron.mod.ChevronConfig.COMPUTER_DIAL_COST.get();
                if (computer.getEnergyStorage().getEnergyStored() < cost) {
                    player.displayClientMessage(Component.translatable("message.chevron.computer_no_fe", cost), true);
                    return;
                }
            }
            net.minecraft.world.item.ItemStack zpm = null;
            if (address.requiresZpm()) {
                zpm = GatePower.findChargedZpm(player);
                if (zpm == null) {
                    player.displayClientMessage(Component.translatable("message.chevron.needs_zpm"), true);
                    return;
                }
            }
            String failure = gate.startDial(address, symbols, player);
            if (failure != null) {
                player.displayClientMessage(Component.translatable(failure), true);
            } else {
                if (zpm != null) {
                    GatePower.drainZpm(zpm);
                }
                if (computer != null) {
                    computer.getEnergyStorage().useEnergy(com.chevron.mod.ChevronConfig.COMPUTER_DIAL_COST.get());
                    computer.setStoredAddress(address);
                    computer.setChanged();
                }
                GateSavedData saved = GateSavedData.get(level);
                saved.addHistory(address);
                if (GateAddresses.isShowWorld(address.id())) {
                    saved.discover(address.id());
                    saved.setLastWorldId(address.id());
                } else {
                    com.chevron.mod.gate.GeneratedWorlds.Planet planet =
                            com.chevron.mod.gate.GeneratedWorlds.fromSymbols(symbols);
                    saved.storeGenerated(planet);
                    saved.discover(planet.key());
                    saved.setLastWorldId(planet.key());
                    BlockPos dest = gate.getLinkPos();
                    net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> destDim = gate.getLinkDim();
                    ServerLevel targetLevel = destDim == null ? null : level.getServer().getLevel(destDim);
                    if (targetLevel != null && dest != null
                            && targetLevel.getBlockEntity(dest) instanceof StargateBlockEntity destGate) {
                        com.chevron.mod.gate.PlanetVillage.ensure(targetLevel, dest,
                                destGate.getBlockState().getValue(com.chevron.mod.block.StargateBlock.FACING), planet);
                    }
                    player.displayClientMessage(planet.describe(), false);
                }
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                        new DiscoveryPayload(saved.discoveryCsv(), saved.lastWorldId()));
                player.displayClientMessage(Component.translatable("message.chevron.dialling",
                        Component.literal(saved.displayName(address.id()))), true);
            }
        });
    }

    private static void handleClose(CloseGatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            BlockPos gatePos;
            if (payload.book()) {
                gatePos = DhdBlock.findGate(level, player.blockPosition(), 8);
            } else if (level.getBlockState(payload.anchor()).is(ModBlocks.DHD.get())
                    || level.getBlockState(payload.anchor()).is(ModBlocks.DIALING_COMPUTER.get())) {
                gatePos = DhdBlock.findGate(level, payload.anchor(), 6);
            } else {
                gatePos = null;
            }
            if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
                player.displayClientMessage(Component.translatable("message.chevron.no_gate_nearby"), true);
                return;
            }
            if (gate.getState() == GateState.IDLE) {
                player.displayClientMessage(Component.translatable("message.chevron.gate_not_open"), true);
                return;
            }
            if (!GateSavedData.get(level).canUse(level, gatePos, player)) {
                player.displayClientMessage(Component.translatable("message.chevron.gate_locked"), true);
                return;
            }
            gate.close(true, true);
            player.displayClientMessage(Component.translatable("message.chevron.gate_closed"), true);
        });
    }

    /**
     * Resolves known and hash-mapped addresses. Falls back to the known list if the
     * random-address helper is not present.
     */
    /**
     * Resolves a show address or a generated world address from the symbol list.
     */
    public static GateAddress resolveAddress(int[] symbols) {
        return GateAddresses.resolve(symbols);
    }

    private static void handleReload(ReloadGunPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.chevron.mod.item.GunItem.reload(player);
            }
        });
    }

    private static void handleShipFire(ShipFirePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.getVehicle() instanceof com.chevron.mod.entity.ShipEntity ship) {
                ship.fireWeapon(player);
            }
        });
    }

    private ChevronNetwork() {
    }
}
