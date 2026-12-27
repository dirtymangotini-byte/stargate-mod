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
 * Original flat-shaded renderer for the Wraith and the Wraith Queen.
 */
public final class WraithRenderer<T extends PathfinderMob> extends EntityRenderer<T> {
    private final ResourceLocation texture;
    private final boolean queen;

    public WraithRenderer(EntityRendererProvider.Context context, String textureName, boolean queen) {
        super(context);
        this.texture = ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/entity/" + textureName + ".png");
        this.queen = queen;
        this.shadowRadius = queen ? 0.65F : 0.5F;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        Matrix4f matrix = pose.last().pose();

        // Legs and boots.
        box(consumer, matrix, -0.28F, 0.0F, -0.16F, -0.04F, 0.72F, 0.16F, light, 74, 68, 62);
        box(consumer, matrix, 0.04F, 0.0F, -0.16F, 0.28F, 0.72F, 0.16F, light, 74, 68, 62);
        box(consumer, matrix, -0.30F, 0.0F, -0.20F, -0.02F, 0.24F, 0.20F, light, 46, 42, 40);
        box(consumer, matrix, 0.02F, 0.0F, -0.20F, 0.30F, 0.24F, 0.20F, light, 46, 42, 40);
        // Torso.
        box(consumer, matrix, -0.36F, 0.72F, -0.22F, 0.36F, 1.48F, 0.22F, light, 58, 68, 54);
        // Chest markings.
        box(consumer, matrix, -0.14F, 0.98F, 0.22F, 0.14F, 1.36F, 0.27F, light, 92, 152, 106);
        box(consumer, matrix, -0.32F, 0.90F, 0.22F, -0.22F, 1.22F, 0.25F, light, 44, 50, 42);
        box(consumer, matrix, 0.22F, 0.90F, 0.22F, 0.32F, 1.22F, 0.25F, light, 44, 50, 42);
        // Arms.
        box(consumer, matrix, -0.58F, 0.80F, -0.15F, -0.36F, 1.44F, 0.15F, light, 118, 132, 110);
        box(consumer, matrix, 0.36F, 0.80F, -0.15F, 0.58F, 1.44F, 0.15F, light, 118, 132, 110);
        // Shoulder plates.
        box(consumer, matrix, -0.64F, 1.28F, -0.19F, -0.34F, 1.48F, 0.19F, light, 48, 56, 46);
        box(consumer, matrix, 0.34F, 1.28F, -0.19F, 0.64F, 1.48F, 0.19F, light, 48, 56, 46);
        if (queen) {
            box(consumer, matrix, -0.74F, 1.40F, -0.15F, -0.56F, 1.78F, 0.15F, light, 40, 46, 38);
            box(consumer, matrix, 0.56F, 1.40F, -0.15F, 0.74F, 1.78F, 0.15F, light, 40, 46, 38);
        }
        // Head.
        box(consumer, matrix, -0.25F, 1.46F, -0.24F, 0.25F, 1.98F, 0.24F, light, 132, 146, 122);
        // White hair.
        box(consumer, matrix, -0.28F, 1.78F, -0.27F, 0.28F, 2.04F, 0.20F, light, 226, 228, 222);
        box(consumer, matrix, -0.28F, 1.38F, -0.29F, -0.20F, 1.82F, -0.20F, light, 214, 216, 210);
        box(consumer, matrix, 0.20F, 1.38F, -0.29F, 0.28F, 1.82F, -0.20F, light, 214, 216, 210);
        if (queen) {
            // Crown spikes.
            box(consumer, matrix, -0.05F, 2.04F, -0.10F, 0.05F, 2.28F, 0.02F, light, 206, 184, 100);
            box(consumer, matrix, -0.22F, 2.02F, -0.10F, -0.14F, 2.18F, 0.02F, light, 206, 184, 100);
            box(consumer, matrix, 0.14F, 2.02F, -0.10F, 0.22F, 2.18F, 0.02F, light, 206, 184, 100);
        }
        // Eyes.
        box(consumer, matrix, -0.17F, 1.66F, 0.24F, -0.06F, 1.73F, 0.27F, light, 196, 236, 120);
        box(consumer, matrix, 0.06F, 1.66F, 0.24F, 0.17F, 1.73F, 0.27F, light, 196, 236, 120);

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
