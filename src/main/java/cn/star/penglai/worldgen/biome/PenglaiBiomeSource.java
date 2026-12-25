package cn.star.penglai.worldgen.biome;

import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.Arrays;
import java.util.stream.Stream;

public final class PenglaiBiomeSource extends BiomeSource {
    public static final MapCodec<PenglaiBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Biome.CODEC.fieldOf("mist_shallows").forGetter(s -> s.mistShallows),
                    Biome.CODEC.fieldOf("outer_bamboo_isle").forGetter(s -> s.outerBambooIsle),
                    Biome.CODEC.fieldOf("outer_blossom_shore").forGetter(s -> s.outerBlossomShore),
                    Biome.CODEC.fieldOf("inner_jade_peaks").forGetter(s -> s.innerJadePeaks),
                    Biome.CODEC.fieldOf("inner_cloud_valley").forGetter(s -> s.innerCloudValley),
                    Biome.CODEC.fieldOf("core_immortal_isle").forGetter(s -> s.coreImmortalIsle),
                    Biome.CODEC.fieldOf("core_transcendence_pool").forGetter(s -> s.coreTranscendencePool),
                    Biome.CODEC.fieldOf("core_immortal_palace").forGetter(s -> s.coreImmortalPalace),
                    Biome.CODEC.fieldOf("outer_reed_shoals").forGetter(s -> s.outerReedShoals),
                    Biome.CODEC.fieldOf("inner_ginkgo_grove").forGetter(s -> s.innerGinkgoGrove),
                    Biome.CODEC.fieldOf("inner_misty_glen").forGetter(s -> s.innerMistyGlen),
                    Biome.CODEC.fieldOf("core_jade_grove").forGetter(s -> s.coreJadeGrove)
            ).apply(instance, PenglaiBiomeSource::new)
    );

    private final Holder<Biome> mistShallows;
    private final Holder<Biome> outerBambooIsle;
    private final Holder<Biome> outerBlossomShore;
    private final Holder<Biome> innerJadePeaks;
    private final Holder<Biome> innerCloudValley;
    private final Holder<Biome> coreImmortalIsle;
    private final Holder<Biome> coreTranscendencePool;
    private final Holder<Biome> coreImmortalPalace;
    private final Holder<Biome> outerReedShoals;
    private final Holder<Biome> innerGinkgoGrove;
    private final Holder<Biome> innerMistyGlen;
    private final Holder<Biome> coreJadeGrove;
    private final Holder<Biome>[] indexedBiomes;

    @SuppressWarnings("unchecked")
    public PenglaiBiomeSource(Holder<Biome> mistShallows,
                              Holder<Biome> outerBambooIsle,
                              Holder<Biome> outerBlossomShore,
                              Holder<Biome> innerJadePeaks,
                              Holder<Biome> innerCloudValley,
                              Holder<Biome> coreImmortalIsle,
                              Holder<Biome> coreTranscendencePool,
                              Holder<Biome> coreImmortalPalace,
                              Holder<Biome> outerReedShoals,
                              Holder<Biome> innerGinkgoGrove,
                              Holder<Biome> innerMistyGlen,
                              Holder<Biome> coreJadeGrove) {
        this.mistShallows = mistShallows;
        this.outerBambooIsle = outerBambooIsle;
        this.outerBlossomShore = outerBlossomShore;
        this.innerJadePeaks = innerJadePeaks;
        this.innerCloudValley = innerCloudValley;
        this.coreImmortalIsle = coreImmortalIsle;
        this.coreTranscendencePool = coreTranscendencePool;
        this.coreImmortalPalace = coreImmortalPalace;
        this.outerReedShoals = outerReedShoals;
        this.innerGinkgoGrove = innerGinkgoGrove;
        this.innerMistyGlen = innerMistyGlen;
        this.coreJadeGrove = coreJadeGrove;
        this.indexedBiomes = new Holder[]{
                mistShallows,
                outerBambooIsle,
                outerBlossomShore,
                innerJadePeaks,
                innerCloudValley,
                coreImmortalIsle,
                coreTranscendencePool,
                coreImmortalPalace,
                outerReedShoals,
                innerGinkgoGrove,
                innerMistyGlen,
                coreJadeGrove
        };
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.of(indexedBiomes);
    }

    private static final int BIOME_CACHE_SIZE = 256;
    private static final int BIOME_CACHE_MASK = BIOME_CACHE_SIZE - 1;
    // 群系仅依赖 (quartX, quartZ)，直接映射缓存避免同列 64 层 quartY 重复采样
    private static final ThreadLocal<BiomeCache> BIOME_CACHE = ThreadLocal.withInitial(BiomeCache::new);

    private static final class BiomeCache {
        final int[] qxs = new int[BIOME_CACHE_SIZE];
        final int[] qzs = new int[BIOME_CACHE_SIZE];
        final byte[] idxs = new byte[BIOME_CACHE_SIZE];

        BiomeCache() {
            Arrays.fill(qxs, Integer.MIN_VALUE);
        }
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, Climate.Sampler sampler) {
        BiomeCache cache = BIOME_CACHE.get();
        int slot = ((quartX * 31) ^ (quartZ * 17)) & BIOME_CACHE_MASK;
        int idx;
        if (cache.qxs[slot] == quartX && cache.qzs[slot] == quartZ) {
            idx = cache.idxs[slot] & 0xFF;
        } else {
            idx = PenglaiRingGeometry.sampleBiomeIndex((quartX << 2) + 2, (quartZ << 2) + 2);
            cache.qxs[slot] = quartX;
            cache.qzs[slot] = quartZ;
            cache.idxs[slot] = (byte) idx;
        }
        return indexedBiomes[idx];
    }
}
