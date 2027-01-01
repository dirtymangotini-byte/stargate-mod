package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

/**
 * Adds FE cost and buffer lines to Chevron item tooltips so players can read the
 * power rules in game without trying an action first.
 */
@EventBusSubscriber(modid = Chevron.MOD_ID, value = Dist.CLIENT)
public final class FeTooltips {
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();
        if (stack.is(ModBlocks.TRANSPORT_RINGS.get().asItem())) {
            bufferedMachine(tooltip, com.chevron.mod.ChevronConfig.RINGS_CAPACITY.get(), "tooltip.chevron.rings_fe_cost",
                    com.chevron.mod.ChevronConfig.RINGS_TELEPORT_COST.get());
        } else if (stack.is(ModBlocks.IRIS_CONTROL.get().asItem())) {
            bufferedMachine(tooltip, com.chevron.mod.ChevronConfig.IRIS_CAPACITY.get(), "tooltip.chevron.iris_fe_cost",
                    com.chevron.mod.ChevronConfig.IRIS_MOVE_COST.get());
        } else if (stack.is(ModBlocks.CITY_SHIELD_CORE.get().asItem())) {
            bufferedMachine(tooltip, com.chevron.mod.ChevronConfig.SHIELD_CAPACITY.get(), "tooltip.chevron.shield_fe_cost",
                    com.chevron.mod.ChevronConfig.SHIELD_RAISE_COST.get(), com.chevron.mod.ChevronConfig.SHIELD_DRAIN_PER_SECOND.get());
        } else if (stack.is(ModBlocks.NAQUADAH_GENERATOR.get().asItem())) {
            fe(tooltip, "tooltip.chevron.generator_fe",
                    com.chevron.mod.ChevronConfig.GENERATOR_FE_PER_TICK.get(), com.chevron.mod.ChevronConfig.GENERATOR_CAPACITY.get());
        } else if (stack.is(ModBlocks.REACTOR_CONTROLLER.get().asItem())) {
            fe(tooltip, "tooltip.chevron.reactor_fe",
                    com.chevron.mod.ChevronConfig.REACTOR_FE_PER_TICK.get(), com.chevron.mod.ChevronConfig.REACTOR_CAPACITY.get());
        } else if (stack.is(ModBlocks.DIALING_COMPUTER.get().asItem())) {
            fe(tooltip, "tooltip.chevron.fe_buffer", com.chevron.mod.ChevronConfig.RELAY_CAPACITY.get());
            fe(tooltip, "tooltip.chevron.fe_charge_source");
            fe(tooltip, "tooltip.chevron.dialing_computer_fe_cost", com.chevron.mod.ChevronConfig.COMPUTER_DIAL_COST.get());
        } else if (stack.is(ModBlocks.POWER_RELAY.get().asItem())) {
            fe(tooltip, "tooltip.chevron.fe_buffer", com.chevron.mod.ChevronConfig.RELAY_CAPACITY.get());
            fe(tooltip, "tooltip.chevron.power_relay_transfer", com.chevron.mod.ChevronConfig.RELAY_TRANSFER.get());
        }
    }

    private static void bufferedMachine(List<Component> tooltip, int capacity, String costKey, Object... costArgs) {
        fe(tooltip, "tooltip.chevron.fe_buffer", capacity);
        fe(tooltip, "tooltip.chevron.fe_charge_source");
        fe(tooltip, costKey, costArgs);
    }

    private static void fe(List<Component> tooltip, String key, Object... args) {
        tooltip.add(Component.translatable(key, args).withStyle(ChatFormatting.GRAY));
    }

    private FeTooltips() {
    }
}
