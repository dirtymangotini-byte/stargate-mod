package com.chevron.mod.compat;

import com.chevron.mod.Chevron;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Optional JEI plugin. When JEI is installed, opening the info page of a Chevron item shows
 * the FE costs, buffer sizes, crafting rules and commands. JEI is not required.
 */
@JeiPlugin
public final class ChevronJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        info(registration, new ItemStack(ModBlocks.NAQUADAH_GENERATOR.get()), "jei.chevron.generator");
        info(registration, new ItemStack(ModBlocks.REACTOR_CONTROLLER.get()), "jei.chevron.reactor");
        info(registration, new ItemStack(ModItems.ZPM.get()), "jei.chevron.zpm");
        info(registration, new ItemStack(ModBlocks.TRANSPORT_RINGS.get()), "jei.chevron.rings");
        info(registration, new ItemStack(ModBlocks.IRIS_CONTROL.get()), "jei.chevron.iris");
        info(registration, new ItemStack(ModBlocks.CITY_SHIELD_CORE.get()), "jei.chevron.shield");
        info(registration, new ItemStack(ModItems.P90.get()), "jei.chevron.gun");
        info(registration, new ItemStack(ModItems.P90_MAGAZINE.get()), "jei.chevron.magazine");
        info(registration, new ItemStack(ModItems.MP5_MAGAZINE.get()), "jei.chevron.magazine");
        info(registration, new ItemStack(ModItems.P90_AP_MAGAZINE.get()), "jei.chevron.ap_magazine");
        info(registration, new ItemStack(ModItems.MP5_AP_MAGAZINE.get()), "jei.chevron.ap_magazine");
        info(registration, new ItemStack(ModItems.GUN_SCOPE.get()), "jei.chevron.gun_scope");
        info(registration, new ItemStack(ModItems.GUN_SUPPRESSOR.get()), "jei.chevron.gun_suppressor");
        info(registration, new ItemStack(ModItems.GRENADE.get()), "jei.chevron.grenade");
        info(registration, new ItemStack(ModBlocks.DIALING_COMPUTER.get()), "jei.chevron.dialing_computer");
        info(registration, new ItemStack(ModBlocks.POWER_RELAY.get()), "jei.chevron.power_relay");
        info(registration, new ItemStack(ModItems.GATE_MANUAL.get()), "jei.chevron.gate_manual");
        info(registration, new ItemStack(ModItems.ADDRESS_NOTE.get()), "jei.chevron.address_note");
        info(registration, new ItemStack(ModItems.REFINED_NAQUADAH.get()), "jei.chevron.refined_naquadah");
        info(registration, new ItemStack(ModItems.SHIP_HULL.get()), "jei.chevron.ship");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String key) {
        registration.addIngredientInfo(stack, VanillaTypes.ITEM_STACK, Component.translatable(key));
    }

    private ChevronJeiPlugin() {
    }
}
