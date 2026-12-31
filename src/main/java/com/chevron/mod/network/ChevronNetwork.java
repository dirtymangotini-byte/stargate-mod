package com.chevron.mod.network;

import com.chevron.mod.block.DhdBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GatePower;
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
        event.registrar("1").playToServer(ReloadGunPayload.TYPE, ReloadGunPayload.STREAM_CODEC, ChevronNetwork::handleReload);
        event.registrar("1").playToServer(ShipFirePayload.TYPE, ShipFirePayload.STREAM_CODEC, ChevronNetwork::handleShipFire);
    }

    private static void handleDial(DialGatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            BlockPos gatePos;
            if (payload.book()) {
                gatePos = DhdBlock.findGate(level, player.blockPosition(), 8);
            } else {
                if (!level.getBlockState(payload.anchor()).is(ModBlocks.DHD.get())) {
                    player.displayClientMessage(Component.translatable("message.chevron.no_gate_nearby"), true);
                    return;
                }
                gatePos = DhdBlock.findGate(level, payload.anchor(), 6);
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
            GateAddress address = GateAddresses.bySymbols(symbols);
            if (address == null) {
                player.displayClientMessage(Component.translatable(symbols.length == 9
                        ? "message.chevron.invalid_nine_chevron" : "message.chevron.no_gate_answers"), true);
                return;
            }
            net.minecraft.world.item.ItemStack zpm = null;
            if (address.requiresZpm()) {
                zpm = GatePower.findChargedZpm(player);
                if (zpm == null) {
                    player.displayClientMessage(Component.translatable("message.chevron.needs_zpm"), true);
                    return;
                }
            }
            String failure = gate.startDial(address, symbols);
            if (failure != null) {
                player.displayClientMessage(Component.translatable(failure), true);
            } else {
                if (zpm != null) {
                    GatePower.drainZpm(zpm);
                }
                player.displayClientMessage(Component.translatable("message.chevron.dialling", address.displayName()), true);
            }
        });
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
