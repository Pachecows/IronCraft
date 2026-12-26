package com.pachecows.ironcraft.suit;

import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.reactor.ReactorMod;

import java.util.ArrayList;
import java.util.List;

/**
 * Live Stark Suit Engineering System:
 * Calculates Power Load (MW) vs Reactor Output, Suit Weight Class & Flight Agility,
 * Combat Rating (C -> S+), and 6 discoverable Engineering Synergies!
 */
public class SuitEngineering {
    public enum Synergy {
        ARC_OVERLOAD("ARC OVERLOAD", "+25% Electric Dmg & Chain Shock", 0x38BDF8),
        PYRO_VANGUARD("PYRO-VANGUARD", "+30% vs Burning & Thermal Recharge", 0xF97316),
        UNSTOPPABLE_JUGGERNAUT("JUGGERNAUT", "Heavy Stomp Shockwaves & Tank", 0xF59E0B),
        GHOST_PROTOCOL("GHOST PROTOCOL", "2x Ambush Crit from Cloak", 0xC084FC),
        BLEEDING_EDGE("BLEEDING EDGE", "Blade Lifesteal & Faster Cooldowns", 0x10B981),
        COSMIC_GODBUSTER("COSMIC GODBUSTER", "+30% Cosmic Beam & Ultimate Power", 0xE879F9);

        public final String label;
        public final String bonus;
        public final int color;

        Synergy(String label, String bonus, int color) {
            this.label = label;
            this.bonus = bonus;
            this.color = color;
        }
    }

    public record Report(
        int powerUsedMw,
        int powerBudgetMw,
        int weightScore,
        String weightClass,
        float agilityMultiplier,
        String combatGrade,
        List<Synergy> synergies
    ) {
        public boolean isOverloaded() { return powerUsedMw > powerBudgetMw; }
        public boolean hasSynergy(Synergy s) { return synergies.contains(s); }
    }

    public static Report analyze(SuitData suit, ReactorData reactor) {
        if (suit == null) {
            return new Report(0, 100, 0, "NONE", 1.0f, "C", List.of());
        }

        // 1. Power Load (MW)
        int used = 20;
        for (SuitWeapon w : suit.getWeapons()) used += 12 + w.getMinReactorTier() * 10;
        for (SuitAbility a : suit.getAbilities()) used += 8 + a.getMinReactorTier() * 8;
        used += switch (suit.getScale()) {
            case HULKBUSTER -> 45;
            case HEAVY -> 20;
            default -> 0;
        };

        // Reactor Output Budget (MW)
        int budget = 80;
        if (reactor != null) {
            budget = switch (reactor.getTier()) {
                case MARK_I -> 110;
                case MARK_II -> 180;
                case VIBRANIUM -> 290;
                case NANOTECH -> 460;
                case QUANTUM -> 720;
            };
            budget += reactor.modIds().size() * 45;
        }

        // 2. Weight & Flight Agility
        int weight = switch (suit.getScale()) {
            case HULKBUSTER -> 55;
            case HEAVY -> 30;
            default -> 12;
        };
        weight += switch (suit.getAlloy()) {
            case STEALTH_POLYMER -> 4;
            case NANOTECH, SYMBIOTE_ENDO -> 10;
            case GOLD_TITANIUM -> 14;
            case VIBRANIUM_STEEL, PROMETHIUM -> 20;
            case ADAMANTIUM, URU_ENCHANTED, MYSTERIUM -> 28;
            default -> 22;
        };
        weight += suit.weaponIds().size() * 3 + suit.abilityIds().size() * 2;

        String weightClass;
        float agility;
        if (weight <= 34) { weightClass = "ULTRALIGHT"; agility = 1.25f; }
        else if (weight <= 58) { weightClass = "BALANCED"; agility = 1.08f; }
        else if (weight <= 82) { weightClass = "HEAVY"; agility = 0.96f; }
        else { weightClass = "JUGGERNAUT"; agility = 0.88f; }

        // 3. Discoverable Engineering Synergies (6 Combos!)
        List<Synergy> syn = new ArrayList<>();
        if ((suit.hasWeapon(SuitWeapon.ARC_WHIP_LASH) || suit.hasAbility(SuitAbility.ARC_DEFLECTOR) || suit.hasAbility(SuitAbility.SHOCK_AURA))
            && (suit.hasAbility(SuitAbility.LIGHTNING_ABSORB) || (reactor != null && reactor.hasMod(ReactorMod.TESLA_MATRIX)))) {
            syn.add(Synergy.ARC_OVERLOAD);
        }
        if (suit.getAlloy() == SuitAlloy.PROMETHIUM
            && (suit.hasWeapon(SuitWeapon.FLAMETHROWER) || suit.hasAbility(SuitAbility.LAVA_WALKER))) {
            syn.add(Synergy.PYRO_VANGUARD);
        }
        if (suit.getScale() == SuitScale.HULKBUSTER
            && suit.hasAbility(SuitAbility.HULKBUSTER_SERVOS)
            && (suit.hasAbility(SuitAbility.AEGIS_DOME) || suit.hasAbility(SuitAbility.REINFORCED_PLATING))) {
            syn.add(Synergy.UNSTOPPABLE_JUGGERNAUT);
        }
        if (suit.getAlloy() == SuitAlloy.STEALTH_POLYMER
            && suit.hasAbility(SuitAbility.STEALTH_CLOAK)
            && (suit.hasWeapon(SuitWeapon.EMP_PULSE) || suit.hasAbility(SuitAbility.QUANTUM_PHASE))) {
            syn.add(Synergy.GHOST_PROTOCOL);
        }
        if ((suit.getAlloy() == SuitAlloy.NANOTECH || suit.getAlloy() == SuitAlloy.SYMBIOTE_ENDO)
            && suit.hasWeapon(SuitWeapon.ENERGY_BLADE)
            && (suit.hasAbility(SuitAbility.NANO_REPAIR) || suit.hasAbility(SuitAbility.SELF_REPAIR_II))) {
            syn.add(Synergy.BLEEDING_EDGE);
        }
        if ((suit.getAlloy() == SuitAlloy.URU_ENCHANTED || suit.getAlloy() == SuitAlloy.MYSTERIUM)
            && (suit.hasWeapon(SuitWeapon.PROTON_CANNON) || suit.hasWeapon(SuitWeapon.ORBITAL_STRIKE))
            && (suit.hasAbility(SuitAbility.GODBUSTER_OVERCLOCK) || suit.hasAbility(SuitAbility.PHOENIX_PROTOCOL))) {
            syn.add(Synergy.COSMIC_GODBUSTER);
        }

        // 4. Overall Combat Grade (C -> S+)
        int score = suit.getAlloy().getBonusArmor() * 3
            + suit.weaponIds().size() * 8
            + suit.abilityIds().size() * 6
            + syn.size() * 25
            + suit.getMasteryLevel() * 5
            - (used > budget ? 25 : 0);
        String grade = score >= 175 ? "S+" : (score >= 135 ? "S" : (score >= 95 ? "A" : (score >= 60 ? "B" : "C")));

        return new Report(used, budget, weight, weightClass, agility, grade, List.copyOf(syn));
    }
}
