package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record VeronicaStatePayload(boolean launched, double orbitX, double orbitY, double orbitZ, String loadedSuitName) implements CustomPayload {
    public static final CustomPayload.Id<VeronicaStatePayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "veronica_state"));

    public static final PacketCodec<RegistryByteBuf, VeronicaStatePayload> CODEC = PacketCodec.of(
        (v, buf) -> {
            buf.writeBoolean(v.launched);
            buf.writeDouble(v.orbitX);
            buf.writeDouble(v.orbitY);
            buf.writeDouble(v.orbitZ);
            buf.writeString(v.loadedSuitName);
        },
        buf -> new VeronicaStatePayload(buf.readBoolean(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readString())
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
