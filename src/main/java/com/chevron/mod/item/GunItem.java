package com.chevron.mod.item;

import com.chevron.mod.entity.BulletEntity;
import com.chevron.mod.entity.GunAmmo;
import com.chevron.mod.registry.ModItems;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

/**
 * Automatic-style firearm item. Each use fires one bullet projectile and uses one round
 * from the gun's magazine. Press R to reload from a matching magazine item.
 * Sneak + right-click with a Gun Scope or Gun Suppressor in the other hand attaches it.
 *
 * The fire cooldown, spread, muzzle particle and projectile launch pattern are
 * adapted from Bren-Reforged Unofficial (MIT, Copyright (c) 2026 QmkrAcel),
 * GunItem.java and GunWithMagItem.java:
 * https://github.com/QmkrAcel/Bren-Reforged-NeoForge-1.21.1
 * See CREDITS.md.
 */
public final class GunItem extends Item {
    public static final String ROUNDS_TAG = "Rounds";
    public static final String SCOPE_TAG = "Scope";
    public static final String SUPPRESSOR_TAG = "Suppressor";
    public static final float AP_DAMAGE_BONUS = 1.5F;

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

    public static boolean hasScope(ItemStack gun) {
        return gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(SCOPE_TAG);
    }

    public static boolean hasSuppressor(ItemStack gun) {
        return gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(SUPPRESSOR_TAG);
    }

    public static boolean attach(ItemStack gun, ItemStack attachment, Player player) {
        if (attachment.is(ModItems.GUN_SCOPE.get())) {
            if (hasScope(gun)) {
                player.displayClientMessage(Component.translatable("message.chevron.gun_attachment_present"), true);
                return false;
            }
            CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> tag.putBoolean(SCOPE_TAG, true));
        } else if (attachment.is(ModItems.GUN_SUPPRESSOR.get())) {
            if (hasSuppressor(gun)) {
                player.displayClientMessage(Component.translatable("message.chevron.gun_attachment_present"), true);
                return false;
            }
            CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> tag.putBoolean(SUPPRESSOR_TAG, true));
        } else {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            attachment.shrink(1);
        }
        player.displayClientMessage(Component.translatable("message.chevron.gun_attachment_added"), true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.6F, 1.2F);
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (player.isShiftKeyDown() && (other.is(ModItems.GUN_SCOPE.get()) || other.is(ModItems.GUN_SUPPRESSOR.get()))) {
                attach(stack, other, player);
                return InteractionResultHolder.success(stack);
            }
            if (GunAmmo.getRounds(stack) <= 0) {
                player.displayClientMessage(Component.translatable("message.chevron.gun_empty"), true);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        net.minecraft.sounds.SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6F, 1.4F);
                return InteractionResultHolder.fail(stack);
            }
            GunAmmo.consumeRound(stack);
            boolean scoped = hasScope(stack);
            boolean suppressed = hasSuppressor(stack);
            boolean ap = GunAmmo.isArmorPiercing(stack);
            float shotSpread = scoped ? spread * 0.5F : spread;
            Vec3 direction = player.getLookAngle();
            direction = direction.add(
                    (level.random.nextDouble() - 0.5) * shotSpread * 2.0,
                    (level.random.nextDouble() - 0.5) * shotSpread * 2.0,
                    (level.random.nextDouble() - 0.5) * shotSpread * 2.0).normalize();
            float shotDamage = ap ? damage + AP_DAMAGE_BONUS : damage;
            BulletEntity bullet = BulletEntity.create(level, player, direction, shotDamage, bulletSpeed, 45);
            level.addFreshEntity(bullet);
            if (level instanceof ServerLevel serverLevel) {
                Vec3 muzzle = player.getEyePosition().add(player.getLookAngle().scale(0.7)).add(0.0, -0.22, 0.0);
                serverLevel.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 12, 0.08, 0.08, 0.08, 0.01);
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 8, 0.07, 0.07, 0.07, 0.01);
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, muzzle.x, muzzle.y, muzzle.z, 6, 0.06, 0.06, 0.06, 0.01);
                if (!suppressed) {
                    serverLevel.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 10, 0.06, 0.06, 0.06, 0.01);
                }
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    fireSound.get(), SoundSource.PLAYERS, suppressed ? 0.35F : 1.0F, suppressed ? 1.15F : 1.0F);
            int taczInterval = com.chevron.mod.compat.TaczCompat.fireIntervalTicks(stack);
            player.getCooldowns().addCooldown(this, taczInterval > 0 ? taczInterval : cooldownTicks);
            // No hand swing: the gun stays up in first person while the muzzle flash plays.
        }
        return InteractionResultHolder.success(stack);
    }

    /** True when TaCZ is installed and provides a gun definition for this stack. */
    public boolean usesTacz(ItemStack stack) {
        return com.chevron.mod.compat.TaczCompat.fireIntervalTicks(stack) > 0;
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
        tooltip.add(Component.translatable("tooltip.chevron.gun_ammo_type",
                Component.translatable(GunAmmo.isArmorPiercing(stack)
                        ? "tooltip.chevron.ammo_ap" : "tooltip.chevron.ammo_standard")).withStyle(ChatFormatting.YELLOW));
        StringBuilder attachments = new StringBuilder();
        if (hasScope(stack)) {
            attachments.append(Component.translatable("tooltip.chevron.attachment_scope").getString());
        }
        if (hasSuppressor(stack)) {
            if (attachments.length() > 0) {
                attachments.append(", ");
            }
            attachments.append(Component.translatable("tooltip.chevron.attachment_suppressor").getString());
        }
        tooltip.add(Component.translatable("tooltip.chevron.gun_attachments",
                attachments.length() == 0 ? Component.translatable("tooltip.chevron.gun_no_attachments").getString() : attachments.toString())
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.chevron.gun_reload_key").withStyle(ChatFormatting.DARK_GRAY));
    }
}
