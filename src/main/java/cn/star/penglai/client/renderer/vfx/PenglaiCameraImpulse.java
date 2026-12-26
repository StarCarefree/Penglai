package cn.star.penglai.client.renderer.vfx;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;

public final class PenglaiCameraImpulse {
    private static final int MAX_IMPULSES = 8;
    private static final float MAX_TOTAL_DEG = 2.2F;

    private static final class Impulse {
        boolean active;
        double x, y, z;
        float strengthDeg;
        int age;
        int durationTicks;
        float maxDist;
        float seed;
    }

    private static final Impulse[] SLOTS = initSlots();
    private static int cursor = 0;

    private PenglaiCameraImpulse() {
    }

    private static Impulse[] initSlots() {
        Impulse[] arr = new Impulse[MAX_IMPULSES];
        for (int i = 0; i < MAX_IMPULSES; i++) {
            arr[i] = new Impulse();
        }
        return arr;
    }

    public static void addImpulse(double x, double y, double z,
                                  float strengthDeg, int durationTicks, float maxDist) {
        if (strengthDeg <= 0.01F || durationTicks <= 0 || maxDist <= 0.5F) {
            return;
        }
        Impulse s = SLOTS[cursor];
        cursor = (cursor + 1) % MAX_IMPULSES;
        s.active = true;
        s.x = x;
        s.y = y;
        s.z = z;
        s.strengthDeg = Math.min(MAX_TOTAL_DEG, strengthDeg);
        s.age = 0;
        s.durationTicks = Math.min(24, durationTicks);
        s.maxDist = maxDist;
        s.seed = (float) ((x * 0.13 + z * 0.27 + cursor * 1.9) % 6.28318);
    }

    public static void onClientTick() {
        for (int i = 0; i < MAX_IMPULSES; i++) {
            Impulse s = SLOTS[i];
            if (!s.active) {
                continue;
            }
            s.age++;
            if (s.age >= s.durationTicks) {
                s.active = false;
            }
        }
    }

    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        float pt = (float) event.getPartialTick();
        Vec3 cam = event.getCamera().getPosition();
        float totalPitch = 0.0F;
        float totalYaw = 0.0F;
        float totalRoll = 0.0F;

        for (int i = 0; i < MAX_IMPULSES; i++) {
            Impulse s = SLOTS[i];
            if (!s.active) {
                continue;
            }
            double distSq = cam.distanceToSqr(s.x, s.y, s.z);
            double maxSq = (double) s.maxDist * s.maxDist;
            if (distSq >= maxSq) {
                continue;
            }
            float progress = Mth.clamp((s.age + pt) / s.durationTicks, 0.0F, 1.0F);
            float distAtten = 1.0F - (float) (Math.sqrt(distSq) / s.maxDist);
            float decay = 1.0F - progress;
            float amp = s.strengthDeg * distAtten * distAtten * decay * decay;
            float time = s.age + pt;

            totalPitch += amp * Mth.sin(time * 2.35F + s.seed);
            totalYaw += amp * 0.72F * Mth.cos(time * 1.90F + s.seed * 1.7F);
            totalRoll += amp * 0.55F * Mth.sin(time * 1.55F + s.seed * 0.6F);
        }

        if (totalPitch == 0.0F && totalYaw == 0.0F && totalRoll == 0.0F) {
            return;
        }
        event.setPitch(event.getPitch() + Mth.clamp(totalPitch, -MAX_TOTAL_DEG, MAX_TOTAL_DEG));
        event.setYaw(event.getYaw() + Mth.clamp(totalYaw, -MAX_TOTAL_DEG, MAX_TOTAL_DEG));
        event.setRoll(event.getRoll() + Mth.clamp(totalRoll, -MAX_TOTAL_DEG, MAX_TOTAL_DEG));
    }

    public static void clearAll() {
        for (int i = 0; i < MAX_IMPULSES; i++) {
            SLOTS[i].active = false;
        }
        cursor = 0;
    }
}
