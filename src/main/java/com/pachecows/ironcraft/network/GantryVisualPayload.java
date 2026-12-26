package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record GantryVisualPayload(
    double playerX, double playerY, double playerZ,
    double standX, double standY, double standZ,
    boolean equipping,
    int colorRgb,
    int durationTicks
) implements CustomPayload {
    public static final CustomPayload.Id<GantryVisualPayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "gantry_visual"));

    public static final PacketCodec<RegistryByteBuf, GantryVisualPayload> CODEC = PacketCodec.of(
        (v, buf) -> {
            buf.writeDouble(v.playerX);
            buf.writeDouble(v.playerY);
            buf.writeDouble(v.playerZ);
            buf.writeDouble(v.standX);
            buf.writeDouble(v.standY);
            buf.writeDouble(v.standZ);
            buf.writeBoolean(v.equipping);
            buf.writeInt(v.colorRgb);
            buf.writeVarInt(v.durationTicks);
        },
        buf -> new GantryVisualPayload(
            buf.readDouble(), buf.readDouble(), buf.readDouble(),
            buf.readDouble(), buf.readDouble(), buf.readDouble(),
            buf.readBoolean(),
            buf.readInt(),
            buf.readVarInt()
        )
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
