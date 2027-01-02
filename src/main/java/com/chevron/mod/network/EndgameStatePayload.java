package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client gene, therapy and address-hunt progress for the Field Manual. */
public record EndgameStatePayload(boolean rolled, boolean carrier, int therapyTicks,
                                  int fragments, boolean hiddenKnown) implements CustomPacketPayload {
    public static final Type<EndgameStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "endgame_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EndgameStatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, EndgameStatePayload::rolled,
                    ByteBufCodecs.BOOL, EndgameStatePayload::carrier,
                    ByteBufCodecs.VAR_INT, EndgameStatePayload::therapyTicks,
                    ByteBufCodecs.VAR_INT, EndgameStatePayload::fragments,
                    ByteBufCodecs.BOOL, EndgameStatePayload::hiddenKnown,
                    EndgameStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
