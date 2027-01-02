package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client dial feedback: a code plus the readable message for the DHD screen. */
public record DialFeedbackPayload(String code, String message) implements CustomPacketPayload {
    public static final Type<DialFeedbackPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "dial_feedback"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DialFeedbackPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DialFeedbackPayload::code,
            ByteBufCodecs.STRING_UTF8, DialFeedbackPayload::message,
            DialFeedbackPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
