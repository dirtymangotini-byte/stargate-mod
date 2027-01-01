package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server request to close the gate near a DHD or dialing computer. */
public record CloseGatePayload(BlockPos anchor, boolean book) implements CustomPacketPayload {
    public static final Type<CloseGatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "close_gate"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CloseGatePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CloseGatePayload::anchor,
            ByteBufCodecs.BOOL, CloseGatePayload::book,
            CloseGatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
