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
 * Chulak landmark arena boss. It has three phases with adds:
 * phase 1 (above 66% health), phase 2 (below 66%, two Jaffa adds) and
 * phase 3 (below 33%, three Jaffa adds and stronger attacks).
 */
public final class ArenaBossEntity extends PathfinderMob {
    private int phase = 1;

    public ArenaBossEntity(EntityType<? extends PathfinderMob> type, Level level) {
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
        float ratio = this.getHealth() / this.getMaxHealth();
        int wanted = ratio > 0.66F ? 1 : ratio > 0.33F ? 2 : 3;
        if (wanted > phase) {
            phase = wanted;
            if (this.level() instanceof ServerLevel serverLevel) {
                enterPhase(serverLevel, phase);
            }
        }
    }

    private void enterPhase(ServerLevel serverLevel, int newPhase) {
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                newPhase == 3 ? SoundEvents.WITHER_SPAWN : SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.0F, 1.1F);
        serverLevel.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 1.0, this.getZ(),
                24, 0.8, 0.8, 0.8, 0.03);
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, newPhase - 1), this);
        if (newPhase == 3) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1), this);
        }
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0))) {
            player.displayClientMessage(Component.translatable("message.chevron.arena_phase", newPhase), false);
        }
        addAdds(serverLevel, newPhase == 2 ? 2 : 3);
    }

    private void addAdds(ServerLevel serverLevel, int count) {
        for (int i = 0; i < count; i++) {
            JaffaEntity jaffa = com.chevron.mod.registry.ModEntities.JAFFA.get().create(serverLevel);
            if (jaffa == null) {
                continue;
            }
            double angle = (Math.PI * 2.0 / count) * i;
            jaffa.setPos(this.getX() + Math.cos(angle) * 3.0, this.getY(), this.getZ() + Math.sin(angle) * 3.0);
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
            ItemEntity fragment = new ItemEntity(this.level(), this.getX(), this.getY() + 0.5, this.getZ(),
                    new ItemStack(com.chevron.mod.registry.ModItems.ADDRESS_FRAGMENT_THREE.get(), 1));
            fragment.setDefaultPickUpDelay();
            this.level().addFreshEntity(fragment);
        }
        super.die(source);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
