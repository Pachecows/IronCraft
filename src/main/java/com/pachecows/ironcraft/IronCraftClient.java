package com.pachecows.ironcraft;

import com.pachecows.ironcraft.client.Attack3DRenderer;
import com.pachecows.ironcraft.client.IronSuitArmorRenderer;
import com.pachecows.ironcraft.client.IronSuitEntityRenderer;
import com.pachecows.ironcraft.client.JarvisHudOverlay;
import com.pachecows.ironcraft.client.StarkArmorStandRenderer;
import com.pachecows.ironcraft.client.StarkArmorStationScreen;
import com.pachecows.ironcraft.client.StarkFabricationScreen;
import com.pachecows.ironcraft.client.StarkGantryScreen;
import com.pachecows.ironcraft.client.StarkMachineRenderer;
import com.pachecows.ironcraft.client.WeaponWheelScreen;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.network.AttackVisualPayload;
import com.pachecows.ironcraft.network.GantryVisualPayload;
import com.pachecows.ironcraft.network.HallOfArmorListPayload;
import com.pachecows.ironcraft.network.MultiblockGhostPayload;
import com.pachecows.ironcraft.network.SuitActionPayload;
import com.pachecows.ironcraft.network.VeronicaStatePayload;
import com.pachecows.ironcraft.network.WeaponCooldownPayload;
import com.pachecows.ironcraft.registry.ModBlockEntities;
import com.pachecows.ironcraft.registry.ModEntities;
import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.registry.ModScreenHandlers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class IronCraftClient implements ClientModInitializer {
    private static final KeyBinding.Category IRONCRAFT_CATEGORY =
        KeyBinding.Category.create(Identifier.of(IronCraft.MOD_ID, "controls"));

    private static KeyBinding fireWeaponKey;
    private static KeyBinding cycleWeaponKey;
    private static KeyBinding toggleFlightKey;
    private static KeyBinding toggleShieldKey;
    private static KeyBinding toggleStealthKey;
    private static KeyBinding toggleBlockDestructionKey;
    private static KeyBinding suitUltimateKey;
    private static KeyBinding summonSuitKey;
    private static KeyBinding cycleFlightModeKey;

    private static long lastWeaponDeployMs = 0L;
    private static float weaponDeployAnim = 0.0f;
    private static int continuousTickCounter = 0;

    public static void triggerWeaponDeploy() {
        lastWeaponDeployMs = System.currentTimeMillis();
    }

    public static float getWeaponDeployProgress() {
        return weaponDeployAnim;
    }

    @Override
    public void onInitializeClient() {
        HandledScreens.register(ModScreenHandlers.STARK_ARMOR_STATION, StarkArmorStationScreen::new);
        HandledScreens.register(ModScreenHandlers.STARK_FABRICATION_TABLE, StarkFabricationScreen::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap.putBlock(
            com.pachecows.ironcraft.registry.ModBlocks.STARK_REINFORCED_GLASS,
            net.minecraft.client.render.BlockRenderLayer.TRANSLUCENT);
        com.pachecows.ironcraft.item.StarkManualItem.openScreenHook = () ->
            net.minecraft.client.MinecraftClient.getInstance().setScreen(new com.pachecows.ironcraft.client.StarkManualScreen());
        BlockEntityRendererFactories.register(ModBlockEntities.STARK_ARMOR_STAND, StarkArmorStandRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.VERONICA_LAUNCH_PAD, StarkMachineRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.PARTICLE_ACCELERATOR, StarkMachineRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.STARK_HOLO_TABLE, StarkMachineRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.GIANT_ARC_REACTOR, StarkMachineRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.STARK_DEFENSE_TURRET, StarkMachineRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.STARK_FORCEFIELD, StarkMachineRenderer::new);

        EntityRendererRegistry.register(ModEntities.SENTRY_SUIT, IronSuitEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.IRON_MONGER, IronSuitEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.ULTRON_PRIME, IronSuitEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.WHIPLASH, IronSuitEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.CRIMSON_DYNAMO, IronSuitEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.TITANIUM_MAN, IronSuitEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.MANDARIN, IronSuitEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.INFINITE_ULTRON, IronSuitEntityRenderer::new);

        // Register 3D Modular Iron Man Armor & E.D.I.T.H. Tactical Glasses Renderer
        ArmorRenderer.register(new IronSuitArmorRenderer(),
            ModItems.IRON_SUIT_HELMET,
            ModItems.IRON_SUIT_CHESTPLATE,
            ModItems.IRON_SUIT_LEGGINGS,
            ModItems.IRON_SUIT_BOOTS,
            ModItems.EDITH_GLASSES);

        // Register 3D Attack & Avengers Gantry Visual Receivers & World Renderer
        ClientPlayNetworking.registerGlobalReceiver(AttackVisualPayload.ID, (payload, context) -> {
            context.client().execute(() -> Attack3DRenderer.addVisual(payload));
        });
        ClientPlayNetworking.registerGlobalReceiver(GantryVisualPayload.ID, (payload, context) -> {
            context.client().execute(() -> Attack3DRenderer.addGantryVisual(payload));
        });
        ClientPlayNetworking.registerGlobalReceiver(WeaponCooldownPayload.ID, (payload, context) -> {
            context.client().execute(() -> JarvisHudOverlay.recordCooldown(payload.weaponOrdinal(), payload.cooldownTicks()));
        });
        ClientPlayNetworking.registerGlobalReceiver(HallOfArmorListPayload.ID, (payload, context) -> {
            context.client().execute(() -> context.client().setScreen(new StarkGantryScreen(payload)));
        });
        ClientPlayNetworking.registerGlobalReceiver(VeronicaStatePayload.ID, (payload, context) -> {
            context.client().execute(() -> JarvisHudOverlay.updateVeronicaState(
                payload.launched(), payload.orbitX(), payload.orbitY(), payload.orbitZ(), payload.loadedSuitName()));
        });
        ClientPlayNetworking.registerGlobalReceiver(MultiblockGhostPayload.ID, (payload, context) -> {
            context.client().execute(() -> Attack3DRenderer.addMultiblockGhost(payload));
        });
        ClientPlayNetworking.registerGlobalReceiver(com.pachecows.ironcraft.network.PlayerReactorSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> com.pachecows.ironcraft.reactor.PlayerReactorManager.setClientReactor(payload.hasReactor(), payload.reactorData()));
        });
        ClientPlayNetworking.registerGlobalReceiver(com.pachecows.ironcraft.network.JarvisVoicePayload.ID, (payload, context) -> {
            context.client().execute(() -> com.pachecows.ironcraft.client.JarvisVoiceManager.play(payload.clipId()));
        });
        ClientPlayNetworking.registerGlobalReceiver(com.pachecows.ironcraft.network.OrbitalScanPayload.ID, (payload, context) -> {
            context.client().execute(() -> Attack3DRenderer.addOrbitalScan(payload));
        });
        WorldRenderEvents.END_MAIN.register(Attack3DRenderer::render);

        // Keybinds
        fireWeaponKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ironcraft.fire_weapon", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, IRONCRAFT_CATEGORY));
        cycleWeaponKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ironcraft.cycle_weapon", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, IRONCRAFT_CATEGORY));
        toggleFlightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ironcraft.toggle_flight", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, IRONCRAFT_CATEGORY));
        toggleShieldKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ironcraft.toggle_shield", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, IRONCRAFT_CATEGORY));
        toggleStealthKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ironcraft.toggle_stealth", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, IRONCRAFT_CATEGORY));
        toggleBlockDestructionKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ironcraft.toggle_block_destruction", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, IRONCRAFT_CATEGORY));
        suitUltimateKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ironcraft.suit_ultimate", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, IRONCRAFT_CATEGORY));
        summonSuitKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ironcraft.summon_suit", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, IRONCRAFT_CATEGORY));
        cycleFlightModeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ironcraft.cycle_flight_mode", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, IRONCRAFT_CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            // Smooth 3D weapon unfold/deploy animation (extends out before & during firing, retracts after 2.6s)
            boolean keepDeployed = (System.currentTimeMillis() - lastWeaponDeployMs) < 2600L || fireWeaponKey.isPressed();
            if (keepDeployed) {
                weaponDeployAnim = Math.min(1.0f, weaponDeployAnim + 0.22f);
            } else {
                weaponDeployAnim = Math.max(0.0f, weaponDeployAnim - 0.09f);
            }

            while (fireWeaponKey.wasPressed()) {
                SuitData activeSuit = SuitHelper.getSuitData(client.player);
                boolean onCooldown = activeSuit != null && activeSuit.getActiveWeapon() != null
                    && JarvisHudOverlay.getCooldownRemainingMs(activeSuit.getActiveWeapon().ordinal()) > 0L;
                if (!onCooldown) {
                    triggerWeaponDeploy();
                    ClientPlayNetworking.send(new SuitActionPayload(SuitActionPayload.ACTION_FIRE_WEAPON));
                }
            }
            if (fireWeaponKey.isPressed()) {
                SuitData activeSuit = SuitHelper.getSuitData(client.player);
                boolean onCooldown = activeSuit != null && activeSuit.getActiveWeapon() != null
                    && JarvisHudOverlay.getCooldownRemainingMs(activeSuit.getActiveWeapon().ordinal()) > 0L;
                if (!onCooldown && activeSuit != null && activeSuit.getActiveWeapon() != null && activeSuit.getActiveWeapon().isContinuous()) {
                    triggerWeaponDeploy();
                    if (++continuousTickCounter >= 3) {
                        continuousTickCounter = 0;
                        ClientPlayNetworking.send(new SuitActionPayload(SuitActionPayload.ACTION_CONTINUOUS_FIRE));
                    }
                }
            } else {
                continuousTickCounter = 0;
            }
            while (cycleWeaponKey.wasPressed()) {
                triggerWeaponDeploy();
                SuitData suit = SuitHelper.getSuitData(client.player);
                if (suit != null && !suit.weaponIds().isEmpty()) {
                    var rd = SuitHelper.getReactorData(client.player);
                    int accent = suit.customGlowRgb() >= 0 ? suit.getGlowColor()
                        : (rd != null ? rd.getTier().getGlowColor() : suit.getGlowColor());
                    client.setScreen(new WeaponWheelScreen(suit, accent));
                }
            }
            while (toggleFlightKey.wasPressed()) {
                ClientPlayNetworking.send(new SuitActionPayload(SuitActionPayload.ACTION_TOGGLE_FLIGHT));
            }
            while (toggleShieldKey.wasPressed()) {
                ClientPlayNetworking.send(new SuitActionPayload(SuitActionPayload.ACTION_TOGGLE_SHIELD));
            }
            while (toggleStealthKey.wasPressed()) {
                ClientPlayNetworking.send(new SuitActionPayload(SuitActionPayload.ACTION_TOGGLE_STEALTH));
            }
            while (toggleBlockDestructionKey.wasPressed()) {
                ClientPlayNetworking.send(new SuitActionPayload(SuitActionPayload.ACTION_TOGGLE_BLOCK_DESTRUCTION));
            }
            while (suitUltimateKey.wasPressed()) {
                ClientPlayNetworking.send(new SuitActionPayload(SuitActionPayload.ACTION_ULTIMATE));
            }
            while (summonSuitKey.wasPressed()) {
                ClientPlayNetworking.send(new SuitActionPayload(SuitActionPayload.ACTION_SUMMON_SUIT));
            }
            while (cycleFlightModeKey.wasPressed()) {
                ClientPlayNetworking.send(new SuitActionPayload(SuitActionPayload.ACTION_CYCLE_FLIGHT_MODE));
            }
        });

        // Cinematic J.A.R.V.I.S. Helmet HUD
        HudElementRegistry.addLast(Identifier.of(IronCraft.MOD_ID, "jarvis_hud"), JarvisHudOverlay::render);
    }
}
