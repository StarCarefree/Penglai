package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.AlchemyCauldronPhantomEntity;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxRenderTypes;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.ShaderPassDetector;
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

public class AlchemyCauldronPhantomRenderer extends EntityRenderer<AlchemyCauldronPhantomEntity> {
    private static final ResourceLocation GEO = Penglai.id("geo/entity/effect/alchemy_cauldron_phantom.geo.json");
    private static final ResourceLocation TEX = Penglai.id("textures/entity/effect/alchemy_cauldron_phantom.png");
    private static final ResourceLocation ANIM = Penglai.id("animations/entity/effect/alchemy_cauldron_phantom.animation.json");

    private final EntityRendererProvider.Context context;
    private int cachedGeneration = -1;
    private boolean hasTextureAsset = false;
    private @Nullable GeoEntityRenderer<AlchemyCauldronPhantomEntity> geoDelegate;

    public AlchemyCauldronPhantomRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
    }

    private static float computeSmoothAlpha(AlchemyCauldronPhantomEntity entity, float partialTick) {
        float age = entity.tickCount + partialTick;
        float maxLife = Math.max(10.0F, entity.maxLife());
        float fadeIn = ArtGeometryHelper.smoothstep(0.0F, 8.0F, age);
        float fadeOut = age < maxLife - 10.0F ? 1.0F : 1.0F - ArtGeometryHelper.smoothstep(maxLife - 10.0F, maxLife + 6.0F, age);
        return Mth.clamp(fadeIn * fadeOut, 0.0F, 1.0F);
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
            geoDelegate = new GeoEntityRenderer<>(context, new GeoModel<AlchemyCauldronPhantomEntity>() {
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
                    return PenglaiVfxRenderTypes.sculptTranslucent(texture);
                }
            }) {
                @Override
                public Color getRenderColor(AlchemyCauldronPhantomEntity animatable, float partialTick, int packedLight) {
                    float alpha = computeSmoothAlpha(animatable, partialTick);
                    return Color.ofRGBA(1.0F, 1.0F, 1.0F, Mth.clamp(alpha * 0.94F, 0.0F, 1.0F));
                }
            };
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
        if (ShaderPassDetector.isShadowPass()) {
            return;
        }
        float age = entity.tickCount + partialTick;
        float alphaMul = computeSmoothAlpha(entity, partialTick);
        if (alphaMul <= 0.01F) {
            return;
        }
        if (isGeoReady() && geoDelegate != null) {
            geoDelegate.render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
        }

        // 外围叠加 V2 丹火丝带与古金炉阵
        int gold = 0xF2C96B;
        int jade = 0x76D8BE;
        int accent = 0xFFF7E0;
        poseStack.pushPose();
        VertexConsumer veil = bufferSource.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, poseStack.last(), 1.35F, 0.04F, 20, 0x3D2E18, 0x3D2E18, (int) (72 * alphaMul));

        VertexConsumer arr = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.08F, 0.0F);
        poseStack.last().pose().rotateY(age * 0.035F);
        ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), 1.25F, 0.0F, gold, (int) (185 * alphaMul));
        poseStack.popPose();

        VertexConsumer flame = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.flameSilkTile()));
        for (int i = 0; i < 2; i++) {
            ArtGeometryHelper.drawHelixRibbon3D(flame, poseStack.last(), 0.92F, 0.65F, 1.85F, 1.2F,
                    age * 0.11F + i * Mth.PI, 0.16F, 16, i == 0 ? gold : jade, accent, (int) (175 * alphaMul), -age * 0.16F);
        }
        if (!isGeoReady()) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.85F + 0.08F * Mth.sin(age * 0.25F), 0.0F);
            poseStack.last().pose().rotate(this.entityRenderDispatcher.cameraOrientation());
            VertexConsumer aura = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
            ArtGeometryHelper.drawBillboardQuad(aura, poseStack.last(), 1.15F, 1.15F, gold, (int) (180 * alphaMul));
            ArtGeometryHelper.drawBillboardQuad(aura, poseStack.last(), 0.55F, 0.55F, accent, (int) (240 * alphaMul));
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(AlchemyCauldronPhantomEntity entity) {
        return isGeoReady() ? TEX : PenglaiVfxTextures.radialAura();
    }
}
