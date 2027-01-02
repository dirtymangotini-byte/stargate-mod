package com.chevron.mod.item;

import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.network.DiscoveryPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Address tablet loot item. Use it to read the address and add it to the address book. */
public final class AddressTabletItem extends Item {
    public AddressTabletItem(Properties properties) {
        super(properties);
    }

    public static ItemStack withAddress(int[] symbols, String name) {
        ItemStack stack = new ItemStack(com.chevron.mod.registry.ModItems.ADDRESS_TABLET.get());
        CompoundTag tag = new CompoundTag();
        StringBuilder raw = new StringBuilder();
        for (int i = 0; i < symbols.length; i++) {
            if (i > 0) {
                raw.append(',');
            }
            raw.append(symbols[i]);
        }
        tag.putString("Address", raw.toString());
        tag.putString("Name", name == null ? "Unknown" : name);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static ItemStack example() {
        return withAddress(GateAddresses.ABYDOS.symbols(), GateAddresses.ABYDOS.displayName().getString());
    }

    public static int[] symbols(ItemStack stack) {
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

    public static String name(ItemStack stack) {
        String name = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString("Name");
        return name.isBlank() ? "Unknown" : name;
    }

    public static String text(ItemStack stack) {
        int[] symbols = symbols(stack);
        return symbols == null ? "?" : com.chevron.mod.block.CartoucheBlock.formatSymbols(symbols, false);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer sp) {
            player.displayClientMessage(Component.translatable("message.chevron.tablet_read", name(stack), text(stack)), false);
            int[] symbols = symbols(stack);
            if (symbols != null) {
                GateSavedData saved = GateSavedData.get(serverLevel);
                for (GateAddress address : GateAddresses.ALL) {
                    if (address.matches(symbols)) {
                        saved.discover(address.id());
                        break;
                    }
                }
                PacketDistributor.sendToPlayer(sp, new DiscoveryPayload(saved.discoveryCsv(), saved.lastWorldId()));
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    com.chevron.mod.registry.ModSounds.MANUAL_PAGE.get(), net.minecraft.sounds.SoundSource.PLAYERS, 0.7F, 1.0F);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.chevron.address_tablet", name(stack), text(stack)).withStyle(ChatFormatting.GOLD));
    }
}
