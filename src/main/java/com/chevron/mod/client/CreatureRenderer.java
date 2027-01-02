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
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

/**
 * Original flat-shaded renderer for the v0.25.0 creatures: desert pack beast,
 * sand lizard, Pyramid Warden and arena boss. Each kind has its own silhouette.
 */
public final class CreatureRenderer<T extends LivingEntity> extends EntityRenderer<T> {
    private final ResourceLocation texture;
    private final String kind;

    public CreatureRenderer(EntityRendererProvider.Context context, String kind) {
        super(context);
        this.kind = kind;
        this.texture = ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/entity/" + kind + ".png");
        this.shadowRadius = switch (kind) {
            case "pack_beast" -> 0.7F;
            case "sand_lizard" -> 0.25F;
            default -> 0.6F;
        };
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
        switch (kind) {
            case "pack_beast" -> packBeast(pose, consumer, light);
            case "sand_lizard" -> sandLizard(pose, consumer, light);
            case "pyramid_warden" -> warden(pose, consumer, light);
            case "arena_boss" -> arenaBoss(pose, consumer, light);
            default -> {
            }
        }
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    /** Sandy pack animal with four legs, a long neck, a load pack and a striped saddle blanket. */
    private static void packBeast(PoseStack pose, VertexConsumer c, int light) {
        Matrix4f m = pose.last().pose();
        // Body.
        box(c, m, -0.55F, 0.75F, -1.05F, 0.55F, 1.45F, 1.05F, light, 196, 158, 104);
        // Hump and pack.
        box(c, m, -0.44F, 1.45F, -0.55F, 0.44F, 1.85F, 0.35F, light, 168, 128, 78);
        box(c, m, -0.50F, 1.40F, -0.35F, 0.50F, 1.62F, 0.30F, light, 126, 58, 44);
        box(c, m, -0.42F, 1.20F, 0.35F, 0.42F, 1.48F, 0.95F, light, 58, 92, 128);
        // Legs.
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                float x = sx * 0.36F;
                float z = sz * 0.62F;
                box(c, m, x - 0.14F, 0.0F, z - 0.14F, x + 0.14F, 0.80F, z + 0.14F, light, 176, 138, 86);
                box(c, m, x - 0.17F, 0.0F, z - 0.17F, x + 0.17F, 0.12F, z + 0.17F, light, 82, 64, 48);
            }
        }
        // Long neck and head.
        box(c, m, -0.18F, 1.20F, 0.85F, 0.18F, 2.05F, 1.22F, light, 190, 152, 98);
        box(c, m, -0.26F, 1.90F, 1.10F, 0.26F, 2.28F, 1.62F, light, 204, 166, 110);
        box(c, m, -0.15F, 1.96F, 1.62F, 0.15F, 2.14F, 1.80F, light, 148, 106, 78);
        box(c, m, -0.22F, 2.28F, 1.16F, -0.10F, 2.50F, 1.26F, light, 160, 122, 82);
        box(c, m, 0.10F, 2.28F, 1.16F, 0.22F, 2.50F, 1.26F, light, 160, 122, 82);
        // Eyes.
        box(c, m, -0.28F, 2.12F, 1.44F, -0.20F, 2.20F, 1.50F, light, 20, 16, 14);
        box(c, m, 0.20F, 2.12F, 1.44F, 0.28F, 2.20F, 1.50F, light, 20, 16, 14);
        // Tail.
        box(c, m, -0.08F, 1.05F, -1.38F, 0.08F, 1.22F, -1.05F, light, 168, 128, 78);
        box(c, m, -0.06F, 0.92F, -1.62F, 0.06F, 1.05F, -1.38F, light, 112, 78, 56);
    }

    /** Small low lizard with a long tail, four splayed legs and a crest. */
    private static void sandLizard(PoseStack pose, VertexConsumer c, int light) {
        Matrix4f m = pose.last().pose();
        // Body.
        box(c, m, -0.20F, 0.14F, -0.55F, 0.20F, 0.42F, 0.55F, light, 198, 146, 68);
        // Back stripe and crest.
        box(c, m, -0.12F, 0.40F, -0.45F, 0.12F, 0.46F, 0.42F, light, 142, 86, 42);
        for (int i = 0; i < 4; i++) {
            float z = -0.40F + i * 0.22F;
            box(c, m, -0.04F, 0.44F, z, 0.04F, 0.58F, z + 0.08F, light, 220, 112, 52);
        }
        // Head.
        box(c, m, -0.18F, 0.18F, 0.55F, 0.18F, 0.40F, 0.88F, light, 204, 152, 74);
        box(c, m, -0.14F, 0.20F, 0.88F, 0.14F, 0.32F, 0.99F, light, 164, 108, 58);
        // Eyes.
        box(c, m, -0.22F, 0.30F, 0.66F, -0.16F, 0.38F, 0.74F, light, 22, 18, 12);
        box(c, m, 0.16F, 0.30F, 0.66F, 0.22F, 0.38F, 0.74F, light, 22, 18, 12);
        // Legs.
        for (int sx = -1; sx <= 1; sx += 2) {
            box(c, m, sx * 0.18F, 0.02F, 0.28F, sx * 0.42F, 0.20F, 0.38F, light, 178, 124, 60);
            box(c, m, sx * 0.18F, 0.02F, -0.38F, sx * 0.42F, 0.20F, -0.28F, light, 178, 124, 60);
            box(c, m, sx * 0.36F, 0.0F, 0.26F, sx * 0.46F, 0.08F, 0.42F, light, 120, 80, 44);
            box(c, m, sx * 0.36F, 0.0F, -0.42F, sx * 0.46F, 0.08F, -0.26F, light, 120, 80, 44);
        }
        // Tail.
        box(c, m, -0.10F, 0.16F, -0.82F, 0.10F, 0.32F, -0.55F, light, 186, 132, 62);
        box(c, m, -0.06F, 0.18F, -1.08F, 0.06F, 0.28F, -0.82F, light, 160, 104, 54);
        box(c, m, -0.04F, 0.19F, -1.28F, 0.04F, 0.25F, -1.08F, light, 132, 84, 46);
    }

    /** Tall sand-and-gold tomb guardian with a crown, broad shoulders and a staff. */
    private static void warden(PoseStack pose, VertexConsumer c, int light) {
        Matrix4f m = pose.last().pose();
        // Legs.
        box(c, m, -0.30F, 0.0F, -0.18F, -0.05F, 0.95F, 0.18F, light, 160, 118, 66);
        box(c, m, 0.05F, 0.0F, -0.18F, 0.30F, 0.95F, 0.18F, light, 160, 118, 66);
        box(c, m, -0.32F, 0.0F, -0.22F, -0.03F, 0.16F, 0.22F, light, 92, 68, 40);
        box(c, m, 0.03F, 0.0F, -0.22F, 0.32F, 0.16F, 0.22F, light, 92, 68, 40);
        // Body and gold collar.
        box(c, m, -0.44F, 0.90F, -0.25F, 0.44F, 1.75F, 0.25F, light, 214, 168, 82);
        box(c, m, -0.58F, 1.62F, -0.20F, 0.58F, 1.84F, 0.20F, light, 238, 192, 74);
        box(c, m, -0.16F, 1.05F, 0.25F, 0.16F, 1.60F, 0.30F, light, 86, 122, 142);
        // Arms and staff.
        box(c, m, -0.72F, 0.98F, -0.14F, -0.44F, 1.70F, 0.14F, light, 198, 148, 70);
        box(c, m, 0.44F, 0.98F, -0.14F, 0.72F, 1.70F, 0.14F, light, 198, 148, 70);
        box(c, m, 0.78F, 0.0F, 0.10F, 0.90F, 2.65F, 0.22F, light, 98, 66, 36);
        box(c, m, 0.68F, 2.55F, 0.0F, 1.00F, 2.85F, 0.32F, light, 246, 206, 86);
        // Head.
        box(c, m, -0.32F, 1.80F, -0.28F, 0.32F, 2.36F, 0.28F, light, 232, 188, 102);
        box(c, m, -0.36F, 2.20F, -0.32F, 0.36F, 2.42F, 0.32F, light, 224, 174, 64);
        box(c, m, -0.12F, 2.42F, 0.12F, 0.12F, 2.72F, 0.30F, light, 246, 206, 86);
        // Eyes and dark brow.
        box(c, m, -0.24F, 2.06F, 0.28F, -0.08F, 2.16F, 0.32F, light, 22, 16, 12);
        box(c, m, 0.08F, 2.06F, 0.28F, 0.24F, 2.16F, 0.32F, light, 22, 16, 12);
        box(c, m, -0.28F, 2.16F, 0.28F, 0.28F, 2.20F, 0.32F, light, 118, 82, 44);
        box(c, m, -0.10F, 1.90F, 0.28F, 0.10F, 1.96F, 0.31F, light, 84, 52, 34);
    }

    /** Big arena champion in black and gold armour with horned shoulders and a red crest. */
    private static void arenaBoss(PoseStack pose, VertexConsumer c, int light) {
        Matrix4f m = pose.last().pose();
        pose.scale(1.08F, 1.08F, 1.08F);
        m = pose.last().pose();
        // Legs.
        box(c, m, -0.34F, 0.0F, -0.20F, -0.04F, 1.0F, 0.20F, light, 58, 44, 42);
        box(c, m, 0.04F, 0.0F, -0.20F, 0.34F, 1.0F, 0.20F, light, 58, 44, 42);
        box(c, m, -0.38F, 0.0F, -0.26F, -0.02F, 0.18F, 0.26F, light, 172, 128, 58);
        box(c, m, 0.02F, 0.0F, -0.26F, 0.38F, 0.18F, 0.26F, light, 172, 128, 58);
        // Armour torso.
        box(c, m, -0.52F, 0.92F, -0.30F, 0.52F, 1.82F, 0.30F, light, 76, 54, 50);
        box(c, m, -0.36F, 1.10F, 0.30F, 0.36F, 1.70F, 0.35F, light, 188, 142, 58);
        box(c, m, -0.18F, 1.24F, 0.35F, 0.18F, 1.48F, 0.39F, light, 196, 48, 36);
        // Horned shoulders.
        box(c, m, -0.92F, 1.72F, -0.26F, -0.42F, 1.96F, 0.26F, light, 190, 144, 60);
        box(c, m, 0.42F, 1.72F, -0.26F, 0.92F, 1.96F, 0.26F, light, 190, 144, 60);
        box(c, m, -1.02F, 1.94F, -0.12F, -0.84F, 2.28F, 0.12F, light, 222, 206, 174);
        box(c, m, 0.84F, 1.94F, -0.12F, 1.02F, 2.28F, 0.12F, light, 222, 206, 174);
        // Arms.
        box(c, m, -0.96F, 0.96F, -0.16F, -0.64F, 1.76F, 0.16F, light, 66, 48, 46);
        box(c, m, 0.64F, 0.96F, -0.16F, 0.96F, 1.76F, 0.16F, light, 66, 48, 46);
        box(c, m, 0.70F, 0.24F, 0.02F, 0.90F, 1.02F, 0.22F, light, 150, 112, 54);
        // Head with red crest.
        box(c, m, -0.36F, 1.84F, -0.30F, 0.36F, 2.42F, 0.30F, light, 212, 168, 110);
        box(c, m, -0.06F, 2.42F, -0.22F, 0.06F, 2.82F, 0.26F, light, 190, 46, 36);
        box(c, m, -0.40F, 2.26F, -0.30F, 0.40F, 2.44F, 0.30F, light, 184, 138, 56);
        // Eyes.
        box(c, m, -0.26F, 2.10F, 0.30F, -0.08F, 2.20F, 0.34F, light, 238, 202, 72);
        box(c, m, 0.08F, 2.10F, 0.30F, 0.26F, 2.20F, 0.34F, light, 238, 202, 72);
        box(c, m, -0.12F, 1.94F, 0.30F, 0.12F, 2.00F, 0.33F, light, 70, 42, 34);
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
