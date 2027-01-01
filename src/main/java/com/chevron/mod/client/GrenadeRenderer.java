package com.chevron.mod.client;

import com.chevron.mod.entity.GrenadeEntity;
import com.chevron.mod.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Renders the grenade as its item model. */
public final class GrenadeRenderer extends EntityRenderer<GrenadeEntity> {
    private final ItemRenderer itemRenderer;
    private final ItemStack stack = new ItemStack(ModItems.GRENADE.get());

    public GrenadeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.15F;
    }

    @Override
    public void render(GrenadeEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.translate(0.0, 0.12, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees((entity.tickCount + partialTick) * 12.0F));
        this.itemRenderer.renderStatic(this.stack, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY,
                pose, buffer, entity.level(), entity.getId());
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(GrenadeEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
