package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.network.JarvisVoicePayload;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.function.Consumer;

/**
 * Avengers: Endgame Mark LXXXV Nano-Gauntlet ("And I... am... Iron Man.")!
 * Unleashes a colossal golden-prismatic 3D shockwave dusting all hostiles within 64 blocks.
 */
public class NanoGauntletItem extends Item {
    public NanoGauntletItem(Settings settings) {
        super(settings.maxCount(1));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient()) return ActionResult.SUCCESS;
        ServerWorld sw = (ServerWorld) world;
        Vec3d pos = user.getEntityPos();

        if (user instanceof ServerPlayerEntity sp) {
            ServerPlayNetworking.send(sp, new JarvisVoicePayload("snap"));
        }
        ModSounds.playOrbitalStrike(sw, pos.x, pos.y, pos.z);
        SuitCombatHandler.broadcastVisual(sw, SuitWeapon.EMP_PULSE, pos.add(0, 1.2, 0), pos.add(0, 2.5, 0), 0xFACC15, 36);
        SuitCombatHandler.broadcastVisual(sw, SuitWeapon.ORBITAL_STRIKE, pos.add(0, 72, 0), pos, 0xC084FC, 32);

        int dusted = 0;
        Box area = Box.of(pos, 128, 64, 128);
        for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, area, t -> t != user && t.isAlive() && t instanceof HostileEntity)) {
            sw.spawnParticles(ParticleTypes.ASH, e.getX(), e.getY() + 1.0, e.getZ(), 24, 0.5, 0.8, 0.5, 0.05);
            sw.spawnParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + 1.0, e.getZ(), 10, 0.4, 0.7, 0.4, 0.08);
            e.damage(sw, sw.getDamageSources().magic(), 150.0f);
            dusted++;
        }

        user.getItemCooldownManager().set(user.getStackInHand(hand), 400); // 20s cooldown
        user.sendMessage(Text.literal("AND I AM IRON MAN! Snapped " + dusted + " hostile(s) into cosmic dust!").formatted(Formatting.GOLD), false);
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("Avengers: Endgame Ultimate Artifact").formatted(Formatting.GOLD));
        textConsumer.accept(Text.literal("Right-Click: Unleash The Snap (150 cosmic damage to all hostiles in 64m)").formatted(Formatting.LIGHT_PURPLE));
    }
}
