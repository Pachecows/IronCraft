package com.pachecows.ironcraft.world;

import com.pachecows.ironcraft.IronCraft;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Native zero-dependency `.litematic` (Litematica) & `.schem` (Sponge v2/v3) schematic loader!
 * Lookup order for any IronCraft structure ID (e.g. "stark_tower", "malibu_mansion", "shield_helicarrier",
 * "boss_mega_castle", "cyber_citadel", "iron_monger_foundry", "stark_research_campus",
 * "ultron_end_citadel", "veronica_space_station"):
 *   1. User override folder:  <minecraft>/config/ironcraft/schematics/<id>.litematic or .schem
 *   2. Bundled mod resource:  data/ironcraft/schematics/<id>.litematic or .schem
 * Returns centered BlockOps ready for MegaBaseBuilder's progressive lag-free placement queue!
 */
public class LitematicSchematicLoader {

    public record PlacedBlock(BlockPos pos, BlockState state) {}

    public static Path getConfigSchematicsDir() {
        Path dir = FabricLoader.getInstance().getConfigDir().resolve("ironcraft").resolve("schematics");
        try {
            Files.createDirectories(dir);
        } catch (IOException ignored) {}
        return dir;
    }

    /**
     * Attempts to load a `.litematic` or `.schem` file for the given structure ID and center it at `origin`.
     * Returns null if no schematic exists so MegaBaseBuilder seamlessly falls back to its procedural mega-build.
     */
    public static List<PlacedBlock> tryLoad(String structureId, BlockPos origin) {
        Path cfgDir = getConfigSchematicsDir();
        // 1. Check user config/ironcraft/schematics/ override first
        for (String ext : new String[]{".litematic", ".schem"}) {
            Path p = cfgDir.resolve(structureId + ext);
            if (Files.isRegularFile(p)) {
                try (InputStream in = Files.newInputStream(p)) {
                    List<PlacedBlock> loaded = ext.equals(".litematic") ? parseLitematic(in, origin) : parseSpongeSchem(in, origin);
                    if (loaded != null && !loaded.isEmpty()) {
                        IronCraft.LOGGER.info("Loaded user schematic {} ({} blocks) for {}", p.getFileName(), loaded.size(), structureId);
                        return loaded;
                    }
                } catch (Exception e) {
                    IronCraft.LOGGER.warn("Failed to load user schematic {}: {}", p, e.getMessage());
                }
            }
        }
        // 2. Check bundled JAR resources: data/ironcraft/schematics/<id>.litematic / .schem
        ClassLoader cl = LitematicSchematicLoader.class.getClassLoader();
        for (String ext : new String[]{".litematic", ".schem"}) {
            String res = "data/ironcraft/schematics/" + structureId + ext;
            try (InputStream in = cl.getResourceAsStream(res)) {
                if (in != null) {
                    List<PlacedBlock> loaded = ext.equals(".litematic") ? parseLitematic(in, origin) : parseSpongeSchem(in, origin);
                    if (loaded != null && !loaded.isEmpty()) {
                        IronCraft.LOGGER.info("Loaded bundled schematic {} ({} blocks) for {}", res, loaded.size(), structureId);
                        return loaded;
                    }
                }
            } catch (Exception e) {
                IronCraft.LOGGER.warn("Failed to load bundled schematic {}: {}", res, e.getMessage());
            }
        }
        return null;
    }

