package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.block.StarkGantryControllerBlock;
import com.pachecows.ironcraft.entity.SentrySuitEntity;
import com.pachecows.ironcraft.network.JarvisVoicePayload;
import com.pachecows.ironcraft.network.OrbitalScanPayload;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.registry.ModBlocks;
import com.pachecows.ironcraft.registry.ModEntities;
import com.pachecows.ironcraft.registry.ModSounds;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Interactive J.A.R.V.I.S. Chat Voice Assistant + Veronica Emergency Pod + Orbital Deep-Scanner + Wingman Suit!
 */
public class JarvisChatHandler {
    private static final Map<UUID, Long> HAND_COOLDOWNS = new HashMap<>();

    public static void register() {
        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
            String raw = message.getContent().getString().trim();
            String lower = raw.toLowerCase(Locale.ROOT);
            String prefix = null;
            for (String p : new String[]{"jarvis", "friday", "edith", "ultron"}) {
                if (lower.startsWith(p)) { prefix = p; break; }
            }
            if (prefix == null) return;

            String cmd = lower.substring(prefix.length()).trim();
            if (cmd.startsWith(",") || cmd.startsWith(":")) cmd = cmd.substring(1).trim();
            final String command = cmd;
            sender.getEntityWorld().getServer().execute(() -> handleCommand(sender, command));
        });
    }

    public static void handleCommand(ServerPlayerEntity player, String cmd) {
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        SuitData suit = SuitHelper.getSuitData(player);
        ReactorData reactor = SuitHelper.getReactorData(player);

        if (cmd.startsWith("build")) {
            Vec3d fwd = player.getRotationVec(1.0f);
            BlockPos target = player.getBlockPos().add((int) Math.round(fwd.x * 38), 0, (int) Math.round(fwd.z * 38));
            java.util.Random rng = new java.util.Random(world.getTime() ^ player.getUuid().getMostSignificantBits());
            int count;
            String label;
            if (cmd.contains("citadel") || cmd.contains("ring")) {
                count = com.pachecows.ironcraft.world.MegaBaseBuilder.queueCyberCitadel(world, target, rng);
                label = "Hermitcraft Floating-Ring Cyber Citadel";
            } else if (cmd.contains("tower") || cmd.contains("stark")) {
                count = com.pachecows.ironcraft.world.MegaBaseBuilder.queueMegaStarkTower(world, target, rng);
                label = "60-Block MCU Stark Tower Mega-Skyscraper";
            } else if (cmd.contains("ultron")) {
                count = com.pachecows.ironcraft.world.MegaBaseBuilder.queueUltronMegaCitadel(world, target, rng);
                label = "Ultron Prime 61x61 Floating Mega-Citadel";
            } else if (cmd.contains("carrier") || cmd.contains("heli")) {
                BlockPos skyTarget = target.withY(Math.max(target.getY() + 28, 130));
                count = com.pachecows.ironcraft.world.MegaBaseBuilder.queueMegaHelicarrier(world, skyTarget, rng);
                label = "69-Block S.H.I.E.L.D. Sky-Helicarrier";
            } else if (cmd.contains("malibu") || cmd.contains("mansion")) {
                count = com.pachecows.ironcraft.world.MegaBaseBuilder.queueMalibuMansion(world, target, rng);
                label = "Tony Stark's Malibu Cliffside Mansion & 7-Bay Garage";
            } else if (cmd.contains("monger") || cmd.contains("sector") || cmd.contains("foundry")) {
                count = com.pachecows.ironcraft.world.MegaBaseBuilder.queueIronMongerFoundry(world, target, rng);
                label = "Sector 16 — Iron Monger Heavy Industrial Foundry";
            } else if (cmd.contains("veronica") || cmd.contains("station")) {
                BlockPos skyTarget = target.withY(Math.max(target.getY() + 26, 120));
                count = com.pachecows.ironcraft.world.MegaBaseBuilder.queueVeronicaSpaceStation(world, skyTarget, rng);
                label = "65x65 Floating Saucer Veronica Orbital Space Station";
            } else {
                count = com.pachecows.ironcraft.world.MegaBaseBuilder.queueConcentricMegaCastle(world, target, -1, rng);
                label = "Concentric Stark-Medieval Mega-Castle";
            }
            ServerPlayNetworking.send(player, new JarvisVoicePayload("online"));
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Assembling " + label + " (" + String.format("%,d", count)
                + " blocks) at (" + target.getX() + ", " + target.getY() + ", " + target.getZ() + ")!").formatted(Formatting.AQUA), false);
            return;
        }

        if (cmd.contains("meteor")) {
            SuitTickHandler.triggerVibraniumMeteor(world, player);
            return;
        }

        if (cmd.contains("share energy") || cmd.contains("transfer energy")) {
            if (reactor == null || reactor.energy() < 15000) {
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Need at least 15,000 AE to share with squadmates.").formatted(Formatting.YELLOW), true);
                return;
            }
            int shared = 0;
            for (ServerPlayerEntity ally : world.getServer().getPlayerManager().getPlayerList()) {
                if (ally == player || ally.getEntityWorld() != world || ally.squaredDistanceTo(player) > 32.0 * 32.0) continue;
                ReactorData allyR = SuitHelper.getReactorData(ally);
                if (allyR != null) {
                    SuitHelper.setReactorData(ally, allyR.addEnergy(15000, true));
                    SuitCombatHandler.broadcastVisual(world, SuitWeapon.ARC_WHIP_LASH, player.getEyePos(), ally.getEyePos(), 0x38BDF8, 16);
                    ally.sendMessage(Text.literal("J.A.R.V.I.S.: Received +15,000 AE wireless power link from " + player.getName().getString() + "!").formatted(Formatting.AQUA), true);
                    shared++;
                }
            }
            if (shared > 0 && !player.getAbilities().creativeMode) {
                SuitHelper.setReactorData(player, reactor.consume(15000));
            }
            player.sendMessage(Text.literal(shared > 0 ? ("J.A.R.V.I.S.: Shared +15,000 AE with " + shared + " ally(s)!")
                : "J.A.R.V.I.S.: No allied players with Arc Reactors within 32m.").formatted(Formatting.AQUA), true);
            return;
        }

        if (cmd.contains("send suit")) {
            ServerPlayerEntity recipient = null;
            for (ServerPlayerEntity other : world.getServer().getPlayerManager().getPlayerList()) {
                if (other != player && (cmd.contains(other.getName().getString().toLowerCase(Locale.ROOT)) || other.squaredDistanceTo(player) < 48.0 * 48.0)) {
                    recipient = other;
                    break;
                }
            }
            if (recipient == null) {
                player.sendMessage(Text.literal("J.A.R.V.I.S.: No target player found for mid-air suit transfer!").formatted(Formatting.YELLOW), true);
                return;
            }
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            boolean transferred = false;
            for (EquipmentSlot s : slots) {
                ItemStack piece = player.getEquippedStack(s);
                if (piece.getItem() instanceof ModularArmorItem) {
                    ItemStack prev = recipient.getEquippedStack(s).copy();
                    recipient.equipStack(s, piece.copy());
                    player.equipStack(s, ItemStack.EMPTY);
                    if (!prev.isEmpty() && !recipient.getInventory().insertStack(prev)) recipient.dropItem(prev, false);
                    transferred = true;
                }
            }
            if (transferred) {
                SuitCombatHandler.broadcastVisual(world, SuitWeapon.UNIBEAM, player.getEyePos(), recipient.getEyePos(), 0x38BDF8, 18);
                ModSounds.playSuitDeploy(world, recipient.getX(), recipient.getY(), recipient.getZ());
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Suit transferred mid-air to " + recipient.getName().getString() + "!").formatted(Formatting.GOLD), true);
                recipient.sendMessage(Text.literal("J.A.R.V.I.S.: Emergency Iron Man Suit deployed onto you by " + player.getName().getString() + "!").formatted(Formatting.GOLD), true);
            }
            return;
        }

        if (cmd.contains("clean slate") || cmd.contains("self destruct")) {
            ServerPlayNetworking.send(player, new JarvisVoicePayload("clean_slate"));
            var enemies = world.getEntitiesByClass(LivingEntity.class, Box.of(player.getEntityPos(), 48, 32, 48),
                e -> e != player && e.isAlive() && (e instanceof net.minecraft.entity.mob.HostileEntity || e instanceof net.minecraft.entity.mob.MobEntity));
            int hits = 0;
            for (LivingEntity e : enemies) {
                if (e instanceof SentrySuitEntity) continue;
                SuitCombatHandler.broadcastVisual(world, SuitWeapon.ORBITAL_STRIKE,
                    e.getEntityPos().add(0, 14, 0), e.getEntityPos().add(0, 0.8, 0), 0xF59E0B, 14);
                world.spawnParticles(ParticleTypes.EXPLOSION, e.getX(), e.getY() + 0.8, e.getZ(), 4, 0.6, 0.5, 0.6, 0.05);
                e.damage(world, world.getDamageSources().playerAttack(player), 42.0f);
                hits++;
            }
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.0f, 0.85f);
            player.sendMessage(Text.literal("J.A.R.V.I.S.: CLEAN SLATE PROTOCOL! " + hits + " hostile(s) obliterated in fireworks!").formatted(Formatting.GOLD), true);
            return;
        }

        if (cmd.contains("party") && !cmd.contains("house")) {
            int[] colors = {0x38BDF8, 0xF59E0B, 0xEF4444, 0xA855F7, 0x22C55E};
            for (int i = 0; i < 8; i++) {
                double ang = i * (Math.PI * 2.0 / 8.0);
                Vec3d start = player.getEntityPos().add(Math.cos(ang) * 4.0, 0.5, Math.sin(ang) * 4.0);
                Vec3d end = player.getEntityPos().add(Math.cos(ang) * 9.0, 14.0, Math.sin(ang) * 9.0);
                SuitCombatHandler.broadcastVisual(world, SuitWeapon.UNIBEAM, start, end, colors[i % colors.length], 24);
                world.spawnParticles(ParticleTypes.FIREWORK, end.x, end.y, end.z, 18, 1.2, 1.2, 1.2, 0.12);
            }
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, SoundCategory.PLAYERS, 1.0f, 1.1f);
            ServerPlayNetworking.send(player, new JarvisVoicePayload("house_party"));
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Stark Expo laser lightshow activated, sir!").formatted(Formatting.AQUA), true);
            return;
        }

        if (cmd.contains("locate") || cmd.contains("citadel") || cmd.contains("ultron base")) {
            ServerPlayNetworking.send(player, new JarvisVoicePayload("orbital_scan"));
            player.sendMessage(Text.literal("J.A.R.V.I.S.: INFINITE ULTRON (FINAL BOSS) END MEGA CITADELS -> North (0, 72, -500000) | South (0, 72, 500000) | East (500000, 72, 0) | West (-500000, 72, 0)").formatted(Formatting.RED), false);
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Sector 16 Iron Monger Foundry spawns ultra-rarely beyond 4,000 blocks from Overworld spawn; Boss Mega Castles past 2,500 blocks.").formatted(Formatting.AQUA), false);
            return;
        }

        if (cmd.contains("profile")) {
            if (suit == null) {
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Equip a suit first to switch Tactical Profiles.").formatted(Formatting.YELLOW), true);
                return;
            }
            if (cmd.contains("2") || cmd.contains("stealth")) {
                SuitHelper.setSuitData(player, new SuitData(suit.suitName(), suit.alloyId(), suit.paintId(), suit.scaleId(),
                    suit.weaponIds(), suit.abilityIds(), suit.activeWeaponIndex(), true, false, true, suit.blockDestruction(),
                    suit.customPrimaryRgb(), suit.customSecondaryRgb(), suit.customGlowRgb(), suit.suitXp(), SuitData.FLIGHT_NORMAL));
                ServerPlayNetworking.send(player, new JarvisVoicePayload("stealth_on"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: PROFILE 2 [STEALTH RECON] ENGAGED!").formatted(Formatting.LIGHT_PURPLE), true);
            } else if (cmd.contains("3") || cmd.contains("speed")) {
                SuitHelper.setSuitData(player, new SuitData(suit.suitName(), suit.alloyId(), suit.paintId(), suit.scaleId(),
                    suit.weaponIds(), suit.abilityIds(), suit.activeWeaponIndex(), true, false, false, suit.blockDestruction(),
                    suit.customPrimaryRgb(), suit.customSecondaryRgb(), suit.customGlowRgb(), suit.suitXp(), SuitData.FLIGHT_SUPERSONIC));
                ServerPlayNetworking.send(player, new JarvisVoicePayload("flight_supersonic"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: PROFILE 3 [SUPERSONIC SPEED] ENGAGED!").formatted(Formatting.AQUA), true);
            } else {
                SuitHelper.setSuitData(player, new SuitData(suit.suitName(), suit.alloyId(), suit.paintId(), suit.scaleId(),
                    suit.weaponIds(), suit.abilityIds(), 0, true, true, false, suit.blockDestruction(),
                    suit.customPrimaryRgb(), suit.customSecondaryRgb(), suit.customGlowRgb(), suit.suitXp(), SuitData.FLIGHT_FAST));
                ServerPlayNetworking.send(player, new JarvisVoicePayload("shield_on"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: PROFILE 1 [ASSAULT COMBAT] ENGAGED!").formatted(Formatting.GOLD), true);
            }
            return;
        }

        if (cmd.contains("war machine") || cmd.contains("rescue")) {
            SuitPreset allyPreset = cmd.contains("rescue") ? SuitPreset.RESCUE : SuitPreset.WAR_MACHINE;
            var ally = ModEntities.SENTRY_SUIT.create(world, SpawnReason.MOB_SUMMONED);
            if (ally != null) {
                Vec3d sp = player.getEntityPos().add(player.getRotationVec(1.0f).multiply(3.0)).add(0, 1.5, 0);
                ally.refreshPositionAndAngles(sp.x, sp.y, sp.z, player.getYaw(), 0f);
                ally.configure(player.getUuid(), null, SuitHelper.createPresetSuit(allyPreset));
                ally.setCustomName(Text.literal("ALLY // " + allyPreset.getDisplayName()).formatted(Formatting.GOLD));
                world.spawnEntity(ally);
                ModSounds.playSuitDeploy(world, sp.x, sp.y, sp.z);
                ServerPlayNetworking.send(player, new JarvisVoicePayload("house_party"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: " + allyPreset.getDisplayName() + " has joined your squad!").formatted(Formatting.GOLD), true);
            }
            return;
        }

        if (cmd.contains("raid") || cmd.contains("invasion")) {
            BossRaidManager.startRaid(player);
            return;
        }

        if (cmd.contains("switch") || cmd.equals("friday") || cmd.equals("edith") || cmd.equals("ultron") || cmd.equals("jarvis")) {
            SuitAiManager.AiType next = SuitAiManager.AiType.JARVIS;
            if (cmd.contains("friday")) next = SuitAiManager.AiType.FRIDAY;
            else if (cmd.contains("edith")) next = SuitAiManager.AiType.EDITH;
            else if (cmd.contains("ultron")) next = SuitAiManager.AiType.ULTRON;
            SuitAiManager.set(player.getUuid(), next);
            ServerPlayNetworking.send(player, new JarvisVoicePayload(next.voiceClip));
            player.sendMessage(Text.literal(next.displayName + ": Online! Active Bonus: " + next.bonus).formatted(Formatting.AQUA), false);
            return;
        }

        if (cmd.contains("status") || cmd.contains("report")) {
            String rInfo = reactor != null
                ? String.format("%s (%,d / %,d AE)", reactor.getTier().getDisplayName(), reactor.energy(), reactor.getMaxEnergy())
                : "No personal Arc Reactor implanted";
            String sInfo = suit != null
                ? (suit.suitName() + " [Mk." + suit.getMasteryRoman() + ", Flight: " + suit.getFlightModeName() + "]")
                : "No suit equipped";
            ServerPlayNetworking.send(player, new JarvisVoicePayload("online"));
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Reactor: " + rInfo + " | Suit: " + sInfo
                + " | Veronica: " + (VeronicaSatelliteManager.isLaunched() ? "ORBITAL" : "OFFLINE"))
                .formatted(Formatting.AQUA), false);
            return;
        }

        if (cmd.contains("supersonic") || cmd.contains("mach")) {
            if (suit != null) {
                SuitHelper.setSuitData(player, new SuitData(suit.suitName(), suit.alloyId(), suit.paintId(), suit.scaleId(),
                    suit.weaponIds(), suit.abilityIds(), suit.activeWeaponIndex(), true, suit.shieldEnabled(),
                    suit.stealthEnabled(), suit.blockDestruction(), suit.customPrimaryRgb(), suit.customSecondaryRgb(),
                    suit.customGlowRgb(), suit.suitXp(), SuitData.FLIGHT_SUPERSONIC));
                ServerPlayNetworking.send(player, new JarvisVoicePayload("flight_supersonic"));
                ModSounds.playSonic(world, player.getX(), player.getY(), player.getZ());
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Supersonic flight mode engaged, sir.").formatted(Formatting.RED), true);
            }
            return;
        }

        if (cmd.contains("fast")) {
            if (suit != null) {
                SuitHelper.setSuitData(player, new SuitData(suit.suitName(), suit.alloyId(), suit.paintId(), suit.scaleId(),
                    suit.weaponIds(), suit.abilityIds(), suit.activeWeaponIndex(), true, suit.shieldEnabled(),
                    suit.stealthEnabled(), suit.blockDestruction(), suit.customPrimaryRgb(), suit.customSecondaryRgb(),
                    suit.customGlowRgb(), suit.suitXp(), SuitData.FLIGHT_FAST));
                ServerPlayNetworking.send(player, new JarvisVoicePayload("flight_fast"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Fast jet cruise mode engaged.").formatted(Formatting.AQUA), true);
            }
            return;
        }

        if (cmd.contains("normal") || cmd.contains("hover")) {
            if (suit != null) {
                SuitHelper.setSuitData(player, new SuitData(suit.suitName(), suit.alloyId(), suit.paintId(), suit.scaleId(),
                    suit.weaponIds(), suit.abilityIds(), suit.activeWeaponIndex(), true, suit.shieldEnabled(),
                    suit.stealthEnabled(), suit.blockDestruction(), suit.customPrimaryRgb(), suit.customSecondaryRgb(),
                    suit.customGlowRgb(), suit.suitXp(), SuitData.FLIGHT_NORMAL));
                ServerPlayNetworking.send(player, new JarvisVoicePayload("flight_normal"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Normal hover mode engaged.").formatted(Formatting.AQUA), true);
            }
            return;
        }

        if (cmd.contains("scan") || cmd.contains("radar")) {
            triggerOrbitalScan(player, player.getBlockPos());
            return;
        }

        if (cmd.contains("hand") || cmd.contains("repair") || cmd.contains("veronica")) {
            triggerVeronicaEmergencyPod(player);
            return;
        }

        if (cmd.contains("wingman") || cmd.contains("detach") || cmd.contains("remote")) {
            toggleWingmanSuit(player);
            return;
        }

        if (cmd.contains("formation") || cmd.contains("escort") || cmd.contains("guard") || cmd.contains("hunt")) {
            int next = SentrySuitEntity.cycleFormation(player.getUuid());
            String name = SentrySuitEntity.getFormationName(next);
            ServerPlayNetworking.send(player, new JarvisVoicePayload("formation"));
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Iron Legion formation set to [" + name + "].").formatted(Formatting.GOLD), true);
            return;
        }

        if (cmd.contains("house party")) {
            int range = StarkGantryControllerBlock.getLinkRange();
            int launched = 0;
            for (var stand : StarkGantryControllerBlock.findLinkedStands(world, player.getBlockPos(), range)) {
                if (stand.hasAnyArmor()) {
                    var sentry = ModEntities.SENTRY_SUIT.create(world, SpawnReason.MOB_SUMMONED);
                    if (sentry != null) {
                        ItemStack[] pieces = new ItemStack[4];
                        for (int i = 0; i < 4; i++) {
                            pieces[i] = stand.getPiece(i).copy();
                            stand.setPiece(i, ItemStack.EMPTY);
                        }
                        var p = stand.getPos();
                        sentry.refreshPositionAndAngles(p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, player.getYaw(), 0f);
                        sentry.configure(player.getUuid(), p, pieces);
                        world.spawnEntity(sentry);
                        launched++;
                    }
                }
            }
            ServerPlayNetworking.send(player, new JarvisVoicePayload("house_party"));
            player.sendMessage(Text.literal("J.A.R.V.I.S.: HOUSE PARTY PROTOCOL! " + launched + " suit(s) airborne!").formatted(Formatting.GOLD), true);
            return;
        }

        if (cmd.contains("recall")) {
            var box = Box.of(player.getEntityPos(), 512, 256, 512);
            int recalled = 0;
            for (var sentry : world.getEntitiesByClass(SentrySuitEntity.class, box, e -> e.isAlive())) {
                sentry.recallNow(player);
                recalled++;
            }
            ServerPlayNetworking.send(player, new JarvisVoicePayload("online"));
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Recalled " + recalled + " Iron Legion suit(s).").formatted(Formatting.AQUA), true);
            return;
        }

        // Default help summary
        ServerPlayNetworking.send(player, new JarvisVoicePayload("online"));
        player.sendMessage(Text.literal("J.A.R.V.I.S. Voice Commands: status, scan, hand/repair, wingman, formation, house party, recall, normal/fast/supersonic")
            .formatted(Formatting.AQUA), false);
    }

    /** Veronica Mid-Combat "Give Me a Hand" Emergency Replacement Pod (Age of Ultron)! */
    public static void triggerVeronicaEmergencyPod(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        if (!VeronicaSatelliteManager.isLaunched() && !player.getAbilities().creativeMode) {
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Veronica satellite must be launched first!").formatted(Formatting.RED), true);
            return;
        }
        long now = world.getTime();
        long readyAt = HAND_COOLDOWNS.getOrDefault(player.getUuid(), 0L);
        if (!player.getAbilities().creativeMode && now < readyAt) {
            player.sendMessage(Text.literal("Veronica replacement pod recharging (" + ((readyAt - now + 19) / 20) + "s)...").formatted(Formatting.YELLOW), true);
            return;
        }
        HAND_COOLDOWNS.put(player.getUuid(), now + 600); // 30s cooldown

        Vec3d impact = player.getEntityPos();
        Vec3d sat = VeronicaSatelliteManager.getSatellitePos(impact);
        SuitCombatHandler.broadcastVisual(world, SuitWeapon.ORBITAL_STRIKE, sat, impact, 0xF59E0B, 28);
        SuitCombatHandler.broadcastVisual(world, SuitWeapon.TANK_BUSTER, impact, impact, 0x38BDF8, 24);
        ModSounds.playOrbitalStrike(world, impact.x, impact.y, impact.z);
        ServerPlayNetworking.send(player, new JarvisVoicePayload("veronica_hand"));

        // Blast nearby hostiles away!
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(impact, 14, 8, 14), t -> t != player && t.isAlive())) {
            Vec3d push = e.getEntityPos().subtract(impact).normalize().multiply(1.4).add(0, 0.7, 0);
            e.setVelocity(push);
            e.damage(world, world.getDamageSources().explosion(player, player), 16.0f);
        }

        // Fully repair all 4 equipped Modular Armor pieces & heal + overcharge reactor to 200%!
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot slot : slots) {
            ItemStack piece = player.getEquippedStack(slot);
            if (piece.getItem() instanceof ModularArmorItem) {
                piece.setDamage(0);
            }
        }
        player.heal(12.0f);
        ReactorData reactor = SuitHelper.getReactorData(player);
        if (reactor != null) {
            SuitHelper.setReactorData(player, reactor.addEnergy(reactor.getMaxEnergy(), true));
        }
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, impact.x, impact.y + 1.0, impact.z, 45, 0.7, 0.9, 0.7, 0.18);
        player.sendMessage(Text.literal("J.A.R.V.I.S.: VERONICA REPLACEMENT POD LANDED! Armor 100% & Reactor 200%!").formatted(Formatting.GOLD), true);
    }

    /** Veronica Orbital Deep-Scanner: Sweeps 3D radar dome and highlights rare ores & Stark/Villain structures! */
    public static void triggerOrbitalScan(ServerPlayerEntity player, BlockPos origin) {
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        int baseRad = VeronicaSatelliteManager.isLaunched() ? 36 : 20;
        int radius = Math.min(52, Math.round(baseRad * SuitAiManager.getOrbitalMultiplier(player.getUuid())));
        List<BlockPos> ores = new ArrayList<>();
        List<BlockPos> structures = new ArrayList<>();

        int minY = Math.max(world.getBottomY(), origin.getY() - 28);
        int maxY = Math.min(world.getTopYInclusive(), origin.getY() + 24);
        BlockPos.Mutable mut = new BlockPos.Mutable();

        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dz = -radius; dz <= radius; dz += 2) {
                for (int y = minY; y <= maxY; y += 2) {
                    mut.set(origin.getX() + dx, y, origin.getZ() + dz);
                    Block b = world.getBlockState(mut).getBlock();
                    if (b == ModBlocks.PALLADIUM_ORE || b == ModBlocks.DEEPSLATE_PALLADIUM_ORE || b == ModBlocks.VIBRANIUM_ORE) {
                        if (ores.size() < 48) ores.add(mut.toImmutable());
                    } else if (b == ModBlocks.STARK_WALL_PANEL || b == ModBlocks.STARK_SUPERCHARGER || b == ModBlocks.STARK_ARMOR_STAND) {
                        if (structures.size() < 24) structures.add(mut.toImmutable());
                    }
                }
            }
        }

        ServerPlayNetworking.send(player, new OrbitalScanPayload(origin, ores, structures));
        ServerPlayNetworking.send(player, new JarvisVoicePayload("orbital_scan"));
        world.playSound(null, origin, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.5f);
        player.sendMessage(Text.literal("J.A.R.V.I.S.: Deep Scan complete (" + radius + "m) — Found "
            + ores.size() + " rare ore cluster(s) & " + structures.size() + " Stark/Villain signature(s)!").formatted(Formatting.AQUA), true);
    }

    /** Autonomous Wingman Suit (Iron Man 3 Remote Suit): Detach your worn suit as an AI wingman, or call it back onto your body! */
    public static void toggleWingmanSuit(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

        // If player is wearing a Modular Suit, detach it as an Autonomous Wingman!
        if (!SuitHelper.getChestplate(player).isEmpty()) {
            var sentry = ModEntities.SENTRY_SUIT.create(world, SpawnReason.MOB_SUMMONED);
            if (sentry == null) return;
            ItemStack[] pieces = new ItemStack[4];
            for (int i = 0; i < 4; i++) {
                ItemStack s = player.getEquippedStack(slots[i]);
                if (s.getItem() instanceof ModularArmorItem) {
                    pieces[i] = s.copy();
                    player.equipStack(slots[i], ItemStack.EMPTY);
                } else {
                    pieces[i] = ItemStack.EMPTY;
                }
            }
            Vec3d spawn = player.getEntityPos().add(player.getRotationVec(1.0f).multiply(2.0)).add(0, 0.8, 0);
            sentry.refreshPositionAndAngles(spawn.x, spawn.y, spawn.z, player.getYaw(), 0f);
            sentry.configure(player.getUuid(), null, pieces); // null standPos = Autonomous Wingman!
            world.spawnEntity(sentry);
            ModSounds.playSuitDeploy(world, spawn.x, spawn.y, spawn.z);
            ServerPlayNetworking.send(player, new JarvisVoicePayload("wingman"));
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Suit detached as Autonomous Wingman! Type 'jarvis wingman' again to re-equip.").formatted(Formatting.AQUA), true);
            return;
        }

        // Otherwise, recall any nearby Autonomous Wingman straight back onto the player!
        var box = Box.of(player.getEntityPos(), 160, 128, 160);
        for (var sentry : world.getEntitiesByClass(SentrySuitEntity.class, box, e -> e.isAlive())) {
            if (sentry.equipOntoOwner(player)) {
                ModSounds.playSuitDeploy(world, player.getX(), player.getY(), player.getZ());
                ServerPlayNetworking.send(player, new JarvisVoicePayload("online"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Autonomous Wingman suit re-equipped!").formatted(Formatting.AQUA), true);
                return;
            }
        }
        player.sendMessage(Text.literal("J.A.R.V.I.S.: Wear a suit to detach a Wingman, or have an active Wingman nearby!").formatted(Formatting.YELLOW), true);
    }
}
