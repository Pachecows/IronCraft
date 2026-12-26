package com.pachecows.ironcraft.reactor;

import com.pachecows.ironcraft.registry.ModDataComponents;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.List;
import java.util.function.Consumer;

public class ArcReactorItem extends Item {
    private final ReactorTier tier;

    public ArcReactorItem(ReactorTier tier, Settings settings) {
        super(settings.maxCount(1).component(ModDataComponents.REACTOR_DATA, ReactorData.createDefault(tier)));
        this.tier = tier;
    }

    public ReactorTier getTier() {
        return tier;
    }

    public static ReactorData getReactorData(ItemStack stack, ReactorTier fallback) {
        ReactorData data = stack.get(ModDataComponents.REACTOR_DATA);
        return data != null ? data : ReactorData.createDefault(fallback);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack reactorStack = user.getStackInHand(hand);
        Hand otherHand = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ItemStack otherStack = user.getStackInHand(otherHand);

        if (otherStack.getItem() instanceof ReactorModItem modItem) {
            ReactorData data = getReactorData(reactorStack, tier);
            ReactorMod mod = modItem.getMod();
            if (data.hasMod(mod)) {
                if (!world.isClient()) {
                    user.sendMessage(Text.literal("Reactor already has " + mod.getDisplayName() + "!").formatted(Formatting.YELLOW), true);
                }
                return ActionResult.FAIL;
            }
            if (data.modIds().size() >= ReactorData.MAX_MODS) {
                if (!world.isClient()) {
                    user.sendMessage(Text.literal("Reactor mod slots full (max " + ReactorData.MAX_MODS + ")!").formatted(Formatting.RED), true);
                }
                return ActionResult.FAIL;
            }
            if (!world.isClient()) {
                ReactorData updated = data.withAddedMod(mod);
                // Top up the newly added capacity by 25% immediately as a nice bonus
                int bonus = (updated.getMaxEnergy() - data.getMaxEnergy()) / 4;
                reactorStack.set(ModDataComponents.REACTOR_DATA, updated.addEnergy(bonus, false));
                if (!user.getAbilities().creativeMode) {
                    otherStack.decrement(1);
                }
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.4f);
                user.sendMessage(Text.literal("Installed " + mod.getDisplayName() + "! Capacity: " +
                    String.format("%,d AE", updated.getMaxEnergy())).formatted(Formatting.AQUA), true);
            }
            return ActionResult.SUCCESS;
        }

        // Implant / swap this Arc Reactor directly as the player's personal Arc Reactor!
        if (!world.isClient()) {
            ReactorData newData = getReactorData(reactorStack, tier);
            ReactorData oldData = PlayerReactorManager.get(user);
            PlayerReactorManager.set(user, newData, true);

            if (oldData != null) {
                ItemStack oldStack = createItemStack(oldData);
                if (!user.getAbilities().creativeMode) {
                    user.setStackInHand(hand, oldStack);
                } else {
                    user.getInventory().insertStack(oldStack);
                }
            } else if (!user.getAbilities().creativeMode) {
                reactorStack.decrement(1);
            }

            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.9f, 1.5f);
            user.sendMessage(Text.literal("J.A.R.V.I.S.: Personal " + tier.getDisplayName() + " implanted! (" +
                String.format("%,d AE", newData.getMaxEnergy()) + ")").formatted(Formatting.AQUA), true);
        }
        return ActionResult.SUCCESS;
    }

    public static ItemStack createItemStack(ReactorData data) {
        Item item = switch (data.getTier()) {
            case MARK_I -> com.pachecows.ironcraft.registry.ModItems.ARC_REACTOR_MARK_I;
            case MARK_II -> com.pachecows.ironcraft.registry.ModItems.ARC_REACTOR_MARK_II;
            case VIBRANIUM -> com.pachecows.ironcraft.registry.ModItems.ARC_REACTOR_VIBRANIUM;
            case NANOTECH -> com.pachecows.ironcraft.registry.ModItems.ARC_REACTOR_NANOTECH;
            case QUANTUM -> com.pachecows.ironcraft.registry.ModItems.ARC_REACTOR_QUANTUM;
        };
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.REACTOR_DATA, data);
        return stack;
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        ReactorData data = getReactorData(stack, tier);
        if (data.getMaxEnergy() <= 0) return 0;
        return Math.min(13, Math.round(13.0f * data.energy() / data.getMaxEnergy()));
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return tier.getGlowColor();
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        ReactorData data = getReactorData(stack, tier);
        textConsumer.accept(Text.literal("Tier " + tier.getTier() + " - " + tier.getDisplayName()).formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal(String.format("Energy: %,d / %,d AE", data.energy(), data.getMaxEnergy())).formatted(Formatting.WHITE));
        textConsumer.accept(Text.literal(String.format("Recharge: +%,d AE/s", data.getRechargePerSec(false))).formatted(Formatting.GREEN));
        textConsumer.accept(Text.literal("Right-click to implant as your personal Arc Reactor!").formatted(Formatting.AQUA));
        List<ReactorMod> mods = data.getMods();
        textConsumer.accept(Text.literal("Mods (" + mods.size() + "/" + ReactorData.MAX_MODS + "):").formatted(Formatting.GOLD));
        if (mods.isEmpty()) {
            textConsumer.accept(Text.literal("  None (hold a Reactor Mod in offhand & right-click, or use Stark Station)").formatted(Formatting.DARK_GRAY));
        } else {
            for (ReactorMod m : mods) {
                textConsumer.accept(Text.literal("  + " + m.getDisplayName()).formatted(Formatting.YELLOW));
            }
        }
    }
}
