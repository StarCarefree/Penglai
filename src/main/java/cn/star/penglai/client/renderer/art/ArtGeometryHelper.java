package cn.star.penglai.client.renderer.art;

import cn.star.penglai.client.renderer.RenderTrigCache;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class ArtGeometryHelper {
    private static final int FULL_LIGHT = LightTexture.FULL_BRIGHT;
    private static final int MAX_LIGHTNING_PTS = 33;
    private static final ThreadLocal<float[]> LIGHTNING_BUF_A = ThreadLocal.withInitial(() -> new float[MAX_LIGHTNING_PTS * 3]);
    private static final ThreadLocal<float[]> BRANCH_BUF = ThreadLocal.withInitial(() -> new float[17 * 3]);

    private ArtGeometryHelper() {
    }

    public static int r(int argb) {
        return (argb >> 16) & 0xFF;
    }

    public static int g(int argb) {
        return (argb >> 8) & 0xFF;
    }

    public static int b(int argb) {
        return argb & 0xFF;
    }

    public static int lerpColor(int c0, int c1, float t) {
        float ct = Mth.clamp(t, 0.0F, 1.0F);
        int rr = (int) Mth.lerp(ct, r(c0), r(c1));
        int gg = (int) Mth.lerp(ct, g(c0), g(c1));
        int bb = (int) Mth.lerp(ct, b(c0), b(c1));
        return (rr << 16) | (gg << 8) | bb;
    }

    public static float smoothstep(float edge0, float edge1, float x) {
        float denom = edge1 - edge0;
        if (Math.abs(denom) < 1.0E-5F) {
            return x >= edge1 ? 1.0F : 0.0F;
        }
        float t = Mth.clamp((x - edge0) / denom, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    public static float frac(float x) {
        return x - Mth.floor(x);
    }

    // ==================== 保留原有公开方法签名（向下兼容） ====================

    public static void drawBillboardQuad(VertexConsumer vc, PoseStack.Pose pose,
                                         float w, float h, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        float hw = w * 0.5F;
        float hh = h * 0.5F;
        int red = r(rgb), green = g(rgb), blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        vtx(vc, m, -hw, -hh, 0.0F, 0.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, hw, -hh, 0.0F, 1.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, hw, hh, 0.0F, 1.0F, 0.0F, red, green, blue, ca);
        vtx(vc, m, -hw, hh, 0.0F, 0.0F, 0.0F, red, green, blue, ca);
    }

    public static void drawFlatDisc(VertexConsumer vc, PoseStack.Pose pose,
                                    float radius, float y, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb), green = g(rgb), blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        vtx(vc, m, -radius, y, -radius, 0.0F, 0.0F, red, green, blue, ca);
        vtx(vc, m, -radius, y, radius, 0.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, radius, y, radius, 1.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, radius, y, -radius, 1.0F, 0.0F, red, green, blue, ca);
    }

    public static void drawRing(VertexConsumer vc, PoseStack.Pose pose,
                                float radius, float thickness, float y, int segments, int rgb, int alpha) {
        drawFeatheredRing(vc, pose, radius, thickness, y, segments, rgb, rgb, alpha, 0.0F);
    }

    public static void drawCylinderBeam(VertexConsumer vc, PoseStack.Pose pose,
                                        float radiusBottom, float radiusTop, float height,
                                        int segments, int rgb, int alpha) {
        drawScrollingCylinder(vc, pose, radiusBottom, radiusTop, height, segments, 0.0F, 0.0F, 1.0F, 1.0F, rgb, alpha);
    }

    public static void drawSwordBlade(VertexConsumer vc, PoseStack.Pose pose,
                                      float width, float length, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb), green = g(rgb), blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        float hw = width * 0.5F;
        vtx(vc, m, -hw, 0.0F, 0.0F, 0.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, hw, 0.0F, 0.0F, 1.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, hw * 0.25F, length, 0.0F, 0.7F, 0.0F, 255, 255, 255, ca);
        vtx(vc, m, -hw * 0.25F, length, 0.0F, 0.3F, 0.0F, 255, 255, 255, ca);

        vtx(vc, m, 0.0F, 0.0F, -hw, 0.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, 0.0F, 0.0F, hw, 1.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, 0.0F, length, hw * 0.25F, 0.7F, 0.0F, 255, 255, 255, ca);
        vtx(vc, m, 0.0F, length, -hw * 0.25F, 0.3F, 0.0F, 255, 255, 255, ca);
    }

    public static void drawLotusBloom(VertexConsumer vc, PoseStack poseStack,
                                      int petalsPerRing, float radius, float height,
                                      float openFactor, int rgb, int alpha) {
        drawCurvedLotusCrown3D(vc, poseStack.last(), petalsPerRing, radius, height, openFactor, rgb, 0xFFF5FFF9, alpha);
    }

    public static void drawPetalQuad(VertexConsumer vc, PoseStack.Pose pose,
                                     float width, float height, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb), green = g(rgb), blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        float hw = width * 0.5F;
        float bend = width * 0.35F;
        vtx(vc, m, -hw, 0.0F, bend * 0.2F, 0.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, hw, 0.0F, bend * 0.2F, 1.0F, 1.0F, red, green, blue, ca);
        vtx(vc, m, hw * 0.85F, height, -bend, 1.0F, 0.0F, 255, 255, 255, ca);
        vtx(vc, m, -hw * 0.85F, height, -bend, 0.0F, 0.0F, 255, 255, 255, ca);
    }

    public static void drawCurvedWave(VertexConsumer vc, PoseStack.Pose pose,
                                      float width, float height, float depth, int slices, int rgb, int alpha) {
        drawDynamicTidalSurface3D(vc, pose, width, height, depth, slices, 8, 0.0F, 0.0F, rgb, 0xFFECFFFD, alpha);
    }

    public static void drawRibbonLine(VertexConsumer vc, PoseStack.Pose pose,
                                      float x0, float y0, float z0,
                                      float x1, float y1, float z1,
                                      float halfWidth, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb), green = g(rgb), blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        vtx(vc, m, x0, y0 - halfWidth, z0, 0.0F, 1.0F, red, green, blue, 0);
        vtx(vc, m, x1, y1 - halfWidth, z1, 1.0F, 1.0F, red, green, blue, 0);
        vtx(vc, m, x1, y1, z1, 1.0F, 0.5F, 255, 255, 255, ca);
        vtx(vc, m, x0, y0, z0, 0.0F, 0.5F, 255, 255, 255, ca);

        vtx(vc, m, x0, y0, z0, 0.0F, 0.5F, 255, 255, 255, ca);
        vtx(vc, m, x1, y1, z1, 1.0F, 0.5F, 255, 255, 255, ca);
        vtx(vc, m, x1, y1 + halfWidth, z1, 1.0F, 0.0F, red, green, blue, 0);
        vtx(vc, m, x0, y0 + halfWidth, z0, 0.0F, 0.0F, red, green, blue, 0);
    }

    public static void drawBoxPrism(VertexConsumer vc, PoseStack.Pose pose,
                                    float halfW, float height, float halfD, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb), green = g(rgb), blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        vtx(vc, m, -halfW, 0, halfD, 0, 1, red, green, blue, ca);
        vtx(vc, m, halfW, 0, halfD, 1, 1, red, green, blue, ca);
        vtx(vc, m, halfW, height, halfD, 1, 0, red, green, blue, ca);
        vtx(vc, m, -halfW, height, halfD, 0, 0, red, green, blue, ca);

        vtx(vc, m, halfW, 0, -halfD, 0, 1, red, green, blue, ca);
        vtx(vc, m, -halfW, 0, -halfD, 1, 1, red, green, blue, ca);
        vtx(vc, m, -halfW, height, -halfD, 1, 0, red, green, blue, ca);
        vtx(vc, m, halfW, height, -halfD, 0, 0, red, green, blue, ca);

        vtx(vc, m, -halfW, 0, -halfD, 0, 1, red, green, blue, ca);
        vtx(vc, m, -halfW, 0, halfD, 1, 1, red, green, blue, ca);
        vtx(vc, m, -halfW, height, halfD, 1, 0, red, green, blue, ca);
        vtx(vc, m, -halfW, height, -halfD, 0, 0, red, green, blue, ca);

        vtx(vc, m, halfW, 0, halfD, 0, 1, red, green, blue, ca);
        vtx(vc, m, halfW, 0, -halfD, 1, 1, red, green, blue, ca);
        vtx(vc, m, halfW, height, -halfD, 1, 0, red, green, blue, ca);
        vtx(vc, m, halfW, height, halfD, 0, 0, red, green, blue, ca);

        vtx(vc, m, -halfW, height, halfD, 0, 1, red, green, blue, ca);
        vtx(vc, m, halfW, height, halfD, 1, 1, red, green, blue, ca);
        vtx(vc, m, halfW, height, -halfD, 1, 0, red, green, blue, ca);
        vtx(vc, m, -halfW, height, -halfD, 0, 0, red, green, blue, ca);
    }

    // ==================== V2 12 大零分配 3D 体积几何原语 ====================

    // 1. 双边羽化三圈环（内缘 0 -> 脊线 peak -> 外缘 0）
    public static void drawFeatheredRing(VertexConsumer vc, PoseStack.Pose pose,
                                         float radius, float halfWidth, float y, int segments,
                                         int edgeRgb, int crestRgb, int peakAlpha, float uScroll) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1 || segments < 3) {
            return;
        }
        Matrix4f m = pose.pose();
        int er = r(edgeRgb), eg = g(edgeRgb), eb = b(edgeRgb);
        int cr = r(crestRgb), cg = g(crestRgb), cb = b(crestRgb);
        float inner = Math.max(0.02F, radius - halfWidth);
        float outer = radius + halfWidth;
        float uBase = frac(uScroll);
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(segments);
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        float[] u = circle.u;
        for (int i = 0; i < segments; i++) {
            float c0 = cos[i], s0 = sin[i];
            float c1 = cos[i + 1], s1 = sin[i + 1];
            float u0 = u[i] + uBase;
            float u1 = u[i + 1] + uBase;

            vtx(vc, m, c0 * inner, y, s0 * inner, u0, 0.0F, er, eg, eb, 0);
            vtx(vc, m, c0 * radius, y, s0 * radius, u0, 0.5F, cr, cg, cb, ca);
            vtx(vc, m, c1 * radius, y, s1 * radius, u1, 0.5F, cr, cg, cb, ca);
            vtx(vc, m, c1 * inner, y, s1 * inner, u1, 0.0F, er, eg, eb, 0);

            vtx(vc, m, c0 * radius, y, s0 * radius, u0, 0.5F, cr, cg, cb, ca);
            vtx(vc, m, c0 * outer, y, s0 * outer, u0, 1.0F, er, eg, eb, 0);
            vtx(vc, m, c1 * outer, y, s1 * outer, u1, 1.0F, er, eg, eb, 0);
            vtx(vc, m, c1 * radius, y, s1 * radius, u1, 0.5F, cr, cg, cb, ca);
        }
    }

    // 柔和羽化底雾盘（中心 alpha = peakAlpha，外缘 alpha = 0）
    public static void drawFeatheredDisc(VertexConsumer vc, PoseStack.Pose pose,
                                         float radius, float y, int segments,
                                         int centerRgb, int edgeRgb, int centerAlpha) {
        int ca = Mth.clamp(centerAlpha, 0, 255);
        if (ca <= 1 || segments < 3) {
            return;
        }
        Matrix4f m = pose.pose();
        int cr = r(centerRgb), cg = g(centerRgb), cb = b(centerRgb);
        int er = r(edgeRgb), eg = g(edgeRgb), eb = b(edgeRgb);
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(segments);
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        for (int i = 0; i < segments; i++) {
            float c0 = cos[i], s0 = sin[i];
            float c1 = cos[i + 1], s1 = sin[i + 1];
            float x0 = c0 * radius, z0 = s0 * radius;
            float x1 = c1 * radius, z1 = s1 * radius;
            vtx(vc, m, 0.0F, y, 0.0F, 0.5F, 0.5F, cr, cg, cb, ca);
            vtx(vc, m, x0, y, z0, 0.5F + c0 * 0.48F, 0.5F + s0 * 0.48F, er, eg, eb, 0);
            vtx(vc, m, x1, y, z1, 0.5F + c1 * 0.48F, 0.5F + s1 * 0.48F, er, eg, eb, 0);
            vtx(vc, m, 0.0F, y, 0.0F, 0.5F, 0.5F, cr, cg, cb, ca);
        }
    }

    // 2. 3D 弯曲新月剑气弧（主切面 + 微倾交叉体积羽翼）
    public static void drawCurvedSlashArc3D(VertexConsumer vc, PoseStack.Pose pose,
                                            float radius, float width, float arcAngleDeg, int segments,
                                            int edgeRgb, int coreRgb, int alpha, float vScroll) {
        drawCurvedSlashArc3D(vc, pose, radius, width, arcAngleDeg, segments, 0.28F, edgeRgb, coreRgb, alpha, vScroll);
    }

    public static void drawCurvedSlashArc3D(VertexConsumer vc, PoseStack.Pose pose,
                                            float radius, float width, float arcAngleDeg, int segments,
                                            float crossWingTilt, int edgeRgb, int coreRgb, int alpha, float vScroll) {
        int ca = Mth.clamp(alpha, 0, 255);
        if (ca <= 1 || segments < 4) {
            return;
        }
        Matrix4f m = pose.pose();
        float halfArc = arcAngleDeg * 0.5F * Mth.DEG_TO_RAD;
        float step = (halfArc * 2.0F) / segments;
        float vBase = frac(vScroll);
        int er = r(edgeRgb), eg = g(edgeRgb), eb = b(edgeRgb);
        int cr = r(coreRgb), cg = g(coreRgb), cb = b(coreRgb);

        for (int wing = 0; wing < 2; wing++) {
            float wingTilt = wing == 0 ? 0.0F : crossWingTilt;
            float wingAlphaScale = wing == 0 ? 1.0F : 0.55F;
            float wMul = wing == 0 ? 1.0F : 0.72F;
            for (int i = 0; i < segments; i++) {
                float t0 = i / (float) segments;
                float t1 = (i + 1) / (float) segments;
                float a0 = -halfArc + i * step;
                float a1 = -halfArc + (i + 1) * step;

                float env0 = Mth.sin(t0 * Mth.PI);
                float env1 = Mth.sin(t1 * Mth.PI);
                float w0 = width * wMul * (0.18F + 0.82F * env0);
                float w1 = width * wMul * (0.18F + 0.82F * env1);

                float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

                float ox0 = s0 * radius, oz0 = c0 * radius;
                float ox1 = s1 * radius, oz1 = c1 * radius;
                float ix0 = s0 * (radius - w0), iz0 = c0 * (radius - w0);
                float ix1 = s1 * (radius - w1), iz1 = c1 * (radius - w1);
                float oy0 = w0 * wingTilt, oy1 = w1 * wingTilt;

                int aOuter0 = (int) (ca * wingAlphaScale * env0);
                int aOuter1 = (int) (ca * wingAlphaScale * env1);

                vtx(vc, m, ix0, -oy0 * 0.5F, iz0, t0, 1.0F + vBase, er, eg, eb, 0);
                vtx(vc, m, ox0, oy0, oz0, t0, 0.0F + vBase, cr, cg, cb, aOuter0);
                vtx(vc, m, ox1, oy1, oz1, t1, 0.0F + vBase, cr, cg, cb, aOuter1);
                vtx(vc, m, ix1, -oy1 * 0.5F, iz1, t1, 1.0F + vBase, er, eg, eb, 0);
            }
        }
    }

    // 3. 上下双段羽化流光光柱（底 0 -> 下腰 peak -> 上腰 peak*0.7 -> 顶 0）
    public static void drawScrollingCylinder(VertexConsumer vc, PoseStack.Pose pose,
                                             float radiusBottom, float radiusTop, float height,
                                             int segments, float uScroll, float vScroll,
                                             float uRepeat, float vRepeat, int rgb, int peakAlpha) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1 || segments < 3) {
            return;
        }
        Matrix4f m = pose.pose();
        int red = r(rgb), green = g(rgb), blue = b(rgb);
        float uBase = frac(uScroll);
        float vBase = frac(vScroll);
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(segments);
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        float[] u = circle.u;

        float[] hFrac = {0.0F, 0.22F, 0.72F, 1.0F};
        int[] bandAlpha = {0, ca, (int) (ca * 0.72F), 0};
        for (int b = 0; b < 3; b++) {
            float f0 = hFrac[b], f1 = hFrac[b + 1];
            float y0 = height * f0, y1 = height * f1;
            float r0 = Mth.lerp(f0, radiusBottom, radiusTop);
            float r1 = Mth.lerp(f1, radiusBottom, radiusTop);
            int a0 = bandAlpha[b], a1 = bandAlpha[b + 1];
            float v0 = vBase + f0 * vRepeat;
            float v1 = vBase + f1 * vRepeat;
            for (int i = 0; i < segments; i++) {
                float c0 = cos[i], s0 = sin[i];
                float c1 = cos[i + 1], s1 = sin[i + 1];
                float u0 = uBase + u[i] * uRepeat;
                float u1 = uBase + u[i + 1] * uRepeat;
                vtx(vc, m, c0 * r0, y0, s0 * r0, u0, v0, red, green, blue, a0);
                vtx(vc, m, c1 * r0, y0, s1 * r0, u1, v0, red, green, blue, a0);
                vtx(vc, m, c1 * r1, y1, s1 * r1, u1, v1, red, green, blue, a1);
                vtx(vc, m, c0 * r1, y1, s0 * r1, u0, v1, red, green, blue, a1);
            }
        }
    }

    // 4. 3D 螺旋丝带（首尾宽度与 alpha 同时收束归 0）
    public static void drawHelixRibbon3D(VertexConsumer vc, PoseStack.Pose pose,
                                         float radiusBottom, float radiusTop, float height,
                                         float turns, float startAngleRad, float halfWidth,
                                         int segments, int baseRgb, int tipRgb, int peakAlpha, float vScroll) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1 || segments < 4) {
            return;
        }
        Matrix4f m = pose.pose();
        float vBase = frac(vScroll);
        float totalAng = turns * Mth.TWO_PI;
        for (int i = 0; i < segments; i++) {
            float t0 = i / (float) segments;
            float t1 = (i + 1) / (float) segments;
            float env0 = Mth.sin(t0 * Mth.PI);
            float env1 = Mth.sin(t1 * Mth.PI);

            float a0 = startAngleRad + totalAng * t0;
            float a1 = startAngleRad + totalAng * t1;
            float r0 = Mth.lerp(t0, radiusBottom, radiusTop);
            float r1 = Mth.lerp(t1, radiusBottom, radiusTop);
            float y0 = height * t0;
            float y1 = height * t1;

            float hw0 = halfWidth * (0.15F + 0.85F * env0);
            float hw1 = halfWidth * (0.15F + 0.85F * env1);

            float x0 = Mth.cos(a0) * r0, z0 = Mth.sin(a0) * r0;
            float x1 = Mth.cos(a1) * r1, z1 = Mth.sin(a1) * r1;

            int rgb0 = lerpColor(baseRgb, tipRgb, t0);
            int rgb1 = lerpColor(baseRgb, tipRgb, t1);
            int al0 = (int) (ca * env0);
            int al1 = (int) (ca * env1);

            float v0 = vBase + t0 * 2.0F;
            float v1 = vBase + t1 * 2.0F;

            // 竖向展开 + 轻微径向倾斜增强 3D 体积感
            vtx(vc, m, x0, y0 - hw0, z0, 0.0F, v0, r(rgb0), g(rgb0), b(rgb0), al0);
            vtx(vc, m, x1, y1 - hw1, z1, 0.0F, v1, r(rgb1), g(rgb1), b(rgb1), al1);
            vtx(vc, m, x1, y1 + hw1, z1, 1.0F, v1, r(rgb1), g(rgb1), b(rgb1), al1);
            vtx(vc, m, x0, y0 + hw0, z0, 1.0F, v0, r(rgb0), g(rgb0), b(rgb0), al0);
        }
    }

    // 两点间抛物线拱起流光丝带（阵法阵柱连线专用）
    public static void drawParabolicRibbon3D(VertexConsumer vc, PoseStack.Pose pose,
                                             float x0, float y0, float z0,
                                             float x1, float y1, float z1,
                                             float archHeight, float halfWidth, int segments,
                                             int rgb, int peakAlpha, float vScroll) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1 || segments < 2) {
            return;
        }
        Matrix4f m = pose.pose();
        int red = r(rgb), green = g(rgb), blue = b(rgb);
        float dx = x1 - x0, dz = z1 - z0;
        float horizLen = Mth.sqrt(dx * dx + dz * dz);
        float px = horizLen > 1.0E-4F ? -dz / horizLen : 1.0F;
        float pz = horizLen > 1.0E-4F ? dx / horizLen : 0.0F;
        float vBase = frac(vScroll);

        for (int i = 0; i < segments; i++) {
            float t0 = i / (float) segments;
            float t1 = (i + 1) / (float) segments;
            float e0 = 0.25F + 0.75F * Mth.sin(t0 * Mth.PI);
            float e1 = 0.25F + 0.75F * Mth.sin(t1 * Mth.PI);

            float ax = Mth.lerp(t0, x0, x1);
            float ay = Mth.lerp(t0, y0, y1) + 4.0F * archHeight * t0 * (1.0F - t0);
            float az = Mth.lerp(t0, z0, z1);

            float bx = Mth.lerp(t1, x0, x1);
            float by = Mth.lerp(t1, y0, y1) + 4.0F * archHeight * t1 * (1.0F - t1);
            float bz = Mth.lerp(t1, z0, z1);

            float v0 = vBase + t0 * 2.0F;
            float v1 = vBase + t1 * 2.0F;
            int a0 = (int) (ca * e0);
            int a1 = (int) (ca * e1);

            vtx(vc, m, ax - px * halfWidth, ay, az - pz * halfWidth, 0.0F, v0, red, green, blue, a0);
            vtx(vc, m, bx - px * halfWidth, by, bz - pz * halfWidth, 0.0F, v1, red, green, blue, a1);
            vtx(vc, m, bx + px * halfWidth, by, bz + pz * halfWidth, 1.0F, v1, red, green, blue, a1);
            vtx(vc, m, ax + px * halfWidth, ay, az + pz * halfWidth, 1.0F, v0, red, green, blue, a0);

            vtx(vc, m, ax, ay - halfWidth * 0.7F, az, 0.0F, v0, red, green, blue, a0);
            vtx(vc, m, bx, by - halfWidth * 0.7F, bz, 0.0F, v1, red, green, blue, a1);
            vtx(vc, m, bx, by + halfWidth * 0.7F, bz, 1.0F, v1, red, green, blue, a1);
            vtx(vc, m, ax, ay + halfWidth * 0.7F, az, 1.0F, v0, red, green, blue, a0);
        }
    }

    // 5. 3D 多段分形闪电（中点位移写入 ThreadLocal 复用缓冲，输出至 lightningCore POSITION_COLOR）
    public static void drawFractalLightning3D(VertexConsumer coreVc, PoseStack.Pose pose,
                                              float x0, float y0, float z0,
                                              float x1, float y1, float z1,
                                              int subdivisions, float jitterAmp, float coreWidth,
                                              int seed, int branches,
                                              int outerRgb, int midRgb, int coreRgb, int peakAlpha) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1) {
            return;
        }
        int levels = Mth.clamp(subdivisions, 2, 4);
        int count = 1 << levels; // 4, 8, 16
        float[] pts = LIGHTNING_BUF_A.get();
        pts[0] = x0; pts[1] = y0; pts[2] = z0;
        pts[count * 3] = x1; pts[count * 3 + 1] = y1; pts[count * 3 + 2] = z1;

        int state = seed * 747796405 + 0xAC564B05;
        subdivideLightning(pts, count, levels, jitterAmp, state);

        Matrix4f m = pose.pose();
        emitLightningChain(coreVc, m, pts, count, coreWidth * 3.1F, outerRgb, (int) (ca * 0.34F));
        emitLightningChain(coreVc, m, pts, count, coreWidth * 1.85F, midRgb, (int) (ca * 0.68F));
        emitLightningChain(coreVc, m, pts, count, coreWidth * 0.72F, coreRgb, ca);

        // 递减分叉支脉
        if (branches > 0) {
            float[] br = BRANCH_BUF.get();
            float len = Mth.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0));
            for (int b = 0; b < branches; b++) {
                state = nextRand(state);
                int idx = Math.max(1, Math.min(count - 2, ((state >>> 16) % Math.max(1, count - 3)) + 1));
                float sx = pts[idx * 3], sy = pts[idx * 3 + 1], sz = pts[idx * 3 + 2];
                // 约束支脉水平偏移与最低 y >= 0，防穿砖戳镜头
                state = nextRand(state);
                float dx = ((state & 0xFFFF) / 32767.5F - 1.0F) * len * 0.16F;
                state = nextRand(state);
                float dz = ((state & 0xFFFF) / 32767.5F - 1.0F) * len * 0.16F;
                float dy = -len * (0.16F + ((state >>> 16) & 0xFF) / 1400.0F);
                float minEndY = Math.min(y0, y1);
                float endY = Math.max(Math.max(0.0F, minEndY), sy + dy);
                int bCount = 8;
                br[0] = sx; br[1] = sy; br[2] = sz;
                br[bCount * 3] = sx + dx; br[bCount * 3 + 1] = endY; br[bCount * 3 + 2] = sz + dz;
                subdivideLightning(br, bCount, 3, jitterAmp * 0.55F, state ^ (b * 131));
                emitLightningChain(coreVc, m, br, bCount, coreWidth * 1.4F, outerRgb, (int) (ca * 0.26F));
                emitLightningChain(coreVc, m, br, bCount, coreWidth * 0.45F, coreRgb, (int) (ca * 0.72F));
            }
        }
    }

    private static void subdivideLightning(float[] pts, int totalSegs, int levels, float amp, int seed) {
        int state = seed;
        float curAmp = amp;
        for (int lv = 0; lv < levels; lv++) {
            int step = totalSegs >> lv;
            int half = step >> 1;
            for (int i = 0; i < totalSegs; i += step) {
                int i0 = i * 3;
                int i1 = (i + step) * 3;
                int im = (i + half) * 3;
                state = nextRand(state);
                float jx = (((state & 0xFFFF) / 32767.5F) - 1.0F) * curAmp;
                state = nextRand(state);
                float jz = (((state & 0xFFFF) / 32767.5F) - 1.0F) * curAmp;
                pts[im] = (pts[i0] + pts[i1]) * 0.5F + jx;
                pts[im + 1] = (pts[i0 + 1] + pts[i1 + 1]) * 0.5F;
                pts[im + 2] = (pts[i0 + 2] + pts[i1 + 2]) * 0.5F + jz;
            }
            curAmp *= 0.54F;
        }
    }

    private static void emitLightningChain(VertexConsumer vc, Matrix4f m, float[] pts,
                                           int segs, float halfW, int rgb, int alpha) {
        if (alpha <= 1) {
            return;
        }
        int red = r(rgb), green = g(rgb), blue = b(rgb);
        for (int i = 0; i < segs; i++) {
            int i0 = i * 3, i1 = (i + 1) * 3;
            float taper0 = 0.72F + 0.28F * (1.0F - i / (float) segs);
            float taper1 = 0.72F + 0.28F * (1.0F - (i + 1) / (float) segs);
            drawCoreBeamSegment(vc, m,
                    pts[i0], pts[i0 + 1], pts[i0 + 2],
                    pts[i1], pts[i1 + 1], pts[i1 + 2],
                    halfW * taper0, halfW * taper1, red, green, blue, alpha);
        }
    }

    // POSITION_COLOR 交叉十字立体光束段（零分配、零 discard）
    public static void drawCoreBeamSegment(VertexConsumer vc, Matrix4f m,
                                           float x0, float y0, float z0,
                                           float x1, float y1, float z1,
                                           float hw0, float hw1, int red, int green, int blue, int alpha) {
        vtxPC(vc, m, x0 - hw0, y0, z0, red, green, blue, alpha);
        vtxPC(vc, m, x0 + hw0, y0, z0, red, green, blue, alpha);
        vtxPC(vc, m, x1 + hw1, y1, z1, red, green, blue, alpha);
        vtxPC(vc, m, x1 - hw1, y1, z1, red, green, blue, alpha);

        vtxPC(vc, m, x0, y0, z0 - hw0, red, green, blue, alpha);
        vtxPC(vc, m, x0, y0, z0 + hw0, red, green, blue, alpha);
        vtxPC(vc, m, x1, y1, z1 + hw1, red, green, blue, alpha);
        vtxPC(vc, m, x1, y1, z1 - hw1, red, green, blue, alpha);
    }

    // 6. 半透明 3D 经纬穹顶/球壳（赤道边缘平滑羽化归 0）
    public static void drawDomeShell(VertexConsumer vc, PoseStack.Pose pose,
                                     float radius, float height, int lonSegs, int latSegs,
                                     float minLatRad, float maxLatRad,
                                     float uScroll, float vScroll, float uRepeat, float vRepeat,
                                     int edgeRgb, int apexRgb, int peakAlpha) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1 || lonSegs < 6 || latSegs < 2) {
            return;
        }
        Matrix4f m = pose.pose();
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(lonSegs);
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        float[] u = circle.u;
        float uBase = frac(uScroll);
        float vBase = frac(vScroll);
        float latSpan = maxLatRad - minLatRad;

        for (int j = 0; j < latSegs; j++) {
            float f0 = j / (float) latSegs;
            float f1 = (j + 1) / (float) latSegs;
            float lat0 = minLatRad + latSpan * f0;
            float lat1 = minLatRad + latSpan * f1;
            float r0 = Mth.cos(lat0) * radius;
            float r1 = Mth.cos(lat1) * radius;
            float y0 = Mth.sin(lat0) * height;
            float y1 = Mth.sin(lat1) * height;

            float e0 = smoothstep(0.0F, 0.45F, f0) * smoothstep(1.0F, 0.78F, f0);
            float e1 = smoothstep(0.0F, 0.45F, f1) * smoothstep(1.0F, 0.78F, f1);
            int rgb0 = lerpColor(edgeRgb, apexRgb, f0);
            int rgb1 = lerpColor(edgeRgb, apexRgb, f1);
            int a0 = (int) (ca * e0);
            int a1 = (int) (ca * e1);
            float v0 = vBase + f0 * vRepeat;
            float v1 = vBase + f1 * vRepeat;

            for (int i = 0; i < lonSegs; i++) {
                float c0 = cos[i], s0 = sin[i];
                float c1 = cos[i + 1], s1 = sin[i + 1];
                float u0 = uBase + u[i] * uRepeat;
                float u1 = uBase + u[i + 1] * uRepeat;
                vtx(vc, m, c0 * r0, y0, s0 * r0, u0, v0, r(rgb0), g(rgb0), b(rgb0), a0);
                vtx(vc, m, c1 * r0, y0, s1 * r0, u1, v0, r(rgb0), g(rgb0), b(rgb0), a0);
                vtx(vc, m, c1 * r1, y1, s1 * r1, u1, v1, r(rgb1), g(rgb1), b(rgb1), a1);
                vtx(vc, m, c0 * r1, y1, s0 * r1, u0, v1, r(rgb1), g(rgb1), b(rgb1), a1);
            }
        }
    }

    // 7. 真立体 N 棱锥体冰晶/玉柱（基座微扩 -> 中腹棱面 -> 尖端收锐）
    public static void drawTaperedCrystal3D(VertexConsumer vc, PoseStack.Pose pose,
                                            float baseRadius, float midRadius, float height, int sides,
                                            int baseRgb, int tipRgb, int baseAlpha, int tipAlpha) {
        if (sides < 3 || (baseAlpha <= 1 && tipAlpha <= 1)) {
            return;
        }
        Matrix4f m = pose.pose();
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(sides);
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        float[] u = circle.u;
        float midY = height * 0.62F;
        int br = r(baseRgb), bg = g(baseRgb), bb = b(baseRgb);
        int tr = r(tipRgb), tg = g(tipRgb), tb = b(tipRgb);
        int ba = Mth.clamp(baseAlpha, 0, 255);
        int ta = Mth.clamp(tipAlpha, 0, 255);
        int midRgb = lerpColor(baseRgb, tipRgb, 0.55F);
        int mr = r(midRgb), mg = g(midRgb), mb = b(midRgb);
        int ma = Mth.clamp((int) Mth.lerp(0.55F, ba, ta), 0, 255);

        for (int i = 0; i < sides; i++) {
            float c0 = cos[i], s0 = sin[i];
            float c1 = cos[i + 1], s1 = sin[i + 1];
            float u0 = u[i], u1 = u[i + 1];
            // 柱体下段
            vtx(vc, m, c0 * baseRadius, 0.0F, s0 * baseRadius, u0, 1.0F, br, bg, bb, ba / 2);
            vtx(vc, m, c1 * baseRadius, 0.0F, s1 * baseRadius, u1, 1.0F, br, bg, bb, ba / 2);
            vtx(vc, m, c1 * midRadius, midY, s1 * midRadius, u1, 0.35F, mr, mg, mb, ma);
            vtx(vc, m, c0 * midRadius, midY, s0 * midRadius, u0, 0.35F, mr, mg, mb, ma);
            // 棱锥尖端
            vtx(vc, m, c0 * midRadius, midY, s0 * midRadius, u0, 0.35F, mr, mg, mb, ma);
            vtx(vc, m, c1 * midRadius, midY, s1 * midRadius, u1, 0.35F, mr, mg, mb, ma);
            vtx(vc, m, 0.0F, height, 0.0F, (u0 + u1) * 0.5F, 0.0F, tr, tg, tb, ta);
            vtx(vc, m, 0.0F, height, 0.0F, (u0 + u1) * 0.5F, 0.0F, tr, tg, tb, ta);
        }
    }

    // 8. 多峰非对称前卷海啸巨浪墙（顶脊前钩 >90° 形成真实中空翻卷浪筒，边缘平滑羽化归 0）
    public static void drawDynamicTidalSurface3D(VertexConsumer vc, PoseStack.Pose pose,
                                                 float width, float height, float curlDepth,
                                                 int wSegs, int hSegs, float age, float vScroll,
                                                 int bodyRgb, int crestRgb, int peakAlpha) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1 || wSegs < 2 || hSegs < 2) {
            return;
        }
        Matrix4f m = pose.pose();
        float hw = width * 0.5F;
        float vBase = frac(vScroll);

        for (int j = 0; j < hSegs; j++) {
            float v0 = j / (float) hSegs;
            float v1 = (j + 1) / (float) hSegs;
            float vertFade0 = smoothstep(0.0F, 0.16F, v0) * smoothstep(1.0F, 0.88F, v0);
            float vertFade1 = smoothstep(0.0F, 0.16F, v1) * smoothstep(1.0F, 0.88F, v1);
            int c0 = lerpColor(bodyRgb, crestRgb, Math.min(1.0F, v0 * v0 * 1.15F));
            int c1 = lerpColor(bodyRgb, crestRgb, Math.min(1.0F, v1 * v1 * 1.15F));

            float ang0 = v0 * Mth.PI * 1.18F;
            float ang1 = v1 * Mth.PI * 1.18F;
            float curl0 = Mth.sin(ang0) * curlDepth + (v0 > 0.60F ? (v0 - 0.60F) * curlDepth * 0.85F : 0.0F);
            float curl1 = Mth.sin(ang1) * curlDepth + (v1 > 0.60F ? (v1 - 0.60F) * curlDepth * 0.85F : 0.0F);
            float hook0 = v0 > 0.72F ? (v0 - 0.72F) * (v0 - 0.72F) * height * 1.15F : 0.0F;
            float hook1 = v1 > 0.72F ? (v1 - 0.72F) * (v1 - 0.72F) * height * 1.15F : 0.0F;
            float tv0 = vBase + v0 * 1.6F;
            float tv1 = vBase + v1 * 1.6F;

            for (int i = 0; i < wSegs; i++) {
                float u0 = i / (float) wSegs;
                float u1 = (i + 1) / (float) wSegs;
                float x0 = -hw + width * u0;
                float x1 = -hw + width * u1;

                float side0 = smoothstep(0.0F, 0.12F, u0) * smoothstep(1.0F, 0.88F, u0);
                float side1 = smoothstep(0.0F, 0.12F, u1) * smoothstep(1.0F, 0.88F, u1);

                float arch0 = tidalCrestHeightScale(u0, age);
                float arch1 = tidalCrestHeightScale(u1, age);
                float wave0 = tidalWaveOffset(u0, age);
                float wave1 = tidalWaveOffset(u1, age);

                float y00 = v0 * height * arch0 - hook0 * arch0 + wave0 * v0 * 0.55F;
                float y10 = v0 * height * arch1 - hook0 * arch1 + wave1 * v0 * 0.55F;
                float y01 = v1 * height * arch0 - hook1 * arch0 + wave0 * v1 * 0.55F;
                float y11 = v1 * height * arch1 - hook1 * arch1 + wave1 * v1 * 0.55F;

                float z00 = curl0 * (0.65F + 0.35F * arch0) + wave0 * 0.48F;
                float z10 = curl0 * (0.65F + 0.35F * arch1) + wave1 * 0.48F;
                float z01 = curl1 * (0.65F + 0.35F * arch0) + wave0 * 0.48F;
                float z11 = curl1 * (0.65F + 0.35F * arch1) + wave1 * 0.48F;

                int a00 = (int) (ca * side0 * vertFade0);
                int a10 = (int) (ca * side1 * vertFade0);
                int a01 = (int) (ca * side0 * vertFade1);
                int a11 = (int) (ca * side1 * vertFade1);

                vtx(vc, m, x0, y00, z00, u0 * 2.5F, tv0, r(c0), g(c0), b(c0), a00);
                vtx(vc, m, x1, y10, z10, u1 * 2.5F, tv0, r(c0), g(c0), b(c0), a10);
                vtx(vc, m, x1, y11, z11, u1 * 2.5F, tv1, r(c1), g(c1), b(c1), a11);
                vtx(vc, m, x0, y01, z01, u0 * 2.5F, tv1, r(c1), g(c1), b(c1), a01);
            }
        }
    }

    public static void drawTidalCrestFoam3D(VertexConsumer vc, PoseStack.Pose pose,
                                            float width, float height, float curlDepth,
                                            int segments, float age, float uScroll, float halfBand,
                                            int edgeRgb, int crestRgb, int peakAlpha) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1 || segments < 4) {
            return;
        }
        Matrix4f m = pose.pose();
        float hw = width * 0.5F;
        float vCrest = 0.88F;
        float ang = vCrest * Mth.PI * 1.18F;
        float curl = Mth.sin(ang) * curlDepth + (vCrest - 0.60F) * curlDepth * 0.85F;
        float hook = (vCrest - 0.72F) * (vCrest - 0.72F) * height * 1.15F;
        float uBase = frac(uScroll);
        for (int i = 0; i < segments; i++) {
            float u0 = 0.06F + 0.88F * (i / (float) segments);
            float u1 = 0.06F + 0.88F * ((i + 1) / (float) segments);
            float x0 = -hw + width * u0;
            float x1 = -hw + width * u1;
            float arch0 = tidalCrestHeightScale(u0, age);
            float arch1 = tidalCrestHeightScale(u1, age);
            float w0 = tidalWaveOffset(u0, age);
            float w1 = tidalWaveOffset(u1, age);
            float jagged0 = 0.85F + 0.45F * Math.abs(Mth.sin(u0 * 19.0F + age * 0.14F));
            float jagged1 = 0.85F + 0.45F * Math.abs(Mth.sin(u1 * 19.0F + age * 0.14F));
            float y0 = vCrest * height * arch0 - hook * arch0 + w0 * vCrest * 0.55F;
            float y1 = vCrest * height * arch1 - hook * arch1 + w1 * vCrest * 0.55F;
            float z0 = curl * (0.65F + 0.35F * arch0) + w0 * 0.48F + 0.25F;
            float z1 = curl * (0.65F + 0.35F * arch1) + w1 * 0.48F + 0.25F;
            float env0 = Mth.sin((i / (float) segments) * Mth.PI);
            float env1 = Mth.sin(((i + 1) / (float) segments) * Mth.PI);
            int a0 = (int) (ca * env0);
            int a1 = (int) (ca * env1);
            float tv0 = uBase + u0 * 2.8F;
            float tv1 = uBase + u1 * 2.8F;
            vtx(vc, m, x0, y0 - halfBand * 0.75F, z0 - 0.35F, 0.0F, tv0, r(edgeRgb), g(edgeRgb), b(edgeRgb), 0);
            vtx(vc, m, x1, y1 - halfBand * 0.75F, z1 - 0.35F, 0.0F, tv1, r(edgeRgb), g(edgeRgb), b(edgeRgb), 0);
            vtx(vc, m, x1, y1 + halfBand * jagged1, z1 + 0.48F, 0.65F, tv1, r(crestRgb), g(crestRgb), b(crestRgb), a1);
            vtx(vc, m, x0, y0 + halfBand * jagged0, z0 + 0.48F, 0.65F, tv0, r(crestRgb), g(crestRgb), b(crestRgb), a0);
        }
    }

    // 多峰高低错落锯齿海啸长墙包络（两端平滑落地）
    private static float tidalCrestHeightScale(float u, float age) {
        float env = smoothstep(0.0F, 0.14F, u) * smoothstep(1.0F, 0.86F, u);
        float peaks = 0.52F
                + 0.34F * Mth.sin(u * Mth.PI)
                + 0.24F * Mth.sin(u * 3.1F * Mth.PI + age * 0.08F)
                + 0.14F * Mth.cos(u * 5.3F * Mth.PI - age * 0.05F);
        return env * Math.max(0.28F, peaks);
    }

    private static float tidalWaveOffset(float u, float age) {
        return 0.45F * Mth.sin(u * 9.0F + age * 0.22F) + 0.24F * Mth.cos(u * 17.0F - age * 0.31F);
    }

    // 9. 12 品真 3D 弧面玉莲（每片莲瓣 3x4 曲面内凹外卷，双层错位绽放）
    public static void drawCurvedLotusCrown3D(VertexConsumer vc, PoseStack.Pose pose,
                                              int outerPetals, float radius, float height,
                                              float openFactor, int baseRgb, int tipRgb, int peakAlpha) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1 || outerPetals < 3) {
            return;
        }
        Matrix4f m = pose.pose();
        int innerPetals = Math.max(4, (outerPetals + 1) / 2);
        drawLotusPetalRing(vc, m, outerPetals, 0.0F, radius, height, 0.24F + 0.62F * openFactor, baseRgb, tipRgb, ca, 0.0F);
        drawLotusPetalRing(vc, m, innerPetals, Mth.PI / innerPetals, radius * 0.68F, height * 0.78F,
                0.12F + 0.44F * openFactor, baseRgb, tipRgb, (int) (ca * 0.92F), 0.16F);
    }

    private static void drawLotusPetalRing(VertexConsumer vc, Matrix4f m, int count, float phaseOffset,
                                           float radius, float height, float openRad,
                                           int baseRgb, int tipRgb, int peakAlpha, float yBase) {
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(count);
        float cPhase = Mth.cos(phaseOffset);
        float sPhase = Mth.sin(phaseOffset);
        int uSegs = 2;
        int vSegs = 4;
        float petalBaseR = radius * 0.22F;
        float petalW = radius * (3.25F / Math.max(4, count));

        for (int p = 0; p < count; p++) {
            float cy = circle.cos[p] * cPhase - circle.sin[p] * sPhase;
            float sy = circle.sin[p] * cPhase + circle.cos[p] * sPhase;
            float tilt = 0.28F + openRad;
            float ct = Mth.cos(tilt);
            float st = Mth.sin(tilt);

            for (int iv = 0; iv < vSegs; iv++) {
                float v0 = iv / (float) vSegs;
                float v1 = (iv + 1) / (float) vSegs;
                float w0 = petalW * Mth.sin(Math.max(0.08F, v0) * Mth.PI);
                float w1 = petalW * Mth.sin(Math.min(0.98F, v1) * Mth.PI);
                float cup0 = 0.24F * radius * (v0 - v0 * v0 * 0.55F);
                float cup1 = 0.24F * radius * (v1 - v1 * v1 * 0.55F);
                int rgb0 = lerpColor(baseRgb, tipRgb, v0);
                int rgb1 = lerpColor(baseRgb, tipRgb, v1);
                float aF0 = smoothstep(0.0F, 0.20F, v0) * (v0 > 0.85F ? smoothstep(1.0F, 0.85F, v0) : 1.0F);
                float aF1 = smoothstep(0.0F, 0.20F, v1) * (v1 > 0.85F ? smoothstep(1.0F, 0.85F, v1) : 1.0F);

                for (int iu = 0; iu < uSegs; iu++) {
                    float u0 = iu / (float) uSegs;
                    float u1 = (iu + 1) / (float) uSegs;
                    float lu0 = (u0 - 0.5F) * 2.0F;
                    float lu1 = (u1 - 0.5F) * 2.0F;

                    emitLotusPt(vc, m, cy, sy, ct, st, petalBaseR, yBase, height, lu0 * w0, v0, cup0 + (1.0F - lu0 * lu0) * w0 * 0.35F, u0, 1.0F - v0, rgb0, (int) (peakAlpha * aF0 * (1.0F - 0.28F * lu0 * lu0)));
                    emitLotusPt(vc, m, cy, sy, ct, st, petalBaseR, yBase, height, lu1 * w0, v0, cup0 + (1.0F - lu1 * lu1) * w0 * 0.35F, u1, 1.0F - v0, rgb0, (int) (peakAlpha * aF0 * (1.0F - 0.28F * lu1 * lu1)));
                    emitLotusPt(vc, m, cy, sy, ct, st, petalBaseR, yBase, height, lu1 * w1, v1, cup1 + (1.0F - lu1 * lu1) * w1 * 0.35F, u1, 1.0F - v1, rgb1, (int) (peakAlpha * aF1 * (1.0F - 0.28F * lu1 * lu1)));
                    emitLotusPt(vc, m, cy, sy, ct, st, petalBaseR, yBase, height, lu0 * w1, v1, cup1 + (1.0F - lu0 * lu0) * w1 * 0.35F, u0, 1.0F - v1, rgb1, (int) (peakAlpha * aF1 * (1.0F - 0.28F * lu0 * lu0)));
                }
            }
        }
    }

    private static void emitLotusPt(VertexConsumer vc, Matrix4f m,
                                    float cy, float sy, float ct, float st,
                                    float baseR, float yBase, float h,
                                    float localX, float v, float cup,
                                    float uTex, float vTex, int rgb, int alpha) {
        float ly = v * h * ct + cup * st + yBase;
        float lz = baseR + v * h * st - cup * ct;
        float wx = localX * cy + lz * sy;
        float wz = -localX * sy + lz * cy;
        vtx(vc, m, wx, ly, wz, uTex, vTex, r(rgb), g(rgb), b(rgb), alpha);
    }

    // 10. 三环浑天仪星轨（带倾角与独立角速度的立体斜环）
    public static void drawOrbitalArmillary3D(VertexConsumer coreVc, PoseStack poseStack,
                                               float radius, float age, int segments,
                                               int outerRgb, int innerRgb, int peakAlpha) {
        drawOrbitalArmillary3D(coreVc, poseStack, radius, 0.08F, age, segments, outerRgb, innerRgb, 0xFFFFFDF0, peakAlpha);
    }

    public static void drawOrbitalArmillary3D(VertexConsumer coreVc, PoseStack poseStack,
                                               float radius, float outerHalfW, float age, int segments,
                                               int outerRgb, int innerRgb, int coreRgb, int peakAlpha) {
        int ca = Mth.clamp(peakAlpha, 0, 255);
        if (ca <= 1) {
            return;
        }
        drawTiltedCoreRing(coreVc, poseStack, radius, outerHalfW, segments, 0.0F, 0.0F, -age * 0.025F, outerRgb, ca);
        drawTiltedCoreRing(coreVc, poseStack, radius * 0.80F, outerHalfW * 0.80F, segments, 58.0F * Mth.DEG_TO_RAD, -age * 0.032F, 0.2F, innerRgb, (int) (ca * 0.92F));
        drawTiltedCoreRing(coreVc, poseStack, radius * 0.60F, outerHalfW * 0.68F, segments, -52.0F * Mth.DEG_TO_RAD, age * 0.041F, -0.35F, coreRgb, (int) (ca * 0.88F));
    }

    private static void drawTiltedCoreRing(VertexConsumer vc, PoseStack poseStack,
                                           float radius, float halfW, int segments,
                                           float tiltX, float rotZ, float rotY, int rgb, int alpha) {
        poseStack.pushPose();
        poseStack.last().pose().rotateY(rotY).rotateX(tiltX).rotateZ(rotZ);
        Matrix4f m = poseStack.last().pose();
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(segments);
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        int rr = r(rgb), gg = g(rgb), bb = b(rgb);
        float inner = Math.max(0.05F, radius - halfW);
        float outer = radius + halfW;
        for (int i = 0; i < segments; i++) {
            float c0 = cos[i], s0 = sin[i];
            float c1 = cos[i + 1], s1 = sin[i + 1];
            vtxPC(vc, m, c0 * inner, 0.0F, s0 * inner, rr, gg, bb, 0);
            vtxPC(vc, m, c0 * radius, 0.0F, s0 * radius, rr, gg, bb, alpha);
            vtxPC(vc, m, c1 * radius, 0.0F, s1 * radius, rr, gg, bb, alpha);
            vtxPC(vc, m, c1 * inner, 0.0F, s1 * inner, rr, gg, bb, 0);

            vtxPC(vc, m, c0 * radius, 0.0F, s0 * radius, rr, gg, bb, alpha);
            vtxPC(vc, m, c0 * outer, 0.0F, s0 * outer, rr, gg, bb, 0);
            vtxPC(vc, m, c1 * outer, 0.0F, s1 * outer, rr, gg, bb, 0);
            vtxPC(vc, m, c1 * radius, 0.0F, s1 * radius, rr, gg, bb, alpha);
        }
        poseStack.popPose();
    }

    // 11A. 空间双唇裂隙内渊（单通道 safe，先绘制 softVeil 层）
    public static void drawSpatialRiftAbyss3D(VertexConsumer veilVc, PoseStack.Pose pose,
                                              float height, float maxHalfWidth,
                                              int segments, int abyssRgb, int alpha) {
        int ca = Mth.clamp(alpha, 0, 255);
        if (ca <= 1 || segments < 4) {
            return;
        }
        Matrix4f m = pose.pose();
        int ar = r(abyssRgb), ag = g(abyssRgb), ab = b(abyssRgb);
        float hh = height * 0.5F;
        for (int i = 0; i < segments; i++) {
            float t0 = i / (float) segments;
            float t1 = (i + 1) / (float) segments;
            float y0 = -hh + height * t0;
            float y1 = -hh + height * t1;
            float w0 = maxHalfWidth * (float) Math.pow(Mth.sin(t0 * Mth.PI), 1.4F);
            float w1 = maxHalfWidth * (float) Math.pow(Mth.sin(t1 * Mth.PI), 1.4F);
            int a0 = (int) (ca * Mth.sin(t0 * Mth.PI));
            int a1 = (int) (ca * Mth.sin(t1 * Mth.PI));
            vtx(veilVc, m, -w0, y0, 0.0F, 0.0F, t0, ar, ag, ab, a0);
            vtx(veilVc, m, w0, y0, 0.0F, 1.0F, t0, ar, ag, ab, a0);
            vtx(veilVc, m, w1, y1, 0.0F, 1.0F, t1, ar, ag, ab, a1);
            vtx(veilVc, m, -w1, y1, 0.0F, 0.0F, t1, ar, ag, ab, a1);
        }
    }

    // 11B. 空间双唇裂隙锋缘（单通道 safe，后绘制 lightningCore 层）
    public static void drawSpatialRiftRim3D(VertexConsumer coreVc, PoseStack.Pose pose,
                                            float height, float maxHalfWidth,
                                            int segments, int rimRgb, int alpha) {
        int ca = Mth.clamp(alpha, 0, 255);
        if (ca <= 1 || segments < 4) {
            return;
        }
        Matrix4f m = pose.pose();
        int rr = r(rimRgb), rg = g(rimRgb), rb = b(rimRgb);
        int haloR = Math.min(255, (int) (rr * 0.72F + 40)), haloG = Math.min(255, (int) (rg * 0.80F + 40)), haloB = Math.min(255, rb);
        float hh = height * 0.5F;
        float rimW = Math.max(0.018F, maxHalfWidth * 0.091F);
        float haloW = rimW * 2.4F;
        for (int i = 0; i < segments; i++) {
            float t0 = i / (float) segments;
            float t1 = (i + 1) / (float) segments;
            float y0 = -hh + height * t0;
            float y1 = -hh + height * t1;
            float w0 = maxHalfWidth * (float) Math.pow(Mth.sin(t0 * Mth.PI), 1.4F);
            float w1 = maxHalfWidth * (float) Math.pow(Mth.sin(t1 * Mth.PI), 1.4F);
            float env = Mth.sin(t0 * Mth.PI);
            int aHalo = (int) (ca * env * 0.38F);
            int aRim = Math.min(255, (int) (ca * env * 1.15F));
            drawCoreBeamSegment(coreVc, m, -w0, y0, 0.0F, -w1, y1, 0.0F, haloW, haloW, haloR, haloG, haloB, aHalo);
            drawCoreBeamSegment(coreVc, m, w0, y0, 0.0F, w1, y1, 0.0F, haloW, haloW, haloR, haloG, haloB, aHalo);
            drawCoreBeamSegment(coreVc, m, -w0, y0, 0.0F, -w1, y1, 0.0F, rimW, rimW, rr, rg, rb, aRim);
            drawCoreBeamSegment(coreVc, m, w0, y0, 0.0F, w1, y1, 0.0F, rimW, rimW, rr, rg, rb, aRim);
        }
    }

    // 11. 空间双唇裂隙兼容封装（MC 1.21.1 非固定缓冲严禁交错写双 VC，请优先调用 Abyss + Rim）
    public static void drawSpatialRiftTear3D(VertexConsumer veilVc, VertexConsumer coreVc,
                                             PoseStack.Pose pose, float height, float maxHalfWidth,
                                             int segments, int abyssRgb, int rimRgb, int alpha) {
        drawSpatialRiftAbyss3D(veilVc, pose, height, maxHalfWidth, segments, abyssRgb, alpha);
        drawSpatialRiftRim3D(coreVc, pose, height, maxHalfWidth, segments, rimRgb, alpha);
    }

    // 12. 东方修长古剑 3D 模型（两段式收束剑刃 + 半透外刃包裹细玉白脊 + 微翘短云纹剑格，尖端朝 -Y）
    public static void drawFloatingSwordModel3D(VertexConsumer coreVc, PoseStack.Pose pose,
                                                float length, float bladeWidth,
                                                int bladeRgb, int coreRgb, int guardRgb, int alpha) {
        int ca = Mth.clamp(alpha, 0, 255);
        if (ca <= 1) {
            return;
        }
        Matrix4f m = pose.pose();
        float hw = Math.min(0.16F, bladeWidth * 0.5F);
        float spineW = Math.max(0.014F, hw * 0.24F);
        float thick = Math.max(0.012F, hw * 0.22F);
        float tipY = -length * 0.22F;
        float shoulderY = length * 0.62F;
        float bladeLen = shoulderY - tipY;
        float taperY = tipY + bladeLen * 0.22F;
        float hiltTopY = shoulderY + length * 0.20F;
        float hwTaper = hw * 0.76F;

        int br = r(bladeRgb), bg = g(bladeRgb), bb = b(bladeRgb);
        int cr = r(coreRgb), cg = g(coreRgb), cb = b(coreRgb);
        int gr = r(guardRgb), gg = g(guardRgb), gb = b(guardRgb);
        int edgeA = (int) (ca * 0.55F);
        int ridgeA = (int) (ca * 0.94F);

        // 下段 78% 微收长刃（两侧半透 bladeRgb，中脊玉白 coreRgb）
        emitBladeSegment(coreVc, m, hw, hwTaper, thick, shoulderY, taperY, br, bg, bb, cr, cg, cb, edgeA, ridgeA);
        // 上段 22% 锐锋收尖
        emitDiamondFace(coreVc, m, hwTaper, thick * 0.85F, taperY, tipY, br, bg, bb, cr, cg, cb, edgeA, ridgeA);
        // 极细剑脊贯通
        drawCoreBeamSegment(coreVc, m, 0.0F, tipY + 0.03F, 0.0F, 0.0F, shoulderY, 0.0F, spineW, spineW, cr, cg, cb, ridgeA);
        // 修长剑柄
        drawCoreBeamSegment(coreVc, m, 0.0F, shoulderY, 0.0F, 0.0F, hiltTopY, 0.0F, hw * 0.24F, hw * 0.18F, gr, gg, gb, (int) (ca * 0.85F));
        // 优雅微翘短云纹剑格（半宽 0.85 * bladeWidth，粗细减半）
        float gw = Math.max(0.08F, bladeWidth * 0.85F);
        float guardH = Math.max(0.014F, hw * 0.16F);
        drawCoreBeamSegment(coreVc, m, -gw, shoulderY + guardH * 1.4F, 0.0F, 0.0F, shoulderY, 0.0F, guardH, guardH * 1.25F, gr, gg, gb, (int) (ca * 0.88F));
        drawCoreBeamSegment(coreVc, m, 0.0F, shoulderY, 0.0F, gw, shoulderY + guardH * 1.4F, 0.0F, guardH * 1.25F, guardH, gr, gg, gb, (int) (ca * 0.88F));
    }

    private static void emitBladeSegment(VertexConsumer vc, Matrix4f m,
                                         float hwTop, float hwBot, float thick, float yTop, float yBot,
                                         int br, int bg, int bb, int cr, int cg, int cb, int edgeA, int ridgeA) {
        float tBot = thick * 0.85F;
        vtxPC(vc, m, -hwTop, yTop, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, 0.0F, yTop, thick, cr, cg, cb, ridgeA);
        vtxPC(vc, m, 0.0F, yBot, tBot, cr, cg, cb, ridgeA);
        vtxPC(vc, m, -hwBot, yBot, 0.0F, br, bg, bb, edgeA);

        vtxPC(vc, m, 0.0F, yTop, thick, cr, cg, cb, ridgeA);
        vtxPC(vc, m, hwTop, yTop, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, hwBot, yBot, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, 0.0F, yBot, tBot, cr, cg, cb, ridgeA);

        vtxPC(vc, m, hwTop, yTop, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, 0.0F, yTop, -thick, cr, cg, cb, ridgeA);
        vtxPC(vc, m, 0.0F, yBot, -tBot, cr, cg, cb, ridgeA);
        vtxPC(vc, m, hwBot, yBot, 0.0F, br, bg, bb, edgeA);

        vtxPC(vc, m, 0.0F, yTop, -thick, cr, cg, cb, ridgeA);
        vtxPC(vc, m, -hwTop, yTop, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, -hwBot, yBot, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, 0.0F, yBot, -tBot, cr, cg, cb, ridgeA);
    }

    private static void emitDiamondFace(VertexConsumer vc, Matrix4f m,
                                        float hw, float thick, float yTop, float yTip,
                                        int br, int bg, int bb, int cr, int cg, int cb, int edgeA, int ridgeA) {
        int tipA = (int) (ridgeA * 0.92F);
        vtxPC(vc, m, -hw, yTop, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, 0.0F, yTop, thick, cr, cg, cb, ridgeA);
        vtxPC(vc, m, 0.0F, yTip, 0.0F, cr, cg, cb, tipA);
        vtxPC(vc, m, 0.0F, yTip, 0.0F, cr, cg, cb, tipA);

        vtxPC(vc, m, 0.0F, yTop, thick, cr, cg, cb, ridgeA);
        vtxPC(vc, m, hw, yTop, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, 0.0F, yTip, 0.0F, cr, cg, cb, tipA);
        vtxPC(vc, m, 0.0F, yTip, 0.0F, cr, cg, cb, tipA);

        vtxPC(vc, m, hw, yTop, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, 0.0F, yTop, -thick, cr, cg, cb, ridgeA);
        vtxPC(vc, m, 0.0F, yTip, 0.0F, cr, cg, cb, tipA);
        vtxPC(vc, m, 0.0F, yTip, 0.0F, cr, cg, cb, tipA);

        vtxPC(vc, m, 0.0F, yTop, -thick, cr, cg, cb, ridgeA);
        vtxPC(vc, m, -hw, yTop, 0.0F, br, bg, bb, edgeA);
        vtxPC(vc, m, 0.0F, yTip, 0.0F, cr, cg, cb, tipA);
        vtxPC(vc, m, 0.0F, yTip, 0.0F, cr, cg, cb, tipA);
    }

    private static int nextRand(int state) {
        int s = state * 747796405 + 0xAC564B05;
        int w = ((s >>> ((s >>> 28) + 4)) ^ s) * 277803737;
        return (w >>> 22) ^ w;
    }

    public static void vtx(VertexConsumer vc, Matrix4f m,
                           float x, float y, float z,
                           float u, float v,
                           int r, int g, int b, int a) {
        vc.addVertex(m, x, y, z)
                .setColor(Mth.clamp(r, 0, 255), Mth.clamp(g, 0, 255), Mth.clamp(b, 0, 255), Mth.clamp(a, 0, 255))
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_LIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    public static void vtxPC(VertexConsumer vc, Matrix4f m,
                             float x, float y, float z,
                             int r, int g, int b, int a) {
        vc.addVertex(m, x, y, z)
                .setColor(Mth.clamp(r, 0, 255), Mth.clamp(g, 0, 255), Mth.clamp(b, 0, 255), Mth.clamp(a, 0, 255));
    }
}
