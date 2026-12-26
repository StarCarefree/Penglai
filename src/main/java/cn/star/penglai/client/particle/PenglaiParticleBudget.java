package cn.star.penglai.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class PenglaiParticleBudget {
    public static final int MAX_PARTICLES_PER_TICK = 220;
    public static final int SOFT_ACTIVE_CAP = 380;

    public static final double LOD_NEAR_DIST = 36.0;
    public static final double LOD_MID_DIST = 72.0;
    public static final double LOD_FAR_DIST = 128.0;

    private static final double LOD_NEAR_SQR = LOD_NEAR_DIST * LOD_NEAR_DIST;
    private static final double LOD_MID_SQR = LOD_MID_DIST * LOD_MID_DIST;
    private static final double LOD_FAR_SQR = LOD_FAR_DIST * LOD_FAR_DIST;

    private static final int RING_MASK = 255;
    private static final int[] EXPIRY_RING = new int[256];

    private static long lastGameTime = Long.MIN_VALUE;
    private static int usedThisTick;
    private static int activeEstimate;

    private PenglaiParticleBudget() {
    }

    public static void resetForTick() {
        usedThisTick = 0;
    }

    public static void onWorldUnload() {
        lastGameTime = Long.MIN_VALUE;
        usedThisTick = 0;
        activeEstimate = 0;
        java.util.Arrays.fill(EXPIRY_RING, 0);
    }

    public static int getUsedThisTick() {
        syncTick();
        return usedThisTick;
    }

    public static int getRemainingThisTick() {
        syncTick();
        return Math.max(0, Math.min(MAX_PARTICLES_PER_TICK - usedThisTick, SOFT_ACTIVE_CAP - activeEstimate));
    }

    public static float getDistanceLod(double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null || mc.level == null) {
            return 0.0F;
        }
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        double dx = x - cam.x;
        double dy = y - cam.y;
        double dz = z - cam.z;
        double distSqr = dx * dx + dy * dy + dz * dz;
        if (distSqr <= LOD_NEAR_SQR) {
            return 1.0F;
        }
        if (distSqr <= LOD_MID_SQR) {
            return 0.55F;
        }
        if (distSqr <= LOD_FAR_SQR) {
            return 0.25F;
        }
        return 0.0F;
    }

    public static boolean isWithinRenderDistance(double x, double y, double z) {
        return getDistanceLod(x, y, z) > 0.0F;
    }

    public static int allocateCount(double x, double y, double z, int desiredCount, long tickSeed) {
        return allocateCount(x, y, z, desiredCount, tickSeed, 24);
    }

    public static int allocateCount(double x, double y, double z, int desiredCount, long tickSeed, int avgLifeTicks) {
        if (desiredCount <= 0) {
            return 0;
        }
        syncTick();
        int remaining = Math.min(MAX_PARTICLES_PER_TICK - usedThisTick, SOFT_ACTIVE_CAP - activeEstimate);
        if (remaining <= 0) {
            return 0;
        }
        float lod = getDistanceLod(x, y, z);
        if (lod <= 0.0F) {
            return 0;
        }
        int scaled;
        if (lod >= 1.0F) {
            scaled = desiredCount;
        } else {
            // 确定性步进抽稀，避免远距粒子随机闪灭
            float exact = desiredCount * lod;
            scaled = (int) exact;
            float frac = exact - scaled;
            if (frac > 0.001F) {
                int bucket = Math.floorMod((int) (tickSeed * 31L + (long) (x * 3.0) + (long) (z * 7.0)), 100);
                if (bucket < Math.round(frac * 100.0F)) {
                    scaled++;
                }
            }
        }
        int granted = Math.min(scaled, remaining);
        if (granted > 0) {
            usedThisTick += granted;
            int life = Math.max(1, Math.min(200, avgLifeTicks));
            EXPIRY_RING[(int) ((lastGameTime + life) & RING_MASK)] += granted;
            activeEstimate += granted;
        }
        return granted;
    }

    public static boolean tryConsume(double x, double y, double z) {
        return allocateCount(x, y, z, 1, lastGameTime, 20) > 0;
    }

    public static boolean tryConsume(double x, double y, double z, long tickSeed) {
        return allocateCount(x, y, z, 1, tickSeed, 20) > 0;
    }

    private static void syncTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        long now = mc.level.getGameTime();
        if (now == lastGameTime) {
            return;
        }
        if (lastGameTime == Long.MIN_VALUE || now < lastGameTime || now - lastGameTime > 255) {
            java.util.Arrays.fill(EXPIRY_RING, 0);
            activeEstimate = 0;
        } else {
            for (long t = lastGameTime + 1; t <= now; t++) {
                int slot = (int) (t & RING_MASK);
                activeEstimate -= EXPIRY_RING[slot];
                EXPIRY_RING[slot] = 0;
            }
            if (activeEstimate < 0) {
                activeEstimate = 0;
            }
        }
        lastGameTime = now;
        usedThisTick = 0;
    }
}
