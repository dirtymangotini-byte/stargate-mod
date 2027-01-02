package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Chevron.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SGC = ARMOR_MATERIALS.register("sgc", () -> {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.HELMET, 3);
        defense.put(ArmorItem.Type.CHESTPLATE, 8);
        defense.put(ArmorItem.Type.LEGGINGS, 6);
        defense.put(ArmorItem.Type.BOOTS, 3);
        defense.put(ArmorItem.Type.BODY, 8);
        return new ArmorMaterial(defense, 14, SoundEvents.ARMOR_EQUIP_IRON,
                () -> Ingredient.of(ModItems.TRINIUM_INGOT.get()),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "sgc"))),
                2.0F, 0.05F);
    });

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NAQUADAH = ARMOR_MATERIALS.register("naquadah", () -> {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.HELMET, 3);
        defense.put(ArmorItem.Type.CHESTPLATE, 8);
        defense.put(ArmorItem.Type.LEGGINGS, 6);
        defense.put(ArmorItem.Type.BOOTS, 3);
        defense.put(ArmorItem.Type.BODY, 8);
        return new ArmorMaterial(defense, 22, SoundEvents.ARMOR_EQUIP_NETHERITE,
                () -> Ingredient.of(ModItems.NAQUADAH_INGOT.get()),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "naquadah"))),
                3.0F, 0.1F);
    });

    private ModArmorMaterials() {
    }
}
