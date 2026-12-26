package com.pachecows.ironcraft.world;

import com.pachecows.ironcraft.block.StarkArmorStandBlockEntity;
import com.pachecows.ironcraft.registry.ModBlocks;
import com.pachecows.ironcraft.registry.ModEntities;
import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.suit.SuitAbility;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitPreset;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Generates sculpted sci-fi Marvel architecture:
 * - Chamfered Octagonal Stark Domes (Supply Outpost, Research Lab, Orbital Vault)
 * - Iconic MCU Stark Tower Skyscraper with cantilevered landing pad & spire
 * - Sculpted Double-Deck S.H.I.E.L.D. Sky-Helicarrier with keel, 4 turbine nacelles & bridge island
 * - Rare Far-From-Spawn Boss Mega Fortresses with bastions, domes, spires & pagodas
 * - Ultron Prime's Colossal 29x29 Octagonal End Mega Citadels at ±500,000 blocks N/S/E/W!
 */
public class StarkStructureGenerator {
    private record PendingBuild(ServerWorld world, BlockPos origin, int rarity, long seed) {}
    private static final Queue<PendingBuild> QUEUE = new ConcurrentLinkedQueue<>();
    private static final Set<BlockPos> BUILT_ULTRON_CITADELS = ConcurrentHashMap.newKeySet();
    private static final Set<BlockPos> PLACED_STRUCTURES = ConcurrentHashMap.newKeySet();
    private static final double MIN_SPACING_SQ = 320.0 * 320.0; // At least 320 blocks (20 chunks) between any two builds!

    private static boolean isTooClose(int wx, int wz) {
        for (BlockPos existing : PLACED_STRUCTURES) {
            double dx = existing.getX() - wx;
            double dz = existing.getZ() - wz;
            if (dx * dx + dz * dz < MIN_SPACING_SQ) return true;
        }
        return false;
    }

    private static final int ULTRON_DIST = 500_000;
    private static final int ULTRON_CHUNK = ULTRON_DIST >> 4; // 31250

