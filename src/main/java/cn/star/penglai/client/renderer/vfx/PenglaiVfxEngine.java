package cn.star.penglai.client.renderer.vfx;

import cn.star.penglai.art.ArtEffectEntity;
import cn.star.penglai.art.VfxArchetype;
import cn.star.penglai.client.renderer.RenderTrigCache;
import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class PenglaiVfxEngine {
    private static final float LOD_DIST_SQ = 32.0F * 32.0F;
    private static final float MAX_DIST_SQ = 72.0F * 72.0F;
    private static final RenderTrigCache.UnitCircle CIRCLE_12 = RenderTrigCache.circle(12);
    private static final RenderTrigCache.UnitCircle CIRCLE_8 = RenderTrigCache.circle(8);
    private static final RenderTrigCache.UnitCircle CIRCLE_6 = RenderTrigCache.circle(6);
    private static final RenderTrigCache.UnitCircle CIRCLE_5 = RenderTrigCache.circle(5);

    private PenglaiVfxEngine() {
    }

    public static void render(ArtEffectEntity entity, float partialTick,
                              PoseStack poseStack, MultiBufferSource buffer,
                              Quaternionf cameraOrientation) {
        if (ShaderPassDetector.isShadowPass()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        double distSq = 0.0;
        if (mc != null && mc.gameRenderer != null) {
            Vec3 camPos = mc.gameRenderer.getMainCamera().getPosition();
            distSq = camPos.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
            if (distSq > MAX_DIST_SQ * 1.44F) {
                return;
            }
        }
        boolean lowLod = distSq > LOD_DIST_SQ;

        VfxArchetype arch = entity.getArchetype();
        String kind = entity.getEffectKind();
        float progress = entity.getProgress(partialTick);
        float age = entity.tickCount + partialTick;

        float tIn = arch.fadeInEnd();
        float tOut = arch.fadeOutStart();
        float alphaMul;
        float scaleEase = 1.0F;
        if (progress < tIn) {
            float u = progress / Math.max(0.01F, tIn);
            alphaMul = ArtGeometryHelper.smoothstep(0.0F, 1.0F, u);
            float inv = 1.0F - u;
            scaleEase = 1.0F - inv * inv * inv;
        } else if (progress > tOut) {
            float v = (progress - tOut) / Math.max(0.01F, 1.0F - tOut);
            float inv = 1.0F - v;
            alphaMul = inv * inv;
            scaleEase = 1.0F + 0.14F * v;
        } else {
            alphaMul = 1.0F;
            scaleEase = 1.0F + 0.04F * Mth.sin(age * 0.22F);
        }
        float intensity = Mth.clamp(entity.getIntensity(), 0.4F, 2.0F);
        alphaMul = Mth.clamp(alphaMul * Math.min(1.15F, 0.65F + 0.35F * intensity), 0.0F, 1.0F);
        if (alphaMul <= 0.008F) {
            return;
        }

        int primary = entity.getColorHex();
        int secondary = entity.getSecondaryColorHex();
        int accent = entity.getAccentColorHex();
        float radius = Math.max(0.3F, entity.getRadius());
        float length = Math.max(0.4F, entity.getLength());
        int seed = entity.getVfxSeed();
        int tier = entity.getTierOrdinal();
        float yawRad = -entity.getYRotDeg() * Mth.DEG_TO_RAD;
        float pitchRad = entity.getXRotDeg() * Mth.DEG_TO_RAD;

        poseStack.pushPose();
        switch (arch) {
            case SPIRIT_ARC_SLASH ->
                    renderSpiritArcSlash(poseStack, buffer, radius, length, yawRad, pitchRad, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case LIGHTNING_FRACTAL_BOLT ->
                    renderLightningFractalBolt(poseStack, buffer, radius, length, primary, secondary, accent, alphaMul, progress, age, seed, intensity, lowLod);
            case JADE_RIPPLE_WARD ->
                    renderJadeRippleWard(poseStack, buffer, cameraOrientation, kind, radius, primary, secondary, accent, alphaMul, progress, age, tier, lowLod);
            case TALISMAN_VEIL_BARRIER ->
                    renderTalismanVeilBarrier(poseStack, buffer, radius, length, yawRad, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case GALE_SPIRAL_VORTEX ->
                    renderGaleSpiralVortex(poseStack, buffer, cameraOrientation, kind, radius, length, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case SUNDERING_WAVE_CLEAVE ->
                    renderSunderingWaveCleave(poseStack, buffer, radius, length, yawRad, primary, secondary, accent, alphaMul, progress, scaleEase, age, lowLod);
            case SPEAR_STREAK_PIERCE ->
                    renderSpearStreakPierce(poseStack, buffer, entity, radius, length, yawRad, pitchRad, primary, secondary, accent, alphaMul, progress, age, lowLod);
            case ORBITING_SWORD_CROWN ->
                    renderOrbitingSwordCrown(poseStack, buffer, radius, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case ANCIENT_ARRAY_DOMAIN ->
                    renderAncientArrayDomain(poseStack, buffer, kind, radius, length, primary, secondary, accent, alphaMul, scaleEase, age, lowLod);
            case FROST_LOTUS_CRYSTAL ->
                    renderFrostLotusCrystal(poseStack, buffer, radius, length, primary, secondary, accent, alphaMul, progress, scaleEase, age, seed, lowLod);
            case PHOENIX_FLAME_WINGS ->
                    renderPhoenixFlameWings(poseStack, buffer, kind, radius, yawRad, primary, secondary, accent, alphaMul, scaleEase, age, lowLod);
            case COLOSSAL_JADE_PILLAR ->
                    renderColossalJadePillar(poseStack, buffer, kind, radius, length, primary, secondary, accent, alphaMul, progress, age, lowLod);
            case TRIBULATION_STORM_DOME ->
                    renderTribulationStormDome(poseStack, buffer, radius, length, primary, secondary, accent, alphaMul, age, seed, lowLod);
            case STAR_RIVER_SANCTUARY -> {
                if ("xinghe_sword".equals(kind)) {
                    renderFallingStarSword(poseStack, buffer, radius, length, yawRad, primary, secondary, accent, alphaMul, progress, age, seed, lowLod);
                } else {
                    renderStarRiverDome(poseStack, buffer, cameraOrientation, radius, primary, secondary, accent, alphaMul, age, lowLod);
                }
            }
            case CANGHAI_TIDAL_CURTAIN ->
                    renderCanghaiTidalCurtain(poseStack, buffer, radius, length, yawRad, primary, secondary, accent, alphaMul, progress, scaleEase, age, lowLod);
            case TWELVE_PETAL_JADE_LOTUS ->
                    renderTwelvePetalJadeLotus(poseStack, buffer, radius, length, primary, secondary, accent, alphaMul, progress, age, lowLod);
            case STASIS_CHRONO_SPHERE ->
                    renderStasisChronoSphere(poseStack, buffer, radius, primary, secondary, accent, alphaMul, progress, age, lowLod);
            case ARMILLARY_TIME_REVERSAL ->
                    renderArmillaryTimeReversal(poseStack, buffer, radius, primary, secondary, accent, alphaMul, progress, scaleEase, age, lowLod);
            case CAUSAL_RIFT_SEVER ->
                    renderCausalRiftSever(poseStack, buffer, entity, kind, radius, yawRad, primary, secondary, accent, alphaMul, progress, age, lowLod);
            case SOLAR_INK_VINE_REALM ->
                    renderSolarInkVineRealm(poseStack, buffer, entity, cameraOrientation, kind, radius, length, primary, secondary, accent, alphaMul, scaleEase, age, lowLod);
        }
        poseStack.popPose();
    }

    // 1. SPIRIT_ARC_SLASH（流光新月弧刃）
    private static void renderSpiritArcSlash(PoseStack ps, MultiBufferSource buf,
                                             float radius, float length, float yawRad, float pitchRad,
                                             int primary, int secondary, int accent,
                                             float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        int segs = lowLod ? 12 : 20;
        float arcDeg = tier >= 1 ? 135.0F : 116.0F;
        float arcR = Math.max(2.15F, length * 1.05F) * scaleEase;
        float w = Math.max(0.75F, radius * 0.65F);
        float ribW = Math.max(1.35F, radius * 1.15F);
        int pCol = tier == 0 ? 0x3EC9AA : primary;
        int sCol = tier == 0 ? 0x1D6B60 : secondary;
        float crossTilt = tier == 0 ? 0.52F : 0.34F;

        ps.last().pose().rotateY(yawRad).rotateX(pitchRad * 0.35F).rotateZ(0.55F);
        PoseStack.Pose pose = ps.last();

        // 严格按 RenderType 分相合批：宽幅青碧流风羽翼拖纱 -> 锐利刃锋 -> 玉白锋核
        VertexConsumer veilRib = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.energyRibbonTile()));
        ArtGeometryHelper.drawCurvedSlashArc3D(veilRib, pose, arcR * 0.94F, ribW, arcDeg * 1.04F, segs, crossTilt * 0.9F, sCol, pCol, (int) (130 * alphaMul), age * 0.06F);

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.slashArc()));
        ArtGeometryHelper.drawCurvedSlashArc3D(veil, pose, arcR * 0.96F, w * 1.15F, arcDeg, segs, crossTilt, sCol, pCol, (int) (115 * alphaMul), age * 0.08F);

        VertexConsumer glowRib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        ArtGeometryHelper.drawCurvedSlashArc3D(glowRib, pose, arcR * 0.98F, ribW * 0.92F, arcDeg * 1.02F, segs, crossTilt, sCol, pCol, (int) (175 * alphaMul), age * 0.14F);

        VertexConsumer glow = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.slashArc()));
        ArtGeometryHelper.drawCurvedSlashArc3D(glow, pose, arcR, w, arcDeg, segs, crossTilt, pCol, accent, (int) (225 * alphaMul), age * 0.12F);
        if (!lowLod) {
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            float halfArc = arcDeg * 0.5F * Mth.DEG_TO_RAD;
            int coreSegs = 12;
            Matrix4f m = pose.pose();
            int cr = ArtGeometryHelper.r(accent), cg = ArtGeometryHelper.g(accent), cb = ArtGeometryHelper.b(accent);
            int ca = (int) (235 * alphaMul);
            for (int i = 0; i < coreSegs; i++) {
                float t0 = i / (float) coreSegs;
                float t1 = (i + 1) / (float) coreSegs;
                float a0 = -halfArc + t0 * halfArc * 2.0F;
                float a1 = -halfArc + t1 * halfArc * 2.0F;
                float env = Mth.sin(((t0 + t1) * 0.5F) * Mth.PI);
                float hw = 0.045F + 0.075F * env;
                ArtGeometryHelper.drawCoreBeamSegment(core, m,
                        Mth.sin(a0) * arcR, 0.0F, Mth.cos(a0) * arcR,
                        Mth.sin(a1) * arcR, 0.0F, Mth.cos(a1) * arcR,
                        hw, hw, cr, cg, cb, (int) (ca * env));
            }
        }
    }

    // 2. LIGHTNING_FRACTAL_BOLT（3D 分形神雷电柱，与劫云彻底解耦）
    private static void renderLightningFractalBolt(PoseStack ps, MultiBufferSource buf,
                                                   float radius, float height,
                                                   int primary, int secondary, int accent,
                                                   float alphaMul, float progress, float age,
                                                   int seed, float intensity, boolean lowLod) {
        int flickSeed = seed + ((int) (age * 0.5F)) * 7919;
        float topY = height <= 13.0F ? Mth.clamp(height, 8.5F, 9.5F) : Math.max(12.0F, height);
        float dropFactor = progress < 0.12F ? (progress / 0.12F) : 1.0F;
        float startY = topY;
        float endY = topY * (1.0F - dropFactor);
        float coreW = (0.14F + 0.08F * intensity) * (progress > 0.55F ? (1.0F - (progress - 0.55F) / 0.45F * 0.72F) : 1.0F);
        int branches = lowLod ? 1 : (intensity > 1.2F ? 4 : 3);
        int sub = lowLod ? 3 : 4;

        // 阶段 1：顶端羽化聚雷微云消除凭空截断感
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), Math.max(1.6F, radius * 0.85F), startY, lowLod ? 10 : 16, secondary, secondary, (int) (135 * alphaMul));

        // 阶段 2：lightningCore 分形折线主干与支脉
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawFractalLightning3D(core, ps.last(),
                0.0F, startY, 0.0F,
                0.0F, endY, 0.0F,
                sub, Math.min(2.4F, 0.85F + radius * 0.32F), coreW,
                flickSeed, branches, secondary, primary, accent, (int) (250 * alphaMul));

        // 阶段 3：柔和外晕光柱（收细至 coreW*3.0F）+ 地面双层冲击环
        VertexConsumer ribbon = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        ArtGeometryHelper.drawScrollingCylinder(ribbon, ps.last(),
                coreW * 3.0F, coreW * 2.1F, topY, lowLod ? 8 : 12,
                age * 0.15F, -age * 0.32F, 2.0F, 3.0F, primary, (int) (125 * alphaMul));

        if (dropFactor > 0.85F) {
            float impactR = radius * (0.35F + 0.95F * progress);
            ArtGeometryHelper.drawFeatheredRing(ribbon, ps.last(), impactR, 0.35F + 0.2F * intensity, 0.10F, lowLod ? 16 : 24, primary, accent, (int) (210 * alphaMul), age * 0.08F);
            if (!lowLod) {
                ArtGeometryHelper.drawFeatheredRing(ribbon, ps.last(), impactR * 0.65F, 0.22F, 0.28F + progress * 1.4F, 20, secondary, primary, (int) (165 * alphaMul), -age * 0.10F);
            }
        }

        // 阶段 4：radialAura 顶端雷点与地面柔光核
        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
        ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), 1.45F, startY - 0.05F, lowLod ? 10 : 14, accent, primary, (int) (165 * alphaMul));
        if (dropFactor > 0.85F) {
            ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), Math.max(1.2F, radius * 0.75F), 0.08F, lowLod ? 12 : 20, accent, primary, (int) (175 * alphaMul * (1.0F - progress * 0.6F)));
        }
    }

    // 3. JADE_RIPPLE_WARD（玉露涟漪 / 震岳气环 / 音律扩散波）
    private static void renderJadeRippleWard(PoseStack ps, MultiBufferSource buf, Quaternionf camRot,
                                             String kind, float radius,
                                             int primary, int secondary, int accent,
                                             float alphaMul, float progress, float age, int tier, boolean lowLod) {
        int segs = lowLod ? 20 : 36;
        boolean isWaterOrHeal = "luoshui_ring".equals(kind) || "huichun_dew".equals(kind);
        int pCol = isWaterOrHeal ? 0x38B8AE : primary;
        int sCol = isWaterOrHeal ? 0x1F6863 : secondary;
        float e1 = 1.0F - (1.0F - progress) * (1.0F - progress);
        float r1 = radius * (0.18F + 0.86F * e1);
        float p2 = Mth.clamp((progress - 0.18F) / 0.82F, 0.0F, 1.0F);
        float r2 = radius * (0.12F + 0.78F * (1.0F - (1.0F - p2) * (1.0F - p2)));

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), r1 * 0.96F, 0.05F, segs, sCol, sCol, (int) (125 * alphaMul));

        VertexConsumer glow = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        ArtGeometryHelper.drawFeatheredRing(glow, ps.last(), r1, 0.42F + 0.08F * tier, 0.09F, segs, pCol, accent, (int) (220 * alphaMul), age * 0.04F);
        if (p2 > 0.01F) {
            ArtGeometryHelper.drawFeatheredRing(glow, ps.last(), r2, 0.30F, 0.13F, segs, pCol, accent, (int) (190 * alphaMul * (1.0F - p2 * 0.35F)), -age * 0.05F);
        }
        if ("zhenyue_quake".equals(kind)) {
            ArtGeometryHelper.drawScrollingCylinder(glow, ps.last(), r1 * 0.95F, r1 * 1.12F, 1.35F * (1.0F - progress * 0.35F), lowLod ? 12 : 20, age * 0.06F, -age * 0.22F, 2.0F, 1.0F, pCol, (int) (130 * alphaMul));
        } else if (isWaterOrHeal) {
            ArtGeometryHelper.drawScrollingCylinder(glow, ps.last(), r1 * 0.92F, r1 * 1.04F, 0.72F * (1.0F - progress * 0.3F), lowLod ? 14 : 24, age * 0.05F, -age * 0.18F, 2.0F, 1.0F, pCol, (int) (95 * alphaMul));
        }

        if (isWaterOrHeal) {
            ps.pushPose();
            ps.translate(0.0F, 0.75F + 0.15F * Mth.sin(age * 0.2F), 0.0F);
            ps.last().pose().rotate(camRot);
            VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), 1.35F, 1.35F, pCol, (int) (175 * alphaMul));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), 0.72F, 0.72F, accent, (int) (235 * alphaMul));
            ps.popPose();
        }
    }

    // 4. TALISMAN_VEIL_BARRIER（双向羽化曲面玉碑幕 / 古道符碑，彻底移除封闭矩形硬框）
    private static void renderTalismanVeilBarrier(PoseStack ps, MultiBufferSource buf,
                                                  float radius, float height, float yawRad,
                                                  int primary, int secondary, int accent,
                                                  float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        float progress = Math.min(1.0F, age / 20.0F);
        float rise = ArtGeometryHelper.smoothstep(0.0F, 0.22F, progress);
        float h = Math.max(2.2F, height) * (0.18F + 0.82F * rise) * Math.min(1.08F, scaleEase);
        ps.last().pose().rotateY(yawRad);

        int count = lowLod ? 1 : 3;
        int start = count == 1 ? 0 : -1;
        int end = count == 1 ? 0 : 1;
        float panelW = 1.28F;
        float vScroll = ArtGeometryHelper.frac(-age * 0.03F);

        // 阶段 1：softVeil 4 段竖向 + 横向双向羽化曲面玉碑（深青墨 #1D4B45 -> 玉青 #4DA699）
        int botR = ArtGeometryHelper.r(0x1D4B45), botG = ArtGeometryHelper.g(0x1D4B45), botB = ArtGeometryHelper.b(0x1D4B45);
        int topR = ArtGeometryHelper.r(0x4DA699), topG = ArtGeometryHelper.g(0x4DA699), topB = ArtGeometryHelper.b(0x4DA699);
        float[] hF = {0.0F, 0.28F, 0.72F, 1.0F};
        int[] vA = {0, (int) (165 * alphaMul), (int) (145 * alphaMul), 0};
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        for (int i = start; i <= end; i++) {
            float panelH = i == 0 ? h : h * 0.86F;
            float bob = 0.06F * Mth.sin(age * 0.14F + i * 1.2F);
            ps.pushPose();
            ps.translate(i * 1.22F, bob, Math.abs(i) * -0.28F);
            ps.last().pose().rotateY(-i * 0.24F);
            Matrix4f m = ps.last().pose();
            float hw = panelW * 0.5F;
            for (int b = 0; b < 3; b++) {
                float y0 = panelH * hF[b], y1 = panelH * hF[b + 1];
                float z0 = 0.12F * Mth.sin(hF[b] * Mth.PI), z1 = 0.12F * Mth.sin(hF[b + 1] * Mth.PI);
                int r0 = b <= 1 ? botR : topR, g0 = b <= 1 ? botG : topG, bl0 = b <= 1 ? botB : topB;
                int r1 = b == 0 ? botR : topR, g1 = b == 0 ? botG : topG, bl1 = b == 0 ? botB : topB;
                // 横向左->中->右三列（左右边缘严格 alpha=0，告别矩形硬边）
                ArtGeometryHelper.vtx(veil, m, -hw, y0, z0 - 0.10F, 0.0F, 1.0F - hF[b] + vScroll, r0, g0, bl0, 0);
                ArtGeometryHelper.vtx(veil, m, 0.0F, y0, z0 + 0.08F, 0.5F, 1.0F - hF[b] + vScroll, r0, g0, bl0, vA[b]);
                ArtGeometryHelper.vtx(veil, m, 0.0F, y1, z1 + 0.08F, 0.5F, 1.0F - hF[b + 1] + vScroll, r1, g1, bl1, vA[b + 1]);
                ArtGeometryHelper.vtx(veil, m, -hw, y1, z1 - 0.10F, 0.0F, 1.0F - hF[b + 1] + vScroll, r1, g1, bl1, 0);

                ArtGeometryHelper.vtx(veil, m, 0.0F, y0, z0 + 0.08F, 0.5F, 1.0F - hF[b] + vScroll, r0, g0, bl0, vA[b]);
                ArtGeometryHelper.vtx(veil, m, hw, y0, z0 - 0.10F, 1.0F, 1.0F - hF[b] + vScroll, r0, g0, bl0, 0);
                ArtGeometryHelper.vtx(veil, m, hw, y1, z1 - 0.10F, 1.0F, 1.0F - hF[b + 1] + vScroll, r1, g1, bl1, 0);
                ArtGeometryHelper.vtx(veil, m, 0.0F, y1, z1 + 0.08F, 0.5F, 1.0F - hF[b + 1] + vScroll, r1, g1, bl1, vA[b + 1]);
            }
            ps.popPose();
        }

        // 阶段 2：additiveCrisp 居中纤细古道符
        VertexConsumer sigil = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.sigilTalisman()));
        for (int i = start; i <= end; i++) {
            float panelH = i == 0 ? h : h * 0.86F;
            float bob = 0.06F * Mth.sin(age * 0.14F + i * 1.2F);
            ps.pushPose();
            ps.translate(i * 1.22F, bob, Math.abs(i) * -0.28F + 0.11F);
            ps.last().pose().rotateY(-i * 0.24F);
            Matrix4f m = ps.last().pose();
            ArtGeometryHelper.vtx(sigil, m, -panelW * 0.36F, panelH * 0.12F, 0.0F, 0.0F, 1.0F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (205 * alphaMul));
            ArtGeometryHelper.vtx(sigil, m, panelW * 0.36F, panelH * 0.12F, 0.0F, 1.0F, 1.0F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (205 * alphaMul));
            ArtGeometryHelper.vtx(sigil, m, panelW * 0.36F, panelH * 0.90F, 0.0F, 1.0F, 0.0F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (205 * alphaMul));
            ArtGeometryHelper.vtx(sigil, m, -panelW * 0.36F, panelH * 0.90F, 0.0F, 0.0F, 0.0F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (205 * alphaMul));
            ps.popPose();
        }

        // 阶段 3：顶底轻柔玉白折角微芒（绝不画封闭长方形硬框）
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        int cr = ArtGeometryHelper.r(accent), cg = ArtGeometryHelper.g(accent), cb = ArtGeometryHelper.b(accent);
        int ca = (int) (145 * alphaMul);
        float cLen = panelW * 0.24F;
        for (int i = start; i <= end; i++) {
            float panelH = i == 0 ? h : h * 0.86F;
            float bob = 0.06F * Mth.sin(age * 0.14F + i * 1.2F);
            ps.pushPose();
            ps.translate(i * 1.22F, bob, Math.abs(i) * -0.28F + 0.09F);
            ps.last().pose().rotateY(-i * 0.24F);
            Matrix4f m = ps.last().pose();
            ArtGeometryHelper.drawCoreBeamSegment(core, m, -cLen, panelH * 0.94F, 0.0F, cLen, panelH * 0.94F, 0.0F, 0.02F, 0.02F, cr, cg, cb, ca);
            ArtGeometryHelper.drawCoreBeamSegment(core, m, -cLen * 0.85F, 0.09F, 0.0F, cLen * 0.85F, 0.09F, 0.0F, 0.018F, 0.018F, cr, cg, cb, (int) (ca * 0.75F));
            ps.popPose();
        }

        // 阶段 4：底部破土扩散羽化灵环
        VertexConsumer glow = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        float ringR = Math.max(1.2F, radius * (0.72F + 0.45F * (1.0F - rise)));
        ArtGeometryHelper.drawFeatheredRing(glow, ps.last(), ringR, 0.26F, 0.07F, lowLod ? 14 : 24, primary, accent, (int) (165 * alphaMul), age * 0.04F);
    }

    // 5. GALE_SPIRAL_VORTEX（青风灵旋 / 神火羽球 / 风雷龙卷）
    private static void renderGaleSpiralVortex(PoseStack ps, MultiBufferSource buf, Quaternionf camRot,
                                               String kind, float radius, float height,
                                               int primary, int secondary, int accent,
                                               float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        if ("shenhuo_plume".equals(kind)) {
            float sz = Math.max(0.85F, radius * 1.15F) * scaleEase;
            // 先画薄赤烟 softVeil 倒锥内衬，压实白昼火光层次
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
            ArtGeometryHelper.drawScrollingCylinder(veil, ps.last(), 0.24F, 0.92F, 2.0F, lowLod ? 10 : 16, age * 0.08F, -age * 0.14F, 1.5F, 1.2F, 0x6E1B12, (int) (115 * alphaMul));

            // 3 条宽 0.36F 纯暖金/朱赤流焰螺旋带
            VertexConsumer flame = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.flameSilkTile()));
            int count = lowLod ? 2 : 3;
            for (int i = 0; i < count; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(flame, ps.last(), 0.28F, 0.95F, 2.15F, 1.35F, age * 0.22F + i * (Mth.TWO_PI / count), 0.36F, lowLod ? 12 : 18, 0xE85A24, 0xFFF2C8, (int) (205 * alphaMul), -age * 0.16F);
            }

            // 深赤金外核 + 缩小暖金白内核（绝不过曝纯白灯泡）
            ps.pushPose();
            ps.last().pose().rotate(camRot);
            VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), sz * 1.85F, sz * 1.85F, 0xE85A24, (int) (145 * alphaMul));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), sz * 0.62F, sz * 0.62F, 0xFFF2C8, (int) (195 * alphaMul));
            ps.popPose();
            return;
        }
        float h = Math.max(3.2F, height) * scaleEase;
        float rBot = Math.max(0.55F, radius * 0.42F);
        float rTop = Math.max(1.4F, radius * 1.05F);
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawScrollingCylinder(veil, ps.last(), rBot, rTop, h, lowLod ? 12 : 20, age * 0.12F, -age * 0.16F, 2.0F, 1.6F, secondary, (int) (98 * alphaMul));

        VertexConsumer ribbon = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        int ribbons = lowLod ? 2 : (tier >= 2 ? 4 : 3);
        for (int i = 0; i < ribbons; i++) {
            float phase = age * 0.16F + i * (Mth.TWO_PI / ribbons);
            ArtGeometryHelper.drawHelixRibbon3D(ribbon, ps.last(), rBot * 1.06F, rTop * 1.08F, h, 1.85F, phase, 0.22F + 0.06F * tier, lowLod ? 16 : 26, primary, accent, (int) (210 * alphaMul), -age * 0.18F);
        }
        ArtGeometryHelper.drawFeatheredRing(ribbon, ps.last(), rTop * 0.96F, 0.35F, h * 0.92F, lowLod ? 14 : 24, primary, accent, (int) (170 * alphaMul), age * 0.08F);
        if (tier >= 2 && !lowLod) {
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            ArtGeometryHelper.drawFractalLightning3D(core, ps.last(), rBot, 0.3F, 0.0F, 0.0F, h * 0.92F, 0.0F, 3, radius * 0.35F, 0.06F, (int) (age * 0.5F), 1, secondary, primary, accent, (int) (185 * alphaMul));
        }
    }

    // 6. SUNDERING_WAVE_CLEAVE（裂空斧罡 / 破山重斩震地浪）
    private static void renderSunderingWaveCleave(PoseStack ps, MultiBufferSource buf,
                                                  float radius, float length,
                                                  float yawRad, int primary, int secondary, int accent,
                                                  float alphaMul, float progress, float scaleEase, float age, boolean lowLod) {
        ps.last().pose().rotateY(yawRad);
        float arcR = Math.max(2.1F, radius * 1.08F) * scaleEase;
        float arcW = Math.max(1.25F, radius * 0.95F);
        float h = Math.max(3.4F, length * 0.95F);
        int darkGold = 0x6B4214;
        int brightGold = 0xE8B044;
        int segs = lowLod ? 12 : 18;

        // 阶段 1：宽幅古金内羽翼 softVeil 衬底 + 斧罡暗底弧
        ps.pushPose();
        ps.translate(0.0F, h * 0.42F, 0.0F);
        ps.last().pose().rotateZ(Mth.HALF_PI);
        VertexConsumer veilRib = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.energyRibbonTile()));
        ArtGeometryHelper.drawCurvedSlashArc3D(veilRib, ps.last(), arcR * 0.94F, arcW * 1.28F, 134.0F, segs, 0.34F, darkGold, brightGold, (int) (185 * alphaMul), age * 0.04F);
        ps.popPose();

        ps.pushPose();
        ps.translate(0.0F, h * 0.42F, 0.0F);
        ps.last().pose().rotateZ(Mth.HALF_PI);
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.slashArc()));
        ArtGeometryHelper.drawCurvedSlashArc3D(veil, ps.last(), arcR * 0.97F, arcW * 1.08F, 132.0F, segs, 0.36F, darkGold, brightGold, (int) (175 * alphaMul), age * 0.05F);
        ps.popPose();

        // 阶段 2：古金宽弧腹流光 + 贴地双侧外翻金色掀地气浪带（同属 energyRibbonTile）
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        ps.pushPose();
        ps.translate(0.0F, h * 0.42F, 0.0F);
        ps.last().pose().rotateZ(Mth.HALF_PI);
        ArtGeometryHelper.drawCurvedSlashArc3D(rib, ps.last(), arcR * 1.0F, arcW * 1.16F, 134.0F, segs, 0.36F, darkGold, brightGold, (int) (170 * alphaMul), age * 0.11F);
        ps.popPose();
        for (int s = -1; s <= 1; s += 2) {
            ps.pushPose();
            ps.translate(s * radius * 0.48F, 0.14F, -radius * 0.18F);
            ps.last().pose().rotateX(Mth.HALF_PI * 0.72F).rotateZ(s * 0.42F);
            ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), 0.25F, radius * 0.78F, radius * 1.35F, 0.85F, age * 0.16F + s, 0.24F, lowLod ? 8 : 14, brightGold, 0xFFFFF6DC, (int) (190 * alphaMul), -age * 0.16F);
            ps.popPose();
        }

        // 阶段 3：锐利斧锋
        ps.pushPose();
        ps.translate(0.0F, h * 0.42F, 0.0F);
        ps.last().pose().rotateZ(Mth.HALF_PI);
        VertexConsumer glow = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.slashArc()));
        ArtGeometryHelper.drawCurvedSlashArc3D(glow, ps.last(), arcR * 1.04F, arcW * 0.85F, 136.0F, segs, 0.36F, brightGold, 0xFFFFF6DC, (int) (230 * alphaMul), age * 0.08F);
        ps.popPose();

        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.12F, -radius * 0.45F, 0.0F, 0.12F, radius * 1.35F + progress * 2.0F, 0.16F, 0.04F,
                255, 244, 210, (int) (220 * alphaMul));
        if (!lowLod) {
            VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
            ps.pushPose();
            ps.translate(0.0F, 0.08F, 0.0F);
            ps.last().pose().rotateY(age * 0.06F);
            ArtGeometryHelper.drawFlatDisc(arr, ps.last(), radius * 0.85F, 0.0F, brightGold, (int) (145 * alphaMul));
            ps.popPose();
        }
    }

    // 7. SPEAR_STREAK_PIERCE（流云疾影长枪光锥 / 贯空锐刺）
    private static void renderSpearStreakPierce(PoseStack ps, MultiBufferSource buf, ArtEffectEntity entity,
                                                float radius, float length, float yawRad, float pitchRad,
                                                int primary, int secondary, int accent,
                                                float alphaMul, float progress, float age, boolean lowLod) {
        int silver = 0xCBE8F0;
        int slate = 0x2E5566;
        int tipWhite = 0xFFFFFF;
        Vec3 delta = entity.getTargetPos().subtract(entity.position());
        double distSq = delta.lengthSqr();
        float spearLen = Math.max(3.4F, length * 0.95F);

        ps.pushPose();
        ps.last().pose().rotateY(yawRad).rotateX(pitchRad + Mth.HALF_PI);
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.frostCrystal()));
        ArtGeometryHelper.drawTaperedCrystal3D(veil, ps.last(), 0.08F, Math.max(0.28F, radius * 0.28F), spearLen * 1.05F, 6, slate, silver, (int) (140 * alphaMul), (int) (180 * alphaMul));
        ps.popPose();

        ps.pushPose();
        ps.last().pose().rotateY(yawRad).rotateX(pitchRad + Mth.HALF_PI);
        VertexConsumer crystal = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.frostCrystal()));
        ArtGeometryHelper.drawTaperedCrystal3D(crystal, ps.last(), 0.05F, Math.max(0.22F, radius * 0.21F), spearLen, 6, silver, tipWhite, (int) (165 * alphaMul), (int) (245 * alphaMul));
        ArtGeometryHelper.drawTaperedCrystal3D(crystal, ps.last(), 0.06F, Math.max(0.26F, radius * 0.24F) * 1.15F, spearLen * 1.08F, 6, slate, silver, (int) (85 * alphaMul), (int) (135 * alphaMul));
        ps.popPose();

        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        if (distSq > 0.25) {
            ArtGeometryHelper.drawParabolicRibbon3D(rib, ps.last(), 0.0F, 0.0F, 0.0F,
                    (float) delta.x, (float) delta.y, (float) delta.z,
                    0.0F, Math.max(0.28F, radius * 0.35F), lowLod ? 6 : 10, silver, (int) (175 * alphaMul), -age * 0.28F);
        }
        ps.pushPose();
        ps.last().pose().rotateY(yawRad).rotateX(pitchRad + Mth.HALF_PI);
        for (int i = 0; i < (lowLod ? 1 : 2); i++) {
            ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), 0.16F, 0.34F, spearLen * 0.92F, 1.8F, age * 0.32F + i * Mth.PI, 0.16F, lowLod ? 10 : 18, silver, tipWhite, (int) (205 * alphaMul), -age * 0.28F);
        }
        float shock1 = 0.65F + progress * 1.25F;
        float shock2 = 0.45F + progress * 0.95F;
        ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), shock1, 0.22F, spearLen * 0.22F, lowLod ? 12 : 20, silver, tipWhite, (int) (195 * alphaMul * (1.0F - progress * 0.45F)), age * 0.10F);
        if (!lowLod) {
            ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), shock2, 0.18F, spearLen * 0.62F, 18, slate, silver, (int) (165 * alphaMul * (1.0F - progress * 0.45F)), -age * 0.12F);
        }
        ps.popPose();

        if (distSq > 0.25) {
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.0F, 0.0F,
                    (float) delta.x, (float) delta.y, (float) delta.z,
                    0.10F, 0.035F, 255, 255, 255, (int) (240 * alphaMul));
        }
    }

    // 8. ORBITING_SWORD_CROWN（青莲回锋环身剑影）
    private static void renderOrbitingSwordCrown(PoseStack ps, MultiBufferSource buf,
                                                 float radius, int primary, int secondary, int accent,
                                                 float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        int count = lowLod ? 4 : (tier >= 2 ? 7 : 5);
        float orbitR = Mth.clamp(radius, 1.75F, 2.0F) * scaleEase;
        float baseAng = age * 0.10F;
        float cosB = Mth.cos(baseAng), sinB = Mth.sin(baseAng);
        RenderTrigCache.UnitCircle ring = count == 5 ? CIRCLE_5 : (count == 7 ? RenderTrigCache.circle(7) : RenderTrigCache.circle(count));

        if (!lowLod) {
            VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
            ps.pushPose();
            ps.translate(0.0F, -0.55F, 0.0F);
            ps.last().pose().rotateY(-age * 0.02F);
            ArtGeometryHelper.drawFlatDisc(arr, ps.last(), orbitR * 1.05F, 0.0F, primary, (int) (135 * alphaMul));
            ps.popPose();
        }
        float step = Mth.TWO_PI / count;
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        for (int i = 0; i < count; i++) {
            float c = ring.cos[i] * cosB - ring.sin[i] * sinB;
            float s = ring.sin[i] * cosB + ring.cos[i] * sinB;
            float ang = baseAng + i * step;
            float bob = 0.35F + 0.32F * Mth.sin(age * 0.14F + i * 1.35F);
            ps.pushPose();
            ps.translate(c * orbitR, bob, s * orbitR);
            ps.last().pose().rotateY(-ang).rotateX((64.0F + (i % 2) * 14.0F) * Mth.DEG_TO_RAD);
            ArtGeometryHelper.drawFloatingSwordModel3D(core, ps.last(), 1.35F, 0.13F, primary, accent, secondary, (int) (235 * alphaMul));
            ps.popPose();
        }
        if (!lowLod) {
            VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
            for (int i = 0; i < count; i++) {
                float c = ring.cos[i] * cosB - ring.sin[i] * sinB;
                float s = ring.sin[i] * cosB + ring.cos[i] * sinB;
                float ang = baseAng + i * step;
                float bob = 0.35F + 0.32F * Mth.sin(age * 0.14F + i * 1.35F);
                ps.pushPose();
                ps.translate(c * orbitR, bob, s * orbitR);
                ps.last().pose().rotateY(-ang).rotateX((64.0F + (i % 2) * 14.0F) * Mth.DEG_TO_RAD);
                ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), 0.05F, 0.16F, 1.55F, 0.75F, age * 0.16F + i, 0.085F, 8, primary, accent, (int) (135 * alphaMul), -age * 0.12F);
                ps.popPose();
            }
        }
    }

    // 9. ANCIENT_ARRAY_DOMAIN（立体多层反向古阵：两仪剑阵 / 万仙来朝）
    private static void renderAncientArrayDomain(PoseStack ps, MultiBufferSource buf,
                                                 String kind, float radius, float length,
                                                 int primary, int secondary, int accent,
                                                 float alphaMul, float scaleEase, float age, boolean lowLod) {
        float r = Math.max(2.6F, radius) * scaleEase;
        int segs = lowLod ? 16 : 28;
        // 第 1 层：柔和墨青底衬（135 压实白昼青石对比度）
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), r * 1.06F, 0.04F, segs, 0x16323B, 0x16323B, (int) (135 * alphaMul));

        // 第 2 层：镂空双层反向旋转古阵（>=82% 透明留白）
        VertexConsumer outer = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        ps.pushPose();
        ps.translate(0.0F, 0.08F, 0.0F);
        ps.last().pose().rotateY(age * 0.018F);
        ArtGeometryHelper.drawFlatDisc(outer, ps.last(), r, 0.0F, primary, (int) (215 * alphaMul));
        ps.popPose();

        VertexConsumer inner = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayBaguaInner()));
        ps.pushPose();
        ps.translate(0.0F, 0.11F, 0.0F);
        ps.last().pose().rotateY(-age * 0.028F);
        ArtGeometryHelper.drawFlatDisc(inner, ps.last(), r * 0.72F, 0.0F, accent, (int) (198 * alphaMul));
        ps.popPose();

        // 第 3 层：周缘羽化光幕、螺旋灵气带与两仪落剑拖尾/万仙光柱合并提交
        VertexConsumer ribbon = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        float wallH = Math.max(3.6F, Math.min(6.5F, length * 0.8F));
        ArtGeometryHelper.drawScrollingCylinder(ribbon, ps.last(), r * 0.96F, r * 1.02F, wallH, lowLod ? 16 : 24, age * 0.012F, -age * 0.06F, 3.0F, 1.0F, primary, (int) (82 * alphaMul));
        int helixCount = lowLod ? 2 : 4;
        for (int i = 0; i < helixCount; i++) {
            ArtGeometryHelper.drawHelixRibbon3D(ribbon, ps.last(), r * 0.95F, r * 0.82F, wallH * 1.12F, 0.65F, age * 0.025F + i * (Mth.TWO_PI / helixCount), 0.18F, lowLod ? 10 : 16, primary, accent, (int) (118 * alphaMul), -age * 0.08F);
        }
        boolean isLiangyi = "liangyi_array".equals(kind);
        if (isLiangyi) {
            float orbitR = r * 0.62F;
            float baseAng = -age * 0.045F;
            float cosB = Mth.cos(baseAng), sinB = Mth.sin(baseAng);
            int swords = lowLod ? 4 : 6;
            RenderTrigCache.UnitCircle sc = swords == 6 ? CIRCLE_6 : RenderTrigCache.circle(swords);
            for (int i = 0; i < swords; i++) {
                float c = sc.cos[i] * cosB - sc.sin[i] * sinB;
                float s = sc.sin[i] * cosB + sc.cos[i] * sinB;
                float drop = 6.2F - ((age * 0.42F + i * 1.08F) % 6.2F);
                int trailCol = (i & 1) == 0 ? 0xE6F4FF : 0x3B9E96;
                ps.pushPose();
                ps.translate(c * orbitR, drop + 0.5F, s * orbitR);
                ArtGeometryHelper.drawScrollingCylinder(ribbon, ps.last(), 0.08F, 0.03F, 2.4F, 6, age * 0.08F, -age * 0.22F, 1.0F, 1.2F, trailCol, (int) (125 * alphaMul));
                ps.popPose();
            }
        } else if ("wanxian_array".equals(kind) && !lowLod) {
            float orbitR = r * 0.88F;
            for (int i = 0; i < 8; i++) {
                ps.pushPose();
                ps.translate(CIRCLE_8.cos[i] * orbitR, 0.0F, CIRCLE_8.sin[i] * orbitR);
                ArtGeometryHelper.drawScrollingCylinder(ribbon, ps.last(), 0.28F, 0.08F, 4.8F, 8, age * 0.03F, -age * 0.12F, 1.0F, 1.5F, accent, (int) (125 * alphaMul));
                ps.popPose();
            }
        }

        // 第 4 层：两仪剑阵修长阴阳双锋玉剑（lightningCore）
        if (isLiangyi) {
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            float orbitR = r * 0.62F;
            float baseAng = -age * 0.045F;
            float cosB = Mth.cos(baseAng), sinB = Mth.sin(baseAng);
            int swords = lowLod ? 4 : 6;
            RenderTrigCache.UnitCircle sc = swords == 6 ? CIRCLE_6 : RenderTrigCache.circle(swords);
            for (int i = 0; i < swords; i++) {
                float c = sc.cos[i] * cosB - sc.sin[i] * sinB;
                float s = sc.sin[i] * cosB + sc.cos[i] * sinB;
                float drop = 6.2F - ((age * 0.42F + i * 1.08F) % 6.2F);
                int bCol = (i & 1) == 0 ? 0xE6F4FF : 0x3B9E96;
                ps.pushPose();
                ps.translate(c * orbitR, drop, s * orbitR);
                ArtGeometryHelper.drawFloatingSwordModel3D(core, ps.last(), 2.35F, 0.15F, bCol, accent, secondary, (int) (235 * alphaMul));
                ps.popPose();
            }
        }
    }

    // 10. FROST_LOTUS_CRYSTAL（三维分形寒玉冰莲晶簇）
    private static void renderFrostLotusCrystal(PoseStack ps, MultiBufferSource buf,
                                                float radius, float height,
                                                int primary, int secondary, int accent,
                                                float alphaMul, float progress, float scaleEase, float age, int seed, boolean lowLod) {
        float open = ArtGeometryHelper.smoothstep(0.0F, 0.22F, progress);
        float rise = ArtGeometryHelper.smoothstep(0.0F, 0.18F, progress);
        float r = Math.max(2.4F, radius) * scaleEase;
        float h = Math.max(3.2F, height) * (0.25F + 0.75F * rise);

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), r * 1.15F, 0.05F, lowLod ? 12 : 20, secondary, secondary, (int) (85 * alphaMul));

        VertexConsumer petalVeil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.lotusPetalJade()));
        ps.pushPose();
        ps.last().pose().rotateY(age * 0.015F);
        ArtGeometryHelper.drawCurvedLotusCrown3D(petalVeil, ps.last(), lowLod ? 6 : 8, r * 0.94F, h * 0.64F, open, 0x286C8F, primary, (int) (155 * alphaMul));
        ps.popPose();

        VertexConsumer petal = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.lotusPetalJade()));
        ps.pushPose();
        ps.last().pose().rotateY(age * 0.015F);
        ArtGeometryHelper.drawCurvedLotusCrown3D(petal, ps.last(), lowLod ? 6 : 8, r * 0.94F, h * 0.64F, open, primary, accent, (int) (135 * alphaMul));
        ps.popPose();

        VertexConsumer crystal = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.frostCrystal()));
        ArtGeometryHelper.drawTaperedCrystal3D(crystal, ps.last(), r * 0.24F, r * 0.20F, h * 1.15F, 6, 0x286C8F, accent, (int) (155 * alphaMul), (int) (210 * alphaMul));
        int count = lowLod ? 3 : 6;
        for (int i = 0; i < count; i++) {
            float ang = i * (Mth.TWO_PI / count) + (seed & 0xFF) * 0.025F;
            float dist = r * 0.36F;
            float tilt = 0.26F + (i & 1) * 0.14F;
            float subH = h * (0.62F + ((i * 37) % 10) * 0.032F);
            ps.pushPose();
            ps.translate(Mth.cos(ang) * dist, 0.0F, Mth.sin(ang) * dist);
            ps.last().pose().rotateY(-ang).rotateZ(-tilt);
            ArtGeometryHelper.drawTaperedCrystal3D(crystal, ps.last(), r * 0.15F, r * 0.11F, subH, 6, primary, accent, (int) (165 * alphaMul), (int) (215 * alphaMul));
            ps.popPose();
        }
    }

    // 11. PHOENIX_FLAME_WINGS（赤金流焰凤翼双弧与灵火拖带）
    private static void renderPhoenixFlameWings(PoseStack ps, MultiBufferSource buf,
                                                String kind, float radius, float yawRad,
                                                int primary, int secondary, int accent,
                                                float alphaMul, float scaleEase, float age, boolean lowLod) {
        if ("lihuo_trail".equals(kind)) {
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
            ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), radius * 0.85F, 0.05F, lowLod ? 10 : 16, 0x6E1B12, 0x6E1B12, (int) (68 * alphaMul));
            VertexConsumer flame = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.flameSilkTile()));
            ArtGeometryHelper.drawFeatheredRing(flame, ps.last(), radius * 0.62F, radius * 0.32F, 0.09F, lowLod ? 12 : 18, 0xE6531E, 0xFFFFB347, (int) (135 * alphaMul), -age * 0.12F);
            return;
        }
        ps.last().pose().rotateY(yawRad);
        float flap = 0.22F * Mth.sin(age * 0.34F);
        float span = Math.max(2.9F, radius * 1.72F) * scaleEase;
        int deepRed = 0x6E1B12;
        int flameRed = 0xE6531E;
        int goldTip = 0xFFB347;

        // 阶段 1：宽展暗绯凤翼 softVeil 衬底（V 型上扬展翅）
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1.0F : 1.0F;
            ps.pushPose();
            ps.translate(side * 0.40F, 0.90F, 0.0F);
            ps.last().pose().rotateY(side * 0.34F).rotateZ(side * (0.58F + flap));
            ArtGeometryHelper.drawCurvedSlashArc3D(veil, ps.last(), span, 1.58F, 114.0F, lowLod ? 10 : 14, 0.44F, deepRed, flameRed, (int) (175 * alphaMul), -age * 0.12F);
            ps.popPose();
        }

        // 阶段 2：三层流焰羽翼
        VertexConsumer flame = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.flameSilkTile()));
        int layers = lowLod ? 2 : 3;
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1.0F : 1.0F;
            for (int lv = 0; lv < layers; lv++) {
                float sc = 1.0F - lv * 0.16F;
                ps.pushPose();
                ps.translate(side * 0.40F, 0.90F + lv * 0.24F, lv * -0.48F);
                ps.last().pose().rotateY(side * (0.34F + lv * 0.08F)).rotateZ(side * (0.58F - lv * 0.14F + flap));
                ArtGeometryHelper.drawCurvedSlashArc3D(flame, ps.last(), span * sc, 1.22F * sc, 116.0F, lowLod ? 10 : 14, 0.40F, flameRed, lv == 0 ? goldTip : accent, (int) ((215 - lv * 28) * alphaMul), -age * (0.18F + lv * 0.04F));
                ps.popPose();
            }
        }

        // 阶段 3：向后拖曳的 2 条修长飘逸朱雀尾羽流光丝带
        VertexConsumer tail = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        float tailLen = span * 1.45F;
        float sway = 0.42F * Mth.sin(age * 0.26F);
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1.0F : 1.0F;
            ArtGeometryHelper.drawParabolicRibbon3D(
                    tail, ps.last(),
                    side * 0.28F, 0.92F, -0.35F,
                    side * (0.95F + sway * 0.5F), 0.72F + side * sway * 0.3F, -tailLen,
                    0.55F + s * 0.18F, 0.28F, lowLod ? 10 : 16,
                    s == 0 ? flameRed : goldTip, (int) (195 * alphaMul), -age * 0.20F + s * 0.3F
            );
        }

        // 阶段 4：中心暖金炽核凤首光珠
        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
        ps.pushPose();
        ps.translate(0.0F, 1.05F, 0.78F);
        ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), 1.55F, 0.0F, lowLod ? 10 : 14, goldTip, flameRed, (int) (175 * alphaMul));
        ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), 0.78F, 0.02F, lowLod ? 10 : 14, 0xFFFFF2CC, goldTip, (int) (225 * alphaMul));
        ps.popPose();
    }

    // 12. COLOSSAL_JADE_PILLAR（垂天青玉法相巨柱 / 囚天指 / 山河宝印）
    private static void renderColossalJadePillar(PoseStack ps, MultiBufferSource buf,
                                                 String kind, float radius, float length,
                                                 int primary, int secondary, int accent,
                                                 float alphaMul, float progress, float age, boolean lowLod) {
        float r = Math.max(2.4F, radius);
        float skyY = Mth.clamp(length * 0.92F, 9.5F, 11.0F);
        float dropP = progress < 0.35F ? 0.0F : (progress < 0.46F ? (progress - 0.35F) / 0.11F : 1.0F);
        float pillarY = Mth.lerp(dropP * dropP, skyY, 0.0F);

        boolean isSeal = "douzhan_seal".equals(kind);
        float waveP = Mth.clamp((progress - 0.44F) / 0.56F, 0.0F, 1.0F);
        int jadeDeep = 0x1B5E4E;
        int jadeBright = 0x4ED4A4;
        float colH = Math.max(6.0F, skyY * 0.94F);

        // 阶段 1：高空古玉云阵 + 外周垂挂古玉符（同属 additiveCrisp）
        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        ps.pushPose();
        ps.translate(0.0F, skyY, 0.0F);
        ps.last().pose().rotateY(age * 0.025F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), r * 1.35F, 0.0F, isSeal ? primary : jadeBright, (int) (190 * alphaMul));
        ps.popPose();

        if (!isSeal && !lowLod) {
            VertexConsumer sigil = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.sigilTalisman()));
            float sr = r * 0.72F;
            for (int i = 0; i < 4; i++) {
                float ang = age * 0.03F + i * Mth.HALF_PI;
                ps.pushPose();
                ps.translate(Mth.cos(ang) * sr, pillarY + colH * 0.25F, Mth.sin(ang) * sr);
                ps.last().pose().rotateY(-ang + Mth.HALF_PI);
                Matrix4f m = ps.last().pose();
                ArtGeometryHelper.vtx(sigil, m, -0.55F, 0.0F, 0.0F, 0.0F, 1.0F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (190 * alphaMul));
                ArtGeometryHelper.vtx(sigil, m, 0.55F, 0.0F, 0.0F, 1.0F, 1.0F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (190 * alphaMul));
                ArtGeometryHelper.vtx(sigil, m, 0.55F, 2.8F, 0.0F, 1.0F, 0.0F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (190 * alphaMul));
                ArtGeometryHelper.vtx(sigil, m, -0.55F, 2.8F, 0.0F, 0.0F, 0.0F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (190 * alphaMul));
                ps.popPose();
            }
        }

        // 阶段 2：地面暗墨底雾 + 深翠玉体 softVeil
        if (dropP >= 0.88F) {
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
            ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), r * (0.9F + waveP * 0.5F), 0.05F, lowLod ? 12 : 20, isSeal ? secondary : jadeDeep, isSeal ? secondary : jadeDeep, (int) (125 * alphaMul));
        }

        if (isSeal) {
            float s = r * 0.52F, sh = r * 0.72F;
            ps.pushPose();
            ps.translate(0.0F, pillarY, 0.0F);
            VertexConsumer sealVeil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.sigilTalisman()));
            ArtGeometryHelper.drawBoxPrism(sealVeil, ps.last(), s, sh, s, secondary, (int) (120 * alphaMul));
            ps.popPose();
        } else {
            ps.pushPose();
            ps.translate(0.0F, pillarY + colH, 0.0F);
            ps.last().pose().rotateX(Mth.PI);
            VertexConsumer colVeil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
            ArtGeometryHelper.drawTaperedCrystal3D(colVeil, ps.last(), r * 0.62F, r * 0.48F, colH, 8, jadeDeep, jadeBright, (int) (155 * alphaMul), (int) (175 * alphaMul));
            ps.popPose();

            ps.pushPose();
            ps.translate(0.0F, pillarY + colH, 0.0F);
            ps.last().pose().rotateX(Mth.PI);
            VertexConsumer jade = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.frostCrystal()));
            ArtGeometryHelper.drawTaperedCrystal3D(jade, ps.last(), r * 0.64F, r * 0.50F, colH, 8, jadeBright, accent, (int) (145 * alphaMul), (int) (205 * alphaMul));
            ps.popPose();
        }

        // 阶段 4：全部 energyRibbon（触地冲击环 + 低矮透明气浪壁 + 印环/盘旋祥云带）
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        if (dropP >= 0.88F) {
            ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), r * (0.5F + waveP * 1.15F), 0.42F, 0.12F, lowLod ? 16 : 24, isSeal ? primary : jadeBright, accent, (int) (220 * alphaMul), age * 0.05F);
            ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), r * (0.58F + waveP * 0.65F), r * (0.72F + waveP * 0.78F), 2.4F * (1.0F - waveP * 0.45F), lowLod ? 12 : 20, age * 0.04F, -age * 0.16F, 2.0F, 1.0F, isSeal ? primary : jadeBright, (int) (115 * alphaMul));
            if (!lowLod) {
                ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), r * (0.28F + waveP * 0.85F), 0.25F, 0.22F, 20, isSeal ? secondary : jadeDeep, isSeal ? primary : jadeBright, (int) (175 * alphaMul), -age * 0.06F);
            }
        }
        ps.pushPose();
        ps.translate(0.0F, pillarY, 0.0F);
        if (isSeal) {
            float sh = r * 0.72F;
            ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), r * 0.95F, 0.26F, sh + 0.35F, lowLod ? 12 : 20, primary, accent, (int) (195 * alphaMul), age * 0.08F);
        } else {
            for (int i = 0; i < (lowLod ? 1 : 2); i++) {
                ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), r * 0.66F, r * 0.78F, colH, 1.4F, age * 0.14F + i * Mth.PI, 0.30F, lowLod ? 14 : 22, jadeBright, accent, (int) (185 * alphaMul), -age * 0.12F);
            }
        }
        ps.popPose();

        // 阶段 5：宝印四棱勾边（lightningCore）
        if (isSeal) {
            float s = r * 0.52F;
            float sh = r * 0.72F;
            ps.pushPose();
            ps.translate(0.0F, pillarY, 0.0F);
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            Matrix4f m = ps.last().pose();
            int rr = ArtGeometryHelper.r(accent), gg = ArtGeometryHelper.g(accent), bb = ArtGeometryHelper.b(accent);
            int ca = (int) (220 * alphaMul);
            ArtGeometryHelper.drawCoreBeamSegment(core, m, -s, 0, -s, -s, sh, -s, 0.05F, 0.05F, rr, gg, bb, ca);
            ArtGeometryHelper.drawCoreBeamSegment(core, m, s, 0, -s, s, sh, -s, 0.05F, 0.05F, rr, gg, bb, ca);
            ArtGeometryHelper.drawCoreBeamSegment(core, m, s, 0, s, s, sh, s, 0.05F, 0.05F, rr, gg, bb, ca);
            ArtGeometryHelper.drawCoreBeamSegment(core, m, -s, 0, s, -s, sh, s, 0.05F, 0.05F, rr, gg, bb, ca);
            ps.popPose();
        }
    }

    // 13. TRIBULATION_STORM_DOME（九霄紫墨劫云穹顶，彻底与落雷解耦）
    private static void renderTribulationStormDome(PoseStack ps, MultiBufferSource buf,
                                                   float radius, float height,
                                                   int primary, int secondary, int accent,
                                                   float alphaMul, float age, int seed, boolean lowLod) {
        float skyY = Mth.clamp(height * 0.72F, 12.5F, 14.0F);
        float r = Math.max(11.5F, radius);
        int lon = lowLod ? 14 : 24;
        int lat = lowLod ? 4 : 6;
        int outerDark = 0x24113D;
        int innerDark = 0x4B2278;

        ps.translate(0.0F, skyY, 0.0F);
        // 阶段 1：双层反向慢旋紫墨浓云（边缘平滑羽化为 0）
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), r, 3.8F, lon, lat, -0.05F, Mth.HALF_PI * 0.92F, age * 0.008F, age * 0.005F, 2.2F, 1.4F, outerDark, outerDark, (int) (195 * alphaMul));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), r * 0.82F, 2.8F, lon, lat, 0.02F, Mth.HALF_PI * 0.95F, -age * 0.012F, age * 0.007F, 2.6F, 1.6F, innerDark, primary, (int) (140 * alphaMul));

        // 阶段 2：穹心古雷阵纹
        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        ps.pushPose();
        ps.translate(0.0F, -0.2F, 0.0F);
        ps.last().pose().rotateY(-age * 0.02F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), r * 0.42F, 0.0F, primary, (int) (145 * alphaMul));
        ps.popPose();

        // 阶段 3：克制柔和的穹心紫白雷眼
        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
        ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), r * 0.24F, -0.15F, lowLod ? 10 : 16, accent, primary, (int) (145 * alphaMul));

        // 阶段 4：云腹环形游走暗紫电蛇（起点外移至 0.28~0.68r，避免圆心扎堆过曝）
        if (!lowLod) {
            int arcSeed = seed + ((int) (age / 6.0F)) * 3571;
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            for (int i = 0; i < 4; i++) {
                float a0 = arcSeed * 0.13F + i * 1.57F;
                float a1 = a0 + 1.15F;
                float r0 = r * (0.28F + 0.18F * (i & 1));
                float r1 = r * (0.52F + 0.16F * ((i + 1) & 1));
                ArtGeometryHelper.drawFractalLightning3D(core, ps.last(),
                        Mth.cos(a0) * r0, 0.5F, Mth.sin(a0) * r0,
                        Mth.cos(a1) * r1, 0.85F, Mth.sin(a1) * r1,
                        3, 0.85F, 0.068F, arcSeed + i * 97, 0, innerDark, primary, accent, (int) (165 * alphaMul));
            }
        }
    }

    // 14A. STAR_RIVER_SANCTUARY 穹顶态（xinghe_dome）
    private static void renderStarRiverDome(PoseStack ps, MultiBufferSource buf, Quaternionf camRot,
                                            float radius, int primary, int secondary, int accent,
                                            float alphaMul, float age, boolean lowLod) {
        float r = Math.max(10.5F, radius * 1.05F);
        int lon = lowLod ? 14 : 24;
        int lat = lowLod ? 4 : 7;

        ps.translate(0.0F, 11.0F, 0.0F);
        // 白昼也能压出深邃东方星图穹顶的深靛衬底
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), r, 4.6F, lon, lat, -0.02F, Mth.HALF_PI * 0.94F, age * 0.005F, 0.0F, 2.0F, 1.4F, 0x0D1938, 0x0D1938, (int) (195 * alphaMul));

        VertexConsumer neb = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.starfieldNebula()));
        ArtGeometryHelper.drawDomeShell(neb, ps.last(), r * 0.98F, 4.4F, lon, lat, 0.02F, Mth.HALF_PI * 0.96F, -age * 0.011F, age * 0.004F, 2.4F, 1.6F, primary, accent, (int) (235 * alphaMul));

        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
        float orbitR = r * 0.72F;
        float baseAng = age * 0.022F;
        float cosB = Mth.cos(baseAng), sinB = Mth.sin(baseAng);
        int count = lowLod ? 6 : 12;
        RenderTrigCache.UnitCircle sc = count == 12 ? CIRCLE_12 : CIRCLE_6;
        for (int i = 0; i < count; i++) {
            float c = sc.cos[i] * cosB - sc.sin[i] * sinB;
            float s = sc.sin[i] * cosB + sc.cos[i] * sinB;
            float twinkle = 0.65F + 0.35F * Mth.sin(age * 0.16F + i * 1.1F);
            ps.pushPose();
            ps.translate(c * orbitR, 0.25F + 0.45F * Mth.sin(age * 0.08F + i), s * orbitR);
            ps.last().pose().rotate(camRot);
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), 1.45F * twinkle, 1.45F * twinkle, primary, (int) (155 * alphaMul));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), 0.65F * twinkle, 0.65F * twinkle, accent, (int) (230 * alphaMul));
            ps.popPose();
        }
    }

    // 14B. STAR_RIVER_SANCTUARY 落剑子态（xinghe_sword，纤长星蓝玉剑 + 细流星尾）
    private static void renderFallingStarSword(PoseStack ps, MultiBufferSource buf,
                                               float radius, float length, float yawRad,
                                               int primary, int secondary, int accent,
                                               float alphaMul, float progress, float age, int seed, boolean lowLod) {
        float dropP = progress < 0.18F ? 0.0F : (progress < 0.45F ? (progress - 0.18F) / 0.27F : 1.0F);
        float y = Mth.lerp(dropP * dropP, Math.max(9.0F, length), 0.2F);
        float tilt = ((seed & 0xF) - 8) * 0.015F;
        int starBlue = 0xA8D4FF;

        ps.pushPose();
        ps.translate(0.0F, y, 0.0F);
        ps.last().pose().rotateY(yawRad).rotateZ(tilt);
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawFloatingSwordModel3D(core, ps.last(), 3.3F, 0.16F, starBlue, 0xFFFFFF, secondary, (int) (245 * alphaMul));
        ps.popPose();

        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        ps.pushPose();
        ps.translate(0.0F, y + 0.4F, 0.0F);
        ps.last().pose().rotateY(yawRad).rotateZ(tilt);
        ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), 0.10F, 0.025F, 5.2F, lowLod ? 6 : 8, age * 0.08F, -age * 0.28F, 1.0F, 1.8F, starBlue, (int) (135 * alphaMul));
        ps.popPose();

        if (dropP >= 0.85F) {
            float waveP = Mth.clamp((progress - 0.42F) / 0.58F, 0.0F, 1.0F);
            ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), radius * (0.28F + 0.72F * waveP), 0.24F, 0.10F, lowLod ? 12 : 20, starBlue, 0xFFFFFF, (int) (185 * alphaMul), age * 0.06F);
            VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
            ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), Math.max(1.0F, radius * 0.58F), 0.08F, lowLod ? 10 : 16, 0xFFFFFF, starBlue, (int) (145 * alphaMul * (1.0F - waveP * 0.65F)));
        }
    }

    // 15. CANGHAI_TIDAL_CURTAIN（沧海覆天 3D 动态卷涌水幕墙）
    private static void renderCanghaiTidalCurtain(PoseStack ps, MultiBufferSource buf,
                                                  float radius, float height, float yawRad,
                                                  int primary, int secondary, int accent,
                                                  float alphaMul, float progress, float scaleEase, float age, boolean lowLod) {
        ps.last().pose().rotateY(yawRad);
        float w = Math.max(13.0F, radius * 2.0F);
        float h = Math.max(6.8F, height) * scaleEase;
        int ws = lowLod ? 12 : 20;
        int hs = lowLod ? 6 : 10;
        float curlDepth = 3.2F;

        // 后层深海靛青主浪墙 + 前层碧涛焦散 + 顶脊玉白翻腾浪沫冠带
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.waterCausticTile()));
        ArtGeometryHelper.drawDynamicTidalSurface3D(veil, ps.last(), w, h, curlDepth, ws, hs, age, -age * 0.09F, 0x0B3A54, 0x3CCAC4, (int) (225 * alphaMul));

        ps.pushPose();
        ps.translate(0.0F, 0.08F, 0.28F);
        VertexConsumer caustic = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.waterCausticTile()));
        ArtGeometryHelper.drawDynamicTidalSurface3D(caustic, ps.last(), w * 0.96F, h * 0.96F, curlDepth - 0.1F, ws, hs, age + 1.2F, -age * 0.14F, 0x3CCAC4, accent, (int) (185 * alphaMul));
        ps.popPose();

        VertexConsumer foam = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        ArtGeometryHelper.drawTidalCrestFoam3D(foam, ps.last(), w, h, curlDepth, ws, age, -age * 0.18F, 0.55F, 0x3CCAC4, 0xFFECFFFD, (int) (215 * alphaMul));
    }

    // 16. TWELVE_PETAL_JADE_LOTUS（青莲净世十二品 3D 弧面玉莲华台）
    private static void renderTwelvePetalJadeLotus(PoseStack ps, MultiBufferSource buf,
                                                   float radius, float height,
                                                   int primary, int secondary, int accent,
                                                   float alphaMul, float progress, float age, boolean lowLod) {
        float r = Math.max(3.6F, radius);
        float lotusH = Math.max(4.8F, height * 0.88F);
        float open = progress < 0.22F ? ArtGeometryHelper.smoothstep(0.0F, 0.22F, progress)
                : (progress > 0.78F ? 1.0F - 0.35F * ((progress - 0.78F) / 0.22F) : 1.0F);
        int segs = lowLod ? 16 : 28;

        // 阶段 1：贴地苍玉底衬
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), r * 1.08F, 0.04F, segs, 0x1E6B5C, 0x1E6B5C, (int) (135 * alphaMul));

        // 阶段 2：温润青碧玉质花瓣实底 softVeil（杜绝白昼过曝刺眼白团）
        VertexConsumer petalVeil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.lotusPetalJade()));
        ps.pushPose();
        ps.last().pose().rotateY(-age * 0.008F);
        ArtGeometryHelper.drawCurvedLotusCrown3D(petalVeil, ps.last(), lowLod ? 8 : 12, r * 0.96F, lotusH, open, 0x1E6B5C, 0x6BD8B8, (int) (175 * alphaMul));
        ps.popPose();

        // 阶段 3：古阵外环
        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        ps.pushPose();
        ps.translate(0.0F, 0.08F, 0.0F);
        ps.last().pose().rotateY(age * 0.012F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), r, 0.0F, 0x6BD8B8, (int) (185 * alphaMul));
        ps.popPose();

        // 阶段 4：克制的玉白高光脉络
        VertexConsumer petalGlow = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.lotusPetalJade()));
        ps.pushPose();
        ps.last().pose().rotateY(-age * 0.008F);
        ArtGeometryHelper.drawCurvedLotusCrown3D(petalGlow, ps.last(), lowLod ? 8 : 12, r * 0.96F, lotusH, open, 0x6BD8B8, accent, (int) (125 * alphaMul));
        ps.popPose();

        // 阶段 5：莲心升腾净光瀑与灵带
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), r * 0.24F, r * 0.40F, 5.2F, lowLod ? 10 : 16, age * 0.02F, -age * 0.09F, 2.0F, 1.5F, accent, (int) (105 * alphaMul));
        if (!lowLod) {
            for (int i = 0; i < 3; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), r * 0.34F, r * 0.75F, 4.8F, 1.15F, age * 0.04F + i * (Mth.TWO_PI / 3.0F), 0.16F, 18, 0x6BD8B8, accent, (int) (135 * alphaMul), -age * 0.12F);
            }
        }
    }

    // 17. STASIS_CHRONO_SPHERE（定仙术 · 空灵时空凝固穹界，居中包裹目标全身）
    private static void renderStasisChronoSphere(PoseStack ps, MultiBufferSource buf,
                                                 float radius, int primary, int secondary, int accent,
                                                 float alphaMul, float progress, float age, boolean lowLod) {
        float r = Math.max(2.0F, Math.min(2.4F, radius * 0.85F));
        float lock = progress < 0.08F ? (progress / 0.08F) : 1.0F;
        float ringScale = Mth.lerp(lock, 1.38F, 1.0F);
        int lon = lowLod ? 12 : 20;
        int lat = lowLod ? 5 : 8;

        // 移除额外 +0.9F 偏移，直接居中包裹目标胸口坐标
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), r * ringScale, r * ringScale, lon, lat, -Mth.HALF_PI * 0.86F, Mth.HALF_PI * 0.86F, 0.0F, 0.0F, 1.5F, 1.5F, 0x172B47, 0x172B47, (int) (68 * alphaMul));

        // 停滞古玉星轮（脚下 y=-0.95 / 头顶 y=+1.45）
        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        ps.pushPose();
        ps.translate(0.0F, 1.45F, 0.0F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), r * 0.86F * ringScale, 0.0F, accent, (int) (185 * alphaMul));
        ps.popPose();
        ps.pushPose();
        ps.translate(0.0F, -0.95F, 0.0F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), r * 0.96F * ringScale, 0.0F, primary, (int) (180 * alphaMul));
        ps.popPose();

        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawOrbitalArmillary3D(core, ps, r * ringScale, 0.055F, 0.0F, lowLod ? 16 : 28, primary, accent, 0xFFFFFF, (int) (155 * alphaMul));
    }

    // 18. ARMILLARY_TIME_REVERSAL（溯时归元 · 三环青金浑天星轨仪）
    private static void renderArmillaryTimeReversal(PoseStack ps, MultiBufferSource buf,
                                                    float radius, int primary, int secondary, int accent,
                                                    float alphaMul, float progress, float scaleEase, float age, boolean lowLod) {
        float r = Math.max(1.8F, radius) * scaleEase;
        if (progress > 0.74F) {
            float shrink = (progress - 0.74F) / 0.26F;
            r *= (1.0F - 0.42F * shrink);
        }
        int antiqueGold = 0xF2C96B;
        int cyanRing = 0x58B8AE;
        int champagne = 0xFFF6D6;

        // 脚下薄暗金墨衬托白昼日晷盘
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), r * 0.98F, 0.04F, lowLod ? 14 : 24, 0x3D2E14, 0x3D2E14, (int) (95 * alphaMul));

        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        ps.pushPose();
        ps.translate(0.0F, 0.08F, 0.0F);
        ps.last().pose().rotateY(-age * 0.055F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), r * 0.96F, 0.0F, antiqueGold, (int) (195 * alphaMul));
        ps.popPose();

        // 三环半径收至 0.74r 且线宽收精至 0.055F，防贴近后置相机切屏
        ps.pushPose();
        ps.translate(0.0F, 1.25F, 0.0F);
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawOrbitalArmillary3D(core, ps, r * 0.74F, 0.055F, age, lowLod ? 18 : 32, antiqueGold, cyanRing, champagne, (int) (215 * alphaMul));
        ps.popPose();

        if (!lowLod) {
            VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
            for (int i = 0; i < 4; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), r * 0.88F, r * 0.20F, 2.6F, -1.1F, -age * 0.08F + i * Mth.HALF_PI, 0.12F, 16, cyanRing, champagne, (int) (145 * alphaMul), age * 0.14F);
            }
        }
    }

    // 19. CAUSAL_RIFT_SEVER（断因斩果线 / 缩地时空折痕 / 太虚玄镜）
    private static void renderCausalRiftSever(PoseStack ps, MultiBufferSource buf, ArtEffectEntity entity,
                                              String kind, float radius, float yawRad,
                                              int primary, int secondary, int accent,
                                              float alphaMul, float progress, float age, boolean lowLod) {
        if ("taixu_mirror".equals(kind)) {
            ps.last().pose().rotateY(yawRad);
            ps.translate(0.0F, 1.5F, 0.0F);
            float mr = Math.max(1.6F, radius * 0.72F);
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
            ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), mr, 0.0F, lowLod ? 8 : 16, primary, secondary, (int) (120 * alphaMul));
            VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
            ArtGeometryHelper.drawFlatDisc(arr, ps.last(), mr * 1.05F, 0.02F, accent, (int) (210 * alphaMul));
            return;
        }
        Vec3 delta = entity.getTargetPos().subtract(entity.position());
        float dx = (float) delta.x, dy = (float) delta.y, dz = (float) delta.z;
        float distSq = dx * dx + dy * dy + dz * dz;
        int abyssPurple = 0x120A24;

        if ("duanyin_line".equals(kind)) {
            if (distSq > 0.04F) {
                float nodeT = Mth.clamp(progress * 1.25F, 0.0F, 1.0F);
                VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.starfieldNebula()));
                ps.pushPose();
                ps.translate(dx * nodeT, dy * nodeT, dz * nodeT);
                ArtGeometryHelper.drawSpatialRiftAbyss3D(veil, ps.last(), 3.2F, 0.42F, lowLod ? 6 : 10, abyssPurple, (int) (235 * alphaMul));
                ps.popPose();

                VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
                ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.0F, 0.0F, dx, dy, dz,
                        0.045F, 0.045F, ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (235 * alphaMul));
                // 醒目垂直十字空间斩光切开目标
                ps.pushPose();
                ps.translate(dx * nodeT, dy * nodeT, dz * nodeT);
                ArtGeometryHelper.drawSpatialRiftRim3D(core, ps.last(), 3.2F, 0.42F, lowLod ? 6 : 10, accent, (int) (215 * alphaMul));
                ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, -2.4F, 0.0F, 0.0F, 2.4F, 0.0F, 0.06F, 0.02F, 235, 245, 255, (int) (220 * alphaMul));
                ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), -1.8F, 0.0F, 0.0F, 1.8F, 0.0F, 0.0F, 0.045F, 0.02F, 210, 235, 255, (int) (195 * alphaMul));
                ps.popPose();
            }
            return;
        }

        // 缩地成寸时空折痕：深玄紫墨星渊内渊 + 细柔光折光带 + 收细青银锋缘
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ps.pushPose();
        ps.translate(0.0F, 1.2F, 0.0F);
        ps.last().pose().rotateY(yawRad);
        ArtGeometryHelper.drawSpatialRiftAbyss3D(veil, ps.last(), 3.8F, 0.72F, lowLod ? 8 : 14, abyssPurple, (int) (235 * alphaMul));
        ps.popPose();
        if (distSq > 0.25F) {
            ps.pushPose();
            ps.translate(dx, dy + 1.2F, dz);
            ps.last().pose().rotateY(yawRad);
            ArtGeometryHelper.drawSpatialRiftAbyss3D(veil, ps.last(), 3.4F, 0.62F, lowLod ? 8 : 12, abyssPurple, (int) (225 * alphaMul));
            ps.popPose();
        }

        VertexConsumer starVeil = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.starfieldNebula()));
        ps.pushPose();
        ps.translate(0.0F, 1.2F, 0.02F);
        ps.last().pose().rotateY(yawRad);
        ArtGeometryHelper.drawSpatialRiftAbyss3D(starVeil, ps.last(), 3.6F, 0.56F, lowLod ? 8 : 12, primary, (int) (145 * alphaMul));
        ps.popPose();
        if (distSq > 0.25F) {
            ps.pushPose();
            ps.translate(dx, dy + 1.2F, dz + 0.02F);
            ps.last().pose().rotateY(yawRad);
            ArtGeometryHelper.drawSpatialRiftAbyss3D(starVeil, ps.last(), 3.2F, 0.48F, lowLod ? 8 : 10, primary, (int) (135 * alphaMul));
            ps.popPose();

            VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
            ArtGeometryHelper.drawParabolicRibbon3D(rib, ps.last(), 0.0F, 1.1F, 0.0F, dx, dy + 1.1F, dz,
                    0.45F, 0.16F, lowLod ? 6 : 12, primary, (int) (145 * alphaMul), -age * 0.20F);
        }

        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ps.pushPose();
        ps.translate(0.0F, 1.2F, 0.0F);
        ps.last().pose().rotateY(yawRad);
        ArtGeometryHelper.drawSpatialRiftRim3D(core, ps.last(), 3.8F, 0.72F, lowLod ? 8 : 14, accent, (int) (220 * alphaMul));
        ps.popPose();
        if (distSq > 0.25F) {
            ps.pushPose();
            ps.translate(dx, dy + 1.2F, dz);
            ps.last().pose().rotateY(yawRad);
            ArtGeometryHelper.drawSpatialRiftRim3D(core, ps.last(), 3.4F, 0.62F, lowLod ? 8 : 12, accent, (int) (205 * alphaMul));
            ps.popPose();
        }
    }

    // 20. SOLAR_INK_VINE_REALM（金乌大日 / 太古青藤 / 水墨画卷 / 虚神缚魂链）
    private static void renderSolarInkVineRealm(PoseStack ps, MultiBufferSource buf, ArtEffectEntity entity,
                                                Quaternionf camRot, String kind, float radius, float length,
                                                int primary, int secondary, int accent,
                                                float alphaMul, float scaleEase, float age, boolean lowLod) {
        if ("jinwu_sun".equals(kind)) {
            ps.pushPose();
            ps.translate(0.0F, Math.max(6.0F, length * 0.85F), 0.0F);
            ps.last().pose().rotate(camRot);
            VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
            float sz = Math.max(3.5F, radius * 0.85F) * scaleEase;
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), sz * 2.2F, sz * 2.2F, primary, (int) (190 * alphaMul));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), sz * 1.15F, sz * 1.15F, accent, (int) (245 * alphaMul));
            ps.popPose();
            VertexConsumer flame = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.flameSilkTile()));
            ArtGeometryHelper.drawScrollingCylinder(flame, ps.last(), radius * 0.55F, radius * 0.85F, Math.max(6.0F, length * 0.85F), lowLod ? 10 : 18, age * 0.02F, age * 0.08F, 2.0F, 1.5F, primary, (int) (92 * alphaMul));
            return;
        }
        if ("taigu_vine".equals(kind)) {
            float r = Math.max(3.0F, radius) * scaleEase;
            VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
            ArtGeometryHelper.drawFlatDisc(arr, ps.last(), r, 0.08F, primary, (int) (165 * alphaMul));
            VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
            int vines = lowLod ? 3 : 6;
            for (int i = 0; i < vines; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), r * 0.92F, r * 0.55F, 5.4F, 1.35F, age * 0.035F + i * (Mth.TWO_PI / vines), 0.22F, lowLod ? 12 : 20, secondary, primary, (int) (195 * alphaMul), -age * 0.08F);
            }
            return;
        }
        if ("ink_scroll_realm".equals(kind)) {
            float r = Math.max(4.5F, radius) * scaleEase;
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
            ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), r, 0.06F, lowLod ? 14 : 24, secondary, secondary, (int) (125 * alphaMul));
            ArtGeometryHelper.drawScrollingCylinder(veil, ps.last(), r * 0.96F, r * 1.04F, 4.2F, lowLod ? 14 : 24, age * 0.008F, -age * 0.025F, 3.0F, 1.0F, accent, (int) (88 * alphaMul));
            return;
        }
        // 默认子态：xushen_chain（虚神缚魂光链：紫墨双阵 + 3 条拧转链 + 3 枚垂直套环 + 主轴紫银魂弦）
        Vec3 delta = entity.getTargetPos().subtract(entity.position());
        float dx = (float) delta.x, dy = (float) delta.y, dz = (float) delta.z;
        float distSq = dx * dx + dy * dy + dz * dz;
        if (distSq <= 0.04F) {
            return;
        }
        int deepPurple = 0x2A1042;
        int goldPurple = 0xF0D2FF;
        float len = Mth.sqrt(distSq);
        float yawTo = (float) Math.atan2(dx, dz);

        // 阶段 1：圣药脚下紫墨衬底
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ps.pushPose();
        ps.translate(dx, dy - 0.85F, dz);
        ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), 2.4F, 0.04F, lowLod ? 12 : 20, deepPurple, deepPurple, (int) (145 * alphaMul));
        ps.popPose();

        // 阶段 2：圣药脚下与头顶双层收缩紫金契约古阵
        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        float shrink = 1.15F - 0.28F * (0.5F + 0.5F * Mth.sin(age * 0.12F));
        ps.pushPose();
        ps.translate(dx, dy - 0.82F, dz);
        ps.last().pose().rotateY(age * 0.04F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), 2.2F * shrink, 0.0F, primary, (int) (205 * alphaMul));
        ps.popPose();
        ps.pushPose();
        ps.translate(dx, dy + 1.85F, dz);
        ps.last().pose().rotateY(-age * 0.05F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), 1.65F * shrink, 0.0F, goldPurple, (int) (190 * alphaMul));
        ps.popPose();

        // 阶段 3：3 条拧转交织淡紫银流光链 + 沿链 3 枚垂直套环
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        int chains = lowLod ? 2 : 3;
        for (int i = 0; i < chains; i++) {
            float arch = 0.42F * (i - 1) + 0.22F * Mth.sin(age * 0.18F + i * 2.1F);
            ArtGeometryHelper.drawParabolicRibbon3D(rib, ps.last(), 0.0F, 0.0F, 0.0F, dx, dy, dz,
                    arch, 0.19F, lowLod ? 8 : 14, i == 1 ? accent : primary, (int) (215 * alphaMul), -age * 0.20F);
        }
        if (!lowLod && len > 1.5F) {
            for (int rIdx = 1; rIdx <= 3; rIdx++) {
                float f = rIdx * 0.25F;
                ps.pushPose();
                ps.translate(dx * f, dy * f, dz * f);
                ps.last().pose().rotateY(yawTo).rotateX(Mth.HALF_PI);
                ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), 0.58F + 0.08F * Mth.sin(age * 0.2F + rIdx), 0.12F, 0.0F, 16, primary, goldPurple, (int) (195 * alphaMul), age * 0.10F);
                ps.popPose();
            }
        }

        // 阶段 4：主轴紫银魂弦（lightningCore）
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.0F, 0.0F, dx, dy, dz,
                0.055F, 0.055F, ArtGeometryHelper.r(goldPurple), ArtGeometryHelper.g(goldPurple), ArtGeometryHelper.b(goldPurple), (int) (235 * alphaMul));
    }
}
