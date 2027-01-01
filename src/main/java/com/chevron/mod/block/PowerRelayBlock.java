package com.chevron.mod.block;

import com.chevron.mod.block.entity.PowerRelayBlockEntity;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Power Relay: stores FE, pushes it to adjacent FE blocks and links to another relay. */
public class PowerRelayBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final MapCodec<PowerRelayBlock> CODEC = simpleCodec(PowerRelayBlock::new);

    public PowerRelayBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PowerRelayBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.POWER_RELAY.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> PowerRelayBlockEntity.tick(lvl, pos, st, (PowerRelayBlockEntity) be);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(ModItems.ZPM.get())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof PowerRelayBlockEntity relay) {
                relay.chargeZpm(stack, player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (player.isShiftKeyDown() && stack.isEmpty()) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof PowerRelayBlockEntity relay) {
                relay.toggleLink(player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PowerRelayBlockEntity relay) {
            if (player.isShiftKeyDown()) {
                relay.toggleLink(player);
            } else {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "message.chevron.relay_status", relay.getEnergyStorage().getEnergyStored(),
                        com.chevron.mod.ChevronConfig.RELAY_CAPACITY.get()), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
