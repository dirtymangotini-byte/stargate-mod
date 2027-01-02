package com.chevron.mod.block;

import com.chevron.mod.block.entity.IrisControlBlockEntity;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.compat.ChevronEnergy;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * SGC iris control console. Right-click toggles the iris of a Stargate within 12 blocks.
 * When an FE source is adjacent, the console charges its buffer once per tick and each
 * iris move costs 1,000 FE from the buffer.
 */
public final class IrisControlBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<IrisControlBlock> CODEC = simpleCodec(IrisControlBlock::new);

    public IrisControlBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    public static Component noPowerMessage(int have) {
        return Component.translatable("message.chevron.iris_no_power",
                com.chevron.mod.ChevronConfig.IRIS_MOVE_COST.get(), have);
    }

    public static Component noPowerMessage(int cost, int have) {
        return Component.translatable("message.chevron.iris_no_power", cost, have);
    }

    /** Iris move cost after iris tier upgrades (-250 FE per tier). */
    public static int moveCostFor(Level level, BlockPos pos) {
        int tier = level.getBlockEntity(pos) instanceof IrisControlBlockEntity console ? console.getTier() : 0;
        return Math.max(0, com.chevron.mod.ChevronConfig.IRIS_MOVE_COST.get() - tier * 250);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().is(com.chevron.mod.registry.ModItems.IRIS_PLATE.get())
                || player.getOffhandItem().is(com.chevron.mod.registry.ModItems.IRIS_PLATE.get())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            BlockPos gatePos = DhdBlock.findGate(level, pos, 12);
            if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
                player.displayClientMessage(Component.translatable("message.chevron.iris_control_no_gate"), true);
            } else if (ChevronEnergy.hasAdjacentFeSource(level, pos)
                    && level.getBlockEntity(pos) instanceof IrisControlBlockEntity console) {
                int have = console.getEnergyStorage().getEnergyStored();
                int moveCost = moveCostFor(level, pos);
                if (have < moveCost) {
                    player.displayClientMessage(noPowerMessage(moveCost, have), true);
                } else {
                    console.getEnergyStorage().useEnergy(moveCost);
                    console.setChanged();
                    gate.toggleIris();
                    player.displayClientMessage(Component.translatable(gate.isIrisClosed()
                            ? "message.chevron.iris_control_closed" : "message.chevron.iris_control_open"), true);
                }
            } else {
                gate.toggleIris();
                player.displayClientMessage(Component.translatable(gate.isIrisClosed()
                        ? "message.chevron.iris_control_closed" : "message.chevron.iris_control_open"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.isClientSide) {
            return;
        }
        BlockPos gatePos = DhdBlock.findGate(level, pos, 12);
        if (gatePos == null || !(level.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
            return;
        }
        boolean wantClosed = level.hasNeighborSignal(pos);
        if (gate.isIrisClosed() == wantClosed) {
            return;
        }
        if (ChevronEnergy.hasAdjacentFeSource(level, pos)
                && level.getBlockEntity(pos) instanceof IrisControlBlockEntity console) {
            int cost = moveCostFor(level, pos);
            if (console.getEnergyStorage().getEnergyStored() < cost) {
                return;
            }
            console.getEnergyStorage().useEnergy(cost);
            console.setChanged();
        }
        gate.toggleIris();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IrisControlBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof IrisControlBlockEntity console) {
                IrisControlBlockEntity.tick(tickLevel, tickPos, tickState, console);
            }
        };
    }
}
