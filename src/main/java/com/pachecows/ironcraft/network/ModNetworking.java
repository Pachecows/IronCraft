package com.pachecows.ironcraft.network;

import com.pachecows.ironcraft.screen.StarkArmorStationScreenHandler;
import com.pachecows.ironcraft.screen.StarkFabricationScreenHandler;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ModNetworking {
    public static void registerServer() {
        PayloadTypeRegistry.playC2S().register(SuitActionPayload.ID, SuitActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(StationActionPayload.ID, StationActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(FabricatePayload.ID, FabricatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(GantryDeployPayload.ID, GantryDeployPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SelectWeaponPayload.ID, SelectWeaponPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AttackVisualPayload.ID, AttackVisualPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(GantryVisualPayload.ID, GantryVisualPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(WeaponCooldownPayload.ID, WeaponCooldownPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(HallOfArmorListPayload.ID, HallOfArmorListPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VeronicaStatePayload.ID, VeronicaStatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(MultiblockGhostPayload.ID, MultiblockGhostPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PlayerReactorSyncPayload.ID, PlayerReactorSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(JarvisVoicePayload.ID, JarvisVoicePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OrbitalScanPayload.ID, OrbitalScanPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SuitActionPayload.ID, (payload, context) -> {
            context.server().execute(() -> SuitCombatHandler.handleAction(context.player(), payload.actionId()));
        });

        ServerPlayNetworking.registerGlobalReceiver(StationActionPayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                if (context.player().currentScreenHandler instanceof StarkArmorStationScreenHandler handler) {
                    handler.handleStationAction(context.player(), payload.actionType(), payload.payload());
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(FabricatePayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                if (context.player().currentScreenHandler instanceof StarkFabricationScreenHandler handler) {
                    handler.handleFabricate(context.player(), payload.recipeId());
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(GantryDeployPayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                var player = context.player();
                var world = (net.minecraft.server.world.ServerWorld) player.getEntityWorld();
                int maxRange = com.pachecows.ironcraft.block.StarkGantryControllerBlock.getLinkRange();

                if (payload.mode() == GantryDeployPayload.MODE_RECALL_SENTRIES) {
                    var box = net.minecraft.util.math.Box.of(player.getEntityPos(), 512, 256, 512);
                    int recalled = 0;
                    for (var sentry : world.getEntitiesByClass(com.pachecows.ironcraft.entity.SentrySuitEntity.class, box, e -> e.isAlive())) {
                        sentry.recallNow(player);
                        recalled++;
                    }
                    player.sendMessage(net.minecraft.text.Text.literal("J.A.R.V.I.S.: Recalled " + recalled + " Sentry Suit(s) to Hall of Armor!").formatted(net.minecraft.util.Formatting.AQUA), true);
                    return;
                }

                if (payload.mode() == GantryDeployPayload.MODE_HOUSE_PARTY) {
                    int launched = 0;
                    if (!payload.selectedStands().isEmpty()) {
                        for (var pos : payload.selectedStands()) {
                            if (pos.getSquaredDistance(payload.gantryPos()) <= (double) maxRange * maxRange
                                && world.getBlockEntity(pos) instanceof com.pachecows.ironcraft.block.StarkArmorStandBlockEntity stand
                                && stand.hasAnyArmor()) {
                                launchSentryFromStand(world, player, stand);
                                launched++;
                            }
                        }
                    } else {
                        for (var stand : com.pachecows.ironcraft.block.StarkGantryControllerBlock.findLinkedStands(world, payload.gantryPos(), maxRange)) {
                            if (stand.hasAnyArmor()) {
                                launchSentryFromStand(world, player, stand);
                                launched++;
                            }
                        }
                    }
                    player.sendMessage(net.minecraft.text.Text.literal(launched > 0
                        ? "J.A.R.V.I.S.: HOUSE PARTY PROTOCOL ENGAGED! " + launched + " Selected Sentry Suit(s) airborne!"
                        : "No selected suits available for House Party Protocol!").formatted(net.minecraft.util.Formatting.GOLD), true);
                    return;
                }

                if (payload.standPos().getSquaredDistance(payload.gantryPos()) <= (double) (maxRange + 4) * (maxRange + 4)) {
                    if (payload.mode() == GantryDeployPayload.MODE_SENTRY) {
                        if (world.getBlockEntity(payload.standPos()) instanceof com.pachecows.ironcraft.block.StarkArmorStandBlockEntity stand && stand.hasAnyArmor()) {
                            launchSentryFromStand(world, player, stand);
                            player.sendMessage(net.minecraft.text.Text.literal("J.A.R.V.I.S.: Sentry Mode Suit deployed!").formatted(net.minecraft.util.Formatting.AQUA), true);
                        }
                    } else {
                        player.requestTeleport(payload.gantryPos().getX() + 0.5, payload.gantryPos().getY() + 1.0, payload.gantryPos().getZ() + 0.5);
                        com.pachecows.ironcraft.suit.GantryAnimationManager.startSequence(player, payload.standPos(), payload.mode() == GantryDeployPayload.MODE_DEPLOY);
                    }
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(SelectWeaponPayload.ID, (payload, context) -> {
            context.server().execute(() -> SuitCombatHandler.selectWeapon(context.player(), payload.weaponIndex()));
        });
    }

    private static void launchSentryFromStand(net.minecraft.server.world.ServerWorld world,
                                              net.minecraft.server.network.ServerPlayerEntity owner,
                                              com.pachecows.ironcraft.block.StarkArmorStandBlockEntity stand) {
        var sentry = com.pachecows.ironcraft.registry.ModEntities.SENTRY_SUIT.create(world, net.minecraft.entity.SpawnReason.MOB_SUMMONED);
        if (sentry == null) return;
        net.minecraft.item.ItemStack[] pieces = new net.minecraft.item.ItemStack[4];
        for (int i = 0; i < 4; i++) {
            pieces[i] = stand.getPiece(i).copy();
            stand.setPiece(i, net.minecraft.item.ItemStack.EMPTY);
        }
        var p = stand.getPos();
        sentry.refreshPositionAndAngles(p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, owner.getYaw(), 0f);
        sentry.configure(owner.getUuid(), p, pieces);
        world.spawnEntity(sentry);
        com.pachecows.ironcraft.registry.ModSounds.playFlightToggle(world, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, true);
    }
}
