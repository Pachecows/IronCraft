package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.network.AttackVisualPayload;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.registry.ModSounds;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleEffect;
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
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SuitCombatHandler {
    private static final Map<UUID, Map<SuitWeapon, Long>> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Float> VIBRANIUM_KINETIC = new java.util.concurrent.ConcurrentHashMap<>();
    public static final float VIBRANIUM_THRESHOLD = 15.0f;
    public static final float VIBRANIUM_MAX_CHARGE = 60.0f;

    public static void absorbVibraniumKinetic(ServerPlayerEntity player, float amount) {
        if (amount <= 0.1f) return;
        float prev = VIBRANIUM_KINETIC.getOrDefault(player.getUuid(), 0.0f);
        float next = Math.min(VIBRANIUM_MAX_CHARGE, prev + amount);
        VIBRANIUM_KINETIC.put(player.getUuid(), next);
        if (player.getEntityWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.45, 0.6, 0.45, 0.05);
        }
        int pct = Math.min(400, Math.round((next / VIBRANIUM_THRESHOLD) * 100f));
        if (prev < VIBRANIUM_THRESHOLD && next >= VIBRANIUM_THRESHOLD) {
            player.sendMessage(Text.literal("J.A.R.V.I.S.: VIBRANIUM KINETIC WAVE CHARGED & READY! (" + pct + "%)").formatted(Formatting.LIGHT_PURPLE), true);
        } else {
            player.sendMessage(Text.literal(String.format("Vibranium Kinetic Charge: %d%% (%.0f / %.0f DMG)",
                pct, next, VIBRANIUM_THRESHOLD)).formatted(Formatting.LIGHT_PURPLE), true);
        }
    }
    private static final List<ActiveRocket> ACTIVE_ROCKETS = new ArrayList<>();

    private static class ActiveRocket {
        final ServerWorld world;
        final UUID ownerId;
        final SuitWeapon weapon;
        Vec3d pos;
        Vec3d vel;
        final double blastRadius;
        final float damage;
        final float explosionPower;
        int ticksAlive = 0;
        final int maxTicks = 28;

        ActiveRocket(ServerWorld world, UUID ownerId, SuitWeapon weapon, Vec3d start, Vec3d vel,
                     double blastRadius, float damage, float explosionPower) {
            this.world = world;
            this.ownerId = ownerId;
            this.weapon = weapon;
            this.pos = start;
            this.vel = vel;
            this.blastRadius = blastRadius;
            this.damage = damage;
            this.explosionPower = explosionPower;
        }
    }

    public static void selectWeapon(ServerPlayerEntity player, int index) {
        SuitData suit = SuitHelper.getSuitData(player);
        if (suit == null || suit.weaponIds().isEmpty()) return;
        SuitData updated = suit.withActiveWeaponIndex(index);
        SuitHelper.setSuitData(player, updated);
        SuitWeapon active = updated.getActiveWeapon();
        if (active != null) {
            player.sendMessage(Text.literal("Selected: " + active.getDisplayName()).formatted(Formatting.AQUA), true);
            player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 0.65f, 1.75f);
        }
    }

    public static void tickRockets(net.minecraft.server.MinecraftServer server) {
        if (ACTIVE_ROCKETS.isEmpty()) return;
        Iterator<ActiveRocket> it = ACTIVE_ROCKETS.iterator();
        while (it.hasNext()) {
            ActiveRocket r = it.next();
            r.ticksAlive++;
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(r.ownerId);

            // Subtle homing toward nearest living hostile near flight path
            Box seek = Box.of(r.pos.add(r.vel.multiply(3.0)), 8.0, 8.0, 8.0);
            List<LivingEntity> nearby = r.world.getEntitiesByClass(LivingEntity.class, seek,
                e -> e.isAlive() && (owner == null || e != owner));
            if (!nearby.isEmpty()) {
                Vec3d toTarget = nearby.get(0).getEyePos().subtract(r.pos).normalize();
                double speed = r.vel.length();
                r.vel = r.vel.normalize().lerp(toTarget, 0.14).normalize().multiply(speed);
            }

            Vec3d nextPos = r.pos.add(r.vel);
            // Smoke & flame exhaust trail behind the physical rocket
            r.world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, r.pos.x, r.pos.y, r.pos.z, 2, 0.06, 0.06, 0.06, 0.01);
            r.world.spawnParticles(ParticleTypes.FLAME, r.pos.x, r.pos.y, r.pos.z, 2, 0.04, 0.04, 0.04, 0.02);

            boolean hitBlock = !r.world.getBlockState(BlockPos.ofFloored(nextPos)).isAir();
            List<LivingEntity> directHits = r.world.getEntitiesByClass(LivingEntity.class, Box.of(nextPos, 1.8, 1.8, 1.8),
                e -> e.isAlive() && (owner == null || e != owner));

            r.pos = nextPos;
            if (hitBlock || !directHits.isEmpty() || r.ticksAlive >= r.maxTicks) {
                detonateRocket(r, owner);
                it.remove();
            }
        }
    }

    private static void detonateRocket(ActiveRocket r, ServerPlayerEntity owner) {
        Vec3d impact = r.pos;
        boolean heavy = r.weapon == SuitWeapon.TANK_BUSTER;
        if (r.explosionPower > 0f) {
            r.world.createExplosion(owner, impact.x, impact.y, impact.z, r.explosionPower, true, net.minecraft.world.World.ExplosionSourceType.TNT);
        } else {
            r.world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, impact.x, impact.y, impact.z, heavy ? 2 : 1, 0.6, 0.4, 0.6, 0);
            r.world.playSound(null, impact.x, impact.y, impact.z,
                SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.35f, heavy ? 0.62f : 0.92f);
        }
        // Layered realistic shockwave thunder + embers + rising smoke plume
        r.world.playSound(null, impact.x, impact.y, impact.z,
            SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.7f, heavy ? 1.15f : 1.55f);
        r.world.spawnParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, impact.x, impact.y + 0.6, impact.z, heavy ? 18 : 10, 1.2, 0.9, 1.2, 0.06);
        r.world.spawnParticles(ParticleTypes.LAVA, impact.x, impact.y + 0.5, impact.z, heavy ? 22 : 12, 1.0, 0.7, 1.0, 0.25);
        r.world.spawnParticles(ParticleTypes.FLAME, impact.x, impact.y + 0.4, impact.z, heavy ? 30 : 18, 1.4, 0.8, 1.4, 0.18);

        // Broadcast realistic multi-stage 3D explosion visual (start == end signals detonation!)
        broadcastVisual(r.world, r.weapon, impact, impact, heavy ? 0xFF3B30 : 0xFF6B00, heavy ? 34 : 26);

        Box blast = Box.of(impact, r.blastRadius, r.blastRadius, r.blastRadius);
        for (LivingEntity target : r.world.getEntitiesByClass(LivingEntity.class, blast, e -> e.isAlive() && (owner == null || e != owner))) {
            double dist = target.squaredDistanceTo(impact);
            float scaled = (float) Math.max(r.damage * 0.45, r.damage * (1.0 - Math.sqrt(dist) / r.blastRadius));
            target.damage(r.world, r.world.getDamageSources().explosion(owner, owner), scaled);
            target.setOnFireFor(4);
        }
    }

    public static void handleAction(ServerPlayerEntity player, int actionId) {
        if (actionId == 7) {
            summonNearestSuit(player);
            return;
        }
        SuitData suit = SuitHelper.getSuitData(player);
        ReactorData reactor = SuitHelper.getReactorData(player);
        if (suit == null) return;

        switch (actionId) {
            case 0 -> fireActiveWeapon(player, suit, reactor);
            case 1 -> {
                SuitData next = suit.cycleWeapon();
                SuitHelper.setSuitData(player, next);
                SuitWeapon active = next.getActiveWeapon();
                if (active != null) {
                    player.sendMessage(Text.literal("Weapon: " + active.getDisplayName()).formatted(Formatting.AQUA), true);
                    player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 0.6f, 1.7f);
                }
            }
            case 2 -> {
                if (!suit.hasAbility(SuitAbility.FLIGHT)) {
                    player.sendMessage(Text.literal("Flight Thrusters not installed on this suit!").formatted(Formatting.RED), true);
                    return;
                }
                if (reactor == null || reactor.energy() <= 0) {
                    player.sendMessage(Text.literal("No Arc Energy available for Flight!").formatted(Formatting.RED), true);
                    return;
                }
                boolean enabled = !suit.flightEnabled();
                SuitHelper.setSuitData(player, suit.withFlight(enabled));
                player.sendMessage(Text.literal("Flight Thrusters: " + (enabled ? "ONLINE" : "OFFLINE"))
                    .formatted(enabled ? Formatting.AQUA : Formatting.GRAY), true);
                ModSounds.playFlightToggle(player.getEntityWorld(), player.getX(), player.getY(), player.getZ(), enabled);
            }
            case 3 -> {
                if (!suit.hasAbility(SuitAbility.ENERGY_SHIELD)) {
                    player.sendMessage(Text.literal("Energy Shield module not installed!").formatted(Formatting.RED), true);
                    return;
                }
                boolean enabled = !suit.shieldEnabled();
                SuitHelper.setSuitData(player, suit.withShield(enabled));
                player.sendMessage(Text.literal("Hard-Light Energy Shield: " + (enabled ? "ACTIVE" : "OFF"))
                    .formatted(enabled ? Formatting.AQUA : Formatting.GRAY), true);
                ModSounds.playShieldToggle(player.getEntityWorld(), player.getX(), player.getY(), player.getZ(), enabled);
            }
            case 4 -> {
                if (player.isSneaking()) {
                    JarvisChatHandler.toggleWingmanSuit(player);
                    return;
                }
                if (!suit.hasAbility(SuitAbility.STEALTH_CLOAK)) {
                    player.sendMessage(Text.literal("Active Camouflage module not installed!").formatted(Formatting.RED), true);
                    return;
                }
                boolean enabled = !suit.stealthEnabled();
                SuitHelper.setSuitData(player, suit.withStealth(enabled));
                player.sendMessage(Text.literal("Active Camouflage: " + (enabled ? "ENGAGED" : "DISENGAGED"))
                    .formatted(enabled ? Formatting.LIGHT_PURPLE : Formatting.GRAY), true);
                player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.55f, enabled ? 1.85f : 0.9f);
            }
            case 5 -> {
                boolean enabled = !suit.blockDestruction();
                SuitHelper.setSuitData(player, suit.withBlockDestruction(enabled));
                player.sendMessage(Text.literal("Terrain Destruction: " + (enabled ? "ENABLED (CAUTION)" : "SAFE MODE"))
                    .formatted(enabled ? Formatting.RED : Formatting.GREEN), true);
                player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 0.7f, enabled ? 1.8f : 1.0f);
            }
            case 6 -> {
                if (player.isSneaking()) {
                    JarvisChatHandler.triggerVeronicaEmergencyPod(player);
                } else {
                    fireSuitUltimate(player, suit, reactor);
                }
            }
            case 8 -> fireContinuousWeapon(player, suit, reactor);
            case 9 -> {
                SuitData next = suit.cycleFlightMode();
                SuitHelper.setSuitData(player, next);
                String modeName = next.getFlightModeName();
                String voice = switch (Math.floorMod(next.flightMode(), 3)) {
                    case SuitData.FLIGHT_FAST -> "flight_fast";
                    case SuitData.FLIGHT_SUPERSONIC -> "flight_supersonic";
                    default -> "flight_normal";
                };
                ServerPlayNetworking.send(player, new com.pachecows.ironcraft.network.JarvisVoicePayload(voice));
                if (next.flightMode() == SuitData.FLIGHT_SUPERSONIC) {
                    ModSounds.playSonic(player.getEntityWorld(), player.getX(), player.getY(), player.getZ());
                } else {
                    ModSounds.playFlightToggle(player.getEntityWorld(), player.getX(), player.getY(), player.getZ(), true);
                }
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Flight Mode -> " + modeName).formatted(
                    next.flightMode() == SuitData.FLIGHT_SUPERSONIC ? Formatting.RED : Formatting.AQUA), true);
            }
        }
    }

    private static void fireContinuousWeapon(ServerPlayerEntity player, SuitData suit, ReactorData reactor) {
        SuitWeapon weapon = suit.getActiveWeapon();
        if (weapon == null || !weapon.isContinuous() || reactor == null) return;
        if (reactor.getTier().getTier() < weapon.getMinReactorTier() && !player.getAbilities().creativeMode) return;

        // Strictly enforce per-weapon cooldown — holding or pressing fire can NEVER bypass weapon cooldown!
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        long now = world.getTime();
        Map<SuitWeapon, Long> playerCds = COOLDOWNS.computeIfAbsent(player.getUuid(), k -> new EnumMap<>(SuitWeapon.class));
        long readyAt = playerCds.getOrDefault(weapon, 0L);
        if (now < readyAt) return;

        int tickCost = Math.max(18, Math.round(weapon.getEnergyCost() * 0.16f * suit.getAlloy().getEnergyCostMultiplier()
            * reactor.getWeaponEnergyMultiplier() * suit.getMasteryEnergyMultiplier()));
        if (!player.getAbilities().creativeMode && !reactor.canConsume(tickCost)) {
            player.sendMessage(Text.literal("Arc Energy depleted — continuous beam offline!").formatted(Formatting.RED), true);
            return;
        }
        if (!player.getAbilities().creativeMode) {
            SuitHelper.setReactorData(player, reactor.consume(tickCost));
        }

        SuitEngineering.Report eng = SuitEngineering.analyze(suit, reactor);
        float cdMult = (eng.hasSynergy(SuitEngineering.Synergy.BLEEDING_EDGE) ? 0.80f : 1.0f)
            * (reactor.hasMod(com.pachecows.ironcraft.reactor.ReactorMod.RAPID_CYCLER) ? 0.75f : 1.0f)
            * (suit.hasAbility(SuitAbility.OMEGA_PROTOCOL) ? 0.70f : 1.0f);
        int cdTicks = Math.max(2, Math.round(weapon.getCooldownTicks() * cdMult));
        playerCds.put(weapon, now + cdTicks);
        ServerPlayNetworking.send(player, new com.pachecows.ironcraft.network.WeaponCooldownPayload(weapon.ordinal(), cdTicks));

        float tickDamage = weapon.getBaseDamage() * 0.24f * reactor.getWeaponDamageMultiplier()
            * suit.getMasteryDamageMultiplier()
            * (suit.hasAbility(SuitAbility.GODBUSTER_OVERCLOCK) ? 1.40f : 1.0f);
        int glowColor = suit.customGlowRgb() >= 0 ? suit.getGlowColor() : reactor.getTier().getGlowColor();
        boolean destroyBlocks = suit.blockDestruction();

        switch (weapon) {
            case UNIBEAM -> {
                ModSounds.playUnibeam(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 46.0, 1.5, tickDamage, true, ParticleTypes.END_ROD, 0.7, true, false, destroyBlocks, glowColor, 6);
            }
            case WRIST_LASER -> {
                ModSounds.playLaser(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 28.0, 1.0, tickDamage, true, ParticleTypes.FLAME, 0.2, true, false, destroyBlocks, 0xFF2222, 5);
            }
            case CRYO_BEAM -> {
                ModSounds.playCryo(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 30.0, 1.1, tickDamage, false, ParticleTypes.SNOWFLAKE, 0.15, false, true, false, 0x7DD3FC, 5);
            }
            case FLAMETHROWER -> {
                ModSounds.playFlamethrower(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 14.0, 1.8, tickDamage, true, ParticleTypes.FLAME, 0.15, true, false, false, 0xFF6B00, 5);
            }
            case SHOULDER_MINIGUN -> {
                ModSounds.playMinigun(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 42.0, 0.75, tickDamage * 1.4f, false, ParticleTypes.CRIT, 0.25, false, false, false, 0xFBBF24, 4);
            }
            case ARC_WHIP_LASH -> {
                ModSounds.playArcWhip(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 18.0, 1.2, tickDamage, true, ParticleTypes.ELECTRIC_SPARK, -0.45, false, false, false, 0x38BDF8, 5);
            }
            case GRAVITY_BEAM -> {
                ModSounds.playGravityBeam(world, player.getX(), player.getY(), player.getZ());
                Vec3d start = player.getEyePos();
                Vec3d dir = player.getRotationVec(1.0f).normalize();
                Vec3d vortex = start.add(dir.multiply(15.0));
                broadcastVisual(world, SuitWeapon.GRAVITY_BEAM, start.add(dir.multiply(0.8)), vortex, 0xA855F7, 6);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(vortex, 10, 8, 10), t -> t != player && t.isAlive())) {
                    Vec3d pull = vortex.add(0, 1.5, 0).subtract(e.getEntityPos()).normalize().multiply(0.45);
                    e.setVelocity(pull);
                    e.damage(world, world.getDamageSources().magic(), tickDamage);
                }
            }
            case GAMMA_UNIBEAM -> {
                ModSounds.playGammaUnibeam(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 52.0, 2.0, tickDamage, true, ParticleTypes.END_ROD, 0.9, true, false, destroyBlocks, 0x22C55E, 6);
            }
            case PROTON_CANNON -> {
                ModSounds.playProtonCannon(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 64.0, 2.6, tickDamage, true, ParticleTypes.ELECTRIC_SPARK, 1.2, true, false, destroyBlocks, 0x38BDF8, 7);
            }
            case SHOCK_TASER -> {
                ModSounds.playArcWhip(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 24.0, 1.5, tickDamage, true, ParticleTypes.ELECTRIC_SPARK, 0.3, false, false, false, 0x38BDF8, 5);
            }
            case ACID_SPRAY -> {
                ModSounds.playCryo(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 18.0, 1.8, tickDamage, true, ParticleTypes.SNEEZE, 0.2, false, false, false, 0x84CC16, 5);
            }
            case THERMAL_LANCE -> {
                ModSounds.playLaser(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 40.0, 1.3, tickDamage, true, ParticleTypes.FLAME, 0.4, true, false, destroyBlocks, 0xFB923C, 6);
            }
            case DARK_MATTER_RAY -> {
                ModSounds.playGravityBeam(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 44.0, 1.6, tickDamage, true, ParticleTypes.SMOKE, 0.5, false, false, destroyBlocks, 0x7E22CE, 6);
            }
            case BIFROST_BEAM -> {
                ModSounds.playProtonCannon(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 58.0, 2.4, tickDamage, true, ParticleTypes.END_ROD, 1.0, true, false, destroyBlocks, 0xC084FC, 7);
            }
            default -> {}
        }
    }

    private static final Map<UUID, Long> ULTIMATE_COOLDOWNS = new HashMap<>();

    private static void summonNearestSuit(ServerPlayerEntity player) {
        if (!player.isSneaking() && NanotechSuitManager.tryToggleNanotechSuit(player)) {
            return;
        }
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        int range = com.pachecows.ironcraft.block.StarkGantryControllerBlock.getLinkRange();
        var stands = com.pachecows.ironcraft.block.StarkGantryControllerBlock.findLinkedStands(world, player.getBlockPos(), range);

        // Iron Man 3 Ally Protection Protocol: Sneak + H sends your custom suit as a Sentry Guardian to protect the ally you look at!
        if (player.isSneaking()) {
            Vec3d eye = player.getEyePos();
            Vec3d dir = player.getRotationVec(1.0f).normalize();
            var allies = world.getEntitiesByClass(LivingEntity.class, Box.of(eye.add(dir.multiply(10)), 22, 12, 22),
                e -> e != player && e.isAlive() && (e instanceof net.minecraft.entity.player.PlayerEntity || e instanceof net.minecraft.entity.passive.VillagerEntity));
            if (!allies.isEmpty()) {
                LivingEntity ally = allies.get(0);
                for (var stand : stands) {
                    if (stand.hasAnyArmor()) {
                        var sentry = com.pachecows.ironcraft.registry.ModEntities.SENTRY_SUIT.create(world, net.minecraft.entity.SpawnReason.MOB_SUMMONED);
                        if (sentry != null) {
                            net.minecraft.item.ItemStack[] pieces = new net.minecraft.item.ItemStack[4];
                            for (int i = 0; i < 4; i++) {
                                pieces[i] = stand.getPiece(i).copy();
                                stand.setPiece(i, net.minecraft.item.ItemStack.EMPTY);
                            }
                            sentry.refreshPositionAndAngles(ally.getX(), ally.getY() + 1.5, ally.getZ(), ally.getYaw(), 0f);
                            sentry.configure(ally.getUuid(), stand.getPos(), pieces);
                            world.spawnEntity(sentry);
                            ModSounds.playSuitDeploy(world, ally.getX(), ally.getY(), ally.getZ());
                            player.sendMessage(Text.literal("J.A.R.V.I.S.: Custom suit deployed to protect " + ally.getName().getString() + "!").formatted(Formatting.AQUA), true);
                            return;
                        }
                    }
                }
            }
        }

        if (!SuitHelper.getChestplate(player).isEmpty()) {
            player.sendMessage(Text.literal("J.A.R.V.I.S.: You are already wearing a suit! (Sneak+H near an ally to send a guard suit)").formatted(Formatting.YELLOW), true);
            return;
        }
        for (var stand : stands) {
            if (stand.hasAnyArmor()) {
                GantryAnimationManager.startSequence(player, stand.getPos(), true);
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Suit inbound from " + Math.round(Math.sqrt(stand.getPos().getSquaredDistance(player.getBlockPos()))) + "m!").formatted(Formatting.AQUA), true);
                return;
            }
        }
        player.sendMessage(Text.literal("J.A.R.V.I.S.: No occupied Stark Armor Stands within " + range + " blocks!").formatted(Formatting.RED), true);
    }

    private static void fireSuitUltimate(ServerPlayerEntity player, SuitData suit, ReactorData reactor) {
        if (reactor == null) return;
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        long now = world.getTime();
        long readyAt = ULTIMATE_COOLDOWNS.getOrDefault(player.getUuid(), 0L);
        if (now < readyAt) {
            long sec = (readyAt - now + 19) / 20;
            player.sendMessage(Text.literal("Suit Ultimate recharging (" + sec + "s)...").formatted(Formatting.GOLD), true);
            return;
        }
        int cost = 1800;
        if (!player.getAbilities().creativeMode && !reactor.canConsume(cost)) {
            player.sendMessage(Text.literal("Ultimate requires " + cost + " AE!").formatted(Formatting.RED), true);
            return;
        }
        if (!player.getAbilities().creativeMode) SuitHelper.setReactorData(player, reactor.consume(cost));
        ULTIMATE_COOLDOWNS.put(player.getUuid(), now + 400); // 20s cooldown
        ServerPlayNetworking.send(player, new com.pachecows.ironcraft.network.JarvisVoicePayload("ultimate"));

        int glow = suit.customGlowRgb() >= 0 ? suit.getGlowColor() : reactor.getTier().getGlowColor();
        Vec3d start = player.getEyePos();
        Vec3d dir = player.getRotationVec(1.0f).normalize();

        if (suit.getScale() == SuitScale.HULKBUSTER || suit.hasAbility(SuitAbility.HULKBUSTER_SERVOS)) {
            // HULKBUSTER ULTIMATE: Seismic Jackhammer Shockwave ("Go to sleep!")
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 240, 4));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 240, 2));
            broadcastVisual(world, SuitWeapon.TANK_BUSTER, player.getEntityPos(), player.getEntityPos(), 0xF59E0B, 30);
            ModSounds.playOrbitalStrike(world, player.getX(), player.getY(), player.getZ());
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(player.getEntityPos(), 20, 10, 20), t -> t != player && t.isAlive())) {
                e.damage(world, world.getDamageSources().playerAttack(player), 30.0f);
                e.addVelocity(0, 1.1, 0);
            }
            player.sendMessage(Text.literal("ULTIMATE: HULKBUSTER SEISMIC SLAM!").formatted(Formatting.GOLD), true);
        } else if (suit.hasWeapon(SuitWeapon.SHOULDER_MINIGUN)) {
            // WAR MACHINE ULTIMATE: 6-Missile Full Salvo Barrage!
            for (int i = -2; i <= 3; i++) {
                Vec3d right = dir.crossProduct(new Vec3d(0, 1, 0)).normalize();
                Vec3d offsetDir = dir.add(right.multiply(i * 0.08)).add(0, 0.04, 0).normalize();
                Vec3d launch = start.add(offsetDir.multiply(1.0));
                ACTIVE_ROCKETS.add(new ActiveRocket(world, player.getUuid(), SuitWeapon.MICRO_MISSILES, launch, offsetDir.multiply(1.9), 7.0, 18.0f, suit.blockDestruction() ? 2.0f : 0f));
                broadcastVisual(world, SuitWeapon.MICRO_MISSILES, launch, launch.add(offsetDir.multiply(36)), 0xFF6B00, 18);
            }
            ModSounds.playMissile(world, player.getX(), player.getY(), player.getZ());
            player.sendMessage(Text.literal("ULTIMATE: WAR MACHINE FULL SALVO BARRAGE!").formatted(Formatting.GOLD), true);
        } else if (suit.getAlloy() == SuitAlloy.URU_ENCHANTED) {
            // IRON DESTROYER URU ULTIMATE: Triple Bifrost Orbital Strike!
            Vec3d center = start.add(dir.multiply(28.0));
            for (int i = 0; i < 3; i++) {
                double a = i * (Math.PI * 2.0 / 3.0);
                Vec3d p = center.add(Math.cos(a) * 6.0, 0, Math.sin(a) * 6.0);
                broadcastVisual(world, SuitWeapon.ORBITAL_STRIKE, p.add(0, 72, 0), p, 0xC084FC, 34);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(p, 12, 16, 12), t -> t != player && t.isAlive())) {
                    e.damage(world, world.getDamageSources().explosion(player, player), 38.0f);
                }
            }
            ModSounds.playOrbitalStrike(world, center.x, center.y, center.z);
            player.sendMessage(Text.literal("ULTIMATE: ASGARDIAN BIFROST ORBITAL BARRAGE!").formatted(Formatting.LIGHT_PURPLE), true);
        } else if (suit.getAlloy() == SuitAlloy.STEALTH_POLYMER) {
            // STEALTH ULTIMATE: EMP Blackout Dome!
            broadcastVisual(world, SuitWeapon.EMP_PULSE, player.getEntityPos().add(0, 1, 0), player.getEntityPos().add(0, 2, 0), 0x00F5FF, 28);
            ModSounds.playEmp(world, player.getX(), player.getY(), player.getZ());
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 240, 0));
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(player.getEntityPos(), 32, 16, 32), t -> t != player && t.isAlive())) {
                e.damage(world, world.getDamageSources().magic(), 18.0f);
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 160, 0));
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 160, 4));
            }
            player.sendMessage(Text.literal("ULTIMATE: STEALTH EMP BLACKOUT!").formatted(Formatting.AQUA), true);
        } else {
            // MARK LXXXV / CLASSIC ULTIMATE: Endgame Nano-Refocuser Supercharged Lightning Unibeam!
            ModSounds.playUnibeam(world, player.getX(), player.getY(), player.getZ());
            fireBeam(world, player, SuitWeapon.UNIBEAM, 54.0, 2.5, 45.0f, true, ParticleTypes.ELECTRIC_SPARK, 3.0, true, false, suit.blockDestruction(), glow, 28);
            player.sendMessage(Text.literal("ULTIMATE: MAXIMUM OVERDRIVE UNIBEAM!").formatted(Formatting.AQUA), true);
        }
    }

    private static void fireActiveWeapon(ServerPlayerEntity player, SuitData suit, ReactorData reactor) {
        SuitWeapon weapon = suit.getActiveWeapon();
        if (weapon == null) {
            player.sendMessage(Text.literal("No weapons installed on this suit!").formatted(Formatting.RED), true);
            return;
        }
        if (reactor == null) {
            player.sendMessage(Text.literal("No Arc Reactor installed!").formatted(Formatting.RED), true);
            return;
        }

        ServerWorld world = (ServerWorld) player.getEntityWorld();
        long now = world.getTime();
        Map<SuitWeapon, Long> playerCds = COOLDOWNS.computeIfAbsent(player.getUuid(), k -> new EnumMap<>(SuitWeapon.class));
        long readyAt = playerCds.getOrDefault(weapon, 0L);
        if (now < readyAt) return;

        SuitEngineering.Report eng = SuitEngineering.analyze(suit, reactor);
        int cost = Math.round(weapon.getEnergyCost() * suit.getAlloy().getEnergyCostMultiplier()
            * reactor.getWeaponEnergyMultiplier() * suit.getMasteryEnergyMultiplier()
            * SuitAiManager.getEnergyMultiplier(player.getUuid())
            * (eng.isOverloaded() ? 1.15f : 1.0f));
        if (!player.getAbilities().creativeMode && !reactor.canConsume(cost)) {
            player.sendMessage(Text.literal("Insufficient Arc Energy (" + cost + " AE required)!").formatted(Formatting.RED), true);
            return;
        }

        if (!player.getAbilities().creativeMode) {
            SuitHelper.setReactorData(player, reactor.consume(cost));
        }
        float cdMult = (eng.hasSynergy(SuitEngineering.Synergy.BLEEDING_EDGE) ? 0.80f : 1.0f)
            * (reactor.hasMod(com.pachecows.ironcraft.reactor.ReactorMod.RAPID_CYCLER) ? 0.75f : 1.0f)
            * (suit.hasAbility(SuitAbility.OMEGA_PROTOCOL) ? 0.70f : 1.0f);
        int cdTicks = Math.max(2, Math.round(weapon.getCooldownTicks() * cdMult));
        playerCds.put(weapon, now + cdTicks);
        ServerPlayNetworking.send(player, new com.pachecows.ironcraft.network.WeaponCooldownPayload(weapon.ordinal(), cdTicks));

        if (suit.hasAbility(SuitAbility.VAMPIRIC_NANITES)) {
            player.heal(1.0f);
            SuitHelper.setReactorData(player, reactor.addEnergy(80, false));
        }

        // Grant Suit Combat Mastery XP & announce level-up!
        int prevLvl = suit.getMasteryLevel();
        SuitData leveled = suit.withAddedXp(6);
        SuitHelper.setSuitData(player, leveled);
        if (leveled.getMasteryLevel() > prevLvl) {
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.9f, 1.3f);
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Suit Mastery Upgraded to Mk." + leveled.getMasteryRoman()
                + " (+" + Math.round((leveled.getMasteryDamageMultiplier() - 1f) * 100) + "% Weapon Power)!").formatted(Formatting.GOLD), true);
        }

        float synMult = 1.0f;
        if (eng.hasSynergy(SuitEngineering.Synergy.ARC_OVERLOAD) && (weapon == SuitWeapon.ARC_WHIP_LASH || weapon == SuitWeapon.EMP_PULSE)) synMult *= 1.25f;
        if (eng.hasSynergy(SuitEngineering.Synergy.PYRO_VANGUARD) && weapon == SuitWeapon.FLAMETHROWER) synMult *= 1.30f;
        if (eng.hasSynergy(SuitEngineering.Synergy.GHOST_PROTOCOL) && suit.stealthEnabled()) {
            synMult *= 2.0f;
            player.sendMessage(Text.literal("GHOST PROTOCOL: 2.0x AMBUSH CRIT!").formatted(Formatting.LIGHT_PURPLE), true);
        }
        if (eng.hasSynergy(SuitEngineering.Synergy.BLEEDING_EDGE) && weapon == SuitWeapon.ENERGY_BLADE) player.heal(2.0f);
        if (eng.hasSynergy(SuitEngineering.Synergy.COSMIC_GODBUSTER) && (weapon == SuitWeapon.PROTON_CANNON || weapon == SuitWeapon.ORBITAL_STRIKE)) synMult *= 1.30f;

        boolean isCrit = suit.hasAbility(SuitAbility.CRIT_TARGETING) && world.random.nextFloat() < 0.25f;
        if (isCrit) {
            synMult *= 1.75f;
            player.sendMessage(Text.literal("WEAK-POINT CRIT! (1.75x)").formatted(Formatting.GOLD), true);
        }
        if (suit.hasAbility(SuitAbility.OMEGA_PROTOCOL)) synMult *= 1.50f;

        float damage = weapon.getBaseDamage() * reactor.getWeaponDamageMultiplier()
            * leveled.getMasteryDamageMultiplier()
            * SuitAiManager.getDamageMultiplier(player.getUuid())
            * (weapon == SuitWeapon.ORBITAL_STRIKE ? SuitAiManager.getOrbitalMultiplier(player.getUuid()) : 1.0f)
            * (suit.hasAbility(SuitAbility.GODBUSTER_OVERCLOCK) ? 1.40f : 1.0f)
            * synMult;
        int glowColor = suit.customGlowRgb() >= 0 ? suit.getGlowColor() : reactor.getTier().getGlowColor();
        boolean destroyBlocks = suit.blockDestruction();

        switch (weapon) {
            case REPULSOR -> {
                ModSounds.playRepulsor(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 38.0, 0.95, damage, false, ParticleTypes.ELECTRIC_SPARK, 1.4, false, false, false, glowColor, 8);
            }
            case UNIBEAM -> {
                ModSounds.playUnibeam(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 46.0, 1.7, damage, true, ParticleTypes.END_ROD, 2.3, true, false, destroyBlocks, glowColor, 20);
            }
            case MICRO_MISSILES -> fireRocket(world, player, weapon, 34.0, 6.5, damage, 0xFF6B00, 16, destroyBlocks ? 2.2f : 0f);
            case WRIST_LASER -> fireWristLaser(world, player, damage, destroyBlocks);
            case ENERGY_BLADE -> fireEnergyBlade(world, player, damage, glowColor);
            case EMP_PULSE -> fireEmpPulse(world, player, damage, glowColor);
            case CRYO_BEAM -> {
                ModSounds.playCryo(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 30.0, 1.1, damage, false, ParticleTypes.SNOWFLAKE, 0.4, false, true, false, 0x7DD3FC, 12);
            }
            case SONIC_DISRUPTOR -> fireSonicDisruptor(world, player, damage, glowColor);
            case PLASMA_CANNON -> firePlasmaCannon(world, player, damage, glowColor, destroyBlocks);
            case SHOULDER_MINIGUN -> {
                ModSounds.playMinigun(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 42.0, 0.75, damage, false, ParticleTypes.CRIT, 0.45, false, false, false, 0xFBBF24, 5);
            }
            case TANK_BUSTER -> {
                ModSounds.playTankBuster(world, player.getX(), player.getY(), player.getZ());
                fireRocket(world, player, weapon, 44.0, 9.5, damage, 0xFF3B30, 22, destroyBlocks ? 4.2f : 0f);
            }
            case ORBITAL_STRIKE -> fireOrbitalStrike(world, player, damage, glowColor, destroyBlocks);
            case ARC_WHIP_LASH -> {
                ModSounds.playArcWhip(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 18.0, 1.4, damage, true, ParticleTypes.ELECTRIC_SPARK, -1.2, false, false, false, 0x38BDF8, 12);
            }
            case TEN_RINGS_BEAM -> {
                ModSounds.playTenRings(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 42.0, 2.0, damage, true, ParticleTypes.END_ROD, 2.0, true, true, destroyBlocks, 0xC084FC, 20);
            }
            case FLAMETHROWER -> {
                ModSounds.playFlamethrower(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 14.0, 2.0, damage, true, ParticleTypes.FLAME, 0.35, true, false, false, 0xFF6B00, 10);
            }
            case REPULSOR_SHOTGUN -> {
                ModSounds.playRepulsorShotgun(world, player.getX(), player.getY(), player.getZ());
                Vec3d start = player.getEyePos().add(0, -0.18, 0);
                Vec3d dir = player.getRotationVec(1.0f).normalize();
                Vec3d right = dir.crossProduct(new Vec3d(0, 1, 0)).normalize();
                for (int i = -2; i <= 2; i++) {
                    Vec3d spread = dir.add(right.multiply(i * 0.12)).add(0, (Math.abs(i) == 1 ? 0.04 : -0.02), 0).normalize();
                    Vec3d end = start.add(spread.multiply(22.0));
                    broadcastVisual(world, SuitWeapon.REPULSOR_SHOTGUN, start.add(spread.multiply(0.7)), end, glowColor, 8);
                }
                fireBeam(world, player, weapon, 22.0, 2.4, damage, true, ParticleTypes.ELECTRIC_SPARK, 2.2, false, false, false, glowColor, 8);
            }
            case CLUSTER_BOMB -> {
                ModSounds.playClusterBomb(world, player.getX(), player.getY(), player.getZ());
                Vec3d start = player.getEyePos();
                Vec3d dir = player.getRotationVec(1.0f).normalize();
                Vec3d right = dir.crossProduct(new Vec3d(0, 1, 0)).normalize();
                for (int i = -1; i <= 2; i++) {
                    Vec3d spread = dir.add(right.multiply((i - 0.5) * 0.14)).add(0, 0.08, 0).normalize();
                    Vec3d launch = start.add(spread.multiply(0.9));
                    ACTIVE_ROCKETS.add(new ActiveRocket(world, player.getUuid(), SuitWeapon.MICRO_MISSILES,
                        launch, spread.multiply(1.75), 6.5, damage, destroyBlocks ? 2.2f : 0f));
                    broadcastVisual(world, SuitWeapon.CLUSTER_BOMB, launch, launch.add(spread.multiply(32.0)), 0xF97316, 16);
                }
            }
            case GRAVITY_BEAM -> {
                ModSounds.playGravityBeam(world, player.getX(), player.getY(), player.getZ());
                Vec3d start = player.getEyePos();
                Vec3d dir = player.getRotationVec(1.0f).normalize();
                Vec3d vortex = start.add(dir.multiply(16.0));
                broadcastVisual(world, SuitWeapon.GRAVITY_BEAM, start.add(dir.multiply(0.8)), vortex, 0xA855F7, 22);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(vortex, 14, 10, 14), t -> t != player && t.isAlive())) {
                    Vec3d pull = vortex.add(0, 2.5, 0).subtract(e.getEntityPos()).normalize().multiply(1.1);
                    e.setVelocity(pull);
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 40, 1));
                    e.damage(world, world.getDamageSources().magic(), damage);
                }
            }
            case GAMMA_UNIBEAM -> {
                ModSounds.playGammaUnibeam(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 52.0, 2.2, damage, true, ParticleTypes.END_ROD, 2.6, true, false, destroyBlocks, 0x22C55E, 24);
            }
            case PROTON_CANNON -> {
                ModSounds.playProtonCannon(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 64.0, 3.0, damage, true, ParticleTypes.ELECTRIC_SPARK, 3.2, true, false, destroyBlocks, 0x38BDF8, 30);
            }
            case MICRO_DARTS -> {
                ModSounds.playMinigun(world, player.getX(), player.getY(), player.getZ());
                Vec3d start = player.getEyePos();
                int hits = 0;
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(start, 40, 24, 40), t -> t != player && t.isAlive() && t instanceof net.minecraft.entity.mob.HostileEntity)) {
                    if (hits++ >= 6) break;
                    broadcastVisual(world, SuitWeapon.MICRO_DARTS, start, e.getEyePos(), 0xFACC15, 7);
                    e.damage(world, world.getDamageSources().playerAttack(player), damage);
                }
            }
            case SONIC_CANNON -> fireSonicDisruptor(world, player, damage * 1.2f, 0xA855F7);
            case SHOCK_TASER -> {
                ModSounds.playArcWhip(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 24.0, 1.8, damage, true, ParticleTypes.ELECTRIC_SPARK, 0.8, false, false, false, 0x38BDF8, 10);
            }
            case ACID_SPRAY -> {
                ModSounds.playCryo(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 18.0, 2.2, damage, true, ParticleTypes.SNEEZE, 0.4, false, false, false, 0x84CC16, 12);
                Vec3d aim = player.getEyePos().add(player.getRotationVec(1.0f).multiply(9.0));
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(aim, 12, 8, 12), t -> t != player && t.isAlive())) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 120, 1));
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1));
                }
            }
            case HOMING_SWARM -> {
                ModSounds.playClusterBomb(world, player.getX(), player.getY(), player.getZ());
                Vec3d start = player.getEyePos();
                Vec3d dir = player.getRotationVec(1.0f).normalize();
                Vec3d right = dir.crossProduct(new Vec3d(0, 1, 0)).normalize();
                for (int i = -2; i <= 3; i++) {
                    Vec3d spread = dir.add(right.multiply((i - 0.5) * 0.11)).add(0, 0.1, 0).normalize();
                    Vec3d launch = start.add(spread.multiply(0.9));
                    ACTIVE_ROCKETS.add(new ActiveRocket(world, player.getUuid(), SuitWeapon.MICRO_MISSILES,
                        launch, spread.multiply(1.85), 6.5, damage, destroyBlocks ? 2.0f : 0f));
                    broadcastVisual(world, SuitWeapon.HOMING_SWARM, launch, launch.add(spread.multiply(34.0)), 0xF97316, 16);
                }
            }
            case THERMAL_LANCE -> {
                ModSounds.playLaser(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 40.0, 1.5, damage, true, ParticleTypes.FLAME, 1.0, true, false, destroyBlocks, 0xFB923C, 14);
            }
            case VIBRANIUM_WAVE -> {
                float stored = VIBRANIUM_KINETIC.getOrDefault(player.getUuid(), 0.0f);
                if (stored < VIBRANIUM_THRESHOLD) {
                    world.spawnParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.0, player.getZ(), 8, 0.4, 0.5, 0.4, 0.04);
                    player.sendMessage(Text.literal(String.format(
                        "J.A.R.V.I.S.: Vibranium Kinetic Charge too low (%.0f / %.0f DMG absorbed)! Take damage first to charge!",
                        stored, VIBRANIUM_THRESHOLD)).formatted(Formatting.LIGHT_PURPLE), true);
                    break;
                }
                VIBRANIUM_KINETIC.put(player.getUuid(), 0.0f);
                float mult = Math.min(4.0f, stored / VIBRANIUM_THRESHOLD);
                float kineticDamage = damage * mult;
                double radius = Math.min(36.0, 20.0 + mult * 4.0);
                ModSounds.playEmp(world, player.getX(), player.getY(), player.getZ());
                broadcastVisual(world, SuitWeapon.VIBRANIUM_WAVE, player.getEntityPos().add(0, 1, 0), player.getEntityPos().add(0, 2, 0), 0xA855F7, 20);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(player.getEntityPos(), radius, 12, radius), t -> t != player && t.isAlive())) {
                    Vec3d push = e.getEntityPos().subtract(player.getEntityPos()).normalize().multiply(1.4 + mult * 0.45).add(0, 0.75 + mult * 0.15, 0);
                    e.setVelocity(push);
                    e.damage(world, world.getDamageSources().magic(), kineticDamage);
                }
                player.sendMessage(Text.literal(String.format(
                    "J.A.R.V.I.S.: VIBRANIUM KINETIC DISCHARGE! (%.0f DMG absorbed -> %.1fx Blast!)",
                    stored, mult)).formatted(Formatting.LIGHT_PURPLE), true);
            }
            case NANO_HAMMER -> {
                ModSounds.playTankBuster(world, player.getX(), player.getY(), player.getZ());
                Vec3d hitPos = player.getEyePos().add(player.getRotationVec(1.0f).multiply(3.5));
                broadcastVisual(world, SuitWeapon.NANO_HAMMER, hitPos, hitPos, 0xF59E0B, 16);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(hitPos, 10, 6, 10), t -> t != player && t.isAlive())) {
                    e.damage(world, world.getDamageSources().playerAttack(player), damage);
                    e.addVelocity(0, 0.9, 0);
                }
            }
            case NANO_SHIELD_BASH -> {
                ModSounds.playSonic(world, player.getX(), player.getY(), player.getZ());
                Vec3d dash = player.getRotationVec(1.0f).normalize().multiply(2.1);
                player.setVelocity(dash);
                player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket(player));
                broadcastVisual(world, SuitWeapon.NANO_SHIELD_BASH, player.getEyePos(), player.getEyePos().add(dash.multiply(4.0)), 0x22D3EE, 12);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(player.getEntityPos().add(dash.multiply(2.5)), 10, 6, 10), t -> t != player && t.isAlive())) {
                    e.damage(world, world.getDamageSources().playerAttack(player), damage);
                    e.addVelocity(dash.x, 0.8, dash.z);
                }
            }
            case FREEZE_NOVA -> {
                ModSounds.playCryo(world, player.getX(), player.getY(), player.getZ());
                broadcastVisual(world, SuitWeapon.FREEZE_NOVA, player.getEntityPos().add(0, 1, 0), player.getEntityPos().add(0, 2, 0), 0x7DD3FC, 20);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(player.getEntityPos(), 24, 12, 24), t -> t != player && t.isAlive())) {
                    e.setFrozenTicks(260);
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 140, 4));
                    e.damage(world, world.getDamageSources().freeze(), damage);
                }
            }
            case DARK_MATTER_RAY -> {
                ModSounds.playGravityBeam(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 44.0, 1.8, damage, true, ParticleTypes.SMOKE, 1.2, false, false, destroyBlocks, 0x7E22CE, 18);
                Vec3d aim = player.getEyePos().add(player.getRotationVec(1.0f).multiply(14.0));
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(aim, 14, 10, 14), t -> t != player && t.isAlive())) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 120, 2));
                }
            }
            case PHOTON_CANNON -> {
                ModSounds.playPlasmaCannon(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 54.0, 1.8, damage, true, ParticleTypes.END_ROD, 1.8, true, false, destroyBlocks, 0xFDE047, 16);
            }
            case EMP_MISSILE -> {
                ModSounds.playTankBuster(world, player.getX(), player.getY(), player.getZ());
                fireRocket(world, player, SuitWeapon.TANK_BUSTER, 44.0, 11.0, damage, 0x38BDF8, 22, destroyBlocks ? 3.5f : 0f);
            }
            case NANITE_SWARM -> {
                ModSounds.playEmp(world, player.getX(), player.getY(), player.getZ());
                broadcastVisual(world, SuitWeapon.NANITE_SWARM, player.getEntityPos().add(0, 1, 0), player.getEntityPos().add(0, 2, 0), 0x10B981, 24);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(player.getEntityPos(), 32, 16, 32), t -> t != player && t.isAlive() && t instanceof net.minecraft.entity.mob.HostileEntity)) {
                    e.damage(world, world.getDamageSources().magic(), damage);
                }
            }
            case BIFROST_BEAM -> {
                ModSounds.playProtonCannon(world, player.getX(), player.getY(), player.getZ());
                fireBeam(world, player, weapon, 60.0, 2.8, damage, true, ParticleTypes.END_ROD, 2.8, true, false, destroyBlocks, 0xC084FC, 26);
            }
            case ANTIMATTER_NOVA -> {
                ModSounds.playOrbitalStrike(world, player.getX(), player.getY(), player.getZ());
                Vec3d c = player.getEyePos().add(player.getRotationVec(1.0f).multiply(14.0));
                broadcastVisual(world, SuitWeapon.ANTIMATTER_NOVA, c, c, 0xFACC15, 32);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(c, 32, 20, 32), t -> t != player && t.isAlive())) {
                    e.damage(world, world.getDamageSources().magic(), damage);
                }
            }
        }
    }

    public static void broadcastVisual(ServerWorld world, SuitWeapon weapon, Vec3d start, Vec3d end, int color, int durationTicks) {
        AttackVisualPayload pkt = new AttackVisualPayload(
            weapon.ordinal(), start.x, start.y, start.z, end.x, end.y, end.z, color, durationTicks
        );
        for (ServerPlayerEntity other : world.getPlayers()) {
            if (other.squaredDistanceTo(start) <= 112.0 * 112.0 || other.squaredDistanceTo(end) <= 112.0 * 112.0) {
                ServerPlayNetworking.send(other, pkt);
            }
        }
    }

    private static void fireBeam(ServerWorld world, ServerPlayerEntity player, SuitWeapon weapon, double range, double radius,
                                 float damage, boolean piercing, ParticleEffect particle, double knockback,
                                 boolean ignite, boolean freeze, boolean destroyBlocks, int color, int visualTicks) {
        Vec3d start = player.getEyePos().add(0, weapon == SuitWeapon.UNIBEAM ? -0.35 : -0.18, 0);
        Vec3d dir = player.getRotationVec(1.0f).normalize();
        Vec3d beamStart = start.add(dir.multiply(0.65));
        Vec3d beamEnd = start.add(dir.multiply(range));

        for (double d = 1.2; d <= range; d += 0.75) {
            Vec3d pos = start.add(dir.multiply(d));
            if (((int) d) % 3 == 0) {
                world.spawnParticles(particle, pos.x, pos.y, pos.z, 1, 0.05, 0.05, 0.05, 0.01);
            }

            BlockPos bp = BlockPos.ofFloored(pos);
            if (!world.getBlockState(bp).isAir()) {
                world.spawnParticles(ParticleTypes.EXPLOSION, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
                if (destroyBlocks) {
                    world.createExplosion(player, pos.x, pos.y, pos.z, 2.2f, true, net.minecraft.world.World.ExplosionSourceType.TNT);
                }
                beamEnd = pos;
                break;
            }

            Box box = Box.of(pos, radius, radius, radius);
            List<LivingEntity> hits = world.getEntitiesByClass(LivingEntity.class, box, e -> e != player && e.isAlive());
            if (!hits.isEmpty()) {
                for (LivingEntity target : hits) {
                    target.damage(world, world.getDamageSources().playerAttack(player), damage);
                    target.addVelocity(dir.x * knockback, 0.25, dir.z * knockback);
                    if (ignite) target.setOnFireFor(5);
                    if (freeze) {
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 4));
                        target.setFrozenTicks(260);
                    }
                }
                if (!piercing) {
                    beamEnd = pos;
                    break;
                }
            }
        }
        broadcastVisual(world, weapon, beamStart, beamEnd, color, visualTicks);
    }

    private static void fireRocket(ServerWorld world, ServerPlayerEntity player, SuitWeapon weapon,
                                   double range, double blastRadius, float damage, int color, int visualTicks, float explosionPower) {
        Vec3d start = player.getEyePos().add(0, 0.25, 0);
        Vec3d dir = player.getRotationVec(1.0f).normalize();
        ModSounds.playMissile(world, player.getX(), player.getY(), player.getZ());

        double speed = weapon == SuitWeapon.TANK_BUSTER ? 2.15 : 1.85;
        Vec3d launchPos = start.add(dir.multiply(0.8));
        ACTIVE_ROCKETS.add(new ActiveRocket(world, player.getUuid(), weapon, launchPos, dir.multiply(speed),
            blastRadius, damage, explosionPower));

        // Pre-compute approximate flight path end for smooth client-side 3D rocket body rendering (zero beam!)
        Vec3d visualEnd = launchPos.add(dir.multiply(speed * 22.0));
        int flightTicks = 22;
        for (int t = 1; t <= 28; t++) {
            Vec3d p = launchPos.add(dir.multiply(speed * t));
            if (!world.getBlockState(BlockPos.ofFloored(p)).isAir() ||
                !world.getEntitiesByClass(LivingEntity.class, Box.of(p, 1.8, 1.8, 1.8), e -> e != player && e.isAlive()).isEmpty()) {
                visualEnd = p;
                flightTicks = Math.max(2, t);
                break;
            }
        }
        broadcastVisual(world, weapon, launchPos, visualEnd, color, flightTicks);
    }

    private static void firePlasmaCannon(ServerWorld world, ServerPlayerEntity player, float damage, int color, boolean destroyBlocks) {
        Vec3d start = player.getEyePos().add(0, -0.25, 0);
        Vec3d dir = player.getRotationVec(1.0f).normalize();
        ModSounds.playPlasmaCannon(world, player.getX(), player.getY(), player.getZ());

        Vec3d impact = start.add(dir.multiply(40.0));
        for (double d = 1.5; d <= 40.0; d += 0.8) {
            Vec3d pos = start.add(dir.multiply(d));
            if (!world.getBlockState(BlockPos.ofFloored(pos)).isAir()) {
                impact = pos;
                break;
            }
            List<LivingEntity> hits = world.getEntitiesByClass(LivingEntity.class, Box.of(pos, 1.8, 1.8, 1.8),
                e -> e != player && e.isAlive());
            if (!hits.isEmpty()) {
                impact = pos;
                break;
            }
        }

        broadcastVisual(world, SuitWeapon.PLASMA_CANNON, start.add(dir.multiply(0.7)), impact, color, 18);
        if (destroyBlocks) {
            world.createExplosion(player, impact.x, impact.y, impact.z, 3.2f, true, net.minecraft.world.World.ExplosionSourceType.TNT);
        }
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, impact.x, impact.y, impact.z, 35, 1.8, 1.8, 1.8, 0.2);

        Box blast = Box.of(impact, 8.0, 8.0, 8.0);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, blast, e -> e != player && e.isAlive())) {
            target.damage(world, world.getDamageSources().playerAttack(player), damage);
            target.addVelocity(dir.x * 1.6, 0.45, dir.z * 1.6);
            target.setOnFireFor(5);
        }
    }

    private static void fireOrbitalStrike(ServerWorld world, ServerPlayerEntity player, float damage, int color, boolean destroyBlocks) {
        if (!VeronicaSatelliteManager.isLaunched()) {
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Veronica Satellite is NOT in orbit! Launch her from a Veronica Launch Pad first.").formatted(Formatting.RED), true);
            return;
        }
        Vec3d start = player.getEyePos();
        Vec3d dir = player.getRotationVec(1.0f).normalize();
        Vec3d targetPos = start.add(dir.multiply(48.0));

        for (double d = 2.0; d <= 52.0; d += 0.8) {
            Vec3d p = start.add(dir.multiply(d));
            if (!world.getBlockState(BlockPos.ofFloored(p)).isAir()) {
                targetPos = p;
                break;
            }
            List<LivingEntity> hits = world.getEntitiesByClass(LivingEntity.class, Box.of(p, 2.0, 2.0, 2.0),
                e -> e != player && e.isAlive());
            if (!hits.isEmpty()) {
                targetPos = hits.get(0).getEntityPos();
                break;
            }
        }

        // Fires directly FROM Veronica's actual orbital satellite position in the sky!
        Vec3d skyOrigin = VeronicaSatelliteManager.getSatellitePos(targetPos);
        ModSounds.playOrbitalStrike(world, targetPos.x, targetPos.y, targetPos.z);
        broadcastVisual(world, SuitWeapon.ORBITAL_STRIKE, skyOrigin, targetPos, color, 34);
        if (destroyBlocks) {
            world.createExplosion(player, targetPos.x, targetPos.y, targetPos.z, 5.8f, true, net.minecraft.world.World.ExplosionSourceType.TNT);
        }
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, targetPos.x, targetPos.y + 0.5, targetPos.z, 2, 1.2, 0.5, 1.2, 0.0);

        Box strikeArea = Box.of(targetPos, 11.0, 14.0, 11.0);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, strikeArea, e -> e != player && e.isAlive())) {
            target.damage(world, world.getDamageSources().explosion(player, player), damage);
            target.setOnFireFor(8);
            target.addVelocity(0, 0.9, 0);
        }
    }

    private static void fireWristLaser(ServerWorld world, ServerPlayerEntity player, float damage, boolean destroyBlocks) {
        Vec3d start = player.getEyePos().add(0, -0.25, 0);
        Vec3d forward = player.getRotationVec(1.0f).normalize();
        Vec3d right = forward.crossProduct(new Vec3d(0, 1, 0)).normalize();

        ModSounds.playLaser(world, player.getX(), player.getY(), player.getZ());
        broadcastVisual(world, SuitWeapon.WRIST_LASER, start.add(forward.multiply(0.6)), start.add(forward.multiply(22.0)), 0xFF2D1A, 15);

        for (int angle = -3; angle <= 3; angle++) {
            Vec3d ray = forward.add(right.multiply(angle * 0.14)).normalize();
            for (double d = 1.5; d <= 22.0; d += 1.0) {
                Vec3d p = start.add(ray.multiply(d));
                if (destroyBlocks) {
                    BlockPos bp = BlockPos.ofFloored(p);
                    var st = world.getBlockState(bp);
                    if (!st.isAir() && st.getHardness(world, bp) >= 0 && st.getHardness(world, bp) <= 6.0f) {
                        world.breakBlock(bp, false, player);
                    }
                }
                for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, Box.of(p, 1.3, 1.3, 1.3),
                    e -> e != player && e.isAlive())) {
                    target.damage(world, world.getDamageSources().playerAttack(player), damage);
                    target.setOnFireFor(6);
                }
            }
        }
    }

    private static void fireEnergyBlade(ServerWorld world, ServerPlayerEntity player, float damage, int color) {
        Vec3d origin = player.getEyePos().add(0, -0.3, 0);
        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d center = origin.add(look.multiply(3.0));

        ModSounds.playEnergyBlade(world, player.getX(), player.getY(), player.getZ());
        broadcastVisual(world, SuitWeapon.ENERGY_BLADE, origin, center, color, 9);
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 12, 1.0, 0.3, 1.0, 0.08);

        Box slash = Box.of(center, 6.0, 3.0, 6.0);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, slash, e -> e != player && e.isAlive())) {
            target.damage(world, world.getDamageSources().playerAttack(player), damage);
            target.addVelocity(look.x * 1.15, 0.35, look.z * 1.15);
        }
    }

    private static void fireEmpPulse(ServerWorld world, ServerPlayerEntity player, float damage, int color) {
        Vec3d center = player.getEntityPos().add(0, 1.0, 0);
        ModSounds.playEmp(world, center.x, center.y, center.z);
        broadcastVisual(world, SuitWeapon.EMP_PULSE, center, center.add(0, 1, 0), color, 18);
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 40, 3.0, 1.2, 3.0, 0.2);

        Box area = Box.of(center, 18.0, 10.0, 18.0);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
            target.damage(world, world.getDamageSources().magic(), damage);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 3));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 160, 0));
        }
    }

    private static void fireSonicDisruptor(ServerWorld world, ServerPlayerEntity player, float damage, int color) {
        Vec3d start = player.getEyePos().add(0, -0.2, 0);
        Vec3d dir = player.getRotationVec(1.0f).normalize();
        ModSounds.playSonic(world, player.getX(), player.getY(), player.getZ());
        broadcastVisual(world, SuitWeapon.SONIC_DISRUPTOR, start.add(dir.multiply(0.8)), start.add(dir.multiply(18.0)), color, 15);

        for (double d = 2.0; d <= 18.0; d += 2.0) {
            Vec3d p = start.add(dir.multiply(d));
            for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, Box.of(p, 3.5, 3.5, 3.5),
                e -> e != player && e.isAlive())) {
                target.damage(world, world.getDamageSources().sonicBoom(player), damage);
                target.addVelocity(dir.x * 2.2, 0.6, dir.z * 2.2);
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 0));
            }
        }
    }
}
