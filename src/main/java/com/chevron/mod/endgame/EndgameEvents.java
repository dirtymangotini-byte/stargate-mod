package com.chevron.mod.endgame;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Rolls the gene on first join and ticks therapy and the expedition hazard. */
public final class EndgameEvents {
    private EndgameEvents() {
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            GeneTrait.ensureRolled(player);
            EndgameSync.send(player);
        }
    }

    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            EndgameSync.send(player);
        }
    }

    public static void onClone(PlayerEvent.Clone event) {
        GeneTrait.copy(event.getOriginal(), event.getEntity());
        AddressHunt.copy(event.getOriginal(), event.getEntity());
        if (event.getEntity() instanceof ServerPlayer player) {
            EndgameSync.send(player);
        }
    }

    public static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide) {
            GeneTrait.tickTherapy(player);
            ExpeditionRun.tick(player);
            ExpeditionHazard.tick(player);
            boolean changed = false;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                var stack = player.getInventory().getItem(i);
                if (stack.getItem() instanceof com.chevron.mod.item.AddressFragmentItem fragment) {
                    changed |= AddressHunt.addFragment(player, fragment.index());
                }
            }
            if (changed) {
                EndgameSync.send(player);
            }
        }
    }
}
