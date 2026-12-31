package com.chevron.mod.block.entity;

import com.chevron.mod.block.CityShieldCoreBlock;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Ticks the Atlantis city shield zone. Active shields hurt hostile mobs within 24 blocks
 * and give players damage resistance.
 * When an FE source is adjacent, the core pulls FE once per tick into a buffer (at the
 * source's transfer rate). Raising costs 10,000 FE from the buffer and an active shield
 * drains 100 FE per second from it.
 */
public final class CityShieldBlockEntity extends BlockEntity {
    public static final double SHIELD_RADIUS = 24.0;
    public static final int FE_CAPACITY = 100_000;
    public static final int RAISE_FE_COST = 10_000;
    /** FE drained per second while the shield is raised and an FE source is connected. */
    public static final int DRAIN_FE_PER_SECOND = 100;

    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(FE_CAPACITY, 0, 0);

    public CityShieldBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CITY_SHIELD_CORE.get(), pos, state);
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CityShieldBlockEntity shield) {
        if (level.isClientSide) {
            return;
        }
        int room = shield.energy.getMaxEnergyStored() - shield.energy.getEnergyStored();
        if (room > 0) {
            int pulled = ChevronEnergy.pull(level, pos, room, false);
            if (pulled > 0) {
                shield.energy.addEnergy(pulled);
                shield.setChanged();
            }
        }
        if (!state.getValue(CityShieldCoreBlock.ACTIVE)) {
            return;
        }
        if (level.getGameTime() % 20L != 0L) {
            return;
        }
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (!drainSecond(server, pos, state, shield)) {
            return;
        }
        AABB area = new AABB(pos).inflate(SHIELD_RADIUS);
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
            if (living instanceof Enemy) {
                living.hurt(server.damageSources().magic(), 2.0F);
            } else if (living instanceof ServerPlayer player) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false, false));
            }
        }
        server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                10, 5.0, 0.5, 5.0, 0.0);
    }

    public static Component outOfPowerMessage() {
        return Component.translatable("message.chevron.shield_out_of_power");
    }

    /**
     * One second of shield upkeep. Drains 100 FE from the buffer when an adjacent FE source
     * exists. If the buffer cannot pay, lowers the shield and tells nearby players.
     * Returns true when the shield stays up.
     */
    public static boolean drainSecond(ServerLevel server, BlockPos pos, BlockState state, CityShieldBlockEntity shield) {
        if (ChevronEnergy.hasAdjacentFeSource(server, pos)) {
            if (shield.energy.getEnergyStored() < DRAIN_FE_PER_SECOND) {
                server.setBlock(pos, state.setValue(CityShieldCoreBlock.ACTIVE, false), 3);
                for (ServerPlayer player : server.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(32.0))) {
                    player.displayClientMessage(outOfPowerMessage(), true);
                }
                return false;
            }
            shield.energy.useEnergy(DRAIN_FE_PER_SECOND);
            shield.setChanged();
        }
        return true;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("Energy"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
    }
}
