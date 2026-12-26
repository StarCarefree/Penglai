package cn.star.penglai.herb;

import cn.star.penglai.Penglai;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import java.util.List;

public final class PenglaiHerbFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_OVERWORLD_COMMON_HERBS =
            configuredKey("overworld_common_herbs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_OVERWORLD_SPIRIT_HERBS =
            configuredKey("overworld_spirit_herbs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_OVERWORLD_CAVE_HERBS =
            configuredKey("overworld_cave_herbs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_PENGLAI_OUTER_HERBS =
            configuredKey("penglai_outer_herbs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_PENGLAI_INNER_RARE_HERBS =
            configuredKey("penglai_inner_rare_herbs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_PENGLAI_CORE_RARE_HERBS =
            configuredKey("penglai_core_rare_herbs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_PENGLAI_POOL_RARE_HERBS =
            configuredKey("penglai_pool_rare_herbs");

    public static final ResourceKey<PlacedFeature> PLACED_OVERWORLD_COMMON_HERBS =
            placedKey("overworld_common_herbs");
    public static final ResourceKey<PlacedFeature> PLACED_OVERWORLD_SPIRIT_HERBS =
            placedKey("overworld_spirit_herbs");
    public static final ResourceKey<PlacedFeature> PLACED_OVERWORLD_CAVE_HERBS =
            placedKey("overworld_cave_herbs");
    public static final ResourceKey<PlacedFeature> PLACED_PENGLAI_OUTER_HERBS =
            placedKey("penglai_outer_herbs");
    public static final ResourceKey<PlacedFeature> PLACED_PENGLAI_INNER_RARE_HERBS =
            placedKey("penglai_inner_rare_herbs");
    public static final ResourceKey<PlacedFeature> PLACED_PENGLAI_CORE_RARE_HERBS =
            placedKey("penglai_core_rare_herbs");
    public static final ResourceKey<PlacedFeature> PLACED_PENGLAI_POOL_RARE_HERBS =
            placedKey("penglai_pool_rare_herbs");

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
                .add(PenglaiHerbBlocks.SNOW_PLUME_GRASS.get().defaultBlockState(), 4)
                .add(PenglaiHerbBlocks.SAND_GOLD_CISTANCHE.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.CAVE_GLOW_AGARIC.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.SAKURA_SPIRIT_TEA.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.TIDAL_KELP_BUD.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.SWAMP_MIASMA_REED.get().defaultBlockState(), 3)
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
                .add(PenglaiHerbBlocks.JADE_DEW_PEONY.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.WIND_CHIME_BAMBOO.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.CORAL_PEARL_SEAWEED.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.SUNFIRE_MARIGOLD.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.TURTLE_SHELL_MOSS.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.PHANTOM_FOX_TAIL.get().defaultBlockState(), 2)
                .build();

        SimpleWeightedRandomList<BlockState> caveHerbs = SimpleWeightedRandomList.<BlockState>builder()
                .add(PenglaiHerbBlocks.CAVE_GLOW_AGARIC.get().defaultBlockState(), 5)
                .add(PenglaiHerbBlocks.STONE_MARROW_MOSS.get().defaultBlockState(), 3)
                .build();

        SimpleWeightedRandomList<BlockState> penglaiOuterHerbs = SimpleWeightedRandomList.<BlockState>builder()
                .add(PenglaiHerbBlocks.SNOW_PLUME_GRASS.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.SAND_GOLD_CISTANCHE.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.SAKURA_SPIRIT_TEA.get().defaultBlockState(), 4)
                .add(PenglaiHerbBlocks.TIDAL_KELP_BUD.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.SWAMP_MIASMA_REED.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.JADE_DEW_PEONY.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.WIND_CHIME_BAMBOO.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.CORAL_PEARL_SEAWEED.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.SUNFIRE_MARIGOLD.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.TURTLE_SHELL_MOSS.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.PHANTOM_FOX_TAIL.get().defaultBlockState(), 2)
                .build();

        SimpleWeightedRandomList<BlockState> penglaiInnerRareHerbs = SimpleWeightedRandomList.<BlockState>builder()
                .add(PenglaiHerbBlocks.CLOUD_SEA_SNOW_LOTUS.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.GINKGO_GOLDEN_FRUIT.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.MISTY_ORCHID_HEART.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.JADE_VEIN_FUNGUS.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.STARFALL_ASTROLABE_GRASS.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.SUNKEN_ABYSS_LOTUS.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.ALCHEMY_ASH_BLOOM.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.SCRIPTURE_INK_FERN.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.PURPLE_THUNDER_DENDROBIUM.get().defaultBlockState(), 2)
                .build();

        SimpleWeightedRandomList<BlockState> penglaiCoreRareHerbs = SimpleWeightedRandomList.<BlockState>builder()
                .add(PenglaiHerbBlocks.IMMORTAL_PALACE_AGARWOOD.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.BELL_CHIME_GRASS.get().defaultBlockState(), 3)
                .add(PenglaiHerbBlocks.GINKGO_GOLDEN_FRUIT.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.PURPLE_THUNDER_DENDROBIUM.get().defaultBlockState(), 2)
                .add(PenglaiHerbBlocks.JADE_VEIN_FUNGUS.get().defaultBlockState(), 2)
                .build();

        SimpleWeightedRandomList<BlockState> penglaiPoolRareHerbs = SimpleWeightedRandomList.<BlockState>builder()
                .add(PenglaiHerbBlocks.TRANSCENDENCE_DEW_LILY.get().defaultBlockState(), 4)
                .build();

        registerPatch(context, CFG_OVERWORLD_COMMON_HERBS, commonHerbs, 4, 3, 2);
        registerPatch(context, CFG_OVERWORLD_SPIRIT_HERBS, spiritHerbs, 2, 2, 2);
        registerPatch(context, CFG_OVERWORLD_CAVE_HERBS, caveHerbs, 3, 2, 2);
        registerPatch(context, CFG_PENGLAI_OUTER_HERBS, penglaiOuterHerbs, 3, 3, 2);
        registerPatch(context, CFG_PENGLAI_INNER_RARE_HERBS, penglaiInnerRareHerbs, 2, 2, 2);
        registerPatch(context, CFG_PENGLAI_CORE_RARE_HERBS, penglaiCoreRareHerbs, 2, 2, 2);
        registerPatch(context, CFG_PENGLAI_POOL_RARE_HERBS, penglaiPoolRareHerbs, 2, 3, 2);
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

        context.register(PLACED_OVERWORLD_CAVE_HERBS, new PlacedFeature(
                configured.getOrThrow(CFG_OVERWORLD_CAVE_HERBS),
                List.of(
                        CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(56)),
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_PENGLAI_OUTER_HERBS, new PlacedFeature(
                configured.getOrThrow(CFG_PENGLAI_OUTER_HERBS),
                List.of(
                        RarityFilter.onAverageOnceEvery(6),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_PENGLAI_INNER_RARE_HERBS, new PlacedFeature(
                configured.getOrThrow(CFG_PENGLAI_INNER_RARE_HERBS),
                List.of(
                        RarityFilter.onAverageOnceEvery(10),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_PENGLAI_CORE_RARE_HERBS, new PlacedFeature(
                configured.getOrThrow(CFG_PENGLAI_CORE_RARE_HERBS),
                List.of(
                        RarityFilter.onAverageOnceEvery(8),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_PENGLAI_POOL_RARE_HERBS, new PlacedFeature(
                configured.getOrThrow(CFG_PENGLAI_POOL_RARE_HERBS),
                List.of(
                        RarityFilter.onAverageOnceEvery(6),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));
    }

    private static void registerPatch(BootstrapContext<ConfiguredFeature<?, ?>> context,
                                      ResourceKey<ConfiguredFeature<?, ?>> key,
                                      SimpleWeightedRandomList<BlockState> list,
                                      int tries,
                                      int xzSpread,
                                      int ySpread) {
        context.register(key, new ConfiguredFeature<>(
                Feature.FLOWER,
                new RandomPatchConfiguration(
                        tries, xzSpread, ySpread,
                        PlacementUtils.onlyWhenEmpty(
                                Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(list))
                        )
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
