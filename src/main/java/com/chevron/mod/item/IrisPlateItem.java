package com.chevron.mod.item;

import com.chevron.mod.block.IrisControlBlock;
import com.chevron.mod.block.entity.IrisControlBlockEntity;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Naquadria iris plate. Use on an Iris Control console to add one iris tier (max 3). */
public final class IrisPlateItem extends Item {
    public IrisPlateItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.IRIS_CONTROL.get())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level instanceof ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof IrisControlBlockEntity console) {
            int before = console.getTier();
            if (before >= IrisControlBlockEntity.MAX_TIER) {
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("message.chevron.iris_tier_max"), true);
                }
                return InteractionResult.CONSUME;
            }
            console.setTier(before + 1);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.chevron.iris_tier_up",
                        console.getTier(), IrisControlBlockEntity.MAX_TIER,
                        IrisControlBlock.moveCostFor(level, pos)), true);
            }
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ANVIL_USE,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.7F, 1.4F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
