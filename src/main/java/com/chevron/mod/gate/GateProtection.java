package com.chevron.mod.gate;

import com.chevron.mod.Chevron;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Protects the 8-block room around a locked gate from block breaking by players who may not use it. */
@EventBusSubscriber(modid = Chevron.MOD_ID)
public final class GateProtection {
    private static final int RADIUS = 8;

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        if (GateSavedData.get(level).isProtectedFrom(level, event.getPos(), player, RADIUS)) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("message.chevron.gate_room_protected"), true);
        }
    }

    private GateProtection() {
    }
}
