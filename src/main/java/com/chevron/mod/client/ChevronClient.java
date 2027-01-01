package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModEntities;
import com.chevron.mod.registry.ModMenus;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@EventBusSubscriber(modid = Chevron.MOD_ID, value = Dist.CLIENT)
public final class ChevronClient {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.STARGATE.get(), StargateRenderer::new);
        event.registerEntityRenderer(ModEntities.MALP.get(), MalpRenderer::new);
        event.registerEntityRenderer(ModEntities.JAFFA.get(), context -> new GoauldHumanoidRenderer<>(context, "jaffa"));
        event.registerEntityRenderer(ModEntities.FIRST_PRIME.get(), context -> new GoauldHumanoidRenderer<>(context, "first_prime"));
        event.registerEntityRenderer(ModEntities.SYSTEM_LORD.get(), context -> new GoauldHumanoidRenderer<>(context, "system_lord"));
        event.registerEntityRenderer(ModEntities.TOKRA.get(), context -> new GoauldHumanoidRenderer<>(context, "tok_ra"));
        event.registerEntityRenderer(ModEntities.REPLICATOR.get(), ReplicatorRenderer::new);
        event.registerEntityRenderer(ModEntities.WRAITH.get(), context -> new WraithRenderer<>(context, "wraith", false));
        event.registerEntityRenderer(ModEntities.WRAITH_QUEEN.get(), context -> new WraithRenderer<>(context, "wraith_queen", true));
        event.registerEntityRenderer(ModEntities.ASGARD.get(), AsgardRenderer::new);
        event.registerEntityRenderer(ModEntities.ORI_PRIOR.get(), OriPriorRenderer::new);
        event.registerEntityRenderer(ModEntities.SHIP.get(), ShipRenderer::new);
        event.registerEntityRenderer(ModEntities.BULLET.get(), BulletRenderer::new);
        event.registerEntityRenderer(ModEntities.GRENADE.get(), GrenadeRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.DHD.get(), DhdScreen::new);
        event.register(ModMenus.SHIP_CARGO.get(), ShipCargoScreen::new);
    }

    @SubscribeEvent
    public static void registerConfigScreen(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ModList.get().getModContainerById(Chevron.MOD_ID).ifPresent(container ->
                container.registerExtensionPoint(IConfigScreenFactory.class,
                        (IConfigScreenFactory) (mc, parent) -> new ConfigurationScreen(container, parent))));
    }

    private ChevronClient() {
    }
}
