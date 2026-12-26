package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StationActionPayload(int actionType, String payload) implements CustomPayload {
    public static final int CYCLE_ALLOY = 0;
    public static final int CYCLE_PAINT = 1;
    public static final int TOGGLE_WEAPON = 2;
    public static final int TOGGLE_ABILITY = 3;
    public static final int APPLY_PRESET = 4;
    public static final int INSTALL_REACTOR_MOD = 5;
    public static final int INSTALL_REACTOR_TO_SUIT = 6;
    public static final int EXTRACT_REACTOR_FROM_SUIT = 7;
    public static final int CYCLE_SCALE = 8;
    public static final int TOGGLE_BLOCK_DESTRUCTION = 9;
    public static final int SET_CUSTOM_COLOR = 10; // payload: "slot:rgbHex" (0=primary, 1=secondary, 2=glow)

    public static final CustomPayload.Id<StationActionPayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "station_action"));

    public static final PacketCodec<RegistryByteBuf, StationActionPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, StationActionPayload::actionType,
        PacketCodecs.STRING, StationActionPayload::payload,
        StationActionPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
