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

    private static final int[] BAYER_4X4 = {
             0,  8,  2, 10,
            12,  4, 14,  6,
             3, 11,  1,  9,
            15,  7, 13,  5
    };

    private record TextureEntry(ResourceLocation location, boolean procedural) {
    }

    @FunctionalInterface
    private interface Painter {
        void paint(NativeImage img, int size);
    }

    private PenglaiVfxTextures() {
    }

    // ==================== V3 14 张 MC 原生像素纹理 ====================

    public static ResourceLocation pxArrayRing() {
        return getOrCreate("px_array_ring_64", 64, PenglaiVfxTextures::paintPxArrayRing);
    }

    public static ResourceLocation pxArrayBand() {
        return getOrCreate("px_array_band_64x32", 64, PenglaiVfxTextures::paintPxArrayRing);
    }

    public static ResourceLocation pxBaguaCore() {
        return getOrCreate("px_bagua_core_64", 64, PenglaiVfxTextures::paintPxBaguaCore);
    }

    public static ResourceLocation pxTerrainScorch() {
        return getOrCreate("px_terrain_scorch_32", 32, PenglaiVfxTextures::paintPxTerrainScorch);
    }

    public static ResourceLocation pxTerrainFrost() {
        return getOrCreate("px_terrain_frost_32", 32, PenglaiVfxTextures::paintPxTerrainFrost);
    }

    public static ResourceLocation pxTerrainLotus() {
        return getOrCreate("px_terrain_lotus_32", 32, PenglaiVfxTextures::paintPxTerrainLotus);
    }

    public static ResourceLocation pxTerrainStar() {
        return getOrCreate("px_terrain_star_32", 32, PenglaiVfxTextures::paintPxTerrainStar);
    }

    public static ResourceLocation pxEnergyBeam() {
        return getOrCreate("px_energy_beam_32", 32, PenglaiVfxTextures::paintPxEnergyBeam);
    }

    public static ResourceLocation pxSlashCrescent() {
        return getOrCreate("px_slash_crescent_32", 32, PenglaiVfxTextures::paintPxSlashCrescent);
    }

    public static ResourceLocation pxWaterWave() {
        return getOrCreate("px_water_wave_32", 32, PenglaiVfxTextures::paintPxWaterWave);
    }

    public static ResourceLocation pxFlamePillar() {
        return getOrCreate("px_flame_pillar_32", 32, PenglaiVfxTextures::paintPxFlamePillar);
    }

    public static ResourceLocation pxSkyCloudTile() {
        return getOrCreate("px_sky_cloud_tile_64", 64, PenglaiVfxTextures::paintPxSkyCloudTile);
    }

    public static ResourceLocation pxSkyStarfield() {
        return getOrCreate("px_sky_starfield_64", 64, PenglaiVfxTextures::paintPxSkyStarfield);
    }

    public static ResourceLocation pxSkyRift() {
        return getOrCreate("px_sky_rift_64", 64, PenglaiVfxTextures::paintPxSkyRift);
    }

    public static ResourceLocation pxSigilTalisman() {
        return getOrCreate("px_sigil_talisman_32", 32, PenglaiVfxTextures::paintPxSigilTalisman);
    }

    // ==================== 兼容旧方法名（全部转至 V3 清晰像素纹理） ====================

    public static ResourceLocation radialAura() {
        return getOrCreate("px_radial_aura_32", 32, PenglaiVfxTextures::paintPxRadialAura);
    }

    public static ResourceLocation inkCloudTile() {
        return pxSkyCloudTile();
    }

    public static ResourceLocation energyRibbonTile() {
        return pxEnergyBeam();
    }

    public static ResourceLocation slashArc() {
        return pxSlashCrescent();
    }

    public static ResourceLocation arrayOuterRing() {
        return pxArrayRing();
    }

    public static ResourceLocation arrayBaguaInner() {
        return pxBaguaCore();
    }

    public static ResourceLocation waterCausticTile() {
        return pxWaterWave();
    }

    public static ResourceLocation flameSilkTile() {
        return pxFlamePillar();
    }

    public static ResourceLocation lotusPetalJade() {
        return pxTerrainLotus();
    }

    public static ResourceLocation starfieldNebula() {
        return pxSkyStarfield();
    }

    public static ResourceLocation frostCrystal() {
        return pxTerrainFrost();
    }

    public static ResourceLocation sigilTalisman() {
        return pxSigilTalisman();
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
        // 双轨加载：优先直读美术组 px_*.png，否则以 32/64px 阶梯+Bayer 抖动兜底
        ResourceLocation diskPath = Penglai.id("textures/vfx/" + name + ".png");
        if (mc.getResourceManager().getResource(diskPath).isPresent()) {
            CACHE.put(name, new TextureEntry(diskPath, false));
            return diskPath;
        }
        if (!RenderSystem.isOnRenderThread()) {
            return SAFE_FALLBACK_TEX;
        }
        try {
            NativeImage image = new NativeImage(size, size, true);
            painter.paint(image, size);
            DynamicTexture dynamic = new DynamicTexture(image);
            ResourceLocation registered = mc.getTextureManager().register("penglai_vfx_" + name, dynamic);
            CACHE.put(name, new TextureEntry(registered, true));
            return registered;
        } catch (Throwable ignored) {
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

    private static float bayer(int x, int y) {
        return (BAYER_4X4[((y & 3) << 2) | (x & 3)] + 0.5F) / 16.0F;
    }

    private static int quantizeLum(float t) {
        if (t > 0.78F) return 255;
        if (t > 0.52F) return 226;
        if (t > 0.28F) return 194;
        return 162;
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
        int x0 = Mth.floor(fx), y0 = Mth.floor(fy);
        float tx = fx - x0, ty = fy - y0;
        float n00 = hash2(x0, y0, period);
        float n10 = hash2(x0 + 1, y0, period);
        float n01 = hash2(x0, y0 + 1, period);
        float n11 = hash2(x0 + 1, y0 + 1, period);
        return Mth.lerp(ty, Mth.lerp(tx, n00, n10), Mth.lerp(tx, n01, n11));
    }

    private static void paintPxRadialAura(NativeImage img, int size) {
        float c = (size - 1) * 0.5F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float r = Mth.sqrt((x - c) * (x - c) + (y - c) * (y - c)) / c;
                if (r > 0.90F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                // 清晰阶梯像素菱核 + Bayer 抖动外缘
                float d = (Math.abs(x - c) + Math.abs(y - c)) / c;
                float val = Math.max(1.0F - r, 0.92F - d * 0.95F);
                int alpha = val > bayer(x, y) * 0.92F ? (val > 0.62F ? 255 : (val > 0.34F ? 185 : 112)) : 0;
                img.setPixelRGBA(x, y, abgr(quantizeLum(val), alpha));
            }
        }
    }

    private static void paintPxArrayRing(NativeImage img, int size) {
        float c = (size - 1) * 0.5F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (x < 2 || y < 2 || x >= size - 2 || y >= size - 2) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float dx = (x - c) / c, dy = (y - c) / c;
                float r = Mth.sqrt(dx * dx + dy * dy);
                float ang = (float) Math.atan2(dy, dx);
                int a = 0;
                int lum = 236;
                if (Math.abs(r - 0.88F) < 0.032F || Math.abs(r - 0.72F) < 0.028F) {
                    a = 240;
                    lum = 255;
                } else if (Math.abs(r - 0.80F) < 0.026F) {
                    int step = Math.floorMod(Math.round((ang + Mth.PI) * 16.0F / Mth.TWO_PI), 2);
                    if (step == 0) {
                        a = 195;
                        lum = 212;
                    }
                }
                float sector = (ang + Mth.PI) * (8.0F / Mth.TWO_PI);
                if (r > 0.73F && r < 0.87F && Math.abs(sector - Math.round(sector)) < 0.09F) {
                    a = 255;
                    lum = 255;
                }
                img.setPixelRGBA(x, y, a > 0 ? abgr(lum, a) : 0);
            }
        }
    }

    private static void paintPxBaguaCore(NativeImage img, int size) {
        float c = (size - 1) * 0.5F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (x < 2 || y < 2 || x >= size - 2 || y >= size - 2) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float dx = (x - c) / c, dy = (y - c) / c;
                float r = Mth.sqrt(dx * dx + dy * dy);
                float ang = (float) Math.atan2(dy, dx);
                int a = 0;
                int lum = 236;
                if (Math.abs(r - 0.82F) < 0.028F || Math.abs(r - 0.34F) < 0.028F) {
                    a = 235;
                    lum = 255;
                }
                if (r >= 0.44F && r <= 0.74F) {
                    float triF = (ang + Mth.PI) * (8.0F / Mth.TWO_PI);
                    int idx = Math.floorMod(Math.round(triF), 8);
                    float local = Math.abs(triF - Math.round(triF));
                    if (local < 0.28F) {
                        for (int bit = 0; bit < 3; bit++) {
                            float br = 0.48F + bit * 0.11F;
                            if (Math.abs(r - br) < 0.032F) {
                                boolean broken = ((idx >> bit) & 1) == 0;
                                if (!broken || local > 0.09F) {
                                    a = 225;
                                    lum = 228;
                                }
                            }
                        }
                    }
                }
                if (r < 0.33F) {
                    float dt = Mth.sqrt(dx * dx + (dy - 0.16F) * (dy - 0.16F));
                    float db = Mth.sqrt(dx * dx + (dy + 0.16F) * (dy + 0.16F));
                    if ((dx >= 0 && Math.abs(dt - 0.16F) < 0.032F) || (dx <= 0 && Math.abs(db - 0.16F) < 0.032F)) {
                        a = 240;
                        lum = 255;
                    } else if (dt < 0.06F || db < 0.06F) {
                        a = 255;
                        lum = 255;
                    }
                }
                img.setPixelRGBA(x, y, a > 0 ? abgr(lum, a) : 0);
            }
        }
    }

    private static void paintPxTerrainScorch(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float u = x / (float) size, v = y / (float) size;
                float n = tileNoise(u, v, 8);
                boolean crack = Math.abs(n - 0.5F) < 0.09F || ((x + y * 3) % 11 == 0 && n > 0.42F);
                if (crack) {
                    int ember = (hash2(x, y, size) > 0.62F) ? 255 : 196;
                    img.setPixelRGBA(x, y, abgr(ember, 225));
                } else {
                    int a = n > bayer(x, y) ? 140 : 75;
                    img.setPixelRGBA(x, y, abgr(162, a));
                }
            }
        }
    }

    private static void paintPxTerrainFrost(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float u = x / (float) size, v = y / (float) size;
                float n = tileNoise(u, v, 8);
                boolean diag = ((x + y) & 7) == 0 || ((x - y + 32) & 7) == 0;
                if (diag && n > 0.35F) {
                    img.setPixelRGBA(x, y, abgr(255, 228));
                } else {
                    float val = n * 0.85F;
                    int a = val > bayer(x, y) ? 170 : 52;
                    img.setPixelRGBA(x, y, abgr(quantizeLum(val), a));
                }
            }
        }
    }

    private static void paintPxTerrainLotus(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int gx = x & 15, gy = y & 15;
                int dist = Math.abs(gx - 8) + Math.abs(gy - 8);
                boolean petal = dist <= 5 && dist >= 2;
                boolean dot = hash2(x, y, size) > 0.90F;
                if (dot) {
                    img.setPixelRGBA(x, y, abgr(255, 235));
                } else if (petal) {
                    img.setPixelRGBA(x, y, abgr(dist <= 3 ? 255 : 210, 195));
                } else {
                    float n = tileNoise(x / (float) size, y / (float) size, 4);
                    img.setPixelRGBA(x, y, n > bayer(x, y) ? abgr(182, 112) : 0);
                }
            }
        }
    }

    private static void paintPxTerrainStar(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float h = hash2(x, y, size);
                boolean line = (x == 8 || y == 16) && (hash2(x >> 2, y >> 2, 8) > 0.45F);
                if (h > 0.94F) {
                    img.setPixelRGBA(x, y, abgr(255, 255));
                } else if (line) {
                    img.setPixelRGBA(x, y, abgr(220, 165));
                } else {
                    img.setPixelRGBA(x, y, h > 0.80F ? abgr(188, 92) : 0);
                }
            }
        }
    }

    private static void paintPxEnergyBeam(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float u = (x + 0.5F) / size;
                float dist = Math.abs(u - 0.5F) * 2.0F;
                if (dist > 0.88F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float stripe = 0.55F + 0.45F * Mth.sin(((y + (x & 3) * 3) / (float) size) * Mth.TWO_PI * 2.0F);
                float val = (1.0F - dist) * stripe;
                if (dist < 0.25F) {
                    img.setPixelRGBA(x, y, abgr(255, 240));
                } else if (val > bayer(x, y) * 0.72F) {
                    img.setPixelRGBA(x, y, abgr(quantizeLum(val), val > 0.45F ? 185 : 108));
                } else {
                    img.setPixelRGBA(x, y, 0);
                }
            }
        }
    }

    private static void paintPxSlashCrescent(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (x < 2 || y < 2 || x >= size - 2 || y >= size - 2) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float u = x / (float) (size - 1);
                float v = y / (float) (size - 1);
                float arch = 0.76F - 0.52F * (float) Math.pow((u - 0.5F) * 2.0F, 2.0F);
                float dist = arch - v;
                if (dist < -0.04F || dist > 0.44F) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float taper = Math.min(1.0F, Math.min(u, 1.0F - u) * 3.8F);
                if (dist >= -0.03F && dist <= 0.08F && taper > 0.35F) {
                    img.setPixelRGBA(x, y, abgr(255, 255));
                } else {
                    float val = (1.0F - dist / 0.44F) * taper;
                    img.setPixelRGBA(x, y, val > bayer(x, y) * 0.85F ? abgr(quantizeLum(val), (int) (val * 215.0F)) : 0);
                }
            }
        }
    }

    private static void paintPxWaterWave(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float u = x / (float) size, v = y / (float) size;
                float n = tileNoise(u, v, 6);
                int crest = (int) (Math.sin((u * 2.0F + n * 0.4F) * Mth.TWO_PI) * 3.0F);
                boolean foam = Math.floorMod(y + crest, 16) <= 1;
                if (foam) {
                    img.setPixelRGBA(x, y, abgr(255, 232));
                } else {
                    int lum = quantizeLum(n * 0.85F + 0.12F);
                    img.setPixelRGBA(x, y, abgr(lum, n > 0.48F ? 185 : 132));
                }
            }
        }
    }

    private static void paintPxFlamePillar(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float u = (x + 0.5F) / size;
                float v = y / (float) size;
                float dist = Math.abs(u - 0.5F) * 2.0F;
                float wave = tileNoise(u * 2.0F, v * 2.0F, 6);
                float val = (1.0F - dist) * (0.55F + 0.65F * wave);
                if (dist > 0.88F) {
                    img.setPixelRGBA(x, y, 0);
                } else if (val > 0.72F) {
                    img.setPixelRGBA(x, y, abgr(255, 245));
                } else if (val > bayer(x, y) * 0.82F) {
                    img.setPixelRGBA(x, y, abgr(quantizeLum(val), val > 0.42F ? 195 : 112));
                } else {
                    img.setPixelRGBA(x, y, 0);
                }
            }
        }
    }

    private static void paintPxSkyCloudTile(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                // 2x2 像素块聚类维持 MC 厚重方块云美学
                int bx = (x >> 1) << 1, by = (y >> 1) << 1;
                float u = bx / (float) size, v = by / (float) size;
                float n = tileNoise(u, v, 4) * 0.65F + tileNoise(u, v, 8) * 0.35F;
                if (n < 0.28F) {
                    img.setPixelRGBA(x, y, 0);
                } else {
                    int lum = quantizeLum(n);
                    int a = n > 0.68F ? 228 : (n > 0.48F ? 172 : 112);
                    img.setPixelRGBA(x, y, abgr(lum, a));
                }
            }
        }
    }

    private static void paintPxSkyStarfield(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float neb = tileNoise(x / (float) size, y / (float) size, 4);
                float h = hash2(x >> 1, y >> 1, size >> 1);
                boolean bigStar = h > 0.985F;
                boolean smallStar = hash2(x, y, size) > 0.972F;
                if (bigStar) {
                    img.setPixelRGBA(x, y, abgr(255, 255));
                } else if (smallStar) {
                    img.setPixelRGBA(x, y, abgr(235, 210));
                } else if (neb > 0.56F && neb > bayer(x, y)) {
                    img.setPixelRGBA(x, y, abgr(182, 86));
                } else {
                    img.setPixelRGBA(x, y, 0);
                }
            }
        }
    }

    private static void paintPxSkyRift(NativeImage img, int size) {
        float c = (size - 1) * 0.5F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (x < 2 || y < 2 || x >= size - 2 || y >= size - 2) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                float ny = (y - c) / c;
                float jag = (hash2(0, y >> 1, size) - 0.5F) * 0.14F;
                float halfW = (1.0F - ny * ny) * 0.28F;
                float dx = Math.abs((x - c) / c - jag);
                if (halfW <= 0.01F || dx > halfW + 0.10F) {
                    img.setPixelRGBA(x, y, 0);
                } else if (dx <= halfW * 0.72F) {
                    // 黑紫星渊深井像素
                    img.setPixelRGBA(x, y, abgr(162, 245));
                } else if (dx <= halfW + 0.04F) {
                    img.setPixelRGBA(x, y, abgr(255, 255));
                } else {
                    img.setPixelRGBA(x, y, ((x + y) & 1) == 0 ? abgr(220, 145) : 0);
                }
            }
        }
    }

    private static void paintPxSigilTalisman(NativeImage img, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (x < 2 || y < 2 || x >= size - 2 || y >= size - 2) {
                    img.setPixelRGBA(x, y, 0);
                    continue;
                }
                boolean frame = (x == 6 || x == size - 7) && y >= 3 && y <= size - 4
                        || (y == 3 || y == size - 4) && x >= 6 && x <= size - 7;
                boolean inner = (y == 7 || y == size - 8) && x >= 7 && x <= size - 8;
                int wave = (int) (Math.sin(y * 0.55F) * 3.0F);
                boolean glyph = y >= 9 && y <= size - 10 && (x == 16 + wave || (x == 15 && (y % 4 != 0)) || (y % 5 == 0 && Math.abs(x - 16) <= 4));
                if (frame || inner || glyph) {
                    img.setPixelRGBA(x, y, abgr(frame ? 255 : 230, 240));
                } else {
                    img.setPixelRGBA(x, y, 0);
                }
            }
        }
    }
}
