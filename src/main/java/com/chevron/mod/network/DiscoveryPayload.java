package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server-to-client list of discovered worlds for the DHD and Address Book.
 * Format: id|csv|name;id|csv|name and the id of the current world.
 */
public record DiscoveryPayload(String entries, String currentId) implements CustomPacketPayload {
    public static final Type<DiscoveryPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "discovery"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DiscoveryPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DiscoveryPayload::entries,
            ByteBufCodecs.STRING_UTF8, DiscoveryPayload::currentId,
            DiscoveryPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
