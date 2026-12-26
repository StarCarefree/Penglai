package cn.star.penglai.client.renderer.tribulation;

import cn.star.penglai.art.CelestialArchetype;
import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import cn.star.penglai.client.renderer.vfx.CelestialPhenomenonManager;
import cn.star.penglai.client.renderer.vfx.FloatingBlockDebrisManager;
import cn.star.penglai.client.renderer.vfx.PenglaiCameraImpulse;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxRenderTypes;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.ShaderPassDetector;
import cn.star.penglai.client.renderer.vfx.TerrainConformMesh;
import cn.star.penglai.client.renderer.vfx.TerrainOverlayDecalManager;
import cn.star.penglai.client.renderer.vfx.VoxelAvatarRenderer;
import cn.star.penglai.tribulation.TribulationLightningEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.HashSet;
import java.util.Set;

public final class TribulationLightningRenderer extends EntityRenderer<TribulationLightningEntity> {
    private static final int MAX_TRACKED_IDS = 128;
    private static final Set<Integer> TRIGGERED_STRIKES = new HashSet<>();
    private static final Set<Integer> TRIGGERED_WARNINGS = new HashSet<>();

    public TribulationLightningRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.shadowStrength = 0.0F;
    }

    public static void clearGeoCache() {
        TRIGGERED_STRIKES.clear();
        TRIGGERED_WARNINGS.clear();
    }

    private static void markTracked(Set<Integer> set, int id) {
        if (set.size() >= MAX_TRACKED_IDS) {
            set.clear();
        }
        set.add(id);
    }

    private static int packArgb(int alpha, int rgb) {
        return (Mth.clamp(alpha, 0, 255) << 24) | (rgb & 0x00FFFFFF);
    }

    @Override
    public ResourceLocation getTextureLocation(TribulationLightningEntity entity) {
        return PenglaiVfxTextures.radialAura();
    }

    @Override
    public void render(TribulationLightningEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (ShaderPassDetector.isShadowPass()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc != null ? mc.level : null;
        float age = entity.tickCount + partialTick;
        float duration = Math.max(1.0F, entity.getDurationTicks());
        float progress = Mth.clamp(age / duration, 0.0F, 1.0F);
        int wave = entity.getWaveIndex();
        float radius = Math.max(3.5F, entity.getEffectRadius());
        boolean isFinalTier = wave >= 6;
        float intensity = isFinalTier ? 1.55F : (1.10F + wave * 0.06F);
        int seed = entity.getId() * 48271 + wave * 1973;
        double ex = entity.getX(), ey = entity.getY(), ez = entity.getZ();

        poseStack.pushPose();
        if (entity.isWarning()) {
            if (!TRIGGERED_WARNINGS.contains(entity.getId())) {
                markTracked(TRIGGERED_WARNINGS, entity.getId());
                CelestialPhenomenonManager.trigger(CelestialArchetype.THUNDER_CATACLYSM,
                        ex, ey, ez, 96.0F, Math.max(18, entity.getDurationTicks() + 8),
                        isFinalTier ? 0xD69EFF : 0xB88CFF, 0xFFF5FF, 0.92F);
            }
            renderWarning(poseStack, buffer, level, ex, ey, ez, progress, age, radius, isFinalTier);
        } else {
            if (level != null && !TRIGGERED_STRIKES.contains(entity.getId())) {
                markTracked(TRIGGERED_STRIKES, entity.getId());
                CelestialPhenomenonManager.trigger(CelestialArchetype.THUNDER_CATACLYSM,
                        ex, ey, ez, 110.0F, Math.max(18, entity.getDurationTicks() - entity.tickCount + 2),
                        isFinalTier ? 0xD69EFF : 0xC599FF, 0xFFF6D6, 1.0F);
                CelestialPhenomenonManager.triggerSkyFlash(isFinalTier ? 0.36F : 0.28F, 5);
                TerrainOverlayDecalManager.spawnDecal(ex, ey, ez, Math.min(28.0F, Math.max(6.0F, radius * 1.4F)),
                        TerrainOverlayDecalManager.DecalKind.SCORCH_CRACK, isFinalTier ? 0xD69EFF : 0xC599FF, 200);
                FloatingBlockDebrisManager.spawnBurst(level, ex, ey, ez, Math.min(20.0F, Math.max(5.0F, radius * 1.2F)),
                        isFinalTier ? 28 : 16, FloatingBlockDebrisManager.MotionMode.EXPLOSIVE_ARC, 48, 0xC599FF);
                PenglaiCameraImpulse.addImpulse(ex, ey, ez, isFinalTier ? 1.85F : 1.25F, 18, 140.0F);
            }
            renderStrike(poseStack, buffer, level, ex, ey, ez, progress, age, radius, intensity, seed, isFinalTier);
        }
        poseStack.popPose();
    }

    private static void renderWarning(PoseStack ps, MultiBufferSource buf,
                                      ClientLevel level, double ex, double ey, double ez,
                                      float progress, float age, float radius, boolean isFinalTier) {
        int primary = isFinalTier ? 0xD69EFF : 0xB88CFF;
        int secondary = isFinalTier ? 0x3D135C : 0x261242;
        int accent = isFinalTier ? 0xFFF6D6 : 0xF5ECFF;
        float alphaMul = ArtGeometryHelper.smoothstep(0.0F, 0.22F, progress) * (0.68F + 0.32F * Mth.sin(age * 0.55F));
        float groundR = Math.min(28.0F, Math.max(6.0F, radius * 1.35F));

        // 1. pixelVeil：贴地紫墨底衬 + 高空 y+48m 双层劫云
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        if (level != null) {
            TerrainConformMesh.renderConformingOverlay(level, ps, veil, ex, ey, ez,
                    groundR * 1.08F, packArgb((int) (155 * alphaMul), secondary), 1.2F, age * 0.02F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
        }
        ps.pushPose();
        ps.translate(0.0F, 48.0F, 0.0F);
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), Math.max(24.0F, radius * 4.2F), 9.0F, 18, 5,
                -0.04F, Mth.HALF_PI * 0.9F, age * 0.015F, 0.0F, 2.2F, 1.5F, secondary, primary, (int) (205 * alphaMul));
        ps.popPose();

        // 2. 高空体素雷劫法印
        ps.pushPose();
        ps.translate(0.0F, 46.5F, 0.0F);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.THUNDER_EDICT_SEAL, ps, buf,
                isFinalTier ? 4.8F : 3.8F, primary, secondary, accent, alphaMul * 0.92F, age);
        ps.popPose();

        // 3. pixelAdditive(pxArrayBand)：贴地逆向收紧引雷古阵（极坐标无缝条带）
        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        if (level != null) {
            TerrainConformMesh.renderConformingOverlay(level, ps, arr, ex, ey, ez,
                    groundR, packArgb((int) (215 * alphaMul), primary), 1.0F, -age * 0.032F, TerrainConformMesh.UvMode.POLAR_RING, 0.70F);
            float shrinkR = Math.max(1.2F, groundR * (1.0F - 0.68F * progress));
            TerrainConformMesh.renderConformingOverlay(level, ps, arr, ex, ey, ez,
                    shrinkR, packArgb((int) (235 * alphaMul), accent), 1.0F, age * 0.05F, TerrainConformMesh.UvMode.POLAR_RING, 0.64F);
        }

        // 4. lightningCore：中轴引雷丝贯通百米云霄
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        float threadW = 0.14F + 0.16F * progress;
        ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.0F, 0.0F, 0.0F, 108.0F, 0.0F,
                threadW, threadW * 0.65F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (195 * alphaMul));
    }

    private static void renderStrike(PoseStack ps, MultiBufferSource buf,
                                     ClientLevel level, double ex, double ey, double ez,
                                     float progress, float age, float radius,
                                     float intensity, int seed, boolean isFinalTier) {
        float fadeIn = ArtGeometryHelper.smoothstep(0.0F, 0.08F, progress);
        float fadeOut = progress < 0.45F ? 1.0F : (1.0F - (progress - 0.45F) / 0.55F);
        float alphaMul = Mth.clamp(fadeIn * fadeOut * fadeOut, 0.0F, 1.0F);
        if (alphaMul <= 0.008F) {
            return;
        }
        int primary = isFinalTier ? 0xD69EFF : 0xC599FF;
        int secondary = isFinalTier ? 0x5A1C8E : 0x3A1A6E;
        int accent = isFinalTier ? 0xFFF6D6 : 0xFFF5FF;
        float height = 110.0F;
        int flickSeed = seed + ((int) (age * 0.5F)) * 7919;
        float coreW = (0.62F + 0.34F * intensity) * (0.65F + 0.35F * fadeOut);

        // 1. 贴地焦裂覆层（pixelVeil）
        if (level != null) {
            VertexConsumer scorch = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
            TerrainConformMesh.renderConformingOverlay(level, ps, scorch, ex, ey, ez,
                    Math.min(28.0F, radius * (1.2F + 0.9F * progress)), packArgb((int) (200 * alphaMul), secondary), 1.3F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
        }

        // 2. 高空 y+50m 双层紫墨劫云 + 紫墨外晕雷柱
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        ps.pushPose();
        ps.translate(0.0F, 50.0F, 0.0F);
        float cloudR = Math.max(26.0F, radius * (isFinalTier ? 4.8F : 3.8F));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), cloudR, 10.5F, 22, 6,
                -0.05F, Mth.HALF_PI * 0.92F, age * 0.012F, age * 0.006F, 2.4F, 1.5F, secondary, primary, (int) (215 * alphaMul));
        ps.popPose();
        ArtGeometryHelper.drawScrollingCylinder(veil, ps.last(), coreW * 4.2F, coreW * 2.8F, height, 12,
                -age * 0.08F, -age * 0.25F, 2.0F, 8.0F, 0x451475, (int) (135 * alphaMul));

        // 3. 高空雷劫法印
        ps.pushPose();
        ps.translate(0.0F, 48.0F, 0.0F);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.THUNDER_EDICT_SEAL, ps, buf,
                isFinalTier ? 5.2F : 4.2F, primary, secondary, accent, alphaMul * 0.95F, age);
        ps.popPose();

        // 4. lightningCore：贯通 110m 粗壮 3D 分形紫霄雷霆
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawFractalLightning3D(core, ps.last(),
                0.0F, height, 0.0F,
                0.0F, 0.0F, 0.0F,
                5, 4.8F * Math.min(1.5F, intensity), coreW,
                flickSeed, isFinalTier ? 5 : 4, secondary, primary, accent, (int) (255 * alphaMul));

        // 5. pixelAdditive(pxEnergyBeam)：外层通天雷瀑 + 贴地冲击波
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), coreW * 3.8F, coreW * 2.5F, height, 14,
                age * 0.12F, -age * 0.38F, 2.0F, 9.0F, primary, (int) (175 * alphaMul));
        if (isFinalTier) {
            ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), coreW * 5.2F, coreW * 3.4F, height * 0.95F, 12,
                    -age * 0.08F, -age * 0.28F, 2.0F, 7.0F, 0xFFF0B8, (int) (95 * alphaMul));
        }
        float w1 = Math.min(34.0F, radius * (0.65F + 2.1F * progress));
        if (level != null) {
            TerrainConformMesh.renderConformingOverlay(level, ps, rib, ex, ey, ez,
                    w1, packArgb((int) (235 * alphaMul), primary), 1.5F, age * 0.08F, TerrainConformMesh.UvMode.POLAR_RING, 0.72F);
        }
        ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), w1 * 0.68F, 0.45F, 0.45F + progress * 3.6F, 24, secondary, primary, (int) (190 * alphaMul), -age * 0.10F);
        ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), w1 * 0.44F, 0.35F, 1.2F + progress * 6.8F, 20, accent, primary, (int) (160 * alphaMul), age * 0.12F);

        // 6. pixelAdditive(radialAura)：落点雷核
        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
        ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), radius * (1.1F + 0.6F * progress), 0.10F, 22, accent, primary, (int) (215 * alphaMul));
    }
}
