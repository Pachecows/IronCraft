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

    private static final Queue<ActiveJob> JOBS = new ArrayDeque<>();
    private static final int BLOCKS_PER_TICK = 3500;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(MegaBaseBuilder::tick);
    }

    private static void tick(MinecraftServer server) {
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
     * 1. CONCENTRIC MEGA-CASTLE FORTRESS (~14,000+ blocks, 55x55 footprint, 36-block Central Keep!)
     * - Outer 55x55 Curtain Wall (height 10, 3 blocks thick, walkable parapet + crenellations)
     * - 4 Massive Circular Corner Bastion Towers (radius 5, height 18, pointed roofs)
     * - Twin-Tower Gatehouse + Fortified Approach Bridge on -Z
     * - Inner 31x31 High Curtain Wall (height 15) + Glowing Bailey Roads
     * - Commanding 17x17 Central Keep (height 36) with buttresses, recessed windows, Throne Room, Giant Arc Reactor & Boss!
     */
    public static int queueConcentricMegaCastle(ServerWorld world, BlockPos origin, int bossPick, Random rng) {
        List<BlockOp> ops = new ArrayList<>(16000);
        BlockState stone = Blocks.STONE_BRICKS.getDefaultState();
        BlockState deep = Blocks.DEEPSLATE_TILES.getDefaultState();
        BlockState dark = Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState();
        BlockState starkWall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState starkFloor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // Boss theme accent block (authentic architectural materials!)
        BlockState accent = switch (bossPick) {
            case 0 -> Blocks.IRON_BLOCK.getDefaultState();             // Iron Monger (industrial steel)
            case 1 -> Blocks.POLISHED_BASALT.getDefaultState();        // Whiplash (dark industrial)
            case 2 -> Blocks.RED_NETHER_BRICKS.getDefaultState();      // Crimson Dynamo (soviet crimson)
            case 3 -> Blocks.DARK_PRISMARINE.getDefaultState();        // Titanium Man (green-slate titanium)
            case 4 -> Blocks.GILDED_BLACKSTONE.getDefaultState();      // Mandarin (ancient gilded fortress)
            default -> Blocks.CRYING_OBSIDIAN.getDefaultState();       // Infinite Ultron (cosmic obsidian)
        };
        BlockState roadMat = Blocks.POLISHED_ANDESITE.getDefaultState();
        BlockState bridgeWood = Blocks.DARK_OAK_PLANKS.getDefaultState();
        BlockState castleLight = Blocks.SEA_LANTERN.getDefaultState();

        int outerR = 27; // 55x55
        // A. Foundation Plinth & Courtyard Floor
        for (int dx = -outerR; dx <= outerR; dx++) {
            for (int dz = -outerR; dz <= outerR; dz++) {
                ops.add(new BlockOp(origin.add(dx, -2, dz), deep));
                ops.add(new BlockOp(origin.add(dx, -1, dz), deep));
                boolean road = Math.abs(dx) <= 2 || Math.abs(dz) <= 2;
                ops.add(new BlockOp(origin.add(dx, 0, dz), road ? ((dx == 0 || dz == 0) ? castleLight : roadMat) : stone));
            }
        }

        // B. Outer Curtain Wall (height 10, 3 blocks thick + crenellations!)
        for (int dx = -outerR; dx <= outerR; dx++) {
            for (int dz = -outerR; dz <= outerR; dz++) {
                int edgeDist = Math.min(outerR - Math.abs(dx), outerR - Math.abs(dz));
                if (edgeDist < 0 || edgeDist > 2) continue;
                boolean gate = (dz <= -outerR + 2 && Math.abs(dx) <= 3);
                for (int dy = 1; dy <= 11; dy++) {
                    if (gate && dy <= 6) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy == 6 ? Blocks.IRON_BARS.getDefaultState() : air));
                        continue;
                    }
                    if (dy == 11) {
                        // Battlement crenellations (merlons every 2 blocks on outer & inner edges)
                        if ((edgeDist == 0 || edgeDist == 2) && ((dx + dz) & 1) == 0) {
                            ops.add(new BlockOp(origin.add(dx, dy, dz), dark));
                        }
                    } else if (dy == 10 && edgeDist == 1) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), starkFloor)); // Parapet walkway
                    } else {
                        BlockState mat = (dy <= 3) ? deep : (dy == 8 && edgeDist == 0 ? accent : stone);
                        ops.add(new BlockOp(origin.add(dx, dy, dz), mat));
                    }
                }
            }
        }

        // C. Fortified Approach Bridge & Twin-Tower Gatehouse (-Z side)
        for (int dz = -outerR - 10; dz <= -outerR - 1; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                ops.add(new BlockOp(origin.add(dx, 0, dz), Math.abs(dx) == 4 ? dark : bridgeWood));
                if (Math.abs(dx) == 4) {
                    ops.add(new BlockOp(origin.add(dx, 1, dz), stone));
                    if (dz % 3 == 0) ops.add(new BlockOp(origin.add(dx, 2, dz), castleLight));
                }
            }
        }
        for (int gx : new int[]{-5, 5}) {
            addRoundTower(ops, origin.add(gx, 0, -outerR), 3, 18, deep, stone, accent, light, glass);
        }

        // D. 4 Massive Corner Bastion Towers (radius 5, height 20 + pointed roof!)
        int[][] corners = {{-outerR, -outerR}, {outerR, -outerR}, {-outerR, outerR}, {outerR, outerR}};
        for (int[] c : corners) {
            addRoundTower(ops, origin.add(c[0], 0, c[1]), 5, 20, deep, stone, accent, light, glass);
        }

        // E. Inner High Curtain Wall (31x31, height 15, 2 blocks thick)
        int innerR = 15;
        for (int dx = -innerR; dx <= innerR; dx++) {
            for (int dz = -innerR; dz <= innerR; dz++) {
                int edgeDist = Math.min(innerR - Math.abs(dx), innerR - Math.abs(dz));
                if (edgeDist < 0 || edgeDist > 1) continue;
                boolean gate = (dz <= -innerR + 1 && Math.abs(dx) <= 2);
                for (int dy = 1; dy <= 16; dy++) {
                    if (gate && dy <= 5) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        continue;
                    }
                    if (dy == 16) {
                        if (edgeDist == 0 && ((dx + dz) & 1) == 0) ops.add(new BlockOp(origin.add(dx, dy, dz), accent));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy <= 4 ? deep : (dy == 12 ? starkWall : stone)));
                    }
                }
            }
        }
        // 4 Inner Wall Turrets
        for (int[] ic : new int[][]{{-innerR, -innerR}, {innerR, -innerR}, {-innerR, innerR}, {innerR, innerR}}) {
            addRoundTower(ops, origin.add(ic[0], 0, ic[1]), 3, 21, deep, stone, accent, light, glass);
        }

        // F. Commanding Central Keep (17x17, 36 blocks tall with buttresses, lancet glass & pitched spire!)
        int keepR = 8;
        for (int dy = 1; dy <= 28; dy++) {
            for (int dx = -keepR; dx <= keepR; dx++) {
                for (int dz = -keepR; dz <= keepR; dz++) {
                    boolean edge = Math.abs(dx) == keepR || Math.abs(dz) == keepR;
                    boolean pillar = (Math.abs(dx) == keepR && Math.abs(dz) % 4 == 0) || (Math.abs(dz) == keepR && Math.abs(dx) % 4 == 0);
                    if (dy == 9 || dy == 18 || dy == 28) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), edge ? dark : starkFloor));
                    } else if (edge) {
                        boolean door = (dz == -keepR && Math.abs(dx) <= 2 && dy <= 5);
                        boolean win = !pillar && ((dy >= 4 && dy <= 7) || (dy >= 12 && dy <= 16) || (dy >= 21 && dy <= 25))
                            && (Math.abs(dx) == 2 || Math.abs(dz) == 2 || dx == 0 || dz == 0);
                        if (door) ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        else if (pillar) ops.add(new BlockOp(origin.add(dx, dy, dz), dark));
                        else if (win) ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 9 == 0 ? accent : starkWall));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }
        // Steep Pitched Keep Roof & Pinnacle Spire (Y = 29..40)
        for (int step = 0; step <= 8; step++) {
            int r = keepR - step;
            int dy = 29 + step;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) == r || Math.abs(dz) == r || step == 8) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), (step % 2 == 0) ? dark : accent));
                    }
                }
            }
        }
        for (int sy = 37; sy <= 43; sy++) ops.add(new BlockOp(origin.add(0, sy, 0), sy == 43 ? light : Blocks.IRON_BARS.getDefaultState()));

        // Interior Equipment: Elevators, Giant Arc Reactor, Armor Stands, Vault Chests & Boss! (No friendly turrets shooting the boss!)
        ops.add(new BlockOp(origin.add(4, 0, 4), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(4, 9, 4), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(4, 18, 4), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(4, 28, 4), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 1, 0), ModBlocks.GIANT_ARC_REACTOR.getDefaultState()));

        Runnable finish = () -> {
            for (int cx : new int[]{-3, 0, 3}) {
                BlockPos cp = origin.add(cx, 1, 6);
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
                    boss.refreshPositionAndAngles(origin.getX() + 0.5, origin.getY() + 1.5, origin.getZ() + 2.5, 0f, 0f);
                    world.spawnEntity(boss);
                }
            }
        };

        JOBS.add(new ActiveJob(world, ops, finish));
        return ops.size();
    }

    /**
     * 2. HERMITCRAFT-STYLE CYBER-CITADEL WITH 2 COLOSSAL FLOATING ORBITAL RINGS (~16,000+ blocks, 57x57, 52m tall!)
     */
    public static int queueCyberCitadel(ServerWorld world, BlockPos origin, Random rng) {
        List<BlockOp> ops = new ArrayList<>(18000);
        BlockState quartz = Blocks.SMOOTH_QUARTZ.getDefaultState();
        BlockState dark = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        BlockState wall = Blocks.WHITE_CONCRETE.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = Blocks.SEA_LANTERN.getDefaultState();
        BlockState copper = Blocks.CYAN_TERRACOTTA.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // A. Massive Octagonal Brutalist Base Citadel (radius 18, height 10)
        for (int dy = -1; dy <= 10; dy++) {
            for (int dx = -18; dx <= 18; dx++) {
                for (int dz = -18; dz <= 18; dz++) {
                    int man = Math.abs(dx) + Math.abs(dz);
                    if (man > 26) continue;
                    boolean shell = Math.abs(dx) == 18 || Math.abs(dz) == 18 || man == 26;
                    if (dy <= 0) {
                        boolean cross = Math.abs(dx) <= 1 || Math.abs(dz) <= 1;
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy == 0 ? (cross ? light : floor) : dark));
                    } else if (dy == 10) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), shell ? quartz : floor));
                    } else if (shell) {
                        boolean gate = (dz == -18 && Math.abs(dx) <= 3 && dy <= 5);
                        if (gate) ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        else if (dy == 5) ops.add(new BlockOp(origin.add(dx, dy, dz), light));
                        else if (dy >= 3 && dy <= 7 && (Math.abs(dx) % 4 == 0 || Math.abs(dz) % 4 == 0)) ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), (dy % 3 == 0) ? quartz : dark));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }

        // B. Tapering Central Cyber-Spire Tower (Y = 11..48, radius tapers 11 -> 6)
        for (int dy = 11; dy <= 48; dy++) {
            int rad = dy < 22 ? 11 : (dy < 36 ? 8 : 6);
            int maxOct = rad * 2 - 3;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    int man = Math.abs(dx) + Math.abs(dz);
                    if (man > maxOct) continue;
                    boolean shell = Math.abs(dx) == rad || Math.abs(dz) == rad || man == maxOct;
                    if (dy == 22 || dy == 36 || dy == 48) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), shell ? quartz : floor));
                    } else if (shell) {
                        if (dx == 0 || dz == 0) ops.add(new BlockOp(origin.add(dx, dy, dz), light));
                        else if (dy % 4 == 0) ops.add(new BlockOp(origin.add(dx, dy, dz), quartz));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), (Math.abs(dx) == rad && Math.abs(dz) <= 2) || (Math.abs(dz) == rad && Math.abs(dx) <= 2) ? glass : wall));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), (dx == 0 && dz == 0) ? light : air));
                    }
                }
            }
        }
        // Sky-Piercing Beacon Spire
        for (int sy = 49; sy <= 58; sy++) ops.add(new BlockOp(origin.add(0, sy, 0), sy == 58 ? light : Blocks.IRON_BARS.getDefaultState()));

        // C. FLOATING ORBITAL HALO RING #1 (Radius 21..24 at Y = 22, tilted subtly!)
        addFloatingRing(ops, origin, 22, 21.0, 24.5, 0.12, quartz, copper, light, dark);
        // D. FLOATING ORBITAL HALO RING #2 (Radius 25..28 at Y = 35, counter-tilted!)
        addFloatingRing(ops, origin, 35, 25.0, 28.5, -0.14, dark, quartz, light, copper);

        // E. 4 Cardinal Docking Bridge Arms + Sky Boost Rings!
        for (int[] dir : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
            for (int d = 11; d <= 22; d++) {
                for (int w = -2; w <= 2; w++) {
                    int bx = dir[0] * d + dir[1] * w;
                    int bz = dir[1] * d + dir[0] * w;
                    ops.add(new BlockOp(origin.add(bx, 22, bz), Math.abs(w) == 2 ? light : floor));
                }
            }
            ops.add(new BlockOp(origin.add(dir[0] * 23, 24, dir[1] * 23), ModBlocks.STARK_BOOST_RING.getDefaultState()));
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
     * 3. COLOSSAL 60-BLOCK MCU STARK TOWER MEGA-SKYSCRAPER (~13,500+ blocks, 5 Elevator Floors!)
     */
    public static int queueMegaStarkTower(ServerWorld world, BlockPos origin, Random rng) {
        List<BlockOp> ops = new ArrayList<>(15000);
        BlockState wall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState dark = ModBlocks.STARK_TITANIUM_CASING.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // Lower Broad Base & Mid Tower (Y = 0..32, chamfered radius 12 -> 10)
        for (int dy = -1; dy <= 32; dy++) {
            int rad = dy < 16 ? 12 : 10;
            int maxOct = rad * 2 - 4;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    int man = Math.abs(dx) + Math.abs(dz);
                    if (man > maxOct) continue;
                    boolean edge = Math.abs(dx) == rad || Math.abs(dz) == rad || man == maxOct;
                    if (dy <= 0 || dy == 10 || dy == 20 || dy == 32) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy == -1 ? dark : (edge ? dark : ((dx == 0 || dz == 0) ? light : floor))));
                    } else if (edge) {
                        boolean lobbyDoor = (dz == -rad && Math.abs(dx) <= 3 && dy <= 5);
                        if (lobbyDoor) ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        else if (dx == 0 || dz == 0) ops.add(new BlockOp(origin.add(dx, dy, dz), light));
                        else if (Math.abs(dx) == rad && Math.abs(dz) == rad - 4) ops.add(new BlockOp(origin.add(dx, dy, dz), quartz));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }
        // Iconic Cantilevered Iron Man Landing Deck jutting out -Z at Y = 32!
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -19; dz <= -10; dz++) {
                boolean rim = Math.abs(dx) == 7 || dz == -19;
                ops.add(new BlockOp(origin.add(dx, 32, dz), rim ? light : (dx == 0 ? quartz : floor)));
                ops.add(new BlockOp(origin.add(dx, 31, dz), dark));
            }
        }
        // Asymmetric Upper Penthouse Spire (Y = 33..56, offset +Z like Avengers Tower!)
        for (int dy = 33; dy <= 56; dy++) {
            int rad = dy < 44 ? 8 : (dy < 52 ? 6 : 4);
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad + 3; dz <= rad + 3; dz++) {
                    boolean edge = Math.abs(dx) == rad || dz == -rad + 3 || dz == rad + 3;
                    if (dy == 44 || dy == 56) ops.add(new BlockOp(origin.add(dx, dy, dz), edge ? dark : floor));
                    else if (edge) ops.add(new BlockOp(origin.add(dx, dy, dz), (dx == 0) ? light : (dy % 5 == 0 ? wall : glass)));
                    else ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                }
            }
        }
        // Rooftop Spire Antenna (Y = 57..66)
        for (int sy = 57; sy <= 66; sy++) ops.add(new BlockOp(origin.add(0, sy, 3), sy == 66 ? light : Blocks.IRON_BARS.getDefaultState()));

        // 5-Floor Working Stark Repulsor Elevators + DUM-E + Holo-Table + Giant Arc Reactor + Turrets + Boost Ring!
        for (int ey : new int[]{0, 10, 20, 32, 44}) ops.add(new BlockOp(origin.add(4, ey, 4), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(-4, 1, 4), ModBlocks.STARK_DUME_BOT.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 1, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 33, -14), ModBlocks.GIANT_ARC_REACTOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(-6, 33, -18), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(6, 33, -18), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 36, -21), ModBlocks.STARK_BOOST_RING.getDefaultState()));

        Runnable finish = () -> {
            for (int cx : new int[]{-3, 3}) {
                BlockPos cp = origin.add(cx, 1, 7);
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
        List<BlockOp> ops = new ArrayList<>(26000);
        BlockState black = Blocks.BLACK_CONCRETE.getDefaultState();
        BlockState obs = Blocks.OBSIDIAN.getDefaultState();
        BlockState red = Blocks.RED_CONCRETE.getDefaultState();
        BlockState darkRed = Blocks.RED_NETHER_BRICKS.getDefaultState();
        BlockState orange = Blocks.ORANGE_CONCRETE.getDefaultState();
        BlockState yellow = Blocks.YELLOW_CONCRETE.getDefaultState();
        BlockState glow = Blocks.SHROOMLIGHT.getDefaultState();
        BlockState gold = Blocks.GOLD_BLOCK.getDefaultState();

        // A. Central Geometric Octagonal Arena Platform at Y = 0 (radius 18) + Concentric Black/Red/Orange/Yellow Rings!
        for (int dx = -18; dx <= 18; dx++) {
            for (int dz = -18; dz <= 18; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 18.4) continue;
                BlockState top;
                if (d < 3.5) top = glow;
                else if (d < 5.0) top = yellow;
                else if (d < 8.5) top = black;
                else if (d < 10.0) top = orange;
                else if (d < 14.5) top = darkRed;
                else if (d < 16.2) top = red;
                else top = obs;
                ops.add(new BlockOp(origin.add(dx, 0, dz), top));
                ops.add(new BlockOp(origin.add(dx, -1, dz), obs));
                if (d <= 12.0) ops.add(new BlockOp(origin.add(dx, -2, dz), black));
            }
        }

        // B. 8 COLOSSAL ANGULAR "WRENCH" MONOLITH PILLARS in a grand circle (radius 24..30, height 46!)
        for (int i = 0; i < 8; i++) {
            double ang = i * (Math.PI * 2.0 / 8.0);
            double cos = Math.cos(ang), sin = Math.sin(ang);
            double perpX = -sin, perpZ = cos;

            for (int dy = -4; dy <= 44; dy++) {
                // Iconic angular outward-bent wrench profile: base(22) -> flare out(28) -> vertical(28) -> angle back in(23)
                double rCenter;
                if (dy < 8) rCenter = 22.0;
                else if (dy < 16) rCenter = 22.0 + ((dy - 8) / 8.0) * 6.5;
                else if (dy < 34) rCenter = 28.5;
                else rCenter = 28.5 - ((dy - 34) / 10.0) * 5.5;

                // Thick 5x3 framed monolith cross-section (black obsidian frame + red/orange/yellow glowing core!)
                for (int w = -2; w <= 2; w++) {
                    for (int t = -1; t <= 1; t++) {
                        int bx = (int) Math.round(cos * (rCenter + t) + perpX * w);
                        int bz = (int) Math.round(sin * (rCenter + t) + perpZ * w);
                        boolean frame = (Math.abs(w) == 2 || Math.abs(t) == 1 || dy == 44 || dy == -4);
                        BlockState mat;
                        if (frame) {
                            mat = (dy % 10 == 0 && Math.abs(w) == 2) ? gold : ((dy % 2 == 0) ? black : obs);
                        } else {
                            // Inner blazing Red -> Orange -> Yellow gradient!
                            if (dy >= 34) mat = yellow;
                            else if (dy >= 20) mat = (w == 0 ? glow : orange);
                            else mat = (w == 0 ? orange : red);
                        }
                        ops.add(new BlockOp(origin.add(bx, dy, bz), mat));
                    }
                }
            }

            // Massive Diagonal Obsidian-and-Gold Chains suspending the 4 central hanging cones from the monolith tops!
            double startR = 23.0, endR = 9.0;
            for (int step = 0; step <= 18; step++) {
                double f = step / 18.0;
                double cr = startR + (endR - startR) * f;
                double sag = Math.sin(f * Math.PI) * 3.8;
                int cx = (int) Math.round(cos * cr);
                int cz = (int) Math.round(sin * cr);
                int cy = (int) Math.round(41.0 - f * 4.0 - sag);
                ops.add(new BlockOp(origin.add(cx, cy, cz), step % 3 == 0 ? gold : obs));
                ops.add(new BlockOp(origin.add(cx, cy - 1, cz), black));
            }
        }

        // C. 4 COLOSSAL HANGING INVERTED-CONE / STALACTITE TOWERS suspended above the arena (Y = 16..42!)
        int[][] cones = {{-7, -7}, {7, -7}, {-7, 7}, {7, 7}};
        for (int[] c : cones) {
            for (int dy = 16; dy <= 42; dy++) {
                double f = (dy - 16) / 26.0; // 0 at sharp bottom point, 1 at wide ringed top!
                double rad = 0.6 + f * 4.6;
                int ir = (int) Math.ceil(rad);
                for (int ox = -ir; ox <= ir; ox++) {
                    for (int oz = -ir; oz <= ir; oz++) {
                        double d = Math.hypot(ox, oz);
                        if (d > rad) continue;
                        boolean rim = d >= rad - 1.1;
                        BlockState m;
                        if (dy >= 39) m = (dy == 40 ? yellow : (rim ? gold : black));
                        else if (dy % 5 == 0 && rim) m = orange;
                        else if (dy <= 22) m = (rim ? red : glow);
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

        // A. 69-Block Long Tapered Naval Flight Deck (dz = -34..+34) + Hollow Lower Hangar Bay + 6-Layer Armored Keel!
        for (int dz = -34; dz <= 34; dz++) {
            int halfW;
            if (dz < -24) halfW = Math.max(4, 12 - (-24 - dz));         // Pointed forward bow
            else if (dz > 26) halfW = Math.max(6, 12 - (dz - 26));      // Tapered stern
            else halfW = 12;                                            // Broad 25-block-wide mid-deck!

            for (int dx = -halfW; dx <= halfW; dx++) {
                boolean rim = (Math.abs(dx) == halfW || Math.abs(dz) == 34);
                boolean centerline = (dx == 0 && Math.abs(dz) <= 28);
                boolean sideStripe = (Math.abs(dx) == halfW - 1 && Math.abs(dz) <= 26);

                // Main Flight Deck (Y = 0)
                BlockState deckMat = rim ? hullLight : (centerline ? (dz % 4 == 0 ? white : yellow) : (sideStripe ? yellow : asphalt));
                ops.add(new BlockOp(origin.add(dx, 0, dz), deckMat));
                if (rim && dz % 4 == 0) ops.add(new BlockOp(origin.add(dx, 1, dz), bars));

                // Lower Hangar Bay Interior (Y = -5..-1) + Armored Hull Sides
                for (int dy = -5; dy <= -1; dy++) {
                    int layerW = Math.max(2, halfW - (dy == -5 ? 2 : (dy == -4 ? 1 : 0)));
                    if (Math.abs(dx) > layerW) continue;
                    boolean sideWall = (Math.abs(dx) == layerW || Math.abs(dz) >= 32);
                    if (dy == -5) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), (dx == 0 && dz % 6 == 0) ? light : keel));
                    } else if (sideWall) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), dy == -2 ? hullLight : hull));
                    } else if (Math.abs(dz) <= 22) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air)); // Walkable Lower Hangar Bay!
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), keel));
                    }
                }
                // Deep Underbelly V-Keel (Y = -7..-6)
                int keelW = Math.max(1, halfW - 5);
                if (Math.abs(dx) <= keelW && Math.abs(dz) <= 26) {
                    ops.add(new BlockOp(origin.add(dx, -6, dz), keel));
                    if (Math.abs(dx) <= Math.max(1, keelW - 3)) {
                        ops.add(new BlockOp(origin.add(dx, -7, dz), (dx == 0 && dz % 8 == 0) ? light : keel));
                    }
                }
            }
        }

        // B. 4 MASSIVE Outrigger VTOL Turbine Nacelles (radius 6 each, spanning 45 blocks wide!)
        int[][] turbines = {{-17, -14}, {17, -14}, {-17, 14}, {17, 14}};
        for (int[] t : turbines) {
            // Heavy armored strut arm connecting turbine to main hull
            int dir = t[0] > 0 ? 1 : -1;
            for (int sx = 10; sx <= 14; sx++) {
                for (int oz = -2; oz <= 2; oz++) {
                    for (int sy = -3; sy <= -1; sy++) {
                        ops.add(new BlockOp(origin.add(dir * sx, sy, t[1] + oz), sy == -1 ? hullLight : keel));
                    }
                }
            }
            // Circular Turbine Shroud + Spinning Rotor Blades + Blue Thrust Glow
            for (int ox = -6; ox <= 6; ox++) {
                for (int oz = -6; oz <= 6; oz++) {
                    double d = Math.hypot(ox, oz);
                    if (d > 6.4) continue;
                    boolean ring = d >= 4.6;
                    boolean hub = d <= 1.6;
                    boolean blade = (ox == 0 || oz == 0 || Math.abs(ox) == Math.abs(oz)) && !ring && !hub;
                    if (ring) {
                        ops.add(new BlockOp(origin.add(t[0] + ox, 0, t[1] + oz), hullLight));
                        ops.add(new BlockOp(origin.add(t[0] + ox, -1, t[1] + oz), hull));
                        ops.add(new BlockOp(origin.add(t[0] + ox, -2, t[1] + oz), keel));
                    } else if (hub) {
                        ops.add(new BlockOp(origin.add(t[0] + ox, -1, t[1] + oz), iron));
                        ops.add(new BlockOp(origin.add(t[0] + ox, -2, t[1] + oz), light));
                    } else if (blade) {
                        ops.add(new BlockOp(origin.add(t[0] + ox, -1, t[1] + oz), bars));
                    } else {
                        ops.add(new BlockOp(origin.add(t[0] + ox, 0, t[1] + oz), air));
                        ops.add(new BlockOp(origin.add(t[0] + ox, -1, t[1] + oz), air));
                    }
                }
            }
        }

        // C. Starboard Multi-Story Armored Command Bridge Island Tower (X = +7..+12, Z = -6..+10, Y = 1..12)
        for (int dy = 1; dy <= 12; dy++) {
            for (int dx = 7; dx <= 12; dx++) {
                for (int dz = -6; dz <= 10; dz++) {
                    boolean edge = (dx == 7 || dx == 12 || dz == -6 || dz == 10);
                    if (dy == 6 || dy == 12) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), edge ? hullLight : keel));
                    } else if (edge) {
                        boolean bridgeWin = (dy >= 8 && dy <= 10);
                        boolean door = (dx == 7 && Math.abs(dz - 2) <= 1 && dy <= 3);
                        if (door) ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                        else if (bridgeWin) ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                        else ops.add(new BlockOp(origin.add(dx, dy, dz), dy % 4 == 0 ? hullLight : hull));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }
        // Radar Mast & Comms Array on Bridge Roof
        for (int sy = 13; sy <= 20; sy++) {
            ops.add(new BlockOp(origin.add(9, sy, 2), sy == 20 ? light : bars));
            if (sy == 17) {
                for (int rx = 7; rx <= 11; rx++) ops.add(new BlockOp(origin.add(rx, sy, 2), bars));
            }
        }

        // D. Deck Defense Turrets, Elevators (Flight Deck <-> Hangar Bay <-> Bridge), Holo-Table & DUM-E!
        ops.add(new BlockOp(origin.add(-9, 1, -24), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(9, 1, -24), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(-9, 1, 24), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(9, 1, 24), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState()));
        ops.add(new BlockOp(origin.add(9, -5, 2), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(9, 0, 2), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(9, 6, 2), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, -4, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(-3, -4, 0), ModBlocks.STARK_DUME_BOT.getDefaultState()));
        ops.add(new BlockOp(origin.add(3, -4, 0), ModBlocks.STARK_ARMOR_STATION.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 3, -32), ModBlocks.STARK_BOOST_RING.getDefaultState()));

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
     * 6. TONY STARK'S MALIBU CLIFFSIDE MANSION & UNDERGROUND 7-BAY HALL OF ARMOR (~11,500+ blocks!)
     */
    public static int queueMalibuMansion(ServerWorld world, BlockPos origin, Random rng) {
        List<BlockOp> ops = new ArrayList<>(13000);
        BlockState white = Blocks.WHITE_CONCRETE.getDefaultState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.getDefaultState();
        BlockState wood = Blocks.DARK_OAK_PLANKS.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState dark = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        BlockState light = Blocks.SEA_LANTERN.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // A. Underground Glass-Walled Malibu Workshop Garage (Y = -8 .. -1, radius 16)
        for (int dy = -8; dy <= -1; dy++) {
            for (int dx = -16; dx <= 16; dx++) {
                for (int dz = -14; dz <= 14; dz++) {
                    if (Math.hypot(dx * 0.9, dz) > 15.5) continue;
                    boolean rim = Math.hypot(dx * 0.9, dz) >= 14.3;
                    if (dy == -8) ops.add(new BlockOp(origin.add(dx, dy, dz), (dx % 4 == 0 && dz % 4 == 0) ? light : floor));
                    else if (rim) ops.add(new BlockOp(origin.add(dx, dy, dz), (dz < -8 && dy >= -6 && dy <= -2) ? glass : dark));
                    else ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                }
            }
        }
        // B. Iconic Curved White & Glass Malibu Mansion Upper Floors (Y = 0 .. 12)
        for (int dy = 0; dy <= 12; dy++) {
            int rad = dy <= 6 ? 15 : 11;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    double d = Math.hypot(dx * 0.85, dz);
                    if (d > rad + 0.3) continue;
                    boolean rim = d >= rad - 0.9;
                    if (dy == 0 || dy == 6 || dy == 12) {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), rim ? white : (dy == 12 ? quartz : wood)));
                    } else if (rim) {
                        boolean panoramic = (dy >= 2 && dy <= 5) || (dy >= 8 && dy <= 11);
                        ops.add(new BlockOp(origin.add(dx, dy, dz), (panoramic && Math.abs(dx) % 5 != 0) ? glass : white));
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }
        // Cantilevered Ocean-View Takeoff Balcony (-Z at Y = 0)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -22; dz <= -14; dz++) {
                boolean edge = Math.abs(dx) == 8 || dz == -22;
                ops.add(new BlockOp(origin.add(dx, 0, dz), edge ? light : quartz));
            }
        }
        // Underground Garage Equipment: 7-Bay Hall of Armor, DUM-E, Holo-Table, Fabrication Table, Elevators!
        for (int ey : new int[]{-8, 0, 6, 12}) ops.add(new BlockOp(origin.add(5, ey, 5), ModBlocks.STARK_ELEVATOR.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, -7, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(-4, -7, 2), ModBlocks.STARK_DUME_BOT.getDefaultState()));
        ops.add(new BlockOp(origin.add(4, -7, -2), ModBlocks.STARK_FABRICATION_TABLE.getDefaultState()));
        ops.add(new BlockOp(origin.add(-4, -7, -2), ModBlocks.STARK_ARMOR_STATION.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, -7, -5), ModBlocks.STARK_SUPERCHARGER.getDefaultState()));
        ops.add(new BlockOp(origin.add(0, 2, -23), ModBlocks.STARK_BOOST_RING.getDefaultState()));

        Runnable finish = () -> {
            SuitPreset[] hallSuits = {SuitPreset.MARK_I, SuitPreset.MARK_III, SuitPreset.MARK_IV, SuitPreset.MARK_V, SuitPreset.MARK_VII, SuitPreset.MARK_XLII, SuitPreset.STARBOOST};
            for (int i = 0; i < 7; i++) {
                BlockPos sp = origin.add(-9 + i * 3, -7, 9);
                world.setBlockState(sp, ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);
                if (world.getBlockEntity(sp) instanceof StarkArmorStandBlockEntity stand) {
                    ItemStack[] pieces = SuitHelper.createPresetSuit(hallSuits[i]);
                    stand.setPiece(0, pieces[0]); // Prototype helmet display for balanced survival
                }
            }
            BlockPos cp = origin.add(0, -7, 6);
            world.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
            if (world.getBlockEntity(cp) instanceof ChestBlockEntity ch) fillMegaLoot(ch, rng);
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

        // A. OUTER HABITATION RING (r = 100 .. 120, diameter 241!) with Open Space Moat (r = 74 .. 100)!
        int outerMax = 120, outerMin = 100;
        for (int dx = -outerMax; dx <= outerMax; dx++) {
            for (int dz = -outerMax; dz <= outerMax; dz++) {
                double d = Math.hypot(dx, dz);
                if (d < outerMin || d > outerMax + 0.4) continue;
                boolean rim = (d >= outerMax - 2.2 || d <= outerMin + 1.8);
                boolean orangeTrack = (Math.abs(d - 110.0) < 1.1);
                ops.add(new BlockOp(origin.add(dx, 0, dz), rim ? white : (orangeTrack ? orange : lightGray)));
                ops.add(new BlockOp(origin.add(dx, -1, dz), rim ? lightGray : dark));
                if (rim) {
                    ops.add(new BlockOp(origin.add(dx, -2, dz), dark));
                    if (d >= outerMax - 1.4) ops.add(new BlockOp(origin.add(dx, -3, dz), gray));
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

        // C. INNER SAUCER CITY CORE BASE (r = 0 .. 74, diameter 149!)
        int innerR = 74;
        for (int dx = -innerR; dx <= innerR; dx++) {
            for (int dz = -innerR; dz <= innerR; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > innerR + 0.4) continue;
                boolean rim = d >= innerR - 2.5;
                boolean ringRoad = Math.abs(d - 58.0) < 1.3 || Math.abs(d - 38.0) < 1.3;
                boolean avenue = (Math.abs(dx) <= 2 || Math.abs(dz) <= 2);
                ops.add(new BlockOp(origin.add(dx, 0, dz), rim ? white : (ringRoad ? orange : (avenue ? quartz : floor))));
                if (rim) {
                    ops.add(new BlockOp(origin.add(dx, -1, dz), lightGray));
                    ops.add(new BlockOp(origin.add(dx, -2, dz), dark));
                    ops.add(new BlockOp(origin.add(dx, -3, dz), gray));
                } else if (d <= 22.0) {
                    ops.add(new BlockOp(origin.add(dx, -1, dz), dark));
                }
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

        // A. 53x53 Industrial Concrete Yard + Security Fence Perimeter (radius 26)
        int yardR = 26;
        for (int dx = -yardR; dx <= yardR; dx++) {
            for (int dz = -yardR; dz <= yardR; dz++) {
                boolean rim = Math.abs(dx) == yardR || Math.abs(dz) == yardR;
                ops.add(new BlockOp(origin.add(dx, -2, dz), deep));
                ops.add(new BlockOp(origin.add(dx, -1, dz), deep));
                boolean road = Math.abs(dx) <= 3 && dz < -12;
                ops.add(new BlockOp(origin.add(dx, 0, dz), road ? (dx == 0 ? yellow : black) : (rim ? basalt : smooth)));
                if (rim) {
                    boolean gate = (dz == -yardR && Math.abs(dx) <= 4);
                    if (!gate) {
                        ops.add(new BlockOp(origin.add(dx, 1, dz), deep));
                        ops.add(new BlockOp(origin.add(dx, 2, dz), bars));
                        ops.add(new BlockOp(origin.add(dx, 3, dz), bars));
                        if ((dx + dz) % 6 == 0) ops.add(new BlockOp(origin.add(dx, 4, dz), light));
                    }
                }
            }
        }

        // B. Main Heavy Industrial Foundry Hangar (37x29, Y = 1..18)
        int hx = 18, hz = 14;
        for (int dy = 1; dy <= 18; dy++) {
            for (int dx = -hx; dx <= hx; dx++) {
                for (int dz = -hz; dz <= hz; dz++) {
                    boolean edge = Math.abs(dx) == hx || Math.abs(dz) == hz;
                    boolean rib = (Math.abs(dx) == hx && dz % 5 == 0) || (Math.abs(dz) == hz && dx % 6 == 0);
                    if (dy == 18) {
                        // Sawtooth industrial roof with skylight strips
                        boolean skylight = Math.abs(dx) <= 12 && (dz % 6 == 0 || dz % 6 == 1);
                        ops.add(new BlockOp(origin.add(dx, dy, dz), skylight ? glass : (edge ? basalt : concrete)));
                    } else if (edge) {
                        boolean blastDoor = (dz == -hz && Math.abs(dx) <= 4 && dy <= 8);
                        boolean highWin = !rib && dy >= 11 && dy <= 15;
                        if (blastDoor) {
                            ops.add(new BlockOp(origin.add(dx, dy, dz), dy == 8 ? yellow : air));
                        } else if (rib) {
                            ops.add(new BlockOp(origin.add(dx, dy, dz), basalt));
                        } else if (highWin) {
                            ops.add(new BlockOp(origin.add(dx, dy, dz), glass));
                        } else {
                            ops.add(new BlockOp(origin.add(dx, dy, dz), dy == 2 ? ((dx + dz) % 2 == 0 ? yellow : black) : (dy <= 5 ? deep : concrete)));
                        }
                    } else {
                        ops.add(new BlockOp(origin.add(dx, dy, dz), air));
                    }
                }
            }
        }

        // C. Yellow-and-Black Overhead Industrial Gantry Crane spanning Y = 14..15!
        for (int dx = -hx + 1; dx <= hx - 1; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dz) == 2 || dx % 4 == 0) {
                    ops.add(new BlockOp(origin.add(dx, 14, dz), (dx + dz) % 2 == 0 ? yellow : black));
                }
            }
        }
        // Crane hook chains descending over the Sector 16 assembly bay
        for (int cy = 9; cy <= 13; cy++) {
            ops.add(new BlockOp(origin.add(-3, cy, 0), bars));
            ops.add(new BlockOp(origin.add(3, cy, 0), bars));
        }

        // D. 4 Towering 34-Block Industrial Smokestack Chimneys at the Hangar Corners!
        int[][] stacks = {{-hx - 2, -hz + 3}, {hx + 2, -hz + 3}, {-hx - 2, hz - 3}, {hx + 2, hz - 3}};
        for (int[] st : stacks) {
            for (int dy = 1; dy <= 34; dy++) {
                int r = dy < 14 ? 2 : 1;
                for (int ox = -r; ox <= r; ox++) {
                    for (int oz = -r; oz <= r; oz++) {
                        boolean rim = Math.abs(ox) == r || Math.abs(oz) == r;
                        if (dy == 34 && !rim) {
                            ops.add(new BlockOp(origin.add(st[0] + ox, dy, st[1] + oz), Blocks.CAMPFIRE.getDefaultState()));
                        } else if (rim) {
                            ops.add(new BlockOp(origin.add(st[0] + ox, dy, st[1] + oz), dy % 6 == 0 ? copper : (dy <= 12 ? deep : basalt)));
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
