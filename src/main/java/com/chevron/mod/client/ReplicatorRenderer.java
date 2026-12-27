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
 * Original flat-shaded renderer for the Replicator bug.
 */
public final class ReplicatorRenderer<T extends PathfinderMob> extends EntityRenderer<T> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/entity/replicator.png");

    public ReplicatorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.45F;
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

        // Legs.
        for (int i = 0; i < 3; i++) {
            float x = -0.42F + i * 0.34F;
            box(consumer, matrix, x, 0.0F, 0.10F, x + 0.10F, 0.36F, 0.22F, light, 150, 156, 150);
            box(consumer, matrix, x, 0.0F, -0.22F, x + 0.10F, 0.36F, -0.10F, light, 134, 142, 138);
        }
        // Body.
        box(consumer, matrix, -0.48F, 0.32F, -0.24F, 0.48F, 0.78F, 0.24F, light, 190, 196, 188);
        // Plates.
        box(consumer, matrix, -0.36F, 0.72F, -0.18F, 0.36F, 0.84F, 0.18F, light, 226, 230, 222);
        // Head.
        box(consumer, matrix, 0.36F, 0.44F, -0.16F, 0.68F, 0.68F, 0.16F, light, 208, 214, 204);
        // Eyes.
        box(consumer, matrix, 0.66F, 0.52F, -0.12F, 0.70F, 0.60F, -0.04F, light, 255, 210, 90);
        box(consumer, matrix, 0.66F, 0.52F, 0.04F, 0.70F, 0.60F, 0.12F, light, 255, 210, 90);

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
                .setNormal(0.0F, 1.0F, 0.0F);
    }
}
