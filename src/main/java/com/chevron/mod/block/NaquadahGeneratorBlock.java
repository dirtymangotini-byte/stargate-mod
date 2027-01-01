package com.chevron.mod.block;

import com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity;
import com.chevron.mod.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Naquadah generator. Feed it naquadah ingots, raw naquadah or naquadah blocks to make power.
 * It sends a redstone signal while fuelled and powers a nearby reactor controller.
 */
public final class NaquadahGeneratorBlock extends Block implements EntityBlock {
    public static final MapCodec<NaquadahGeneratorBlock> CODEC = simpleCodec(NaquadahGeneratorBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public NaquadahGeneratorBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(LIT) ? 15 : 0;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(ModItems.ZPM.get())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof NaquadahGeneratorBlockEntity generator) {
                generator.chargeZpm(stack, player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        int ticks = fuelTicksFor(stack);
        if (ticks <= 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof NaquadahGeneratorBlockEntity generator) {
            generator.addFuel(ticks);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.displayClientMessage(Component.translatable("message.chevron.generator_fuelled",
                    generator.getFuelSeconds()), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static int fuelTicksFor(ItemStack stack) {
        if (stack.is(ModItems.REFINED_NAQUADAH.get())) {
            return 4000;
        }
        if (stack.is(ModItems.NAQUADRIA_INGOT.get())) {
            return 2400;
        }
        if (stack.is(ModItems.NAQUADAH_INGOT.get())) {
            return 1200;
        }
        if (stack.is(ModItems.RAW_NAQUADAH.get())) {
            return 600;
        }
        if (stack.is(ModItems.NAQUADAH_BLOCK.get())) {
            return 10800;
        }
        return 0;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof NaquadahGeneratorBlockEntity generator) {
            if (generator.getFuelTicks() > 0) {
                player.displayClientMessage(Component.translatable("message.chevron.generator_fuel_status",
                        generator.getFuelSeconds()), true);
                player.displayClientMessage(Component.translatable("message.chevron.generator_buffer_status",
                        generator.getEnergyStorage().getEnergyStored(),
                        generator.getEnergyStorage().getMaxEnergyStored()), true);
            } else {
                player.displayClientMessage(Component.translatable("message.chevron.generator_no_fuel"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NaquadahGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof NaquadahGeneratorBlockEntity generator) {
                NaquadahGeneratorBlockEntity.tick(tickLevel, tickPos, tickState, generator);
            }
        };
    }
}
