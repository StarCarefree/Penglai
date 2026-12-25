package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.combat.refining.RefiningCoreOrbEntity;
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
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class RefiningCoreOrbRenderer extends EntityRenderer<RefiningCoreOrbEntity> {
    private static final ResourceLocation ORB_GEO = Penglai.id("geo/entity/effect/refining_core_orb.geo.json");
    private static final ResourceLocation ORB_TEX = Penglai.id("textures/entity/effect/refining_core_orb.png");
    private static final ResourceLocation ORB_ANIM = Penglai.id("animations/entity/effect/refining_core_orb.animation.json");
    private static final ResourceLocation GLOW_TEX = Penglai.id("textures/entity/space_rift_glow.png");
    private static final ThreadLocal<Vector3f> NORMAL_SCRATCH = ThreadLocal.withInitial(Vector3f::new);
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

    private GeoEntityRenderer<RefiningCoreOrbEntity> getOrCreateGeoDelegate() {
        if (geoDelegate == null) {
            geoDelegate = new GeoEntityRenderer<>(context, new GeoModel<>() {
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
                    return ClientRenderCaches.translucentEmissive(texture);
                }
            });
        }
        return geoDelegate;
    }

    public static void clearGeoCache() {
        cachedGeneration = -1;
        hasGeoAssets = false;
    }

    @Override
    public ResourceLocation getTextureLocation(RefiningCoreOrbEntity entity) {
        return isGeoReady() ? ORB_TEX : GLOW_TEX;
    }

    @Override
    public void render(RefiningCoreOrbEntity entity,
                       float entityYaw,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight) {
        if (isGeoReady()) {
            getOrCreateGeoDelegate().render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
            return;
        }
        RefiningState.Style style = entity.getStyle();
        int r, g, b;
        switch (style) {
            case LOTUS_BUD -> {
                r = 255; g = 112; b = 148;
            }
            case WILLOW_COCOON -> {
                r = 104; g = 242; b = 178;
            }
            default -> {
                r = 255; g = 208; b = 96;
            }
        }
        float age = entity.tickCount + partialTick;
        float pulse = 0.38F + 0.06F * Mth.sin(age * 0.25F);

        VertexConsumer consumer = bufferSource.getBuffer(ClientRenderCaches.translucentEmissive(GLOW_TEX));
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.36F, 0.0F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(age * 3.5F));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f m = pose.pose();
        Vector3f n = pose.transformNormal(0.0F, 1.0F, 0.0F, NORMAL_SCRATCH.get());
        float nx = n.x, ny = n.y, nz = n.z;
        vtx(consumer, m, -pulse, -pulse, 0.0F, 0.0F, 1.0F, r, g, b, 235, nx, ny, nz);
        vtx(consumer, m, pulse, -pulse, 0.0F, 1.0F, 1.0F, r, g, b, 235, nx, ny, nz);
        vtx(consumer, m, pulse, pulse, 0.0F, 1.0F, 0.0F, r, g, b, 235, nx, ny, nz);
        vtx(consumer, m, -pulse, pulse, 0.0F, 0.0F, 0.0F, r, g, b, 235, nx, ny, nz);
        poseStack.popPose();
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
