package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server Transport Rings pairing screen action: 1 toggle link, 2 add guest, 3 remove guest. */
public record RingActionPayload(BlockPos anchor, int action, String value) implements CustomPacketPayload {
    public static final Type<RingActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "ring_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RingActionPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, RingActionPayload::anchor,
            ByteBufCodecs.VAR_INT, RingActionPayload::action,
            ByteBufCodecs.STRING_UTF8, RingActionPayload::value,
            RingActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
