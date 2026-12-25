package cn.star.penglai.worldgen.dimension;

import cn.star.penglai.Penglai;
import cn.star.penglai.worldgen.biome.PenglaiBiomeSource;
import cn.star.penglai.worldgen.biome.PenglaiBiomes;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;

import java.util.OptionalLong;

public final class PenglaiDimensions {
    public static final ResourceKey<Level> PENGLAI_LEVEL = ResourceKey.create(Registries.DIMENSION, Penglai.id("penglai"));
    public static final ResourceKey<LevelStem> PENGLAI_LEVEL_STEM = ResourceKey.create(Registries.LEVEL_STEM, Penglai.id("penglai"));
    public static final ResourceKey<DimensionType> PENGLAI_DIMENSION_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, Penglai.id("penglai"));
    public static final ResourceKey<NoiseGeneratorSettings> PENGLAI_NOISE_SETTINGS = ResourceKey.create(Registries.NOISE_SETTINGS, Penglai.id("penglai"));

    private PenglaiDimensions() {
    }

    public static void bootstrapDimensionType(BootstrapContext<DimensionType> context) {
        context.register(PENGLAI_DIMENSION_TYPE, new DimensionType(
                OptionalLong.empty(),
                true,
                false,
                false,
                true,
                1.0,
                true,
                false,
                PenglaiRingGeometry.MIN_Y,
                PenglaiRingGeometry.HEIGHT,
                PenglaiRingGeometry.HEIGHT,
                BlockTags.INFINIBURN_OVERWORLD,
                Penglai.id("penglai"),
                0.08F,
                new DimensionType.MonsterSettings(false, false, UniformInt.of(0, 7), 0)
        ));
    }

    public static void bootstrapLevelStem(BootstrapContext<LevelStem> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<DimensionType> dimTypes = context.lookup(Registries.DIMENSION_TYPE);
        HolderGetter<NoiseGeneratorSettings> noiseSettings = context.lookup(Registries.NOISE_SETTINGS);

        PenglaiBiomeSource biomeSource = new PenglaiBiomeSource(
                biomes.getOrThrow(PenglaiBiomes.MIST_SHALLOWS),
                biomes.getOrThrow(PenglaiBiomes.OUTER_BAMBOO_ISLE),
                biomes.getOrThrow(PenglaiBiomes.OUTER_BLOSSOM_SHORE),
                biomes.getOrThrow(PenglaiBiomes.INNER_JADE_PEAKS),
                biomes.getOrThrow(PenglaiBiomes.INNER_CLOUD_VALLEY),
                biomes.getOrThrow(PenglaiBiomes.CORE_IMMORTAL_ISLE),
                biomes.getOrThrow(PenglaiBiomes.CORE_TRANSCENDENCE_POOL),
                biomes.getOrThrow(PenglaiBiomes.CORE_IMMORTAL_PALACE),
                biomes.getOrThrow(PenglaiBiomes.OUTER_REED_SHOALS),
                biomes.getOrThrow(PenglaiBiomes.INNER_GINKGO_GROVE),
                biomes.getOrThrow(PenglaiBiomes.INNER_MISTY_GLEN),
                biomes.getOrThrow(PenglaiBiomes.CORE_JADE_GROVE)
        );

        context.register(PENGLAI_LEVEL_STEM, new LevelStem(
                dimTypes.getOrThrow(PENGLAI_DIMENSION_TYPE),
                new NoiseBasedChunkGenerator(biomeSource, noiseSettings.getOrThrow(PENGLAI_NOISE_SETTINGS))
        ));
    }
}
