package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.art.CelestialArchetype;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import cn.star.penglai.client.renderer.vfx.CelestialPhenomenonManager;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxRenderTypes;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.ShaderPassDetector;
import cn.star.penglai.client.renderer.vfx.TerrainConformMesh;
import cn.star.penglai.combat.refining.RefiningCageEntity;
import cn.star.penglai.combat.refining.RefiningState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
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
            return fadeIn * (0.60F + 0.32F * Mth.sin(age * 0.45F));
        }
        return fadeIn * 0.94F;
    }

    private static int packArgb(int alpha, int rgb) {
        return (Mth.clamp(alpha, 0, 255) << 24) | (rgb & 0x00FFFFFF);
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
                    return PenglaiVfxRenderTypes.voxelAvatarSolid(texture);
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
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc != null ? mc.level : null;
        RefiningState.Style style = entity.getStyle();
        float age = entity.getAgeTicks() + partialTick;
        int phase = entity.getPhaseId();
        float alphaMul = computeSmoothAlpha(entity, partialTick);
        double ex = entity.getX(), ey = entity.getY(), ez = entity.getZ();

        int primary, secondary, accent;
        ResourceLocation ribbonTex;
        switch (style) {
            case LOTUS_BUD -> {
                primary = 0xE86A8C;
                secondary = 0x5E1F34;
                accent = 0xFFEBF0;
                ribbonTex = PenglaiVfxTextures.pxEnergyBeam();
            }
            case WILLOW_COCOON -> {
                primary = 0x62DDA8;
                secondary = 0x1D4F3E;
                accent = 0xEBFFF6;
                ribbonTex = PenglaiVfxTextures.pxEnergyBeam();
            }
            default -> {
                primary = 0xF0B252;
                secondary = 0x613A14;
                accent = 0xFFF5D9;
                ribbonTex = PenglaiVfxTextures.pxFlamePillar();
            }
        }
        if (phase >= 2) {
            float danger = phase >= 3 ? 0.90F : 0.45F + 0.20F * Mth.sin(age * 0.35F);
            primary = ArtGeometryHelper.lerpColor(primary, 0xE84B2A, danger);
            secondary = ArtGeometryHelper.lerpColor(secondary, 0x5C150C, danger);
            accent = ArtGeometryHelper.lerpColor(accent, 0xFFF0C2, danger);
        }

        // 阶段 >= 1 激活局部暗赤炼狱雾氛（每 20t 轻刷一次避免频繁覆盖）
        if (phase >= 1 && entity.getAgeTicks() % 20 == 0) {
            CelestialPhenomenonManager.trigger(CelestialArchetype.SOLAR_INFERNO_SKY,
                    ex, ey, ez, 48.0F, 65, primary, accent, phase >= 2 ? 0.46F : 0.32F);
        }

        if (isGeoReady()) {
            poseStack.pushPose();
            poseStack.scale(1.65F, 1.75F, 1.65F);
            getOrCreateGeoDelegate().render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }

        float radius = phase == 0 ? 5.2F + 0.35F * Mth.sin(age * 0.22F) : 8.0F;
        poseStack.pushPose();
        // 1. 贴合地形起伏的暗墨焦灼炼阵衬底
        if (level != null) {
            VertexConsumer veil = bufferSource.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
            TerrainConformMesh.renderConformingOverlay(level, poseStack, veil, ex, ey, ez,
                    radius * 1.05F, packArgb((int) (145 * alphaMul), secondary), 1.3F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
        }

        // 2. 贴地外环炼妖古阵 + 八卦内芯
        if (level != null) {
            VertexConsumer arr = bufferSource.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
            TerrainConformMesh.renderConformingOverlay(level, poseStack, arr, ex, ey, ez,
                    radius, packArgb((int) ((phase == 0 ? 185 : 225) * alphaMul), primary), 1.0F, age * 0.025F, TerrainConformMesh.UvMode.POLAR_RING, 0.70F);

            VertexConsumer coreArr = bufferSource.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxBaguaCore()));
            TerrainConformMesh.renderConformingOverlay(level, poseStack, coreArr, ex, ey, ez,
                    radius * 0.56F, packArgb((int) (195 * alphaMul), accent), 1.0F, -age * 0.035F, TerrainConformMesh.UvMode.RADIAL_DISC, 0.0F);
        }

        // 3. 庄严双螺旋像素炼火带与炉柱光幕
        VertexConsumer rib = bufferSource.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(ribbonTex));
        ArtGeometryHelper.drawFeatheredRing(rib, poseStack.last(), radius * 0.38F, 0.36F, 0.14F, 24, primary, accent, (int) (195 * alphaMul), age * 0.05F);
        if (phase >= 1) {
            for (int i = 0; i < 3; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(rib, poseStack.last(), radius * 0.42F, radius * 0.34F, 5.2F,
                        1.45F, age * 0.09F + i * (Mth.TWO_PI / 3.0F), 0.28F, 20, primary, accent, (int) (190 * alphaMul), -age * 0.14F);
            }
            if (!isGeoReady()) {
                ArtGeometryHelper.drawScrollingCylinder(rib, poseStack.last(), 2.2F, 1.9F, 4.8F,
                        16, age * 0.03F, -age * 0.12F, 3.0F, 1.5F, primary, (int) (120 * alphaMul));
            }
        }
        poseStack.popPose();
    }
}
