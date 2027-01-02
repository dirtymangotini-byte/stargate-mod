package com.chevron.mod.item;

import com.chevron.mod.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

/** Set bonus for the naquadah and trinium armour tier. */
public final class ArmorSetBonus {
    public static boolean hasFullSet(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.NAQUADAH_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.NAQUADAH_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.NAQUADAH_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.NAQUADAH_BOOTS.get());
    }

    /** Gives fire resistance while the full set is worn. Call on the server. */
    public static boolean tick(Player player) {
        if (player == null || player.level().isClientSide || !hasFullSet(player)) {
            return false;
        }
        MobEffectInstance current = player.getEffect(MobEffects.FIRE_RESISTANCE);
        if (current == null || current.getDuration() < 20) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, true));
        }
        return true;
    }

    private ArmorSetBonus() {
    }
}
