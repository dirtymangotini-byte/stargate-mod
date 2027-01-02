package com.chevron.mod.block;

import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.network.DiscoveryPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Cartouche stone. Lists the show gate addresses when read and marks them as
 * discovered in the Address Book. A MALP remote can also read it from a distance.
 */
public final class CartoucheBlock extends Block {
    public CartoucheBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
            reveal(serverLevel, serverPlayer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Lists all show addresses in chat and adds them to the discovered set. */
    public static List<String> reveal(ServerLevel level, ServerPlayer player) {
        GateSavedData saved = GateSavedData.get(level);
        List<String> listed = new ArrayList<>();
        for (GateAddress address : GateAddresses.SHOW_WORLDS) {
            saved.discover(address.id());
            String line = address.displayName().getString() + ": " + GateAddresses.formatSymbols(address.symbols());
            listed.add(line);
            player.displayClientMessage(Component.translatable("message.chevron.cartouche_line", line), false);
        }
        player.displayClientMessage(Component.translatable("message.chevron.cartouche_read", listed.size()), true);
        if (player.level() instanceof ServerLevel) {
            PacketDistributor.sendToPlayer(player, new DiscoveryPayload(saved.discoveryCsv(), saved.lastWorldId()));
        }
        return listed;
    }

    /** Finds and reads a Cartouche stone within radius of a point (used by the MALP remote). */
    public static List<String> readNearby(ServerLevel level, Vec3 around, double radius, ServerPlayer reader) {
        BlockPos centre = BlockPos.containing(around);
        int r = (int) Math.ceil(radius);
        BlockPos best = null;
        double bestDist = radius * radius;
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-r, -r, -r), centre.offset(r, r, r))) {
            if (level.getBlockState(pos).is(com.chevron.mod.registry.ModBlocks.CARTOUCHE.get())) {
                double d = pos.distSqr(centre);
                if (d <= bestDist) {
                    bestDist = d;
                    best = pos.immutable();
                }
            }
        }
        if (best == null) {
            return List.of();
        }
        playerFeedback(level, reader, best);
        return reveal(level, reader);
    }

    private static void playerFeedback(ServerLevel level, ServerPlayer reader, BlockPos pos) {
        level.playSound(null, reader.getX(), reader.getY(), reader.getZ(),
                com.chevron.mod.registry.ModSounds.MANUAL_PAGE.get(),
                net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.0F);
    }
}
