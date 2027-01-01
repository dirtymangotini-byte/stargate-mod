package com.chevron.mod.entity;

import com.chevron.mod.registry.ModEntities;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Thrown grenade. Explodes after a two second fuse. */
public final class GrenadeEntity extends Entity {
    private int fuse = 40;
    private int ownerId = -1;

    public GrenadeEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public GrenadeEntity(Level level, Player owner) {
        this(ModEntities.GRENADE.get(), level);
        this.ownerId = owner.getId();
        setPos(owner.getX(), owner.getEyeY() - 0.15, owner.getZ());
        net.minecraft.world.phys.Vec3 look = owner.getLookAngle();
        setDeltaMovement(look.scale(1.15).add(owner.getDeltaMovement().scale(0.4)));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();
        if (!onGround()) {
            motion = motion.add(0, -0.04, 0);
        } else {
            motion = new Vec3(motion.x * 0.65, motion.y, motion.z * 0.65);
        }
        if (this.horizontalCollision) {
            motion = new Vec3(motion.x * -0.35, motion.y, motion.z * -0.35);
        }
        setDeltaMovement(motion);
        move(net.minecraft.world.entity.MoverType.SELF, motion);
        fuse--;
        if (fuse <= 0 && !level().isClientSide) {
            explode();
        }
    }

    private void explode() {
        Player owner = ownerId >= 0 && level().getEntity(ownerId) instanceof Player p ? p : null;
        level().playSound(null, getX(), getY(), getZ(), ModSounds.GRENADE_EXPLODE.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 8, 0.4, 0.4, 0.4, 0.05);
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, getX(), getY(), getZ(), 20, 0.6, 0.6, 0.6, 0.08);
            level().explode(owner == null ? this : owner, getX(), getY(), getZ(), 2.4F, Level.ExplosionInteraction.NONE);
        }
        discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        fuse = tag.getInt("Fuse");
        ownerId = tag.getInt("Owner");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Fuse", fuse);
        tag.putInt("Owner", ownerId);
    }
}
