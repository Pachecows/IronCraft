package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record WeaponCooldownPayload(int weaponOrdinal, int cooldownTicks) implements CustomPayload {
    public static final CustomPayload.Id<WeaponCooldownPayload> ID =
        new CustomPayload.Id<>(Identifier.of(IronCraft.MOD_ID, "weapon_cooldown"));

    public static final PacketCodec<RegistryByteBuf, WeaponCooldownPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, WeaponCooldownPayload::weaponOrdinal,
        PacketCodecs.VAR_INT, WeaponCooldownPayload::cooldownTicks,
        WeaponCooldownPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
