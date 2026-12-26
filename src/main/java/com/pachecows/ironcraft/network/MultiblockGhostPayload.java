package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * Projects a 12-second 3D Holographic Blueprint Ghost Guide around an incomplete multiblock controller!
 * machineType: 0 = Veronica Launch Pad, 1 = Particle Accelerator, 2 = Hall of Armor Gantry Pad
 */
public record MultiblockGhostPayload(BlockPos center, int machineType) implements CustomPayload {
    public static final CustomPayload.Id<MultiblockGhostPayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "multiblock_ghost"));

    public static final PacketCodec<RegistryByteBuf, MultiblockGhostPayload> CODEC = PacketCodec.of(
        (v, buf) -> {
            buf.writeBlockPos(v.center);
            buf.writeVarInt(v.machineType);
        },
        buf -> new MultiblockGhostPayload(buf.readBlockPos(), buf.readVarInt())
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
