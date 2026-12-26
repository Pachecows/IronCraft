package com.pachecows.ironcraft;

import com.pachecows.ironcraft.network.ModNetworking;
import com.pachecows.ironcraft.registry.ModBlockEntities;
import com.pachecows.ironcraft.registry.ModBlocks;
import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.registry.ModEntities;
import com.pachecows.ironcraft.registry.ModItemGroups;
import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.registry.ModScreenHandlers;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitTickHandler;
import com.pachecows.ironcraft.suit.VeronicaSatelliteManager;
import com.pachecows.ironcraft.world.ModWorldGen;
import com.pachecows.ironcraft.world.StarkStructureGenerator;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class IronCraft implements ModInitializer {
    public static final String MOD_ID = "ironcraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModDataComponents.register();
        ModSounds.register();
        ModBlocks.register();
        ModBlockEntities.register();
        ModEntities.register();
        ModItems.register();
        ModScreenHandlers.register();
        ModItemGroups.register();
        ModWorldGen.register();
        com.pachecows.ironcraft.world.IronCraftStructures.register();
        StarkStructureGenerator.register();
        com.pachecows.ironcraft.world.MegaBaseBuilder.register();
        ModNetworking.registerServer();
        SuitTickHandler.register();
        com.pachecows.ironcraft.suit.JarvisChatHandler.register();
        VeronicaSatelliteManager.register();
        com.pachecows.ironcraft.reactor.PlayerReactorManager.register();
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            VeronicaSatelliteManager.load(server);
            com.pachecows.ironcraft.reactor.PlayerReactorManager.load(server);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(com.pachecows.ironcraft.reactor.PlayerReactorManager::save);

        LOGGER.info("IronCraft by Pachecows initialized! J.A.R.V.I.S. systems online.");
    }
}
