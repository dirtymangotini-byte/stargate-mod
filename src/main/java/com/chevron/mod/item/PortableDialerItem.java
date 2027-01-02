package com.chevron.mod.item;

import com.chevron.mod.ChevronConfig;
import com.chevron.mod.menu.DhdMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Portable Dialer. Use it near a gate to open the dialling screen in portable mode.
 * It keeps a saved address list (name|csv entries) up to the config limit.
 */
public final class PortableDialerItem extends Item {
    private static final String TAG = "Saved";

    public PortableDialerItem(Properties properties) {
        super(properties);
    }

    public record SavedEntry(String name, String csv) {
    }

    private static CompoundTag dialerTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return new CompoundTag();
        }
        return data.copyTag().getCompound("ChevronDialer");
    }

    public static List<SavedEntry> entries(ItemStack stack) {
        List<SavedEntry> list = new ArrayList<>();
        CompoundTag tag = dialerTag(stack);
        ListTag saved = tag.getList(TAG, Tag.TAG_STRING);
        for (int i = 0; i < saved.size(); i++) {
            String raw = saved.getString(i);
            int split = raw.indexOf('|');
            if (split > 0) {
                list.add(new SavedEntry(raw.substring(0, split), raw.substring(split + 1)));
            } else if (!raw.isBlank()) {
                list.add(new SavedEntry("Saved", raw));
            }
        }
        return list;
    }

    public static String encode(List<SavedEntry> entries) {
        StringBuilder builder = new StringBuilder();
        for (SavedEntry entry : entries) {
            if (builder.length() > 0) {
                builder.append(';');
            }
            builder.append(entry.name().replace(';', ' ').replace('|', ' ')).append('|').append(entry.csv());
        }
        return builder.toString();
    }

    public static List<SavedEntry> decode(String raw) {
        List<SavedEntry> list = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return list;
        }
        for (String part : raw.split(";")) {
            int split = part.indexOf('|');
            if (split > 0) {
                list.add(new SavedEntry(part.substring(0, split), part.substring(split + 1)));
            }
        }
        return list;
    }

    /** Saves or replaces an address in the dialer. Returns false when the list is full. */
    public static boolean save(ItemStack stack, String name, String csv) {
        if (stack.isEmpty() || csv == null || csv.isBlank()) {
            return false;
        }
        List<SavedEntry> list = new ArrayList<>(entries(stack));
        String label = name == null || name.isBlank() ? "Address" : name.trim();
        if (label.length() > 16) {
            label = label.substring(0, 16);
        }
        final String finalLabel = label;
        list.removeIf(entry -> entry.csv().equals(csv));
        if (list.size() >= ChevronConfig.PORTABLE_DIALER_SAVES.get()) {
            return false;
        }
        list.add(0, new SavedEntry(finalLabel, csv));
        CompoundTag root = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        CompoundTag tag = new CompoundTag();
        ListTag saved = new ListTag();
        for (SavedEntry entry : list) {
            saved.add(net.minecraft.nbt.StringTag.valueOf(entry.name() + "|" + entry.csv()));
        }
        tag.put(TAG, saved);
        root.put("ChevronDialer", tag);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            DhdMenu.openPortable(serverPlayer, player.blockPosition(), entries(stack));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        List<SavedEntry> list = entries(stack);
        tooltip.add(Component.translatable("tooltip.chevron.portable_dialer", list.size(),
                ChevronConfig.PORTABLE_DIALER_SAVES.get()).withStyle(ChatFormatting.AQUA));
        for (SavedEntry entry : list) {
            tooltip.add(Component.literal(" - " + entry.name() + " (" + entry.csv() + ")")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
