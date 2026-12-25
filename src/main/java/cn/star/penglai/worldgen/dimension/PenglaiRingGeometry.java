package cn.star.penglai.worldgen.dimension;

public final class PenglaiRingGeometry {
    public static final int MIN_Y = 0;
    public static final int HEIGHT = 256;
    public static final int SEA_LEVEL = 63;

    public static final double CORE_RADIUS = 480.0;
    public static final double INNER_SEA_OUTER = 660.0;
    public static final double INNER_RING_OUTER = 1680.0;
    public static final double OUTER_SEA_OUTER = 1860.0;
    public static final double OUTER_RING_OUTER = 2800.0;

    private static final double CORE_RADIUS_SQ = CORE_RADIUS * CORE_RADIUS;
    private static final double INNER_SEA_OUTER_SQ = INNER_SEA_OUTER * INNER_SEA_OUTER;
    private static final double INNER_RING_OUTER_SQ = INNER_RING_OUTER * INNER_RING_OUTER;
    private static final double OUTER_SEA_OUTER_SQ = OUTER_SEA_OUTER * OUTER_SEA_OUTER;
    private static final double OUTER_RING_OUTER_SQ = OUTER_RING_OUTER * OUTER_RING_OUTER;
    private static final double POOL_BIOME_RADIUS_SQ = 105.0 * 105.0;
    private static final double PALACE_BIOME_RADIUS_SQ = 145.0 * 145.0;
    private static final double INV_NORM_2 = 1.0 / 0.75;
    private static final double INV_NORM_3 = 1.0 / 0.875;

    private static final double POOL_FLAT_SQ = 42.0 * 42.0;
    private static final double POOL_FADE_SQ = 82.0 * 82.0;
    private static final double POOL_INV_SPAN = 1.0 / (82.0 - 42.0);
    private static final double PALACE_FLAT_SQ = 98.0 * 98.0;
    private static final double PALACE_FADE_SQ = 152.0 * 152.0;
    private static final double PALACE_INV_SPAN = 1.0 / (152.0 - 98.0);
    private static final double ALTAR_FLAT_SQ = 32.0 * 32.0;
    private static final double ALTAR_FADE_SQ = 68.0 * 68.0;
    private static final double ALTAR_INV_SPAN = 1.0 / (68.0 - 32.0);
    private static final double SPAWN_FLAT_SQ = 20.0 * 20.0;
    private static final double SPAWN_FADE_SQ = 48.0 * 48.0;
    private static final double SPAWN_INV_SPAN = 1.0 / (48.0 - 20.0);

    public static final double HERB_GARDEN_MIN_R = 780.0;
    public static final double HERB_GARDEN_MAX_R = 1280.0;

    public static final int POOL_CHUNK_X = -12;
    public static final int POOL_CHUNK_Z = 0;
    public static final int POOL_CENTER_X = POOL_CHUNK_X * 16 + 8;
    public static final int POOL_CENTER_Z = POOL_CHUNK_Z * 16 + 8;
    public static final int POOL_PLATFORM_Y = 74;

    public static final int PALACE_CHUNK_X = 12;
    public static final int PALACE_CHUNK_Z = 0;
    public static final int PALACE_CENTER_X = PALACE_CHUNK_X * 16 + 8;
    public static final int PALACE_CENTER_Z = PALACE_CHUNK_Z * 16 + 8;
    public static final int PALACE_PLATFORM_Y = 92;

    public static final int ALTAR_CHUNK_X = 158;
    public static final int ALTAR_CHUNK_Z = 0;
    public static final int ALTAR_CENTER_X = ALTAR_CHUNK_X * 16 + 8;
    public static final int ALTAR_CENTER_Z = ALTAR_CHUNK_Z * 16 + 8;
    public static final int ALTAR_PLATFORM_Y = 70;

    // 拉开与东海白玉云台 (2536, 8) 的距离 (>= 160 格)，避免平地过渡带互相覆盖
    public static final int DEFAULT_SPAWN_X = 2400;
    public static final int DEFAULT_SPAWN_Z = 96;

    public static final int BIOME_MIST_SHALLOWS = 0;
    public static final int BIOME_OUTER_BAMBOO_ISLE = 1;
    public static final int BIOME_OUTER_BLOSSOM_SHORE = 2;
    public static final int BIOME_INNER_JADE_PEAKS = 3;
    public static final int BIOME_INNER_CLOUD_VALLEY = 4;
    public static final int BIOME_CORE_IMMORTAL_ISLE = 5;
    public static final int BIOME_CORE_TRANSCENDENCE_POOL = 6;
    public static final int BIOME_CORE_IMMORTAL_PALACE = 7;
    public static final int BIOME_OUTER_REED_SHOALS = 8;
    public static final int BIOME_INNER_GINKGO_GROVE = 9;
    public static final int BIOME_INNER_MISTY_GLEN = 10;
    public static final int BIOME_CORE_JADE_GROVE = 11;

