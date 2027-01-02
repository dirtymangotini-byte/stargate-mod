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
 * Pale grey-green face, dark organic armour, white hair and an outstretched right hand
 * with the feeding slit on the palm.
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
        Matrix4f m = pose.last().pose();

        // Legs, dark boots and layered armour.
        box(consumer, m, -0.28F, 0.0F, -0.16F, -0.04F, 0.78F, 0.16F, light, 62, 66, 56);
        box(consumer, m, 0.04F, 0.0F, -0.16F, 0.28F, 0.78F, 0.16F, light, 62, 66, 56);
        box(consumer, m, -0.31F, 0.0F, -0.21F, -0.01F, 0.26F, 0.21F, light, 38, 42, 36);
        box(consumer, m, 0.01F, 0.0F, -0.21F, 0.31F, 0.26F, 0.21F, light, 38, 42, 36);
        // Narrow waist and ribbed torso armour with green markings.
        box(consumer, m, -0.32F, 0.78F, -0.20F, 0.32F, 1.46F, 0.20F, light, 52, 62, 50);
        box(consumer, m, -0.34F, 1.06F, 0.20F, 0.34F, 1.32F, 0.25F, light, 74, 112, 80);
        for (int i = -1; i <= 1; i++) {
            box(consumer, m, i * 0.14F - 0.03F, 0.88F, 0.20F, i * 0.14F + 0.03F, 1.20F, 0.24F, light, 44, 54, 44);
        }
        box(consumer, m, -0.38F, 1.40F, -0.23F, 0.38F, 1.54F, 0.23F, light, 44, 52, 42);
        // Tight armoured left arm and shoulder.
        box(consumer, m, -0.58F, 0.78F, -0.14F, -0.36F, 1.44F, 0.14F, light, 86, 100, 82);
        box(consumer, m, -0.64F, 1.30F, -0.19F, -0.34F, 1.52F, 0.19F, light, 42, 50, 40);
        // Right arm reaches forward with the feeding hand open.
        box(consumer, m, 0.36F, 1.14F, -0.02F, 0.56F, 1.42F, 0.18F, light, 86, 100, 82);
        box(consumer, m, 0.42F, 1.10F, 0.18F, 0.62F, 1.30F, 0.36F, light, 96, 110, 90);
        // Pale feeding hand: palm forward, fingers spread and the dark feeding slit.
        box(consumer, m, 0.36F, 1.02F, 0.36F, 0.68F, 1.34F, 0.46F, light, 198, 204, 184);
        box(consumer, m, 0.38F, 1.34F, 0.38F, 0.44F, 1.62F, 0.44F, light, 190, 196, 176);
        box(consumer, m, 0.47F, 1.34F, 0.38F, 0.53F, 1.66F, 0.44F, light, 190, 196, 176);
        box(consumer, m, 0.56F, 1.34F, 0.38F, 0.62F, 1.62F, 0.44F, light, 190, 196, 176);
        box(consumer, m, 0.34F, 1.18F, 0.38F, 0.38F, 1.34F, 0.44F, light, 190, 196, 176);
        // Feeding slit in the palm.
        box(consumer, m, 0.48F, 1.10F, 0.455F, 0.56F, 1.26F, 0.475F, light, 96, 30, 42);
        if (queen) {
            // Long white hair down the back and tall gold crown spikes.
            box(consumer, m, -0.34F, 1.10F, -0.32F, 0.34F, 2.06F, -0.22F, light, 232, 234, 228);
            box(consumer, m, -0.30F, 1.02F, -0.30F, -0.22F, 1.60F, -0.20F, light, 220, 222, 216);
            box(consumer, m, 0.22F, 1.02F, -0.30F, 0.30F, 1.60F, -0.20F, light, 220, 222, 216);
            box(consumer, m, -0.05F, 2.06F, -0.10F, 0.05F, 2.38F, 0.02F, light, 214, 190, 104);
            box(consumer, m, -0.24F, 2.02F, -0.10F, -0.15F, 2.24F, 0.02F, light, 214, 190, 104);
            box(consumer, m, 0.15F, 2.02F, -0.10F, 0.24F, 2.24F, 0.02F, light, 214, 190, 104);
        }
        // Head: pale narrow face, high cheekbones and white hair.
        box(consumer, m, -0.23F, 1.44F, -0.22F, 0.23F, 1.96F, 0.22F, light, 212, 220, 198);
        box(consumer, m, -0.25F, 1.80F, -0.26F, 0.25F, 2.04F, 0.12F, light, 236, 238, 232);
        // Dark brow ridges and glowing slit eyes.
        box(consumer, m, -0.20F, 1.72F, 0.22F, -0.05F, 1.76F, 0.25F, light, 118, 132, 112);
        box(consumer, m, 0.05F, 1.72F, 0.22F, 0.20F, 1.76F, 0.25F, light, 118, 132, 112);
        box(consumer, m, -0.18F, 1.64F, 0.22F, -0.06F, 1.71F, 0.26F, light, 198, 238, 120);
        box(consumer, m, 0.06F, 1.64F, 0.22F, 0.18F, 1.71F, 0.26F, light, 198, 238, 120);
        // Thin mouth with small teeth.
        box(consumer, m, -0.10F, 1.50F, 0.22F, 0.10F, 1.53F, 0.25F, light, 96, 82, 82);
        box(consumer, m, -0.08F, 1.53F, 0.22F, -0.04F, 1.57F, 0.25F, light, 228, 224, 204);
        box(consumer, m, 0.04F, 1.53F, 0.22F, 0.08F, 1.57F, 0.25F, light, 228, 224, 204);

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
