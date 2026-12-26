package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record FabricatePayload(String recipeId) implements CustomPayload {
    public static final CustomPayload.Id<FabricatePayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "fabricate"));

    public static final PacketCodec<RegistryByteBuf, FabricatePayload> CODEC = PacketCodec.tuple(
        PacketCodecs.STRING, FabricatePayload::recipeId,
        FabricatePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
