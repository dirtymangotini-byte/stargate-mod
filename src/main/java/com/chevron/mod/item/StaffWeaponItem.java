package com.chevron.mod.item;

import com.chevron.mod.entity.BulletEntity;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Staff weapon. Right-click fires a fast plasma bolt that damages and sets the first
 * living target on the line of sight on fire.
 */
public final class StaffWeaponItem extends Item {
    public static final double RANGE = 24.0;
    public static final float DAMAGE = 6.0F;
    public static final float BOLT_SPEED = 2.8F;
    public static final int COOLDOWN_TICKS = 14;

    public StaffWeaponItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            BulletEntity bolt = BulletEntity.create(level, player, player.getLookAngle(), DAMAGE, BOLT_SPEED, 70);
            bolt.setIgniteSeconds(2);
            level.addFreshEntity(bolt);
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                net.minecraft.world.phys.Vec3 muzzle = player.getEyePosition()
                        .add(player.getLookAngle().scale(1.0)).add(0.0, -0.15, 0.0);
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,
                        muzzle.x, muzzle.y, muzzle.z, 12, 0.06, 0.06, 0.06, 0.01);
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                        muzzle.x, muzzle.y, muzzle.z, 8, 0.07, 0.07, 0.07, 0.01);
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        muzzle.x, muzzle.y, muzzle.z, 6, 0.06, 0.06, 0.06, 0.01);
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,
                        muzzle.x, muzzle.y, muzzle.z, 10, 0.08, 0.08, 0.08, 0.01);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.STAFF_FIRE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            player.swing(hand, true);
        }
        return InteractionResultHolder.success(stack);
    }
}
