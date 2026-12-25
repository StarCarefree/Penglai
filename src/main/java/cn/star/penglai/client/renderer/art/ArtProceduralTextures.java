package cn.star.penglai.client.renderer.art;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// 纯内存生成高清仙纹纹理，避免缺失资源紫黑块且不占用外部共享资产目录
public final class ArtProceduralTextures {
    private static final ResourceLocation SAFE_FALLBACK_TEX = Penglai.id("textures/entity/space_rift_glow.png");
    private static final Map<String, TextureEntry> CACHE = new ConcurrentHashMap<>();

    private record TextureEntry(ResourceLocation location, RenderType emissiveType) {
    }

    private ArtProceduralTextures() {
    }

    public static ResourceLocation softGlow() {
        return getOrCreate("art_soft_glow", 128, ArtProceduralTextures::paintSoftGlow).location;
    }

    public static RenderType softGlowType() {
        return getOrCreate("art_soft_glow", 128, ArtProceduralTextures::paintSoftGlow).emissiveType;
    }

    public static ResourceLocation taijiArray() {
        return getOrCreate("art_taiji_array", 256, ArtProceduralTextures::paintTaijiArray).location;
    }

    public static RenderType taijiArrayType() {
        return getOrCreate("art_taiji_array", 256, ArtProceduralTextures::paintTaijiArray).emissiveType;
    }

    public static ResourceLocation immortalArray() {
        return getOrCreate("art_immortal_array", 256, ArtProceduralTextures::paintImmortalArray).location;
    }

    public static RenderType immortalArrayType() {
        return getOrCreate("art_immortal_array", 256, ArtProceduralTextures::paintImmortalArray).emissiveType;
    }

    public static ResourceLocation swordSlash() {
        return getOrCreate("art_sword_slash", 128, ArtProceduralTextures::paintSwordSlash).location;
    }

    public static RenderType swordSlashType() {
        return getOrCreate("art_sword_slash", 128, ArtProceduralTextures::paintSwordSlash).emissiveType;
    }

    public static ResourceLocation lotusPetal() {
        return getOrCreate("art_lotus_petal", 128, ArtProceduralTextures::paintLotusPetal).location;
    }

    public static RenderType lotusPetalType() {
        return getOrCreate("art_lotus_petal", 128, ArtProceduralTextures::paintLotusPetal).emissiveType;
    }

    public static ResourceLocation waveCrest() {
        return getOrCreate("art_wave_crest", 128, ArtProceduralTextures::paintWaveCrest).location;
    }

    public static RenderType waveCrestType() {
        return getOrCreate("art_wave_crest", 128, ArtProceduralTextures::paintWaveCrest).emissiveType;
    }

    public static ResourceLocation dingSeal() {
        return getOrCreate("art_ding_seal", 256, ArtProceduralTextures::paintDingSeal).location;
    }

    public static RenderType dingSealType() {
        return getOrCreate("art_ding_seal", 256, ArtProceduralTextures::paintDingSeal).emissiveType;
    }

    public static ResourceLocation starSigil() {
        return getOrCreate("art_star_sigil", 128, ArtProceduralTextures::paintStarSigil).location;
    }

    public static RenderType starSigilType() {
        return getOrCreate("art_star_sigil", 128, ArtProceduralTextures::paintStarSigil).emissiveType;
    }

    public static ResourceLocation lightningStreak() {
        return getOrCreate("art_lightning_streak", 128, ArtProceduralTextures::paintLightningStreak).location;
    }

    public static RenderType lightningStreakType() {
        return getOrCreate("art_lightning_streak", 128, ArtProceduralTextures::paintLightningStreak).emissiveType;
    }

    public static void clearCache() {
        releaseAll();
    }

