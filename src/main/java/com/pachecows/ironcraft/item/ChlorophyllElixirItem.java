package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.suit.SuitTickHandler;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.effect.StatusEffects;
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

import java.util.function.Consumer;

/**
 * Tony Stark's Chlorophyll Detox Elixir from Iron Man 2 — cures Palladium Toxicity!
 */
public class ChlorophyllElixirItem extends Item {
    public ChlorophyllElixirItem(Settings settings) {
        super(settings.maxCount(16));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient()) {
            SuitTickHandler.clearPalladiumToxicity(user.getUuid());
            user.removeStatusEffect(StatusEffects.WEAKNESS);
            user.removeStatusEffect(StatusEffects.NAUSEA);
            user.removeStatusEffect(StatusEffects.POISON);
            user.heal(4.0f);
            if (!user.getAbilities().creativeMode) stack.decrement(1);
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_GENERIC_DRINK.value(), SoundCategory.PLAYERS, 0.9f, 1.15f);
            user.sendMessage(Text.literal("J.A.R.V.I.S.: Blood Palladium Toxicity purged to 0%.").formatted(Formatting.GREEN), true);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("Tony Stark's Chlorophyll Detox (Iron Man 2)").formatted(Formatting.GREEN));
        textConsumer.accept(Text.literal("Right-click to purge Palladium Toxicity & heal.").formatted(Formatting.GRAY));
    }
}
