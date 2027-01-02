package com.chevron.mod.world;

import com.chevron.mod.entity.ArenaBossEntity;
import com.chevron.mod.entity.PyramidWardenEntity;
import com.chevron.mod.gate.GateSites;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModVillagers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Large original landmark structures for each gate world. Every build is guarded by a
 * marker block and holds a landmark chest. The structure is placed north of the gate
 * so it never overlaps the gate platform.
 */
public final class WorldStructures {
    public record Site(BlockPos center, BlockPos chest, BlockPos spawn, boolean built) {
    }

    private static final ResourceKey<net.minecraft.world.level.storage.loot.LootTable> LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath("chevron", "chests/landmark"));

    public static Site ensure(ServerLevel level, String world, BlockPos gatePos, Direction facing) {
        BlockPos base = gatePos.offset(0, 0, -30);
        Block marker = markerFor(world);
        BlockPos chest = chestFor(world, base);
        BlockPos spawn = spawnFor(world, base);
        if (level.getBlockState(base.below()).is(marker)) {
            return new Site(base, chest, spawn, false);
        }
        switch (world) {
            case "abydos" -> pyramid(level, base);
            case "chulak" -> arena(level, base);
            case "lantea" -> atlantisPlatform(level, base);
            case "destiny" -> corridors(level, base);
            case "celestis" -> oriHall(level, base);
            case "dakara" -> dakaraTemple(level, base);
            case "cimmeria" -> longhouse(level, base);
            case "langara" -> bunker(level, base);
            case "othala" -> asgardSpire(level, base);
            case "ignis" -> lavaForge(level, base);
            case "tempest" -> observatory(level, base);
            default -> hall(level, base);
        }
        set(level, base.below(), marker.defaultBlockState());
        if (!world.equals("ignis")) {
            ensureChest(level, world, chest);
        }
        placeNpc(level, world, base, spawn);
        spawnBoss(level, world, spawn);
        return new Site(base, chest, spawn, true);
    }

    /** The large structure base for a gate position. */
    public static BlockPos baseFor(BlockPos gatePos) {
        return gatePos.offset(0, 0, -30);
    }

    public static Block markerFor(String world) {
        return switch (world) {
            case "abydos" -> ModBlocks.ABYDOS_SANDSTONE.get();
            case "chulak" -> Blocks.DEEPSLATE_BRICKS;
            case "lantea" -> ModBlocks.ATLANTIS_LIGHT.get();
            case "destiny" -> ModBlocks.SHIP_HULL.get();
            case "celestis" -> Blocks.QUARTZ_BLOCK;
            case "dakara" -> Blocks.SANDSTONE;
            case "cimmeria" -> Blocks.OAK_PLANKS;
            case "langara" -> Blocks.IRON_BLOCK;
            case "othala" -> Blocks.SEA_LANTERN;
            case "ignis" -> Blocks.MAGMA_BLOCK;
            case "tempest" -> Blocks.COPPER_BLOCK;
            default -> Blocks.STONE_BRICKS;
        };
    }

    public static BlockPos chestFor(String world, BlockPos base) {
        return base.offset(0, 0, 5);
    }

    public static BlockPos spawnFor(String world, BlockPos base) {
        return base.offset(0, 0, -2);
    }

    /** Abydos: huge stepped pyramid with a burial chamber and four tall spires. */
    private static void pyramid(ServerLevel level, BlockPos base) {
        prepare(level, base, 18, 22, ModBlocks.ABYDOS_SAND.get());
        for (int step = 0; step < 14; step++) {
            int half = 14 - step;
            for (int dx = -half; dx <= half; dx++) {
                for (int dz = -half; dz <= half; dz++) {
                    set(level, base.offset(dx, step, dz), ModBlocks.ABYDOS_SANDSTONE.get().defaultBlockState());
                }
            }
        }
        set(level, base.offset(0, 14, 0), Blocks.GOLD_BLOCK.defaultBlockState());
        // Chamber.
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 0; dy <= 3; dy++) {
                    set(level, base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int dz = 3; dz <= 14; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 0; dy <= 2; dy++) {
                    set(level, base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
        // Interior pillars and lights.
        for (int dx = -3; dx <= 3; dx += 6) {
            for (int dz = -3; dz <= 3; dz += 6) {
                set(level, base.offset(dx, 0, dz), ModBlocks.EGYPTIAN_BRAZIER.get().defaultBlockState());
            }
        }
        set(level, base.offset(0, 3, 0), Blocks.GLOWSTONE.defaultBlockState());
        // Spires at the four corners.
        for (int[] corner : new int[][]{{-17, -17}, {17, -17}, {17, 17}, {-17, 17}}) {
            for (int dy = 0; dy < 22; dy++) {
                set(level, base.offset(corner[0], dy, corner[1]), Blocks.SMOOTH_SANDSTONE.defaultBlockState());
            }
            set(level, base.offset(corner[0], 22, corner[1]), Blocks.GOLD_BLOCK.defaultBlockState());
            set(level, base.offset(corner[0], 2, corner[1]), Blocks.GLOWSTONE.defaultBlockState());
        }
    }

    /** Chulak: walled temple arena with tall pillars and a gold fighting floor. */
    private static void arena(ServerLevel level, BlockPos base) {
        prepare(level, base, 13, 14, Blocks.STONE_BRICKS);
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                set(level, base.offset(dx, 0, dz), Blocks.STONE_BRICKS.defaultBlockState());
                boolean wall = Math.abs(dx) == 12 || Math.abs(dz) == 12;
                if (wall) {
                    for (int dy = 1; dy <= 5; dy++) {
                        set(level, base.offset(dx, dy, dz), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                    }
                }
            }
        }
        // Entrance gap on the south wall.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 1; dy <= 4; dy++) {
                set(level, base.offset(dx, dy, 12), Blocks.AIR.defaultBlockState());
            }
        }
        for (int dx = -6; dx <= 6; dx += 12) {
            for (int dz = -6; dz <= 6; dz += 12) {
                for (int dy = 1; dy <= 11; dy++) {
                    set(level, base.offset(dx, dy, dz), Blocks.STONE_BRICKS.defaultBlockState());
                }
                set(level, base.offset(dx, 12, dz), Blocks.GOLD_BLOCK.defaultBlockState());
                set(level, base.offset(dx, 3, dz), Blocks.GLOWSTONE.defaultBlockState());
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                set(level, base.offset(dx, 0, dz), dz == 0 || dx == 0 ? Blocks.GOLD_BLOCK.defaultBlockState()
                        : Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            }
        }
    }

    /** Lantea: ocean city platform made from Atlantis blocks with a central tower. */
    private static void atlantisPlatform(ServerLevel level, BlockPos base) {
        prepare(level, base, 16, 18, ModBlocks.ATLANTIS_FLOOR.get());
        for (int dx = -15; dx <= 15; dx++) {
            for (int dz = -15; dz <= 15; dz++) {
                boolean rail = Math.abs(dx) == 15 || Math.abs(dz) == 15;
                set(level, base.offset(dx, 0, dz), rail ? ModBlocks.ATLANTIS_WALL.get().defaultBlockState()
                        : ModBlocks.ATLANTIS_FLOOR.get().defaultBlockState());
                if (rail) {
                    set(level, base.offset(dx, 1, dz), ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState());
                }
            }
        }
        // Central tower.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                if (edge) {
                    for (int dy = 0; dy <= 13; dy++) {
                        set(level, base.offset(dx, dy, dz), ModBlocks.ATLANTIS_WALL.get().defaultBlockState());
                    }
                }
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    set(level, base.offset(dx, 12, dz), ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState());
                }
            }
        }
        // Doorway south of the tower.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                set(level, base.offset(dx, dy, 4), Blocks.AIR.defaultBlockState());
            }
        }
        // Spire and landing pads.
        for (int dy = 0; dy <= 17; dy++) {
            set(level, base.offset(0, 13 + dy / 3, 0), ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState());
        }
        for (int[] corner : new int[][]{{-11, -11}, {11, -11}, {11, 11}, {-11, 11}}) {
            for (int dy = 1; dy <= 6; dy++) {
                set(level, base.offset(corner[0], dy, corner[1]), ModBlocks.ATLANTIS_WALL.get().defaultBlockState());
            }
            set(level, base.offset(corner[0], 7, corner[1]), ModBlocks.ATLANTIS_LIGHT.get().defaultBlockState());
        }
    }

    /** Destiny: long dark hull corridors with a central cross hall. */
    private static void corridors(ServerLevel level, BlockPos base) {
        prepare(level, base, 8, 8, Blocks.DEEPSLATE_TILES);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -18; dz <= 18; dz++) {
                set(level, base.offset(dx, 0, dz), ModBlocks.SHIP_HULL.get().defaultBlockState());
                boolean wall = Math.abs(dx) == 2;
                for (int dy = 1; dy <= 5; dy++) {
                    set(level, base.offset(dx, dy, dz), wall ? ModBlocks.SHIP_HULL.get().defaultBlockState()
                            : Blocks.AIR.defaultBlockState());
                }
                set(level, base.offset(dx, 6, dz), Blocks.DEEPSLATE_TILES.defaultBlockState());
            }
        }
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                set(level, base.offset(dx, 0, dz), ModBlocks.SHIP_HULL.get().defaultBlockState());
                boolean wall = Math.abs(dz) == 2;
                for (int dy = 1; dy <= 5; dy++) {
                    set(level, base.offset(dx, dy, dz), wall ? Blocks.DEEPSLATE_TILES.defaultBlockState()
                            : Blocks.AIR.defaultBlockState());
                }
                set(level, base.offset(dx, 6, dz), Blocks.DEEPSLATE_TILES.defaultBlockState());
            }
        }
        for (int dz = -16; dz <= 16; dz += 4) {
            set(level, base.offset(-2, 4, dz), Blocks.SEA_LANTERN.defaultBlockState());
            set(level, base.offset(2, 4, dz), Blocks.SEA_LANTERN.defaultBlockState());
        }
        set(level, base.offset(0, 0, 0), Blocks.SEA_LANTERN.defaultBlockState());
    }

    /** Celestis: Ori hall with tall quartz pillars, purpur trim and end rods. */
    private static void oriHall(ServerLevel level, BlockPos base) {
        prepare(level, base, 12, 16, Blocks.QUARTZ_BLOCK);
        for (int dx = -11; dx <= 11; dx++) {
            for (int dz = -11; dz <= 11; dz++) {
                boolean wall = Math.abs(dx) == 11 || Math.abs(dz) == 11;
                set(level, base.offset(dx, 0, dz), Blocks.QUARTZ_BLOCK.defaultBlockState());
                if (wall) {
                    for (int dy = 1; dy <= 9; dy++) {
                        set(level, base.offset(dx, dy, dz), Blocks.QUARTZ_BLOCK.defaultBlockState());
                    }
                }
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 1; dy <= 5; dy++) {
                set(level, base.offset(dx, dy, 11), Blocks.AIR.defaultBlockState());
            }
        }
        for (int[] p : new int[][]{{-7, -7}, {7, -7}, {7, 7}, {-7, 7}, {-7, 1}, {7, 1}}) {
            for (int dy = 1; dy <= 12; dy++) {
                set(level, base.offset(p[0], dy, p[1]), Blocks.QUARTZ_PILLAR.defaultBlockState());
            }
            set(level, base.offset(p[0], 13, p[1]), Blocks.PURPUR_PILLAR.defaultBlockState());
            set(level, base.offset(p[0], 14, p[1]), Blocks.END_ROD.defaultBlockState());
        }
        for (int dx = -4; dx <= 4; dx++) {
            set(level, base.offset(dx, 1, 0), Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState());
            set(level, base.offset(dx, 0, 0), Blocks.PURPUR_BLOCK.defaultBlockState());
        }
        set(level, base.offset(0, 2, 0), Blocks.SHROOMLIGHT.defaultBlockState());
    }

    /** Dakara: stepped sandstone temple mount with pillars. */
    private static void dakaraTemple(ServerLevel level, BlockPos base) {
        prepare(level, base, 11, 14, Blocks.SANDSTONE);
        for (int step = 0; step < 5; step++) {
            int half = 10 - step * 2;
            for (int dx = -half; dx <= half; dx++) {
                for (int dz = -half; dz <= half; dz++) {
                    set(level, base.offset(dx, step, dz), Blocks.SANDSTONE.defaultBlockState());
                }
            }
        }
        for (int[] p : new int[][]{{-6, -6}, {6, -6}, {6, 6}, {-6, 6}}) {
            for (int dy = 5; dy <= 13; dy++) {
                set(level, base.offset(p[0], dy, p[1]), Blocks.CHISELED_SANDSTONE.defaultBlockState());
            }
            set(level, base.offset(p[0], 14, p[1]), Blocks.GLOWSTONE.defaultBlockState());
        }
        for (int dz = 4; dz >= -4; dz--) {
            set(level, base.offset(0, 4, dz), Blocks.CHISELED_SANDSTONE.defaultBlockState());
        }
    }

    /** Cimmeria: Viking longhouse with a steep roof. */
    private static void longhouse(ServerLevel level, BlockPos base) {
        prepare(level, base, 11, 12, Blocks.OAK_PLANKS);
        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                set(level, base.offset(dx, 0, dz), Blocks.OAK_PLANKS.defaultBlockState());
                boolean wall = Math.abs(dx) == 10 || Math.abs(dz) == 7;
                if (wall) {
                    for (int dy = 1; dy <= 5; dy++) {
                        boolean log = (dx + dz) % 4 == 0;
                        set(level, base.offset(dx, dy, dz), log ? Blocks.OAK_LOG.defaultBlockState()
                                : Blocks.OAK_PLANKS.defaultBlockState());
                    }
                }
            }
        }
        for (int layer = 0; layer < 7; layer++) {
            int halfX = 10 - layer;
            for (int dx = -halfX; dx <= halfX; dx++) {
                set(level, base.offset(dx, 6 + layer, -7), Blocks.SPRUCE_STAIRS.defaultBlockState());
                set(level, base.offset(dx, 6 + layer, 7), Blocks.SPRUCE_STAIRS.defaultBlockState());
                for (int dz = -7; dz <= 7; dz++) {
                    if (Math.abs(dz) <= 7 - layer) {
                        set(level, base.offset(dx, 5 + layer, dz), Blocks.SPRUCE_PLANKS.defaultBlockState());
                    }
                }
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 1; dy <= 3; dy++) {
                set(level, base.offset(dx, dy, 7), Blocks.AIR.defaultBlockState());
            }
        }
        set(level, base.offset(0, 4, 0), Blocks.GLOWSTONE.defaultBlockState());
    }

    /** Langara: heavy stone and iron bunker with a flat roof. */
    private static void bunker(ServerLevel level, BlockPos base) {
        prepare(level, base, 10, 9, Blocks.STONE_BRICKS);
        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                boolean wall = Math.abs(dx) == 9 || Math.abs(dz) == 9;
                set(level, base.offset(dx, 0, dz), Blocks.STONE_BRICKS.defaultBlockState());
                if (wall) {
                    for (int dy = 1; dy <= 6; dy++) {
                        set(level, base.offset(dx, dy, dz), dy == 4 ? Blocks.IRON_BLOCK.defaultBlockState()
                                : Blocks.STONE_BRICKS.defaultBlockState());
                    }
                }
                set(level, base.offset(dx, 7, dz), Blocks.STONE_BRICKS.defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 1; dy <= 4; dy++) {
                set(level, base.offset(dx, dy, 9), Blocks.AIR.defaultBlockState());
            }
        }
        for (int[] p : new int[][]{{-5, -5}, {5, -5}, {5, 5}, {-5, 5}}) {
            for (int dy = 1; dy <= 6; dy++) {
                set(level, base.offset(p[0], dy, p[1]), Blocks.IRON_BLOCK.defaultBlockState());
            }
        }
        set(level, base.offset(0, 6, 0), Blocks.SEA_LANTERN.defaultBlockState());
    }

    /** Othala: tall slim Asgard spire with quartz ribs and sea lanterns. */
    private static void asgardSpire(ServerLevel level, BlockPos base) {
        prepare(level, base, 10, 20, Blocks.QUARTZ_BLOCK);
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                set(level, base.offset(dx, 0, dz), Blocks.QUARTZ_BLOCK.defaultBlockState());
            }
        }
        for (int dy = 1; dy <= 19; dy++) {
            int half = Math.max(1, 5 - dy / 4);
            for (int dx = -half; dx <= half; dx++) {
                for (int dz = -half; dz <= half; dz++) {
                    boolean edge = Math.abs(dx) == half || Math.abs(dz) == half;
                    if (edge) {
                        boolean rib = dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz);
                        set(level, base.offset(dx, dy, dz), rib ? Blocks.QUARTZ_PILLAR.defaultBlockState()
                                : Blocks.SEA_LANTERN.defaultBlockState());
                    }
                }
            }
        }
        set(level, base.offset(0, 20, 0), Blocks.SEA_LANTERN.defaultBlockState());
        for (int[] p : new int[][]{{-8, -8}, {8, -8}, {8, 8}, {-8, 8}}) {
            for (int dy = 1; dy <= 5; dy++) {
                set(level, base.offset(p[0], dy, p[1]), Blocks.QUARTZ_PILLAR.defaultBlockState());
            }
            set(level, base.offset(p[0], 6, p[1]), Blocks.SEA_LANTERN.defaultBlockState());
        }
    }

    /** Ignis: blackstone and magma forge around the lava treasure. */
    private static void lavaForge(ServerLevel level, BlockPos base) {
        prepare(level, base, 12, 10, Blocks.BLACKSTONE);
        for (int dx = -11; dx <= 11; dx++) {
            for (int dz = -11; dz <= 11; dz++) {
                boolean edge = Math.abs(dx) == 11 || Math.abs(dz) == 11;
                set(level, base.offset(dx, 0, dz), edge ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                        : Blocks.BLACKSTONE.defaultBlockState());
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    set(level, base.offset(dx, 0, dz), Blocks.MAGMA_BLOCK.defaultBlockState());
                }
            }
        }
        for (int[] p : new int[][]{{-8, -8}, {8, -8}, {8, 8}, {-8, 8}}) {
            for (int dy = 1; dy <= 8; dy++) {
                set(level, base.offset(p[0], dy, p[1]), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            }
            set(level, base.offset(p[0], 9, p[1]), Blocks.SHROOMLIGHT.defaultBlockState());
            set(level, base.offset(p[0], 0, p[1]), Blocks.LAVA.defaultBlockState());
        }
        set(level, base.offset(0, 1, 0), ModBlocks.IGNIS_TREASURE.get().defaultBlockState());
        set(level, base.offset(0, 0, 0), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        for (int dx = -6; dx <= 6; dx += 12) {
            for (int dz = -2; dz <= 2; dz++) {
                set(level, base.offset(dx, 1, dz), Blocks.LAVA.defaultBlockState());
            }
        }
    }

    /** Tempest: storm observatory with a copper roof and lightning rod. */
    private static void observatory(ServerLevel level, BlockPos base) {
        prepare(level, base, 11, 16, Blocks.STONE_BRICKS);
        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                set(level, base.offset(dx, 0, dz), Blocks.STONE_BRICKS.defaultBlockState());
            }
        }
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean wall = Math.abs(dx) == 6 || Math.abs(dz) == 6;
                if (wall) {
                    for (int dy = 1; dy <= 10; dy++) {
                        set(level, base.offset(dx, dy, dz), Blocks.STONE_BRICKS.defaultBlockState());
                    }
                }
                set(level, base.offset(dx, 11, dz), Blocks.COPPER_BLOCK.defaultBlockState());
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 1; dy <= 3; dy++) {
                set(level, base.offset(dx, dy, 6), Blocks.AIR.defaultBlockState());
            }
        }
        for (int dy = 12; dy <= 15; dy++) {
            set(level, base.offset(0, dy, 0), Blocks.LIGHTNING_ROD.defaultBlockState());
        }
        for (int[] p : new int[][]{{-4, -4}, {4, -4}, {4, 4}, {-4, 4}}) {
            set(level, base.offset(p[0], 2, p[1]), Blocks.LANTERN.defaultBlockState());
        }
    }

    private static void hall(ServerLevel level, BlockPos base) {
        prepare(level, base, 8, 8, Blocks.STONE_BRICKS);
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                set(level, base.offset(dx, 0, dz), Blocks.STONE_BRICKS.defaultBlockState());
            }
        }
        for (int[] p : new int[][]{{-6, -6}, {6, -6}, {6, 6}, {-6, 6}}) {
            for (int dy = 1; dy <= 7; dy++) {
                set(level, base.offset(p[0], dy, p[1]), Blocks.STONE_BRICKS.defaultBlockState());
            }
            set(level, base.offset(p[0], 8, p[1]), Blocks.GLOWSTONE.defaultBlockState());
        }
    }

    private static void spawnBoss(ServerLevel level, String world, BlockPos pos) {
        if (world.equals("abydos")) {
            PyramidWardenEntity boss = com.chevron.mod.registry.ModEntities.PYRAMID_WARDEN.get().create(level);
            if (boss != null) {
                boss.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                boss.setPersistenceRequired();
                level.addFreshEntity(boss);
            }
        } else if (world.equals("chulak")) {
            ArenaBossEntity boss = com.chevron.mod.registry.ModEntities.ARENA_BOSS.get().create(level);
            if (boss != null) {
                boss.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                boss.setPersistenceRequired();
                level.addFreshEntity(boss);
            }
        }
    }

    /** Places a gate-keeper or traveler at the structure if none is already near. */
    private static void placeNpc(ServerLevel level, String world, BlockPos base, BlockPos spawn) {
        BlockPos npcPos = base.offset(2, 0, 6);
        if (!level.getEntitiesOfClass(Villager.class, new AABB(npcPos).inflate(10.0)).isEmpty()) {
            return;
        }
        Villager villager = EntityType.VILLAGER.create(level);
        if (villager == null) {
            return;
        }
        DeferredHolder<VillagerProfession, VillagerProfession> profession =
                switch (world) {
                    case "abydos", "lantea", "celestis", "othala", "tempest" -> ModVillagers.GATE_KEEPER;
                    default -> ModVillagers.TRAVELER;
                };
        villager.setVillagerData(villager.getVillagerData().setProfession(profession.get()).setLevel(2));
        villager.setPos(npcPos.getX() + 0.5, npcPos.getY(), npcPos.getZ() + 0.5);
        villager.setPersistenceRequired();
        level.addFreshEntity(villager);
    }

    private static void ensureChest(ServerLevel level, String world, BlockPos pos) {
        if (level.getBlockState(pos).is(Blocks.CHEST)) {
            return;
        }
        set(level, pos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest) {
            ResourceKey<net.minecraft.world.level.storage.loot.LootTable> table = LOOT;
            if (world.equals("abydos") || world.equals("lantea")) {
                table = ResourceKey.create(Registries.LOOT_TABLE,
                        ResourceLocation.fromNamespaceAndPath("chevron", "chests/landmark_" + world));
            }
            chest.setLootTable(table, level.random.nextLong());
        }
    }

    private static void prepare(ServerLevel level, BlockPos base, int radius, int height, Block floorBlock) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -4; dy <= -2; dy++) {
                    set(level, base.offset(dx, dy, dz), floorBlock.defaultBlockState());
                }
                set(level, base.offset(dx, -1, dz), floorBlock.defaultBlockState());
                for (int dy = 0; dy <= height; dy++) {
                    set(level, base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    private WorldStructures() {
    }
}
