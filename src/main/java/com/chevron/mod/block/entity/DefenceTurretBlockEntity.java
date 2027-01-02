package com.chevron.mod.block.entity;

import com.chevron.mod.block.DefenceTurretBlock;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Defence Turret block entity. Holds FE, pulls FE from adjacent blocks and fires
 * one shot every 20 ticks at the nearest hostile mob within range.
 */
public final class DefenceTurretBlockEntity extends BlockEntity {
    public static final int CAPACITY = 32000;
    public static final int SHOT_COST = 200;
    public static final int RANGE = 12;
    public static final float DAMAGE = 6.0F;
    public static final int FIRE_INTERVAL = 20;
    public static final int PULL_PER_TICK = 500;

    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(CAPACITY, 500, 0);
    private int cooldown;
    private int shotsFired;

    public DefenceTurretBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEFENCE_TURRET.get(), pos, state);
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    public int energyStored() {
        return energy.getEnergyStored();
    }

    public void setEnergy(int value) {
        energy.setEnergy(value);
        setChanged();
    }

    public int shotsFired() {
        return shotsFired;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DefenceTurretBlockEntity turret) {
        if (level.isClientSide) {
            return;
        }
        if (turret.cooldown > 0) {
            turret.cooldown--;
        }
        int room = CAPACITY - turret.energy.getEnergyStored();
        if (room > 0) {
            int pulled = ChevronEnergy.pull(level, pos, Math.min(room, PULL_PER_TICK), false);
            if (pulled > 0) {
                turret.energy.addEnergy(pulled);
                turret.setChanged();
            }
        }
        if (turret.cooldown <= 0 && fire(level, pos, turret)) {
            turret.cooldown = FIRE_INTERVAL;
        }
        boolean lit = turret.cooldown > 0;
        if (state.getValue(DefenceTurretBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(DefenceTurretBlock.LIT, lit), 3);
        }
    }

    @Nullable
    public static Monster findTarget(Level level, BlockPos pos) {
        AABB box = new AABB(pos).inflate(RANGE, 4.0, RANGE);
        Monster best = null;
        double bestDist = Double.MAX_VALUE;
        for (Monster mob : level.getEntitiesOfClass(Monster.class, box, m -> m.isAlive() && !m.isSpectator())) {
            double dist = mob.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (dist <= (double) RANGE * RANGE && dist < bestDist) {
                best = mob;
                bestDist = dist;
            }
        }
        return best;
    }

    /** Fires one shot at the nearest hostile mob. Returns true when a shot was fired. */
    public static boolean fire(Level level, BlockPos pos, DefenceTurretBlockEntity turret) {
        if (level.isClientSide || turret.energy.getEnergyStored() < SHOT_COST) {
            return false;
        }
        Monster target = findTarget(level, pos);
        if (target == null) {
            return false;
        }
        turret.energy.useEnergy(SHOT_COST);
        turret.shotsFired++;
        turret.setChanged();
        target.hurt(level.damageSources().magic(), DAMAGE);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(),
                    10, 0.2, 0.2, 0.2, 0.05);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 4, 0.1, 0.1, 0.1, 0.02);
            serverLevel.playSound(null, pos, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.7F, 1.4F);
        }
        return true;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("Energy"));
        cooldown = tag.getInt("Cooldown");
        shotsFired = tag.getInt("ShotsFired");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Cooldown", cooldown);
        tag.putInt("ShotsFired", shotsFired);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
