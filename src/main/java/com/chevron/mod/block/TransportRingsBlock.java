package com.chevron.mod.block;

import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import com.chevron.mod.compat.ChevronEnergy;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Transport rings platform. Right-click to activate. After a short charge, every entity
 * standing on the platform moves to the nearest other ring platform within 64 blocks.
 */
public final class TransportRingsBlock extends Block implements EntityBlock {
    public static final MapCodec<TransportRingsBlock> CODEC = simpleCodec(TransportRingsBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public TransportRingsBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    public static Component noPowerMessage(int have) {
        return Component.translatable("message.chevron.rings_no_power",
                com.chevron.mod.ChevronConfig.RINGS_TELEPORT_COST.get(), have);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TransportRingsBlockEntity rings) {
            if (rings.isActive()) {
                player.displayClientMessage(Component.translatable("message.chevron.rings_busy"), true);
            } else if (!rings.hasPartner()) {
                player.displayClientMessage(Component.translatable("message.chevron.rings_no_pair"), true);
            } else if (ChevronEnergy.hasAdjacentFeSource(level, pos)) {
                int have = rings.getEnergyStorage().getEnergyStored();
                if (have < com.chevron.mod.ChevronConfig.RINGS_TELEPORT_COST.get()) {
                    player.displayClientMessage(noPowerMessage(have), true);
                } else {
                    rings.getEnergyStorage().useEnergy(com.chevron.mod.ChevronConfig.RINGS_TELEPORT_COST.get());
                    rings.setChanged();
                    if (rings.start()) {
                        player.displayClientMessage(Component.translatable("message.chevron.rings_started"), true);
                    } else {
                        player.displayClientMessage(Component.translatable("message.chevron.rings_no_pair"), true);
                    }
                }
            } else if (rings.start()) {
                player.displayClientMessage(Component.translatable("message.chevron.rings_started"), true);
            } else {
                player.displayClientMessage(Component.translatable("message.chevron.rings_no_pair"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TransportRingsBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof TransportRingsBlockEntity rings) {
                TransportRingsBlockEntity.tick(tickLevel, tickPos, tickState, rings);
            }
        };
    }
}
