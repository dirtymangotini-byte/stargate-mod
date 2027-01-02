package com.chevron.mod.item;

import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.block.StargateBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Craftable iris emitter in two tiers. Use on a Stargate to install or upgrade its iris.
 * Tier 1 is cheap and wears out quickly from heat; tier 2 holds much more heat.
 */
public final class IrisEmitterItem extends Item {
    private final int tier;

    public IrisEmitterItem(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    public int getTier() {
        return tier;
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
            if (gate.getIrisTier() >= tier) {
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(
                            Component.translatable("message.chevron.iris_emitter_worse"), true);
                }
                return InteractionResult.CONSUME;
            }
            gate.installIris(tier);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.chevron.iris_emitter_installed",
                        tier, gate.getIrisMaxHeat()), true);
            }
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1.3F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int max = tier <= 1 ? com.chevron.mod.ChevronConfig.IRIS_BASIC_MAX_HEAT.get()
                : com.chevron.mod.ChevronConfig.IRIS_ADVANCED_MAX_HEAT.get();
        tooltip.add(Component.translatable("tooltip.chevron.iris_emitter", tier, max)
                .withStyle(ChatFormatting.GRAY));
    }
}
