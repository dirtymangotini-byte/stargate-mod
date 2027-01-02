package com.chevron.mod.block;

import com.chevron.mod.block.entity.LiquidizerBlockEntity;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

/** Liquidizer. Feed raw naquadah to fill its tank with liquid naquadah. */
public final class LiquidizerBlock extends Block implements EntityBlock {
    public static final MapCodec<LiquidizerBlock> CODEC = simpleCodec(LiquidizerBlock::new);

    public LiquidizerBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof LiquidizerBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(ModItems.RAW_NAQUADAH.get())) {
            if (!level.isClientSide) {
                int added = be.addRaw(stack.getCount());
                if (added > 0 && !player.getAbilities().instabuild) {
                    stack.shrink(added);
                }
                player.displayClientMessage(Component.translatable("message.chevron.liquidizer_raw",
                        be.getRaw(), be.getTank(), LiquidizerBlockEntity.CAPACITY), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(ModItems.LIQUID_NAQUADAH_BUCKET.get())) {
            if (!level.isClientSide) {
                int added = be.addFluid(1000);
                if (added >= 1000) {
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    player.addItem(new ItemStack(Items.BUCKET));
                    player.displayClientMessage(Component.translatable("message.chevron.tank_filled",
                            be.getTank(), LiquidizerBlockEntity.CAPACITY), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.chevron.tank_full"), true);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.BUCKET)) {
            if (!level.isClientSide) {
                int drained = be.drainFluid(1000);
                if (drained >= 1000) {
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    player.addItem(new ItemStack(ModItems.LIQUID_NAQUADAH_BUCKET.get()));
                    player.displayClientMessage(Component.translatable("message.chevron.tank_drained",
                            be.getTank(), LiquidizerBlockEntity.CAPACITY), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.chevron.tank_empty"), true);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof LiquidizerBlockEntity be) {
            player.displayClientMessage(Component.translatable("message.chevron.liquidizer_status",
                    be.getRaw(), be.getTank(), LiquidizerBlockEntity.CAPACITY), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LiquidizerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, be) -> {
            if (be instanceof LiquidizerBlockEntity liquidizer) {
                LiquidizerBlockEntity.tick(tickLevel, tickPos, tickState, liquidizer);
            }
        };
    }
}
