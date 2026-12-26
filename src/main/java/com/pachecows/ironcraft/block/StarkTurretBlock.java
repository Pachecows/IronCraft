package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.registry.ModBlockEntities;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Automated Stark Base Defense Laser Turret:
 * Scans 28 blocks every second and fires 3D cyan Repulsor beams at hostile mobs & bosses!
 */
public class StarkTurretBlock extends DirectionalStarkBlock implements BlockEntityProvider {
    public StarkTurretBlock(Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StarkMachineBlockEntity(ModBlockEntities.STARK_DEFENSE_TURRET, pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient()) return null;
        return (w, pos, st, be) -> {
            if (w.getTime() % 20 != 0 || !(w instanceof ServerWorld sw)) return;
            Vec3d origin = Vec3d.ofCenter(pos).add(0, 0.9, 0);
            var mobs = sw.getEntitiesByClass(HostileEntity.class, Box.of(origin, 56, 28, 56), LivingEntity::isAlive);
            if (!mobs.isEmpty()) {
                HostileEntity target = mobs.get(0);
                SuitCombatHandler.broadcastVisual(sw, SuitWeapon.REPULSOR, origin, target.getEyePos(), 0x38BDF8, 8);
                ModSounds.playRepulsor(sw, origin.x, origin.y, origin.z);
                target.damage(sw, sw.getDamageSources().magic(), 12.0f);
            }
        };
    }
}
