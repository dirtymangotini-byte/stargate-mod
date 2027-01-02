package com.chevron.mod.gate;

import com.chevron.mod.entity.JaffaEntity;
import com.chevron.mod.entity.OriPriorEntity;
import com.chevron.mod.entity.SystemLordEntity;
import com.chevron.mod.entity.TokraEntity;
import com.chevron.mod.entity.WraithEntity;
import com.chevron.mod.registry.ModBlocks;
import com.chevron.mod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Builds a small era-styled village near the gate of a generated world.
 * The village has a Cartouche stone, houses made from era materials, a chest
 * with era tools, weapons and gear, and people or creatures of the world's
 * civilization.
 */
public final class PlanetVillage {
    public static void ensure(ServerLevel level, BlockPos gatePos, Direction facing, GeneratedWorlds.Planet planet) {
        BlockPos base = gatePos.offset(facing.getStepX() * 9 + 4, 0, facing.getStepZ() * 9 + 4);
        int ground = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                base.getX(), base.getZ());
        base = new BlockPos(base.getX(), Math.max(GateTerrain.MIN_Y + 2, Math.min(GateTerrain.MAX_Y, ground)), base.getZ());
        if (level.getBlockState(base).is(ModBlocks.CARTOUCHE.get())) {
            return;
        }
        Block floor = biomeFloor(planet.biome());
        Block wall = eraWall(planet.era());
        Block roof = eraRoof(planet.era());
        Block light = Blocks.GLOWSTONE;
        // Flat plaza with the Cartouche at the centre.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = 0; dy <= 6; dy++) {
                    set(level, base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
                set(level, base.offset(dx, -1, dz), floor.defaultBlockState());
                set(level, base.offset(dx, -2, dz), floor.defaultBlockState());
            }
        }
        set(level, base, ModBlocks.CARTOUCHE.get().defaultBlockState());
        set(level, base.above(), Blocks.CHISELED_SANDSTONE.defaultBlockState());
        // Two small huts on opposite corners.
        hut(level, base.offset(-3, 0, -3), wall, roof, light);
        hut(level, base.offset(2, 0, 2), wall, roof, light);
        // Chest with era gear inside the first hut.
        BlockPos chestPos = base.offset(-3, 0, -2);
        set(level, chestPos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            Item[] gear = eraGear(planet.era());
            for (int i = 0; i < gear.length; i++) {
                chest.setItem(i, new ItemStack(gear[i]));
            }
        }
        // Population of the world's civilization.
        spawnCivilization(level, base, planet);
    }

    public static Block biomeFloor(String biome) {
        return switch (biome) {
            case "desert" -> Blocks.SANDSTONE;
            case "taiga" -> Blocks.PODZOL;
            case "savanna" -> Blocks.COARSE_DIRT;
            case "swamp" -> Blocks.MUD;
            case "snowy" -> Blocks.SNOW_BLOCK;
            default -> Blocks.GRASS_BLOCK;
        };
    }

    public static Block eraWall(String era) {
        return switch (era) {
            case "stone" -> Blocks.COBBLESTONE;
            case "bronze" -> Blocks.SANDSTONE;
            case "iron" -> Blocks.STONE_BRICKS;
            case "gunpowder" -> Blocks.OAK_PLANKS;
            case "industrial" -> Blocks.STONE_BRICKS;
            case "ww2" -> Blocks.SMOOTH_STONE;
            default -> Blocks.COBBLESTONE;
        };
    }

    public static Block eraRoof(String era) {
        return switch (era) {
            case "stone" -> Blocks.OAK_LOG;
            case "bronze" -> Blocks.CUT_SANDSTONE;
            case "iron" -> Blocks.DEEPSLATE_TILES;
            case "gunpowder" -> Blocks.COBBLESTONE;
            case "industrial" -> Blocks.IRON_BLOCK;
            case "ww2" -> Blocks.STONE_BRICKS;
            default -> Blocks.OAK_PLANKS;
        };
    }

    public static Item[] eraGear(String era) {
        return switch (era) {
            case "stone" -> new Item[]{Items.STONE_SWORD, Items.STONE_PICKAXE, Items.LEATHER_BOOTS};
            case "bronze" -> new Item[]{Items.STONE_AXE, Items.SHIELD, Items.IRON_SWORD};
            case "iron" -> new Item[]{Items.IRON_SWORD, Items.IRON_PICKAXE, Items.IRON_CHESTPLATE};
            case "gunpowder" -> new Item[]{Items.BOW, Items.ARROW, Items.IRON_INGOT};
            case "industrial" -> new Item[]{Items.CROSSBOW, Items.IRON_PICKAXE, Items.IRON_CHESTPLATE};
            case "ww2" -> new Item[]{Items.CROSSBOW, Items.IRON_HELMET, Items.TNT};
            default -> new Item[]{Items.WOODEN_SWORD};
        };
    }

    private static void hut(ServerLevel level, BlockPos corner, Block wall, Block roof, Block light) {
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = 0; dy <= 2; dy++) {
                    boolean edge = dx == 0 && dz == 0 || dx == 1 && dz == 1 || dx == 0 && dz == 1 || dx == 1 && dz == 0;
                    if (edge && dy < 2) {
                        set(level, corner.offset(dx, dy, dz), wall.defaultBlockState());
                    } else {
                        set(level, corner.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                    }
                }
                set(level, corner.offset(dx, 2, dz), roof.defaultBlockState());
                set(level, corner.offset(dx, 3, dz), roof.defaultBlockState());
            }
        }
        set(level, corner.offset(1, 1, 0), Blocks.AIR.defaultBlockState());
        set(level, corner.offset(0, 1, 0), light.defaultBlockState());
    }

    private static void spawnCivilization(ServerLevel level, BlockPos base, GeneratedWorlds.Planet planet) {
        BlockPos feet = base.above(1);
        switch (planet.civilization()) {
            case "wraith_cull" -> {
                spawn(level, ModEntities.WRAITH.get(), feet.offset(1, 0, 1));
                spawn(level, ModEntities.WRAITH.get(), feet.offset(-1, 0, -1));
            }
            case "jaffa_garrison" -> {
                spawn(level, ModEntities.JAFFA.get(), feet.offset(1, 0, 1));
                spawn(level, ModEntities.JAFFA.get(), feet.offset(-1, 0, -1));
            }
            case "goauld_outpost" -> {
                spawn(level, ModEntities.JAFFA.get(), feet.offset(1, 0, 1));
                spawn(level, ModEntities.SYSTEM_LORD.get(), feet.offset(-1, 0, -1));
            }
            case "free_humans" -> spawn(level, ModEntities.TOKRA.get(), feet.offset(1, 0, 0));
            case "ori" -> spawn(level, ModEntities.ORI_PRIOR.get(), feet.offset(0, 0, 1));
            default -> {
            }
        }
    }

    private static void spawn(ServerLevel level, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type,
                              BlockPos pos) {
        net.minecraft.world.entity.Mob mob = type.create(level);
        if (mob != null) {
            mob.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
        }
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    private PlanetVillage() {
    }
}
