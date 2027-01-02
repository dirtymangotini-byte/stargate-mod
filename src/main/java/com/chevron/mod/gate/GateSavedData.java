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
    private final java.util.Set<String> discovered = new java.util.LinkedHashSet<>();
    private final Map<String, String> worldNames = new HashMap<>();
    private final Map<String, String> generatedCsv = new HashMap<>();
    private final Map<String, Integer> usage = new HashMap<>();
    private final Map<String, GateSettings> gateSettings = new HashMap<>();
    private final java.util.Set<String> chalked = new java.util.LinkedHashSet<>();
    private String lastWorldId = "";

    /** Per-gate options toggled from the gate screen. */
    public static final class GateSettings {
        public boolean oneWay;
        public boolean addressFilter;
        public boolean camouflage;
        public boolean zpmOnly;
        public boolean shieldBypass;
        public int configuratorMode;

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("OneWay", oneWay);
            tag.putBoolean("AddressFilter", addressFilter);
            tag.putBoolean("Camouflage", camouflage);
            tag.putBoolean("ZpmOnly", zpmOnly);
            tag.putBoolean("ShieldBypass", shieldBypass);
            tag.putInt("ConfiguratorMode", configuratorMode);
            return tag;
        }

        static GateSettings load(CompoundTag tag) {
            GateSettings settings = new GateSettings();
            settings.oneWay = tag.getBoolean("OneWay");
            settings.addressFilter = tag.getBoolean("AddressFilter");
            settings.camouflage = tag.getBoolean("Camouflage");
            settings.zpmOnly = tag.getBoolean("ZpmOnly");
            settings.shieldBypass = tag.getBoolean("ShieldBypass");
            settings.configuratorMode = tag.getInt("ConfiguratorMode");
            return settings;
        }
    }

    public boolean isCamouflaged(ServerLevel level, BlockPos pos) {
        return settings(level, pos).camouflage;
    }

    public void setCamouflaged(ServerLevel level, BlockPos pos, boolean on) {
        settings(level, pos).camouflage = on;
        setDirty();
    }

    public boolean isChalked(ServerLevel level, BlockPos pos) {
        return chalked.contains(gateKey(level, pos));
    }

    public void setChalked(ServerLevel level, BlockPos pos, boolean on) {
        if (on) {
            chalked.add(gateKey(level, pos));
        } else {
            chalked.remove(gateKey(level, pos));
        }
        setDirty();
    }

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
        ListTag discoveredTag = tag.getList("Discovered", Tag.TAG_STRING);
        for (int i = 0; i < discoveredTag.size(); i++) {
            data.discovered.add(discoveredTag.getString(i));
        }
        if (tag.contains("WorldNames", Tag.TAG_COMPOUND)) {
            CompoundTag names = tag.getCompound("WorldNames");
            for (String key : names.getAllKeys()) {
                data.worldNames.put(key, names.getString(key));
            }
        }
        if (tag.contains("Generated", Tag.TAG_COMPOUND)) {
            CompoundTag generated = tag.getCompound("Generated");
            for (String key : generated.getAllKeys()) {
                data.generatedCsv.put(key, generated.getString(key));
            }
        }
        if (tag.contains("Usage", Tag.TAG_COMPOUND)) {
            CompoundTag usageTag = tag.getCompound("Usage");
            for (String key : usageTag.getAllKeys()) {
                data.usage.put(key, usageTag.getInt(key));
            }
        }
        if (tag.contains("GateSettings", Tag.TAG_COMPOUND)) {
            CompoundTag settingsTag = tag.getCompound("GateSettings");
            for (String key : settingsTag.getAllKeys()) {
                if (settingsTag.contains(key, Tag.TAG_COMPOUND)) {
                    data.gateSettings.put(key, GateSettings.load(settingsTag.getCompound(key)));
                }
            }
        }
        ListTag chalkTag = tag.getList("Chalked", Tag.TAG_STRING);
        for (int i = 0; i < chalkTag.size(); i++) {
            data.chalked.add(chalkTag.getString(i));
        }
        data.lastWorldId = tag.getString("LastWorldId");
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
        ListTag discoveredTag = new ListTag();
        for (String entry : discovered) {
            discoveredTag.add(StringTag.valueOf(entry));
        }
        tag.put("Discovered", discoveredTag);
        CompoundTag namesTag = new CompoundTag();
        for (Map.Entry<String, String> entry : worldNames.entrySet()) {
            namesTag.putString(entry.getKey(), entry.getValue());
        }
        tag.put("WorldNames", namesTag);
        CompoundTag generatedTag = new CompoundTag();
        for (Map.Entry<String, String> entry : generatedCsv.entrySet()) {
            generatedTag.putString(entry.getKey(), entry.getValue());
        }
        tag.put("Generated", generatedTag);
        CompoundTag usageTag = new CompoundTag();
        for (Map.Entry<String, Integer> entry : usage.entrySet()) {
            usageTag.putInt(entry.getKey(), entry.getValue());
        }
        tag.put("Usage", usageTag);
        CompoundTag settingsTag = new CompoundTag();
        for (Map.Entry<String, GateSettings> entry : gateSettings.entrySet()) {
            settingsTag.put(entry.getKey(), entry.getValue().save());
        }
        tag.put("GateSettings", settingsTag);
        ListTag chalkTag = new ListTag();
        for (String key : chalked) {
            chalkTag.add(StringTag.valueOf(key));
        }
        tag.put("Chalked", chalkTag);
        tag.putString("LastWorldId", lastWorldId == null ? "" : lastWorldId);
        return tag;
    }

    // ---- Planet discovery, names and generated worlds ----
    public boolean isDiscovered(String id) {
        return id != null && discovered.contains(id);
    }

    public void discover(String id) {
        if (id != null && !id.isEmpty() && discovered.add(id)) {
            setDirty();
        }
    }

    public void forgetDiscovery(String id) {
        if (discovered.remove(id)) {
            setDirty();
        }
    }

    public List<String> discoveredIds() {
        return List.copyOf(discovered);
    }

    public void storeGenerated(GeneratedWorlds.Planet planet) {
        if (generatedCsv.put(planet.key(), planet.csv()) == null) {
            setDirty();
        }
    }

    @Nullable
    public GeneratedWorlds.Planet generated(String key) {
        String csv = generatedCsv.get(key);
        if (csv == null) {
            return null;
        }
        int[] symbols = GateAddresses.parse(csv);
        return GateAddresses.validSymbols(symbols) ? GeneratedWorlds.fromSymbols(symbols) : null;
    }

    public void setWorldName(String id, String name) {
        if (id == null || id.isEmpty()) {
            return;
        }
        String cleaned = name == null ? "" : name.trim();
        if (cleaned.length() > 24) {
            cleaned = cleaned.substring(0, 24);
        }
        if (cleaned.isEmpty()) {
            worldNames.remove(id);
        } else {
            worldNames.put(id, cleaned);
        }
        setDirty();
    }

    @Nullable
    public String worldName(String id) {
        return worldNames.get(id);
    }

    public String lastWorldId() {
        return lastWorldId == null ? "" : lastWorldId;
    }

    public void setLastWorldId(String id) {
        lastWorldId = id == null ? "" : id;
        setDirty();
    }

    /** Best display name for a discovered world id. */
    public String displayName(String id) {
        String custom = worldNames.get(id);
        if (custom != null && !custom.isBlank()) {
            return custom;
        }
        if (GateAddresses.isShowWorld(id)) {
            return GateAddresses.englishName(id);
        }
        com.chevron.mod.gate.GateAddress apiGate = com.chevron.mod.api.ChevronApiHooks.gate(id).orElse(null);
        if (apiGate != null && com.chevron.mod.api.ChevronApi.gate(id) != null) {
            return com.chevron.mod.api.ChevronApi.gate(id).displayName();
        }
        GeneratedWorlds.Planet planet = generated(id);
        if (planet != null) {
            return planet.defaultName();
        }
        return id;
    }

    /** Address symbols for a world id, or null when unknown. */
    @Nullable
    public int[] symbolsFor(String id) {
        GateAddress known = GateAddresses.byId(id);
        if (known != null) {
            return known.symbols();
        }
        GeneratedWorlds.Planet planet = generated(id);
        return planet == null ? null : planet.symbols();
    }

    /**
     * Discovery list sent to the DHD and Address Book. Only discovered worlds appear,
     * in discovery order. Format: id|csv|name;id|csv|name
     */
    public String discoveryCsv() {
        StringBuilder builder = new StringBuilder();
        for (String id : discovered) {
            int[] symbols = symbolsFor(id);
            if (symbols == null) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(';');
            }
            builder.append(id).append('|').append(GateAddresses.csv(symbols)).append('|').append(displayName(id));
        }
        return builder.toString();
    }

    public static List<DiscoveryEntry> parseDiscovery(String raw) {
        List<DiscoveryEntry> list = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return list;
        }
        for (String part : raw.split(";")) {
            String[] bits = part.split("\\|", 3);
            if (bits.length >= 2) {
                list.add(new DiscoveryEntry(bits[0], bits[1], bits.length > 2 ? bits[2] : bits[0]));
            }
        }
        return list;
    }

    public record DiscoveryEntry(String id, String csv, String name) {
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
        gateSettings.remove(key);
        usage.remove(key);
    }

    /** How many times a gate has been the chosen destination. */
    public int usage(ServerLevel level, BlockPos pos) {
        return usage.getOrDefault(gateKey(level, pos), 0);
    }

    public void addUsage(ServerLevel level, BlockPos pos) {
        String key = gateKey(level, pos);
        usage.merge(key, 1, Integer::sum);
        setDirty();
    }

    public GateSettings settings(ServerLevel level, BlockPos pos) {
        return gateSettings.getOrDefault(gateKey(level, pos), null) == null
                ? new GateSettings() : gateSettings.get(gateKey(level, pos));
    }

    private GateSettings settingsForWrite(ServerLevel level, BlockPos pos) {
        return gateSettings.computeIfAbsent(gateKey(level, pos), key -> new GateSettings());
    }

    /** Returns the live settings object for a gate so callers can change stored fields. */
    public GateSettings settingsMutable(ServerLevel level, BlockPos pos) {
        return settingsForWrite(level, pos);
    }

    public boolean isOneWay(ServerLevel level, BlockPos pos) {
        return settings(level, pos).oneWay;
    }

    public void setOneWay(ServerLevel level, BlockPos pos, boolean oneWay) {
        settingsForWrite(level, pos).oneWay = oneWay;
        setDirty();
    }

    public boolean isAddressFilter(ServerLevel level, BlockPos pos) {
        return settings(level, pos).addressFilter;
    }

    /** True when this destination gate demands a ZPM for a dial. */
    public boolean isZpmOnly(ServerLevel level, BlockPos pos) {
        return settings(level, pos).zpmOnly;
    }

    public void setZpmOnly(ServerLevel level, BlockPos pos, boolean zpmOnly) {
        settingsForWrite(level, pos).zpmOnly = zpmOnly;
        setDirty();
    }

    /** Number of gates with the ZPM-only route option on. */
    public int countZpmOnly() {
        int count = 0;
        for (GateSettings settings : gateSettings.values()) {
            if (settings.zpmOnly) {
                count++;
            }
        }
        return count;
    }

    public void setAddressFilter(ServerLevel level, BlockPos pos, boolean filter) {
        settingsForWrite(level, pos).addressFilter = filter;
        setDirty();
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
