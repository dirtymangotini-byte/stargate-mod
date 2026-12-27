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
 * Original flat-shaded renderer for the Asgard: short grey humanoid with a large head,
 * dark almond eyes and a long robe.
 */
public final class AsgardRenderer<T extends PathfinderMob> extends EntityRenderer<T> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/entity/asgard.png");

    public AsgardRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.4F;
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

        // Robe and legs.
        box(consumer, matrix, -0.32F, 0.0F, -0.22F, 0.32F, 0.95F, 0.22F, light, 128, 132, 138);
        box(consumer, matrix, -0.36F, 0.0F, -0.24F, 0.36F, 0.24F, 0.24F, light, 92, 96, 104);
        // Tunic and collar.
        box(consumer, matrix, -0.26F, 0.95F, -0.18F, 0.26F, 1.30F, 0.18F, light, 172, 176, 182);
        box(consumer, matrix, -0.30F, 1.24F, -0.22F, 0.30F, 1.38F, 0.22F, light, 214, 216, 220);
        // Arms.
        box(consumer, matrix, -0.48F, 0.88F, -0.14F, -0.28F, 1.30F, 0.14F, light, 148, 152, 158);
        box(consumer, matrix, 0.28F, 0.88F, -0.14F, 0.48F, 1.30F, 0.14F, light, 148, 152, 158);
        // Large head.
        box(consumer, matrix, -0.34F, 1.34F, -0.32F, 0.34F, 1.92F, 0.32F, light, 206, 204, 198);
        // Dark almond eyes.
        box(consumer, matrix, -0.26F, 1.58F, 0.32F, -0.10F, 1.68F, 0.36F, light, 24, 26, 34);
        box(consumer, matrix, 0.10F, 1.58F, 0.32F, 0.26F, 1.68F, 0.36F, light, 24, 26, 34);
        // Small nose and mouth lines.
        box(consumer, matrix, -0.04F, 1.48F, 0.32F, 0.04F, 1.56F, 0.35F, light, 176, 174, 168);
        box(consumer, matrix, -0.10F, 1.40F, 0.32F, 0.10F, 1.44F, 0.35F, light, 132, 130, 126);
        // Hair.
        box(consumer, matrix, -0.36F, 1.84F, -0.34F, 0.36F, 1.96F, 0.18F, light, 232, 232, 230);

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
