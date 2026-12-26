package com.pachecows.ironcraft.reactor;

public enum ReactorTier {
    MARK_I("mark_i", "Mark I Palladium Core", 10_000, 25, 1, 0x70D6FF),
    MARK_II("mark_ii", "Mark II Refined Palladium", 25_000, 60, 2, 0x5CE1E6),
    VIBRANIUM("vibranium", "Mark VI Vibranium Core", 75_000, 150, 3, 0x00F5D4),
    NANOTECH("nanotech", "RT-Node Nanotech Core", 200_000, 350, 4, 0x38B6FF),
    QUANTUM("quantum", "Uru-Quantum Core", 500_000, 800, 5, 0xB388FF);

    private final String id;
    private final String displayName;
    private final int baseCapacity;
    private final int baseRechargePerSec;
    private final int tier;
    private final int glowColor;

    ReactorTier(String id, String displayName, int baseCapacity, int baseRechargePerSec, int tier, int glowColor) {
        this.id = id;
        this.displayName = displayName;
        this.baseCapacity = baseCapacity;
        this.baseRechargePerSec = baseRechargePerSec;
        this.tier = tier;
        this.glowColor = glowColor;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public int getBaseCapacity() { return baseCapacity; }
    public int getBaseRechargePerSec() { return baseRechargePerSec; }
    public int getTier() { return tier; }
    public int getGlowColor() { return glowColor; }

    public static ReactorTier byId(String id) {
        for (ReactorTier t : values()) {
            if (t.id.equals(id)) return t;
        }
        return MARK_I;
    }
}
