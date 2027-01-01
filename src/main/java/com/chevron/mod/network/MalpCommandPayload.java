package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server MALP remote command. 0 stop, 1 forward, 2 back, 3 left, 4 right, 5 scan. */
public record MalpCommandPayload(int action) implements CustomPacketPayload {
    public static final Type<MalpCommandPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "malp_command"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MalpCommandPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, MalpCommandPayload::action, MalpCommandPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
