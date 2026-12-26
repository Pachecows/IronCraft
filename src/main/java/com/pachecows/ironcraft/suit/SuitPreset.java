package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.reactor.ReactorMod;
import com.pachecows.ironcraft.reactor.ReactorTier;

import java.util.List;

public enum SuitPreset {
    MARK_I(
        "mark_i", "Mark I (Cave Suit)", "Iron Man (2008)",
        SuitAlloy.SCRAP_IRON, SuitPaint.MARK_I_STEEL, ReactorTier.MARK_I,
        List.of(),
        List.of(SuitWeapon.MICRO_MISSILES, SuitWeapon.REPULSOR),
        List.of(SuitAbility.FLIGHT)
    ),
    MARK_III(
        "mark_iii", "Mark III (Classic)", "Iron Man (2008)",
        SuitAlloy.GOLD_TITANIUM, SuitPaint.CLASSIC_RED_GOLD, ReactorTier.MARK_II,
        List.of(ReactorMod.CAPACITOR_I),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.MICRO_MISSILES, SuitWeapon.TANK_BUSTER, SuitWeapon.UNIBEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.THERMAL_OPTICS)
    ),
    MARK_V(
        "mark_v", "Mark V (Suitcase)", "Iron Man 2 (2010)",
        SuitAlloy.GOLD_TITANIUM, SuitPaint.SILVER_CENTURION, ReactorTier.MARK_II,
        List.of(ReactorMod.SUPERCONDUCTOR),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.UNIBEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.COMBAT_AI)
    ),
    MARK_VII(
        "mark_vii", "Mark VII (Avengers)", "The Avengers (2012)",
        SuitAlloy.GOLD_TITANIUM, SuitPaint.CLASSIC_RED_GOLD, ReactorTier.VIBRANIUM,
        List.of(ReactorMod.CAPACITOR_I, ReactorMod.KINETIC_DYNAMO),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.WRIST_LASER, SuitWeapon.MICRO_MISSILES, SuitWeapon.UNIBEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.LIGHTNING_ABSORB, SuitAbility.LIFE_SUPPORT, SuitAbility.HYDRO_THRUSTERS)
    ),
    HULKBUSTER(
        "hulkbuster", "Mark XLIV (Hulkbuster)", "Age of Ultron (2015)",
        SuitAlloy.VIBRANIUM_STEEL, SuitPaint.HULKBUSTER, ReactorTier.NANOTECH,
        List.of(ReactorMod.CAPACITOR_II, ReactorMod.KINETIC_DYNAMO),
        List.of(SuitWeapon.UNIBEAM, SuitWeapon.TANK_BUSTER, SuitWeapon.MICRO_MISSILES, SuitWeapon.ORBITAL_STRIKE, SuitWeapon.SONIC_DISRUPTOR),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.HULKBUSTER_SERVOS, SuitAbility.ENERGY_SHIELD, SuitAbility.EMERGENCY_OVERDRIVE)
    ),
    MARK_LXXXV(
        "mark_lxxxv", "Mark LXXXV (Endgame)", "Avengers: Endgame (2019)",
        SuitAlloy.NANOTECH, SuitPaint.CLASSIC_RED_GOLD, ReactorTier.NANOTECH,
        List.of(ReactorMod.CAPACITOR_II, ReactorMod.SUPERCONDUCTOR, ReactorMod.KINETIC_DYNAMO),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.PLASMA_CANNON, SuitWeapon.UNIBEAM, SuitWeapon.ENERGY_BLADE, SuitWeapon.MICRO_MISSILES, SuitWeapon.WRIST_LASER),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.ENERGY_SHIELD, SuitAbility.NANO_REPAIR, SuitAbility.NANO_MEDBAY, SuitAbility.LIFE_SUPPORT, SuitAbility.LIGHTNING_ABSORB, SuitAbility.COMBAT_AI)
    ),
    WAR_MACHINE(
        "war_machine", "War Machine Mk.II", "Iron Man 2 / 3",
        SuitAlloy.VIBRANIUM_STEEL, SuitPaint.WAR_MACHINE, ReactorTier.VIBRANIUM,
        List.of(ReactorMod.CAPACITOR_I, ReactorMod.OVERCLOCK_CORE),
        List.of(SuitWeapon.SHOULDER_MINIGUN, SuitWeapon.MICRO_MISSILES, SuitWeapon.TANK_BUSTER, SuitWeapon.REPULSOR, SuitWeapon.SONIC_DISRUPTOR),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.THERMAL_OPTICS, SuitAbility.LIFE_SUPPORT, SuitAbility.COMBAT_AI)
    ),
    IRON_PATRIOT(
        "iron_patriot", "Iron Patriot", "Iron Man 3 / Endgame",
        SuitAlloy.VIBRANIUM_STEEL, SuitPaint.IRON_PATRIOT, ReactorTier.NANOTECH,
        List.of(ReactorMod.CAPACITOR_II, ReactorMod.OVERCLOCK_CORE),
        List.of(SuitWeapon.SHOULDER_MINIGUN, SuitWeapon.TANK_BUSTER, SuitWeapon.MICRO_MISSILES, SuitWeapon.UNIBEAM, SuitWeapon.EMP_PULSE),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.ENERGY_SHIELD, SuitAbility.LIFE_SUPPORT, SuitAbility.COMBAT_AI)
    ),
    SILVER_CENTURION(
        "silver_centurion", "Silver Centurion (Mk.XXXIII)", "Marvel Comics / IM3",
        SuitAlloy.VIBRANIUM_STEEL, SuitPaint.SILVER_CENTURION, ReactorTier.VIBRANIUM,
        List.of(ReactorMod.CAPACITOR_II, ReactorMod.SUPERCONDUCTOR),
        List.of(SuitWeapon.UNIBEAM, SuitWeapon.ENERGY_BLADE, SuitWeapon.REPULSOR, SuitWeapon.EMP_PULSE),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.ENERGY_SHIELD, SuitAbility.THERMAL_OPTICS, SuitAbility.MAGNETIC_TRACTOR)
    ),
    STEALTH_MK_XV(
        "stealth_mk_xv", "Mark XV (Sneaky Stealth)", "Marvel Comics / IM3",
        SuitAlloy.STEALTH_POLYMER, SuitPaint.STEALTH_BLACK, ReactorTier.VIBRANIUM,
        List.of(ReactorMod.SUPERCONDUCTOR, ReactorMod.SOLAR_ARRAY),
        List.of(SuitWeapon.EMP_PULSE, SuitWeapon.REPULSOR, SuitWeapon.CRYO_BEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.STEALTH_CLOAK, SuitAbility.THERMAL_OPTICS, SuitAbility.MAGNETIC_TRACTOR)
    ),
    SUPERIOR_IRON_MAN(
        "superior_iron_man", "Superior Iron Man (Endo-Sym)", "Marvel Comics",
        SuitAlloy.NANOTECH, SuitPaint.SUPERIOR_CHROME, ReactorTier.QUANTUM,
        List.of(ReactorMod.CAPACITOR_II, ReactorMod.SUPERCONDUCTOR, ReactorMod.OVERCLOCK_CORE),
        List.of(SuitWeapon.PLASMA_CANNON, SuitWeapon.REPULSOR, SuitWeapon.SONIC_DISRUPTOR, SuitWeapon.ENERGY_BLADE, SuitWeapon.UNIBEAM, SuitWeapon.EMP_PULSE),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.ENERGY_SHIELD, SuitAbility.NANO_REPAIR, SuitAbility.NANO_MEDBAY, SuitAbility.LIFE_SUPPORT, SuitAbility.COMBAT_AI, SuitAbility.EMERGENCY_OVERDRIVE)
    ),
    GODKILLER_URU(
        "godkiller_uru", "Iron Destroyer (Uru-Tech)", "Marvel Comics (Fear Itself)",
        SuitAlloy.URU_ENCHANTED, SuitPaint.GODKILLER_URU, ReactorTier.QUANTUM,
        List.of(ReactorMod.CAPACITOR_III, ReactorMod.SUPERCONDUCTOR, ReactorMod.KINETIC_DYNAMO, ReactorMod.OVERCLOCK_CORE),
        List.of(SuitWeapon.ORBITAL_STRIKE, SuitWeapon.UNIBEAM, SuitWeapon.PLASMA_CANNON, SuitWeapon.TANK_BUSTER, SuitWeapon.WRIST_LASER, SuitWeapon.ENERGY_BLADE, SuitWeapon.EMP_PULSE),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.ENERGY_SHIELD, SuitAbility.HULKBUSTER_SERVOS, SuitAbility.LIFE_SUPPORT, SuitAbility.NANO_REPAIR, SuitAbility.NANO_MEDBAY, SuitAbility.LIGHTNING_ABSORB, SuitAbility.COMBAT_AI, SuitAbility.MAGNETIC_TRACTOR, SuitAbility.EMERGENCY_OVERDRIVE)
    ),
    MARK_XLII(
        "mark_xlii", "Mark XLII (Prodigal Son)", "Iron Man 3 (2013)",
        SuitAlloy.GOLD_TITANIUM, SuitPaint.PRODIGAL_SON, ReactorTier.VIBRANIUM,
        List.of(ReactorMod.CAPACITOR_II, ReactorMod.GRAVITON_STABILIZER),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.REPULSOR_SHOTGUN, SuitWeapon.MICRO_MISSILES, SuitWeapon.UNIBEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.JET_DASH, SuitAbility.KINETIC_BOOTS, SuitAbility.COMBAT_AI)
    ),
    BLEEDING_EDGE(
        "bleeding_edge", "Model 37 (Bleeding Edge)", "Invincible Iron Man Comics",
        SuitAlloy.NANOTECH, SuitPaint.CLASSIC_RED_GOLD, ReactorTier.NANOTECH,
        List.of(ReactorMod.CAPACITOR_III, ReactorMod.SUPERCONDUCTOR, ReactorMod.AEGIS_SHIELD_MATRIX),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.PLASMA_CANNON, SuitWeapon.ENERGY_BLADE, SuitWeapon.UNIBEAM, SuitWeapon.CLUSTER_BOMB),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.ENERGY_SHIELD, SuitAbility.SELF_REPAIR_II, SuitAbility.REACTIVE_SHIELD, SuitAbility.NANO_MEDBAY, SuitAbility.LIFE_SUPPORT)
    ),
    MODEL_PRIME(
        "model_prime", "Model 51 (Model-Prime)", "All-New Iron Man Comics",
        SuitAlloy.SYMBIOTE_ENDO, SuitPaint.CLASSIC_RED_GOLD, ReactorTier.NANOTECH,
        List.of(ReactorMod.QUANTUM_SIPHON, ReactorMod.NANO_BARRIER_CORE),
        List.of(SuitWeapon.REPULSOR_SHOTGUN, SuitWeapon.GRAVITY_BEAM, SuitWeapon.ENERGY_BLADE, SuitWeapon.UNIBEAM, SuitWeapon.SONIC_DISRUPTOR),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.QUANTUM_PHASE, SuitAbility.PROJECTILE_DEFLECTOR, SuitAbility.TELEPORT_BLINK, SuitAbility.SELF_REPAIR_II)
    ),
    THORBUSTER(
        "thorbuster", "Thorbuster Armor", "Thor / Iron Man Comics",
        SuitAlloy.URU_ENCHANTED, SuitPaint.THORBUSTER_ASGARD, ReactorTier.QUANTUM,
        List.of(ReactorMod.KINETIC_DYNAMO, ReactorMod.TESLA_MATRIX, ReactorMod.TITANIUM_ARMOR_CORE),
        List.of(SuitWeapon.GAMMA_UNIBEAM, SuitWeapon.UNIBEAM, SuitWeapon.EMP_PULSE, SuitWeapon.TANK_BUSTER),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.HULKBUSTER_SERVOS, SuitAbility.LIGHTNING_ABSORB, SuitAbility.AEGIS_DOME, SuitAbility.SHOCK_AURA, SuitAbility.REINFORCED_PLATING)
    ),
    GODBUSTER(
        "godbuster", "Model 63 (Godbuster)", "Tony Stark: Iron Man Comics",
        SuitAlloy.MYSTERIUM, SuitPaint.SUPERIOR_CHROME, ReactorTier.QUANTUM,
        List.of(ReactorMod.OMEGA_CAPACITOR, ReactorMod.ARC_OVERDRIVE, ReactorMod.MAKLUAN_AMPLIFIER, ReactorMod.NANO_BARRIER_CORE),
        List.of(SuitWeapon.PROTON_CANNON, SuitWeapon.ORBITAL_STRIKE, SuitWeapon.GAMMA_UNIBEAM, SuitWeapon.TEN_RINGS_BEAM, SuitWeapon.PLASMA_CANNON),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.GODBUSTER_OVERCLOCK, SuitAbility.PHOENIX_PROTOCOL, SuitAbility.AEGIS_DOME, SuitAbility.SELF_REPAIR_II, SuitAbility.TELEPORT_BLINK)
    ),
    RESCUE(
        "rescue", "Mark XLIX (Rescue)", "Avengers: Endgame (2019)",
        SuitAlloy.NANOTECH, SuitPaint.RESCUE_BLUE, ReactorTier.NANOTECH,
        List.of(ReactorMod.AEGIS_SHIELD_MATRIX, ReactorMod.BIO_SYNC_REGULATOR, ReactorMod.SUPERCONDUCTOR),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.SONIC_DISRUPTOR, SuitWeapon.EMP_PULSE, SuitWeapon.GRAVITY_BEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.ENERGY_SHIELD, SuitAbility.AEGIS_DOME, SuitAbility.REACTIVE_SHIELD, SuitAbility.NANO_MEDBAY, SuitAbility.LIFE_SUPPORT, SuitAbility.SONAR_PULSE)
    ),
    INFINITE_ULTRON(
        "infinite_ultron", "Infinite Ultron (Six Stones)", "What If...? (2021)",
        SuitAlloy.MYSTERIUM, SuitPaint.GODKILLER_URU, ReactorTier.QUANTUM,
        List.of(ReactorMod.INFINITY_CELL, ReactorMod.COSMIC_CONDUIT, ReactorMod.RAPID_CYCLER, ReactorMod.NANO_BARRIER_CORE),
        List.of(SuitWeapon.ANTIMATTER_NOVA, SuitWeapon.BIFROST_BEAM, SuitWeapon.PROTON_CANNON, SuitWeapon.ORBITAL_STRIKE, SuitWeapon.TEN_RINGS_BEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.OMEGA_PROTOCOL, SuitAbility.GODBUSTER_OVERCLOCK, SuitAbility.PHOENIX_PROTOCOL, SuitAbility.AEGIS_DOME, SuitAbility.BLAST_IMMUNITY, SuitAbility.AUTO_TURRET, SuitAbility.TELEPORT_BLINK)
    ),
    MARK_XLVI(
        "mark_xlvi", "Mark XLVI (Civil War)", "Captain America: Civil War (2016)",
        SuitAlloy.GOLD_TITANIUM, SuitPaint.CLASSIC_RED_GOLD, ReactorTier.VIBRANIUM,
        List.of(ReactorMod.CAPACITOR_II, ReactorMod.RAPID_CYCLER, ReactorMod.BIO_SYNC_REGULATOR),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.MICRO_MISSILES, SuitWeapon.SONIC_DISRUPTOR, SuitWeapon.EMP_PULSE, SuitWeapon.UNIBEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.COMBAT_AI, SuitAbility.CRIT_TARGETING, SuitAbility.JET_DASH, SuitAbility.ENERGY_SHIELD)
    ),
    STARBOOST(
        "starboost", "Mark XXXIX (Starboost)", "Iron Man 3 (2013)",
        SuitAlloy.VIBRANIUM_STEEL, SuitPaint.STARBOOST_WHITE, ReactorTier.NANOTECH,
        List.of(ReactorMod.GRAVITON_STABILIZER, ReactorMod.SOLAR_ARRAY, ReactorMod.CRYO_COOLANT),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.PHOTON_CANNON, SuitWeapon.PLASMA_CANNON, SuitWeapon.GRAVITY_BEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.LIFE_SUPPORT, SuitAbility.JET_DASH, SuitAbility.ENERGY_SHIELD, SuitAbility.THERMAL_OPTICS)
    ),
    HEARTBREAKER(
        "heartbreaker", "Mark XVII (Heartbreaker)", "Iron Man 3 (2013)",
        SuitAlloy.VIBRANIUM_STEEL, SuitPaint.HEARTBREAKER_RED, ReactorTier.NANOTECH,
        List.of(ReactorMod.PLASMA_FOCUSER, ReactorMod.OVERCLOCK_CORE, ReactorMod.CAPACITOR_III),
        List.of(SuitWeapon.UNIBEAM, SuitWeapon.GAMMA_UNIBEAM, SuitWeapon.REPULSOR, SuitWeapon.TANK_BUSTER),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.ENERGY_SHIELD, SuitAbility.REINFORCED_PLATING, SuitAbility.BLAST_IMMUNITY)
    ),
    WAR_MACHINE_MK1(
        "war_machine_mk1", "War Machine Mk.I (Classic)", "Iron Man 2 (2010)",
        SuitAlloy.VIBRANIUM_STEEL, SuitPaint.WAR_MACHINE, ReactorTier.VIBRANIUM,
        List.of(ReactorMod.TITANIUM_ARMOR_CORE, ReactorMod.BLAST_DAMPENER, ReactorMod.RAPID_CYCLER),
        List.of(SuitWeapon.SHOULDER_MINIGUN, SuitWeapon.TANK_BUSTER, SuitWeapon.MICRO_MISSILES, SuitWeapon.CLUSTER_BOMB, SuitWeapon.REPULSOR),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.REINFORCED_PLATING, SuitAbility.BLAST_IMMUNITY, SuitAbility.COMBAT_AI)
    ),
    MODEL_42_BLACK_GOLD(
        "model_42_black_gold", "Model 42 (Black & Gold)", "Marvel NOW! Comics",
        SuitAlloy.NANOTECH, SuitPaint.BLACK_GOLD_NOW, ReactorTier.NANOTECH,
        List.of(ReactorMod.SUPERCONDUCTOR, ReactorMod.PLASMA_FOCUSER, ReactorMod.QUANTUM_SIPHON),
        List.of(SuitWeapon.REPULSOR_SHOTGUN, SuitWeapon.PLASMA_CANNON, SuitWeapon.THERMAL_LANCE, SuitWeapon.EMP_MISSILE, SuitWeapon.UNIBEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.QUANTUM_PHASE, SuitAbility.ENERGY_SHIELD, SuitAbility.STEALTH_CLOAK, SuitAbility.SELF_REPAIR_II)
    ),
    IRON_MAN_2020(
        "iron_man_2020", "Iron Man 2020 (Arno Stark)", "Marvel Comics (2020)",
        SuitAlloy.VIBRANIUM_STEEL, SuitPaint.SILVER_CENTURION, ReactorTier.QUANTUM,
        List.of(ReactorMod.ARC_OVERDRIVE, ReactorMod.RAPID_CYCLER, ReactorMod.GAMMA_BATTERY),
        List.of(SuitWeapon.VIBRANIUM_WAVE, SuitWeapon.SONIC_CANNON, SuitWeapon.PHOTON_CANNON, SuitWeapon.UNIBEAM, SuitWeapon.WRIST_LASER),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.OVERCHARGE_LOOP, SuitAbility.SHOCK_AURA, SuitAbility.AUTO_TURRET, SuitAbility.ENERGY_SHIELD)
    ),
    MARK_L(
        "mark_l", "Mark L (Infinity War)", "Avengers: Infinity War (2018)",
        SuitAlloy.NANOTECH, SuitPaint.CLASSIC_RED_GOLD, ReactorTier.NANOTECH,
        List.of(ReactorMod.CAPACITOR_III, ReactorMod.SUPERCONDUCTOR, ReactorMod.NANO_BARRIER_CORE),
        List.of(SuitWeapon.NANO_HAMMER, SuitWeapon.NANO_SHIELD_BASH, SuitWeapon.PLASMA_CANNON, SuitWeapon.ENERGY_BLADE, SuitWeapon.HOMING_SWARM, SuitWeapon.REPULSOR),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.ENERGY_SHIELD, SuitAbility.SELF_REPAIR_II, SuitAbility.JET_DASH, SuitAbility.NANO_MEDBAY)
    ),
    IGOR(
        "igor", "Mark XXXVIII (Igor)", "Iron Man 3 (2013)",
        SuitAlloy.VIBRANIUM_STEEL, SuitPaint.IGOR_BLUE, ReactorTier.VIBRANIUM,
        List.of(ReactorMod.TITANIUM_ARMOR_CORE, ReactorMod.BLAST_DAMPENER, ReactorMod.CAPACITOR_II),
        List.of(SuitWeapon.NANO_HAMMER, SuitWeapon.SONIC_CANNON, SuitWeapon.REPULSOR, SuitWeapon.UNIBEAM),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.HULKBUSTER_SERVOS, SuitAbility.REINFORCED_PLATING, SuitAbility.KINETIC_BOOTS, SuitAbility.POWER_PUNCH)
    ),
    IRON_GOD(
        "iron_god", "Cosmic Iron God", "Iron Man Comics (2022)",
        SuitAlloy.MYSTERIUM, SuitPaint.COSMIC_IRON_GOD, ReactorTier.QUANTUM,
        List.of(ReactorMod.INFINITY_CELL, ReactorMod.COSMIC_CONDUIT, ReactorMod.OMEGA_CAPACITOR, ReactorMod.ARC_OVERDRIVE),
        List.of(SuitWeapon.ANTIMATTER_NOVA, SuitWeapon.BIFROST_BEAM, SuitWeapon.PHOTON_CANNON, SuitWeapon.GAMMA_UNIBEAM, SuitWeapon.PROTON_CANNON),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.OMEGA_PROTOCOL, SuitAbility.GODBUSTER_OVERCLOCK, SuitAbility.PHOENIX_PROTOCOL, SuitAbility.AEGIS_DOME, SuitAbility.TELEPORT_BLINK)
    ),
    MARK_IV(
        "mark_iv", "Mark IV (Stark Expo)", "Iron Man 2 (2010)",
        SuitAlloy.GOLD_TITANIUM, SuitPaint.CLASSIC_RED_GOLD, ReactorTier.MARK_II,
        List.of(ReactorMod.CAPACITOR_II, ReactorMod.SUPERCONDUCTOR),
        List.of(SuitWeapon.REPULSOR, SuitWeapon.UNIBEAM, SuitWeapon.MICRO_MISSILES, SuitWeapon.WRIST_LASER),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.THERMAL_OPTICS, SuitAbility.COMBAT_AI)
    ),
    IRON_SPIDER(
        "iron_spider", "Iron Spider (Item-17A)", "Avengers: Infinity War (2018)",
        SuitAlloy.NANOTECH, SuitPaint.IRON_SPIDER_GOLD, ReactorTier.NANOTECH,
        List.of(ReactorMod.GRAVITON_STABILIZER, ReactorMod.RAPID_CYCLER, ReactorMod.BIO_SYNC_REGULATOR),
        List.of(SuitWeapon.ENERGY_BLADE, SuitWeapon.SHOCK_TASER, SuitWeapon.GRAVITY_BEAM, SuitWeapon.REPULSOR),
        List.of(SuitAbility.FLIGHT, SuitAbility.JARVIS_HUD, SuitAbility.JET_DASH, SuitAbility.TELEPORT_BLINK, SuitAbility.ENERGY_SHIELD, SuitAbility.LIFE_SUPPORT, SuitAbility.COMBAT_AI)
    );

    private final String id;
    private final String displayName;
    private final String source;
    private final SuitAlloy alloy;
    private final SuitPaint paint;
    private final ReactorTier reactorTier;
    private final List<ReactorMod> reactorMods;
    private final List<SuitWeapon> weapons;
    private final List<SuitAbility> abilities;

    SuitPreset(String id, String displayName, String source, SuitAlloy alloy, SuitPaint paint,
               ReactorTier reactorTier, List<ReactorMod> reactorMods,
               List<SuitWeapon> weapons, List<SuitAbility> abilities) {
        this.id = id;
        this.displayName = displayName;
        this.source = source;
        this.alloy = alloy;
        this.paint = paint;
        this.reactorTier = reactorTier;
        this.reactorMods = reactorMods;
        this.weapons = weapons;
        this.abilities = abilities;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getSource() { return source; }
    public SuitAlloy getAlloy() { return alloy; }
    public SuitPaint getPaint() { return paint; }
    public SuitScale getScale() {
        return switch (this) {
            case HULKBUSTER, THORBUSTER, IGOR -> SuitScale.HULKBUSTER;
            case MARK_I, WAR_MACHINE, WAR_MACHINE_MK1, IRON_PATRIOT, GODKILLER_URU, GODBUSTER, INFINITE_ULTRON, HEARTBREAKER, IRON_MAN_2020, IRON_GOD -> SuitScale.HEAVY;
            default -> SuitScale.STANDARD;
        };
    }
    public ReactorTier getReactorTier() { return reactorTier; }
    public List<ReactorMod> getReactorMods() { return reactorMods; }
    public List<SuitWeapon> getWeapons() { return weapons; }
    public List<SuitAbility> getAbilities() { return abilities; }

    public static SuitPreset byId(String id) {
        for (SuitPreset p : values()) {
            if (p.id.equals(id)) return p;
        }
        return MARK_III;
    }
}
