package com.chevron.mod.network;

import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.entity.DialingComputerBlockEntity;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.client.DhdScreen;
import com.chevron.mod.gate.DialFeedback;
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
        event.registrar("1").playToClient(DialFeedbackPayload.TYPE, DialFeedbackPayload.STREAM_CODEC, ChevronNetwork::handleFeedback);
        event.registrar("1").playToServer(GateSettingsPayload.TYPE, GateSettingsPayload.STREAM_CODEC, ChevronNetwork::handleGateSettings);
        event.registrar("1").playToClient(GateSettingsStatePayload.TYPE, GateSettingsStatePayload.STREAM_CODEC, ChevronNetwork::handleSettingsState);
        event.registrar("1").playToServer(PortableSavePayload.TYPE, PortableSavePayload.STREAM_CODEC, ChevronNetwork::handlePortableSave);
        event.registrar("1").playToClient(PortableStatePayload.TYPE, PortableStatePayload.STREAM_CODEC, ChevronNetwork::handlePortableState);
        event.registrar("1").playToClient(RingStatePayload.TYPE, RingStatePayload.STREAM_CODEC, ChevronNetwork::handleRingState);
        event.registrar("1").playToServer(RingActionPayload.TYPE, RingActionPayload.STREAM_CODEC, ChevronNetwork::handleRingAction);
        event.registrar("1").playToClient(GalaxyStatePayload.TYPE, GalaxyStatePayload.STREAM_CODEC, ChevronNetwork::handleGalaxyState);
        event.registrar("1").playToClient(EndgameStatePayload.TYPE, EndgameStatePayload.STREAM_CODEC, ChevronNetwork::handleEndgameState);
        event.registrar("1").playToClient(DungeonRunPayload.TYPE, DungeonRunPayload.STREAM_CODEC, ChevronNetwork::handleDungeonRun);
    }

    private static void handleEndgameState(EndgameStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                com.chevron.mod.client.EndgameClient.apply(payload.rolled(), payload.carrier(),
                        payload.therapyTicks(), payload.fragments(), payload.hiddenKnown());
            }
        });
    }

    private static void handleDungeonRun(DungeonRunPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                com.chevron.mod.client.DungeonRunScreen.open(payload.text(), payload.title());
            }
        });
    }


    private static void handleGalaxyState(GalaxyStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                com.chevron.mod.client.GalaxyRecordScreen.open(payload.data());
            }
        });
    }

    private static void handleRingState(RingStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                com.chevron.mod.client.RingPairScreen.setState(payload.data(), payload.anchor());
            }
        });
    }

    private static void handleRingAction(RingActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            if (player.distanceToSqr(payload.anchor().getCenter()) > 400.0) {
                return;
            }
            if (level.getBlockEntity(payload.anchor()) instanceof com.chevron.mod.block.entity.TransportRingsBlockEntity rings) {
                if (rings.applyAction(player, payload.action(), payload.value())) {
                    com.chevron.mod.menu.RingMenu.sendState(player, payload.anchor());
                }
            }
        });
    }

    private static void handleFeedback(DialFeedbackPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                DhdScreen.setFeedback(payload.code(), payload.message());
            }
        });
    }

    private static void handleSettingsState(GateSettingsStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                DhdScreen.setSettings(payload.oneWay(), payload.addressFilter(), payload.autoClose(),
                        payload.linkRange(), payload.extended(), payload.efficiency(), payload.rangeCrystal(),
                        payload.zpmOnly(), payload.audit());
            }
        });
    }

    private static void handlePortableState(PortableStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                DhdScreen.setPortable(payload.data());
            }
        });
    }

    private static void fail(ServerPlayer player, DialFeedback feedback, Object... args) {
        failMessage(player, feedback, feedback.message(args));
    }

    private static void failMessage(ServerPlayer player, DialFeedback feedback, Component message) {
        player.displayClientMessage(message, true);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new DialFeedbackPayload(feedback.id(), message.getString()));
    }

    private static void handleGateSettings(GateSettingsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            BlockPos gatePos = com.chevron.mod.menu.DhdMenu.gateForMenu(level, payload.anchor(), payload.book(), player);
            if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity)) {
                fail(player, DialFeedback.NO_GATE_NEARBY);
                return;
            }
            GateSavedData saved = GateSavedData.get(level);
            if (!saved.isOwnerOrOp(level, gatePos, player)) {
                fail(player, DialFeedback.GATE_LOCKED);
                return;
            }
            if (payload.action() == 0) {
                boolean next = !saved.isOneWay(level, gatePos);
                saved.setOneWay(level, gatePos, next);
                player.displayClientMessage(Component.translatable(next
                        ? "message.chevron.one_way_on" : "message.chevron.one_way_off"), true);
            } else {
                boolean next = !saved.isAddressFilter(level, gatePos);
                saved.setAddressFilter(level, gatePos, next);
                player.displayClientMessage(Component.translatable(next
                        ? "message.chevron.address_filter_on" : "message.chevron.address_filter_off"), true);
            }
            com.chevron.mod.menu.DhdMenu.sendSettingsState(player, level, gatePos);
        });
    }

    private static void handlePortableSave(PortableSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            net.minecraft.world.item.ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof com.chevron.mod.item.PortableDialerItem)) {
                stack = player.getOffhandItem();
            }
            if (!(stack.getItem() instanceof com.chevron.mod.item.PortableDialerItem)) {
                fail(player, DialFeedback.INVALID_ADDRESS);
                return;
            }
            boolean ok = com.chevron.mod.item.PortableDialerItem.save(stack, payload.name(), payload.csv());
            player.displayClientMessage(Component.translatable(ok
                    ? "message.chevron.portable_saved" : "message.chevron.portable_full"), true);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new PortableStatePayload(
                    com.chevron.mod.item.PortableDialerItem.encode(
                            com.chevron.mod.item.PortableDialerItem.entries(stack))));
        });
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
                gatePos = com.chevron.mod.menu.DhdMenu.gateForMenu(level, payload.anchor(), false, player);
            } else {
                gatePos = null;
            }
            if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
                fail(player, DialFeedback.NO_GATE_NEARBY);
                return;
            }
            GateSavedData saved = GateSavedData.get(level);
            if (!saved.isOwnerOrOp(level, gatePos, player)) {
                fail(player, DialFeedback.GATE_LOCKED);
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
                    gatePos = com.chevron.mod.menu.DhdMenu.gateForMenu(level, payload.anchor(), false, player);
                } else {
                    fail(player, DialFeedback.NO_GATE_NEARBY);
                    return;
                }
            }
            if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
                fail(player, DialFeedback.NO_GATE_NEARBY);
                return;
            }
            int[] symbols = GateAddresses.parse(payload.symbolsCsv());
            if (!GateAddresses.validSymbols(symbols)) {
                fail(player, DialFeedback.UNKNOWN_SYMBOL);
                return;
            }
            GateAddress address = resolveAddress(symbols);
            if (address == null) {
                fail(player, symbols.length == 9 ? DialFeedback.INVALID_NINE_CHEVRON : DialFeedback.UNKNOWN_ADDRESS);
                return;
            }
            if (computer != null) {
                int cost = com.chevron.mod.ChevronConfig.COMPUTER_DIAL_COST.get();
                if (computer.getEnergyStorage().getEnergyStored() < cost) {
                    failMessage(player, DialFeedback.NOT_ENOUGH_POWER,
                            Component.translatable("message.chevron.computer_no_fe", cost));
                    return;
                }
            }
            net.minecraft.world.item.ItemStack zpm = null;
            boolean extendedCrystal = com.chevron.mod.block.entity.DhdBlockEntity.hasExtendedCrystalNear(level, gatePos);
            if (address.requiresZpm() && !extendedCrystal) {
                zpm = GatePower.findChargedZpm(player);
                if (zpm == null) {
                    fail(player, DialFeedback.NEEDS_ZPM);
                    return;
                }
            }
            String failure = gate.startDial(address, symbols, player);
            if (failure != null) {
                fail(player, DialFeedback.fromLegacyKey(failure));
            } else {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                        new DialFeedbackPayload(DialFeedback.OK.id(), Component.translatable("message.chevron.dialling",
                                Component.literal(GateSavedData.get(level).displayName(address.id()))).getString()));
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
                gatePos = com.chevron.mod.menu.DhdMenu.gateForMenu(level, payload.anchor(), false, player);
            } else {
                gatePos = null;
            }
            if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
                fail(player, DialFeedback.NO_GATE_NEARBY);
                return;
            }
            if (gate.getState() == GateState.IDLE) {
                fail(player, DialFeedback.GATE_NOT_OPEN);
                return;
            }
            if (!GateSavedData.get(level).canUse(level, gatePos, player)) {
                fail(player, DialFeedback.GATE_LOCKED);
                return;
            }
            gate.close(true, true);
            player.displayClientMessage(Component.translatable("message.chevron.gate_closed"), true);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                    new DialFeedbackPayload("closed", Component.translatable("message.chevron.gate_closed").getString()));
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
