package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.PathfinderMob;
import org.joml.Matrix4f;

/**
 * Original flat-shaded renderer for the Ori Prior: tall dark hooded robe, pale face,
 * gold trim and a glowing staff carried at the side.
 */
public final class OriPriorRenderer<T extends PathfinderMob> extends EntityRenderer<T> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/entity/ori_prior.png");

    public OriPriorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.55F;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TEXTURE;
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        Matrix4f matrix = pose.last().pose();

        // Long robe.
        box(consumer, matrix, -0.40F, 0.0F, -0.24F, 0.40F, 1.55F, 0.24F, light, 74, 32, 36);
        box(consumer, matrix, -0.44F, 0.0F, -0.26F, 0.44F, 0.28F, 0.26F, light, 48, 22, 26);
        // Robe front panel and gold trim.
        box(consumer, matrix, -0.14F, 0.24F, 0.24F, 0.14F, 1.40F, 0.28F, light, 126, 44, 44);
        box(consumer, matrix, -0.18F, 0.24F, 0.24F, 0.18F, 0.32F, 0.29F, light, 206, 170, 84);
        box(consumer, matrix, -0.18F, 1.34F, 0.24F, 0.18F, 1.42F, 0.29F, light, 206, 170, 84);
        // Shoulders and arms.
        box(consumer, matrix, -0.62F, 1.30F, -0.20F, 0.62F, 1.52F, 0.20F, light, 92, 36, 40);
        box(consumer, matrix, -0.60F, 0.82F, -0.16F, -0.40F, 1.40F, 0.16F, light, 84, 34, 38);
        box(consumer, matrix, 0.40F, 0.82F, -0.16F, 0.60F, 1.40F, 0.16F, light, 84, 34, 38);
        // Hood and head.
        box(consumer, matrix, -0.28F, 1.48F, -0.26F, 0.28F, 2.04F, 0.26F, light, 58, 26, 30);
        box(consumer, matrix, -0.20F, 1.54F, 0.26F, 0.20F, 1.96F, 0.30F, light, 204, 196, 188);
        // Glowing eyes.
        box(consumer, matrix, -0.14F, 1.76F, 0.30F, -0.04F, 1.82F, 0.33F, light, 250, 220, 120);
        box(consumer, matrix, 0.04F, 1.76F, 0.30F, 0.14F, 1.82F, 0.33F, light, 250, 220, 120);
        // Ori staff.
        box(consumer, matrix, 0.64F, 0.20F, 0.18F, 0.72F, 2.20F, 0.26F, light, 196, 162, 82);
        box(consumer, matrix, 0.58F, 2.14F, 0.14F, 0.78F, 2.40F, 0.30F, light, 214, 182, 96);
        box(consumer, matrix, 0.63F, 2.22F, 0.30F, 0.73F, 2.34F, 0.34F, light, 250, 226, 140);

        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    private static void box(VertexConsumer consumer, Matrix4f matrix,
                            float x0, float y0, float z0, float x1, float y1, float z1,
                            int light, int r, int g, int b) {
        quad(consumer, matrix, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b, light, 0.25F, 0.25F);
        quad(consumer, matrix, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, r, g, b, light, 0.75F, 0.25F);
        quad(consumer, matrix, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, r, g, b, light, 0.25F, 0.0F);
        quad(consumer, matrix, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b, light, 0.25F, 0.5F);
        quad(consumer, matrix, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, b, light, 0.0F, 0.25F);
        quad(consumer, matrix, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, r, g, b, light, 0.5F, 0.25F);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             int r, int g, int b, int light, float u, float v) {
        vertex(consumer, matrix, ax, ay, az, u, v + 0.25F, r, g, b, light);
        vertex(consumer, matrix, bx, by, bz, u + 0.25F, v + 0.25F, r, g, b, light);
        vertex(consumer, matrix, cx, cy, cz, u + 0.25F, v, r, g, b, light);
        vertex(consumer, matrix, dx, dy, dz, u, v, r, g, b, light);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z,
                               float u, float v, int r, int g, int b, int light) {
        consumer.addVertex(matrix, x, y, z)
                .setColor(r, g, b, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0.0F, 0.0F, 1.0F);
    }
}
