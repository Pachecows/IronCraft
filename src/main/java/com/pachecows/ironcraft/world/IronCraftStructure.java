package com.pachecows.ironcraft.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.Optional;

/**
 * Native Minecraft 1.21.11 Data-Driven Structure for all IronCraft Mega-Builds,
 * enabling full `/locate structure ironcraft:<name>` support!
 * Places a lightweight MarkerPiece at the structure origin which triggers MegaBaseBuilder
 * on the server thread once the chunk generates, keeping worldgen instant and lag-free.
 */
public class IronCraftStructure extends Structure {
    public static final MapCodec<IronCraftStructure> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            configCodecBuilder(instance),
            Codec.STRING.fieldOf("kind").forGetter(s -> s.kind)
        ).apply(instance, IronCraftStructure::new)
    );

    private final String kind;

    public IronCraftStructure(Config config, String kind) {
        super(config);
        this.kind = kind;
    }

    @Override
    protected Optional<StructurePosition> getStructurePosition(Context context) {
        int x = context.chunkPos().getCenterX();
        int z = context.chunkPos().getCenterZ();
        int y = switch (kind) {
            case "shield_helicarrier" -> 152;
            case "veronica_space_station" -> 160;
            case "ultron_end_citadel" -> 96;
            default -> {
                int surface = context.chunkGenerator().getHeightOnGround(
                    x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
                yield Math.max(64, surface);
            }
        };
        BlockPos origin = new BlockPos(x, y, z);
        return Optional.of(new StructurePosition(origin, collector -> addPieces(collector, origin, kind)));
    }

    private static void addPieces(StructurePiecesCollector collector, BlockPos origin, String kind) {
        collector.addPiece(new MarkerPiece(origin, kind));
    }

    @Override
    public StructureType<?> getType() {
        return IronCraftStructures.MEGA_STRUCTURE;
    }

    public static class MarkerPiece extends StructurePiece {
        private final BlockPos origin;
        private final String kind;

        public MarkerPiece(BlockPos origin, String kind) {
            super(IronCraftStructures.MEGA_MARKER, 0, new BlockBox(
                origin.getX() - 2, origin.getY() - 2, origin.getZ() - 2,
                origin.getX() + 2, origin.getY() + 2, origin.getZ() + 2));
            this.origin = origin;
            this.kind = kind;
        }

        public MarkerPiece(StructureContext ctx, NbtCompound nbt) {
            super(IronCraftStructures.MEGA_MARKER, nbt);
            this.origin = new BlockPos(
                nbt.getInt("ox", 0),
                nbt.getInt("oy", 70),
                nbt.getInt("oz", 0));
            this.kind = nbt.getString("kind", "stark_research_campus");
        }

        @Override
        protected void writeNbt(StructureContext context, NbtCompound nbt) {
            nbt.putInt("ox", origin.getX());
            nbt.putInt("oy", origin.getY());
            nbt.putInt("oz", origin.getZ());
            nbt.putString("kind", kind);
        }

        @Override
        public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
                             ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
                             ChunkPos chunkPos, BlockPos pivot) {
            ServerWorld serverWorld = world.toServerWorld();
            if (serverWorld != null) {
                MegaBaseBuilder.enqueueWorldgenStructure(serverWorld, origin, kind);
            }
        }
    }
}
