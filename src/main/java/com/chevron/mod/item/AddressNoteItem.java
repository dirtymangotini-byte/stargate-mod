package com.chevron.mod.item;

import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** A torn note with a random seven-symbol gate address. */
public final class AddressNoteItem extends Item {
    public AddressNoteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.chevron.address_note_read", addressText(stack)), false);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    com.chevron.mod.registry.ModSounds.MANUAL_PAGE.get(), net.minecraft.sounds.SoundSource.PLAYERS, 0.7F, 1.1F);
        }
        return InteractionResultHolder.success(stack);
    }

    public static int[] address(ItemStack stack) {
        String raw = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString("Address");
        if (raw.isBlank()) {
            return null;
        }
        String[] parts = raw.split(",");
        int[] out = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; i++) {
                out[i] = Integer.parseInt(parts[i]);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return out;
    }

    public static String addressText(ItemStack stack) {
        int[] symbols = address(stack);
        if (symbols == null) {
            return "?";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < symbols.length; i++) {
            if (i > 0) {
                sb.append('-');
            }
            sb.append(String.format("%02d", symbols[i] + 1));
        }
        return sb.toString();
    }

    public static ItemStack withAddress(int[] symbols, Random random) {
        ItemStack stack = new ItemStack(com.chevron.mod.registry.ModItems.ADDRESS_NOTE.get());
        StringBuilder raw = new StringBuilder();
        for (int i = 0; i < symbols.length; i++) {
            if (i > 0) {
                raw.append(',');
            }
            raw.append(symbols[i]);
        }
        CompoundTag tag = new CompoundTag();
        tag.putString("Address", raw.toString());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    /** Makes a note with a valid seven-symbol address that is not a known address. */
    public static ItemStack withRandomAddress(Random random) {
        int[] symbols = new int[GateAddresses.ADDRESS_LENGTH];
        for (int attempt = 0; attempt < 50; attempt++) {
            for (int i = 0; i < symbols.length; i++) {
                symbols[i] = random.nextInt(GateAddresses.SYMBOL_COUNT);
            }
            boolean known = false;
            for (GateAddress address : GateAddresses.ALL) {
                if (address.matches(symbols)) {
                    known = true;
                    break;
                }
            }
            if (!known) {
                break;
            }
        }
        return withAddress(symbols, random);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.address_note", addressText(stack)).withStyle(ChatFormatting.GOLD));
    }
}
