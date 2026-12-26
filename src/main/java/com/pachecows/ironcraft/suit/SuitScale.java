package com.pachecows.ironcraft.suit;

public enum SuitScale {
    STANDARD("standard", "Standard Frame (1.0x)", 0.0, 0.0, 0),
    HEAVY("heavy", "Heavy Tactical (1.2x)", 0.20, 0.30, 2),
    HULKBUSTER("hulkbuster", "Hulkbuster Mech (1.65x)", 0.65, 0.65, 5);

    private final String id;
    private final String displayName;
    private final double scaleBonus;
    private final double stepBonus;
    private final int bonusArmor;

    SuitScale(String id, String displayName, double scaleBonus, double stepBonus, int bonusArmor) {
        this.id = id;
        this.displayName = displayName;
        this.scaleBonus = scaleBonus;
        this.stepBonus = stepBonus;
        this.bonusArmor = bonusArmor;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public double getScaleBonus() { return scaleBonus; }
    public double getStepBonus() { return stepBonus; }
    public int getBonusArmor() { return bonusArmor; }

    public static SuitScale byId(String id) {
        for (SuitScale s : values()) {
            if (s.id.equals(id)) return s;
        }
        return STANDARD;
    }

    public SuitScale next() {
        SuitScale[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
