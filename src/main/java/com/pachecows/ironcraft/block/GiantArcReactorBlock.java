package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.registry.ModBlockEntities;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Giant Stark Industries Arc Reactor:
 * Wirelessly beams +2,500 AE/s to all players' personal Arc Reactors within 48 blocks!
 */
public class GiantArcReactorBlock extends DirectionalStarkBlock implements BlockEntityProvider {
    public GiantArcReactorBlock(Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StarkMachineBlockEntity(ModBlockEntities.GIANT_ARC_REACTOR, pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient()) return null;
        return (w, pos, st, be) -> {
            if (w.getTime() % 20 != 0 || !(w instanceof ServerWorld sw)) return;
            Vec3d core = Vec3d.ofCenter(pos).add(0, 1.4, 0);
            for (ServerPlayerEntity p : sw.getEntitiesByClass(ServerPlayerEntity.class, Box.of(core, 96, 64, 96), e -> e.isAlive())) {
                ReactorData r = SuitHelper.getReactorData(p);
                if (r != null && r.energy() < r.getMaxEnergy()) {
                    SuitHelper.setReactorData(p, r.addEnergy(2500, false));
                    SuitCombatHandler.broadcastVisual(sw, SuitWeapon.REPULSOR, core, p.getEyePos().add(0, -0.3, 0), 0x38BDF8, 8);
                }
            }
        };
    }
}
