package cn.star.penglai.worldgen.density;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

public record PenglaiFinalDensityFunction(DensityFunction surfaceHeight) implements DensityFunction {
    public static final MapCodec<PenglaiFinalDensityFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.HOLDER_HELPER_CODEC.fieldOf("surface_height").forGetter(PenglaiFinalDensityFunction::surfaceHeight)
            ).apply(instance, PenglaiFinalDensityFunction::new)
    );
    public static final KeyDispatchDataCodec<PenglaiFinalDensityFunction> CODEC = KeyDispatchDataCodec.of(MAP_CODEC);

    @Override
    public double compute(FunctionContext context) {
        double h = surfaceHeight.compute(context);
        int y = context.blockY();
        if (y <= 2) {
            return 16.0;
        }
        return (h - y) * 0.125;
    }

    @Override
    public void fillArray(double[] array, ContextProvider provider) {
        surfaceHeight.fillArray(array, provider);
        for (int i = 0; i < array.length; i++) {
            int y = provider.forIndex(i).blockY();
            array[i] = y <= 2 ? 16.0 : (array[i] - y) * 0.125;
        }
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        // 必须递归映射子节点，确保 NoiseChunk 将 flatCache 替换为区块级缓存
        return visitor.apply(new PenglaiFinalDensityFunction(surfaceHeight.mapAll(visitor)));
    }

    @Override
    public double minValue() {
        return -32.0;
    }

    @Override
    public double maxValue() {
        return 32.0;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
