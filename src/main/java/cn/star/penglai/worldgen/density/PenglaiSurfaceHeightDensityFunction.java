package cn.star.penglai.worldgen.density;

import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

import java.util.Arrays;

public final class PenglaiSurfaceHeightDensityFunction implements DensityFunction.SimpleFunction {
    public static final PenglaiSurfaceHeightDensityFunction INSTANCE = new PenglaiSurfaceHeightDensityFunction();
    public static final MapCodec<PenglaiSurfaceHeightDensityFunction> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final KeyDispatchDataCodec<PenglaiSurfaceHeightDensityFunction> CODEC = KeyDispatchDataCodec.of(MAP_CODEC);

    private static final int CACHE_SIZE = 256;
    private static final int CACHE_MASK = CACHE_SIZE - 1;
    private static final ThreadLocal<HeightCache> HEIGHT_CACHE = ThreadLocal.withInitial(HeightCache::new);

    private static final class HeightCache {
        final int[] xs = new int[CACHE_SIZE];
        final int[] zs = new int[CACHE_SIZE];
        final double[] hs = new double[CACHE_SIZE];

        HeightCache() {
            Arrays.fill(xs, Integer.MIN_VALUE);
        }
    }

    private PenglaiSurfaceHeightDensityFunction() {
    }

    private static double sampleCached(HeightCache cache, int x, int z) {
        int slot = ((x * 31) ^ (z * 17)) & CACHE_MASK;
        if (cache.xs[slot] == x && cache.zs[slot] == z) {
            return cache.hs[slot];
        }
        double h = PenglaiRingGeometry.sampleSurfaceHeight(x, z);
        cache.xs[slot] = x;
        cache.zs[slot] = z;
        cache.hs[slot] = h;
        return h;
    }

    @Override
    public double compute(FunctionContext context) {
        return sampleCached(HEIGHT_CACHE.get(), context.blockX(), context.blockZ());
    }

    @Override
    public void fillArray(double[] array, ContextProvider provider) {
        HeightCache cache = HEIGHT_CACHE.get();
        for (int i = 0; i < array.length; i++) {
            FunctionContext ctx = provider.forIndex(i);
            array[i] = sampleCached(cache, ctx.blockX(), ctx.blockZ());
        }
    }

    @Override
    public double minValue() {
        return PenglaiRingGeometry.MIN_Y;
    }

    @Override
    public double maxValue() {
        return PenglaiRingGeometry.HEIGHT;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
