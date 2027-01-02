package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client Transport Rings pairing screen state. */
public record RingStatePayload(String data, BlockPos anchor) implements CustomPacketPayload {
    public static final Type<RingStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "ring_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RingStatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, RingStatePayload::data,
            BlockPos.STREAM_CODEC, RingStatePayload::anchor,
            RingStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
