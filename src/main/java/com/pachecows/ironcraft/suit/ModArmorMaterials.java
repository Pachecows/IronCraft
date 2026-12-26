package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.Map;

public class ModArmorMaterials {
    public static final RegistryKey<EquipmentAsset> IRON_SUIT_ASSET = RegistryKey.of(
        EquipmentAssetKeys.REGISTRY_KEY,
        Identifier.of(IronCraft.MOD_ID, "iron_suit")
    );

    public static final ArmorMaterial IRON_SUIT = new ArmorMaterial(
        42,
        Map.of(
            EquipmentType.BOOTS, 3,
            EquipmentType.LEGGINGS, 6,
            EquipmentType.CHESTPLATE, 8,
            EquipmentType.HELMET, 3,
            EquipmentType.BODY, 8
        ),
        18,
        SoundEvents.ITEM_ARMOR_EQUIP_IRON,
        2.0f,
        0.1f,
        ItemTags.REPAIRS_IRON_ARMOR,
        IRON_SUIT_ASSET
    );
}
