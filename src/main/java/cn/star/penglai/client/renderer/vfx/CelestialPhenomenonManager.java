package cn.star.penglai.client.renderer.vfx;

import cn.star.penglai.art.CelestialArchetype;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public final class CelestialPhenomenonManager {
    private static final int MAX_SOURCES = 6;
    private static final float SKY_SHELL_RADIUS = 96.0F;
    private static final float SKY_CEILING_Y = 62.0F;
    private static final float FULL_DIST = 90.0F;
    private static final float ZERO_DIST = 256.0F;

    private static final class ActiveSource {
        boolean active;
        CelestialArchetype arch = CelestialArchetype.NONE;
        double x, y, z;
        float radius;
        int age;
        int durationTicks;
        int primaryRgb;
        int accentRgb;
        float intensity;
    }

    private static final ActiveSource[] SOURCES = initSources();
    private static final Matrix4f SAVED_MV = new Matrix4f();
    private static int cursor = 0;
    private static int globalTick = 0;
    private static float skyFlashAlpha = 0.0F;
    private static int skyFlashTicks = 0;

    private CelestialPhenomenonManager() {
    }

    private static ActiveSource[] initSources() {
        ActiveSource[] arr = new ActiveSource[MAX_SOURCES];
        for (int i = 0; i < MAX_SOURCES; i++) {
            arr[i] = new ActiveSource();
        }
        return arr;
    }

    private static boolean isWarmGoldChrono(int primaryRgb) {
        int pr = (primaryRgb >>> 16) & 0xFF;
        int pb = primaryRgb & 0xFF;
        return pr > pb + 30;
    }

    public static void trigger(CelestialArchetype arch,
                               double x, double y, double z,
                               float radius, int durationTicks,
                               int primaryRgb, int accentRgb,
                               float intensity) {
        if (arch == null || arch == CelestialArchetype.NONE || durationTicks <= 0) {
            return;
        }
        ActiveSource slot = null;
        for (int i = 0; i < MAX_SOURCES; i++) {
            ActiveSource s = SOURCES[i];
            if (s.active && s.arch == arch) {
                double dx = s.x - x;
                double dz = s.z - z;
                if (dx * dx + dz * dz < 64.0 * 64.0) {
                    slot = s;
                    break;
                }
            }
        }
        if (slot == null) {
            slot = SOURCES[cursor];
            cursor = (cursor + 1) % MAX_SOURCES;
        }
        slot.active = true;
        slot.arch = arch;
        slot.x = x;
        slot.y = y;
        slot.z = z;
        slot.radius = radius > 0.0F ? radius : arch.defaultRadius();
        slot.age = 0;
        slot.durationTicks = Math.max(14, durationTicks);
        slot.primaryRgb = (primaryRgb != 0 ? primaryRgb : arch.primarySkyRgb()) & 0x00FFFFFF;
        slot.accentRgb = (accentRgb != 0 ? accentRgb : 0xFFFFFF) & 0x00FFFFFF;
        slot.intensity = Mth.clamp(intensity, 0.1F, 1.5F);
    }

    public static void triggerSkyFlash(float alpha, int ticks) {
        skyFlashAlpha = Math.max(skyFlashAlpha, Mth.clamp(alpha, 0.0F, 0.40F));
        skyFlashTicks = Math.max(skyFlashTicks, Math.min(8, ticks));
    }

    public static boolean hasActiveSky() {
        for (int i = 0; i < MAX_SOURCES; i++) {
            if (SOURCES[i].active) {
                return true;
            }
        }
        return skyFlashAlpha > 0.005F;
    }

    public static void onClientTick() {
        globalTick++;
        for (int i = 0; i < MAX_SOURCES; i++) {
            ActiveSource s = SOURCES[i];
            if (!s.active) {
                continue;
            }
            s.age++;
            if (s.age >= s.durationTicks) {
                s.active = false;
                continue;
            }
            if (s.arch == CelestialArchetype.THUNDER_CATACLYSM && s.age % 18 == 6) {
                skyFlashAlpha = Math.max(skyFlashAlpha, 0.28F * Math.min(1.0F, s.intensity));
                skyFlashTicks = 4;
            }
        }
        if (skyFlashTicks > 0) {
            skyFlashTicks--;
            if (skyFlashTicks == 0) {
                skyFlashAlpha = 0.0F;
            } else {
                skyFlashAlpha *= 0.65F;
            }
        } else {
            skyFlashAlpha = 0.0F;
        }
    }

    private static float sourceWeight(ActiveSource s, Vec3 cam, float pt) {
        if (!s.active) {
            return 0.0F;
        }
        float ageF = s.age + pt;
        float durF = Math.max(14.0F, s.durationTicks);
        float fadeInTicks = Math.min(10.0F, durF * 0.22F);
        float fadeOutTicks = Math.min(18.0F, durF * 0.30F);

        float fadeIn = Mth.clamp(ageF / Math.max(1.0F, fadeInTicks), 0.0F, 1.0F);
        float easeIn = 1.0F - (1.0F - fadeIn) * (1.0F - fadeIn) * (1.0F - fadeIn);

        float remain = Math.max(0.0F, durF - ageF);
        float fadeOut = Mth.clamp(remain / Math.max(1.0F, fadeOutTicks), 0.0F, 1.0F);
        float easeOut = fadeOut * fadeOut * (3.0F - 2.0F * fadeOut);

        double dx = cam.x - s.x;
        double dz = cam.z - s.z;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float distAtten = dist <= FULL_DIST
                ? 1.0F
                : Mth.clamp((float) ((ZERO_DIST - dist) / (ZERO_DIST - FULL_DIST)), 0.0F, 1.0F);

        return Mth.clamp(easeIn * easeOut * distAtten * Math.min(1.0F, s.intensity), 0.0F, 1.0F);
    }

    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (!hasActiveSky()) {
            return;
        }
        float pt = (float) event.getPartialTick();
        Vec3 cam = event.getCamera().getPosition();
        float totalW = 0.0F;
        float accR = 0.0F;
        float accG = 0.0F;
        float accB = 0.0F;

        for (int i = 0; i < MAX_SOURCES; i++) {
            ActiveSource s = SOURCES[i];
            float w = sourceWeight(s, cam, pt);
            if (w <= 0.005F) {
                continue;
            }
            int fogHex = s.arch.fogRgb();
            // 溯时归元（暖金）与定仙术（冷银青灰）世界雾色严格分流
            if (s.arch == CelestialArchetype.CHRONO_STASIS_REALM && isWarmGoldChrono(s.primaryRgb)) {
                fogHex = 0x66522C;
            }
            accR += ((fogHex >>> 16) & 0xFF) / 255.0F * w;
            accG += ((fogHex >>> 8) & 0xFF) / 255.0F * w;
            accB += (fogHex & 0xFF) / 255.0F * w;
            totalW += w;
        }

        if (totalW <= 0.005F) {
            return;
        }
        float blend = Mth.clamp(totalW, 0.0F, 0.96F);
        float targetR = accR / totalW;
        float targetG = accG / totalW;
        float targetB = accB / totalW;
        event.setRed(Mth.lerp(blend, event.getRed(), targetR));
        event.setGreen(Mth.lerp(blend, event.getGreen(), targetG));
        event.setBlue(Mth.lerp(blend, event.getBlue(), targetB));

        if (skyFlashAlpha > 0.01F) {
            float f = Math.min(0.32F, skyFlashAlpha);
            event.setRed(Mth.lerp(f, event.getRed(), 0.92F));
            event.setGreen(Mth.lerp(f, event.getGreen(), 0.86F));
            event.setBlue(Mth.lerp(f, event.getBlue(), 1.0F));
        }
    }

    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getType() != FogType.NONE || !hasActiveSky()) {
            return;
        }
        float pt = (float) event.getPartialTick();
        Vec3 cam = event.getCamera().getPosition();
        float strongestWeight = 0.0F;
        float targetScale = 1.0F;

        for (int i = 0; i < MAX_SOURCES; i++) {
            ActiveSource s = SOURCES[i];
            float w = sourceWeight(s, cam, pt);
            if (w > 0.01F && w > strongestWeight) {
                strongestWeight = w;
                targetScale = Mth.lerp(w, 1.0F, s.arch.fogDistanceScale());
            }
        }
        if (strongestWeight <= 0.01F || targetScale >= 0.995F) {
            return;
        }
        event.scaleFarPlaneDistance(targetScale);
        event.scaleNearPlaneDistance(targetScale * 0.62F);
        // NeoForge RenderFog 必须 cancel 才会将新雾距上传至 RenderSystem
        event.setCanceled(true);
    }

    public static void onRenderAfterSky(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }
        if (ShaderPassDetector.isShadowPass() || !hasActiveSky()) {
            return;
        }
        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float time = globalTick + pt;

        // AFTER_SKY 阶段 event.getPoseStack() 恒为空，必须复用 ModelViewStack 并拷贝 modelViewMatrix
        float savedFogStart = RenderSystem.getShaderFogStart();
        float savedFogEnd = RenderSystem.getShaderFogEnd();
        Matrix4fStack mvStack = RenderSystem.getModelViewStack();
        SAVED_MV.set(mvStack);
        mvStack.pushMatrix();
        mvStack.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();

        try {
            FogRenderer.setupNoFog();
            RenderSystem.setShaderFogStart(Float.MAX_VALUE);
            RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            for (int i = 0; i < MAX_SOURCES; i++) {
                ActiveSource s = SOURCES[i];
                float w = sourceWeight(s, cam, pt);
                if (w <= 0.01F) {
                    continue;
                }
                renderArchetypeSky(s, w, time, pt);
            }

            if (skyFlashAlpha > 0.01F) {
                renderSkyFlashOverlay(skyFlashAlpha);
            }
        } finally {
            RenderSystem.setShaderFogStart(savedFogStart);
            RenderSystem.setShaderFogEnd(savedFogEnd);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            mvStack.popMatrix();
            mvStack.set(SAVED_MV);
            RenderSystem.applyModelViewMatrix();
        }
    }

    private static void renderArchetypeSky(ActiveSource s, float w, float time, float pt) {
        int pr = (s.primaryRgb >>> 16) & 0xFF;
        int pg = (s.primaryRgb >>> 8) & 0xFF;
        int pb = s.primaryRgb & 0xFF;
        int ar = (s.accentRgb >>> 16) & 0xFF;
        int ag = (s.accentRgb >>> 8) & 0xFF;
        int ab = s.accentRgb & 0xFF;

        switch (s.arch) {
            case THUNDER_CATACLYSM -> renderThunderCataclysm(w, time, pr, pg, pb, ar, ag, ab);
            case STAR_RIVER_DESCENT -> renderStarRiverDescent(w, time, pr, pg, pb, ar, ag, ab);
            case ABYSSAL_DELUGE -> renderAbyssalDeluge(w, time, pr, pg, pb, ar, ag, ab);
            case PURE_LOTUS_EPOCH -> renderPureLotusEpoch(w, time, pr, pg, pb, ar, ag, ab);
            case CHRONO_STASIS_REALM -> renderChronoStasis(s, w, time, pt, pr, pg, pb, ar, ag, ab);
            case CAUSAL_SKY_REND -> renderCausalSkyRend(w, time, pr, pg, pb, ar, ag, ab);
            case SOLAR_INFERNO_SKY -> renderSolarInferno(w, time, pr, pg, pb, ar, ag, ab);
            case XUSHEN_SOUL_ECLIPSE -> renderXushenEclipse(w, time, pr, pg, pb, ar, ag, ab);
            default -> {
            }
        }
    }

    private static void setAdditive() {
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
    }

    private static void setTranslucent() {
        RenderSystem.defaultBlendFunc();
    }

    private static float smoothstep(float e0, float e1, float x) {
        float t = Mth.clamp((x - e0) / (e1 - e0), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    // 1. 劫渊压天
    private static void renderThunderCataclysm(float w, float time, int pr, int pg, int pb, int ar, int ag, int ab) {
        setTranslucent();
        drawSkyDomeWash(0x12, 0x09, 0x1F, (int) (w * 215));
        drawRotatingCloudDisc(SKY_CEILING_Y, 108.0F, time * 0.012F, pr, pg, pb, (int) (w * 205), 2.5F);
        drawRotatingCloudDisc(SKY_CEILING_Y - 12.0F, 92.0F, -time * 0.020F, 0x24, 0x14, 0x3A, (int) (w * 155), 3.2F);

        setAdditive();
        drawHorizonRing(SKY_CEILING_Y - 10.0F, 34.0F, 48.0F, 24, time * 0.03F, ar, ag, ab, (int) (w * 145));
        drawHorizonRing(SKY_CEILING_Y - 9.0F, 18.0F, 24.0F, 16, -time * 0.05F, 240, 220, 255, (int) (w * 185));
        if (skyFlashAlpha > 0.05F) {
            int fa = (int) (skyFlashAlpha * 255.0F * w);
            drawSkyRadialBolt(SKY_CEILING_Y - 14.0F, 68.0F, time * 0.7F, 235, 215, 255, fa);
        }
    }

    // 2. 永夜星穹
    private static void renderStarRiverDescent(float w, float time, int pr, int pg, int pb, int ar, int ag, int ab) {
        setTranslucent();
        drawSkyDomeWash(0x06, 0x0C, 0x22, (int) (w * 228));

        setAdditive();
        drawTexturedSkyDisc(SKY_CEILING_Y + 6.0F, 108.0F, time * 0.004F,
                PenglaiVfxTextures.starfieldNebula(), pr, pg, pb, (int) (w * 200), 2.2F);
        drawStarRiverBand(SKY_CEILING_Y - 4.0F, 102.0F, 36.0F, 0.42F, time * 0.006F, ar, ag, ab, (int) (w * 165));
        drawHorizonRing(SKY_CEILING_Y - 14.0F, 52.0F, 58.0F, 32, time * 0.015F, 170, 210, 255, (int) (w * 165));
        drawHorizonRing(SKY_CEILING_Y - 12.0F, 28.0F, 31.0F, 24, -time * 0.025F, 255, 248, 225, (int) (w * 185));
        drawSkyStarGlints(SKY_CEILING_Y - 6.0F, 88.0F, 30, time, 240, 248, 255, (int) (w * 215));
    }

    // 3. 沧海覆天
    private static void renderAbyssalDeluge(float w, float time, int pr, int pg, int pb, int ar, int ag, int ab) {
        setTranslucent();
        drawSkyDomeWash(0x10, 0x32, 0x42, (int) (w * 210));
        drawRotatingCloudDisc(SKY_CEILING_Y - 8.0F, 108.0F, time * 0.014F, pr, pg, pb, (int) (w * 185), 2.8F);
        drawCylinderMistWall(SKY_SHELL_RADIUS - 8.0F, -10.0F, 58.0F, 24, time * 0.012F, ar, ag, ab, (int) (w * 140));
        setAdditive();
        drawHorizonRing(SKY_CEILING_Y - 16.0F, 38.0F, 46.0F, 24, time * 0.02F, 145, 245, 240, (int) (w * 120));
    }

    // 4. 青莲重塑净土
    private static void renderPureLotusEpoch(float w, float time, int pr, int pg, int pb, int ar, int ag, int ab) {
        setTranslucent();
        drawSkyDomeWash(0x3A, 0x8F, 0x82, (int) (w * 180));

        setAdditive();
        drawHorizonRing(SKY_CEILING_Y - 6.0F, 46.0F, 54.0F, 24, time * 0.012F, ar, ag, ab, (int) (w * 165));
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float y = SKY_CEILING_Y - 8.0F;
        for (int i = 0; i < 12; i++) {
            float ang = i * (Mth.TWO_PI / 12.0F) + time * 0.010F;
            float cos = Mth.cos(ang);
            float sin = Mth.sin(ang);
            float px = -sin;
            float pz = cos;
            float rIn = 18.0F;
            float rOut = 66.0F;
            float hw = 9.0F;
            int aIn = (int) (w * 165);
            bb.addVertex(cos * rIn - px * hw * 0.4F, y, sin * rIn - pz * hw * 0.4F).setColor(pr, pg, pb, aIn);
            bb.addVertex(cos * rIn + px * hw * 0.4F, y, sin * rIn + pz * hw * 0.4F).setColor(pr, pg, pb, aIn);
            bb.addVertex(cos * rOut + px * hw, y + 4.0F, sin * rOut + pz * hw).setColor(ar, ag, ab, 0);
            bb.addVertex(cos * rOut - px * hw, y + 4.0F, sin * rOut - pz * hw).setColor(ar, ag, ab, 0);
        }
        flush(GameRenderer::getPositionColorShader, bb);
        drawVerticalSkyBeams(8, 72.0F, -10.0F, SKY_CEILING_Y + 12.0F, 7.5F, time * 0.008F, ar, ag, ab, (int) (w * 95));
    }

    // 5. 太初时停（冷银青灰彻底静止）/ 溯时归元（暖古金高速逆转）
    private static void renderChronoStasis(ActiveSource s, float w, float time, float pt,
                                           int pr, int pg, int pb, int ar, int ag, int ab) {
        boolean rewind = isWarmGoldChrono(s.primaryRgb);
        setTranslucent();
        if (rewind) {
            drawSkyDomeWash(0x66, 0x52, 0x2C, (int) (w * 200));
        } else {
            drawSkyDomeWash(0x1E, 0x28, 0x36, (int) (w * 205));
        }

        setAdditive();
        float spin;
        int ringR, ringG, ringB, tickR, tickG, tickB;
        if (rewind) {
            spin = -time * 0.038F;
            ringR = 235; ringG = 186; ringB = 96;
            tickR = 255; tickG = 228; tickB = 152;
        } else {
            // 前 6t 收敛停转，此后完全定格静止
            float ageF = s.age + pt;
            float clamped = Math.min(ageF, 6.0F);
            spin = clamped * (1.0F - clamped / 12.0F) * 0.08F;
            ringR = pr; ringG = pg; ringB = pb;
            tickR = ar; tickG = ag; tickB = ab;
        }

        float dialY = SKY_CEILING_Y - 12.0F;
        drawHorizonRing(dialY, 62.0F, 68.0F, 36, spin, tickR, tickG, tickB, (int) (w * 185));
        drawHorizonRing(dialY, 40.0F, 44.0F, 24, -spin * 1.4F, ringR, ringG, ringB, (int) (w * 165));
        drawTiltedArmillaryRing(dialY, 56.0F, 3.2F, 0.58F, spin * 0.9F, tickR, tickG, tickB, (int) (w * 160));
        drawTiltedArmillaryRing(dialY, 56.0F, 3.2F, -0.68F, -spin * 0.7F,
                rewind ? 255 : 196, rewind ? 210 : 226, rewind ? 120 : 255, (int) (w * 160));
        drawDialTicks(dialY, 44.0F, 61.0F, 12, spin, tickR, tickG, tickB, (int) (w * 175));
        if (rewind) {
            drawHorizonRing(dialY + 1.5F, 20.0F, 26.0F, 20, spin * 2.2F, 255, 224, 138, (int) (w * 155));
        }
    }

    // 6. 苍穹撕裂：前方远山正北 (-Z) 斜切 140m 锯齿玄紫星渊大裂口（抬头即见）
    private static void renderCausalSkyRend(float w, float time, int pr, int pg, int pb, int ar, int ag, int ab) {
        setTranslucent();
        drawSkyDomeWash(0x12, 0x0D, 0x22, (int) (w * 208));

        // 主裂隙横跨正北 -Z 远山天幕（r ≈ 88m, y ∈ [20, 74]，长约 140m）
        drawArcSkyRift(0.0F, 0.24F, 88.0F, 140.0F, 14.5F, 1.0F, w, time, pr, pg, pb, ar, ag, ab);
        // 背面辅裂隙，避免玩家转身背对 -Z 时空屏
        drawArcSkyRift(Mth.PI, -0.22F, 92.0F, 108.0F, 10.0F, 0.72F, w, time, pr, pg, pb, ar, ag, ab);
    }

    private static void drawArcSkyRift(float centerAzimuth, float tiltSlope, float arcDist,
                                       float spanWidth, float maxHalfOpen, float weightScale,
                                       float w, float time,
                                       int pr, int pg, int pb, int ar, int ag, int ab) {
        float effW = w * weightScale;
        int segs = 14;
        float cosA = Mth.cos(centerAzimuth);
        float sinA = Mth.sin(centerAzimuth);
        // 以 -Z 为 centerAzimuth=0 的前方方向：fwd = (sinA, 0, -cosA), right = (cosA, 0, sinA)
        float fx = sinA, fz = -cosA;
        float rx = cosA, rz = sinA;
        float baseMidY = 47.0F;

        setTranslucent();
        BufferBuilder core = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < segs; i++) {
            float t0 = (float) i / segs;
            float t1 = (float) (i + 1) / segs;
            float u0 = (t0 - 0.5F) * spanWidth;
            float u1 = (t1 - 0.5F) * spanWidth;
            float jag0 = Mth.sin(t0 * 19.0F) * 2.6F + Mth.cos(t0 * 37.0F) * 1.1F;
            float jag1 = Mth.sin(t1 * 19.0F) * 2.6F + Mth.cos(t1 * 37.0F) * 1.1F;
            float y0 = baseMidY + u0 * tiltSlope + jag0;
            float y1 = baseMidY + u1 * tiltSlope + jag1;
            float hw0 = Mth.sin(t0 * Mth.PI) * maxHalfOpen;
            float hw1 = Mth.sin(t1 * Mth.PI) * maxHalfOpen;
            float d0 = (float) Math.sqrt(Math.max(400.0, arcDist * arcDist - u0 * u0 * 0.35F));
            float d1 = (float) Math.sqrt(Math.max(400.0, arcDist * arcDist - u1 * u1 * 0.35F));
            float x0 = fx * d0 + rx * u0, z0 = fz * d0 + rz * u0;
            float x1 = fx * d1 + rx * u1, z1 = fz * d1 + rz * u1;

            int ca = (int) (effW * 242);
            core.addVertex(x0, y0 - hw0, z0).setColor(8, 2, 20, ca);
            core.addVertex(x0, y0 + hw0, z0).setColor(16, 4, 34, ca);
            core.addVertex(x1, y1 + hw1, z1).setColor(16, 4, 34, ca);
            core.addVertex(x1, y1 - hw1, z1).setColor(8, 2, 20, ca);
        }
        flush(GameRenderer::getPositionColorShader, core);

        setAdditive();
        // 银白/浅紫锯齿撕裂双唇 + 外紫光晕
        BufferBuilder edge = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < segs; i++) {
            float t0 = (float) i / segs;
            float t1 = (float) (i + 1) / segs;
            float u0 = (t0 - 0.5F) * spanWidth;
            float u1 = (t1 - 0.5F) * spanWidth;
            float jag0 = Mth.sin(t0 * 19.0F) * 2.6F + Mth.cos(t0 * 37.0F) * 1.1F;
            float jag1 = Mth.sin(t1 * 19.0F) * 2.6F + Mth.cos(t1 * 37.0F) * 1.1F;
            float y0 = baseMidY + u0 * tiltSlope + jag0;
            float y1 = baseMidY + u1 * tiltSlope + jag1;
            float hw0 = Mth.sin(t0 * Mth.PI) * maxHalfOpen;
            float hw1 = Mth.sin(t1 * Mth.PI) * maxHalfOpen;
            float d0 = (float) Math.sqrt(Math.max(400.0, arcDist * arcDist - u0 * u0 * 0.35F)) - 0.5F;
            float d1 = (float) Math.sqrt(Math.max(400.0, arcDist * arcDist - u1 * u1 * 0.35F)) - 0.5F;
            float x0 = fx * d0 + rx * u0, z0 = fz * d0 + rz * u0;
            float x1 = fx * d1 + rx * u1, z1 = fz * d1 + rz * u1;

            float lip = 2.0F;
            float halo = 6.2F;
            int la = (int) (effW * 240);
            int pa = (int) (effW * 160);
            // 上唇锐白 + 外紫
            edge.addVertex(x0, y0 + hw0 - lip * 0.4F, z0).setColor(245, 240, 255, la);
            edge.addVertex(x0, y0 + hw0 + lip, z0).setColor(ar, ag, ab, pa);
            edge.addVertex(x1, y1 + hw1 + lip, z1).setColor(ar, ag, ab, pa);
            edge.addVertex(x1, y1 + hw1 - lip * 0.4F, z1).setColor(245, 240, 255, la);
            edge.addVertex(x0, y0 + hw0 + lip, z0).setColor(pr, pg, pb, pa);
            edge.addVertex(x0, y0 + hw0 + halo, z0).setColor(pr, pg, pb, 0);
            edge.addVertex(x1, y1 + hw1 + halo, z1).setColor(pr, pg, pb, 0);
            edge.addVertex(x1, y1 + hw1 + lip, z1).setColor(pr, pg, pb, pa);
            // 下唇锐白 + 外紫
            edge.addVertex(x0, y0 - hw0 - lip, z0).setColor(ar, ag, ab, pa);
            edge.addVertex(x0, y0 - hw0 + lip * 0.4F, z0).setColor(245, 240, 255, la);
            edge.addVertex(x1, y1 - hw1 + lip * 0.4F, z1).setColor(245, 240, 255, la);
            edge.addVertex(x1, y1 - hw1 - lip, z1).setColor(ar, ag, ab, pa);
            edge.addVertex(x0, y0 - hw0 - halo, z0).setColor(pr, pg, pb, 0);
            edge.addVertex(x0, y0 - hw0 - lip, z0).setColor(pr, pg, pb, pa);
            edge.addVertex(x1, y1 - hw1 - lip, z1).setColor(pr, pg, pb, pa);
            edge.addVertex(x1, y1 - hw1 - halo, z1).setColor(pr, pg, pb, 0);
        }
        // 裂口内清晰像素星点 + 边缘剥落光块
        for (int i = 0; i < 20; i++) {
            float t = 0.12F + (i / 20.0F) * 0.76F;
            float u = (t - 0.5F) * spanWidth;
            float jag = Mth.sin(t * 19.0F) * 2.6F + Mth.cos(t * 37.0F) * 1.1F;
            float hw = Mth.sin(t * Mth.PI) * maxHalfOpen;
            float offsetFactor = ((i * 7) % 11) / 5.5F - 1.0F;
            float py = baseMidY + u * tiltSlope + jag + offsetFactor * hw * 0.85F;
            float d = (float) Math.sqrt(Math.max(400.0, arcDist * arcDist - u * u * 0.35F)) - 1.2F;
            float px = fx * d + rx * u;
            float pz = fz * d + rz * u;
            float sz = (i % 4 == 0) ? 1.55F : 0.95F;
            float blink = 0.55F + 0.45F * Mth.sin(time * 0.35F + i * 2.1F);
            int sa = (int) (effW * 235 * blink);
            edge.addVertex(px - rx * sz, py - sz, pz - rz * sz).setColor(235, 225, 255, sa);
            edge.addVertex(px + rx * sz, py - sz, pz + rz * sz).setColor(235, 225, 255, sa);
            edge.addVertex(px + rx * sz, py + sz, pz + rz * sz).setColor(ar, ag, ab, sa);
            edge.addVertex(px - rx * sz, py + sz, pz - rz * sz).setColor(ar, ag, ab, sa);
        }
        flush(GameRenderer::getPositionColorShader, edge);
    }

    // 7. 焚天大日
    private static void renderSolarInferno(float w, float time, int pr, int pg, int pb, int ar, int ag, int ab) {
        setTranslucent();
        drawSkyDomeWash(0x6E, 0x20, 0x10, (int) (w * 200));
        drawRotatingCloudDisc(SKY_CEILING_Y - 6.0F, 108.0F, time * 0.015F, pr, pg, pb, (int) (w * 175), 2.4F);

        setAdditive();
        float sunY = SKY_CEILING_Y - 12.0F;
        drawFilledDisk(sunY, 24.0F, 24, 255, 198, 92, (int) (w * 235));
        drawFilledDisk(sunY - 0.5F, 16.0F, 20, 255, 248, 215, (int) (w * 245));
        drawHorizonRing(sunY - 0.8F, 28.0F, 42.0F, 24, time * 0.02F, ar, ag, ab, (int) (w * 165));
        drawDialTicks(sunY - 1.0F, 28.0F, 72.0F, 12, time * 0.012F, 255, 185, 82, (int) (w * 155));
    }

    // 8. 虚神蚀天
    private static void renderXushenEclipse(float w, float time, int pr, int pg, int pb, int ar, int ag, int ab) {
        setTranslucent();
        drawSkyDomeWash(0x16, 0x0A, 0x28, (int) (w * 218));
        float y = SKY_CEILING_Y - 10.0F;
        drawFilledDisk(y, 26.0F, 28, 6, 2, 12, (int) (w * 245));

        setAdditive();
        drawHorizonRing(y - 0.6F, 26.0F, 33.0F, 28, time * 0.018F, ar, ag, ab, (int) (w * 225));
        drawHorizonRing(y - 0.9F, 33.0F, 56.0F, 28, -time * 0.010F, pr, pg, pb, (int) (w * 165));
        drawVerticalSkyBeams(12, 58.0F, 4.0F, y, 4.5F, time * 0.008F, pr, pg, pb, (int) (w * 115));
    }

    private static void renderSkyFlashOverlay(float alpha) {
        setAdditive();
        drawSkyDomeWash(235, 225, 255, (int) (alpha * 255.0F));
    }

    // 16×6 经纬半球穹顶壳（lat 0° 赤道强制 alpha=0，彻底消除直角方形顶板与接缝）
    private static void drawSkyDomeWash(int r, int g, int b, int a) {
        if (a <= 2) return;
        int lonSegs = 16;
        int latSegs = 6;
        float rad = SKY_SHELL_RADIUS;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int lat = 0; lat < latSegs; lat++) {
            float phi0 = (lat / (float) latSegs) * Mth.HALF_PI;
            float phi1 = ((lat + 1) / (float) latSegs) * Mth.HALF_PI;
            float y0 = Mth.sin(phi0) * rad;
            float y1 = Mth.sin(phi1) * rad;
            float r0 = Mth.cos(phi0) * rad;
            float r1 = Mth.cos(phi1) * rad;
            int a0 = lat == 0 ? 0 : (int) (a * smoothstep(0.0F, 0.55F, lat / (float) latSegs));
            int a1 = (int) (a * smoothstep(0.0F, 0.55F, (lat + 1) / (float) latSegs));
            for (int lon = 0; lon < lonSegs; lon++) {
                float th0 = lon * Mth.TWO_PI / lonSegs;
                float th1 = (lon + 1) * Mth.TWO_PI / lonSegs;
                float c0 = Mth.cos(th0), s0 = Mth.sin(th0);
                float c1 = Mth.cos(th1), s1 = Mth.sin(th1);
                bb.addVertex(c0 * r0, y0, s0 * r0).setColor(r, g, b, a0);
                bb.addVertex(c1 * r0, y0, s1 * r0).setColor(r, g, b, a0);
                bb.addVertex(c1 * r1, y1, s1 * r1).setColor(r, g, b, a1);
                bb.addVertex(c0 * r1, y1, s0 * r1).setColor(r, g, b, a1);
            }
        }
        flush(GameRenderer::getPositionColorShader, bb);
    }

    private static void drawRotatingCloudDisc(float y, float radius, float spin,
                                              int r, int g, int b, int a, float uvScale) {
        drawTexturedSkyDisc(y, radius, spin, PenglaiVfxTextures.inkCloudTile(), r, g, b, a, uvScale);
    }

    // 极坐标同心环圆盘（24 扇区 × 4 径向环），r >= 0.65R 羽化归零，世界平面投影 UV 无极点畸变
    private static void drawTexturedSkyDisc(float y, float radius, float spin,
                                            ResourceLocation tex,
                                            int r, int g, int b, int a, float uvScale) {
        if (a <= 2) return;
        RenderSystem.setShaderTexture(0, tex);
        int segs = 24;
        int rings = 4;
        float cosS = Mth.cos(spin);
        float sinS = Mth.sin(spin);
        float invR = 1.0F / radius;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int ri = 0; ri < rings; ri++) {
            float f0 = ri / (float) rings;
            float f1 = (ri + 1) / (float) rings;
            float r0 = f0 * radius;
            float r1 = f1 * radius;
            int a0 = (int) (a * (1.0F - smoothstep(0.65F, 1.0F, f0)));
            int a1 = ri == rings - 1 ? 0 : (int) (a * (1.0F - smoothstep(0.65F, 1.0F, f1)));
            for (int si = 0; si < segs; si++) {
                float th0 = si * Mth.TWO_PI / segs;
                float th1 = (si + 1) * Mth.TWO_PI / segs;
                float c0 = Mth.cos(th0), s0 = Mth.sin(th0);
                float c1 = Mth.cos(th1), s1 = Mth.sin(th1);
                float x00 = c0 * r0, z00 = s0 * r0;
                float x10 = c1 * r0, z10 = s1 * r0;
                float x11 = c1 * r1, z11 = s1 * r1;
                float x01 = c0 * r1, z01 = s0 * r1;

                bb.addVertex(x00 * cosS - z00 * sinS, y, x00 * sinS + z00 * cosS)
                        .setUv(x00 * invR * uvScale, z00 * invR * uvScale).setColor(r, g, b, a0);
                bb.addVertex(x10 * cosS - z10 * sinS, y, x10 * sinS + z10 * cosS)
                        .setUv(x10 * invR * uvScale, z10 * invR * uvScale).setColor(r, g, b, a0);
                bb.addVertex(x11 * cosS - z11 * sinS, y, x11 * sinS + z11 * cosS)
                        .setUv(x11 * invR * uvScale, z11 * invR * uvScale).setColor(r, g, b, a1);
                bb.addVertex(x01 * cosS - z01 * sinS, y, x01 * sinS + z01 * cosS)
                        .setUv(x01 * invR * uvScale, z01 * invR * uvScale).setColor(r, g, b, a1);
            }
        }
        flush(GameRenderer::getPositionTexColorShader, bb);
    }

    private static void drawHorizonRing(float y, float rIn, float rOut, int segs, float spin,
                                        int r, int g, int b, int a) {
        if (a <= 2) return;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < segs; i++) {
            float a0 = i * Mth.TWO_PI / segs + spin;
            float a1 = (i + 1) * Mth.TWO_PI / segs + spin;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            bb.addVertex(c0 * rIn, y, s0 * rIn).setColor(r, g, b, a);
            bb.addVertex(c0 * rOut, y, s0 * rOut).setColor(r, g, b, 0);
            bb.addVertex(c1 * rOut, y, s1 * rOut).setColor(r, g, b, 0);
            bb.addVertex(c1 * rIn, y, s1 * rIn).setColor(r, g, b, a);
        }
        flush(GameRenderer::getPositionColorShader, bb);
    }

    private static void drawFilledDisk(float y, float radius, int segs, int r, int g, int b, int a) {
        if (a <= 2) return;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < segs; i++) {
            float a0 = i * Mth.TWO_PI / segs;
            float a1 = (i + 1) * Mth.TWO_PI / segs;
            bb.addVertex(0.0F, y, 0.0F).setColor(r, g, b, a);
            bb.addVertex(Mth.cos(a0) * radius, y, Mth.sin(a0) * radius).setColor(r, g, b, (int) (a * 0.85F));
            bb.addVertex(Mth.cos(a1) * radius, y, Mth.sin(a1) * radius).setColor(r, g, b, (int) (a * 0.85F));
            bb.addVertex(0.0F, y, 0.0F).setColor(r, g, b, a);
        }
        flush(GameRenderer::getPositionColorShader, bb);
    }

    private static void drawTiltedArmillaryRing(float centerY, float radius, float halfWidth,
                                                float tiltRad, float spin,
                                                int r, int g, int b, int a) {
        if (a <= 2) return;
        int segs = 36;
        float cosT = Mth.cos(tiltRad);
        float sinT = Mth.sin(tiltRad);
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < segs; i++) {
            float a0 = i * Mth.TWO_PI / segs + spin;
            float a1 = (i + 1) * Mth.TWO_PI / segs + spin;
            float x0 = Mth.cos(a0) * radius;
            float z0 = Mth.sin(a0) * radius;
            float x1 = Mth.cos(a1) * radius;
            float z1 = Mth.sin(a1) * radius;
            float y0 = centerY + z0 * sinT;
            float y1 = centerY + z1 * sinT;
            float rz0 = z0 * cosT;
            float rz1 = z1 * cosT;
            bb.addVertex(x0, y0 - halfWidth, rz0).setColor(r, g, b, a);
            bb.addVertex(x0, y0 + halfWidth, rz0).setColor(r, g, b, (int) (a * 0.4F));
            bb.addVertex(x1, y1 + halfWidth, rz1).setColor(r, g, b, (int) (a * 0.4F));
            bb.addVertex(x1, y1 - halfWidth, rz1).setColor(r, g, b, a);
        }
        flush(GameRenderer::getPositionColorShader, bb);
    }

    private static void drawDialTicks(float y, float rIn, float rOut, int count, float spin,
                                      int r, int g, int b, int a) {
        if (a <= 2) return;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < count; i++) {
            float ang = i * Mth.TWO_PI / count + spin;
            float c = Mth.cos(ang), s = Mth.sin(ang);
            float px = -s * 1.4F, pz = c * 1.4F;
            bb.addVertex(c * rIn - px, y, s * rIn - pz).setColor(r, g, b, a);
            bb.addVertex(c * rIn + px, y, s * rIn + pz).setColor(r, g, b, a);
            bb.addVertex(c * rOut + px, y, s * rOut + pz).setColor(r, g, b, 0);
            bb.addVertex(c * rOut - px, y, s * rOut - pz).setColor(r, g, b, 0);
        }
        flush(GameRenderer::getPositionColorShader, bb);
    }

    // 分段径向/纵向双重羽化星河带，杜绝两端切边
    private static void drawStarRiverBand(float y, float length, float halfWidth, float angle,
                                          float drift, int r, int g, int b, int a) {
        if (a <= 2) return;
        RenderSystem.setShaderTexture(0, PenglaiVfxTextures.starfieldNebula());
        float c = Mth.cos(angle), s = Mth.sin(angle);
        int lSegs = 6;
        int wSegs = 4;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int li = 0; li < lSegs; li++) {
            float lt0 = li / (float) lSegs;
            float lt1 = (li + 1) / (float) lSegs;
            float x0 = Mth.lerp(lt0, -length, length);
            float x1 = Mth.lerp(lt1, -length, length);
            float lf0 = Mth.sin(lt0 * Mth.PI);
            float lf1 = Mth.sin(lt1 * Mth.PI);
            for (int wi = 0; wi < wSegs; wi++) {
                float wt0 = wi / (float) wSegs;
                float wt1 = (wi + 1) / (float) wSegs;
                float z0 = Mth.lerp(wt0, -halfWidth, halfWidth);
                float z1 = Mth.lerp(wt1, -halfWidth, halfWidth);
                float wf0 = Mth.sin(wt0 * Mth.PI);
                float wf1 = Mth.sin(wt1 * Mth.PI);
                bb.addVertex(x0 * c - z0 * s, y, x0 * s + z0 * c).setUv(drift + lt0 * 3.0F, wt0).setColor(r, g, b, (int) (a * lf0 * wf0));
                bb.addVertex(x1 * c - z0 * s, y, x1 * s + z0 * c).setUv(drift + lt1 * 3.0F, wt0).setColor(r, g, b, (int) (a * lf1 * wf0));
                bb.addVertex(x1 * c - z1 * s, y, x1 * s + z1 * c).setUv(drift + lt1 * 3.0F, wt1).setColor(r, g, b, (int) (a * lf1 * wf1));
                bb.addVertex(x0 * c - z1 * s, y, x0 * s + z1 * c).setUv(drift + lt0 * 3.0F, wt1).setColor(r, g, b, (int) (a * lf0 * wf1));
            }
        }
        flush(GameRenderer::getPositionTexColorShader, bb);
    }

    private static void drawCylinderMistWall(float radius, float yBot, float yTop, int segs,
                                             float spin, int r, int g, int b, int a) {
        if (a <= 2) return;
        RenderSystem.setShaderTexture(0, PenglaiVfxTextures.waterCausticTile());
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0; i < segs; i++) {
            float a0 = i * Mth.TWO_PI / segs;
            float a1 = (i + 1) * Mth.TWO_PI / segs;
            float u0 = (float) i / segs * 4.0F + spin;
            float u1 = (float) (i + 1) / segs * 4.0F + spin;
            bb.addVertex(Mth.cos(a0) * radius, yBot, Mth.sin(a0) * radius).setUv(u0, 0.0F).setColor(r, g, b, a);
            bb.addVertex(Mth.cos(a1) * radius, yBot, Mth.sin(a1) * radius).setUv(u1, 0.0F).setColor(r, g, b, a);
            bb.addVertex(Mth.cos(a1) * radius, yTop, Mth.sin(a1) * radius).setUv(u1, 1.5F).setColor(r, g, b, 0);
            bb.addVertex(Mth.cos(a0) * radius, yTop, Mth.sin(a0) * radius).setUv(u0, 1.5F).setColor(r, g, b, 0);
        }
        flush(GameRenderer::getPositionTexColorShader, bb);
    }

    private static void drawVerticalSkyBeams(int count, float radius, float yBot, float yTop,
                                             float halfWidth, float spin,
                                             int r, int g, int b, int a) {
        if (a <= 2) return;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < count; i++) {
            float ang = i * Mth.TWO_PI / count + spin;
            float cx = Mth.cos(ang) * radius;
            float cz = Mth.sin(ang) * radius;
            float tx = -Mth.sin(ang) * halfWidth;
            float tz = Mth.cos(ang) * halfWidth;
            bb.addVertex(cx - tx, yBot, cz - tz).setColor(r, g, b, 0);
            bb.addVertex(cx + tx, yBot, cz + tz).setColor(r, g, b, 0);
            bb.addVertex(cx + tx, yTop, cz + tz).setColor(r, g, b, a);
            bb.addVertex(cx - tx, yTop, cz - tz).setColor(r, g, b, a);
        }
        flush(GameRenderer::getPositionColorShader, bb);
    }

    private static void drawSkyStarGlints(float y, float spread, int count, float time,
                                          int r, int g, int b, int a) {
        if (a <= 2) return;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < count; i++) {
            float seed = i * 2.39996F;
            float rad = (float) Math.sqrt((i + 0.5F) / count) * spread;
            float cx = Mth.cos(seed) * rad;
            float cz = Mth.sin(seed) * rad;
            float pulse = 0.45F + 0.55F * Mth.sin(time * 0.25F + i * 1.7F);
            float sz = 1.4F + (i % 3) * 0.9F;
            int pa = (int) (a * pulse);
            bb.addVertex(cx - sz, y, cz - sz).setColor(r, g, b, pa);
            bb.addVertex(cx + sz, y, cz - sz).setColor(r, g, b, pa);
            bb.addVertex(cx + sz, y, cz + sz).setColor(r, g, b, pa);
            bb.addVertex(cx - sz, y, cz + sz).setColor(r, g, b, pa);
        }
        flush(GameRenderer::getPositionColorShader, bb);
    }

    private static void drawSkyRadialBolt(float y, float len, float phase,
                                          int r, int g, int b, int a) {
        if (a <= 2) return;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < 4; i++) {
            float ang = i * Mth.HALF_PI + phase;
            float c = Mth.cos(ang), s = Mth.sin(ang);
            float px = -s * 2.4F, pz = c * 2.4F;
            bb.addVertex(-px, y, -pz).setColor(r, g, b, a);
            bb.addVertex(px, y, pz).setColor(r, g, b, a);
            bb.addVertex(c * len + px, y + 3.0F, s * len + pz).setColor(r, g, b, 0);
            bb.addVertex(c * len - px, y + 3.0F, s * len - pz).setColor(r, g, b, 0);
        }
        flush(GameRenderer::getPositionColorShader, bb);
    }

    private static void flush(java.util.function.Supplier<net.minecraft.client.renderer.ShaderInstance> shader,
                              BufferBuilder bb) {
        MeshData mesh = bb.build();
        if (mesh == null) {
            return;
        }
        RenderSystem.setShader(shader);
        BufferUploader.drawWithShader(mesh);
    }

    public static void clearAll() {
        for (int i = 0; i < MAX_SOURCES; i++) {
            SOURCES[i].active = false;
        }
        skyFlashAlpha = 0.0F;
        skyFlashTicks = 0;
        cursor = 0;
    }
}
