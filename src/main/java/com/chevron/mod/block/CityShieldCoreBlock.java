package com.chevron.mod.block;

import com.chevron.mod.block.entity.CityShieldBlockEntity;
import com.chevron.mod.compat.ChevronEnergy;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Atlantis city shield core. Right-click to raise or lower a 24-block shield zone.
 * While active, it hurts hostile mobs in the zone and gives players resistance.
 */
public final class CityShieldCoreBlock extends Block implements EntityBlock {
    public static final MapCodec<CityShieldCoreBlock> CODEC = simpleCodec(CityShieldCoreBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public CityShieldCoreBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(ACTIVE, false);
    }

    public static Component noPowerMessage(int have) {
        return Component.translatable("message.chevron.shield_no_power",
                com.chevron.mod.ChevronConfig.SHIELD_RAISE_COST.get(), have);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level instanceof net.minecraft.server.level.ServerLevel && placer instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof CityShieldBlockEntity shield) {
            shield.setOwner(serverPlayer);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof CityShieldBlockEntity shield && !shield.canControl(player)) {
                player.displayClientMessage(Component.translatable("message.chevron.shield_guest_denied"), true);
                return InteractionResult.sidedSuccess(false);
            }
            if (player.isShiftKeyDown() && level.getBlockEntity(pos) instanceof CityShieldBlockEntity shield) {
                shield.setKeepLoaded(!shield.isKeepLoaded());
                player.displayClientMessage(Component.translatable(shield.isKeepLoaded()
                        ? "message.chevron.shield_keep_on" : "message.chevron.shield_keep_off"), true);
                return InteractionResult.sidedSuccess(false);
            }
            boolean active = !state.getValue(ACTIVE);
            if (active && ChevronEnergy.hasAdjacentFeSource(level, pos)
                    && level.getBlockEntity(pos) instanceof CityShieldBlockEntity shield) {
                int have = shield.getEnergyStorage().getEnergyStored();
                if (have < com.chevron.mod.ChevronConfig.SHIELD_RAISE_COST.get()) {
                    player.displayClientMessage(noPowerMessage(have), true);
                    return InteractionResult.sidedSuccess(false);
                }
                shield.getEnergyStorage().useEnergy(com.chevron.mod.ChevronConfig.SHIELD_RAISE_COST.get());
                shield.setChanged();
            }
            level.setBlock(pos, state.setValue(ACTIVE, active), 3);
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                com.chevron.mod.compat.FtbQuestsCompat.onShield(serverLevel, pos, active);
            }
            player.displayClientMessage(Component.translatable(active
                    ? "message.chevron.shield_on" : "message.chevron.shield_off"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CityShieldBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof CityShieldBlockEntity shield) {
                CityShieldBlockEntity.tick(tickLevel, tickPos, tickState, shield);
            }
        };
    }
}
