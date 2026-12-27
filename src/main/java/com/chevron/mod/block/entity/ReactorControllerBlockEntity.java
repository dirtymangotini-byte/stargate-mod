package com.chevron.mod.block.entity;

import com.chevron.mod.block.NaquadahGeneratorBlock;
import com.chevron.mod.block.ReactorControllerBlock;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Checks the 3x3 reactor wall behind the controller and keeps it powered while a lit
 * naquadah generator is within 6 blocks.
 */
public final class ReactorControllerBlockEntity extends BlockEntity {
    public static final int ZPM_RECHARGE_PER_USE = 100;
    private boolean active;
    private int checkTimer;

    public ReactorControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR_CONTROLLER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ReactorControllerBlockEntity reactor) {
        if (level.isClientSide) {
            return;
        }
        if (!reactor.active) {
            return;
        }
        reactor.checkTimer++;
        if (reactor.checkTimer >= 20) {
            reactor.checkTimer = 0;
            Direction facing = state.getValue(ReactorControllerBlock.FACING);
            if (!hasStructure(level, pos, facing) || !hasPower(level, pos)) {
                reactor.setActive(false);
            }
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

    public boolean isActive() {
        return active;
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
            if (ZpmItem.recharge(held, ZPM_RECHARGE_PER_USE)) {
                player.displayClientMessage(Component.translatable("message.chevron.reactor_zpm_recharged",
                        ZpmItem.getChargePercent(held)), true);
            } else {
                player.displayClientMessage(Component.translatable("message.chevron.reactor_zpm_full"), true);
            }
            return;
        }
        if (active) {
            player.displayClientMessage(Component.translatable("message.chevron.reactor_online_status"), true);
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
        setActive(true);
        player.displayClientMessage(Component.translatable("message.chevron.reactor_online"), true);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        active = tag.getBoolean("Active");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Active", active);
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
