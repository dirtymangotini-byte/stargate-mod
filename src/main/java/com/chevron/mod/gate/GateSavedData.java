package com.chevron.mod.gate;

import com.chevron.mod.block.entity.StargateBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Saved list of Stargate positions per dimension, gate access rules and recent dial history.
 * Stored with the overworld data.
 */
public final class GateSavedData extends SavedData {
    private static final String DATA_NAME = "chevron_gates";
    private static final int MAX_HISTORY = 5;
    private static final int MAX_LOG = 50;
    private final Map<String, List<BlockPos>> gates = new HashMap<>();
    private final Map<String, GateAccess> access = new HashMap<>();
    private final List<HistoryEntry> history = new ArrayList<>();
    private final List<String> log = new ArrayList<>();

    public record HistoryEntry(String id, String csv) {
    }

    public static final class GateAccess {
        @Nullable
        public UUID owner;
        @Nullable
        public String ownerName;
        public final List<String> allowed = new ArrayList<>();
        public boolean locked;

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            if (owner != null) {
                tag.putString("Owner", owner.toString());
            }
            if (ownerName != null) {
                tag.putString("OwnerName", ownerName);
            }
            ListTag list = new ListTag();
            for (String name : allowed) {
                list.add(StringTag.valueOf(name));
            }
            tag.put("Allowed", list);
            tag.putBoolean("Locked", locked);
            return tag;
        }

