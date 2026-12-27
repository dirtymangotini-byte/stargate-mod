package com.chevron.mod.item;

import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Staff weapon. Right-click fires an instant plasma blast up to 24 blocks, damaging the
 * first living target on the line of sight.
 */
public final class StaffWeaponItem extends Item {
    public static final double RANGE = 24.0;
    public static final float DAMAGE = 6.0F;
    public static final int COOLDOWN_TICKS = 14;

    public StaffWeaponItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            WeaponTrace.Result trace = WeaponTrace.trace(player, RANGE);
            if (trace.target() != null) {
                trace.target().hurt(level.damageSources().playerAttack(player), DAMAGE);
                trace.target().igniteForSeconds(2.0F);
            }
            Vec3 start = player.getEyePosition();
            Vec3 direction = player.getLookAngle();
            if (level instanceof ServerLevel serverLevel) {
                for (double d = 0.6; d < trace.distance(); d += 0.4) {
                    Vec3 point = start.add(direction.scale(d));
                    serverLevel.sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.005);
                    if (d < trace.distance() - 1.0) {
                        serverLevel.sendParticles(ParticleTypes.SMOKE, point.x, point.y, point.z, 1, 0.03, 0.03, 0.03, 0.01);
                    }
                }
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, trace.hitPos().x, trace.hitPos().y, trace.hitPos().z, 1, 0.0, 0.0, 0.0, 0.0);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.STAFF_FIRE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            player.swing(hand, true);
        }
        return InteractionResultHolder.success(stack);
    }
}
