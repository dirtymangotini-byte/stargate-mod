package com.chevron.mod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * First Prime, the strongest Jaffa warrior of a System Lord.
 */
public final class FirstPrimeEntity extends JaffaEntity {
    public FirstPrimeEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }
}
