package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server request to toggle a per-gate setting. action: 0 one-way, 1 address filter. */
public record GateSettingsPayload(BlockPos anchor, boolean book, int action) implements CustomPacketPayload {
    public static final Type<GateSettingsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "gate_settings"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GateSettingsPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, GateSettingsPayload::anchor,
            ByteBufCodecs.BOOL, GateSettingsPayload::book,
            ByteBufCodecs.VAR_INT, GateSettingsPayload::action,
            GateSettingsPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
