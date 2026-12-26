package com.pachecows.ironcraft.registry;

import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.block.StarkArmorStandBlockEntity;
import com.pachecows.ironcraft.block.StarkMachineBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlockEntities {
    public static final BlockEntityType<StarkArmorStandBlockEntity> STARK_ARMOR_STAND = Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.of(IronCraft.MOD_ID, "stark_armor_stand"),
        FabricBlockEntityTypeBuilder.create(StarkArmorStandBlockEntity::new, ModBlocks.STARK_ARMOR_STAND).build()
    );

    public static final BlockEntityType<StarkMachineBlockEntity> VERONICA_LAUNCH_PAD = Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.of(IronCraft.MOD_ID, "veronica_launch_pad"),
        FabricBlockEntityTypeBuilder.create((pos, state) -> new StarkMachineBlockEntity(ModBlockEntities.VERONICA_LAUNCH_PAD, pos, state), ModBlocks.VERONICA_LAUNCH_PAD).build()
    );

    public static final BlockEntityType<StarkMachineBlockEntity> PARTICLE_ACCELERATOR = Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.of(IronCraft.MOD_ID, "particle_accelerator"),
        FabricBlockEntityTypeBuilder.create((pos, state) -> new StarkMachineBlockEntity(ModBlockEntities.PARTICLE_ACCELERATOR, pos, state), ModBlocks.PARTICLE_ACCELERATOR).build()
    );

    public static final BlockEntityType<StarkMachineBlockEntity> STARK_HOLO_TABLE = Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.of(IronCraft.MOD_ID, "stark_holo_table"),
        FabricBlockEntityTypeBuilder.create((pos, state) -> new StarkMachineBlockEntity(ModBlockEntities.STARK_HOLO_TABLE, pos, state), ModBlocks.STARK_HOLO_TABLE).build()
    );

    public static final BlockEntityType<StarkMachineBlockEntity> GIANT_ARC_REACTOR = Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.of(IronCraft.MOD_ID, "giant_arc_reactor"),
        FabricBlockEntityTypeBuilder.create((pos, state) -> new StarkMachineBlockEntity(ModBlockEntities.GIANT_ARC_REACTOR, pos, state), ModBlocks.GIANT_ARC_REACTOR).build()
    );

    public static final BlockEntityType<StarkMachineBlockEntity> STARK_DEFENSE_TURRET = Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.of(IronCraft.MOD_ID, "stark_defense_turret"),
        FabricBlockEntityTypeBuilder.create((pos, state) -> new StarkMachineBlockEntity(ModBlockEntities.STARK_DEFENSE_TURRET, pos, state), ModBlocks.STARK_DEFENSE_TURRET).build()
    );

    public static final BlockEntityType<StarkMachineBlockEntity> STARK_FORCEFIELD = Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.of(IronCraft.MOD_ID, "stark_forcefield_generator"),
        FabricBlockEntityTypeBuilder.create((pos, state) -> new StarkMachineBlockEntity(ModBlockEntities.STARK_FORCEFIELD, pos, state), ModBlocks.STARK_FORCEFIELD_GENERATOR).build()
    );

    public static void register() {
        // Static initializer registers block entities
    }
}
