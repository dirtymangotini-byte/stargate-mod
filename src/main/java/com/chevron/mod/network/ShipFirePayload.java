package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-to-server request to fire the weapon of the ship the player is piloting.
 */
public record ShipFirePayload() implements CustomPacketPayload {
    public static final ShipFirePayload INSTANCE = new ShipFirePayload();
    public static final Type<ShipFirePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "ship_fire"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShipFirePayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
