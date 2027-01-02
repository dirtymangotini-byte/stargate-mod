package com.chevron.mod.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Medical kit. Heals 8 health, clears poison and wither, and has four uses. */
public final class MedicalKitItem extends Item {
    public MedicalKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean hurt = player.getHealth() < player.getMaxHealth();
            boolean poisoned = player.hasEffect(MobEffects.POISON) || player.hasEffect(MobEffects.WITHER);
            if (!hurt && !poisoned) {
                player.displayClientMessage(Component.translatable("message.chevron.medical_kit_full"), true);
                return InteractionResultHolder.fail(stack);
            }
            float before = player.getHealth();
            player.heal(8.0F);
            for (var effect : new java.util.ArrayList<>(player.getActiveEffects())) {
                if (effect.getEffect() == MobEffects.POISON || effect.getEffect() == MobEffects.WITHER) {
                    player.removeEffect(effect.getEffect());
                }
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.0F);
            player.displayClientMessage(Component.translatable("message.chevron.medical_kit_used",
                    Math.round(player.getHealth() - before)), true);
            player.getCooldowns().addCooldown(this, 60);
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }
        return InteractionResultHolder.success(stack);
    }
}
