package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public record HallOfArmorListPayload(
    BlockPos gantryPos,
    boolean playerWearingSuit,
    List<StandEntry> stands
) implements CustomPayload {
    public record StandEntry(
        BlockPos pos,
        boolean occupied,
        String suitName,
        String details,
        int primaryRgb,
        int secondaryRgb,
        int glowRgb,
        int distanceMeters
    ) {}

    public static final CustomPayload.Id<HallOfArmorListPayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "hall_of_armor_list"));

    public static final PacketCodec<RegistryByteBuf, HallOfArmorListPayload> CODEC = PacketCodec.of(
        (v, buf) -> {
            buf.writeBlockPos(v.gantryPos);
            buf.writeBoolean(v.playerWearingSuit);
            buf.writeVarInt(v.stands.size());
            for (StandEntry s : v.stands) {
                buf.writeBlockPos(s.pos);
                buf.writeBoolean(s.occupied);
                buf.writeString(s.suitName);
                buf.writeString(s.details);
                buf.writeInt(s.primaryRgb);
                buf.writeInt(s.secondaryRgb);
                buf.writeInt(s.glowRgb);
                buf.writeVarInt(s.distanceMeters);
            }
        },
        buf -> {
            BlockPos gantry = buf.readBlockPos();
            boolean wearing = buf.readBoolean();
            int size = buf.readVarInt();
            List<StandEntry> list = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                list.add(new StandEntry(
                    buf.readBlockPos(),
                    buf.readBoolean(),
                    buf.readString(),
                    buf.readString(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readVarInt()
                ));
            }
            return new HallOfArmorListPayload(gantry, wearing, list);
        }
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
