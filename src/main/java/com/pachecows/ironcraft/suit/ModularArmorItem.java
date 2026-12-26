package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.reactor.ReactorMod;
import com.pachecows.ironcraft.reactor.ReactorTier;
import com.pachecows.ironcraft.registry.ModDataComponents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.function.Consumer;

public class ModularArmorItem extends Item {
    private final EquipmentType equipmentType;

    public ModularArmorItem(EquipmentType equipmentType, Settings settings) {
        super(settings
            .armor(ModArmorMaterials.IRON_SUIT, equipmentType)
            .fireproof()
            .component(ModDataComponents.SUIT_DATA, SuitData.DEFAULT)
            .component(DataComponentTypes.DYED_COLOR, new DyedColorComponent(SuitPaint.CLASSIC_RED_GOLD.getPrimaryColor()))
        );
        this.equipmentType = equipmentType;
    }

    public EquipmentType getEquipmentType() {
        return equipmentType;
    }

    public EquipmentSlot getSlot() {
        return equipmentType.getEquipmentSlot();
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        if (equipmentType == EquipmentType.CHESTPLATE && stack.get(ModDataComponents.REACTOR_DATA) != null) {
            return true;
        }
        return super.isItemBarVisible(stack);
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        if (equipmentType == EquipmentType.CHESTPLATE) {
            ReactorData reactor = stack.get(ModDataComponents.REACTOR_DATA);
            if (reactor != null && reactor.getMaxEnergy() > 0) {
                return Math.min(13, Math.round(13.0f * reactor.energy() / reactor.getMaxEnergy()));
            }
        }
        return super.getItemBarStep(stack);
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        if (equipmentType == EquipmentType.CHESTPLATE) {
            ReactorData reactor = stack.get(ModDataComponents.REACTOR_DATA);
            if (reactor != null) {
                return reactor.getTier().getGlowColor();
            }
        }
        return super.getItemBarColor(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        SuitData suit = stack.getOrDefault(ModDataComponents.SUIT_DATA, SuitData.DEFAULT);
        textConsumer.accept(Text.literal("Suit: " + suit.suitName()).formatted(Formatting.GOLD));
        textConsumer.accept(Text.literal("Alloy: " + suit.getAlloy().getDisplayName()).formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal("Paint: " + suit.getPaint().getDisplayName()).formatted(Formatting.GRAY));

        if (equipmentType == EquipmentType.CHESTPLATE) {
            ReactorData reactor = stack.get(ModDataComponents.REACTOR_DATA);
            if (reactor != null) {
                ReactorTier tier = reactor.getTier();
                textConsumer.accept(Text.literal("Core: " + tier.getDisplayName()).formatted(Formatting.AQUA));
                textConsumer.accept(Text.literal(String.format("Arc Energy: %,d / %,d AE (+%,d/s)",
                    reactor.energy(), reactor.getMaxEnergy(), reactor.getRechargePerSec(false))).formatted(Formatting.WHITE));
                List<ReactorMod> mods = reactor.getMods();
                if (!mods.isEmpty()) {
                    textConsumer.accept(Text.literal("Reactor Mods: " + mods.size() + "/" + ReactorData.MAX_MODS).formatted(Formatting.YELLOW));
                }
            } else {
                textConsumer.accept(Text.literal("No Arc Reactor Installed! Insert one at Stark Armor Station.").formatted(Formatting.RED));
            }

            List<SuitWeapon> weapons = suit.getWeapons();
            if (!weapons.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < weapons.size(); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(weapons.get(i).getDisplayName());
                }
                textConsumer.accept(Text.literal("Weapons: " + sb).formatted(Formatting.LIGHT_PURPLE));
            }

            List<SuitAbility> abilities = suit.getAbilities();
            if (!abilities.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < abilities.size(); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(abilities.get(i).getDisplayName());
                }
                textConsumer.accept(Text.literal("Tech: " + sb).formatted(Formatting.GREEN));
            }
        }
    }
}
