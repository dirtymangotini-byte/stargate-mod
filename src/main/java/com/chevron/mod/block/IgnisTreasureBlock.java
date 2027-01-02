package com.chevron.mod.block;

import com.chevron.mod.world.WorldRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Ignis forge treasure. Taking it turns the lava world hostile and gives the star shard. */
public final class IgnisTreasureBlock extends Block {
    public IgnisTreasureBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        take(serverLevel, serverPlayer, pos);
        return InteractionResult.CONSUME;
    }

    /** Takes the treasure: removes the block, gives a star shard and makes Ignis hostile. */
    public static boolean take(ServerLevel level, ServerPlayer player, BlockPos pos) {
        if (!level.getBlockState(pos).is(com.chevron.mod.registry.ModBlocks.IGNIS_TREASURE.get())) {
            return false;
        }
        level.removeBlock(pos, false);
        player.getInventory().placeItemBackInInventory(
                new ItemStack(com.chevron.mod.registry.ModItems.STAR_SHARD.get(), 1));
        WorldRules.takeIgnisTreasure(level, player, pos);
        return true;
    }
}
