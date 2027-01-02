package com.chevron.mod.item;

import com.chevron.mod.entity.MalpEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * MALP remote. Right-click a MALP to link it. Use to open the control screen.
 * Sneak + use sends a scan of the linked MALP to chat.
 */
public final class MalpRemoteItem extends Item {
    public static final String LINK_TAG = "Malp";

    public MalpRemoteItem(Properties properties) {
        super(properties);
    }

    public static void setLinked(ItemStack stack, UUID uuid) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(LINK_TAG, uuid.toString()));
    }

    @Nullable
    public static UUID getLinked(ItemStack stack) {
        String raw = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString(LINK_TAG);
        if (raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    @Nullable
    public static MalpEntity findLinked(ServerLevel level, ItemStack stack) {
        UUID uuid = getLinked(stack);
        if (uuid == null) {
            return null;
        }
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (entity instanceof MalpEntity malp && malp.isAlive() && malp.getUUID().equals(uuid)) {
                return malp;
            }
        }
        return null;
    }

    @Nullable
    public static MalpEntity findInHand(ServerLevel level, Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(com.chevron.mod.registry.ModItems.MALP_REMOTE.get())) {
                return findLinked(level, stack);
            }
        }
        return null;
    }

    public static Component scanMessage(ServerLevel level, MalpEntity malp) {
        BlockState below = level.getBlockState(malp.blockPosition().below());
        BlockState body = level.getBlockState(malp.blockPosition());
        int light = level.getMaxLocalRawBrightness(malp.blockPosition());
        return Component.translatable("message.chevron.malp_scan",
                String.format("%.0f", malp.getHealth()), String.format("%.0f", malp.getMaxHealth()),
                String.format("%.1f", malp.getX()), String.format("%.1f", malp.getY()), String.format("%.1f", malp.getZ()),
                level.dimension().location().toString(),
                below.getBlock().getName().getString(), body.getBlock().getName().getString(), light);
    }

    public static void scan(ServerLevel level, Player player, MalpEntity malp) {
        player.displayClientMessage(scanMessage(level, malp), false);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                com.chevron.mod.registry.ModSounds.MANUAL_PAGE.get(), net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.2F);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            if (!player.isShiftKeyDown()) {
                com.chevron.mod.client.MalpClient.open();
                return InteractionResultHolder.success(stack);
            }
            return InteractionResultHolder.pass(stack);
        }
        if (player.isShiftKeyDown() && level instanceof ServerLevel serverLevel) {
            MalpEntity malp = findLinked(serverLevel, stack);
            if (malp == null) {
                player.displayClientMessage(Component.translatable(getLinked(stack) == null
                        ? "message.chevron.malp_not_linked" : "message.chevron.malp_missing"), true);
                return InteractionResultHolder.fail(stack);
            }
            scan(serverLevel, player, malp);
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                java.util.List<String> cartouche = com.chevron.mod.block.CartoucheBlock.readNearby(
                        serverLevel, malp.position(), 64.0, serverPlayer);
                if (!cartouche.isEmpty()) {
                    serverPlayer.displayClientMessage(Component.translatable("message.chevron.malp_cartouche_read",
                            malp.getX(), malp.getY(), malp.getZ(), cartouche.size()), true);
                } else {
                    serverPlayer.displayClientMessage(Component.translatable("message.chevron.malp_no_cartouche"), true);
                }
            }
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        UUID linked = getLinked(stack);
        tooltip.add((linked == null
                ? Component.translatable("tooltip.chevron.malp_remote_unlinked")
                : Component.translatable("tooltip.chevron.malp_remote_linked")).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.chevron.malp_remote_help").withStyle(ChatFormatting.GRAY));
    }
}