    public static void register() {
        ServerChunkEvents.CHUNK_GENERATE.register((world, chunk) -> {
            ChunkPos cp = chunk.getPos();

            // 1. THE END: Ultron Prime's 4 Cardinal Mega Citadels at exactly 500,000 blocks (N, S, E, W)!
            if (world.getRegistryKey() == World.END) {
                boolean isNorth = (cp.x == 0 && cp.z == -ULTRON_CHUNK);
                boolean isSouth = (cp.x == 0 && cp.z == ULTRON_CHUNK);
                boolean isEast  = (cp.x == ULTRON_CHUNK && cp.z == 0);
                boolean isWest  = (cp.x == -ULTRON_CHUNK && cp.z == 0);
                if (isNorth || isSouth || isEast || isWest) {
                    int bx = isEast ? ULTRON_DIST : (isWest ? -ULTRON_DIST : 0);
                    int bz = isSouth ? ULTRON_DIST : (isNorth ? -ULTRON_DIST : 0);
                    BlockPos origin = new BlockPos(bx, 72, bz);
                    if (BUILT_ULTRON_CITADELS.add(origin)) {
                        QUEUE.add(new PendingBuild(world, origin, 6, world.getSeed() ^ bx ^ bz));
                    }
                }
                return;
            }

            if (world.getRegistryKey() != World.OVERWORLD) return;
            if (Math.abs(cp.x) <= 12 && Math.abs(cp.z) <= 12) return;

            long seed = world.getSeed() ^ (cp.x * 341873128712L) ^ (cp.z * 132897987541L);
            Random rng = new Random(seed);

            int wx = cp.getStartX() + 8;
            int wz = cp.getStartZ() + 8;
            int wy = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE_WG, 8, 8);
            if (wy < 62 || wy > 140) return;

            // 2a. ULTRA-RARE SECTOR 16 IRON MONGER INDUSTRIAL FOUNDRY (>4,000 blocks from spawn, 1 in 12,000 chunks!)
            boolean veryFar = (Math.abs(wx) >= 4000 || Math.abs(wz) >= 4000);
            if (veryFar && rng.nextInt(12000) == 0) {
                if (QUEUE.size() < 64 && !isTooClose(wx, wz)) {
                    BlockPos pos = new BlockPos(wx, wy, wz);
                    PLACED_STRUCTURES.add(pos);
                    QUEUE.add(new PendingBuild(world, pos, 7, seed));
                }
                return;
            }

            // 2b. VERY RARE FAR-FROM-SPAWN BOSS MEGA CASTLES (>2,500 blocks from spawn, 1 in 6,500 chunks!)
            boolean farFromSpawn = (Math.abs(wx) >= 2500 || Math.abs(wz) >= 2500);
            if (farFromSpawn && rng.nextInt(6500) == 0) {
                if (QUEUE.size() < 64 && !isTooClose(wx, wz)) {
                    BlockPos pos = new BlockPos(wx, wy, wz);
                    PLACED_STRUCTURES.add(pos);
                    QUEUE.add(new PendingBuild(world, pos, 5, seed));
                }
                return;
            }

            // Much rarer Overworld structures (~6x rarer, strictly spaced >= 320 blocks apart!)
            int roll = rng.nextInt(3200);
            int rarity;
            if (roll == 0) rarity = 4;          // LANDMARK: Mega Stark Tower / Cyber Citadel / Malibu Mansion / Helicarrier
            else if (roll == 1) rarity = 2;     // LEGENDARY: Stark Orbital Vault
            else if (roll <= 3) rarity = 1;     // RARE: Stark Research Lab
            else if (roll <= 6) rarity = 0;     // COMMON: Stark Supply Outpost
            else return;

            if (QUEUE.size() < 64 && !isTooClose(wx, wz)) {
                BlockPos pos = new BlockPos(wx, wy, wz);
                PLACED_STRUCTURES.add(pos);
                QUEUE.add(new PendingBuild(world, pos, rarity, seed));
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 4 != 0 || QUEUE.isEmpty() || server.getPlayerManager().getPlayerList().isEmpty()) return;
            PendingBuild task = QUEUE.poll();
            if (task == null || !task.world().isChunkLoaded(task.origin())) return;
            Random rng = new Random(task.seed() ^ 0x5A5A5A5AL);
            if (task.rarity() == 7) {
                MegaBaseBuilder.queueIronMongerFoundry(task.world(), task.origin(), rng);
            } else if (task.rarity() == 6) {
                MegaBaseBuilder.queueUltronMegaCitadel(task.world(), task.origin(), rng);
            } else if (task.rarity() == 5) {
                boolean ultraFar = Math.abs(task.origin().getX()) >= 10000 || Math.abs(task.origin().getZ()) >= 10000;
                int bossPick = ultraFar ? (1 + rng.nextInt(5)) : (1 + rng.nextInt(4)); // Iron Monger has his own Sector 16 Foundry!
                MegaBaseBuilder.queueConcentricMegaCastle(task.world(), task.origin(), bossPick, rng);
            } else if (task.rarity() == 4) {
                int landmark = rng.nextInt(4);
                if (landmark == 0) MegaBaseBuilder.queueMegaStarkTower(task.world(), task.origin(), rng);
                else if (landmark == 1) MegaBaseBuilder.queueCyberCitadel(task.world(), task.origin(), rng);
                else if (landmark == 2) MegaBaseBuilder.queueMalibuMansion(task.world(), task.origin(), rng);
                else MegaBaseBuilder.queueMegaHelicarrier(task.world(), task.origin().withY(152), rng);
            } else {
                MegaBaseBuilder.queueStarkResearchCampus(task.world(), task.origin(), task.rarity(), rng);
            }
        });
    }

    /**
     * 1. SCULPTED OCTAGONAL STARK SCI-FI DOME (Common Outpost / Rare Lab / Legendary Orbital Vault)
     */
    private static void buildStructure(ServerWorld world, BlockPos origin, int rarity, Random rng) {
        if (!world.isChunkLoaded(origin)) return;
        int r = rarity == 2 ? 6 : (rarity == 1 ? 5 : 4);
        int h = rarity == 2 ? 6 : 5;

        BlockState wall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState dark = ModBlocks.STARK_TITANIUM_CASING.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // Chamfered octagonal footprint + stepped dome roof + glowing antenna spire!
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                int man = Math.abs(dx) + Math.abs(dz);
                int maxOct = r * 2 - 2;
                if (man > maxOct) continue;
                boolean isShell = (Math.abs(dx) == r || Math.abs(dz) == r || man == maxOct);

                // Solid foundation plinth beneath
                world.setBlockState(origin.add(dx, -1, dz), dark, 2);
                // Floor with glowing cyan runway cross
                boolean runway = (dx == 0 || dz == 0) && Math.abs(dx) <= r - 2 && Math.abs(dz) <= r - 2;
                world.setBlockState(origin.add(dx, 0, dz), isShell ? dark : (runway ? light : floor), 2);

                for (int dy = 1; dy <= h; dy++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    if (dy == h) {
                        // Recessed inner dome skylight
                        world.setBlockState(p, (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? glass : (isShell ? dark : wall), 2);
                    } else if (isShell) {
                        boolean door = (dz == -r && Math.abs(dx) <= 1 && dy <= 3);
                        boolean pillar = (Math.abs(dx) == r && Math.abs(dz) == r - 2) || (Math.abs(dz) == r && Math.abs(dx) == r - 2);
                        if (door) world.setBlockState(p, air, 2);
                        else if (pillar) world.setBlockState(p, dark, 2);
                        else if (dy == 2 || dy == 3) world.setBlockState(p, glass, 2);
                        else world.setBlockState(p, wall, 2);
                    } else {
                        world.setBlockState(p, air, 2);
                    }
                }
            }
        }
        // Stepped Dome Cap + Sleek Stark Comms Antenna Spire on Roof!
        for (int dx = -(r - 2); dx <= (r - 2); dx++) {
            for (int dz = -(r - 2); dz <= (r - 2); dz++) {
                if (Math.abs(dx) + Math.abs(dz) > (r - 2) * 2 - 1) continue;
                boolean rim = Math.abs(dx) == r - 2 || Math.abs(dz) == r - 2;
                world.setBlockState(origin.add(dx, h + 1, dz), rim ? dark : glass, 2);
            }
        }
        for (int sy = 2; sy <= 6; sy++) {
            world.setBlockState(origin.add(0, h + sy, 0), sy == 6 ? light : Blocks.IRON_BARS.getDefaultState(), 2);
        }

        // Front airlock entry frame
        world.setBlockState(origin.add(-2, 1, -r - 1), dark, 2);
        world.setBlockState(origin.add(2, 1, -r - 1), dark, 2);
        world.setBlockState(origin.add(-2, 2, -r - 1), light, 2);
        world.setBlockState(origin.add(2, 2, -r - 1), light, 2);

        // Interior equipment & rarity-scaled chests
        BlockPos chestPos = origin.add(0, 1, r - 2);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) fillLoot(chest, rarity, rng);

        if (rarity >= 1) {
            BlockPos standPos = origin.add(-(r - 2), 1, 0);
            world.setBlockState(standPos, ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);
            if (world.getBlockEntity(standPos) instanceof StarkArmorStandBlockEntity stand) {
                SuitPreset[] pool = rarity == 2
                    ? new SuitPreset[]{SuitPreset.MARK_IV, SuitPreset.MARK_V, SuitPreset.MARK_VII}
                    : new SuitPreset[]{SuitPreset.MARK_I, SuitPreset.MARK_III};
                ItemStack[] pieces = SuitHelper.createPresetSuit(pool[rng.nextInt(pool.length)]);
                // Place only 1-2 salvaged prototype armor pieces instead of a full free suit!
                int slotA = rng.nextInt(4);
                stand.setPiece(slotA, pieces[slotA]);
                if (rarity == 2) {
                    int slotB = (slotA + 1 + rng.nextInt(3)) % 4;
                    stand.setPiece(slotB, pieces[slotB]);
                }
            }
            world.setBlockState(origin.add(r - 2, 1, 0), ModBlocks.STARK_ARMOR_STATION.getDefaultState(), 2);
        }

        if (rarity == 2) {
            BlockPos chest2 = origin.add(1, 1, r - 2);
            world.setBlockState(chest2, Blocks.CHEST.getDefaultState(), 2);
            if (world.getBlockEntity(chest2) instanceof ChestBlockEntity c2) fillLoot(c2, 2, rng);
            var bossType = switch (rng.nextInt(4)) {
                case 0 -> ModEntities.ULTRON_PRIME;
                case 1 -> ModEntities.IRON_MONGER;
                case 2 -> ModEntities.CRIMSON_DYNAMO;
                default -> ModEntities.TITANIUM_MAN;
            };
            var boss = bossType.create(world, SpawnReason.STRUCTURE);
            if (boss != null) {
                boss.refreshPositionAndAngles(origin.getX() + 0.5, origin.getY() + 1.0, origin.getZ() + 0.5, 0f, 0f);
                world.spawnEntity(boss);
            }
        }
    }

    /**
     * 2. ICONIC MCU STARK TOWER SKYSCRAPER (Tapered glass spire + cantilevered Iron Man landing pad!)
     */
    private static void buildStarkTower(ServerWorld world, BlockPos origin, Random rng) {
        if (!world.isChunkLoaded(origin)) return;
        BlockState wall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState dark = ModBlocks.STARK_TITANIUM_CASING.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // Lower chamfered tower (y = 0..12, radius 5)
        for (int dy = 0; dy <= 12; dy++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > 8) continue;
                    boolean edge = Math.abs(dx) == 5 || Math.abs(dz) == 5 || Math.abs(dx) + Math.abs(dz) == 8;
                    BlockPos p = origin.add(dx, dy, dz);
                    if (dy == 0 || dy == 6 || dy == 12) {
                        world.setBlockState(p, edge ? dark : ((dx == 0 || dz == 0) ? light : floor), 2);
                    } else if (edge) {
                        if (dy <= 3 && dz == -5 && Math.abs(dx) <= 1) world.setBlockState(p, air, 2);
                        else if (dx == 0 || dz == 0) world.setBlockState(p, light, 2);
                        else world.setBlockState(p, (Math.abs(dx) == 5 && Math.abs(dz) == 3) ? wall : glass, 2);
                    } else {
                        world.setBlockState(p, air, 2);
                    }
                }
            }
        }
        // Cantilevered Iron Man Landing Pad jutting out on -Z at Y=12!
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -7; dz <= -5; dz++) {
                boolean rim = Math.abs(dx) == 3 || dz == -7;
                world.setBlockState(origin.add(dx, 12, dz), rim ? light : floor, 2);
            }
        }
        // Tapered Upper Penthouse Spire (y = 13..22, offset slightly +Z like Avengers Tower!)
        for (int dy = 13; dy <= 22; dy++) {
            int rad = dy > 18 ? 2 : 3;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad + 1; dz <= rad + 1; dz++) {
                    boolean edge = Math.abs(dx) == rad || dz == -rad + 1 || dz == rad + 1;
                    BlockPos p = origin.add(dx, dy, dz);
                    if (dy == 18 || dy == 22) world.setBlockState(p, edge ? wall : floor, 2);
                    else if (edge) world.setBlockState(p, (dx == 0) ? light : glass, 2);
                    else world.setBlockState(p, air, 2);
                }
            }
        }
        // Glowing Spire Pinnacle + Roof Giant Arc Reactor & Turrets!
        for (int sy = 23; sy <= 28; sy++) world.setBlockState(origin.add(0, sy, 1), sy == 28 ? light : Blocks.IRON_BARS.getDefaultState(), 2);
        world.setBlockState(origin.add(0, 13, -3), ModBlocks.GIANT_ARC_REACTOR.getDefaultState(), 2);
        world.setBlockState(origin.add(-3, 13, -6), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        world.setBlockState(origin.add(3, 13, -6), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        // Working Stark Repulsor Elevators linking all 3 Stark Tower floors!
        world.setBlockState(origin.add(2, 0, 2), ModBlocks.STARK_ELEVATOR.getDefaultState(), 2);
        world.setBlockState(origin.add(2, 6, 2), ModBlocks.STARK_ELEVATOR.getDefaultState(), 2);
        world.setBlockState(origin.add(2, 12, 2), ModBlocks.STARK_ELEVATOR.getDefaultState(), 2);
        world.setBlockState(origin.add(-2, 1, 2), ModBlocks.STARK_DUME_BOT.getDefaultState(), 2);
        world.setBlockState(origin.add(0, 1, 2), ModBlocks.STARK_HOLO_TABLE.getDefaultState(), 2);
        BlockPos chestPos = origin.add(0, 1, 3);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) fillLoot(chest, 2, rng);
    }

    /**
     * 3. SCULPTED S.H.I.E.L.D. SKY-HELICARRIER (Keel hull, pointed bow, 4 turbine pods & bridge island!)
     */
    private static void buildShieldHelicarrier(ServerWorld world, BlockPos origin, Random rng) {
        if (!world.isChunkLoaded(origin)) return;
        BlockState deck = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState hull = ModBlocks.STARK_TITANIUM_CASING.getDefaultState();
        BlockState trim = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState stripe = Blocks.YELLOW_CONCRETE.getDefaultState();

        // Tapered flight deck + 3-layer armored underbelly keel
        for (int dz = -6; dz <= 6; dz++) {
            int halfW = Math.abs(dz) >= 5 ? 3 : 4;
            for (int dx = -halfW; dx <= halfW; dx++) {
                boolean rim = Math.abs(dx) == halfW || Math.abs(dz) == 6;
                world.setBlockState(origin.add(dx, 0, dz), rim ? trim : (dx == 0 ? (dz % 2 == 0 ? stripe : light) : deck), 2);
                if (Math.abs(dx) <= halfW - 1 && Math.abs(dz) <= 5) {
                    world.setBlockState(origin.add(dx, -1, dz), hull, 2);
                }
                if (Math.abs(dx) <= Math.max(1, halfW - 2) && Math.abs(dz) <= 4) {
                    world.setBlockState(origin.add(dx, -2, dz), (dx == 0 && dz % 3 == 0) ? light : hull, 2);
                }
            }
        }
        // 4 Distinct Outrigger Turbine Nacelle Rings!
        int[][] turbines = {{-5, -3}, {5, -3}, {-5, 3}, {5, 3}};
        for (int[] t : turbines) {
            for (int ox = -1; ox <= 1; ox++) {
                for (int oz = -1; oz <= 1; oz++) {
                    boolean center = (ox == 0 && oz == 0);
                    world.setBlockState(origin.add(t[0] + ox, 0, t[1] + oz), center ? light : hull, 2);
                    world.setBlockState(origin.add(t[0] + ox, -1, t[1] + oz), center ? Blocks.IRON_BARS.getDefaultState() : trim, 2);
                }
            }
        }
        // Starboard Command Bridge Island Tower with glass viewports & radar mast!
        for (int dy = 1; dy <= 5; dy++) {
            for (int dx = 2; dx <= 4; dx++) {
                for (int dz = -2; dz <= 1; dz++) {
                    boolean edge = dx == 2 || dx == 4 || dz == -2 || dz == 1;
                    if (dy == 5) world.setBlockState(origin.add(dx, dy, dz), trim, 2);
                    else if (edge) world.setBlockState(origin.add(dx, dy, dz), (dy == 3 || dy == 4) ? glass : hull, 2);
                }
            }
        }
        world.setBlockState(origin.add(3, 6, 0), Blocks.IRON_BARS.getDefaultState(), 2);
        world.setBlockState(origin.add(3, 7, 0), light, 2);

        world.setBlockState(origin.add(-3, 1, -4), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        world.setBlockState(origin.add(-3, 1, 4), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        world.setBlockState(origin.add(0, 1, 0), ModBlocks.STARK_SUPERCHARGER.getDefaultState(), 2);
        BlockPos chestPos = origin.add(-1, 1, 3);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) fillLoot(chest, 2, rng);
    }

    /**
     * 4. ULTRON PRIME'S COLOSSAL 29x29 OCTAGONAL END MEGA CITADEL (500,000 blocks N/S/E/W!)
     * Inverted-pyramid floating keel, sweeping crimson buttress arches, 4 jagged 26-block spires, & levitating core!
     */
    private static void buildUltronEndMegaCitadel(ServerWorld world, BlockPos origin, Random rng) {
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState wall = Blocks.DEEPSLATE_TILES.getDefaultState();
        BlockState crimson = Blocks.REDSTONE_BLOCK.getDefaultState();
        BlockState obsidian = Blocks.OBSIDIAN.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // Inverted-pyramid floating obsidian keel beneath the citadel (dy = -6..-1)
        for (int dy = -6; dy <= -1; dy++) {
            int rad = 14 + dy * 2;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > rad * 2 - 4) continue;
                    boolean core = (dx == 0 && dz == 0);
                    world.setBlockState(origin.add(dx, dy, dz), core ? crimson : obsidian, 2);
                }
            }
        }

        // Octagonal Main Citadel War-Arena (radius 14) with elevated throne dais
        for (int dx = -14; dx <= 14; dx++) {
            for (int dz = -14; dz <= 14; dz++) {
                int man = Math.abs(dx) + Math.abs(dz);
                if (man > 22) continue;
                boolean rim = (Math.abs(dx) == 14 || Math.abs(dz) == 14 || man == 22);
                boolean conduit = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz)) && man <= 20;
                world.setBlockState(origin.add(dx, 0, dz), rim ? obsidian : (conduit ? crimson : floor), 2);
                for (int dy = 1; dy <= 14; dy++) {
                    if (rim && dy <= 5 && Math.abs(dx) > 3 && Math.abs(dz) > 3) {
                        world.setBlockState(origin.add(dx, dy, dz), (dy == 5) ? crimson : wall, 2);
                    } else {
                        world.setBlockState(origin.add(dx, dy, dz), air, 2);
                    }
                }
            }
        }

        // 4 Towering Jagged Spire Buttresses curving inward toward a levitating crimson crystal core!
        int[][] spires = {{-11, -11}, {11, -11}, {-11, 11}, {11, 11}};
        for (int[] s : spires) {
            int sx = s[0], sz = s[1];
            int dirX = sx > 0 ? -1 : 1;
            int dirZ = sz > 0 ? -1 : 1;
            for (int dy = 1; dy <= 24; dy++) {
                int shift = dy > 14 ? (dy - 14) / 2 : 0;
                int cx = sx + dirX * shift;
                int cz = sz + dirZ * shift;
                int w = dy > 18 ? 0 : 1;
                for (int ox = -w; ox <= w; ox++) {
                    for (int oz = -w; oz <= w; oz++) {
                        boolean core = (ox == 0 && oz == 0);
                        world.setBlockState(origin.add(cx + ox, dy, cz + oz), core ? crimson : wall, 2);
                    }
                }
            }
            world.setBlockState(origin.add(sx + dirX * 5, 25, sz + dirZ * 5), light, 2);
            world.setBlockState(origin.add(sx / 2, 1, sz / 2), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        }

        // Levitating Crimson Energy Crystal suspended at Y + 18!
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) <= 2) {
                        world.setBlockState(origin.add(dx, 18 + dy, dz), (dx == 0 && dy == 0 && dz == 0) ? light : crimson, 2);
                    }
                }
            }
        }

        // Central Raised Throne Dais + Giant Arc Reactor + 2 Superchargers + 4 Vault Chests
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            world.setBlockState(origin.add(dx, 1, dz), obsidian, 2);
        }
        world.setBlockState(origin.add(0, 2, 0), ModBlocks.GIANT_ARC_REACTOR.getDefaultState(), 2);
        world.setBlockState(origin.add(-4, 1, 0), ModBlocks.STARK_SUPERCHARGER.getDefaultState(), 2);
        world.setBlockState(origin.add(4, 1, 0), ModBlocks.STARK_SUPERCHARGER.getDefaultState(), 2);
        int[][] chests = {{0, 10}, {0, -10}, {10, 0}, {-10, 0}};
        for (int[] c : chests) {
            BlockPos cp = origin.add(c[0], 1, c[1]);
            world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
            if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillLoot(ch, 2, rng);
        }
        var ultron = ModEntities.ULTRON_PRIME.create(world, SpawnReason.STRUCTURE);
        if (ultron != null) {
            ultron.refreshPositionAndAngles(origin.getX() + 0.5, origin.getY() + 2.0, origin.getZ() + 5.5, 0f, 0f);
            world.spawnEntity(ultron);
        }
    }

    /**
     * 5. RARE FAR-FROM-SPAWN BOSS MEGA FORTRESSES (Octagonal citadel + 4 corner bastion towers + stepped dome roof!)
     */
    private static void buildBossMegaBase(ServerWorld world, BlockPos origin, int bossPick, Random rng) {
        int r = 7, h = 8;
        BlockState wall = switch (bossPick) {
            case 0 -> ModBlocks.STARK_TITANIUM_CASING.getDefaultState();
            case 1 -> ModBlocks.STARK_FLOOR_TILE.getDefaultState();
            case 2 -> Blocks.RED_NETHER_BRICKS.getDefaultState();
            case 3 -> Blocks.DEEPSLATE_TILES.getDefaultState();
            case 4 -> Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState();
            default -> Blocks.OBSIDIAN.getDefaultState();
        };
        BlockState accent = switch (bossPick) {
            case 0 -> Blocks.IRON_BLOCK.getDefaultState();
            case 1 -> ModBlocks.ACCELERATOR_COIL.getDefaultState();
            case 2 -> Blocks.REDSTONE_BLOCK.getDefaultState();
            case 3 -> Blocks.EMERALD_BLOCK.getDefaultState();
            case 4 -> Blocks.GOLD_BLOCK.getDefaultState();
            default -> Blocks.GOLD_BLOCK.getDefaultState();
        };
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // Chamfered Octagonal Boss Fortress
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                int man = Math.abs(dx) + Math.abs(dz);
                if (man > r * 2 - 3) continue;
                boolean isShell = (Math.abs(dx) == r || Math.abs(dz) == r || man == r * 2 - 3);
                world.setBlockState(origin.add(dx, -1, dz), wall, 2);
                world.setBlockState(origin.add(dx, 0, dz), (Math.abs(dx) == 3 || Math.abs(dz) == 3) ? accent : floor, 2);

                for (int dy = 1; dy <= h; dy++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    if (dy == h) {
                        world.setBlockState(p, (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) ? glass : (isShell ? accent : wall), 2);
                    } else if (isShell) {
                        boolean gate = (dz == -r && Math.abs(dx) <= 1 && dy <= 4);
                        if (gate) world.setBlockState(p, air, 2);
                        else if (dy == 3 || dy == 4) world.setBlockState(p, (dx == 0 || dz == 0) ? accent : glass, 2);
                        else world.setBlockState(p, wall, 2);
                    } else {
                        world.setBlockState(p, air, 2);
                    }
                }
            }
        }
        // Stepped Dome Crown + 4 Corner Bastion Watchtowers!
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 6) continue;
                world.setBlockState(origin.add(dx, h + 1, dz), (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? light : accent, 2);
            }
        }
        int[][] bastions = {{-5, -5}, {5, -5}, {-5, 5}, {5, 5}};
        for (int[] b : bastions) {
            for (int dy = 1; dy <= h + 4; dy++) {
                world.setBlockState(origin.add(b[0], dy, b[1]), dy % 3 == 0 ? accent : wall, 2);
            }
            world.setBlockState(origin.add(b[0], h + 5, b[1]), light, 2);
        }

        // Defense Turrets + Giant Arc Reactor + 2 Legendary Vault Chests
        world.setBlockState(origin.add(-4, h + 2, 0), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        world.setBlockState(origin.add(4, h + 2, 0), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        world.setBlockState(origin.add(0, 1, 0), ModBlocks.GIANT_ARC_REACTOR.getDefaultState(), 2);
        for (int cx : new int[]{-2, 2}) {
            BlockPos cp = origin.add(cx, 1, r - 2);
            world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
            if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillLoot(ch, 2, rng);
        }

        var bossType = switch (bossPick) {
            case 0 -> ModEntities.IRON_MONGER;
            case 1 -> ModEntities.WHIPLASH;
            case 2 -> ModEntities.CRIMSON_DYNAMO;
            case 3 -> ModEntities.TITANIUM_MAN;
            case 4 -> ModEntities.MANDARIN;
            default -> ModEntities.INFINITE_ULTRON;
        };
        var boss = bossType.create(world, SpawnReason.STRUCTURE);
        if (boss != null) {
            boss.refreshPositionAndAngles(origin.getX() + 0.5, origin.getY() + 1.5, origin.getZ() + 3.5, 0f, 0f);
            world.spawnEntity(boss);
        }
    }

    private static void fillLoot(ChestBlockEntity chest, int rarity, Random rng) {
        if (rarity == 0) {
            // Common Outpost: basic starter materials & supplies
            chest.setStack(0, new ItemStack(ModItems.STARK_CIRCUIT, 1 + rng.nextInt(3)));
            chest.setStack(1, new ItemStack(ModItems.RAW_PALLADIUM, 1 + rng.nextInt(2)));
            chest.setStack(2, new ItemStack(net.minecraft.item.Items.IRON_INGOT, 3 + rng.nextInt(4)));
            chest.setStack(3, new ItemStack(net.minecraft.item.Items.COPPER_INGOT, 3 + rng.nextInt(4)));
            chest.setStack(4, new ItemStack(ModItems.CHLOROPHYLL_ELIXIR, 1 + rng.nextInt(2)));
            if (rng.nextInt(3) == 0) chest.setStack(5, new ItemStack(ModItems.ARC_BATTERY_CELL, 1));
        } else if (rarity == 1) {
            // Rare Research Lab: early-mid alloys + chance for a Tier 1-2 mod/module
            chest.setStack(0, new ItemStack(ModItems.STARK_CIRCUIT, 2 + rng.nextInt(3)));
            chest.setStack(1, new ItemStack(ModItems.PALLADIUM_INGOT, 1 + rng.nextInt(3)));
            chest.setStack(2, new ItemStack(ModItems.GOLD_TITANIUM_INGOT, 1 + rng.nextInt(2)));
            chest.setStack(3, new ItemStack(ModItems.ARC_BATTERY_CELL, 1));
            chest.setStack(4, new ItemStack(ModItems.CHLOROPHYLL_ELIXIR, 2));
            if (rng.nextInt(2) == 0) {
                chest.setStack(5, new ItemStack(rng.nextBoolean() ? ModItems.MOD_CAPACITOR_I : ModItems.MOD_SOLAR_ARRAY));
            }
            if (rng.nextInt(3) == 0) {
                chest.setStack(6, new ItemStack(rng.nextBoolean()
                    ? ModItems.WEAPON_MODULES.get(SuitWeapon.REPULSOR)
                    : ModItems.TECH_MODULES.get(SuitAbility.THERMAL_OPTICS)));
            }
        } else {
            // Legendary Vault / Tower / Helicarrier: mid-late components, NO free Quantum/Mark LXXXV!
            chest.setStack(0, new ItemStack(ModItems.GOLD_TITANIUM_INGOT, 2 + rng.nextInt(3)));
            chest.setStack(1, new ItemStack(ModItems.VIBRANIUM_INGOT, 1 + rng.nextInt(2)));
            chest.setStack(2, new ItemStack(ModItems.STARK_CIRCUIT, 3 + rng.nextInt(3)));
            chest.setStack(3, new ItemStack(ModItems.ARC_BATTERY_CELL, 1 + rng.nextInt(2)));
            if (rng.nextInt(3) == 0) chest.setStack(4, new ItemStack(ModItems.NANOTECH_CLUSTER, 1));
            if (rng.nextInt(2) == 0) {
                chest.setStack(5, new ItemStack(rng.nextBoolean() ? ModItems.MOD_CAPACITOR_II : ModItems.MOD_SUPERCONDUCTOR));
            }
            if (rng.nextInt(3) == 0) {
                chest.setStack(6, new ItemStack(rng.nextBoolean()
                    ? ModItems.WEAPON_MODULES.get(SuitWeapon.MICRO_MISSILES)
                    : ModItems.TECH_MODULES.get(SuitAbility.ENERGY_SHIELD)));
            }
            if (rng.nextInt(4) == 0) chest.setStack(7, new ItemStack(ModItems.STARK_SUPPLY_FLARE, 1));
        }
    }
}
