package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SuitActionPayload(int actionId) implements CustomPayload {
    public static final int ACTION_FIRE_WEAPON = 0;
    public static final int ACTION_CYCLE_WEAPON = 1;
    public static final int ACTION_TOGGLE_FLIGHT = 2;
    public static final int ACTION_TOGGLE_SHIELD = 3;
    public static final int ACTION_TOGGLE_STEALTH = 4;
    public static final int ACTION_TOGGLE_BLOCK_DESTRUCTION = 5;
    public static final int ACTION_ULTIMATE = 6;
    public static final int ACTION_SUMMON_SUIT = 7;
    public static final int ACTION_CONTINUOUS_FIRE = 8;
    public static final int ACTION_CYCLE_FLIGHT_MODE = 9;

    public static final CustomPayload.Id<SuitActionPayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "suit_action"));

    public static final PacketCodec<RegistryByteBuf, SuitActionPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, SuitActionPayload::actionId,
        SuitActionPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
