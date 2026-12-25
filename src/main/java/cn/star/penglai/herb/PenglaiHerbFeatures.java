package cn.star.penglai.herb;

import cn.star.penglai.Penglai;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import java.util.List;

public final class PenglaiHerbFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_OVERWORLD_COMMON_HERBS =
            configuredKey("overworld_common_herbs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_OVERWORLD_SPIRIT_HERBS =
            configuredKey("overworld_spirit_herbs");

    public static final ResourceKey<PlacedFeature> PLACED_OVERWORLD_COMMON_HERBS =
            placedKey("overworld_common_herbs");
    public static final ResourceKey<PlacedFeature> PLACED_OVERWORLD_SPIRIT_HERBS =
            placedKey("overworld_spirit_herbs");

    private PenglaiHerbFeatures() {
    }

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        SimpleWeightedRandomList<BlockState> commonHerbs = SimpleWeightedRandomList.<BlockState>builder()
                .add(PenglaiHerbBlocks.DEW_CONDENSE_GRASS.get().defaultBlockState(), 5)
                .add(PenglaiHerbBlocks.CRIMSON_BLOOD_VINE.get().defaultBlockState(), 4)
                .add(PenglaiHerbBlocks.MOONLIGHT_ORCHID.get().defaultBlockState(), 4)
                .add(PenglaiHerbBlocks.STONE_MARROW_MOSS.get().defaultBlockState(), 4)
                .add(PenglaiHerbBlocks.CLEARHEART_BAMBOO_SHOOT.get().defaultBlockState(), 4)
                .add(PenglaiHerbBlocks.GOLDEN_CUP_LINGZHI.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.AZURE_CLOUD_FERN.get().defaultBlockState(), 4)
                .add(PenglaiHerbBlocks.AMBER_CICADA_FLOWER.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.FROST_SILKWORM_HERB.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.CINNABAR_KNOTWEED.get().defaultBlockState(), 4)
                .add(PenglaiHerbBlocks.JADE_CALAMUS.get().defaultBlockState(), 4)
                .add(PenglaiHerbBlocks.MIST_BELL_GRASS.get().defaultBlockState(), 4)
                .build();

        SimpleWeightedRandomList<BlockState> spiritHerbs = SimpleWeightedRandomList.<BlockState>builder()
                .add(PenglaiHerbBlocks.CRIMSON_FLAME_BERRY.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.FROST_JADE_LOTUS.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.THUNDER_PURPLE_BAMBOO.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.SPIRIT_DEVOUR_VINE.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.SWORDLEAF_IRON_ORCHID.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.EMERALD_LINGZHI.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.NINE_APERTURE_GINSENG.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.STARLIGHT_GINKGO.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.PHOENIX_FEATHER_GRASS.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.LUNAR_MIRROR_LOTUS.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.DRAGON_SCALE_ALOE.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.NETHER_LANTERN_FRUIT.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.AZURE_WIND_ORCHID.get().defaultBlockState(), 3)
                .build();

        context.register(CFG_OVERWORLD_COMMON_HERBS, new ConfiguredFeature<>(
                Feature.FLOWER,
                new RandomPatchConfiguration(
                        4, 3, 2,
                        PlacementUtils.onlyWhenEmpty(
                                Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(commonHerbs))
                        )
                )
        ));

        context.register(CFG_OVERWORLD_SPIRIT_HERBS, new ConfiguredFeature<>(
                Feature.FLOWER,
                new RandomPatchConfiguration(
                        2, 2, 2,
                        PlacementUtils.onlyWhenEmpty(
                                Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(spiritHerbs))
                        )
                )
        ));
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(PLACED_OVERWORLD_COMMON_HERBS, new PlacedFeature(
                configured.getOrThrow(CFG_OVERWORLD_COMMON_HERBS),
                List.of(
                        RarityFilter.onAverageOnceEvery(9),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_OVERWORLD_SPIRIT_HERBS, new PlacedFeature(
                configured.getOrThrow(CFG_OVERWORLD_SPIRIT_HERBS),
                List.of(
                        RarityFilter.onAverageOnceEvery(80),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Penglai.id(name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Penglai.id(name));
    }
}
