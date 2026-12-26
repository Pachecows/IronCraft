package com.pachecows.ironcraft.reactor;

import com.pachecows.ironcraft.network.PlayerReactorSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-player implanted Arc Reactor manager.
 * Each player owns their own persistent Arc Reactor (tier, mods, energy) that powers any suit they wear.
 */
public class PlayerReactorManager {
    private static final Map<UUID, ReactorData> SERVER_REACTORS = new ConcurrentHashMap<>();
    private static ReactorData clientReactor = null;

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            syncToPlayer(handler.player);
        });
    }

    public static ReactorData get(PlayerEntity player) {
        if (player == null) return null;
        if (player.getEntityWorld().isClient()) {
            return clientReactor;
        }
        return SERVER_REACTORS.get(player.getUuid());
    }

    public static boolean hasPersonalReactor(PlayerEntity player) {
        return get(player) != null;
    }

    public static void set(PlayerEntity player, ReactorData data, boolean saveImmediately) {
        if (player == null) return;
        if (player.getEntityWorld().isClient()) {
            clientReactor = data;
            return;
        }
        if (data == null) {
            SERVER_REACTORS.remove(player.getUuid());
        } else {
            SERVER_REACTORS.put(player.getUuid(), data);
        }
        if (player instanceof ServerPlayerEntity sp) {
            syncToPlayer(sp);
            if (saveImmediately && sp.getEntityWorld().getServer() != null) {
                save(sp.getEntityWorld().getServer());
            }
        }
    }

    public static void setClientReactor(boolean hasReactor, ReactorData data) {
        clientReactor = hasReactor ? data : null;
    }

    public static void syncToPlayer(ServerPlayerEntity player) {
        ReactorData data = SERVER_REACTORS.get(player.getUuid());
        if (data != null) {
            ServerPlayNetworking.send(player, new PlayerReactorSyncPayload(true, data));
        } else {
            ServerPlayNetworking.send(player, PlayerReactorSyncPayload.empty());
        }
    }

    public static void load(MinecraftServer server) {
        SERVER_REACTORS.clear();
        try {
            Path file = server.getSavePath(WorldSavePath.ROOT).resolve("ironcraft_player_reactors.txt");
            if (!Files.exists(file)) return;
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 4) continue;
                UUID uuid = UUID.fromString(parts[0]);
                String tierId = parts[1];
                int energy = Integer.parseInt(parts[2]);
                List<String> mods = parts[3].isBlank() ? List.of() : Arrays.asList(parts[3].split(","));
                SERVER_REACTORS.put(uuid, new ReactorData(tierId, energy, List.copyOf(mods)));
            }
        } catch (Exception ignored) {}
    }

    public static void save(MinecraftServer server) {
        try {
            Path file = server.getSavePath(WorldSavePath.ROOT).resolve("ironcraft_player_reactors.txt");
            List<String> lines = new ArrayList<>();
            for (Map.Entry<UUID, ReactorData> e : SERVER_REACTORS.entrySet()) {
                ReactorData d = e.getValue();
                String mods = String.join(",", d.modIds());
                lines.add(e.getKey() + "|" + d.tierId() + "|" + d.energy() + "|" + mods);
            }
            Files.write(file, lines);
        } catch (Exception ignored) {}
    }
}
