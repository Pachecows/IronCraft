package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Stark Quantum Teleportation Pad:
 * Place 2+ pads anywhere in the world; right-click any pad to beam instantaneously to the next pad in the network!
 */
public class StarkQuantumPadBlock extends DirectionalStarkBlock {
    private static final List<BlockPos> PADS = new ArrayList<>();

    public StarkQuantumPadBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        super.onBlockAdded(state, world, pos, oldState, notify);
        if (!world.isClient() && !PADS.contains(pos.toImmutable())) {
            PADS.add(pos.toImmutable());
        }
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient() || !(world instanceof ServerWorld sw)) return ActionResult.SUCCESS;
        if (!PADS.contains(pos.toImmutable())) PADS.add(pos.toImmutable());

        // Prune removed pads
        PADS.removeIf(p -> sw.isChunkLoaded(p) && !sw.getBlockState(p).isOf(this));
        if (PADS.size() < 2) {
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Place at least one more Stark Quantum Pad to establish a teleport link!").formatted(Formatting.YELLOW), true);
            return ActionResult.SUCCESS;
        }

        int idx = PADS.indexOf(pos);
        BlockPos dest = PADS.get((idx + 1) % PADS.size());
        Vec3d from = Vec3d.ofCenter(pos);
        Vec3d to = Vec3d.ofCenter(dest).add(0, 0.6, 0);

        SuitCombatHandler.broadcastVisual(sw, SuitWeapon.ORBITAL_STRIKE, from.add(0, 28, 0), from, 0x22D3EE, 16);
        SuitCombatHandler.broadcastVisual(sw, SuitWeapon.ORBITAL_STRIKE, to.add(0, 28, 0), to, 0x22D3EE, 16);
        sw.playSound(null, pos, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0f, 1.4f);
        player.requestTeleport(to.x, to.y, to.z);
        sw.playSound(null, dest, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0f, 1.6f);
        player.sendMessage(Text.literal("J.A.R.V.I.S.: Quantum Teleport complete -> [" + dest.getX() + ", " + dest.getY() + ", " + dest.getZ() + "]!").formatted(Formatting.AQUA), true);
        return ActionResult.SUCCESS;
    }
}
