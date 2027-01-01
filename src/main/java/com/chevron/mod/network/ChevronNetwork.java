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
        event.registrar("1").playToClient(GateHistoryPayload.TYPE, GateHistoryPayload.STREAM_CODEC, ChevronNetwork::handleHistory);
    }

    private static void handleHistory(GateHistoryPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                DhdScreen.setHistory(payload.data());
            }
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
                GateSavedData.get(level).addHistory(address);
                player.displayClientMessage(Component.translatable("message.chevron.dialling", address.displayName()), true);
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
    @SuppressWarnings("unchecked")
    public static GateAddress resolveAddress(int[] symbols) {
        if (symbols == null || !GateAddresses.validSymbols(symbols)) {
            return null;
        }
        GateAddress known = GateAddresses.bySymbols(symbols);
        if (known != null) {
            return known;
        }
        if (symbols.length != GateAddresses.ADDRESS_LENGTH) {
            return null;
        }
        try {
            java.lang.reflect.Method method = GateAddresses.class.getMethod("resolve", int[].class);
            Object result = method.invoke(null, (Object) symbols);
            if (result instanceof GateAddress address) {
                return address;
            }
        } catch (ReflectiveOperationException ignored) {
            // Fall through to the local hash mapping.
        }
        GateAddress[] worlds = {GateAddresses.ABYDOS, GateAddresses.CHULAK, GateAddresses.DAKARA,
                GateAddresses.CIMMERIA, GateAddresses.LANGARA, GateAddresses.LANTEA,
                GateAddresses.OTHALA, GateAddresses.CELESTIS, GateAddresses.DESTINY};
        int index = Math.floorMod(java.util.Arrays.hashCode(symbols), worlds.length);
        return new GateAddress("discovered", worlds[index].dimension(), symbols);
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
