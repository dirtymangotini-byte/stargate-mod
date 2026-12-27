package com.chevron.mod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * MALP (Mobile Analytic Laboratory Probe) rover. A small peaceful rover that wanders and
 * can be sent through a Stargate to scout a world. It does not despawn.
 */
public final class MalpEntity extends PathfinderMob {
    public MalpEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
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
