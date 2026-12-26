package com.pachecows.ironcraft.suit;

import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.Consumer;

public class WeaponModuleItem extends Item {
    private final SuitWeapon weapon;

    public WeaponModuleItem(SuitWeapon weapon, Settings settings) {
        super(settings.maxCount(16));
        this.weapon = weapon;
    }

    public SuitWeapon getWeapon() {
        return weapon;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("Weapon Module: " + weapon.getDisplayName()).formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal(weapon.getDescription()).formatted(Formatting.GRAY));
        textConsumer.accept(Text.literal(String.format("Energy: %d AE | Damage: %.1f | Min Reactor: Tier %d",
            weapon.getEnergyCost(), weapon.getBaseDamage(), weapon.getMinReactorTier())).formatted(Formatting.YELLOW));
        textConsumer.accept(Text.literal("Equip onto your suit at the Stark Armor Station.").formatted(Formatting.GREEN));
    }
}
