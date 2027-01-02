package com.chevron.mod.item;

import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Upgrades a gate to the next gate family. */
public final class GateUpgradeCrystalItem extends Item {
    public GateUpgradeCrystalItem(Properties properties) {
        super(properties);
    }

    public static Block nextFamily(Block current) {
        if (current == ModBlocks.STARGATE.get()) {
            return ModBlocks.PEGASUS_STARGATE.get();
        }
        if (current == ModBlocks.PEGASUS_STARGATE.get()) {
            return ModBlocks.UNIVERSE_STARGATE.get();
        }
        if (current == ModBlocks.UNIVERSE_STARGATE.get()) {
            return ModBlocks.TOLLAN_STARGATE.get();
        }
        if (current == ModBlocks.TOLLAN_STARGATE.get()) {
            return ModBlocks.CLASSIC_STARGATE.get();
        }
        return ModBlocks.STARGATE.get();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof StargateBlock)) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            if (level.getBlockEntity(pos) instanceof StargateBlockEntity gate && gate.getState() != GateState.IDLE) {
                if (player != null) {
                    player.displayClientMessage(Component.translatable("message.chevron.gate_upgrade_busy"), true);
                }
                return InteractionResult.FAIL;
            }
            Block target = nextFamily(state.getBlock());
            BlockState next = target.defaultBlockState()
                    .setValue(StargateBlock.FACING, state.getValue(StargateBlock.FACING))
                    .setValue(StargateBlock.LIT, false)
                    .setValue(StargateBlock.VARIANT, state.getValue(StargateBlock.VARIANT));
            level.setBlock(pos, next, 3);
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.chevron.gate_upgraded",
                        Component.translatable("gate.chevron.family." + target.getDescriptionId().replace("block.chevron.", ""))), true);
            }
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
