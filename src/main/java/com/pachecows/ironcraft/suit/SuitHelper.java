package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.registry.ModItems;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SuitHelper {
    public static ItemStack createArmorPiece(ModularArmorItem item, SuitData suitData, ReactorData reactorData) {
        ItemStack stack = new ItemStack(item);
        applySuitData(stack, suitData, reactorData);
        return stack;
    }

    public static void applySuitData(ItemStack stack, SuitData suitData, ReactorData reactorData) {
        if (!(stack.getItem() instanceof ModularArmorItem armorItem)) return;
        stack.set(ModDataComponents.SUIT_DATA, suitData);
        stack.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(suitData.getPrimaryColor()));

        String slotLabel = switch (armorItem.getEquipmentType()) {
            case HELMET -> "Helmet";
            case CHESTPLATE -> "Chestplate";
            case LEGGINGS -> "Leggings";
            case BOOTS -> "Boots";
            default -> "Armor";
        };
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(suitData.suitName() + " " + slotLabel));

        if (armorItem.getEquipmentType() == EquipmentType.CHESTPLATE && reactorData != null) {
            stack.set(ModDataComponents.REACTOR_DATA, reactorData);
        }

        // Rebuild dynamic attribute modifiers based on the chosen Alloy
        SuitAlloy alloy = suitData.getAlloy();
        SuitScale scale = suitData.getScale();
        EquipmentType eqType = armorItem.getEquipmentType();
        int baseDefense = ModArmorMaterials.IRON_SUIT.defense().getOrDefault(eqType, 4);
        int alloyShare = switch (eqType) {
            case CHESTPLATE -> (int) Math.ceil((alloy.getBonusArmor() + scale.getBonusArmor()) * 0.40);
            case LEGGINGS -> (int) Math.ceil((alloy.getBonusArmor() + scale.getBonusArmor()) * 0.30);
            default -> (int) Math.floor((alloy.getBonusArmor() + scale.getBonusArmor()) * 0.15);
        };
        double bonusArmorFromTech = suitData.hasAbility(SuitAbility.REINFORCED_PLATING) ? 1.5 : 0.0;
        double bonusToughFromTech = suitData.hasAbility(SuitAbility.REINFORCED_PLATING) ? 1.0 : 0.0;
        double totalArmor = baseDefense + alloyShare + bonusArmorFromTech;
        double totalToughness = ModArmorMaterials.IRON_SUIT.toughness() + (alloy.getBonusToughness() * 0.25) + bonusToughFromTech;
        double kbRes = suitData.hasAbility(SuitAbility.AEGIS_DOME) ? 0.30
            : ((alloy == SuitAlloy.VIBRANIUM_STEEL || alloy == SuitAlloy.URU_ENCHANTED || scale == SuitScale.HULKBUSTER) ? 0.25 : 0.1);

        AttributeModifierSlot modSlot = AttributeModifierSlot.forEquipmentSlot(eqType.getEquipmentSlot());
        Identifier armorId = Identifier.of(IronCraft.MOD_ID, "armor_" + eqType.getName());
        Identifier toughId = Identifier.of(IronCraft.MOD_ID, "toughness_" + eqType.getName());
        Identifier kbId = Identifier.of(IronCraft.MOD_ID, "knockback_" + eqType.getName());

        AttributeModifiersComponent.Builder builder = AttributeModifiersComponent.builder()
            .add(EntityAttributes.ARMOR,
                new EntityAttributeModifier(armorId, totalArmor, EntityAttributeModifier.Operation.ADD_VALUE),
                modSlot)
            .add(EntityAttributes.ARMOR_TOUGHNESS,
                new EntityAttributeModifier(toughId, totalToughness, EntityAttributeModifier.Operation.ADD_VALUE),
                modSlot)
            .add(EntityAttributes.KNOCKBACK_RESISTANCE,
                new EntityAttributeModifier(kbId, kbRes, EntityAttributeModifier.Operation.ADD_VALUE),
                modSlot);

        // Giant Hulkbuster / Heavy Mech Frame scaling on Chestplate!
        if (eqType == EquipmentType.CHESTPLATE && scale.getScaleBonus() > 0.0) {
            builder.add(EntityAttributes.SCALE,
                new EntityAttributeModifier(Identifier.of(IronCraft.MOD_ID, "suit_scale"), scale.getScaleBonus(), EntityAttributeModifier.Operation.ADD_VALUE),
                modSlot);
            builder.add(EntityAttributes.STEP_HEIGHT,
                new EntityAttributeModifier(Identifier.of(IronCraft.MOD_ID, "suit_step"), scale.getStepBonus(), EntityAttributeModifier.Operation.ADD_VALUE),
                modSlot);
        }

        stack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, builder.build());
    }

    public static ItemStack[] createPresetSuit(SuitPreset preset) {
        SuitData suitData = SuitData.fromPreset(preset);
        ReactorData reactorData = ReactorData.createWithMods(preset.getReactorTier(), preset.getReactorMods());
        return new ItemStack[] {
            createArmorPiece((ModularArmorItem) ModItems.IRON_SUIT_HELMET, suitData, null),
            createArmorPiece((ModularArmorItem) ModItems.IRON_SUIT_CHESTPLATE, suitData, reactorData),
            createArmorPiece((ModularArmorItem) ModItems.IRON_SUIT_LEGGINGS, suitData, null),
            createArmorPiece((ModularArmorItem) ModItems.IRON_SUIT_BOOTS, suitData, null)
        };
    }

    public static ItemStack createCapsule(SuitPreset preset) {
        ItemStack stack = new ItemStack(ModItems.SUIT_CAPSULE);
        stack.set(ModDataComponents.CAPSULE_PRESET, preset.getId());
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(preset.getDisplayName() + " Suit Capsule"));
        return stack;
    }

    public static ItemStack getChestplate(PlayerEntity player) {
        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        return chest.getItem() instanceof ModularArmorItem ? chest : ItemStack.EMPTY;
    }

    public static SuitData getSuitData(PlayerEntity player) {
        ItemStack chest = getChestplate(player);
        if (chest.isEmpty()) return null;
        return chest.getOrDefault(ModDataComponents.SUIT_DATA, SuitData.DEFAULT);
    }

    public static ReactorData getReactorData(PlayerEntity player) {
        // Per-player implanted Arc Reactor takes priority!
        ReactorData personal = com.pachecows.ironcraft.reactor.PlayerReactorManager.get(player);
        if (personal != null) return personal;
        // Legacy fallback if a suit chestplate still holds an embedded reactor
        ItemStack chest = getChestplate(player);
        if (chest.isEmpty()) return null;
        return chest.get(ModDataComponents.REACTOR_DATA);
    }

    public static void setSuitData(PlayerEntity player, SuitData data) {
        ItemStack chest = getChestplate(player);
        if (!chest.isEmpty()) {
            chest.set(ModDataComponents.SUIT_DATA, data);
        }
    }

    public static void setReactorData(PlayerEntity player, ReactorData data) {
        if (com.pachecows.ironcraft.reactor.PlayerReactorManager.hasPersonalReactor(player)) {
            com.pachecows.ironcraft.reactor.PlayerReactorManager.set(player, data, false);
            return;
        }
        ItemStack chest = getChestplate(player);
        if (!chest.isEmpty()) {
            chest.set(ModDataComponents.REACTOR_DATA, data);
        }
    }

    public static boolean isWearingFullSuit(PlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof ModularArmorItem
            && player.getEquippedStack(EquipmentSlot.CHEST).getItem() instanceof ModularArmorItem
            && player.getEquippedStack(EquipmentSlot.LEGS).getItem() instanceof ModularArmorItem
            && player.getEquippedStack(EquipmentSlot.FEET).getItem() instanceof ModularArmorItem;
    }

    public static boolean isWearingHelmet(PlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof ModularArmorItem;
    }

    public static boolean isWearingBoots(PlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.FEET).getItem() instanceof ModularArmorItem;
    }
}
