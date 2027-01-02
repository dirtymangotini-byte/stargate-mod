package com.chevron.mod.endgame;

import com.chevron.mod.api.ChevronApi;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Rare Ancient gene trait. Rolled once per player and stored on the player so it
 * survives respawn. A temporary therapy lets a non-carrier pass gene locks.
 */
public final class GeneTrait {
    public static final int THERAPY_TICKS = 2400; // 2 minutes
    public static final float CARRIER_CHANCE = 0.35F;
    private static final String TAG_ROLLED = "chevron_gene_rolled";
    private static final String TAG_CARRIER = "chevron_gene_carrier";
    private static final String TAG_THERAPY = "chevron_gene_therapy";

    private GeneTrait() {
    }

    public static void ensureRolled(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        if (tag.getBoolean(TAG_ROLLED)) {
            return;
        }
        tag.putBoolean(TAG_ROLLED, true);
        boolean carrier = player.getRandom().nextFloat() < CARRIER_CHANCE;
        tag.putBoolean(TAG_CARRIER, carrier);
        com.chevron.mod.api.ChevronApiHooks.geneRolled(player, carrier);
        EndgameSync.send(player);
    }

    public static boolean rolled(Player player) {
        return player.getPersistentData().getBoolean(TAG_ROLLED);
    }

    public static boolean isCarrier(Player player) {
        return player.getPersistentData().getBoolean(TAG_CARRIER);
    }

    public static int therapyTicks(Player player) {
        return Math.max(0, player.getPersistentData().getInt(TAG_THERAPY));
    }

    public static boolean canUseGeneLocked(Player player) {
        return isCarrier(player) || therapyTicks(player) > 0;
    }

    /** Applies the 2-minute gene therapy. Returns false when the player is already a carrier. */
    public static boolean applyTherapy(ServerPlayer player) {
        if (isCarrier(player)) {
            return false;
        }
        player.getPersistentData().putInt(TAG_THERAPY, THERAPY_TICKS);
        EndgameSync.send(player);
        return true;
    }

    public static void tickTherapy(ServerPlayer player) {
        int ticks = therapyTicks(player);
        if (ticks <= 0) {
            return;
        }
        ticks--;
        player.getPersistentData().putInt(TAG_THERAPY, ticks);
        if (ticks == 0) {
            player.displayClientMessage(Component.translatable("message.chevron.gene_therapy_over"), true);
            EndgameSync.send(player);
        }
    }

    /** Copies the gene data on respawn. */
    public static void copy(Player from, Player to) {
        CompoundTag old = from.getPersistentData();
        CompoundTag tag = to.getPersistentData();
        tag.putBoolean(TAG_ROLLED, old.getBoolean(TAG_ROLLED));
        tag.putBoolean(TAG_CARRIER, old.getBoolean(TAG_CARRIER));
        tag.putInt(TAG_THERAPY, old.getInt(TAG_THERAPY));
    }

    /** Test helper: sets the stored gene state without a random roll. */
    public static void setForTests(Player player, boolean rolled, boolean carrier) {
        player.getPersistentData().putBoolean(TAG_ROLLED, rolled);
        player.getPersistentData().putBoolean(TAG_CARRIER, carrier);
    }

    public static void setTherapyTicksForTests(Player player, int ticks) {
        player.getPersistentData().putInt(TAG_THERAPY, Math.max(0, ticks));
    }

    public static void resetForTests(Player player) {
        player.getPersistentData().remove(TAG_ROLLED);
        player.getPersistentData().remove(TAG_CARRIER);
        player.getPersistentData().remove(TAG_THERAPY);
    }

    public static String statusText(Player player) {
        if (isCarrier(player)) {
            return "Carrier";
        }
        int ticks = therapyTicks(player);
        if (ticks > 0) {
            return "Not a carrier (therapy " + seconds(ticks) + ")";
        }
        return "Not a carrier";
    }

    public static String seconds(int ticks) {
        int total = Math.max(0, (ticks + 19) / 20);
        return String.format("%d:%02d", total / 60, total % 60);
    }

    /** Reads a player with the gene scanner. */
    public static String scan(Player target) {
        return "Gene scan: " + target.getScoreboardName() + " - " + statusText(target);
    }
}
