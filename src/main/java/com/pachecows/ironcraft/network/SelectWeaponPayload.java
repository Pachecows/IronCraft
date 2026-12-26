package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SelectWeaponPayload(int weaponIndex) implements CustomPayload {
    public static final CustomPayload.Id<SelectWeaponPayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "select_weapon"));

    public static final PacketCodec<RegistryByteBuf, SelectWeaponPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, SelectWeaponPayload::weaponIndex,
        SelectWeaponPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
