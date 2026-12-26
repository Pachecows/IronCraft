package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.registry.ModSounds;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mark L / LXXXV & Endo-Sym Nanotech Housing:
 * Stores and materializes Nanotech / Endo-Sym / Mysterium suits directly from the player's personal Arc Reactor!
 */
public class NanotechSuitManager {
    private static final Map<UUID, ItemStack[]> STORED_SUITS = new ConcurrentHashMap<>();

    public static boolean isNanotechAlloy(SuitAlloy alloy) {
        return alloy == SuitAlloy.NANOTECH || alloy == SuitAlloy.SYMBIOTE_ENDO || alloy == SuitAlloy.MYSTERIUM;
    }

    public static boolean tryToggleNanotechSuit(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

        SuitData current = SuitHelper.getSuitData(player);
        if (current != null && isNanotechAlloy(current.getAlloy())) {
            // Retract suit into player's Arc Reactor housing!
            ItemStack[] stored = new ItemStack[4];
            for (int i = 0; i < 4; i++) {
                ItemStack s = player.getEquippedStack(slots[i]);
                if (s.getItem() instanceof ModularArmorItem) {
                    stored[i] = s.copy();
                    player.equipStack(slots[i], ItemStack.EMPTY);
                } else {
                    stored[i] = ItemStack.EMPTY;
                }
            }
            STORED_SUITS.put(player.getUuid(), stored);
            int glow = current.getGlowColor();
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.1, player.getZ(), 35, 0.45, 0.7, 0.45, 0.14);
            SuitCombatHandler.broadcastVisual(world, SuitWeapon.EMP_PULSE,
                player.getEntityPos().add(0, 1.1, 0), player.getEntityPos().add(0, 1.5, 0), glow, 10);
            ModSounds.playSuitDeploy(world, player.getX(), player.getY(), player.getZ());
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new com.pachecows.ironcraft.network.JarvisVoicePayload("nanotech"));
            player.sendMessage(Text.literal("J.A.R.V.I.S.: " + current.suitName() + " retracted into your Arc Reactor housing!").formatted(Formatting.AQUA), true);
            return true;
        }

        if (current == null && STORED_SUITS.containsKey(player.getUuid())) {
            // Materialize stored Nanotech suit straight out of the player's chest Arc Reactor!
            ItemStack[] stored = STORED_SUITS.remove(player.getUuid());
            for (int i = 0; i < 4; i++) {
                if (stored[i] != null && !stored[i].isEmpty()) {
                    ItemStack prev = player.getEquippedStack(slots[i]).copy();
                    player.equipStack(slots[i], stored[i]);
                    if (!prev.isEmpty() && !player.getInventory().insertStack(prev)) {
                        player.dropItem(prev, false);
                    }
                }
            }
            SuitData deployed = SuitHelper.getSuitData(player);
            int glow = deployed != null ? deployed.getGlowColor() : 0x38BDF8;
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.1, player.getZ(), 45, 0.55, 0.85, 0.55, 0.18);
            SuitCombatHandler.broadcastVisual(world, SuitWeapon.EMP_PULSE,
                player.getEntityPos().add(0, 1.1, 0), player.getEntityPos().add(0, 1.8, 0), glow, 12);
            ModSounds.playSuitDeploy(world, player.getX(), player.getY(), player.getZ());
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Nanotech suit materialized from your Arc Reactor!").formatted(Formatting.AQUA), true);
            return true;
        }

        return false;
    }
}
