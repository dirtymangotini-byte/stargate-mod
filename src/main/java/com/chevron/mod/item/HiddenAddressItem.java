package com.chevron.mod.item;

import com.chevron.mod.endgame.AddressHunt;
import com.chevron.mod.gate.GateAddresses;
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

/** Crafted from the three fragments. Learning the hidden address happens on craft. */
public final class HiddenAddressItem extends Item {
    public HiddenAddressItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            AddressHunt.combine(serverPlayer);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (AddressHunt.hasHidden(serverPlayer)) {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.hunt_known",
                        GateAddresses.formatSymbols(GateAddresses.EXPEDITION.symbols())), false);
            } else {
                AddressHunt.combine(serverPlayer);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.hidden_address"));
    }
}
