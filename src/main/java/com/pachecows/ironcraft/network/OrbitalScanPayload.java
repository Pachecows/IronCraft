package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/**
 * S2C packet projecting Veronica's 3D Orbital Deep-Scan radar dome and glowing ore/structure waypoints!
 */
public record OrbitalScanPayload(BlockPos origin, List<BlockPos> ores, List<BlockPos> structures) implements CustomPayload {
    public static final Id<OrbitalScanPayload> ID =
        new Id<>(Identifier.of(IronCraft.MOD_ID, "orbital_scan"));

    public static final PacketCodec<RegistryByteBuf, OrbitalScanPayload> CODEC = PacketCodec.of(
        (v, buf) -> {
            buf.writeBlockPos(v.origin);
            buf.writeVarInt(v.ores.size());
            for (BlockPos p : v.ores) buf.writeBlockPos(p);
            buf.writeVarInt(v.structures.size());
            for (BlockPos p : v.structures) buf.writeBlockPos(p);
        },
        buf -> {
            BlockPos origin = buf.readBlockPos();
            int oc = buf.readVarInt();
            List<BlockPos> ores = new ArrayList<>(oc);
            for (int i = 0; i < oc; i++) ores.add(buf.readBlockPos());
            int sc = buf.readVarInt();
            List<BlockPos> structures = new ArrayList<>(sc);
            for (int i = 0; i < sc; i++) structures.add(buf.readBlockPos());
            return new OrbitalScanPayload(origin, List.copyOf(ores), List.copyOf(structures));
        }
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
