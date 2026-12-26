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
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Generates Stark Industries structures, Villain Bases, Stark Towers, and S.H.I.E.L.D. Helicarriers
 * strictly within single chunks and throttled (1/tick after world load) so world loading stays instant!
 */
public class StarkStructureGenerator {
    private record PendingBuild(ServerWorld world, BlockPos origin, int rarity, long seed) {}
    private static final Queue<PendingBuild> QUEUE = new ConcurrentLinkedQueue<>();

    public static void register() {
        ServerChunkEvents.CHUNK_GENERATE.register((world, chunk) -> {
            if (world.getRegistryKey() != World.OVERWORLD) return;
            ChunkPos cp = chunk.getPos();
            // Skip initial spawn chunks so world creation / loading is instant!
            if (Math.abs(cp.x) <= 5 && Math.abs(cp.z) <= 5) return;

            long seed = world.getSeed() ^ (cp.x * 341873128712L) ^ (cp.z * 132897987541L);
            Random rng = new Random(seed);

            int roll = rng.nextInt(540);
            int rarity;
            if (roll == 0) rarity = 4;          // LANDMARK: Stark Tower or S.H.I.E.L.D. Helicarrier
            else if (roll == 1) rarity = 2;     // LEGENDARY: Stark Orbital Vault
            else if (roll <= 3) rarity = 1;     // RARE: Stark Research Lab
            else if (roll <= 6) rarity = 3;     // VILLAIN BASE: A.I.M. / Ten Rings / Ultron Foundry
            else if (roll <= 10) rarity = 0;    // COMMON: Stark Supply Outpost
            else return;

            // Center strictly at (+8, +8) so every structure stays 100% inside this single 16x16 chunk (zero cross-chunk lag!)
            int wx = cp.getStartX() + 8;
            int wz = cp.getStartZ() + 8;
            int wy = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE_WG, 8, 8);
            if (wy < 62 || wy > 140) return;

            if (QUEUE.size() < 64) {
                QUEUE.add(new PendingBuild(world, new BlockPos(wx, wy, wz), rarity, seed));
            }
        });

