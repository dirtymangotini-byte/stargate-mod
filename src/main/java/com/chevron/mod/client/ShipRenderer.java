package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.entity.ShipEntity;
import com.chevron.mod.entity.ShipKind;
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
 * Original flat-shaded renderer for the Death Glider, Al'kesh and Ha'tak.
 */
public final class ShipRenderer extends EntityRenderer<ShipEntity> {
    public ShipRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.2F;
    }

    @Override
    public ResourceLocation getTextureLocation(ShipEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID,
                "textures/entity/" + entity.getKind().texture() + ".png");
    }

    @Override
    public void render(ShipEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        ShipKind kind = entity.getKind();
        if (entity.isCloaked()) {
            // Cloak: hide the hull and draw only a faint energy shimmer.
            pose.pushPose();
            pose.translate(0.0, 0.25, 0.0);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
            VertexConsumer cloakConsumer = buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity)));
            float csx = kind.width() * 0.58F + 0.5F;
            float csy = kind.height() * 0.55F + 0.4F;
            shieldBox(cloakConsumer, pose.last().pose(), -csx, -0.25F, -csx, csx, csy, csx, 90, 170, 255, 60, light);
            shieldBox(cloakConsumer, pose.last().pose(), -csx * 1.25F, -0.15F, -csx * 1.25F, csx * 1.25F,
                    csy * 1.2F, csx * 1.25F, 140, 210, 255, 28, light);
            pose.popPose();
            return;
        }
        float bob = (float) Math.sin((entity.tickCount + partialTick) * 0.12) * 0.04F;
        pose.pushPose();
        pose.translate(0.0, 0.25 + bob, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity)));
        Matrix4f matrix = pose.last().pose();
        switch (kind) {
            case DEATH_GLIDER -> drawGlider(consumer, matrix, light);
            case ALKESH -> drawAlkesh(consumer, matrix, light);
            case HAATAK -> drawHatak(consumer, matrix, light);
            case PUDDLE_JUMPER -> drawPuddleJumper(consumer, matrix, light);
            case WRAITH_DART -> drawWraithDart(consumer, matrix, light);
            case HIVE_SHIP -> drawHiveShip(consumer, matrix, light);
            case DAEDALUS -> drawDaedalus(consumer, matrix, light);
        }
        // Shield bubble: flashes around the ship for a short time after a shield hit.
        if (entity.getShield() > 0.0F && entity.getShieldFlash() > 0 && entity.getMaxShield() > 0.0F) {
            float ratio = Math.min(1.0F, entity.getShield() / entity.getMaxShield());
            VertexConsumer shieldConsumer = buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity)));
            float sx = kind.width() * 0.62F + 0.8F;
            float sy = kind.height() * 0.60F + 0.5F;
            int alpha = 50 + (int) (ratio * 60.0F);
            shieldBox(shieldConsumer, matrix, -sx, -0.35F, -sx, sx, sy + 0.35F, sx, 130, 218, 255, alpha, light);
            shieldBox(shieldConsumer, matrix, -sx * 0.94F, -0.25F, -sx * 0.94F, sx * 0.94F, sy + 0.25F, sx * 0.94F, 190, 242, 255, alpha, light);
        }
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    private static void shieldBox(VertexConsumer c, Matrix4f m,
                                  float x0, float y0, float z0, float x1, float y1, float z1,
                                  int r, int g, int b, int a, int light) {
        quadA(c, m, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b, a, light, 0.25F, 0.25F);
        quadA(c, m, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, r, g, b, a, light, 0.75F, 0.25F);
        quadA(c, m, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, r, g, b, a, light, 0.25F, 0.0F);
        quadA(c, m, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b, a, light, 0.25F, 0.5F);
        quadA(c, m, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, b, a, light, 0.0F, 0.25F);
        quadA(c, m, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, r, g, b, a, light, 0.5F, 0.25F);
    }

    private static void quadA(VertexConsumer c, Matrix4f m,
                              float ax, float ay, float az, float bx, float by, float bz,
                              float cx, float cy, float cz, float dx, float dy, float dz,
                              int r, int g, int b, int a, int light, float u, float v) {
        vertexA(c, m, ax, ay, az, u, v + 0.25F, r, g, b, a, light);
        vertexA(c, m, bx, by, bz, u + 0.25F, v + 0.25F, r, g, b, a, light);
        vertexA(c, m, cx, cy, cz, u + 0.25F, v, r, g, b, a, light);
        vertexA(c, m, dx, dy, dz, u, v, r, g, b, a, light);
    }

    private static void vertexA(VertexConsumer c, Matrix4f m, float x, float y, float z,
                                float u, float v, int r, int g, int b, int a, int light) {
        c.addVertex(m, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    private static void drawGlider(VertexConsumer c, Matrix4f m, int light) {
        // Fuselage and nose.
        box(c, m, -0.42F, 0.15F, -1.25F, 0.42F, 0.68F, 1.10F, light, 150, 118, 70);
        box(c, m, -0.22F, 0.28F, -1.55F, 0.22F, 0.58F, -1.20F, light, 96, 76, 48);
        // Cockpit canopy.
        box(c, m, -0.24F, 0.68F, -0.75F, 0.24F, 0.96F, 0.05F, light, 60, 190, 200);
        // Swept wings.
        box(c, m, -1.45F, 0.34F, -0.15F, -0.42F, 0.46F, 0.85F, light, 120, 92, 54);
        box(c, m, 0.42F, 0.34F, -0.15F, 1.45F, 0.46F, 0.85F, light, 120, 92, 54);
        box(c, m, -1.72F, 0.40F, 0.30F, -1.42F, 0.50F, 0.62F, light, 224, 176, 86);
        box(c, m, 1.42F, 0.40F, 0.30F, 1.72F, 0.50F, 0.62F, light, 224, 176, 86);
        // Twin engines.
        box(c, m, -0.82F, 0.20F, 0.45F, -0.46F, 0.60F, 1.15F, light, 76, 68, 60);
        box(c, m, 0.46F, 0.20F, 0.45F, 0.82F, 0.60F, 1.15F, light, 76, 68, 60);
        box(c, m, -0.78F, 0.30F, 1.15F, -0.50F, 0.52F, 1.25F, light, 255, 170, 70);
        box(c, m, 0.50F, 0.30F, 1.15F, 0.78F, 0.52F, 1.25F, light, 255, 170, 70);
        // Tail fin.
        box(c, m, -0.08F, 0.68F, 0.75F, 0.08F, 1.18F, 1.12F, light, 130, 100, 60);
    }

    private static void drawAlkesh(VertexConsumer c, Matrix4f m, int light) {
        // Main hull and wide mid section.
        box(c, m, -1.05F, 0.25F, -2.05F, 1.05F, 1.05F, 1.95F, light, 112, 92, 68);
        box(c, m, -1.95F, 0.38F, -0.75F, 1.95F, 0.88F, 1.15F, light, 94, 78, 58);
        // Cockpit.
        box(c, m, -0.48F, 1.05F, -1.55F, 0.48F, 1.48F, -0.55F, light, 180, 150, 96);
        box(c, m, -0.34F, 1.20F, -1.63F, 0.34F, 1.40F, -1.52F, light, 64, 190, 200);
        // Side weapon pods.
        box(c, m, -1.35F, 0.45F, -1.10F, -1.02F, 0.82F, 0.35F, light, 68, 60, 52);
        box(c, m, 1.02F, 0.45F, -1.10F, 1.35F, 0.82F, 0.35F, light, 68, 60, 52);
        // Rear engines.
        box(c, m, -0.95F, 0.46F, 1.95F, -0.38F, 0.92F, 2.35F, light, 72, 66, 58);
        box(c, m, 0.38F, 0.46F, 1.95F, 0.95F, 0.92F, 2.35F, light, 72, 66, 58);
        box(c, m, -0.86F, 0.58F, 2.35F, -0.47F, 0.82F, 2.45F, light, 255, 160, 64);
        box(c, m, 0.47F, 0.58F, 2.35F, 0.86F, 0.82F, 2.45F, light, 255, 160, 64);
        // Top fin.
        box(c, m, -0.12F, 1.05F, 0.70F, 0.12F, 1.75F, 1.55F, light, 140, 112, 72);
    }

    private static void drawHatak(VertexConsumer c, Matrix4f m, int light) {
        // Pyramid tiers, widest at the bottom.
        box(c, m, -2.65F, 0.05F, -2.65F, 2.65F, 0.72F, 2.65F, light, 198, 160, 76);
        box(c, m, -1.95F, 0.72F, -1.95F, 1.95F, 1.42F, 1.95F, light, 170, 132, 58);
        box(c, m, -1.25F, 1.42F, -1.25F, 1.25F, 2.08F, 1.25F, light, 214, 176, 88);
        box(c, m, -0.58F, 2.08F, -0.58F, 0.58F, 2.62F, 0.58F, light, 180, 140, 62);
        box(c, m, -0.20F, 2.62F, -0.20F, 0.20F, 3.25F, 0.20F, light, 236, 200, 108);
        // Glowing central core on top.
        box(c, m, -0.32F, 2.75F, -0.32F, 0.32F, 3.05F, 0.32F, light, 80, 220, 230);
        // Corner pylons.
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                float x0 = sx * 2.20F - 0.22F;
                float z0 = sz * 2.20F - 0.22F;
                box(c, m, x0, 0.72F, z0, x0 + 0.44F, 1.55F, z0 + 0.44F, light, 230, 190, 90);
                box(c, m, x0 + 0.10F, 1.55F, z0 + 0.10F, x0 + 0.34F, 1.78F, z0 + 0.34F, light, 255, 180, 72);
            }
        }
    }

    private static void drawPuddleJumper(VertexConsumer c, Matrix4f m, int light) {
        // Rounded grey-blue hull.
        box(c, m, -0.72F, 0.22F, -1.35F, 0.72F, 0.92F, 1.30F, light, 148, 160, 170);
        box(c, m, -0.52F, 0.30F, -1.70F, 0.52F, 0.74F, -1.30F, light, 126, 138, 148);
        // Top canopy.
        box(c, m, -0.46F, 0.92F, -0.85F, 0.46F, 1.32F, 0.45F, light, 92, 150, 168);
        box(c, m, -0.36F, 1.32F, -0.72F, 0.36F, 1.42F, 0.30F, light, 154, 170, 178);
        // Side engine pods.
        box(c, m, -1.24F, 0.34F, -0.55F, -0.72F, 0.80F, 0.95F, light, 116, 128, 138);
        box(c, m, 0.72F, 0.34F, -0.55F, 1.24F, 0.80F, 0.95F, light, 116, 128, 138);
        box(c, m, -1.16F, 0.48F, 0.95F, -0.80F, 0.72F, 1.20F, light, 90, 210, 230);
        box(c, m, 0.80F, 0.48F, 0.95F, 1.16F, 0.72F, 1.20F, light, 90, 210, 230);
        // Rear thrusters.
        box(c, m, -0.68F, 0.42F, 1.30F, -0.24F, 0.78F, 1.52F, light, 90, 100, 110);
        box(c, m, 0.24F, 0.42F, 1.30F, 0.68F, 0.78F, 1.52F, light, 90, 100, 110);
        box(c, m, -0.60F, 0.52F, 1.52F, -0.32F, 0.70F, 1.60F, light, 96, 226, 244);
        box(c, m, 0.32F, 0.52F, 1.52F, 0.60F, 0.70F, 1.60F, light, 96, 226, 244);
        // Stargate drive ring at the nose.
        box(c, m, -0.30F, 0.40F, -1.84F, 0.30F, 0.66F, -1.68F, light, 80, 190, 210);
    }

    private static void drawWraithDart(VertexConsumer c, Matrix4f m, int light) {
        // Dart fuselage.
        box(c, m, -0.34F, 0.30F, -1.25F, 0.34F, 0.74F, 1.05F, light, 94, 112, 92);
        box(c, m, -0.20F, 0.38F, -1.52F, 0.20F, 0.66F, -1.22F, light, 70, 86, 70);
        // Cockpit.
        box(c, m, -0.22F, 0.74F, -0.78F, 0.22F, 1.02F, 0.02F, light, 96, 200, 158);
        // Swept blade wings.
        box(c, m, -1.36F, 0.44F, -0.05F, -0.34F, 0.56F, 0.72F, light, 76, 92, 76);
        box(c, m, 0.34F, 0.44F, -0.05F, 1.36F, 0.56F, 0.72F, light, 76, 92, 76);
        box(c, m, -1.62F, 0.50F, 0.18F, -1.34F, 0.60F, 0.48F, light, 148, 110, 190);
        box(c, m, 1.34F, 0.50F, 0.18F, 1.62F, 0.60F, 0.48F, light, 148, 110, 190);
        // Twin rear engines.
        box(c, m, -0.62F, 0.34F, 0.60F, -0.30F, 0.66F, 1.10F, light, 60, 72, 60);
        box(c, m, 0.30F, 0.34F, 0.60F, 0.62F, 0.66F, 1.10F, light, 60, 72, 60);
        box(c, m, -0.56F, 0.42F, 1.10F, -0.36F, 0.58F, 1.20F, light, 176, 112, 220);
        box(c, m, 0.36F, 0.42F, 1.10F, 0.56F, 0.58F, 1.20F, light, 176, 112, 220);
    }

    private static void drawHiveShip(VertexConsumer c, Matrix4f m, int light) {
        // Organic layered hull.
        box(c, m, -2.60F, 0.10F, -2.55F, 2.60F, 0.80F, 2.55F, light, 86, 104, 84);
        box(c, m, -1.90F, 0.80F, -1.90F, 1.90F, 1.45F, 1.90F, light, 72, 90, 72);
        box(c, m, -1.20F, 1.45F, -1.20F, 1.20F, 2.05F, 1.20F, light, 98, 118, 94);
        box(c, m, -0.55F, 2.05F, -0.55F, 0.55F, 2.60F, 0.55F, light, 80, 96, 78);
        // Glowing core and weapon orbs.
        box(c, m, -0.36F, 2.60F, -0.36F, 0.36F, 2.98F, 0.36F, light, 96, 208, 158);
        box(c, m, -0.18F, 2.98F, -0.18F, 0.18F, 3.30F, 0.18F, light, 176, 116, 216);
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                float x0 = sx * 2.10F - 0.28F;
                float z0 = sz * 2.10F - 0.28F;
                box(c, m, x0, 0.80F, z0, x0 + 0.56F, 1.62F, z0 + 0.56F, light, 68, 86, 68);
                box(c, m, x0 + 0.14F, 1.62F, z0 + 0.14F, x0 + 0.42F, 1.90F, z0 + 0.42F, light, 150, 106, 196);
            }
        }
        // Hive spires.
        box(c, m, -0.14F, 0.80F, 1.40F, 0.14F, 2.10F, 1.90F, light, 62, 78, 62);
        box(c, m, -0.12F, 0.80F, -2.40F, 0.12F, 1.60F, -1.90F, light, 62, 78, 62);
    }

    private static void drawDaedalus(VertexConsumer c, Matrix4f m, int light) {
        // Long grey hull.
        box(c, m, -0.95F, 0.22F, -2.60F, 0.95F, 0.96F, 2.55F, light, 144, 152, 160);
        box(c, m, -0.72F, 0.30F, -3.05F, 0.72F, 0.80F, -2.58F, light, 118, 128, 138);
        // Flight deck and hangar edges.
        box(c, m, -1.32F, 0.52F, -0.60F, -0.95F, 0.72F, 1.40F, light, 104, 114, 124);
        box(c, m, 0.95F, 0.52F, -0.60F, 1.32F, 0.72F, 1.40F, light, 104, 114, 124);
        // Bridge tower.
        box(c, m, -0.46F, 0.96F, 0.35F, 0.46F, 1.62F, 1.30F, light, 164, 172, 180);
        box(c, m, -0.58F, 1.52F, 0.45F, 0.58F, 1.78F, 1.20F, light, 186, 194, 202);
        box(c, m, -0.44F, 1.64F, 1.20F, 0.44F, 1.72F, 1.24F, light, 120, 208, 236);
        // Engine block and glowing exhausts.
        box(c, m, -1.06F, 0.38F, 2.20F, 1.06F, 0.94F, 2.80F, light, 74, 82, 92);
        box(c, m, -0.86F, 0.50F, 2.80F, -0.42F, 0.82F, 2.92F, light, 120, 210, 240);
        box(c, m, 0.42F, 0.50F, 2.80F, 0.86F, 0.82F, 2.92F, light, 120, 210, 240);
        // Railgun turrets.
        box(c, m, -0.24F, 0.96F, -1.60F, 0.24F, 1.18F, -1.20F, light, 190, 198, 204);
        box(c, m, -0.10F, 1.04F, -2.05F, 0.10F, 1.16F, -1.60F, light, 110, 118, 126);
        // Tau'ri stripes.
        box(c, m, -0.98F, 0.60F, -0.20F, 0.98F, 0.66F, -0.12F, light, 196, 176, 100);
    }

    private static void box(VertexConsumer c, Matrix4f m,
                            float x0, float y0, float z0, float x1, float y1, float z1,
                            int light, int r, int g, int b) {
        quad(c, m, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b, light, 0.25F, 0.25F);
        quad(c, m, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, r, g, b, light, 0.75F, 0.25F);
        quad(c, m, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, r, g, b, light, 0.25F, 0.0F);
        quad(c, m, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b, light, 0.25F, 0.5F);
        quad(c, m, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, b, light, 0.0F, 0.25F);
        quad(c, m, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, r, g, b, light, 0.5F, 0.25F);
    }

    private static void quad(VertexConsumer c, Matrix4f m,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             int r, int g, int b, int light, float u, float v) {
        vertex(c, m, ax, ay, az, u, v + 0.25F, r, g, b, light);
        vertex(c, m, bx, by, bz, u + 0.25F, v + 0.25F, r, g, b, light);
        vertex(c, m, cx, cy, cz, u + 0.25F, v, r, g, b, light);
        vertex(c, m, dx, dy, dz, u, v, r, g, b, light);
    }

    private static void vertex(VertexConsumer c, Matrix4f m, float x, float y, float z,
                               float u, float v, int r, int g, int b, int light) {
        c.addVertex(m, x, y, z)
                .setColor(r, g, b, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0.0F, 0.0F, 1.0F);
    }
}
