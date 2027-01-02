package com.chevron.mod.item;

import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.gate.GateSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Gate Configurator. Each click sets one gate option in turn. */
public final class GateConfiguratorItem extends Item {
    public GateConfiguratorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof StargateBlock)) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            GateSavedData saved = GateSavedData.get(serverLevel);
            GateSavedData.GateSettings settings = saved.settingsMutable(serverLevel, pos);
            if (player != null && player.isShiftKeyDown()) {
                saved.setZpmOnly(serverLevel, pos, !saved.isZpmOnly(serverLevel, pos));
                player.displayClientMessage(Component.translatable("message.chevron.configurator_zpm_only",
                        saved.isZpmOnly(serverLevel, pos) ? "on" : "off"), true);
                saved.setDirty();
                level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            int mode = settings.configuratorMode % 4;
            switch (mode) {
                case 0 -> {
                    saved.setOneWay(serverLevel, pos, !saved.isOneWay(serverLevel, pos));
                    if (player != null) {
                        player.displayClientMessage(Component.translatable("message.chevron.configurator_one_way",
                                saved.isOneWay(serverLevel, pos) ? "on" : "off"), true);
                    }
                }
                case 1 -> {
                    saved.setAddressFilter(serverLevel, pos, !saved.isAddressFilter(serverLevel, pos));
                    if (player != null) {
                        player.displayClientMessage(Component.translatable("message.chevron.configurator_filter",
                                saved.isAddressFilter(serverLevel, pos) ? "on" : "off"), true);
                    }
                }
                case 2 -> {
                    saved.setCamouflaged(serverLevel, pos, !saved.isCamouflaged(serverLevel, pos));
                    if (player != null) {
                        player.displayClientMessage(Component.translatable("message.chevron.configurator_camouflage",
                                saved.isCamouflaged(serverLevel, pos) ? "on" : "off"), true);
                    }
                }
                default -> {
                    saved.setOneWay(serverLevel, pos, false);
                    saved.setAddressFilter(serverLevel, pos, false);
                    saved.setCamouflaged(serverLevel, pos, false);
                    if (player != null) {
                        player.displayClientMessage(Component.translatable("message.chevron.configurator_reset"), true);
                    }
                }
            }
            settings.configuratorMode = (mode + 1) % 4;
            saved.setDirty();
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
