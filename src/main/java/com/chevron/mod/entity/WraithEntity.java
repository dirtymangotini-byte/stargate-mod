package com.chevron.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * Wraith warrior. A Pegasus hostile humanoid that attacks players on sight.
 */
public final class WraithEntity extends PathfinderMob {
    public WraithEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        GoauldMobs.addWarriorGoals(this);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            feed(this, living, 2.5F);
        }
        return hit;
    }

    static void feed(LivingEntity feeder, LivingEntity victim, float heal) {
        feeder.heal(heal);
        victim.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0), feeder);
        victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), feeder);
        victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                SoundEvents.GENERIC_DRINK, SoundSource.HOSTILE, 0.7F, 0.7F);
        if (victim.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, victim.getX(), victim.getY() + 1.0, victim.getZ(),
                    6, 0.3, 0.4, 0.3, 0.05);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
