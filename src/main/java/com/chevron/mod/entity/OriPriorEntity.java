package com.chevron.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Ori Prior. A robed hostile humanoid from Celestis that attacks players on sight with
 * fire bolts and a weakening aura.
 */
public final class OriPriorEntity extends PathfinderMob {
    public OriPriorEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        GoauldMobs.addWarriorGoals(this);
        this.goalSelector.addGoal(1, new RangedBlastGoal(this, 20.0, 50, 25,
                SoundEvents.EVOKER_CAST_SPELL, 1.0F, 0.8F));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0), this);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.tickCount % 80 != 0) {
            return;
        }
        for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(8.0),
                p -> p.isAlive() && p.getHealth() < p.getMaxHealth() * 0.5F)) {
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), this);
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), this);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.0, player.getZ(),
                        10, 0.4, 0.5, 0.4, 0.02);
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
