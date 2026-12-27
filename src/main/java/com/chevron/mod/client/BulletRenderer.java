package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.entity.BulletEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Simple glowing tracer for bullets.
 */
public final class BulletRenderer extends EntityRenderer<BulletEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/entity/bullet.png");

    public BulletRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(BulletEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(BulletEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        Matrix4f m = pose.last().pose();
        float s = 0.055F;
        float len = 0.30F;
        box(consumer, m, -s, -s, -len, s, s, len);
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    private static void box(VertexConsumer c, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1) {
        quad(c, m, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(c, m, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        quad(c, m, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        quad(c, m, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(c, m, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(c, m, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
    }

    private static void quad(VertexConsumer c, Matrix4f m,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        vertex(c, m, ax, ay, az);
        vertex(c, m, bx, by, bz);
        vertex(c, m, cx, cy, cz);
        vertex(c, m, dx, dy, dz);
    }

    private static void vertex(VertexConsumer c, Matrix4f m, float x, float y, float z) {
        c.addVertex(m, x, y, z)
                .setColor(255, 238, 170, 255)
                .setUv(0.5F, 0.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 0.0F, 1.0F);
    }
}
