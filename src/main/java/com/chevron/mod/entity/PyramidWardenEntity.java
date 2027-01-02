package com.chevron.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Unique Abydos landmark boss. The Pyramid Warden guards the burial chamber and
 * enrages in a second phase, calling two Jaffa adds.
 */
public final class PyramidWardenEntity extends PathfinderMob {
    private int phase;
    private boolean enraged;

    public PyramidWardenEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        GoauldMobs.addJaffaGoals(this);
    }

    public int phase() {
        return phase;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (!enraged && this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth() * 0.5F) {
            enraged = true;
            phase = 1;
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0), this);
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0), this);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.9F, 1.3F);
                serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.0, this.getZ(),
                        20, 0.6, 0.8, 0.6, 0.03);
                for (Player player : serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0))) {
                    player.displayClientMessage(Component.translatable("message.chevron.warden_enraged"), false);
                }
                addAdds(serverLevel, 2);
            }
        }
    }

    private void addAdds(ServerLevel serverLevel, int count) {
        for (int i = 0; i < count; i++) {
            JaffaEntity jaffa = com.chevron.mod.registry.ModEntities.JAFFA.get().create(serverLevel);
            if (jaffa == null) {
                continue;
            }
            jaffa.setPos(this.getX() + (i == 0 ? 2.0 : -2.0), this.getY(), this.getZ() + 2.0);
            jaffa.setPersistenceRequired();
            jaffa.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(jaffa.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null);
            if (this.getTarget() != null) {
                jaffa.setTarget(this.getTarget());
            }
            serverLevel.addFreshEntity(jaffa);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide) {
            ItemEntity drop = new ItemEntity(this.level(), this.getX(), this.getY() + 0.5, this.getZ(),
                    new ItemStack(com.chevron.mod.registry.ModItems.STAR_SHARD.get(), 1));
            drop.setDefaultPickUpDelay();
            this.level().addFreshEntity(drop);
        }
        super.die(source);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
