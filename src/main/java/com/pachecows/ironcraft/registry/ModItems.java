package com.pachecows.ironcraft.registry;

import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.item.BossSummonItem;
import com.pachecows.ironcraft.item.ChlorophyllElixirItem;
import com.pachecows.ironcraft.item.VeronicaBeaconItem;
import com.pachecows.ironcraft.item.VillainWeaponItem;
import com.pachecows.ironcraft.reactor.ArcReactorItem;
import com.pachecows.ironcraft.reactor.ReactorMod;
import com.pachecows.ironcraft.reactor.ReactorModItem;
import com.pachecows.ironcraft.reactor.ReactorTier;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitAbility;
import com.pachecows.ironcraft.suit.SuitCapsuleItem;
import com.pachecows.ironcraft.suit.SuitWeapon;
import com.pachecows.ironcraft.suit.TechModuleItem;
import com.pachecows.ironcraft.suit.WeaponModuleItem;
import net.minecraft.item.Item;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public class ModItems {
    // Arc Reactors
    public static final Item ARC_REACTOR_MARK_I = register("arc_reactor_mark_i",
        s -> new ArcReactorItem(ReactorTier.MARK_I, s.rarity(Rarity.UNCOMMON)));
    public static final Item ARC_REACTOR_MARK_II = register("arc_reactor_mark_ii",
        s -> new ArcReactorItem(ReactorTier.MARK_II, s.rarity(Rarity.UNCOMMON)));
    public static final Item ARC_REACTOR_VIBRANIUM = register("arc_reactor_vibranium",
        s -> new ArcReactorItem(ReactorTier.VIBRANIUM, s.rarity(Rarity.RARE)));
    public static final Item ARC_REACTOR_NANOTECH = register("arc_reactor_nanotech",
        s -> new ArcReactorItem(ReactorTier.NANOTECH, s.rarity(Rarity.EPIC)));
    public static final Item ARC_REACTOR_QUANTUM = register("arc_reactor_quantum",
        s -> new ArcReactorItem(ReactorTier.QUANTUM, s.rarity(Rarity.EPIC)));

    // Reactor Upgrade Mods
    public static final Item MOD_CAPACITOR_I = register("mod_capacitor_i",
        s -> new ReactorModItem(ReactorMod.CAPACITOR_I, s));
    public static final Item MOD_CAPACITOR_II = register("mod_capacitor_ii",
        s -> new ReactorModItem(ReactorMod.CAPACITOR_II, s.rarity(Rarity.UNCOMMON)));
    public static final Item MOD_CAPACITOR_III = register("mod_capacitor_iii",
        s -> new ReactorModItem(ReactorMod.CAPACITOR_III, s.rarity(Rarity.RARE)));
    public static final Item MOD_SUPERCONDUCTOR = register("mod_superconductor",
        s -> new ReactorModItem(ReactorMod.SUPERCONDUCTOR, s.rarity(Rarity.UNCOMMON)));
    public static final Item MOD_KINETIC_DYNAMO = register("mod_kinetic_dynamo",
        s -> new ReactorModItem(ReactorMod.KINETIC_DYNAMO, s.rarity(Rarity.RARE)));
    public static final Item MOD_SOLAR_ARRAY = register("mod_solar_array",
        s -> new ReactorModItem(ReactorMod.SOLAR_ARRAY, s));
    public static final Item MOD_OVERCLOCK_CORE = register("mod_overclock_core",
        s -> new ReactorModItem(ReactorMod.OVERCLOCK_CORE, s.rarity(Rarity.RARE)));
    public static final Item MOD_TESLA_MATRIX = register("mod_tesla_matrix",
        s -> new ReactorModItem(ReactorMod.TESLA_MATRIX, s.rarity(Rarity.EPIC)));
    public static final Item MOD_VIBRANIUM_MATRIX = register("mod_vibranium_matrix",
        s -> new ReactorModItem(ReactorMod.VIBRANIUM_MATRIX, s.rarity(Rarity.EPIC)));
    public static final Item MOD_MAKLUAN_AMPLIFIER = register("mod_makluan_amplifier",
        s -> new ReactorModItem(ReactorMod.MAKLUAN_AMPLIFIER, s.rarity(Rarity.EPIC)));
    public static final Item MOD_AEGIS_SHIELD_MATRIX = register("mod_aegis_shield_matrix",
        s -> new ReactorModItem(ReactorMod.AEGIS_SHIELD_MATRIX, s.rarity(Rarity.RARE)));
    public static final Item MOD_TITANIUM_ARMOR_CORE = register("mod_titanium_armor_core",
        s -> new ReactorModItem(ReactorMod.TITANIUM_ARMOR_CORE, s.rarity(Rarity.UNCOMMON)));
    public static final Item MOD_BLAST_DAMPENER = register("mod_blast_dampener",
        s -> new ReactorModItem(ReactorMod.BLAST_DAMPENER, s.rarity(Rarity.RARE)));
    public static final Item MOD_NANO_BARRIER_CORE = register("mod_nano_barrier_core",
        s -> new ReactorModItem(ReactorMod.NANO_BARRIER_CORE, s.rarity(Rarity.EPIC)));
    public static final Item MOD_QUANTUM_SIPHON = register("mod_quantum_siphon",
        s -> new ReactorModItem(ReactorMod.QUANTUM_SIPHON, s.rarity(Rarity.EPIC)));
    public static final Item MOD_ARC_OVERDRIVE = register("mod_arc_overdrive",
        s -> new ReactorModItem(ReactorMod.ARC_OVERDRIVE, s.rarity(Rarity.EPIC)));
    public static final Item MOD_THERMAL_HARVESTER = register("mod_thermal_harvester",
        s -> new ReactorModItem(ReactorMod.THERMAL_HARVESTER, s.rarity(Rarity.RARE)));
    public static final Item MOD_BIO_SYNC_REGULATOR = register("mod_bio_sync_regulator",
        s -> new ReactorModItem(ReactorMod.BIO_SYNC_REGULATOR, s.rarity(Rarity.RARE)));
    public static final Item MOD_GRAVITON_STABILIZER = register("mod_graviton_stabilizer",
        s -> new ReactorModItem(ReactorMod.GRAVITON_STABILIZER, s.rarity(Rarity.RARE)));
    public static final Item MOD_OMEGA_CAPACITOR = register("mod_omega_capacitor",
        s -> new ReactorModItem(ReactorMod.OMEGA_CAPACITOR, s.rarity(Rarity.EPIC)));
    public static final Item MOD_PLASMA_FOCUSER = register("mod_plasma_focuser",
        s -> new ReactorModItem(ReactorMod.PLASMA_FOCUSER, s.rarity(Rarity.RARE)));
    public static final Item MOD_RAPID_CYCLER = register("mod_rapid_cycler",
        s -> new ReactorModItem(ReactorMod.RAPID_CYCLER, s.rarity(Rarity.RARE)));
    public static final Item MOD_CRYO_COOLANT = register("mod_cryo_coolant",
        s -> new ReactorModItem(ReactorMod.CRYO_COOLANT, s.rarity(Rarity.RARE)));
    public static final Item MOD_GAMMA_BATTERY = register("mod_gamma_battery",
        s -> new ReactorModItem(ReactorMod.GAMMA_BATTERY, s.rarity(Rarity.EPIC)));
    public static final Item MOD_COSMIC_CONDUIT = register("mod_cosmic_conduit",
        s -> new ReactorModItem(ReactorMod.COSMIC_CONDUIT, s.rarity(Rarity.EPIC)));
    public static final Item MOD_INFINITY_CELL = register("mod_infinity_cell",
        s -> new ReactorModItem(ReactorMod.INFINITY_CELL, s.rarity(Rarity.EPIC)));

    // Materials & Components
    public static final Item PALLADIUM_INGOT = register("palladium_ingot", Item::new);
    public static final Item GOLD_TITANIUM_INGOT = register("gold_titanium_ingot", Item::new);
    public static final Item VIBRANIUM_INGOT = register("vibranium_ingot", s -> new Item(s.rarity(Rarity.RARE)));
    public static final Item NANOTECH_CLUSTER = register("nanotech_cluster", s -> new Item(s.rarity(Rarity.EPIC)));
    public static final Item URU_INGOT = register("uru_ingot", s -> new Item(s.rarity(Rarity.EPIC)));
    public static final Item STARK_CIRCUIT = register("stark_circuit", Item::new);

    // Modular Iron Man Armor
    public static final Item IRON_SUIT_HELMET = register("iron_suit_helmet",
        s -> new ModularArmorItem(EquipmentType.HELMET, s.rarity(Rarity.RARE)));
    public static final Item IRON_SUIT_CHESTPLATE = register("iron_suit_chestplate",
        s -> new ModularArmorItem(EquipmentType.CHESTPLATE, s.rarity(Rarity.RARE)));
    public static final Item IRON_SUIT_LEGGINGS = register("iron_suit_leggings",
        s -> new ModularArmorItem(EquipmentType.LEGGINGS, s.rarity(Rarity.RARE)));
    public static final Item IRON_SUIT_BOOTS = register("iron_suit_boots",
        s -> new ModularArmorItem(EquipmentType.BOOTS, s.rarity(Rarity.RARE)));

    // Pre-Made Suit Deployment Capsule
    public static final Item SUIT_CAPSULE = register("suit_capsule",
        s -> new SuitCapsuleItem(s.rarity(Rarity.EPIC)));

    // Survival Progression, Veronica Drop Pod & Villain Boss Summons
    public static final Item RAW_PALLADIUM = register("raw_palladium", Item::new);
    public static final Item RAW_VIBRANIUM = register("raw_vibranium", s -> new Item(s.rarity(Rarity.RARE)));
    public static final Item CHLOROPHYLL_ELIXIR = register("chlorophyll_elixir",
        s -> new ChlorophyllElixirItem(s.rarity(Rarity.UNCOMMON)));
    public static final Item VERONICA_BEACON = register("veronica_beacon",
        s -> new VeronicaBeaconItem(s.rarity(Rarity.EPIC)));
    public static final Item IRON_MONGER_SUMMON = register("iron_monger_summon",
        s -> new BossSummonItem("Iron Monger (Obadiah Stane)", () -> ModEntities.IRON_MONGER, s.rarity(Rarity.EPIC)));
    public static final Item ULTRON_PRIME_SUMMON = register("ultron_prime_summon",
        s -> new BossSummonItem("Ultron Prime", () -> ModEntities.ULTRON_PRIME, s.rarity(Rarity.EPIC)));
    public static final Item WHIPLASH_SUMMON = register("whiplash_summon",
        s -> new BossSummonItem("Whiplash (Ivan Vanko)", () -> ModEntities.WHIPLASH, s.rarity(Rarity.RARE)));
    public static final Item CRIMSON_DYNAMO_SUMMON = register("crimson_dynamo_summon",
        s -> new BossSummonItem("Crimson Dynamo", () -> ModEntities.CRIMSON_DYNAMO, s.rarity(Rarity.EPIC)));
    public static final Item TITANIUM_MAN_SUMMON = register("titanium_man_summon",
        s -> new BossSummonItem("Titanium Man", () -> ModEntities.TITANIUM_MAN, s.rarity(Rarity.EPIC)));
    public static final Item MANDARIN_SUMMON = register("mandarin_summon",
        s -> new BossSummonItem("The Mandarin (Ten Rings)", () -> ModEntities.MANDARIN, s.rarity(Rarity.EPIC)));
    public static final Item INFINITE_ULTRON_SUMMON = register("infinite_ultron_summon",
        s -> new BossSummonItem("Infinite Ultron (Six Stones)", () -> ModEntities.INFINITE_ULTRON, s.rarity(Rarity.EPIC)));

    // Custom Villain Drops & Usable Villain Weapons
    public static final Item WHIPLASH_ARC_WHIP = register("whiplash_arc_whip",
        s -> new VillainWeaponItem(false, s.rarity(Rarity.RARE)));
    public static final Item MANDARIN_TEN_RINGS = register("mandarin_ten_rings",
        s -> new VillainWeaponItem(true, s.rarity(Rarity.EPIC)));
    public static final Item TITANIUM_X_PLATING = register("titanium_x_plating",
        s -> new Item(s.rarity(Rarity.RARE)));
    public static final Item STARK_WORKSHOP_POD = register("stark_workshop_pod",
        s -> new com.pachecows.ironcraft.item.WorkshopDeployerItem(s.rarity(Rarity.EPIC)));
    public static final Item NANO_GAUNTLET = register("nano_gauntlet",
        s -> new com.pachecows.ironcraft.item.NanoGauntletItem(s.rarity(Rarity.EPIC)));
    public static final Item STARK_THREAT_BEACON = register("stark_threat_beacon",
        s -> new com.pachecows.ironcraft.item.ThreatBeaconItem(s.rarity(Rarity.RARE)));
    public static final Item SUIT_BRIEFCASE = register("suit_briefcase",
        s -> new com.pachecows.ironcraft.item.SuitBriefcaseItem(s.rarity(Rarity.RARE)));
    public static final Item SUIT_BLUEPRINT_DISK = register("suit_blueprint_disk",
        s -> new com.pachecows.ironcraft.item.SuitBlueprintDiskItem(s.rarity(Rarity.UNCOMMON)));
    public static final Item SHIELD_CONTRACT = register("shield_contract",
        s -> new com.pachecows.ironcraft.item.ShieldContractItem(s.rarity(Rarity.RARE)));
    public static final Item STARK_NANO_SWORD = register("stark_nano_sword",
        s -> new com.pachecows.ironcraft.item.StarkNanoSwordItem(s.rarity(Rarity.EPIC).maxCount(1)));
    public static final Item ARC_BATTERY_CELL = register("arc_battery_cell",
        s -> new com.pachecows.ironcraft.item.ArcBatteryCellItem(s.rarity(Rarity.UNCOMMON).maxCount(16)));
    public static final Item STARK_SUPPLY_FLARE = register("stark_supply_flare",
        s -> new com.pachecows.ironcraft.item.StarkSupplyFlareItem(s.rarity(Rarity.RARE).maxCount(8)));
    public static final Item EDITH_GLASSES = register("edith_glasses",
        s -> new com.pachecows.ironcraft.item.EdithGlassesItem(s.rarity(Rarity.EPIC).maxCount(1).equippable(net.minecraft.entity.EquipmentSlot.HEAD)));
    public static final Item QUANTUM_TIME_GPS = register("quantum_time_gps",
        s -> new com.pachecows.ironcraft.item.QuantumTimeGpsItem(s.rarity(Rarity.EPIC).maxCount(1)));
    public static final Item STARK_MANUAL = register("stark_manual",
        s -> new com.pachecows.ironcraft.item.StarkManualItem(s.rarity(Rarity.UNCOMMON).maxCount(1)));

    // Craftable Weapon Modules (12) & Tech Modules (14)
    public static final Map<SuitWeapon, Item> WEAPON_MODULES = new EnumMap<>(SuitWeapon.class);
    public static final Map<SuitAbility, Item> TECH_MODULES = new EnumMap<>(SuitAbility.class);

    static {
        for (SuitWeapon w : SuitWeapon.values()) {
            Rarity r = w.getMinReactorTier() >= 4 ? Rarity.EPIC : (w.getMinReactorTier() >= 3 ? Rarity.RARE : Rarity.UNCOMMON);
            WEAPON_MODULES.put(w, register("weapon_module_" + w.getId(), s -> new WeaponModuleItem(w, s.rarity(r))));
        }
        for (SuitAbility a : SuitAbility.values()) {
            Rarity r = a.getMinReactorTier() >= 4 ? Rarity.EPIC : (a.getMinReactorTier() >= 3 ? Rarity.RARE : Rarity.UNCOMMON);
            TECH_MODULES.put(a, register("tech_module_" + a.getId(), s -> new TechModuleItem(a, s.rarity(r))));
        }
    }

    private static Item register(String name, Function<Item.Settings, Item> factory) {
        Identifier id = Identifier.of(IronCraft.MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        Item item = factory.apply(new Item.Settings().registryKey(key));
        return Registry.register(Registries.ITEM, key, item);
    }

    public static void register() {
        // Static initializer registers items
    }
}
