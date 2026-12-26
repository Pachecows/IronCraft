package com.pachecows.ironcraft.world;

import com.pachecows.ironcraft.block.StarkArmorStandBlockEntity;
import com.pachecows.ironcraft.registry.ModBlocks;
import com.pachecows.ironcraft.registry.ModEntities;
import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.suit.SuitAbility;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitPreset;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/**
 * Progressive Multi-Thousand-Block Mega-Base & Castle Engine:
 * Places 350 blocks per server tick so 15,000-22,000 block castles and sci-fi citadels
 * assemble smoothly with ZERO world-loading stall or TPS freeze!
 *
 * Architectures inspired by iconic Minecraft Mega-Castles & Hermitcraft Sci-Fi Mega-Bases:
 * 1. Concentric Stark-Medieval Mega-Castle Fortress (55x55, 36m Keep, Dual Curtain Walls, 4 Bastions, Twin-Tower Gatehouse & Bridge)
 * 2. Hermitcraft Cyber-Citadel with 2 Colossal Floating Orbital Rings (57x57, 52m Spire, Dual Floating Halos, Boost Rings)
 * 3. Colossal 60-Block MCU Stark Tower Mega-Skyscraper (5 Elevator Floors, Cantilevered Pad, Penthouse, DUM-E)
 * 4. Ultron Prime's 61x61 Floating End Mega-Citadel Castle (Inverted Obsidian Keel, 8 Bastions, 4 Curved 44m Crimson Spires & Levitating Sphere)
 */
public class MegaBaseBuilder {
    private record BlockOp(BlockPos pos, BlockState state) {}

    private static final class ActiveJob {
        final ServerWorld world;
        final List<BlockOp> ops;
        final Runnable onComplete;
        int index = 0;

        ActiveJob(ServerWorld world, List<BlockOp> ops, Runnable onComplete) {
            this.world = world;
            this.ops = ops;
            this.onComplete = onComplete;
        }
    }

    private record PendingWorldgen(ServerWorld world, BlockPos origin, String kind) {}

    private static final Queue<ActiveJob> JOBS = new ArrayDeque<>();
    private static final java.util.concurrent.ConcurrentLinkedQueue<PendingWorldgen> PENDING_WORLDGEN = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static final java.util.Set<String> BUILT_WORLDGEN_KEYS = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final int BLOCKS_PER_TICK = 4500;

    private static boolean tryQueueSchematic(ServerWorld world, BlockPos origin, String structureId, Runnable finish) {
        List<LitematicSchematicLoader.PlacedBlock> schem = LitematicSchematicLoader.tryLoad(structureId, origin);
        if (schem == null || schem.isEmpty()) return false;
        List<BlockOp> ops = new ArrayList<>(schem.size());
        for (var pb : schem) ops.add(new BlockOp(pb.pos(), pb.state()));
        JOBS.add(new ActiveJob(world, ops, finish));
        return true;
    }

    public static void enqueueWorldgenStructure(ServerWorld world, BlockPos origin, String kind) {
        // Never allow duplicate copies of the unique Veronica Space Station in Low Earth Orbit!
        if ("veronica_space_station".equals(kind)) {
            String singletonKey = world.getRegistryKey().getValue() + ":veronica_singleton";
            if (!BUILT_WORLDGEN_KEYS.add(singletonKey)) return;
        }
        String key = world.getRegistryKey().getValue() + ":" + kind + ":" + (origin.getX() >> 4) + "," + (origin.getZ() >> 4);
        if (BUILT_WORLDGEN_KEYS.add(key)) {
            PENDING_WORLDGEN.add(new PendingWorldgen(world, origin, kind));
        }
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(MegaBaseBuilder::tick);
    }

    private static void tick(MinecraftServer server) {
        // Drain any structures discovered by native `/locate`-compatible worldgen into progressive build jobs!
        PendingWorldgen wg;
        while ((wg = PENDING_WORLDGEN.poll()) != null) {
            if (!wg.world().isChunkLoaded(wg.origin())) {
                // Re-queue until chunk is loaded by a player visiting the located structure
                PENDING_WORLDGEN.add(wg);
                break;
            }
            Random rng = new Random(wg.origin().asLong() ^ 0x57A2C9L);
            // If a .litematic or .schem exists (in config/ironcraft/schematics/ or bundled in JAR), place it automatically!
            if (tryQueueSchematic(wg.world(), wg.origin(), wg.kind(), null)) {
                continue;
            }
            switch (wg.kind()) {
                case "stark_tower" -> queueMegaStarkTower(wg.world(), wg.origin(), rng);
                case "malibu_mansion" -> queueMalibuMansion(wg.world(), wg.origin(), rng);
                case "cyber_citadel" -> queueCyberCitadel(wg.world(), wg.origin(), rng);
                case "shield_helicarrier" -> queueMegaHelicarrier(wg.world(), wg.origin(), rng);
                case "boss_mega_castle" -> queueConcentricMegaCastle(wg.world(), wg.origin(), rng.nextInt(4), rng);
                case "iron_monger_foundry" -> queueIronMongerFoundry(wg.world(), wg.origin(), rng);
                case "ultron_end_citadel" -> queueUltronMegaCitadel(wg.world(), wg.origin(), rng);
                case "veronica_space_station" -> queueVeronicaSpaceStation(wg.world(), wg.origin(), rng);
                default -> queueStarkResearchCampus(wg.world(), wg.origin(), rng.nextInt(3), rng);
            }
        }

        ActiveJob job = JOBS.peek();
        if (job == null) return;
        int placed = 0;
        while (job.index < job.ops.size() && placed < BLOCKS_PER_TICK) {
            BlockOp op = job.ops.get(job.index++);
            if (job.world.isChunkLoaded(op.pos())) {
                job.world.setBlockState(op.pos(), op.state(), 2);
            }
            placed++;
        }
        if (job.index >= job.ops.size()) {
            JOBS.poll();
            if (job.onComplete != null) job.onComplete.run();
        }
    }

