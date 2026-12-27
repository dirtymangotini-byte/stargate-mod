package com.chevron.mod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * System Lord. A powerful Goa'uld ruler that attacks players on sight.
 */
public final class SystemLordEntity extends PathfinderMob {
    public SystemLordEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        GoauldMobs.addWarriorGoals(this);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
