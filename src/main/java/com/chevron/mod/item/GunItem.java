package com.chevron.mod.item;

import com.chevron.mod.entity.BulletEntity;
import com.chevron.mod.entity.GunAmmo;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

/**
 * Automatic-style firearm item. Each use fires one bullet projectile and uses one round
 * from the gun's magazine. Press R to reload from a matching magazine item.
 *
 * The fire cooldown, spread, muzzle particle and projectile launch pattern are
 * adapted from Bren-Reforged Unofficial (MIT, Copyright (c) 2026 QmkrAcel),
 * GunItem.java and GunWithMagItem.java:
 * https://github.com/QmkrAcel/Bren-Reforged-NeoForge-1.21.1
 * See CREDITS.md.
 */
public final class GunItem extends Item {
    public static final String ROUNDS_TAG = "Rounds";

    private final float damage;
    private final float bulletSpeed;
    private final float spread;
    private final int cooldownTicks;
    private final DeferredHolder<SoundEvent, SoundEvent> fireSound;

    public GunItem(Properties properties, float damage, float bulletSpeed, float spread,
                   int cooldownTicks, DeferredHolder<SoundEvent, SoundEvent> fireSound) {
        super(properties);
        this.damage = damage;
        this.bulletSpeed = bulletSpeed;
        this.spread = spread;
        this.cooldownTicks = cooldownTicks;
        this.fireSound = fireSound;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (GunAmmo.getRounds(stack) <= 0) {
                player.displayClientMessage(Component.translatable("message.chevron.gun_empty"), true);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        net.minecraft.sounds.SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6F, 1.4F);
                return InteractionResultHolder.fail(stack);
            }
            GunAmmo.consumeRound(stack);
            Vec3 direction = player.getLookAngle();
            direction = direction.add(
                    (level.random.nextDouble() - 0.5) * spread * 2.0,
                    (level.random.nextDouble() - 0.5) * spread * 2.0,
                    (level.random.nextDouble() - 0.5) * spread * 2.0).normalize();
            BulletEntity bullet = BulletEntity.create(level, player, direction, damage, bulletSpeed, 45);
            level.addFreshEntity(bullet);
            if (level instanceof ServerLevel serverLevel) {
                Vec3 muzzle = player.getEyePosition().add(player.getLookAngle().scale(0.9)).add(0.0, -0.12, 0.0);
                serverLevel.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 4, 0.04, 0.04, 0.04, 0.01);
                serverLevel.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 2, 0.02, 0.02, 0.02, 0.005);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    fireSound.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(this, cooldownTicks);
            player.swing(hand, true);
        }
        return InteractionResultHolder.success(stack);
    }

    /**
     * Reloads the player's held gun from a matching magazine in their inventory.
     */
    public static boolean reload(ServerPlayer player) {
        ItemStack gun = player.getMainHandItem();
        if (!GunAmmo.needsAmmo(gun)) {
            gun = player.getOffhandItem();
        }
        if (!GunAmmo.needsAmmo(gun)) {
            player.displayClientMessage(Component.translatable("message.chevron.gun_not_held"), true);
            return false;
        }
        if (GunAmmo.getRounds(gun) >= GunAmmo.magazineSize(gun)) {
            player.displayClientMessage(Component.translatable("message.chevron.gun_full",
                    GunAmmo.getRounds(gun), GunAmmo.magazineSize(gun)), true);
            return false;
        }
        if (!GunAmmo.reloadFrom(gun, player.getInventory().items)) {
            player.displayClientMessage(Component.translatable("message.chevron.gun_no_ammo"), true);
            return false;
        }
        player.displayClientMessage(Component.translatable("message.chevron.gun_reloaded",
                GunAmmo.getRounds(gun), GunAmmo.magazineSize(gun)), true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.5F, 1.6F);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.gun_stats", String.format("%.1f", damage))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.chevron.gun_rounds",
                GunAmmo.getRounds(stack), GunAmmo.magazineSize(stack)).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.chevron.gun_reload_key").withStyle(ChatFormatting.DARK_GRAY));
    }
}
