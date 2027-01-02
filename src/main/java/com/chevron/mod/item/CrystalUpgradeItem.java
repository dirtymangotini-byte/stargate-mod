package com.chevron.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * DHD upgrade crystal. There are four kinds: range, efficiency, extended address and
 * auto-close. Each fits only its own DHD crystal slot.
 */
public final class CrystalUpgradeItem extends Item {
    public enum Kind {
        RANGE("range"), EFFICIENCY("efficiency"), EXTENDED("extended"), AUTO_CLOSE("auto_close");

        private final String id;

        Kind(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }
    }

    private final Kind kind;

    public CrystalUpgradeItem(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.crystal." + kind.id).withStyle(ChatFormatting.AQUA));
    }
}
