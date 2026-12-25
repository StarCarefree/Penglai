package cn.star.penglai.worldgen.biome;

import cn.star.penglai.Penglai;
import cn.star.penglai.rift.PenglaiRiftFeatures;
import cn.star.penglai.worldgen.feature.PenglaiFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class PenglaiBiomes {
    public static final ResourceKey<Biome> MIST_SHALLOWS = key("mist_shallows");
    public static final ResourceKey<Biome> OUTER_BAMBOO_ISLE = key("outer_bamboo_isle");
    public static final ResourceKey<Biome> OUTER_BLOSSOM_SHORE = key("outer_blossom_shore");
    public static final ResourceKey<Biome> INNER_JADE_PEAKS = key("inner_jade_peaks");
    public static final ResourceKey<Biome> INNER_CLOUD_VALLEY = key("inner_cloud_valley");
    public static final ResourceKey<Biome> CORE_IMMORTAL_ISLE = key("core_immortal_isle");
    public static final ResourceKey<Biome> CORE_TRANSCENDENCE_POOL = key("core_transcendence_pool");
    public static final ResourceKey<Biome> CORE_IMMORTAL_PALACE = key("core_immortal_palace");
    public static final ResourceKey<Biome> OUTER_REED_SHOALS = key("outer_reed_shoals");
    public static final ResourceKey<Biome> INNER_GINKGO_GROVE = key("inner_ginkgo_grove");
    public static final ResourceKey<Biome> INNER_MISTY_GLEN = key("inner_misty_glen");
    public static final ResourceKey<Biome> CORE_JADE_GROVE = key("core_jade_grove");

    private PenglaiBiomes() {
    }

    public static void bootstrap(BootstrapContext<Biome> context) {
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<ConfiguredWorldCarver<?>> carvers = context.lookup(Registries.CONFIGURED_CARVER);

        context.register(MIST_SHALLOWS, createBiome(
                0.7F, 0.85F, false,
                0x82CBE0, 0xD6F0F4, 0x2E8F98, 0x1E5C66, 0x68BF8E, 0x53A878,
                waterSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_SHALLOW_LILY)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_GLOW_PICKLE)
                        .build()
        ));

        context.register(OUTER_BAMBOO_ISLE, createBiome(
                0.75F, 0.8F, true,
                0x94D9DA, 0xDFF3EC, 0x43B5AD, 0x297A7A, 0x5BC772, 0x44AD5E,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_OUTER_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_BAMBOO_CLUSTER)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_VALLEY_HERB_FLOWERS)
                        .addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PenglaiRiftFeatures.PLACED_RETURN_SPACE_RIFT)
                        .build()
        ));

        context.register(OUTER_BLOSSOM_SHORE, createBiome(
                0.8F, 0.7F, true,
                0xA8DCF2, 0xF2EBF0, 0x4CC4BE, 0x2F8488, 0x7ED68D, 0x6BC47A,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_OUTER_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_OUTER_CHERRY)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_OUTER_BLOSSOM_FLOWERS)
                        .addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PenglaiRiftFeatures.PLACED_RETURN_SPACE_RIFT)
                        .build()
        ));

        context.register(INNER_JADE_PEAKS, createBiome(
                0.5F, 0.75F, true,
                0x6FB2D8, 0xE3EEF5, 0x358FA6, 0x226073, 0x4EA67E, 0x3E8C69,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_INNER_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_INNER_PEAK_JADE_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_JADE_SPRUCE)
                        .addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PenglaiRiftFeatures.PLACED_RETURN_SPACE_RIFT)
                        .build()
        ));

        context.register(INNER_CLOUD_VALLEY, createBiome(
                0.75F, 0.8F, true,
                0x8ED6E6, 0xE6F2EB, 0x46BEB4, 0x2B7E7E, 0x5CD488, 0x4BBF75,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_INNER_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_INNER_CHERRY)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_VALLEY_BAMBOO)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_VALLEY_HERB_FLOWERS)
                        .addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PenglaiRiftFeatures.PLACED_RETURN_SPACE_RIFT)
                        .build()
        ));

        context.register(CORE_IMMORTAL_ISLE, createBiome(
                0.7F, 0.85F, true,
                0xA6E4F0, 0xEAF7F5, 0x56D4CC, 0x338F94, 0x74DF9C, 0x5ECA86,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_CORE_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_CORE_CHERRY)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_CORE_SPRUCE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_CORE_LILY_FLOWERS)
                        .addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PenglaiRiftFeatures.PLACED_RETURN_SPACE_RIFT)
                        .build()
        ));

        // 化仙池畔与仙殿残苑禁止刷树和睡莲，防止植被侵入核心地标
        context.register(CORE_TRANSCENDENCE_POOL, createBiome(
                0.75F, 0.9F, false,
                0xB4ECF5, 0xEEF9F8, 0x5EE0D6, 0x3A9EA2, 0x7CE3A6, 0x66CC90,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_CORE_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_CORE_LILY_FLOWERS)
                        .build()
        ));

        context.register(CORE_IMMORTAL_PALACE, createBiome(
                0.65F, 0.8F, false,
                0x9ACCE0, 0xE2ECEF, 0x45A8B2, 0x2A737C, 0x62BA8E, 0x4FA37A,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_CORE_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_CORE_LILY_FLOWERS)
                        .build()
        ));

        context.register(OUTER_REED_SHOALS, createBiome(
                0.72F, 0.85F, true,
                0x8EC4CE, 0xD8E8E6, 0x3E8E8B, 0x255B5D, 0x79A678, 0x6B966B,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_OUTER_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_WILLOW_SHORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_COASTAL_REED)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_SHALLOW_LILY)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_VALLEY_HERB_FLOWERS)
                        .addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PenglaiRiftFeatures.PLACED_RETURN_SPACE_RIFT)
                        .build()
        ));

        context.register(INNER_GINKGO_GROVE, createBiome(
                0.68F, 0.72F, true,
                0x93C7D6, 0xE6ECE4, 0x469FA0, 0x2A6B70, 0x7EB374, 0x8FA96B,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_INNER_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_GINKGO_GROVE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_VALLEY_BAMBOO)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_VALLEY_HERB_FLOWERS)
                        .addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PenglaiRiftFeatures.PLACED_RETURN_SPACE_RIFT)
                        .build()
        ));

        context.register(INNER_MISTY_GLEN, createBiome(
                0.60F, 0.88F, true,
                0x7BAEC4, 0xD5E6E4, 0x368A94, 0x215A64, 0x599E7D, 0x4B8B6E,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_INNER_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_GLEN_WILLOW)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_JADE_SPRUCE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_COASTAL_REED)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_VALLEY_HERB_FLOWERS)
                        .addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PenglaiRiftFeatures.PLACED_RETURN_SPACE_RIFT)
                        .build()
        ));

        context.register(CORE_JADE_GROVE, createBiome(
                0.70F, 0.82F, true,
                0x9FD8E4, 0xE4F1EE, 0x4EB8B5, 0x2E7C80, 0x6BC492, 0x58B080,
                calmSpawns(),
                new BiomeGenerationSettings.Builder(placed, carvers)
                        .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PenglaiFeatures.PLACED_CORE_SPIRIT_ORE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_CORE_GINKGO)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_CORE_CHERRY)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_CORE_SPRUCE)
                        .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PenglaiFeatures.PLACED_CORE_LILY_FLOWERS)
                        .addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PenglaiRiftFeatures.PLACED_RETURN_SPACE_RIFT)
                        .build()
        ));
    }

    private static Biome createBiome(float temperature, float downfall, boolean hasPrecipitation,
                                     int skyColor, int fogColor, int waterColor, int waterFogColor,
                                     int grassColor, int foliageColor,
                                     MobSpawnSettings spawns, BiomeGenerationSettings generation) {
        BiomeSpecialEffects effects = new BiomeSpecialEffects.Builder()
                .skyColor(skyColor)
                .fogColor(fogColor)
                .waterColor(waterColor)
                .waterFogColor(waterFogColor)
                .grassColorOverride(grassColor)
                .foliageColorOverride(foliageColor)
                .build();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(hasPrecipitation)
                .temperature(temperature)
                .downfall(downfall)
                .specialEffects(effects)
                .mobSpawnSettings(spawns)
                .generationSettings(generation)
                .build();
    }

    private static MobSpawnSettings calmSpawns() {
        return new MobSpawnSettings.Builder().build();
    }

    private static MobSpawnSettings waterSpawns() {
        return new MobSpawnSettings.Builder()
                .addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.TROPICAL_FISH, 8, 2, 5))
                .addSpawn(MobCategory.UNDERGROUND_WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.GLOW_SQUID, 4, 1, 2))
                .build();
    }

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(Registries.BIOME, Penglai.id(name));
    }
}
