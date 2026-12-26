package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.network.JarvisVoicePayload;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.suit.SuitHelper;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.function.Consumer;

/**
 * Portable Emergency Arc Battery Cell:
 * Right-Click anywhere to instantly inject +25,000 AE into your personal Arc Reactor!
 */
public class ArcBatteryCellItem extends Item {
    public ArcBatteryCellItem(Settings settings) {
        super(settings.maxCount(16));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient() || !(world instanceof ServerWorld sw)) return ActionResult.SUCCESS;
        ReactorData reactor = SuitHelper.getReactorData(user);
        if (reactor == null) {
            user.sendMessage(Text.literal("Implant an Arc Reactor first to use an Arc Battery Cell!").formatted(Formatting.YELLOW), true);
            return ActionResult.FAIL;
        }
        ReactorData charged = reactor.addEnergy(25_000, true);
        SuitHelper.setReactorData(user, charged);
        if (!user.getAbilities().creativeMode) user.getStackInHand(hand).decrement(1);
        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY() + 1.0, user.getZ(), 24, 0.4, 0.6, 0.4, 0.14);
        sw.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 0.8f, 1.6f);
        if (user instanceof ServerPlayerEntity sp) {
            ServerPlayNetworking.send(sp, new JarvisVoicePayload("battery"));
        }
        user.sendMessage(Text.literal("J.A.R.V.I.S.: +25,000 AE injected! Core at " + String.format("%,d AE", charged.energy())).formatted(Formatting.AQUA), true);
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("Portable Emergency Power Cell").formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal("Right-Click: Instantly injects +25,000 AE into your personal Arc Reactor").formatted(Formatting.GREEN));
    }
}
