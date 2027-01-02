package com.chevron.mod.block;

import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.item.NotebookItem;
import com.chevron.mod.network.DiscoveryPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Cartouche stone. Lists gate addresses in six, seven or eight symbol form. A block
 * can have a point of origin mark and can have its last symbol missing.
 */
public final class CartoucheBlock extends Block {
    public static final IntegerProperty SYMBOLS = IntegerProperty.create("symbols", 0, 8);
    public static final BooleanProperty ORIGIN = BooleanProperty.create("origin");
    public static final BooleanProperty MISSING = BooleanProperty.create("missing");

    public CartoucheBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(SYMBOLS, 0).setValue(ORIGIN, true)
                .setValue(MISSING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SYMBOLS, ORIGIN, MISSING);
    }

    /** One address written on a cartouche. */
    public record Entry(String worldId, String name, int[] symbols, boolean origin, boolean hidden, boolean complete) {
    }

    public static List<Entry> entries(BlockState state) {
        int length = state.getValue(SYMBOLS);
        boolean origin = state.getValue(ORIGIN);
        boolean missing = state.getValue(MISSING);
        List<Entry> out = new ArrayList<>();
        for (GateAddress address : GateAddresses.SHOW_WORLDS) {
            int[] symbols = address.symbols();
            if (length == 0) {
                // Legacy cartouche with no fixed form: list every show address in full.
                out.add(new Entry(address.id(), address.displayName().getString(), symbols.clone(), origin, missing, !missing));
            } else if (length == 7 && symbols.length == 7) {
                out.add(new Entry(address.id(), address.displayName().getString(), symbols.clone(), origin, missing, !missing));
            } else if (length == 8 && symbols.length == 8) {
                out.add(new Entry(address.id(), address.displayName().getString(), symbols.clone(), origin, missing, !missing));
            } else if (length == 6 && symbols.length == 7 && out.size() < 3) {
                int[] six = java.util.Arrays.copyOf(symbols, 6);
                out.add(new Entry(address.id(), address.displayName().getString(), six, origin, true, false));
            }
        }
        return out;
    }

    public static String formatSymbols(int[] symbols, boolean hidden) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < symbols.length; i++) {
            if (i > 0) {
                sb.append('-');
            }
            if (hidden && i == symbols.length - 1) {
                sb.append("??");
            } else {
                sb.append(String.format("%02d", symbols[i] + 1));
            }
        }
        return sb.toString();
    }

    public static String line(Entry entry) {
        return entry.name() + ": " + formatSymbols(entry.symbols(), entry.hidden())
                + (entry.origin() ? " (PoO)" : " (no PoO)");
    }

    public static String csv(int[] symbols) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < symbols.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(symbols[i]);
        }
        return sb.toString();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (main.is(com.chevron.mod.registry.ModItems.HAMMER.get()) || off.is(com.chevron.mod.registry.ModItems.HAMMER.get())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
            if (main.is(com.chevron.mod.registry.ModItems.NOTEBOOK.get()) || off.is(com.chevron.mod.registry.ModItems.NOTEBOOK.get())) {
                ItemStack notebook = main.is(com.chevron.mod.registry.ModItems.NOTEBOOK.get()) ? main : off;
                int count = NotebookItem.record(notebook, entries(state));
                player.displayClientMessage(Component.translatable("message.chevron.notebook_recorded", count), true);
            } else {
                reveal(serverLevel, serverPlayer, state);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Lists all addresses for this cartouche form, adds full ones to the discovered set. */
    public static List<String> reveal(ServerLevel level, ServerPlayer player, BlockState state) {
        GateSavedData saved = GateSavedData.get(level);
        List<Entry> entries = entries(state);
        List<String> listed = new ArrayList<>();
        for (Entry entry : entries) {
            String text = line(entry);
            listed.add(text);
            if (entry.complete()) {
                saved.discover(entry.worldId());
            }
            player.displayClientMessage(Component.translatable("message.chevron.cartouche_line", text), false);
        }
        player.displayClientMessage(Component.translatable("message.chevron.cartouche_read", listed.size()), true);
        if (player.level() instanceof ServerLevel) {
            PacketDistributor.sendToPlayer(player, new DiscoveryPayload(saved.discoveryCsv(), saved.lastWorldId()));
        }
        return listed;
    }

    /** Keeps the old read path for the default seven-symbol cartouche. */
    public static List<String> reveal(ServerLevel level, ServerPlayer player) {
        return reveal(level, player, level.getBlockState(BlockPos.containing(player.position())).is(
                com.chevron.mod.registry.ModBlocks.CARTOUCHE.get())
                ? level.getBlockState(BlockPos.containing(player.position()))
                : com.chevron.mod.registry.ModBlocks.CARTOUCHE.get().defaultBlockState());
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
        return reveal(level, reader, level.getBlockState(best));
    }

    /** Chips the first address free as a page item and removes the cartouche. */
    public static boolean chip(ServerLevel level, BlockPos pos, ServerPlayer player) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CartoucheBlock)) {
            return false;
        }
        List<Entry> entries = entries(state);
        if (entries.isEmpty()) {
            return false;
        }
        Entry entry = entries.get(0);
        ItemStack page = com.chevron.mod.item.CartouchePageItem.withEntry(
                entry.name(), entry.worldId(), entry.symbols(), entry.origin(), entry.hidden());
        Block.popResource(level, pos, page);
        level.removeBlock(pos, false);
        level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                net.minecraft.sounds.SoundEvents.STONE_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.1F);
        return true;
    }

    private static void playerFeedback(ServerLevel level, ServerPlayer reader, BlockPos pos) {
        level.playSound(null, reader.getX(), reader.getY(), reader.getZ(),
                com.chevron.mod.registry.ModSounds.MANUAL_PAGE.get(),
                net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.0F);
    }
}
