package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.entity.SentrySuitEntity;
import com.pachecows.ironcraft.registry.ModBlockEntities;
import com.pachecows.ironcraft.suit.JarvisChatHandler;
import com.pachecows.ironcraft.suit.VeronicaSatelliteManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * Stark Hologram Command Table:
 * Projects a live 3D holographic command map above the table!
 * - Right-click: Run Orbital Deep-Scan + print live tactical map telemetry (Stands, Sentries, Hostiles, Veronica)
 * - Shift + Right-click: Cycle Iron Legion Formation or Launch House Party Protocol directly from the table!
 */
public class StarkHoloTableBlock extends DirectionalStarkBlock implements BlockEntityProvider {
    public StarkHoloTableBlock(Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StarkMachineBlockEntity(ModBlockEntities.STARK_HOLO_TABLE, pos, state);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient() || !(player instanceof ServerPlayerEntity sp)) return ActionResult.SUCCESS;
        ServerWorld sw = (ServerWorld) world;

        if (player.isSneaking()) {
            JarvisChatHandler.handleCommand(sp, "formation");
            return ActionResult.SUCCESS;
        }

        int range = StarkGantryControllerBlock.getLinkRange();
        int stands = StarkGantryControllerBlock.findLinkedStands(sw, pos, range).size();
        int sentries = sw.getEntitiesByClass(SentrySuitEntity.class, Box.of(pos.toCenterPos(), 256, 128, 256), e -> e.isAlive()).size();
        int hostiles = sw.getEntitiesByClass(HostileEntity.class, Box.of(pos.toCenterPos(), 96, 64, 96), e -> e.isAlive()).size();

        player.sendMessage(Text.literal("STARK HOLO-MAP // Stands: " + stands + " | Sentries: " + sentries
            + " | Hostiles(48m): " + hostiles + " | Veronica: " + (VeronicaSatelliteManager.isLaunched() ? "ONLINE" : "OFFLINE")
            + " (Shift+Click: Formation)").formatted(Formatting.AQUA), false);
        JarvisChatHandler.triggerOrbitalScan(sp, pos);
        return ActionResult.SUCCESS;
    }
}
