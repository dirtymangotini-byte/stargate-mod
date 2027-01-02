package com.chevron.mod.block;

import com.chevron.mod.block.entity.DhdBlockEntity;
import com.chevron.mod.menu.DhdInventoryMenu;
import com.chevron.mod.menu.DhdMenu;
import com.chevron.mod.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Dial Home Device. Right-click opens the dialling screen for a nearby Stargate. Sneak-use
 * opens the DHD crystal and fuel inventory.
 */
public final class DhdBlock extends HorizontalDirectionalBlock implements EntityBlock {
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
            if (player.isShiftKeyDown()) {
                serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) ->
                        new DhdInventoryMenu(id, inventory, level.getBlockEntity(pos) instanceof DhdBlockEntity be ? be : null),
                        Component.translatable("container.chevron.dhd_inventory")),
                        buffer -> buffer.writeBlockPos(pos));
                return InteractionResult.CONSUME;
            }
            BlockPos gatePos = DhdBlockEntity.linkedGate(serverPlayer.serverLevel(), pos,
                    DhdBlockEntity.dialRangeAt(serverPlayer.serverLevel(), pos));
            if (gatePos == null) {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.no_gate_nearby"), true);
            } else {
                DhdMenu.open(serverPlayer, pos, false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof DhdBlockEntity dhd) {
            dhd.dropContents(serverLevel, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DhdBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof DhdBlockEntity dhd) {
                DhdBlockEntity.tick(tickLevel, tickPos, tickState, dhd);
            }
        };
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
