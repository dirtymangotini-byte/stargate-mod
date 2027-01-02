package com.chevron.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Bypass transponder for a gate shield. Carry it to pass or dial through a raised shield. */
public final class ShieldBypassItem extends Item {
    public ShieldBypassItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.shield_bypass").withStyle(ChatFormatting.GRAY));
    }
}
