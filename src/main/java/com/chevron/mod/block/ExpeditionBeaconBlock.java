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

/** Expedition wave beacon. Each beacon starts one of the three enemy waves. */
public final class ExpeditionBeaconBlock extends Block {
    private final int wave;

    public ExpeditionBeaconBlock(Properties properties, int wave) {
        super(properties);
        this.wave = wave;
    }

    public int wave() {
        return wave;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            boolean ok = ExpeditionRun.startWave(serverLevel, serverPlayer, wave, pos);
            if (!ok) {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.expedition_wave_locked", wave), true);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }
}