        static GateAccess load(CompoundTag tag) {
            GateAccess access = new GateAccess();
            if (tag.contains("Owner")) {
                try {
                    access.owner = UUID.fromString(tag.getString("Owner"));
                } catch (IllegalArgumentException ignored) {
                    access.owner = null;
                }
            }
            if (tag.contains("OwnerName")) {
                access.ownerName = tag.getString("OwnerName");
            }
            ListTag list = tag.getList("Allowed", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                access.allowed.add(list.getString(i));
            }
            access.locked = tag.getBoolean("Locked");
            return access;
        }
    }

    public static GateSavedData get(ServerLevel level) {
        MinecraftServer server = level.getServer();
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(GateSavedData::new, GateSavedData::load), DATA_NAME);
    }

    public static GateSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        GateSavedData data = new GateSavedData();
        for (String dimension : tag.getAllKeys()) {
            if (!tag.contains(dimension, Tag.TAG_LONG_ARRAY)) {
                continue;
            }
            long[] packed = tag.getLongArray(dimension);
            List<BlockPos> positions = new ArrayList<>();
            for (long value : packed) {
                positions.add(BlockPos.of(value));
            }
            data.gates.put(dimension, positions);
        }
        if (tag.contains("Access", Tag.TAG_COMPOUND)) {
            CompoundTag accessTag = tag.getCompound("Access");
            for (String key : accessTag.getAllKeys()) {
                if (accessTag.contains(key, Tag.TAG_COMPOUND)) {
                    data.access.put(key, GateAccess.load(accessTag.getCompound(key)));
                }
            }
        }
        ListTag list = tag.getList("History", Tag.TAG_STRING);
        for (int i = 0; i < list.size() && data.history.size() < MAX_HISTORY; i++) {
            String raw = list.getString(i);
            int split = raw.indexOf('|');
            if (split > 0) {
                data.history.add(new HistoryEntry(raw.substring(0, split), raw.substring(split + 1)));
            }
        }
        ListTag logTag = tag.getList("Log", Tag.TAG_STRING);
        for (int i = 0; i < logTag.size() && data.log.size() < MAX_LOG; i++) {
            data.log.add(logTag.getString(i));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        for (Map.Entry<String, List<BlockPos>> entry : gates.entrySet()) {
            long[] packed = new long[entry.getValue().size()];
            for (int i = 0; i < packed.length; i++) {
                packed[i] = entry.getValue().get(i).asLong();
            }
            tag.putLongArray(entry.getKey(), packed);
        }
        CompoundTag accessTag = new CompoundTag();
        for (Map.Entry<String, GateAccess> entry : access.entrySet()) {
            accessTag.put(entry.getKey(), entry.getValue().save());
        }
        tag.put("Access", accessTag);
        ListTag historyTag = new ListTag();
        for (HistoryEntry entry : history) {
            historyTag.add(StringTag.valueOf(entry.id() + "|" + entry.csv()));
        }
        tag.put("History", historyTag);
        ListTag logTag = new ListTag();
        for (String entry : log) {
            logTag.add(StringTag.valueOf(entry));
        }
        tag.put("Log", logTag);
        return tag;
    }

    public void register(ResourceKey<Level> dimension, BlockPos pos) {
        List<BlockPos> positions = gates.computeIfAbsent(dimension.location().toString(), key -> new ArrayList<>());
        BlockPos immutable = pos.immutable();
        if (!positions.contains(immutable)) {
            positions.add(immutable);
            setDirty();
        }
    }

    public void unregister(ResourceKey<Level> dimension, BlockPos pos) {
        List<BlockPos> positions = gates.get(dimension.location().toString());
        if (positions != null && positions.remove(pos)) {
            setDirty();
        }
        String key = gateKey(dimension, pos);
        if (access.remove(key) != null) {
            setDirty();
        }
    }

    /**
     * Returns a copy of the registered gate positions in this level.
     */
    public List<BlockPos> positions(ServerLevel level) {
        List<BlockPos> positions = gates.get(level.dimension().location().toString());
        return positions == null ? List.of() : List.copyOf(positions);
    }

    /**
     * Returns the first registered gate in this level, or null if there is none.
     */
    public BlockPos find(ServerLevel level) {
        List<BlockPos> positions = gates.get(level.dimension().location().toString());
        if (positions == null) {
            return null;
        }
        for (BlockPos pos : positions) {
            if (level.getBlockEntity(pos) instanceof StargateBlockEntity) {
                return pos;
            }
        }
        return null;
    }

    private static String gateKey(ResourceKey<Level> dimension, BlockPos pos) {
        return dimension.location() + "|" + pos.asLong();
    }

    private static String gateKey(ServerLevel level, BlockPos pos) {
        return gateKey(level.dimension(), pos);
    }

    @Nullable
    private GateAccess accessFor(ServerLevel level, BlockPos pos) {
        return access.get(gateKey(level, pos));
    }

    private GateAccess accessForWrite(ServerLevel level, BlockPos pos) {
        return access.computeIfAbsent(gateKey(level, pos), key -> new GateAccess());
    }

    public void setOwnerIfAbsent(ServerLevel level, BlockPos pos, ServerPlayer player) {
        GateAccess gate = accessForWrite(level, pos);
        if (gate.owner == null) {
            gate.owner = player.getUUID();
            gate.ownerName = player.getGameProfile().getName();
            addLog("Owner " + gate.ownerName + " at " + level.dimension().location() + " " + pos.toShortString());
            setDirty();
        }
    }

    /** Adds one line to the gate activity log. Newest lines come first. */
    public void addLog(String entry) {
        log.add(0, entry);
        while (log.size() > MAX_LOG) {
            log.remove(log.size() - 1);
        }
        setDirty();
    }

    /** Copy of the gate activity log, newest first. */
    public List<String> log() {
        return List.copyOf(log);
    }

    @Nullable
    public UUID getOwner(ServerLevel level, BlockPos pos) {
        GateAccess gate = accessFor(level, pos);
        return gate == null ? null : gate.owner;
    }

    @Nullable
    public String getOwnerName(ServerLevel level, BlockPos pos) {
        GateAccess gate = accessFor(level, pos);
        return gate == null ? null : gate.ownerName;
    }

    public List<String> getAllowed(ServerLevel level, BlockPos pos) {
        GateAccess gate = accessFor(level, pos);
        return gate == null ? List.of() : List.copyOf(gate.allowed);
    }

    public void allow(ServerLevel level, BlockPos pos, String playerName) {
        GateAccess gate = accessForWrite(level, pos);
        if (gate.allowed.stream().noneMatch(name -> name.equalsIgnoreCase(playerName))) {
            gate.allowed.add(playerName);
            addLog("Allow " + playerName + " at " + level.dimension().location() + " " + pos.toShortString());
            setDirty();
        }
    }

    public boolean removeAllowed(ServerLevel level, BlockPos pos, String playerName) {
        GateAccess gate = accessFor(level, pos);
        if (gate != null) {
            boolean removed = gate.allowed.removeIf(name -> name.equalsIgnoreCase(playerName));
            if (removed) {
                addLog("Remove " + playerName + " at " + level.dimension().location() + " " + pos.toShortString());
                setDirty();
            }
            return removed;
        }
        return false;
    }

    public void setLocked(ServerLevel level, BlockPos pos, boolean locked) {
        GateAccess gate = accessForWrite(level, pos);
        if (gate.locked != locked) {
            gate.locked = locked;
            addLog((locked ? "Lockdown on" : "Lockdown off") + " at " + level.dimension().location() + " " + pos.toShortString());
            setDirty();
        }
    }

    public boolean isLocked(ServerLevel level, BlockPos pos) {
        GateAccess gate = accessFor(level, pos);
        return gate != null && gate.locked;
    }

    /**
     * Checks whether a player may dial or use a gate. Owner, allowed names, the owner's
     * scoreboard team and operators bypass a lockdown. A null player (redstone) is blocked
     * by lockdown.
     */
    public boolean canUse(ServerLevel level, BlockPos pos, @Nullable ServerPlayer player) {
        GateAccess gate = accessFor(level, pos);
        if (gate == null || !gate.locked) {
            return true;
        }
        if (player == null) {
            return false;
        }
        if (player.hasPermissions(2)) {
            return true;
        }
        if (gate.owner != null && gate.owner.equals(player.getUUID())) {
            return true;
        }
        String name = player.getGameProfile().getName();
        for (String allowed : gate.allowed) {
            if (allowed.equalsIgnoreCase(name)) {
                return true;
            }
        }
        if (gate.ownerName != null && level.getServer() != null) {
            for (var team : level.getServer().getScoreboard().getPlayerTeams()) {
                if (team.getPlayers().contains(gate.ownerName) && team.getPlayers().contains(name)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** True when a locked gate within radius blocks of pos does not allow this player. */
    public boolean isProtectedFrom(ServerLevel level, BlockPos pos, ServerPlayer player, int radius) {
        double max = (double) radius * radius;
        for (BlockPos gatePos : positions(level)) {
            if (gatePos.distSqr(pos) <= max && !canUse(level, gatePos, player)) {
                return true;
            }
        }
        return false;
    }

    public boolean isOwnerOrOp(ServerLevel level, BlockPos pos, ServerPlayer player) {
        if (player.hasPermissions(2)) {
            return true;
        }
        GateAccess gate = accessFor(level, pos);
        return gate == null || gate.owner == null || gate.owner.equals(player.getUUID());
    }

    public void addHistory(GateAddress address) {
        String csv = address.csv();
        history.removeIf(entry -> entry.csv().equals(csv));
        history.add(0, new HistoryEntry(address.id(), csv));
        while (history.size() > MAX_HISTORY) {
            history.remove(history.size() - 1);
        }
        setDirty();
    }

    public List<HistoryEntry> history() {
        return List.copyOf(history);
    }

    public static String historyCsv(List<HistoryEntry> entries) {
        StringBuilder builder = new StringBuilder();
        for (HistoryEntry entry : entries) {
            if (builder.length() > 0) {
                builder.append(';');
            }
            builder.append(entry.id()).append('|').append(entry.csv());
        }
        return builder.toString();
    }

    public static List<HistoryEntry> parseHistory(String raw) {
        List<HistoryEntry> list = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return list;
        }
        for (String part : raw.split(";")) {
            int split = part.indexOf('|');
            if (split > 0) {
                list.add(new HistoryEntry(part.substring(0, split), part.substring(split + 1)));
            }
        }
        return list;
    }
}
