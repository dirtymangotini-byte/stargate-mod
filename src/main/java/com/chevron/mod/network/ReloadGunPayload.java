package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-to-server request to reload the held P90 or MP5 (R key by default).
 */
public record ReloadGunPayload() implements CustomPacketPayload {
    public static final ReloadGunPayload INSTANCE = new ReloadGunPayload();
    public static final Type<ReloadGunPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "reload_gun"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ReloadGunPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
