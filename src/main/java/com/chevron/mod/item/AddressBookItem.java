package com.chevron.mod.item;

import com.chevron.mod.menu.DhdMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The address book. Use it near a Stargate to open the same dialling computer as the DHD.
 */
public final class AddressBookItem extends Item {
    public AddressBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            DhdMenu.open(serverPlayer, BlockPos.ZERO, true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
