package com.chevron.mod.entity;

import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Asgard. A peaceful, small grey humanoid alien that wanders and looks at players.
 * When attacked it blinds and slows the attacker, then beams a short way away.
 */
public final class AsgardEntity extends PathfinderMob {
    private int defenceCooldown;

    public AsgardEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.defenceCooldown > 0) {
            this.defenceCooldown--;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide && this.defenceCooldown <= 0 && this.isAlive()) {
            Entity attacker = source.getEntity();
            if (attacker instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2), this);
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0), this);
            }
            this.defenceCooldown = 100;
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    ModSounds.ASGARD_BEAM.get(), SoundSource.NEUTRAL, 0.8F, 1.3F);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.8, this.getZ(),
                        20, 0.4, 0.6, 0.4, 0.04);
                for (int attempt = 0; attempt < 8; attempt++) {
                    double nx = this.getX() + (this.random.nextDouble() - 0.5) * 10.0;
                    double nz = this.getZ() + (this.random.nextDouble() - 0.5) * 10.0;
                    double ny = serverLevel.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            (int) Math.floor(nx), (int) Math.floor(nz));
                    if (Math.abs(ny - this.getY()) <= 5.0 && serverLevel.noCollision(this,
                            this.getBoundingBox().move(nx - this.getX(), ny - this.getY(), nz - this.getZ()))) {
                        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.8, this.getZ(),
                                12, 0.3, 0.5, 0.3, 0.03);
                        this.teleportTo(nx, ny, nz);
                        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.8, this.getZ(),
                                12, 0.3, 0.5, 0.3, 0.03);
                        break;
                    }
                }
            }
        }
        return hurt;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
