package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Chevron.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CHEVRON = TABS.register("chevron",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.chevron"))
                    .icon(() -> new ItemStack(ModItems.ADDRESS_BOOK.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.STARGATE.get());
                        output.accept(ModItems.DHD.get());
                        output.accept(ModItems.CARTOUCHE.get());
                        output.accept(ModItems.ADDRESS_BOOK.get());
                        output.accept(ModItems.PORTABLE_DIALER.get());
                        output.accept(ModItems.RANGE_CRYSTAL.get());
                        output.accept(ModItems.EFFICIENCY_CRYSTAL.get());
                        output.accept(ModItems.EXTENDED_ADDRESS_CRYSTAL.get());
                        output.accept(ModItems.AUTO_CLOSE_CRYSTAL.get());
                        output.accept(ModItems.NAQUADAH_ORE.get());
                        output.accept(ModItems.DEEPSLATE_NAQUADAH_ORE.get());
                        output.accept(ModItems.NAQUADRIA_ORE.get());
                        output.accept(ModItems.TRINIUM_ORE.get());
                        output.accept(ModItems.DEEPSLATE_TRINIUM_ORE.get());
                        output.accept(ModItems.RAW_NAQUADAH.get());
                        output.accept(ModItems.NAQUADAH_INGOT.get());
                        output.accept(ModItems.RAW_NAQUADRIA.get());
                        output.accept(ModItems.NAQUADRIA_INGOT.get());
                        output.accept(ModItems.RAW_TRINIUM.get());
                        output.accept(ModItems.TRINIUM_INGOT.get());
                        output.accept(ModItems.RAW_NAQUADAH_BLOCK.get());
                        output.accept(ModItems.NAQUADAH_BLOCK.get());
                        output.accept(ModItems.NAQUADRIA_BLOCK.get());
                        output.accept(ModItems.TRINIUM_BLOCK.get());
                        output.accept(ModItems.ABYDOS_SAND.get());
                        output.accept(ModItems.ABYDOS_SANDSTONE.get());
                        output.accept(ModItems.SGC_WALL.get());
                        output.accept(ModItems.SGC_FLOOR.get());
                        output.accept(ModItems.SGC_LIGHT.get());
                        output.accept(ModItems.SGC_BLAST_DOOR.get());
                        output.accept(ModItems.IRIS_CONTROL.get());
                        output.accept(ModItems.CRYSTAL.get());
                        output.accept(ModItems.CONTROL_CRYSTAL.get());
                        output.accept(ModItems.NAQUADAH_GENERATOR.get());
                        output.accept(ModItems.REACTOR_CASING.get());
                        output.accept(ModItems.REACTOR_CORE.get());
                        output.accept(ModItems.REACTOR_CONTROLLER.get());
                        output.accept(ModItems.ZPM.get());
                        output.accept(ModItems.TRANSPORT_RINGS.get());
                        output.accept(ModItems.MALP_SPAWN_EGG.get());
                        output.accept(ModItems.MALP_REMOTE.get());
                        output.accept(ModItems.STAFF_WEAPON.get());
                        output.accept(ModItems.ZAT.get());
                        output.accept(ModItems.RIBBON_DEVICE.get());
                        output.accept(ModItems.HEALING_DEVICE.get());
                        output.accept(ModItems.JAFFA_SPAWN_EGG.get());
                        output.accept(ModItems.FIRST_PRIME_SPAWN_EGG.get());
                        output.accept(ModItems.SYSTEM_LORD_SPAWN_EGG.get());
                        output.accept(ModItems.TOKRA_SPAWN_EGG.get());
                        output.accept(ModItems.REPLICATOR_SPAWN_EGG.get());
                        output.accept(ModItems.WRAITH_SPAWN_EGG.get());
                        output.accept(ModItems.WRAITH_QUEEN_SPAWN_EGG.get());
                        output.accept(ModItems.ASGARD_SPAWN_EGG.get());
                        output.accept(ModItems.ORI_PRIOR_SPAWN_EGG.get());
                        output.accept(ModItems.ASGARD_BEAMING_DEVICE.get());
                        output.accept(ModItems.SHIP_HULL.get());
                        output.accept(ModItems.DEATH_GLIDER_CORE.get());
                        output.accept(ModItems.ALKESH_CORE.get());
                        output.accept(ModItems.HAATAK_CORE.get());
                        output.accept(ModItems.PUDDLE_JUMPER_CORE.get());
                        output.accept(ModItems.WRAITH_DART_CORE.get());
                        output.accept(ModItems.HIVE_SHIP_CORE.get());
                        output.accept(ModItems.DAEDALUS_CORE.get());
                        output.accept(ModItems.PEGASUS_STARGATE.get());
                        output.accept(ModItems.ATLANTIS_WALL.get());
                        output.accept(ModItems.ATLANTIS_FLOOR.get());
                        output.accept(ModItems.ATLANTIS_LIGHT.get());
                        output.accept(ModItems.CITY_SHIELD_CORE.get());
                        output.accept(ModItems.P90.get());
                        output.accept(ModItems.MP5.get());
                        output.accept(ModItems.P90_MAGAZINE.get());
                        output.accept(ModItems.MP5_MAGAZINE.get());
                        output.accept(ModItems.SGC_HELMET.get());
                        output.accept(ModItems.SGC_CHESTPLATE.get());
                        output.accept(ModItems.SGC_LEGGINGS.get());
                        output.accept(ModItems.SGC_BOOTS.get());
                        output.accept(ModItems.UNIVERSE_STARGATE.get());
                        output.accept(ModItems.TOLLAN_STARGATE.get());
                        output.accept(ModItems.CLASSIC_STARGATE.get());
                        output.accept(ModItems.ORLIN_GATE.get());
                        output.accept(ModItems.GATE_FRAME.get());
                        output.accept(ModItems.GATE_CAMOUFLAGE.get());
                        output.accept(ModItems.NAQUADAH_CHISELLED.get());
                        output.accept(ModItems.NAQUADAH_STAIRS.get());
                        output.accept(ModItems.NAQUADAH_SLAB.get());
                        output.accept(ModItems.NAQUADAH_PILLAR.get());
                        output.accept(ModItems.NAQUADAH_LAMP.get());
                        output.accept(ModItems.TRINIUM_CHISELLED.get());
                        output.accept(ModItems.TRINIUM_STAIRS.get());
                        output.accept(ModItems.TRINIUM_SLAB.get());
                        output.accept(ModItems.TRINIUM_PILLAR.get());
                        output.accept(ModItems.TRINIUM_LAMP.get());
                        output.accept(ModItems.EGYPTIAN_STATUE.get());
                        output.accept(ModItems.EGYPTIAN_BRAZIER.get());
                        output.accept(ModItems.EGYPTIAN_SARCOPHAGUS.get());
                        output.accept(ModItems.NOTEBOOK.get());
                        output.accept(ModItems.CHALK.get());
                        output.accept(ModItems.HAMMER.get());
                        output.accept(ModItems.SCREWDRIVER.get());
                        output.accept(ModItems.GATE_CONFIGURATOR.get());
                        output.accept(ModItems.LOCATOR_EYE.get());
                        output.accept(ModItems.GATE_COMPASS.get());
                        output.accept(ModItems.GATE_MAP.get());
                        output.accept(ModItems.ADDRESS_TABLET.get());
                        output.accept(ModItems.CARTOUCHE_PAGE.get());
                        output.accept(ModItems.GATE_UPGRADE_CRYSTAL.get());
                        output.accept(ModItems.MEDICAL_KIT.get());
                        output.accept(ModItems.NAQUADAH_HELMET.get());
                        output.accept(ModItems.NAQUADAH_CHESTPLATE.get());
                        output.accept(ModItems.NAQUADAH_LEGGINGS.get());
                        output.accept(ModItems.NAQUADAH_BOOTS.get());
                    })
                    .build());

    private ModTabs() {
    }
}