    /**
     * 1. COLOSSAL CONCENTRIC MEGA-CASTLE FORTRESS (220,000+ blocks, 115x115 footprint, 68m Central Keep!)
     */
    public static int queueConcentricMegaCastle(ServerWorld world, BlockPos origin, int bossPick, Random rng) {
        if (tryQueueSchematic(world, origin, "boss_mega_castle", null)) return 1;
        List<BlockOp> ops = new ArrayList<>(240000);
        BlockState stone = Blocks.STONE_BRICKS.getDefaultState();
        BlockState deep = Blocks.DEEPSLATE_TILES.getDefaultState();
        BlockState dark = Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState();
        BlockState starkWall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState starkFloor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        BlockState accent = switch (bossPick) {
            case 0 -> Blocks.IRON_BLOCK.getDefaultState();
            case 1 -> Blocks.POLISHED_BASALT.getDefaultState();
            case 2 -> Blocks.RED_NETHER_BRICKS.getDefaultState();
            case 3 -> Blocks.DARK_PRISMARINE.getDefaultState();
            case 4 -> Blocks.GILDED_BLACKSTONE.getDefaultState();
            default -> Blocks.CRYING_OBSIDIAN.getDefaultState();
        };
        BlockState roadMat = Blocks.POLISHED_ANDESITE.getDefaultState();
        BlockState bridgeWood = Blocks.DARK_OAK_PLANKS.getDefaultState();
        BlockState castleLight = Blocks.SEA_LANTERN.getDefaultState();

        int outerR = 57; // 115x115 colossal footprint!
        // A. Deep 11-Block Stepped Stone/Deepslate Mountain Citadel Plinth & Courtyard (115x115 x 11 = ~145,000 blocks!)
        for (int dy = -10; dy <= 0; dy++) {
            for (int dx = -outerR; dx <= outerR; dx++) {
                for (int dz = -outerR; dz <= outerR; dz++) {
                    if (dy == 0) {
                        boolean road = Math.abs(dx) <= 3 || Math.abs(dz) <= 3;
                        ops.add(new BlockOp(origin.add(dx, 0, dz), road ? ((dx == 0 || dz == 0) ? castleLight : roadMat) : stone));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy <= -5 ? dark : deep));
                    }
                }
            }
        }

        // B. Massive Outer Curtain Wall (height 16, 4 blocks thick + walkable parapet + crenellations!)
        for (int dx = -outerR; dx <= outerR; dx++) {
            for (int dz = -outerR; dz <= outerR; dz++) {
                int edgeDist = Math.min(outerR - Math.abs(dx), outerR - Math.abs(dz));
                if (edgeDist < 0 || edgeDist > 3) continue;
                boolean gate = (dz <= -outerR + 3 && Math.abs(dx) <= 5);
                for (int dy = 1; dy <= 17; dy++) {
                    if (gate && dy <= 9) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy == 9 ? Blocks.IRON_BARS.getDefaultState() : air));
                        continue;
                    }
                    if (dy == 17) {
                        if ((edgeDist == 0 || edgeDist == 3) && ((dx + dz) & 1) == 0) {
                            ops.add(new BlockOp(origin.add(dx, dy, dz), dark));
                        }
                    } else if (dy == 16 && (edgeDist == 1 || edgeDist == 2)) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), starkFloor));
                    } else {
                        BlockState mat = (dy <= 4) ? deep : (dy == 12 && edgeDist == 0 ? accent : stone);
                        ops.add(new BlockOp(origin.add(dx, dy, dz), mat));
                    }
                }
            }
        }

        // C. Grand Fortified Approach Bridge (-Z) & Twin Gatehouse Towers
        for (int dz = -outerR - 18; dz <= -outerR - 1; dz++) {
            for (int dx = -6; dx <= 6; dx++) {
                ops.add(new BlockOp(origin.add(dx, -1, dz), deep));
                ops.add(new BlockOp(origin.add(dx, 0, dz), Math.abs(dx) == 6 ? dark : bridgeWood));
                if (Math.abs(dx) == 6) {
                    ops.add(new BlockOp(origin.add(dx, 1, dz), stone));
                    if (dz % 4 == 0) ops.add(new BlockOp(origin.add(dx, 2, dz), castleLight));
                }
            }
        }
        for (int gx : new int[]{-8, 8}) {
            addRoundTower(ops, origin.add(gx, 0, -outerR), 5, 28, deep, stone, accent, light, glass);
        }

        // D. 8 Massive Round Bastion Towers (4 Corners + 4 Wall Midpoints, radius 7, height 30!)
        int[][] bastions = {
            {-outerR, -outerR}, {outerR, -outerR}, {-outerR, outerR}, {outerR, outerR},
            {0, outerR}, {-outerR, 0}, {outerR, 0}
        };
        for (int[] c : bastions) {
            addRoundTower(ops, origin.add(c[0], 0, c[1]), 7, 30, deep, stone, accent, light, glass);
        }

        // E. Inner High Curtain Wall (65x65, height 22, 3 blocks thick + 4 Inner Bastions!)
        int innerR = 32;
        for (int dx = -innerR; dx <= innerR; dx++) {
            for (int dz = -innerR; dz <= innerR; dz++) {
                int edgeDist = Math.min(innerR - Math.abs(dx), innerR - Math.abs(dz));
                if (edgeDist < 0 || edgeDist > 2) continue;
                boolean gate = (dz <= -innerR + 2 && Math.abs(dx) <= 4);
                for (int dy = 1; dy <= 23; dy++) {
                    if (gate && dy <= 8) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        continue;
                    }
                    if (dy == 23) {
                        if (edgeDist == 0 && ((dx + dz) & 1) == 0) ops.add(new BlockOp(origin.add(dx, dy, dz), accent));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy <= 5 ? deep : (dy == 16 ? starkWall : stone)));
                    }
                }
            }
        }
        for (int[] ic : new int[][]{{-innerR, -innerR}, {innerR, -innerR}, {-innerR, innerR}, {innerR, innerR}}) {
            addRoundTower(ops, origin.add(ic[0], 0, ic[1]), 5, 34, deep, stone, accent, light, glass);
        }

        // F. Commanding 31x31 Central Keep (height 52 + steep pitched spire to Y = 68!)
        int keepR = 15;
        for (int dy = 1; dy <= 44; dy++) {
            for (int dx = -keepR; dx <= keepR; dx++) {
                for (int dz = -keepR; dz <= keepR; dz++) {
                    boolean edge = Math.abs(dx) == keepR || Math.abs(dz) == keepR;
                    boolean pillar = (Math.abs(dx) == keepR && Math.abs(dz) % 5 == 0) || (Math.abs(dz) == keepR && Math.abs(dx) % 5 == 0);
                    if (dy == 14 || dy == 28 || dy == 44) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), edge ? dark : starkFloor));
                    } else if (edge) {
                        boolean door = (dz == -keepR && Math.abs(dx) <= 3 && dy <= 7);
                        boolean win = !pillar && ((dy >= 5 && dy <= 11) || (dy >= 18 && dy <= 24) || (dy >= 33 && dy <= 40))
                            && (Math.abs(dx) % 3 == 0 || Math.abs(dz) % 3 == 0);
                        if (door) ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        else if (pillar) ops.add(new BlockOp(origin.add(dx, dy, dz), dark));
                        else if (win) ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 14 == 0 ? accent : starkWall));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }
        for (int step = 0; step <= 15; step++) {
            int r = keepR - step;
            int dy = 45 + step;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) == r || Math.abs(dz) == r || step == 15) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), (step % 2 == 0) ? dark : accent));
                    }
                }
            }
        }
        for (int sy = 61; sy <= 68; sy++) ops.add(new BlockOp(origin.add(0, sy, 0), sy == 68 ? light : Blocks.IRON_BARS.getDefaultState()));

        // Interior Equipment: Elevators, Giant Arc Reactor, Vault Chests & Boss!
        for (int ey : new int[]{0, 14, 28, 44}) ops.add(new BlockOp(origin.add(6, ey, 6), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 1, 0), ModBlocks.GIANT_ARC_REACTOR.getDefaultState()));

        Runnable finish = () -> {
            for (int cx : new int[]{-4, 0, 4}) {
                BlockPos cp = origin.add(cx, 1, 10);
                world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
                if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
            }
            if (bossPick >= 0) {
                EntityType<?> bossType = switch (bossPick) {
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
        };

        JOBS.add(new ActiveJob(world, ops, finish));
        return ops.size();
    }

    /**
     * 2. HERMITCRAFT-STYLE COLOSSAL CYBER-CITADEL (220,000+ blocks, 121x121 footprint, 112m tall, 3 Floating Rings!)
     */
    public static int queueCyberCitadel(ServerWorld world, BlockPos origin, Random rng) {
        if (tryQueueSchematic(world, origin, "cyber_citadel", null)) return 1;
        List<BlockOp> ops = new ArrayList<>(240000);
        BlockState quartz = Blocks.SMOOTH_QUARTZ.getDefaultState();
        BlockState dark = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        BlockState wall = Blocks.WHITE_CONCRETE.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = Blocks.SEA_LANTERN.getDefaultState();
        BlockState copper = Blocks.CYAN_TERRACOTTA.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // A. Colossal 121x121 Octagonal Terraced Foundation Deck (r = 60, Y = -12..0 -> ~150,000 blocks!)
        int baseR = 60;
        for (int dy = -12; dy <= 0; dy++) {
            for (int dx = -baseR; dx <= baseR; dx++) {
                for (int dz = -baseR; dz <= baseR; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > 86) continue;
                    if (dy == 0) {
                        boolean rim = Math.abs(dx) == baseR || Math.abs(dz) == baseR || Math.abs(dx) + Math.abs(dz) == 86;
                        boolean cross = Math.abs(dx) <= 2 || Math.abs(dz) <= 2;
                        ops.add(new BlockOp(origin.add(dx, 0, dz), rim ? quartz : (cross ? light : floor)));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 4 == 0 ? copper : dark));
                    }
                }
            }
        }

        // B. Massive 55x55 Brutalist Lower Citadel (r = 27, Y = 1..18)
        for (int dy = 1; dy <= 18; dy++) {
            for (int dx = -27; dx <= 27; dx++) {
                for (int dz = -27; dz <= 27; dz++) {
                    int man = Math.abs(dx) + Math.abs(dz);
                    if (man > 39) continue;
                    boolean shell = Math.abs(dx) == 27 || Math.abs(dz) == 27 || man == 39;
                    if (dy == 18) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), shell ? quartz : floor));
                    } else if (shell) {
                        boolean gate = (dz == -27 && Math.abs(dx) <= 5 && dy <= 8);
                        if (gate) ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        else if (dy == 9) ops.add(new BlockOp(origin.add(dx, dy, dz), light));
                        else if (dy >= 4 && dy <= 14 && (Math.abs(dx) % 5 == 0 || Math.abs(dz) % 5 == 0)) ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), (dy % 4 == 0) ? quartz : dark));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }

        // C. Soaring 96-Block Tapered Central Cyber-Spire (Y = 19..96, radius 18 -> 13 -> 9 -> 6)
        for (int dy = 19; dy <= 96; dy++) {
            int rad = dy < 40 ? 18 : (dy < 64 ? 13 : (dy < 82 ? 9 : 6));
            int maxOct = rad * 2 - 4;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    int man = Math.abs(dx) + Math.abs(dz);
                    if (man > maxOct) continue;
                    boolean shell = Math.abs(dx) == rad || Math.abs(dz) == rad || man == maxOct;
                    if (dy == 40 || dy == 64 || dy == 82 || dy == 96) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), shell ? quartz : floor));
                    } else if (shell) {
                        if (dx == 0 || dz == 0) ops.add(new BlockOp(origin.add(dx, dy, dz), light));
                        else if (dy % 6 == 0) ops.add(new BlockOp(origin.add(dx, dy, dz), quartz));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), (Math.abs(dx) == rad && Math.abs(dz) <= 3) || (Math.abs(dz) == rad && Math.abs(dx) <= 3) ? glass : wall));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), (dx == 0 && dz == 0) ? light : air));
                    }
                }
            }
        }
        for (int sy = 97; sy <= 112; sy++) ops.add(new BlockOp(origin.add(0, sy, 0), sy == 112 ? light : Blocks.IRON_BARS.getDefaultState()));

        // D. 4 Giant Outer Energy Pylon Towers (r = 46, height 56!)
        for (int[] p : new int[][]{{44, 0}, {-44, 0}, {0, 44}, {0, -44}}) {
            addRoundTower(ops, origin.add(p[0], 0, p[1]), 6, 48, dark, wall, copper, light, glass);
        }

        // E. THREE COLOSSAL FLOATING ORBITAL HALO RINGS (r = 34, 46, 56!)
        addFloatingRing(ops, origin, 36, 31.0, 35.5, 0.12, quartz, copper, light, dark);
        addFloatingRing(ops, origin, 56, 42.0, 46.5, -0.14, dark, quartz, light, copper);
        addFloatingRing(ops, origin, 76, 52.0, 56.5, 0.10, quartz, copper, light, dark);

        // F. 4 Cardinal Docking Sky-Bridges + Boost Rings!
        for (int[] dir : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
            for (int d = 18; d <= 40; d++) {
                for (int w = -3; w <= 3; w++) {
                    int bx = dir[0] * d + dir[1] * w;
                    int bz = dir[1] * d + dir[0] * w;
                    ops.add(new BlockOp(origin.add(bx, 40, bz), Math.abs(w) == 3 ? light : floor));
                }
            }
            ops.add(new BlockOp(origin.add(dir[0] * 42, 42, dir[1] * 42), ModBlocks.STARK_BOOST_RING.getDefaultState()));
        }

        // Interior Stark Tech Suite: Elevators, DUM-E, Holo-Table, Giant Arc Reactor, Forcefield & Turrets!
        for (int ey : new int[]{0, 10, 22, 36, 48}) ops.add(new BlockOp(origin.add(4, ey, 4), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 1, 0), ModBlocks.GIANT_ARC_REACTOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(-4, 1, 4), ModBlocks.STARK_DUME_BOT.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 11, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 23, 0), ModBlocks.STARK_FORCEFIELD_GENERATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 49, 4), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 49, -4), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));

        Runnable finish = () -> {
            for (int cx : new int[]{-3, 3}) {
                BlockPos cp = origin.add(cx, 1, 8);
                world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
                if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
            }
            BlockPos standPos = origin.add(0, 1, 8);
            world.setBlockState(standPos, ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);
            if (world.getBlockEntity(standPos) instanceof StarkArmorStandBlockEntity stand) {
                ItemStack[] pieces = SuitHelper.createPresetSuit(SuitPreset.MARK_III);
                stand.setPiece(0, pieces[0]); // Prototype helmet & chestplate display
                stand.setPiece(1, pieces[1]);
            }
        };

        JOBS.add(new ActiveJob(world, ops, finish));
        return ops.size();
    }

    /**
     * 3. MONUMENTAL 115-BLOCK MCU AVENGERS / STARK TOWER SKYSCRAPER (41x41 Plaza, 7 Elevator Floors, 115m Tall!)
     */
    public static int queueMegaStarkTower(ServerWorld world, BlockPos origin, Random rng) {
        if (tryQueueSchematic(world, origin, "stark_tower", null)) return 1;
        List<BlockOp> ops = new ArrayList<>(48000);
        BlockState wall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState dark = ModBlocks.STARK_TITANIUM_CASING.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.getDefaultState();
        BlockState slate = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        BlockState water = Blocks.WATER.getDefaultState();
        BlockState sea = Blocks.SEA_LANTERN.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // A. Monumental 95x95 Manhattan City-Block Quartz & Slate Plaza + 14-Block Deep Foundation & 4 Reflecting Pools (~135,000 blocks!)
        for (int dy = -13; dy <= 0; dy++) {
            for (int dx = -47; dx <= 47; dx++) {
                for (int dz = -47; dz <= 47; dz++) {
                    if (dy == 0) {
                        boolean rim = Math.abs(dx) == 47 || Math.abs(dz) == 47;
                        boolean pool = (Math.abs(dx) >= 24 && Math.abs(dx) <= 38 && Math.abs(dz) >= 10 && Math.abs(dz) <= 36);
                        ops.add(new BlockOp(origin.add(dx, 0, dz), pool ? water : (rim ? slate : ((Math.abs(dx) <= 3 || Math.abs(dz) <= 3) ? quartz : floor))));
                    } else if (dy == -1) {
                        boolean pool = (Math.abs(dx) >= 24 && Math.abs(dx) <= 38 && Math.abs(dz) >= 10 && Math.abs(dz) <= 36);
                        ops.add(new BlockOp(origin.add(dx, -1, dz), pool ? sea : dark));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 4 == 0 ? dark : slate));
                    }
                }
            }
        }

        // B. Towering Sculpted Glass & Exoskeleton Main Skyscraper (Y = 1 .. 84, radius 22 -> 18 -> 15)
        for (int dy = 1; dy <= 84; dy++) {
            int rad = dy < 28 ? 22 : (dy < 56 ? 18 : 15);
            int maxOct = rad * 2 - 6;
            boolean deckFloor = (dy == 16 || dy == 32 || dy == 48 || dy == 64 || dy == 82);
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    int man = Math.abs(dx) + Math.abs(dz);
                    if (man > maxOct) continue;
                    boolean edge = Math.abs(dx) == rad || Math.abs(dz) == rad || man == maxOct;
                    if (deckFloor) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), edge ? quartz : ((dx == 0 || dz == 0) ? light : floor)));
                    } else if (edge) {
                        boolean lobbyDoor = (dz == -rad && Math.abs(dx) <= 5 && dy <= 9);
                        boolean diagTruss = ((dx + dy) % 10 == 0 || (dz - dy) % 10 == 0);
                        if (lobbyDoor) ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        else if (dx == 0 || dz == 0) ops.add(new BlockOp(origin.add(dx, dy, dz), light));
                        else if (diagTruss) ops.add(new BlockOp(origin.add(dx, dy, dz), quartz));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }

        // C. Iconic Monumental Cantilevered Iron Man Landing Pad jutting out -Z at Y = 82 (31x23)!
        for (int dx = -15; dx <= 15; dx++) {
            for (int dz = -38; dz <= -15; dz++) {
                double d = Math.hypot(dx, dz + 26);
                boolean rim = Math.abs(dx) == 15 || dz == -38;
                boolean arcCircle = Math.abs(d - 7.5) < 1.0;
                ops.add(new BlockOp(origin.add(dx, 82, dz), rim ? quartz : (arcCircle ? light : (dx == 0 ? quartz : floor))));
                ops.add(new BlockOp(origin.add(dx, 81, dz), dark));
                if (Math.abs(dx) <= 11 && dz >= -34) ops.add(new BlockOp(origin.add(dx, 80, dz), slate));
            }
        }
        for (int step = 0; step <= 18; step++) {
            ops.add(new BlockOp(origin.add(-9, 62 + step, -16 - step), quartz));
            ops.add(new BlockOp(origin.add(9, 62 + step, -16 - step), quartz));
        }

        // D. Asymmetric Tapered Upper Penthouse Spire (Y = 83 .. 144, offset +Z like MCU Avengers Tower!)
        for (int dy = 83; dy <= 144; dy++) {
            int rad = dy < 102 ? 13 : (dy < 122 ? 10 : (dy < 136 ? 7 : 5));
            boolean floorLvl = (dy == 102 || dy == 122 || dy == 144);
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad + 5; dz <= rad + 5; dz++) {
                    boolean edge = Math.abs(dx) == rad || dz == -rad + 5 || dz == rad + 5;
                    if (floorLvl) ops.add(new BlockOp(origin.add(dx, dy, dz), edge ? quartz : floor));
                    else if (edge) ops.add(new BlockOp(origin.add(dx, dy, dz), (dx == 0) ? light : (dy % 7 == 0 ? wall : glass)));
                    else ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                }
            }
        }
        for (int sy = 145; sy <= 165; sy++) {
            ops.add(new BlockOp(origin.add(-2, sy, 5), sy >= 162 ? light : (sy <= 154 ? quartz : Blocks.IRON_BARS.getDefaultState())));
            ops.add(new BlockOp(origin.add(2, sy, 5), sy >= 162 ? light : (sy <= 154 ? quartz : Blocks.IRON_BARS.getDefaultState())));
        }

        // 8-Floor Working Space/Shift Repulsor Elevators + Full Stark Command Suite!
        for (int ey : new int[]{0, 16, 32, 48, 64, 82, 102, 122}) ops.add(new BlockOp(origin.add(6, ey, 6), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(-6, 1, 6), ModBlocks.STARK_DUME_BOT.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 1, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 83, -26), ModBlocks.GIANT_ARC_REACTOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(-12, 83, -36), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(12, 83, -36), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 86, -40), ModBlocks.STARK_BOOST_RING.getDefaultState()));

        Runnable finish = () -> {
            for (int cx : new int[]{-4, 4}) {
                BlockPos cp = origin.add(cx, 1, 9);
                world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
                if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
            }
        };

        JOBS.add(new ActiveJob(world, ops, finish));
        return ops.size();
    }

    /**
     * 4. INFINITE ULTRON (FINAL BOSS) 61x61 END MEGA-CITADEL (~24,000+ blocks!)
     * Modeled after the iconic 8-Wrench-Monolith + Chained 4-Hanging-Cone Mega-Base in BLACK, RED, ORANGE & YELLOW!
     * - 8 Colossal 46-block-tall angular outward-bent Wrench Monoliths arranged in a circle (radius 27)
     * - 4 Giant Inverted-Cone Hanging Spires suspended in the center by massive diagonal obsidian-gold chains
     * - Geometric central arena platform with glowing orange/yellow/red concentric rings & INFINITE ULTRON (Six Stones)!
     */
    public static int queueUltronMegaCitadel(ServerWorld world, BlockPos origin, Random rng) {
        if (tryQueueSchematic(world, origin, "ultron_end_citadel", null)) return 1;
        List<BlockOp> ops = new ArrayList<>(26000);
        BlockState black = Blocks.BLACK_CONCRETE.getDefaultState();
        BlockState obs = Blocks.OBSIDIAN.getDefaultState();
        BlockState red = Blocks.RED_CONCRETE.getDefaultState();
        BlockState darkRed = Blocks.RED_NETHER_BRICKS.getDefaultState();
        BlockState orange = Blocks.ORANGE_CONCRETE.getDefaultState();
        BlockState yellow = Blocks.YELLOW_CONCRETE.getDefaultState();
        BlockState glow = Blocks.SHROOMLIGHT.getDefaultState();
        BlockState gold = Blocks.GOLD_BLOCK.getDefaultState();

        // A. Colossal 115x115 Concentric Black/Red/Orange/Yellow End Arena & Inverted Obsidian Keel (Y = -20..0, ~150,000 blocks!)
        for (int dy = -20; dy <= 0; dy++) {
            double maxR = 57.0 * (1.0 + dy / 28.0); // 57 at Y=0 tapering smoothly down to 16 at Y=-20!
            int ir = (int) Math.ceil(maxR);
            for (int dx = -ir; dx <= ir; dx++) {
                for (int dz = -ir; dz <= ir; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d > maxR) continue;
                    if (dy == 0) {
                        BlockState top;
                        if (d < 6.0) top = glow;
                        else if (d < 10.0) top = yellow;
                        else if (d < 20.0) top = black;
                        else if (d < 25.0) top = orange;
                        else if (d < 38.0) top = darkRed;
                        else if (d < 44.0) top = red;
                        else top = obs;
                        ops.add(new BlockOp(origin.add(dx, 0, dz), top));
                    } else {
                        boolean rim = d >= maxR - 2.2;
                        ops.add(new BlockOp(origin.add(dx, dy, dz), rim ? (dy % 4 == 0 ? orange : darkRed) : (dy % 2 == 0 ? obs : black)));
                    }
                }
            }
        }

        // B. 8 TITANIC ANGULAR "WRENCH" MONOLITH PILLARS (radius 44..56, height 88!)
        for (int i = 0; i < 8; i++) {
            double ang = i * (Math.PI * 2.0 / 8.0);
            double cos = Math.cos(ang), sin = Math.sin(ang);
            double perpX = -sin, perpZ = cos;

            for (int dy = -8; dy <= 84; dy++) {
                double rCenter;
                if (dy < 16) rCenter = 44.0;
                else if (dy < 34) rCenter = 44.0 + ((dy - 16) / 18.0) * 12.0;
                else if (dy < 66) rCenter = 56.0;
                else rCenter = 56.0 - ((dy - 66) / 18.0) * 11.0;

                // Massive 9x7 framed monolith cross-section
                for (int w = -4; w <= 4; w++) {
                    for (int t = -3; t <= 3; t++) {
                        int bx = (int) Math.round(cos * (rCenter + t) + perpX * w);
                        int bz = (int) Math.round(sin * (rCenter + t) + perpZ * w);
                        boolean frame = (Math.abs(w) == 4 || Math.abs(t) == 3 || dy == 84 || dy == -8);
                        if (!frame && Math.abs(w) < 3 && Math.abs(t) < 2) continue;
                        BlockState mat;
                        if (frame) {
                            mat = (dy % 14 == 0 && Math.abs(w) == 4) ? gold : ((dy % 2 == 0) ? black : obs);
                        } else {
                            if (dy >= 64) mat = yellow;
                            else if (dy >= 36) mat = (Math.abs(w) <= 1 ? glow : orange);
                            else mat = (Math.abs(w) <= 1 ? orange : red);
                        }
                        ops.add(new BlockOp(origin.add(bx, dy, bz), mat));
                    }
                }
            }

            // Massive Diagonal Obsidian-and-Gold Chains suspending the 4 central hanging cones!
            double startR = 45.0, endR = 16.0;
            for (int step = 0; step <= 32; step++) {
                double f = step / 32.0;
                double cr = startR + (endR - startR) * f;
                double sag = Math.sin(f * Math.PI) * 6.5;
                int cx = (int) Math.round(cos * cr);
                int cz = (int) Math.round(sin * cr);
                int cy = (int) Math.round(78.0 - f * 7.0 - sag);
                ops.add(new BlockOp(origin.add(cx, cy, cz), step % 3 == 0 ? gold : obs));
                ops.add(new BlockOp(origin.add(cx, cy - 1, cz), black));
                ops.add(new BlockOp(origin.add(cx, cy + 1, cz), step % 4 == 0 ? orange : obs));
            }
        }

        // C. 4 COLOSSAL HANGING INVERTED-CONE / STALACTITE TOWERS suspended above the arena (Y = 26..78!)
        int[][] cones = {{-14, -14}, {14, -14}, {-14, 14}, {14, 14}};
        for (int[] c : cones) {
            for (int dy = 26; dy <= 78; dy++) {
                double f = (dy - 26) / 52.0;
                double rad = 1.0 + f * 8.5;
                int ir = (int) Math.ceil(rad);
                for (int ox = -ir; ox <= ir; ox++) {
                    for (int oz = -ir; oz <= ir; oz++) {
                        double d = Math.hypot(ox, oz);
                        if (d > rad) continue;
                        boolean rim = d >= rad - 1.5;
                        if (!rim && dy < 74 && dy > 32) continue;
                        BlockState m;
                        if (dy >= 73) m = (dy == 75 ? yellow : (rim ? gold : black));
                        else if (dy % 6 == 0 && rim) m = orange;
                        else if (dy <= 36) m = (rim ? red : glow);
                        else m = rim ? ((ox + oz) % 2 == 0 ? black : darkRed) : obs;
                        ops.add(new BlockOp(origin.add(c[0] + ox, dy, c[1] + oz), m));
                    }
                }
            }
        }

        // Arena Equipment (No friendly turrets that would shoot Infinite Ultron!)
        ops.add(new BlockOp(origin.add(0, 1, 0), ModBlocks.GIANT_ARC_REACTOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(-5, 1, 0), ModBlocks.STARK_SUPERCHARGER.getDefaultState()));
        ops.add(new BlockOp(origin.add(5, 1, 0), ModBlocks.STARK_SUPERCHARGER.getDefaultState()));

        Runnable finish = () -> {
            for (int[] cp : new int[][]{{-6, 6}, {6, 6}, {-6, -6}, {6, -6}}) {
                BlockPos pos = origin.add(cp[0], 1, cp[1]);
                world.setBlockState(pos, Blocks.CHEST.getDefaultState(), 2);
                if (world.getBlockEntity(pos) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
            }
            // Spawn the FINAL BOSS: INFINITE ULTRON (Six Infinity Stones)!
            var finalBoss = ModEntities.INFINITE_ULTRON.create(world, SpawnReason.STRUCTURE);
            if (finalBoss != null) {
                finalBoss.refreshPositionAndAngles(origin.getX() + 0.5, origin.getY() + 2.0, origin.getZ() + 4.5, 0f, 0f);
                world.spawnEntity(finalBoss);
            }
        };

        JOBS.add(new ActiveJob(world, ops, finish));
        return ops.size();
    }

    /**
     * 5. COLOSSAL S.H.I.E.L.D. SKY-HELICARRIER (~16,000+ blocks, 69 blocks long x 45 wingspan!)
     * - Realistic military-naval palette: Gray Concrete hull, Black Concrete asphalt runway, Yellow Concrete hazard stripes,
     *   Iron Blocks, Polished Deepslate keel, 4 massive 13-block-wide VTOL Rotor Turbines, Lower Hangar Bay & Starboard Command Bridge!
     */
    public static int queueMegaHelicarrier(ServerWorld world, BlockPos origin, Random rng) {
        if (tryQueueSchematic(world, origin, "shield_helicarrier", null)) return 1;
        List<BlockOp> ops = new ArrayList<>(18000);
        BlockState hull = Blocks.GRAY_CONCRETE.getDefaultState();
        BlockState hullLight = Blocks.LIGHT_GRAY_CONCRETE.getDefaultState();
        BlockState keel = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        BlockState asphalt = Blocks.BLACK_CONCRETE.getDefaultState();
        BlockState yellow = Blocks.YELLOW_CONCRETE.getDefaultState();
        BlockState white = Blocks.WHITE_CONCRETE.getDefaultState();
        BlockState iron = Blocks.IRON_BLOCK.getDefaultState();
        BlockState bars = Blocks.IRON_BARS.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = Blocks.SEA_LANTERN.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // A. 165-Block Long Avenger-Class Dual-Runway Naval Flight Deck (dz = -82..+82, 53 wide, 220,000+ blocks!)
        for (int dz = -82; dz <= 82; dz++) {
            int halfW;
            if (dz < -56) halfW = Math.max(6, 26 - (-56 - dz));
            else if (dz > 62) halfW = Math.max(10, 26 - (dz - 62));
            else halfW = 26; // Gargantuan 53-block-wide naval flight deck!

            for (int dx = -halfW; dx <= halfW; dx++) {
                boolean rim = (Math.abs(dx) == halfW || Math.abs(dz) == 82);
                boolean mainCenter = (dx == 4 && Math.abs(dz) <= 68);
                boolean angledRunway = (Math.abs((dx + 10) - (dz * 0.14)) < 0.85 && dz >= -54 && dz <= 48);
                boolean sideStripe = (Math.abs(dx) == halfW - 1 && Math.abs(dz) <= 64);

                BlockState deckMat = rim ? hullLight
                    : (mainCenter || angledRunway ? (dz % 4 == 0 ? white : yellow) : (sideStripe ? yellow : asphalt));
                ops.add(new BlockOp(origin.add(dx, 0, dz), deckMat));
                if (rim && dz % 6 == 0) ops.add(new BlockOp(origin.add(dx, 1, dz), bars));

                // Deep 16-Block Armored Hull & Hollow 2-Deck Lower Hangar Bay (Y = -16..-1)
                for (int dy = -16; dy <= -1; dy++) {
                    int layerW = Math.max(4, halfW - (dy <= -13 ? 8 : (dy <= -10 ? 5 : (dy <= -6 ? 2 : 0))));
                    if (Math.abs(dx) > layerW) continue;
                    boolean sideWall = (Math.abs(dx) >= layerW - 1 || Math.abs(dz) >= 76);
                    if (dy == -16 || dy == -9) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), (dx == 0 && dz % 10 == 0) ? light : keel));
                    } else if (sideWall) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 4 == 0 ? hullLight : hull));
                    } else if (Math.abs(dz) <= 52 && dy >= -8) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), keel));
                    }
                }
            }
        }

        // B. 4 GARGANTUAN 27-Block-Wide Outrigger VTOL Turbine Nacelles (spanning 105 blocks wide!)
        int[][] turbines = {{-39, -32}, {39, -32}, {-39, 32}, {39, 32}};
        for (int[] t : turbines) {
            int dir = t[0] > 0 ? 1 : -1;
            for (int sx = 24; sx <= 30; sx++) {
                for (int oz = -4; oz <= 4; oz++) {
                    for (int sy = -6; sy <= -1; sy++) {
                        ops.add(new BlockOp(origin.add(dir * sx, sy, t[1] + oz), sy == -1 ? hullLight : keel));
                    }
                }
            }
            for (int ox = -13; ox <= 13; ox++) {
                for (int oz = -13; oz <= 13; oz++) {
                    double d = Math.hypot(ox, oz);
                    if (d > 13.4) continue;
                    boolean ring = d >= 10.0;
                    boolean hub = d <= 3.0;
                    boolean blade = (ox == 0 || oz == 0 || Math.abs(ox) == Math.abs(oz)) && !ring && !hub;
                    if (ring) {
                        ops.add(new BlockOp(origin.add(t[0] + ox, 2, t[1] + oz), hullLight));
                        ops.add(new BlockOp(origin.add(t[0] + ox, 1, t[1] + oz), hull));
                        ops.add(new BlockOp(origin.add(t[0] + ox, 0, t[1] + oz), hull));
                        ops.add(new BlockOp(origin.add(t[0] + ox, -1, t[1] + oz), keel));
                        ops.add(new BlockOp(origin.add(t[0] + ox, -2, t[1] + oz), keel));
                    } else if (hub) {
                        ops.add(new BlockOp(origin.add(t[0] + ox, 0, t[1] + oz), iron));
                        ops.add(new BlockOp(origin.add(t[0] + ox, -1, t[1] + oz), light));
                    } else if (blade) {
                        ops.add(new BlockOp(origin.add(t[0] + ox, -1, t[1] + oz), bars));
                    } else {
                        ops.add(new BlockOp(origin.add(t[0] + ox, 0, t[1] + oz), air));
                        ops.add(new BlockOp(origin.add(t[0] + ox, -1, t[1] + oz), air));
                    }
                }
            }
        }

        // C. Towering Starboard Armored Command Bridge Island (X = +15..+24, Z = -18..+22, Y = 1..26) + Radar Mast to Y = 44!
        for (int dy = 1; dy <= 26; dy++) {
            for (int dx = 15; dx <= 24; dx++) {
                for (int dz = -18; dz <= 22; dz++) {
                    boolean edge = (dx == 15 || dx == 24 || dz == -18 || dz == 22);
                    if (dy == 8 || dy == 16 || dy == 26) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), edge ? hullLight : keel));
                    } else if (edge) {
                        boolean bridgeWin = (dy >= 20 && dy <= 24) || (dy >= 11 && dy <= 14);
                        boolean door = (dx == 15 && Math.abs(dz - 2) <= 2 && dy <= 5);
                        if (door) ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        else if (bridgeWin) ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 5 == 0 ? hullLight : hull));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }
        for (int sy = 27; sy <= 44; sy++) {
            ops.add(new BlockOp(origin.add(19, sy, 2), sy == 44 ? light : bars));
            if (sy == 34 || sy == 39) {
                for (int rx = 15; rx <= 23; rx++) ops.add(new BlockOp(origin.add(rx, sy, 2), bars));
            }
        }

        // D. 4 Parked S.H.I.E.L.D. Quinjet Silhouettes on the Flight Deck!
        for (int qz : new int[]{-46, -22, 18, 42}) {
            for (int qx = -18; qx <= -10; qx++) ops.add(new BlockOp(origin.add(qx, 1, qz), keel));
            for (int qdz = -5; qdz <= 4; qdz++) ops.add(new BlockOp(origin.add(-14, 1, qz + qdz), qdz <= -2 ? glass : hull));
            ops.add(new BlockOp(origin.add(-14, 2, qz), hullLight));
        }

        // E. Deck Defense Turrets, Multi-Deck Elevators, Holo-Table & DUM-E!
        ops.add(new BlockOp(origin.add(-20, 1, -60), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(20, 1, -60), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(-20, 1, 60), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(20, 1, 60), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        for (int ey : new int[]{-9, 0, 8, 16}) ops.add(new BlockOp(origin.add(19, ey, 2), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, -8, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(-5, -8, 0), ModBlocks.STARK_DUME_BOT.getDefaultState()));
        ops.add(new BlockOp(origin.add(5, -8, 0), ModBlocks.STARK_ARMOR_STATION.getDefaultState()));
        ops.add(new BlockOp(origin.add(4, 5, -78), ModBlocks.STARK_BOOST_RING.getDefaultState()));

        Runnable finish = () -> {
            for (int cx : new int[]{-4, 4}) {
                BlockPos cp = origin.add(cx, -4, 10);
                world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
                if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
            }
        };

        JOBS.add(new ActiveJob(world, ops, finish));
        return ops.size();
    }

    /**
     * 6. TONY STARK'S MASSIVE 65x55 MULTI-WING MALIBU CLIFFSIDE ESTATE & 10-BAY HALL OF ARMOR!
     * - 2-Story Underground Cliffside Workshop Garage (r=23) with ocean-facing panoramic glass & 10 Armor Stands
     * - Sweeping 2-Story Curved White & Panoramic-Glass Rotunda + Warm Dark-Oak Ceilings
     * - West Illuminated Infinity Pool Terrace + East Cantilevered Iron Man Takeoff Deck
     */
    public static int queueMalibuMansion(ServerWorld world, BlockPos origin, Random rng) {
        if (tryQueueSchematic(world, origin, "malibu_mansion", null)) return 1;
        List<BlockOp> ops = new ArrayList<>(38000);
        BlockState white = Blocks.WHITE_CONCRETE.getDefaultState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.getDefaultState();
        BlockState wood = Blocks.DARK_OAK_PLANKS.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState dark = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        BlockState light = Blocks.SEA_LANTERN.getDefaultState();
        BlockState water = Blocks.WATER.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // A. Monumental 105x85 Malibu Coastal Cliffside Promontory & 2-Story Underground Garage (Y = -20 .. -1, ~205,000+ blocks!)
        BlockState cliff = Blocks.STONE.getDefaultState();
        BlockState sandstone = Blocks.SMOOTH_SANDSTONE.getDefaultState();
        for (int dy = -20; dy <= -1; dy++) {
            double cliffScale = 1.0 + (dy + 1) * 0.012;
            int rx = (int) Math.round(52 * cliffScale);
            int rz = (int) Math.round(42 * cliffScale);
            for (int dx = -rx; dx <= rx; dx++) {
                for (int dz = -rz; dz <= rz; dz++) {
                    double d = Math.hypot((double) dx / rx, (double) dz / rz);
                    if (d > 1.0) continue;
                    // Carve massive 2-story glass-fronted Underground Hall of Armor Workshop (Y = -12..-1, r = 30)
                    double gd = Math.hypot(dx * 0.85, dz);
                    if (dy >= -12 && gd <= 30.0) {
                        boolean gRim = gd >= 28.6;
                        if (dy == -12) ops.add(new BlockOp(origin.add(dx, dy, dz), (dx % 6 == 0 && dz % 6 == 0) ? light : floor));
                        else if (gRim) ops.add(new BlockOp(origin.add(dx, dy, dz), (dz < -14 && dy >= -10 && dy <= -2) ? glass : dark));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy >= -4 ? sandstone : cliff));
                    }
                }
            }
        }
        // B. Sweeping 3-Story Curved White & Panoramic-Glass Malibu Mansion Rotunda (Y = 0 .. 24, r = 28 -> 20 -> 13)
        for (int dy = 0; dy <= 24; dy++) {
            int rad = dy <= 8 ? 28 : (dy <= 16 ? 20 : 13);
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    double d = Math.hypot(dx * 0.84, dz);
                    if (d > rad + 0.3) continue;
                    boolean rim = d >= rad - 1.0;
                    if (dy == 0 || dy == 8 || dy == 16 || dy == 24) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), rim ? white : (dy == 24 ? quartz : wood)));
                    } else if (rim) {
                        boolean panoramic = (dy >= 2 && dy <= 7) || (dy >= 10 && dy <= 15) || (dy >= 18 && dy <= 23);
                        ops.add(new BlockOp(origin.add(dx, dy, dz), (panoramic && Math.abs(dx) % 6 != 0) ? glass : white));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }
        // C. West Cantilevered Infinity Pool Wing (-X = -46..-24, Z = -16..16)
        for (int dx = -46; dx <= -24; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                boolean rim = (dx == -46 || Math.abs(dz) == 16);
                boolean pool = (dx >= -44 && dx <= -27 && Math.abs(dz) <= 12);
                ops.add(new BlockOp(origin.add(dx, -2, dz), dark));
                ops.add(new BlockOp(origin.add(dx, -1, dz), pool ? ((dx + dz) % 5 == 0 ? light : quartz) : white));
                ops.add(new BlockOp(origin.add(dx, 0, dz), pool ? water : (rim ? white : quartz)));
            }
        }
        // D. Grand Ocean-View Cantilevered Takeoff Terrace (-Z = -42..-26, X = -18..18)
        for (int dx = -18; dx <= 18; dx++) {
            for (int dz = -42; dz <= -26; dz++) {
                boolean edge = Math.abs(dx) == 18 || dz == -42;
                ops.add(new BlockOp(origin.add(dx, 0, dz), edge ? light : quartz));
                ops.add(new BlockOp(origin.add(dx, -1, dz), dark));
            }
        }

        // Underground Garage Equipment: 10-Bay Hall of Armor, DUM-E, Holo-Table, Fabrication Table, Elevators!
        for (int ey : new int[]{-12, 0, 8, 16, 24}) ops.add(new BlockOp(origin.add(9, ey, 8), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, -11, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(-6, -11, 3), ModBlocks.STARK_DUME_BOT.getDefaultState()));
        ops.add(new BlockOp(origin.add(6, -11, -3), ModBlocks.STARK_FABRICATION_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(-6, -11, -3), ModBlocks.STARK_ARMOR_STATION.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, -11, -7), ModBlocks.STARK_SUPERCHARGER.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 3, -43), ModBlocks.STARK_BOOST_RING.getDefaultState()));

        Runnable finish = () -> {
            SuitPreset[] hallSuits = {
                SuitPreset.MARK_I, SuitPreset.MARK_III, SuitPreset.MARK_IV, SuitPreset.MARK_V, SuitPreset.MARK_VII,
                SuitPreset.MARK_XLII, SuitPreset.STARBOOST, SuitPreset.HEARTBREAKER, SuitPreset.SILVER_CENTURION, SuitPreset.MARK_LXXXV
            };
            for (int i = 0; i < 10; i++) {
                BlockPos sp = origin.add(-14 + i * 3, -10, 12);
                world.setBlockState(sp, ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);
                if (world.getBlockEntity(sp) instanceof StarkArmorStandBlockEntity stand) {
                    ItemStack[] pieces = SuitHelper.createPresetSuit(hallSuits[i]);
                    stand.setPiece(0, pieces[0]);
                }
            }
            for (int cx : new int[]{-4, 4}) {
                BlockPos cp = origin.add(cx, -10, 8);
                world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
                if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
            }
        };

        JOBS.add(new ActiveJob(world, ops, finish));
        return ops.size();
    }

    /**
     * 9. MONUMENTAL 45x45 STARK RESEARCH CAMPUS & GEODESIC HANGAR DOME (Replaces small outposts!)
     * - 45x45 Illuminated Landing Plaza with cyan runway arrows & perimeter floodlight pylons
     * - 29x29 Geodesic Glass & White-Quartz Ribbed Dome (18m tall) + Dual Side Wing Labs + Rooftop Comms Array
     */
    public static int queueStarkResearchCampus(ServerWorld world, BlockPos origin, int rarity, Random rng) {
        if (tryQueueSchematic(world, origin, "stark_research_campus", null)) return 1;
        List<BlockOp> ops = new ArrayList<>(22000);
        BlockState wall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState dark = ModBlocks.STARK_TITANIUM_CASING.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.getDefaultState();
        BlockState slate = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // A. 95x95 Illuminated Landing Campus Plaza + 18-Block Deep Underground Reactor Plinth (~180,000+ blocks!)
        int pR = 47;
        for (int dy = -16; dy <= 0; dy++) {
            for (int dx = -pR; dx <= pR; dx++) {
                for (int dz = -pR; dz <= pR; dz++) {
                    if (dy == 0) {
                        boolean rim = Math.abs(dx) == pR || Math.abs(dz) == pR;
                        boolean runway = (Math.abs(dx) <= 3 || Math.abs(dz) <= 3);
                        ops.add(new BlockOp(origin.add(dx, 0, dz), rim ? slate : (runway ? ((dx + dz) % 4 == 0 ? light : quartz) : floor)));
                        if (rim && (dx + dz) % 14 == 0) {
                            for (int py = 1; py <= 9; py++) ops.add(new BlockOp(origin.add(dx, py, dz), py == 9 ? light : dark));
                        }
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 4 == 0 ? dark : slate));
                    }
                }
            }
        }

        // B. 45x45 Monumental Geodesic Glass & White-Quartz Ribbed Main Dome (r = 22, height = 26!)
        int dR = 22;
        for (int dy = 1; dy <= 24; dy++) {
            double layerR = dy <= 7 ? dR : Math.sqrt(Math.max(1.0, dR * dR - (dy - 7) * (dy - 7) * 1.65));
            int ir = (int) Math.ceil(layerR);
            for (int dx = -ir; dx <= ir; dx++) {
                for (int dz = -ir; dz <= ir; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d > layerR + 0.35) continue;
                    boolean shell = d >= layerR - 1.25 || dy == 24;
                    if (!shell) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        continue;
                    }
                    boolean door = (dz < -dR + 4 && Math.abs(dx) <= 4 && dy <= 7);
                    if (door) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        continue;
                    }
                    boolean rib = (Math.abs(dx) <= 1 || Math.abs(dz) <= 1 || Math.abs(Math.abs(dx) - Math.abs(dz)) <= 1);
                    ops.add(new BlockOp(origin.add(dx, dy, dz), dy == 24 ? light : (rib ? quartz : (dy <= 2 ? wall : glass))));
                }
            }
        }
        for (int sy = 25; sy <= 42; sy++) ops.add(new BlockOp(origin.add(0, sy, 0), sy == 42 ? light : Blocks.IRON_BARS.getDefaultState()));

        // C. 4 Symmetrical Radiating Research Wing Hangars (E/W & N/S, extending to ±40!)
        for (int side : new int[]{-1, 1}) {
            for (int dy = 1; dy <= 11; dy++) {
                for (int ox = 20; ox <= 40; ox++) {
                    int dx = side * ox;
                    for (int dz = -9; dz <= 9; dz++) {
                        boolean edge = (ox == 40 || Math.abs(dz) == 9 || dy == 11);
                        if (!edge) ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), dy == 11 ? (Math.abs(dz) <= 1 ? light : quartz) : (dy >= 3 && dy <= 8 && Math.abs(dz) <= 6 ? glass : wall)));
                    }
                }
            }
        }

        // Interior Stark Lab Equipment
        ops.add(new BlockOp(origin.add(0, 1, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(8, 1, 0), ModBlocks.STARK_ARMOR_STATION.getDefaultState()));
        ops.add(new BlockOp(origin.add(-8, 1, 0), ModBlocks.STARK_FABRICATION_TABLE.getDefaultState()));
        if (rarity >= 1) ops.add(new BlockOp(origin.add(0, 1, 9), ModBlocks.STARK_SUPERCHARGER.getDefaultState()));

        Runnable finish = () -> {
            for (int cx : new int[]{-3, 3}) {
                BlockPos cp = origin.add(cx, 1, 10);
                world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
                if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
            }
            if (rarity >= 1) {
                BlockPos sp = origin.add(-16, 1, 0);
                world.setBlockState(sp, ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);
                if (world.getBlockEntity(sp) instanceof StarkArmorStandBlockEntity stand) {
                    SuitPreset[] pool = rarity == 2
                        ? new SuitPreset[]{SuitPreset.MARK_IV, SuitPreset.MARK_V, SuitPreset.MARK_VII}
                        : new SuitPreset[]{SuitPreset.MARK_I, SuitPreset.MARK_III};
                    ItemStack[] pieces = SuitHelper.createPresetSuit(pool[rng.nextInt(pool.length)]);
                    int slotA = rng.nextInt(4);
                    stand.setPiece(slotA, pieces[slotA]);
                }
            }
            if (rarity == 2) {
                var bossType = switch (rng.nextInt(4)) {
                    case 0 -> ModEntities.ULTRON_PRIME;
                    case 1 -> ModEntities.IRON_MONGER;
                    case 2 -> ModEntities.CRIMSON_DYNAMO;
                    default -> ModEntities.TITANIUM_MAN;
                };
                var boss = bossType.create(world, SpawnReason.STRUCTURE);
                if (boss != null) {
                    boss.refreshPositionAndAngles(origin.getX() + 0.5, origin.getY() + 1.5, origin.getZ() + 0.5, 0f, 0f);
                    world.spawnEntity(boss);
                }
            }
        };

        JOBS.add(new ActiveJob(world, ops, finish));
        return ops.size();
    }

    /**
     * 7. TITAN-CLASS WALKABLE VERONICA ORBITAL RING-CITY SPACESHIP (241x241 diameter x 133 blocks tall!)
     * Faithful to the 450x200 Reddit Spaceship reference (both side profile & aerial ring-city view):
     * - 241x241 Outer Habitation Ring (r=100..120) with 24 sculpted sloped white/orange hangar modules
     * - Open Space Moat (r=74..100) crossed by 24 illuminated radial spoke bridges
     * - 149x149 Inner Saucer City Core (r=0..74) packed with stepped sloped sci-fi buildings & dark canyons
     * - Broad Brutalist White/Orange Central Citadel Spire (Y=1..56) + 4 antennas to Y=68
     * - TWO crisp floating dotted golden-amber orbital beacon halo rings (r=40 @ Y+44, r=114 @ Y+26)
     * - Massive 32m ribbed dark-slate/orange underbelly + giant Red thruster bell + 5 colossal glowing BLUE ion plumes!
     */
    public static int queueVeronicaSpaceStation(ServerWorld orbit, BlockPos origin, Random rng) {
        if (tryQueueSchematic(orbit, origin, "veronica_space_station", null)) return 1;
        List<BlockOp> ops = new ArrayList<>(190000);
        BlockState white = Blocks.WHITE_CONCRETE.getDefaultState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.getDefaultState();
        BlockState lightGray = Blocks.LIGHT_GRAY_CONCRETE.getDefaultState();
        BlockState gray = Blocks.GRAY_CONCRETE.getDefaultState();
        BlockState dark = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        BlockState orange = Blocks.ORANGE_CONCRETE.getDefaultState();
        BlockState red = Blocks.RED_CONCRETE.getDefaultState();
        BlockState amberGlow = Blocks.SHROOMLIGHT.getDefaultState();
        BlockState blueGlow = Blocks.SEA_LANTERN.getDefaultState();
        BlockState blueGlass = Blocks.BLUE_STAINED_GLASS.getDefaultState();
        BlockState cyanGlass = Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState bars = Blocks.IRON_BARS.getDefaultState();

        // A. OUTER HABITATION RING (r = 100 .. 120, diameter 241, 6-block thick armored hull!) with Open Space Moat (r = 74 .. 100)!
        int outerMax = 120, outerMin = 100;
        for (int dx = -outerMax; dx <= outerMax; dx++) {
            for (int dz = -outerMax; dz <= outerMax; dz++) {
                double d = Math.hypot(dx, dz);
                if (d < outerMin || d > outerMax + 0.4) continue;
                boolean rim = (d >= outerMax - 2.5 || d <= outerMin + 2.0);
                boolean orangeTrack = (Math.abs(d - 110.0) < 1.2);
                ops.add(new BlockOp(origin.add(dx, 0, dz), rim ? white : (orangeTrack ? orange : lightGray)));
                ops.add(new BlockOp(origin.add(dx, -1, dz), rim ? lightGray : dark));
                ops.add(new BlockOp(origin.add(dx, -2, dz), dark));
                ops.add(new BlockOp(origin.add(dx, -3, dz), rim ? gray : dark));
                if (rim) {
                    ops.add(new BlockOp(origin.add(dx, -4, dz), dark));
                    ops.add(new BlockOp(origin.add(dx, -5, dz), gray));
                }
            }
        }

        // B. 24 SCULPTED SLOPED WHITE & ORANGE HANGAR MODULES ON OUTER RING + 24 ILLUMINATED RADIAL SPOKE BRIDGES!
        for (int i = 0; i < 24; i++) {
            double ang = i * (Math.PI * 2.0 / 24.0);
            double cos = Math.cos(ang), sin = Math.sin(ang);
            double pxDir = -sin, pzDir = cos;

            // 1. Radial Spoke Bridge crossing the open space moat (r = 72 .. 102)
            for (int r = 72; r <= 102; r++) {
                for (int w = -2; w <= 2; w++) {
                    int bx = (int) Math.round(cos * r + pxDir * w);
                    int bz = (int) Math.round(sin * r + pzDir * w);
                    boolean rail = Math.abs(w) == 2;
                    boolean glowLine = (w == 0 && r % 2 == 0);
                    ops.add(new BlockOp(origin.add(bx, 0, bz), rail ? white : (glowLine ? amberGlow : orange)));
                    ops.add(new BlockOp(origin.add(bx, -1, bz), rail ? lightGray : dark));
                    if (Math.abs(w) <= 1) ops.add(new BlockOp(origin.add(bx, -2, bz), dark));
                }
            }

            // 2. Sculpted Sloped Hangar Superstructure mounted on the outer ring (r = 103 .. 119, Y = 1 .. 10)
            for (int r = 103; r <= 119; r++) {
                int distFromMid = Math.abs(r - 111);
                int maxH = Math.max(2, 10 - distFromMid); // Sleek sloped wedge roof profile!
                int halfW = (r > 115) ? 3 : 5;
                for (int w = -halfW; w <= halfW; w++) {
                    for (int dy = 1; dy <= maxH; dy++) {
                        boolean shell = (Math.abs(w) == halfW || dy == maxH || r == 103 || r == 119);
                        if (!shell) continue;
                        int bx = (int) Math.round(cos * r + pxDir * w);
                        int bz = (int) Math.round(sin * r + pzDir * w);
                        BlockState m;
                        if (dy == maxH) {
                            m = (Math.abs(w) <= 1 && distFromMid <= 2) ? amberGlow : (distFromMid <= 3 ? orange : white);
                        } else if (dy == 3 && Math.abs(w) == halfW) {
                            m = orange;
                        } else {
                            m = ((r + w) % 3 == 0) ? lightGray : white;
                        }
                        ops.add(new BlockOp(origin.add(bx, dy, bz), m));
                    }
                }
            }
        }

        // C. INNER SAUCER CITY CORE BASE (r = 0 .. 74, diameter 149, thick 5-layer structural saucer hull!)
        int innerR = 74;
        for (int dx = -innerR; dx <= innerR; dx++) {
            for (int dz = -innerR; dz <= innerR; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > innerR + 0.4) continue;
                boolean rim = d >= innerR - 2.8;
                boolean ringRoad = Math.abs(d - 58.0) < 1.3 || Math.abs(d - 38.0) < 1.3;
                boolean avenue = (Math.abs(dx) <= 2 || Math.abs(dz) <= 2);
                ops.add(new BlockOp(origin.add(dx, 0, dz), rim ? white : (ringRoad ? orange : (avenue ? quartz : floor))));
                ops.add(new BlockOp(origin.add(dx, -1, dz), rim ? lightGray : dark));
                ops.add(new BlockOp(origin.add(dx, -2, dz), dark));
                ops.add(new BlockOp(origin.add(dx, -3, dz), rim ? gray : dark));
                ops.add(new BlockOp(origin.add(dx, -4, dz), dark));
            }
        }

        // D. DENSE STEPPED SCI-FI METROPOLIS TIERS & SLOPED WHITE/ORANGE CITY BLOCKS (r = 22 .. 68!)
        int[][] cityRings = {
            {64, 1, 10, 32}, // {ringRadius, baseY, height, buildingCount}
            {50, 1, 18, 26},
            {36, 1, 26, 20},
            {24, 1, 34, 14}
        };
        for (int ringIdx = 0; ringIdx < cityRings.length; ringIdx++) {
            int cr = cityRings[ringIdx][0];
            int y0 = cityRings[ringIdx][1];
            int baseH = cityRings[ringIdx][2];
            int count = cityRings[ringIdx][3];

            // Stepped circular foundation terrace wall for each city ring
            for (int dx = -cr - 4; dx <= cr + 4; dx++) {
                for (int dz = -cr - 4; dz <= cr + 4; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d < cr - 5.0 || d > cr + 4.2) continue;
                    boolean wall = (d >= cr + 2.8);
                    int terraceY = y0 + ringIdx * 5;
                    if (d <= cr + 3.2) {
                        ops.add(new BlockOp(origin.add(dx, terraceY, dz), wall ? white : ((dx + dz) % 7 == 0 ? orange : gray)));
                    }
                    if (wall) {
                        for (int dy = y0; dy < terraceY; dy++) {
                            ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 3 == 0 ? dark : lightGray));
                        }
                    }
                }
            }

            // Sculpted sloped white/gray/orange sci-fi skyscrapers around the ring!
            for (int i = 0; i < count; i++) {
                double ang = i * (Math.PI * 2.0 / count) + ringIdx * 0.14;
                int tx = (int) Math.round(Math.cos(ang) * cr);
                int tz = (int) Math.round(Math.sin(ang) * cr);
                // Keep cardinal avenues clear for walking
                if (Math.abs(tx) <= 4 || Math.abs(tz) <= 4) continue;
                int bh = baseH + ((i * 7 + ringIdx * 3) % 9);
                int bw = 3 + (i % 3);
                int startY = y0 + ringIdx * 5;
                for (int dy = startY; dy <= startY + bh; dy++) {
                    // Taper/slope the upper third of each building like the futuristic city silhouette!
                    int curW = (dy > startY + (bh * 2) / 3) ? Math.max(1, bw - 1) : bw;
                    for (int ox = -curW; ox <= curW; ox++) {
                        for (int oz = -curW; oz <= curW; oz++) {
                            boolean shell = (Math.abs(ox) == curW || Math.abs(oz) == curW || dy == startY + bh);
                            if (!shell) continue;
                            BlockState m;
                            if (dy == startY + bh) {
                                m = (Math.abs(ox) <= 1 && Math.abs(oz) <= 1) ? amberGlow : (i % 2 == 0 ? orange : white);
                            } else if (dy == startY + bh - 2) {
                                m = orange;
                            } else if (dy % 4 == 0 && (ox == 0 || oz == 0)) {
                                m = glass;
                            } else {
                                m = (Math.abs(ox) == curW && Math.abs(oz) == curW) ? lightGray : white;
                            }
                            ops.add(new BlockOp(origin.add(tx + ox, dy, tz + oz), m));
                        }
                    }
                }
            }
        }

        // E. BROAD BRUTALIST CENTRAL WHITE & ORANGE CITADEL SPIRE (Y = 1 .. 56, 25x25 -> 19x19) + 4 Antennas to Y = 68!
        for (int dy = 1; dy <= 56; dy++) {
            int rad = dy <= 30 ? 12 : (dy <= 46 ? 9 : 7);
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > rad * 2 - 3) continue;
                    boolean edge = Math.abs(dx) == rad || Math.abs(dz) == rad || Math.abs(dx) + Math.abs(dz) == rad * 2 - 3;
                    boolean floorLvl = (dy == 16 || dy == 32 || dy == 46 || dy == 56);
                    if (floorLvl) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), edge ? (dy >= 46 ? amberGlow : orange) : quartz));
                    } else if (edge) {
                        boolean entrance = (dy <= 6 && dz == -rad && Math.abs(dx) <= 3);
                        if (entrance) continue;
                        boolean centerChannel = (Math.abs(dx) <= 1 || Math.abs(dz) <= 1);
                        BlockState m = centerChannel ? (dy >= 42 ? amberGlow : orange) : (dy % 5 == 0 ? glass : (Math.abs(dx) == rad && Math.abs(dz) == rad - 3 ? lightGray : white));
                        ops.add(new BlockOp(origin.add(dx, dy, dz), m));
                    }
                }
            }
        }
        // 4 Sharp Corner Antenna Spires on the Central Citadel Crown (Y = 57 .. 68)
        for (int[] ant : new int[][]{{-6, -6}, {6, -6}, {-6, 6}, {6, 6}}) {
            for (int sy = 57; sy <= 68; sy++) {
                ops.add(new BlockOp(origin.add(ant[0], sy, ant[1]), sy >= 66 ? amberGlow : (sy <= 61 ? white : bars)));
            }
        }

        // F. TWO CRISP FLOATING DOTTED GOLDEN-AMBER ORBITAL BEACON HALO RINGS (Tangentially Oriented!)
        int[][] haloRings = {{40, 44, 32}, {114, 26, 48}}; // {radius, y, podCount}
        for (int[] hr : haloRings) {
            int r = hr[0], hy = hr[1], pods = hr[2];
            for (int i = 0; i < pods; i++) {
                double ang = i * (Math.PI * 2.0 / pods);
                double cos = Math.cos(ang), sin = Math.sin(ang);
                double tx = -sin, tz = cos; // Tangent along ring!
                for (int t = -2; t <= 2; t++) {
                    int hx = (int) Math.round(cos * r + tx * t);
                    int hz = (int) Math.round(sin * r + tz * t);
                    ops.add(new BlockOp(origin.add(hx, hy, hz), Math.abs(t) <= 1 ? amberGlow : white));
                    ops.add(new BlockOp(origin.add(hx, hy + 1, hz), orange));
                }
            }
        }

        // G. MASSIVE 32-BLOCK RIBBED DARK-SLATE & ORANGE UNDERBELLY (Y = -3 .. -32) + GIANT RED THRUSTER BELL!
        for (int dy = -3; dy >= -32; dy--) {
            double frac = (dy + 3) / -29.0; // 0 at top -> 1 at bottom
            int rad = (int) Math.round(68.0 - frac * 52.0); // 68 -> 16
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d > rad + 0.4) continue;
                    boolean rim = d >= rad - 2.0;
                    if (!rim && dy != -32) continue;
                    // 12 Protruding structural buttress ribs + orange industrial accent bands
                    double ang = Math.atan2(dz, dx);
                    boolean rib = Math.abs(Math.sin(ang * 6.0)) < 0.16;
                    BlockState m;
                    if (dy <= -26) m = (dy % 2 == 0 ? red : orange); // Giant Red Central Thruster Bell!
                    else if (rib) m = (dy % 4 == 0 ? orange : lightGray);
                    else m = (dy % 3 == 0 ? gray : dark);
                    ops.add(new BlockOp(origin.add(dx, dy, dz), m));
                }
            }
        }

        // H. 5 GIGANTIC ROARING BLUE-CYAN ION PLASMA THRUSTER CONES (1 Colossal Center + 4 Massive Outer!)
        int[][] ionJets = {
            {0, 0, -33, 32, 11},    // Colossal central blue ion plume down to Y = -65!
            {28, 0, -24, 24, 7},
            {-28, 0, -24, 24, 7},
            {0, 28, -24, 24, 7},
            {0, -28, -24, 24, 7}
        };
        for (int[] jet : ionJets) {
            int jx = jet[0], jz = jet[1], topY = jet[2], len = jet[3], maxR = jet[4];
            for (int s = 0; s < len; s++) {
                double frac = 1.0 - (s / (double) len);
                double rad = Math.max(0.8, maxR * frac);
                int ir = (int) Math.ceil(rad);
                for (int ox = -ir; ox <= ir; ox++) {
                    for (int oz = -ir; oz <= ir; oz++) {
                        double d = Math.hypot(ox, oz);
                        if (d > rad) continue;
                        boolean shell = d >= rad - 1.4 || d <= rad * 0.36;
                        if (!shell) continue;
                        BlockState jm = d <= rad * 0.36 ? blueGlow : (s % 2 == 0 ? cyanGlass : blueGlass);
                        ops.add(new BlockOp(origin.add(jx + ox, topY - s, jz + oz), jm));
                    }
                }
            }
        }

        // I. Walkable Multi-Deck Space/Shift Repulsor Elevators + Full Stark Command Suite!
        for (int ey : new int[]{0, 16, 32, 46, 56}) ops.add(new BlockOp(origin.add(3, ey, 0), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 1, 0), ModBlocks.GIANT_ARC_REACTOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(-4, 1, 0), ModBlocks.STARK_SUPERCHARGER.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 33, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(-3, 33, 3), ModBlocks.STARK_DUME_BOT.getDefaultState()));
        ops.add(new BlockOp(origin.add(3, 33, 3), ModBlocks.STARK_ARMOR_STATION.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 33, -4), ModBlocks.STARK_FABRICATION_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 4, -122), ModBlocks.STARK_BOOST_RING.getDefaultState()));

        // J. 8 Orbiting Vibranium & Palladium Space Asteroids outside the 241m Ring-City (radius 138)!
        for (int i = 0; i < 8; i++) {
            double ang = i * (Math.PI * 2.0 / 8.0);
            int ax = (int) Math.round(Math.cos(ang) * 138.0);
            int az = (int) Math.round(Math.sin(ang) * 138.0);
            int ay = (i % 2 == 0 ? 16 : -14);
            int rad = 5 + (i % 2);
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dy = -rad; dy <= rad; dy++) {
                    for (int dz = -rad; dz <= rad; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= rad * rad) {
                            int roll = rng.nextInt(12);
                            BlockState m = roll == 0 ? ModBlocks.VIBRANIUM_ORE.getDefaultState()
                                : (roll == 1 ? ModBlocks.DEEPSLATE_PALLADIUM_ORE.getDefaultState()
                                : (roll == 2 ? Blocks.AMETHYST_BLOCK.getDefaultState() : Blocks.DEEPSLATE.getDefaultState()));
                            ops.add(new BlockOp(origin.add(ax + dx, ay + dy, az + dz), m));
                        }
                    }
                }
            }
        }

        Runnable finish = () -> {
            for (int cx : new int[]{-5, 5}) {
                BlockPos cp = origin.add(cx, 1, 5);
                orbit.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
                if (orbit.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
            }
        };

        JOBS.add(new ActiveJob(orbit, ops, finish));
        return ops.size();
    }

    /**
     * 8. OBADIAH STANE'S SECTOR 16 — IRON MONGER HEAVY INDUSTRIAL FOUNDRY & ARC REACTOR PLANT (~16,500+ blocks!)
     * Inspired by Iron Man (2008): Heavy steel factory hangar, 4 towering 34m smokestacks, yellow/black overhead crane,
     * recessed Sector 16 Giant Arc Reactor pit in the floor, security perimeter, and Iron Monger boss!
     */
    public static int queueIronMongerFoundry(ServerWorld world, BlockPos origin, Random rng) {
        if (tryQueueSchematic(world, origin, "iron_monger_foundry", null)) return 1;
        List<BlockOp> ops = new ArrayList<>(18000);
        BlockState basalt = Blocks.POLISHED_BASALT.getDefaultState();
        BlockState deep = Blocks.DEEPSLATE_BRICKS.getDefaultState();
        BlockState concrete = Blocks.GRAY_CONCRETE.getDefaultState();
        BlockState smooth = Blocks.SMOOTH_STONE.getDefaultState();
        BlockState iron = Blocks.IRON_BLOCK.getDefaultState();
        BlockState yellow = Blocks.YELLOW_CONCRETE.getDefaultState();
        BlockState black = Blocks.BLACK_CONCRETE.getDefaultState();
        BlockState bars = Blocks.IRON_BARS.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = Blocks.SEA_LANTERN.getDefaultState();
        BlockState copper = Blocks.COPPER_BLOCK.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // A. Colossal 105x105 Industrial Concrete Yard + Deep 13-Block Deepslate Foundation (~165,000 blocks!)
        int yardR = 52;
        for (int dy = -12; dy <= 0; dy++) {
            for (int dx = -yardR; dx <= yardR; dx++) {
                for (int dz = -yardR; dz <= yardR; dz++) {
                    if (dy == 0) {
                        boolean rim = Math.abs(dx) == yardR || Math.abs(dz) == yardR;
                        boolean road = Math.abs(dx) <= 4 && dz < -20;
                        ops.add(new BlockOp(origin.add(dx, 0, dz), road ? (dx == 0 ? yellow : black) : (rim ? basalt : smooth)));
                        if (rim) {
                            boolean gate = (dz == -yardR && Math.abs(dx) <= 6);
                            if (!gate) {
                                ops.add(new BlockOp(origin.add(dx, 1, dz), deep));
                                ops.add(new BlockOp(origin.add(dx, 2, dz), deep));
                                ops.add(new BlockOp(origin.add(dx, 3, dz), bars));
                                ops.add(new BlockOp(origin.add(dx, 4, dz), bars));
                                if ((dx + dz) % 8 == 0) ops.add(new BlockOp(origin.add(dx, 5, dz), light));
                            }
                        }
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 4 == 0 ? basalt : deep));
                    }
                }
            }
        }

        // B. Massive Main Heavy Industrial Foundry Hangar (73x55, Y = 1..28!)
        int hx = 36, hz = 27;
        for (int dy = 1; dy <= 28; dy++) {
            for (int dx = -hx; dx <= hx; dx++) {
                for (int dz = -hz; dz <= hz; dz++) {
                    boolean edge = Math.abs(dx) == hx || Math.abs(dz) == hz;
                    boolean rib = (Math.abs(dx) == hx && dz % 6 == 0) || (Math.abs(dz) == hz && dx % 8 == 0);
                    if (dy == 28) {
                        boolean skylight = Math.abs(dx) <= 26 && (dz % 8 == 0 || dz % 8 == 1);
                        ops.add(new BlockOp(origin.add(dx, dy, dz), skylight ? glass : (edge ? basalt : concrete)));
                    } else if (edge) {
                        boolean blastDoor = (dz == -hz && Math.abs(dx) <= 6 && dy <= 12);
                        boolean highWin = !rib && dy >= 16 && dy <= 23;
                        if (blastDoor) ops.add(new BlockOp(origin.add(dx, dy, dz), dy == 12 ? yellow : air));
                        else if (rib) ops.add(new BlockOp(origin.add(dx, dy, dz), basalt));
                        else if (highWin) ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), dy == 3 ? ((dx + dz) % 2 == 0 ? yellow : black) : (dy <= 7 ? deep : concrete)));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }

        // C. Dual Yellow-and-Black Overhead Industrial Gantry Cranes spanning Y = 22!
        for (int craneZ : new int[]{-10, 10}) {
            for (int dx = -hx + 1; dx <= hx - 1; dx++) {
                for (int dz = craneZ - 2; dz <= craneZ + 2; dz++) {
                    if (Math.abs(dz - craneZ) == 2 || dx % 5 == 0) {
                        ops.add(new BlockOp(origin.add(dx, 22, dz), (dx + dz) % 2 == 0 ? yellow : black));
                    }
                }
            }
        }

        // D. 4 Colossal 62-Block Industrial Smokestack Chimneys at the Hangar Corners!
        int[][] stacks = {{-hx - 4, -hz + 5}, {hx + 4, -hz + 5}, {-hx - 4, hz - 5}, {hx + 4, hz - 5}};
        for (int[] st : stacks) {
            for (int dy = 1; dy <= 62; dy++) {
                int r = dy < 22 ? 4 : (dy < 44 ? 3 : 2);
                for (int ox = -r; ox <= r; ox++) {
                    for (int oz = -r; oz <= r; oz++) {
                        boolean rim = Math.abs(ox) == r || Math.abs(oz) == r;
                        if (dy == 62 && !rim) {
                            ops.add(new BlockOp(origin.add(st[0] + ox, dy, st[1] + oz), Blocks.CAMPFIRE.getDefaultState()));
                        } else if (rim) {
                            ops.add(new BlockOp(origin.add(st[0] + ox, dy, st[1] + oz), dy % 8 == 0 ? copper : (dy <= 18 ? deep : basalt)));
                        }
                    }
                }
            }
        }

        // E. Recessed Sector 16 Giant Arc Reactor Turbine Pit in Center Floor (Iron Man 2008 Finale!)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 5.4) continue;
                boolean ring = d >= 4.2;
                ops.add(new BlockOp(origin.add(dx, -2, dz), d <= 2.5 ? light : copper));
                ops.add(new BlockOp(origin.add(dx, -1, dz), ring ? iron : air));
                ops.add(new BlockOp(origin.add(dx, 0, dz), ring ? ((dx + dz) % 2 == 0 ? yellow : black) : glass));
            }
        }
        ops.add(new BlockOp(origin.add(0, -1, 0), ModBlocks.GIANT_ARC_REACTOR.getDefaultState()));

        // Interior Industrial Machinery, Blast Furnaces, Copper Pipes, Turrets & Supercharger
        for (int i = -12; i <= 12; i += 4) {
            ops.add(new BlockOp(origin.add(i, 1, hz - 2), Blocks.BLAST_FURNACE.getDefaultState()));
            ops.add(new BlockOp(origin.add(i, 2, hz - 2), copper));
            ops.add(new BlockOp(origin.add(i, 3, hz - 2), iron));
        }
        ops.add(new BlockOp(origin.add(-12, 1, 0), ModBlocks.STARK_SUPERCHARGER.getDefaultState()));
        ops.add(new BlockOp(origin.add(12, 1, 0), ModBlocks.STARK_ARMOR_STATION.getDefaultState()));

        Runnable finish = () -> {
            for (int cx : new int[]{-5, 5}) {
                BlockPos cp = origin.add(cx, 1, hz - 4);
                world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
                if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
            }
            var monger = ModEntities.IRON_MONGER.create(world, SpawnReason.STRUCTURE);
            if (monger != null) {
                monger.refreshPositionAndAngles(origin.getX() + 0.5, origin.getY() + 1.5, origin.getZ() + 0.5, 0f, 0f);
                world.spawnEntity(monger);
            }
        };

        JOBS.add(new ActiveJob(world, ops, finish));
        return ops.size();
    }

    private static void addRoundTower(List<BlockOp> ops, BlockPos base, int r, int height,
                                      BlockState deep, BlockState stone, BlockState accent, BlockState light, BlockState glass) {
        double rMax = r + 0.45;
        double rMin = Math.max(0.5, r - 1.1);
        for (int dy = 1; dy <= height; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d > rMax) continue;
                    boolean rim = d >= rMin;
                    if (dy == height) {
                        ops.add(new BlockOp(base.add(dx, dy, dz), rim ? accent : stone));
                    } else if (rim) {
                        boolean slit = (dy % 5 == 0) && (dx == 0 || dz == 0);
                        ops.add(new BlockOp(base.add(dx, dy, dz), slit ? glass : (dy <= 4 ? deep : stone)));
                    }
                }
            }
        }
        // Conical pointed roof cap
        for (int step = 0; step <= r; step++) {
            int cr = r - step;
            for (int dx = -cr; dx <= cr; dx++) {
                for (int dz = -cr; dz <= cr; dz++) {
                    if (Math.hypot(dx, dz) <= cr + 0.4) {
                        ops.add(new BlockOp(base.add(dx, height + 1 + step, dz), (step == r) ? light : accent));
                    }
                }
            }
        }
    }

    private static void addFloatingRing(List<BlockOp> ops, BlockPos origin, int centerY, double rIn, double rOut, double tilt,
                                        BlockState primary, BlockState accent, BlockState light, BlockState dark) {
        int max = (int) Math.ceil(rOut) + 1;
        for (int dx = -max; dx <= max; dx++) {
            for (int dz = -max; dz <= max; dz++) {
                double d = Math.hypot(dx, dz);
                if (d < rIn || d > rOut) continue;
                int yOff = (int) Math.round(dx * tilt);
                boolean core = Math.abs(d - (rIn + rOut) * 0.5) < 0.7;
                ops.add(new BlockOp(origin.add(dx, centerY + yOff, dz), core ? light : primary));
                ops.add(new BlockOp(origin.add(dx, centerY + yOff + 1, dz), core ? accent : dark));
                ops.add(new BlockOp(origin.add(dx, centerY + yOff - 1, dz), dark));
            }
        }
    }

    private static void fillMegaLoot(ChestBlockEntity chest, Random rng) {
        // Balanced Mega-Base / Boss Castle vault loot (rewarding without skipping progression!)
        chest.setStack(0, new ItemStack(ModItems.GOLD_TITANIUM_INGOT, 3 + rng.nextInt(4)));
        chest.setStack(1, new ItemStack(ModItems.VIBRANIUM_INGOT, 2 + rng.nextInt(3)));
        chest.setStack(2, new ItemStack(ModItems.STARK_CIRCUIT, 3 + rng.nextInt(4)));
        chest.setStack(3, new ItemStack(ModItems.ARC_BATTERY_CELL, 2));
        if (rng.nextInt(2) == 0) chest.setStack(4, new ItemStack(ModItems.NANOTECH_CLUSTER, 1 + rng.nextInt(2)));
        if (rng.nextInt(4) == 0) chest.setStack(5, new ItemStack(ModItems.URU_INGOT, 1));
        if (rng.nextInt(2) == 0) {
            chest.setStack(6, new ItemStack(rng.nextBoolean() ? ModItems.MOD_CAPACITOR_III : ModItems.MOD_RAPID_CYCLER));
        }
        if (rng.nextInt(3) == 0) {
            chest.setStack(7, new ItemStack(rng.nextBoolean()
                ? ModItems.WEAPON_MODULES.get(SuitWeapon.UNIBEAM)
                : ModItems.TECH_MODULES.get(SuitAbility.JET_DASH)));
        }
    }
}
