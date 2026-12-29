package com.chevron.mod.block.entity;

import com.chevron.mod.block.TransportRingsBlock;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * Transport rings controller state: find the nearest paired platform, charge for 40 ticks,
 * then move every entity standing on the platform.
 * When an FE source is adjacent, it pulls FE once per tick into a small buffer (at the
 * source's transfer rate). Each teleport costs 5,000 FE from that buffer.
 */
public final class TransportRingsBlockEntity extends BlockEntity {
    public static final int CHARGE_TICKS = 40;
    public static final int FE_CAPACITY = 20_000;
    public static final int TELEPORT_FE_COST = 5_000;

    private int progress = -1;
    @Nullable
    private BlockPos target;
    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(FE_CAPACITY, 0, 0);

    public TransportRingsBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRANSPORT_RINGS.get(), pos, state);
    }

    public boolean isActive() {
        return progress >= 0;
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    public boolean hasPartner() {
        return findPartner() != null;
    }

    public boolean start() {
        if (level == null || level.isClientSide || isActive()) {
            return false;
        }
        BlockPos found = findPartner();
        if (found == null) {
            return false;
        }
        target = found.immutable();
        progress = 0;
        setActiveState(true);
        level.playSound(null, worldPosition, ModSounds.RINGS_TELEPORT.get(), SoundSource.BLOCKS, 0.9F, 0.7F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.PORTAL, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1,
                    worldPosition.getZ() + 0.5, 24, 1.0, 0.9, 1.0, 0.08);
        }
        return true;
    }

    @Nullable
    private BlockPos findPartner() {
        if (level == null) {
            return null;
        }
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        int r = 32;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-r, -16, -r), worldPosition.offset(r, 32, r))) {
            if (p.equals(worldPosition) || !level.getBlockState(p).is(ModBlocks.TRANSPORT_RINGS.get())) {
                continue;
            }
            double distance = p.distSqr(worldPosition);
            if (distance < bestDistance && distance <= 64.0 * 64.0) {
                bestDistance = distance;
                best = p.immutable();
            }
        }
        return best;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TransportRingsBlockEntity rings) {
        if (level.isClientSide) {
            return;
        }
        int room = rings.energy.getMaxEnergyStored() - rings.energy.getEnergyStored();
        if (room > 0) {
            int pulled = ChevronEnergy.pull(level, pos, room, false);
            if (pulled > 0) {
                rings.energy.addEnergy(pulled);
                rings.setChanged();
            }
        }
        if (rings.progress < 0) {
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        rings.progress++;
        if (rings.progress < CHARGE_TICKS) {
            return;
        }
        BlockPos destination = rings.target;
        rings.progress = -1;
        rings.target = null;
        rings.setActiveState(false);
        if (destination == null || !level.getBlockState(destination).is(ModBlocks.TRANSPORT_RINGS.get())) {
            return;
        }
        BlockPos landing = destination.above();
        for (int i = 0; i < 2; i++) {
            BlockPos clear = landing.above(i);
            if (level.getBlockState(clear).canBeReplaced()) {
                level.setBlock(clear, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
        }
        AABB area = new AABB(pos.getX() - 1.5, pos.getY(), pos.getZ() - 1.5,
                pos.getX() + 2.5, pos.getY() + 3.0, pos.getZ() + 2.5);
        List<Entity> riders = level.getEntitiesOfClass(Entity.class, area, e -> !e.isSpectator() && e.isAlive());
        double tx = destination.getX() + 0.5;
        double ty = landing.getY();
        double tz = destination.getZ() + 0.5;
        for (Entity entity : riders) {
            entity.teleportTo(serverLevel, tx, ty, tz, Set.of(), entity.getYRot(), entity.getXRot());
            entity.resetFallDistance();
        }
        level.playSound(null, destination, ModSounds.RINGS_TELEPORT.get(), SoundSource.BLOCKS, 1.0F, 1.15F);
        serverLevel.sendParticles(ParticleTypes.PORTAL, tx, ty + 1.0, tz, 32, 1.0, 1.0, 1.0, 0.1);
        serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, tx, ty + 1.0, tz, 20, 1.0, 1.0, 1.0, 0.08);
    }

    private void setActiveState(boolean active) {
        if (level == null) {
            return;
        }
        BlockState state = getBlockState();
        if (state.getValue(TransportRingsBlock.ACTIVE) != active) {
            level.setBlock(worldPosition, state.setValue(TransportRingsBlock.ACTIVE, active), 3);
        }
        setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
        target = tag.contains("TargetX") ? new BlockPos(tag.getInt("TargetX"), tag.getInt("TargetY"), tag.getInt("TargetZ")) : null;
        energy.setEnergy(tag.getInt("Energy"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        tag.putInt("Energy", energy.getEnergyStored());
        if (target != null) {
            tag.putInt("TargetX", target.getX());
            tag.putInt("TargetY", target.getY());
            tag.putInt("TargetZ", target.getZ());
        }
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
