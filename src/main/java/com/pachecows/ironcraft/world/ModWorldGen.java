package com.pachecows.ironcraft.world;

import com.pachecows.ironcraft.IronCraft;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;

public class ModWorldGen {
    public static final RegistryKey<PlacedFeature> PALLADIUM_ORE_PLACED = RegistryKey.of(
        RegistryKeys.PLACED_FEATURE, Identifier.of(IronCraft.MOD_ID, "palladium_ore_placed"));
    public static final RegistryKey<PlacedFeature> VIBRANIUM_ORE_PLACED = RegistryKey.of(
        RegistryKeys.PLACED_FEATURE, Identifier.of(IronCraft.MOD_ID, "vibranium_ore_placed"));

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES, PALLADIUM_ORE_PLACED);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES, VIBRANIUM_ORE_PLACED);
    }
}
