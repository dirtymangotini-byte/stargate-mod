package com.chevron.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Zero Point Module. Stores 1000 charge in its damage value and can be recharged at an
 * active naquadah reactor controller.
 */
public final class ZpmItem extends Item {
    public static final int MAX_CHARGE = 1000;

    public ZpmItem(Properties properties) {
        super(properties.durability(MAX_CHARGE));
    }

    public static int getCharge(ItemStack stack) {
        return MAX_CHARGE - stack.getDamageValue();
    }

    public static int getChargePercent(ItemStack stack) {
        return getCharge(stack) * 100 / MAX_CHARGE;
    }

    public static boolean recharge(ItemStack stack, int amount) {
        int damage = stack.getDamageValue();
        if (damage <= 0) {
            return false;
        }
        stack.setDamageValue(Math.max(0, damage - amount));
        return true;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getDamageValue() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getCharge(stack) / MAX_CHARGE);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x39D7C8;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.zpm_charge", getChargePercent(stack))
                .withStyle(ChatFormatting.AQUA));
    }
}
