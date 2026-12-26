package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * S2C packet triggering a spoken J.A.R.V.I.S. AI voice line on the client!
 */
public record JarvisVoicePayload(String clipId) implements CustomPayload {
    public static final Id<JarvisVoicePayload> ID =
        new Id<>(Identifier.of(IronCraft.MOD_ID, "jarvis_voice"));

    public static final PacketCodec<ByteBuf, JarvisVoicePayload> CODEC = PacketCodec.tuple(
        PacketCodecs.STRING, JarvisVoicePayload::clipId,
        JarvisVoicePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