    private static final long SEED_WARP = 0x51C0A17E3F19B2D5L;
    private static final long SEED_CHAIN = 0x9E3779B97F4A7C15L;
    private static final long SEED_RELIEF = 0xBF58476D1CE4E5B9L;
    private static final long SEED_BIOME = 0x94D049BB133111EBL;
    private static final long SEED_CLUSTER = 0xD6E8FEB86659FD93L;

    private PenglaiRingGeometry() {
    }

    public enum RingZone {
        CORE_ISLE("core_isle"),
        INNER_SEA("inner_sea"),
        INNER_RING("inner_ring"),
        OUTER_SEA("outer_sea"),
        OUTER_RING("outer_ring"),
        ENDLESS_SEA("endless_sea");

        private final String key;

        RingZone(String key) {
            this.key = key;
        }

        public String key() {
            return key;
        }
    }

    public static RingZone getRingZone(double x, double z) {
        double r2 = x * x + z * z;
        if (r2 < CORE_RADIUS_SQ) {
            return RingZone.CORE_ISLE;
        }
        if (r2 < INNER_SEA_OUTER_SQ) {
            return RingZone.INNER_SEA;
        }
        if (r2 < INNER_RING_OUTER_SQ) {
            return RingZone.INNER_RING;
        }
        if (r2 < OUTER_SEA_OUTER_SQ) {
            return RingZone.OUTER_SEA;
        }
        if (r2 < OUTER_RING_OUTER_SQ) {
            return RingZone.OUTER_RING;
        }
        return RingZone.ENDLESS_SEA;
    }

    public static double getSpiritDensity(double x, double z) {
        double r2 = x * x + z * z;
        if (r2 <= CORE_RADIUS_SQ) {
            return 1.0 - 0.20 * (r2 / CORE_RADIUS_SQ);
        }
        double r = Math.sqrt(r2);
        if (r <= INNER_RING_OUTER) {
            double t = (r - CORE_RADIUS) / (INNER_RING_OUTER - CORE_RADIUS);
            return 0.80 - 0.40 * smoothstep(t);
        }
        if (r <= OUTER_RING_OUTER) {
            double t = (r - INNER_RING_OUTER) / (OUTER_RING_OUTER - INNER_RING_OUTER);
            return 0.40 - 0.25 * smoothstep(t);
        }
        double t = Math.min(1.0, (r - OUTER_RING_OUTER) / 1000.0);
        return 0.15 - 0.10 * smoothstep(t);
    }

