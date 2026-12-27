package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.item.AddressBookItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Chevron.MOD_ID);

    public static final DeferredItem<BlockItem> STARGATE = ITEMS.registerSimpleBlockItem("stargate", ModBlocks.STARGATE);
    public static final DeferredItem<BlockItem> DHD = ITEMS.registerSimpleBlockItem("dhd", ModBlocks.DHD);
    public static final DeferredItem<BlockItem> NAQUADAH_ORE = ITEMS.registerSimpleBlockItem("naquadah_ore", ModBlocks.NAQUADAH_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_NAQUADAH_ORE = ITEMS.registerSimpleBlockItem("deepslate_naquadah_ore", ModBlocks.DEEPSLATE_NAQUADAH_ORE);
    public static final DeferredItem<BlockItem> NAQUADRIA_ORE = ITEMS.registerSimpleBlockItem("naquadria_ore", ModBlocks.NAQUADRIA_ORE);
    public static final DeferredItem<BlockItem> TRINIUM_ORE = ITEMS.registerSimpleBlockItem("trinium_ore", ModBlocks.TRINIUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TRINIUM_ORE = ITEMS.registerSimpleBlockItem("deepslate_trinium_ore", ModBlocks.DEEPSLATE_TRINIUM_ORE);
    public static final DeferredItem<BlockItem> RAW_NAQUADAH_BLOCK = ITEMS.registerSimpleBlockItem("raw_naquadah_block", ModBlocks.RAW_NAQUADAH_BLOCK);
    public static final DeferredItem<BlockItem> NAQUADAH_BLOCK = ITEMS.registerSimpleBlockItem("naquadah_block", ModBlocks.NAQUADAH_BLOCK);
    public static final DeferredItem<BlockItem> NAQUADRIA_BLOCK = ITEMS.registerSimpleBlockItem("naquadria_block", ModBlocks.NAQUADRIA_BLOCK);
    public static final DeferredItem<BlockItem> TRINIUM_BLOCK = ITEMS.registerSimpleBlockItem("trinium_block", ModBlocks.TRINIUM_BLOCK);
    public static final DeferredItem<BlockItem> ABYDOS_SAND = ITEMS.registerSimpleBlockItem("abydos_sand", ModBlocks.ABYDOS_SAND);
    public static final DeferredItem<BlockItem> ABYDOS_SANDSTONE = ITEMS.registerSimpleBlockItem("abydos_sandstone", ModBlocks.ABYDOS_SANDSTONE);

    public static final DeferredItem<Item> RAW_NAQUADAH = ITEMS.registerSimpleItem("raw_naquadah", new Item.Properties());
    public static final DeferredItem<Item> NAQUADAH_INGOT = ITEMS.registerSimpleItem("naquadah_ingot", new Item.Properties());
    public static final DeferredItem<Item> RAW_NAQUADRIA = ITEMS.registerSimpleItem("raw_naquadria", new Item.Properties());
    public static final DeferredItem<Item> NAQUADRIA_INGOT = ITEMS.registerSimpleItem("naquadria_ingot", new Item.Properties());
    public static final DeferredItem<Item> RAW_TRINIUM = ITEMS.registerSimpleItem("raw_trinium", new Item.Properties());
    public static final DeferredItem<Item> TRINIUM_INGOT = ITEMS.registerSimpleItem("trinium_ingot", new Item.Properties());

    public static final DeferredItem<AddressBookItem> ADDRESS_BOOK = ITEMS.register("address_book",
            () -> new AddressBookItem(new Item.Properties().stacksTo(1)));

    private ModItems() {
    }
}
