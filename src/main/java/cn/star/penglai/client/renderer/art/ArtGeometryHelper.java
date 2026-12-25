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

    public static void drawBillboardQuad(VertexConsumer vc, PoseStack.Pose pose,
                                         float w, float h, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        float hw = w * 0.5F;
        float hh = h * 0.5F;
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        vertex(vc, m, -hw, -hh, 0.0F, 0.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, hw, -hh, 0.0F, 1.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, hw, hh, 0.0F, 1.0F, 0.0F, red, green, blue, ca);
        vertex(vc, m, -hw, hh, 0.0F, 0.0F, 0.0F, red, green, blue, ca);
    }

    public static void drawFlatDisc(VertexConsumer vc, PoseStack.Pose pose,
                                    float radius, float y, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        // 双面绘制防止从底部或掠角视角剔除
        vertex(vc, m, -radius, y, -radius, 0.0F, 0.0F, red, green, blue, ca);
        vertex(vc, m, -radius, y, radius, 0.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, radius, y, radius, 1.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, radius, y, -radius, 1.0F, 0.0F, red, green, blue, ca);

        vertex(vc, m, -radius, y, radius, 0.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, -radius, y, -radius, 0.0F, 0.0F, red, green, blue, ca);
        vertex(vc, m, radius, y, -radius, 1.0F, 0.0F, red, green, blue, ca);
        vertex(vc, m, radius, y, radius, 1.0F, 1.0F, red, green, blue, ca);
    }

    public static void drawRing(VertexConsumer vc, PoseStack.Pose pose,
                                float radius, float thickness, float y, int segments, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        float inner = Math.max(0.05F, radius - thickness);
        float outer = radius + thickness;
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(segments);
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        for (int i = 0; i < segments; i++) {
            float c0 = cos[i], s0 = sin[i];
            float c1 = cos[i + 1], s1 = sin[i + 1];
            float xi0 = c0 * inner, zi0 = s0 * inner;
            float xo0 = c0 * outer, zo0 = s0 * outer;
            float xi1 = c1 * inner, zi1 = s1 * inner;
            float xo1 = c1 * outer, zo1 = s1 * outer;

            vertex(vc, m, xi0, y, zi0, 0.0F, 0.0F, red, green, blue, ca);
            vertex(vc, m, xo0, y, zo0, 0.0F, 1.0F, red, green, blue, ca);
            vertex(vc, m, xo1, y, zo1, 1.0F, 1.0F, red, green, blue, ca);
            vertex(vc, m, xi1, y, zi1, 1.0F, 0.0F, red, green, blue, ca);

            vertex(vc, m, xo0, y, zo0, 0.0F, 1.0F, red, green, blue, ca);
            vertex(vc, m, xi0, y, zi0, 0.0F, 0.0F, red, green, blue, ca);
            vertex(vc, m, xi1, y, zi1, 1.0F, 0.0F, red, green, blue, ca);
            vertex(vc, m, xo1, y, zo1, 1.0F, 1.0F, red, green, blue, ca);
        }
    }

    public static void drawCylinderBeam(VertexConsumer vc, PoseStack.Pose pose,
                                        float radiusBottom, float radiusTop, float height,
                                        int segments, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        int topA = Mth.clamp(alpha / 3, 0, 255);
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(segments);
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        float[] u = circle.u;
        for (int i = 0; i < segments; i++) {
            float c0 = cos[i], s0 = sin[i];
            float c1 = cos[i + 1], s1 = sin[i + 1];
            float u0 = u[i], u1 = u[i + 1];
            vertex(vc, m, c0 * radiusBottom, 0.0F, s0 * radiusBottom, u0, 1.0F, red, green, blue, ca);
            vertex(vc, m, c1 * radiusBottom, 0.0F, s1 * radiusBottom, u1, 1.0F, red, green, blue, ca);
            vertex(vc, m, c1 * radiusTop, height, s1 * radiusTop, u1, 0.0F, red, green, blue, topA);
            vertex(vc, m, c0 * radiusTop, height, s0 * radiusTop, u0, 0.0F, red, green, blue, topA);
        }
    }

    public static void drawSwordBlade(VertexConsumer vc, PoseStack.Pose pose,
                                      float width, float length, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        float hw = width * 0.5F;
        // 交叉双片构成饱满立体剑影
        vertex(vc, m, -hw, 0.0F, 0.0F, 0.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, hw, 0.0F, 0.0F, 1.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, hw * 0.25F, length, 0.0F, 0.7F, 0.0F, 255, 255, 255, ca);
        vertex(vc, m, -hw * 0.25F, length, 0.0F, 0.3F, 0.0F, 255, 255, 255, ca);

        vertex(vc, m, 0.0F, 0.0F, -hw, 0.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, 0.0F, 0.0F, hw, 1.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, 0.0F, length, hw * 0.25F, 0.7F, 0.0F, 255, 255, 255, ca);
        vertex(vc, m, 0.0F, length, -hw * 0.25F, 0.3F, 0.0F, 255, 255, 255, ca);
    }

    public static void drawLotusBloom(VertexConsumer vc, PoseStack poseStack,
                                      int petalsPerRing, float radius, float height,
                                      float openFactor, int rgb, int alpha) {
        // 局部空间直接展开 RY(yaw)*T(0,ty,tz)*RX(tilt)，等价于逐瓣 pushPose+mulPose 且零堆分配
        Matrix4f m = poseStack.last().pose();
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        RenderTrigCache.UnitCircle doubleRing = RenderTrigCache.circle(petalsPerRing * 2);
        float[] cosArr = doubleRing.cos;
        float[] sinArr = doubleRing.sin;

        for (int ring = 0; ring < 2; ring++) {
            float scale = ring == 0 ? 1.0F : 0.72F;
            float tiltRad = (ring == 0 ? (28.0F + openFactor * 42.0F) : (14.0F + openFactor * 30.0F)) * Mth.DEG_TO_RAD;
            float ct = Mth.cos(tiltRad);
            float st = Mth.sin(tiltRad);

            float ty = ring * 0.18F;
            float tz = radius * 0.18F * scale;
            float width = radius * 0.56F * scale;
            float ph = height * scale;
            float hw = width * 0.5F;
            float topHw = hw * 0.85F;
            float bend = width * 0.35F;
            float bzLocal = bend * 0.2F;

            // 底边两点经 RX(tilt)+T 后的 y/z 相同，顶边两点同理
            float by = -bzLocal * st + ty;
            float bz = bzLocal * ct + tz;
            float tipY = ph * ct + bend * st + ty;
            float tipZ = ph * st - bend * ct + tz;

            for (int i = 0; i < petalsPerRing; i++) {
                int idx = i * 2 + ring;
                float cy = cosArr[idx];
                float sy = sinArr[idx];

                float x0 = -hw * cy + bz * sy;
                float z0 = hw * sy + bz * cy;
                float x1 = hw * cy + bz * sy;
                float z1 = -hw * sy + bz * cy;
                float x2 = topHw * cy + tipZ * sy;
                float z2 = -topHw * sy + tipZ * cy;
                float x3 = -topHw * cy + tipZ * sy;
                float z3 = topHw * sy + tipZ * cy;

                vertex(vc, m, x0, by, z0, 0.0F, 1.0F, red, green, blue, ca);
                vertex(vc, m, x1, by, z1, 1.0F, 1.0F, red, green, blue, ca);
                vertex(vc, m, x2, tipY, z2, 1.0F, 0.0F, 255, 255, 255, ca);
                vertex(vc, m, x3, tipY, z3, 0.0F, 0.0F, 255, 255, 255, ca);

                vertex(vc, m, x1, by, z1, 1.0F, 1.0F, red, green, blue, ca);
                vertex(vc, m, x0, by, z0, 0.0F, 1.0F, red, green, blue, ca);
                vertex(vc, m, x3, tipY, z3, 0.0F, 0.0F, 255, 255, 255, ca);
                vertex(vc, m, x2, tipY, z2, 1.0F, 0.0F, 255, 255, 255, ca);
            }
        }
    }

    public static void drawPetalQuad(VertexConsumer vc, PoseStack.Pose pose,
                                     float width, float height, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        float hw = width * 0.5F;
        float bend = width * 0.35F;
        vertex(vc, m, -hw, 0.0F, bend * 0.2F, 0.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, hw, 0.0F, bend * 0.2F, 1.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, hw * 0.85F, height, -bend, 1.0F, 0.0F, 255, 255, 255, ca);
        vertex(vc, m, -hw * 0.85F, height, -bend, 0.0F, 0.0F, 255, 255, 255, ca);

        vertex(vc, m, hw, 0.0F, bend * 0.2F, 1.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, -hw, 0.0F, bend * 0.2F, 0.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, -hw * 0.85F, height, -bend, 0.0F, 0.0F, 255, 255, 255, ca);
        vertex(vc, m, hw * 0.85F, height, -bend, 1.0F, 0.0F, 255, 255, 255, ca);
    }

    public static void drawCurvedWave(VertexConsumer vc, PoseStack.Pose pose,
                                      float width, float height, float depth, int slices, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        float hw = width * 0.5F;
        RenderTrigCache.WaveProfile profile = RenderTrigCache.wave(slices);
        float[] ts = profile.t;
        float[] sins = profile.sinCurve;
        for (int i = 0; i < slices; i++) {
            float t0 = ts[i];
            float t1 = ts[i + 1];
            float y0 = t0 * height;
            float y1 = t1 * height;
            float z0 = sins[i] * depth;
            float z1 = sins[i + 1] * depth;
            vertex(vc, m, -hw, y0, z0, 0.0F, t0, red, green, blue, ca);
            vertex(vc, m, hw, y0, z0, 1.0F, t0, red, green, blue, ca);
            vertex(vc, m, hw, y1, z1, 1.0F, t1, 225, 252, 255, ca);
            vertex(vc, m, -hw, y1, z1, 0.0F, t1, 225, 252, 255, ca);

            vertex(vc, m, hw, y0, z0, 1.0F, t0, red, green, blue, ca);
            vertex(vc, m, -hw, y0, z0, 0.0F, t0, red, green, blue, ca);
            vertex(vc, m, -hw, y1, z1, 0.0F, t1, 225, 252, 255, ca);
            vertex(vc, m, hw, y1, z1, 1.0F, t1, 225, 252, 255, ca);
        }
    }

    public static void drawRibbonLine(VertexConsumer vc, PoseStack.Pose pose,
                                      float x0, float y0, float z0,
                                      float x1, float y1, float z1,
                                      float halfWidth, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        vertex(vc, m, x0, y0 - halfWidth, z0, 0.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, x1, y1 - halfWidth, z1, 1.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, x1, y1 + halfWidth, z1, 1.0F, 0.0F, 255, 255, 255, ca);
        vertex(vc, m, x0, y0 + halfWidth, z0, 0.0F, 0.0F, 255, 255, 255, ca);

        vertex(vc, m, x0 - halfWidth, y0, z0, 0.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, x1 - halfWidth, y1, z1, 1.0F, 1.0F, red, green, blue, ca);
        vertex(vc, m, x1 + halfWidth, y1, z1, 1.0F, 0.0F, 255, 255, 255, ca);
        vertex(vc, m, x0 + halfWidth, y0, z0, 0.0F, 0.0F, 255, 255, 255, ca);
    }

    public static void drawBoxPrism(VertexConsumer vc, PoseStack.Pose pose,
                                    float halfW, float height, float halfD, int rgb, int alpha) {
        Matrix4f m = pose.pose();
        int red = r(rgb);
        int green = g(rgb);
        int blue = b(rgb);
        int ca = Mth.clamp(alpha, 0, 255);
        // 前后左右底顶六面体（用于青石障、巨指玉柱、古印实体）
        vertex(vc, m, -halfW, 0, halfD, 0, 1, red, green, blue, ca);
        vertex(vc, m, halfW, 0, halfD, 1, 1, red, green, blue, ca);
        vertex(vc, m, halfW, height, halfD, 1, 0, red, green, blue, ca);
        vertex(vc, m, -halfW, height, halfD, 0, 0, red, green, blue, ca);

        vertex(vc, m, halfW, 0, -halfD, 0, 1, red, green, blue, ca);
        vertex(vc, m, -halfW, 0, -halfD, 1, 1, red, green, blue, ca);
        vertex(vc, m, -halfW, height, -halfD, 1, 0, red, green, blue, ca);
        vertex(vc, m, halfW, height, -halfD, 0, 0, red, green, blue, ca);

        vertex(vc, m, -halfW, 0, -halfD, 0, 1, red, green, blue, ca);
        vertex(vc, m, -halfW, 0, halfD, 1, 1, red, green, blue, ca);
        vertex(vc, m, -halfW, height, halfD, 1, 0, red, green, blue, ca);
        vertex(vc, m, -halfW, height, -halfD, 0, 0, red, green, blue, ca);

        vertex(vc, m, halfW, 0, halfD, 0, 1, red, green, blue, ca);
        vertex(vc, m, halfW, 0, -halfD, 1, 1, red, green, blue, ca);
        vertex(vc, m, halfW, height, -halfD, 1, 0, red, green, blue, ca);
        vertex(vc, m, halfW, height, halfD, 0, 0, red, green, blue, ca);

        vertex(vc, m, -halfW, height, halfD, 0, 1, red, green, blue, ca);
        vertex(vc, m, halfW, height, halfD, 1, 1, red, green, blue, ca);
        vertex(vc, m, halfW, height, -halfD, 1, 0, red, green, blue, ca);
        vertex(vc, m, -halfW, height, -halfD, 0, 0, red, green, blue, ca);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m,
                               float x, float y, float z,
                               float u, float v,
                               int r, int g, int b, int a) {
        vc.addVertex(m, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_LIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }
}
