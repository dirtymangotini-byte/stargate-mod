package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client gate access summary for the DHD screen. */
public record GateAccessStatePayload(String owner, boolean locked, String allowed) implements CustomPacketPayload {
    public static final Type<GateAccessStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "gate_access_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GateAccessStatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, GateAccessStatePayload::owner,
            ByteBufCodecs.BOOL, GateAccessStatePayload::locked,
            ByteBufCodecs.STRING_UTF8, GateAccessStatePayload::allowed,
            GateAccessStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
