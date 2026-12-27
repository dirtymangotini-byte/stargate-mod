package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-to-server request to dial a seven-symbol address from a DHD or address book.
 */
public record DialGatePayload(BlockPos anchor, boolean book, String symbolsCsv) implements CustomPacketPayload {
    public static final Type<DialGatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "dial_gate"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DialGatePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, DialGatePayload::anchor,
            ByteBufCodecs.BOOL, DialGatePayload::book,
            ByteBufCodecs.STRING_UTF8, DialGatePayload::symbolsCsv,
            DialGatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
