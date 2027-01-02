package com.chevron.mod.network;

import com.chevron.mod.Chevron;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client state for the per-gate settings, linked DHD upgrades and power audit line. */
public record GateSettingsStatePayload(boolean oneWay, boolean addressFilter, boolean autoClose,
                                       int linkRange, boolean extended, boolean efficiency,
                                       boolean rangeCrystal, boolean zpmOnly, String audit)
        implements CustomPacketPayload {
    public static final Type<GateSettingsStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "gate_settings_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GateSettingsStatePayload> STREAM_CODEC =
            StreamCodec.of((buf, value) -> {
                buf.writeBoolean(value.oneWay());
                buf.writeBoolean(value.addressFilter());
                buf.writeBoolean(value.autoClose());
                buf.writeVarInt(value.linkRange());
                buf.writeBoolean(value.extended());
                buf.writeBoolean(value.efficiency());
                buf.writeBoolean(value.rangeCrystal());
                buf.writeBoolean(value.zpmOnly());
                buf.writeUtf(value.audit() == null ? "" : value.audit(), 512);
            }, buf -> new GateSettingsStatePayload(buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                    buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                    buf.readBoolean(), buf.readUtf(512)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