    public static double sampleSurfaceHeight(double x, double z) {
        double r = Math.sqrt(x * x + z * z);
        double warp = (fbm2D(x * 0.0014, z * 0.0014, 2, SEED_WARP) - 0.5) * 52.0
                + (noise2D(x * 0.0045, z * 0.0045, SEED_WARP ^ 0x77L) - 0.5) * 18.0;
        double wr = r + warp;

        double seaBed = 49.0 + fbm2D(x * 0.0055, z * 0.0055, 2, SEED_RELIEF) * 10.5;
        double isletNoise = fbm2D(x * 0.011, z * 0.011, 2, SEED_CHAIN);
        double height = seaBed + (isletNoise > 0.78 ? (isletNoise - 0.78) * 62.0 : 0.0);

        if (wr < CORE_RADIUS + 40.0) {
            double env = 1.0 - smoothstep((wr - 270.0) / 160.0);
            if (env > 0.0) {
                double centralRidge = Math.max(0.0, 1.0 - r / 260.0);
                double mountain = fbm2D(x * 0.0042 + z * 0.0012, z * 0.0042 - x * 0.0012, 3, SEED_RELIEF);
                double detail = (noise2D(x * 0.018, z * 0.018, SEED_CHAIN) - 0.5) * 5.0;
                double coreH = 69.0 + centralRidge * centralRidge * 50.0 + mountain * 28.0 + detail;
                height = Math.max(height, lerp(seaBed, coreH, env));
            }
        }

        if (wr > INNER_SEA_OUTER - 70.0 && wr < OUTER_SEA_OUTER + 70.0) {
            double innerEnv = bandEnvelope(wr, INNER_SEA_OUTER - 25.0, INNER_SEA_OUTER + 160.0,
                    INNER_RING_OUTER - 170.0, INNER_RING_OUTER + 25.0);
            if (innerEnv > 0.0) {
                double cluster = fbm2D(x * 0.0017, z * 0.0017, 2, SEED_CLUSTER);
                double chainMask = fbm2D(x * 0.0025, z * 0.0025, 3, SEED_CHAIN);
                double islandField = chainMask * 0.65 + cluster * 0.35;
                double islandMask = smoothstep((islandField - 0.33) / 0.23) * innerEnv;
                if (islandMask > 0.0) {
                    // 斜向线性旋转坐标形成支脉山脊，避免每点调用三角函数
                    double rx = x * 0.0042 + z * 0.0014;
                    double rz = z * 0.0042 - x * 0.0014;
                    double ridge = Math.abs(fbm2D(rx, rz, 3, SEED_RELIEF) * 2.0 - 1.0);
                    double basePeak = 1.0 - ridge;
                    // 等价于 pow(basePeak, 1.75) = x^(1 + 0.5 + 0.25)
                    double peak = basePeak > 0.0 ? basePeak * Math.sqrt(basePeak * Math.sqrt(basePeak)) : 0.0;
                    double innerH = 66.5 + peak * 89.0 + (noise2D(x * 0.015, z * 0.015, SEED_WARP) - 0.2) * 8.0;
                    height = Math.max(height, lerp(seaBed, innerH, islandMask));
                }
            }
        }

        if (wr > OUTER_SEA_OUTER - 70.0 && wr < OUTER_RING_OUTER + 90.0) {
            double outerEnv = bandEnvelope(wr, OUTER_SEA_OUTER - 25.0, OUTER_SEA_OUTER + 150.0,
                    OUTER_RING_OUTER - 190.0, OUTER_RING_OUTER + 35.0);
            if (outerEnv > 0.0) {
                double cluster = fbm2D(x * 0.0019, z * 0.0019, 2, SEED_CLUSTER ^ 0xA5A5L);
                double chainMask = fbm2D(x * 0.0029, z * 0.0029, 3, SEED_CHAIN ^ 0x55AA55AAL);
                double islandField = chainMask * 0.62 + cluster * 0.38;
                double islandMask = smoothstep((islandField - 0.31) / 0.24) * outerEnv;
                if (islandMask > 0.0) {
                    double hills = fbm2D(x * 0.0052, z * 0.0052, 3, SEED_RELIEF ^ 0x33CC33CCL);
                    double outerH = 65.5 + hills * hills * 42.0;
                    height = Math.max(height, lerp(seaBed, outerH, islandMask));
                }
            }
        }

        height = blendPlatform(height, x, z, POOL_CENTER_X, POOL_CENTER_Z, 42.0, POOL_FLAT_SQ, POOL_FADE_SQ, POOL_INV_SPAN, POOL_PLATFORM_Y);
        height = blendPlatform(height, x, z, PALACE_CENTER_X, PALACE_CENTER_Z, 98.0, PALACE_FLAT_SQ, PALACE_FADE_SQ, PALACE_INV_SPAN, PALACE_PLATFORM_Y);
        height = blendPlatform(height, x, z, ALTAR_CENTER_X, ALTAR_CENTER_Z, 32.0, ALTAR_FLAT_SQ, ALTAR_FADE_SQ, ALTAR_INV_SPAN, ALTAR_PLATFORM_Y);
        height = blendPlatform(height, x, z, DEFAULT_SPAWN_X, DEFAULT_SPAWN_Z, 20.0, SPAWN_FLAT_SQ, SPAWN_FADE_SQ, SPAWN_INV_SPAN, 68.0);

        return clamp(height, 12.0, 220.0);
    }

