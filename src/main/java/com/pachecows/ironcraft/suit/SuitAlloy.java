package com.pachecows.ironcraft.suit;

public enum SuitAlloy {
    SCRAP_IRON("scrap_iron", "Scrap Iron", "Cave-forged heavy iron plating (Mark I)", 1, 0, 1.15f, 0),
    GOLD_TITANIUM("gold_titanium", "Gold-Titanium Alloy", "Icing-resistant aerospace alloy (Mark III)", 2, 3, 1.00f, 2),
    VIBRANIUM_STEEL("vibranium_steel", "Vibranium-Steel Weave", "Kinetic-absorbing high-toughness plating", 3, 6, 0.90f, 4),
    NANOTECH("nanotech", "Nanotech Smart-Metal", "Self-mending programmable nanite matrix", 4, 8, 0.80f, 5),
    URU_ENCHANTED("uru_enchanted", "Uru-Enchanted Alloy", "Asgardian Uru forged for cosmic combat", 5, 10, 0.75f, 7),
    STEALTH_POLYMER("stealth_polymer", "Stealth Carbon-Polymer", "Ultra-light radar-absorbing composite", 3, 4, 0.70f, 2),
    ADAMANTIUM("adamantium", "Adamantium-Titanium Composite", "Virtually indestructible heavy combat alloy", 4, 15, 0.85f, 12),
    PROMETHIUM("promethium", "Promethium-X Alloy", "Thermal-absorbing alloy granting full fire & lava immunity", 3, 12, 0.80f, 8),
    SYMBIOTE_ENDO("symbiote_endo", "Endo-Sym Liquid Smart-Metal", "Superior liquid-metal self-repair & speed matrix", 4, 14, 0.72f, 10),
    MYSTERIUM("mysterium", "Mysterium Cosmic Alloy", "Anti-magic cosmic metal immune to poison & wither", 5, 17, 0.65f, 15);

    private final String id;
    private final String displayName;
    private final String description;
    private final int requiredReactorTier;
    private final int bonusArmor;
    private final float energyCostMultiplier;
    private final int bonusToughness;

    SuitAlloy(String id, String displayName, String description, int requiredReactorTier,
              int bonusArmor, float energyCostMultiplier, int bonusToughness) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.requiredReactorTier = requiredReactorTier;
        this.bonusArmor = bonusArmor;
        this.energyCostMultiplier = energyCostMultiplier;
        this.bonusToughness = bonusToughness;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getRequiredReactorTier() { return requiredReactorTier; }
    public int getBonusArmor() { return bonusArmor; }
    public float getEnergyCostMultiplier() { return energyCostMultiplier; }
    public int getBonusToughness() { return bonusToughness; }

    public static SuitAlloy byId(String id) {
        for (SuitAlloy a : values()) {
            if (a.id.equals(id)) return a;
        }
        return GOLD_TITANIUM;
    }

    public SuitAlloy next() {
        SuitAlloy[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