    private static List<PlacedBlock> parseLitematic(InputStream in, BlockPos origin) throws IOException {
        NbtCompound root = NbtIo.readCompressed(in, NbtSizeTracker.ofUnlimitedBytes());
        Optional<NbtCompound> regionsOpt = root.getCompound("Regions");
        if (regionsOpt.isEmpty()) return null;
        NbtCompound regions = regionsOpt.get();

        // First pass: compute overall bounding box across all regions so we center X/Z and rest Y=0 on origin!
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;

        for (String rName : regions.getKeys()) {
            Optional<NbtCompound> rOpt = regions.getCompound(rName);
            if (rOpt.isEmpty()) continue;
            NbtCompound r = rOpt.get();
            Optional<NbtCompound> posOpt = r.getCompound("Position");
            Optional<NbtCompound> sizeOpt = r.getCompound("Size");
            if (posOpt.isEmpty() || sizeOpt.isEmpty()) continue;
            int px = posOpt.get().getInt("x", 0), py = posOpt.get().getInt("y", 0), pz = posOpt.get().getInt("z", 0);
            int sx = sizeOpt.get().getInt("x", 0), sy = sizeOpt.get().getInt("y", 0), sz = sizeOpt.get().getInt("z", 0);
            int x0 = sx >= 0 ? px : px + sx + 1;
            int y0 = sy >= 0 ? py : py + sy + 1;
            int z0 = sz >= 0 ? pz : pz + sz + 1;
            int ax = Math.abs(sx), ay = Math.abs(sy), az = Math.abs(sz);
            if (ax == 0 || ay == 0 || az == 0) continue;
            minX = Math.min(minX, x0); minY = Math.min(minY, y0); minZ = Math.min(minZ, z0);
            maxX = Math.max(maxX, x0 + ax - 1); maxY = Math.max(maxY, y0 + ay - 1); maxZ = Math.max(maxZ, z0 + az - 1);
        }
        if (minX == Integer.MAX_VALUE) return null;

        int centerX = (minX + maxX) / 2;
        int centerZ = (minZ + maxZ) / 2;
        int baseY = minY;

        List<PlacedBlock> out = new ArrayList<>(65536);

        for (String rName : regions.getKeys()) {
            Optional<NbtCompound> rOpt = regions.getCompound(rName);
            if (rOpt.isEmpty()) continue;
            NbtCompound r = rOpt.get();
            Optional<NbtCompound> posOpt = r.getCompound("Position");
            Optional<NbtCompound> sizeOpt = r.getCompound("Size");
            Optional<NbtList> palOpt = r.getList("BlockStatePalette");
            Optional<long[]> statesOpt = r.getLongArray("BlockStates");
            if (posOpt.isEmpty() || sizeOpt.isEmpty() || palOpt.isEmpty() || statesOpt.isEmpty()) continue;

            int px = posOpt.get().getInt("x", 0), py = posOpt.get().getInt("y", 0), pz = posOpt.get().getInt("z", 0);
            int sx = sizeOpt.get().getInt("x", 0), sy = sizeOpt.get().getInt("y", 0), sz = sizeOpt.get().getInt("z", 0);
            int x0 = sx >= 0 ? px : px + sx + 1;
            int y0 = sy >= 0 ? py : py + sy + 1;
            int z0 = sz >= 0 ? pz : pz + sz + 1;
            int ax = Math.abs(sx), ay = Math.abs(sy), az = Math.abs(sz);
            if (ax == 0 || ay == 0 || az == 0) continue;

            NbtList palList = palOpt.get();
            int palSize = palList.size();
            if (palSize == 0) continue;
            BlockState[] palette = new BlockState[palSize];
            for (int i = 0; i < palSize; i++) {
                palette[i] = parseLitematicPaletteEntry(palList.getCompound(i).orElse(null));
            }

            long[] data = statesOpt.get();
            int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(palSize - 1));
            long mask = (1L << bits) - 1L;
            long total = (long) ax * ay * az;

            for (long idx = 0; idx < total; idx++) {
                long bitIdx = idx * bits;
                int startLong = (int) (bitIdx >>> 6);
                int startOff = (int) (bitIdx & 63L);
                if (startLong >= data.length) break;
                int palIdx;
                if (startOff + bits <= 64) {
                    palIdx = (int) ((data[startLong] >>> startOff) & mask);
                } else {
                    int nextLong = startLong + 1;
                    long lo = data[startLong] >>> startOff;
                    long hi = nextLong < data.length ? (data[nextLong] << (64 - startOff)) : 0L;
                    palIdx = (int) ((lo | hi) & mask);
                }
                if (palIdx < 0 || palIdx >= palSize) continue;
                BlockState bs = palette[palIdx];
                if (bs == null || bs.isAir()) continue;

                int lx = (int) (idx % ax);
                int lz = (int) ((idx / ax) % az);
                int ly = (int) (idx / ((long) ax * az));
                int wx = origin.getX() + (x0 + lx - centerX);
                int wy = origin.getY() + (y0 + ly - baseY);
                int wz = origin.getZ() + (z0 + lz - centerZ);
                out.add(new PlacedBlock(new BlockPos(wx, wy, wz), bs));
            }
        }
        return out;
    }

    private static List<PlacedBlock> parseSpongeSchem(InputStream in, BlockPos origin) throws IOException {
        NbtCompound root = NbtIo.readCompressed(in, NbtSizeTracker.ofUnlimitedBytes());
        // Sponge v3 nests inside "Schematic", v2 puts fields at root
        NbtCompound schem = root.getCompound("Schematic").orElse(root);
        int width = schem.getShort("Width", (short) 0) & 0xFFFF;
        int height = schem.getShort("Height", (short) 0) & 0xFFFF;
        int length = schem.getShort("Length", (short) 0) & 0xFFFF;
        if (width == 0 || height == 0 || length == 0) return null;

        NbtCompound blocksNode = schem.getCompound("Blocks").orElse(schem);
        Optional<NbtCompound> palOpt = blocksNode.getCompound("Palette");
        Optional<byte[]> dataOpt = blocksNode.getByteArray("Data");
        if (dataOpt.isEmpty()) dataOpt = schem.getByteArray("BlockData");
        if (palOpt.isEmpty() || dataOpt.isEmpty()) return null;

        Map<Integer, BlockState> palette = new HashMap<>();
        NbtCompound palTag = palOpt.get();
        for (String key : palTag.getKeys()) {
            int id = palTag.getInt(key, -1);
            if (id >= 0) palette.put(id, parseBlockStateString(key));
        }

        byte[] raw = dataOpt.get();
        List<PlacedBlock> out = new ArrayList<>(65536);
        int cx = width / 2, cz = length / 2;
        int idx = 0, total = width * height * length;
        int pos = 0;
        while (pos < raw.length && idx < total) {
            int val = 0, shift = 0;
            while (pos < raw.length) {
                int b = raw[pos++] & 0xFF;
                val |= (b & 0x7F) << shift;
                if ((b & 0x80) == 0) break;
                shift += 7;
            }
            BlockState bs = palette.get(val);
            if (bs != null && !bs.isAir()) {
                int lx = idx % width;
                int lz = (idx / width) % length;
                int ly = idx / (width * length);
                out.add(new PlacedBlock(origin.add(lx - cx, ly, lz - cz), bs));
            }
            idx++;
        }
        return out;
    }

    private static BlockState parseLitematicPaletteEntry(NbtCompound entry) {
        if (entry == null) return Blocks.AIR.getDefaultState();
        String name = entry.getString("Name", "minecraft:air");
        Identifier id = Identifier.tryParse(name);
        if (id == null) return Blocks.AIR.getDefaultState();
        Block block = Registries.BLOCK.get(id);
        BlockState state = block.getDefaultState();
        Optional<NbtCompound> propsOpt = entry.getCompound("Properties");
        if (propsOpt.isPresent()) {
            NbtCompound props = propsOpt.get();
            for (String key : props.getKeys()) {
                String val = props.getString(key, "");
                Property<?> prop = block.getStateManager().getProperty(key);
                if (prop != null) state = applyProperty(state, prop, val);
            }
        }
        return state;
    }

    private static BlockState parseBlockStateString(String spec) {
        int br = spec.indexOf('[');
        String name = br >= 0 ? spec.substring(0, br) : spec;
        Identifier id = Identifier.tryParse(name);
        if (id == null) return Blocks.AIR.getDefaultState();
        Block block = Registries.BLOCK.get(id);
        BlockState state = block.getDefaultState();
        if (br >= 0 && spec.endsWith("]")) {
            String inner = spec.substring(br + 1, spec.length() - 1);
            for (String kv : inner.split(",")) {
                int eq = kv.indexOf('=');
                if (eq > 0) {
                    Property<?> prop = block.getStateManager().getProperty(kv.substring(0, eq).trim());
                    if (prop != null) state = applyProperty(state, prop, kv.substring(eq + 1).trim());
                }
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState applyProperty(BlockState state, Property<T> prop, String value) {
        Optional<T> parsed = prop.parse(value);
        return parsed.map(v -> state.with(prop, v)).orElse(state);
    }
}
