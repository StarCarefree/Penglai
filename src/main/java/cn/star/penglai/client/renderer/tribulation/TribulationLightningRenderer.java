package cn.star.penglai.client.renderer.tribulation;

import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxRenderTypes;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.ShaderPassDetector;
import cn.star.penglai.tribulation.TribulationLightningEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class TribulationLightningRenderer extends EntityRenderer<TribulationLightningEntity> {

    public TribulationLightningRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.shadowStrength = 0.0F;
    }

    public static void clearGeoCache() {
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
        float age = entity.tickCount + partialTick;
        float duration = Math.max(1.0F, entity.getDurationTicks());
        float progress = Mth.clamp(age / duration, 0.0F, 1.0F);
        int wave = entity.getWaveIndex();
        float radius = Math.max(1.2F, entity.getEffectRadius());
        boolean isFinalTier = wave >= 6;
        float intensity = isFinalTier ? 1.45F : (1.0F + wave * 0.05F);
        int seed = entity.getId() * 48271 + wave * 1973;

        poseStack.pushPose();
        if (entity.isWarning()) {
            renderWarning(poseStack, buffer, progress, age, radius, isFinalTier);
        } else {
            renderStrike(poseStack, buffer, progress, age, radius, intensity, seed, isFinalTier);
        }
        poseStack.popPose();
    }

    private static void renderWarning(PoseStack ps, MultiBufferSource buf,
                                      float progress, float age, float radius, boolean isFinalTier) {
        int primary = isFinalTier ? 0xD69EFF : 0xB88CFF;
        int secondary = isFinalTier ? 0x3D135C : 0x261242;
        int accent = isFinalTier ? 0xFFF6D6 : 0xF5ECFF;
        float alphaMul = ArtGeometryHelper.smoothstep(0.0F, 0.22F, progress) * (0.65F + 0.35F * Mth.sin(age * 0.55F));

        // 1. softVeil：地面紫墨衬底 + 高空聚雷紫墨涡云
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), radius * 1.15F, 0.04F, 24, secondary, secondary, (int) (95 * alphaMul));
        // 高空聚雷紫墨涡云
        ps.pushPose();
        ps.translate(0.0F, 15.5F, 0.0F);
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), radius * 2.4F, 3.2F, 18, 5, -0.04F, Mth.HALF_PI * 0.9F, age * 0.015F, 0.0F, 2.0F, 1.4F, secondary, primary, (int) (185 * alphaMul));
        ps.popPose();

        // 2. additiveCrisp：逆向收紧引雷古阵
        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        ps.pushPose();
        ps.translate(0.0F, 0.08F, 0.0F);
        ps.last().pose().rotateY(-age * 0.032F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), radius, 0.0F, primary, (int) (200 * alphaMul));
        ps.popPose();

        // 3. additiveGlow(energyRibbon)：外环与收缩内环
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), radius, 0.26F, 0.10F, 24, primary, accent, (int) (190 * alphaMul), age * 0.05F);
        float shrinkR = Math.max(0.25F, radius * (1.0F - 0.72F * progress));
        ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), shrinkR, 0.20F, 0.14F, 24, accent, primary, (int) (225 * alphaMul), -age * 0.09F);

        // 4. lightningCore：中轴引雷丝直通云霄
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        float threadW = 0.045F + 0.055F * progress;
        ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.0F, 0.0F, 0.0F, 36.0F, 0.0F,
                threadW, threadW * 0.65F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (185 * alphaMul));
    }

    private static void renderStrike(PoseStack ps, MultiBufferSource buf,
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
        float height = 48.0F;
        int flickSeed = seed + ((int) (age * 0.5F)) * 7919;

        // 1. softVeil：高空紫墨劫云天幕 + 雷柱外侧紫墨气晕（压实白昼紫色层次）
        float coreW = (0.26F + 0.14F * intensity) * (0.65F + 0.35F * fadeOut);
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ps.pushPose();
        ps.translate(0.0F, 16.5F, 0.0F);
        float cloudR = Math.max(9.0F, radius * (isFinalTier ? 3.2F : 2.6F));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), cloudR, 4.0F, 22, 6, -0.05F, Mth.HALF_PI * 0.92F, age * 0.012F, age * 0.006F, 2.4F, 1.5F, secondary, primary, (int) (198 * alphaMul));
        ps.popPose();
        ArtGeometryHelper.drawScrollingCylinder(veil, ps.last(), coreW * 5.2F, coreW * 3.4F, height, 12, -age * 0.08F, -age * 0.25F, 2.0F, 3.0F, 0x451475, (int) (110 * alphaMul));

        // 2. lightningCore：粗壮 3D 分形紫霄雷霆主干 + 3 条受约束电弧支脉
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawFractalLightning3D(core, ps.last(),
                0.0F, height, 0.0F,
                0.0F, 0.0F, 0.0F,
                4, 2.2F * Math.min(1.5F, intensity), coreW,
                flickSeed, isFinalTier ? 4 : 3, secondary, primary, accent, (int) (255 * alphaMul));

        // 3. additiveGlow(energyRibbon)：外层半透明雷瀑光柱 + 三层扩散冲击环
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), coreW * 4.8F, coreW * 3.0F, height, 14, age * 0.12F, -age * 0.38F, 2.0F, 4.0F, primary, (int) (165 * alphaMul));
        if (isFinalTier) {
            ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), coreW * 6.8F, coreW * 4.0F, height * 0.92F, 12, -age * 0.08F, -age * 0.28F, 2.0F, 3.0F, 0xFFF0B8, (int) (88 * alphaMul));
        }
        float w1 = radius * (0.45F + 1.45F * progress);
        ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), w1, 0.45F * intensity, 0.12F, 28, primary, accent, (int) (235 * alphaMul), age * 0.08F);
        ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), w1 * 0.72F, 0.30F, 0.35F + progress * 2.8F, 24, secondary, primary, (int) (185 * alphaMul), -age * 0.10F);
        ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), w1 * 0.48F, 0.22F, 0.95F + progress * 5.6F, 20, accent, primary, (int) (155 * alphaMul), age * 0.12F);

        // 4. additiveGlow(radialAura)：落点柔光核
        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
        ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), radius * (0.9F + 0.5F * progress), 0.08F, 22, accent, primary, (int) (210 * alphaMul));
    }
}
