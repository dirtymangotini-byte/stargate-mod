package com.chevron.mod.block.entity;

import com.chevron.mod.block.ReactorControllerBlock;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.compat.ZpmCharging;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Checks the 3x3 reactor wall behind the controller and keeps it powered while a lit
 * naquadah generator is within 6 blocks. While online it makes NeoForge Energy (FE),
 * pushes FE to adjacent FE receivers and can charge a held ZPM with its FE buffer.
 * Running heat rises over time. Output drops from 75% heat and the reactor shuts down
 * when heat reaches 100%. It cools while offline and can restart at 50% heat or lower.
 */
public final class ReactorControllerBlockEntity extends BlockEntity {
    private boolean active;
    private int checkTimer;
    private int heat;
    private int heatTimer;
    private int coolTimer;
    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(
            com.chevron.mod.ChevronConfig.REACTOR_CAPACITY.get(),
            com.chevron.mod.ChevronConfig.REACTOR_RECEIVE_PER_TICK.get(),
            com.chevron.mod.ChevronConfig.REACTOR_PUSH_PER_TICK.get());

    public ReactorControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR_CONTROLLER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ReactorControllerBlockEntity reactor) {
        if (level.isClientSide) {
            return;
        }
        int maxHeat = com.chevron.mod.ChevronConfig.REACTOR_MAX_HEAT.get();
        if (!reactor.active) {
            // Offline reactors cool down slowly.
            reactor.coolTimer++;
            if (reactor.coolTimer >= 20 && reactor.heat > 0) {
                reactor.coolTimer = 0;
                reactor.heat = Math.max(0, reactor.heat - 1);
                reactor.setChanged();
            }
            return;
        }
        int before = reactor.energy.getEnergyStored();
        reactor.checkTimer++;
        if (reactor.checkTimer >= 20) {
            reactor.checkTimer = 0;
            Direction facing = state.getValue(ReactorControllerBlock.FACING);
            if (!hasStructure(level, pos, facing) || !hasPower(level, pos)) {
                reactor.setActive(false);
                return;
            }
        }
        // Heat rises by one every 10 ticks while running.
        reactor.heatTimer++;
        if (reactor.heatTimer >= 10) {
            reactor.heatTimer = 0;
            reactor.heat = Math.min(maxHeat, reactor.heat + 1);
            reactor.setChanged();
        }
        if (reactor.heat >= maxHeat) {
            reactor.setActive(false);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                        pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 20, 0.4, 0.4, 0.4, 0.02);
                serverLevel.playSound(null, pos, com.chevron.mod.registry.ModSounds.SHIELD_HIT.get(),
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 0.6F);
            }
            return;
        }
        int base = com.chevron.mod.ChevronConfig.REACTOR_FE_PER_TICK.get();
        int output = reactor.heat * 100 / Math.max(1, maxHeat) >= 75 ? Math.max(1, base / 2) : base;
        reactor.energy.addEnergy(output);
        ChevronEnergy.push(level, pos, reactor.energy, com.chevron.mod.ChevronConfig.REACTOR_PUSH_PER_TICK.get());
        if (reactor.energy.getEnergyStored() != before) {
            reactor.setChanged();
        }
    }

    public static boolean hasStructure(Level level, BlockPos controllerPos, Direction facing) {
        Direction wallSide = facing.getOpposite();
        Direction side = wallSide.getClockWise();
        BlockPos centre = controllerPos.relative(wallSide).above();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                BlockPos check = centre.relative(side, dx).above(dy);
                boolean middle = dx == 0 && dy == 0;
                BlockState state = level.getBlockState(check);
                if (middle) {
                    if (!state.is(ModBlocks.REACTOR_CORE.get())) {
                        return false;
                    }
                } else if (!state.is(ModBlocks.REACTOR_CASING.get())) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean hasPower(Level level, BlockPos controllerPos) {
        for (BlockPos p : BlockPos.betweenClosed(controllerPos.offset(-6, -6, -6), controllerPos.offset(6, 6, 6))) {
            if (level.getBlockState(p).is(ModBlocks.NAQUADAH_GENERATOR.get())) {
                if (level.getBlockEntity(p) instanceof NaquadahGeneratorBlockEntity generator && generator.isLit()) {
                    return true;
                }
            }
        }
        return false;
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    public boolean isActive() {
        return active;
    }

    public int getHeat() {
        return heat;
    }

    public int getHeatPercent() {
        int max = Math.max(1, com.chevron.mod.ChevronConfig.REACTOR_MAX_HEAT.get());
        return Math.min(100, heat * 100 / max);
    }

    public void setHeat(int heat) {
        this.heat = Math.max(0, Math.min(com.chevron.mod.ChevronConfig.REACTOR_MAX_HEAT.get(), heat));
        setChanged();
    }

    public void setActive(boolean active) {
        if (this.active == active) {
            return;
        }
        this.active = active;
        if (level != null) {
            BlockState state = getBlockState();
            if (state.hasProperty(ReactorControllerBlock.ACTIVE)) {
                level.setBlock(worldPosition, state.setValue(ReactorControllerBlock.ACTIVE, active), 3);
            }
        }
        setChanged();
    }

    public void useBy(Player player) {
        if (level == null) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (active && held.is(ModItems.ZPM.get())) {
            chargeZpm(held, player);
            return;
        }
        if (active) {
            player.displayClientMessage(Component.translatable("message.chevron.reactor_online_status_heat",
                    getHeatPercent(), energy.getEnergyStored()), true);
            return;
        }
        Direction facing = getBlockState().getValue(ReactorControllerBlock.FACING);
        if (!hasStructure(level, worldPosition, facing)) {
            player.displayClientMessage(Component.translatable("message.chevron.reactor_incomplete"), true);
            return;
        }
        if (!hasPower(level, worldPosition)) {
            player.displayClientMessage(Component.translatable("message.chevron.reactor_no_power"), true);
            return;
        }
        int maxHeat = Math.max(1, com.chevron.mod.ChevronConfig.REACTOR_MAX_HEAT.get());
        if (heat > maxHeat / 2) {
            player.displayClientMessage(Component.translatable("message.chevron.reactor_cooling",
                    getHeatPercent()), true);
            return;
        }
        setActive(true);
        player.displayClientMessage(Component.translatable("message.chevron.reactor_online"), true);
    }

    /**
     * Charges the held ZPM from this reactor's FE buffer.
     */
    public void chargeZpm(ItemStack zpm, Player player) {
        if (ZpmItem.getCharge(zpm) >= ZpmItem.MAX_CHARGE) {
            player.displayClientMessage(Component.translatable("message.chevron.reactor_zpm_full"), true);
            return;
        }
        int added = ZpmCharging.charge(energy, zpm);
        if (added <= 0) {
            player.displayClientMessage(Component.translatable("message.chevron.zpm_needs_energy",
                    com.chevron.mod.ChevronConfig.ZPM_FE_PER_UNIT.get()), true);
            return;
        }
        setChanged();
        player.displayClientMessage(Component.translatable("message.chevron.reactor_zpm_recharged",
                ZpmItem.getChargePercent(zpm)), true);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        active = tag.getBoolean("Active");
        heat = tag.getInt("Heat");
        energy.setEnergy(tag.getInt("Energy"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Active", active);
        tag.putInt("Heat", heat);
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
