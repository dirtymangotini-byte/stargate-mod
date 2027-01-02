package com.chevron.mod.block;

import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Merges a complete five-by-five gate frame into a gate. The outer sixteen frame
 * blocks stay as the ring; the core frame block becomes the gate anchor.
 */
public final class GateBuilder {
    public static final int RADIUS = 2;

    public static boolean assemble(ServerLevel level, BlockPos corePos, Player player) {
        BlockState core = level.getBlockState(corePos);
        if (!(core.getBlock() instanceof GateFrameBlock) || !core.getValue(GateFrameBlock.CORE)) {
            return false;
        }
        Direction facing = core.getValue(GateFrameBlock.FACING);
        for (int a = -RADIUS; a <= RADIUS; a++) {
            for (int b = -RADIUS; b <= RADIUS; b++) {
                if (Math.max(Math.abs(a), Math.abs(b)) != RADIUS) {
                    continue;
                }
                BlockPos off = ringPos(corePos, facing, a, b);
                BlockState state = level.getBlockState(off);
                if (!(state.getBlock() instanceof GateFrameBlock)) {
                    if (player != null) {
                        player.displayClientMessage(Component.translatable("message.chevron.frame_incomplete"), true);
                    }
                    return false;
                }
            }
        }
        Direction gateFacing = facing.getAxis().isHorizontal() ? facing : (facing == Direction.UP ? Direction.NORTH : Direction.SOUTH);
        BlockState gateState = ModBlocks.STARGATE.get().defaultBlockState()
                .setValue(StargateBlock.FACING, gateFacing)
                .setValue(StargateBlock.LIT, false)
                .setValue(StargateBlock.VARIANT, 0);
        level.setBlock(corePos, gateState, 3);
        if (level.getBlockEntity(corePos) instanceof StargateBlockEntity gate) {
            gate.setFrameFacing(facing);
        }
        GateSavedData saved = GateSavedData.get(level);
        saved.register(level.dimension(), corePos);
        saved.addLog("Frame assembled at " + corePos.toShortString() + " facing " + facing.getName());
        level.playSound(null, corePos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8F, 1.3F);
        if (player instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.translatable("message.chevron.frame_assembled"), true);
        }
        return true;
    }

    public static BlockPos ringPos(BlockPos core, Direction facing, int a, int b) {
        return switch (facing.getAxis()) {
            case Y -> core.offset(a, 0, b);
            case Z -> core.offset(a, b, 0);
            case X -> core.offset(0, b, a);
        };
    }

    private GateBuilder() {
    }
}
