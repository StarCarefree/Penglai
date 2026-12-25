package cn.star.penglai.client.renderer.tribulation;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.RenderTrigCache;
import cn.star.penglai.tribulation.TribulationLightningEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class TribulationLightningRenderer extends EntityRenderer<TribulationLightningEntity> {
    private static final ResourceLocation PILLAR_GEO = Penglai.id("geo/entity/effect/fx_tribulation_zixiao_pillar.geo.json");
    private static final ResourceLocation PILLAR_TEX = Penglai.id("textures/entity/effect/fx_tribulation_zixiao_pillar.png");
    private static final ResourceLocation PILLAR_ANIM = Penglai.id("animations/entity/effect/fx_tribulation_zixiao_pillar.animation.json");
    // 复用既有柔光贴图并居中取样，确保无外部资产依赖也可高雅渲染
    private static final ResourceLocation GLOW_TEX = Penglai.id("textures/entity/space_rift_glow.png");
    private static final int SEGMENTS = 24;
    private static final int PILLAR_SIDES = 8;
    private static final RenderTrigCache.UnitCircle RING_CIRCLE = RenderTrigCache.circle(SEGMENTS);
    private static final RenderTrigCache.UnitCircle PILLAR_CIRCLE = RenderTrigCache.circle(PILLAR_SIDES);
    private static final ThreadLocal<Vector3f> NORMAL_SCRATCH = ThreadLocal.withInitial(Vector3f::new);
    private static volatile int cachedGeneration = -1;
    private static volatile boolean hasPillarGeoAssets = false;

    private final EntityRendererProvider.Context context;
    private @Nullable GeoEntityRenderer<TribulationLightningEntity> geoDelegate;

    public TribulationLightningRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
        this.shadowRadius = 0.0F;
        this.shadowStrength = 0.0F;
    }

    private boolean isPillarGeoReady() {
        int gen = ClientRenderCaches.resourceGeneration();
        if (cachedGeneration != gen) {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getResourceManager() == null) {
                return false;
            }
            hasPillarGeoAssets = mc.getResourceManager().getResource(PILLAR_TEX).isPresent();
            cachedGeneration = gen;
        }
        return hasPillarGeoAssets
                && GeckoLibCache.getBakedModels().containsKey(PILLAR_GEO)
                && GeckoLibCache.getBakedAnimations().containsKey(PILLAR_ANIM);
    }

    private GeoEntityRenderer<TribulationLightningEntity> getOrCreateGeoDelegate() {
        if (geoDelegate == null) {
            geoDelegate = new GeoEntityRenderer<>(context, new GeoModel<TribulationLightningEntity>() {
                @Override
                public ResourceLocation getModelResource(TribulationLightningEntity animatable) {
                    return PILLAR_GEO;
                }

                @Override
                public ResourceLocation getTextureResource(TribulationLightningEntity animatable) {
                    return PILLAR_TEX;
                }

                @Override
                public ResourceLocation getAnimationResource(TribulationLightningEntity animatable) {
                    return PILLAR_ANIM;
                }

                @Override
                public RenderType getRenderType(TribulationLightningEntity animatable, ResourceLocation texture) {
                    return ClientRenderCaches.translucentEmissive(texture);
                }
            }) {
                @Override
                protected void applyRotations(TribulationLightningEntity animatable, PoseStack poseStack,
                                              float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
                }
            };
        }
        return geoDelegate;
    }

    public static void clearGeoCache() {
        cachedGeneration = -1;
        hasPillarGeoAssets = false;
    }

    @Override
    public ResourceLocation getTextureLocation(TribulationLightningEntity entity) {
        return isPillarGeoReady() && !entity.isWarning() ? PILLAR_TEX : GLOW_TEX;
    }

    @Override
    public void render(TribulationLightningEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.tickCount + partialTick;
        float duration = Math.max(1.0F, entity.getDurationTicks());
        float progress = Mth.clamp(age / duration, 0.0F, 1.0F);
        int wave = entity.getWaveIndex();
        float radius = entity.getEffectRadius();
        boolean isFinalTier = wave >= 6;

        poseStack.pushPose();
        if (entity.isWarning()) {
            VertexConsumer vc = buffer.getBuffer(ClientRenderCaches.translucentEmissive(GLOW_TEX));
            renderWarningRing(vc, poseStack, progress, age, radius, isFinalTier);
        } else {
            if (isPillarGeoReady()) {
                float xz = Mth.clamp(radius / 1.7F, 0.85F, 3.5F);
                float y = Mth.clamp(Math.max(4.5F, radius * 2.2F), 4.5F, 9.5F);
                poseStack.scale(xz, y, xz);
                getOrCreateGeoDelegate().render(entity, entityYaw, partialTick, poseStack, buffer, LightTexture.FULL_BRIGHT);
            } else {
                VertexConsumer vc = buffer.getBuffer(ClientRenderCaches.translucentEmissive(GLOW_TEX));
                renderLightningPillar(vc, poseStack, progress, age, radius, wave, isFinalTier);
            }
        }
        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void renderWarningRing(VertexConsumer vc, PoseStack poseStack,
                                          float progress, float age, float radius, boolean isFinalTier) {
        int r = isFinalTier ? 210 : 168;
        int g = isFinalTier ? 96 : 86;
        int b = isFinalTier ? 255 : 242;
        int alpha = Mth.clamp((int) ((0.35F + 0.55F * progress) * 210), 0, 255);

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.06F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 4.5F));
        PoseStack.Pose ringPose = poseStack.last();
        drawRing(vc, ringPose, radius, 0.16F, r, g, b, alpha);
        drawRing(vc, ringPose, radius * (1.0F - 0.65F * progress), 0.10F, 248, 224, 255, alpha);
        poseStack.popPose();

        // 垂天细引雷线提示落点中心
        float threadW = 0.06F + 0.08F * progress;
        drawPillarShell(vc, poseStack.last(), threadW, 38.0F, 232, 180, 255, (int) (alpha * 0.65F));
    }

    private static void renderLightningPillar(VertexConsumer vc, PoseStack poseStack,
                                              float progress, float age, float radius, int wave, boolean isFinalTier) {
        float fade = 1.0F - progress * progress;
        float coreW = (0.45F + wave * 0.06F) * (0.75F + 0.35F * fade);
        float midW = coreW * 2.1F;
        float outerW = coreW * 3.4F;
        float height = 46.0F;

        int outerR = isFinalTier ? 128 : 108;
        int outerG = isFinalTier ? 24 : 38;
        int outerB = isFinalTier ? 185 : 210;

        int midR = isFinalTier ? 204 : 168;
        int midG = isFinalTier ? 84 : 104;
        int midB = 255;

        int coreR = isFinalTier ? 255 : 244;
        int coreG = isFinalTier ? 236 : 240;
        int coreB = 255;

        PoseStack.Pose pose = poseStack.last();
        drawPillarShell(vc, pose, outerW, height, outerR, outerG, outerB, (int) (130 * fade));
        drawPillarShell(vc, pose, midW, height, midR, midG, midB, (int) (195 * fade));
        drawPillarShell(vc, pose, coreW, height, coreR, coreG, coreB, (int) (255 * fade));

        // 扩散冲击波双环
        float waveR = radius * (0.4F + progress * 1.45F);
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.14F, 0.0F);
        drawRing(vc, poseStack.last(), waveR, 0.32F, midR, midG, midB, (int) (220 * fade));
        poseStack.translate(0.0F, 1.4F + progress * 8.0F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 9.0F));
        drawRing(vc, poseStack.last(), midW * 1.25F, 0.22F, coreR, coreG, coreB, (int) (200 * fade));
        poseStack.popPose();
    }

    private static void drawPillarShell(VertexConsumer vc, PoseStack.Pose pose,
                                        float radius, float height, int r, int g, int b, int a) {
        if (a <= 2) {
            return;
        }
        Matrix4f mat = pose.pose();
        int topA = a / 3;
        float[] cos = PILLAR_CIRCLE.cos;
        float[] sin = PILLAR_CIRCLE.sin;
        for (int i = 0; i < PILLAR_SIDES; i++) {
            float x0 = cos[i] * radius;
            float z0 = sin[i] * radius;
            float x1 = cos[i + 1] * radius;
            float z1 = sin[i + 1] * radius;

            vc.addVertex(mat, x0, 0.0F, z0).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, x0, 0.0F, z0);
            vc.addVertex(mat, x1, 0.0F, z1).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, x1, 0.0F, z1);
            vc.addVertex(mat, x1, height, z1).setColor(r, g, b, topA).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, x1, 0.0F, z1);
            vc.addVertex(mat, x0, height, z0).setColor(r, g, b, topA).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, x0, 0.0F, z0);

            // 双面绘制防止背面剔除
            vc.addVertex(mat, x0, height, z0).setColor(r, g, b, topA).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, -x0, 0.0F, -z0);
            vc.addVertex(mat, x1, height, z1).setColor(r, g, b, topA).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, -x1, 0.0F, -z1);
            vc.addVertex(mat, x1, 0.0F, z1).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, -x1, 0.0F, -z1);
            vc.addVertex(mat, x0, 0.0F, z0).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, -x0, 0.0F, -z0);
        }
    }

    private static void drawRing(VertexConsumer vc, PoseStack.Pose pose,
                                 float radius, float thickness, int r, int g, int b, int a) {
        if (a <= 2) {
            return;
        }
        Matrix4f mat = pose.pose();
        Vector3f n = pose.transformNormal(0.0F, 1.0F, 0.0F, NORMAL_SCRATCH.get());
        float nx = n.x, ny = n.y, nz = n.z;
        float innerR = Math.max(0.05F, radius - thickness * 0.5F);
        float outerR = radius + thickness * 0.5F;
        float[] cos = RING_CIRCLE.cos;
        float[] sin = RING_CIRCLE.sin;
        for (int i = 0; i < SEGMENTS; i++) {
            float c0 = cos[i], s0 = sin[i];
            float c1 = cos[i + 1], s1 = sin[i + 1];
            float xi0 = c0 * innerR, zi0 = s0 * innerR;
            float xo0 = c0 * outerR, zo0 = s0 * outerR;
            float xi1 = c1 * innerR, zi1 = s1 * innerR;
            float xo1 = c1 * outerR, zo1 = s1 * outerR;

            vc.addVertex(mat, xi0, 0.0F, zi0).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
            vc.addVertex(mat, xo0, 0.0F, zo0).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
            vc.addVertex(mat, xo1, 0.0F, zo1).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
            vc.addVertex(mat, xi1, 0.0F, zi1).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);

            vc.addVertex(mat, xi1, 0.0F, zi1).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
            vc.addVertex(mat, xo1, 0.0F, zo1).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
            vc.addVertex(mat, xo0, 0.0F, zo0).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
            vc.addVertex(mat, xi0, 0.0F, zi0).setColor(r, g, b, a).setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
        }
    }
}
