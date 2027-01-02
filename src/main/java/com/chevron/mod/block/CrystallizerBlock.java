package com.chevron.mod.block;

import com.chevron.mod.block.entity.CrystallizerBlockEntity;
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

/** Crystallizer. Feed liquid naquadah to grow crystals, then collect them by hand. */
public final class CrystallizerBlock extends Block implements EntityBlock {
    public static final MapCodec<CrystallizerBlock> CODEC = simpleCodec(CrystallizerBlock::new);

    public CrystallizerBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CrystallizerBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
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
                            be.getTank(), CrystallizerBlockEntity.CAPACITY), true);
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
                            be.getTank(), CrystallizerBlockEntity.CAPACITY), true);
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
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CrystallizerBlockEntity be) {
            int taken = be.takeCrystals(64);
            if (taken > 0) {
                ItemStack out = new ItemStack(ModItems.CRYSTAL.get(), taken);
                if (!player.addItem(out)) {
                    player.drop(out, false);
                }
                player.displayClientMessage(Component.translatable("message.chevron.crystallizer_collected", taken,
                        be.getTank(), CrystallizerBlockEntity.CAPACITY), true);
            } else {
                player.displayClientMessage(Component.translatable("message.chevron.crystallizer_status",
                        be.getCrystals(), be.getTank(), CrystallizerBlockEntity.CAPACITY), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrystallizerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, be) -> {
            if (be instanceof CrystallizerBlockEntity crystallizer) {
                CrystallizerBlockEntity.tick(tickLevel, tickPos, tickState, crystallizer);
            }
        };
    }
}
