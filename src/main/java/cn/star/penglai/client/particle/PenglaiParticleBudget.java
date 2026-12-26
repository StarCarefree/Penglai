package cn.star.penglai.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class PenglaiParticleBudget {
    public static final int MAX_PARTICLES_PER_TICK = 160;

    public static final double LOD_NEAR_DIST = 24.0;
    public static final double LOD_MID_DIST = 48.0;
    public static final double LOD_FAR_DIST = 64.0;

    private static final double LOD_NEAR_SQR = LOD_NEAR_DIST * LOD_NEAR_DIST;
    private static final double LOD_MID_SQR = LOD_MID_DIST * LOD_MID_DIST;
    private static final double LOD_FAR_SQR = LOD_FAR_DIST * LOD_FAR_DIST;

    private static long lastGameTime = Long.MIN_VALUE;
    private static int usedThisTick;

    private PenglaiParticleBudget() {
    }

    public static void resetForTick() {
        usedThisTick = 0;
    }

    public static void onWorldUnload() {
        lastGameTime = Long.MIN_VALUE;
        usedThisTick = 0;
    }

    public static int getUsedThisTick() {
        syncTick();
        return usedThisTick;
    }

    public static int getRemainingThisTick() {
        syncTick();
        return Math.max(0, MAX_PARTICLES_PER_TICK - usedThisTick);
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
            return 0.20F;
        }
        return 0.0F;
    }

    public static boolean isWithinRenderDistance(double x, double y, double z) {
        return getDistanceLod(x, y, z) > 0.0F;
    }

    public static int allocateCount(double x, double y, double z, int desiredCount, long tickSeed) {
        if (desiredCount <= 0) {
            return 0;
        }
        syncTick();
        int remaining = MAX_PARTICLES_PER_TICK - usedThisTick;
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
        usedThisTick += granted;
        return granted;
    }

    public static boolean tryConsume(double x, double y, double z) {
        return allocateCount(x, y, z, 1, lastGameTime) > 0;
    }

    public static boolean tryConsume(double x, double y, double z, long tickSeed) {
        return allocateCount(x, y, z, 1, tickSeed) > 0;
    }

    private static void syncTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        long now = mc.level.getGameTime();
        if (now != lastGameTime) {
            lastGameTime = now;
            usedThisTick = 0;
        }
    }
}
