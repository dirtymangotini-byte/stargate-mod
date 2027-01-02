package com.chevron.mod.block;

import com.chevron.mod.endgame.ExpeditionRun;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Deepest expedition reward cache. Looting it starts the escape hazard. */
public final class ExpeditionCacheBlock extends Block {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    public ExpeditionCacheBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if (state.getValue(OPEN)) {
                serverPlayer.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.chevron.expedition_cache_empty"), true);
                return InteractionResult.CONSUME;
            }
            level.setBlock(pos, state.setValue(OPEN, true), 3);
            ExpeditionRun.lootCache(serverLevel, serverPlayer, pos);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }
}
