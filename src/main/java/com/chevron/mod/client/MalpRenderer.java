package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.entity.MalpEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Original flat-shaded box renderer for the MALP rover. No external model is used.
 */
public final class MalpRenderer extends EntityRenderer<MalpEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/entity/malp.png");

    public MalpRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.75F;
    }

    @Override
    public ResourceLocation getTextureLocation(MalpEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(MalpEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        Matrix4f matrix = pose.last().pose();

        // Chassis.
        box(consumer, matrix, -0.66F, 0.30F, -0.85F, 0.66F, 0.78F, 0.85F, light, 255, 255, 255);
        // Raised sensor deck at the front.
        box(consumer, matrix, -0.42F, 0.78F, -0.78F, 0.42F, 1.00F, -0.30F, light, 255, 245, 210);
        // Camera mast and eye.
        box(consumer, matrix, -0.10F, 1.00F, -0.66F, 0.10F, 1.34F, -0.46F, light, 235, 235, 235);
        box(consumer, matrix, -0.17F, 1.34F, -0.72F, 0.17F, 1.56F, -0.50F, light, 255, 190, 90);
        // Antenna.
        box(consumer, matrix, 0.40F, 0.78F, -0.62F, 0.46F, 1.55F, -0.56F, light, 210, 210, 210);

        // Six wheels.
        for (float z : new float[]{-0.65F, -0.15F, 0.35F}) {
            wheel(consumer, matrix, -0.86F, 0.34F, z, z + 0.34F, light);
            wheel(consumer, matrix, 0.52F, 0.86F, z, z + 0.34F, light);
        }
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    private static void wheel(VertexConsumer consumer, Matrix4f matrix, float x0, float x1, float z0, float z1, int light) {
        box(consumer, matrix, x0, 0.0F, z0, x1, 0.40F, z1, light, 60, 62, 68);
    }

    private static void box(VertexConsumer consumer, Matrix4f matrix,
                            float x0, float y0, float z0, float x1, float y1, float z1,
                            int light, int r, int g, int b) {
        // Down, up, north, south, west, east.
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
        // Flat-shaded: one texture patch per face, tinted per box.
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
