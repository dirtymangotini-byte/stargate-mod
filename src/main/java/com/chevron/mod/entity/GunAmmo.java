package com.chevron.mod.entity;

import com.chevron.mod.item.GunItem;
import com.chevron.mod.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

/**
 * Ammo helpers shared by the P90 and MP5. Rounds live in the gun's NBT; one magazine
 * item refills the gun to its full magazine size.
 */
public final class GunAmmo {
    public static final int P90_MAGAZINE = 30;
    public static final int MP5_MAGAZINE = 30;

    public static boolean needsAmmo(ItemStack gun) {
        return gun.is(ModItems.P90.get()) || gun.is(ModItems.MP5.get());
    }

    public static int magazineSize(ItemStack gun) {
        return gun.is(ModItems.MP5.get()) ? MP5_MAGAZINE : P90_MAGAZINE;
    }

    public static ItemStack magazineItemFor(ItemStack gun) {
        if (gun.is(ModItems.MP5.get())) {
            return new ItemStack(ModItems.MP5_MAGAZINE.get());
        }
        return new ItemStack(ModItems.P90_MAGAZINE.get());
    }

    public static int getRounds(ItemStack gun) {
        return gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(GunItem.ROUNDS_TAG);
    }

    public static void setRounds(ItemStack gun, int rounds) {
        int value = Math.max(0, Math.min(magazineSize(gun), rounds));
        CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> tag.putInt(GunItem.ROUNDS_TAG, value));
    }

    public static boolean consumeRound(ItemStack gun) {
        int rounds = getRounds(gun);
        if (rounds <= 0) {
            return false;
        }
        setRounds(gun, rounds - 1);
        return true;
    }

    /**
     * Reloads the gun from the first matching magazine stack in the list.
     * Returns true when one magazine was used.
     */
    public static boolean reloadFrom(ItemStack gun, List<ItemStack> stacks) {
        if (!needsAmmo(gun) || getRounds(gun) >= magazineSize(gun)) {
            return false;
        }
        for (ItemStack stack : stacks) {
            if (stack.is(ModItems.P90_MAGAZINE.get()) && gun.is(ModItems.P90.get())
                    || stack.is(ModItems.MP5_MAGAZINE.get()) && gun.is(ModItems.MP5.get())) {
                stack.shrink(1);
                setRounds(gun, magazineSize(gun));
                return true;
            }
        }
        return false;
    }

    private GunAmmo() {
    }
}
