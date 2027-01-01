package com.chevron.mod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import com.chevron.mod.item.MalpRemoteItem;
import com.chevron.mod.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;

/**
 * MALP (Mobile Analytic Laboratory Probe) rover. A small peaceful rover that wanders and
 * can be sent through a Stargate to scout a world. It does not despawn.
 */
public final class MalpEntity extends PathfinderMob {
    private int remoteTicks;
    @Nullable
    private Vec3 remoteTarget;

    public MalpEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ModItems.MALP_REMOTE.get())) {
            if (!level().isClientSide) {
                MalpRemoteItem.setLinked(stack, getUUID());
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(Component.translatable("message.chevron.malp_linked"), true);
                    level().playSound(null, getX(), getY(), getZ(), com.chevron.mod.registry.ModSounds.MANUAL_PAGE.get(),
                            net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.4F);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    /** Applies a remote command. 0 stop, 1 forward, 2 back, 3 turn left, 4 turn right. */
    public void applyRemote(int action) {
        if (action == 0) {
            getNavigation().stop();
            remoteTicks = 0;
            remoteTarget = null;
            return;
        }
        if (action == 3) {
            setYRot(getYRot() - 30.0F);
        } else if (action == 4) {
            setYRot(getYRot() + 30.0F);
        }
        double distance = action == 2 ? -3.0 : 4.0;
        double yawRad = getYRot() * (Math.PI / 180.0);
        Vec3 forward = new Vec3(-Math.sin(yawRad), 0.0, Math.cos(yawRad));
        Vec3 target = position().add(forward.scale(distance));
        remoteTarget = target;
        remoteTicks = 60;
        getNavigation().moveTo(target.x, target.y, target.z, 1.0);
        getLookControl().setLookAt(target.x, target.y + getEyeHeight(), target.z);
    }

    public int getRemoteTicks() {
        return remoteTicks;
    }

    @Nullable
    public Vec3 getRemoteTarget() {
        return remoteTarget;
    }

    public UUID getLinkId() {
        return getUUID();
    }

    @Override
    public void tick() {
        super.tick();
        if (remoteTicks > 0) {
            remoteTicks--;
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MobAttributes.create();
    }

    private static final class MobAttributes {
        private static AttributeSupplier.Builder create() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 40.0)
                    .add(Attributes.MOVEMENT_SPEED, 0.22)
                    .add(Attributes.FOLLOW_RANGE, 24.0);
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
