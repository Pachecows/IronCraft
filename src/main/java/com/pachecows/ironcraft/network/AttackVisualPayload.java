package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record AttackVisualPayload(
    int weaponOrdinal,
    double startX, double startY, double startZ,
    double endX, double endY, double endZ,
    int colorRgb,
    int durationTicks
) implements CustomPayload {
    public static final CustomPayload.Id<AttackVisualPayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "attack_visual"));

    public static final PacketCodec<RegistryByteBuf, AttackVisualPayload> CODEC = PacketCodec.of(
        (value, buf) -> {
            buf.writeVarInt(value.weaponOrdinal);
            buf.writeDouble(value.startX);
            buf.writeDouble(value.startY);
            buf.writeDouble(value.startZ);
            buf.writeDouble(value.endX);
            buf.writeDouble(value.endY);
            buf.writeDouble(value.endZ);
            buf.writeInt(value.colorRgb);
            buf.writeVarInt(value.durationTicks);
        },
        buf -> new AttackVisualPayload(
            buf.readVarInt(),
            buf.readDouble(), buf.readDouble(), buf.readDouble(),
            buf.readDouble(), buf.readDouble(), buf.readDouble(),
            buf.readInt(),
            buf.readVarInt()
        )
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
