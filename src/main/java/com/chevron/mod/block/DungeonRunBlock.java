package com.chevron.mod.block;

import com.chevron.mod.api.ChevronApiHooks;
import com.chevron.mod.block.entity.DungeonRunBlockEntity;
import com.chevron.mod.endgame.DungeonRuns;
import com.chevron.mod.item.AddressTabletItem;
import com.chevron.mod.network.DungeonRunPayload;
import com.chevron.mod.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Seeded dungeon-run block. Right-click with an address tablet to store the address.
 * Right-click with an empty hand to generate the run and open the result screen.
 */
public final class DungeonRunBlock extends BaseEntityBlock {
    public static final MapCodec<DungeonRunBlock> CODEC = simpleCodec(DungeonRunBlock::new);

    public DungeonRunBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DungeonRunBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof DungeonRunBlockEntity block)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof AddressTabletItem) {
            String name = AddressTabletItem.name(held).trim().toLowerCase().replace(' ', '_');
            block.setAddress(name);
            serverPlayer.displayClientMessage(Component.translatable("message.chevron.dungeon_address_set", name), true);
            return InteractionResult.CONSUME;
        }
        DungeonRuns.Run run = block.run();
        ChevronApiHooks.dungeonRun(serverPlayer, run.title());
        PacketDistributor.sendToPlayer(serverPlayer, new DungeonRunPayload(run.toText(), run.title()));
        return InteractionResult.CONSUME;
    }
}
