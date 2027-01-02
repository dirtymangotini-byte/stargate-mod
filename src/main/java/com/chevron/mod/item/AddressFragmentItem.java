package com.chevron.mod.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** One piece of the three-part address hunt. Collected on pickup and shown in the Field Manual. */
public final class AddressFragmentItem extends Item {
    private final int index;
    private final String sourceKey;

    public AddressFragmentItem(Properties properties, int index, String sourceKey) {
        super(properties);
        this.index = index;
        this.sourceKey = sourceKey;
    }

    public int index() {
        return index;
    }

    public String sourceKey() {
        return sourceKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.address_fragment", index + 1, Component.translatable(sourceKey)));
    }
}
