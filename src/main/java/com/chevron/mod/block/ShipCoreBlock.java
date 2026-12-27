package com.chevron.mod.block;

import com.chevron.mod.entity.ShipEntity;
import com.chevron.mod.entity.ShipKind;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Ship core. Build enough Ship Hull blocks in the build box around the core, then
 * right-click the core to assemble the flyable ship. The hull blocks and core are
 * consumed by the assembly.
 */
public final class ShipCoreBlock extends HorizontalDirectionalBlock {
    private final ShipKind kind;

    public ShipCoreBlock(BlockBehaviour.Properties properties, ShipKind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new ShipCoreBlock(properties, kind));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            int halfW = kind.boxWidth() / 2;
            int halfL = kind.boxLength() / 2;
            int hullCount = 0;
            for (int dx = -halfW; dx <= halfW; dx++) {
                for (int dz = -halfL; dz <= halfL; dz++) {
                    for (int dy = 0; dy < kind.boxHeight(); dy++) {
                        BlockPos check = pos.offset(dx, dy, dz);
                        if (level.getBlockState(check).is(ModBlocks.SHIP_HULL.get())) {
                            hullCount++;
                        }
                    }
                }
            }
            if (hullCount < kind.minHull()) {
                player.displayClientMessage(Component.translatable("message.chevron.ship_need_hull",
                        kind.displayName(), kind.minHull(), hullCount, kind.boxWidth(), kind.boxHeight(), kind.boxLength()), true);
                return InteractionResult.CONSUME;
            }
            // Remove the hull and core first, then spawn the ship.
            for (int dx = -halfW; dx <= halfW; dx++) {
                for (int dz = -halfL; dz <= halfL; dz++) {
                    for (int dy = 0; dy < kind.boxHeight(); dy++) {
                        BlockPos clear = pos.offset(dx, dy, dz);
                        if (level.getBlockState(clear).is(ModBlocks.SHIP_HULL.get())) {
                            level.setBlock(clear, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }
            level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            ShipEntity ship = ModEntities.SHIP.get().create(level);
            if (ship == null) {
                player.displayClientMessage(Component.translatable("message.chevron.ship_failed"), true);
                return InteractionResult.CONSUME;
            }
            ship.setKind(kind);
            ship.setPos(pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5);
            ship.setYRot(state.getValue(FACING).toYRot());
            ship.setXRot(0.0F);
            level.addFreshEntity(ship);
            player.startRiding(ship);
            player.displayClientMessage(Component.translatable("message.chevron.ship_assembled", kind.displayName()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public ShipKind kind() {
        return kind;
    }
}
