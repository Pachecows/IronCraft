package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.registry.ModBlocks;
import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.suit.SuitAbility;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class StarkFabricationRecipes {
    public static final int CAT_REACTORS = 0;
    public static final int CAT_MODS = 1;
    public static final int CAT_WEAPONS = 2;
    public static final int CAT_TECH = 3;
    public static final int CAT_ALLOYS = 4;
    public static final int CAT_SUITS = 5;

    public record Ingredient(Item item, int count) {}
    public record Recipe(String id, int category, String name, Item output, int outputCount, List<Ingredient> ingredients) {}

    public static final List<Recipe> ALL = buildAll();

    private static List<Recipe> buildAll() {
        List<Recipe> r = new ArrayList<>();

        // --- ARC REACTORS ---
        r.add(new Recipe("arc_mark_i", CAT_REACTORS, "Mark I Palladium Core", ModItems.ARC_REACTOR_MARK_I, 1,
            List.of(new Ingredient(Items.IRON_INGOT, 4), new Ingredient(Items.COPPER_INGOT, 4), new Ingredient(ModItems.PALLADIUM_INGOT, 2))));
        r.add(new Recipe("arc_mark_ii", CAT_REACTORS, "Mark II Refined Core", ModItems.ARC_REACTOR_MARK_II, 1,
            List.of(new Ingredient(ModItems.ARC_REACTOR_MARK_I, 1), new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("arc_vibranium", CAT_REACTORS, "Mark VI Vibranium Core", ModItems.ARC_REACTOR_VIBRANIUM, 1,
            List.of(new Ingredient(ModItems.ARC_REACTOR_MARK_II, 1), new Ingredient(ModItems.VIBRANIUM_INGOT, 4), new Ingredient(Items.GLOWSTONE_DUST, 4))));
        r.add(new Recipe("arc_nanotech", CAT_REACTORS, "RT-Node Nanotech Core", ModItems.ARC_REACTOR_NANOTECH, 1,
            List.of(new Ingredient(ModItems.ARC_REACTOR_VIBRANIUM, 1), new Ingredient(ModItems.NANOTECH_CLUSTER, 4), new Ingredient(ModItems.STARK_CIRCUIT, 4))));
        r.add(new Recipe("arc_quantum", CAT_REACTORS, "Uru-Quantum Core", ModItems.ARC_REACTOR_QUANTUM, 1,
            List.of(new Ingredient(ModItems.ARC_REACTOR_NANOTECH, 1), new Ingredient(ModItems.URU_INGOT, 4), new Ingredient(Items.NETHER_STAR, 1))));

        // --- REACTOR MODS ---
        r.add(new Recipe("mod_cap_i", CAT_MODS, "Capacitor Bank Mk.I", ModItems.MOD_CAPACITOR_I, 1,
            List.of(new Ingredient(Items.REDSTONE_BLOCK, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_cap_ii", CAT_MODS, "Capacitor Bank Mk.II", ModItems.MOD_CAPACITOR_II, 1,
            List.of(new Ingredient(ModItems.MOD_CAPACITOR_I, 1), new Ingredient(Items.DIAMOND, 4))));
        r.add(new Recipe("mod_cap_iii", CAT_MODS, "Capacitor Bank Mk.III", ModItems.MOD_CAPACITOR_III, 1,
            List.of(new Ingredient(ModItems.MOD_CAPACITOR_II, 1), new Ingredient(ModItems.VIBRANIUM_INGOT, 2), new Ingredient(ModItems.NANOTECH_CLUSTER, 1))));
        r.add(new Recipe("mod_super", CAT_MODS, "Superconductor Coils", ModItems.MOD_SUPERCONDUCTOR, 1,
            List.of(new Ingredient(Items.QUARTZ, 6), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_dynamo", CAT_MODS, "Kinetic & Lightning Dynamo", ModItems.MOD_KINETIC_DYNAMO, 1,
            List.of(new Ingredient(Items.LIGHTNING_ROD, 2), new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_solar", CAT_MODS, "Solar Collector Array", ModItems.MOD_SOLAR_ARRAY, 1,
            List.of(new Ingredient(Items.DAYLIGHT_DETECTOR, 2), new Ingredient(Items.GOLD_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 1))));
        r.add(new Recipe("mod_overclock", CAT_MODS, "Overclock Core", ModItems.MOD_OVERCLOCK_CORE, 1,
            List.of(new Ingredient(Items.BLAZE_POWDER, 6), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_tesla", CAT_MODS, "Dynamo Tesla Matrix", ModItems.MOD_TESLA_MATRIX, 1,
            List.of(new Ingredient(Items.LIGHTNING_ROD, 4), new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 4))));
        r.add(new Recipe("mod_vib_matrix", CAT_MODS, "Ultron Vibranium Matrix", ModItems.MOD_VIBRANIUM_MATRIX, 1,
            List.of(new Ingredient(ModItems.VIBRANIUM_INGOT, 4), new Ingredient(ModItems.NANOTECH_CLUSTER, 2), new Ingredient(ModItems.MOD_CAPACITOR_III, 1))));
        r.add(new Recipe("mod_makluan", CAT_MODS, "Makluan Ring Amplifier", ModItems.MOD_MAKLUAN_AMPLIFIER, 1,
            List.of(new Ingredient(ModItems.URU_INGOT, 2), new Ingredient(ModItems.MOD_OVERCLOCK_CORE, 1), new Ingredient(Items.NETHER_STAR, 1))));
        r.add(new Recipe("mod_aegis_shield", CAT_MODS, "Aegis Shield Matrix", ModItems.MOD_AEGIS_SHIELD_MATRIX, 1,
            List.of(new Ingredient(Items.SHIELD, 2), new Ingredient(ModItems.VIBRANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 3))));
        r.add(new Recipe("mod_ti_armor", CAT_MODS, "Titanium-X Protection Core", ModItems.MOD_TITANIUM_ARMOR_CORE, 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(Items.IRON_BLOCK, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_blast_damp", CAT_MODS, "Concussive Blast Dampener", ModItems.MOD_BLAST_DAMPENER, 1,
            List.of(new Ingredient(Items.OBSIDIAN, 4), new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 3), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_nano_barrier", CAT_MODS, "Nanotech Auto-Barrier Core", ModItems.MOD_NANO_BARRIER_CORE, 1,
            List.of(new Ingredient(ModItems.NANOTECH_CLUSTER, 2), new Ingredient(ModItems.VIBRANIUM_INGOT, 2), new Ingredient(Items.TOTEM_OF_UNDYING, 1))));
        r.add(new Recipe("mod_quantum_siphon", CAT_MODS, "Quantum Void Siphon", ModItems.MOD_QUANTUM_SIPHON, 1,
            List.of(new Ingredient(ModItems.URU_INGOT, 2), new Ingredient(ModItems.NANOTECH_CLUSTER, 2), new Ingredient(Items.ENDER_EYE, 4))));
        r.add(new Recipe("mod_arc_overdrive", CAT_MODS, "Triple-Core Overdrive", ModItems.MOD_ARC_OVERDRIVE, 1,
            List.of(new Ingredient(ModItems.MOD_OVERCLOCK_CORE, 1), new Ingredient(ModItems.NANOTECH_CLUSTER, 2), new Ingredient(Items.BLAZE_ROD, 4))));
        r.add(new Recipe("mod_thermal_harv", CAT_MODS, "Pyro-Thermal Harvester", ModItems.MOD_THERMAL_HARVESTER, 1,
            List.of(new Ingredient(Items.MAGMA_BLOCK, 4), new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 3), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_bio_sync", CAT_MODS, "Bio-Sync Life Regulator", ModItems.MOD_BIO_SYNC_REGULATOR, 1,
            List.of(new Ingredient(Items.GOLDEN_APPLE, 2), new Ingredient(ModItems.VIBRANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_graviton", CAT_MODS, "Graviton Flight Stabilizer", ModItems.MOD_GRAVITON_STABILIZER, 1,
            List.of(new Ingredient(Items.PHANTOM_MEMBRANE, 4), new Ingredient(ModItems.VIBRANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_omega_cap", CAT_MODS, "Omega Stark Capacitor", ModItems.MOD_OMEGA_CAPACITOR, 1,
            List.of(new Ingredient(ModItems.MOD_CAPACITOR_III, 2), new Ingredient(ModItems.URU_INGOT, 2), new Ingredient(Items.NETHER_STAR, 1))));
        r.add(new Recipe("mod_plasma_foc", CAT_MODS, "Plasma Lens Focuser", ModItems.MOD_PLASMA_FOCUSER, 1,
            List.of(new Ingredient(Items.AMETHYST_SHARD, 4), new Ingredient(ModItems.VIBRANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_rapid_cyc", CAT_MODS, "Hyper-Rapid Weapon Cycler", ModItems.MOD_RAPID_CYCLER, 1,
            List.of(new Ingredient(Items.REDSTONE_BLOCK, 2), new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 3), new Ingredient(ModItems.STARK_CIRCUIT, 3))));
        r.add(new Recipe("mod_cryo_cool", CAT_MODS, "Liquid Nitrogen Coolant", ModItems.MOD_CRYO_COOLANT, 1,
            List.of(new Ingredient(Items.BLUE_ICE, 4), new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mod_gamma_bat", CAT_MODS, "Gamma-Ray Power Cell", ModItems.MOD_GAMMA_BATTERY, 1,
            List.of(new Ingredient(Items.EMERALD_BLOCK, 2), new Ingredient(ModItems.NANOTECH_CLUSTER, 2), new Ingredient(ModItems.STARK_CIRCUIT, 4))));
        r.add(new Recipe("mod_cosmic_cond", CAT_MODS, "Asgardian Cosmic Conduit", ModItems.MOD_COSMIC_CONDUIT, 1,
            List.of(new Ingredient(ModItems.URU_INGOT, 3), new Ingredient(ModItems.NANOTECH_CLUSTER, 2), new Ingredient(Items.BEACON, 1))));
        r.add(new Recipe("mod_infinity_cell", CAT_MODS, "Synthetic Infinity Power Cell", ModItems.MOD_INFINITY_CELL, 1,
            List.of(new Ingredient(ModItems.MOD_OMEGA_CAPACITOR, 1), new Ingredient(ModItems.URU_INGOT, 4), new Ingredient(Items.NETHER_STAR, 2))));

        // --- WEAPON MODULES (ALL 12) ---
        for (SuitWeapon w : SuitWeapon.values()) {
            Item tierMat = switch (w.getMinReactorTier()) {
                case 1 -> ModItems.PALLADIUM_INGOT;
                case 2 -> ModItems.GOLD_TITANIUM_INGOT;
                case 3 -> ModItems.VIBRANIUM_INGOT;
                default -> ModItems.NANOTECH_CLUSTER;
            };
            Item catalyst = switch (w) {
                case MICRO_MISSILES, TANK_BUSTER -> Items.TNT;
                case WRIST_LASER, UNIBEAM -> Items.BLAZE_ROD;
                case CRYO_BEAM -> Items.BLUE_ICE;
                case EMP_PULSE, SONIC_DISRUPTOR -> Items.ECHO_SHARD;
                case SHOULDER_MINIGUN -> Items.IRON_BLOCK;
                case ORBITAL_STRIKE -> Items.BEACON;
                default -> Items.REDSTONE_BLOCK;
            };
            r.add(new Recipe("wpn_" + w.getId(), CAT_WEAPONS, w.getDisplayName(), ModItems.WEAPON_MODULES.get(w), 1,
                List.of(new Ingredient(tierMat, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(catalyst, 1))));
        }

        // --- TECH MODULES (ALL 14) ---
        for (SuitAbility a : SuitAbility.values()) {
            Item tierMat = switch (a.getMinReactorTier()) {
                case 1 -> ModItems.PALLADIUM_INGOT;
                case 2 -> ModItems.GOLD_TITANIUM_INGOT;
                case 3 -> ModItems.VIBRANIUM_INGOT;
                default -> ModItems.NANOTECH_CLUSTER;
            };
            Item catalyst = switch (a) {
                case FLIGHT -> Items.FIREWORK_ROCKET;
                case ENERGY_SHIELD -> Items.SHIELD;
                case STEALTH_CLOAK -> Items.AMETHYST_SHARD;
                case HULKBUSTER_SERVOS -> Items.PISTON;
                case LIFE_SUPPORT -> Items.GOLDEN_APPLE;
                case THERMAL_OPTICS -> Items.SPYGLASS;
                case NANO_REPAIR, NANO_MEDBAY -> Items.GLISTERING_MELON_SLICE;
                case LIGHTNING_ABSORB -> Items.LIGHTNING_ROD;
                case HYDRO_THRUSTERS -> Items.HEART_OF_THE_SEA;
                default -> Items.REDSTONE;
            };
            r.add(new Recipe("tech_" + a.getId(), CAT_TECH, a.getDisplayName(), ModItems.TECH_MODULES.get(a), 1,
                List.of(new Ingredient(tierMat, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(catalyst, 1))));
        }

        // --- ALLOYS & COMPONENTS ---
        r.add(new Recipe("alloy_circuit", CAT_ALLOYS, "Stark Micro-Circuit (x2)", ModItems.STARK_CIRCUIT, 2,
            List.of(new Ingredient(Items.REDSTONE, 4), new Ingredient(Items.GOLD_INGOT, 2), new Ingredient(Items.COPPER_INGOT, 2))));
        r.add(new Recipe("alloy_palladium", CAT_ALLOYS, "Palladium Ingot (x2)", ModItems.PALLADIUM_INGOT, 2,
            List.of(new Ingredient(Items.IRON_INGOT, 4), new Ingredient(Items.DIAMOND, 1))));
        r.add(new Recipe("alloy_gold_ti", CAT_ALLOYS, "Gold-Titanium Alloy (x2)", ModItems.GOLD_TITANIUM_INGOT, 2,
            List.of(new Ingredient(Items.GOLD_INGOT, 2), new Ingredient(Items.IRON_INGOT, 2), new Ingredient(ModItems.PALLADIUM_INGOT, 1))));
        r.add(new Recipe("alloy_vib", CAT_ALLOYS, "Vibranium Ingot", ModItems.VIBRANIUM_INGOT, 1,
            List.of(new Ingredient(Items.AMETHYST_SHARD, 4), new Ingredient(ModItems.PALLADIUM_INGOT, 2), new Ingredient(Items.NETHERITE_SCRAP, 1))));
        r.add(new Recipe("alloy_nano", CAT_ALLOYS, "Nanotech Cluster", ModItems.NANOTECH_CLUSTER, 1,
            List.of(new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.ENDER_PEARL, 2), new Ingredient(ModItems.VIBRANIUM_INGOT, 1))));
        r.add(new Recipe("alloy_uru", CAT_ALLOYS, "Uru Ingot", ModItems.URU_INGOT, 1,
            List.of(new Ingredient(Items.NETHERITE_INGOT, 1), new Ingredient(Items.BLAZE_ROD, 2), new Ingredient(ModItems.VIBRANIUM_INGOT, 2))));

        // --- SUIT & HALL OF ARMOR ---
        r.add(new Recipe("suit_station", CAT_SUITS, "Stark Armor Station", ModBlocks.STARK_ARMOR_STATION.asItem(), 1,
            List.of(new Ingredient(Items.IRON_BLOCK, 2), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.SMITHING_TABLE, 1))));
        r.add(new Recipe("suit_helmet", CAT_SUITS, "Modular Iron Helmet", ModItems.IRON_SUIT_HELMET, 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 5), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("suit_chest", CAT_SUITS, "Modular Iron Chestplate", ModItems.IRON_SUIT_CHESTPLATE, 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 8), new Ingredient(ModItems.STARK_CIRCUIT, 3))));
        r.add(new Recipe("suit_legs", CAT_SUITS, "Modular Iron Leggings", ModItems.IRON_SUIT_LEGGINGS, 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 7), new Ingredient(ModItems.STARK_CIRCUIT, 1))));
        r.add(new Recipe("suit_boots", CAT_SUITS, "Modular Iron Boots", ModItems.IRON_SUIT_BOOTS, 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(Items.REDSTONE, 4))));
        r.add(new Recipe("hall_stand", CAT_SUITS, "Stark Armor Stand", ModBlocks.STARK_ARMOR_STAND.asItem(), 1,
            List.of(new Ingredient(Items.ARMOR_STAND, 1), new Ingredient(Items.IRON_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("hall_gantry", CAT_SUITS, "Hall of Armor Gantry Pad", ModBlocks.STARK_GANTRY_CONTROLLER.asItem(), 1,
            List.of(new Ingredient(Items.IRON_BLOCK, 3), new Ingredient(Items.PISTON, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(ModItems.ARC_REACTOR_MARK_I, 1))));
        r.add(new Recipe("tech_accelerator", CAT_SUITS, "Particle Accelerator Core", ModBlocks.PARTICLE_ACCELERATOR.asItem(), 1,
            List.of(new Ingredient(Items.IRON_BLOCK, 2), new Ingredient(Items.BEACON, 1), new Ingredient(ModItems.STARK_CIRCUIT, 4))));
        r.add(new Recipe("item_elixir", CAT_ALLOYS, "Chlorophyll Detox Elixir", ModItems.CHLOROPHYLL_ELIXIR, 2,
            List.of(new Ingredient(Items.GLASS_BOTTLE, 1), new Ingredient(Items.GREEN_DYE, 2), new Ingredient(Items.APPLE, 1))));
        r.add(new Recipe("item_veronica", CAT_SUITS, "Veronica Hulkbuster Beacon", ModItems.VERONICA_BEACON, 1,
            List.of(new Ingredient(ModItems.ARC_REACTOR_NANOTECH, 1), new Ingredient(ModItems.VIBRANIUM_INGOT, 4), new Ingredient(Items.BEACON, 1))));
        r.add(new Recipe("pad_veronica", CAT_SUITS, "Veronica Orbital Launch Pad", ModBlocks.VERONICA_LAUNCH_PAD.asItem(), 1,
            List.of(new Ingredient(Items.IRON_BLOCK, 4), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.BEACON, 1))));
        r.add(new Recipe("block_supercharger", CAT_SUITS, "Stark Arc Supercharger", ModBlocks.STARK_SUPERCHARGER.asItem(), 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.REDSTONE_BLOCK, 2), new Ingredient(Items.LIGHTNING_ROD, 2))));
        r.add(new Recipe("block_holo_table", CAT_SUITS, "Stark Hologram Command Table", ModBlocks.STARK_HOLO_TABLE.asItem(), 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.GLASS, 4), new Ingredient(Items.BEACON, 1))));
        r.add(new Recipe("item_workshop_pod", CAT_SUITS, "Stark Instant Workshop Pod", ModItems.STARK_WORKSHOP_POD, 1,
            List.of(new Ingredient(ModBlocks.STARK_ARMOR_STATION.asItem(), 1), new Ingredient(ModBlocks.STARK_FABRICATION_TABLE.asItem(), 1), new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 8), new Ingredient(ModItems.STARK_CIRCUIT, 6))));
        r.add(new Recipe("item_briefcase", CAT_SUITS, "Mark V Portable Briefcase", ModItems.SUIT_BRIEFCASE, 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 6), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.RED_DYE, 2))));
        r.add(new Recipe("item_threat_beacon", CAT_SUITS, "Stark Threat Raid Beacon", ModItems.STARK_THREAT_BEACON, 1,
            List.of(new Ingredient(ModItems.VIBRANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.REDSTONE_BLOCK, 2))));
        r.add(new Recipe("item_nano_gauntlet", CAT_SUITS, "Endgame Mark LXXXV Nano-Gauntlet", ModItems.NANO_GAUNTLET, 1,
            List.of(new Ingredient(ModItems.URU_INGOT, 4), new Ingredient(ModItems.NANOTECH_CLUSTER, 6), new Ingredient(Items.NETHER_STAR, 2), new Ingredient(ModItems.MANDARIN_TEN_RINGS, 1))));
        r.add(new Recipe("block_giant_arc", CAT_SUITS, "Giant Stark Industries Arc Reactor", ModBlocks.GIANT_ARC_REACTOR.asItem(), 1,
            List.of(new Ingredient(ModItems.ARC_REACTOR_VIBRANIUM, 1), new Ingredient(ModItems.VIBRANIUM_INGOT, 6), new Ingredient(Items.BEACON, 1), new Ingredient(ModItems.STARK_CIRCUIT, 6))));
        r.add(new Recipe("block_turret", CAT_SUITS, "Stark Laser Defense Turret", ModBlocks.STARK_DEFENSE_TURRET.asItem(), 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.DISPENSER, 1), new Ingredient(Items.REDSTONE_BLOCK, 1))));
        r.add(new Recipe("item_bp_disk", CAT_SUITS, "Stark CAD Blueprint Disk", ModItems.SUIT_BLUEPRINT_DISK, 1,
            List.of(new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(Items.IRON_INGOT, 2), new Ingredient(Items.BLUE_DYE, 1))));
        r.add(new Recipe("item_shield_contract", CAT_SUITS, "S.H.I.E.L.D. Bounty Contract", ModItems.SHIELD_CONTRACT, 1,
            List.of(new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(Items.PAPER, 2), new Ingredient(Items.GOLD_INGOT, 2))));
        r.add(new Recipe("block_forcefield", CAT_SUITS, "Stark Base Forcefield Generator", ModBlocks.STARK_FORCEFIELD_GENERATOR.asItem(), 1,
            List.of(new Ingredient(ModItems.VIBRANIUM_INGOT, 4), new Ingredient(Items.BEACON, 1), new Ingredient(Items.SHIELD, 2), new Ingredient(ModItems.STARK_CIRCUIT, 4))));
        r.add(new Recipe("block_quantum_pad", CAT_SUITS, "Stark Quantum Teleport Pad", ModBlocks.STARK_QUANTUM_PAD.asItem(), 2,
            List.of(new Ingredient(ModItems.NANOTECH_CLUSTER, 2), new Ingredient(Items.ENDER_EYE, 4), new Ingredient(ModItems.STARK_CIRCUIT, 4))));
        r.add(new Recipe("block_elevator", CAT_SUITS, "Stark Repulsor Elevator Pad (x2)", ModBlocks.STARK_ELEVATOR.asItem(), 2,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(Items.PISTON, 2), new Ingredient(Items.REDSTONE, 4))));
        r.add(new Recipe("item_nano_sword", CAT_WEAPONS, "Nanotech Energy Greatsword", ModItems.STARK_NANO_SWORD, 1,
            List.of(new Ingredient(ModItems.NANOTECH_CLUSTER, 3), new Ingredient(ModItems.VIBRANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 4))));
        r.add(new Recipe("item_arc_battery", CAT_REACTORS, "Emergency Arc Battery Cell (x2)", ModItems.ARC_BATTERY_CELL, 2,
            List.of(new Ingredient(ModItems.PALLADIUM_INGOT, 2), new Ingredient(Items.REDSTONE_BLOCK, 1), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("item_supply_flare", CAT_SUITS, "Stark Orbital Supply Flare", ModItems.STARK_SUPPLY_FLARE, 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(Items.FIREWORK_ROCKET, 2), new Ingredient(Items.REDSTONE, 4))));
        r.add(new Recipe("item_edith", CAT_SUITS, "E.D.I.T.H. Tactical Glasses", ModItems.EDITH_GLASSES, 1,
            List.of(new Ingredient(ModItems.VIBRANIUM_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.GLASS_PANE, 2), new Ingredient(Items.ENDER_EYE, 1))));
        r.add(new Recipe("item_time_gps", CAT_SUITS, "Quantum Time-GPS Wristband", ModItems.QUANTUM_TIME_GPS, 1,
            List.of(new Ingredient(ModItems.NANOTECH_CLUSTER, 2), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.ENDER_PEARL, 4), new Ingredient(Items.CLOCK, 1))));
        r.add(new Recipe("block_trophy_pedestal", CAT_SUITS, "Stark Expo Holo-Pedestal", ModBlocks.STARK_TROPHY_PEDESTAL.asItem(), 1,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(Items.GLASS, 2))));
        r.add(new Recipe("item_stark_manual", CAT_SUITS, "Stark OS Field Manual", ModItems.STARK_MANUAL, 1,
            List.of(new Ingredient(Items.BOOK, 1), new Ingredient(Items.REDSTONE, 1))));
        r.add(new Recipe("block_dume_bot", CAT_SUITS, "DUM-E Workshop Robot Arm", ModBlocks.STARK_DUME_BOT.asItem(), 1,
            List.of(new Ingredient(Items.IRON_BLOCK, 1), new Ingredient(Items.PISTON, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(Items.COPPER_INGOT, 2))));
        r.add(new Recipe("block_boost_ring", CAT_SUITS, "Stark Sky-Highway Boost Ring (x2)", ModBlocks.STARK_BOOST_RING.asItem(), 2,
            List.of(new Ingredient(ModItems.GOLD_TITANIUM_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 2), new Ingredient(Items.GLOWSTONE_DUST, 4))));
        r.add(new Recipe("boss_inf_ultron", CAT_SUITS, "Infinite Ultron Secret Boss Summon", ModItems.INFINITE_ULTRON_SUMMON, 1,
            List.of(new Ingredient(ModItems.ULTRON_PRIME_SUMMON, 1), new Ingredient(ModItems.URU_INGOT, 4), new Ingredient(Items.NETHER_STAR, 2))));
        r.add(new Recipe("mb_launch_casing", CAT_SUITS, "Launch Deck Plating (x4)", ModBlocks.LAUNCH_PAD_CASING.asItem(), 4,
            List.of(new Ingredient(Items.IRON_INGOT, 6), new Ingredient(ModItems.STARK_CIRCUIT, 1), new Ingredient(Items.YELLOW_DYE, 1))));
        r.add(new Recipe("mb_thruster_vent", CAT_SUITS, "Orbital Exhaust Vent (x4)", ModBlocks.ORBITAL_THRUSTER_VENT.asItem(), 4,
            List.of(new Ingredient(Items.IRON_BARS, 4), new Ingredient(Items.IRON_INGOT, 4), new Ingredient(Items.BLAZE_POWDER, 2))));
        r.add(new Recipe("mb_accel_coil", CAT_SUITS, "Accelerator Coil (x4)", ModBlocks.ACCELERATOR_COIL.asItem(), 4,
            List.of(new Ingredient(Items.COPPER_INGOT, 6), new Ingredient(Items.REDSTONE, 4), new Ingredient(ModItems.STARK_CIRCUIT, 1))));
        r.add(new Recipe("mb_prism_pillar", CAT_SUITS, "Prism Emitter Node (x4)", ModBlocks.PRISM_EMITTER_PILLAR.asItem(), 4,
            List.of(new Ingredient(Items.GLASS, 4), new Ingredient(Items.AMETHYST_SHARD, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("mb_titanium_casing", CAT_SUITS, "Stark Titanium Floor (x4)", ModBlocks.STARK_TITANIUM_CASING.asItem(), 4,
            List.of(new Ingredient(Items.IRON_INGOT, 6), new Ingredient(Items.QUARTZ, 2), new Ingredient(ModItems.STARK_CIRCUIT, 1))));
        r.add(new Recipe("mb_gantry_pylon", CAT_SUITS, "Gantry Servo Base (x4)", ModBlocks.GANTRY_SERVO_PYLON.asItem(), 4,
            List.of(new Ingredient(Items.PISTON, 2), new Ingredient(Items.GOLD_INGOT, 2), new Ingredient(ModItems.STARK_CIRCUIT, 2))));
        r.add(new Recipe("boss_monger", CAT_SUITS, "Iron Monger Boss Summon", ModItems.IRON_MONGER_SUMMON, 1,
            List.of(new Ingredient(Items.IRON_BLOCK, 4), new Ingredient(ModItems.ARC_REACTOR_MARK_I, 1))));
        r.add(new Recipe("boss_ultron", CAT_SUITS, "Ultron Prime Boss Summon", ModItems.ULTRON_PRIME_SUMMON, 1,
            List.of(new Ingredient(ModItems.VIBRANIUM_INGOT, 4), new Ingredient(ModItems.STARK_CIRCUIT, 4), new Ingredient(Items.REDSTONE_BLOCK, 2))));

        return List.copyOf(r);
    }

    public static List<Recipe> byCategory(int cat) {
        return ALL.stream().filter(r -> r.category() == cat).toList();
    }

    public static Recipe byId(String id) {
        for (Recipe r : ALL) if (r.id().equals(id)) return r;
        return null;
    }

    public static int countItem(PlayerEntity player, Item item) {
        int total = 0;
        var inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(item)) total += s.getCount();
        }
        return total;
    }

    public static boolean canCraft(PlayerEntity player, Recipe recipe) {
        if (player.getAbilities().creativeMode) return true;
        for (Ingredient ing : recipe.ingredients()) {
            if (countItem(player, ing.item()) < ing.count()) return false;
        }
        return true;
    }

    public static boolean consumeAndCraft(PlayerEntity player, Recipe recipe) {
        if (!canCraft(player, recipe)) return false;
        if (!player.getAbilities().creativeMode) {
            var inv = player.getInventory();
            for (Ingredient ing : recipe.ingredients()) {
                int remaining = ing.count();
                for (int i = 0; i < inv.size() && remaining > 0; i++) {
                    ItemStack s = inv.getStack(i);
                    if (s.isOf(ing.item())) {
                        int take = Math.min(remaining, s.getCount());
                        s.decrement(take);
                        remaining -= take;
                    }
                }
            }
        }
        ItemStack result = new ItemStack(recipe.output(), recipe.outputCount());
        if (!player.getInventory().insertStack(result)) {
            player.dropItem(result, false);
        }
        return true;
    }
}
