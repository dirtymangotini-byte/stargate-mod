package com.chevron.mod.block.entity;

import com.chevron.mod.block.CityShieldCoreBlock;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Ticks the Atlantis city shield zone. Active shields hurt hostile mobs within 24 blocks
 * and give players damage resistance.
 */
public final class CityShieldBlockEntity extends BlockEntity {
    public static final double SHIELD_RADIUS = 24.0;

    public CityShieldBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CITY_SHIELD_CORE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CityShieldBlockEntity shield) {
        if (level.isClientSide || !state.getValue(CityShieldCoreBlock.ACTIVE)) {
            return;
        }
        if (level.getGameTime() % 20L != 0L) {
            return;
        }
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        AABB area = new AABB(pos).inflate(SHIELD_RADIUS);
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
            if (living instanceof Enemy) {
                living.hurt(server.damageSources().magic(), 2.0F);
            } else if (living instanceof ServerPlayer player) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false, false));
            }
        }
        server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                10, 5.0, 0.5, 5.0, 0.0);
    }
}
