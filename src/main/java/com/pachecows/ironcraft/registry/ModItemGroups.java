package com.pachecows.ironcraft.registry;

import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitPreset;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItemGroups {
    public static final ItemGroup IRONCRAFT_MAIN = Registry.register(
        Registries.ITEM_GROUP,
        Identifier.of(IronCraft.MOD_ID, "main"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(ModItems.ARC_REACTOR_VIBRANIUM))
            .displayName(Text.translatable("itemGroup.ironcraft.main"))
            .entries((context, entries) -> {
                entries.add(ModItems.STARK_MANUAL);
                entries.add(ModBlocks.STARK_FABRICATION_TABLE);
                entries.add(ModBlocks.STARK_ARMOR_STATION);
                entries.add(ModBlocks.PARTICLE_ACCELERATOR);
                entries.add(ModBlocks.ACCELERATOR_COIL);
                entries.add(ModBlocks.PRISM_EMITTER_PILLAR);
                entries.add(ModBlocks.VERONICA_LAUNCH_PAD);
                entries.add(ModBlocks.LAUNCH_PAD_CASING);
                entries.add(ModBlocks.ORBITAL_THRUSTER_VENT);
                entries.add(ModBlocks.STARK_ARMOR_STAND);
                entries.add(ModBlocks.STARK_GANTRY_CONTROLLER);
                entries.add(ModBlocks.STARK_TITANIUM_CASING);
                entries.add(ModBlocks.GANTRY_SERVO_PYLON);
                entries.add(ModBlocks.STARK_WALL_PANEL);
                entries.add(ModBlocks.STARK_FLOOR_TILE);
                entries.add(ModBlocks.STARK_REINFORCED_GLASS);
                entries.add(ModBlocks.STARK_LIGHT_PANEL);
                entries.add(ModBlocks.STARK_SUPERCHARGER);
                entries.add(ModBlocks.STARK_HOLO_TABLE);
                entries.add(ModBlocks.GIANT_ARC_REACTOR);
                entries.add(ModBlocks.STARK_DEFENSE_TURRET);
                entries.add(ModBlocks.STARK_FORCEFIELD_GENERATOR);
                entries.add(ModBlocks.STARK_QUANTUM_PAD);
                entries.add(ModBlocks.STARK_ELEVATOR);
                entries.add(ModBlocks.STARK_TROPHY_PEDESTAL);
                entries.add(ModBlocks.STARK_DUME_BOT);
                entries.add(ModBlocks.STARK_BOOST_RING);
                entries.add(ModBlocks.PALLADIUM_ORE);
                entries.add(ModBlocks.DEEPSLATE_PALLADIUM_ORE);
                entries.add(ModBlocks.VIBRANIUM_ORE);

                entries.add(ModItems.RAW_PALLADIUM);
                entries.add(ModItems.RAW_VIBRANIUM);
                entries.add(ModItems.CHLOROPHYLL_ELIXIR);
                entries.add(ModItems.VERONICA_BEACON);
                entries.add(ModItems.STARK_WORKSHOP_POD);
                entries.add(ModItems.NANO_GAUNTLET);
                entries.add(ModItems.STARK_THREAT_BEACON);
                entries.add(ModItems.SUIT_BRIEFCASE);
                entries.add(ModItems.SUIT_BLUEPRINT_DISK);
                entries.add(ModItems.SHIELD_CONTRACT);
                entries.add(ModItems.STARK_NANO_SWORD);
                entries.add(ModItems.ARC_BATTERY_CELL);
                entries.add(ModItems.STARK_SUPPLY_FLARE);
                entries.add(ModItems.EDITH_GLASSES);
                entries.add(ModItems.QUANTUM_TIME_GPS);
                entries.add(ModItems.IRON_MONGER_SUMMON);
                entries.add(ModItems.ULTRON_PRIME_SUMMON);
                entries.add(ModItems.WHIPLASH_SUMMON);
                entries.add(ModItems.CRIMSON_DYNAMO_SUMMON);
                entries.add(ModItems.TITANIUM_MAN_SUMMON);
                entries.add(ModItems.MANDARIN_SUMMON);
                entries.add(ModItems.INFINITE_ULTRON_SUMMON);
                entries.add(ModItems.WHIPLASH_ARC_WHIP);
                entries.add(ModItems.MANDARIN_TEN_RINGS);
                entries.add(ModItems.TITANIUM_X_PLATING);
                entries.add(ModItems.MOD_TESLA_MATRIX);
                entries.add(ModItems.MOD_VIBRANIUM_MATRIX);
                entries.add(ModItems.MOD_MAKLUAN_AMPLIFIER);
                entries.add(ModItems.MOD_AEGIS_SHIELD_MATRIX);
                entries.add(ModItems.MOD_TITANIUM_ARMOR_CORE);
                entries.add(ModItems.MOD_BLAST_DAMPENER);
                entries.add(ModItems.MOD_NANO_BARRIER_CORE);
                entries.add(ModItems.MOD_QUANTUM_SIPHON);
                entries.add(ModItems.MOD_ARC_OVERDRIVE);
                entries.add(ModItems.MOD_THERMAL_HARVESTER);
                entries.add(ModItems.MOD_BIO_SYNC_REGULATOR);
                entries.add(ModItems.MOD_GRAVITON_STABILIZER);
                entries.add(ModItems.MOD_OMEGA_CAPACITOR);
                entries.add(ModItems.MOD_PLASMA_FOCUSER);
                entries.add(ModItems.MOD_RAPID_CYCLER);
                entries.add(ModItems.MOD_CRYO_COOLANT);
                entries.add(ModItems.MOD_GAMMA_BATTERY);
                entries.add(ModItems.MOD_COSMIC_CONDUIT);
                entries.add(ModItems.MOD_INFINITY_CELL);

                entries.add(ModItems.ARC_REACTOR_MARK_I);
                entries.add(ModItems.ARC_REACTOR_MARK_II);
                entries.add(ModItems.ARC_REACTOR_VIBRANIUM);
                entries.add(ModItems.ARC_REACTOR_NANOTECH);
                entries.add(ModItems.ARC_REACTOR_QUANTUM);

                entries.add(ModItems.MOD_CAPACITOR_I);
                entries.add(ModItems.MOD_CAPACITOR_II);
                entries.add(ModItems.MOD_CAPACITOR_III);
                entries.add(ModItems.MOD_SUPERCONDUCTOR);
                entries.add(ModItems.MOD_KINETIC_DYNAMO);
                entries.add(ModItems.MOD_SOLAR_ARRAY);
                entries.add(ModItems.MOD_OVERCLOCK_CORE);

                entries.add(ModItems.PALLADIUM_INGOT);
                entries.add(ModItems.GOLD_TITANIUM_INGOT);
                entries.add(ModItems.VIBRANIUM_INGOT);
                entries.add(ModItems.NANOTECH_CLUSTER);
                entries.add(ModItems.URU_INGOT);
                entries.add(ModItems.STARK_CIRCUIT);

                entries.add(ModItems.IRON_SUIT_HELMET);
                entries.add(ModItems.IRON_SUIT_CHESTPLATE);
                entries.add(ModItems.IRON_SUIT_LEGGINGS);
                entries.add(ModItems.IRON_SUIT_BOOTS);

                for (var item : ModItems.WEAPON_MODULES.values()) entries.add(item);
                for (var item : ModItems.TECH_MODULES.values()) entries.add(item);
            })
            .build()
    );

    public static final ItemGroup IRONCRAFT_SUITS = Registry.register(
        Registries.ITEM_GROUP,
        Identifier.of(IronCraft.MOD_ID, "suits"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(ModItems.SUIT_CAPSULE))
            .displayName(Text.translatable("itemGroup.ironcraft.suits"))
            .entries((context, entries) -> {
                // Deployable Suit Capsules for all 10 Movie & Comic suits
                for (SuitPreset preset : SuitPreset.values()) {
                    entries.add(SuitHelper.createCapsule(preset));
                }
                // Individual pre-made armor pieces for every Movie & Comic suit
                for (SuitPreset preset : SuitPreset.values()) {
                    for (ItemStack piece : SuitHelper.createPresetSuit(preset)) {
                        entries.add(piece);
                    }
                }
            })
            .build()
    );

    public static void register() {
        // Static initializer registers item groups
    }
}
