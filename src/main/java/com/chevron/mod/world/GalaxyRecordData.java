package com.chevron.mod.world;

import com.chevron.mod.entity.JaffaEntity;
import com.chevron.mod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The galaxy record. It stores what each player has done (gates used, treasures taken,
 * System Lords angered), counts the raids it has sent and stores the state of the two
 * rule worlds. Saved with the overworld data.
 */
public final class GalaxyRecordData extends SavedData {
    private static final String DATA_NAME = "chevron_galaxy_record";

    public static final class Entry {
        public int gatesUsed;
        public int treasuresTaken;
        public int lordsAngered;
        public final List<String> treasures = new ArrayList<>();
        public final List<String> lords = new ArrayList<>();
    }

    private final Map<UUID, Entry> entries = new HashMap<>();
    private int raids;
    private long lastRaidTick = -100000L;
    private boolean ignisHostile;
    private int hazardStrikes;

    public static GalaxyRecordData get(ServerLevel level) {
        MinecraftServer server = level.getServer();
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(GalaxyRecordData::new, GalaxyRecordData::load), DATA_NAME);
    }

    public static GalaxyRecordData load(CompoundTag tag, HolderLookup.Provider registries) {
        GalaxyRecordData data = new GalaxyRecordData();
        ListTag list = tag.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entryTag = list.getCompound(i);
            try {
                UUID id = UUID.fromString(entryTag.getString("UUID"));
                Entry entry = new Entry();
                entry.gatesUsed = entryTag.getInt("GatesUsed");
                entry.treasuresTaken = entryTag.getInt("TreasuresTaken");
                entry.lordsAngered = entryTag.getInt("LordsAngered");
                ListTag treasures = entryTag.getList("Treasures", Tag.TAG_STRING);
                for (int j = 0; j < treasures.size(); j++) {
                    entry.treasures.add(treasures.getString(j));
                }
                ListTag lords = entryTag.getList("Lords", Tag.TAG_STRING);
                for (int j = 0; j < lords.size(); j++) {
                    entry.lords.add(lords.getString(j));
                }
                data.entries.put(id, entry);
            } catch (IllegalArgumentException ignored) {
            }
        }
        data.raids = tag.getInt("Raids");
        data.lastRaidTick = tag.getLong("LastRaidTick");
        data.ignisHostile = tag.getBoolean("IgnisHostile");
        data.hazardStrikes = tag.getInt("HazardStrikes");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Entry> mapEntry : entries.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            Entry entry = mapEntry.getValue();
            entryTag.putString("UUID", mapEntry.getKey().toString());
            entryTag.putInt("GatesUsed", entry.gatesUsed);
            entryTag.putInt("TreasuresTaken", entry.treasuresTaken);
            entryTag.putInt("LordsAngered", entry.lordsAngered);
            ListTag treasures = new ListTag();
            for (String treasure : entry.treasures) {
                treasures.add(net.minecraft.nbt.StringTag.valueOf(treasure));
            }
            entryTag.put("Treasures", treasures);
            ListTag lords = new ListTag();
            for (String lord : entry.lords) {
                lords.add(net.minecraft.nbt.StringTag.valueOf(lord));
            }
            entryTag.put("Lords", lords);
            list.add(entryTag);
        }
        tag.put("Players", list);
        tag.putInt("Raids", raids);
        tag.putLong("LastRaidTick", lastRaidTick);
        tag.putBoolean("IgnisHostile", ignisHostile);
        tag.putInt("HazardStrikes", hazardStrikes);
        return tag;
    }

    public Entry entry(Player player) {
        Entry entry = entries.computeIfAbsent(player.getUUID(), id -> new Entry());
        setDirty();
        return entry;
    }

    public Entry entryIfPresent(UUID id) {
        return entries.get(id);
    }

    public int gatesUsed(Player player) {
        Entry entry = entries.get(player.getUUID());
        return entry == null ? 0 : entry.gatesUsed;
    }

    public int treasuresTaken(Player player) {
        Entry entry = entries.get(player.getUUID());
        return entry == null ? 0 : entry.treasuresTaken;
    }

    public int lordsAngered(Player player) {
        Entry entry = entries.get(player.getUUID());
        return entry == null ? 0 : entry.lordsAngered;
    }

    public void recordGate(Player player) {
        entry(player).gatesUsed++;
        setDirty();
    }

    public void recordTreasure(Player player, String treasure) {
        Entry entry = entry(player);
        entry.treasuresTaken++;
        if (!entry.treasures.contains(treasure)) {
            entry.treasures.add(treasure);
        }
        setDirty();
    }

    public void recordLordAngered(Player player, String lord) {
        Entry entry = entry(player);
        entry.lordsAngered++;
        if (!entry.lords.contains(lord)) {
            entry.lords.add(lord);
        }
        setDirty();
    }

    public int raids() {
        return raids;
    }

    public long lastRaidTick() {
        return lastRaidTick;
    }

    public boolean isIgnisHostile() {
        return ignisHostile;
    }

    public void setIgnisHostile(boolean hostile) {
        ignisHostile = hostile;
        setDirty();
    }

    public int hazardStrikes() {
        return hazardStrikes;
    }

    public void recordHazard() {
        hazardStrikes++;
        setDirty();
    }

    /** Sends one raid of Jaffa to the area around the player. */
    public int raid(ServerLevel level, Player player) {
        int count = lordsAngered(player) >= 2 ? 3 : 2;
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            JaffaEntity jaffa = ModEntities.JAFFA.get().create(level);
            if (jaffa == null) {
                continue;
            }
            double angle = (Math.PI * 2.0 / count) * i + level.random.nextDouble() * 0.4;
            double x = player.getX() + Math.cos(angle) * 7.0;
            double z = player.getZ() + Math.sin(angle) * 7.0;
            jaffa.setPos(x, player.getY(), z);
            jaffa.setPersistenceRequired();
            jaffa.finalizeSpawn(level, level.getCurrentDifficultyAt(jaffa.blockPosition()),
                    MobSpawnType.EVENT, null);
            level.addFreshEntity(jaffa);
            spawned++;
        }
        if (spawned > 0) {
            raids++;
            lastRaidTick = level.getGameTime();
            setDirty();
        }
        return spawned;
    }

    /** Sends a raid when anger is high enough and the raid cooldown has passed. */
    public boolean maybeRaid(ServerLevel level, Player player) {
        if (lordsAngered(player) < 2) {
            return false;
        }
        if (level.getGameTime() - lastRaidTick < 600L) {
            return false;
        }
        return raid(level, player) > 0;
    }

    /** Sends a raid near a block position, used for gate-site raids. */
    public int raidAt(ServerLevel level, BlockPos pos) {
        int spawned = 0;
        for (int i = 0; i < 2; i++) {
            JaffaEntity jaffa = ModEntities.JAFFA.get().create(level);
            if (jaffa == null) {
                continue;
            }
            BlockPos at = pos.offset(4 + i * 2, 0, 4 - i * 2);
            jaffa.setPos(at.getX() + 0.5, pos.getY() + 1.0, at.getZ() + 0.5);
            jaffa.setPersistenceRequired();
            jaffa.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
            level.addFreshEntity(jaffa);
            spawned++;
        }
        if (spawned > 0) {
            raids++;
            lastRaidTick = level.getGameTime();
            setDirty();
        }
        return spawned;
    }

    /** Plain text for the galaxy record book screen. */
    public String summary(Player player) {
        Entry entry = entries.get(player.getUUID());
        int gates = entry == null ? 0 : entry.gatesUsed;
        int treasures = entry == null ? 0 : entry.treasuresTaken;
        int lords = entry == null ? 0 : entry.lordsAngered;
        String lordNames = entry == null || entry.lords.isEmpty() ? "none" : String.join(", ", entry.lords);
        String treasureNames = entry == null || entry.treasures.isEmpty() ? "none" : String.join(", ", entry.treasures);
        StringBuilder builder = new StringBuilder("Galaxy Record\n"
                + "Gates used: " + gates + "\n"
                + "Treasures taken: " + treasures + " (" + treasureNames + ")\n"
                + "System Lords angered: " + lords + " (" + lordNames + ")\n"
                + "Raids on gates and worlds: " + raids + "\n"
                + "Ignis hostile: " + (ignisHostile ? "yes" : "no") + "\n"
                + "Tempest lightning strikes: " + hazardStrikes);
        for (String line : com.chevron.mod.api.ChevronApiHooks.extraGalaxyLines(player)) {
            builder.append('\n').append(line);
        }
        return builder.toString();
    }
}
