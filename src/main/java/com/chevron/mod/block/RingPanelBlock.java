package com.chevron.mod.block;

import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import com.chevron.mod.menu.RingMenu;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Ring Panel: right-click opens the Transport Rings pairing screen for the nearest ring platform. */
public final class RingPanelBlock extends Block {
    public static final MapCodec<RingPanelBlock> CODEC = simpleCodec(RingPanelBlock::new);

    public RingPanelBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BlockPos ringPos = nearestRing(level, pos, 8);
            if (ringPos == null) {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.rings_panel_none"), true);
            } else {
                RingMenu.open(serverPlayer, ringPos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static BlockPos nearestRing(Level level, BlockPos around, int radius) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos p = around.offset(dx, dy, dz);
                    if (level.getBlockState(p).is(com.chevron.mod.registry.ModBlocks.TRANSPORT_RINGS.get())
                            || level.getBlockState(p).is(com.chevron.mod.registry.ModBlocks.ANCIENT_RINGS.get())
                            || level.getBlockState(p).is(com.chevron.mod.registry.ModBlocks.GOAULD_RINGS.get())) {
                        if (level.getBlockEntity(p) instanceof TransportRingsBlockEntity) {
                            double dist = p.distSqr(around);
                            if (dist < bestDist) {
                                bestDist = dist;
                                best = p.immutable();
                            }
                        }
                    }
                }
            }
        }
        return best;
    }
}
