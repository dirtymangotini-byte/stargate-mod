package com.chevron.mod.world;

import com.chevron.mod.entity.JaffaEntity;
import com.chevron.mod.entity.SystemLordEntity;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Rule worlds and galaxy record events:
 * - Ignis: taking the forge treasure makes the world hostile and sends a raid.
 * - Tempest: one clear hazard, lightning on players under open sky.
 * - System Lords and treasures: anger the record and drive occasional raids.
 */
public final class WorldRules {
    public static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        for (ServerLevel level : server.getAllLevels()) {
            long time = level.getGameTime();
            if (level.dimension().equals(Tempest.DIMENSION)) {
                if (time % 60L == 0L) {
                    for (ServerPlayer player : level.players()) {
                        if (!player.isSpectator() && level.canSeeSky(player.blockPosition())) {
                            strikeHazard(level, player);
                        }
                    }
                }
            }
            if (level.dimension().equals(Ignis.DIMENSION)) {
                GalaxyRecordData data = GalaxyRecordData.get(level);
                if (data.isIgnisHostile() && time % 120L == 0L) {
                    for (ServerPlayer player : level.players()) {
                        if (!player.isSpectator() && player.getRandom().nextInt(3) == 0) {
                            spawnPatrol(level, player);
                        }
                    }
                }
            }
            if (time % 600L == 0L) {
                GalaxyRecordData data = GalaxyRecordData.get(level);
                for (ServerPlayer player : level.players()) {
                    if (data.maybeRaid(level, player)) {
                        player.displayClientMessage(Component.translatable("message.chevron.raid_incoming"), false);
                    }
                }
            }
        }
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof SystemLordEntity lord)) {
            return;
        }
        if (!(lord.level() instanceof ServerLevel level)) {
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            angerLord(level, player, "system_lord");
        }
    }

    /** Records one angry System Lord and sends a raid when the anger reaches two. */
    public static boolean angerLord(ServerLevel level, Player player, String name) {
        GalaxyRecordData data = GalaxyRecordData.get(level);
        data.recordLordAngered(player, name);
        boolean raided = false;
        if (data.lordsAngered(player) >= 2 && data.maybeRaid(level, player)) {
            if (player instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("message.chevron.raid_incoming"), false);
            }
            raided = true;
        }
        return raided;
    }

    /** Called when a player travels through a gate. */
    public static void onGateUsed(ServerPlayer player, ServerLevel level) {
        GalaxyRecordData data = GalaxyRecordData.get(level);
        data.recordGate(player);
        com.chevron.mod.api.ChevronApiHooks.gateTravel(player, level.dimension());
        if (data.lordsAngered(player) >= 2 && data.maybeRaid(level, player)) {
            com.chevron.mod.api.ChevronApiHooks.raidStarted(player, level.dimension().location().toString());
            player.displayClientMessage(Component.translatable("message.chevron.raid_incoming"), false);
        }
    }

    /** One Tempest lightning strike on an exposed player. */
    public static LightningBolt strikeHazard(ServerLevel level, Player target) {
        BlockPos pos = target.blockPosition();
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            bolt.setVisualOnly(false);
            level.addFreshEntity(bolt);
        }
        GalaxyRecordData.get(level).recordHazard();
        return bolt;
    }

    /** Taking the Ignis forge treasure: the world turns hostile and a raid starts at once. */
    public static int takeIgnisTreasure(ServerLevel level, Player player, BlockPos pos) {
        GalaxyRecordData data = GalaxyRecordData.get(level);
        data.recordTreasure(player, "ignis_forge");
        data.recordLordAngered(player, "ignis_forge");
        com.chevron.mod.api.ChevronApiHooks.treasureTaken(player, "ignis_forge");
        data.setIgnisHostile(true);
        int spawned = data.raid(level, player);
        if (player instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.translatable("message.chevron.ignis_angry"), false);
        }
        level.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
                24, 0.6, 0.5, 0.6, 0.02);
        return spawned;
    }

    private static void spawnPatrol(ServerLevel level, Player player) {
        JaffaEntity jaffa = ModEntities.JAFFA.get().create(level);
        if (jaffa == null) {
            return;
        }
        double angle = level.random.nextDouble() * Math.PI * 2.0;
        jaffa.setPos(player.getX() + Math.cos(angle) * 12.0, player.getY(),
                player.getZ() + Math.sin(angle) * 12.0);
        jaffa.setPersistenceRequired();
        jaffa.finalizeSpawn(level, level.getCurrentDifficultyAt(jaffa.blockPosition()),
                MobSpawnType.EVENT, null);
        level.addFreshEntity(jaffa);
    }

    /** True when the dimension is a ruled world where hostility is active. */
    public static boolean isHostileWorld(ServerLevel level) {
        if (level.dimension().equals(Ignis.DIMENSION)) {
            return GalaxyRecordData.get(level).isIgnisHostile();
        }
        return false;
    }

    private WorldRules() {
    }
}
