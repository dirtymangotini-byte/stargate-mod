package com.chevron.mod.item;

import com.chevron.mod.compat.ZpmCharging;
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
        if (stack.is(com.chevron.mod.registry.ModItems.SPENT_ZPM.get())) {
            return 0;
        }
        return MAX_CHARGE - stack.getDamageValue();
    }

    public static int getChargePercent(ItemStack stack) {
        return getCharge(stack) * 100 / MAX_CHARGE;
    }

    public static boolean recharge(ItemStack stack, int amount) {
        return addCharge(stack, amount) > 0;
    }

    /**
     * Adds charge to a ZPM. Returns the number of charge units actually added.
     */
    public static int addCharge(ItemStack stack, int amount) {
        if (stack.is(com.chevron.mod.registry.ModItems.SPENT_ZPM.get())) {
            return 0;
        }
        int damage = stack.getDamageValue();
        if (damage <= 0 || amount <= 0) {
            return 0;
        }
        int added = Math.min(damage, amount);
        stack.setDamageValue(damage - added);
        return added;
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
        tooltip.add(Component.translatable("tooltip.chevron.zpm_fe",
                ZpmCharging.fePerChargeUnit()).withStyle(ChatFormatting.GRAY));
    }
}
