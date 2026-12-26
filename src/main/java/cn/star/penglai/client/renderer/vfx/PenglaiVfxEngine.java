package cn.star.penglai.client.renderer.vfx;

import cn.star.penglai.art.ArtEffectEntity;
import cn.star.penglai.art.VfxArchetype;
import cn.star.penglai.client.renderer.RenderTrigCache;
import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class PenglaiVfxEngine {
    private static final float LOD_DIST_SQ = 64.0F * 64.0F;
    private static final float MAX_DIST_SQ = 256.0F * 256.0F;
    private static final float MAX_CONFORM_RADIUS = 38.0F;
    private static final RenderTrigCache.UnitCircle CIRCLE_12 = RenderTrigCache.circle(12);
    private static final RenderTrigCache.UnitCircle CIRCLE_8 = RenderTrigCache.circle(8);
    private static final RenderTrigCache.UnitCircle CIRCLE_6 = RenderTrigCache.circle(6);
    private static final RenderTrigCache.UnitCircle CIRCLE_5 = RenderTrigCache.circle(5);

    private PenglaiVfxEngine() {
    }

    private static int packArgb(int alpha, int rgb) {
        return (Mth.clamp(alpha, 0, 255) << 24) | (rgb & 0x00FFFFFF);
    }

    private static float clampConformR(float r) {
        return Math.min(MAX_CONFORM_RADIUS, Math.max(0.5F, r));
    }

    private static void drawConforming(ClientLevel level, PoseStack ps, VertexConsumer vc,
                                       double cx, double cy, double cz, float radius,
                                       int alpha, int rgb, float uvScale, float timeScroll,
                                       TerrainConformMesh.UvMode uvMode, float innerRatio) {
        if (level == null || alpha <= 1) {
            return;
        }
        TerrainConformMesh.renderConformingOverlay(level, ps, vc, cx, cy, cz,
                clampConformR(radius), packArgb(alpha, rgb), uvScale, timeScroll, uvMode, innerRatio);
    }

    public static void render(ArtEffectEntity entity, float partialTick,
                              PoseStack poseStack, MultiBufferSource buffer,
                              Quaternionf cameraOrientation) {
        if (ShaderPassDetector.isShadowPass()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc != null ? mc.level : null;
        double distSq = 0.0;
        if (mc != null && mc.gameRenderer != null) {
            Vec3 camPos = mc.gameRenderer.getMainCamera().getPosition();
            distSq = camPos.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
            if (distSq > MAX_DIST_SQ) {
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
            scaleEase = 1.0F + 0.12F * v;
        } else {
            alphaMul = 1.0F;
            scaleEase = 1.0F + 0.03F * Mth.sin(age * 0.22F);
        }
        float intensity = Mth.clamp(entity.getIntensity(), 0.4F, 2.0F);
        alphaMul = Mth.clamp(alphaMul * Math.min(1.18F, 0.68F + 0.35F * intensity), 0.0F, 1.0F);
        if (alphaMul <= 0.008F) {
            return;
        }

        int primary = entity.getColorHex();
        int secondary = entity.getSecondaryColorHex();
        int accent = entity.getAccentColorHex();
        float radius = Math.max(0.4F, entity.getRadius());
        float length = Math.max(0.5F, entity.getLength());
        int seed = entity.getVfxSeed();
        int tier = entity.getTierOrdinal();
        float yawRad = -entity.getYRotDeg() * Mth.DEG_TO_RAD;
        float pitchRad = entity.getXRotDeg() * Mth.DEG_TO_RAD;
        double ex = entity.getX(), ey = entity.getY(), ez = entity.getZ();

        poseStack.pushPose();
        switch (arch) {
            case SPIRIT_ARC_SLASH ->
                    renderSpiritArcSlash(poseStack, buffer, level, ex, ey, ez, radius, length, yawRad, pitchRad, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case LIGHTNING_FRACTAL_BOLT ->
                    renderLightningFractalBolt(poseStack, buffer, level, ex, ey, ez, radius, length, primary, secondary, accent, alphaMul, progress, age, seed, intensity, tier, lowLod);
            case JADE_RIPPLE_WARD ->
                    renderJadeRippleWard(poseStack, buffer, level, ex, ey, ez, cameraOrientation, kind, radius, primary, secondary, accent, alphaMul, progress, age, tier, lowLod);
            case TALISMAN_VEIL_BARRIER ->
                    renderTalismanVeilBarrier(poseStack, buffer, level, ex, ey, ez, radius, length, yawRad, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case GALE_SPIRAL_VORTEX ->
                    renderGaleSpiralVortex(poseStack, buffer, level, ex, ey, ez, cameraOrientation, kind, radius, length, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case SUNDERING_WAVE_CLEAVE ->
                    renderSunderingWaveCleave(poseStack, buffer, level, ex, ey, ez, radius, length, yawRad, primary, secondary, accent, alphaMul, progress, scaleEase, age, lowLod);
            case SPEAR_STREAK_PIERCE ->
                    renderSpearStreakPierce(poseStack, buffer, entity, radius, length, yawRad, pitchRad, primary, secondary, accent, alphaMul, progress, age, lowLod);
            case ORBITING_SWORD_CROWN ->
                    renderOrbitingSwordCrown(poseStack, buffer, level, ex, ey, ez, radius, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case ANCIENT_ARRAY_DOMAIN ->
                    renderAncientArrayDomain(poseStack, buffer, level, ex, ey, ez, kind, radius, length, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case FROST_LOTUS_CRYSTAL ->
                    renderFrostLotusCrystal(poseStack, buffer, level, ex, ey, ez, radius, length, primary, secondary, accent, alphaMul, progress, scaleEase, age, seed, tier, lowLod);
            case PHOENIX_FLAME_WINGS ->
                    renderPhoenixFlameWings(poseStack, buffer, level, ex, ey, ez, kind, radius, length, yawRad, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
            case COLOSSAL_JADE_PILLAR ->
                    renderColossalJadePillar(poseStack, buffer, level, ex, ey, ez, kind, radius, length, primary, secondary, accent, alphaMul, progress, age, tier, lowLod);
            case TRIBULATION_STORM_DOME ->
                    renderTribulationStormDome(poseStack, buffer, level, ex, ey, ez, radius, length, primary, secondary, accent, alphaMul, age, seed, lowLod);
            case STAR_RIVER_SANCTUARY -> {
                if ("xinghe_sword".equals(kind)) {
                    renderFallingStarSword(poseStack, buffer, level, ex, ey, ez, radius, length, yawRad, primary, secondary, accent, alphaMul, progress, age, seed, lowLod);
                } else {
                    renderStarRiverDome(poseStack, buffer, level, ex, ey, ez, cameraOrientation, radius, length, primary, secondary, accent, alphaMul, age, tier, lowLod);
                }
            }
            case CANGHAI_TIDAL_CURTAIN ->
                    renderCanghaiTidalCurtain(poseStack, buffer, level, ex, ey, ez, radius, length, yawRad, primary, secondary, accent, alphaMul, progress, scaleEase, age, tier, lowLod);
            case TWELVE_PETAL_JADE_LOTUS ->
                    renderTwelvePetalJadeLotus(poseStack, buffer, level, ex, ey, ez, radius, length, primary, secondary, accent, alphaMul, progress, age, tier, lowLod);
            case STASIS_CHRONO_SPHERE ->
                    renderStasisChronoSphere(poseStack, buffer, level, ex, ey, ez, radius, primary, secondary, accent, alphaMul, progress, age, tier, lowLod);
            case ARMILLARY_TIME_REVERSAL ->
                    renderArmillaryTimeReversal(poseStack, buffer, level, ex, ey, ez, radius, primary, secondary, accent, alphaMul, progress, scaleEase, age, tier, lowLod);
            case CAUSAL_RIFT_SEVER ->
                    renderCausalRiftSever(poseStack, buffer, level, ex, ey, ez, entity, kind, radius, length, yawRad, primary, secondary, accent, alphaMul, progress, age, tier, lowLod);
            case SOLAR_INK_VINE_REALM ->
                    renderSolarInkVineRealm(poseStack, buffer, level, ex, ey, ez, entity, cameraOrientation, kind, radius, length, primary, secondary, accent, alphaMul, scaleEase, age, tier, lowLod);
        }
        poseStack.popPose();
    }

    // 1. SPIRIT_ARC_SLASH（流光新月弧刃）
    private static void renderSpiritArcSlash(PoseStack ps, MultiBufferSource buf,
                                             ClientLevel level, double ex, double ey, double ez,
                                             float radius, float length, float yawRad, float pitchRad,
                                             int primary, int secondary, int accent,
                                             float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        int segs = lowLod ? 12 : 20;
        float arcDeg = tier >= 1 ? 140.0F : 118.0F;
        float arcR = Math.max(2.4F, length * (tier >= 1 ? 0.92F : 1.05F)) * scaleEase;
        float w = Math.max(0.85F, radius * (tier >= 1 ? 0.45F : 0.65F));
        float ribW = Math.max(1.45F, w * 1.65F);
        int pCol = tier == 0 ? 0x3EC9AA : primary;
        int sCol = tier == 0 ? 0x1D6B60 : secondary;
        float crossTilt = tier == 0 ? 0.52F : 0.34F;

        if (tier >= 1 && level != null) {
            VertexConsumer groundVeil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
            drawConforming(level, ps, groundVeil, ex, ey, ez, radius * 1.05F, (int) (130 * alphaMul), sCol, 1.0F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
        }

        ps.last().pose().rotateY(yawRad).rotateX(pitchRad * 0.30F).rotateZ(0.55F);
        PoseStack.Pose pose = ps.last();

        VertexConsumer veilRib = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxEnergyBeam()));
        ArtGeometryHelper.drawCurvedSlashArc3D(veilRib, pose, arcR * 0.94F, ribW, arcDeg * 1.04F, segs, crossTilt * 0.9F, sCol, pCol, (int) (140 * alphaMul), age * 0.06F);

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSlashCrescent()));
        ArtGeometryHelper.drawCurvedSlashArc3D(veil, pose, arcR * 0.96F, w * 1.15F, arcDeg, segs, crossTilt, sCol, pCol, (int) (125 * alphaMul), age * 0.08F);

        VertexConsumer glowRib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        ArtGeometryHelper.drawCurvedSlashArc3D(glowRib, pose, arcR * 0.98F, ribW * 0.92F, arcDeg * 1.02F, segs, crossTilt, sCol, pCol, (int) (180 * alphaMul), age * 0.14F);

        VertexConsumer glow = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxSlashCrescent()));
        ArtGeometryHelper.drawCurvedSlashArc3D(glow, pose, arcR, w, arcDeg, segs, crossTilt, pCol, accent, (int) (235 * alphaMul), age * 0.12F);

        if (!lowLod) {
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            float halfArc = arcDeg * 0.5F * Mth.DEG_TO_RAD;
            int coreSegs = 12;
            Matrix4f m = pose.pose();
            int cr = ArtGeometryHelper.r(accent), cg = ArtGeometryHelper.g(accent), cb = ArtGeometryHelper.b(accent);
            int ca = (int) (240 * alphaMul);
            for (int i = 0; i < coreSegs; i++) {
                float t0 = i / (float) coreSegs;
                float t1 = (i + 1) / (float) coreSegs;
                float a0 = -halfArc + t0 * halfArc * 2.0F;
                float a1 = -halfArc + t1 * halfArc * 2.0F;
                float env = Mth.sin(((t0 + t1) * 0.5F) * Mth.PI);
                float hw = (tier >= 2 ? 0.14F : 0.06F) + (tier >= 1 ? 0.12F : 0.075F) * env;
                ArtGeometryHelper.drawCoreBeamSegment(core, m,
                        Mth.sin(a0) * arcR, 0.0F, Mth.cos(a0) * arcR,
                        Mth.sin(a1) * arcR, 0.0F, Mth.cos(a1) * arcR,
                        hw, hw, cr, cg, cb, (int) (ca * env));
            }
        }
    }

    // 2. LIGHTNING_FRACTAL_BOLT（体素贯天分形神雷，仙台级贯通 105m）
    private static void renderLightningFractalBolt(PoseStack ps, MultiBufferSource buf,
                                                   ClientLevel level, double ex, double ey, double ez,
                                                   float radius, float height,
                                                   int primary, int secondary, int accent,
                                                   float alphaMul, float progress, float age,
                                                   int seed, float intensity, int tier, boolean lowLod) {
        int flickSeed = seed + ((int) (age * 0.5F)) * 7919;
        boolean massive = tier >= 3 || height >= 36.0F;
        float topY = massive ? Math.max(95.0F, height) : (height <= 13.0F ? Mth.clamp(height, 8.5F, 12.0F) : Math.max(14.0F, height));
        float dropFactor = progress < 0.12F ? (progress / 0.12F) : 1.0F;
        float startY = topY;
        float endY = topY * (1.0F - dropFactor);
        float coreW = (massive ? 0.72F : (0.16F + 0.09F * intensity))
                * (progress > 0.55F ? (1.0F - (progress - 0.55F) / 0.45F * 0.65F) : 1.0F);
        int branches = lowLod ? 1 : (massive ? 5 : (intensity > 1.2F ? 4 : 3));
        int sub = lowLod ? 3 : (massive ? 5 : 4);

        // 阶段 1：贴地焦雷覆层 + 顶端像素聚雷云
        VertexConsumer scorch = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
        if (dropFactor > 0.80F) {
            drawConforming(level, ps, scorch, ex, ey, ez, Math.max(3.5F, radius * 1.4F), (int) (190 * alphaMul), secondary, 1.0F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
        }

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), Math.max(massive ? 12.0F : 2.2F, radius * (massive ? 2.4F : 0.9F)), startY, lowLod ? 10 : 16, secondary, secondary, (int) (185 * alphaMul));

        // 阶段 2：lightningCore 分形巨雷主干与支脉
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawFractalLightning3D(core, ps.last(),
                0.0F, startY, 0.0F,
                0.0F, endY, 0.0F,
                sub, Math.min(massive ? 6.5F : 2.6F, 0.95F + radius * 0.35F), coreW,
                flickSeed, branches, secondary, primary, accent, (int) (255 * alphaMul));

        // 阶段 3：外晕像素光柱 + 贴地双层雷环
        VertexConsumer ribbon = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        ArtGeometryHelper.drawScrollingCylinder(ribbon, ps.last(),
                coreW * 2.8F, coreW * 2.0F, topY, lowLod ? 8 : 12,
                age * 0.14F, -age * 0.34F, 2.0F, massive ? 8.0F : 3.0F, primary, (int) (145 * alphaMul));
        if (dropFactor > 0.85F) {
            float impactR = radius * (0.45F + 1.15F * progress);
            drawConforming(level, ps, ribbon, ex, ey, ez, impactR, (int) (220 * alphaMul), primary, 1.5F, age * 0.08F, TerrainConformMesh.UvMode.POLAR_RING, 0.72F);
            if (!lowLod) {
                drawConforming(level, ps, ribbon, ex, ey, ez, impactR * 0.62F, (int) (175 * alphaMul), accent, 1.2F, -age * 0.10F, TerrainConformMesh.UvMode.POLAR_RING, 0.65F);
            }
        }

        // 阶段 4：顶端与落地雷核
        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
        ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), massive ? 8.5F : 1.6F, startY - 0.1F, lowLod ? 10 : 14, accent, primary, (int) (175 * alphaMul));
        if (dropFactor > 0.85F) {
            ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), Math.max(2.0F, radius * 0.9F), 0.10F, lowLod ? 12 : 18, accent, primary, (int) (185 * alphaMul * (1.0F - progress * 0.55F)));
        }
    }

    // 3. JADE_RIPPLE_WARD（逐格贴地玉露涟漪 / 震岳气环 / 音律扩散波）
    private static void renderJadeRippleWard(PoseStack ps, MultiBufferSource buf,
                                             ClientLevel level, double ex, double ey, double ez,
                                             Quaternionf camRot, String kind, float radius,
                                             int primary, int secondary, int accent,
                                             float alphaMul, float progress, float age, int tier, boolean lowLod) {
        int segs = lowLod ? 18 : 32;
        boolean isWaterOrHeal = "luoshui_ring".equals(kind) || "huichun_dew".equals(kind);
        int pCol = isWaterOrHeal ? 0x38B8AE : primary;
        int sCol = isWaterOrHeal ? 0x1F6863 : secondary;
        float e1 = 1.0F - (1.0F - progress) * (1.0F - progress);
        float r1 = radius * (0.20F + 0.86F * e1);
        float p2 = Mth.clamp((progress - 0.18F) / 0.82F, 0.0F, 1.0F);
        float r2 = radius * (0.14F + 0.78F * (1.0F - (1.0F - p2) * (1.0F - p2)));

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(
                isWaterOrHeal ? PenglaiVfxTextures.pxTerrainLotus() : PenglaiVfxTextures.pxTerrainScorch()));
        drawConforming(level, ps, veil, ex, ey, ez, r1 * 0.98F, (int) (145 * alphaMul), sCol, 1.0F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

        VertexConsumer glow = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, glow, ex, ey, ez, r1, (int) (225 * alphaMul), pCol, 1.0F, age * 0.04F, TerrainConformMesh.UvMode.POLAR_RING, 0.74F);
        if (p2 > 0.01F) {
            drawConforming(level, ps, glow, ex, ey, ez, r2, (int) (195 * alphaMul * (1.0F - p2 * 0.3F)), accent, 1.0F, -age * 0.05F, TerrainConformMesh.UvMode.POLAR_RING, 0.70F);
        }

        VertexConsumer beam = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        if ("zhenyue_quake".equals(kind)) {
            ArtGeometryHelper.drawScrollingCylinder(beam, ps.last(), r1 * 0.92F, r1 * 1.12F, Math.max(1.8F, radius * 0.25F) * (1.0F - progress * 0.3F), segs, age * 0.06F, -age * 0.22F, 2.0F, 1.0F, pCol, (int) (145 * alphaMul));
        } else if (isWaterOrHeal) {
            ArtGeometryHelper.drawScrollingCylinder(beam, ps.last(), r1 * 0.90F, r1 * 1.05F, 0.85F + tier * 0.45F, segs, age * 0.05F, -age * 0.18F, 2.0F, 1.0F, pCol, (int) (105 * alphaMul));
        }

        if (isWaterOrHeal) {
            ps.pushPose();
            ps.translate(0.0F, 0.85F + 0.18F * Mth.sin(age * 0.2F), 0.0F);
            ps.last().pose().rotate(camRot);
            VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), 1.45F, 1.45F, pCol, (int) (180 * alphaMul));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), 0.76F, 0.76F, accent, (int) (235 * alphaMul));
            ps.popPose();
        }
    }

    // 4. TALISMAN_VEIL_BARRIER（体素玄石镇岳玉碑 + 贴地符环）
    private static void renderTalismanVeilBarrier(PoseStack ps, MultiBufferSource buf,
                                                  ClientLevel level, double ex, double ey, double ez,
                                                  float radius, float height, float yawRad,
                                                  int primary, int secondary, int accent,
                                                  float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        float progress = Math.min(1.0F, age / 20.0F);
        float rise = ArtGeometryHelper.smoothstep(0.0F, 0.22F, progress);
        float h = Math.max(2.6F, height) * (0.20F + 0.80F * rise) * Math.min(1.12F, scaleEase);

        // 阶段 1：贴地古玉阵纹
        VertexConsumer ground = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, ground, ex, ey, ez, Math.max(2.0F, radius * 1.15F), (int) (185 * alphaMul), primary, 1.0F, age * 0.03F, TerrainConformMesh.UvMode.POLAR_RING, 0.72F);

        // 阶段 2：独立体素法相玉碑
        ps.pushPose();
        ps.last().pose().rotateY(yawRad);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.JADE_WARD_STELE, ps, buf,
                Math.max(1.0F, h * 0.34F), primary, secondary, accent, alphaMul * 0.92F, age);
        ps.popPose();

        // 阶段 3：居中像素符篆叠层（独立 RenderType 阶段）
        ps.pushPose();
        ps.last().pose().rotateY(yawRad);
        VertexConsumer sigil = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxSigilTalisman()));
        int count = lowLod ? 1 : (tier >= 2 ? 5 : 3);
        int half = count / 2;
        float panelW = Math.max(1.3F, radius * 0.34F);
        for (int i = -half; i <= half; i++) {
            float panelH = i == 0 ? h : h * 0.84F;
            float bob = 0.08F * Mth.sin(age * 0.14F + i * 1.2F);
            ps.pushPose();
            ps.translate(i * panelW * 1.05F, bob, Math.abs(i) * -0.32F + 0.25F);
            ps.last().pose().rotateY(-i * 0.20F);
            Matrix4f m = ps.last().pose();
            int ar = ArtGeometryHelper.r(accent), ag = ArtGeometryHelper.g(accent), ab = ArtGeometryHelper.b(accent);
            int sa = (int) (215 * alphaMul);
            ArtGeometryHelper.vtx(sigil, m, -panelW * 0.42F, panelH * 0.10F, 0.0F, 0.0F, 1.0F, ar, ag, ab, sa);
            ArtGeometryHelper.vtx(sigil, m, panelW * 0.42F, panelH * 0.10F, 0.0F, 1.0F, 1.0F, ar, ag, ab, sa);
            ArtGeometryHelper.vtx(sigil, m, panelW * 0.42F, panelH * 0.92F, 0.0F, 1.0F, 0.0F, ar, ag, ab, sa);
            ArtGeometryHelper.vtx(sigil, m, -panelW * 0.42F, panelH * 0.92F, 0.0F, 0.0F, 0.0F, ar, ag, ab, sa);
            ps.popPose();
        }
        ps.popPose();
    }

    // 5. GALE_SPIRAL_VORTEX（青风灵旋 / 神火羽球 / 风雷龙卷）
    private static void renderGaleSpiralVortex(PoseStack ps, MultiBufferSource buf,
                                               ClientLevel level, double ex, double ey, double ez,
                                               Quaternionf camRot, String kind, float radius, float height,
                                               int primary, int secondary, int accent,
                                               float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        if ("shenhuo_plume".equals(kind)) {
            float sz = Math.max(0.95F, radius * 1.05F) * scaleEase;
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
            ArtGeometryHelper.drawScrollingCylinder(veil, ps.last(), 0.24F, sz * 0.72F, 2.2F, lowLod ? 10 : 14, age * 0.08F, -age * 0.14F, 1.5F, 1.2F, 0x6E1B12, (int) (125 * alphaMul));

            VertexConsumer flame = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxFlamePillar()));
            int count = lowLod ? 2 : 3;
            for (int i = 0; i < count; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(flame, ps.last(), 0.28F, sz * 0.85F, 2.4F, 1.35F, age * 0.22F + i * (Mth.TWO_PI / count), 0.36F, lowLod ? 12 : 16, 0xE85A24, 0xFFF2C8, (int) (215 * alphaMul), -age * 0.16F);
            }
            ps.pushPose();
            ps.last().pose().rotate(camRot);
            VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), sz * 1.65F, sz * 1.65F, 0xE85A24, (int) (150 * alphaMul));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), sz * 0.62F, sz * 0.62F, 0xFFF2C8, (int) (200 * alphaMul));
            ps.popPose();
            return;
        }
        float h = Math.max(4.0F, height) * scaleEase;
        float rBot = Math.max(0.65F, radius * 0.38F);
        float rTop = Math.max(1.6F, radius * 1.02F);

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        drawConforming(level, ps, veil, ex, ey, ez, radius * 0.95F, (int) (130 * alphaMul), secondary, 1.0F, age * 0.04F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
        ArtGeometryHelper.drawScrollingCylinder(veil, ps.last(), rBot, rTop, h, lowLod ? 12 : 20, age * 0.12F, -age * 0.16F, 2.0F, 1.8F, secondary, (int) (110 * alphaMul));

        VertexConsumer ribbon = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        int ribbons = lowLod ? 2 : (tier >= 2 ? 4 : 3);
        for (int i = 0; i < ribbons; i++) {
            float phase = age * 0.16F + i * (Mth.TWO_PI / ribbons);
            ArtGeometryHelper.drawHelixRibbon3D(ribbon, ps.last(), rBot * 1.06F, rTop * 1.08F, h, 1.9F, phase, 0.24F + 0.08F * tier, lowLod ? 16 : 24, primary, accent, (int) (215 * alphaMul), -age * 0.18F);
        }
        ArtGeometryHelper.drawFeatheredRing(ribbon, ps.last(), rTop * 0.96F, Math.max(0.4F, radius * 0.12F), h * 0.92F, lowLod ? 14 : 24, primary, accent, (int) (180 * alphaMul), age * 0.08F);

        if (tier >= 2 && !lowLod) {
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            ArtGeometryHelper.drawFractalLightning3D(core, ps.last(), rBot, 0.3F, 0.0F, 0.0F, h * 0.94F, 0.0F, 3, radius * 0.35F, 0.12F + 0.06F * tier, (int) (age * 0.5F), 2, secondary, primary, accent, (int) (210 * alphaMul));
        }
    }

    // 6. SUNDERING_WAVE_CLEAVE（裂空斧罡 / 破山重斩震地浪）
    private static void renderSunderingWaveCleave(PoseStack ps, MultiBufferSource buf,
                                                  ClientLevel level, double ex, double ey, double ez,
                                                  float radius, float length, float yawRad,
                                                  int primary, int secondary, int accent,
                                                  float alphaMul, float progress, float scaleEase, float age, boolean lowLod) {
        int darkGold = 0x6B4214;
        int brightGold = 0xE8B044;
        VertexConsumer scorch = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
        drawConforming(level, ps, scorch, ex, ey, ez, radius * 0.95F, (int) (170 * alphaMul), darkGold, 1.0F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

        ps.last().pose().rotateY(yawRad);
        float arcR = Math.max(2.6F, radius * 1.02F) * scaleEase;
        float arcW = Math.max(1.4F, radius * 0.72F);
        float h = Math.max(3.8F, length * 0.85F);
        int segs = lowLod ? 12 : 18;

        ps.pushPose();
        ps.translate(0.0F, h * 0.42F, 0.0F);
        ps.last().pose().rotateZ(Mth.HALF_PI);
        VertexConsumer veilRib = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxEnergyBeam()));
        ArtGeometryHelper.drawCurvedSlashArc3D(veilRib, ps.last(), arcR * 0.94F, arcW * 1.25F, 134.0F, segs, 0.34F, darkGold, brightGold, (int) (185 * alphaMul), age * 0.04F);
        ps.popPose();

        ps.pushPose();
        ps.translate(0.0F, h * 0.42F, 0.0F);
        ps.last().pose().rotateZ(Mth.HALF_PI);
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSlashCrescent()));
        ArtGeometryHelper.drawCurvedSlashArc3D(veil, ps.last(), arcR * 0.97F, arcW * 1.08F, 132.0F, segs, 0.36F, darkGold, brightGold, (int) (180 * alphaMul), age * 0.05F);
        ps.popPose();

        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        ps.pushPose();
        ps.translate(0.0F, h * 0.42F, 0.0F);
        ps.last().pose().rotateZ(Mth.HALF_PI);
        ArtGeometryHelper.drawCurvedSlashArc3D(rib, ps.last(), arcR, arcW * 1.15F, 134.0F, segs, 0.36F, darkGold, brightGold, (int) (180 * alphaMul), age * 0.11F);
        ps.popPose();
        for (int s = -1; s <= 1; s += 2) {
            ps.pushPose();
            ps.translate(s * radius * 0.45F, 0.16F, -radius * 0.18F);
            ps.last().pose().rotateX(Mth.HALF_PI * 0.72F).rotateZ(s * 0.42F);
            ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), 0.25F, radius * 0.78F, radius * 1.25F, 0.85F, age * 0.16F + s, 0.26F, lowLod ? 8 : 14, brightGold, 0xFFFFF6DC, (int) (195 * alphaMul), -age * 0.16F);
            ps.popPose();
        }

        ps.pushPose();
        ps.translate(0.0F, h * 0.42F, 0.0F);
        ps.last().pose().rotateZ(Mth.HALF_PI);
        VertexConsumer glow = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxSlashCrescent()));
        ArtGeometryHelper.drawCurvedSlashArc3D(glow, ps.last(), arcR * 1.04F, arcW * 0.85F, 136.0F, segs, 0.36F, brightGold, 0xFFFFF6DC, (int) (235 * alphaMul), age * 0.08F);
        ps.popPose();

        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.14F, -radius * 0.45F, 0.0F, 0.14F, radius * 1.35F + progress * 2.5F, 0.20F, 0.05F,
                255, 244, 210, (int) (225 * alphaMul));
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
        float spearLen = Math.max(4.0F, length * 0.90F);

        ps.pushPose();
        ps.last().pose().rotateY(yawRad).rotateX(pitchRad + Mth.HALF_PI);
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainFrost()));
        ArtGeometryHelper.drawTaperedCrystal3D(veil, ps.last(), 0.08F, Math.max(0.30F, radius * 0.20F), spearLen * 1.05F, 6, slate, silver, (int) (145 * alphaMul), (int) (185 * alphaMul));
        ps.popPose();

        ps.pushPose();
        ps.last().pose().rotateY(yawRad).rotateX(pitchRad + Mth.HALF_PI);
        VertexConsumer crystal = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxTerrainFrost()));
        ArtGeometryHelper.drawTaperedCrystal3D(crystal, ps.last(), 0.05F, Math.max(0.24F, radius * 0.16F), spearLen, 6, silver, tipWhite, (int) (175 * alphaMul), (int) (245 * alphaMul));
        ArtGeometryHelper.drawTaperedCrystal3D(crystal, ps.last(), 0.07F, Math.max(0.28F, radius * 0.19F) * 1.15F, spearLen * 1.08F, 6, slate, silver, (int) (95 * alphaMul), (int) (145 * alphaMul));
        ps.popPose();

        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        if (distSq > 0.25) {
            ArtGeometryHelper.drawParabolicRibbon3D(rib, ps.last(), 0.0F, 0.0F, 0.0F,
                    (float) delta.x, (float) delta.y, (float) delta.z,
                    0.0F, Math.max(0.30F, radius * 0.25F), lowLod ? 6 : 10, silver, (int) (180 * alphaMul), -age * 0.28F);
        }
        ps.pushPose();
        ps.last().pose().rotateY(yawRad).rotateX(pitchRad + Mth.HALF_PI);
        for (int i = 0; i < (lowLod ? 1 : 2); i++) {
            ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), 0.18F, Math.max(0.38F, radius * 0.22F), spearLen * 0.92F, 1.8F, age * 0.32F + i * Mth.PI, 0.18F, lowLod ? 10 : 18, silver, tipWhite, (int) (210 * alphaMul), -age * 0.28F);
        }
        ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), 0.75F + progress * 1.5F, 0.26F, spearLen * 0.22F, lowLod ? 12 : 20, silver, tipWhite, (int) (195 * alphaMul * (1.0F - progress * 0.45F)), age * 0.10F);
        if (!lowLod) {
            ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), 0.52F + progress * 1.1F, 0.20F, spearLen * 0.62F, 18, slate, silver, (int) (165 * alphaMul * (1.0F - progress * 0.45F)), -age * 0.12F);
        }
        ps.popPose();

        if (distSq > 0.25) {
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.0F, 0.0F,
                    (float) delta.x, (float) delta.y, (float) delta.z,
                    0.12F, 0.04F, 255, 255, 255, (int) (245 * alphaMul));
        }
    }

    // 8. ORBITING_SWORD_CROWN（环身御剑阵 + 贴地古阵）
    private static void renderOrbitingSwordCrown(PoseStack ps, MultiBufferSource buf,
                                                 ClientLevel level, double ex, double ey, double ez,
                                                 float radius, int primary, int secondary, int accent,
                                                 float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        int count = lowLod ? 4 : (tier >= 2 ? 8 : 5);
        float orbitR = Mth.clamp(radius * 0.55F, 1.9F, 9.5F) * scaleEase;
        float baseAng = age * 0.09F;
        float cosB = Mth.cos(baseAng), sinB = Mth.sin(baseAng);
        RenderTrigCache.UnitCircle ring = count == 5 ? CIRCLE_5 : (count == 8 ? CIRCLE_8 : RenderTrigCache.circle(count));
        float swordScale = tier >= 2 ? 0.52F : 0.30F;

        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, arr, ex, ey, ez, orbitR * 1.15F, (int) (175 * alphaMul), primary, 1.0F, -age * 0.03F, TerrainConformMesh.UvMode.POLAR_RING, 0.68F);

        float step = Mth.TWO_PI / count;
        for (int i = 0; i < count; i++) {
            float c = ring.cos[i] * cosB - ring.sin[i] * sinB;
            float s = ring.sin[i] * cosB + ring.cos[i] * sinB;
            float ang = baseAng + i * step;
            float bob = (tier >= 2 ? 1.50F : 0.40F) + 0.38F * Mth.sin(age * 0.14F + i * 1.35F);
            ps.pushPose();
            ps.translate(c * orbitR, bob, s * orbitR);
            ps.last().pose().rotateY(-ang).rotateX((64.0F + (i % 2) * 14.0F) * Mth.DEG_TO_RAD);
            VoxelAvatarRenderer.render(VoxelAvatarRenderer.GIANT_SWORD, ps, buf, swordScale, primary, secondary, accent, alphaMul * 0.95F, age);
            ps.popPose();
        }
        if (!lowLod) {
            VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
            float tailH = tier >= 2 ? 2.8F : 1.60F;
            for (int i = 0; i < count; i++) {
                float c = ring.cos[i] * cosB - ring.sin[i] * sinB;
                float s = ring.sin[i] * cosB + ring.cos[i] * sinB;
                float ang = baseAng + i * step;
                float bob = (tier >= 2 ? 1.50F : 0.40F) + 0.38F * Mth.sin(age * 0.14F + i * 1.35F);
                ps.pushPose();
                ps.translate(c * orbitR, bob, s * orbitR);
                ps.last().pose().rotateY(-ang).rotateX((64.0F + (i % 2) * 14.0F) * Mth.DEG_TO_RAD);
                ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), 0.06F, 0.22F, tailH, 0.75F, age * 0.16F + i, 0.11F, 8, primary, accent, (int) (160 * alphaMul), -age * 0.12F);
                ps.popPose();
            }
        }
    }

    // 9. ANCIENT_ARRAY_DOMAIN（贴地双层太极古阵 + 化龙巨型体素剑群）
    private static void renderAncientArrayDomain(PoseStack ps, MultiBufferSource buf,
                                                 ClientLevel level, double ex, double ey, double ez,
                                                 String kind, float radius, float length,
                                                 int primary, int secondary, int accent,
                                                 float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        float r = Math.max(tier >= 2 ? 16.0F : 4.5F, radius) * scaleEase;
        boolean isLiangyi = "liangyi_array".equals(kind);

        // 阶段 1：逐格贴地暗墨底衬 + 外环阵纹 + 八卦内芯
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        drawConforming(level, ps, veil, ex, ey, ez, r * 1.04F, (int) (150 * alphaMul), 0x16323B, 1.0F, age * 0.01F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

        VertexConsumer outer = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, outer, ex, ey, ez, r, (int) (225 * alphaMul), primary, 1.0F, age * 0.02F, TerrainConformMesh.UvMode.POLAR_RING, 0.72F);

        VertexConsumer inner = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxBaguaCore()));
        drawConforming(level, ps, inner, ex, ey, ez, r * 0.68F, (int) (210 * alphaMul), accent, 1.0F, -age * 0.03F, TerrainConformMesh.UvMode.RADIAL_DISC, 0.0F);

        // 阶段 2：两仪悬空体素巨剑群
        if (isLiangyi) {
            float orbitR = r * 0.60F;
            float baseAng = -age * 0.035F;
            float cosB = Mth.cos(baseAng), sinB = Mth.sin(baseAng);
            int swords = lowLod ? 4 : 6;
            RenderTrigCache.UnitCircle sc = swords == 6 ? CIRCLE_6 : RenderTrigCache.circle(swords);
            float swordScale = tier >= 2 ? 1.85F : 1.0F;
            for (int i = 0; i < swords; i++) {
                float c = sc.cos[i] * cosB - sc.sin[i] * sinB;
                float s = sc.sin[i] * cosB + sc.cos[i] * sinB;
                float maxDrop = tier >= 2 ? 22.0F : 9.0F;
                float drop = maxDrop - ((age * 0.55F + i * (maxDrop / swords)) % maxDrop);
                int bCol = (i & 1) == 0 ? 0xE6F4FF : 0x3B9E96;
                ps.pushPose();
                ps.translate(c * orbitR, drop, s * orbitR);
                ps.last().pose().rotateY(-baseAng - i * (Mth.TWO_PI / swords));
                VoxelAvatarRenderer.render(VoxelAvatarRenderer.GIANT_SWORD, ps, buf, swordScale, bCol, secondary, accent, alphaMul * 0.92F, age);
                ps.popPose();
            }
        }

        // 阶段 3：周缘光幕与螺旋灵气带
        VertexConsumer ribbon = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        float wallH = Math.max(tier >= 2 ? 14.0F : 4.2F, Math.min(28.0F, length * 0.65F));
        ArtGeometryHelper.drawScrollingCylinder(ribbon, ps.last(), r * 0.96F, r * 1.02F, wallH, lowLod ? 14 : 24, age * 0.012F, -age * 0.06F, 3.0F, 1.5F, primary, (int) (92 * alphaMul));
        int helixCount = lowLod ? 2 : 4;
        for (int i = 0; i < helixCount; i++) {
            ArtGeometryHelper.drawHelixRibbon3D(ribbon, ps.last(), r * 0.95F, r * 0.80F, wallH * 1.15F, 0.72F, age * 0.025F + i * (Mth.TWO_PI / helixCount), Math.max(0.24F, r * 0.025F), lowLod ? 10 : 16, primary, accent, (int) (135 * alphaMul), -age * 0.08F);
        }
        if ("wanxian_array".equals(kind) && !lowLod) {
            float orbitR = r * 0.86F;
            for (int i = 0; i < 8; i++) {
                ps.pushPose();
                ps.translate(CIRCLE_8.cos[i] * orbitR, 0.0F, CIRCLE_8.sin[i] * orbitR);
                ArtGeometryHelper.drawScrollingCylinder(ribbon, ps.last(), 0.45F, 0.14F, Math.max(8.0F, wallH * 0.95F), 8, age * 0.03F, -age * 0.12F, 1.0F, 2.0F, accent, (int) (140 * alphaMul));
                ps.popPose();
            }
        }
    }

    // 10. FROST_LOTUS_CRYSTAL（化龙 22m 贴地爬坡体素冰峰簇）
    private static void renderFrostLotusCrystal(PoseStack ps, MultiBufferSource buf,
                                                ClientLevel level, double ex, double ey, double ez,
                                                float radius, float height,
                                                int primary, int secondary, int accent,
                                                float alphaMul, float progress, float scaleEase, float age, int seed, int tier, boolean lowLod) {
        float open = ArtGeometryHelper.smoothstep(0.0F, 0.22F, progress);
        float rise = ArtGeometryHelper.smoothstep(0.0F, 0.18F, progress);
        float r = Math.max(tier >= 2 ? 18.0F : 3.5F, radius) * scaleEase;
        float h = Math.max(tier >= 2 ? 22.0F : 4.2F, height) * (0.28F + 0.72F * rise);

        // 阶段 1：逐格贴地寒霜覆层
        VertexConsumer frostGround = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainFrost()));
        drawConforming(level, ps, frostGround, ex, ey, ez, r * 1.08F, (int) (175 * alphaMul), 0x286C8F, 1.2F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

        // 阶段 2：体素冰峰簇主法相
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.FROST_SPIRE_CLUSTER, ps, buf,
                Math.max(1.0F, r * 0.16F) * (0.35F + 0.65F * rise), primary, 0x286C8F, accent, alphaMul * 0.94F, age);

        // 阶段 3：外围霜莲弧瓣
        VertexConsumer petalVeil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainLotus()));
        ps.pushPose();
        ps.last().pose().rotateY(age * 0.015F);
        ArtGeometryHelper.drawCurvedLotusCrown3D(petalVeil, ps.last(), lowLod ? 6 : 8, r * 0.88F, h * 0.56F, open, 0x286C8F, primary, (int) (160 * alphaMul));
        ps.popPose();

        VertexConsumer petal = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxTerrainLotus()));
        ps.pushPose();
        ps.last().pose().rotateY(age * 0.015F);
        ArtGeometryHelper.drawCurvedLotusCrown3D(petal, ps.last(), lowLod ? 6 : 8, r * 0.88F, h * 0.56F, open, primary, accent, (int) (145 * alphaMul));
        ps.popPose();

        // 阶段 4：辅助棱晶环绕
        VertexConsumer crystal = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxTerrainFrost()));
        int count = lowLod ? 3 : 6;
        for (int i = 0; i < count; i++) {
            float ang = i * (Mth.TWO_PI / count) + (seed & 0xFF) * 0.025F;
            float dist = r * 0.42F;
            float tilt = 0.28F + (i & 1) * 0.14F;
            float subH = h * (0.52F + ((i * 37) % 10) * 0.032F);
            ps.pushPose();
            ps.translate(Mth.cos(ang) * dist, 0.0F, Mth.sin(ang) * dist);
            ps.last().pose().rotateY(-ang).rotateZ(-tilt);
            ArtGeometryHelper.drawTaperedCrystal3D(crystal, ps.last(), r * 0.12F, r * 0.08F, subH, 6, primary, accent, (int) (165 * alphaMul), (int) (220 * alphaMul));
            ps.popPose();
        }
    }

    // 11. PHOENIX_FLAME_WINGS（化龙 22m 巨型像素火凤掠山林 + 贴地火舌）
    private static void renderPhoenixFlameWings(PoseStack ps, MultiBufferSource buf,
                                                ClientLevel level, double ex, double ey, double ez,
                                                String kind, float radius, float length, float yawRad,
                                                int primary, int secondary, int accent,
                                                float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        if ("lihuo_trail".equals(kind)) {
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
            drawConforming(level, ps, veil, ex, ey, ez, radius * 1.15F, (int) (145 * alphaMul), 0x6E1B12, 1.0F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
            VertexConsumer flame = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxFlamePillar()));
            drawConforming(level, ps, flame, ex, ey, ez, radius * 0.85F, (int) (165 * alphaMul), 0xE6531E, 1.4F, -age * 0.12F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
            return;
        }
        int deepRed = 0x6E1B12;
        int flameRed = 0xE6531E;
        int goldTip = 0xFFB347;
        float span = Math.max(tier >= 2 ? 14.0F : 3.4F, radius * (tier >= 2 ? 0.95F : 1.55F)) * scaleEase;

        // 阶段 1：贴地赤焰焦痕
        VertexConsumer ground = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
        drawConforming(level, ps, ground, ex, ey, ez, span * 0.72F, (int) (155 * alphaMul), deepRed, 1.0F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

        // 阶段 2：体素火凤法相本体
        ps.pushPose();
        ps.translate(0.0F, tier >= 2 ? 4.5F : 1.2F, 0.0F);
        ps.last().pose().rotateY(yawRad);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.PHOENIX_AVATAR, ps, buf,
                Math.max(1.0F, span * 0.18F), flameRed, deepRed, goldTip, alphaMul * 0.95F, age);
        ps.popPose();

        // 阶段 3：双层上扬展翅像素火翼
        ps.last().pose().rotateY(yawRad);
        float flap = 0.22F * Mth.sin(age * 0.34F);
        float wingBaseY = tier >= 2 ? 5.0F : 1.1F;

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1.0F : 1.0F;
            ps.pushPose();
            ps.translate(side * 0.65F, wingBaseY, 0.0F);
            ps.last().pose().rotateY(side * 0.34F).rotateZ(side * (0.58F + flap));
            ArtGeometryHelper.drawCurvedSlashArc3D(veil, ps.last(), span, Math.max(1.8F, span * 0.32F), 114.0F, lowLod ? 10 : 14, 0.44F, deepRed, flameRed, (int) (175 * alphaMul), -age * 0.12F);
            ps.popPose();
        }

        VertexConsumer flame = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxFlamePillar()));
        int layers = lowLod ? 2 : 3;
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1.0F : 1.0F;
            for (int lv = 0; lv < layers; lv++) {
                float sc = 1.0F - lv * 0.16F;
                ps.pushPose();
                ps.translate(side * 0.65F, wingBaseY + lv * 0.45F, lv * -0.75F);
                ps.last().pose().rotateY(side * (0.34F + lv * 0.08F)).rotateZ(side * (0.58F - lv * 0.14F + flap));
                ArtGeometryHelper.drawCurvedSlashArc3D(flame, ps.last(), span * sc, Math.max(1.4F, span * 0.24F) * sc, 116.0F, lowLod ? 10 : 14, 0.40F, flameRed, lv == 0 ? goldTip : accent, (int) ((220 - lv * 28) * alphaMul), -age * (0.18F + lv * 0.04F));
                ps.popPose();
            }
        }

        VertexConsumer tail = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        float tailLen = span * 1.45F;
        float sway = 0.65F * Mth.sin(age * 0.26F);
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1.0F : 1.0F;
            ArtGeometryHelper.drawParabolicRibbon3D(tail, ps.last(),
                    side * 0.4F, wingBaseY, -0.5F,
                    side * (1.2F + sway * 0.6F), wingBaseY - 0.5F + side * sway * 0.4F, -tailLen,
                    0.9F + s * 0.25F, Math.max(0.35F, span * 0.06F), lowLod ? 10 : 16,
                    s == 0 ? flameRed : goldTip, (int) (200 * alphaMul), -age * 0.20F + s * 0.3F);
        }

        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
        ps.pushPose();
        ps.translate(0.0F, wingBaseY + 0.4F, span * 0.12F);
        ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), Math.max(1.8F, span * 0.28F), 0.0F, lowLod ? 10 : 14, goldTip, flameRed, (int) (175 * alphaMul));
        ps.popPose();
    }

    // 12. COLOSSAL_JADE_PILLAR（化龙 40m 通天翠玉体素巨柱 / 囚天指 / 山河宝印）
    private static void renderColossalJadePillar(PoseStack ps, MultiBufferSource buf,
                                                 ClientLevel level, double ex, double ey, double ez,
                                                 String kind, float radius, float length,
                                                 int primary, int secondary, int accent,
                                                 float alphaMul, float progress, float age, int tier, boolean lowLod) {
        float r = Math.max(tier >= 2 ? 12.0F : 3.2F, radius);
        float skyY = Math.max(tier >= 2 ? 38.0F : 10.0F, length);
        float dropP = progress < 0.32F ? 0.0F : (progress < 0.44F ? (progress - 0.32F) / 0.12F : 1.0F);
        float pillarY = Mth.lerp(dropP * dropP, skyY, 0.0F);
        boolean isSeal = "douzhan_seal".equals(kind);
        float waveP = Mth.clamp((progress - 0.42F) / 0.58F, 0.0F, 1.0F);
        int jadeDeep = 0x1B5E4E;
        int jadeBright = 0x4ED4A4;
        float colH = Math.max(8.0F, skyY * 0.96F);

        // 阶段 1：贴地古玉阵纹（极坐标无缝条带）& 高空整盘古阵 & 柱底璀璨翠玉光印
        VertexConsumer groundBand = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, groundBand, ex, ey, ez, r * (0.85F + waveP * 0.65F), (int) (210 * alphaMul), isSeal ? primary : jadeBright, 1.0F, -age * 0.03F, TerrainConformMesh.UvMode.POLAR_RING, 0.65F);

        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayRing()));
        ps.pushPose();
        ps.translate(0.0F, skyY, 0.0F);
        ps.last().pose().rotateY(age * 0.025F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), r * 1.15F, 0.0F, isSeal ? primary : jadeBright, (int) (200 * alphaMul));
        ps.popPose();

        // 柱底翠玉像素光印（仰拍首帧彻底消除底面暗感）
        VertexConsumer baseSeal = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxBaguaCore()));
        ps.pushPose();
        ps.translate(0.0F, pillarY - 0.06F, 0.0F);
        ps.last().pose().rotateY(-age * 0.04F);
        ArtGeometryHelper.drawFlatDisc(baseSeal, ps.last(), r * 0.36F, 0.0F, isSeal ? accent : 0x8BF0D0, (int) (235 * alphaMul));
        ps.popPose();

        // 阶段 2：体素巨柱 / 宝印法相本体
        ps.pushPose();
        ps.translate(0.0F, pillarY, 0.0F);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.JADE_PILLAR_SEAL, ps, buf,
                Math.max(1.2F, r * (isSeal ? 0.38F : 0.28F)), isSeal ? primary : jadeBright, jadeDeep, accent, alphaMul * 0.96F, age);
        ps.popPose();

        // 阶段 3：贴地焦裂暗墨底衬
        if (dropP >= 0.85F) {
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
            drawConforming(level, ps, veil, ex, ey, ez, r * (0.95F + waveP * 0.55F), (int) (175 * alphaMul), isSeal ? secondary : jadeDeep, 1.0F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
        }

        // 阶段 4：通天柱体 + 祥云螺旋带 + 冲击波
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        ps.pushPose();
        ps.translate(0.0F, pillarY, 0.0F);
        ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), r * 0.32F, r * 0.26F, colH, lowLod ? 10 : 16, age * 0.04F, -age * 0.16F, 2.0F, 3.0F, isSeal ? primary : jadeBright, (int) (165 * alphaMul));
        for (int i = 0; i < (lowLod ? 1 : 3); i++) {
            ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), r * 0.42F, r * 0.58F, colH, 1.8F, age * 0.12F + i * (Mth.TWO_PI / 3.0F), Math.max(0.32F, r * 0.06F), lowLod ? 14 : 22, jadeBright, accent, (int) (195 * alphaMul), -age * 0.14F);
        }
        ps.popPose();
        if (dropP >= 0.85F) {
            ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), r * (0.58F + waveP * 0.72F), r * (0.75F + waveP * 0.85F), Math.max(3.0F, r * 0.32F) * (1.0F - waveP * 0.45F), lowLod ? 12 : 20, age * 0.04F, -age * 0.16F, 2.0F, 1.0F, isSeal ? primary : jadeBright, (int) (135 * alphaMul));
        }

        if (!isSeal && !lowLod) {
            VertexConsumer sigil = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxSigilTalisman()));
            float sr = r * 0.56F;
            float sh = Math.max(3.6F, colH * 0.22F);
            for (int i = 0; i < 4; i++) {
                float ang = age * 0.03F + i * Mth.HALF_PI;
                ps.pushPose();
                ps.translate(Mth.cos(ang) * sr, pillarY + colH * 0.25F, Mth.sin(ang) * sr);
                ps.last().pose().rotateY(-ang + Mth.HALF_PI);
                Matrix4f m = ps.last().pose();
                int ar = ArtGeometryHelper.r(accent), ag = ArtGeometryHelper.g(accent), ab = ArtGeometryHelper.b(accent);
                ArtGeometryHelper.vtx(sigil, m, -sh * 0.25F, 0.0F, 0.0F, 0.0F, 1.0F, ar, ag, ab, (int) (200 * alphaMul));
                ArtGeometryHelper.vtx(sigil, m, sh * 0.25F, 0.0F, 0.0F, 1.0F, 1.0F, ar, ag, ab, (int) (200 * alphaMul));
                ArtGeometryHelper.vtx(sigil, m, sh * 0.25F, sh, 0.0F, 1.0F, 0.0F, ar, ag, ab, (int) (200 * alphaMul));
                ArtGeometryHelper.vtx(sigil, m, -sh * 0.25F, sh, 0.0F, 0.0F, 0.0F, ar, ag, ab, (int) (200 * alphaMul));
                ps.popPose();
            }
        }
    }

    // 13. TRIBULATION_STORM_DOME（九霄神雷：高空 48m 双层像素劫云巨涡 + 贴地预警雷阵）
    private static void renderTribulationStormDome(PoseStack ps, MultiBufferSource buf,
                                                   ClientLevel level, double ex, double ey, double ez,
                                                   float radius, float height,
                                                   int primary, int secondary, int accent,
                                                   float alphaMul, float age, int seed, boolean lowLod) {
        float skyY = Math.max(46.0F, height * 0.85F);
        float r = Math.max(26.0F, radius * 1.15F);
        int lon = lowLod ? 14 : 24;
        int lat = lowLod ? 4 : 6;
        int outerDark = 0x24113D;
        int innerDark = 0x4B2278;

        // 阶段 1：地面焦雷与雷阵
        VertexConsumer groundVeil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
        drawConforming(level, ps, groundVeil, ex, ey, ez, r * 0.88F, (int) (165 * alphaMul), outerDark, 1.5F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

        VertexConsumer groundArr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, groundArr, ex, ey, ez, r * 0.85F, (int) (195 * alphaMul), primary, 1.0F, -age * 0.025F, TerrainConformMesh.UvMode.POLAR_RING, 0.72F);

        // 阶段 2：高空双层反向慢旋像素劫云穹顶
        ps.pushPose();
        ps.translate(0.0F, skyY, 0.0F);
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), r, 10.5F, lon, lat, -0.05F, Mth.HALF_PI * 0.92F, age * 0.008F, age * 0.005F, 2.4F, 1.6F, outerDark, outerDark, (int) (215 * alphaMul));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), r * 0.80F, 7.5F, lon, lat, 0.02F, Mth.HALF_PI * 0.95F, -age * 0.012F, age * 0.007F, 2.8F, 1.8F, innerDark, primary, (int) (165 * alphaMul));
        ps.popPose();

        // 阶段 3：高空雷劫法印
        ps.pushPose();
        ps.translate(0.0F, skyY - 1.5F, 0.0F);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.THUNDER_EDICT_SEAL, ps, buf, 4.2F, primary, outerDark, accent, alphaMul * 0.92F, age);
        ps.popPose();

        // 阶段 4：穹心古雷阵纹 + 雷眼 + 云腹电蛇
        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayRing()));
        ps.pushPose();
        ps.translate(0.0F, skyY - 0.5F, 0.0F);
        ps.last().pose().rotateY(-age * 0.02F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), r * 0.48F, 0.0F, primary, (int) (180 * alphaMul));
        ps.popPose();

        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
        ps.pushPose();
        ps.translate(0.0F, skyY - 0.8F, 0.0F);
        ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), r * 0.30F, 0.0F, lowLod ? 10 : 16, accent, primary, (int) (165 * alphaMul));
        ps.popPose();

        if (!lowLod) {
            int arcSeed = seed + ((int) (age / 6.0F)) * 3571;
            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            ps.pushPose();
            ps.translate(0.0F, skyY + 1.0F, 0.0F);
            for (int i = 0; i < 6; i++) {
                float a0 = arcSeed * 0.13F + i * 1.047F;
                float a1 = a0 + 1.15F;
                float r0 = r * (0.28F + 0.18F * (i & 1));
                float r1 = r * (0.56F + 0.18F * ((i + 1) & 1));
                ArtGeometryHelper.drawFractalLightning3D(core, ps.last(),
                        Mth.cos(a0) * r0, 0.5F, Mth.sin(a0) * r0,
                        Mth.cos(a1) * r1, 1.5F, Mth.sin(a1) * r1,
                        3, 1.8F, 0.24F, arcSeed + i * 97, 1, innerDark, primary, accent, (int) (195 * alphaMul));
            }
            ps.popPose();
        }
    }

    // 14A. STAR_RIVER_SANCTUARY 穹顶态（高空 44m 像素星门 + 贴地星砂光阵）
    private static void renderStarRiverDome(PoseStack ps, MultiBufferSource buf,
                                            ClientLevel level, double ex, double ey, double ez,
                                            Quaternionf camRot, float radius, float length,
                                            int primary, int secondary, int accent,
                                            float alphaMul, float age, int tier, boolean lowLod) {
        float skyY = tier >= 3 ? Math.max(40.0F, length * 0.88F) : Math.max(12.0F, length * 0.85F);
        float r = Math.max(tier >= 3 ? 26.0F : 9.0F, radius * 1.05F);
        int lon = lowLod ? 14 : 24;
        int lat = lowLod ? 4 : 7;

        VertexConsumer groundStar = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainStar()));
        drawConforming(level, ps, groundStar, ex, ey, ez, r * 0.92F, (int) (185 * alphaMul), 0x0D1938, 1.2F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
        VertexConsumer groundArr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, groundArr, ex, ey, ez, r * 0.88F, (int) (200 * alphaMul), primary, 1.0F, age * 0.02F, TerrainConformMesh.UvMode.POLAR_RING, 0.72F);

        ps.pushPose();
        ps.translate(0.0F, skyY, 0.0F);
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), r, Math.max(6.0F, r * 0.35F), lon, lat, -0.02F, Mth.HALF_PI * 0.94F, age * 0.005F, 0.0F, 2.2F, 1.5F, 0x0D1938, 0x0D1938, (int) (210 * alphaMul));

        VertexConsumer neb = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxSkyStarfield()));
        ArtGeometryHelper.drawDomeShell(neb, ps.last(), r * 0.98F, Math.max(5.8F, r * 0.33F), lon, lat, 0.02F, Mth.HALF_PI * 0.96F, -age * 0.011F, age * 0.004F, 2.6F, 1.8F, primary, accent, (int) (240 * alphaMul));

        VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
        float orbitR = r * 0.72F;
        float baseAng = age * 0.022F;
        float cosB = Mth.cos(baseAng), sinB = Mth.sin(baseAng);
        int count = lowLod ? 6 : 12;
        RenderTrigCache.UnitCircle sc = count == 12 ? CIRCLE_12 : CIRCLE_6;
        float starSz = tier >= 3 ? 3.2F : 1.5F;
        for (int i = 0; i < count; i++) {
            float c = sc.cos[i] * cosB - sc.sin[i] * sinB;
            float s = sc.sin[i] * cosB + sc.cos[i] * sinB;
            float twinkle = 0.65F + 0.35F * Mth.sin(age * 0.16F + i * 1.1F);
            ps.pushPose();
            ps.translate(c * orbitR, 0.45F + 0.85F * Mth.sin(age * 0.08F + i), s * orbitR);
            ps.last().pose().rotate(camRot);
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), starSz * 1.6F * twinkle, starSz * 1.6F * twinkle, primary, (int) (160 * alphaMul));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), starSz * 0.7F * twinkle, starSz * 0.7F * twinkle, accent, (int) (235 * alphaMul));
            ps.popPose();
        }
        ps.popPose();
    }

    // 14B. STAR_RIVER_SANCTUARY 落剑子态（巨型体素星剑贯空倾泻）
    private static void renderFallingStarSword(PoseStack ps, MultiBufferSource buf,
                                               ClientLevel level, double ex, double ey, double ez,
                                               float radius, float length, float yawRad,
                                               int primary, int secondary, int accent,
                                               float alphaMul, float progress, float age, int seed, boolean lowLod) {
        float dropP = progress < 0.16F ? 0.0F : (progress < 0.42F ? (progress - 0.16F) / 0.26F : 1.0F);
        float y = Mth.lerp(dropP * dropP, Math.max(36.0F, length), 0.2F);
        float tilt = ((seed & 0xF) - 8) * 0.015F;
        int starBlue = 0xA8D4FF;

        ps.pushPose();
        ps.translate(0.0F, y, 0.0F);
        ps.last().pose().rotateY(yawRad).rotateZ(tilt);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.GIANT_SWORD, ps, buf, 2.2F, starBlue, secondary, 0xFFFFFF, alphaMul * 0.96F, age);
        ps.popPose();

        // 8~14m 双交叉银蓝星河流星光尾（尾端渐隐归 0）
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        ps.pushPose();
        ps.translate(0.0F, y + 1.0F, 0.0F);
        ps.last().pose().rotateY(yawRad).rotateZ(tilt);
        float trailLen = 10.5F + (seed & 3) * 1.1F;
        float tw = 0.58F;
        float vs = ArtGeometryHelper.frac(-age * 0.24F);
        Matrix4f tm = ps.last().pose();
        int sr = ArtGeometryHelper.r(starBlue), sg = ArtGeometryHelper.g(starBlue), sb = ArtGeometryHelper.b(starBlue);
        int aHead = (int) (225 * alphaMul);
        ArtGeometryHelper.vtx(rib, tm, -tw, 0.0F, 0.0F, 0.0F, vs, 255, 255, 255, aHead);
        ArtGeometryHelper.vtx(rib, tm, tw, 0.0F, 0.0F, 1.0F, vs, 255, 255, 255, aHead);
        ArtGeometryHelper.vtx(rib, tm, tw * 0.15F, trailLen, 0.0F, 1.0F, vs + 2.2F, sr, sg, sb, 0);
        ArtGeometryHelper.vtx(rib, tm, -tw * 0.15F, trailLen, 0.0F, 0.0F, vs + 2.2F, sr, sg, sb, 0);
        ArtGeometryHelper.vtx(rib, tm, 0.0F, 0.0F, -tw, 0.0F, vs, 255, 255, 255, aHead);
        ArtGeometryHelper.vtx(rib, tm, 0.0F, 0.0F, tw, 1.0F, vs, 255, 255, 255, aHead);
        ArtGeometryHelper.vtx(rib, tm, 0.0F, trailLen, tw * 0.15F, 1.0F, vs + 2.2F, sr, sg, sb, 0);
        ArtGeometryHelper.vtx(rib, tm, 0.0F, trailLen, -tw * 0.15F, 0.0F, vs + 2.2F, sr, sg, sb, 0);
        ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), 0.42F, 0.06F, trailLen * 0.92F, lowLod ? 6 : 8, age * 0.08F, -age * 0.28F, 1.0F, 3.0F, starBlue, (int) (145 * alphaMul));
        ps.popPose();

        if (dropP >= 0.85F) {
            float waveP = Mth.clamp((progress - 0.40F) / 0.60F, 0.0F, 1.0F);
            drawConforming(level, ps, rib, ex, ey, ez, radius * (0.35F + 1.05F * waveP), (int) (225 * alphaMul), starBlue, 1.0F, age * 0.06F, TerrainConformMesh.UvMode.POLAR_RING, 0.66F);
            VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
            ArtGeometryHelper.drawFeatheredDisc(aura, ps.last(), Math.max(2.6F, radius * 0.95F), 0.14F, lowLod ? 10 : 16, 0xFFFFFF, starBlue, (int) (195 * alphaMul * (1.0F - waveP * 0.55F)));
            ArtGeometryHelper.drawFeatheredRing(aura, ps.last(), Math.max(1.8F, radius * (0.35F + 0.9F * waveP)), 0.42F, 0.18F, lowLod ? 12 : 18, starBlue, 0xFFFFFF, (int) (210 * alphaMul * (1.0F - waveP * 0.5F)), age * 0.08F);
        }
    }

    // 15. CANGHAI_TIDAL_CURTAIN（沧海覆天：28m 高 × 52m 宽像素海啸巨浪墙 + 贴地潮涌）
    private static void renderCanghaiTidalCurtain(PoseStack ps, MultiBufferSource buf,
                                                  ClientLevel level, double ex, double ey, double ez,
                                                  float radius, float height, float yawRad,
                                                  int primary, int secondary, int accent,
                                                  float alphaMul, float progress, float scaleEase, float age, int tier, boolean lowLod) {
        boolean massive = tier >= 3 || radius >= 18.0F;
        float w = Math.max(massive ? 50.0F : 12.0F, radius * 2.0F);
        float h = Math.max(massive ? 26.0F : 6.8F, height) * scaleEase;
        int ws = lowLod ? 14 : 24;
        int hs = lowLod ? 6 : 12;
        float curlDepth = massive ? 9.5F : 3.2F;

        // 阶段 1：贴地蔓延潮涌水幕
        VertexConsumer groundWater = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxWaterWave()));
        drawConforming(level, ps, groundWater, ex, ey, ez, Math.min(34.0F, w * 0.60F), (int) (185 * alphaMul), 0x0B3A54, 1.8F, -age * 0.08F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

        ps.last().pose().rotateY(yawRad);
        // 阶段 2：多峰锯齿前卷深海像素海啸墙 + 碧涛焦散 + 浪脚水雾
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxWaterWave()));
        ArtGeometryHelper.drawDynamicTidalSurface3D(veil, ps.last(), w, h, curlDepth, ws, hs, age, -age * 0.09F, 0x0B3A54, 0x3CCAC4, (int) (238 * alphaMul));

        ps.pushPose();
        ps.translate(0.0F, 0.12F, massive ? 0.95F : 0.30F);
        VertexConsumer caustic = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxWaterWave()));
        ArtGeometryHelper.drawDynamicTidalSurface3D(caustic, ps.last(), w * 0.96F, h * 0.96F, curlDepth - 0.25F, ws, hs, age + 1.2F, -age * 0.14F, 0x3CCAC4, accent, (int) (200 * alphaMul));
        // 加厚锯齿像素玉白浪沫冠
        ArtGeometryHelper.drawTidalCrestFoam3D(caustic, ps.last(), w, h, curlDepth, ws, age, -age * 0.18F, massive ? 2.65F : 0.78F, 0x3CCAC4, 0xFFECFFFD, (int) (240 * alphaMul));
        ps.popPose();

        // 浪脚奔涌水雾带
        VertexConsumer footFog = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        ArtGeometryHelper.drawTidalCrestFoam3D(footFog, ps.last(), w * 0.92F, massive ? 6.5F : 2.1F, massive ? 4.2F : 1.4F, ws, age + 0.6F, -age * 0.22F, massive ? 2.2F : 0.65F, 0x1D788A, 0xFFE6FFFF, (int) (175 * alphaMul));
    }

    // 16. TWELVE_PETAL_JADE_LOTUS（青莲净世：半径 24m × 高 28m 体素十二品巨莲 + 百米玉光柱）
    private static void renderTwelvePetalJadeLotus(PoseStack ps, MultiBufferSource buf,
                                                   ClientLevel level, double ex, double ey, double ez,
                                                   float radius, float height,
                                                   int primary, int secondary, int accent,
                                                   float alphaMul, float progress, float age, int tier, boolean lowLod) {
        boolean massive = tier >= 3 || radius >= 16.0F;
        float r = Math.max(massive ? 22.0F : 4.2F, radius);
        float lotusH = Math.max(massive ? 26.0F : 5.0F, height * 0.92F);
        float open = progress < 0.22F ? ArtGeometryHelper.smoothstep(0.0F, 0.22F, progress)
                : (progress > 0.78F ? 1.0F - 0.32F * ((progress - 0.78F) / 0.22F) : 1.0F);

        // 阶段 1：逐格贴地蔓延青莲生机地阵
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainLotus()));
        drawConforming(level, ps, veil, ex, ey, ez, r * 1.06F, (int) (175 * alphaMul), 0x1E6B5C, 1.2F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

        // 阶段 2：体素十二品巨莲法相
        ps.pushPose();
        ps.last().pose().rotateY(-age * 0.008F);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.TWELVE_LOTUS_THRONE, ps, buf,
                Math.max(1.1F, r * 0.18F) * (0.45F + 0.55F * open), 0x6BD8B8, 0x1E6B5C, accent, alphaMul * 0.96F, age);
        ps.popPose();

        // 阶段 3：柔化外层程序莲瓣（120 / 90），清透凸显体素十二品玉莲主体
        VertexConsumer petalVeil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainLotus()));
        ps.pushPose();
        ps.last().pose().rotateY(age * 0.010F);
        ArtGeometryHelper.drawCurvedLotusCrown3D(petalVeil, ps.last(), lowLod ? 8 : 12, r * 0.92F, lotusH * 0.78F, open, 0x1E6B5C, 0x6BD8B8, (int) (120 * alphaMul));
        ps.popPose();

        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, arr, ex, ey, ez, r, (int) (210 * alphaMul), 0x6BD8B8, 1.0F, age * 0.015F, TerrainConformMesh.UvMode.POLAR_RING, 0.72F);

        VertexConsumer petalGlow = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxTerrainLotus()));
        ps.pushPose();
        ps.last().pose().rotateY(age * 0.010F);
        ArtGeometryHelper.drawCurvedLotusCrown3D(petalGlow, ps.last(), lowLod ? 8 : 12, r * 0.92F, lotusH * 0.78F, open, 0x6BD8B8, accent, (int) (90 * alphaMul));
        ps.popPose();

        // 阶段 4：百米通天玉光柱与上升净气带
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        float beamH = massive ? 105.0F : 12.0F;
        ArtGeometryHelper.drawScrollingCylinder(rib, ps.last(), r * 0.16F, r * 0.28F, beamH, lowLod ? 10 : 16, age * 0.02F, -age * 0.09F, 2.0F, massive ? 8.0F : 2.0F, accent, (int) (120 * alphaMul));
        if (!lowLod) {
            for (int i = 0; i < 4; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), r * 0.28F, r * 0.68F, Math.min(beamH, lotusH * 1.4F), 1.35F, age * 0.04F + i * Mth.HALF_PI, Math.max(0.24F, r * 0.03F), 18, 0x6BD8B8, accent, (int) (145 * alphaMul), -age * 0.12F);
            }
        }
    }

    // 17. STASIS_CHRONO_SPHERE（定仙术 · 高耸体素浑天星环 + 时空凝滞穹界）
    private static void renderStasisChronoSphere(PoseStack ps, MultiBufferSource buf,
                                                 ClientLevel level, double ex, double ey, double ez,
                                                 float radius, int primary, int secondary, int accent,
                                                 float alphaMul, float progress, float age, int tier, boolean lowLod) {
        float r = Math.max(2.2F, Math.min(tier >= 3 ? 28.0F : 12.0F, radius * 0.85F));
        float lock = progress < 0.08F ? (progress / 0.08F) : 1.0F;
        float ringScale = Mth.lerp(lock, 1.35F, 1.0F);
        float sphereR = Math.min(r, 15.0F) * ringScale;
        int lon = lowLod ? 14 : 24;
        int lat = lowLod ? 5 : 8;

        VertexConsumer groundBand = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, groundBand, ex, ey, ez, r * ringScale, (int) (205 * alphaMul), primary, 1.0F, 0.0F, TerrainConformMesh.UvMode.POLAR_RING, 0.70F);
        // 上下凝滞星环增强远景结界可读性
        VertexConsumer ground = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayRing()));
        ps.pushPose();
        ps.translate(0.0F, sphereR * 0.85F, 0.0F);
        ArtGeometryHelper.drawFlatDisc(ground, ps.last(), sphereR * 0.78F, 0.0F, accent, (int) (195 * alphaMul));
        ps.popPose();

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        ArtGeometryHelper.drawDomeShell(veil, ps.last(), sphereR, sphereR, lon, lat, -Mth.HALF_PI * 0.88F, Mth.HALF_PI * 0.88F, 0.0F, 0.0F, 1.5F, 1.5F, 0x172B47, 0x172B47, (int) (118 * alphaMul));

        ps.pushPose();
        ps.translate(0.0F, tier >= 3 ? 4.5F : 0.6F, 0.0F);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.ARMILLARY_RINGS, ps, buf,
                Math.max(1.0F, sphereR * 0.34F), primary, 0x172B47, accent, alphaMul * 0.94F, age * 0.1F);
        ps.popPose();

        // 银白像素经纬封锁格线 + 三环浑天仪
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawOrbitalArmillary3D(core, ps, sphereR * 0.92F, 0.12F, 0.0F, lowLod ? 16 : 28, primary, accent, 0xFFFFFF, (int) (215 * alphaMul));
        if (!lowLod) {
            Matrix4f m = ps.last().pose();
            int ca = (int) (175 * alphaMul);
            for (int i = 0; i < 6; i++) {
                float ang = i * (Mth.PI / 3.0F);
                float cx = Mth.cos(ang), cz = Mth.sin(ang);
                for (int s = 0; s < 10; s++) {
                    float a0 = -Mth.HALF_PI * 0.82F + (Mth.PI * 0.82F) * (s / 10.0F);
                    float a1 = -Mth.HALF_PI * 0.82F + (Mth.PI * 0.82F) * ((s + 1) / 10.0F);
                    float r0 = Mth.cos(a0) * sphereR, r1 = Mth.cos(a1) * sphereR;
                    ArtGeometryHelper.drawCoreBeamSegment(core, m,
                            cx * r0, Mth.sin(a0) * sphereR, cz * r0,
                            cx * r1, Mth.sin(a1) * sphereR, cz * r1,
                            0.075F, 0.075F, 228, 244, 255, ca);
                }
            }
        }
    }

    // 18. ARMILLARY_TIME_REVERSAL（溯时归元 · 宏阔体素三环浑天星轨仪）
    private static void renderArmillaryTimeReversal(PoseStack ps, MultiBufferSource buf,
                                                    ClientLevel level, double ex, double ey, double ez,
                                                    float radius, int primary, int secondary, int accent,
                                                    float alphaMul, float progress, float scaleEase, float age, int tier, boolean lowLod) {
        float r = Math.max(tier >= 3 ? 16.0F : 2.8F, radius) * scaleEase;
        if (progress > 0.74F) {
            float shrink = (progress - 0.74F) / 0.26F;
            r *= (1.0F - 0.38F * shrink);
        }
        int antiqueGold = 0xF2C96B;
        int cyanRing = 0x58B8AE;
        int champagne = 0xFFF6D6;

        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainStar()));
        drawConforming(level, ps, veil, ex, ey, ez, r * 0.96F, (int) (135 * alphaMul), 0x3D2E14, 1.0F, -age * 0.02F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        drawConforming(level, ps, arr, ex, ey, ez, r * 0.92F, (int) (210 * alphaMul), antiqueGold, 1.0F, -age * 0.055F, TerrainConformMesh.UvMode.POLAR_RING, 0.68F);

        ps.pushPose();
        ps.translate(0.0F, tier >= 3 ? 7.5F : 1.8F, 0.0F);
        VoxelAvatarRenderer.render(VoxelAvatarRenderer.ARMILLARY_RINGS, ps, buf,
                Math.max(1.0F, r * 0.32F), antiqueGold, 0x3D2E14, champagne, alphaMul * 0.94F, age);
        ps.popPose();

        ps.pushPose();
        ps.translate(0.0F, tier >= 3 ? 7.5F : 1.8F, 0.0F);
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawOrbitalArmillary3D(core, ps, r * 0.68F, Math.max(0.06F, r * 0.012F), age, lowLod ? 18 : 32, antiqueGold, cyanRing, champagne, (int) (220 * alphaMul));
        ps.popPose();

        if (!lowLod) {
            VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
            for (int i = 0; i < 4; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), r * 0.84F, r * 0.22F, Math.max(4.0F, r * 0.65F), -1.2F, -age * 0.08F + i * Mth.HALF_PI, Math.max(0.16F, r * 0.02F), 16, cyanRing, champagne, (int) (160 * alphaMul), age * 0.14F);
            }
        }
    }

    // 19. CAUSAL_RIFT_SEVER（断因斩果：36m 贴地空间斩痕 + 28m 双侧体素虚空裂门）
    private static void renderCausalRiftSever(PoseStack ps, MultiBufferSource buf,
                                              ClientLevel level, double ex, double ey, double ez,
                                              ArtEffectEntity entity, String kind, float radius, float length, float yawRad,
                                              int primary, int secondary, int accent,
                                              float alphaMul, float progress, float age, int tier, boolean lowLod) {
        if ("taixu_mirror".equals(kind)) {
            ps.last().pose().rotateY(yawRad);
            ps.translate(0.0F, 2.2F, 0.0F);
            float mr = Math.max(2.0F, radius * 0.72F);
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyRift()));
            ArtGeometryHelper.drawFeatheredDisc(veil, ps.last(), mr, 0.0F, lowLod ? 8 : 16, primary, secondary, (int) (145 * alphaMul));
            VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayRing()));
            ArtGeometryHelper.drawFlatDisc(arr, ps.last(), mr * 1.05F, 0.02F, accent, (int) (215 * alphaMul));
            return;
        }
        Vec3 delta = entity.getTargetPos().subtract(entity.position());
        float dx = (float) delta.x, dy = (float) delta.y, dz = (float) delta.z;
        float distSq = dx * dx + dy * dy + dz * dz;
        int abyssPurple = 0x120A24;
        boolean massive = tier >= 3 || radius >= 14.0F;
        float riftH = massive ? 28.0F : 4.2F;
        float riftW = massive ? 4.8F : 0.75F;

        // 沿斩线逐格贴地铺设细长连贯的像素空间焦裂斩痕（废除平铺圆盘矩阵）
        if (level != null) {
            VertexConsumer groundSlash = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyRift()));
            double x0 = ex, y0 = ey, z0 = ez;
            double x1, y1, z1;
            if (distSq > 0.25F) {
                x1 = ex + dx;
                y1 = ey + dy;
                z1 = ez + dz;
            } else {
                float dirLen = massive ? 18.0F : Math.max(4.5F, radius * 0.95F);
                float fx = Mth.sin(-yawRad), fz = Mth.cos(-yawRad);
                x0 = ex - fx * dirLen;
                z0 = ez - fz * dirLen;
                x1 = ex + fx * dirLen;
                z1 = ez + fz * dirLen;
                y1 = ey;
            }
            TerrainConformMesh.renderConformingLineStrip(level, ps, groundSlash,
                    x0, y0, z0, x1, y1, z1,
                    massive ? 1.85F : 0.75F, packArgb((int) (225 * alphaMul), abyssPurple), -age * 0.08F);
        }

        if ("duanyin_line".equals(kind)) {
            float nodeT = Mth.clamp(progress * 1.25F, 0.0F, 1.0F);
            float nx = distSq > 0.04F ? dx * nodeT : 0.0F;
            float ny = distSq > 0.04F ? dy * nodeT : 1.0F;
            float nz = distSq > 0.04F ? dz * nodeT : 0.0F;

            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyRift()));
            ps.pushPose();
            ps.translate(nx, ny + riftH * 0.45F, nz);
            ps.last().pose().rotateY(yawRad);
            ArtGeometryHelper.drawSpatialRiftAbyss3D(veil, ps.last(), riftH, riftW, lowLod ? 8 : 14, abyssPurple, (int) (240 * alphaMul));
            ps.popPose();

            VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
            if (distSq > 0.04F) {
                ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.0F, 0.0F, dx, dy, dz,
                        massive ? 0.16F : 0.05F, massive ? 0.16F : 0.05F,
                        ArtGeometryHelper.r(accent), ArtGeometryHelper.g(accent), ArtGeometryHelper.b(accent), (int) (240 * alphaMul));
            }
            ps.pushPose();
            ps.translate(nx, ny + riftH * 0.45F, nz);
            ps.last().pose().rotateY(yawRad);
            ArtGeometryHelper.drawSpatialRiftRim3D(core, ps.last(), riftH, riftW, lowLod ? 8 : 14, accent, (int) (230 * alphaMul));
            ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, -riftH * 0.65F, 0.0F, 0.0F, riftH * 0.65F, 0.0F, massive ? 0.22F : 0.06F, 0.04F, 235, 245, 255, (int) (230 * alphaMul));
            ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), -riftW * 3.8F, 0.0F, 0.0F, riftW * 3.8F, 0.0F, 0.0F, massive ? 0.16F : 0.05F, 0.03F, 210, 235, 255, (int) (205 * alphaMul));
            ps.popPose();
            return;
        }

        // 双侧体素虚空裂门（suodi_rift）
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyRift()));
        ps.pushPose();
        ps.translate(0.0F, riftH * 0.45F, 0.0F);
        ps.last().pose().rotateY(yawRad);
        ArtGeometryHelper.drawSpatialRiftAbyss3D(veil, ps.last(), riftH, riftW, lowLod ? 8 : 14, abyssPurple, (int) (240 * alphaMul));
        ps.popPose();
        if (distSq > 0.25F) {
            ps.pushPose();
            ps.translate(dx, dy + riftH * 0.45F, dz);
            ps.last().pose().rotateY(yawRad);
            ArtGeometryHelper.drawSpatialRiftAbyss3D(veil, ps.last(), riftH * 0.90F, riftW * 0.90F, lowLod ? 8 : 12, abyssPurple, (int) (230 * alphaMul));
            ps.popPose();
        }

        VertexConsumer starVeil = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxSkyStarfield()));
        ps.pushPose();
        ps.translate(0.0F, riftH * 0.45F, 0.04F);
        ps.last().pose().rotateY(yawRad);
        ArtGeometryHelper.drawSpatialRiftAbyss3D(starVeil, ps.last(), riftH * 0.95F, riftW * 0.78F, lowLod ? 8 : 12, primary, (int) (160 * alphaMul));
        ps.popPose();
        if (distSq > 0.25F) {
            ps.pushPose();
            ps.translate(dx, dy + riftH * 0.45F, dz + 0.04F);
            ps.last().pose().rotateY(yawRad);
            ArtGeometryHelper.drawSpatialRiftAbyss3D(starVeil, ps.last(), riftH * 0.85F, riftW * 0.72F, lowLod ? 8 : 10, primary, (int) (150 * alphaMul));
            ps.popPose();
            VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
            ArtGeometryHelper.drawParabolicRibbon3D(rib, ps.last(), 0.0F, 1.5F, 0.0F, dx, dy + 1.5F, dz,
                    0.55F, massive ? 0.55F : 0.20F, lowLod ? 6 : 12, primary, (int) (165 * alphaMul), -age * 0.20F);
        }

        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ps.pushPose();
        ps.translate(0.0F, riftH * 0.45F, 0.0F);
        ps.last().pose().rotateY(yawRad);
        ArtGeometryHelper.drawSpatialRiftRim3D(core, ps.last(), riftH, riftW, lowLod ? 8 : 14, accent, (int) (225 * alphaMul));
        ps.popPose();
        if (distSq > 0.25F) {
            ps.pushPose();
            ps.translate(dx, dy + riftH * 0.45F, dz);
            ps.last().pose().rotateY(yawRad);
            ArtGeometryHelper.drawSpatialRiftRim3D(core, ps.last(), riftH * 0.90F, riftW * 0.90F, lowLod ? 8 : 12, accent, (int) (210 * alphaMul));
            ps.popPose();
        }
    }

    // 20. SOLAR_INK_VINE_REALM（金乌大日 / 太古青藤柱 / 水墨画卷 / 虚神缚魂链）
    private static void renderSolarInkVineRealm(PoseStack ps, MultiBufferSource buf,
                                                ClientLevel level, double ex, double ey, double ez,
                                                ArtEffectEntity entity, Quaternionf camRot, String kind,
                                                float radius, float length,
                                                int primary, int secondary, int accent,
                                                float alphaMul, float scaleEase, float age, int tier, boolean lowLod) {
        if ("jinwu_sun".equals(kind)) {
            float skyY = Math.max(tier >= 3 ? 42.0F : 8.0F, length * 0.9F);
            float sz = Math.max(tier >= 3 ? 12.0F : 4.0F, radius * 0.72F) * scaleEase;
            VertexConsumer ground = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxTerrainScorch()));
            drawConforming(level, ps, ground, ex, ey, ez, Math.max(6.0F, radius * 0.9F), (int) (165 * alphaMul), 0x6E1B12, 1.2F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
            ps.pushPose();
            ps.translate(0.0F, skyY, 0.0F);
            ps.last().pose().rotate(camRot);
            VertexConsumer aura = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), sz * 2.1F, sz * 2.1F, primary, (int) (200 * alphaMul));
            ArtGeometryHelper.drawBillboardQuad(aura, ps.last(), sz * 1.15F, sz * 1.15F, accent, (int) (245 * alphaMul));
            ps.popPose();
            VertexConsumer flame = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxFlamePillar()));
            ArtGeometryHelper.drawScrollingCylinder(flame, ps.last(), radius * 0.35F, radius * 0.55F, skyY, lowLod ? 10 : 18, age * 0.02F, age * 0.08F, 2.0F, 3.0F, primary, (int) (105 * alphaMul));
            return;
        }
        if ("taigu_vine".equals(kind)) {
            float r = Math.max(4.5F, radius) * scaleEase;
            VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
            drawConforming(level, ps, arr, ex, ey, ez, r, (int) (185 * alphaMul), primary, 1.0F, age * 0.02F, TerrainConformMesh.UvMode.POLAR_RING, 0.70F);
            VoxelAvatarRenderer.render(VoxelAvatarRenderer.ANCIENT_VINE_PILLAR, ps, buf, Math.max(1.0F, r * 0.22F), primary, secondary, accent, alphaMul * 0.92F, age);
            VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
            int vines = lowLod ? 3 : 6;
            for (int i = 0; i < vines; i++) {
                ArtGeometryHelper.drawHelixRibbon3D(rib, ps.last(), r * 0.90F, r * 0.50F, Math.max(6.0F, r * 0.95F), 1.45F, age * 0.035F + i * (Mth.TWO_PI / vines), 0.30F, lowLod ? 12 : 20, secondary, primary, (int) (200 * alphaMul), -age * 0.08F);
            }
            return;
        }
        if ("ink_scroll_realm".equals(kind)) {
            float r = Math.max(6.0F, radius) * scaleEase;
            VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
            drawConforming(level, ps, veil, ex, ey, ez, r, (int) (155 * alphaMul), secondary, 1.2F, age * 0.01F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
            ArtGeometryHelper.drawScrollingCylinder(veil, ps.last(), r * 0.96F, r * 1.04F, Math.max(5.0F, r * 0.45F), lowLod ? 14 : 24, age * 0.008F, -age * 0.025F, 3.0F, 1.5F, accent, (int) (96 * alphaMul));
            return;
        }
        // 虚神缚魂链：贴地广域双层紫金契约大阵 + 粗壮像素紫金神链套环
        Vec3 delta = entity.getTargetPos().subtract(entity.position());
        float dx = (float) delta.x, dy = (float) delta.y, dz = (float) delta.z;
        float distSq = dx * dx + dy * dy + dz * dz;
        int deepPurple = 0x2A1042;
        int goldPurple = 0xF0D2FF;
        float len = Mth.sqrt(distSq);
        float yawTo = distSq > 0.04F ? (float) Math.atan2(dx, dz) : 0.0F;
        double tx = entity.getTargetPos().x, ty = entity.getTargetPos().y, tz = entity.getTargetPos().z;
        float arrR = tier >= 3 ? Math.max(12.0F, radius * 0.55F) : 3.2F;

        // 阶段 1：目标脚下紫墨贴地衬底
        VertexConsumer veil = buf.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
        ps.pushPose();
        ps.translate(dx, dy - 0.85F, dz);
        drawConforming(level, ps, veil, tx, ty - 0.85, tz, arrR, (int) (165 * alphaMul), deepPurple, 1.2F, 0.0F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);
        ps.popPose();

        // 阶段 2：双层收缩紫金契约古阵（贴地外环用无缝条带，悬空顶阵用整盘）
        VertexConsumer groundBand = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
        float shrink = 1.15F - 0.28F * (0.5F + 0.5F * Mth.sin(age * 0.12F));
        ps.pushPose();
        ps.translate(dx, dy - 0.82F, dz);
        drawConforming(level, ps, groundBand, tx, ty - 0.82, tz, arrR * shrink, (int) (215 * alphaMul), primary, 1.0F, age * 0.04F, TerrainConformMesh.UvMode.POLAR_RING, 0.68F);
        ps.popPose();
        VertexConsumer arr = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayRing()));
        ps.pushPose();
        ps.translate(dx, dy + 2.8F, dz);
        ps.last().pose().rotateY(-age * 0.05F);
        ArtGeometryHelper.drawFlatDisc(arr, ps.last(), arrR * 0.72F * shrink, 0.0F, goldPurple, (int) (195 * alphaMul));
        ps.popPose();

        if (distSq <= 0.04F) {
            return;
        }
        // 阶段 3：3 条加粗霸气紫金缚魂神链 + 放大套环（太虚蚀日全景清晰可读）
        VertexConsumer rib = buf.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        int chains = lowLod ? 2 : 3;
        for (int i = 0; i < chains; i++) {
            float arch = (0.55F * (i - 1) + 0.28F * Mth.sin(age * 0.18F + i * 2.1F)) * 1.8F;
            ArtGeometryHelper.drawParabolicRibbon3D(rib, ps.last(), 0.0F, 0.0F, 0.0F, dx, dy, dz,
                    arch, 0.62F, lowLod ? 8 : 14, i == 1 ? accent : primary, (int) (235 * alphaMul), -age * 0.20F);
        }
        if (!lowLod && len > 1.5F) {
            for (int rIdx = 1; rIdx <= 3; rIdx++) {
                float f = rIdx * 0.25F;
                ps.pushPose();
                ps.translate(dx * f, dy * f, dz * f);
                ps.last().pose().rotateY(yawTo).rotateX(Mth.HALF_PI);
                ArtGeometryHelper.drawFeatheredRing(rib, ps.last(), 1.45F + 0.18F * Mth.sin(age * 0.2F + rIdx), 0.30F, 0.0F, 16, primary, goldPurple, (int) (220 * alphaMul), age * 0.10F);
                ps.popPose();
            }
        }

        // 阶段 4：主轴紫银魂弦
        VertexConsumer core = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        ArtGeometryHelper.drawCoreBeamSegment(core, ps.last().pose(), 0.0F, 0.0F, 0.0F, dx, dy, dz,
                0.15F, 0.15F, ArtGeometryHelper.r(goldPurple), ArtGeometryHelper.g(goldPurple), ArtGeometryHelper.b(goldPurple), (int) (250 * alphaMul));
    }
}
