package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.item.AddressTabletItem;
import com.chevron.mod.item.CartouchePageItem;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** Gate-keeper villager profession, point of interest and trades. */
public final class ModVillagers {
    public static final DeferredRegister<PoiType> POIS = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, Chevron.MOD_ID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(Registries.VILLAGER_PROFESSION, Chevron.MOD_ID);

    public static final DeferredHolder<PoiType, PoiType> GATE_KEEPER_POI = POIS.register("gate_keeper",
            () -> new PoiType(ImmutableSet.of(ModBlocks.CARTOUCHE.get().defaultBlockState()), 1, 1));

    public static final DeferredHolder<VillagerProfession, VillagerProfession> GATE_KEEPER = PROFESSIONS.register("gate_keeper",
            () -> new VillagerProfession("chevron:gate_keeper",
                    holder -> holder.is(GATE_KEEPER_POI.getKey()),
                    holder -> holder.is(GATE_KEEPER_POI.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(ModBlocks.CARTOUCHE.get()),
                    SoundEvents.VILLAGER_WORK_CARTOGRAPHER));

    public static volatile int registeredTrades;

    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != GATE_KEEPER.get()) {
            return;
        }
        List<VillagerTrades.ItemListing> level1 = event.getTrades().get(1);
        List<VillagerTrades.ItemListing> level2 = event.getTrades().get(2);
        // Addresses.
        level1.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6),
                AddressTabletItem.withAddress(com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), "Abydos"), 4, 5, 0.05F));
        // Symbols.
        level1.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 3),
                new ItemStack(ModItems.NOTEBOOK.get()), 6, 3, 0.05F));
        // Cartouche pages.
        level1.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 4),
                CartouchePageItem.withEntry("Abydos", "abydos", com.chevron.mod.gate.GateAddresses.ABYDOS.symbols(), true, false),
                6, 4, 0.05F));
        level2.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 2),
                new ItemStack(ModItems.CHALK.get()), 8, 4, 0.05F));
        level2.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 8),
                new ItemStack(ModItems.ADDRESS_BOOK.get()), 3, 8, 0.05F));
        registeredTrades = level1.size() + level2.size();
    }

    private ModVillagers() {
    }
}
