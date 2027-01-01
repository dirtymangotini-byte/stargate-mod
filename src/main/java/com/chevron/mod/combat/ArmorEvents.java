package com.chevron.mod.combat;

import com.chevron.mod.Chevron;
import com.chevron.mod.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** SGC armour set bonus: wearing all four pieces cuts damage by 20% and adds a small speed boost. */
@EventBusSubscriber(modid = Chevron.MOD_ID)
public final class ArmorEvents {
    public static boolean wearingFullSet(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SGC_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.SGC_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.SGC_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.SGC_BOOTS.get());
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof Player player && wearingFullSet(player)) {
            event.setNewDamage(event.getNewDamage() * 0.8F);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        if (player.tickCount % 20 == 0 && wearingFullSet(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 0, true, false, false));
        }
    }

    private ArmorEvents() {
    }
}
