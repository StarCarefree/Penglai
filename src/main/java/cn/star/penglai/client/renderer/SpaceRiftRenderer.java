package cn.star.penglai.client.renderer;

import cn.star.penglai.Penglai;
import cn.star.penglai.rift.SpaceRiftEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SpaceRiftRenderer extends EntityRenderer<SpaceRiftEntity> {
    private static final ResourceLocation GLOW_TEX = Penglai.id("textures/entity/space_rift_glow.png");
    private static final ResourceLocation CORE_TEX = Penglai.id("textures/entity/space_rift_core.png");
    private static final int RING_SEGMENTS = 32;
    private static final RenderTrigCache.UnitCircle RING_CIRCLE = RenderTrigCache.circle(RING_SEGMENTS);
    private static final float[] RING_ANGLE_2 = new float[RING_SEGMENTS + 1];
    private static final float[] RING_ANGLE_5 = new float[RING_SEGMENTS + 1];
    private static final ThreadLocal<Vector3f> NORMAL_SCRATCH = ThreadLocal.withInitial(Vector3f::new);

    static {
        for (int i = 0; i <= RING_SEGMENTS; i++) {
            float ang = i * Mth.TWO_PI / RING_SEGMENTS;
            RING_ANGLE_2[i] = ang * 2.0F;
            RING_ANGLE_5[i] = ang * 5.0F;
        }
    }

    public SpaceRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.shadowStrength = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(SpaceRiftEntity entity) {
        return CORE_TEX;
    }

    @Override
    public void render(SpaceRiftEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        SpaceRiftEntity.RiftType type = entity.getRiftType();
        int stage = entity.getStage();
        float age = entity.getAnimationAge(partialTick);
        float pulse = 1.0F + 0.055F * Mth.sin(age * (type == SpaceRiftEntity.RiftType.UNSTABLE ? 0.19F : 0.085F));

        float coreW;
        float coreH;
        float ringRadius;
        float ringThickness;
        int outerR, outerG, outerB, outerA;
        int midR, midG, midB, midA;
        int innerR, innerG, innerB, innerA;
        int ringR, ringG, ringB, ringA;
        int ring2R, ring2G, ring2B, ring2A;

        switch (type) {
            case UNSTABLE -> {
                coreW = 0.85F * pulse;
                coreH = 2.35F * pulse;
                ringRadius = 1.15F;
                ringThickness = 0.11F;
                outerR = 96; outerG = 28; outerB = 148; outerA = 145;
                midR = 54; midG = 14; midB = 92; midA = 215;
                innerR = 16; innerG = 4; innerB = 28; innerA = 245;
                ringR = 148; ringG = 66; ringB = 212; ringA = 175;
                ring2R = 92; ring2G = 18; ring2B = 160; ring2A = 140;
            }
            case RETURN -> {
                coreW = 1.18F * pulse;
                coreH = 2.75F * pulse;
                ringRadius = 1.48F;
                ringThickness = 0.11F;
                outerR = 110; outerG = 228; outerB = 224; outerA = 135;
                midR = 148; midG = 242; midB = 236; midA = 195;
                innerR = 240; innerG = 255; innerB = 253; innerA = 240;
                ringR = 122; ringG = 234; ringB = 228; ringA = 170;
                ring2R = 204; ring2G = 250; ring2B = 244; ring2A = 140;
            }
            default -> {
                float t = stage == 2 ? 1.0F : (stage == 1 ? 0.56F : 0.24F);
                coreW = Mth.lerp(t, 0.30F, 1.18F) * pulse;
                coreH = Mth.lerp(t, 1.65F, 2.75F) * pulse;
                ringRadius = Mth.lerp(t, 0.78F, 1.52F);
                ringThickness = Mth.lerp(t, 0.065F, 0.115F);
                outerR = 118; outerG = 222; outerB = 204; outerA = (int) Mth.lerp(t, 95, 145);
                midR = 168; midG = 240; midB = 228; midA = (int) Mth.lerp(t, 155, 205);
                innerR = 244; innerG = 255; innerB = 252; innerA = 245;
                ringR = 126; ringG = 228; ringB = 208; ringA = (int) Mth.lerp(t, 125, 185);
                ring2R = 224; ring2G = 246; ring2B = 226; ring2A = (int) Mth.lerp(t, 110, 155);
            }
        }

        float centerY = entity.getBbHeight() * 0.5F + 0.08F * Mth.sin(age * 0.055F);
        Quaternionf camRot = this.entityRenderDispatcher.cameraOrientation();
        boolean unstable = type == SpaceRiftEntity.RiftType.UNSTABLE;

        poseStack.pushPose();
        poseStack.translate(0.0F, centerY, 0.0F);

        // 1. 面向相机的外层软光雾晕
        poseStack.pushPose();
        poseStack.mulPose(camRot);
        VertexConsumer glowConsumer = buffer.getBuffer(ClientRenderCaches.translucentEmissive(GLOW_TEX));
        float haloW = coreW * 2.15F;
        float haloH = coreH * 1.32F;
        drawQuad(glowConsumer, poseStack.last(), haloW, haloH, -0.05F, outerR, outerG, outerB, outerA / 2);
        poseStack.popPose();

        // 2. 旋转多层光环（不受 Billboard 锁定，更有空间立体感）
        float spin1 = age * (unstable ? 2.4F : 0.9F);
        float spin2 = -age * (unstable ? 3.1F : 1.15F);
        float tilt = unstable ? 28.0F : 16.0F;

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(spin1));
        poseStack.mulPose(Axis.XP.rotationDegrees(tilt));
        drawRing(glowConsumer, poseStack.last(), ringRadius, ringThickness, ringR, ringG, ringB, ringA, age * 0.08F, unstable);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(spin2 + 65.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(tilt * 1.4F));
        drawRing(glowConsumer, poseStack.last(), ringRadius * 0.82F, ringThickness * 0.78F, ring2R, ring2G, ring2B, ring2A,
                -age * 0.06F, unstable);
        poseStack.popPose();

        // 3. 环绕微星屑
        int moteCount = type == SpaceRiftEntity.RiftType.STABLE ? (4 + stage * 2) : 6;
        float moteStep = Mth.TWO_PI / moteCount;
        float moteBase = age * 0.032F;
        for (int i = 0; i < moteCount; i++) {
            float angle = moteBase + i * moteStep;
            float r = ringRadius * (0.95F + 0.14F * Mth.sin(age * 0.07F + i * 1.7F));
            float mx = Mth.cos(angle) * r;
            float my = 0.35F * Mth.sin(age * 0.06F + i * 2.1F);
            float mz = Mth.sin(angle) * r;
            poseStack.pushPose();
            poseStack.translate(mx, my, mz);
            poseStack.mulPose(camRot);
            drawQuad(glowConsumer, poseStack.last(), 0.22F, 0.22F, 0.0F, innerR, innerG, innerB, 215);
            poseStack.popPose();
        }

        // 4. 面向相机的多层竖直空间裂隙核心
        poseStack.pushPose();
        poseStack.mulPose(camRot);
        if (unstable) {
            float jitter = 0.025F * Mth.sin(age * 0.9F);
            poseStack.translate(jitter, 0.0F, 0.0F);
        }
        VertexConsumer coreConsumer = buffer.getBuffer(ClientRenderCaches.translucentEmissive(CORE_TEX));
        PoseStack.Pose corePose = poseStack.last();
        drawQuad(coreConsumer, corePose, coreW * 1.38F, coreH * 1.12F, 0.01F, outerR, outerG, outerB, outerA);
        drawQuad(coreConsumer, corePose, coreW, coreH, 0.02F, midR, midG, midB, midA);
        drawQuad(coreConsumer, corePose, coreW * 0.56F, coreH * 0.86F, 0.03F, innerR, innerG, innerB, innerA);
        poseStack.popPose();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void drawQuad(VertexConsumer consumer, PoseStack.Pose pose,
                                 float width, float height, float z,
                                 int r, int g, int b, int a) {
        Matrix4f mat = pose.pose();
        Vector3f n = pose.transformNormal(0.0F, 0.0F, 1.0F, NORMAL_SCRATCH.get());
        float nx = n.x, ny = n.y, nz = n.z;
        float hw = width * 0.5F;
        float hh = height * 0.5F;

        consumer.addVertex(mat, -hw, -hh, z).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
        consumer.addVertex(mat, hw, -hh, z).setColor(r, g, b, a).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
        consumer.addVertex(mat, hw, hh, z).setColor(r, g, b, a).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
        consumer.addVertex(mat, -hw, hh, z).setColor(r, g, b, a).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);

        // 双面绘制，避免视角切换或光影包开启背面剔除时裂隙消失
        consumer.addVertex(mat, -hw, hh, z).setColor(r, g, b, a).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
        consumer.addVertex(mat, hw, hh, z).setColor(r, g, b, a).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
        consumer.addVertex(mat, hw, -hh, z).setColor(r, g, b, a).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
        consumer.addVertex(mat, -hw, -hh, z).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
    }

    private static void drawRing(VertexConsumer consumer, PoseStack.Pose pose,
                                 float radius, float thickness,
                                 int r, int g, int b, int a,
                                 float phase, boolean jagged) {
        Matrix4f mat = pose.pose();
        Vector3f n = pose.transformNormal(0.0F, 1.0F, 0.0F, NORMAL_SCRATCH.get());
        float nx = n.x, ny = n.y, nz = n.z;
        float innerR = radius - thickness * 0.5F;
        float outerR = radius + thickness * 0.5F;
        float[] cos = RING_CIRCLE.cos;
        float[] sin = RING_CIRCLE.sin;
        float phase2 = phase * 2.0F;

        float wave0 = jagged ? 0.08F * Mth.sin(RING_ANGLE_5[0] + phase2) : 0.0F;
        int alpha0 = Mth.clamp((int) (a * (0.55F + 0.45F * Mth.sin(RING_ANGLE_2[0] + phase))), 0, 255);
        float xi0 = cos[0] * (innerR + wave0);
        float zi0 = sin[0] * (innerR + wave0);
        float xo0 = cos[0] * (outerR + wave0);
        float zo0 = sin[0] * (outerR + wave0);

        for (int i = 0; i < RING_SEGMENTS; i++) {
            int next = i + 1;
            float wave1 = jagged ? 0.08F * Mth.sin(RING_ANGLE_5[next] + phase2) : 0.0F;
            int alpha1 = Mth.clamp((int) (a * (0.55F + 0.45F * Mth.sin(RING_ANGLE_2[next] + phase))), 0, 255);
            float c1 = cos[next];
            float s1 = sin[next];
            float xi1 = c1 * (innerR + wave1);
            float zi1 = s1 * (innerR + wave1);
            float xo1 = c1 * (outerR + wave1);
            float zo1 = s1 * (outerR + wave1);

            // 使用贴图中心亮区 (0.5, 0.5) 保证环带平滑发光不被圆形边缘截断
            consumer.addVertex(mat, xi0, 0.0F, zi0).setColor(r, g, b, alpha0).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
            consumer.addVertex(mat, xo0, 0.0F, zo0).setColor(r, g, b, alpha0).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
            consumer.addVertex(mat, xo1, 0.0F, zo1).setColor(r, g, b, alpha1).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
            consumer.addVertex(mat, xi1, 0.0F, zi1).setColor(r, g, b, alpha1).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);

            consumer.addVertex(mat, xi1, 0.0F, zi1).setColor(r, g, b, alpha1).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
            consumer.addVertex(mat, xo1, 0.0F, zo1).setColor(r, g, b, alpha1).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
            consumer.addVertex(mat, xo0, 0.0F, zo0).setColor(r, g, b, alpha0).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
            consumer.addVertex(mat, xi0, 0.0F, zi0).setColor(r, g, b, alpha0).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);

            xi0 = xi1;
            zi0 = zi1;
            xo0 = xo1;
            zo0 = zo1;
            alpha0 = alpha1;
        }
    }
}