    public static int sampleBiomeIndex(int blockX, int blockZ) {
        // 必须先判海陆，防止化仙池/仙殿硬半径将核心陆地群系溢出到海面
        double h = sampleSurfaceHeight(blockX, blockZ);
        if (h < SEA_LEVEL + 1.5) {
            return BIOME_MIST_SHALLOWS;
        }

        double dxPool = (double) blockX - POOL_CENTER_X;
        double dzPool = (double) blockZ - POOL_CENTER_Z;
        if (dxPool * dxPool + dzPool * dzPool <= POOL_BIOME_RADIUS_SQ) {
            return BIOME_CORE_TRANSCENDENCE_POOL;
        }
        double dxPalace = (double) blockX - PALACE_CENTER_X;
        double dzPalace = (double) blockZ - PALACE_CENTER_Z;
        if (dxPalace * dxPalace + dzPalace * dzPalace <= PALACE_BIOME_RADIUS_SQ) {
            return BIOME_CORE_IMMORTAL_PALACE;
        }

        double r2 = (double) blockX * blockX + (double) blockZ * blockZ;
        if (r2 < INNER_SEA_OUTER_SQ) {
            double coreOuter = Math.sqrt(r2) + (fbm2D(blockX * 0.004, blockZ * 0.004, 2, SEED_BIOME ^ 0x3C3CL) - 0.5) * 44.0;
            return coreOuter >= 295.0 ? BIOME_CORE_JADE_GROVE : BIOME_CORE_IMMORTAL_ISLE;
        }
        if (r2 < OUTER_SEA_OUTER_SQ) {
            if (h >= 92.0) {
                return BIOME_INNER_JADE_PEAKS;
            }
            double innerNoise = fbm2D(blockX * 0.0016, blockZ * 0.0016, 2, SEED_BIOME ^ 0x5A5AL);
            if (h < 73.5 || (h < 80.0 && innerNoise < 0.34)) {
                return BIOME_INNER_MISTY_GLEN;
            }
            return innerNoise >= 0.53 ? BIOME_INNER_GINKGO_GROVE : BIOME_INNER_CLOUD_VALLEY;
        }
        double reedNoise = fbm2D(blockX * 0.0024, blockZ * 0.0024, 2, SEED_BIOME ^ 0xA5A5L);
        if (h < SEA_LEVEL + 4.5 || (h < SEA_LEVEL + 7.0 && reedNoise < 0.44)) {
            return BIOME_OUTER_REED_SHOALS;
        }
        double b = fbm2D(blockX * 0.0018, blockZ * 0.0018, 2, SEED_BIOME);
        return b >= 0.48 ? BIOME_OUTER_BAMBOO_ISLE : BIOME_OUTER_BLOSSOM_SHORE;
    }

    private static double blendPlatform(double base, double x, double z,
                                        double cx, double cz,
                                        double flatR, double flatRSq, double fadeRSq, double invFadeSpan, double targetY) {
        double dx = x - cx;
        double dz = z - cz;
        double d2 = dx * dx + dz * dz;
        if (d2 >= fadeRSq) {
            return base;
        }
        if (d2 <= flatRSq) {
            return targetY;
        }
        double d = Math.sqrt(d2);
        double w = 1.0 - smoothstep((d - flatR) * invFadeSpan);
        return lerp(base, targetY, w);
    }

    private static double bandEnvelope(double r, double r0, double r1, double r2, double r3) {
        if (r <= r0 || r >= r3) {
            return 0.0;
        }
        if (r < r1) {
            return smoothstep((r - r0) / (r1 - r0));
        }
        if (r > r2) {
            return 1.0 - smoothstep((r - r2) / (r3 - r2));
        }
        return 1.0;
    }

    public static double fbm2D(double x, double z, int octaves, long seed) {
        double sum = 0.0;
        double amp = 0.5;
        double norm = 0.0;
        double fx = x;
        double fz = z;
        for (int i = 0; i < octaves; i++) {
            sum += noise2D(fx, fz, seed + i * 0x9E3779B97F4A7C15L) * amp;
            norm += amp;
            fx *= 2.03;
            fz *= 2.03;
            amp *= 0.5;
        }
        if (octaves == 2) {
            return sum * INV_NORM_2;
        }
        if (octaves == 3) {
            return sum * INV_NORM_3;
        }
        return sum / norm;
    }

    public static double noise2D(double x, double z, long seed) {
        int ix = (int) x;
        if (x < ix) {
            ix--;
        }
        int iz = (int) z;
        if (z < iz) {
            iz--;
        }
        double fx = x - ix;
        double fz = z - iz;
        double u = fx * fx * fx * (fx * (fx * 6.0 - 15.0) + 10.0);
        double v = fz * fz * fz * (fz * (fz * 6.0 - 15.0) + 10.0);

        double n00 = hash01(ix, iz, seed);
        double n10 = hash01(ix + 1, iz, seed);
        double n01 = hash01(ix, iz + 1, seed);
        double n11 = hash01(ix + 1, iz + 1, seed);

        double nx0 = n00 + (n10 - n00) * u;
        double nx1 = n01 + (n11 - n01) * u;
        return nx0 + (nx1 - nx0) * v;
    }

    private static double hash01(int x, int z, long seed) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xBF58476D1CE4E5B9L);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        h = h ^ (h >>> 31);
        return (h >>> 40) * (1.0 / 16777216.0);
    }

    private static double smoothstep(double t) {
        if (t <= 0.0) {
            return 0.0;
        }
        if (t >= 1.0) {
            return 1.0;
        }
        return t * t * (3.0 - 2.0 * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}
