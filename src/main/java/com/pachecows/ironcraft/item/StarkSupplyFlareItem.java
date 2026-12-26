package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.network.JarvisVoicePayload;
import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Stark Industries Orbital Supply Drop Flare:
 * Right-click to summon an orbital Stark Supply Crate from high altitude with a 3D beam & shockwave,
 * packed with Alloys, Arc Batteries, Stark Circuits, Reactor Mods, and rare Nanotech/Uru!
 */
public class StarkSupplyFlareItem extends Item {
    public StarkSupplyFlareItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient()) return ActionResult.SUCCESS;

        if (world instanceof ServerWorld sw && user instanceof ServerPlayerEntity sp) {
            Vec3d look = user.getRotationVec(1.0f);
            int tx = (int) Math.floor(user.getX() + look.x * 5.0);
            int tz = (int) Math.floor(user.getZ() + look.z * 5.0);
            int ty = sw.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, tx, tz);
            if (ty < sw.getBottomY() + 2) ty = (int) user.getY();
            BlockPos dropPos = new BlockPos(tx, ty, tz);

            // 3D Orbital Drop Beam from sky!
            Vec3d skyFrom = new Vec3d(tx + 0.5, ty + 48.0, tz + 0.5);
            Vec3d groundTo = new Vec3d(tx + 0.5, ty + 0.5, tz + 0.5);
            SuitCombatHandler.broadcastVisual(sw, SuitWeapon.ORBITAL_STRIKE, skyFrom, groundTo, 0x38BDF8, 18);
            sw.spawnParticles(ParticleTypes.EXPLOSION, tx + 0.5, ty + 0.6, tz + 0.5, 4, 0.8, 0.2, 0.8, 0.05);
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, tx + 0.5, ty + 1.2, tz + 0.5, 40, 0.9, 1.0, 0.9, 0.16);
            sw.playSound(null, dropPos, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.85f, 1.15f);
            sw.playSound(null, dropPos, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.3f);

            // Spawn Stark Supply Crate (Chest)
            sw.setBlockState(dropPos, Blocks.CHEST.getDefaultState(), 3);
            if (sw.getBlockEntity(dropPos) instanceof ChestBlockEntity chest) {
                Random rng = new Random(sw.getTime() ^ user.getUuid().getMostSignificantBits());
                chest.setStack(0, new ItemStack(ModItems.GOLD_TITANIUM_INGOT, 4 + rng.nextInt(5)));
                chest.setStack(1, new ItemStack(ModItems.STARK_CIRCUIT, 4 + rng.nextInt(5)));
                chest.setStack(2, new ItemStack(ModItems.ARC_BATTERY_CELL, 2 + rng.nextInt(3)));
                chest.setStack(3, new ItemStack(ModItems.PALLADIUM_INGOT, 3 + rng.nextInt(4)));
                chest.setStack(4, new ItemStack(ModItems.VIBRANIUM_INGOT, 1 + rng.nextInt(3)));
                if (rng.nextInt(3) == 0) chest.setStack(5, new ItemStack(ModItems.NANOTECH_CLUSTER, 1 + rng.nextInt(2)));
                if (rng.nextInt(5) == 0) chest.setStack(6, new ItemStack(ModItems.URU_INGOT, 1));
                Item[] bonusMods = {
                    ModItems.MOD_CAPACITOR_II, ModItems.MOD_SUPERCONDUCTOR, ModItems.MOD_RAPID_CYCLER,
                    ModItems.MOD_PLASMA_FOCUSER, ModItems.MOD_CRYO_COOLANT, ModItems.MOD_AEGIS_SHIELD_MATRIX
                };
                chest.setStack(7, new ItemStack(bonusMods[rng.nextInt(bonusMods.length)]));
            }

            ServerPlayNetworking.send(sp, new JarvisVoicePayload("supply_drop"));
            sp.sendMessage(Text.literal("J.A.R.V.I.S.: Stark Orbital Supply Crate landed at (" + tx + ", " + ty + ", " + tz + ")!").formatted(Formatting.AQUA), true);

            if (!user.getAbilities().creativeMode) stack.decrement(1);
            user.getItemCooldownManager().set(stack, 60);
        }
        return ActionResult.SUCCESS;
    }
}
