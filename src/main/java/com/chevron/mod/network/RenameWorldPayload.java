package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-to-server request to name a discovered world. The name shows in the
 * Address Book and on the DHD.
 */
public record RenameWorldPayload(String worldId, String name) implements CustomPacketPayload {
    public static final Type<RenameWorldPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "rename_world"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RenameWorldPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, RenameWorldPayload::worldId,
            ByteBufCodecs.STRING_UTF8, RenameWorldPayload::name,
            RenameWorldPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
