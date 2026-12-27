package com.chevron.mod.gate;

import com.chevron.mod.block.entity.StargateBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Saved list of Stargate positions per dimension. Stored with the overworld data.
 */
public final class GateSavedData extends SavedData {
    private static final String DATA_NAME = "chevron_gates";
    private final Map<String, List<BlockPos>> gates = new HashMap<>();

    public static GateSavedData get(ServerLevel level) {
        MinecraftServer server = level.getServer();
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(GateSavedData::new, GateSavedData::load), DATA_NAME);
    }

    public static GateSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        GateSavedData data = new GateSavedData();
        for (String dimension : tag.getAllKeys()) {
            long[] packed = tag.getLongArray(dimension);
            List<BlockPos> positions = new ArrayList<>();
            for (long value : packed) {
                positions.add(BlockPos.of(value));
            }
            data.gates.put(dimension, positions);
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
        return tag;
    }

    public void register(net.minecraft.resources.ResourceKey<Level> dimension, BlockPos pos) {
        List<BlockPos> positions = gates.computeIfAbsent(dimension.location().toString(), key -> new ArrayList<>());
        BlockPos immutable = pos.immutable();
        if (!positions.contains(immutable)) {
            positions.add(immutable);
            setDirty();
        }
    }

    public void unregister(net.minecraft.resources.ResourceKey<Level> dimension, BlockPos pos) {
        List<BlockPos> positions = gates.get(dimension.location().toString());
        if (positions != null && positions.remove(pos)) {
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
}
