package com.pachecows.ironcraft.suit;

public enum SuitWeapon {
    REPULSOR("repulsor", "Repulsor Blasts", "Fast palm-mounted plasma bolts with knockback", 120, 7, 9.5f, 1),
    UNIBEAM("unibeam", "Chest Unibeam", "Devastating piercing Arc Reactor chest beam", 1200, 50, 28.0f, 2),
    MICRO_MISSILES("micro_missiles", "Shoulder Micro-Missiles", "Explosive rapid-fire shoulder rockets", 450, 22, 16.0f, 1),
    WRIST_LASER("wrist_laser", "One-Off Wrist Laser", "High-heat sweeping laser fan that ignites targets", 850, 38, 21.0f, 3),
    ENERGY_BLADE("energy_blade", "Nanotech Energy Blade", "Close-range sweeping plasma blade slash", 220, 9, 15.0f, 3),
    EMP_PULSE("emp_pulse", "EMP Pulse", "3D electric shockwave dome that stuns all hostiles", 700, 48, 11.0f, 2),
    CRYO_BEAM("cryo_beam", "Cryo-Freeze Beam", "Freezes and slows targets in solid frost", 280, 14, 8.5f, 2),
    SONIC_DISRUPTOR("sonic_disruptor", "Sonic Disruptor", "Concussive acoustic shockwave rings", 380, 20, 10.0f, 2),
    PLASMA_CANNON("plasma_cannon", "Nano-Plasma Cannon", "Heavy twin-arm converging plasma blast", 950, 34, 24.0f, 4),
    SHOULDER_MINIGUN("shoulder_minigun", "Shoulder Minigun", "Rapid-fire War Machine kinetic tracer burst", 90, 4, 7.0f, 2),
    TANK_BUSTER("tank_buster", "Tank-Buster Rocket", "Armor-piercing high-yield precision rocket", 1100, 55, 32.0f, 3),
    ORBITAL_STRIKE("orbital_strike", "Veronica Orbital Strike", "Calls down a massive sky-to-ground satellite laser", 2400, 90, 42.0f, 4),
    ARC_WHIP_LASH("arc_whip_lash", "Whiplash Dual Arc Whips", "Electrified plasma whips that shock & pull foes", 320, 14, 17.0f, 2),
    TEN_RINGS_BEAM("ten_rings_beam", "Makluan Ten Rings Barrage", "Cosmic multi-element blast of the Ten Rings", 1350, 48, 34.0f, 4),
    FLAMETHROWER("flamethrower", "Mark I Wrist Flamethrower", "Scorching thermal flame cone that ignites targets", 180, 10, 11.0f, 1),
    REPULSOR_SHOTGUN("repulsor_shotgun", "Tri-Beam Repulsor Scatter", "5-bolt wide repulsor blast with massive knockback", 340, 18, 16.0f, 2),
    CLUSTER_BOMB("cluster_bomb", "Jericho Micro-Cluster", "Launches 4 homing micro-bombs for chain explosions", 1150, 52, 22.0f, 3),
    GRAVITY_BEAM("gravity_beam", "Graviton Tractor Cannon", "Lifts & slams enemies inside a zero-G gravity vortex", 650, 32, 18.0f, 3),
    GAMMA_UNIBEAM("gamma_unibeam", "Gamma-Charged Hyper Unibeam", "Piercing emerald-gold hyper-beam with radiation burst", 1600, 60, 38.0f, 4),
    PROTON_CANNON("proton_cannon", "Shoulder Proton Cannon", "Colossal hyper-beam corridor that vaporizes everything", 2800, 100, 52.0f, 5);

    private final String id;
    private final String displayName;
    private final String description;
    private final int energyCost;
    private final int cooldownTicks;
    private final float baseDamage;
    private final int minReactorTier;

    SuitWeapon(String id, String displayName, String description, int energyCost, int cooldownTicks, float baseDamage, int minReactorTier) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.energyCost = energyCost;
        this.cooldownTicks = cooldownTicks;
        this.baseDamage = baseDamage;
        this.minReactorTier = minReactorTier;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getEnergyCost() { return energyCost; }
    public int getCooldownTicks() { return cooldownTicks; }
    public float getBaseDamage() { return baseDamage; }
    public int getMinReactorTier() { return minReactorTier; }

    public boolean isContinuous() {
        return switch (this) {
            case UNIBEAM, WRIST_LASER, CRYO_BEAM, FLAMETHROWER, SHOULDER_MINIGUN,
                 GAMMA_UNIBEAM, PROTON_CANNON, GRAVITY_BEAM, ARC_WHIP_LASH -> true;
            default -> false;
        };
    }

    public static SuitWeapon byId(String id) {
        for (SuitWeapon w : values()) {
            if (w.id.equals(id)) return w;
        }
        return null;
    }
}
