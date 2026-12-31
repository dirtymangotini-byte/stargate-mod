package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.block.entity.CityShieldBlockEntity;
import com.chevron.mod.block.entity.IrisControlBlockEntity;
import com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity;
import com.chevron.mod.block.entity.ReactorControllerBlockEntity;
import com.chevron.mod.block.entity.TransportRingsBlockEntity;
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
            bufferedMachine(tooltip, TransportRingsBlockEntity.FE_CAPACITY, "tooltip.chevron.rings_fe_cost",
                    TransportRingsBlockEntity.TELEPORT_FE_COST);
        } else if (stack.is(ModBlocks.IRIS_CONTROL.get().asItem())) {
            bufferedMachine(tooltip, IrisControlBlockEntity.FE_CAPACITY, "tooltip.chevron.iris_fe_cost",
                    IrisControlBlockEntity.IRIS_FE_COST);
        } else if (stack.is(ModBlocks.CITY_SHIELD_CORE.get().asItem())) {
            bufferedMachine(tooltip, CityShieldBlockEntity.FE_CAPACITY, "tooltip.chevron.shield_fe_cost",
                    CityShieldBlockEntity.RAISE_FE_COST, CityShieldBlockEntity.DRAIN_FE_PER_SECOND);
        } else if (stack.is(ModBlocks.NAQUADAH_GENERATOR.get().asItem())) {
            fe(tooltip, "tooltip.chevron.generator_fe",
                    NaquadahGeneratorBlockEntity.FE_PER_TICK, NaquadahGeneratorBlockEntity.ENERGY_CAPACITY);
        } else if (stack.is(ModBlocks.REACTOR_CONTROLLER.get().asItem())) {
            fe(tooltip, "tooltip.chevron.reactor_fe",
                    ReactorControllerBlockEntity.FE_PER_TICK, ReactorControllerBlockEntity.ENERGY_CAPACITY);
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
