package com.chevron.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Small fast projectile fired by the P90, MP5, staff weapon and ships.
 *
 * Movement, drag and hit handling are adapted from Bren-Reforged Unofficial
 * (MIT, Copyright (c) 2026 QmkrAcel), BulletEntity.java:
 * https://github.com/QmkrAcel/Bren-Reforged-NeoForge-1.21.1/blob/main/src/main/java/committee/nova/mods/bren/common/entity/BulletEntity.java
 * See CREDITS.md.
 */
public final class BulletEntity extends Projectile {
    private float damage = 4.0F;
    private int lifespan = 45;
    private int igniteSeconds = 0;

    public BulletEntity(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static BulletEntity create(Level level, LivingEntity owner, Vec3 direction, float damage, float speed, int lifespan) {
        BulletEntity bullet = new BulletEntity(com.chevron.mod.registry.ModEntities.BULLET.get(), level);
        Vec3 start = owner.getEyePosition().add(direction.scale(0.6));
        bullet.setPos(start.x, start.y - 0.1, start.z);
        bullet.setOwner(owner);
        bullet.setDeltaMovement(direction.normalize().scale(speed));
        bullet.damage = damage;
        bullet.lifespan = lifespan;
        return bullet;
    }

    /** Creates a bullet at a fixed position, used by ship weapons and other emitters. */
    public static BulletEntity createAt(Level level, Entity owner, Vec3 pos, Vec3 direction, float damage, float speed, int lifespan) {
        BulletEntity bullet = new BulletEntity(com.chevron.mod.registry.ModEntities.BULLET.get(), level);
        bullet.setPos(pos.x, pos.y, pos.z);
        bullet.setOwner(owner);
        bullet.setDeltaMovement(direction.normalize().scale(speed));
        bullet.damage = damage;
        bullet.lifespan = lifespan;
        return bullet;
    }

    /** Sets fire to a living target on hit, e.g. staff weapon plasma bolts. */
    public BulletEntity setIgniteSeconds(int seconds) {
        this.igniteSeconds = Math.max(0, seconds);
        return this;
    }

    public int getIgniteSeconds() {
        return igniteSeconds;
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            this.onHit(hit);
        }
        if (this.isRemoved()) {
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        Vec3 next = this.position().add(motion);
        this.setPos(next.x, next.y, next.z);
        this.setDeltaMovement(motion.scale(0.995));
        if (igniteSeconds > 0 && level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0.01);
            serverLevel.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 0.04, 0.04, 0.04, 0.005);
        }
        if (this.tickCount >= this.lifespan || motion.lengthSqr() < 0.0025) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        if (target instanceof ShipEntity ship && owner != target
                && level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            ship.hurtHull(this.damage, serverLevel);
            this.discard();
            return;
        }
        if (target instanceof LivingEntity living && owner instanceof LivingEntity shooter) {
            if (owner instanceof Player player) {
                living.hurt(level().damageSources().playerAttack(player), this.damage);
            } else {
                living.hurt(level().damageSources().mobAttack(shooter), this.damage);
            }
            if (igniteSeconds > 0) {
                living.igniteForSeconds(igniteSeconds);
            }
        } else if (target instanceof LivingEntity living && owner != null) {
            living.hurt(living.damageSources().magic(), this.damage);
            if (igniteSeconds > 0) {
                living.igniteForSeconds(igniteSeconds);
            }
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!level().isClientSide) {
            level().playSound(null, result.getBlockPos(),
                    level().getBlockState(result.getBlockPos()).getSoundType().getBreakSound(),
                    SoundSource.PLAYERS, 0.5F, 2.2F);
            if (level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CRIT, result.getLocation().x, result.getLocation().y, result.getLocation().z,
                        4, 0.05, 0.05, 0.05, 0.02);
                if (igniteSeconds > 0) {
                    serverLevel.sendParticles(ParticleTypes.FLAME, result.getLocation().x, result.getLocation().y, result.getLocation().z,
                            8, 0.1, 0.1, 0.1, 0.02);
                }
            }
        }
        this.discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.damage = tag.getFloat("Damage");
        this.lifespan = tag.getInt("Lifespan");
        this.igniteSeconds = tag.getInt("IgniteSeconds");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Damage", this.damage);
        tag.putInt("Lifespan", this.lifespan);
        tag.putInt("IgniteSeconds", this.igniteSeconds);
    }
}
