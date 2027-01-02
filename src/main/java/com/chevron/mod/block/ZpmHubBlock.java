package com.chevron.mod.block;

import com.chevron.mod.block.entity.ZpmHubBlockEntity;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** ZPM Hub. Right-click with a ZPM to store it; sneak-use empty hand to take one. */
public final class ZpmHubBlock extends Block implements EntityBlock {
    public static final MapCodec<ZpmHubBlock> CODEC = simpleCodec(ZpmHubBlock::new);

    public ZpmHubBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.ZPM.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ZpmHubBlockEntity hub) {
            if (hub.addZpm(stack)) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                player.displayClientMessage(Component.translatable("message.chevron.zpm_hub_stored",
                        hub.zpms().size(), ZpmHubBlockEntity.MAX_ZPMS, hub.totalCharge()), true);
            } else {
                player.displayClientMessage(Component.translatable("message.chevron.zpm_hub_full"), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ZpmHubBlockEntity hub) {
            if (player.isShiftKeyDown()) {
                ItemStack out = hub.removeZpm();
                if (out != null) {
                    if (!player.addItem(out)) {
                        player.drop(out, false);
                    }
                    player.displayClientMessage(Component.translatable("message.chevron.zpm_hub_removed",
                            ZpmItem.getChargePercent(out)), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.chevron.zpm_hub_empty"), true);
                }
            } else {
                player.displayClientMessage(Component.translatable("message.chevron.zpm_hub_status",
                        hub.zpms().size(), ZpmHubBlockEntity.MAX_ZPMS, hub.totalCharge(), hub.availableFe()), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ZpmHubBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, be) -> {
            if (be instanceof ZpmHubBlockEntity hub) {
                ZpmHubBlockEntity.tick(tickLevel, tickPos, tickState, hub);
            }
        };
    }
}
