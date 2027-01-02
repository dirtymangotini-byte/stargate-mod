package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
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
        event.registerEntityRenderer(ModEntities.DORMANT_SHIP.get(), ShipRenderer::new);
        event.registerEntityRenderer(ModEntities.BULLET.get(), BulletRenderer::new);
        event.registerEntityRenderer(ModEntities.GRENADE.get(), GrenadeRenderer::new);
        event.registerEntityRenderer(ModEntities.PACK_BEAST.get(), context -> new CreatureRenderer<>(context, "pack_beast"));
        event.registerEntityRenderer(ModEntities.SAND_LIZARD.get(), context -> new CreatureRenderer<>(context, "sand_lizard"));
        event.registerEntityRenderer(ModEntities.PYRAMID_WARDEN.get(), context -> new CreatureRenderer<>(context, "pyramid_warden"));
        event.registerEntityRenderer(ModEntities.ARENA_BOSS.get(), context -> new CreatureRenderer<>(context, "arena_boss"));
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
                // Third person: the arm holding the gun points forward (crossbow hold).
                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }

            @Override
            public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm,
                                                   ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
                // First person: lower the gun a little and tilt the muzzle down. Vanilla mirrors the left hand.
                poseStack.translate(0.0F, -0.035F, -0.05F);
                poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-4.0F));
                return false;
            }
        }, ModItems.P90.get(), ModItems.MP5.get());
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.DHD.get(), DhdScreen::new);
        event.register(ModMenus.DHD_INVENTORY.get(), DhdInventoryScreen::new);
        event.register(ModMenus.SHIP_CARGO.get(), ShipCargoScreen::new);
        event.register(ModMenus.RING.get(), RingPairScreen::new);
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
