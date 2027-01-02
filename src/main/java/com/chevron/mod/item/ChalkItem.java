package com.chevron.mod.item;

import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.gate.GateSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Black chalk. Use it on a gate to mark the gate on the server and on its ring. */
public final class ChalkItem extends Item {
    public ChalkItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (!state.is(com.chevron.mod.registry.ModBlocks.STARGATE.get())
                && !(state.getBlock() instanceof StargateBlock)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level instanceof ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof StargateBlockEntity gate) {
            boolean on = !gate.isChalked();
            gate.setChalked(on);
            GateSavedData.get(serverLevel).setChalked(serverLevel, pos, on);
            if (player != null) {
                player.displayClientMessage(Component.translatable(on
                        ? "message.chevron.chalk_marked" : "message.chevron.chalk_cleared"), true);
            }
            level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.PLAYERS, 0.8F, 1.3F);
            if (player instanceof ServerPlayer && context.getItemInHand().isDamageableItem()) {
                context.getItemInHand().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
