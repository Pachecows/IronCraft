package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.registry.ModBlockEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Stark Base Forcefield Dome Generator:
 * Projects a 16-block glowing 3D cyan energy dome that physically repels & zaps hostile mobs!
 */
public class StarkForcefieldBlock extends DirectionalStarkBlock implements BlockEntityProvider {
    public StarkForcefieldBlock(Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StarkMachineBlockEntity(ModBlockEntities.STARK_FORCEFIELD, pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient()) return null;
        return (w, pos, st, be) -> {
            if (w.getTime() % 10 != 0 || !(w instanceof ServerWorld sw)) return;
            Vec3d center = Vec3d.ofCenter(pos);
            for (HostileEntity mob : sw.getEntitiesByClass(HostileEntity.class, Box.of(center, 32, 24, 32), LivingEntity::isAlive)) {
                double d = mob.getEntityPos().distanceTo(center);
                if (d < 16.5) {
                    Vec3d out = mob.getEntityPos().subtract(center);
                    if (out.lengthSquared() < 0.01) out = new Vec3d(1, 0, 0);
                    out = out.normalize().multiply(1.25).add(0, 0.35, 0);
                    mob.setVelocity(out);
                    mob.damage(sw, sw.getDamageSources().magic(), 4.0f);
                    sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, mob.getX(), mob.getY() + 1.0, mob.getZ(), 8, 0.3, 0.4, 0.3, 0.12);
                }
            }
        };
    }
}
