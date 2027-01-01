package com.chevron.mod.entity;

import com.chevron.mod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/**
 * Replicator bug. A fast hostile machine that attacks players on sight and can split
 * into a small swarm when destroyed.
 */
public final class ReplicatorEntity extends PathfinderMob {
    public ReplicatorEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        GoauldMobs.addWarriorGoals(this);
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            int nearby = serverLevel.getEntitiesOfClass(ReplicatorEntity.class, this.getBoundingBox().inflate(16.0)).size();
            if (nearby < 8 && this.random.nextFloat() < 0.35F) {
                int count = 1 + this.random.nextInt(2);
                for (int i = 0; i < count; i++) {
                    ReplicatorEntity child = ModEntities.REPLICATOR.get().create(serverLevel);
                    if (child == null) {
                        continue;
                    }
                    BlockPos pos = blockPosition().offset(this.random.nextInt(3) - 1, 0, this.random.nextInt(3) - 1);
                    child.setPos(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5);
                    child.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
                    serverLevel.addFreshEntity(child);
                }
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.SILVERFISH_HURT, SoundSource.HOSTILE, 0.9F, 1.3F);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.4, getZ(), 12, 0.4, 0.3, 0.4, 0.05);
                serverLevel.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.4, getZ(), 8, 0.4, 0.3, 0.4, 0.1);
            }
        }
        super.die(source);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
