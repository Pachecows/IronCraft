package com.pachecows.ironcraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Stark Sky-Highway Repulsor Boost Ring:
 * Place in the sky to build Iron Man flight courses! Flying within 3.5 blocks launches you forward
 * at high Mach velocity, recharges +5,000 AE, and clears thruster heat!
 */
public class StarkBoostRingBlock extends DirectionalStarkBlock {
    public StarkBoostRingBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            player.sendMessage(Text.literal("STARK BOOST RING: Fly within 3.5 blocks to trigger Mach Boost +5,000 AE!").formatted(Formatting.AQUA), true);
        }
        return ActionResult.SUCCESS;
    }
}
