package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server gate access change from the DHD screen. action 0 allow, 1 remove, 2 toggle lockdown. */
public record GateAccessPayload(BlockPos anchor, boolean book, int action, String playerName) implements CustomPacketPayload {
    public static final Type<GateAccessPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "gate_access"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GateAccessPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, GateAccessPayload::anchor,
            ByteBufCodecs.BOOL, GateAccessPayload::book,
            ByteBufCodecs.VAR_INT, GateAccessPayload::action,
            ByteBufCodecs.STRING_UTF8, GateAccessPayload::playerName,
            GateAccessPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
