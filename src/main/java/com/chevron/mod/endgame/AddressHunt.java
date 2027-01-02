package com.chevron.mod.endgame;

import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Three-piece address hunt. Fragments come from Abydos (landmark), Lantea (landmark)
 * and Chulak (arena boss drop). All three combine into the hidden expedition address.
 */
public final class AddressHunt {
    public static final int FRAGMENTS = 3;
    private static final String TAG_MASK = "chevron_hunt_fragments";
    private static final String TAG_HIDDEN = "chevron_hunt_hidden";

    private AddressHunt() {
    }

    public static int fragments(ServerPlayer player) {
        return player.getPersistentData().getInt(TAG_MASK) & 0b111;
    }

    public static boolean hasFragment(ServerPlayer player, int index) {
        return (fragments(player) & (1 << index)) != 0;
    }

    public static boolean addFragment(ServerPlayer player, int index) {
        int mask = fragments(player);
        int next = mask | (1 << index);
        if (next == mask) {
            return false;
        }
        player.getPersistentData().putInt(TAG_MASK, next);
        int count = Integer.bitCount(next);
        player.displayClientMessage(Component.translatable("message.chevron.hunt_fragment", count, FRAGMENTS), false);
        EndgameSync.send(player);
        return true;
    }

    public static boolean hasHidden(ServerPlayer player) {
        return player.getPersistentData().getBoolean(TAG_HIDDEN);
    }

    /** Combines all three fragments and learns the hidden expedition address. */
    public static boolean combine(ServerPlayer player) {
        if (fragments(player) != 0b111) {
            player.displayClientMessage(Component.translatable("message.chevron.hunt_need_more"), true);
            return false;
        }
        if (hasHidden(player)) {
            return true;
        }
        player.getPersistentData().putBoolean(TAG_HIDDEN, true);
        GateSavedData.get(player.serverLevel()).discover(GateAddresses.EXPEDITION.id());
        player.displayClientMessage(Component.translatable("message.chevron.hunt_learned",
                GateAddresses.formatSymbols(GateAddresses.EXPEDITION.symbols())), false);
        EndgameSync.send(player);
        return true;
    }

    /** Copies hunt data on respawn. */
    public static void copy(net.minecraft.world.entity.player.Player from, net.minecraft.world.entity.player.Player to) {
        var old = from.getPersistentData();
        var tag = to.getPersistentData();
        tag.putInt(TAG_MASK, old.getInt(TAG_MASK));
        tag.putBoolean(TAG_HIDDEN, old.getBoolean(TAG_HIDDEN));
    }

    public static void resetForTests(ServerPlayer player) {
        player.getPersistentData().remove(TAG_MASK);
        player.getPersistentData().remove(TAG_HIDDEN);
    }
}
