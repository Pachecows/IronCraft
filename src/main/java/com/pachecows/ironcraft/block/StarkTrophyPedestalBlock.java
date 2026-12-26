package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Stark Hall-of-Armor Holographic Trophy Pedestal:
 * Right-click to project a glowing 3D Stark Expo holographic emblem above the pedestal!
 */
public class StarkTrophyPedestalBlock extends DirectionalStarkBlock {
    private static final String[] HOLOGRAMS = {
        "ARC REACTOR MK.LXXXV SCHEMATIC",
        "VERONICA ORBITAL BATTLESHIP BLUEPRINT",
        "STARK TOWER ARCHITECTURAL HOLOGRAM",
        "MARK LXXXV NANOTECH WIREFRAME"
    };
    private static int cycleIdx = 0;

    public StarkTrophyPedestalBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) return ActionResult.SUCCESS;
        if (world instanceof ServerWorld sw) {
            String label = HOLOGRAMS[(cycleIdx++) % HOLOGRAMS.length];
            Vec3d base = Vec3d.ofCenter(pos).add(0, 0.6, 0);
            Vec3d top = base.add(0, 2.2, 0);
            SuitCombatHandler.broadcastVisual(sw, SuitWeapon.UNIBEAM, base, top, 0x38BDF8, 16);
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, top.x, top.y - 0.6, top.z, 30, 0.45, 0.5, 0.45, 0.08);
            sw.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 1.0f, 1.35f);
            player.sendMessage(Text.literal("STARK EXPO HOLO-PEDESTAL // Projecting: " + label).formatted(Formatting.AQUA), true);
        }
        return ActionResult.SUCCESS;
    }
}
