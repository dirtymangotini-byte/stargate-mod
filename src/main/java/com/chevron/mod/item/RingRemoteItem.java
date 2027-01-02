package com.chevron.mod.item;

import com.chevron.mod.block.RingPanelBlock;
import com.chevron.mod.block.TransportRingsBlock;
import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import com.chevron.mod.menu.RingMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/** Ring Remote: opens the pairing screen for a nearby ring, or stores a ring glyph address for glyph dialing. */
public final class RingRemoteItem extends Item {
    public RingRemoteItem(Properties properties) {
        super(properties);
    }

    public static String getStoredAddress(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getString("RingAddress");
    }

    public static void setStoredAddress(ItemStack stack, String address) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putString("RingAddress", address == null ? "" : address);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BlockPos ring = RingPanelBlock.nearestRing(level, player.blockPosition(), 16);
            if (ring == null) {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.rings_panel_none"), true);
            } else {
                RingMenu.open(serverPlayer, ring);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockState(pos).getBlock() instanceof TransportRingsBlock)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && context.getPlayer() instanceof ServerPlayer player
                && level.getBlockEntity(pos) instanceof TransportRingsBlockEntity rings) {
            if (context.getPlayer().isShiftKeyDown()) {
                String address = rings.ringAddress();
                setStoredAddress(context.getItemInHand(), address);
                player.displayClientMessage(Component.translatable("message.chevron.rings_remote_stored", address), true);
            } else {
                RingMenu.open(player, pos.immutable());
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.ring_remote", getStoredAddress(stack).isBlank() ? "-" : getStoredAddress(stack))
                .withStyle(ChatFormatting.GRAY));
    }
}
