package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.reactor.ReactorTier;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * S2C packet syncing a player's personal implanted Arc Reactor to their client HUD & Armor Station.
 */
public record PlayerReactorSyncPayload(boolean hasReactor, ReactorData reactorData) implements CustomPayload {
    public static final Id<PlayerReactorSyncPayload> ID =
        new Id<>(Identifier.of(IronCraft.MOD_ID, "player_reactor_sync"));

    public static final PacketCodec<ByteBuf, PlayerReactorSyncPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.BOOLEAN, PlayerReactorSyncPayload::hasReactor,
        ReactorData.PACKET_CODEC, PlayerReactorSyncPayload::reactorData,
        PlayerReactorSyncPayload::new
    );

    public static PlayerReactorSyncPayload empty() {
        return new PlayerReactorSyncPayload(false, ReactorData.createDefault(ReactorTier.MARK_I));
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
