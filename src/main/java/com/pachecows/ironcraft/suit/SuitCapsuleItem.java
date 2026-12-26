package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.registry.ModDataComponents;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class SuitCapsuleItem extends Item {
    public SuitCapsuleItem(Settings settings) {
        super(settings.maxCount(1).component(ModDataComponents.CAPSULE_PRESET, SuitPreset.MARK_III.getId()));
    }

    public static SuitPreset getPreset(ItemStack stack) {
        String id = stack.getOrDefault(ModDataComponents.CAPSULE_PRESET, SuitPreset.MARK_III.getId());
        return SuitPreset.byId(id);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack capsule = user.getStackInHand(hand);
        SuitPreset preset = getPreset(capsule);

        if (!world.isClient()) {
            ItemStack[] suitPieces = SuitHelper.createPresetSuit(preset);
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

            for (int i = 0; i < 4; i++) {
                ItemStack existing = user.getEquippedStack(slots[i]).copy();
                user.equipStack(slots[i], suitPieces[i]);
                if (!existing.isEmpty()) {
                    if (!user.getInventory().insertStack(existing)) {
                        user.dropItem(existing, false);
                    }
                }
            }

            // If player has no personal Arc Reactor yet, implant this preset's reactor automatically!
            if (!com.pachecows.ironcraft.reactor.PlayerReactorManager.hasPersonalReactor(user)) {
                com.pachecows.ironcraft.reactor.ReactorData presetReactor =
                    com.pachecows.ironcraft.reactor.ReactorData.createWithMods(preset.getReactorTier(), preset.getReactorMods());
                com.pachecows.ironcraft.reactor.PlayerReactorManager.set(user, presetReactor, true);
            }

            if (!user.getAbilities().creativeMode) {
                capsule.decrement(1);
            }

            com.pachecows.ironcraft.registry.ModSounds.playSuitDeploy(world, user.getX(), user.getY(), user.getZ());

            if (world instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY() + 1.0, user.getZ(),
                    30, 0.5, 0.8, 0.5, 0.15);
            }

            user.sendMessage(Text.literal("Deployed " + preset.getDisplayName() + " [" + preset.getSource() + "]!")
                .formatted(Formatting.AQUA), true);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        SuitPreset preset = getPreset(stack);
        textConsumer.accept(Text.literal(preset.getDisplayName()).formatted(Formatting.GOLD));
        textConsumer.accept(Text.literal("Origin: " + preset.getSource()).formatted(Formatting.GRAY));
        textConsumer.accept(Text.literal("Alloy: " + preset.getAlloy().getDisplayName()).formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal("Reactor: " + preset.getReactorTier().getDisplayName()).formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal("Right-click to instantly deploy full 4-piece suit!").formatted(Formatting.GREEN));
    }
}
