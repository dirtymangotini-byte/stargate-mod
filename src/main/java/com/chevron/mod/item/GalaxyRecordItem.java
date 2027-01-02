package com.chevron.mod.item;

import com.chevron.mod.network.GalaxyStatePayload;
import com.chevron.mod.world.GalaxyRecordData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Galaxy record book. Use it to read what the player has done across the gate network. */
public final class GalaxyRecordItem extends Item {
    public GalaxyRecordItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel
                && player instanceof ServerPlayer serverPlayer) {
            GalaxyRecordData data = GalaxyRecordData.get(serverLevel);
            PacketDistributor.sendToPlayer(serverPlayer, new GalaxyStatePayload(data.summary(serverPlayer)));
            com.chevron.mod.api.ChevronApiHooks.galaxyRecordRead(serverPlayer);
            serverPlayer.displayClientMessage(Component.translatable("message.chevron.galaxy_record_open"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.chevron.galaxy_record"));
    }
}
