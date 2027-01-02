package com.chevron.mod.item;

import com.chevron.mod.block.GateBuilder;
import com.chevron.mod.block.GateFrameBlock;
import com.chevron.mod.block.StargateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Assembles gate frames and changes the visual variant of a gate. */
public final class ScrewdriverItem extends Item {
    public ScrewdriverItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (state.getBlock() instanceof GateFrameBlock) {
            if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                boolean ok = GateBuilder.assemble(serverLevel, pos, player);
                if (ok && player != null && context.getItemInHand().isDamageableItem()) {
                    context.getItemInHand().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                }
                return ok ? InteractionResult.CONSUME : InteractionResult.FAIL;
            }
            return InteractionResult.sidedSuccess(true);
        }
        if (state.hasProperty(StargateBlock.VARIANT)) {
            if (!level.isClientSide) {
                int next = (state.getValue(StargateBlock.VARIANT) + 1) % 3;
                level.setBlock(pos, state.setValue(StargateBlock.VARIANT, next), 3);
                if (player != null) {
                    player.displayClientMessage(Component.translatable("message.chevron.gate_variant", next + 1), true);
                    if (context.getItemInHand().isDamageableItem()) {
                        context.getItemInHand().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                    }
                }
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(),
                        net.minecraft.sounds.SoundSource.PLAYERS, 0.7F, 1.2F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
