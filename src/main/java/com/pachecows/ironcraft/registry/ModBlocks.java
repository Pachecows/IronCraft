package com.pachecows.ironcraft.registry;

import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.block.ParticleAcceleratorBlock;
import com.pachecows.ironcraft.block.StarkArmorStandBlock;
import com.pachecows.ironcraft.block.StarkArmorStationBlock;
import com.pachecows.ironcraft.block.StarkFabricationTableBlock;
import com.pachecows.ironcraft.block.StarkGantryControllerBlock;
import com.pachecows.ironcraft.block.VeronicaLaunchPadBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

import java.util.function.Function;

public class ModBlocks {
    public static final Block STARK_ARMOR_STATION = registerBlock("stark_armor_station",
        StarkArmorStationBlock::new,
        AbstractBlock.Settings.create()
            .strength(4.0f, 8.0f)
            .requiresTool()
            .nonOpaque()
            .sounds(BlockSoundGroup.METAL)
            .luminance(state -> 10)
    );

    public static final Block STARK_ARMOR_STAND = registerBlock("stark_armor_stand",
        StarkArmorStandBlock::new,
        AbstractBlock.Settings.create()
            .strength(3.5f, 8.0f)
            .requiresTool()
            .nonOpaque()
            .sounds(BlockSoundGroup.METAL)
            .luminance(state -> 12)
    );

    public static final Block STARK_GANTRY_CONTROLLER = registerBlock("stark_gantry_controller",
        StarkGantryControllerBlock::new,
        AbstractBlock.Settings.create()
            .strength(4.5f, 10.0f)
            .requiresTool()
            .sounds(BlockSoundGroup.METAL)
            .luminance(state -> 11)
    );

    public static final Block STARK_FABRICATION_TABLE = registerBlock("stark_fabrication_table",
        StarkFabricationTableBlock::new,
        AbstractBlock.Settings.create()
            .strength(4.0f, 8.0f)
            .requiresTool()
            .nonOpaque()
            .sounds(BlockSoundGroup.METAL)
            .luminance(state -> 10)
    );

    public static final Block PARTICLE_ACCELERATOR = registerBlock("particle_accelerator",
        ParticleAcceleratorBlock::new,
        AbstractBlock.Settings.create()
            .strength(4.5f, 10.0f)
            .requiresTool()
            .sounds(BlockSoundGroup.METAL)
            .luminance(state -> 13)
    );

    public static final Block VERONICA_LAUNCH_PAD = registerBlock("veronica_launch_pad",
        VeronicaLaunchPadBlock::new,
        AbstractBlock.Settings.create()
            .strength(5.0f, 12.0f)
            .requiresTool()
            .sounds(BlockSoundGroup.METAL)
            .luminance(state -> 12)
    );

    // Custom Multiblock Structural Blocks
    public static final Block LAUNCH_PAD_CASING = registerBlock("launch_pad_casing",
        Block::new,
        AbstractBlock.Settings.create().strength(4.0f, 10.0f).requiresTool().sounds(BlockSoundGroup.METAL).luminance(s -> 4)
    );

    public static final Block ORBITAL_THRUSTER_VENT = registerBlock("orbital_thruster_vent",
        Block::new,
        AbstractBlock.Settings.create().strength(4.5f, 10.0f).requiresTool().sounds(BlockSoundGroup.METAL).luminance(s -> 6)
    );

    public static final Block ACCELERATOR_COIL = registerBlock("accelerator_coil",
        Block::new,
        AbstractBlock.Settings.create().strength(4.0f, 9.0f).requiresTool().sounds(BlockSoundGroup.COPPER).luminance(s -> 7)
    );

    public static final Block PRISM_EMITTER_PILLAR = registerBlock("prism_emitter_pillar",
        Block::new,
        AbstractBlock.Settings.create().strength(4.0f, 9.0f).requiresTool().sounds(BlockSoundGroup.METAL).luminance(s -> 10)
    );

    public static final Block STARK_TITANIUM_CASING = registerBlock("stark_titanium_casing",
        Block::new,
        AbstractBlock.Settings.create().strength(4.0f, 10.0f).requiresTool().sounds(BlockSoundGroup.METAL).luminance(s -> 3)
    );

    public static final Block GANTRY_SERVO_PYLON = registerBlock("gantry_servo_pylon",
        Block::new,
        AbstractBlock.Settings.create().strength(4.0f, 10.0f).requiresTool().sounds(BlockSoundGroup.METAL).luminance(s -> 6)
    );

    // Stark Industries Custom Structure Architecture Blocks
    public static final Block STARK_WALL_PANEL = registerBlock("stark_wall_panel",
        Block::new,
        AbstractBlock.Settings.create().strength(3.5f, 8.0f).requiresTool().sounds(BlockSoundGroup.METAL)
    );

    public static final Block STARK_FLOOR_TILE = registerBlock("stark_floor_tile",
        Block::new,
        AbstractBlock.Settings.create().strength(3.5f, 8.0f).requiresTool().sounds(BlockSoundGroup.METAL)
    );

