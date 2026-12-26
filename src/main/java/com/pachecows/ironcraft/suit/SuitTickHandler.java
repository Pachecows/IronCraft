package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.reactor.ReactorMod;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SuitTickHandler {
    private static final Set<UUID> MANAGED_FLIERS = new HashSet<>();
    private static final Map<UUID, Integer> PALLADIUM_TOXICITY = new HashMap<>();
    private static final Map<UUID, Long> PHOENIX_COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Long> BLINK_COOLDOWNS = new HashMap<>();
    private static final Set<UUID> IN_STRATOSPHERE = new HashSet<>();
    private static final Map<UUID, Long> SKY_DOCK_COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Float> MACH_RAMP = new HashMap<>();
    private static final Map<UUID, Integer> THRUSTER_HEAT = new HashMap<>();
    private static final Set<UUID> BROKE_MACH = new HashSet<>();
    private static final Set<UUID> FAST_DIVE_FLAG = new HashSet<>();
    private static final Map<UUID, net.minecraft.registry.RegistryKey<net.minecraft.world.World>> LAST_DIMENSION = new HashMap<>();
    private static final Map<UUID, Long> BOOST_RING_COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Long> ORBIT_TRANSITION_COOLDOWNS = new HashMap<>();
    private static final Set<net.minecraft.util.math.BlockPos> BUILT_ORBIT_PADS = new HashSet<>();
    private static final Map<UUID, Long> ELEVATOR_COOLDOWNS = new HashMap<>();
    private static final Set<UUID> WAS_SNEAKING_ON_ELEV = new HashSet<>();

    public static final net.minecraft.registry.RegistryKey<net.minecraft.world.World> LOW_ORBIT_WORLD =
        net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD,
            net.minecraft.util.Identifier.of(com.pachecows.ironcraft.IronCraft.MOD_ID, "low_orbit"));

    private static boolean isSpaceCapable(ServerPlayerEntity player, SuitData suit, ReactorData reactor) {
        if (suit == null || reactor == null || reactor.energy() <= 0) return false;
        // Must wear a complete sealed 4-piece Modular Iron Man Suit!
        if (!SuitHelper.isWearingHelmet(player) || !SuitHelper.isWearingBoots(player)
            || SuitHelper.getChestplate(player).isEmpty()
            || !(player.getEquippedStack(EquipmentSlot.LEGS).getItem() instanceof ModularArmorItem)) {
            return false;
        }
        if (suit.hasAbility(SuitAbility.LIFE_SUPPORT)) return true;
        SuitAlloy alloy = suit.getAlloy();
        if (alloy == SuitAlloy.NANOTECH || alloy == SuitAlloy.VIBRANIUM_STEEL
            || alloy == SuitAlloy.SYMBIOTE_ENDO || alloy == SuitAlloy.URU_ENCHANTED || alloy == SuitAlloy.MYSTERIUM) {
            return true;
        }
        String n = suit.suitName().toLowerCase(java.util.Locale.ROOT);
        return n.contains("starboost") || n.contains("space") || n.contains("xxxix");
    }

    private static void handleSpaceAndOrbit(ServerPlayerEntity player, SuitData suit, ReactorData reactor, boolean creative, long time) {
        if (!(player.getEntityWorld() instanceof ServerWorld world)) return;
        var dim = world.getRegistryKey();
        boolean inOrbit = dim.equals(LOW_ORBIT_WORLD);
        boolean inHighAlt = dim.equals(net.minecraft.world.World.OVERWORLD) && player.getY() >= 260.0;

        // 1. Lethal Vacuum / Hypoxia for players NOT wearing a space-capable suit!
        if (!creative && (inOrbit || inHighAlt) && time % 20 == 0) {
            if (!isSpaceCapable(player, suit, reactor)) {
                player.setFrozenTicks(180);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, 1, true, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 60, 0, true, false, false));
                player.damage(world, world.getDamageSources().freeze(), 4.0f);
                world.spawnParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.4, 0.6, 0.4, 0.04);
                player.sendMessage(Text.literal("WARNING: EXTREME VACUUM & HYPOXIA! Equip a Space-Capable Suit (Life Support / Nanotech / Starboost)!").formatted(Formatting.RED), true);
            }
        }

        // 2. Zero-G Space Physics while in Low Earth Orbit
        if (inOrbit) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 35, 0, true, false, false));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 35, 2, true, false, false));
        }

        // 3. Seamless Atmospheric Ascent (Overworld Y >= 450 -> Low Earth Orbit!)
        long nextAllowed = ORBIT_TRANSITION_COOLDOWNS.getOrDefault(player.getUuid(), 0L);
        if (dim.equals(net.minecraft.world.World.OVERWORLD) && player.getY() >= 450.0 && time >= nextAllowed) {
            ServerWorld orbitWorld = world.getServer().getWorld(LOW_ORBIT_WORLD);
            if (orbitWorld != null) {
                ORBIT_TRANSITION_COOLDOWNS.put(player.getUuid(), time + 100L);
                // ONE single unique Veronica Space Station in Low Earth Orbit at her launched X/Z (or 0,0)
                int sx = VeronicaSatelliteManager.isLaunched() ? (int) Math.round(VeronicaSatelliteManager.getOrbitX()) : 0;
                int sz = VeronicaSatelliteManager.isLaunched() ? (int) Math.round(VeronicaSatelliteManager.getOrbitZ()) : 0;
                net.minecraft.util.math.BlockPos stationOrigin = new net.minecraft.util.math.BlockPos(sx, 160, sz);
                if (BUILT_ORBIT_PADS.isEmpty() && orbitWorld.getBlockState(stationOrigin).isAir()) {
                    BUILT_ORBIT_PADS.add(stationOrigin);
                    com.pachecows.ironcraft.world.MegaBaseBuilder.queueVeronicaSpaceStation(orbitWorld, stationOrigin, new java.util.Random(orbitWorld.getSeed() ^ 0x5645524FL));
                }
                // Spawn player 160 blocks away at Y=196 facing toward the 241x241 Ring-City so you never clip inside her!
                player.teleport(orbitWorld, stationOrigin.getX() + 0.5, 196.0, stationOrigin.getZ() - 160.5,
                    java.util.Set.of(), 0.0f, 10.0f, false);
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,
                    new com.pachecows.ironcraft.network.JarvisVoicePayload("stratosphere"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Kármán Line crossed — Welcome to LOW EARTH ORBIT! Descend below Y=40 to re-enter Earth.").formatted(Formatting.AQUA), false);
            }
        }

        // 4. Re-Entry back to Earth (Low Earth Orbit Y <= 40 -> Overworld Y = 340!)
        if (inOrbit && player.getY() <= 40.0 && time >= nextAllowed) {
            ServerWorld overworld = world.getServer().getWorld(net.minecraft.world.World.OVERWORLD);
            if (overworld != null) {
                ORBIT_TRANSITION_COOLDOWNS.put(player.getUuid(), time + 100L);
                player.teleport(overworld, player.getX(), 340.0, player.getZ(),
                    java.util.Set.of(), player.getYaw(), player.getPitch(), false);
                overworld.spawnParticles(ParticleTypes.FLAME, player.getX(), 340.0, player.getZ(), 45, 1.0, 1.0, 1.0, 0.15);
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Atmospheric Re-Entry complete — Welcome back to Earth!").formatted(Formatting.GOLD), true);
            }
        }

        // 5. Dynamic Night-Time Vibranium Meteor Crash Events in the Overworld!
        if (dim.equals(net.minecraft.world.World.OVERWORLD) && world.isNight() && time > 12000 && time % 24000 == 18000) {
            triggerVibraniumMeteor(world, player);
        }
    }

    public static void triggerVibraniumMeteor(ServerWorld world, ServerPlayerEntity player) {
        java.util.Random rng = new java.util.Random(world.getTime() ^ player.getUuid().getMostSignificantBits());
        double ang = rng.nextDouble() * Math.PI * 2.0;
        int dist = 36 + rng.nextInt(28);
        int mx = (int) Math.floor(player.getX() + Math.cos(ang) * dist);
        int mz = (int) Math.floor(player.getZ() + Math.sin(ang) * dist);
        int my = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, mx, mz);
        net.minecraft.util.math.BlockPos impact = new net.minecraft.util.math.BlockPos(mx, my, mz);

        // Fiery 3D Meteor Streak from Sky + Crater with Vibranium Ore & Magma!
        Vec3d sky = new Vec3d(mx + 14.0, my + 68.0, mz + 10.0);
        Vec3d hit = Vec3d.ofCenter(impact);
        SuitCombatHandler.broadcastVisual(world, SuitWeapon.ORBITAL_STRIKE, sky, hit, 0xF97316, 26);
        world.spawnParticles(ParticleTypes.EXPLOSION, hit.x, hit.y + 1.0, hit.z, 8, 2.0, 1.0, 2.0, 0.08);
        world.playSound(null, impact, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.AMBIENT, 1.5f, 0.65f);

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 3.4) continue;
                world.setBlockState(impact.add(dx, 0, dz), d <= 1.3 ? com.pachecows.ironcraft.registry.ModBlocks.VIBRANIUM_ORE.getDefaultState()
                    : (rng.nextInt(3) == 0 ? net.minecraft.block.Blocks.MAGMA_BLOCK.getDefaultState() : net.minecraft.block.Blocks.OBSIDIAN.getDefaultState()), 2);
                world.setBlockState(impact.add(dx, 1, dz), net.minecraft.block.Blocks.AIR.getDefaultState(), 2);
            }
        }
        player.sendMessage(Text.literal("J.A.R.V.I.S.: VIBRANIUM METEOR IMPACT DETECTED at (" + mx + ", " + my + ", " + mz + ")!").formatted(Formatting.GOLD), false);
    }

    private static void buildOrbitalPlatform(ServerWorld orbit, net.minecraft.util.math.BlockPos origin) {
        var dark = com.pachecows.ironcraft.registry.ModBlocks.STARK_TITANIUM_CASING.getDefaultState();
        var floor = com.pachecows.ironcraft.registry.ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        var light = com.pachecows.ironcraft.registry.ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 9) continue;
                boolean rim = Math.abs(dx) == 6 || Math.abs(dz) == 6 || Math.abs(dx) + Math.abs(dz) == 9;
                orbit.setBlockState(origin.add(dx, 0, dz), rim ? dark : ((dx == 0 || dz == 0) ? light : floor), 2);
            }
        }
        orbit.setBlockState(origin.add(0, 1, -4), com.pachecows.ironcraft.registry.ModBlocks.GIANT_ARC_REACTOR.getDefaultState(), 2);
        orbit.setBlockState(origin.add(3, 1, -4), com.pachecows.ironcraft.registry.ModBlocks.STARK_SUPERCHARGER.getDefaultState(), 2);
        orbit.setBlockState(origin.add(-3, 1, -4), com.pachecows.ironcraft.registry.ModBlocks.STARK_HOLO_TABLE.getDefaultState(), 2);
    }

    public static void clearPalladiumToxicity(UUID playerId) {
        PALLADIUM_TOXICITY.remove(playerId);
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(SuitTickHandler::onServerTick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(SuitTickHandler::onAllowDamage);
    }

    private static void onServerTick(MinecraftServer server) {
        GantryAnimationManager.tick(server);
        SuitCombatHandler.tickRockets(server);
        BossRaidManager.tick(server);
        long time = server.getTicks();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            tickPlayer(player, time);
        }
    }

    private static void tickPlayer(ServerPlayerEntity player, long time) {
        SuitData suit = SuitHelper.getSuitData(player);
        ReactorData reactor = SuitHelper.getReactorData(player);
        boolean creative = player.getAbilities().creativeMode || player.isSpectator();

        // Low Earth Orbit Dimension Transition & Vacuum Lethality (applies to ALL players, suit or no suit!)
        handleSpaceAndOrbit(player, suit, reactor, creative, time);

        // Stark Repulsor Elevator Pad: Press SPACE (Jump) to go UP, SHIFT (Sneak) to go DOWN!
        if (player.getEntityWorld() instanceof ServerWorld elevWorld) {
            net.minecraft.util.math.BlockPos below = player.getBlockPos().down();
            net.minecraft.util.math.BlockPos at = player.getBlockPos();
            net.minecraft.util.math.BlockPos padPos = elevWorld.getBlockState(below).isOf(com.pachecows.ironcraft.registry.ModBlocks.STARK_ELEVATOR) ? below
                : (elevWorld.getBlockState(at).isOf(com.pachecows.ironcraft.registry.ModBlocks.STARK_ELEVATOR) ? at : null);
            if (padPos != null) {
                boolean cdReady = time >= ELEVATOR_COOLDOWNS.getOrDefault(player.getUuid(), 0L);
                if (player.isSneaking()) {
                    if (WAS_SNEAKING_ON_ELEV.add(player.getUuid()) && cdReady) {
                        if (com.pachecows.ironcraft.block.StarkElevatorBlock.tryElevator(elevWorld, padPos, player, false)) {
                            ELEVATOR_COOLDOWNS.put(player.getUuid(), time + 12L);
                        }
                    }
                } else {
                    WAS_SNEAKING_ON_ELEV.remove(player.getUuid());
                    if (cdReady && !player.getAbilities().flying && player.getVelocity().y > 0.20) {
                        if (com.pachecows.ironcraft.block.StarkElevatorBlock.tryElevator(elevWorld, padPos, player, true)) {
                            ELEVATOR_COOLDOWNS.put(player.getUuid(), time + 12L);
                        }
                    }
                }
            } else if (!player.isSneaking()) {
                WAS_SNEAKING_ON_ELEV.remove(player.getUuid());
            }
        }

        if (suit == null || reactor == null) {
            // Even without armor, a player's personal implanted Arc Reactor recharges passively!
            if (reactor != null && time % 20 == 0 && player.getEntityWorld() instanceof ServerWorld sw) {
                boolean inSunlight = sw.isDay() && sw.isSkyVisible(player.getBlockPos().up());
                int recharge = reactor.getRechargePerSec(inSunlight);
                if (reactor.energy() < reactor.getMaxEnergy()) {
                    reactor = reactor.addEnergy(recharge, false);
                    SuitHelper.setReactorData(player, reactor);
                }
                if (reactor.energy() > 0 || creative) {
                    if (reactor.hasMod(ReactorMod.TITANIUM_ARMOR_CORE)) {
                        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 45, 0, true, false, false));
                    }
                    if (reactor.hasMod(ReactorMod.AEGIS_SHIELD_MATRIX) && time % 200 == 0 && !player.hasStatusEffect(StatusEffects.ABSORPTION)) {
                        player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 240, 1, true, false, false));
                    }
                }
            }
            // Auto-Rescue Protocol (Iron Man 3): If falling dangerously without armor, auto-summon nearest custom suit from a Stark Armor Stand!
            if (!creative && player.fallDistance >= 9.0f && time % 10 == 0 && player.getEntityWorld() instanceof ServerWorld sw) {
                int range = com.pachecows.ironcraft.block.StarkGantryControllerBlock.getLinkRange();
                for (var stand : com.pachecows.ironcraft.block.StarkGantryControllerBlock.findLinkedStands(sw, player.getBlockPos(), range)) {
                    if (stand.hasAnyArmor()) {
                        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                        for (int i = 0; i < 4; i++) {
                            ItemStack piece = stand.getPiece(i).copy();
                            if (!piece.isEmpty()) {
                                player.equipStack(slots[i], piece);
                                stand.setPiece(i, ItemStack.EMPTY);
                            }
                        }
                        player.fallDistance = 0f;
                        player.setVelocity(player.getVelocity().x, 0.2, player.getVelocity().z);
                        player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket(player));
                        com.pachecows.ironcraft.registry.ModSounds.playSuitDeploy(sw, player.getX(), player.getY(), player.getZ());
                        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new com.pachecows.ironcraft.network.JarvisVoicePayload("auto_rescue"));
                        player.sendMessage(Text.literal("J.A.R.V.I.S.: AUTO-RESCUE ENGAGED! Custom suit deployed mid-fall!").formatted(Formatting.AQUA), true);
                        return;
                    }
                }
            }
            // If we previously granted flight, revoke it safely
            if (MANAGED_FLIERS.remove(player.getUuid()) && !creative) {
                player.getAbilities().allowFlying = false;
                player.getAbilities().flying = false;
                player.sendAbilitiesUpdate();
            }
            return;
        }

        ServerWorld world = (ServerWorld) player.getEntityWorld();

        // 0. Dimension Entry J.A.R.V.I.S. Tactical Alerts (Nether / The End)
        var dimKey = world.getRegistryKey();
        var prevDim = LAST_DIMENSION.put(player.getUuid(), dimKey);
        if (prevDim != null && prevDim != dimKey) {
            if (dimKey == net.minecraft.world.World.NETHER) {
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,
                    new com.pachecows.ironcraft.network.JarvisVoicePayload("nether_enter"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Warning — Entering the Nether! Engaging thermal shielding.").formatted(Formatting.GOLD), true);
            } else if (dimKey == net.minecraft.world.World.END) {
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,
                    new com.pachecows.ironcraft.network.JarvisVoicePayload("end_enter"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Entering the End! Scanning 500km cardinal sectors for Ultron Prime...").formatted(Formatting.LIGHT_PURPLE), true);
            }
        }

        // 1. Passive Arc Reactor Recharge + Low Power Alert + Iron Man 2 Palladium Toxicity (once per second)
        if (time % 20 == 0) {
            boolean inSunlight = world.isDay() && world.isSkyVisible(player.getBlockPos().up());
            int recharge = reactor.getRechargePerSec(inSunlight);
            if (reactor.energy() < reactor.getMaxEnergy()) {
                reactor = reactor.addEnergy(recharge, false);
                SuitHelper.setReactorData(player, reactor);
            }
            // Thunderstorm Auto-Lightning Overcharge (Avengers 2012 "400% capacity" moment!)
            if (time % 240 == 0 && world.isThundering() && world.isSkyVisible(player.getBlockPos().up())
                && (suit.hasAbility(SuitAbility.LIGHTNING_ABSORB) || reactor.hasMod(ReactorMod.KINETIC_DYNAMO))) {
                int cap150 = Math.round(reactor.getMaxEnergy() * 1.5f);
                if (reactor.energy() < cap150) {
                    int gain = Math.min(15_000, cap150 - reactor.energy());
                    reactor = reactor.addEnergy(gain, true);
                    SuitHelper.setReactorData(player, reactor);
                    world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.2, player.getZ(), 24, 0.5, 0.7, 0.5, 0.14);
                    world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.5f, 1.6f);
                    player.sendMessage(Text.literal("J.A.R.V.I.S.: Atmospheric lightning absorbed! +" + String.format("%,d AE", gain) + " overcharge!").formatted(Formatting.AQUA), true);
                }
            }
            if (!creative && reactor.getMaxEnergy() > 0 && reactor.energy() < reactor.getMaxEnergy() * 0.15f && time % 200 == 0) {
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new com.pachecows.ironcraft.network.JarvisVoicePayload("low_power"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Warning — Arc Reactor power below 15%!").formatted(Formatting.RED), true);
            }
            // Palladium Toxicity (Tier 1 & 2 Palladium cores only — Tier 3+ Vibranium/Nanotech/Quantum are 100% clean!)
            if (!creative && reactor.getTier().getTier() <= 2 && time % 200 == 0) {
                int tox = Math.min(100, PALLADIUM_TOXICITY.getOrDefault(player.getUuid(), 0) + 2);
                PALLADIUM_TOXICITY.put(player.getUuid(), tox);
                if (tox == 40 || tox == 70 || tox >= 90) {
                    player.sendMessage(Text.literal("J.A.R.V.I.S.: Blood Palladium Toxicity at " + tox + "%! Drink Chlorophyll Elixir or synthesize New Element.").formatted(Formatting.RED), true);
                }
                if (tox >= 80) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 0, true, false, true));
                }
            } else if (reactor.getTier().getTier() >= 3) {
                PALLADIUM_TOXICITY.remove(player.getUuid());
            }
        }

        boolean hasPower = reactor.energy() > 0 || creative;

        // 2. Gold-Titanium Icing Immunity + Upper Stratosphere Zero-G & Veronica Sky-Docking (Y >= 240!)
        if (suit.getAlloy() == SuitAlloy.GOLD_TITANIUM) {
            player.setFrozenTicks(0);
        }
        if (player.getY() >= 240.0) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 35, 0, true, false, false));
            if (IN_STRATOSPHERE.add(player.getUuid())) {
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,
                    new com.pachecows.ironcraft.network.JarvisVoicePayload("stratosphere"));
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Upper Stratosphere Zero-G reached! Fly to Y>=250 & Sneak to dock with Veronica!").formatted(Formatting.AQUA), true);
            }
            if (player.getY() >= 250.0 && player.isSneaking() && VeronicaSatelliteManager.isLaunched()
                && time >= SKY_DOCK_COOLDOWNS.getOrDefault(player.getUuid(), 0L)) {
                SKY_DOCK_COOLDOWNS.put(player.getUuid(), time + 200);
                ItemStack[] orbitalSuit = VeronicaSatelliteManager.getDropPodSuitCopy();
                EquipmentSlot[] dSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (int i = 0; i < 4; i++) {
                    ItemStack prev = player.getEquippedStack(dSlots[i]).copy();
                    player.equipStack(dSlots[i], orbitalSuit[i]);
                    if (!prev.isEmpty() && !player.getInventory().insertStack(prev)) player.dropItem(prev, false);
                }
                SuitHelper.setReactorData(player, reactor.addEnergy(reactor.getMaxEnergy(), true));
                com.pachecows.ironcraft.registry.ModSounds.playSuitDeploy(world, player.getX(), player.getY(), player.getZ());
                player.sendMessage(Text.literal("J.A.R.V.I.S.: VERONICA SKY-DOCKING COMPLETE! Orbital suit equipped & Reactor 200%!").formatted(Formatting.GOLD), true);
            }
        } else {
            IN_STRATOSPHERE.remove(player.getUuid());
        }

        // 3. Flight Thrusters + Repulsor Ocean Water-Skimming!
        if (hasPower && SuitHelper.isWearingBoots(player) && !player.getAbilities().flying
            && (suit.hasAbility(SuitAbility.FLIGHT) || suit.hasAbility(SuitAbility.HYDRO_THRUSTERS))) {
            var below = player.getBlockPos().down();
            if (player.isSprinting() && !player.isSubmergedInWater()
                && world.getFluidState(below).isOf(net.minecraft.fluid.Fluids.WATER)) {
                Vec3d v = player.getVelocity();
                if (v.y < 0.02) {
                    player.setVelocity(v.x * 1.06, 0.04, v.z * 1.06);
                    player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket(player));
                    if (time % 2 == 0) {
                        world.spawnParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + 0.05, player.getZ(), 6, 0.3, 0.05, 0.3, 0.08);
                        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 0.1, player.getZ(), 2, 0.2, 0.05, 0.2, 0.03);
                    }
                }
            }
        }
        boolean canFly = hasPower && suit.hasAbility(SuitAbility.FLIGHT) && suit.flightEnabled() && SuitHelper.isWearingBoots(player);
        if (canFly) {
            if (!player.getAbilities().allowFlying) {
                player.getAbilities().allowFlying = true;
                player.sendAbilitiesUpdate();
            }
            MANAGED_FLIERS.add(player.getUuid());

            if (player.getAbilities().flying) {
                SuitEngineering.Report eng = SuitEngineering.analyze(suit, reactor);
                int mode = Math.floorMod(suit.flightMode(), 3);
                boolean sprinting = player.isSprinting();
                if (sprinting && mode == SuitData.FLIGHT_NORMAL) mode = SuitData.FLIGHT_FAST;

                // Track fast downward dive for Superhero 3-Point Landing!
                if (player.getVelocity().y < -0.68) FAST_DIVE_FLAG.add(player.getUuid());

                // Emergency Air-Brake (Sneak while flying fast/supersonic!)
                if (player.isSneaking() && player.getVelocity().horizontalLength() > 0.55) {
                    Vec3d braked = player.getVelocity().multiply(0.45);
                    player.setVelocity(braked);
                    player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket(player));
                    MACH_RAMP.put(player.getUuid(), 0.0f);
                    BROKE_MACH.remove(player.getUuid());
                    world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.8, player.getZ(), 5, 0.35, 0.35, 0.35, 0.05);
                    if (time % 6 == 0) {
                        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, SoundCategory.PLAYERS, 0.6f, 1.7f);
                    }
                } else {
                    int drain = mode == SuitData.FLIGHT_SUPERSONIC ? 10 : (mode == SuitData.FLIGHT_FAST ? 5 : 2);
                    if (eng.isOverloaded()) drain = Math.round(drain * 1.25f);
                    if (!creative && time % 2 == 0) {
                        reactor = reactor.consume(drain);
                        SuitHelper.setReactorData(player, reactor);
                    }

                    boolean hasBoostTech = suit.hasAbility(SuitAbility.JET_DASH) || reactor.hasMod(ReactorMod.GRAVITON_STABILIZER);
                    boolean heatImmune = suit.getAlloy() == SuitAlloy.PROMETHIUM || suit.getAlloy() == SuitAlloy.MYSTERIUM
                        || suit.hasAbility(SuitAbility.HYDRO_THRUSTERS) || reactor.hasMod(ReactorMod.CRYO_COOLANT);
                    int heat = THRUSTER_HEAT.getOrDefault(player.getUuid(), 0);

                    if (mode == SuitData.FLIGHT_FAST || mode == SuitData.FLIGHT_SUPERSONIC) {
                        float ramp = Math.min(1.0f, MACH_RAMP.getOrDefault(player.getUuid(), 0.25f) + (mode == SuitData.FLIGHT_SUPERSONIC ? 0.06f : 0.04f));
                        MACH_RAMP.put(player.getUuid(), ramp);

                        // Sonic Boom Sound Barrier Break on crossing Mach 1.0!
                        if (mode == SuitData.FLIGHT_SUPERSONIC && ramp >= 0.65f && BROKE_MACH.add(player.getUuid())) {
                            Vec3d look = player.getRotationVec(1.0f).normalize();
                            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.9f, 1.45f);
                            SuitCombatHandler.broadcastVisual(world, SuitWeapon.SONIC_DISRUPTOR,
                                player.getEntityPos().add(0, 1.0, 0), player.getEntityPos().add(0, 1.0, 0).add(look.multiply(2.0)),
                                0xFFFFFF, 10);
                            player.sendMessage(Text.literal("J.A.R.V.I.S.: MACH 1.0 SOUND BARRIER BROKEN!").formatted(Formatting.AQUA), true);
                        }

                        // Thruster Heat Management in Supersonic
                        if (mode == SuitData.FLIGHT_SUPERSONIC && !heatImmune && time % 4 == 0) {
                            heat = Math.min(100, heat + (player.isTouchingWaterOrRain() ? -6 : 3));
                            THRUSTER_HEAT.put(player.getUuid(), heat);
                            if (heat >= 100 && !creative) {
                                THRUSTER_HEAT.put(player.getUuid(), 65);
                                SuitHelper.setSuitData(player, new SuitData(suit.suitName(), suit.alloyId(), suit.paintId(), suit.scaleId(),
                                    suit.weaponIds(), suit.abilityIds(), suit.activeWeaponIndex(), suit.flightEnabled(), suit.shieldEnabled(),
                                    suit.stealthEnabled(), suit.blockDestruction(), suit.customPrimaryRgb(), suit.customSecondaryRgb(),
                                    suit.customGlowRgb(), suit.suitXp(), SuitData.FLIGHT_FAST));
                                world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(), 18, 0.5, 0.4, 0.5, 0.08);
                                player.sendMessage(Text.literal("J.A.R.V.I.S.: Thrusters overheated! Venting to Fast Cruise.").formatted(Formatting.GOLD), true);
                            }
                        } else if (time % 4 == 0 && heat > 0) {
                            THRUSTER_HEAT.put(player.getUuid(), Math.max(0, heat - 4));
                        }

                        Vec3d look = player.getRotationVec(1.0f).normalize();
                        Vec3d vel = player.getVelocity();
                        double baseMax = mode == SuitData.FLIGHT_SUPERSONIC
                            ? (hasBoostTech ? 2.55 : 2.15)
                            : (hasBoostTech ? 1.45 : 1.18);
                        double targetSpeed = baseMax * eng.agilityMultiplier() * (0.45 + 0.55 * ramp);
                        double lerpFactor = mode == SuitData.FLIGHT_SUPERSONIC ? 0.30 : 0.22;
                        if (sprinting || mode == SuitData.FLIGHT_SUPERSONIC) {
                            player.setVelocity(vel.lerp(look.multiply(targetSpeed), lerpFactor));
                            player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket(player));
                        }
                        if (mode == SuitData.FLIGHT_SUPERSONIC && time % 6 == 0) {
                            SuitCombatHandler.broadcastVisual(world, SuitWeapon.SONIC_DISRUPTOR,
                                player.getEntityPos().add(0, 1.0, 0), player.getEntityPos().add(0, 1.0, 0).add(look.multiply(1.5)),
                                0xE0F2FE, 6);
                        }
                    } else {
                        MACH_RAMP.put(player.getUuid(), 0.0f);
                        BROKE_MACH.remove(player.getUuid());
                        if (time % 4 == 0 && heat > 0) THRUSTER_HEAT.put(player.getUuid(), Math.max(0, heat - 6));
                    }
                }
                // Mode-scaled Thruster particles
                if (time % 2 == 0) {
                    int flameCount = mode == SuitData.FLIGHT_SUPERSONIC ? 7 : (mode == SuitData.FLIGHT_FAST ? 4 : 2);
                    int sparkCount = mode == SuitData.FLIGHT_SUPERSONIC ? 6 : (mode == SuitData.FLIGHT_FAST ? 3 : 1);
                    world.spawnParticles(ParticleTypes.FLAME, player.getX(), player.getY() - 0.1, player.getZ(),
                        flameCount, 0.18, 0.05, 0.18, 0.03);
                    world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 0.1, player.getZ(),
                        sparkCount, 0.22, 0.1, 0.22, 0.04);
                }
                // Stark Sky-Highway Boost Ring Detection!
                if (time % 4 == 0 && time >= BOOST_RING_COOLDOWNS.getOrDefault(player.getUuid(), 0L)) {
                    var bp = player.getBlockPos();
                    boolean hitRing = false;
                    outer:
                    for (int dx = -3; dx <= 3; dx++) {
                        for (int dy = -2; dy <= 2; dy++) {
                            for (int dz = -3; dz <= 3; dz++) {
                                if (world.getBlockState(bp.add(dx, dy, dz)).isOf(com.pachecows.ironcraft.registry.ModBlocks.STARK_BOOST_RING)) {
                                    hitRing = true;
                                    break outer;
                                }
                            }
                        }
                    }
                    if (hitRing) {
                        BOOST_RING_COOLDOWNS.put(player.getUuid(), time + 25L);
                        THRUSTER_HEAT.put(player.getUuid(), 0);
                        Vec3d look = player.getRotationVec(1.0f).normalize();
                        player.setVelocity(look.multiply(2.45));
                        player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket(player));
                        SuitHelper.setReactorData(player, reactor.addEnergy(5000, true));
                        SuitCombatHandler.broadcastVisual(world, SuitWeapon.SONIC_DISRUPTOR,
                            player.getEntityPos().add(0, 1.0, 0), player.getEntityPos().add(0, 1.0, 0).add(look.multiply(2.0)),
                            0x38BDF8, 10);
                        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 0.9f, 1.65f);
                        player.sendMessage(Text.literal("STARK BOOST RING! Mach Surge +5,000 AE!").formatted(Formatting.AQUA), true);
                    }
                }
            } else {
                MACH_RAMP.remove(player.getUuid());
                BROKE_MACH.remove(player.getUuid());
                // Cinematic Iron Man Superhero 3-Point Landing!
                if (player.isOnGround() && FAST_DIVE_FLAG.remove(player.getUuid())) {
                    SuitEngineering.Report eng = SuitEngineering.analyze(suit, reactor);
                    boolean jugg = eng.hasSynergy(SuitEngineering.Synergy.UNSTOPPABLE_JUGGERNAUT);
                    double rad = jugg ? 12.0 : 7.5;
                    float dmg = jugg ? 22.0f : 12.0f;
                    world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.95f, 0.75f);
                    world.spawnParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.1, player.getZ(), 6, 1.2, 0.1, 1.2, 0.05);
                    SuitCombatHandler.broadcastVisual(world, SuitWeapon.EMP_PULSE,
                        player.getEntityPos().add(0, 0.2, 0), player.getEntityPos().add(0, 0.5, 0),
                        jugg ? 0xF59E0B : suit.getGlowColor(), 14);
                    for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(player.getEntityPos(), rad * 2, 4.0, rad * 2), t -> t != player && t.isAlive())) {
                        Vec3d push = e.getEntityPos().subtract(player.getEntityPos()).normalize().multiply(1.1).add(0, 0.55, 0);
                        e.setVelocity(push);
                        e.damage(world, world.getDamageSources().playerAttack(player), dmg);
                    }
                }
            }
        } else if (MANAGED_FLIERS.remove(player.getUuid()) && !creative) {
            player.getAbilities().allowFlying = false;
            player.getAbilities().flying = false;
            player.sendAbilitiesUpdate();
        }

        if (!hasPower) return;

        // 4. Active & Passive Suit Abilities (refreshed every 20 ticks)
        if (time % 20 == 0) {
            if (suit.hasAbility(SuitAbility.HULKBUSTER_SERVOS)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 2, true, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 45, 1, true, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 45, 0, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.AEGIS_DOME)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 45, 1, true, false, false));
            } else if (reactor.hasMod(ReactorMod.TITANIUM_ARMOR_CORE)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 45, 0, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.GODBUSTER_OVERCLOCK)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 3, true, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 45, 2, true, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 45, 1, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.JET_DASH) || suit.getAlloy() == SuitAlloy.SYMBIOTE_ENDO) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 45, 0, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.POWER_PUNCH)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 1, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.MINING_LASER)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 45, 2, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.LAVA_WALKER) || suit.getAlloy() == SuitAlloy.PROMETHIUM) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 45, 0, true, false, false));
                player.extinguish();
            }
            if (suit.getAlloy() == SuitAlloy.MYSTERIUM) {
                player.removeStatusEffect(StatusEffects.POISON);
                player.removeStatusEffect(StatusEffects.WITHER);
                player.removeStatusEffect(StatusEffects.WEAKNESS);
                player.removeStatusEffect(StatusEffects.SLOWNESS);
            }
            if (reactor.hasMod(ReactorMod.BIO_SYNC_REGULATOR)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 45, 0, true, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SATURATION, 45, 0, true, false, false));
            }
            if ((reactor.hasMod(ReactorMod.THERMAL_HARVESTER) || suit.getAlloy() == SuitAlloy.PROMETHIUM)
                && (player.isOnFire() || player.isInLava())) {
                reactor = reactor.addEnergy(800, false);
                SuitHelper.setReactorData(player, reactor);
            }
            if (suit.hasAbility(SuitAbility.AUTO_FEEDER) && player.getHungerManager().isNotFull()) {
                if (creative || reactor.canConsume(60)) {
                    player.getHungerManager().add(4, 0.8f);
                    if (!creative) {
                        reactor = reactor.consume(60);
                        SuitHelper.setReactorData(player, reactor);
                    }
                }
            }
            if (suit.hasAbility(SuitAbility.SELF_REPAIR_II)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 45, 1, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.SONAR_PULSE) && time % 60 == 0) {
                Box scan = Box.of(player.getEntityPos(), 64, 32, 64);
                for (LivingEntity mob : world.getEntitiesByClass(LivingEntity.class, scan, e -> e != player && e.isAlive() && e instanceof net.minecraft.entity.mob.HostileEntity)) {
                    mob.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 80, 0, true, false, false));
                }
            }
            if (suit.hasAbility(SuitAbility.SHOCK_AURA) && time % 40 == 0) {
                Box aura = Box.of(player.getEntityPos(), 10, 6, 10);
                for (LivingEntity mob : world.getEntitiesByClass(LivingEntity.class, aura, e -> e != player && e.isAlive() && e instanceof net.minecraft.entity.mob.HostileEntity)) {
                    mob.damage(world, world.getDamageSources().magic(), 5.0f);
                    SuitCombatHandler.broadcastVisual(world, SuitWeapon.ARC_WHIP_LASH, player.getEyePos(), mob.getEyePos(), 0x38BDF8, 6);
                }
            }
            if (suit.hasAbility(SuitAbility.AUTO_TURRET) && time % 40 == 0) {
                Box turretRange = Box.of(player.getEntityPos(), 32, 16, 32);
                var mobs = world.getEntitiesByClass(LivingEntity.class, turretRange, e -> e != player && e.isAlive() && e instanceof net.minecraft.entity.mob.HostileEntity);
                if (!mobs.isEmpty()) {
                    LivingEntity target = mobs.get(0);
                    SuitCombatHandler.broadcastVisual(world, SuitWeapon.REPULSOR, player.getEyePos().add(0, 0.3, 0), target.getEyePos(), 0xFACC15, 7);
                    target.damage(world, world.getDamageSources().playerAttack(player), 7.5f);
                }
            }
            if ((suit.hasAbility(SuitAbility.REACTIVE_SHIELD) || reactor.hasMod(ReactorMod.AEGIS_SHIELD_MATRIX))
                && time % 200 == 0 && !player.hasStatusEffect(StatusEffects.ABSORPTION)) {
                if (creative || reactor.canConsume(150)) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 240, 1, true, false, false));
                    if (!creative) {
                        reactor = reactor.consume(150);
                        SuitHelper.setReactorData(player, reactor);
                    }
                }
            }
            if (suit.hasAbility(SuitAbility.LIFE_SUPPORT) && SuitHelper.isWearingFullSuit(player)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 45, 0, true, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 45, 0, true, false, false));
                player.removeStatusEffect(StatusEffects.POISON);
                player.removeStatusEffect(StatusEffects.WITHER);
            }
            if (suit.hasAbility(SuitAbility.THERMAL_OPTICS) && SuitHelper.isWearingHelmet(player)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 240, 0, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.COMBAT_AI)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 45, 1, true, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 45, 1, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.HYDRO_THRUSTERS) && player.isTouchingWater()) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 45, 1, true, false, false));
            }
            if (suit.hasAbility(SuitAbility.NANO_MEDBAY) && player.getHealth() < player.getMaxHealth() * 0.55f) {
                if (creative || reactor.canConsume(120)) {
                    player.heal(2.0f);
                    if (!creative) {
                        reactor = reactor.consume(120);
                        SuitHelper.setReactorData(player, reactor);
                    }
                    world.spawnParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.5, player.getZ(), 2, 0.3, 0.3, 0.3, 0.02);
                }
            }
            if (suit.hasAbility(SuitAbility.EMERGENCY_OVERDRIVE) && player.getHealth() < player.getMaxHealth() * 0.30f && !player.hasStatusEffect(StatusEffects.ABSORPTION)) {
                if (creative || reactor.canConsume(500)) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 240, 2, true, false, true));
                    if (!creative) {
                        reactor = reactor.consume(500);
                        SuitHelper.setReactorData(player, reactor);
                    }
                    SuitCombatHandler.broadcastVisual(world, SuitWeapon.EMP_PULSE, player.getEntityPos().add(0, 1, 0),
                        player.getEntityPos().add(0, 2, 0), reactor.getTier().getGlowColor(), 14);
                    player.sendMessage(Text.literal("J.A.R.V.I.S.: Emergency Overdrive Protocol Engaged!").formatted(Formatting.GOLD), true);
                }
            }
        }

        // Magnetic Item Tractor Beam
        if (suit.hasAbility(SuitAbility.MAGNETIC_TRACTOR) && time % 4 == 0) {
            Box magnetBox = Box.of(player.getEntityPos(), 18.0, 10.0, 18.0);
            for (var itemEntity : world.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, magnetBox, e -> e.isAlive() && !e.cannotPickup())) {
                Vec3d pull = player.getEntityPos().add(0, 0.7, 0).subtract(itemEntity.getEntityPos()).normalize().multiply(0.45);
                itemEntity.addVelocity(pull.x, pull.y, pull.z);
            }
        }

        // 5. Stealth Cloak
        if (suit.hasAbility(SuitAbility.STEALTH_CLOAK) && suit.stealthEnabled()) {
            if (time % 10 == 0) {
                if (!creative && !reactor.canConsume(20)) {
                    SuitHelper.setSuitData(player, suit.withStealth(false));
                } else {
                    if (!creative) {
                        reactor = reactor.consume(20);
                        SuitHelper.setReactorData(player, reactor);
                    }
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 30, 0, true, false, false));
                }
            }
        }

        // 6. Hard-Light Energy Shield idle shimmer
        if (suit.hasAbility(SuitAbility.ENERGY_SHIELD) && suit.shieldEnabled()) {
            if (time % 10 == 0) {
                int idleCost = (reactor.hasMod(ReactorMod.AEGIS_SHIELD_MATRIX) || suit.hasAbility(SuitAbility.AEGIS_DOME)) ? 5 : 10;
                if (!creative && !reactor.canConsume(idleCost)) {
                    SuitHelper.setSuitData(player, suit.withShield(false));
                } else {
                    if (!creative) {
                        reactor = reactor.consume(idleCost);
                        SuitHelper.setReactorData(player, reactor);
                    }
                    world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                        player.getX(), player.getY() + 1.0, player.getZ(), 4, 0.55, 0.7, 0.55, 0.01);
                }
            }
        }

        // Quantum Phase Blink (Sneak + Jump in air!)
        if (suit.hasAbility(SuitAbility.TELEPORT_BLINK) && player.isSneaking() && !player.isOnGround() && player.getVelocity().y > 0.2) {
            long ready = BLINK_COOLDOWNS.getOrDefault(player.getUuid(), 0L);
            if (time >= ready && (creative || reactor.canConsume(250))) {
                BLINK_COOLDOWNS.put(player.getUuid(), time + 40);
                Vec3d start = player.getEntityPos();
                Vec3d dest = start.add(player.getRotationVec(1.0f).normalize().multiply(10.0));
                if (world.getBlockState(net.minecraft.util.math.BlockPos.ofFloored(dest)).isAir()) {
                    if (!creative) {
                        reactor = reactor.consume(250);
                        SuitHelper.setReactorData(player, reactor);
                    }
                    SuitCombatHandler.broadcastVisual(world, SuitWeapon.REPULSOR, start.add(0, 1, 0), dest.add(0, 1, 0), 0x22D3EE, 8);
                    player.requestTeleport(dest.x, dest.y, dest.z);
                    world.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8f, 1.5f);
                }
            }
        }

        // 7b. Battle-Damage Visuals: damaged armor (<50% durability) emits live 3D sparks & smoke!
        if (time % 10 == 0) {
            EquipmentSlot[] dmgSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : dmgSlots) {
                ItemStack piece = player.getEquippedStack(slot);
                if (piece.getItem() instanceof ModularArmorItem && piece.getMaxDamage() > 0 && piece.getDamage() > piece.getMaxDamage() * 0.5) {
                    world.spawnParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 2, 0.25, 0.4, 0.25, 0.02);
                    world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 2, 0.3, 0.4, 0.3, 0.06);
                    break;
                }
            }
        }

        // 7. Nanotech Auto-Repair
        if ((suit.hasAbility(SuitAbility.NANO_REPAIR) || suit.hasAbility(SuitAbility.SELF_REPAIR_II)
            || suit.getAlloy() == SuitAlloy.NANOTECH || suit.getAlloy() == SuitAlloy.SYMBIOTE_ENDO) && time % 40 == 0) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack piece = player.getEquippedStack(slot);
                if (piece.getItem() instanceof ModularArmorItem && piece.isDamaged()) {
                    if (creative || reactor.canConsume(25)) {
                        piece.setDamage(Math.max(0, piece.getDamage() - 1));
                        if (!creative) {
                            reactor = reactor.consume(25);
                            SuitHelper.setReactorData(player, reactor);
                        }
                    }
                }
            }
        }
    }

    private static boolean onAllowDamage(LivingEntity entity, net.minecraft.entity.damage.DamageSource source, float amount) {
        if (!(entity instanceof ServerPlayerEntity player)) return true;
        SuitData suit = SuitHelper.getSuitData(player);
        ReactorData reactor = SuitHelper.getReactorData(player);
        if (suit == null || reactor == null) return true;

        ServerWorld world = (ServerWorld) player.getEntityWorld();

        // 1. Lightning Capacitor ("Power at 400% capacity!" — Avengers 2012)
        if (source.isOf(DamageTypes.LIGHTNING_BOLT) &&
            (suit.hasAbility(SuitAbility.LIGHTNING_ABSORB) || reactor.hasMod(ReactorMod.KINETIC_DYNAMO))) {
            ReactorData overcharged = reactor.addEnergy(reactor.getMaxEnergy(), true);
            SuitHelper.setReactorData(player, overcharged);
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Power overcharged! (" +
                String.format("%,d AE", overcharged.energy()) + ")").formatted(Formatting.AQUA), true);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(),
                40, 0.6, 0.9, 0.6, 0.2);
            return false;
        }

        // 2. Fall Damage Immunity + Hulkbuster / Kinetic Boots Ground Slam
        if (source.isOf(DamageTypes.FALL) && (SuitHelper.isWearingBoots(player) || reactor.hasMod(ReactorMod.GRAVITON_STABILIZER)) && reactor.energy() > 0) {
            if ((suit.hasAbility(SuitAbility.HULKBUSTER_SERVOS) || suit.hasAbility(SuitAbility.KINETIC_BOOTS)) && amount >= 3.0f) {
                world.spawnParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY(), player.getZ(), 8, 1.5, 0.2, 1.5, 0.1);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.9f, 0.8f);
                Box slam = Box.of(player.getEntityPos(), 8.0, 3.0, 8.0);
                for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, slam, e -> e != player && e.isAlive())) {
                    target.damage(world, world.getDamageSources().playerAttack(player), Math.min(20.0f, amount * 1.5f));
                    target.addVelocity(0, 0.65, 0);
                }
            }
            return false;
        }

        // 3. Kinetic Dynamo absorbs a portion of incoming hits as Arc Energy
        if (reactor.hasMod(ReactorMod.KINETIC_DYNAMO)) {
            int gained = Math.round(amount * 35);
            reactor = reactor.addEnergy(gained, false);
            SuitHelper.setReactorData(player, reactor);
        }

        // 4. Quantum Phase Shift (30% chance to phase through incoming attacks!)
        if (suit.hasAbility(SuitAbility.QUANTUM_PHASE) && world.random.nextFloat() < 0.30f) {
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.4, 0.7, 0.4, 0.15);
            return false;
        }

        // 5. Tesla Arc Deflector / Crimson Dynamo Tesla Matrix shocks melee attackers!
        if ((suit.hasAbility(SuitAbility.ARC_DEFLECTOR) || reactor.hasMod(ReactorMod.TESLA_MATRIX))
            && source.getAttacker() instanceof LivingEntity attacker && attacker != player) {
            attacker.damage(world, world.getDamageSources().magic(), 7.0f);
            SuitCombatHandler.broadcastVisual(world, SuitWeapon.ARC_WHIP_LASH, player.getEyePos(), attacker.getEyePos(), 0x38BDF8, 8);
        }

        // 6. Vibranium Kinetic Charge (Absorbs incoming damage to power Vibranium Wave, just like in the movies!)
        if (suit.hasWeapon(SuitWeapon.VIBRANIUM_WAVE) || suit.hasAbility(SuitAbility.VIBRANIUM_ABSORB)) {
            SuitCombatHandler.absorbVibraniumKinetic(player, amount);
        }
        // Passive Vibranium Kinetic Burst reflection
        if (suit.hasAbility(SuitAbility.VIBRANIUM_ABSORB) && amount >= 4.0f) {
            Box burst = Box.of(player.getEntityPos(), 10.0, 6.0, 10.0);
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, burst, t -> t != player && t.isAlive())) {
                e.damage(world, world.getDamageSources().magic(), amount * 0.5f);
            }
            SuitCombatHandler.broadcastVisual(world, SuitWeapon.EMP_PULSE, player.getEntityPos().add(0, 1, 0), player.getEntityPos().add(0, 2, 0), 0xA855F7, 10);
        }

        // 6b. Repulsor Projectile Deflector (75% chance to deflect incoming projectiles!)
        if (suit.hasAbility(SuitAbility.PROJECTILE_DEFLECTOR)
            && source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_PROJECTILE)
            && world.random.nextFloat() < 0.75f) {
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_SHIELD_BLOCK.value(), SoundCategory.PLAYERS, 0.8f, 1.8f);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.1, player.getZ(), 14, 0.5, 0.6, 0.5, 0.15);
            return false;
        }

        // Blast-Proof Lining: 100% immunity to all explosions!
        if (suit.hasAbility(SuitAbility.BLAST_IMMUNITY) && source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_EXPLOSION)) {
            return false;
        }

        // 6c. Concussive Blast Dampener (Reactor Mod: 50% chance to fully dampen explosions, fire, or projectiles)
        if (reactor.hasMod(ReactorMod.BLAST_DAMPENER)
            && (source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_EXPLOSION)
                || source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FIRE)
                || source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_PROJECTILE))
            && world.random.nextFloat() < 0.50f) {
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.5, 0.6, 0.5, 0.1);
            return false;
        }

        // 6d. Nanotech Auto-Barrier Core (Reactor Mod: absorbs heavy hits >= 30% max HP using Arc Energy!)
        if (reactor.hasMod(ReactorMod.NANO_BARRIER_CORE) && amount >= player.getMaxHealth() * 0.30f) {
            int barrierCost = 250;
            if (player.getAbilities().creativeMode || reactor.canConsume(barrierCost)) {
                if (!player.getAbilities().creativeMode) {
                    SuitHelper.setReactorData(player, reactor.consume(barrierCost));
                }
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_SHIELD_BLOCK.value(), SoundCategory.PLAYERS, 1.0f, 1.6f);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.6, 0.8, 0.6, 0.16);
                return false;
            }
        }

        // 7. Hard-Light Energy Shield blocks incoming damage using Arc Energy
        if (suit.hasAbility(SuitAbility.ENERGY_SHIELD) && suit.shieldEnabled()) {
            float mult = (reactor.hasMod(ReactorMod.AEGIS_SHIELD_MATRIX) || suit.hasAbility(SuitAbility.AEGIS_DOME)) ? 0.5f : 1.0f;
            int shieldCost = Math.max(20, Math.round(amount * 45 * mult));
            if (player.getAbilities().creativeMode || reactor.canConsume(shieldCost)) {
                if (!player.getAbilities().creativeMode) {
                    SuitHelper.setReactorData(player, reactor.consume(shieldCost));
                }
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_SHIELD_BLOCK.value(), SoundCategory.PLAYERS, 0.9f, 1.4f);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(),
                    18, 0.6, 0.7, 0.6, 0.12);
                return false;
            }
        }

        // 8. Phoenix Revive Protocol (Prevents lethal death once every 60s!)
        if (suit.hasAbility(SuitAbility.PHOENIX_PROTOCOL) && player.getHealth() - amount <= 0.5f) {
            long now = world.getTime();
            long ready = PHOENIX_COOLDOWNS.getOrDefault(player.getUuid(), 0L);
            if (now >= ready && (player.getAbilities().creativeMode || reactor.canConsume(2000))) {
                PHOENIX_COOLDOWNS.put(player.getUuid(), now + 1200);
                if (!player.getAbilities().creativeMode) {
                    SuitHelper.setReactorData(player, reactor.consume(2000));
                }
                player.setHealth(player.getMaxHealth() * 0.6f);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 200, 3));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 2));
                SuitCombatHandler.broadcastVisual(world, SuitWeapon.EMP_PULSE, player.getEntityPos().add(0, 1, 0),
                    player.getEntityPos().add(0, 2, 0), 0xF59E0B, 24);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.0f, 1.1f);
                player.sendMessage(Text.literal("J.A.R.V.I.S.: PHOENIX PROTOCOL ENGAGED! Lethal damage averted!").formatted(Formatting.GOLD), true);
                return false;
            }
        }

        // Battle-Damage Voice Warning on heavy hits!
        if (amount >= 6.0f && !player.getAbilities().creativeMode) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,
                new com.pachecows.ironcraft.network.JarvisVoicePayload("damage_warning"));
        }

        return true;
    }
}
