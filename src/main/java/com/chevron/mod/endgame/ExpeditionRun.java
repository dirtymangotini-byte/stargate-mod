package com.chevron.mod.endgame;

import com.chevron.mod.registry.ModEntities;
import com.chevron.mod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Expedition site logic: three waves, a rest point between waves and a trap on the deepest loot. */
public final class ExpeditionRun {
    private static final String TAG_COMPLETED = "chevron_expedition_completed";
    private static final String TAG_ACTIVE = "chevron_expedition_active";
    private static final String TAG_CX = "chevron_expedition_cx";
    private static final String TAG_CY = "chevron_expedition_cy";
    private static final String TAG_CZ = "chevron_expedition_cz";
    public static final int WAVES = 3;
    public static final int ENEMIES_PER_WAVE = 3;

    private ExpeditionRun() {
    }

    public static int completed(ServerPlayer player) {
        return player.getPersistentData().getInt(TAG_COMPLETED);
    }

    public static boolean waveActive(ServerPlayer player) {
        return player.getPersistentData().getBoolean(TAG_ACTIVE);
    }

    /** Starts one wave at the beacon. Wave N needs waves 1..N-1 done first. */
    public static boolean startWave(ServerLevel level, ServerPlayer player, int wave, BlockPos beaconPos) {
        if (waveActive(player)) {
            return false;
        }
        if (wave < 1 || wave > WAVES || wave != completed(player) + 1) {
            return false;
        }
        for (int i = 0; i < ENEMIES_PER_WAVE; i++) {
            double angle = (Math.PI * 2.0 / ENEMIES_PER_WAVE) * i;
            Zombie enemy = EntityType.ZOMBIE.create(level);
            if (enemy != null) {
                enemy.setPos(beaconPos.getX() + 0.5 + Math.cos(angle) * 4.0, beaconPos.getY() + 1.0,
                        beaconPos.getZ() + 0.5 + Math.sin(angle) * 4.0);
                enemy.setPersistenceRequired();
                enemy.finalizeSpawn(level, level.getCurrentDifficultyAt(enemy.blockPosition()), MobSpawnType.EVENT, null);
                level.addFreshEntity(enemy);
            }
        }
        var tag = player.getPersistentData();
        tag.putBoolean(TAG_ACTIVE, true);
        tag.putInt(TAG_CX, beaconPos.getX());
        tag.putInt(TAG_CY, beaconPos.getY());
        tag.putInt(TAG_CZ, beaconPos.getZ());
        player.displayClientMessage(Component.translatable("message.chevron.expedition_wave_start", wave, WAVES), false);
        return true;
    }

    /** Called each tick: a wave ends when its enemies are gone. */
    public static void tick(ServerPlayer player) {
        if (!waveActive(player)) {
            return;
        }
        var tag = player.getPersistentData();
        BlockPos center = new BlockPos(tag.getInt(TAG_CX), tag.getInt(TAG_CY), tag.getInt(TAG_CZ));
        ServerLevel level = player.serverLevel();
        AABB box = new AABB(center).inflate(24.0, 12.0, 24.0);
        boolean enemiesLeft = !level.getEntitiesOfClass(Zombie.class, box, Zombie::isAlive).isEmpty();
        if (!enemiesLeft) {
            tag.putBoolean(TAG_ACTIVE, false);
            int done = Math.min(WAVES, completed(player) + 1);
            tag.putInt(TAG_COMPLETED, done);
            if (done >= WAVES) {
                player.displayClientMessage(Component.translatable("message.chevron.expedition_all_waves"), false);
            } else {
                player.displayClientMessage(Component.translatable("message.chevron.expedition_wave_done", done), false);
            }
        }
    }

    /** Rest point: only after a wave and before the final wave. */
    public static boolean rest(ServerPlayer player) {
        int done = completed(player);
        if (done < 1 || done >= WAVES) {
            return false;
        }
        player.setHealth(player.getMaxHealth());
        player.clearFire();
        player.getFoodData().setFoodLevel(20);
        return true;
    }

    /** Deepest room cache: gives the reward and starts the escape hazard. */
    public static void lootCache(ServerLevel level, ServerPlayer player, BlockPos pos) {
        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.NAQUADAH_INGOT.get(), 4));
        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.TRINIUM_INGOT.get(), 3));
        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.STAR_SHARD.get(), 1));
        player.displayClientMessage(Component.translatable("message.chevron.expedition_cache_loot"), false);
        ExpeditionHazard.start(player, pos);
    }

    public static void resetForTests(ServerPlayer player) {
        var tag = player.getPersistentData();
        tag.remove(TAG_COMPLETED);
        tag.remove(TAG_ACTIVE);
        tag.remove(TAG_CX);
        tag.remove(TAG_CY);
        tag.remove(TAG_CZ);
        ExpeditionHazard.clear(player);
    }
}
