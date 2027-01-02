package com.chevron.mod.block;

import com.chevron.mod.endgame.ExpeditionRun;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Expedition rest point between waves. Heals the player and clears fire. */
public final class ExpeditionRestBlock extends Block {
    public ExpeditionRestBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if (ExpeditionRun.rest(serverPlayer)) {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.expedition_rested"), false);
            } else {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.expedition_rest_locked"), true);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }
}
