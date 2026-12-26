package com.pachecows.ironcraft.reactor;

import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.Consumer;

public class ReactorModItem extends Item {
    private final ReactorMod mod;

    public ReactorModItem(ReactorMod mod, Settings settings) {
        super(settings.maxCount(16));
        this.mod = mod;
    }

    public ReactorMod getMod() {
        return mod;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal(mod.getDescription()).formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal("Install via Stark Armor Station or offhand + right-click an Arc Reactor").formatted(Formatting.GRAY));
    }
}
