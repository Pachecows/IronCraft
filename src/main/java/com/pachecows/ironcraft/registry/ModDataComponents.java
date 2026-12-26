package com.pachecows.ironcraft.registry;

import com.mojang.serialization.Codec;
import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.suit.SuitData;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModDataComponents {
    public static final ComponentType<ReactorData> REACTOR_DATA = Registry.register(
        Registries.DATA_COMPONENT_TYPE,
        Identifier.of(IronCraft.MOD_ID, "reactor_data"),
        ComponentType.<ReactorData>builder()
            .codec(ReactorData.CODEC)
            .packetCodec(ReactorData.PACKET_CODEC)
            .build()
    );

    public static final ComponentType<SuitData> SUIT_DATA = Registry.register(
        Registries.DATA_COMPONENT_TYPE,
        Identifier.of(IronCraft.MOD_ID, "suit_data"),
        ComponentType.<SuitData>builder()
            .codec(SuitData.CODEC)
            .packetCodec(SuitData.PACKET_CODEC)
            .build()
    );

    public static final ComponentType<String> CAPSULE_PRESET = Registry.register(
        Registries.DATA_COMPONENT_TYPE,
        Identifier.of(IronCraft.MOD_ID, "capsule_preset"),
        ComponentType.<String>builder()
            .codec(Codec.STRING)
            .packetCodec(PacketCodecs.STRING)
            .build()
    );

    public static void register() {
        // Static initializer registers components
    }
}
