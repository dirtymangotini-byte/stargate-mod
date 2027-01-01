package com.chevron.mod.block;

import com.chevron.mod.menu.DhdMenu;
import com.chevron.mod.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Dial Home Device. Right-click opens the dialling computer for a nearby Stargate.
 */
public final class DhdBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<DhdBlock> CODEC = simpleCodec(DhdBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0, 0.0, 1.0, 15.0, 10.0, 15.0),
            Block.box(3.0, 10.0, 3.0, 13.0, 14.0, 13.0));

    public DhdBlock(BlockBehaviour.Properties properties) {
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

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BlockPos gatePos = findGate(level, pos, 6);
            if (gatePos == null) {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.no_gate_nearby"), true);
            } else if (player.isShiftKeyDown()
                    && level.getBlockEntity(gatePos) instanceof com.chevron.mod.block.entity.StargateBlockEntity gate
                    && gate.getState() != com.chevron.mod.gate.GateState.IDLE) {
                if (!com.chevron.mod.gate.GateSavedData.get(serverPlayer.serverLevel())
                        .canUse(serverPlayer.serverLevel(), gatePos, serverPlayer)) {
                    serverPlayer.displayClientMessage(Component.translatable("message.chevron.gate_locked"), true);
                    return InteractionResult.CONSUME;
                }
                gate.close(true, true);
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.gate_closed"), true);
            } else {
                DhdMenu.open(serverPlayer, pos, false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return com.chevron.mod.gate.GateSignal.near(level, pos, 6);
    }

    @Nullable
    public static BlockPos findGate(Level level, BlockPos around, int radius) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -3; dy <= 6; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos p = around.offset(dx, dy, dz);
                    if (level.getBlockState(p).is(ModBlocks.STARGATE.get())
                            || level.getBlockState(p).is(ModBlocks.PEGASUS_STARGATE.get())) {
                        double distance = p.distSqr(around);
                        if (distance < bestDistance) {
                            bestDistance = distance;
                            best = p;
                        }
                    }
                }
            }
        }
        return best;
    }
}
