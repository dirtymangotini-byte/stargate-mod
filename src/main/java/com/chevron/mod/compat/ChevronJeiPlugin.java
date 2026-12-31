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
 * Optional JEI plugin. When JEI is installed, hovering an item and opening its uses/info
 * page shows the FE costs, buffer sizes and charging rules. JEI is not required.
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
        info(registration, new ItemStack(ModItems.SHIP_HULL.get()), "jei.chevron.ship");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String key) {
        registration.addIngredientInfo(stack, VanillaTypes.ITEM_STACK, Component.translatable(key));
    }

    private ChevronJeiPlugin() {
    }
}
