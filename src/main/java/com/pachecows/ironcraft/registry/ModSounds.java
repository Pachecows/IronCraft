package com.pachecows.ironcraft.registry;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class ModSounds {
    public static final SoundEvent REPULSOR_FIRE = register("repulsor_fire");
    public static final SoundEvent UNIBEAM_FIRE = register("unibeam_fire");
    public static final SoundEvent MISSILE_LAUNCH = register("missile_launch");
    public static final SoundEvent LASER_SWEEP = register("laser_sweep");
    public static final SoundEvent ENERGY_BLADE = register("energy_blade");
    public static final SoundEvent EMP_PULSE = register("emp_pulse");
    public static final SoundEvent CRYO_BEAM = register("cryo_beam");
    public static final SoundEvent SONIC_BLAST = register("sonic_blast");
    public static final SoundEvent PLASMA_CANNON = register("plasma_cannon");
    public static final SoundEvent MINIGUN_FIRE = register("minigun_fire");
    public static final SoundEvent ORBITAL_STRIKE = register("orbital_strike");
    public static final SoundEvent SUIT_DEPLOY = register("suit_deploy");
    public static final SoundEvent FLIGHT_TOGGLE = register("flight_toggle");
    public static final SoundEvent SHIELD_TOGGLE = register("shield_toggle");

    private static SoundEvent register(String name) {
        Identifier id = Identifier.of(IronCraft.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void register() {
        // Static initializer registers sound events
    }

    // Layered multi-harmonic sci-fi sound playback helpers
    public static void playRepulsor(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, REPULSOR_FIRE, SoundCategory.PLAYERS, 0.85f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_CONDUIT_ACTIVATE, SoundCategory.PLAYERS, 0.45f, 2.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.5f, 1.85f);
    }

    public static void playUnibeam(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, UNIBEAM_FIRE, SoundCategory.PLAYERS, 1.0f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.85f, 1.75f);
        w.playSound(null, x, y, z, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.45f, 1.65f);
    }

    public static void playMissile(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, MISSILE_LAUNCH, SoundCategory.PLAYERS, 1.0f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.PLAYERS, 0.6f, 1.75f);
    }

    public static void playLaser(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, LASER_SWEEP, SoundCategory.PLAYERS, 0.9f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.PLAYERS, 0.7f, 2.0f);
    }

    public static void playEnergyBlade(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, ENERGY_BLADE, SoundCategory.PLAYERS, 0.9f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 0.55f, 1.9f);
    }

    public static void playEmp(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, EMP_PULSE, SoundCategory.PLAYERS, 0.9f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.8f, 0.65f);
    }

    public static void playCryo(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, CRYO_BEAM, SoundCategory.PLAYERS, 0.85f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, SoundCategory.PLAYERS, 0.65f, 1.6f);
    }

    public static void playSonic(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, SONIC_BLAST, SoundCategory.PLAYERS, 0.9f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.PLAYERS, 0.5f, 1.85f);
    }

    public static void playPlasmaCannon(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, PLASMA_CANNON, SoundCategory.PLAYERS, 1.0f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value(), SoundCategory.PLAYERS, 0.7f, 1.65f);
    }

    public static void playMinigun(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, MINIGUN_FIRE, SoundCategory.PLAYERS, 0.8f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_DISPENSER_LAUNCH, SoundCategory.PLAYERS, 0.6f, 1.95f);
    }

    public static void playOrbitalStrike(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, ORBITAL_STRIKE, SoundCategory.PLAYERS, 1.2f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 0.9f, 2.0f);
        w.playSound(null, x, y, z, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.9f, 0.8f);
    }

    public static void playSuitDeploy(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, SUIT_DEPLOY, SoundCategory.PLAYERS, 1.0f, 1.0f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_PISTON_CONTRACT, SoundCategory.PLAYERS, 0.7f, 1.55f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.65f, 1.65f);
    }

    public static void playFlightToggle(World w, double x, double y, double z, boolean on) {
        w.playSound(null, x, y, z, FLIGHT_TOGGLE, SoundCategory.PLAYERS, 0.8f, on ? 1.25f : 0.75f);
        w.playSound(null, x, y, z, on ? SoundEvents.ITEM_FIRECHARGE_USE : SoundEvents.BLOCK_FIRE_EXTINGUISH,
            SoundCategory.PLAYERS, 0.55f, on ? 1.55f : 0.9f);
    }

    public static void playShieldToggle(World w, double x, double y, double z, boolean on) {
        w.playSound(null, x, y, z, SHIELD_TOGGLE, SoundCategory.PLAYERS, 0.8f, on ? 1.35f : 0.75f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 0.6f, on ? 1.9f : 0.9f);
    }

    public static void playTankBuster(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, MISSILE_LAUNCH, SoundCategory.PLAYERS, 1.15f, 0.65f);
        w.playSound(null, x, y, z, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 0.9f, 0.55f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.35f, 1.6f);
    }

    public static void playArcWhip(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, ENERGY_BLADE, SoundCategory.PLAYERS, 0.95f, 1.35f);
        w.playSound(null, x, y, z, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.45f, 1.9f);
    }

    public static void playTenRings(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, UNIBEAM_FIRE, SoundCategory.PLAYERS, 1.0f, 1.3f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.PLAYERS, 0.8f, 1.45f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.9f, 1.2f);
    }

    public static void playFlamethrower(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 0.9f, 0.85f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BLASTFURNACE_FIRE_CRACKLE, SoundCategory.PLAYERS, 0.95f, 1.25f);
    }

    public static void playRepulsorShotgun(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, REPULSOR_FIRE, SoundCategory.PLAYERS, 1.1f, 0.78f);
        w.playSound(null, x, y, z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.4f, 1.85f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_CONDUIT_ACTIVATE, SoundCategory.PLAYERS, 0.6f, 1.5f);
    }

    public static void playClusterBomb(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, MISSILE_LAUNCH, SoundCategory.PLAYERS, 1.0f, 1.25f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_DISPENSER_LAUNCH, SoundCategory.PLAYERS, 0.85f, 1.55f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.PLAYERS, 0.7f, 1.4f);
    }

    public static void playGravityBeam(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, EMP_PULSE, SoundCategory.PLAYERS, 0.95f, 0.6f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_PORTAL_TRIGGER, SoundCategory.PLAYERS, 0.45f, 1.75f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.PLAYERS, 0.85f, 0.7f);
    }

    public static void playGammaUnibeam(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, UNIBEAM_FIRE, SoundCategory.PLAYERS, 1.15f, 0.72f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, SoundCategory.PLAYERS, 0.8f, 1.45f);
        w.playSound(null, x, y, z, SoundEvents.ENTITY_WITHER_SHOOT, SoundCategory.PLAYERS, 0.55f, 0.85f);
    }

    public static void playProtonCannon(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, ORBITAL_STRIKE, SoundCategory.PLAYERS, 1.25f, 0.85f);
        w.playSound(null, x, y, z, UNIBEAM_FIRE, SoundCategory.PLAYERS, 1.1f, 0.65f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 0.75f);
        w.playSound(null, x, y, z, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.85f, 1.15f);
    }

    public static void playWeaponDeploy(World w, double x, double y, double z) {
        w.playSound(null, x, y, z, SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.PLAYERS, 0.55f, 1.85f);
        w.playSound(null, x, y, z, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, SoundCategory.PLAYERS, 0.45f, 1.65f);
    }
}
