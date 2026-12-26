package com.pachecows.ironcraft.suit;

public enum SuitAbility {
    FLIGHT("flight", "Flight Thrusters", "Toggle flight [V] & supersonic boost while sprinting", 1),
    JARVIS_HUD("jarvis_hud", "J.A.R.V.I.S. Tactical HUD", "Holographic visor, compass, energy & target lock scanner", 1),
    ENERGY_SHIELD("energy_shield", "Hard-Light Energy Shield", "Toggle [G] for 3D holographic shield absorbing damage", 2),
    STEALTH_CLOAK("stealth_cloak", "Active Camouflage", "Toggle [C] for optical invisibility cloak", 2),
    HULKBUSTER_SERVOS("hulkbuster_servos", "Hulkbuster Hydraulic Servos", "Massive Strength III, Jump Boost & Ground Slam", 3),
    LIFE_SUPPORT("life_support", "Life Support & Hazmat Seal", "Water Breathing, Fire Resistance & toxin immunity", 2),
    THERMAL_OPTICS("thermal_optics", "Night Vision & Thermal Optics", "Enhanced night vision & tactical target highlighting", 1),
    NANO_REPAIR("nano_repair", "Nanotech Auto-Repair", "Automatically mends suit durability using Arc Energy", 4),
    LIGHTNING_ABSORB("lightning_absorb", "Lightning Capacitor", "Converts lightning into 400% Arc Energy overcharge", 2),
    COMBAT_AI("combat_ai", "F.R.I.D.A.Y. Combat AI", "Predictive combat servos granting Speed II & Haste II", 3),
    NANO_MEDBAY("nano_medbay", "Nano-Regen Medical Injector", "Auto-heals wearer when health drops below 50%", 3),
    MAGNETIC_TRACTOR("magnetic_tractor", "Magnetic Tractor Beam", "Pulls nearby dropped items & XP straight to you", 2),
    HYDRO_THRUSTERS("hydro_thrusters", "Zero-G Hydro Thrusters", "High-speed underwater propulsion & Dolphin's Grace", 2),
    EMERGENCY_OVERDRIVE("emergency_overdrive", "Emergency Overdrive Protocol", "Auto shockwave & Absorption shield at critical health", 4),
    ARC_DEFLECTOR("arc_deflector", "Tesla Arc Deflector", "Electrocutes any hostile mob that strikes you", 3),
    VIBRANIUM_ABSORB("vibranium_absorb", "Vibranium Kinetic Burst", "Reflects absorbed kinetic impacts as a shockwave", 3),
    QUANTUM_PHASE("quantum_phase", "Quantum Phase Shift", "30% chance to phase through incoming attacks", 4),
    REINFORCED_PLATING("reinforced_plating", "Reinforced Titanium Plating", "+6 Bonus Armor & +4 Armor Toughness", 1),
    REACTIVE_SHIELD("reactive_shield", "Reactive Energy Shielding", "Auto-regenerates Absorption II shield hearts", 2),
    PROJECTILE_DEFLECTOR("projectile_deflector", "Repulsor Projectile Deflector", "Deflects 75% of incoming arrows & projectiles", 3),
    AEGIS_DOME("aegis_dome", "Aegis Omni-Shield", "Resistance II, Knockback Immunity & -50% Shield cost", 4),
    JET_DASH("jet_dash", "Supersonic Jet Boost", "Permanent Speed I & turbo supersonic flight thrust", 1),
    POWER_PUNCH("power_punch", "Hydraulic Repulsor Gauntlets", "Strength II & +6 shockwave melee punches", 1),
    MINING_LASER("mining_laser", "Industrial Excavation Servos", "Permanent Haste III for rapid mining & building", 1),
    AUTO_FEEDER("auto_feeder", "Stark Nutrient Synthesizer", "Automatically restores hunger & saturation using Arc Energy", 2),
    LAVA_WALKER("lava_walker", "Thermal Magma Seal", "Full Lava & Fire immunity with rapid magma swimming", 2),
    SONAR_PULSE("sonar_pulse", "Tactical Sonar Scanner", "Highlights all hostile mobs within 32 blocks", 2),
    SHOCK_AURA("shock_aura", "Static Tesla Aura", "Passively electrocutes hostile mobs within 5 blocks", 3),
    KINETIC_BOOTS("kinetic_boots", "Shockwave Stomp Boots", "Landing from jumps unleashes a repulsor shockwave", 3),
    SELF_REPAIR_II("self_repair_ii", "Hyper-Nano Mesh Mk.II", "Rapid Regeneration II & instant suit self-repair", 3),
    TELEPORT_BLINK("teleport_blink", "Quantum Phase Blink", "Sneak + Jump to quantum-blink 10 blocks forward", 4),
    PHOENIX_PROTOCOL("phoenix_protocol", "Phoenix Revive Protocol", "Prevents lethal death every 60s with a shockwave heal", 4),
    GODBUSTER_OVERCLOCK("godbuster_overclock", "Godbuster Cosmic Overclock", "Strength IV, Speed III, Resistance II & +40% weapon power", 5),
    AUTO_TURRET("auto_turret", "Shoulder Auto-Defense Turret", "Passively fires mini-repulsors at nearby hostiles", 2),
    CRIT_TARGETING("crit_targeting", "F.R.I.D.A.Y. Weak-Point Lock", "25% chance for any weapon to deal 1.75x Critical Damage", 2),
    VAMPIRIC_NANITES("vampiric_nanites", "Combat Siphon Nanites", "Firing weapons restores +1 HP & +80 Arc Energy", 3),
    BLAST_IMMUNITY("blast_immunity", "Heavy Blast-Proof Lining", "100% immunity to all explosion damage", 3),
    OVERCHARGE_LOOP("overcharge_loop", "Kinetic Feedback Loop", "Taking heavy damage instantly resets weapon cooldowns", 4),
    OMEGA_PROTOCOL("omega_protocol", "Stark Omega Combat Matrix", "+50% weapon power & -30% weapon cooldowns", 5);

    private final String id;
    private final String displayName;
    private final String description;
    private final int minReactorTier;

    SuitAbility(String id, String displayName, String description, int minReactorTier) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.minReactorTier = minReactorTier;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getMinReactorTier() { return minReactorTier; }

    public static SuitAbility byId(String id) {
        for (SuitAbility a : values()) {
            if (a.id.equals(id)) return a;
        }
        return null;
    }
}