    public static void releaseAll() {
        if (CACHE.isEmpty()) {
            return;
        }
        List<ResourceLocation> toRelease = new ArrayList<>(CACHE.size());
        for (TextureEntry entry : CACHE.values()) {
            if (!SAFE_FALLBACK_TEX.equals(entry.location)) {
                toRelease.add(entry.location);
            }
        }
        CACHE.clear();
        if (toRelease.isEmpty()) {
            return;
        }
        Runnable releaseTask = () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getTextureManager() == null) {
                return;
            }
            var tm = mc.getTextureManager();
            for (ResourceLocation loc : toRelease) {
                tm.release(loc);
            }
        };
        // GPU 纹理销毁必须在渲染线程执行
        if (RenderSystem.isOnRenderThread()) {
            releaseTask.run();
        } else {
            RenderSystem.recordRenderCall(releaseTask::run);
        }
    }

    @FunctionalInterface
    private interface Painter {
        void paint(NativeImage image, int size);
    }

    private static TextureEntry getOrCreate(String key, int size, Painter painter) {
        TextureEntry existing = CACHE.get(key);
        if (existing != null) {
            return existing;
        }
        if (!RenderSystem.isOnRenderThread()) {
            return new TextureEntry(SAFE_FALLBACK_TEX, ClientRenderCaches.translucentEmissive(SAFE_FALLBACK_TEX));
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getTextureManager() == null) {
            return new TextureEntry(SAFE_FALLBACK_TEX, ClientRenderCaches.translucentEmissive(SAFE_FALLBACK_TEX));
        }
        return CACHE.computeIfAbsent(key, k -> {
            NativeImage img = new NativeImage(size, size, true);
            DynamicTexture tex = null;
            try {
                painter.paint(img, size);
                tex = new DynamicTexture(img);
                tex.setFilter(true, false);
                ResourceLocation loc = Penglai.id("dynamic/" + k);
                mc.getTextureManager().register(loc, tex);
                return new TextureEntry(loc, ClientRenderCaches.translucentEmissive(loc));
            } catch (RuntimeException e) {
                if (tex != null) {
                    tex.close();
                } else {
                    img.close();
                }
                return new TextureEntry(SAFE_FALLBACK_TEX, ClientRenderCaches.translucentEmissive(SAFE_FALLBACK_TEX));
            }
        });
    }

    private static int argb(int a, int r, int g, int b) {
        // NativeImage.setPixelRGBA 实际按 ABGR 内存序写入
        int ca = Mth.clamp(a, 0, 255);
        int cr = Mth.clamp(r, 0, 255);
        int cg = Mth.clamp(g, 0, 255);
        int cb = Mth.clamp(b, 0, 255);
        return (ca << 24) | (cb << 16) | (cg << 8) | cr;
    }

    private static void paintSoftGlow(NativeImage img, int size) {
        float half = (size - 1) * 0.5F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = (x - half) / half;
                float dy = (y - half) / half;
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                float a = d >= 1.0F ? 0.0F : (float) Math.pow(1.0F - d, 2.2);
                img.setPixelRGBA(x, y, argb((int) (a * 255), 255, 255, 255));
            }
        }
    }

    private static void paintTaijiArray(NativeImage img, int size) {
        float half = (size - 1) * 0.5F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float u = (x - half) / half;
                float v = (y - half) / half;
                float r = (float) Math.sqrt(u * u + v * v);
                if (r > 1.0F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float angle = (float) Math.atan2(v, u);
                float alpha = 0.0F;
                float shade = 1.0F;

                if (ring(r, 0.94F, 0.028F) || ring(r, 0.80F, 0.018F) || ring(r, 0.56F, 0.020F)) {
                    alpha = Math.max(alpha, 0.95F);
                }
                if (r > 0.80F && r < 0.94F) {
                    float spoke = Math.abs(Mth.sin(angle * 8.0F));
                    if (spoke < 0.08F) {
                        alpha = Math.max(alpha, 0.85F);
                    }
                    // 八卦三爻短横纹
                    float sector = (float) ((angle + Math.PI) / (Math.PI * 0.25));
                    float local = sector - (float) Math.floor(sector);
                    if (local > 0.22F && local < 0.78F) {
                        int idx = ((int) Math.floor(sector)) & 7;
                        for (int bar = 0; bar < 3; bar++) {
                            float br = 0.83F + bar * 0.036F;
                            if (Math.abs(r - br) < 0.009F) {
                                boolean broken = ((idx >> bar) & 1) == 1;
                                if (!broken || Math.abs(local - 0.5F) > 0.07F) {
                                    alpha = Math.max(alpha, 0.82F);
                                }
                            }
                        }
                    }
                }
                if (r < 0.54F) {
                    float upperDist = (float) Math.hypot(u, v + 0.27F);
                    float lowerDist = (float) Math.hypot(u, v - 0.27F);
                    boolean yang = u >= 0.0F;
                    if (upperDist < 0.27F) {
                        yang = true;
                    } else if (lowerDist < 0.27F) {
                        yang = false;
                    }
                    alpha = Math.max(alpha, 0.56F);
                    shade = yang ? 1.0F : 0.22F;
                    if (upperDist < 0.072F) {
                        shade = 0.18F;
                        alpha = 0.92F;
                    } else if (lowerDist < 0.072F) {
                        shade = 1.0F;
                        alpha = 0.92F;
                    }
                    if (Math.abs(r - 0.54F) < 0.015F) {
                        alpha = 0.95F;
                        shade = 1.0F;
                    }
                }
                int c = (int) (shade * 255);
                img.setPixelRGBA(x, y, argb((int) (alpha * 255), c, c, c));
            }
        }
    }

    private static void paintImmortalArray(NativeImage img, int size) {
        float half = (size - 1) * 0.5F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float u = (x - half) / half;
                float v = (y - half) / half;
                float r = (float) Math.sqrt(u * u + v * v);
                if (r > 1.0F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float angle = (float) Math.atan2(v, u);
                float alpha = 0.0F;
                if (ring(r, 0.95F, 0.025F) || ring(r, 0.85F, 0.016F) || ring(r, 0.62F, 0.020F) || ring(r, 0.28F, 0.018F)) {
                    alpha = 0.95F;
                }
                // 八芒莲花几何外环
                float petal = 0.72F + 0.12F * Mth.cos(angle * 8.0F);
                if (Math.abs(r - petal) < 0.020F) {
                    alpha = Math.max(alpha, 0.90F);
                }
                // 交错双正方形星阵
                float sq1 = Math.max(Math.abs(u), Math.abs(v));
                float ru = (u + v) * 0.7071F;
                float rv = (u - v) * 0.7071F;
                float sq2 = Math.max(Math.abs(ru), Math.abs(rv));
                if (Math.abs(sq1 - 0.58F) < 0.018F || Math.abs(sq2 - 0.58F) < 0.018F) {
                    alpha = Math.max(alpha, 0.88F);
                }
                if (r < 0.26F) {
                    alpha = Math.max(alpha, (1.0F - r / 0.26F) * 0.45F);
                }
                if (r > 0.85F && r < 0.95F && Math.abs(Mth.sin(angle * 16.0F)) < 0.12F) {
                    alpha = Math.max(alpha, 0.75F);
                }
                img.setPixelRGBA(x, y, argb((int) (alpha * 255), 255, 255, 255));
            }
        }
    }

    private static void paintSwordSlash(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            float v = y / (float) (size - 1);
            for (int x = 0; x < size; x++) {
                float u = x / (float) (size - 1);
                float arc = 1.0F - Math.abs(v - 0.5F) * 2.0F;
                float widthProfile = (float) Math.pow(Math.max(0.0F, arc), 0.75);
                float distFromFront = Math.abs(u - (0.35F + 0.45F * widthProfile));
                float thickness = 0.06F + 0.26F * widthProfile;
                float a = distFromFront >= thickness ? 0.0F : (float) Math.pow(1.0F - distFromFront / thickness, 1.5);
                a *= widthProfile;
                float core = Math.max(0.0F, 1.0F - distFromFront / 0.08F);
                int r = (int) Mth.lerp(core, 210, 255);
                img.setPixelRGBA(x, y, argb((int) (a * 255), r, 255, 255));
            }
        }
    }

    private static void paintLotusPetal(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            float v = y / (float) (size - 1);
            float halfWidth = (float) Math.sin(v * Math.PI) * (0.34F + 0.16F * (1.0F - v));
            for (int x = 0; x < size; x++) {
                float u = Math.abs((x / (float) (size - 1)) - 0.5F);
                if (u > halfWidth) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float edge = 1.0F - (u / Math.max(0.001F, halfWidth));
                float vein = (Math.abs(u) < 0.025F || Math.abs(u - halfWidth * 0.48F) < 0.015F) ? 0.25F : 0.0F;
                float rim = edge < 0.18F ? 0.35F : 0.0F;
                float bright = Mth.clamp(0.68F + (1.0F - v) * 0.22F + vein + rim, 0.0F, 1.0F);
                float alpha = Mth.clamp(0.65F + edge * 0.30F + rim * 0.4F, 0.0F, 0.95F);
                int c = (int) (bright * 255);
                img.setPixelRGBA(x, y, argb((int) (alpha * 255), c, c, c));
            }
        }
    }

    private static void paintWaveCrest(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            float v = y / (float) (size - 1);
            for (int x = 0; x < size; x++) {
                float u = x / (float) (size - 1);
                float wave = 0.12F * Mth.sin(u * Mth.TWO_PI * 3.0F) + 0.06F * Mth.sin(u * Mth.TWO_PI * 7.0F);
                float crest = Mth.clamp(1.0F - Math.abs(v - (0.82F + wave)) * 5.2F, 0.0F, 1.0F);
                float body = Mth.clamp(1.0F - v * 0.72F, 0.0F, 1.0F) * (0.55F + 0.20F * Mth.sin((u + v * 0.6F) * Mth.TWO_PI * 4.0F));
                float a = Math.max(body * 0.85F, crest);
                int c = (int) Mth.lerp(crest, 165, 255);
                img.setPixelRGBA(x, y, argb((int) (a * 255), c, 245, 255));
            }
        }
    }

    private static void paintDingSeal(NativeImage img, int size) {
        float half = (size - 1) * 0.5F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float u = (x - half) / half;
                float v = (y - half) / half;
                float absU = Math.abs(u);
                float absV = Math.abs(v);
                float r = (float) Math.hypot(u, v);
                float a = 0.0F;

                if (ring(r, 0.94F, 0.025F) || ring(r, 0.82F, 0.015F)) {
                    a = 0.95F;
                }
                if (absU < 0.64F && absV < 0.64F) {
                    if (Math.abs(absU - 0.60F) < 0.035F || Math.abs(absV - 0.60F) < 0.035F) {
                        a = Math.max(a, 0.92F);
                    }
                    // 简洁古篆「定」字结构
                    boolean dot = absU < 0.045F && v > -0.46F && v < -0.32F;
                    boolean roofTop = absU < 0.36F && Math.abs(v + 0.26F) < 0.042F;
                    boolean roofL = Math.abs(u + 0.34F) < 0.040F && v > -0.26F && v < -0.10F;
                    boolean roofR = Math.abs(u - 0.34F) < 0.040F && v > -0.26F && v < -0.10F;
                    boolean midBar = absU < 0.24F && Math.abs(v + 0.04F) < 0.042F;
                    boolean spine = absU < 0.045F && v > -0.04F && v < 0.34F;
                    boolean legR = Math.abs(v - 0.14F) < 0.040F && u > 0.0F && u < 0.26F;
                    boolean sweep = v > 0.14F && v < 0.44F && Math.abs(u - (v - 0.14F) * 0.95F + 0.04F) < 0.045F;
                    boolean footL = v > 0.12F && v < 0.44F && Math.abs(u + (v - 0.12F) * 0.85F + 0.08F) < 0.045F;
                    if (dot || roofTop || roofL || roofR || midBar || spine || legR || sweep || footL) {
                        a = 1.0F;
                    }
                }
                img.setPixelRGBA(x, y, argb((int) (a * 255), 255, 255, 255));
            }
        }
    }

    private static void paintStarSigil(NativeImage img, int size) {
        float half = (size - 1) * 0.5F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float u = Math.abs((x - half) / half);
                float v = Math.abs((y - half) / half);
                float cross = Math.max(
                        Math.max(0.0F, 1.0F - u * 8.0F) * Math.max(0.0F, 1.0F - v),
                        Math.max(0.0F, 1.0F - v * 8.0F) * Math.max(0.0F, 1.0F - u)
                );
                float glow = Math.max(0.0F, 1.0F - (float) Math.hypot(u, v) * 1.4F);
                float a = Mth.clamp(cross + glow * glow * 0.8F, 0.0F, 1.0F);
                img.setPixelRGBA(x, y, argb((int) (a * 255), 255, 255, 255));
            }
        }
    }

    private static void paintLightningStreak(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            float v = y / (float) (size - 1);
            float zig = 0.5F + 0.14F * Mth.sin(v * Mth.TWO_PI * 4.5F) + 0.07F * Mth.sin(v * Mth.TWO_PI * 11.0F);
            for (int x = 0; x < size; x++) {
                float u = x / (float) (size - 1);
                float d = Math.abs(u - zig);
                float a = d > 0.24F ? 0.0F : (float) Math.pow(1.0F - d / 0.24F, 1.8);
                int r = (int) Mth.lerp(Math.max(0.0F, 1.0F - d / 0.06F), 205, 255);
                img.setPixelRGBA(x, y, argb((int) (a * 255), r, 235, 255));
            }
        }
    }

    private static boolean ring(float r, float target, float halfWidth) {
        return Math.abs(r - target) <= halfWidth;
    }
}
