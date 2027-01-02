package com.chevron.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Ship cloak module: use on a ship to toggle its optional cloak mode. Drains ZPM charge while active. */
public final class ShipCloakItem extends Item {
    public ShipCloakItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.ship_cloak").withStyle(ChatFormatting.GRAY));
    }
}
