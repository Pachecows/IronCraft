package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.network.HallOfArmorListPayload;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitHelper;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StarkGantryControllerBlock extends DirectionalStarkBlock {
    public static int getLinkRange() {
        return com.pachecows.ironcraft.suit.VeronicaSatelliteManager.isLaunched() ? 256 : 128;
    }

    public StarkGantryControllerBlock(Settings settings) {
        super(settings);
    }

    /**
     * Fast chunk-based scan for all Stark Armor Stands within 50 blocks (no 3x3 restriction!).
     */
    public static List<StarkArmorStandBlockEntity> findLinkedStands(World world, BlockPos center, int radius) {
        List<StarkArmorStandBlockEntity> found = new ArrayList<>();
        int minCx = (center.getX() - radius) >> 4;
        int maxCx = (center.getX() + radius) >> 4;
        int minCz = (center.getZ() - radius) >> 4;
        int maxCz = (center.getZ() + radius) >> 4;
        double maxDistSq = (double) radius * radius;

        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                if (!world.isChunkLoaded(cx, cz)) continue;
                WorldChunk chunk = world.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof StarkArmorStandBlockEntity stand) {
                        if (stand.getPos().getSquaredDistance(center) <= maxDistSq) {
                            found.add(stand);
                        }
                    }
                }
            }
        }
        found.sort(Comparator.comparingDouble(s -> s.getPos().getSquaredDistance(center)));
        return found;
    }

    public static boolean isMultiblockFormed(World world, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                Block b = world.getBlockState(center.add(dx, 0, dz)).getBlock();
                boolean isCorner = (dx != 0 && dz != 0);
                if (isCorner && b != com.pachecows.ironcraft.registry.ModBlocks.GANTRY_SERVO_PYLON) return false;
                if (!isCorner && b != com.pachecows.ironcraft.registry.ModBlocks.STARK_TITANIUM_CASING) return false;
            }
        }
        return true;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) return ActionResult.SUCCESS;
        if (!(player instanceof ServerPlayerEntity sp)) return ActionResult.PASS;

        if (!isMultiblockFormed(world, pos)) {
            ServerPlayNetworking.send(sp, new com.pachecows.ironcraft.network.MultiblockGhostPayload(pos, 2));
            sp.sendMessage(net.minecraft.text.Text.literal("Gantry Pad incomplete! Follow the 3D Hologram: 4x Stark Titanium Floor (sides) + 4x Gantry Servo Base (corners).").formatted(net.minecraft.util.Formatting.RED), true);
            return ActionResult.FAIL;
        }

        List<StarkArmorStandBlockEntity> stands = findLinkedStands(world, pos, getLinkRange());
        List<HallOfArmorListPayload.StandEntry> entries = new ArrayList<>();

        for (StarkArmorStandBlockEntity stand : stands) {
            int dist = (int) Math.round(Math.sqrt(stand.getPos().getSquaredDistance(pos)));
            if (stand.hasAnyArmor()) {
                ItemStack chest = stand.getPiece(1);
                ItemStack ref = !chest.isEmpty() ? chest : (!stand.getPiece(0).isEmpty() ? stand.getPiece(0) : stand.getPiece(2));
                SuitData sd = ref.getOrDefault(ModDataComponents.SUIT_DATA, SuitData.DEFAULT);
                ReactorData rd = chest.get(ModDataComponents.REACTOR_DATA);
                String pct = rd != null && rd.getMaxEnergy() > 0 ? (Math.round(100f * rd.energy() / rd.getMaxEnergy()) + "% AE") : "No Core";
                String details = sd.getAlloy().getDisplayName() + " · " + sd.getScale().getDisplayName().split(" ")[0] + " · " + pct;
                int glow = sd.customGlowRgb() >= 0 ? sd.getGlowColor() : (rd != null ? rd.getTier().getGlowColor() : sd.getGlowColor());
                entries.add(new HallOfArmorListPayload.StandEntry(
                    stand.getPos(), true, sd.suitName(), details,
                    sd.getPrimaryColor(), sd.getSecondaryColor(), glow, dist
                ));
            } else {
                entries.add(new HallOfArmorListPayload.StandEntry(
                    stand.getPos(), false, "Empty Armor Dock", "Ready to receive armor",
                    0x334155, 0x475569, 0x38BDF8, dist
                ));
            }
        }

        boolean wearing = !SuitHelper.getChestplate(sp).isEmpty();
        ServerPlayNetworking.send(sp, new HallOfArmorListPayload(pos, wearing, entries));
        return ActionResult.SUCCESS;
    }
}
