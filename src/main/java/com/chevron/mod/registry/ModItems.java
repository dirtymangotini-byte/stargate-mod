package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.item.AddressBookItem;
import com.chevron.mod.item.CrystalUpgradeItem;
import com.chevron.mod.item.PortableDialerItem;
import com.chevron.mod.item.AsgardBeamItem;
import com.chevron.mod.item.AddressNoteItem;
import com.chevron.mod.item.GateManualItem;
import com.chevron.mod.item.GrenadeItem;
import com.chevron.mod.item.GunItem;
import com.chevron.mod.item.HealingDeviceItem;
import com.chevron.mod.item.StaffWeaponItem;
import com.chevron.mod.item.ZatItem;
import com.chevron.mod.item.ZpmItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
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
    public static final DeferredItem<PortableDialerItem> PORTABLE_DIALER = ITEMS.register("portable_dialer",
            () -> new PortableDialerItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<CrystalUpgradeItem> RANGE_CRYSTAL = ITEMS.register("range_crystal",
            () -> new CrystalUpgradeItem(new Item.Properties().stacksTo(1), CrystalUpgradeItem.Kind.RANGE));
    public static final DeferredItem<CrystalUpgradeItem> EFFICIENCY_CRYSTAL = ITEMS.register("efficiency_crystal",
            () -> new CrystalUpgradeItem(new Item.Properties().stacksTo(1), CrystalUpgradeItem.Kind.EFFICIENCY));
    public static final DeferredItem<CrystalUpgradeItem> EXTENDED_ADDRESS_CRYSTAL = ITEMS.register("extended_address_crystal",
            () -> new CrystalUpgradeItem(new Item.Properties().stacksTo(1), CrystalUpgradeItem.Kind.EXTENDED));
    public static final DeferredItem<CrystalUpgradeItem> AUTO_CLOSE_CRYSTAL = ITEMS.register("auto_close_crystal",
            () -> new CrystalUpgradeItem(new Item.Properties().stacksTo(1), CrystalUpgradeItem.Kind.AUTO_CLOSE));

    // ---- SGC base, power and machines ----
    public static final DeferredItem<BlockItem> SGC_WALL = ITEMS.registerSimpleBlockItem("sgc_wall", ModBlocks.SGC_WALL);
    public static final DeferredItem<BlockItem> SGC_FLOOR = ITEMS.registerSimpleBlockItem("sgc_floor", ModBlocks.SGC_FLOOR);
    public static final DeferredItem<BlockItem> SGC_LIGHT = ITEMS.registerSimpleBlockItem("sgc_light", ModBlocks.SGC_LIGHT);
    public static final DeferredItem<BlockItem> SGC_BLAST_DOOR = ITEMS.registerSimpleBlockItem("sgc_blast_door", ModBlocks.SGC_BLAST_DOOR);
    public static final DeferredItem<BlockItem> IRIS_CONTROL = ITEMS.registerSimpleBlockItem("iris_control", ModBlocks.IRIS_CONTROL);
    public static final DeferredItem<BlockItem> NAQUADAH_GENERATOR = ITEMS.registerSimpleBlockItem("naquadah_generator", ModBlocks.NAQUADAH_GENERATOR);
    public static final DeferredItem<BlockItem> REACTOR_CASING = ITEMS.registerSimpleBlockItem("reactor_casing", ModBlocks.REACTOR_CASING);
    public static final DeferredItem<BlockItem> REACTOR_CORE = ITEMS.registerSimpleBlockItem("reactor_core", ModBlocks.REACTOR_CORE);
    public static final DeferredItem<BlockItem> REACTOR_CONTROLLER = ITEMS.registerSimpleBlockItem("reactor_controller", ModBlocks.REACTOR_CONTROLLER);
    public static final DeferredItem<BlockItem> TRANSPORT_RINGS = ITEMS.registerSimpleBlockItem("transport_rings", ModBlocks.TRANSPORT_RINGS);

    public static final DeferredItem<Item> CRYSTAL = ITEMS.registerSimpleItem("crystal", new Item.Properties());
    public static final DeferredItem<Item> CONTROL_CRYSTAL = ITEMS.registerSimpleItem("control_crystal", new Item.Properties());
    public static final DeferredItem<ZpmItem> ZPM = ITEMS.register("zpm", () -> new ZpmItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> DIALING_COMPUTER = ITEMS.registerSimpleBlockItem("dialing_computer", ModBlocks.DIALING_COMPUTER);
    public static final DeferredItem<BlockItem> CARTOUCHE = ITEMS.registerSimpleBlockItem("cartouche", ModBlocks.CARTOUCHE);
    public static final DeferredItem<BlockItem> POWER_RELAY = ITEMS.registerSimpleBlockItem("power_relay", ModBlocks.POWER_RELAY);
    public static final DeferredItem<Item> REFINED_NAQUADAH = ITEMS.registerSimpleItem("refined_naquadah", new Item.Properties());
    public static final DeferredItem<GateManualItem> GATE_MANUAL = ITEMS.register("gate_manual",
            () -> new GateManualItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<AddressNoteItem> ADDRESS_NOTE = ITEMS.register("address_note",
            () -> new AddressNoteItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> P90_AP_MAGAZINE = ITEMS.registerSimpleItem("p90_ap_magazine", new Item.Properties());
    public static final DeferredItem<Item> MP5_AP_MAGAZINE = ITEMS.registerSimpleItem("mp5_ap_magazine", new Item.Properties());
    public static final DeferredItem<Item> GUN_SCOPE = ITEMS.registerSimpleItem("gun_scope", new Item.Properties());
    public static final DeferredItem<Item> GUN_SUPPRESSOR = ITEMS.registerSimpleItem("gun_suppressor", new Item.Properties());
    public static final DeferredItem<GrenadeItem> GRENADE = ITEMS.register("grenade",
            () -> new GrenadeItem(new Item.Properties().stacksTo(8)));
    public static final DeferredItem<DeferredSpawnEggItem> MALP_SPAWN_EGG = ITEMS.register("malp_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MALP, 0x5c6b73, 0xffb43c, new Item.Properties()));
    public static final DeferredItem<com.chevron.mod.item.MalpRemoteItem> MALP_REMOTE = ITEMS.register("malp_remote",
            () -> new com.chevron.mod.item.MalpRemoteItem(new Item.Properties().stacksTo(1)));

    // ---- Chulak, Jaffa, Goa'uld and weapons ----
    public static final DeferredItem<StaffWeaponItem> STAFF_WEAPON = ITEMS.register("staff_weapon",
            () -> new StaffWeaponItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<ZatItem> ZAT = ITEMS.register("zat",
            () -> new ZatItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<HealingDeviceItem> RIBBON_DEVICE = ITEMS.register("ribbon_device",
            () -> new HealingDeviceItem(new Item.Properties().stacksTo(1), 4.0F, 60, 80, 6.0));
    public static final DeferredItem<HealingDeviceItem> HEALING_DEVICE = ITEMS.register("healing_device",
            () -> new HealingDeviceItem(new Item.Properties().stacksTo(1), 10.0F, 100, 300, 0.0));
    public static final DeferredItem<DeferredSpawnEggItem> JAFFA_SPAWN_EGG = ITEMS.register("jaffa_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.JAFFA, 0x3a2418, 0xd8a23a, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> FIRST_PRIME_SPAWN_EGG = ITEMS.register("first_prime_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.FIRST_PRIME, 0x1c1c22, 0xf0c040, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SYSTEM_LORD_SPAWN_EGG = ITEMS.register("system_lord_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SYSTEM_LORD, 0x6e241c, 0xffd75a, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> TOKRA_SPAWN_EGG = ITEMS.register("tokra_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TOKRA, 0x4f7a66, 0xf2c14e, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> REPLICATOR_SPAWN_EGG = ITEMS.register("replicator_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.REPLICATOR, 0xb4bab2, 0xe8ece4, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> WRAITH_SPAWN_EGG = ITEMS.register("wraith_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.WRAITH, 0x4a5a48, 0xc4e88a, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> WRAITH_QUEEN_SPAWN_EGG = ITEMS.register("wraith_queen_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.WRAITH_QUEEN, 0x3a4438, 0xd8c27a, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ASGARD_SPAWN_EGG = ITEMS.register("asgard_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ASGARD, 0xc8c8c6, 0x6a7480, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ORI_PRIOR_SPAWN_EGG = ITEMS.register("ori_prior_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ORI_PRIOR, 0x4a2024, 0xd2aa54, new Item.Properties()));
    public static final DeferredItem<AsgardBeamItem> ASGARD_BEAMING_DEVICE = ITEMS.register("asgard_beaming_device",
            () -> new AsgardBeamItem(new Item.Properties().stacksTo(1)));

    // ---- Ships, firearms and SGC armour ----
    public static final DeferredItem<BlockItem> SHIP_HULL = ITEMS.registerSimpleBlockItem("ship_hull", ModBlocks.SHIP_HULL);
    public static final DeferredItem<BlockItem> DEATH_GLIDER_CORE = ITEMS.registerSimpleBlockItem("death_glider_core", ModBlocks.DEATH_GLIDER_CORE);
    public static final DeferredItem<BlockItem> ALKESH_CORE = ITEMS.registerSimpleBlockItem("alkesh_core", ModBlocks.ALKESH_CORE);
    public static final DeferredItem<BlockItem> HAATAK_CORE = ITEMS.registerSimpleBlockItem("haatak_core", ModBlocks.HAATAK_CORE);
    public static final DeferredItem<BlockItem> PUDDLE_JUMPER_CORE = ITEMS.registerSimpleBlockItem("puddle_jumper_core", ModBlocks.PUDDLE_JUMPER_CORE);
    public static final DeferredItem<BlockItem> WRAITH_DART_CORE = ITEMS.registerSimpleBlockItem("wraith_dart_core", ModBlocks.WRAITH_DART_CORE);
    public static final DeferredItem<BlockItem> HIVE_SHIP_CORE = ITEMS.registerSimpleBlockItem("hive_ship_core", ModBlocks.HIVE_SHIP_CORE);
    public static final DeferredItem<BlockItem> DAEDALUS_CORE = ITEMS.registerSimpleBlockItem("daedalus_core", ModBlocks.DAEDALUS_CORE);
    public static final DeferredItem<BlockItem> PEGASUS_STARGATE = ITEMS.registerSimpleBlockItem("pegasus_stargate", ModBlocks.PEGASUS_STARGATE);
    public static final DeferredItem<BlockItem> ATLANTIS_WALL = ITEMS.registerSimpleBlockItem("atlantis_wall", ModBlocks.ATLANTIS_WALL);
    public static final DeferredItem<BlockItem> ATLANTIS_FLOOR = ITEMS.registerSimpleBlockItem("atlantis_floor", ModBlocks.ATLANTIS_FLOOR);
    public static final DeferredItem<BlockItem> ATLANTIS_LIGHT = ITEMS.registerSimpleBlockItem("atlantis_light", ModBlocks.ATLANTIS_LIGHT);
    public static final DeferredItem<BlockItem> CITY_SHIELD_CORE = ITEMS.registerSimpleBlockItem("city_shield_core", ModBlocks.CITY_SHIELD_CORE);
    public static final DeferredItem<GunItem> P90 = ITEMS.register("p90",
            () -> new GunItem(new Item.Properties().stacksTo(1), 4.5F, 2.4F, 0.022F, 3, ModSounds.GUN_P90));
    public static final DeferredItem<GunItem> MP5 = ITEMS.register("mp5",
            () -> new GunItem(new Item.Properties().stacksTo(1), 5.5F, 2.2F, 0.015F, 5, ModSounds.GUN_MP5));
    public static final DeferredItem<Item> P90_MAGAZINE = ITEMS.register("p90_magazine",
            () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> MP5_MAGAZINE = ITEMS.register("mp5_magazine",
            () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<ArmorItem> SGC_HELMET = ITEMS.register("sgc_helmet",
            () -> new ArmorItem(ModArmorMaterials.SGC, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(28))));
    public static final DeferredItem<ArmorItem> SGC_CHESTPLATE = ITEMS.register("sgc_chestplate",
            () -> new ArmorItem(ModArmorMaterials.SGC, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(28))));
    public static final DeferredItem<ArmorItem> SGC_LEGGINGS = ITEMS.register("sgc_leggings",
            () -> new ArmorItem(ModArmorMaterials.SGC, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(28))));
    public static final DeferredItem<ArmorItem> SGC_BOOTS = ITEMS.register("sgc_boots",
            () -> new ArmorItem(ModArmorMaterials.SGC, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(28))));

    // ---- v0.21.0: survival start, gate building, decor, tools and armour ----
    public static final DeferredItem<BlockItem> UNIVERSE_STARGATE = ITEMS.registerSimpleBlockItem("universe_stargate", ModBlocks.UNIVERSE_STARGATE);
    public static final DeferredItem<BlockItem> TOLLAN_STARGATE = ITEMS.registerSimpleBlockItem("tollan_stargate", ModBlocks.TOLLAN_STARGATE);
    public static final DeferredItem<BlockItem> CLASSIC_STARGATE = ITEMS.registerSimpleBlockItem("classic_stargate", ModBlocks.CLASSIC_STARGATE);
    public static final DeferredItem<BlockItem> ORLIN_GATE = ITEMS.registerSimpleBlockItem("orlin_gate", ModBlocks.ORLIN_GATE);
    public static final DeferredItem<BlockItem> GATE_FRAME = ITEMS.registerSimpleBlockItem("gate_frame", ModBlocks.GATE_FRAME);
    public static final DeferredItem<BlockItem> GATE_CAMOUFLAGE = ITEMS.registerSimpleBlockItem("gate_camouflage", ModBlocks.GATE_CAMOUFLAGE);
    public static final DeferredItem<BlockItem> NAQUADAH_CHISELLED = ITEMS.registerSimpleBlockItem("naquadah_chiselled", ModBlocks.NAQUADAH_CHISELLED);
    public static final DeferredItem<BlockItem> NAQUADAH_STAIRS = ITEMS.registerSimpleBlockItem("naquadah_stairs", ModBlocks.NAQUADAH_STAIRS);
    public static final DeferredItem<BlockItem> NAQUADAH_SLAB = ITEMS.registerSimpleBlockItem("naquadah_slab", ModBlocks.NAQUADAH_SLAB);
    public static final DeferredItem<BlockItem> NAQUADAH_PILLAR = ITEMS.registerSimpleBlockItem("naquadah_pillar", ModBlocks.NAQUADAH_PILLAR);
    public static final DeferredItem<BlockItem> NAQUADAH_LAMP = ITEMS.registerSimpleBlockItem("naquadah_lamp", ModBlocks.NAQUADAH_LAMP);
    public static final DeferredItem<BlockItem> TRINIUM_CHISELLED = ITEMS.registerSimpleBlockItem("trinium_chiselled", ModBlocks.TRINIUM_CHISELLED);
    public static final DeferredItem<BlockItem> TRINIUM_STAIRS = ITEMS.registerSimpleBlockItem("trinium_stairs", ModBlocks.TRINIUM_STAIRS);
    public static final DeferredItem<BlockItem> TRINIUM_SLAB = ITEMS.registerSimpleBlockItem("trinium_slab", ModBlocks.TRINIUM_SLAB);
    public static final DeferredItem<BlockItem> TRINIUM_PILLAR = ITEMS.registerSimpleBlockItem("trinium_pillar", ModBlocks.TRINIUM_PILLAR);
    public static final DeferredItem<BlockItem> TRINIUM_LAMP = ITEMS.registerSimpleBlockItem("trinium_lamp", ModBlocks.TRINIUM_LAMP);
    public static final DeferredItem<BlockItem> EGYPTIAN_STATUE = ITEMS.registerSimpleBlockItem("egyptian_statue", ModBlocks.EGYPTIAN_STATUE);
    public static final DeferredItem<BlockItem> EGYPTIAN_BRAZIER = ITEMS.registerSimpleBlockItem("egyptian_brazier", ModBlocks.EGYPTIAN_BRAZIER);
    public static final DeferredItem<BlockItem> EGYPTIAN_SARCOPHAGUS = ITEMS.registerSimpleBlockItem("egyptian_sarcophagus", ModBlocks.EGYPTIAN_SARCOPHAGUS);
    public static final DeferredItem<com.chevron.mod.item.NotebookItem> NOTEBOOK = ITEMS.register("notebook",
            () -> new com.chevron.mod.item.NotebookItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.chevron.mod.item.ChalkItem> CHALK = ITEMS.register("chalk",
            () -> new com.chevron.mod.item.ChalkItem(new Item.Properties().durability(32)));
    public static final DeferredItem<com.chevron.mod.item.HammerItem> HAMMER = ITEMS.register("hammer",
            () -> new com.chevron.mod.item.HammerItem(new Item.Properties().durability(64)));
    public static final DeferredItem<com.chevron.mod.item.ScrewdriverItem> SCREWDRIVER = ITEMS.register("screwdriver",
            () -> new com.chevron.mod.item.ScrewdriverItem(new Item.Properties().durability(128)));
    public static final DeferredItem<com.chevron.mod.item.GateConfiguratorItem> GATE_CONFIGURATOR = ITEMS.register("gate_configurator",
            () -> new com.chevron.mod.item.GateConfiguratorItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.chevron.mod.item.LocatorItem> LOCATOR_EYE = ITEMS.register("locator_eye",
            () -> new com.chevron.mod.item.LocatorItem(new Item.Properties().stacksTo(1), com.chevron.mod.item.LocatorItem.Mode.LOCATOR));
    public static final DeferredItem<com.chevron.mod.item.LocatorItem> GATE_COMPASS = ITEMS.register("gate_compass",
            () -> new com.chevron.mod.item.LocatorItem(new Item.Properties().stacksTo(1), com.chevron.mod.item.LocatorItem.Mode.COMPASS));
    public static final DeferredItem<com.chevron.mod.item.LocatorItem> GATE_MAP = ITEMS.register("gate_map",
            () -> new com.chevron.mod.item.LocatorItem(new Item.Properties().stacksTo(1), com.chevron.mod.item.LocatorItem.Mode.MAP));
    public static final DeferredItem<com.chevron.mod.item.AddressTabletItem> ADDRESS_TABLET = ITEMS.register("address_tablet",
            () -> new com.chevron.mod.item.AddressTabletItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.chevron.mod.item.CartouchePageItem> CARTOUCHE_PAGE = ITEMS.register("cartouche_page",
            () -> new com.chevron.mod.item.CartouchePageItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<com.chevron.mod.item.GateUpgradeCrystalItem> GATE_UPGRADE_CRYSTAL = ITEMS.register("gate_upgrade_crystal",
            () -> new com.chevron.mod.item.GateUpgradeCrystalItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.chevron.mod.item.MedicalKitItem> MEDICAL_KIT = ITEMS.register("medical_kit",
            () -> new com.chevron.mod.item.MedicalKitItem(new Item.Properties().durability(4)));
    public static final DeferredItem<ArmorItem> NAQUADAH_HELMET = ITEMS.register("naquadah_helmet",
            () -> new ArmorItem(ModArmorMaterials.NAQUADAH, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(38))));
    public static final DeferredItem<ArmorItem> NAQUADAH_CHESTPLATE = ITEMS.register("naquadah_chestplate",
            () -> new ArmorItem(ModArmorMaterials.NAQUADAH, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(38))));
    public static final DeferredItem<ArmorItem> NAQUADAH_LEGGINGS = ITEMS.register("naquadah_leggings",
            () -> new ArmorItem(ModArmorMaterials.NAQUADAH, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(38))));
    public static final DeferredItem<ArmorItem> NAQUADAH_BOOTS = ITEMS.register("naquadah_boots",
            () -> new ArmorItem(ModArmorMaterials.NAQUADAH, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(38))));

    // ---- v0.22.0: industry, power and ZPMs ----
    public static final DeferredItem<BlockItem> LIQUIDIZER = ITEMS.registerSimpleBlockItem("liquidizer", ModBlocks.LIQUIDIZER);
    public static final DeferredItem<BlockItem> CRYSTALLIZER = ITEMS.registerSimpleBlockItem("crystallizer", ModBlocks.CRYSTALLIZER);
    public static final DeferredItem<BlockItem> ARC_FURNACE = ITEMS.registerSimpleBlockItem("arc_furnace", ModBlocks.ARC_FURNACE);
    public static final DeferredItem<BlockItem> ZPM_HUB = ITEMS.registerSimpleBlockItem("zpm_hub", ModBlocks.ZPM_HUB);
    public static final DeferredItem<BlockItem> CRYSTAL_GEODE = ITEMS.registerSimpleBlockItem("crystal_geode", ModBlocks.CRYSTAL_GEODE);
    public static final DeferredItem<net.minecraft.world.item.BucketItem> LIQUID_NAQUADAH_BUCKET = ITEMS.register("liquid_naquadah_bucket",
            () -> new net.minecraft.world.item.BucketItem(com.chevron.mod.registry.ModFluids.LIQUID_NAQUADAH_SOURCE.get(),
                    new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> NAQUADAH_ALLOY = ITEMS.registerSimpleItem("naquadah_alloy", new Item.Properties());
    public static final DeferredItem<Item> TRINIUM_ALLOY = ITEMS.registerSimpleItem("trinium_alloy", new Item.Properties());
    public static final DeferredItem<Item> NAQUADRIA_ALLOY = ITEMS.registerSimpleItem("naquadria_alloy", new Item.Properties());
    public static final DeferredItem<Item> NAQUADAH_PLATE = ITEMS.registerSimpleItem("naquadah_plate", new Item.Properties());
    public static final DeferredItem<Item> TRINIUM_PLATE = ITEMS.registerSimpleItem("trinium_plate", new Item.Properties());
    public static final DeferredItem<Item> NAQUADAH_ROD = ITEMS.registerSimpleItem("naquadah_rod", new Item.Properties());
    public static final DeferredItem<Item> TRINIUM_ROD = ITEMS.registerSimpleItem("trinium_rod", new Item.Properties());
    public static final DeferredItem<Item> NAQUADAH_NUGGET = ITEMS.registerSimpleItem("naquadah_nugget", new Item.Properties());
    public static final DeferredItem<Item> TRINIUM_NUGGET = ITEMS.registerSimpleItem("trinium_nugget", new Item.Properties());
    public static final DeferredItem<com.chevron.mod.item.IrisPlateItem> IRIS_PLATE = ITEMS.register("iris_plate",
            () -> new com.chevron.mod.item.IrisPlateItem(new Item.Properties().stacksTo(8)));
    public static final DeferredItem<com.chevron.mod.item.SpentZpmItem> SPENT_ZPM = ITEMS.register("spent_zpm",
            () -> new com.chevron.mod.item.SpentZpmItem(new Item.Properties().stacksTo(1)));

    // ---- v0.23.0: defence, interfaces and computers ----
    public static final DeferredItem<BlockItem> GATE_INTERFACE = ITEMS.registerSimpleBlockItem("gate_interface", ModBlocks.GATE_INTERFACE);
    public static final DeferredItem<com.chevron.mod.item.IrisEmitterItem> IRIS_BASIC = ITEMS.register("iris_basic",
            () -> new com.chevron.mod.item.IrisEmitterItem(new Item.Properties().stacksTo(8), 1));
    public static final DeferredItem<com.chevron.mod.item.IrisEmitterItem> IRIS_ADVANCED = ITEMS.register("iris_advanced",
            () -> new com.chevron.mod.item.IrisEmitterItem(new Item.Properties().stacksTo(8), 2));
    public static final DeferredItem<com.chevron.mod.item.GdoItem> GDO = ITEMS.register("gdo",
            () -> new com.chevron.mod.item.GdoItem(new Item.Properties().stacksTo(1), false));
    public static final DeferredItem<com.chevron.mod.item.GdoItem> TRANSCEIVER = ITEMS.register("transceiver",
            () -> new com.chevron.mod.item.GdoItem(new Item.Properties().stacksTo(1), true));
    public static final DeferredItem<com.chevron.mod.item.GateShieldItem> GATE_SHIELD_EMITTER = ITEMS.register("gate_shield_emitter",
            () -> new com.chevron.mod.item.GateShieldItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.chevron.mod.item.ShieldBypassItem> SHIELD_BYPASS = ITEMS.register("shield_bypass",
            () -> new com.chevron.mod.item.ShieldBypassItem(new Item.Properties().stacksTo(1)));

    // ---- v0.24.0: transit, rings and supergates ----
    public static final DeferredItem<BlockItem> SUPERGATE = ITEMS.registerSimpleBlockItem("supergate", ModBlocks.SUPERGATE);
    public static final DeferredItem<BlockItem> SUPERGATE_FRAME = ITEMS.registerSimpleBlockItem("supergate_frame", ModBlocks.SUPERGATE_FRAME);
    public static final DeferredItem<BlockItem> ANCIENT_RINGS = ITEMS.registerSimpleBlockItem("ancient_rings", ModBlocks.ANCIENT_RINGS);
    public static final DeferredItem<BlockItem> GOAULD_RINGS = ITEMS.registerSimpleBlockItem("goauld_rings", ModBlocks.GOAULD_RINGS);
    public static final DeferredItem<BlockItem> RING_PANEL = ITEMS.registerSimpleBlockItem("ring_panel", ModBlocks.RING_PANEL);
    public static final DeferredItem<BlockItem> PUDDLE_JUMPER_DHD = ITEMS.registerSimpleBlockItem("puddle_jumper_dhd", ModBlocks.PUDDLE_JUMPER_DHD);
    public static final DeferredItem<com.chevron.mod.item.RingRemoteItem> RING_REMOTE = ITEMS.register("ring_remote",
            () -> new com.chevron.mod.item.RingRemoteItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.chevron.mod.item.RingDimensionalModuleItem> RING_DIMENSIONAL_MODULE = ITEMS.register("ring_dimensional_module",
            () -> new com.chevron.mod.item.RingDimensionalModuleItem(new Item.Properties().stacksTo(4)));
    public static final DeferredItem<com.chevron.mod.item.ShipCloakItem> SHIP_CLOAK = ITEMS.register("ship_cloak",
            () -> new com.chevron.mod.item.ShipCloakItem(new Item.Properties().stacksTo(1)));

    // ---- v0.25.0: worlds and life ----
    public static final DeferredItem<BlockItem> IGNIS_TREASURE = ITEMS.registerSimpleBlockItem("ignis_treasure", ModBlocks.IGNIS_TREASURE);
    public static final DeferredItem<Item> STAR_SHARD = ITEMS.register("star_shard",
            () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<com.chevron.mod.item.GalaxyRecordItem> GALAXY_RECORD = ITEMS.register("galaxy_record",
            () -> new com.chevron.mod.item.GalaxyRecordItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<DeferredSpawnEggItem> PACK_BEAST_SPAWN_EGG = ITEMS.register("pack_beast_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PACK_BEAST, 0xc6a06a, 0x7e5a3c, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SAND_LIZARD_SPAWN_EGG = ITEMS.register("sand_lizard_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SAND_LIZARD, 0xc8924a, 0xda7034, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> PYRAMID_WARDEN_SPAWN_EGG = ITEMS.register("pyramid_warden_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PYRAMID_WARDEN, 0xe8bc66, 0x5c4428, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ARENA_BOSS_SPAWN_EGG = ITEMS.register("arena_boss_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ARENA_BOSS, 0x4c3632, 0xbe3024, new Item.Properties()));

    // ---- v0.26.0: endgame and API ----
    public static final DeferredItem<BlockItem> CONTROL_CHAIR = ITEMS.registerSimpleBlockItem("control_chair", ModBlocks.CONTROL_CHAIR);
    public static final DeferredItem<BlockItem> EXPEDITION_BEACON_ONE = ITEMS.registerSimpleBlockItem("expedition_beacon_one", ModBlocks.EXPEDITION_BEACON_ONE);
    public static final DeferredItem<BlockItem> EXPEDITION_BEACON_TWO = ITEMS.registerSimpleBlockItem("expedition_beacon_two", ModBlocks.EXPEDITION_BEACON_TWO);
    public static final DeferredItem<BlockItem> EXPEDITION_BEACON_THREE = ITEMS.registerSimpleBlockItem("expedition_beacon_three", ModBlocks.EXPEDITION_BEACON_THREE);
    public static final DeferredItem<BlockItem> EXPEDITION_REST = ITEMS.registerSimpleBlockItem("expedition_rest", ModBlocks.EXPEDITION_REST);
    public static final DeferredItem<BlockItem> EXPEDITION_CACHE = ITEMS.registerSimpleBlockItem("expedition_cache", ModBlocks.EXPEDITION_CACHE);
    public static final DeferredItem<BlockItem> DUNGEON_RUN = ITEMS.registerSimpleBlockItem("dungeon_run", ModBlocks.DUNGEON_RUN);
    public static final DeferredItem<com.chevron.mod.item.GeneScannerItem> GENE_SCANNER = ITEMS.register("gene_scanner",
            () -> new com.chevron.mod.item.GeneScannerItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.chevron.mod.item.GeneTherapyItem> GENE_THERAPY = ITEMS.register("gene_therapy",
            () -> new com.chevron.mod.item.GeneTherapyItem(new Item.Properties().stacksTo(4)));
    public static final DeferredItem<com.chevron.mod.item.AddressFragmentItem> ADDRESS_FRAGMENT_ONE = ITEMS.register("address_fragment_one",
            () -> new com.chevron.mod.item.AddressFragmentItem(new Item.Properties().stacksTo(1), 0, "tooltip.chevron.fragment_abydos"));
    public static final DeferredItem<com.chevron.mod.item.AddressFragmentItem> ADDRESS_FRAGMENT_TWO = ITEMS.register("address_fragment_two",
            () -> new com.chevron.mod.item.AddressFragmentItem(new Item.Properties().stacksTo(1), 1, "tooltip.chevron.fragment_lantea"));
    public static final DeferredItem<com.chevron.mod.item.AddressFragmentItem> ADDRESS_FRAGMENT_THREE = ITEMS.register("address_fragment_three",
            () -> new com.chevron.mod.item.AddressFragmentItem(new Item.Properties().stacksTo(1), 2, "tooltip.chevron.fragment_chulak"));
    public static final DeferredItem<com.chevron.mod.item.HiddenAddressItem> HIDDEN_ADDRESS = ITEMS.register("hidden_address",
            () -> new com.chevron.mod.item.HiddenAddressItem(new Item.Properties().stacksTo(1)));


    // ---- v0.27.0: FE defence turret and Lantean decor ----
    public static final DeferredItem<BlockItem> DEFENCE_TURRET = ITEMS.registerSimpleBlockItem("defence_turret", ModBlocks.DEFENCE_TURRET);
    public static final DeferredItem<BlockItem> LANTEAN_PILLAR = ITEMS.registerSimpleBlockItem("lantean_pillar", ModBlocks.LANTEAN_PILLAR);
    public static final DeferredItem<BlockItem> LANTEAN_GLASS = ITEMS.registerSimpleBlockItem("lantean_glass", ModBlocks.LANTEAN_GLASS);
    public static final DeferredItem<BlockItem> LANTEAN_TILE = ITEMS.registerSimpleBlockItem("lantean_tile", ModBlocks.LANTEAN_TILE);

    private ModItems() {
    }
}
