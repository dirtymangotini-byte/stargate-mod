package com.chevron.mod.block;

import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.item.RingRemoteItem;
import com.chevron.mod.registry.ModSounds;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Transport rings platform in Ancient or Goa'uld style. Right-click to activate and move
 * entities to a linked ring. In glyph-address mode, hold a Ring Remote with a stored
 * address. A Ring Panel or Ring Remote opens the pairing screen.
 */
public final class TransportRingsBlock extends Block implements EntityBlock {
    public static final MapCodec<TransportRingsBlock> CODEC = simpleCodec(TransportRingsBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public enum RingStyle {
        ANCIENT, GOAULD
    }

    private final RingStyle style;

    public TransportRingsBlock(Properties properties) {
        this(properties, RingStyle.GOAULD);
    }

    public TransportRingsBlock(Properties properties, RingStyle style) {
        super(properties);
        this.style = style;
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
    }

    public RingStyle style() {
        return style;
    }

    public SoundEvent teleportSound() {
        return style == RingStyle.ANCIENT ? ModSounds.RINGS_ANCIENT.get() : ModSounds.RINGS_GOAULD.get();
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    public static Component noPowerMessage(int have) {
        return Component.translatable("message.chevron.rings_no_power",
                com.chevron.mod.ChevronConfig.RINGS_TELEPORT_COST.get(), have);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable net.minecraft.world.entity.LivingEntity placer,
                               ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof TransportRingsBlockEntity rings) {
            rings.setOwner(player.getGameProfile().getName());
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof TransportRingsBlockEntity rings) {
            if (rings.isActive()) {
                player.displayClientMessage(Component.translatable("message.chevron.rings_busy"), true);
                return InteractionResult.CONSUME;
            }
            if (!rings.canUse(player)) {
                player.displayClientMessage(Component.translatable("message.chevron.rings_access_denied"), true);
                return InteractionResult.CONSUME;
            }
            String address = null;
            if (com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.get()) {
                address = storedAddress(player);
                if (address.isBlank()) {
                    player.displayClientMessage(Component.translatable("message.chevron.rings_need_glyph"), true);
                    return InteractionResult.CONSUME;
                }
            }
            if (ChevronEnergy.hasAdjacentFeSource(level, pos)) {
                int have = rings.getEnergyStorage().getEnergyStored();
                if (have < com.chevron.mod.ChevronConfig.RINGS_TELEPORT_COST.get()) {
                    player.displayClientMessage(noPowerMessage(have), true);
                    return InteractionResult.CONSUME;
                }
                rings.getEnergyStorage().useEnergy(com.chevron.mod.ChevronConfig.RINGS_TELEPORT_COST.get());
                rings.setChanged();
            }
            if (rings.startWithAddress(address)) {
                player.displayClientMessage(Component.translatable("message.chevron.rings_started"), true);
            } else {
                player.displayClientMessage(Component.translatable(address == null || address.isBlank()
                        ? "message.chevron.rings_no_pair" : "message.chevron.rings_bad_glyph"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static String storedAddress(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof RingRemoteItem) {
                String address = RingRemoteItem.getStoredAddress(stack);
                if (!address.isBlank()) {
                    return address;
                }
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.getItem() instanceof RingRemoteItem) {
            String address = RingRemoteItem.getStoredAddress(offhand);
            if (!address.isBlank()) {
                return address;
            }
        }
        return "";
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TransportRingsBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof TransportRingsBlockEntity rings) {
                TransportRingsBlockEntity.tick(tickLevel, tickPos, tickState, rings);
            }
        };
    }
}
