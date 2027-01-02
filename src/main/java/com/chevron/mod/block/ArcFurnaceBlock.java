package com.chevron.mod.block;

import com.chevron.mod.block.entity.ArcFurnaceBlockEntity;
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

/** Arc Furnace. Makes plates, rods and nugget-efficient ingots. */
public final class ArcFurnaceBlock extends Block implements EntityBlock {
    public static final MapCodec<ArcFurnaceBlock> CODEC = simpleCodec(ArcFurnaceBlock::new);

    public ArcFurnaceBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ArcFurnaceBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (ArcFurnaceBlockEntity.recipeFor(stack.getItem()) == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            int added = be.insert(stack);
            if (added > 0 && !player.getAbilities().instabuild) {
                stack.shrink(added);
            }
            player.displayClientMessage(Component.translatable("message.chevron.arc_furnace_input",
                    be.getInputCount(), be.getProgress(), ArcFurnaceBlockEntity.TICKS_PER_CRAFT), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ArcFurnaceBlockEntity be) {
            ItemStack out = be.collect();
            if (!out.isEmpty()) {
                if (!player.addItem(out)) {
                    player.drop(out, false);
                }
                player.displayClientMessage(Component.translatable("message.chevron.arc_furnace_collected",
                        out.getCount(), out.getHoverName()), true);
            } else {
                player.displayClientMessage(Component.translatable("message.chevron.arc_furnace_status",
                        be.getInputCount(), be.getProgress(), ArcFurnaceBlockEntity.TICKS_PER_CRAFT), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArcFurnaceBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, be) -> {
            if (be instanceof ArcFurnaceBlockEntity furnace) {
                ArcFurnaceBlockEntity.tick(tickLevel, tickPos, tickState, furnace);
            }
        };
    }
}
