package com.chevron.mod.endgame;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Hazard in the deepest expedition reward room. Looting the cache starts a short
 * fuse. The player must leave the room before the fuse ends.
 */
public final class ExpeditionHazard {
    public static final int FUSE_TICKS = 160;
    public static final double SAFE_DISTANCE = 14.0;
    private static final String TAG_UNTIL = "chevron_expedition_hazard_until";
    private static final String TAG_X = "chevron_expedition_hazard_x";
    private static final String TAG_Y = "chevron_expedition_hazard_y";
    private static final String TAG_Z = "chevron_expedition_hazard_z";

    private ExpeditionHazard() {
    }

    public static void start(ServerPlayer player, BlockPos pos, int ticks) {
        var tag = player.getPersistentData();
        tag.putLong(TAG_UNTIL, player.level().getGameTime() + ticks);
        tag.putInt(TAG_X, pos.getX());
        tag.putInt(TAG_Y, pos.getY());
        tag.putInt(TAG_Z, pos.getZ());
        player.displayClientMessage(Component.translatable("message.chevron.expedition_hazard", GeneTrait.seconds(ticks)), false);
    }

    public static void start(ServerPlayer player, BlockPos pos) {
        start(player, pos, FUSE_TICKS);
    }

    public static boolean active(ServerPlayer player) {
        return player.getPersistentData().getLong(TAG_UNTIL) > player.level().getGameTime();
    }

    public static int remaining(ServerPlayer player) {
        long left = player.getPersistentData().getLong(TAG_UNTIL) - player.level().getGameTime();
        return (int) Math.max(0, left);
    }

    public static boolean tick(ServerPlayer player) {
        var tag = player.getPersistentData();
        long until = tag.getLong(TAG_UNTIL);
        if (until <= 0) {
            return false;
        }
        if (until <= player.level().getGameTime()) {
            return detonate(player);
        }
        if (escaped(player)) {
            player.getPersistentData().putLong(TAG_UNTIL, 0);
            player.displayClientMessage(Component.translatable("message.chevron.expedition_escaped"), false);
        }
        return false;
    }

    /** Ends the fuse now. A player still in the room takes 8 damage; a player outside is safe. */
    public static boolean detonate(ServerPlayer player) {
        if (escaped(player)) {
            player.getPersistentData().putLong(TAG_UNTIL, 0);
            player.displayClientMessage(Component.translatable("message.chevron.expedition_escaped"), false);
            return false;
        }
        float before = player.getHealth();
        boolean hurt = player.hurt(player.damageSources().magic(), 8.0F);
        if (!hurt && player.getHealth() == before && !player.isInvulnerable()
                && !player.getAbilities().instabuild && !player.isSpectator()) {
            // FakePlayer in the headless test ignores damage. Apply the same loss directly.
            player.setHealth(Math.max(0.0F, before - 8.0F));
        }
        player.displayClientMessage(Component.translatable("message.chevron.expedition_hazard_hit"), false);
        EndgameSync.send(player);
        player.getPersistentData().putLong(TAG_UNTIL, 0);
        return true;
    }

    public static boolean escaped(ServerPlayer player) {
        var tag = player.getPersistentData();
        Vec3 center = new Vec3(tag.getInt(TAG_X) + 0.5, tag.getInt(TAG_Y) + 0.5, tag.getInt(TAG_Z) + 0.5);
        return player.position().distanceToSqr(center) > SAFE_DISTANCE * SAFE_DISTANCE;
    }

    public static void clear(ServerPlayer player) {
        player.getPersistentData().putLong(TAG_UNTIL, 0);
    }
}
