package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.network.JarvisVoicePayload;
import com.pachecows.ironcraft.registry.ModEntities;
import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.registry.ModSounds;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Avengers-Style 3-Wave Marvel Boss Invasion Event ("Iron Legion Defense")!
 * Wave 1: Whiplash + Iron Monger
 * Wave 2: Crimson Dynamo + Titanium Man
 * Wave 3: Ultron Prime + The Mandarin
 */
public class BossRaidManager {
    private static class ActiveRaid {
        final ServerWorld world;
        final UUID playerId;
        final BlockPos center;
        int wave = 1;
        final List<UUID> bossIds = new ArrayList<>();

        ActiveRaid(ServerWorld world, UUID playerId, BlockPos center) {
            this.world = world;
            this.playerId = playerId;
            this.center = center;
        }
    }

    private static final List<ActiveRaid> RAIDS = new ArrayList<>();

    public static void startRaid(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        for (ActiveRaid r : RAIDS) {
            if (r.playerId.equals(player.getUuid())) {
                player.sendMessage(Text.literal("An Avengers Threat Raid is already active!").formatted(Formatting.RED), true);
                return;
            }
        }
        ActiveRaid raid = new ActiveRaid(world, player.getUuid(), player.getBlockPos());
        RAIDS.add(raid);
        ServerPlayNetworking.send(player, new JarvisVoicePayload("raid_start"));
        ModSounds.playOrbitalStrike(world, player.getX(), player.getY(), player.getZ());
        spawnWave(raid, player);
    }

    private static void spawnWave(ActiveRaid raid, ServerPlayerEntity player) {
        raid.bossIds.clear();
        var types = switch (raid.wave) {
            case 1 -> List.of(ModEntities.WHIPLASH, ModEntities.IRON_MONGER);
            case 2 -> List.of(ModEntities.CRIMSON_DYNAMO, ModEntities.TITANIUM_MAN);
            default -> List.of(ModEntities.ULTRON_PRIME, ModEntities.MANDARIN);
        };
        for (int i = 0; i < types.size(); i++) {
            var e = types.get(i).create(raid.world, SpawnReason.EVENT);
            if (e != null) {
                double ang = i * Math.PI + raid.wave;
                double sx = raid.center.getX() + Math.cos(ang) * 14.0;
                double sz = raid.center.getZ() + Math.sin(ang) * 14.0;
                e.refreshPositionAndAngles(sx, raid.center.getY() + 2.0, sz, 0f, 0f);
                raid.world.spawnEntity(e);
                raid.bossIds.add(e.getUuid());
            }
        }
        if (player != null) {
            player.sendMessage(Text.literal("AVENGERS THREAT RAID — WAVE " + raid.wave + "/3 INBOUND!").formatted(Formatting.RED), false);
        }
    }

    public static void tick(MinecraftServer server) {
        if (RAIDS.isEmpty()) return;
        Iterator<ActiveRaid> it = RAIDS.iterator();
        while (it.hasNext()) {
            ActiveRaid r = it.next();
            r.bossIds.removeIf(id -> {
                Entity e = r.world.getEntity(id);
                return e == null || !e.isAlive();
            });
            if (r.bossIds.isEmpty()) {
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(r.playerId);
                if (r.wave < 3) {
                    r.wave++;
                    spawnWave(r, player);
                } else {
                    // Victory! Grant Legendary Stark Raid Rewards!
                    if (player != null) {
                        ItemStack[] rewards = {
                            new ItemStack(ModItems.URU_INGOT, 4),
                            new ItemStack(ModItems.NANOTECH_CLUSTER, 4),
                            new ItemStack(ModItems.MOD_OMEGA_CAPACITOR, 1),
                            SuitHelper.createCapsule(SuitPreset.GODBUSTER)
                        };
                        for (ItemStack s : rewards) {
                            if (!player.getInventory().insertStack(s)) player.dropItem(s, false);
                        }
                        ServerPlayNetworking.send(player, new JarvisVoicePayload("online"));
                        player.sendMessage(Text.literal("J.A.R.V.I.S.: ALL 3 INVASION WAVES NEUTRALIZED! Legendary Stark Rewards delivered!").formatted(Formatting.GOLD), false);
                    }
                    it.remove();
                }
            }
        }
    }
}
