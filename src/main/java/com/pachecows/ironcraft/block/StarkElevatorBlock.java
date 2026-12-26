package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.network.JarvisVoicePayload;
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
 * Place vertically aligned pads inside Stark Towers or Workshops!
 * - Right-Click: Ascend to the next Stark Elevator above (up to 48 blocks)
 * - Shift + Right-Click: Descend to the next Stark Elevator below (up to 48 blocks)
 */
public class StarkElevatorBlock extends Block {
    public StarkElevatorBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient() || !(world instanceof ServerWorld sw)) return ActionResult.SUCCESS;
        boolean down = player.isSneaking();
        int step = down ? -1 : 1;

        for (int dy = 2; dy <= 48; dy++) {
            BlockPos target = pos.add(0, dy * step, 0);
            if (sw.getBlockState(target).isOf(this)) {
                Vec3d from = Vec3d.ofCenter(pos).add(0, 0.5, 0);
                Vec3d to = Vec3d.ofCenter(target).add(0, 1.0, 0);
                SuitCombatHandler.broadcastVisual(sw, SuitWeapon.REPULSOR, from, to, 0x38BDF8, 12);
                ModSounds.playFlightToggle(sw, to.x, to.y, to.z, !down);
                player.requestTeleport(to.x, to.y, to.z);
                if (player instanceof ServerPlayerEntity sp) {
                    ServerPlayNetworking.send(sp, new JarvisVoicePayload("elevator"));
                }
                player.sendMessage(Text.literal("Stark Repulsor Lift: Floor Y=" + target.getY()).formatted(Formatting.AQUA), true);
                return ActionResult.SUCCESS;
            }
        }
        player.sendMessage(Text.literal("No Stark Repulsor Elevator found " + (down ? "below" : "above") + " within 48 blocks!").formatted(Formatting.YELLOW), true);
        return ActionResult.SUCCESS;
    }
}
