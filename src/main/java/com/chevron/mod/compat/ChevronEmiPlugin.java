package com.chevron.mod.compat;

import com.chevron.mod.Chevron;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModItems;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

import java.util.List;

/**
 * Optional EMI plugin. Adds info pages for Chevron machines and gear when EMI is
 * installed. EMI is not required.
 */
@EmiEntrypoint
public final class ChevronEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        info(registry, "generator", ModBlocks.NAQUADAH_GENERATOR, "jei.chevron.generator");
        info(registry, "reactor", ModBlocks.REACTOR_CONTROLLER, "jei.chevron.reactor");
        info(registry, "zpm", ModItems.ZPM, "jei.chevron.zpm");
        info(registry, "rings", ModBlocks.TRANSPORT_RINGS, "jei.chevron.rings");
        info(registry, "iris", ModBlocks.IRIS_CONTROL, "jei.chevron.iris");
        info(registry, "shield", ModBlocks.CITY_SHIELD_CORE, "jei.chevron.shield");
        info(registry, "gun", ModItems.P90, "jei.chevron.gun");
        info(registry, "ap_magazine", ModItems.P90_AP_MAGAZINE, "jei.chevron.ap_magazine");
        info(registry, "scope", ModItems.GUN_SCOPE, "jei.chevron.gun_scope");
        info(registry, "suppressor", ModItems.GUN_SUPPRESSOR, "jei.chevron.gun_suppressor");
        info(registry, "grenade", ModItems.GRENADE, "jei.chevron.grenade");
        info(registry, "dialing_computer", ModBlocks.DIALING_COMPUTER, "jei.chevron.dialing_computer");
        info(registry, "power_relay", ModBlocks.POWER_RELAY, "jei.chevron.power_relay");
        info(registry, "gate_manual", ModItems.GATE_MANUAL, "jei.chevron.gate_manual");
        info(registry, "address_note", ModItems.ADDRESS_NOTE, "jei.chevron.address_note");
        info(registry, "refined_naquadah", ModItems.REFINED_NAQUADAH, "jei.chevron.refined_naquadah");
        info(registry, "ship", ModItems.SHIP_HULL, "jei.chevron.ship");
    }

    private static void info(EmiRegistry registry, String name, ItemLike item, String key) {
        registry.addRecipe(new EmiInfoRecipe(
                List.of(EmiStack.of(item)),
                List.of(Component.translatable(key)),
                ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "emi_info/" + name)));
    }

    private ChevronEmiPlugin() {
    }
}
