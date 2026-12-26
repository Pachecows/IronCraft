package com.pachecows.ironcraft.suit;

import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.Consumer;

public class TechModuleItem extends Item {
    private final SuitAbility ability;

    public TechModuleItem(SuitAbility ability, Settings settings) {
        super(settings.maxCount(16));
        this.ability = ability;
    }

    public SuitAbility getAbility() {
        return ability;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("Tech Module: " + ability.getDisplayName()).formatted(Formatting.GREEN));
        textConsumer.accept(Text.literal(ability.getDescription()).formatted(Formatting.GRAY));
        textConsumer.accept(Text.literal("Min Reactor: Tier " + ability.getMinReactorTier()).formatted(Formatting.YELLOW));
        textConsumer.accept(Text.literal("Equip onto your suit at the Stark Armor Station.").formatted(Formatting.AQUA));
    }
}
