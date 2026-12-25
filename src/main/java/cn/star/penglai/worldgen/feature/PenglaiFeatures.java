package cn.star.penglai.worldgen.feature;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.ore.PenglaiOreBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.CherryFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.SpruceFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.AttachedToLeavesDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.BendingTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.CherryTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public final class PenglaiFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_CHERRY_TREE = configuredKey("cherry_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_JADE_SPRUCE = configuredKey("jade_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_BAMBOO_CLUSTER = configuredKey("bamboo_cluster");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_OUTER_BLOSSOM_FLOWERS = configuredKey("outer_blossom_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_VALLEY_HERB_FLOWERS = configuredKey("valley_herb_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_CORE_LILY_FLOWERS = configuredKey("core_lily_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_SHALLOW_LILY = configuredKey("shallow_lily");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_GLOW_PICKLE = configuredKey("glow_pickle");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_GINKGO_TREE = configuredKey("ginkgo_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_WILLOW_TREE = configuredKey("willow_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_COASTAL_REED = configuredKey("coastal_reed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_OUTER_SPIRIT_ORE = configuredKey("penglai_outer_spirit_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_INNER_SPIRIT_ORE = configuredKey("penglai_inner_spirit_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_CORE_SPIRIT_ORE = configuredKey("penglai_core_spirit_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_PEAK_JADE_ORE = configuredKey("penglai_peak_jade_ore");

    public static final ResourceKey<PlacedFeature> PLACED_OUTER_CHERRY = placedKey("outer_cherry");
    public static final ResourceKey<PlacedFeature> PLACED_INNER_CHERRY = placedKey("inner_cherry");
    public static final ResourceKey<PlacedFeature> PLACED_CORE_CHERRY = placedKey("core_cherry");
    public static final ResourceKey<PlacedFeature> PLACED_JADE_SPRUCE = placedKey("jade_spruce");
    public static final ResourceKey<PlacedFeature> PLACED_CORE_SPRUCE = placedKey("core_spruce");
    public static final ResourceKey<PlacedFeature> PLACED_BAMBOO_CLUSTER = placedKey("bamboo_cluster");
    public static final ResourceKey<PlacedFeature> PLACED_VALLEY_BAMBOO = placedKey("valley_bamboo");
    public static final ResourceKey<PlacedFeature> PLACED_OUTER_BLOSSOM_FLOWERS = placedKey("outer_blossom_flowers");
    public static final ResourceKey<PlacedFeature> PLACED_VALLEY_HERB_FLOWERS = placedKey("valley_herb_flowers");
    public static final ResourceKey<PlacedFeature> PLACED_CORE_LILY_FLOWERS = placedKey("core_lily_flowers");
    public static final ResourceKey<PlacedFeature> PLACED_SHALLOW_LILY = placedKey("shallow_lily");
    public static final ResourceKey<PlacedFeature> PLACED_GLOW_PICKLE = placedKey("glow_pickle");
    public static final ResourceKey<PlacedFeature> PLACED_GINKGO_GROVE = placedKey("ginkgo_grove");
    public static final ResourceKey<PlacedFeature> PLACED_CORE_GINKGO = placedKey("core_ginkgo");
    public static final ResourceKey<PlacedFeature> PLACED_WILLOW_SHORE = placedKey("willow_shore");
    public static final ResourceKey<PlacedFeature> PLACED_GLEN_WILLOW = placedKey("glen_willow");
    public static final ResourceKey<PlacedFeature> PLACED_COASTAL_REED = placedKey("coastal_reed");
    public static final ResourceKey<PlacedFeature> PLACED_OUTER_SPIRIT_ORE = placedKey("penglai_outer_spirit_ore");
    public static final ResourceKey<PlacedFeature> PLACED_INNER_SPIRIT_ORE = placedKey("penglai_inner_spirit_ore");
    public static final ResourceKey<PlacedFeature> PLACED_CORE_SPIRIT_ORE = placedKey("penglai_core_spirit_ore");
    public static final ResourceKey<PlacedFeature> PLACED_INNER_PEAK_JADE_ORE = placedKey("penglai_inner_peak_jade_ore");

    private PenglaiFeatures() {
    }

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(CFG_CHERRY_TREE, new ConfiguredFeature<>(
                Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(PenglaiNatureBlocks.PENGLAI_PEACH_LOG.get()),
                        new CherryTrunkPlacer(5, 1, 0,
                                UniformInt.of(1, 2),
                                UniformInt.of(2, 3),
                                UniformInt.of(-2, -1),
                                UniformInt.of(0, 1)),
                        BlockStateProvider.simple(PenglaiNatureBlocks.PENGLAI_PEACH_LEAVES.get()),
                        new CherryFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0), ConstantInt.of(5), 0.25F, 0.5F, 0.16F, 0.33F),
                        new TwoLayersFeatureSize(1, 0, 2)
                ).ignoreVines().build()
        ));

        context.register(CFG_JADE_SPRUCE, new ConfiguredFeature<>(
                Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(PenglaiNatureBlocks.AZURE_PINE_LOG.get()),
                        new StraightTrunkPlacer(6, 2, 1),
                        BlockStateProvider.simple(PenglaiNatureBlocks.AZURE_PINE_LEAVES.get()),
                        new SpruceFoliagePlacer(UniformInt.of(2, 3), UniformInt.of(0, 2), UniformInt.of(2, 3)),
                        new TwoLayersFeatureSize(2, 0, 2)
                ).ignoreVines().build()
        ));

        // 压低竹林灰化土概率，保持仙岛草色清爽
        context.register(CFG_BAMBOO_CLUSTER, new ConfiguredFeature<>(
                Feature.BAMBOO,
                new ProbabilityFeatureConfiguration(0.02F)
        ));

        BlockState spiritOrchid = PenglaiNatureBlocks.SPIRIT_ORCHID.get().defaultBlockState();
        BlockState mistLily = PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState();

        SimpleWeightedRandomList<BlockState> blossomFlowers = SimpleWeightedRandomList.<BlockState>builder()
                .add(Blocks.PINK_PETALS.defaultBlockState(), 5)
                .add(mistLily, 3)
                .add(spiritOrchid, 2)
                .add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 1)
                .add(Blocks.SHORT_GRASS.defaultBlockState(), 7)
                .build();

        SimpleWeightedRandomList<BlockState> valleyFlowers = SimpleWeightedRandomList.<BlockState>builder()
                .add(spiritOrchid, 5)
                .add(mistLily, 3)
                .add(Blocks.BLUE_ORCHID.defaultBlockState(), 2)
                .add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 2)
                .add(Blocks.SHORT_GRASS.defaultBlockState(), 7)
                .build();

        SimpleWeightedRandomList<BlockState> coreFlowers = SimpleWeightedRandomList.<BlockState>builder()
                .add(mistLily, 4)
                .add(spiritOrchid, 3)
                .add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 2)
                .add(Blocks.SHORT_GRASS.defaultBlockState(), 5)
                .build();

        context.register(CFG_OUTER_BLOSSOM_FLOWERS, flowerPatch(blossomFlowers, 18));
        context.register(CFG_VALLEY_HERB_FLOWERS, flowerPatch(valleyFlowers, 20));
        context.register(CFG_CORE_LILY_FLOWERS, flowerPatch(coreFlowers, 12));

        context.register(CFG_SHALLOW_LILY, new ConfiguredFeature<>(
                Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        6, 4, 1,
                        PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.LILY_PAD)))
                )
        ));

        context.register(CFG_GLOW_PICKLE, new ConfiguredFeature<>(
                Feature.SEA_PICKLE,
                new CountConfiguration(2)
        ));

        context.register(CFG_GINKGO_TREE, new ConfiguredFeature<>(
                Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(PenglaiFloraBlocks.GINKGO_LOG.get()),
                        new FancyTrunkPlacer(6, 4, 0),
                        BlockStateProvider.simple(PenglaiFloraBlocks.GINKGO_LEAVES.get()),
                        new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
                        new TwoLayersFeatureSize(1, 0, 2)
                ).ignoreVines().build()
        ));

        context.register(CFG_WILLOW_TREE, new ConfiguredFeature<>(
                Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(PenglaiFloraBlocks.WILLOW_LOG.get()),
                        new BendingTrunkPlacer(5, 2, 0, 3, UniformInt.of(1, 2)),
                        BlockStateProvider.simple(PenglaiFloraBlocks.WILLOW_LEAVES.get()),
                        new BlobFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 3),
                        new TwoLayersFeatureSize(1, 0, 2)
                ).decorators(List.of(
                        new AttachedToLeavesDecorator(
                                0.42F,
                                0,
                                0,
                                BlockStateProvider.simple(PenglaiFloraBlocks.WILLOW_DRAPE.get()),
                                1,
                                List.of(Direction.DOWN)
                        )
                )).ignoreVines().build()
        ));

        context.register(CFG_COASTAL_REED, new ConfiguredFeature<>(
                Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        32, 6, 2,
                        PlacementUtils.onlyWhenEmpty(
                                Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(BlockStateProvider.simple(PenglaiFloraBlocks.COASTAL_REED.get()))
                        )
                )
        ));

        RuleTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest jadeRockReplaceables = new BlockMatchTest(PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get());
        RuleTest mossyCliffReplaceables = new BlockMatchTest(PenglaiFloraBlocks.MOSSY_CLIFF_STONE.get());

        List<OreConfiguration.TargetBlockState> penglaiOreTargets = List.of(
                OreConfiguration.target(stoneReplaceables, PenglaiOreBlocks.PENGLAI_SPIRIT_STONE_ORE.get().defaultBlockState()),
                OreConfiguration.target(jadeRockReplaceables, PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE.get().defaultBlockState()),
                OreConfiguration.target(mossyCliffReplaceables, PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE.get().defaultBlockState())
        );

        context.register(CFG_OUTER_SPIRIT_ORE, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(penglaiOreTargets, 7, 0.1F)
        ));
        context.register(CFG_INNER_SPIRIT_ORE, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(penglaiOreTargets, 8, 0.05F)
        ));
        context.register(CFG_CORE_SPIRIT_ORE, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(penglaiOreTargets, 9, 0.0F)
        ));
        context.register(CFG_PEAK_JADE_ORE, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(
                        List.of(
                                OreConfiguration.target(jadeRockReplaceables, PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE.get().defaultBlockState()),
                                OreConfiguration.target(stoneReplaceables, PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE.get().defaultBlockState())
                        ),
                        6,
                        0.15F
                )
        ));
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        Block peachSapling = PenglaiNatureBlocks.PENGLAI_PEACH_SAPLING.get();
        Block azurePineSapling = PenglaiNatureBlocks.AZURE_PINE_SAPLING.get();
        Block ginkgoSapling = PenglaiFloraBlocks.GINKGO_SAPLING.get();
        Block willowSapling = PenglaiFloraBlocks.WILLOW_SAPLING.get();

        context.register(PLACED_OUTER_CHERRY, new PlacedFeature(
                configured.getOrThrow(CFG_CHERRY_TREE),
                treePlacement(RarityFilter.onAverageOnceEvery(4), peachSapling)
        ));

        context.register(PLACED_INNER_CHERRY, new PlacedFeature(
                configured.getOrThrow(CFG_CHERRY_TREE),
                treePlacement(RarityFilter.onAverageOnceEvery(3), peachSapling)
        ));

        context.register(PLACED_CORE_CHERRY, new PlacedFeature(
                configured.getOrThrow(CFG_CHERRY_TREE),
                treePlacement(RarityFilter.onAverageOnceEvery(5), peachSapling)
        ));

        context.register(PLACED_JADE_SPRUCE, new PlacedFeature(
                configured.getOrThrow(CFG_JADE_SPRUCE),
                treePlacement(RarityFilter.onAverageOnceEvery(2), azurePineSapling)
        ));

        context.register(PLACED_CORE_SPRUCE, new PlacedFeature(
                configured.getOrThrow(CFG_JADE_SPRUCE),
                treePlacement(RarityFilter.onAverageOnceEvery(4), azurePineSapling)
        ));

        context.register(PLACED_BAMBOO_CLUSTER, new PlacedFeature(
                configured.getOrThrow(CFG_BAMBOO_CLUSTER),
                List.of(
                        CountPlacement.of(10),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_VALLEY_BAMBOO, new PlacedFeature(
                configured.getOrThrow(CFG_BAMBOO_CLUSTER),
                List.of(
                        RarityFilter.onAverageOnceEvery(4),
                        CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_OUTER_BLOSSOM_FLOWERS, flowerPlacement(configured.getOrThrow(CFG_OUTER_BLOSSOM_FLOWERS), 2));
        context.register(PLACED_VALLEY_HERB_FLOWERS, flowerPlacement(configured.getOrThrow(CFG_VALLEY_HERB_FLOWERS), 2));
        context.register(PLACED_CORE_LILY_FLOWERS, flowerPlacement(configured.getOrThrow(CFG_CORE_LILY_FLOWERS), 3));

        context.register(PLACED_SHALLOW_LILY, new PlacedFeature(
                configured.getOrThrow(CFG_SHALLOW_LILY),
                List.of(
                        RarityFilter.onAverageOnceEvery(8),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_GLOW_PICKLE, new PlacedFeature(
                configured.getOrThrow(CFG_GLOW_PICKLE),
                List.of(
                        RarityFilter.onAverageOnceEvery(12),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_GINKGO_GROVE, new PlacedFeature(
                configured.getOrThrow(CFG_GINKGO_TREE),
                treePlacement(RarityFilter.onAverageOnceEvery(2), ginkgoSapling)
        ));

        context.register(PLACED_CORE_GINKGO, new PlacedFeature(
                configured.getOrThrow(CFG_GINKGO_TREE),
                treePlacement(RarityFilter.onAverageOnceEvery(4), ginkgoSapling)
        ));

        context.register(PLACED_WILLOW_SHORE, new PlacedFeature(
                configured.getOrThrow(CFG_WILLOW_TREE),
                treePlacement(RarityFilter.onAverageOnceEvery(3), willowSapling)
        ));

        context.register(PLACED_GLEN_WILLOW, new PlacedFeature(
                configured.getOrThrow(CFG_WILLOW_TREE),
                treePlacement(RarityFilter.onAverageOnceEvery(2), willowSapling)
        ));

        context.register(PLACED_COASTAL_REED, new PlacedFeature(
                configured.getOrThrow(CFG_COASTAL_REED),
                List.of(
                        CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_OUTER_SPIRIT_ORE, new PlacedFeature(
                configured.getOrThrow(CFG_OUTER_SPIRIT_ORE),
                List.of(
                        CountPlacement.of(10),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(4), VerticalAnchor.absolute(68)),
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_INNER_SPIRIT_ORE, new PlacedFeature(
                configured.getOrThrow(CFG_INNER_SPIRIT_ORE),
                List.of(
                        CountPlacement.of(16),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(4), VerticalAnchor.absolute(88)),
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_CORE_SPIRIT_ORE, new PlacedFeature(
                configured.getOrThrow(CFG_CORE_SPIRIT_ORE),
                List.of(
                        CountPlacement.of(24),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(4), VerticalAnchor.absolute(112)),
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_INNER_PEAK_JADE_ORE, new PlacedFeature(
                configured.getOrThrow(CFG_PEAK_JADE_ORE),
                List.of(
                        CountPlacement.of(8),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(72), VerticalAnchor.absolute(152)),
                        BiomeFilter.biome()
                )
        ));
    }

    private static ConfiguredFeature<?, ?> flowerPatch(SimpleWeightedRandomList<BlockState> list, int tries) {
        return new ConfiguredFeature<>(
                Feature.FLOWER,
                new RandomPatchConfiguration(
                        tries, 5, 2,
                        PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(list)))
                )
        );
    }

    private static PlacedFeature flowerPlacement(net.minecraft.core.Holder<ConfiguredFeature<?, ?>> feature, int rarity) {
        return new PlacedFeature(
                feature,
                List.of(
                        RarityFilter.onAverageOnceEvery(rarity),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        );
    }

    private static List<PlacementModifier> treePlacement(PlacementModifier frequency, Block sapling) {
        return List.of(
                frequency,
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(0),
                PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                PlacementUtils.filteredByBlockSurvival(sapling),
                BiomeFilter.biome()
        );
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Penglai.id(name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Penglai.id(name));
    }
}
