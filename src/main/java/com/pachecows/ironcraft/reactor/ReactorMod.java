package com.pachecows.ironcraft.reactor;

public enum ReactorMod {
    CAPACITOR_I("capacitor_i", "Capacitor Bank Mk.I", "+50% Max Energy Capacity", 0.50f, 0.0f, 0.0f),
    CAPACITOR_II("capacitor_ii", "Capacitor Bank Mk.II", "+125% Max Energy Capacity", 1.25f, 0.0f, 0.0f),
    CAPACITOR_III("capacitor_iii", "Capacitor Bank Mk.III", "+250% Max Energy Capacity", 2.50f, 0.0f, 0.0f),
    SUPERCONDUCTOR("superconductor", "Superconductor Coils", "+100% Passive Recharge Rate", 0.0f, 1.00f, 0.0f),
    KINETIC_DYNAMO("kinetic_dynamo", "Kinetic & Lightning Dynamo", "Absorbs incoming hits & lightning into energy", 0.15f, 0.20f, 0.0f),
    SOLAR_ARRAY("solar_array", "Solar Collector Array", "+100% Recharge in direct sunlight", 0.0f, 0.25f, 0.0f),
    OVERCLOCK_CORE("overclock_core", "Overclock Core", "+30% Weapon Power (+15% energy cost)", 0.0f, 0.15f, 0.30f),
    TESLA_MATRIX("tesla_matrix", "Crimson Dynamo Tesla Matrix", "+200% Recharge Rate & melee shock", 0.40f, 2.00f, 0.10f),
    VIBRANIUM_MATRIX("vibranium_matrix", "Ultron Vibranium Matrix", "+350% Max Energy Capacity", 3.50f, 0.50f, 0.15f),
    MAKLUAN_AMPLIFIER("makluan_amplifier", "Makluan Ten Rings Amplifier", "+50% Weapon Power & Cosmic output", 0.50f, 0.50f, 0.50f),
    AEGIS_SHIELD_MATRIX("aegis_shield_matrix", "Aegis Hard-Light Shield Matrix", "-50% Shield drain & periodic Absorption II", 0.60f, 0.25f, 0.0f),
    TITANIUM_ARMOR_CORE("titanium_armor_core", "Titanium-X Protection Core", "Permanent Resistance I & +30% Energy", 0.30f, 0.10f, 0.0f),
    BLAST_DAMPENER("blast_dampener", "Concussive Blast Dampener", "-50% Explosion, Fire & Projectile damage", 0.20f, 0.25f, 0.0f),
    NANO_BARRIER_CORE("nano_barrier_core", "Nanotech Auto-Barrier Core", "Reduces heavy hits by 65% using Arc Energy", 1.00f, 0.30f, 0.0f),
    QUANTUM_SIPHON("quantum_siphon", "Quantum Void Siphon", "+450% Max Energy & +100% Recharge Rate", 4.50f, 1.00f, 0.15f),
    ARC_OVERDRIVE("arc_overdrive", "Triple-Core Overdrive", "+60% Weapon Power & +40% Recharge Rate", 0.50f, 0.40f, 0.60f),
    THERMAL_HARVESTER("thermal_harvester", "Pyro-Thermal Harvester", "Converts fire & lava heat into Arc Energy", 0.35f, 0.30f, 0.0f),
    BIO_SYNC_REGULATOR("bio_sync_regulator", "Bio-Sync Life Regulator", "Passive Regeneration I & Saturation while powered", 0.40f, 0.15f, 0.0f),
    GRAVITON_STABILIZER("graviton_stabilizer", "Graviton Flight Stabilizer", "+50% Flight Boost Speed & zero fall damage", 0.50f, 0.20f, 0.0f),
    OMEGA_CAPACITOR("omega_capacitor", "Omega Stark Capacitor", "+600% Max Energy Capacity", 6.00f, 0.50f, 0.0f),
    PLASMA_FOCUSER("plasma_focuser", "Plasma Lens Focuser", "+45% Weapon Power & +30% Energy", 0.30f, 0.15f, 0.45f),
    RAPID_CYCLER("rapid_cycler", "Hyper-Rapid Weapon Cycler", "-25% Weapon Cooldowns & +35% Recharge", 0.20f, 0.35f, 0.10f),
    CRYO_COOLANT("cryo_coolant", "Liquid Nitrogen Coolant", "Zero Supersonic Thruster Heat & +50% Recharge", 0.25f, 0.50f, 0.0f),
    GAMMA_BATTERY("gamma_battery", "Gamma-Ray Power Cell", "+400% Max Energy & +35% Weapon Power", 4.00f, 0.40f, 0.35f),
    COSMIC_CONDUIT("cosmic_conduit", "Asgardian Cosmic Conduit", "+55% Weapon Power & +250% Energy", 2.50f, 0.60f, 0.55f),
    INFINITY_CELL("infinity_cell", "Synthetic Infinity Power Cell", "+800% Energy, +150% Recharge & +75% Weapon Power", 8.00f, 1.50f, 0.75f);

    private final String id;
    private final String displayName;
    private final String description;
    private final float capacityBonus;
    private final float rechargeBonus;
    private final float damageBonus;

    ReactorMod(String id, String displayName, String description, float capacityBonus, float rechargeBonus, float damageBonus) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.capacityBonus = capacityBonus;
        this.rechargeBonus = rechargeBonus;
        this.damageBonus = damageBonus;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public float getCapacityBonus() { return capacityBonus; }
    public float getRechargeBonus() { return rechargeBonus; }
    public float getDamageBonus() { return damageBonus; }

    public static ReactorMod byId(String id) {
        for (ReactorMod m : values()) {
            if (m.id.equals(id)) return m;
        }
        return null;
    }
}
