package cn.star.penglai.client.renderer.art;

import cn.star.penglai.art.ArtEffectEntity;
import cn.star.penglai.art.CelestialArchetype;
import cn.star.penglai.art.VfxArchetype;
import cn.star.penglai.client.renderer.vfx.CelestialPhenomenonManager;
import cn.star.penglai.client.renderer.vfx.FloatingBlockDebrisManager;
import cn.star.penglai.client.renderer.vfx.PenglaiCameraImpulse;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxEngine;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.TerrainOverlayDecalManager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class ArtEffectRenderer extends EntityRenderer<ArtEffectEntity> {

    public ArtEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.shadowStrength = 0.0F;
    }

    public static boolean hasCustomGeoModel(String kind) {
        return false;
    }

    public static void clearGeoCache() {
    }

    @Override
    public ResourceLocation getTextureLocation(ArtEffectEntity entity) {
        return PenglaiVfxTextures.radialAura();
    }

    @Override
    public void render(ArtEffectEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        // 非子实体在 PenglaiClient tickCount==1 统一触发，此处仅补子实体瞬间焦痕/闪电闪光
        String kind = entity.getEffectKind();
        boolean isChild = "jiuxiao_bolt".equals(kind)
                || "xinghe_sword".equals(kind)
                || "lihuo_trail".equals(kind);
        if (isChild && !entity.v3BurstTriggered) {
            entity.v3BurstTriggered = true;
            triggerV3ClientEffects(entity);
        }
        PenglaiVfxEngine.render(entity, partialTick, poseStack, buffer, this.entityRenderDispatcher.cameraOrientation());
    }

    private static void triggerV3ClientEffects(ArtEffectEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc != null ? mc.level : null;
        if (level == null) {
            return;
        }
        String kind = entity.getEffectKind();
        VfxArchetype arch = entity.getArchetype();
        CelestialArchetype celestial = entity.getCelestial();
        int tier = entity.getTierOrdinal();
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        float radius = Math.max(2.0F, entity.getRadius());
        int primary = entity.getColorHex();
        int accent = entity.getAccentColorHex();
        int dur = Math.max(30, entity.getDurationTicks());

        if ("jiuxiao_bolt".equals(kind)) {
            TerrainOverlayDecalManager.spawnDecal(x, y, z, Math.max(4.5F, radius * 1.35F),
                    TerrainOverlayDecalManager.DecalKind.SCORCH_CRACK, primary, 140);
            FloatingBlockDebrisManager.spawnBurst(level, x, y, z, Math.max(4.0F, radius), 10,
                    FloatingBlockDebrisManager.MotionMode.EXPLOSIVE_ARC, 36, primary);
            PenglaiCameraImpulse.addImpulse(x, y, z, 0.85F, 12, 96.0F);
            CelestialPhenomenonManager.triggerSkyFlash(0.28F, 4);
            return;
        }
        if ("xinghe_sword".equals(kind)) {
            TerrainOverlayDecalManager.spawnDecal(x, y, z, Math.max(3.6F, radius),
                    TerrainOverlayDecalManager.DecalKind.STAR_DUST, primary, 110);
            return;
        }
        if ("lihuo_trail".equals(kind)) {
            TerrainOverlayDecalManager.spawnDecal(x, y, z, Math.max(2.4F, radius),
                    TerrainOverlayDecalManager.DecalKind.SCORCH_CRACK, 0xE6531E, 70);
            return;
        }

        // 兜底本地注册天象源（保证单机或直接刷实体时也能改天换地）
        if (celestial != CelestialArchetype.NONE) {
            float skyIntensity = tier >= 3 ? 0.95F : 0.42F;
            float skyRadius = Math.max(radius * 2.5F, celestial.defaultRadius());
            CelestialPhenomenonManager.trigger(celestial, x, y, z, skyRadius, Math.max(14, dur),
                    primary, accent, skyIntensity);
        }

        float shake = switch (tier) {
            case 0 -> 0.0F;
            case 1 -> 0.35F;
            case 2 -> 0.95F;
            default -> 1.80F;
        };
        if (shake > 0.01F) {
            PenglaiCameraImpulse.addImpulse(x, y, z, shake, tier >= 3 ? 22 : 14, tier >= 3 ? 160.0F : 96.0F);
        }

        if (tier >= 1) {
            TerrainOverlayDecalManager.DecalKind decal = switch (arch) {
                case LIGHTNING_FRACTAL_BOLT, TRIBULATION_STORM_DOME, PHOENIX_FLAME_WINGS, SUNDERING_WAVE_CLEAVE ->
                        TerrainOverlayDecalManager.DecalKind.SCORCH_CRACK;
                case FROST_LOTUS_CRYSTAL -> TerrainOverlayDecalManager.DecalKind.FROST_SHEET;
                case TWELVE_PETAL_JADE_LOTUS, JADE_RIPPLE_WARD, COLOSSAL_JADE_PILLAR ->
                        TerrainOverlayDecalManager.DecalKind.LOTUS_BLOOM;
                case STAR_RIVER_SANCTUARY, ARMILLARY_TIME_REVERSAL, STASIS_CHRONO_SPHERE ->
                        TerrainOverlayDecalManager.DecalKind.STAR_DUST;
                case CANGHAI_TIDAL_CURTAIN -> TerrainOverlayDecalManager.DecalKind.TIDAL_FOAM;
                case CAUSAL_RIFT_SEVER -> TerrainOverlayDecalManager.DecalKind.VOID_SLASH;
                default -> TerrainOverlayDecalManager.DecalKind.STAR_DUST;
            };
            TerrainOverlayDecalManager.spawnDecal(x, y, z, Math.min(34.0F, Math.max(5.0F, radius * 0.95F)),
                    decal, primary, tier >= 3 ? 220 : 120);
        }

        if (tier >= 2) {
            FloatingBlockDebrisManager.MotionMode mode = switch (arch) {
                case STASIS_CHRONO_SPHERE, SOLAR_INK_VINE_REALM -> FloatingBlockDebrisManager.MotionMode.GRAVITY_SUSPEND;
                case ARMILLARY_TIME_REVERSAL -> FloatingBlockDebrisManager.MotionMode.TIME_REWIND;
                case GALE_SPIRAL_VORTEX, TWELVE_PETAL_JADE_LOTUS, TRIBULATION_STORM_DOME, STAR_RIVER_SANCTUARY ->
                        FloatingBlockDebrisManager.MotionMode.ORBITAL_VORTEX;
                default -> FloatingBlockDebrisManager.MotionMode.EXPLOSIVE_ARC;
            };
            int count = tier >= 3 ? 34 : 18;
            float debrisR = Math.min(32.0F, Math.max(8.0F, radius * 0.95F));
            int debrisDur = (mode == FloatingBlockDebrisManager.MotionMode.GRAVITY_SUSPEND
                    || mode == FloatingBlockDebrisManager.MotionMode.TIME_REWIND) ? Math.max(60, dur) : 52;
            FloatingBlockDebrisManager.spawnBurst(level, x, y, z, debrisR, count, mode, debrisDur, primary);
        }
    }
}
