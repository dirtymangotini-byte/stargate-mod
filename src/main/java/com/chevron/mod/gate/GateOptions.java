package com.chevron.mod.gate;

import com.chevron.mod.ChevronConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Server options for gate travel: remember the traveller's previous position so they can
 * return to it, and preserve inventory on death when the server enables it.
 */
public final class GateOptions {
    private static final String PREV_TAG = "chevron_previous_travel";
    private static final Map<UUID, List<ItemStack>> PRESERVED = new HashMap<>();

    public static boolean returnToPreviousEnabled() {
        return ChevronConfig.RETURN_TO_PREVIOUS.get();
    }

    public static boolean preserveInventoryEnabled() {
        return ChevronConfig.PRESERVE_INVENTORY.get();
    }

    /** Saves the traveller's position before a gate trip when the option is on. */
    public static void rememberPrevious(ServerPlayer player) {
        if (!returnToPreviousEnabled() || player == null) {
            return;
        }
        CompoundTag tag = new CompoundTag();
        tag.putString("Dim", player.level().dimension().location().toString());
        tag.putDouble("X", player.getX());
        tag.putDouble("Y", player.getY());
        tag.putDouble("Z", player.getZ());
        tag.putFloat("Yaw", player.getYRot());
        player.getPersistentData().put(PREV_TAG, tag);
    }

    /** True when the player has a saved previous position. */
    public static boolean hasPrevious(ServerPlayer player) {
        return player != null && player.getPersistentData().contains(PREV_TAG, net.minecraft.nbt.Tag.TAG_COMPOUND);
    }

    /** Sends the player back to the last remembered position. */
    public static boolean returnToPrevious(ServerPlayer player) {
        if (player == null || !hasPrevious(player)
                || !(player.level() instanceof ServerLevel level)) {
            return false;
        }
        CompoundTag tag = player.getPersistentData().getCompound(PREV_TAG);
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("Dim"));
        ServerLevel target = id == null ? null : player.server.getLevel(ResourceKey.create(
                net.minecraft.core.registries.Registries.DIMENSION, id));
        if (target == null) {
            return false;
        }
        boolean moved = player.teleportTo(target, tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"),
                java.util.Set.of(), tag.getFloat("Yaw"), 0.0F);
        if (moved) {
            player.getPersistentData().remove(PREV_TAG);
        }
        return moved;
    }

    /** Stores stacks from a cancelled death drop so they can be given back on respawn. */
    public static void preserveDrops(ServerPlayer player, List<ItemStack> stacks) {
        if (!preserveInventoryEnabled() || player == null || stacks == null) {
            return;
        }
        List<ItemStack> copies = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (stack != null && !stack.isEmpty()) {
                copies.add(stack.copy());
            }
        }
        if (!copies.isEmpty()) {
            PRESERVED.computeIfAbsent(player.getUUID(), key -> new ArrayList<>()).addAll(copies);
        }
    }

    /** Gives preserved stacks back to the player after respawn. Returns how many stacks. */
    public static int restorePreserved(ServerPlayer player) {
        if (player == null) {
            return 0;
        }
        List<ItemStack> stacks = PRESERVED.remove(player.getUUID());
        if (stacks == null) {
            return 0;
        }
        int restored = 0;
        for (ItemStack stack : stacks) {
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            restored++;
        }
        return restored;
    }

    public static boolean hasPreserved(ServerPlayer player) {
        return player != null && PRESERVED.containsKey(player.getUUID());
    }

    public static void clearPreserved() {
        PRESERVED.clear();
    }

    private GateOptions() {
    }
}
