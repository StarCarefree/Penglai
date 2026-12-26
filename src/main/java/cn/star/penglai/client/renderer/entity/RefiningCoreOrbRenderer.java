package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxRenderTypes;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.ShaderPassDetector;
import cn.star.penglai.combat.refining.RefiningCoreOrbEntity;
import cn.star.penglai.combat.refining.RefiningState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.Color;

public final class RefiningCoreOrbRenderer extends EntityRenderer<RefiningCoreOrbEntity> {
    private static final ResourceLocation ORB_GEO = Penglai.id("geo/entity/effect/refining_core_orb.geo.json");
    private static final ResourceLocation ORB_TEX = Penglai.id("textures/entity/effect/refining_core_orb.png");
    private static final ResourceLocation ORB_ANIM = Penglai.id("animations/entity/effect/refining_core_orb.animation.json");
    private static volatile int cachedGeneration = -1;
    private static volatile boolean hasGeoAssets = false;

    private final EntityRendererProvider.Context context;
    private @Nullable GeoEntityRenderer<RefiningCoreOrbEntity> geoDelegate;

    public RefiningCoreOrbRenderer(EntityRendererProvider.Context context) {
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
            hasGeoAssets = mc.getResourceManager().getResource(ORB_TEX).isPresent();
            cachedGeneration = gen;
        }
        return hasGeoAssets
                && GeckoLibCache.getBakedModels().containsKey(ORB_GEO)
                && GeckoLibCache.getBakedAnimations().containsKey(ORB_ANIM);
    }

    private static float computeSmoothAlpha(RefiningCoreOrbEntity entity, float partialTick) {
        return ArtGeometryHelper.smoothstep(0.0F, 8.0F, entity.tickCount + partialTick);
    }

    private GeoEntityRenderer<RefiningCoreOrbEntity> getOrCreateGeoDelegate() {
        if (geoDelegate == null) {
            geoDelegate = new GeoEntityRenderer<>(context, new GeoModel<RefiningCoreOrbEntity>() {
                @Override
                public ResourceLocation getModelResource(RefiningCoreOrbEntity animatable) {
                    return ORB_GEO;
                }

                @Override
                public ResourceLocation getTextureResource(RefiningCoreOrbEntity animatable) {
                    return ORB_TEX;
                }

                @Override
                public ResourceLocation getAnimationResource(RefiningCoreOrbEntity animatable) {
                    return ORB_ANIM;
                }

                @Override
                public RenderType getRenderType(RefiningCoreOrbEntity animatable, ResourceLocation texture) {
                    return PenglaiVfxRenderTypes.sculptTranslucent(texture);
                }
            }) {
                @Override
                public Color getRenderColor(RefiningCoreOrbEntity animatable, float partialTick, int packedLight) {
                    float alpha = computeSmoothAlpha(animatable, partialTick);
                    return Color.ofRGBA(1.0F, 1.0F, 1.0F, Mth.clamp(alpha, 0.0F, 1.0F));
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
    public ResourceLocation getTextureLocation(RefiningCoreOrbEntity entity) {
        return isGeoReady() ? ORB_TEX : PenglaiVfxTextures.radialAura();
    }

    @Override
    public void render(RefiningCoreOrbEntity entity,
                       float entityYaw,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight) {
        if (ShaderPassDetector.isShadowPass()) {
            return;
        }
        if (isGeoReady()) {
            getOrCreateGeoDelegate().render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
        }

        RefiningState.Style style = entity.getStyle();
        int primary, accent;
        switch (style) {
            case LOTUS_BUD -> {
                primary = 0xFF7FA6;
                accent = 0xFFF0F5;
            }
            case WILLOW_COCOON -> {
                primary = 0x6BF0B4;
                accent = 0xEEFFF7;
            }
            default -> {
                primary = 0xFFD060;
                accent = 0xFFF9E6;
            }
        }
        float age = entity.tickCount + partialTick;
        float alphaMul = computeSmoothAlpha(entity, partialTick);
        float pulse = 0.48F + 0.10F * Mth.sin(age * 0.28F);

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.42F, 0.0F);
        // 外围脉动指示环放大至 0.78F 并叠暖金白炽核，清晰标定破阵弱点
        VertexConsumer rib = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        poseStack.pushPose();
        poseStack.last().pose().rotateY(age * 0.08F).rotateX(0.35F);
        ArtGeometryHelper.drawFeatheredRing(rib, poseStack.last(), 0.78F + 0.10F * Mth.sin(age * 0.26F), 0.15F, 0.0F, 22, primary, accent, (int) (215 * alphaMul), age * 0.08F);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.last().pose().rotate(this.entityRenderDispatcher.cameraOrientation());
        VertexConsumer aura = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
        ArtGeometryHelper.drawBillboardQuad(aura, poseStack.last(), pulse * 2.55F, pulse * 2.55F, primary, (int) (170 * alphaMul));
        ArtGeometryHelper.drawBillboardQuad(aura, poseStack.last(), pulse * 1.25F, pulse * 1.25F, 0xFFF9E6, (int) (235 * alphaMul));
        poseStack.popPose();
        poseStack.popPose();
    }
}
