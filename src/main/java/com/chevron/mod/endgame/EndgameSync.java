package com.chevron.mod.endgame;

import com.chevron.mod.network.EndgameStatePayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Sends gene, therapy and address-hunt state to the client Field Manual. */
public final class EndgameSync {
    private EndgameSync() {
    }

    public static void send(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new EndgameStatePayload(
                GeneTrait.rolled(player), GeneTrait.isCarrier(player), GeneTrait.therapyTicks(player),
                AddressHunt.fragments(player), AddressHunt.hasHidden(player)));
    }
}
