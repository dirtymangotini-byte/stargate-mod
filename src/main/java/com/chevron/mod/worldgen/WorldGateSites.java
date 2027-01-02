package com.chevron.mod.worldgen;

import com.chevron.mod.gate.Abydos;
import com.chevron.mod.gate.Chulak;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.Lantea;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.event.level.ChunkEvent;

import java.util.List;

/**
 * Rare generated gate sites. Buried and pedestal gates appear in the Overworld,
 * Abydos, Chulak and Lantea. Each site has a DHD, a cartouche and a loot chest.
 */
public final class WorldGateSites {
    public enum SiteType { PEDESTAL, BURIED }

    public static final ResourceKey<LootTable> GATE_CACHE_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("chevron", "chests/gate_cache"));

    /** Chunk rarity: about one site in every 180 chunks of the four gate dimensions. */
    public static final int RARITY = 180;

    public static SiteType siteTypeFor(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        int salt;
        if (dimension.equals(Level.OVERWORLD)) {
            salt = 11;
        } else if (dimension.equals(Abydos.DIMENSION)) {
            salt = 37;
        } else if (dimension.equals(Chulak.DIMENSION)) {
            salt = 59;
        } else if (dimension.equals(Lantea.DIMENSION)) {
            salt = 83;
        } else {
            return null;
        }
        long h = chunkX * 341873128712L + chunkZ * 132897987541L + salt * 42317861L;
        h ^= (h >>> 33);
        h *= 0xff51afd7ed558ccdL;
        h ^= (h >>> 33);
        h *= 0xc4ceb9fe1a85ec53L;
        h ^= (h >>> 33);
        if (Math.floorMod(h, (long) RARITY) != 0) {
            return null;
        }
        return ((h >>> 17) & 1L) == 0 ? SiteType.PEDESTAL : SiteType.BURIED;
    }

    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getServer() == null) {
            return;
        }
        var pos = event.getChunk().getPos();
        SiteType type = siteTypeFor(level.dimension(), pos.x, pos.z);
        if (type == null) {
            return;
        }
        level.getServer().execute(() -> tryGenerate(level, pos.x, pos.z));
    }

    /** Builds a site in the centre of a chunk when the chunk is at a chosen site. */
    public static BlockPos tryGenerate(ServerLevel level, int chunkX, int chunkZ) {
        SiteType type = siteTypeFor(level.dimension(), chunkX, chunkZ);
        if (type == null) {
            return null;
        }
        int x = chunkX * 16 + 8;
        int z = chunkZ * 16 + 8;
        int y = type == SiteType.PEDESTAL
                ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)
                : 24 + Math.floorMod(chunkX * 7 + chunkZ * 13, 10);
        BlockPos origin = new BlockPos(x, y, z);
        List<BlockPos> existing = GateSavedData.get(level).positions(level);
        for (BlockPos gate : existing) {
            if (Math.abs(gate.getX() - x) < 64 && Math.abs(gate.getZ() - z) < 64) {
                return null;
            }
        }
        long hash = (long) chunkX * 31L + chunkZ * 17L;
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(level.random);
        boolean keeper = Math.floorMod(hash, 3) == 0;
        return buildSite(level, type, origin, facing, keeper);
    }

    /** Builds one site at the given gate position. */
    public static BlockPos buildSite(ServerLevel level, SiteType type, BlockPos origin, Direction facing, boolean keeper) {
        BlockState floorBlock = type == SiteType.PEDESTAL
                ? Blocks.SMOOTH_SANDSTONE.defaultBlockState()
                : Blocks.STONE_BRICKS.defaultBlockState();
        BlockState wallBlock = Blocks.SANDSTONE.defaultBlockState();
        // Floor and clear space.
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                set(level, origin.offset(dx, -1, dz), floorBlock);
                for (int dy = 0; dy <= 4; dy++) {
                    set(level, origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
        if (type == SiteType.BURIED) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                    if (edge) {
                        for (int dy = 0; dy <= 4; dy++) {
                            set(level, origin.offset(dx, dy, dz), wallBlock);
                        }
                    }
                    set(level, origin.offset(dx, 5, dz), floorBlock);
                }
            }
        } else {
            // Pedestal edge accents and two lamps.
            for (int dx = -3; dx <= 3; dx += 6) {
                for (int dz = -3; dz <= 3; dz += 6) {
                    set(level, origin.offset(dx, 0, dz), ModBlocks.NAQUADAH_PILLAR.get().defaultBlockState());
                    set(level, origin.offset(dx, 1, dz), ModBlocks.NAQUADAH_LAMP.get().defaultBlockState());
                    set(level, origin.offset(dx, 2, dz), Blocks.CHISELED_SANDSTONE.defaultBlockState());
                }
            }
        }
        // Crystal geode: a rare find on the site corner.
        set(level, origin.offset(-2, 0, -2), ModBlocks.CRYSTAL_GEODE.get().defaultBlockState());
        // Gate.
        BlockState gateState = ModBlocks.STARGATE.get().defaultBlockState()
                .setValue(com.chevron.mod.block.StargateBlock.FACING, facing)
                .setValue(com.chevron.mod.block.StargateBlock.LIT, false)
                .setValue(com.chevron.mod.block.StargateBlock.VARIANT, 0);
        level.setBlock(origin, gateState, 3);
        // DHD, cartouche and chest.
        BlockPos dhdPos = origin.offset(2, 0, 2);
        level.setBlock(dhdPos, ModBlocks.DHD.get().defaultBlockState(), 3);
        int cartoucheVariant = Math.floorMod(origin.getX() + origin.getZ(), 3);
        BlockState cartouche = ModBlocks.CARTOUCHE.get().defaultBlockState();
        if (cartoucheVariant == 0) {
            cartouche = cartouche.setValue(com.chevron.mod.block.CartoucheBlock.SYMBOLS, 6)
                    .setValue(com.chevron.mod.block.CartoucheBlock.ORIGIN, false);
        } else if (cartoucheVariant == 1) {
            cartouche = cartouche.setValue(com.chevron.mod.block.CartoucheBlock.SYMBOLS, 7)
                    .setValue(com.chevron.mod.block.CartoucheBlock.ORIGIN, true);
        } else {
            cartouche = cartouche.setValue(com.chevron.mod.block.CartoucheBlock.SYMBOLS, 8)
                    .setValue(com.chevron.mod.block.CartoucheBlock.ORIGIN, true)
                    .setValue(com.chevron.mod.block.CartoucheBlock.MISSING, true);
        }
        level.setBlock(origin.offset(-2, 0, 2), cartouche, 3);
        BlockPos chestPos = origin.offset(2, 0, 0);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), 3);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            chest.setLootTable(GATE_CACHE_LOOT, level.random.nextLong());
        }
        GateSavedData saved = GateSavedData.get(level);
        saved.register(level.dimension(), origin);
        saved.addLog("Generated " + type.name().toLowerCase() + " gate site at " + origin.toShortString());
        if (keeper) {
            spawnGatekeeper(level, origin.offset(0, 0, 2));
        }
        return origin;
    }

    public static Villager spawnGatekeeper(ServerLevel level, BlockPos pos) {
        Villager villager = EntityType.VILLAGER.create(level);
        if (villager == null) {
            return null;
        }
        villager.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        villager.setVillagerData(new VillagerData(VillagerType.DESERT,
                com.chevron.mod.registry.ModVillagers.GATE_KEEPER.get(), 2));
        villager.setVillagerXp(20);
        villager.setPersistenceRequired();
        villager.setCustomName(net.minecraft.network.chat.Component.translatable("entity.chevron.gate_keeper"));
        villager.setCustomNameVisible(true);
        level.addFreshEntity(villager);
        return villager;
    }

    public static BlockPos nearestGate(ServerLevel level, net.minecraft.world.phys.Vec3 from) {
        return com.chevron.mod.item.LocatorItem.nearestGate(level, from);
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    private WorldGateSites() {
    }
}
