package com.chevron.mod.item;

import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.phys.Vec3;

/**
 * Zat'nik'tel. First shot hurts, second shot stuns, third shot within 8 seconds
 * disintegrates the target.
 */
public final class ZatItem extends Item {
    public static final double RANGE = 14.0;
    public static final int COOLDOWN_TICKS = 12;
    public static final long HIT_WINDOW_TICKS = 160L;
    private static final String HITS_TAG = "chevron_zat_hits";
    private static final String UNTIL_TAG = "chevron_zat_until";

    public ZatItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            WeaponTrace.Result trace = WeaponTrace.trace(player, RANGE);
            if (trace.target() != null) {
                hitTarget(level, player, trace.target());
            }
            Vec3 start = player.getEyePosition();
            Vec3 direction = player.getLookAngle();
            if (level instanceof ServerLevel serverLevel) {
                for (double d = 0.5; d < trace.distance(); d += 0.35) {
                    Vec3 point = start.add(direction.scale(d));
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.0);
                }
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.ZAT_FIRE.get(), SoundSource.PLAYERS, 0.9F, 1.0F + (level.random.nextFloat() - 0.5F) * 0.1F);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            player.swing(hand, true);
        }
        return InteractionResultHolder.success(stack);
    }

    private static void hitTarget(Level level, Player shooter, LivingEntity target) {
        long now = level.getGameTime();
        CompoundTag data = target.getPersistentData();
        int hits = data.getLong(UNTIL_TAG) > now ? data.getInt(HITS_TAG) : 0;
        hits++;
        if (hits >= 3) {
            data.remove(HITS_TAG);
            data.remove(UNTIL_TAG);
            if (target instanceof Player targetPlayer && targetPlayer.isCreative()) {
                targetPlayer.displayClientMessage(Component.translatable("message.chevron.zat_creative"), true);
                return;
            }
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + 0.9, target.getZ(),
                        48, 0.35, 0.7, 0.35, 0.06);
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY() + 0.9, target.getZ(),
                        40, 0.45, 0.8, 0.45, 0.08);
            }
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    ModSounds.ZAT_DISINTEGRATE.get(), SoundSource.PLAYERS, 1.0F, 0.9F);
            target.hurt(level.damageSources().magic(), 1000.0F);
            if (target.isAlive()) {
                target.kill();
            }
            if (target instanceof Player targetPlayer) {
                targetPlayer.displayClientMessage(Component.translatable("message.chevron.zat_disintegrated"), true);
            }
        } else if (hits == 2) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 6));
            target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 4));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 2));
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    ModSounds.ZAT_FIRE.get(), SoundSource.PLAYERS, 1.0F, 0.6F);
            if (target instanceof Player targetPlayer) {
                targetPlayer.displayClientMessage(Component.translatable("message.chevron.zat_stunned"), true);
            } else if (shooter instanceof Player) {
                shooter.displayClientMessage(Component.translatable("message.chevron.zat_stunned_target"), true);
            }
        } else {
            target.hurt(level.damageSources().playerAttack(shooter), 1.0F);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
            if (target instanceof Player targetPlayer) {
                targetPlayer.displayClientMessage(Component.translatable("message.chevron.zat_hit"), true);
            }
        }
        data.putInt(HITS_TAG, hits);
        data.putLong(UNTIL_TAG, now + HIT_WINDOW_TICKS);
    }
}
