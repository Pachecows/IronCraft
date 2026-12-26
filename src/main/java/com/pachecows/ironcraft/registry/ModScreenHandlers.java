package com.pachecows.ironcraft.registry;

import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.screen.StarkArmorStationScreenHandler;
import com.pachecows.ironcraft.screen.StarkFabricationScreenHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModScreenHandlers {
    public static final ScreenHandlerType<StarkArmorStationScreenHandler> STARK_ARMOR_STATION = Registry.register(
        Registries.SCREEN_HANDLER,
        Identifier.of(IronCraft.MOD_ID, "stark_armor_station"),
        new ScreenHandlerType<>(StarkArmorStationScreenHandler::new, FeatureFlags.VANILLA_FEATURES)
    );

    public static final ScreenHandlerType<StarkFabricationScreenHandler> STARK_FABRICATION_TABLE = Registry.register(
        Registries.SCREEN_HANDLER,
        Identifier.of(IronCraft.MOD_ID, "stark_fabrication_table"),
        new ScreenHandlerType<>(StarkFabricationScreenHandler::new, FeatureFlags.VANILLA_FEATURES)
    );

    public static void register() {
        // Static initializer registers screen handlers
    }
}
