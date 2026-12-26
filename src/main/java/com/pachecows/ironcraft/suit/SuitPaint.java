package com.pachecows.ironcraft.suit;

public enum SuitPaint {
    CLASSIC_RED_GOLD("classic_red_gold", "Classic Red & Gold", 0xB21818, 0xE6B83A, 0x66EEFF),
    MARK_I_STEEL("mark_i_steel", "Mark I Forged Steel", 0x6E7378, 0x45484C, 0xAEE8FF),
    SILVER_CENTURION("silver_centurion", "Silver Centurion", 0xB81D24, 0xD8DEE9, 0x70F0FF),
    STEALTH_BLACK("stealth_black", "Stealth Obsidian", 0x1E2229, 0x374151, 0x00F5FF),
    WAR_MACHINE("war_machine", "War Machine Gunmetal", 0x4A4F57, 0x26292E, 0xFF3B30),
    HULKBUSTER("hulkbuster", "Hulkbuster Crimson", 0x9B111E, 0xD4AF37, 0x88F4FF),
    PRODIGAL_SON("prodigal_son", "Mark XLII Prodigal Son", 0xD9B45A, 0x9E1B1B, 0x6CE5FF),
    SUPERIOR_CHROME("superior_chrome", "Superior Endo-Sym", 0xE2E8F0, 0x94A3B8, 0x38BDF8),
    IRON_PATRIOT("iron_patriot", "Iron Patriot", 0x1D4ED8, 0xDC2626, 0xF8FAFC),
    GODKILLER_URU("godkiller_uru", "Godkiller Uru", 0x3B1D7A, 0xF59E0B, 0xC084FC),
    RESCUE_BLUE("rescue_blue", "Rescue Cobalt & Silver", 0x1E3A8A, 0xCBD5E1, 0x38BDF8),
    THORBUSTER_ASGARD("thorbuster_asgard", "Thorbuster Asgardian", 0x1E293B, 0xFACC15, 0x60A5FA),
    STARBOOST_WHITE("starboost_white", "Starboost Orbital White", 0xF1F5F9, 0x1E293B, 0xF59E0B),
    HEARTBREAKER_RED("heartbreaker_red", "Heartbreaker Crimson", 0x991B1B, 0xFCD34D, 0x38BDF8),
    BLACK_GOLD_NOW("black_gold_now", "Model 42 Black & Gold", 0x111827, 0xF59E0B, 0xEF4444),
    IGOR_BLUE("igor_blue", "Mark XXXVIII Igor Steel-Blue", 0x1E3A5F, 0xCBD5E1, 0x67E8F9),
    COSMIC_IRON_GOD("cosmic_iron_god", "Cosmic Iron God Gold", 0xF59E0B, 0x7C3AED, 0xFDE047),
    IRON_SPIDER_GOLD("iron_spider_gold", "Iron Spider Crimson & Gold", 0xB91C1C, 0xFACC15, 0x38BDF8);

    private final String id;
    private final String displayName;
    private final int primaryColor;
    private final int secondaryColor;
    private final int glowColor;

    SuitPaint(String id, String displayName, int primaryColor, int secondaryColor, int glowColor) {
        this.id = id;
        this.displayName = displayName;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.glowColor = glowColor;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public int getPrimaryColor() { return primaryColor; }
    public int getSecondaryColor() { return secondaryColor; }
    public int getGlowColor() { return glowColor; }

    public static SuitPaint byId(String id) {
        for (SuitPaint p : values()) {
            if (p.id.equals(id)) return p;
        }
        return CLASSIC_RED_GOLD;
    }

    public SuitPaint next() {
        SuitPaint[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
