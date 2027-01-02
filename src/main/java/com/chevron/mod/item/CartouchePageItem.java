package com.chevron.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

/** A cartouche page chipped free with a hammer. Holds one address. */
public final class CartouchePageItem extends Item {
    public CartouchePageItem(Properties properties) {
        super(properties);
    }

    public static ItemStack withEntry(String name, String worldId, int[] symbols, boolean origin, boolean hidden) {
        ItemStack stack = new ItemStack(com.chevron.mod.registry.ModItems.CARTOUCHE_PAGE.get());
        CompoundTag tag = new CompoundTag();
        StringBuilder raw = new StringBuilder();
        for (int i = 0; i < symbols.length; i++) {
            if (i > 0) {
                raw.append(',');
            }
            raw.append(symbols[i]);
        }
        tag.putString("Name", name);
        tag.putString("WorldId", worldId == null ? "" : worldId);
        tag.putString("Address", raw.toString());
        tag.putBoolean("Origin", origin);
        tag.putBoolean("Hidden", hidden);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static CompoundTag tag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static String text(ItemStack stack) {
        CompoundTag tag = tag(stack);
        String raw = tag.getString("Address");
        if (raw.isBlank()) {
            return "?";
        }
        String[] parts = raw.split(",");
        int[] symbols = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; i++) {
                symbols[i] = Integer.parseInt(parts[i]);
            }
        } catch (NumberFormatException e) {
            return "?";
        }
        return com.chevron.mod.block.CartoucheBlock.formatSymbols(symbols, tag.getBoolean("Hidden"))
                + (tag.getBoolean("Origin") ? " (PoO)" : " (no PoO)");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.chevron.page_read",
                    tag(stack).getString("Name"), text(stack)), false);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.cartouche_page", tag(stack).getString("Name"), text(stack))
                .withStyle(ChatFormatting.GOLD));
    }
}
