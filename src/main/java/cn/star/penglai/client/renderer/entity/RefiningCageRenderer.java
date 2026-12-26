package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxRenderTypes;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.ShaderPassDetector;
import cn.star.penglai.combat.refining.RefiningCageEntity;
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

public final class RefiningCageRenderer extends EntityRenderer<RefiningCageEntity> {
    private static final ResourceLocation CAGE_GEO = Penglai.id("geo/entity/effect/refining_furnace_cage.geo.json");
    private static final ResourceLocation CAGE_TEX = Penglai.id("textures/entity/effect/refining_furnace_cage.png");
    private static final ResourceLocation CAGE_ANIM = Penglai.id("animations/entity/effect/refining_furnace_cage.animation.json");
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

    private static float computeSmoothAlpha(RefiningCageEntity entity, float partialTick) {
        float age = entity.getAgeTicks() + partialTick;
        float fadeIn = ArtGeometryHelper.smoothstep(0.0F, 12.0F, age);
        if (entity.getPhaseId() >= 3) {
            return fadeIn * (0.55F + 0.35F * Mth.sin(age * 0.45F));
        }
        return fadeIn * 0.92F;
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
                    return PenglaiVfxRenderTypes.sculptTranslucent(texture);
                }
            }) {
                @Override
                public Color getRenderColor(RefiningCageEntity animatable, float partialTick, int packedLight) {
                    float alpha = computeSmoothAlpha(animatable, partialTick);
                    float pulse = animatable.getPhaseId() >= 2
                            ? 0.92F + 0.08F * Mth.sin((animatable.getAgeTicks() + partialTick) * 0.38F)
                            : 1.0F;
                    return Color.ofRGBA(1.0F, pulse, pulse * 0.96F, Mth.clamp(alpha, 0.0F, 1.0F));
                }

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
        return isGeoReady() ? CAGE_TEX : PenglaiVfxTextures.radialAura();
    }

    @Override
    public void render(RefiningCageEntity entity,
                       float entityYaw,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight) {
        if (ShaderPassDetector.isShadowPass()) {
            return;
        }
        RefiningState.Style style = entity.getStyle();
        float age = entity.getAgeTicks() + partialTick;
        int phase = entity.getPhaseId();
        float alphaMul = computeSmoothAlpha(entity, partialTick);

        int primary, secondary, accent;
        ResourceLocation ribbonTex;
        switch (style) {
            case LOTUS_BUD -> {
                primary = 0xE86A8C;
                secondary = 0x5E1F34;
                accent = 0xFFEBF0;
                ribbonTex = PenglaiVfxTextures.energyRibbonTile();
            }
            case WILLOW_COCOON -> {
                primary = 0x62DDA8;
                secondary = 0x1D4F3E;
                accent = 0xEBFFF6;
                ribbonTex = PenglaiVfxTextures.energyRibbonTile();
            }
            default -> {
                primary = 0xF0B252;
                secondary = 0x613A14;
                accent = 0xFFF5D9;
                ribbonTex = PenglaiVfxTextures.flameSilkTile();
            }
        }
        // 阶段 2/3 渐变至灼热绯赤金凸显爆裂危机
        if (phase >= 2) {
            float danger = phase >= 3 ? 0.90F : 0.45F + 0.20F * Mth.sin(age * 0.35F);
            primary = ArtGeometryHelper.lerpColor(primary, 0xE84B2A, danger);
            secondary = ArtGeometryHelper.lerpColor(secondary, 0x5C150C, danger);
            accent = ArtGeometryHelper.lerpColor(accent, 0xFFF0C2, danger);
        }

        if (isGeoReady()) {
            poseStack.pushPose();
            poseStack.scale(1.35F, 1.35F, 1.35F);
            getOrCreateGeoDelegate().render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }

        // 外围 V2 炼阵与双螺旋灵带叠加（雕塑就绪时仍继续叠加）
        float radius = phase == 0 ? 1.55F + 0.12F * Mth.sin(age * 0.22F) : 2.05F;
        poseStack.pushPose();
        VertexConsumer veil = bufferSource.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, poseStack.last(), radius * 1.15F, 0.04F, 24, secondary, secondary, (int) (78 * alphaMul));

        VertexConsumer arr = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.08F, 0.0F);
        poseStack.last().pose().rotateY(age * 0.025F);
        ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), radius * 1.05F, 0.0F, primary, (int) ((phase == 0 ? 165 : 215) * alphaMul));
        poseStack.popPose();

        VertexConsumer rib = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveGlow(ribbonTex));
        ArtGeometryHelper.drawFeatheredRing(rib, poseStack.last(), radius, 0.24F, 0.10F, 24, primary, accent, (int) (175 * alphaMul), age * 0.05F);
        if (phase >= 1) {
            for (int i = 0; i < 2; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(rib, poseStack.last(), radius * 0.96F, radius * 0.88F, 2.85F,
                        1.25F, age * 0.09F + i * Mth.PI, 0.20F, 20, primary, accent, (int) (175 * alphaMul), -age * 0.14F);
            }
            if (!isGeoReady()) {
                ArtGeometryHelper.drawScrollingCylinder(rib, poseStack.last(), radius * 0.92F, radius * 0.86F, 2.6F,
                        20, age * 0.03F, -age * 0.10F, 3.0F, 1.0F, primary, (int) (95 * alphaMul));
            }
        }
        poseStack.popPose();
    }
}
