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
 * Original flat-shaded humanoid model for Jaffa, First Primes, System Lords and the Tok'ra.
 * Every type has its own silhouette and props: Jaffa armour, gold forehead tattoo and staff
 * weapon, a gold-armoured First Prime, a robed System Lord and a plain Tok'ra tunic.
 * No villager base and no golem shapes.
 */
public final class GoauldHumanoidRenderer<T extends PathfinderMob> extends EntityRenderer<T> {
    private final ResourceLocation texture;
    private final String type;

    public GoauldHumanoidRenderer(EntityRendererProvider.Context context, String textureName) {
        super(context);
        this.texture = ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/entity/" + textureName + ".png");
        this.type = textureName;
        this.shadowRadius = 0.5F;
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

        boolean firstPrime = "first_prime".equals(type);
        boolean systemLord = "system_lord".equals(type);
        boolean tokra = "tok_ra".equals(type);
        float scale = firstPrime ? 1.05F : systemLord ? 1.10F : 1.0F;
        pose.scale(scale, scale, scale);
        m = pose.last().pose();

        if (systemLord) {
            // Long dark robe with red and gold trim, high collar and crown.
            box(consumer, m, -0.40F, 0.0F, -0.26F, 0.40F, 1.32F, 0.26F, light, 74, 32, 36);
            box(consumer, m, -0.44F, 0.0F, -0.28F, 0.44F, 0.22F, 0.28F, light, 46, 22, 26);
            box(consumer, m, -0.14F, 0.22F, 0.26F, 0.14F, 1.24F, 0.30F, light, 126, 44, 44);
            box(consumer, m, -0.16F, 0.96F, 0.26F, 0.16F, 1.06F, 0.31F, light, 220, 176, 86);
            box(consumer, m, -0.16F, 0.22F, 0.26F, 0.16F, 0.32F, 0.31F, light, 220, 176, 86);
            // Wide gold shoulders.
            box(consumer, m, -0.66F, 1.24F, -0.22F, 0.66F, 1.44F, 0.22F, light, 220, 176, 86);
            box(consumer, m, -0.62F, 0.80F, -0.18F, -0.40F, 1.28F, 0.18F, light, 84, 34, 38);
            box(consumer, m, 0.40F, 0.80F, -0.18F, 0.62F, 1.28F, 0.18F, light, 84, 34, 38);
            // Gold wrist bands.
            box(consumer, m, -0.60F, 0.78F, -0.19F, -0.40F, 0.90F, 0.19F, light, 230, 190, 96);
            box(consumer, m, 0.40F, 0.78F, -0.19F, 0.60F, 0.90F, 0.19F, light, 230, 190, 96);
            // Head, dark hair and gold crown with tall centre spike.
            box(consumer, m, -0.22F, 1.40F, -0.22F, 0.22F, 1.86F, 0.22F, light, 226, 182, 146);
            box(consumer, m, -0.24F, 1.72F, -0.25F, 0.24F, 1.90F, 0.16F, light, 42, 32, 30);
            box(consumer, m, -0.26F, 1.86F, -0.26F, 0.26F, 1.98F, 0.26F, light, 232, 194, 96);
            box(consumer, m, -0.06F, 1.98F, -0.08F, 0.06F, 2.26F, 0.06F, light, 240, 204, 110);
            box(consumer, m, -0.22F, 1.94F, 0.10F, -0.16F, 2.10F, 0.16F, light, 240, 204, 110);
            box(consumer, m, 0.16F, 1.94F, 0.10F, 0.22F, 2.10F, 0.16F, light, 240, 204, 110);
            // Glowing gold eyes.
            box(consumer, m, -0.13F, 1.62F, 0.22F, -0.04F, 1.67F, 0.25F, light, 255, 242, 190);
            box(consumer, m, 0.04F, 1.62F, 0.22F, 0.13F, 1.67F, 0.25F, light, 255, 242, 190);
            // Long dark staff at the side.
            box(consumer, m, 0.64F, 0.10F, 0.14F, 0.72F, 2.10F, 0.22F, light, 56, 36, 34);
            box(consumer, m, 0.58F, 2.04F, 0.10F, 0.78F, 2.28F, 0.28F, light, 232, 194, 96);
            pose.popPose();
            super.render(entity, yaw, partialTick, pose, buffers, light);
            return;
        }

        // Boots and legs.
        box(consumer, m, -0.30F, 0.0F, -0.20F, -0.02F, 0.26F, 0.22F, light, 64, 50, 40);
        box(consumer, m, 0.02F, 0.0F, -0.20F, 0.30F, 0.26F, 0.22F, light, 64, 50, 40);
        if (tokra) {
            box(consumer, m, -0.26F, 0.24F, -0.15F, -0.04F, 0.86F, 0.15F, light, 172, 146, 104);
            box(consumer, m, 0.04F, 0.24F, -0.15F, 0.26F, 0.86F, 0.15F, light, 172, 146, 104);
            // Plain tan tunic with rope belt and no armour.
            box(consumer, m, -0.32F, 0.84F, -0.19F, 0.32F, 1.44F, 0.19F, light, 186, 158, 112);
            box(consumer, m, -0.34F, 0.90F, -0.21F, 0.34F, 0.98F, 0.21F, light, 110, 82, 52);
            box(consumer, m, -0.52F, 0.88F, -0.13F, -0.32F, 1.38F, 0.13F, light, 196, 168, 122);
            box(consumer, m, 0.32F, 0.88F, -0.13F, 0.52F, 1.38F, 0.13F, light, 196, 168, 122);
            // Shorter brown hair and a head without a tattoo.
            box(consumer, m, -0.22F, 1.44F, -0.22F, 0.22F, 1.92F, 0.22F, light, 222, 178, 142);
            box(consumer, m, -0.24F, 1.78F, -0.25F, 0.24F, 1.96F, 0.10F, light, 96, 68, 46);
            box(consumer, m, -0.14F, 1.66F, 0.22F, -0.05F, 1.72F, 0.25F, light, 44, 40, 38);
            box(consumer, m, 0.05F, 1.66F, 0.22F, 0.14F, 1.72F, 0.25F, light, 44, 40, 38);
            pose.popPose();
            super.render(entity, yaw, partialTick, pose, buffers, light);
            return;
        }

        // Goa'uld armour colours: Jaffa leather-brown, First Prime black and gold.
        int armourR = firstPrime ? 42 : 108;
        int armourG = firstPrime ? 40 : 72;
        int armourB = firstPrime ? 48 : 48;
        int trimR = 230;
        int trimG = firstPrime ? 190 : 168;
        int trimB = firstPrime ? 96 : 78;

        box(consumer, m, -0.26F, 0.24F, -0.15F, -0.04F, 0.82F, 0.15F, light, 82, 70, 58);
        box(consumer, m, 0.04F, 0.24F, -0.15F, 0.26F, 0.82F, 0.15F, light, 82, 70, 58);
        // Armoured torso with a raised chest plate and gold Jaffa emblem.
        box(consumer, m, -0.36F, 0.80F, -0.21F, 0.36F, 1.46F, 0.21F, light, armourR, armourG, armourB);
        box(consumer, m, -0.30F, 0.94F, 0.21F, 0.30F, 1.38F, 0.26F, light, armourR + 26, armourG + 24, armourB + 20);
        box(consumer, m, -0.14F, 1.04F, 0.26F, 0.14F, 1.34F, 0.30F, light, trimR, trimG, trimB);
        // Arms with bracers.
        box(consumer, m, -0.58F, 0.80F, -0.15F, -0.36F, 1.42F, 0.15F, light, 124, 92, 66);
        box(consumer, m, 0.36F, 0.80F, -0.15F, 0.58F, 1.42F, 0.15F, light, 124, 92, 66);
        box(consumer, m, -0.59F, 0.80F, -0.16F, -0.37F, 0.98F, 0.16F, light, trimR, trimG, trimB);
        box(consumer, m, 0.37F, 0.80F, -0.16F, 0.59F, 0.98F, 0.16F, light, trimR, trimG, trimB);
        // Layered shoulder guards.
        box(consumer, m, -0.66F, 1.26F, -0.20F, -0.32F, 1.50F, 0.20F, light, trimR, trimG, trimB);
        box(consumer, m, 0.32F, 1.26F, -0.20F, 0.66F, 1.50F, 0.20F, light, trimR, trimG, trimB);
        if (firstPrime) {
            // Gold crest across the brow and a gold collar plate.
            box(consumer, m, -0.30F, 1.38F, -0.24F, 0.30F, 1.50F, 0.24F, light, 240, 200, 100);
            box(consumer, m, -0.20F, 1.86F, 0.02F, 0.20F, 1.98F, 0.16F, light, 240, 200, 100);
        }
        // Head with jaw, dark hair at the back and the gold Jaffa forehead tattoo.
        box(consumer, m, -0.23F, 1.44F, -0.23F, 0.23F, 1.94F, 0.23F, light, 226, 180, 140);
        box(consumer, m, -0.25F, 1.74F, -0.26F, 0.25F, 1.96F, 0.10F, light, 52, 40, 32);
        // Gold tattoo: a raised gold glyph on the forehead.
        box(consumer, m, -0.07F, 1.78F, 0.23F, 0.07F, 1.87F, 0.265F, light, 255, 204, 64);
        box(consumer, m, -0.02F, 1.84F, 0.235F, 0.02F, 1.93F, 0.275F, light, 255, 214, 84);
        // Eyes and brow.
        box(consumer, m, -0.15F, 1.64F, 0.23F, -0.05F, 1.70F, 0.26F, light, 34, 28, 26);
        box(consumer, m, 0.05F, 1.64F, 0.23F, 0.15F, 1.70F, 0.26F, light, 34, 28, 26);
        box(consumer, m, -0.18F, 1.70F, 0.23F, 0.18F, 1.73F, 0.25F, light, 80, 54, 40);
        // Staff weapon held upright in the right hand: dark shaft, gold claws and glowing head.
        box(consumer, m, 0.60F, 0.02F, 0.20F, 0.66F, 2.16F, 0.26F, light, 66, 50, 38);
        box(consumer, m, 0.56F, 2.10F, 0.17F, 0.70F, 2.26F, 0.29F, light, 232, 188, 96);
        box(consumer, m, 0.58F, 2.26F, 0.18F, 0.68F, 2.46F, 0.28F, light, 244, 196, 96);
        box(consumer, m, 0.61F, 2.34F, 0.28F, 0.65F, 2.44F, 0.31F, light, 255, 236, 150);
        box(consumer, m, 0.42F, 1.20F, 0.12F, 0.60F, 1.34F, 0.30F, light, 226, 180, 140);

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