        // Process at most 1 queued structure every 4 ticks AFTER at least one player is in-world!
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 4 != 0 || QUEUE.isEmpty() || server.getPlayerManager().getPlayerList().isEmpty()) return;
            PendingBuild task = QUEUE.poll();
            if (task == null || !task.world().isChunkLoaded(task.origin())) return;
            Random rng = new Random(task.seed() ^ 0x5A5A5A5AL);
            if (task.rarity() == 4) {
                if (rng.nextBoolean()) buildStarkTower(task.world(), task.origin(), rng);
                else buildShieldHelicarrier(task.world(), task.origin().withY(142), rng);
            } else if (task.rarity() == 3) {
                buildVillainBase(task.world(), task.origin(), rng.nextInt(3), rng);
            } else {
                buildStructure(task.world(), task.origin(), task.rarity(), rng);
            }
        });
    }

    private static void buildStructure(ServerWorld world, BlockPos origin, int rarity, Random rng) {
        if (!world.isChunkLoaded(origin)) return;
        int half = rarity == 2 ? 4 : (rarity == 1 ? 3 : 2);
        int height = rarity == 2 ? 5 : 4;

        BlockState wall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        // Build clean Stark Industries bunker/lab shell
        for (int dx = -half; dx <= half; dx++) {
            for (int dz = -half; dz <= half; dz++) {
                for (int dy = 0; dy <= height; dy++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    boolean isEdgeX = Math.abs(dx) == half;
                    boolean isEdgeZ = Math.abs(dz) == half;
                    if (dy == 0) {
                        world.setBlockState(p, (dx == 0 || dz == 0) ? light : floor, 2);
                    } else if (dy == height) {
                        world.setBlockState(p, (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? light : wall, 2);
                    } else if (isEdgeX || isEdgeZ) {
                        // Front doorway on -Z
                        if (dz == -half && Math.abs(dx) <= 0 && (dy == 1 || dy == 2)) {
                            world.setBlockState(p, air, 2);
                        } else if (dy == 2 && !(isEdgeX && isEdgeZ)) {
                            world.setBlockState(p, glass, 2);
                        } else {
                            world.setBlockState(p, wall, 2);
                        }
                    } else {
                        world.setBlockState(p, air, 2);
                    }
                }
            }
        }

        // Populate interior & rarity-scaled Stark loot chests!
        BlockPos chestPos = origin.add(0, 1, half - 1);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            fillLoot(chest, rarity, rng);
        }

        if (rarity >= 1) {
            // Rare & Legendary structures include a Stark Armor Stand with a pre-mounted suit!
            BlockPos standPos = origin.add(-half + 1, 1, 0);
            world.setBlockState(standPos, ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);
            if (world.getBlockEntity(standPos) instanceof StarkArmorStandBlockEntity stand) {
                SuitPreset[] pool = rarity == 2
                    ? new SuitPreset[]{SuitPreset.MARK_LXXXV, SuitPreset.SUPERIOR_IRON_MAN, SuitPreset.GODKILLER_URU, SuitPreset.HULKBUSTER}
                    : new SuitPreset[]{SuitPreset.MARK_VII, SuitPreset.WAR_MACHINE, SuitPreset.SILVER_CENTURION, SuitPreset.STEALTH_MK_XV};
                ItemStack[] pieces = SuitHelper.createPresetSuit(pool[rng.nextInt(pool.length)]);
                for (int i = 0; i < 4; i++) stand.setPiece(i, pieces[i]);
            }
            world.setBlockState(origin.add(half - 1, 1, 0), ModBlocks.STARK_ARMOR_STATION.getDefaultState(), 2);
            world.setBlockState(origin.add(half - 1, 1, 1), ModBlocks.STARK_SUPERCHARGER.getDefaultState(), 2);
        }

        if (rarity == 2) {
            // Second Legendary Vault Chest + Villain Boss Guardian!
            BlockPos chest2 = origin.add(1, 1, half - 1);
            world.setBlockState(chest2, Blocks.CHEST.getDefaultState(), 2);
            if (world.getBlockEntity(chest2) instanceof ChestBlockEntity c2) {
                fillLoot(c2, 2, rng);
            }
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

    private static void fillLoot(ChestBlockEntity chest, int rarity, Random rng) {
        if (rarity == 0) {
            // COMMON: Stark Supply Outpost
            chest.setStack(0, new ItemStack(ModItems.STARK_CIRCUIT, 3 + rng.nextInt(4)));
            chest.setStack(1, new ItemStack(ModItems.PALLADIUM_INGOT, 2 + rng.nextInt(4)));
            chest.setStack(2, new ItemStack(ModItems.ARC_REACTOR_MARK_I));
            chest.setStack(3, new ItemStack(ModItems.MOD_CAPACITOR_I));
            chest.setStack(4, new ItemStack(ModItems.WEAPON_MODULES.get(SuitWeapon.REPULSOR)));
            chest.setStack(5, new ItemStack(ModItems.TECH_MODULES.get(SuitAbility.FLIGHT)));
            chest.setStack(6, new ItemStack(ModItems.CHLOROPHYLL_ELIXIR, 2));
        } else if (rarity == 1) {
            // RARE: Stark Research Lab
            chest.setStack(0, new ItemStack(ModItems.GOLD_TITANIUM_INGOT, 4 + rng.nextInt(5)));
            chest.setStack(1, new ItemStack(ModItems.VIBRANIUM_INGOT, 2 + rng.nextInt(3)));
            chest.setStack(2, new ItemStack(ModItems.ARC_REACTOR_VIBRANIUM));
            chest.setStack(3, new ItemStack(ModItems.MOD_CAPACITOR_II));
            chest.setStack(4, new ItemStack(ModItems.MOD_SUPERCONDUCTOR));
            chest.setStack(5, new ItemStack(ModItems.WEAPON_MODULES.get(SuitWeapon.UNIBEAM)));
            chest.setStack(6, new ItemStack(ModItems.TECH_MODULES.get(SuitAbility.ENERGY_SHIELD)));
            chest.setStack(7, SuitHelper.createCapsule(SuitPreset.MARK_III));
        } else {
            // LEGENDARY: Stark Orbital Vault
            chest.setStack(0, new ItemStack(ModItems.NANOTECH_CLUSTER, 3 + rng.nextInt(4)));
            chest.setStack(1, new ItemStack(ModItems.URU_INGOT, 2 + rng.nextInt(3)));
            chest.setStack(2, new ItemStack(ModItems.ARC_REACTOR_QUANTUM));
            chest.setStack(3, new ItemStack(ModItems.MOD_VIBRANIUM_MATRIX));
            chest.setStack(4, new ItemStack(ModItems.MOD_MAKLUAN_AMPLIFIER));
            chest.setStack(5, new ItemStack(ModItems.VERONICA_BEACON));
            chest.setStack(6, new ItemStack(ModItems.WEAPON_MODULES.get(SuitWeapon.ORBITAL_STRIKE)));
            chest.setStack(7, new ItemStack(ModItems.TECH_MODULES.get(SuitAbility.QUANTUM_PHASE)));
            chest.setStack(8, SuitHelper.createCapsule(SuitPreset.MARK_LXXXV));
        }
    }

    /**
     * Generates 3 Natural Marvel Villain Bases in the Overworld:
     * 0 = A.I.M. / Whiplash Tech Bunker (Whiplash or Crimson Dynamo)
     * 1 = Ten Rings Ancient Temple (The Mandarin)
     * 2 = Ultron Vibranium Foundry (Ultron Prime or Titanium Man)
     */
    private static void buildVillainBase(ServerWorld world, BlockPos origin, int type, Random rng) {
        if (!world.isChunkLoaded(origin)) return;
        int half = 4, height = 5;
        BlockState wall = switch (type) {
            case 0 -> ModBlocks.STARK_FLOOR_TILE.getDefaultState();
            case 1 -> Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState();
            default -> Blocks.DEEPSLATE_TILES.getDefaultState();
        };
        BlockState accent = switch (type) {
            case 0 -> ModBlocks.ACCELERATOR_COIL.getDefaultState();
            case 1 -> Blocks.GOLD_BLOCK.getDefaultState();
            default -> Blocks.REDSTONE_BLOCK.getDefaultState();
        };
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        for (int dx = -half; dx <= half; dx++) {
            for (int dz = -half; dz <= half; dz++) {
                for (int dy = 0; dy <= height; dy++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    boolean isEdgeX = Math.abs(dx) == half;
                    boolean isEdgeZ = Math.abs(dz) == half;
                    if (dy == 0) {
                        world.setBlockState(p, (Math.abs(dx) == 2 && Math.abs(dz) == 2) ? accent : floor, 2);
                    } else if (dy == height) {
                        world.setBlockState(p, (dx == 0 && dz == 0) ? light : wall, 2);
                    } else if (isEdgeX || isEdgeZ) {
                        if (dz == -half && Math.abs(dx) <= 1 && dy <= 3) {
                            world.setBlockState(p, air, 2);
                        } else if (isEdgeX && isEdgeZ) {
                            world.setBlockState(p, accent, 2);
                        } else {
                            world.setBlockState(p, wall, 2);
                        }
                    } else {
                        world.setBlockState(p, air, 2);
                    }
                }
            }
        }

        // Villain Loot Chest + Supercharger
        BlockPos chestPos = origin.add(0, 1, half - 1);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            fillLoot(chest, type == 0 ? 1 : 2, rng);
        }
        world.setBlockState(origin.add(-half + 1, 1, half - 1), ModBlocks.STARK_SUPERCHARGER.getDefaultState(), 2);

        // Spawn Villain Boss Guardian!
        var bossType = switch (type) {
            case 0 -> rng.nextBoolean() ? ModEntities.WHIPLASH : ModEntities.CRIMSON_DYNAMO;
            case 1 -> ModEntities.MANDARIN;
            default -> rng.nextBoolean() ? ModEntities.ULTRON_PRIME : ModEntities.TITANIUM_MAN;
        };
        var boss = bossType.create(world, SpawnReason.STRUCTURE);
        if (boss != null) {
            boss.refreshPositionAndAngles(origin.getX() + 0.5, origin.getY() + 1.0, origin.getZ() + 0.5, 0f, 0f);
            world.spawnEntity(boss);
        }
    }

    /** Landmark 1: Stark Tower Skyscraper with Roof Landing Pad, Giant Arc Reactor & Defense Turrets! */
    private static void buildStarkTower(ServerWorld world, BlockPos origin, Random rng) {
        if (!world.isChunkLoaded(origin)) return;
        BlockState wall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        int half = 4, height = 18;
        for (int dy = 0; dy <= height; dy++) {
            for (int dx = -half; dx <= half; dx++) {
                for (int dz = -half; dz <= half; dz++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    boolean edge = Math.abs(dx) == half || Math.abs(dz) == half;
                    if (dy == 0 || dy == 6 || dy == 12 || dy == height) {
                        world.setBlockState(p, (dx == 0 && dz == 0) ? light : floor, 2);
                    } else if (edge) {
                        if (dy <= 3 && dz == -half && Math.abs(dx) <= 1) world.setBlockState(p, air, 2);
                        else world.setBlockState(p, (Math.abs(dx) == half && Math.abs(dz) == half) ? wall : glass, 2);
                    } else {
                        world.setBlockState(p, air, 2);
                    }
                }
            }
        }
        // Roof Giant Arc Reactor, Holo-Table, Defense Turrets & Legendary Vault Chest!
        world.setBlockState(origin.add(0, height + 1, 0), ModBlocks.GIANT_ARC_REACTOR.getDefaultState(), 2);
        world.setBlockState(origin.add(-3, height + 1, -3), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        world.setBlockState(origin.add(3, height + 1, 3), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        world.setBlockState(origin.add(0, 1, 2), ModBlocks.STARK_HOLO_TABLE.getDefaultState(), 2);
        BlockPos chestPos = origin.add(0, 1, 3);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) fillLoot(chest, 2, rng);
    }

    /** Landmark 2: S.H.I.E.L.D. Sky-Helicarrier Floating Flight Deck (Y = 142)! */
    private static void buildShieldHelicarrier(ServerWorld world, BlockPos origin, Random rng) {
        if (!world.isChunkLoaded(origin)) return;
        BlockState deck = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState trim = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean rim = Math.abs(dx) == 5 || Math.abs(dz) == 6;
                world.setBlockState(origin.add(dx, 0, dz), rim ? trim : (dx == 0 ? light : deck), 2);
            }
        }
        // 4 Corner glowing turbine rings + 2 Defense Turrets + Legendary Loot Chest!
        int[][] corners = {{-5, -5}, {5, -5}, {-5, 5}, {5, 5}};
        for (int[] c : corners) world.setBlockState(origin.add(c[0], 0, c[1]), light, 2);
        world.setBlockState(origin.add(-3, 1, -4), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        world.setBlockState(origin.add(3, 1, 4), ModBlocks.STARK_DEFENSE_TURRET.getDefaultState(), 2);
        world.setBlockState(origin.add(0, 1, 0), ModBlocks.STARK_SUPERCHARGER.getDefaultState(), 2);
        BlockPos chestPos = origin.add(0, 1, 4);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) fillLoot(chest, 2, rng);
    }
}
