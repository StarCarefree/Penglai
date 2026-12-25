package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.AlchemyCauldronPhantomEntity;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.RenderTrigCache;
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
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class AlchemyCauldronPhantomRenderer extends EntityRenderer<AlchemyCauldronPhantomEntity> {
    private static final ResourceLocation GEO = Penglai.id("geo/entity/effect/alchemy_cauldron_phantom.geo.json");
    private static final ResourceLocation TEX = Penglai.id("textures/entity/effect/alchemy_cauldron_phantom.png");
    private static final ResourceLocation ANIM = Penglai.id("animations/entity/effect/alchemy_cauldron_phantom.animation.json");
    private static final ResourceLocation FALLBACK_TEX = ResourceLocation.withDefaultNamespace("textures/block/gold_block.png");
    private static final RenderTrigCache.UnitCircle RING_24 = RenderTrigCache.circle(24);
    private static final RenderTrigCache.UnitCircle RING_16 = RenderTrigCache.circle(16);

    private final EntityRendererProvider.Context context;
    private int cachedGeneration = -1;
    private boolean hasTextureAsset = false;
    private @Nullable GeoEntityRenderer<AlchemyCauldronPhantomEntity> geoDelegate;

    public AlchemyCauldronPhantomRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
    }

    private boolean isGeoReady() {
        int gen = ClientRenderCaches.resourceGeneration();
        if (cachedGeneration != gen) {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getResourceManager() == null) {
                return false;
            }
            hasTextureAsset = mc.getResourceManager().getResource(TEX).isPresent();
            cachedGeneration = gen;
        }
        if (!hasTextureAsset
                || !GeckoLibCache.getBakedModels().containsKey(GEO)
                || !GeckoLibCache.getBakedAnimations().containsKey(ANIM)) {
            return false;
        }
        if (geoDelegate == null) {
            geoDelegate = new GeoEntityRenderer<>(context, new GeoModel<>() {
                @Override
                public ResourceLocation getModelResource(AlchemyCauldronPhantomEntity animatable) {
                    return GEO;
                }

                @Override
                public ResourceLocation getTextureResource(AlchemyCauldronPhantomEntity animatable) {
                    return TEX;
                }

                @Override
                public ResourceLocation getAnimationResource(AlchemyCauldronPhantomEntity animatable) {
                    return ANIM;
                }

                @Override
                public RenderType getRenderType(AlchemyCauldronPhantomEntity animatable, ResourceLocation texture) {
                    return ClientRenderCaches.translucentEmissive(texture);
                }
            });
        }
        return true;
    }

    @Override
    public void render(AlchemyCauldronPhantomEntity entity,
                       float entityYaw,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight) {
        if (isGeoReady() && geoDelegate != null) {
            geoDelegate.render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
            return;
        }
        // 美术模型尚未入库时使用旋转金霞符环兜底，确保不崩溃且视觉清晰
        float age = entity.tickCount + partialTick;
        float spin = (age * 3.5F) % 360.0F;
        float bob = 0.08F * Mth.sin(age * 0.25F);

        poseStack.pushPose();
        poseStack.translate(0.0, 0.75 + bob, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));

        Matrix4f mat = poseStack.last().pose();
        VertexConsumer lines = bufferSource.getBuffer(RenderType.lines());
        drawRing(mat, lines, RING_24, 0.75F, 1.0F, 0.84F, 0.35F, 0.9F, -0.45F);
        drawRing(mat, lines, RING_24, 0.95F, 0.38F, 0.92F, 0.78F, 0.75F, 0.0F);
        drawRing(mat, lines, RING_16, 0.65F, 1.0F, 0.65F, 0.22F, 0.85F, 0.45F);

        VertexConsumer quad = bufferSource.getBuffer(ClientRenderCaches.translucentEmissive(FALLBACK_TEX));
        float s = 0.32F;
        // 直接展开 4 个 90° 旋转侧面，等价于 4 次 pushPose+mulPose 且零分配
        drawSideQuad(quad, mat, -s, s, s, s, s);
        drawSideQuad(quad, mat, s, s, s, -s, s);
        drawSideQuad(quad, mat, s, -s, -s, -s, s);
        drawSideQuad(quad, mat, -s, -s, -s, s, s);
        poseStack.popPose();
    }

    private static void drawSideQuad(VertexConsumer quad, Matrix4f mat,
                                     float x0, float z0, float x1, float z1, float s) {
        quad.addVertex(mat, x0, -s, z0).setColor(255, 224, 120, 145).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 0.0F, 1.0F);
        quad.addVertex(mat, x1, -s, z1).setColor(255, 224, 120, 145).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 0.0F, 1.0F);
        quad.addVertex(mat, x1, s, z1).setColor(255, 245, 190, 145).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 0.0F, 1.0F);
        quad.addVertex(mat, x0, s, z0).setColor(255, 245, 190, 145).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 0.0F, 1.0F);
    }

    private static void drawRing(Matrix4f mat,
                                 VertexConsumer vc,
                                 RenderTrigCache.UnitCircle circle,
                                 float radius,
                                 float r,
                                 float g,
                                 float b,
                                 float a,
                                 float yOffset) {
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        float[] segNx = circle.segNx;
        float[] segNz = circle.segNz;
        int segments = circle.segments;
        for (int i = 0; i < segments; i++) {
            float x0 = cos[i] * radius;
            float z0 = sin[i] * radius;
            float x1 = cos[i + 1] * radius;
            float z1 = sin[i + 1] * radius;
            float nx = segNx[i];
            float nz = segNz[i];
            vc.addVertex(mat, x0, yOffset, z0).setColor(r, g, b, a).setNormal(nx, 0.0F, nz);
            vc.addVertex(mat, x1, yOffset, z1).setColor(r, g, b, a).setNormal(nx, 0.0F, nz);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AlchemyCauldronPhantomEntity entity) {
        return isGeoReady() ? TEX : FALLBACK_TEX;
    }
}
