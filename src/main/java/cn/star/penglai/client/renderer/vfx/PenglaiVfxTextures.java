package cn.star.penglai.client.renderer.vfx;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PenglaiVfxTextures {
    private static final ResourceLocation SAFE_FALLBACK_TEX = Penglai.id("textures/entity/space_rift_glow.png");
    private static final Map<String, TextureEntry> CACHE = new ConcurrentHashMap<>();
    private static volatile int cachedGeneration = -1;

    private record TextureEntry(ResourceLocation location, boolean procedural) {
    }

    @FunctionalInterface
    private interface Painter {
        void paint(NativeImage img, int size);
    }

    private PenglaiVfxTextures() {
    }

    public static ResourceLocation radialAura() {
        return getOrCreate("vfx_radial_aura", 256, PenglaiVfxTextures::paintRadialAura);
    }

    public static ResourceLocation inkCloudTile() {
        return getOrCreate("vfx_ink_cloud_tile", 256, PenglaiVfxTextures::paintInkCloudTile);
    }

    public static ResourceLocation energyRibbonTile() {
        return getOrCreate("vfx_energy_ribbon_tile", 256, PenglaiVfxTextures::paintEnergyRibbonTile);
    }

    public static ResourceLocation slashArc() {
        return getOrCreate("vfx_slash_arc", 256, PenglaiVfxTextures::paintSlashArc);
    }

    public static ResourceLocation arrayOuterRing() {
        return getOrCreate("vfx_array_outer_ring", 512, PenglaiVfxTextures::paintArrayOuterRing);
    }

    public static ResourceLocation arrayBaguaInner() {
        return getOrCreate("vfx_array_bagua_inner", 512, PenglaiVfxTextures::paintArrayBaguaInner);
    }

    public static ResourceLocation waterCausticTile() {
        return getOrCreate("vfx_water_caustic_tile", 256, PenglaiVfxTextures::paintWaterCausticTile);
    }

    public static ResourceLocation flameSilkTile() {
        return getOrCreate("vfx_flame_silk_tile", 256, PenglaiVfxTextures::paintFlameSilkTile);
    }

    public static ResourceLocation lotusPetalJade() {
        return getOrCreate("vfx_lotus_petal_jade", 256, PenglaiVfxTextures::paintLotusPetalJade);
    }

    public static ResourceLocation starfieldNebula() {
        return getOrCreate("vfx_starfield_nebula", 512, PenglaiVfxTextures::paintStarfieldNebula);
    }

    public static ResourceLocation frostCrystal() {
        return getOrCreate("vfx_frost_crystal", 256, PenglaiVfxTextures::paintFrostCrystal);
    }

    public static ResourceLocation sigilTalisman() {
        return getOrCreate("vfx_sigil_talisman", 256, PenglaiVfxTextures::paintSigilTalisman);
    }

    private static void syncGeneration() {
        int gen = ClientRenderCaches.resourceGeneration();
        if (cachedGeneration != gen) {
            releaseAll();
            cachedGeneration = gen;
        }
    }

    private static ResourceLocation getOrCreate(String name, int size, Painter painter) {
        syncGeneration();
        TextureEntry existing = CACHE.get(name);
        if (existing != null) {
            return existing.location;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getResourceManager() == null) {
            return SAFE_FALLBACK_TEX;
        }
        // 双轨加载：美术精绘 PNG 存在时优先直读，否则走高质量无缝程序化兜底
        ResourceLocation diskPath = Penglai.id("textures/vfx/" + name + ".png");
        if (mc.getResourceManager().getResource(diskPath).isPresent()) {
            TextureEntry entry = new TextureEntry(diskPath, false);
            CACHE.put(name, entry);
            return diskPath;
        }
        if (!RenderSystem.isOnRenderThread()) {
            return SAFE_FALLBACK_TEX;
        }
        NativeImage image = null;
        try {
            image = new NativeImage(size, size, true);
            painter.paint(image, size);
            DynamicTexture dynamic = new DynamicTexture(image);
            image = null;
            ResourceLocation registered = mc.getTextureManager().register("penglai_vfx_" + name, dynamic);
            CACHE.put(name, new TextureEntry(registered, true));
            return registered;
        } catch (Throwable ignored) {
            if (image != null) {
                image.close();
            }
            return SAFE_FALLBACK_TEX;
        }
    }

    public static void releaseAll() {
        if (CACHE.isEmpty()) {
            return;
        }
        List<ResourceLocation> toRelease = new ArrayList<>();
        for (TextureEntry entry : CACHE.values()) {
            if (entry.procedural && !SAFE_FALLBACK_TEX.equals(entry.location)) {
                toRelease.add(entry.location);
            }
        }
        CACHE.clear();
        if (toRelease.isEmpty()) {
            return;
        }
        Runnable task = () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) {
                return;
            }
            var tm = mc.getTextureManager();
            for (ResourceLocation loc : toRelease) {
                tm.release(loc);
            }
        };
        if (RenderSystem.isOnRenderThread()) {
            task.run();
        } else {
            RenderSystem.recordRenderCall(task::run);
        }
    }

    private static int abgr(int lum, int alpha) {
        int l = Mth.clamp(lum, 0, 255);
        int a = Mth.clamp(alpha, 0, 255);
        return (a << 24) | (l << 16) | (l << 8) | l;
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = Mth.clamp((x - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static float hash2(int x, int y, int period) {
        int wx = Math.floorMod(x, period);
        int wy = Math.floorMod(y, period);
        int h = wx * 374761393 + wy * 668265263 + period * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= (h >>> 16);
        return (h & 0xFFFF) / 65535.0F;
    }

    private static float tileNoise(float u, float v, int period) {
        float fx = u * period;
        float fy = v * period;
        int x0 = Mth.floor(fx);
        int y0 = Mth.floor(fy);
        float tx = fx - x0;
        float ty = fy - y0;
        float sx = tx * tx * (3.0F - 2.0F * tx);
        float sy = ty * ty * (3.0F - 2.0F * ty);
        float n00 = hash2(x0, y0, period);
        float n10 = hash2(x0 + 1, y0, period);
        float n01 = hash2(x0, y0 + 1, period);
        float n11 = hash2(x0 + 1, y0 + 1, period);
        float nx0 = Mth.lerp(sx, n00, n10);
        float nx1 = Mth.lerp(sx, n01, n11);
        return Mth.lerp(sy, nx0, nx1);
    }

    private static float tileFbm(float u, float v, int basePeriod) {
        float sum = 0.0F;
        float amp = 0.52F;
        int p = basePeriod;
        for (int o = 0; o < 4; o++) {
            sum += amp * tileNoise(u, v, p);
            p *= 2;
            amp *= 0.5F;
        }
        return sum;
    }

    private static float edgeMarginAlpha(int x, int y, int size, int pad) {
        int d = Math.min(Math.min(x, size - 1 - x), Math.min(y, size - 1 - y));
        if (d < pad) {
            return 0.0F;
        }
        return smoothstep(pad, pad + 8.0F, d);
    }

    private static void paintRadialAura(NativeImage img, int size) {
        float inv = 1.0F / (size - 1);
        for (int y = 0; y < size; y++) {
            float ny = (y * inv - 0.5F) * 2.0F;
            for (int x = 0; x < size; x++) {
                float nx = (x * inv - 0.5F) * 2.0F;
                float r = Mth.sqrt(nx * nx + ny * ny);
                float a;
                if (r >= 0.94F) {
                    a = 0.0F;
                } else {
                    float g = (float) Math.exp(-r * r * 3.8F);
                    float c = 1.0F - smoothstep(0.0F, 0.94F, r);
                    a = g * 0.62F + c * c * 0.38F;
                }
                int lum = (int) (205 + 50 * (1.0F - Math.min(1.0F, r)));
                img.setPixelRGBA(x, y, abgr(lum, (int) (a * 255.0F)));
            }
        }
    }

    private static void paintInkCloudTile(NativeImage img, int size) {
        float inv = 1.0F / size;
        for (int y = 0; y < size; y++) {
            float v = y * inv;
            for (int x = 0; x < size; x++) {
                float u = x * inv;
                float n1 = tileFbm(u, v, 4);
                float n2 = tileFbm(u + n1 * 0.22F, v - n1 * 0.16F, 8);
                float wisp = Mth.clamp(n1 * 0.55F + n2 * 0.45F, 0.0F, 1.0F);
                float alpha = smoothstep(0.18F, 0.88F, wisp);
                int lum = (int) Mth.lerp(wisp, 165.0F, 245.0F);
                img.setPixelRGBA(x, y, abgr(lum, (int) (alpha * 225.0F)));
            }
        }
    }

    private static void paintEnergyRibbonTile(NativeImage img, int size) {
        float inv = 1.0F / size;
        for (int y = 0; y < size; y++) {
            float v = y * inv;
            for (int x = 0; x < size; x++) {
                float u = x * inv;
                float sideMask = smoothstep(0.08F, 0.36F, u) * smoothstep(0.08F, 0.36F, 1.0F - u);
                if (sideMask <= 0.001F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float center = 1.0F - Math.abs(u - 0.5F) * 2.0F;
                float silk = tileFbm(u * 2.0F, v, 4);
                float strands = 0.5F + 0.5F * Mth.sin((u * 10.0F + silk * 1.9F) * Mth.TWO_PI);
                strands = strands * strands;
                float flow = 0.55F + 0.45F * Mth.sin((v * 2.0F + silk * 1.2F) * Mth.TWO_PI);
                float core = (float) Math.pow(center, 2.2F) * 0.72F;
                float val = Mth.clamp(core + strands * 0.42F * flow, 0.0F, 1.0F);
                float alpha = sideMask * val;
                int lum = (int) Mth.lerp(Mth.clamp(core + strands * 0.35F, 0.0F, 1.0F), 185.0F, 255.0F);
                img.setPixelRGBA(x, y, abgr(lum, (int) (alpha * 255.0F)));
            }
        }
    }

    private static void paintSlashArc(NativeImage img, int size) {
        float inv = 1.0F / (size - 1);
        for (int y = 0; y < size; y++) {
            float v = y * inv;
            for (int x = 0; x < size; x++) {
                float u = x * inv;
                float margin = edgeMarginAlpha(x, y, size, 12);
                if (margin <= 0.0F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                // 外缘锐亮白刃 + 后缘拖曳羽化丝尾
                float arch = 0.78F - 0.44F * (float) Math.pow((u - 0.5F) * 2.0F, 2.0F);
                float dist = arch - v;
                float taper = smoothstep(0.05F, 0.42F, u) * smoothstep(0.05F, 0.42F, 1.0F - u);
                if (dist < -0.05F || dist > 0.42F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float leading = dist >= 0.0F ? (float) Math.exp(-dist * 18.0F) : (float) Math.exp(-(-dist) * 58.0F);
                float trail = dist > 0.0F ? smoothstep(0.42F, 0.02F, dist) : 0.0F;
                float streak = 0.75F + 0.25F * tileFbm(u * 1.5F, v * 2.0F, 6);
                float alpha = margin * taper * Mth.clamp(leading * 0.95F + trail * trail * 0.55F * streak, 0.0F, 1.0F);
                int lum = (int) Mth.lerp(Mth.clamp(leading, 0.0F, 1.0F), 192.0F, 255.0F);
                img.setPixelRGBA(x, y, abgr(lum, (int) (alpha * 255.0F)));
            }
        }
    }

    private static float strokeRing(float r, float target, float halfWidth) {
        return 1.0F - smoothstep(halfWidth * 0.35F, halfWidth, Math.abs(r - target));
    }

    private static void paintArrayOuterRing(NativeImage img, int size) {
        float inv = 1.0F / (size - 1);
        for (int y = 0; y < size; y++) {
            float ny = (y * inv - 0.5F) * 2.0F;
            for (int x = 0; x < size; x++) {
                float nx = (x * inv - 0.5F) * 2.0F;
                float r = Mth.sqrt(nx * nx + ny * ny);
                if (r > 0.96F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float ang = (float) Math.atan2(ny, nx);
                float a = 0.0F;
                a = Math.max(a, strokeRing(r, 0.90F, 0.012F));
                a = Math.max(a, strokeRing(r, 0.855F, 0.006F) * 0.78F);
                a = Math.max(a, strokeRing(r, 0.72F, 0.009F) * 0.9F);
                a = Math.max(a, strokeRing(r, 0.68F, 0.005F) * 0.55F);

                // 十二地支细刻度与星点
                float sector = (ang + Mth.PI) * (12.0F / Mth.TWO_PI);
                float fSec = Math.abs(sector - Math.round(sector));
                if (r >= 0.725F && r <= 0.848F && fSec < 0.032F) {
                    a = Math.max(a, 0.85F * (1.0F - fSec / 0.032F));
                }
                float starDist = Mth.sqrt((r - 0.785F) * (r - 0.785F) + (fSec * 0.41F) * (fSec * 0.41F));
                if (starDist < 0.032F) {
                    a = Math.max(a, 0.95F * (1.0F - smoothstep(0.008F, 0.032F, starDist)));
                }
                // 36 段云雷回纹细弧
                float minor = (ang + Mth.PI) * (36.0F / Mth.TWO_PI);
                float fMin = minor - Mth.floor(minor);
                if (r >= 0.86F && r <= 0.895F) {
                    if (Math.abs(fMin - 0.5F) < 0.06F) {
                        a = Math.max(a, 0.60F);
                    }
                    float wave = 0.878F + 0.012F * (fMin < 0.5F ? 1.0F : -1.0F);
                    a = Math.max(a, strokeRing(r, wave, 0.005F) * 0.62F);
                }
                float fade = 1.0F - smoothstep(0.92F, 0.96F, r);
                img.setPixelRGBA(x, y, abgr(248, (int) (a * fade * 255.0F)));
            }
        }
    }

    private static void paintArrayBaguaInner(NativeImage img, int size) {
        float inv = 1.0F / (size - 1);
        for (int y = 0; y < size; y++) {
            float ny = (y * inv - 0.5F) * 2.0F;
            for (int x = 0; x < size; x++) {
                float nx = (x * inv - 0.5F) * 2.0F;
                float r = Mth.sqrt(nx * nx + ny * ny);
                if (r > 0.94F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float ang = (float) Math.atan2(ny, nx);
                float a = 0.0F;
                a = Math.max(a, strokeRing(r, 0.84F, 0.010F));
                a = Math.max(a, strokeRing(r, 0.58F, 0.008F) * 0.85F);
                a = Math.max(a, strokeRing(r, 0.34F, 0.009F) * 0.92F);

                // 留白阴阳鱼 S 线描（绝不做实心大饼）
                if (r <= 0.34F) {
                    float dTop = Mth.sqrt(nx * nx + (ny - 0.17F) * (ny - 0.17F));
                    float dBot = Mth.sqrt(nx * nx + (ny + 0.17F) * (ny + 0.17F));
                    if (nx >= 0.0F && ny <= 0.0F || Math.abs(ny) <= 0.17F) {
                        a = Math.max(a, strokeRing(dBot, 0.17F, 0.009F) * 0.92F);
                    }
                    if (nx <= 0.0F && ny >= 0.0F || Math.abs(ny) <= 0.17F) {
                        a = Math.max(a, strokeRing(dTop, 0.17F, 0.009F) * 0.92F);
                    }
                    if (dTop < 0.048F) {
                        a = Math.max(a, strokeRing(dTop, 0.038F, 0.009F));
                    }
                    if (dBot < 0.048F) {
                        a = Math.max(a, strokeRing(dBot, 0.038F, 0.009F));
                    }
                }

                // 镂空八卦三爻细线
                if (r >= 0.62F && r <= 0.80F) {
                    float triF = (ang + Mth.PI) * (8.0F / Mth.TWO_PI);
                    int idx = Math.floorMod(Math.round(triF), 8);
                    float localAng = (triF - Math.round(triF)) * (Mth.TWO_PI / 8.0F);
                    if (Math.abs(localAng) < 0.21F) {
                        for (int bit = 0; bit < 3; bit++) {
                            float barR = 0.65F + bit * 0.06F;
                            float bar = strokeRing(r, barR, 0.011F);
                            if (bar > 0.01F) {
                                boolean broken = ((idx >> bit) & 1) == 0;
                                if (!broken || Math.abs(localAng) > 0.045F) {
                                    a = Math.max(a, bar * 0.92F);
                                }
                            }
                        }
                    }
                }
                float fade = 1.0F - smoothstep(0.90F, 0.94F, r);
                img.setPixelRGBA(x, y, abgr(250, (int) (a * fade * 255.0F)));
            }
        }
    }

    private static void paintWaterCausticTile(NativeImage img, int size) {
        float inv = 1.0F / size;
        for (int y = 0; y < size; y++) {
            float v = y * inv;
            for (int x = 0; x < size; x++) {
                float u = x * inv;
                float n1 = tileFbm(u, v, 5);
                float n2 = tileFbm(u + 0.37F, v + 0.19F, 5);
                float ridge1 = 1.0F - Math.abs(n1 * 2.0F - 1.0F);
                float ridge2 = 1.0F - Math.abs(n2 * 2.0F - 1.0F);
                float caustic = (float) Math.pow(ridge1 * 0.55F + ridge2 * 0.45F, 3.0F);
                float ripple = 0.25F + 0.75F * Mth.clamp(caustic * 1.45F, 0.0F, 1.0F);
                int lum = (int) Mth.lerp(Mth.clamp(caustic, 0.0F, 1.0F), 178.0F, 255.0F);
                img.setPixelRGBA(x, y, abgr(lum, (int) (ripple * 215.0F)));
            }
        }
    }

    private static void paintFlameSilkTile(NativeImage img, int size) {
        float inv = 1.0F / size;
        for (int y = 0; y < size; y++) {
            float v = y * inv;
            for (int x = 0; x < size; x++) {
                float u = x * inv;
                float sideMask = smoothstep(0.06F, 0.30F, u) * smoothstep(0.06F, 0.30F, 1.0F - u);
                float warp = tileFbm(u, v, 4);
                float silk = tileFbm(u * 1.5F + (warp - 0.5F) * 0.26F, v * 1.2F, 6);
                float tongues = (float) Math.pow(Mth.clamp(silk * 1.15F, 0.0F, 1.0F), 1.6F);
                float glow = smoothstep(0.08F, 0.85F, tongues);
                int lum = (int) Mth.lerp(glow, 185.0F, 255.0F);
                img.setPixelRGBA(x, y, abgr(lum, (int) (sideMask * glow * 250.0F)));
            }
        }
    }

    private static void paintLotusPetalJade(NativeImage img, int size) {
        float inv = 1.0F / (size - 1);
        for (int y = 0; y < size; y++) {
            float v = 1.0F - y * inv;
            for (int x = 0; x < size; x++) {
                float u = (x * inv - 0.5F) * 2.0F;
                float margin = edgeMarginAlpha(x, y, size, 8);
                if (margin <= 0.0F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float widthProfile = Mth.sin(Mth.clamp(v, 0.0F, 1.0F) * Mth.PI) * (0.48F + 0.42F * (1.0F - v * 0.35F));
                float d = Math.abs(u) / Math.max(0.001F, widthProfile);
                if (d >= 1.0F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float edgeSoft = smoothstep(1.0F, 0.72F, d);
                float vein = 0.5F + 0.5F * Mth.sin((Math.abs(u) * 14.0F - v * 4.5F) * Mth.PI);
                vein = (float) Math.pow(vein, 8.0F) * 0.22F;
                float rim = smoothstep(0.68F, 0.96F, d) * 0.28F;
                float tipGlow = smoothstep(0.55F, 0.98F, v) * 0.35F;
                float bodyAlpha = Mth.lerp(v, 0.42F, 0.90F);
                float alpha = margin * edgeSoft * Mth.clamp(bodyAlpha + rim * 0.5F, 0.0F, 1.0F);
                int lum = (int) Mth.clamp(192.0F + 63.0F * (tipGlow + rim + vein), 175.0F, 255.0F);
                img.setPixelRGBA(x, y, abgr(lum, (int) (alpha * 255.0F)));
            }
        }
    }

    private static void paintStarfieldNebula(NativeImage img, int size) {
        float inv = 1.0F / size;
        for (int y = 0; y < size; y++) {
            float v = y * inv;
            for (int x = 0; x < size; x++) {
                float u = x * inv;
                float neb = tileFbm(u, v, 3);
                float swirl = tileFbm(u + neb * 0.25F, v + neb * 0.18F, 6);
                float veil = smoothstep(0.32F, 0.90F, neb * 0.5F + swirl * 0.5F) * 0.52F;

                // 稀疏微星芒（~3% 亮点）
                float h = hash2(x, y, size);
                float star = 0.0F;
                if (h > 0.9945F) {
                    star = 1.0F;
                } else if (h > 0.986F) {
                    star = 0.45F + (h - 0.986F) * 40.0F;
                }
                float alpha = Mth.clamp(veil + star, 0.0F, 1.0F);
                int lum = (int) Mth.lerp(Mth.clamp(star * 1.4F, 0.0F, 1.0F), 196.0F, 255.0F);
                img.setPixelRGBA(x, y, abgr(lum, (int) (alpha * 255.0F)));
            }
        }
    }

    private static void paintFrostCrystal(NativeImage img, int size) {
        float inv = 1.0F / (size - 1);
        for (int y = 0; y < size; y++) {
            float v = y * inv;
            for (int x = 0; x < size; x++) {
                float u = x * inv;
                float margin = edgeMarginAlpha(x, y, size, 8);
                if (margin <= 0.0F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float cx = Math.abs(u - 0.5F) * 2.0F;
                float facet = Math.abs(Mth.sin((u * 3.0F + v * 1.5F) * Mth.PI));
                float frost = (float) Math.pow(tileFbm(u * 1.5F, v * 1.5F, 6), 1.8F);
                float spine = (1.0F - smoothstep(0.0F, 0.14F, cx)) * 0.55F;
                float alpha = margin * Mth.clamp(0.42F + facet * 0.25F + frost * 0.30F + spine * 0.45F, 0.0F, 1.0F);
                int lum = (int) Mth.clamp(200.0F + 55.0F * (spine + facet * 0.45F + frost * 0.35F), 185.0F, 255.0F);
                img.setPixelRGBA(x, y, abgr(lum, (int) (alpha * 255.0F)));
            }
        }
    }

    private static void paintSigilTalisman(NativeImage img, int size) {
        float inv = 1.0F / (size - 1);
        for (int y = 0; y < size; y++) {
            float v = y * inv;
            for (int x = 0; x < size; x++) {
                float u = x * inv;
                float margin = edgeMarginAlpha(x, y, size, 12);
                if (margin <= 0.0F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float cx = Math.abs(u - 0.5F);
                float a = 0.0F;
                // 纤细双框竖幅道符
                if (v >= 0.08F && v <= 0.92F) {
                    if (Math.abs(cx - 0.28F) < 0.014F) {
                        a = Math.max(a, 0.90F);
                    }
                    if (Math.abs(cx - 0.24F) < 0.008F) {
                        a = Math.max(a, 0.65F);
                    }
                }
                if (cx <= 0.28F) {
                    if (Math.abs(v - 0.08F) < 0.014F || Math.abs(v - 0.92F) < 0.014F) {
                        a = Math.max(a, 0.90F);
                    }
                    if (Math.abs(v - 0.22F) < 0.012F || Math.abs(v - 0.78F) < 0.012F) {
                        a = Math.max(a, 0.75F);
                    }
                }
                // 中央极简篆纹笔画
                if (v >= 0.24F && v <= 0.76F && cx <= 0.16F) {
                    float wave = 0.09F * Mth.sin(v * 24.0F);
                    if (Math.abs(u - (0.5F + wave)) < 0.016F) {
                        a = Math.max(a, 0.96F);
                    }
                    if (Math.abs(cx) < 0.010F && v >= 0.30F && v <= 0.70F) {
                        a = Math.max(a, 0.85F);
                    }
                    float bar = (v - 0.26F) * 5.0F;
                    if (Math.abs(bar - Math.round(bar)) < 0.08F && cx <= 0.12F) {
                        a = Math.max(a, 0.78F);
                    }
                }
                img.setPixelRGBA(x, y, abgr(250, (int) (margin * a * 255.0F)));
            }
        }
    }
}
