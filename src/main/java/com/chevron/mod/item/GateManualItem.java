package com.chevron.mod.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Field manual item. Opens the in-game guide screen on the client. */
public final class GateManualItem extends Item {
    public GateManualItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            com.chevron.mod.client.ManualClient.open(0);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