    public static final Block STARK_REINFORCED_GLASS = registerBlock("stark_reinforced_glass",
        net.minecraft.block.TransparentBlock::new,
        AbstractBlock.Settings.create().strength(3.0f, 10.0f).nonOpaque().sounds(BlockSoundGroup.GLASS)
            .allowsSpawning((s, w, p, t) -> false)
            .solidBlock((s, w, p) -> false)
            .suffocates((s, w, p) -> false)
            .blockVision((s, w, p) -> false)
    );

    public static final Block STARK_LIGHT_PANEL = registerBlock("stark_light_panel",
        Block::new,
        AbstractBlock.Settings.create().strength(2.5f, 6.0f).sounds(BlockSoundGroup.GLASS).luminance(s -> 15)
    );

    public static final Block STARK_SUPERCHARGER = registerBlock("stark_supercharger",
        com.pachecows.ironcraft.block.StarkSuperchargerBlock::new,
        AbstractBlock.Settings.create().strength(4.5f, 10.0f).requiresTool().sounds(BlockSoundGroup.METAL).luminance(s -> 14)
    );

    public static final Block STARK_HOLO_TABLE = registerBlock("stark_holo_table",
        com.pachecows.ironcraft.block.StarkHoloTableBlock::new,
        AbstractBlock.Settings.create().strength(4.0f, 10.0f).requiresTool().nonOpaque().sounds(BlockSoundGroup.METAL).luminance(s -> 14)
    );

    public static final Block GIANT_ARC_REACTOR = registerBlock("giant_arc_reactor",
        com.pachecows.ironcraft.block.GiantArcReactorBlock::new,
        AbstractBlock.Settings.create().strength(5.0f, 12.0f).requiresTool().nonOpaque().sounds(BlockSoundGroup.METAL).luminance(s -> 15)
    );

    public static final Block STARK_DEFENSE_TURRET = registerBlock("stark_defense_turret",
        com.pachecows.ironcraft.block.StarkTurretBlock::new,
        AbstractBlock.Settings.create().strength(4.5f, 10.0f).requiresTool().nonOpaque().sounds(BlockSoundGroup.METAL).luminance(s -> 12)
    );

    public static final Block STARK_FORCEFIELD_GENERATOR = registerBlock("stark_forcefield_generator",
        com.pachecows.ironcraft.block.StarkForcefieldBlock::new,
        AbstractBlock.Settings.create().strength(5.0f, 12.0f).requiresTool().nonOpaque().sounds(BlockSoundGroup.METAL).luminance(s -> 15)
    );

    public static final Block STARK_QUANTUM_PAD = registerBlock("stark_quantum_pad",
        com.pachecows.ironcraft.block.StarkQuantumPadBlock::new,
        AbstractBlock.Settings.create().strength(4.5f, 10.0f).requiresTool().sounds(BlockSoundGroup.METAL).luminance(s -> 14)
    );

    public static final Block STARK_ELEVATOR = registerBlock("stark_elevator",
        com.pachecows.ironcraft.block.StarkElevatorBlock::new,
        AbstractBlock.Settings.create().strength(4.0f, 10.0f).requiresTool().sounds(BlockSoundGroup.METAL).luminance(s -> 12)
    );

    public static final Block STARK_TROPHY_PEDESTAL = registerBlock("stark_trophy_pedestal",
        com.pachecows.ironcraft.block.StarkTrophyPedestalBlock::new,
        AbstractBlock.Settings.create().strength(4.0f, 10.0f).requiresTool().nonOpaque().sounds(BlockSoundGroup.METAL).luminance(s -> 14)
    );

    public static final Block STARK_DUME_BOT = registerBlock("stark_dume_bot",
        com.pachecows.ironcraft.block.StarkDumeBotBlock::new,
        AbstractBlock.Settings.create().strength(3.5f, 8.0f).requiresTool().nonOpaque().sounds(BlockSoundGroup.METAL).luminance(s -> 8)
    );

    public static final Block STARK_BOOST_RING = registerBlock("stark_boost_ring",
        com.pachecows.ironcraft.block.StarkBoostRingBlock::new,
        AbstractBlock.Settings.create().strength(3.5f, 8.0f).requiresTool().nonOpaque().sounds(BlockSoundGroup.METAL).luminance(s -> 15)
    );

    public static final Block PALLADIUM_ORE = registerBlock("palladium_ore",
        Block::new,
        AbstractBlock.Settings.create().strength(3.0f, 3.0f).requiresTool().sounds(BlockSoundGroup.STONE)
    );

    public static final Block DEEPSLATE_PALLADIUM_ORE = registerBlock("deepslate_palladium_ore",
        Block::new,
        AbstractBlock.Settings.create().strength(4.5f, 3.0f).requiresTool().sounds(BlockSoundGroup.DEEPSLATE)
    );

    public static final Block VIBRANIUM_ORE = registerBlock("vibranium_ore",
        Block::new,
        AbstractBlock.Settings.create().strength(6.0f, 9.0f).requiresTool().sounds(BlockSoundGroup.DEEPSLATE).luminance(s -> 5)
    );

    private static Block registerBlock(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        Identifier id = Identifier.of(IronCraft.MOD_ID, name);
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        Block block = factory.apply(settings.registryKey(blockKey));
        Registry.register(Registries.BLOCK, blockKey, block);

        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        Registry.register(Registries.ITEM, itemKey, new BlockItem(block, new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey()));
        return block;
    }

    public static void register() {
        // Static initializer registers blocks
    }
}
