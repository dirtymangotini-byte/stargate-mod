package com.chevron.mod.item;

import com.chevron.mod.block.CartoucheBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Chipping hammer. Use it on a cartouche to chip one address free as a page item. */
public final class HammerItem extends Item {
    public HammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CartoucheBlock)) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            boolean chipped = CartoucheBlock.chip(serverLevel, pos, player instanceof ServerPlayer sp ? sp : null);
            if (chipped && player != null) {
                player.displayClientMessage(Component.translatable("message.chevron.cartouche_chipped"), true);
                if (context.getItemInHand().isDamageableItem()) {
                    context.getItemInHand().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                }
            }
            return chipped ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.sidedSuccess(true);
    }
}
