package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.network.JarvisVoicePayload;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Avengers: Endgame Quantum Time-GPS Wristband:
 * - Shift + Right-Click: Locks your current location as a Quantum Temporal Anchor.
 * - Right-Click: Opens a 3D Quantum Tunnel and warps you back to your anchored coordinates!
 */
public class QuantumTimeGpsItem extends Item {
    private record Anchor(RegistryKey<World> dim, double x, double y, double z, float yaw, float pitch) {}
    private static final Map<UUID, Anchor> ANCHORS = new ConcurrentHashMap<>();

    public QuantumTimeGpsItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient()) return ActionResult.SUCCESS;

        if (world instanceof ServerWorld sw && user instanceof ServerPlayerEntity sp) {
            if (user.isSneaking()) {
                ANCHORS.put(user.getUuid(), new Anchor(sw.getRegistryKey(), user.getX(), user.getY(), user.getZ(), user.getYaw(), user.getPitch()));
                sw.spawnParticles(ParticleTypes.PORTAL, user.getX(), user.getY() + 1.0, user.getZ(), 35, 0.5, 0.8, 0.5, 0.15);
                sw.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, SoundCategory.PLAYERS, 0.9f, 1.3f);
                sp.sendMessage(Text.literal(String.format("J.A.R.V.I.S.: Quantum Time-GPS Anchor locked at (%.0f, %.0f, %.0f)!",
                    user.getX(), user.getY(), user.getZ())).formatted(Formatting.LIGHT_PURPLE), true);
            } else {
                Anchor a = ANCHORS.get(user.getUuid());
                if (a == null) {
                    sp.sendMessage(Text.literal("J.A.R.V.I.S.: Shift + Right-Click first to lock a Quantum Anchor!").formatted(Formatting.YELLOW), true);
                    return ActionResult.SUCCESS;
                }
                if (!a.dim().equals(sw.getRegistryKey())) {
                    sp.sendMessage(Text.literal("J.A.R.V.I.S.: Quantum Anchor is in another dimension!").formatted(Formatting.RED), true);
                    return ActionResult.SUCCESS;
                }
                Vec3d from = user.getEntityPos();
                SuitCombatHandler.broadcastVisual(sw, SuitWeapon.BIFROST_BEAM, from.add(0, 12, 0), from, 0xA855F7, 14);
                sp.requestTeleport(a.x(), a.y(), a.z());
                sp.fallDistance = 0f;
                Vec3d to = new Vec3d(a.x(), a.y(), a.z());
                SuitCombatHandler.broadcastVisual(sw, SuitWeapon.BIFROST_BEAM, to.add(0, 12, 0), to, 0x38BDF8, 14);
                sw.spawnParticles(ParticleTypes.PORTAL, a.x(), a.y() + 1.0, a.z(), 45, 0.6, 1.0, 0.6, 0.2);
                sw.playSound(null, a.x(), a.y(), a.z(),
                    SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0f, 1.25f);
                ServerPlayNetworking.send(sp, new JarvisVoicePayload("quantum_jump"));
                sp.sendMessage(Text.literal("J.A.R.V.I.S.: Quantum Tunnel jump complete!").formatted(Formatting.AQUA), true);
                user.getItemCooldownManager().set(stack, 100);
            }
        }
        return ActionResult.SUCCESS;
    }
}
