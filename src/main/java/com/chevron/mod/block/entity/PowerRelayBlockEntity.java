package com.chevron.mod.block.entity;

import com.chevron.mod.block.PowerRelayBlock;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.compat.ZpmCharging;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModItems;
import net.minecraft.core.BlockPos;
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

/** Power Relay block entity: stores FE, pushes it to neighbours and balances with a linked relay. */
public class PowerRelayBlockEntity extends BlockEntity {
    private static final int LINK_RANGE = 16;
    @Nullable
    private BlockPos partner;

    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(
            com.chevron.mod.ChevronConfig.RELAY_CAPACITY.get(),
            com.chevron.mod.ChevronConfig.RELAY_TRANSFER.get(),
            com.chevron.mod.ChevronConfig.RELAY_TRANSFER.get());

    public PowerRelayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_RELAY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PowerRelayBlockEntity relay) {
        if (level.isClientSide) {
            return;
        }
        int transfer = com.chevron.mod.ChevronConfig.RELAY_TRANSFER.get();
        relay.balancePartner(level, transfer);
        ChevronEnergy.push(level, pos, relay.energy, transfer);
        boolean lit = relay.energy.getEnergyStored() > 0;
        if (state.hasProperty(PowerRelayBlock.LIT) && state.getValue(PowerRelayBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(PowerRelayBlock.LIT, lit), 3);
        }
        relay.setChanged();
    }

    private void balancePartner(Level level, int transfer) {
        if (partner == null || !level.isLoaded(partner)) {
            return;
        }
        if (!(level.getBlockEntity(partner) instanceof PowerRelayBlockEntity other)) {
            return;
        }
        int mine = energy.getEnergyStored();
        int theirs = other.energy.getEnergyStored();
        if (mine == theirs) {
            return;
        }
        int half = Math.abs(mine - theirs) / 2;
        int amount = Math.min(transfer, half);
        if (amount <= 0) {
            return;
        }
        if (mine > theirs) {
            int used = energy.useEnergy(amount);
            other.energy.addEnergy(used);
        } else {
            int used = other.energy.useEnergy(amount);
            energy.addEnergy(used);
        }
        other.setChanged();
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    public boolean hasPartner() {
        return partner != null;
    }

    @Nullable
    public BlockPos getPartner() {
        return partner;
    }

    /**
     * Links to the nearest unlinked relay within 16 blocks, or clears the link when
     * already linked. Returns true when the link is set.
     */
    public boolean toggleLink(Player player) {
        if (level == null) {
            return false;
        }
        if (partner != null) {
            partner = null;
            setChanged();
            player.displayClientMessage(Component.translatable("message.chevron.relay_unlinked"), true);
            return false;
        }
        PowerRelayBlockEntity best = null;
        double bestDist = LINK_RANGE * LINK_RANGE + 1;
        BlockPos origin = worldPosition;
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-LINK_RANGE, -LINK_RANGE, -LINK_RANGE),
                origin.offset(LINK_RANGE, LINK_RANGE, LINK_RANGE))) {
            if (p.equals(origin)) {
                continue;
            }
            double dist = p.distSqr(origin);
            if (dist > LINK_RANGE * LINK_RANGE || dist >= bestDist) {
                continue;
            }
            if (level.getBlockEntity(p) instanceof PowerRelayBlockEntity other && other != this) {
                best = other;
                bestDist = dist;
            }
        }
        if (best == null) {
            player.displayClientMessage(Component.translatable("message.chevron.relay_no_partner", LINK_RANGE), true);
            return false;
        }
        partner = best.worldPosition;
        if (best.partner == null) {
            best.partner = worldPosition;
            best.setChanged();
        }
        setChanged();
        player.displayClientMessage(Component.translatable("message.chevron.relay_linked",
                best.worldPosition.getX(), best.worldPosition.getY(), best.worldPosition.getZ()), true);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                    origin.getX() + 0.5, origin.getY() + 0.8, origin.getZ() + 0.5, 16, 0.3, 0.3, 0.3, 0.05);
        }
        return true;
    }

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
        energy.setEnergy(tag.getInt("Energy"));
        partner = tag.contains("Partner") ? BlockPos.of(tag.getLong("Partner")) : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
        if (partner != null) {
            tag.putLong("Partner", partner.asLong());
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
