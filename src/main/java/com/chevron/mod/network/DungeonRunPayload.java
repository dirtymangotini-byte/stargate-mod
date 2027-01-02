package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client text for the seeded dungeon run screen. */
public record DungeonRunPayload(String text, String title) implements CustomPacketPayload {
    public static final Type<DungeonRunPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "dungeon_run"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DungeonRunPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, DungeonRunPayload::text,
                    ByteBufCodecs.STRING_UTF8, DungeonRunPayload::title,
                    DungeonRunPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
