package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client text for the galaxy record screen. */
public record GalaxyStatePayload(String data) implements CustomPacketPayload {
    public static final Type<GalaxyStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "galaxy_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GalaxyStatePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, GalaxyStatePayload::data, GalaxyStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
