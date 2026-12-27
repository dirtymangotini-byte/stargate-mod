package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModEntities;
import com.chevron.mod.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Chevron.MOD_ID, value = Dist.CLIENT)
public final class ChevronClient {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.STARGATE.get(), StargateRenderer::new);
        event.registerEntityRenderer(ModEntities.MALP.get(), MalpRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.DHD.get(), DhdScreen::new);
    }

    private ChevronClient() {
    }
}
