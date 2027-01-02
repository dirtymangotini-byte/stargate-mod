package com.chevron.mod.item;

import com.chevron.mod.block.TransportRingsBlock;
import com.chevron.mod.block.entity.TransportRingsBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/** Dimensional module: install on a Transport Rings platform to allow links across dimensions. */
public final class RingDimensionalModuleItem extends Item {
    public RingDimensionalModuleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level.getBlockState(context.getClickedPos()).getBlock() instanceof TransportRingsBlock)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(context.getClickedPos()) instanceof TransportRingsBlockEntity rings) {
            if (rings.hasDimensionalModule()) {
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("message.chevron.rings_module_present"), true);
                }
                return InteractionResult.CONSUME;
            }
            rings.setDimensionalModule(true);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.chevron.rings_module_installed"), true);
                if (!context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.ring_module").withStyle(ChatFormatting.GRAY));
    }
}
