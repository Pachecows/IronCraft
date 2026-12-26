package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.network.JarvisVoicePayload;
import com.pachecows.ironcraft.registry.ModBlocks;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Stark Repulsor Elevator Pad:
 * Stand on the pad and press SPACE (Jump) to go UP, or SHIFT (Sneak) to go DOWN (up to 48 blocks)!
 * Right-click also works as a fallback.
 */
public class StarkElevatorBlock extends DirectionalStarkBlock {
    public StarkElevatorBlock(Settings settings) {
        super(settings);
    }

    public static boolean tryElevator(ServerWorld sw, BlockPos pos, ServerPlayerEntity player, boolean goUp) {
        int step = goUp ? 1 : -1;
        for (int dy = 2; dy <= 48; dy++) {
            BlockPos target = pos.add(0, dy * step, 0);
            if (sw.getBlockState(target).isOf(ModBlocks.STARK_ELEVATOR)) {
                Vec3d from = Vec3d.ofCenter(pos).add(0, 0.5, 0);
                Vec3d to = Vec3d.ofCenter(target).add(0, 1.05, 0);
                SuitCombatHandler.broadcastVisual(sw, SuitWeapon.REPULSOR, from, to, 0x38BDF8, 12);
                ModSounds.playFlightToggle(sw, to.x, to.y, to.z, goUp);
                player.setVelocity(player.getVelocity().x, 0.0, player.getVelocity().z);
                player.requestTeleport(to.x, to.y, to.z);
                player.fallDistance = 0f;
                ServerPlayNetworking.send(player, new JarvisVoicePayload("elevator"));
                player.sendMessage(Text.literal("Stark Repulsor Lift [" + (goUp ? "UP" : "DOWN") + "] -> Floor Y=" + target.getY()).formatted(Formatting.AQUA), true);
                return true;
            }
        }
        return false;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient() || !(world instanceof ServerWorld sw) || !(player instanceof ServerPlayerEntity sp)) {
            return ActionResult.SUCCESS;
        }
        boolean goUp = !player.isSneaking();
        if (!tryElevator(sw, pos, sp, goUp)) {
            player.sendMessage(Text.literal("Stand on pad & press SPACE (Up) or SHIFT (Down) — no aligned elevator within 48 blocks.").formatted(Formatting.YELLOW), true);
        }
        return ActionResult.SUCCESS;
    }
}
