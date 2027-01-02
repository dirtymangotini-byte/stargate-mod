package com.chevron.mod.item;

import com.chevron.mod.block.CartoucheBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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

/** Records addresses read from cartouche stones. */
public final class NotebookItem extends Item {
    public NotebookItem(Properties properties) {
        super(properties);
    }

    public static int record(ItemStack stack, List<CartoucheBlock.Entry> entries) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        ListTag list = tag.getList("Addresses", Tag.TAG_STRING);
        int added = 0;
        for (CartoucheBlock.Entry entry : entries) {
            String line = CartoucheBlock.line(entry);
            boolean exists = false;
            for (int i = 0; i < list.size(); i++) {
                if (list.getString(i).equals(line)) {
                    exists = true;
                    break;
                }
            }
            if (!exists && list.size() < 64) {
                list.add(net.minecraft.nbt.StringTag.valueOf(line));
                added++;
            }
        }
        tag.put("Addresses", list);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return added;
    }

    public static List<String> entries(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        ListTag list = tag.getList("Addresses", Tag.TAG_STRING);
        List<String> out = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            out.add(list.getString(i));
        }
        return out;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            List<String> lines = entries(stack);
            if (lines.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.chevron.notebook_empty"), false);
            } else {
                for (String line : lines) {
                    player.displayClientMessage(Component.literal(line), false);
                }
                player.displayClientMessage(Component.translatable("message.chevron.notebook_read", lines.size()), true);
            }
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.notebook", entries(stack).size()).withStyle(ChatFormatting.GOLD));
    }
}
