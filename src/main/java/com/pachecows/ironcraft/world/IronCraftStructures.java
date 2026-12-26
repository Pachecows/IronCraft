package com.pachecows.ironcraft.world;

import com.pachecows.ironcraft.IronCraft;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.structure.StructureType;

public class IronCraftStructures {
    public static final StructureType<IronCraftStructure> MEGA_STRUCTURE = Registry.register(
        Registries.STRUCTURE_TYPE,
        Identifier.of(IronCraft.MOD_ID, "mega_structure"),
        () -> IronCraftStructure.CODEC
    );

    public static final StructurePieceType MEGA_MARKER = Registry.register(
        Registries.STRUCTURE_PIECE,
        Identifier.of(IronCraft.MOD_ID, "mega_marker"),
        IronCraftStructure.MarkerPiece::new
    );

    public static void register() {
        // Static initializer registers structure & piece types
    }
}
