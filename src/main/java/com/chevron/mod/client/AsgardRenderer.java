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
 * Original flat-shaded renderer for the Asgard. Short and slight with a thin neck,
 * a large pale head, big dark almond eyes and a small grey tunic. No golem shape.
 */
public final class AsgardRenderer<T extends PathfinderMob> extends EntityRenderer<T> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/entity/asgard.png");

    public AsgardRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.35F;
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
        Matrix4f m = pose.last().pose();

        // Short, thin legs.
        box(consumer, m, -0.20F, 0.0F, -0.12F, -0.03F, 0.42F, 0.12F, light, 132, 138, 148);
        box(consumer, m, 0.03F, 0.0F, -0.12F, 0.20F, 0.42F, 0.12F, light, 132, 138, 148);
        box(consumer, m, -0.22F, 0.0F, -0.16F, -0.01F, 0.14F, 0.16F, light, 96, 102, 114);
        box(consumer, m, 0.01F, 0.0F, -0.16F, 0.22F, 0.14F, 0.16F, light, 96, 102, 114);
        // Small narrow torso with a light grey tunic and belt.
        box(consumer, m, -0.24F, 0.40F, -0.15F, 0.24F, 0.82F, 0.15F, light, 198, 200, 204);
        box(consumer, m, -0.26F, 0.44F, -0.17F, 0.26F, 0.54F, 0.17F, light, 120, 126, 138);
        box(consumer, m, -0.10F, 0.58F, 0.15F, 0.10F, 0.72F, 0.19F, light, 152, 158, 168);
        // Thin arms hanging at the sides.
        box(consumer, m, -0.38F, 0.46F, -0.09F, -0.24F, 0.82F, 0.09F, light, 184, 188, 194);
        box(consumer, m, 0.24F, 0.46F, -0.09F, 0.38F, 0.82F, 0.09F, light, 184, 188, 194);
        // Thin neck.
        box(consumer, m, -0.07F, 0.82F, -0.07F, 0.07F, 0.96F, 0.07F, light, 208, 206, 198);
        // Large pale head, slightly wider at the top.
        box(consumer, m, -0.26F, 0.94F, -0.24F, 0.26F, 1.36F, 0.24F, light, 226, 224, 216);
        box(consumer, m, -0.28F, 1.10F, -0.26F, 0.28F, 1.36F, 0.26F, light, 232, 230, 222);
        // Big dark almond eyes.
        box(consumer, m, -0.22F, 1.12F, 0.24F, -0.07F, 1.26F, 0.28F, light, 18, 20, 30);
        box(consumer, m, 0.07F, 1.12F, 0.24F, 0.22F, 1.26F, 0.28F, light, 18, 20, 30);
        box(consumer, m, -0.19F, 1.20F, 0.28F, -0.10F, 1.25F, 0.30F, light, 180, 226, 240);
        box(consumer, m, 0.10F, 1.20F, 0.28F, 0.19F, 1.25F, 0.30F, light, 180, 226, 240);
        // Small nose, thin mouth and heavy brow.
        box(consumer, m, -0.03F, 1.04F, 0.24F, 0.03F, 1.12F, 0.27F, light, 196, 194, 186);
        box(consumer, m, -0.08F, 0.99F, 0.24F, 0.08F, 1.02F, 0.27F, light, 138, 136, 132);
        box(consumer, m, -0.22F, 1.28F, 0.24F, 0.22F, 1.32F, 0.27F, light, 200, 198, 190);
        // Pale hair around the back and sides.
        box(consumer, m, -0.27F, 1.24F, -0.27F, 0.27F, 1.40F, 0.10F, light, 240, 240, 238);
        box(consumer, m, -0.29F, 1.06F, -0.28F, -0.22F, 1.30F, -0.10F, light, 232, 232, 230);
        box(consumer, m, 0.22F, 1.06F, -0.28F, 0.29F, 1.30F, -0.10F, light, 232, 232, 230);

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
