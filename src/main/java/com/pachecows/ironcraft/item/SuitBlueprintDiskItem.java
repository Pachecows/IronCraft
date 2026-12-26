package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitHelper;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.function.Consumer;

/**
 * Shareable Stark CAD Blueprint Disk:
 * - Shift + Right-Click while wearing any custom suit: saves its CAD design (Alloy, Frame, RGB Paint, Name) onto the disk!
 * - Right-Click while wearing Modular Armor: clones the saved CAD design onto your worn armor!
 */
public class SuitBlueprintDiskItem extends Item {
    public SuitBlueprintDiskItem(Settings settings) {
        super(settings.maxCount(1));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient()) return ActionResult.SUCCESS;
        ItemStack disk = user.getStackInHand(hand);
        SuitData worn = SuitHelper.getSuitData(user);

        if (user.isSneaking()) {
            if (worn == null) {
                user.sendMessage(Text.literal("Wear a Modular Suit and Shift+Right-Click to save its CAD blueprint!").formatted(Formatting.YELLOW), true);
                return ActionResult.SUCCESS;
            }
            disk.set(ModDataComponents.SUIT_DATA, worn);
            ModSounds.playSuitDeploy(world, user.getX(), user.getY(), user.getZ());
            user.sendMessage(Text.literal("Saved CAD Blueprint [" + worn.suitName() + "] onto Blueprint Disk!").formatted(Formatting.AQUA), true);
            return ActionResult.SUCCESS;
        }

        SuitData saved = disk.get(ModDataComponents.SUIT_DATA);
        if (saved == null) {
            user.sendMessage(Text.literal("Blueprint Disk is blank! Shift+Right-Click while wearing a suit to record it.").formatted(Formatting.YELLOW), true);
            return ActionResult.SUCCESS;
        }
        if (worn == null) {
            user.sendMessage(Text.literal("Wear Modular Iron Armor to apply CAD Blueprint [" + saved.suitName() + "]!").formatted(Formatting.YELLOW), true);
            return ActionResult.SUCCESS;
        }

        SuitData applied = user.getAbilities().creativeMode ? saved : new SuitData(
            saved.suitName(), saved.alloyId(), saved.paintId(), saved.scaleId(),
            worn.weaponIds(), worn.abilityIds(), worn.activeWeaponIndex(),
            worn.flightEnabled(), worn.shieldEnabled(), worn.stealthEnabled(), worn.blockDestruction(),
            saved.customPrimaryRgb(), saved.customSecondaryRgb(), saved.customGlowRgb(), worn.suitXp(), worn.flightMode()
        );
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot slot : slots) {
            ItemStack piece = user.getEquippedStack(slot);
            if (piece.getItem() instanceof ModularArmorItem) {
                SuitHelper.applySuitData(piece, applied, null);
            }
        }
        ModSounds.playSuitDeploy(world, user.getX(), user.getY(), user.getZ());
        user.sendMessage(Text.literal("Applied Stark CAD Blueprint [" + saved.suitName() + "]!").formatted(Formatting.GOLD), true);
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        SuitData saved = stack.get(ModDataComponents.SUIT_DATA);
        if (saved != null) {
            textConsumer.accept(Text.literal("Blueprint: " + saved.suitName()).formatted(Formatting.GOLD));
            textConsumer.accept(Text.literal("Alloy: " + saved.getAlloy().getDisplayName() + " · " + saved.getScale().getDisplayName()).formatted(Formatting.AQUA));
            textConsumer.accept(Text.literal("Right-Click while wearing armor to apply!").formatted(Formatting.GREEN));
        } else {
            textConsumer.accept(Text.literal("Blank Stark CAD Disk").formatted(Formatting.GRAY));
            textConsumer.accept(Text.literal("Shift + Right-Click while wearing a suit to save!").formatted(Formatting.AQUA));
        }
    }
}
