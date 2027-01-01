package com.chevron.mod.entity;

import com.chevron.mod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Wraith Queen. A stronger Pegasus hostile humanoid that attacks players on sight and
 * calls for hive reinforcements when badly hurt.
 */
public final class WraithQueenEntity extends PathfinderMob {
    private boolean enraged;

    public WraithQueenEntity(EntityType<? extends PathfinderMob> type, Level level) {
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
            WraithEntity.feed(this, living, 3.0F);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (!enraged && getHealth() > 0.0F && getHealth() < getMaxHealth() * 0.5F) {
            enraged = true;
            enrage((ServerLevel) this.level());
        }
    }

    private void enrage(ServerLevel serverLevel) {
        addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0));
        serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.2F);
        serverLevel.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.2, getZ(), 24, 0.7, 0.8, 0.7, 0.03);
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, getBoundingBox().inflate(24.0))) {
            player.displayClientMessage(Component.translatable("message.chevron.wraith_queen_enraged"), false);
        }
        for (int i = 0; i < 2; i++) {
            WraithEntity wraith = ModEntities.WRAITH.get().create(serverLevel);
            if (wraith == null) {
                continue;
            }
            BlockPos pos = blockPosition().offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            wraith.setPos(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5);
            wraith.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
            serverLevel.addFreshEntity(wraith);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Enraged", enraged);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        enraged = tag.getBoolean("Enraged");
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
