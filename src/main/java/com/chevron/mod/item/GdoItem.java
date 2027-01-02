package com.chevron.mod.item;

import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * GDO and field transceiver. Both carry a short code in item data. Use on a Stargate to
 * ask for the iris to open; sneak-use to ask for it to close. The gate accepts, denies or
 * closes and sends a reply message to the traveller.
 */
public final class GdoItem extends Item {
    public static final String DEFAULT_CODE = "SGC-1";
    private final boolean transceiver;

    public GdoItem(Properties properties, boolean transceiver) {
        super(properties);
        this.transceiver = transceiver;
    }

    public boolean isTransceiver() {
        return transceiver;
    }

    public static String getCode(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String code = tag.getString("GdoCode");
        return code.isBlank() ? DEFAULT_CODE : code;
    }

    public static void setCode(ItemStack stack, String code) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putString("GdoCode", code == null || code.isBlank() ? DEFAULT_CODE : code.trim());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable(transceiver
                    ? "message.chevron.transceiver_code" : "message.chevron.gdo_code", getCode(stack)), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof StargateBlock)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level instanceof ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof StargateBlockEntity gate) {
            String code = getCode(context.getItemInHand());
            boolean close = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
            String result = gate.evaluateGdo(code, close);
            if (context.getPlayer() != null) {
                String key = switch (result) {
                    case "accept" -> "message.chevron.gdo_accept";
                    case "close" -> "message.chevron.gdo_close";
                    default -> "message.chevron.gdo_deny";
                };
                context.getPlayer().displayClientMessage(Component.translatable(key, code), true);
            }
            level.playSound(null, pos, "accept".equals(result) || "close".equals(result)
                            ? net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE
                            : net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS.value(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.7F, "deny".equals(result) ? 0.6F : 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.gdo", getCode(stack)).withStyle(ChatFormatting.GRAY));
    }
}
