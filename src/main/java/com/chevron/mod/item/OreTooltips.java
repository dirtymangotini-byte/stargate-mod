package com.chevron.mod.item;

import com.chevron.mod.Chevron;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Adds a required-pickaxe tooltip line to blocks that need a stone, iron or diamond pickaxe. */
@EventBusSubscriber(modid = Chevron.MOD_ID)
public final class OreTooltips {
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        var state = blockItem.getBlock().defaultBlockState();
        String key = null;
        if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
            key = "tooltip.chevron.tool_diamond";
        } else if (state.is(BlockTags.NEEDS_IRON_TOOL)) {
            key = "tooltip.chevron.tool_iron";
        } else if (state.is(BlockTags.NEEDS_STONE_TOOL)) {
            key = "tooltip.chevron.tool_stone";
        }
        if (key != null) {
            event.getToolTip().add(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private OreTooltips() {
    }
}
