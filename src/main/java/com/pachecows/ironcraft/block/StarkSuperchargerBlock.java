package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitHelper;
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
 * Stark Arc Supercharger: Right-click to instantly recharge & overcharge (150%) your personal Arc Reactor!
 */
public class StarkSuperchargerBlock extends DirectionalStarkBlock {
    public StarkSuperchargerBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) return ActionResult.SUCCESS;

        ReactorData reactor = SuitHelper.getReactorData(player);
        if (reactor == null) {
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Implant an Arc Reactor first to use the Stark Supercharger!").formatted(Formatting.YELLOW), true);
            return ActionResult.SUCCESS;
        }

        int targetEnergy = Math.round(reactor.getMaxEnergy() * 1.5f);
        ReactorData charged = reactor.addEnergy(Math.max(0, targetEnergy - reactor.energy()), true);
        SuitHelper.setReactorData(player, charged);

        // Also repair 50% durability on all worn Modular Iron Man Armor pieces!
        boolean repaired = false;
        net.minecraft.entity.EquipmentSlot[] slots = {
            net.minecraft.entity.EquipmentSlot.HEAD, net.minecraft.entity.EquipmentSlot.CHEST,
            net.minecraft.entity.EquipmentSlot.LEGS, net.minecraft.entity.EquipmentSlot.FEET
        };
        for (var slot : slots) {
            net.minecraft.item.ItemStack st = player.getEquippedStack(slot);
            if (!st.isEmpty() && st.isDamaged()) {
                int fix = Math.max(1, st.getMaxDamage() / 2);
                st.setDamage(Math.max(0, st.getDamage() - fix));
                repaired = true;
            }
        }

        if (world instanceof ServerWorld sw) {
            Vec3d from = Vec3d.ofCenter(pos).add(0, 0.5, 0);
            Vec3d to = player.getEyePos().add(0, -0.3, 0);
            SuitCombatHandler.broadcastVisual(sw, SuitWeapon.ARC_WHIP_LASH, from, to, reactor.getTier().getGlowColor(), 14);
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.1, player.getZ(), 35, 0.5, 0.7, 0.5, 0.16);
        }
        world.playSound(null, pos, SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.BLOCKS, 1.0f, 1.4f);
        player.sendMessage(Text.literal("J.A.R.V.I.S.: Arc Reactor SUPERCHARGED to " +
            String.format("%,d AE (150%%)", charged.energy()) + (repaired ? " + Suit Armor Repaired!" : "!")).formatted(Formatting.AQUA), true);
        return ActionResult.SUCCESS;
    }
}
