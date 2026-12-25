package cn.star.penglai.client.renderer.art;

import cn.star.penglai.Penglai;
import cn.star.penglai.art.ArtEffectEntity;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ArtEffectRenderer extends EntityRenderer<ArtEffectEntity> {
    private static final int MAX_GEO_CACHE = 128;
    private static final Map<String, Boolean> GEO_ASSET_CHECK = new ConcurrentHashMap<>();
    private static final Map<String, FxAssetSet> FX_ASSET_SETS = new ConcurrentHashMap<>();
    private static final RenderTrigCache.UnitCircle CIRCLE_5 = RenderTrigCache.circle(5);
    private static final RenderTrigCache.UnitCircle CIRCLE_6 = RenderTrigCache.circle(6);
    private static final RenderTrigCache.UnitCircle CIRCLE_8 = RenderTrigCache.circle(8);
    private static final RenderTrigCache.UnitCircle CIRCLE_12 = RenderTrigCache.circle(12);
    private static volatile int cachedGeneration = -1;

    private record FxAssetSet(ResourceLocation geo, ResourceLocation tex, ResourceLocation anim, boolean hasTex) {
        boolean available() {
            return hasTex
                    && GeckoLibCache.getBakedModels().containsKey(geo)
                    && GeckoLibCache.getBakedAnimations().containsKey(anim);
        }
    }

    private final EntityRendererProvider.Context context;
    private @Nullable GeoEntityRenderer<ArtEffectEntity> geoDelegate;

    public ArtEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
        this.shadowRadius = 0.0F;
        this.shadowStrength = 0.0F;
    }

    private static void syncGeneration() {
        int gen = ClientRenderCaches.resourceGeneration();
        if (cachedGeneration != gen) {
            GEO_ASSET_CHECK.clear();
            FX_ASSET_SETS.clear();
            cachedGeneration = gen;
        }
    }

    private static FxAssetSet resolveFxAssets(String fxId) {
        syncGeneration();
        FxAssetSet cached = FX_ASSET_SETS.get(fxId);
        if (cached != null) {
            return cached;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getResourceManager() == null) {
            return new FxAssetSet(
                    Penglai.id("geo/entity/effect/" + fxId + ".geo.json"),
                    Penglai.id("textures/entity/effect/" + fxId + ".png"),
                    Penglai.id("animations/entity/effect/" + fxId + ".animation.json"),
                    false
            );
        }
        if (FX_ASSET_SETS.size() >= MAX_GEO_CACHE) {
            FX_ASSET_SETS.clear();
        }
        return FX_ASSET_SETS.computeIfAbsent(fxId, id -> {
            var rm = mc.getResourceManager();
            ResourceLocation geo = Penglai.id("geo/entity/effect/" + id + ".geo.json");
            ResourceLocation tex = Penglai.id("textures/entity/effect/" + id + ".png");
            ResourceLocation anim = Penglai.id("animations/entity/effect/" + id + ".animation.json");
            return new FxAssetSet(geo, tex, anim, rm.getResource(tex).isPresent());
        });
    }

    private GeoEntityRenderer<ArtEffectEntity> getOrCreateGeoDelegate() {
        if (geoDelegate == null) {
            geoDelegate = new GeoEntityRenderer<>(context, new GeoModel<ArtEffectEntity>() {
                private FxAssetSet assets(ArtEffectEntity entity) {
                    String fxId = ArtEffectEntity.resolveFxId(entity.getEffectKind());
                    return resolveFxAssets(fxId != null ? fxId : "fx_liangyi_sword_array");
                }

                @Override
                public ResourceLocation getModelResource(ArtEffectEntity animatable) {
                    return assets(animatable).geo();
                }

                @Override
                public ResourceLocation getTextureResource(ArtEffectEntity animatable) {
                    return assets(animatable).tex();
                }

                @Override
                public ResourceLocation getAnimationResource(ArtEffectEntity animatable) {
                    return assets(animatable).anim();
                }

                @Override
                public RenderType getRenderType(ArtEffectEntity animatable, ResourceLocation texture) {
                    return ClientRenderCaches.translucentEmissive(texture);
                }
            }) {
                @Override
                protected void applyRotations(ArtEffectEntity animatable, PoseStack poseStack,
                                              float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
                    // 朝向与缩放由 ArtEffectRenderer 按术法类型统一控制
                }
            };
        }
        return geoDelegate;
    }

    public static boolean hasCustomGeoModel(String kind) {
        String fxId = ArtEffectEntity.resolveFxId(kind);
        if (fxId != null) {
            return resolveFxAssets(fxId).available();
        }
        syncGeneration();
        Boolean cached = GEO_ASSET_CHECK.get(kind);
        if (cached != null) {
            return cached;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getResourceManager() == null) {
            return false;
        }
        if (GEO_ASSET_CHECK.size() >= MAX_GEO_CACHE) {
            GEO_ASSET_CHECK.clear();
        }
        return GEO_ASSET_CHECK.computeIfAbsent(kind, k ->
                mc.getResourceManager().getResource(Penglai.id("geo/entity/art/" + k + ".geo.json")).isPresent());
    }

    public static void clearGeoCache() {
        GEO_ASSET_CHECK.clear();
        FX_ASSET_SETS.clear();
        cachedGeneration = -1;
    }

    @Override
    public ResourceLocation getTextureLocation(ArtEffectEntity entity) {
        String fxId = ArtEffectEntity.resolveFxId(entity.getEffectKind());
        if (fxId != null) {
            FxAssetSet set = resolveFxAssets(fxId);
            if (set.available()) {
                return set.tex();
            }
        }
        return ArtProceduralTextures.softGlow();
    }

    private boolean tryRenderGeoEffect(ArtEffectEntity entity, String kind, float radius, float length,
                                       float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
        String fxId = ArtEffectEntity.resolveFxId(kind);
        if (fxId == null) {
            return false;
        }
        FxAssetSet assets = resolveFxAssets(fxId);
        if (!assets.available()) {
            return false;
        }
        poseStack.pushPose();
        switch (kind) {
            case "liangyi_array" -> {
                float s = Mth.clamp(radius / 1.7F, 0.8F, 6.0F);
                poseStack.scale(s, s, s);
            }
            case "qiutian_finger" -> {
                float s = Mth.clamp(Math.max(radius / 1.5F, length / 3.8F), 0.9F, 4.5F);
                poseStack.scale(s, s, s);
            }
            case "xuanbing_lotus" -> {
                float s = Mth.clamp(radius / 1.75F, 0.7F, 4.0F);
                poseStack.scale(s, s, s);
            }
            case "lihuo_phoenix" -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRotDeg()));
                float s = Mth.clamp(radius / 1.8F, 0.8F, 3.5F);
                poseStack.scale(s, s, s);
            }
            case "qinglian_sanctuary" -> {
                float s = Mth.clamp(radius / 1.8F, 0.8F, 5.0F);
                poseStack.scale(s, s, s);
            }
            case "canghai_wave" -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRotDeg()));
                float s = Mth.clamp(radius / 1.8F, 0.8F, 4.5F);
                poseStack.scale(s, s, s);
            }
            case "jiuxiao_bolt" -> {
                float xz = Mth.clamp(radius / 1.4F, 0.7F, 3.0F);
                float y = Mth.clamp(length / 4.0F, 1.5F, 6.0F);
                poseStack.scale(xz, y, xz);
            }
            case "jiuxiao_cloud" -> {
                float xz = Mth.clamp(radius / 2.0F, 1.0F, 4.5F);
                float y = Mth.clamp(length / 4.2F, 1.5F, 5.0F);
                poseStack.scale(xz, y, xz);
            }
            case "xinghe_dome" -> {
                float xz = Mth.clamp(radius / 2.2F, 1.0F, 4.5F);
                float y = Mth.clamp(radius / 2.6F, 1.2F, 3.5F);
                poseStack.scale(xz, y, xz);
            }
            case "xinghe_sword" -> {
                float s = Mth.clamp(length / 4.0F, 0.7F, 3.0F);
                poseStack.scale(s, s, s);
            }
            case "dingxian_seal" -> {
                float s = Mth.clamp(radius / 1.6F, 0.7F, 3.2F);
                poseStack.scale(s, s, s);
            }
            case "sushi_astrolabe" -> {
                float s = Mth.clamp(radius / 1.65F, 0.65F, 3.2F);
                poseStack.scale(s, s, s);
            }
            default -> {
            }
        }
        getOrCreateGeoDelegate().render(entity, entityYaw, partialTick, poseStack, buffer, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
        return true;
    }

    @Override
    public void render(ArtEffectEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        String kind = entity.getEffectKind();
        float progress = entity.getProgress(partialTick);
        float age = entity.tickCount + partialTick;
        float fadeOut = progress < 0.78F ? 1.0F : (1.0F - (progress - 0.78F) / 0.22F);
        float fadeIn = Math.min(1.0F, age / 4.0F);
        float alphaMul = Mth.clamp(fadeIn * fadeOut, 0.0F, 1.0F);
        if (alphaMul <= 0.01F) {
            return;
        }
        int color = entity.getColorHex();
        float radius = entity.getRadius();
        float length = entity.getLength();

        if (tryRenderGeoEffect(entity, kind, radius, length, entityYaw, partialTick, poseStack, buffer)) {
            return;
        }

        poseStack.pushPose();
        switch (kind) {
            case "yulei_bolt" -> renderLightningBolt(poseStack, buffer, 0.35F, length, color, alphaMul, age);
            case "jiuxiao_bolt" -> {
                renderLightningBolt(poseStack, buffer, 0.95F, length, color, alphaMul, age);
                VertexConsumer glow = buffer.getBuffer(ArtProceduralTextures.immortalArrayType());
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(age * 4.5F));
                ArtGeometryHelper.drawFlatDisc(glow, poseStack.last(), radius * (0.6F + 0.4F * progress), 0.12F, color, (int) (180 * alphaMul));
                poseStack.popPose();
            }
            case "shenhuo_plume" -> renderGlowOrb(poseStack, buffer, radius * 1.15F, color, (int) (220 * alphaMul));
            case "luoshui_ring" -> {
                VertexConsumer ring = buffer.getBuffer(ArtProceduralTextures.softGlowType());
                float r1 = radius * Mth.clamp(progress * 1.25F, 0.15F, 1.0F);
                PoseStack.Pose pose = poseStack.last();
                ArtGeometryHelper.drawRing(ring, pose, r1, 0.28F, 0.08F, 36, color, (int) (200 * alphaMul));
                ArtGeometryHelper.drawRing(ring, pose, r1 * 0.68F, 0.18F, 0.14F, 32, 0xE8FFF9, (int) (160 * alphaMul));
            }
            case "qingfeng_blade", "jiyi_wave" -> renderSlashWave(poseStack, buffer, entity, length, color, alphaMul, kind.equals("jiyi_wave"));
            case "huichun_dew" -> {
                VertexConsumer glow = buffer.getBuffer(ArtProceduralTextures.softGlowType());
                poseStack.pushPose();
                poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
                PoseStack.Pose orbPose = poseStack.last();
                int orbAlpha = (int) (215 * alphaMul);
                ArtGeometryHelper.drawBillboardQuad(glow, orbPose, 0.55F * 1.8F, 0.55F * 1.8F, color, orbAlpha / 2);
                ArtGeometryHelper.drawBillboardQuad(glow, orbPose, 0.55F, 0.55F, 0xFFFFFF, orbAlpha);
                poseStack.popPose();
                poseStack.pushPose();
                poseStack.translate(0.0F, -2.0F, 0.0F);
                ArtGeometryHelper.drawRing(glow, poseStack.last(), 1.2F + progress * 0.8F, 0.16F, 0.08F, 24, color, (int) (150 * alphaMul));
                poseStack.popPose();
            }
            case "xuanshi_wall" -> renderXuanshiWall(poseStack, buffer, entity, color, alphaMul);
            case "luangu_wave" -> renderLuanguWave(poseStack, buffer, entity, radius, length, color, alphaMul, age);
            case "liuyun_trail" -> renderSpatialLine(poseStack, buffer, entity, 0.35F, color, alphaMul, ArtProceduralTextures.swordSlashType());
            case "zhenyue_quake" -> renderQuakeRings(poseStack, buffer, radius, progress, color, alphaMul);
            case "qinglian_orbit" -> renderOrbitBlades(poseStack, buffer, radius, age, color, alphaMul);
            case "douzhan_seal" -> renderDouzhanSeal(poseStack, buffer, radius, progress, color, alphaMul, age);
            case "liangyi_array" -> renderLiangyiArray(poseStack, buffer, radius, age, color, alphaMul);
            case "qiutian_finger" -> renderQiutianFinger(poseStack, buffer, radius, length, progress, color, alphaMul, age);
            case "wanxian_array" -> renderWanxianArray(poseStack, buffer, radius, age, color, alphaMul);
            case "xuanbing_lotus" -> {
                VertexConsumer petal = buffer.getBuffer(ArtProceduralTextures.lotusPetalType());
                float open = Math.min(1.0F, age / 10.0F);
                ArtGeometryHelper.drawLotusBloom(petal, poseStack, 6, radius, radius * 1.15F, open, color, (int) (210 * alphaMul));
            }
            case "lihuo_phoenix" -> renderPhoenixWings(poseStack, buffer, entity, radius, color, alphaMul, age);
            case "lihuo_trail" -> {
                VertexConsumer glow = buffer.getBuffer(ArtProceduralTextures.softGlowType());
                ArtGeometryHelper.drawFlatDisc(glow, poseStack.last(), radius * 0.9F, 0.08F, color, (int) (145 * alphaMul));
            }
            case "dingxian_seal" -> renderDingxianSeal(poseStack, buffer, radius, age, color, alphaMul);
            case "sushi_astrolabe" -> renderAstrolabe(poseStack, buffer, radius, age, color, alphaMul);
            case "duanyin_line" -> renderSpatialLine(poseStack, buffer, entity, 0.14F, color, alphaMul, ArtProceduralTextures.swordSlashType());
            case "suodi_rift" -> renderSuodiRift(poseStack, buffer, entity, color, alphaMul, age);
            case "jiuxiao_cloud" -> renderJiuxiaoCloud(poseStack, buffer, radius, length, age, color, alphaMul);
            case "canghai_wave" -> renderCanghaiWave(poseStack, buffer, entity, radius, length, color, alphaMul, age);
            case "xinghe_dome" -> renderXingheDome(poseStack, buffer, radius, age, color, alphaMul);
            case "xinghe_sword" -> renderFallingSword(poseStack, buffer, progress, length, color, alphaMul, age);
            case "qinglian_sanctuary" -> renderQinglianSanctuary(poseStack, buffer, radius, age, color, alphaMul);
            case "xushen_chain" -> renderSpatialLine(poseStack, buffer, entity, 0.22F, color, alphaMul, ArtProceduralTextures.lightningStreakType());
            default -> renderGlowOrb(poseStack, buffer, radius * 0.5F, color, (int) (180 * alphaMul));
        }
        poseStack.popPose();
    }

    private void renderLightningBolt(PoseStack poseStack, MultiBufferSource buffer,
                                     float width, float height, int color, float alphaMul, float age) {
        VertexConsumer vc = buffer.getBuffer(ArtProceduralTextures.lightningStreakType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 16.0F));
        ArtGeometryHelper.drawSwordBlade(vc, poseStack.last(), width * 2.1F, height, color, (int) (235 * alphaMul));
        poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
        ArtGeometryHelper.drawSwordBlade(vc, poseStack.last(), width * 1.1F, height, 0xFFFFFF, (int) (255 * alphaMul));
        poseStack.popPose();
    }

    private void renderGlowOrb(PoseStack poseStack, MultiBufferSource buffer, float size, int color, int alpha) {
        VertexConsumer vc = buffer.getBuffer(ArtProceduralTextures.softGlowType());
        poseStack.pushPose();
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        PoseStack.Pose pose = poseStack.last();
        ArtGeometryHelper.drawBillboardQuad(vc, pose, size * 1.8F, size * 1.8F, color, alpha / 2);
        ArtGeometryHelper.drawBillboardQuad(vc, pose, size, size, 0xFFFFFF, alpha);
        poseStack.popPose();
    }

    private void renderSlashWave(PoseStack poseStack, MultiBufferSource buffer, ArtEffectEntity entity,
                                 float width, int color, float alphaMul, boolean crispCrescent) {
        VertexConsumer vc = buffer.getBuffer(ArtProceduralTextures.swordSlashType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRotDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getXRotDeg()));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        PoseStack.Pose pose = poseStack.last();
        ArtGeometryHelper.drawFlatDisc(vc, pose, width * (crispCrescent ? 0.65F : 0.45F), 0.0F, color, (int) (235 * alphaMul));
        if (crispCrescent) {
            ArtGeometryHelper.drawFlatDisc(vc, pose, width * 0.48F, 0.06F, 0xFFFFFF, (int) (210 * alphaMul));
        }
        poseStack.popPose();
    }

    private void renderXuanshiWall(PoseStack poseStack, MultiBufferSource buffer,
                                   ArtEffectEntity entity, int color, float alphaMul) {
        VertexConsumer vc = buffer.getBuffer(ArtProceduralTextures.dingSealType());
        int alpha = (int) (185 * alphaMul);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRotDeg()));
        for (int i = -1; i <= 1; i++) {
            poseStack.pushPose();
            poseStack.translate(i * 1.05F, 0.0F, Math.abs(i) * -0.18F);
            ArtGeometryHelper.drawBoxPrism(vc, poseStack.last(), 0.44F, i == 0 ? 2.4F : 2.0F, 0.12F, color, alpha);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private void renderLuanguWave(PoseStack poseStack, MultiBufferSource buffer, ArtEffectEntity entity,
                                  float radius, float length, int color, float alphaMul, float age) {
        VertexConsumer vc = buffer.getBuffer(ArtProceduralTextures.swordSlashType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRotDeg()));
        ArtGeometryHelper.drawSwordBlade(vc, poseStack.last(), radius * 2.2F, 4.4F, color, (int) (245 * alphaMul));
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.taijiArrayType());
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 5.0F));
        ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), radius * 0.95F, -0.4F, color, (int) (165 * alphaMul));
        poseStack.popPose();
    }

    private void renderQuakeRings(PoseStack poseStack, MultiBufferSource buffer,
                                  float radius, float progress, int color, float alphaMul) {
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.immortalArrayType());
        ArtGeometryHelper.drawFlatDisc(arr, pose, radius * Mth.clamp(progress * 1.4F, 0.2F, 1.0F), 0.12F, color, (int) (185 * alphaMul));
        VertexConsumer glow = buffer.getBuffer(ArtProceduralTextures.softGlowType());
        ArtGeometryHelper.drawRing(glow, pose, radius * progress, 0.38F, 0.18F, 36, 0xFFFFFF, (int) (210 * alphaMul));
    }

    private void renderOrbitBlades(PoseStack poseStack, MultiBufferSource buffer,
                                   float radius, float age, int color, float alphaMul) {
        VertexConsumer blade = buffer.getBuffer(ArtProceduralTextures.lotusPetalType());
        int alpha = (int) (235 * alphaMul);
        float baseAng = age * 0.16F;
        float cosB = Mth.cos(baseAng);
        float sinB = Mth.sin(baseAng);
        float[] cs = CIRCLE_5.cos;
        float[] ss = CIRCLE_5.sin;
        Quaternionf tiltX = Axis.XP.rotationDegrees(78.0F);
        float step = Mth.TWO_PI / 5.0F;
        for (int i = 0; i < 5; i++) {
            float c = cs[i] * cosB - ss[i] * sinB;
            float s = ss[i] * cosB + cs[i] * sinB;
            float angle = baseAng + i * step;
            poseStack.pushPose();
            poseStack.translate(c * radius, 0.25F * Mth.sin(age * 0.12F + i), s * radius);
            poseStack.mulPose(Axis.YP.rotation(-angle));
            poseStack.mulPose(tiltX);
            ArtGeometryHelper.drawSwordBlade(blade, poseStack.last(), 0.42F, 1.55F, color, alpha);
            poseStack.popPose();
        }
    }

    private void renderDouzhanSeal(PoseStack poseStack, MultiBufferSource buffer,
                                   float radius, float progress, int color, float alphaMul, float age) {
        float dropY = progress < 0.33F ? Mth.lerp(progress / 0.33F, 9.0F, 0.0F) : 0.0F;
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.immortalArrayType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 3.0F));
        ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), radius, 0.1F, color, (int) (185 * alphaMul));
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.translate(0.0F, dropY, 0.0F);
        VertexConsumer seal = buffer.getBuffer(ArtProceduralTextures.dingSealType());
        ArtGeometryHelper.drawBoxPrism(seal, poseStack.last(), radius * 0.36F, radius * 0.52F, radius * 0.36F, color, (int) (200 * alphaMul));
        poseStack.popPose();
    }

    private void renderLiangyiArray(PoseStack poseStack, MultiBufferSource buffer,
                                    float radius, float age, int color, float alphaMul) {
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.taijiArrayType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 2.2F));
        ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), radius, 0.12F, color, (int) (215 * alphaMul));
        poseStack.popPose();
        VertexConsumer blade = buffer.getBuffer(ArtProceduralTextures.swordSlashType());
        int alpha = (int) (230 * alphaMul);
        float baseAng = -age * 0.08F;
        float cosB = Mth.cos(baseAng);
        float sinB = Mth.sin(baseAng);
        float[] cs = CIRCLE_6.cos;
        float[] ss = CIRCLE_6.sin;
        float orbitR = radius * 0.62F;
        Quaternionf flipX = Axis.XP.rotationDegrees(180.0F);
        for (int i = 0; i < 6; i++) {
            float c = cs[i] * cosB - ss[i] * sinB;
            float s = ss[i] * cosB + cs[i] * sinB;
            float drop = 5.5F - ((age * 0.45F + i * 1.1F) % 5.5F);
            poseStack.pushPose();
            poseStack.translate(c * orbitR, drop, s * orbitR);
            poseStack.mulPose(flipX);
            int swordColor = (i & 1) == 0 ? 0xFFF5FAFF : 0xFF7FDAD2;
            ArtGeometryHelper.drawSwordBlade(blade, poseStack.last(), 0.48F, 2.3F, swordColor, alpha);
            poseStack.popPose();
        }
    }

    private void renderQiutianFinger(PoseStack poseStack, MultiBufferSource buffer,
                                     float radius, float length, float progress, int color, float alphaMul, float age) {
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.immortalArrayType());
        int arrAlpha = (int) (185 * alphaMul);
        for (int i = 0; i < 2; i++) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 9.0F + i * 2.2F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(age * (i == 0 ? 2.5F : -3.2F)));
            ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), radius * (1.2F + i * 0.3F), 0.0F, color, arrAlpha);
            poseStack.popPose();
        }
        float y = progress < 0.43F ? Mth.lerp(progress / 0.43F, 12.0F, 0.0F) : 0.0F;
        poseStack.pushPose();
        poseStack.translate(0.0F, y, 0.0F);
        VertexConsumer glow = buffer.getBuffer(ArtProceduralTextures.softGlowType());
        ArtGeometryHelper.drawBoxPrism(glow, poseStack.last(), radius * 0.32F, length * 0.72F, radius * 0.32F, color, (int) (205 * alphaMul));
        poseStack.popPose();
    }

    private void renderWanxianArray(PoseStack poseStack, MultiBufferSource buffer,
                                    float radius, float age, int color, float alphaMul) {
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.immortalArrayType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 0.9F));
        ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), radius, 0.12F, color, (int) (195 * alphaMul));
        poseStack.popPose();
        VertexConsumer beam = buffer.getBuffer(ArtProceduralTextures.softGlowType());
        int beamAlpha = (int) (135 * alphaMul);
        float baseAng = age * 0.015F;
        float cosB = Mth.cos(baseAng);
        float sinB = Mth.sin(baseAng);
        float[] cs = CIRCLE_8.cos;
        float[] ss = CIRCLE_8.sin;
        float orbitR = radius * 0.88F;
        for (int i = 0; i < 8; i++) {
            float c = cs[i] * cosB - ss[i] * sinB;
            float s = ss[i] * cosB + cs[i] * sinB;
            poseStack.pushPose();
            poseStack.translate(c * orbitR, 0.0F, s * orbitR);
            ArtGeometryHelper.drawCylinderBeam(beam, poseStack.last(), 0.36F, 0.10F, 3.8F, 10, color, beamAlpha);
            poseStack.popPose();
        }
    }

    private void renderPhoenixWings(PoseStack poseStack, MultiBufferSource buffer, ArtEffectEntity entity,
                                    float radius, int color, float alphaMul, float age) {
        VertexConsumer feather = buffer.getBuffer(ArtProceduralTextures.lotusPetalType());
        int alpha = (int) (220 * alphaMul);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRotDeg()));
        float flap = 14.0F * Mth.sin(age * 0.45F);
        for (int s = 0; s < 2; s++) {
            int side = s == 0 ? -1 : 1;
            for (int f = 0; f < 4; f++) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.ZP.rotationDegrees(side * (62.0F + flap - f * 12.0F)));
                poseStack.mulPose(Axis.YP.rotationDegrees(side * (16.0F + f * 8.0F)));
                ArtGeometryHelper.drawPetalQuad(feather, poseStack.last(), 1.15F, radius * (1.25F - f * 0.14F),
                        f == 0 ? 0xFFFFDF7A : color, alpha);
                poseStack.popPose();
            }
        }
        poseStack.popPose();
    }

    private void renderDingxianSeal(PoseStack poseStack, MultiBufferSource buffer,
                                    float radius, float age, int color, float alphaMul) {
        VertexConsumer seal = buffer.getBuffer(ArtProceduralTextures.dingSealType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 1.4F));
        ArtGeometryHelper.drawFlatDisc(seal, poseStack.last(), radius * 0.85F, 0.0F, color, (int) (240 * alphaMul));
        poseStack.popPose();
        VertexConsumer curtain = buffer.getBuffer(ArtProceduralTextures.softGlowType());
        poseStack.pushPose();
        poseStack.translate(0.0F, -3.5F, 0.0F);
        ArtGeometryHelper.drawCylinderBeam(curtain, poseStack.last(), radius * 0.72F, radius * 0.72F, 3.5F, 24, color, (int) (78 * alphaMul));
        poseStack.popPose();
    }

    private void renderAstrolabe(PoseStack poseStack, MultiBufferSource buffer,
                                 float radius, float age, int color, float alphaMul) {
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.immortalArrayType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-age * 4.2F));
        ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), radius, 0.1F, color, (int) (220 * alphaMul));
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.1F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 3.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(62.0F));
        ArtGeometryHelper.drawRing(arr, poseStack.last(), radius * 0.72F, 0.25F, 0.0F, 36, 0xFFFFFF, (int) (210 * alphaMul));
        poseStack.popPose();
    }

    private void renderSuodiRift(PoseStack poseStack, MultiBufferSource buffer, ArtEffectEntity entity,
                                 int color, float alphaMul, float age) {
        renderSpatialLine(poseStack, buffer, entity, 0.36F, color, alphaMul, ArtProceduralTextures.swordSlashType());
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.immortalArrayType());
        poseStack.pushPose();
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(age * 3.0F));
        ArtGeometryHelper.drawBillboardQuad(arr, poseStack.last(), 3.2F, 3.2F, color, (int) (180 * alphaMul));
        poseStack.popPose();
    }

    private void renderJiuxiaoCloud(PoseStack poseStack, MultiBufferSource buffer,
                                    float radius, float height, float age, int color, float alphaMul) {
        VertexConsumer cloud = buffer.getBuffer(ArtProceduralTextures.softGlowType());
        poseStack.pushPose();
        poseStack.translate(0.0F, height * 0.85F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 1.2F));
        PoseStack.Pose pose = poseStack.last();
        ArtGeometryHelper.drawFlatDisc(cloud, pose, radius * 1.1F, 0.0F, 0x52317D, (int) (165 * alphaMul));
        ArtGeometryHelper.drawRing(cloud, pose, radius * 0.9F, 1.2F, -0.35F, 32, color, (int) (150 * alphaMul));
        poseStack.popPose();
    }

    private void renderCanghaiWave(PoseStack poseStack, MultiBufferSource buffer, ArtEffectEntity entity,
                                   float radius, float height, int color, float alphaMul, float age) {
        VertexConsumer wave = buffer.getBuffer(ArtProceduralTextures.waveCrestType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRotDeg()));
        ArtGeometryHelper.drawCurvedWave(wave, poseStack.last(), radius * 2.1F, height, 3.6F, 10, color, (int) (220 * alphaMul));
        poseStack.translate(0.0F, 0.0F, -1.3F);
        ArtGeometryHelper.drawCurvedWave(wave, poseStack.last(), radius * 1.9F, height * 0.78F, 2.8F, 8, 0xE6FFFB, (int) (165 * alphaMul));
        poseStack.popPose();
    }

    private void renderXingheDome(PoseStack poseStack, MultiBufferSource buffer,
                                  float radius, float age, int color, float alphaMul) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 11.5F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 1.1F));
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.immortalArrayType());
        ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), radius, 0.0F, color, (int) (175 * alphaMul));

        VertexConsumer star = buffer.getBuffer(ArtProceduralTextures.starSigilType());
        Quaternionf camRot = this.entityRenderDispatcher.cameraOrientation();
        int starAlpha = (int) (225 * alphaMul);
        float baseAng = age * 0.025F;
        float cosB = Mth.cos(baseAng);
        float sinB = Mth.sin(baseAng);
        float[] cs = CIRCLE_12.cos;
        float[] ss = CIRCLE_12.sin;
        float orbitR = radius * 0.76F;
        for (int i = 0; i < 12; i++) {
            float c = cs[i] * cosB - ss[i] * sinB;
            float s = ss[i] * cosB + cs[i] * sinB;
            poseStack.pushPose();
            poseStack.translate(c * orbitR, -0.4F + 0.5F * Mth.sin(age * 0.08F + i), s * orbitR);
            poseStack.mulPose(camRot);
            ArtGeometryHelper.drawBillboardQuad(star, poseStack.last(), 1.8F, 1.8F, 0xFFFFFF, starAlpha);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private void renderFallingSword(PoseStack poseStack, MultiBufferSource buffer,
                                    float progress, float length, int color, float alphaMul, float age) {
        float y = progress < 0.44F ? Mth.lerp(progress / 0.44F, length, 0.0F) : 0.0F;
        VertexConsumer blade = buffer.getBuffer(ArtProceduralTextures.swordSlashType());
        poseStack.pushPose();
        poseStack.translate(0.0F, y, 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        ArtGeometryHelper.drawSwordBlade(blade, poseStack.last(), 0.75F, 3.6F, color, (int) (245 * alphaMul));
        poseStack.popPose();
        if (progress >= 0.40F) {
            VertexConsumer star = buffer.getBuffer(ArtProceduralTextures.starSigilType());
            ArtGeometryHelper.drawFlatDisc(star, poseStack.last(), 2.2F * (progress - 0.35F), 0.12F, color, (int) (190 * alphaMul));
        }
    }

    private void renderQinglianSanctuary(PoseStack poseStack, MultiBufferSource buffer,
                                         float radius, float age, int color, float alphaMul) {
        VertexConsumer arr = buffer.getBuffer(ArtProceduralTextures.immortalArrayType());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 0.75F));
        ArtGeometryHelper.drawFlatDisc(arr, poseStack.last(), radius, 0.10F, color, (int) (185 * alphaMul));
        poseStack.popPose();
        VertexConsumer petal = buffer.getBuffer(ArtProceduralTextures.lotusPetalType());
        float open = Math.min(1.0F, age / 20.0F);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-age * 0.45F));
        ArtGeometryHelper.drawLotusBloom(petal, poseStack, 12, radius * 0.78F, 4.2F, open, color, (int) (205 * alphaMul));
        poseStack.popPose();
    }

    private void renderSpatialLine(PoseStack poseStack, MultiBufferSource buffer, ArtEffectEntity entity,
                                   float halfWidth, int color, float alphaMul, RenderType renderType) {
        Vec3 target = entity.getTargetPos();
        Vec3 pos = entity.position();
        double dx = target.x - pos.x;
        double dy = target.y - pos.y;
        double dz = target.z - pos.z;
        if (dx * dx + dy * dy + dz * dz < 1.0E-4) {
            return;
        }
        VertexConsumer vc = buffer.getBuffer(renderType);
        ArtGeometryHelper.drawRibbonLine(vc, poseStack.last(), 0.0F, 0.0F, 0.0F,
                (float) dx, (float) dy, (float) dz, halfWidth, color, (int) (230 * alphaMul));
    }
}
