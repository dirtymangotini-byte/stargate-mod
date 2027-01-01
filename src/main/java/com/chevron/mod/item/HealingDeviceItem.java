package com.chevron.mod.item;

import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Hand-held healing device. Right-click heals the user and nearby living entities, cures
 * poison and wither, and applies regeneration and absorption. A cooldown prevents spam.
 */
public class HealingDeviceItem extends Item {
    private final float healAmount;
    private final int regenTicks;
    private final int cooldownTicks;
    private final double radius;

    public HealingDeviceItem(Properties properties, float healAmount, int regenTicks, int cooldownTicks, double radius) {
        super(properties);
        this.healAmount = healAmount;
        this.regenTicks = regenTicks;
        this.cooldownTicks = cooldownTicks;
        this.radius = radius;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.heal(healAmount);
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(MobEffects.WITHER);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenTicks, 1));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, Math.max(60, regenTicks), 0));
            if (radius > 0.0) {
                for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                        entity -> entity != player && entity.isAlive())) {
                    if (other.getHealth() < other.getMaxHealth()) {
                        other.heal(healAmount * 0.5F);
                    }
                    other.removeEffect(MobEffects.POISON);
                    other.removeEffect(MobEffects.WITHER);
                    other.addEffect(new MobEffectInstance(MobEffects.REGENERATION, Math.max(20, regenTicks / 2), 0));
                }
            }
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.2, player.getZ(), 10, 0.5, 0.5, 0.5, 0.02);
                serverLevel.sendParticles(ParticleTypes.INSTANT_EFFECT, player.getX(), player.getY() + 1.0, player.getZ(), 16, 0.6, 0.7, 0.6, 0.05);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.HEALING.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
            player.getCooldowns().addCooldown(this, cooldownTicks);
            player.swing(hand, true);
        }
        return InteractionResultHolder.success(stack);
    }
}
