package com.chevron.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.phys.Vec3;

/**
 * A simple ranged attack goal. The mob charges for a few ticks, then fires a SmallFireball
 * at its current target. The goal uses no movement flags, so melee goals still run.
 */
public final class RangedBlastGoal extends Goal {
    private final Mob mob;
    private final double range;
    private final int cooldownTicks;
    private final int chargeTicks;
    private final SoundEvent sound;
    private final float volume;
    private final float pitch;
    private int cooldown;
    private int charge;
    private boolean charging;

    public RangedBlastGoal(Mob mob, double range, int cooldownTicks, int chargeTicks,
                           SoundEvent sound, float volume, float pitch) {
        this.mob = mob;
        this.range = range;
        this.cooldownTicks = cooldownTicks;
        this.chargeTicks = chargeTicks;
        this.sound = sound;
        this.volume = volume;
        this.pitch = pitch;
    }

    @Override
    public boolean canUse() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        LivingEntity target = mob.getTarget();
        return target != null && target.isAlive()
                && mob.distanceToSqr(target) <= range * range
                && mob.getSensing().hasLineOfSight(target);
    }

    @Override
    public void start() {
        charging = true;
        charge = chargeTicks;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = mob.getTarget();
        return charging && target != null && target.isAlive()
                && mob.distanceToSqr(target) <= (range + 2.0) * (range + 2.0);
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null) {
            return;
        }
        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        charge--;
        if (charge <= 0) {
            fire(target);
            charging = false;
            cooldown = cooldownTicks;
        }
    }

    @Override
    public void stop() {
        charging = false;
    }

    private void fire(LivingEntity target) {
        Vec3 from = mob.getEyePosition();
        Vec3 to = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
        Vec3 dir = to.subtract(from).normalize();
        SmallFireball ball = new SmallFireball(mob.level(), mob, dir.scale(1.25));
        ball.setPos(from.x, from.y - 0.1, from.z);
        mob.level().addFreshEntity(ball);
        mob.playSound(sound, volume, pitch);
        if (mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FLAME, from.x, from.y, from.z, 5, 0.08, 0.08, 0.08, 0.01);
            serverLevel.sendParticles(ParticleTypes.SMOKE, from.x, from.y, from.z, 3, 0.08, 0.08, 0.08, 0.01);
        }
    }
}
