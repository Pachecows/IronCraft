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
 * mode: 0 = deploy, 1 = dock, 2 = single sentry, 3 = HOUSE PARTY (selected stands!), 4 = RECALL ALL SENTRIES
 */
public record GantryDeployPayload(BlockPos gantryPos, BlockPos standPos, int mode, List<BlockPos> selectedStands) implements CustomPayload {
    public static final int MODE_DEPLOY = 0;
    public static final int MODE_DOCK = 1;
    public static final int MODE_SENTRY = 2;
    public static final int MODE_HOUSE_PARTY = 3;
    public static final int MODE_RECALL_SENTRIES = 4;

    public static final CustomPayload.Id<GantryDeployPayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "gantry_deploy"));

    public static final PacketCodec<RegistryByteBuf, GantryDeployPayload> CODEC = PacketCodec.of(
        (v, buf) -> {
            buf.writeBlockPos(v.gantryPos);
            buf.writeBlockPos(v.standPos);
            buf.writeVarInt(v.mode);
            buf.writeVarInt(v.selectedStands.size());
            for (BlockPos p : v.selectedStands) buf.writeBlockPos(p);
        },
        buf -> {
            BlockPos g = buf.readBlockPos();
            BlockPos s = buf.readBlockPos();
            int m = buf.readVarInt();
            int n = buf.readVarInt();
            List<BlockPos> sel = new ArrayList<>(n);
            for (int i = 0; i < n; i++) sel.add(buf.readBlockPos());
            return new GantryDeployPayload(g, s, m, sel);
        }
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
