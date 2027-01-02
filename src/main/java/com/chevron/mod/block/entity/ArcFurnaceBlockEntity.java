package com.chevron.mod.block.entity;

import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Arc Furnace. One lean machine for plates, rods and nugget-efficient ingots.
 * Feed items by right-click; it works through a batch and stores the result until
 * an empty-hand click collects it.
 */
public final class ArcFurnaceBlockEntity extends BlockEntity {
    public record Recipe(Item input, int inputCount, ItemStack output) {
    }

    private static final Map<Item, Recipe> RECIPES = new LinkedHashMap<>();
    private static final List<Recipe> RECIPE_LIST = new ArrayList<>();
    public static final int TICKS_PER_CRAFT = 40;
    private static final int MAX_INPUT = 16;

    private static void recipe(Item input, int inCount, Item output, int outCount) {
        Recipe r = new Recipe(input, inCount, new ItemStack(output, outCount));
        RECIPES.put(input, r);
        RECIPE_LIST.add(r);
    }

    static {
        recipe(ModItems.NAQUADAH_INGOT.get(), 1, ModItems.NAQUADAH_PLATE.get(), 2);
        recipe(ModItems.TRINIUM_INGOT.get(), 1, ModItems.TRINIUM_PLATE.get(), 2);
        recipe(ModItems.NAQUADAH_PLATE.get(), 1, ModItems.NAQUADAH_ROD.get(), 2);
        recipe(ModItems.TRINIUM_PLATE.get(), 1, ModItems.TRINIUM_ROD.get(), 2);
        recipe(ModItems.NAQUADAH_NUGGET.get(), 4, ModItems.NAQUADAH_INGOT.get(), 1);
        recipe(ModItems.TRINIUM_NUGGET.get(), 4, ModItems.TRINIUM_INGOT.get(), 1);
    }

    private Item input;
    private int inputCount;
    private int progress;
    private ItemStack output = ItemStack.EMPTY;

    public ArcFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARC_FURNACE.get(), pos, state);
    }

    public static List<Recipe> recipes() {
        return List.copyOf(RECIPE_LIST);
    }

    public static Recipe recipeFor(Item item) {
        return RECIPES.get(item);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ArcFurnaceBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        if (be.input == null) {
            return;
        }
        Recipe recipe = RECIPES.get(be.input);
        if (recipe == null || be.inputCount < recipe.inputCount()) {
            return;
        }
        if (!be.output.isEmpty() && (!be.output.is(recipe.output().getItem())
                || be.output.getCount() + recipe.output().getCount() > 64)) {
            return;
        }
        be.progress++;
        if (be.progress >= TICKS_PER_CRAFT) {
            be.progress = 0;
            be.inputCount -= recipe.inputCount();
            if (be.output.isEmpty()) {
                be.output = recipe.output().copy();
            } else {
                be.output.grow(recipe.output().getCount());
            }
            if (be.inputCount <= 0) {
                be.input = null;
                be.inputCount = 0;
            }
            be.setChanged();
        }
    }

    /** Adds input items. Returns how many were accepted. */
    public int insert(ItemStack stack) {
        if (stack.isEmpty() || RECIPES.get(stack.getItem()) == null) {
            return 0;
        }
        if (input != null && input != stack.getItem()) {
            return 0;
        }
        int room = MAX_INPUT - inputCount;
        int added = Math.max(0, Math.min(room, stack.getCount()));
        if (added > 0) {
            input = stack.getItem();
            inputCount += added;
            setChanged();
        }
        return added;
    }

    public ItemStack collect() {
        if (output.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack out = output.copy();
        output = ItemStack.EMPTY;
        setChanged();
        return out;
    }

    public Item getInputItem() {
        return input;
    }

    public int getInputCount() {
        return inputCount;
    }

    public int getProgress() {
        return progress;
    }

    public ItemStack getOutput() {
        return output;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        input = null;
        if (tag.contains("Input")) {
            Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                    net.minecraft.resources.ResourceLocation.tryParse(tag.getString("Input")));
            if (item != Items.AIR) {
                input = item;
            }
        }
        inputCount = tag.getInt("InputCount");
        progress = tag.getInt("Progress");
        output = tag.contains("Output") ? ItemStack.parseOptional(registries, tag.getCompound("Output")) : ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (input != null) {
            tag.putString("Input", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(input).toString());
        }
        tag.putInt("InputCount", inputCount);
        tag.putInt("Progress", progress);
        if (!output.isEmpty()) {
            CompoundTag out = new CompoundTag();
            output.save(registries, out);
            tag.put("Output", out);
        }
    }
}
