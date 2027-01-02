package com.chevron.mod.world;

import com.chevron.mod.Chevron;
import com.chevron.mod.gate.GateTerrain;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

/**
 * Expedition world, reached by the hidden address from the three-piece hunt.
 * It holds one site: three wave beacons, a rest point, two reward rooms and a
 * deepest cache that starts the escape hazard.
 */
public final class Expedition {
    public static final ResourceKey<Level> DIMENSION =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "expedition"));
    public static final int SURFACE_Y = 68;
    public static final BlockPos GATE_SITE = new BlockPos(64, SURFACE_Y, 64);
    public static final Direction GATE_FACING = Direction.SOUTH;

    public static boolean isExpedition(ResourceKey<Level> dimension) {
        return DIMENSION.equals(dimension);
    }

    public static BlockPos ensureGate(ServerLevel level) {
        BlockPos gatePos = GateTerrain.ensureGate(level, GATE_SITE, GATE_FACING, Blocks.STONE_BRICKS, false);
        buildSite(level, gatePos);
        com.chevron.mod.gate.GateSavedData.get(level).register(level.dimension(), gatePos);
        return gatePos;
    }

    /** Site base positions for tests and the client scene. */
    public static BlockPos waveBeaconPos(BlockPos gatePos, int wave) {
        return gatePos.offset(0, 0, -24 - (wave - 1) * 14);
    }

    public static BlockPos restPos(BlockPos gatePos) {
        return gatePos.offset(0, 0, -31);
    }

    public static BlockPos firstRewardPos(BlockPos gatePos) {
        return gatePos.offset(12, 0, -32);
    }

    public static BlockPos deepestPos(BlockPos gatePos) {
        return gatePos.offset(0, 0, -88);
    }

    public static BlockPos chestPos(BlockPos gatePos, int which) {
        return which == 0 ? firstRewardPos(gatePos).offset(0, 0, 1) : deepestPos(gatePos).offset(2, 0, 0);
    }

    /** Builds the site around a gate position. Also used to show the site in the client test. */
    public static void buildSiteForDisplay(ServerLevel level, BlockPos gatePos) {
        buildSite(level, gatePos);
    }

    private static void buildSite(ServerLevel level, BlockPos gatePos) {
        BlockPos start = gatePos.offset(0, 0, -24);
        if (level.getBlockState(start.below()).is(Blocks.CHISELED_STONE_BRICKS)) {
            return;
        }
        // Long hall path from the gate to the deepest room.
        for (int dz = 6; dz >= -80; dz--) {
            for (int dx = -6; dx <= 6; dx++) {
                level.setBlock(start.offset(dx, -1, dz), Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
                for (int dy = 0; dy <= 8; dy++) {
                    boolean wall = Math.abs(dx) == 6;
                    level.setBlock(start.offset(dx, dy, dz), wall ? Blocks.STONE_BRICKS.defaultBlockState()
                            : Blocks.AIR.defaultBlockState(), 2);
                }
                if (dz % 6 == 0 && Math.abs(dx) == 6) {
                    level.setBlock(start.offset(dx, 3, dz), Blocks.SEA_LANTERN.defaultBlockState(), 3);
                }
            }
        }
        // Three wave beacons.
        for (int wave = 1; wave <= 3; wave++) {
            level.setBlock(waveBeaconPos(gatePos, wave), (wave == 1 ? ModBlocks.EXPEDITION_BEACON_ONE
                    : wave == 2 ? ModBlocks.EXPEDITION_BEACON_TWO : ModBlocks.EXPEDITION_BEACON_THREE).get().defaultBlockState(), 3);
            BlockPos b = waveBeaconPos(gatePos, wave);
            for (int k = 0; k < 4; k++) {
                level.setBlock(b.offset(k % 2 == 0 ? -4 : 4, 0, k < 2 ? -4 : 4), Blocks.SEA_LANTERN.defaultBlockState(), 3);
            }
        }
        // Rest point between wave 1 and wave 2.
        level.setBlock(restPos(gatePos), ModBlocks.EXPEDITION_REST.get().defaultBlockState(), 3);
        for (int dx = -2; dx <= 2; dx++) {
            level.setBlock(restPos(gatePos).offset(dx, 0, -2), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(restPos(gatePos).offset(dx, 0, 2), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        }
        // Reward room one: after wave 2, east side.
        rewardRoom(level, gatePos.offset(12, 0, -33), 5);
        placeChest(level, chestPos(gatePos, 0), "expedition_reward");
        // Deepest reward room: after wave 3. The cache starts the hazard.
        rewardRoom(level, gatePos.offset(0, 0, -87), 7);
        level.setBlock(deepestPos(gatePos), ModBlocks.EXPEDITION_CACHE.get().defaultBlockState(), 3);
        level.setBlock(deepestPos(gatePos).offset(0, 5, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(start.below(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 3);
    }

    private static void rewardRoom(ServerLevel level, BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                level.setBlock(center.offset(dx, -1, dz), Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
                for (int dy = 0; dy <= 5; dy++) {
                    boolean wall = Math.abs(dx) == radius || Math.abs(dz) == radius;
                    level.setBlock(center.offset(dx, dy, dz), wall ? Blocks.STONE_BRICKS.defaultBlockState()
                            : Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                level.setBlock(center.offset(dx, 5, dz), Blocks.STONE_BRICKS.defaultBlockState(), 2);
            }
        }
        level.setBlock(center.offset(-radius, 1, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(center.offset(radius, 1, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);
    }

    private static void placeChest(ServerLevel level, BlockPos pos, String lootName) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest) {
            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath("chevron", "chests/" + lootName)), level.random.nextLong());
        }
    }

    private Expedition() {
    }
}
