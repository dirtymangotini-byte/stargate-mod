package com.chevron.mod.entity;

import com.chevron.mod.gate.GateTravel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Flyable Stargate ship. Built from Ship Hull blocks and a Ship Core.
 *
 * Seat, passenger and flight control structure is adapted from Simple Planes'
 * PlaneEntity (LGPL-3.0, Copyright przemykomo / SappyInsane):
 * https://github.com/przemykomo/simple-planes/blob/master/src/main/java/xyz/przemyk/simpleplanes/entities/PlaneEntity.java
 * That adapted portion remains under LGPL-3.0. See CREDITS.md.
 */
public final class ShipEntity extends Entity {
    private static final EntityDataAccessor<String> KIND =
            SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.STRING);

    public ShipEntity(EntityType<? extends ShipEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = false;
    }

    public ShipKind getKind() {
        return ShipKind.byId(entityData.get(KIND));
    }

    public void setKind(ShipKind kind) {
        entityData.set(KIND, kind.id());
        refreshDimensions();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, ShipKind.DEATH_GLIDER.id());
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        ShipKind kind = getKind();
        return EntityDimensions.scalable(kind.width(), kind.height());
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty() && passenger instanceof Player;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!level().isClientSide && getPassengers().isEmpty()) {
            player.startRiding(this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (getFirstPassenger() instanceof Player player) {
            return player;
        }
        return null;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunction) {
        moveFunction.accept(passenger, getX(), getY() + getKind().riderOffset(), getZ());
        passenger.setYRot(getYRot());
        passenger.setYHeadRot(getYRot());
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        passenger.setYRot(getYRot());
    }

    @Override
    public void tick() {
        super.tick();
        this.yRotO = getYRot();
        this.xRotO = getXRot();
        if (level().isClientSide) {
            return;
        }
        ShipKind kind = getKind();
        Player pilot = getControllingPassenger() instanceof Player player ? player : null;
        Vec3 motion = getDeltaMovement();
        if (Double.isNaN(motion.lengthSqr())) {
            motion = Vec3.ZERO;
        }
        float forward = pilot == null ? 0.0F : pilot.zza;
        float strafe = pilot == null ? 0.0F : pilot.xxa;
        if (pilot != null && Math.abs(strafe) > 0.05F) {
            setYRot(getYRot() + strafe * kind.turnSpeed());
        }
        double yawRad = getYRot() * (Math.PI / 180.0);
        Vec3 forwardVec = new Vec3(-Mth.sin((float) yawRad), 0.0, Mth.cos((float) yawRad));
        if (pilot != null) {
            if (forward > 0.01F) {
                motion = motion.add(forwardVec.scale(forward * kind.speed() * 0.085));
                motion = motion.add(0.0, kind.verticalSpeed() * 0.10, 0.0);
            } else if (forward < -0.01F) {
                motion = motion.add(forwardVec.scale(forward * kind.speed() * 0.035));
                motion = motion.add(0.0, -0.035, 0.0);
            } else {
                motion = motion.add(0.0, -0.015, 0.0);
            }
            if (pilot.isShiftKeyDown()) {
                motion = motion.add(0.0, -0.06, 0.0);
            }
        } else {
            motion = motion.add(0.0, -0.035, 0.0);
        }
        motion = motion.scale(0.82);
        if (this.horizontalCollision) {
            motion = new Vec3(motion.x * 0.25, motion.y, motion.z * 0.25);
        }
        if (this.onGround() && motion.y < 0.0) {
            motion = new Vec3(motion.x, 0.0, motion.z);
        }
        double maxVertical = kind.verticalSpeed();
        motion = new Vec3(motion.x, Mth.clamp(motion.y, -maxVertical, maxVertical), motion.z);
        setDeltaMovement(motion);
        move(MoverType.SELF, motion);
        if (this.onGround()) {
            setDeltaMovement(motion.x * 0.7, 0.0, motion.z * 0.7);
        }
        if (tickCount % 4 == 0 && motion.lengthSqr() > 0.09) {
            level().addParticle(ParticleTypes.CLOUD, getX() - forwardVec.x * 0.5, getY() + 0.2, getZ() - forwardVec.z * 0.5,
                    0.0, 0.02, 0.0);
        }
        if (kind == ShipKind.PUDDLE_JUMPER && level() instanceof ServerLevel serverLevel) {
            if (GateTravel.tryShipTravel(this, serverLevel)) {
                return;
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setKind(ShipKind.byId(tag.getString("ShipKind")));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("ShipKind", getKind().id());
    }
}
