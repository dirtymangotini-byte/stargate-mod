package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.block.entity.StargateBlockEntity;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;
import org.joml.Matrix4f;

/**
 * Original flat-shaded renderer for the round Stargate: ring, nine chevrons, event horizon,
 * unstable vortex (kawoosh) and iris. No external models or show textures are used.
 */
public final class StargateRenderer implements BlockEntityRenderer<StargateBlockEntity> {
    private static final ResourceLocation RING = tex("stargate_ring");
    private static final ResourceLocation CHEVRON = tex("stargate_chevron");
    private static final ResourceLocation HORIZON = tex("stargate_horizon");
    private static final ResourceLocation IRIS = tex("stargate_iris");

    private static final int RING_SEGMENTS = 39;
    private static final int DISC_SEGMENTS = 32;
    private static final float R_IN = 1.58F;
    private static final float R_OUT = 2.08F;
    private static final float TEX_RADIUS = 30.0F;
    private static final float TAU = (float) (Math.PI * 2.0);

    public StargateRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "textures/block/" + name + ".png");
    }

    @Override
    public void render(StargateBlockEntity gate, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int overlay) {
        Direction facing = gate.getBlockState().getValue(StargateBlock.FACING);
        GateState state = gate.getState();
        boolean open = state == GateState.OPENING || state == GateState.ACTIVE;

        pose.pushPose();
        pose.translate(0.5, 2.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));

        float ringAngle = 0.0F;
        if (state == GateState.DIALING) {
            ringAngle = (gate.getDialTicks() + partialTick) * 11.0F;
        }
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(ringAngle));
        drawRing(pose, buffers, packedLight, overlay);
        pose.popPose();

        drawChevrons(gate, pose, buffers, packedLight, overlay);

        if (gate.isIrisClosed()) {
            drawIris(pose, buffers, overlay);
        } else if (open) {
            drawHorizon(gate, partialTick, pose, buffers);
            if (gate.getRippleTicks() > 0) {
                drawRipple(gate, pose, buffers);
            }
            if (state == GateState.OPENING) {
                drawKawoosh(gate, partialTick, pose, buffers);
            }
        }
        pose.popPose();
    }

    private static void drawRing(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(RING));
        Matrix4f matrix = pose.last().pose();
        float zFront = 0.16F;
        float zBack = -0.10F;
        for (int i = 0; i < RING_SEGMENTS; i++) {
            float a0 = i * TAU / RING_SEGMENTS;
            float a1 = (i + 1) * TAU / RING_SEGMENTS;
            float c0 = Mth.cos(a0);
            float s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1);
            float s1 = Mth.sin(a1);

            float xIn0 = c0 * R_IN;
            float yIn0 = s0 * R_IN;
            float xOut0 = c0 * R_OUT;
            float yOut0 = s0 * R_OUT;
            float xIn1 = c1 * R_IN;
            float yIn1 = s1 * R_IN;
            float xOut1 = c1 * R_OUT;
            float yOut1 = s1 * R_OUT;

            float uIn0 = ringU(c0, R_IN);
            float vIn0 = ringV(s0, R_IN);
            float uOut0 = ringU(c0, R_OUT);
            float vOut0 = ringV(s0, R_OUT);
            float uIn1 = ringU(c1, R_IN);
            float vIn1 = ringV(s1, R_IN);
            float uOut1 = ringU(c1, R_OUT);
            float vOut1 = ringV(s1, R_OUT);

            // Front face.
            vertex(consumer, matrix, xIn0, yIn0, zFront, uIn0, vIn0, 255, 255, 255, 255, light, overlay);
            vertex(consumer, matrix, xOut0, yOut0, zFront, uOut0, vOut0, 255, 255, 255, 255, light, overlay);
            vertex(consumer, matrix, xOut1, yOut1, zFront, uOut1, vOut1, 255, 255, 255, 255, light, overlay);
            vertex(consumer, matrix, xIn1, yIn1, zFront, uIn1, vIn1, 255, 255, 255, 255, light, overlay);

            // Back face.
            vertex(consumer, matrix, xIn1, yIn1, zBack, uIn1, vIn1, 160, 160, 170, 255, light, overlay);
            vertex(consumer, matrix, xOut1, yOut1, zBack, uOut1, vOut1, 160, 160, 170, 255, light, overlay);
            vertex(consumer, matrix, xOut0, yOut0, zBack, uOut0, vOut0, 160, 160, 170, 255, light, overlay);
            vertex(consumer, matrix, xIn0, yIn0, zBack, uIn0, vIn0, 160, 160, 170, 255, light, overlay);

            // Outer rim side.
            sideQuad(consumer, matrix, xOut0, yOut0, zFront, xOut0, yOut0, zBack,
                    xOut1, yOut1, zBack, xOut1, yOut1, zFront, 110, 116, 128, light, overlay);
            // Inner rim side.
            sideQuad(consumer, matrix, xIn0, yIn0, zBack, xIn0, yIn0, zFront,
                    xIn1, yIn1, zFront, xIn1, yIn1, zBack, 85, 92, 108, light, overlay);
        }
    }

    private static void sideQuad(VertexConsumer consumer, Matrix4f matrix,
                                 float x0, float y0, float z0, float x1, float y1, float z1,
                                 float x2, float y2, float z2, float x3, float y3, float z3,
                                 int r, int g, int b, int light, int overlay) {
        vertex(consumer, matrix, x0, y0, z0, 0.01F, 1.0F, r, g, b, 255, light, overlay);
        vertex(consumer, matrix, x1, y1, z1, 0.07F, 1.0F, r, g, b, 255, light, overlay);
        vertex(consumer, matrix, x2, y2, z2, 0.07F, 0.0F, r, g, b, 255, light, overlay);
        vertex(consumer, matrix, x3, y3, z3, 0.01F, 0.0F, r, g, b, 255, light, overlay);
    }

    private static float ringU(float cos, float radius) {
        return 0.5F + cos * radius * (TEX_RADIUS / R_OUT) / 64.0F;
    }

    private static float ringV(float sin, float radius) {
        return 0.5F - sin * radius * (TEX_RADIUS / R_OUT) / 64.0F;
    }

    private static void drawChevrons(StargateBlockEntity gate, PoseStack pose, MultiBufferSource buffers,
                                     int light, int overlay) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(CHEVRON));
        Matrix4f matrix = pose.last().pose();
        GateState state = gate.getState();
        boolean allLit = state == GateState.OPENING || state == GateState.ACTIVE;
        boolean pegasus = gate.getBlockState().is(ModBlocks.PEGASUS_STARGATE.get());
        for (int i = 0; i < 9; i++) {
            float angle = (float) Math.toRadians(90.0 - i * 40.0);
            float dirX = Mth.cos(angle);
            float dirY = Mth.sin(angle);
            float tanX = -dirY;
            float tanY = dirX;
            float tipX = dirX * 2.24F;
            float tipY = dirY * 2.24F;
            float baseX = dirX * 1.72F;
            float baseY = dirY * 1.72F;
            float halfWidth = 0.20F;
            float leftX = baseX + tanX * halfWidth;
            float leftY = baseY + tanY * halfWidth;
            float rightX = baseX - tanX * halfWidth;
            float rightY = baseY - tanY * halfWidth;
            boolean lit = allLit || i < gate.getLockedChevrons()
                    || (i == 0 && state == GateState.DIALING);
            int r = pegasus ? (lit ? 95 : 66) : (lit ? 255 : 92);
            int g = pegasus ? (lit ? 195 : 96) : (lit ? 184 : 102);
            int b = pegasus ? (lit ? 255 : 124) : (lit ? 64 : 118);
            float z = 0.27F;
            vertex(consumer, matrix, leftX, leftY, z, 0.02F, 0.04F, r, g, b, 255, light, overlay);
            vertex(consumer, matrix, rightX, rightY, z, 0.98F, 0.04F, r, g, b, 255, light, overlay);
            vertex(consumer, matrix, tipX, tipY, z, 0.5F, 0.98F, r, g, b, 255, light, overlay);
            vertex(consumer, matrix, tipX, tipY, z, 0.5F, 0.98F, r, g, b, 255, light, overlay);
        }
    }

    private static void drawHorizon(StargateBlockEntity gate, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucentEmissive(HORIZON));
        Matrix4f matrix = pose.last().pose();
        float time = (gate.getLevel() == null ? 0.0F : gate.getLevel().getGameTime()) + partialTick;
        float rotation = time * 2.4F;
        float pulse = 1.0F + 0.025F * Mth.sin(time * 0.3F);
        float radius = 1.56F * pulse;
        int alpha = 195 + (int) (35.0F * Mth.sin(time * 0.21F));
        float z = 0.07F;
        for (int i = 0; i < DISC_SEGMENTS; i++) {
            float a0 = i * TAU / DISC_SEGMENTS;
            float a1 = (i + 1) * TAU / DISC_SEGMENTS;
            float c0 = Mth.cos(a0);
            float s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1);
            float s1 = Mth.sin(a1);
            float rc0 = Mth.cos(a0 + rotation);
            float rs0 = Mth.sin(a0 + rotation);
            float rc1 = Mth.cos(a1 + rotation);
            float rs1 = Mth.sin(a1 + rotation);
            float u0 = 0.5F + c0 * 0.5F;
            float v0 = 0.5F - s0 * 0.5F;
            float u1 = 0.5F + c1 * 0.5F;
            float v1 = 0.5F - s1 * 0.5F;
            // Front.
            vertex(consumer, matrix, 0.0F, 0.0F, z, 0.5F, 0.5F, 150, 215, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, rc0 * radius, rs0 * radius, z, u0, v0, 105, 185, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, rc1 * radius, rs1 * radius, z, u1, v1, 105, 185, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, rc1 * radius, rs1 * radius, z, u1, v1, 105, 185, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            // Back.
            vertex(consumer, matrix, 0.0F, 0.0F, z - 0.02F, 0.5F, 0.5F, 150, 215, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, rc1 * radius, rs1 * radius, z - 0.02F, u1, v1, 105, 185, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, rc0 * radius, rs0 * radius, z - 0.02F, u0, v0, 105, 185, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, rc0 * radius, rs0 * radius, z - 0.02F, u0, v0, 105, 185, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }

    private static void drawRipple(StargateBlockEntity gate, PoseStack pose, MultiBufferSource buffers) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucentEmissive(HORIZON));
        Matrix4f matrix = pose.last().pose();
        float fade = Mth.clamp(gate.getRippleTicks() / 20.0F, 0.0F, 1.0F);
        int alpha = (int) (150.0F * fade);
        float radius = 1.50F + 0.06F * (1.0F - fade);
        float z = 0.085F;
        for (int i = 0; i < DISC_SEGMENTS; i++) {
            float a0 = i * TAU / DISC_SEGMENTS;
            float a1 = (i + 1) * TAU / DISC_SEGMENTS;
            float c0 = Mth.cos(a0);
            float s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1);
            float s1 = Mth.sin(a1);
            vertex(consumer, matrix, 0.0F, 0.0F, z, 0.5F, 0.5F, 235, 250, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c0 * radius, s0 * radius, z, 0.5F + c0 * 0.5F, 0.5F - s0 * 0.5F, 190, 235, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c1 * radius, s1 * radius, z, 0.5F + c1 * 0.5F, 0.5F - s1 * 0.5F, 190, 235, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c1 * radius, s1 * radius, z, 0.5F + c1 * 0.5F, 0.5F - s1 * 0.5F, 190, 235, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }

    private static void drawKawoosh(StargateBlockEntity gate, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucentEmissive(HORIZON));
        Matrix4f matrix = pose.last().pose();
        float progress = Mth.clamp((gate.getKawooshTicks() + partialTick) / 30.0F, 0.0F, 1.0F);
        float burst = Mth.sin(progress * (float) Math.PI);
        float alphaFade = 1.0F - Mth.clamp((progress - 0.62F) / 0.38F, 0.0F, 1.0F);
        int alpha = (int) (235.0F * alphaFade);
        float baseRadius = 0.35F + 1.22F * burst;
        float zBase = 0.20F;
        float tipZ = 0.20F + 1.55F * burst;
        for (int i = 0; i < DISC_SEGMENTS; i++) {
            float a0 = i * TAU / DISC_SEGMENTS;
            float a1 = (i + 1) * TAU / DISC_SEGMENTS;
            float c0 = Mth.cos(a0);
            float s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1);
            float s1 = Mth.sin(a1);
            float u0 = 0.5F + c0 * 0.5F;
            float v0 = 0.5F - s0 * 0.5F;
            float u1 = 0.5F + c1 * 0.5F;
            float v1 = 0.5F - s1 * 0.5F;
            // Cone wall.
            vertex(consumer, matrix, 0.0F, 0.0F, tipZ, 0.5F, 0.05F, 190, 235, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c0 * baseRadius, s0 * baseRadius, zBase, u0, v0, 125, 205, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c1 * baseRadius, s1 * baseRadius, zBase, u1, v1, 125, 205, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c1 * baseRadius, s1 * baseRadius, zBase, u1, v1, 125, 205, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            // Cone wall, inner side.
            vertex(consumer, matrix, 0.0F, 0.0F, tipZ, 0.5F, 0.05F, 190, 235, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c1 * baseRadius, s1 * baseRadius, zBase, u1, v1, 125, 205, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c0 * baseRadius, s0 * baseRadius, zBase, u0, v0, 125, 205, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c0 * baseRadius, s0 * baseRadius, zBase, u0, v0, 125, 205, 255, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        // Splash disc at the base of the vortex.
        int splashAlpha = (int) (210.0F * alphaFade);
        for (int i = 0; i < DISC_SEGMENTS; i++) {
            float a0 = i * TAU / DISC_SEGMENTS;
            float a1 = (i + 1) * TAU / DISC_SEGMENTS;
            float c0 = Mth.cos(a0);
            float s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1);
            float s1 = Mth.sin(a1);
            vertex(consumer, matrix, 0.0F, 0.0F, zBase + 0.01F, 0.5F, 0.5F, 200, 240, 255, splashAlpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c0 * baseRadius, s0 * baseRadius, zBase + 0.01F, 0.5F + c0 * 0.5F, 0.5F - s0 * 0.5F, 145, 215, 255, splashAlpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c1 * baseRadius, s1 * baseRadius, zBase + 0.01F, 0.5F + c1 * 0.5F, 0.5F - s1 * 0.5F, 145, 215, 255, splashAlpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            vertex(consumer, matrix, c1 * baseRadius, s1 * baseRadius, zBase + 0.01F, 0.5F + c1 * 0.5F, 0.5F - s1 * 0.5F, 145, 215, 255, splashAlpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }

    private static void drawIris(PoseStack pose, MultiBufferSource buffers, int overlay) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(IRIS));
        Matrix4f matrix = pose.last().pose();
        float radius = 1.60F;
        float z = 0.30F;
        for (int i = 0; i < DISC_SEGMENTS; i++) {
            float a0 = i * TAU / DISC_SEGMENTS;
            float a1 = (i + 1) * TAU / DISC_SEGMENTS;
            float c0 = Mth.cos(a0);
            float s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1);
            float s1 = Mth.sin(a1);
            float u0 = 0.5F + c0 * 0.5F;
            float v0 = 0.5F - s0 * 0.5F;
            float u1 = 0.5F + c1 * 0.5F;
            float v1 = 0.5F - s1 * 0.5F;
            vertex(consumer, matrix, 0.0F, 0.0F, z, 0.5F, 0.5F, 255, 255, 255, 255, LightTexture.FULL_BRIGHT, overlay);
            vertex(consumer, matrix, c0 * radius, s0 * radius, z, u0, v0, 255, 255, 255, 255, LightTexture.FULL_BRIGHT, overlay);
            vertex(consumer, matrix, c1 * radius, s1 * radius, z, u1, v1, 255, 255, 255, 255, LightTexture.FULL_BRIGHT, overlay);
            vertex(consumer, matrix, c1 * radius, s1 * radius, z, u1, v1, 255, 255, 255, 255, LightTexture.FULL_BRIGHT, overlay);
            vertex(consumer, matrix, 0.0F, 0.0F, z - 0.03F, 0.5F, 0.5F, 180, 185, 195, 255, LightTexture.FULL_BRIGHT, overlay);
            vertex(consumer, matrix, c1 * radius, s1 * radius, z - 0.03F, u1, v1, 180, 185, 195, 255, LightTexture.FULL_BRIGHT, overlay);
            vertex(consumer, matrix, c0 * radius, s0 * radius, z - 0.03F, u0, v0, 180, 185, 195, 255, LightTexture.FULL_BRIGHT, overlay);
            vertex(consumer, matrix, c0 * radius, s0 * radius, z - 0.03F, u0, v0, 180, 185, 195, 255, LightTexture.FULL_BRIGHT, overlay);
        }
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z,
                               float u, float v, int r, int g, int b, int a, int light, int overlay) {
        consumer.addVertex(matrix, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(0.0F, 0.0F, 1.0F);
    }
}
