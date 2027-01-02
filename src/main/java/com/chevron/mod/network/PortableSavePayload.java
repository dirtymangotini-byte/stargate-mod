package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server request to save the current address into the held Portable Dialer. */
public record PortableSavePayload(String csv, String name) implements CustomPacketPayload {
    public static final Type<PortableSavePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "portable_save"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PortableSavePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, PortableSavePayload::csv,
            ByteBufCodecs.STRING_UTF8, PortableSavePayload::name,
            PortableSavePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
