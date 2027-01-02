package com.chevron.mod.item;

import com.chevron.mod.endgame.GeneTrait;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Temporary gene therapy. Lets a non-carrier use gene locks for 2 minutes, then wears off. */
public final class GeneTherapyItem extends Item {
    public GeneTherapyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (GeneTrait.applyTherapy(serverPlayer)) {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.gene_therapy_on",
                        "2:00"), true);
                if (!serverPlayer.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            } else {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.gene_already_carrier"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.gene_therapy", "2:00"));
    }
}
