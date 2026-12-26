package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.block.StarkArmorStandBlockEntity;
import com.pachecows.ironcraft.network.GantryVisualPayload;
import com.pachecows.ironcraft.registry.ModSounds;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class GantryAnimationManager {
    private static final Map<UUID, ActiveGantry> ACTIVE = new HashMap<>();

    private static class ActiveGantry {
        final BlockPos standPos;
        final boolean equipping;
        int tick = 0;

        ActiveGantry(BlockPos standPos, boolean equipping) {
            this.standPos = standPos;
            this.equipping = equipping;
        }
    }

    public static void startSequence(ServerPlayerEntity player, BlockPos standPos, boolean equipping) {
        if (ACTIVE.containsKey(player.getUuid())) return;
        ACTIVE.put(player.getUuid(), new ActiveGantry(standPos, equipping));

        ServerWorld world = (ServerWorld) player.getEntityWorld();
        int glow = 0x38BDF8;
        GantryVisualPayload pkt = new GantryVisualPayload(
            player.getX(), player.getY(), player.getZ(),
            standPos.getX() + 0.5, standPos.getY() + 1.0, standPos.getZ() + 0.5,
            equipping, glow, 42
        );
        for (ServerPlayerEntity other : world.getPlayers()) {
            if (other.squaredDistanceTo(player) <= 96.0 * 96.0) {
                ServerPlayNetworking.send(other, pkt);
            }
        }
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.PLAYERS, 0.8f, 1.3f);
        player.sendMessage(Text.literal(equipping
            ? "J.A.R.V.I.S.: Initiating Stark Gantry Suit-Up Sequence..."
            : "J.A.R.V.I.S.: Disengaging armor into Hall of Armor...").formatted(Formatting.AQUA), true);
    }

    public static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) return;
        Iterator<Map.Entry<UUID, ActiveGantry>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            ActiveGantry g = entry.getValue();
            if (player == null || !player.isAlive()) {
                it.remove();
                continue;
            }
            ServerWorld world = (ServerWorld) player.getEntityWorld();
            if (!(world.getBlockEntity(g.standPos) instanceof StarkArmorStandBlockEntity stand)) {
                it.remove();
                continue;
            }

            g.tick++;

            // Avengers 1 sequential mechanical lock-on / detach!
            // Equip order: Boots (3) -> Legs (2) -> Chest (1) -> Helmet (0)
            // Unequip order: Helmet (0) -> Chest (1) -> Legs (2) -> Boots (3)
            int pieceIndex = -1;
            if (g.tick == 8) pieceIndex = g.equipping ? 3 : 0;
            else if (g.tick == 18) pieceIndex = g.equipping ? 2 : 1;
            else if (g.tick == 28) pieceIndex = g.equipping ? 1 : 2;
            else if (g.tick == 38) pieceIndex = g.equipping ? 0 : 3;

            if (pieceIndex >= 0) {
                EquipmentSlot slot = StarkArmorStandBlockEntity.indexToSlot(pieceIndex);
                if (g.equipping) {
                    ItemStack fromStand = stand.getPiece(pieceIndex).copy();
                    if (!fromStand.isEmpty()) {
                        ItemStack prev = player.getEquippedStack(slot).copy();
                        player.equipStack(slot, fromStand);
                        stand.setPiece(pieceIndex, ItemStack.EMPTY);
                        if (!prev.isEmpty() && !player.getInventory().insertStack(prev)) {
                            player.dropItem(prev, false);
                        }
                    }
                } else {
                    ItemStack worn = player.getEquippedStack(slot).copy();
                    if (worn.getItem() instanceof ModularArmorItem) {
                        stand.setPiece(pieceIndex, worn);
                        player.equipStack(slot, ItemStack.EMPTY);
                    }
                }

                float pitch = 1.0f + (g.tick / 40.0f) * 0.55f;
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value(), SoundCategory.PLAYERS, 0.9f, pitch);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLOCK_PISTON_CONTRACT, SoundCategory.PLAYERS, 0.6f, pitch + 0.2f);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 0.4 + (3 - pieceIndex) * 0.42, player.getZ(),
                    14, 0.35, 0.15, 0.35, 0.08);
            }

            if (g.tick >= 40) {
                ModSounds.playSuitDeploy(world, player.getX(), player.getY(), player.getZ());
                player.sendMessage(Text.literal(g.equipping
                    ? "J.A.R.V.I.S.: Suit deployment complete. All systems online."
                    : "J.A.R.V.I.S.: Armor safely docked in Hall of Armor.").formatted(Formatting.GREEN), true);
                it.remove();
            }
        }
    }
}
