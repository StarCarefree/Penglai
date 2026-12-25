package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.RenderTrigCache;
import cn.star.penglai.combat.refining.RefiningCageEntity;
import cn.star.penglai.combat.refining.RefiningState;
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
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class RefiningCageRenderer extends EntityRenderer<RefiningCageEntity> {
    private static final ResourceLocation CAGE_GEO = Penglai.id("geo/entity/effect/refining_furnace_cage.geo.json");
    private static final ResourceLocation CAGE_TEX = Penglai.id("textures/entity/effect/refining_furnace_cage.png");
    private static final ResourceLocation CAGE_ANIM = Penglai.id("animations/entity/effect/refining_furnace_cage.animation.json");
    private static final ResourceLocation GLOW_TEX = Penglai.id("textures/entity/space_rift_glow.png");
    private static final int SEGMENTS = 28;
    private static final RenderTrigCache.UnitCircle RING_CIRCLE = RenderTrigCache.circle(SEGMENTS);
    private static final RenderTrigCache.UnitCircle PILLAR_CIRCLE = RenderTrigCache.circle(8);
    private static final ThreadLocal<Vector3f> NORMAL_SCRATCH = ThreadLocal.withInitial(Vector3f::new);
    private static volatile int cachedGeneration = -1;
    private static volatile boolean hasGeoAssets = false;

    private final EntityRendererProvider.Context context;
    private @Nullable GeoEntityRenderer<RefiningCageEntity> geoDelegate;

    public RefiningCageRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
        this.shadowRadius = 0.0F;
    }

    private boolean isGeoReady() {
        int gen = ClientRenderCaches.resourceGeneration();
        if (cachedGeneration != gen) {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getResourceManager() == null) {
                return false;
            }
            hasGeoAssets = mc.getResourceManager().getResource(CAGE_TEX).isPresent();
            cachedGeneration = gen;
        }
        return hasGeoAssets
                && GeckoLibCache.getBakedModels().containsKey(CAGE_GEO)
                && GeckoLibCache.getBakedAnimations().containsKey(CAGE_ANIM);
    }

    private GeoEntityRenderer<RefiningCageEntity> getOrCreateGeoDelegate() {
        if (geoDelegate == null) {
            geoDelegate = new GeoEntityRenderer<>(context, new GeoModel<RefiningCageEntity>() {
                @Override
                public ResourceLocation getModelResource(RefiningCageEntity animatable) {
                    return CAGE_GEO;
                }

                @Override
                public ResourceLocation getTextureResource(RefiningCageEntity animatable) {
                    return CAGE_TEX;
                }

                @Override
                public ResourceLocation getAnimationResource(RefiningCageEntity animatable) {
                    return CAGE_ANIM;
                }

                @Override
                public RenderType getRenderType(RefiningCageEntity animatable, ResourceLocation texture) {
                    return ClientRenderCaches.translucentEmissive(texture);
                }
            }) {
                @Override
                protected void applyRotations(RefiningCageEntity animatable, PoseStack poseStack,
                                              float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
                }
            };
        }
        return geoDelegate;
    }

    public static void clearGeoCache() {
        cachedGeneration = -1;
        hasGeoAssets = false;
    }

    @Override
    public ResourceLocation getTextureLocation(RefiningCageEntity entity) {
        return isGeoReady() ? CAGE_TEX : GLOW_TEX;
    }

    @Override
    public void render(RefiningCageEntity entity,
                       float entityYaw,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight) {
        if (isGeoReady()) {
            poseStack.pushPose();
            poseStack.scale(1.35F, 1.35F, 1.35F);
            getOrCreateGeoDelegate().render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
            return;
        }
        RefiningState.Style style = entity.getStyle();
        float age = entity.getAgeTicks() + partialTick;
        int phase = entity.getPhaseId();

        int r, g, b;
        switch (style) {
            case LOTUS_BUD -> {
                r = 232; g = 74; b = 108;
            }
            case WILLOW_COCOON -> {
                r = 76; g = 212; b = 152;
            }
            default -> {
                r = 238; g = 166; b = 64;
            }
        }

        float radius = phase == 0 ? 1.45F + 0.12F * Mth.sin(age * 0.25F) : 1.92F;
        VertexConsumer consumer = bufferSource.getBuffer(ClientRenderCaches.translucentEmissive(GLOW_TEX));

        poseStack.pushPose();
        // 底部预警符环
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.10F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 1.8F));
        drawFlatRing(consumer, poseStack.last(), radius, 0.14F, r, g, b, phase == 0 ? 165 : 210);
        poseStack.popPose();

        if (phase >= 1) {
            // 中层与顶层旋转炼炉光环
            poseStack.pushPose();
            poseStack.translate(0.0F, 1.15F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-age * 2.4F));
            poseStack.mulPose(Axis.XP.rotationDegrees(14.0F));
            drawFlatRing(consumer, poseStack.last(), radius * 0.96F, 0.11F, r, g, b, 175);
            poseStack.popPose();

            poseStack.pushPose();
            poseStack.translate(0.0F, 2.25F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(age * 2.1F));
            drawFlatRing(consumer, poseStack.last(), radius * 0.85F, 0.10F, r, g, b, 160);
            poseStack.popPose();

            // 8 根竖向灵纹光柱形成半透明炉壁
            Quaternionf camRot = this.entityRenderDispatcher.cameraOrientation();
            int pillarAlpha = phase == 1 ? 120 : 170;
            float pillarR = radius * 0.92F;
            float baseAng = age * 0.03F;
            float cosB = Mth.cos(baseAng);
            float sinB = Mth.sin(baseAng);
            float[] cs = PILLAR_CIRCLE.cos;
            float[] ss = PILLAR_CIRCLE.sin;
            for (int i = 0; i < 8; i++) {
                float px = (cs[i] * cosB - ss[i] * sinB) * pillarR;
                float pz = (ss[i] * cosB + cs[i] * sinB) * pillarR;
                poseStack.pushPose();
                poseStack.translate(px, 1.18F, pz);
                poseStack.mulPose(camRot);
                drawQuad(consumer, poseStack.last(), 0.09F, 1.15F, r, g, b, pillarAlpha);
                poseStack.popPose();
            }
        }
        poseStack.popPose();
    }

    private static void drawFlatRing(VertexConsumer consumer, PoseStack.Pose pose,
                                     float radius, float halfWidth, int r, int g, int b, int a) {
        Matrix4f m = pose.pose();
        Vector3f n = pose.transformNormal(0.0F, 1.0F, 0.0F, NORMAL_SCRATCH.get());
        float nx = n.x, ny = n.y, nz = n.z;
        float inner = Math.max(0.05F, radius - halfWidth);
        float outer = radius + halfWidth;
        float[] cos = RING_CIRCLE.cos;
        float[] sin = RING_CIRCLE.sin;
        for (int i = 0; i < SEGMENTS; i++) {
            float c0 = cos[i], s0 = sin[i];
            float c1 = cos[i + 1], s1 = sin[i + 1];
            vtx(consumer, m, c0 * inner, 0.0F, s0 * inner, 0.0F, 0.0F, r, g, b, a, nx, ny, nz);
            vtx(consumer, m, c0 * outer, 0.0F, s0 * outer, 0.0F, 1.0F, r, g, b, a, nx, ny, nz);
            vtx(consumer, m, c1 * outer, 0.0F, s1 * outer, 1.0F, 1.0F, r, g, b, a, nx, ny, nz);
            vtx(consumer, m, c1 * inner, 0.0F, s1 * inner, 1.0F, 0.0F, r, g, b, a, nx, ny, nz);
        }
    }

    private static void drawQuad(VertexConsumer consumer, PoseStack.Pose pose,
                                 float halfW, float halfH, int r, int g, int b, int a) {
        Matrix4f m = pose.pose();
        Vector3f n = pose.transformNormal(0.0F, 1.0F, 0.0F, NORMAL_SCRATCH.get());
        float nx = n.x, ny = n.y, nz = n.z;
        vtx(consumer, m, -halfW, -halfH, 0.0F, 0.0F, 1.0F, r, g, b, a, nx, ny, nz);
        vtx(consumer, m, halfW, -halfH, 0.0F, 1.0F, 1.0F, r, g, b, a, nx, ny, nz);
        vtx(consumer, m, halfW, halfH, 0.0F, 1.0F, 0.0F, r, g, b, a, nx, ny, nz);
        vtx(consumer, m, -halfW, halfH, 0.0F, 0.0F, 0.0F, r, g, b, a, nx, ny, nz);
    }

    private static void vtx(VertexConsumer consumer, Matrix4f m,
                            float x, float y, float z, float u, float v, int r, int g, int b, int a,
                            float nx, float ny, float nz) {
        consumer.addVertex(m, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(nx, ny, nz);
    }
}
