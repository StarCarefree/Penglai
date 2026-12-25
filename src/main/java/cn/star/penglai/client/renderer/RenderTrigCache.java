package cn.star.penglai.client.renderer;

import net.minecraft.util.Mth;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RenderTrigCache {
    private static final int MAX_CIRCLE_ENTRIES = 64;
    private static final int MAX_WAVE_ENTRIES = 32;

    private static final Map<Integer, UnitCircle> CIRCLE_CACHE = new ConcurrentHashMap<>();
    private static final Map<Integer, WaveProfile> WAVE_CACHE = new ConcurrentHashMap<>();

    static {
        for (int seg : new int[]{8, 10, 16, 24, 28, 32, 36}) {
            CIRCLE_CACHE.put(seg, buildCircle(seg));
        }
        for (int slices : new int[]{8, 10}) {
            WAVE_CACHE.put(slices, buildWave(slices));
        }
    }

    private RenderTrigCache() {
    }

    public static final class UnitCircle {
        public final int segments;
        public final float[] cos;
        public final float[] sin;
        public final float[] u;
        public final float[] segNx;
        public final float[] segNz;

        private UnitCircle(int segments, float[] cos, float[] sin, float[] u, float[] segNx, float[] segNz) {
            this.segments = segments;
            this.cos = cos;
            this.sin = sin;
            this.u = u;
            this.segNx = segNx;
            this.segNz = segNz;
        }
    }

    public static final class WaveProfile {
        public final int slices;
        public final float[] t;
        public final float[] sinCurve;

        private WaveProfile(int slices, float[] t, float[] sinCurve) {
            this.slices = slices;
            this.t = t;
            this.sinCurve = sinCurve;
        }
    }

    public static UnitCircle circle(int segments) {
        if (segments < 3 || segments > 128) {
            return buildCircle(Math.max(3, segments));
        }
        UnitCircle cached = CIRCLE_CACHE.get(segments);
        if (cached != null) {
            return cached;
        }
        if (CIRCLE_CACHE.size() >= MAX_CIRCLE_ENTRIES) {
            return buildCircle(segments);
        }
        return CIRCLE_CACHE.computeIfAbsent(segments, RenderTrigCache::buildCircle);
    }

    public static WaveProfile wave(int slices) {
        if (slices < 1 || slices > 64) {
            return buildWave(Math.max(1, slices));
        }
        WaveProfile cached = WAVE_CACHE.get(slices);
        if (cached != null) {
            return cached;
        }
        if (WAVE_CACHE.size() >= MAX_WAVE_ENTRIES) {
            return buildWave(slices);
        }
        return WAVE_CACHE.computeIfAbsent(slices, RenderTrigCache::buildWave);
    }

    private static UnitCircle buildCircle(int segments) {
        float[] cos = new float[segments + 1];
        float[] sin = new float[segments + 1];
        float[] u = new float[segments + 1];
        float[] segNx = new float[segments];
        float[] segNz = new float[segments];
        double step = (Math.PI * 2.0) / segments;
        for (int i = 0; i <= segments; i++) {
            double angle = step * i;
            cos[i] = i == segments ? cos[0] : (float) Math.cos(angle);
            sin[i] = i == segments ? sin[0] : (float) Math.sin(angle);
            u[i] = i / (float) segments;
        }
        for (int i = 0; i < segments; i++) {
            float dx = cos[i + 1] - cos[i];
            float dz = sin[i + 1] - sin[i];
            float inv = 1.0F / Math.max(0.0001F, Mth.sqrt(dx * dx + dz * dz));
            segNx[i] = dx * inv;
            segNz[i] = dz * inv;
        }
        return new UnitCircle(segments, cos, sin, u, segNx, segNz);
    }

    private static WaveProfile buildWave(int slices) {
        float[] t = new float[slices + 1];
        float[] sinCurve = new float[slices + 1];
        for (int i = 0; i <= slices; i++) {
            float ti = i / (float) slices;
            t[i] = ti;
            sinCurve[i] = Mth.sin(ti * Mth.PI * 0.85F);
        }
        return new WaveProfile(slices, t, sinCurve);
    }
}
