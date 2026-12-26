package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.network.VeronicaStatePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.Vec3d;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tracks whether the Veronica Orbital Satellite has been launched, her orbital sky coordinates,
 * and the custom 4-piece suit (e.g. Custom Hulkbuster or Mark XLIV) currently loaded in her drop pod!
 */
public class VeronicaSatelliteManager {
    private static boolean launched = false;
    private static double orbitX = 0.0;
    private static double orbitY = 180.0;
    private static double orbitZ = 0.0;
    private static ItemStack[] customPayloadSuit = null;
    private static String loadedSuitName = "Mark XLIV (Hulkbuster)";

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            syncToPlayer(handler.player);
        });
    }

    public static boolean isLaunched() {
        return launched;
    }

    public static Vec3d getSatellitePos(Vec3d fallbackTarget) {
        // Veronica hovers high in orbit slightly offset above the launch site / battlefield so beams visibly angle from her!
        return new Vec3d(
            fallbackTarget.x + Math.max(-24, Math.min(24, orbitX - fallbackTarget.x)),
            Math.max(fallbackTarget.y + 68.0, 155.0),
            fallbackTarget.z + Math.max(-24, Math.min(24, orbitZ - fallbackTarget.z))
        );
    }

    public static double getOrbitX() { return orbitX; }
    public static double getOrbitY() { return orbitY; }
    public static double getOrbitZ() { return orbitZ; }
    public static String getLoadedSuitName() { return loadedSuitName; }

    public static ItemStack[] getDropPodSuitCopy() {
        if (customPayloadSuit != null) {
            ItemStack[] copy = new ItemStack[4];
            for (int i = 0; i < 4; i++) {
                copy[i] = customPayloadSuit[i] != null ? customPayloadSuit[i].copy() : ItemStack.EMPTY;
            }
            return copy;
        }
        return SuitHelper.createPresetSuit(SuitPreset.HULKBUSTER);
    }

    public static void launch(MinecraftServer server, double x, double y, double z, ItemStack[] customSuit, String suitName) {
        launched = true;
        orbitX = x;
        orbitY = Math.max(y + 85.0, 165.0);
        orbitZ = z;
        if (customSuit != null) {
            customPayloadSuit = new ItemStack[4];
            for (int i = 0; i < 4; i++) customPayloadSuit[i] = customSuit[i].copy();
            loadedSuitName = suitName != null ? suitName : "Custom Orbital Suit";
        } else {
            customPayloadSuit = null;
            loadedSuitName = "Mark XLIV (Hulkbuster)";
        }
        save(server);
        syncToAll(server);
    }

    public static void syncToPlayer(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, new VeronicaStatePayload(launched, orbitX, orbitY, orbitZ, loadedSuitName));
    }

    public static void syncToAll(MinecraftServer server) {
        VeronicaStatePayload pkt = new VeronicaStatePayload(launched, orbitX, orbitY, orbitZ, loadedSuitName);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(p, pkt);
        }
    }

    public static void load(MinecraftServer server) {
        launched = false;
        customPayloadSuit = null;
        loadedSuitName = "Mark XLIV (Hulkbuster)";
        try {
            Path file = server.getSavePath(WorldSavePath.ROOT).resolve("ironcraft_veronica.txt");
            if (Files.exists(file)) {
                var lines = Files.readAllLines(file);
                if (lines.size() >= 5) {
                    launched = Boolean.parseBoolean(lines.get(0));
                    orbitX = Double.parseDouble(lines.get(1));
                    orbitY = Double.parseDouble(lines.get(2));
                    orbitZ = Double.parseDouble(lines.get(3));
                    loadedSuitName = lines.get(4);
                }
            }
        } catch (Exception ignored) {}
    }

    private static void save(MinecraftServer server) {
        try {
            Path file = server.getSavePath(WorldSavePath.ROOT).resolve("ironcraft_veronica.txt");
            Files.writeString(file, launched + "\n" + orbitX + "\n" + orbitY + "\n" + orbitZ + "\n" + loadedSuitName + "\n");
        } catch (Exception ignored) {}
    }
}
