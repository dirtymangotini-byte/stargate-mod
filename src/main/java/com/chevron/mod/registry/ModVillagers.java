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

    public static final DeferredHolder<PoiType, PoiType> TRAVELER_POI = POIS.register("traveler",
            () -> new PoiType(ImmutableSet.of(ModBlocks.EGYPTIAN_BRAZIER.get().defaultBlockState()), 1, 1));

    public static final DeferredHolder<VillagerProfession, VillagerProfession> TRAVELER = PROFESSIONS.register("traveler",
            () -> new VillagerProfession("chevron:traveler",
                    holder -> holder.is(TRAVELER_POI.getKey()),
                    holder -> holder.is(TRAVELER_POI.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(ModBlocks.EGYPTIAN_BRAZIER.get()),
                    SoundEvents.VILLAGER_WORK_CARTOGRAPHER));

    public static volatile int registeredTrades;

    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == TRAVELER.get()) {
            List<VillagerTrades.ItemListing> t1 = event.getTrades().get(1);
            List<VillagerTrades.ItemListing> t2 = event.getTrades().get(2);
            t1.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 7),
                    AddressTabletItem.withAddress(com.chevron.mod.gate.GateAddresses.IGNIS.symbols(), "Ignis"), 3, 6, 0.05F));
            t1.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 7),
                    AddressTabletItem.withAddress(com.chevron.mod.gate.GateAddresses.TEMPEST.symbols(), "Tempest"), 3, 6, 0.05F));
            t1.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 5),
                    new ItemStack(ModItems.NOTEBOOK.get()), 6, 3, 0.05F));
            t2.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12),
                    new ItemStack(ModItems.GALAXY_RECORD.get()), 2, 10, 0.05F));
            t2.add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 18),
                    new ItemStack(ModItems.STAR_SHARD.get()), 3, 10, 0.05F));
            registeredTrades = t1.size() + t2.size();
            addApiTrades(event, "chevron:traveler");
            return;
        }
        if (event.getType() != GATE_KEEPER.get()) {
            addApiTrades(event, net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType()) == null
                    ? "" : net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType()).toString());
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
        addApiTrades(event, "chevron:gate_keeper");
    }

    /** Adds trades registered through the addon API. Nothing is added when no addon registered trades. */
    private static void addApiTrades(VillagerTradesEvent event, String professionId) {
        for (com.chevron.mod.api.ChevronApi.TradeDef trade : com.chevron.mod.api.ChevronApiHooks.tradesFor(professionId)) {
            int level = Math.max(1, Math.min(5, trade.level()));
            if (!event.getTrades().containsKey(level)) {
                continue;
            }
            var costItem = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(trade.costItem()));
            var resultItem = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(trade.resultItem()));
            if (costItem == null || costItem == Items.AIR || resultItem == null || resultItem == Items.AIR) {
                continue;
            }
            event.getTrades().get(level).add((entity, random) -> new MerchantOffer(
                    new ItemCost(costItem, Math.max(1, trade.costCount())),
                    new ItemStack(resultItem, Math.max(1, trade.resultCount())), 6, 4, 0.05F));
        }
    }

    private ModVillagers() {
    }
}
