package com.chevron.mod.entity;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

/**
 * Shared attributes and goals for the Jaffa and Goa'uld humanoids.
 */
public final class GoauldMobs {
    public static AttributeSupplier.Builder createAttributes(double health, double attackDamage, double speed) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    public static void addWarriorGoals(PathfinderMob mob) {
        mob.goalSelector.addGoal(0, new FloatGoal(mob));
        mob.goalSelector.addGoal(1, new MeleeAttackGoal(mob, 1.0, true));
        mob.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(mob, 0.7));
        mob.goalSelector.addGoal(3, new LookAtPlayerGoal(mob, Player.class, 8.0F));
        mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, Player.class, true));
    }

    private GoauldMobs() {
    }
}
