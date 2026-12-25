package cn.star.penglai.worldgen.overworld;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.ore.PenglaiOreBlocks;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public final class PenglaiOverworldOres {
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_SPIRIT_STONE_DEEP = configuredKey("spirit_stone_ore_deep");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_SPIRIT_STONE_BAND = configuredKey("spirit_stone_ore_band");

    public static final ResourceKey<PlacedFeature> PLACED_SPIRIT_STONE_DEEP = placedKey("spirit_stone_ore_deep");
    public static final ResourceKey<PlacedFeature> PLACED_SPIRIT_STONE_BAND = placedKey("spirit_stone_ore_band");

    private PenglaiOverworldOres() {
    }

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

        List<OreConfiguration.TargetBlockState> targets = List.of(
                OreConfiguration.target(stoneReplaceables, PenglaiOreBlocks.SPIRIT_STONE_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, PenglaiOreBlocks.DEEPSLATE_SPIRIT_STONE_ORE.get().defaultBlockState())
        );

        context.register(CFG_SPIRIT_STONE_DEEP, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(targets, 5, 0.2F)
        ));

        context.register(CFG_SPIRIT_STONE_BAND, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(targets, 4, 0.35F)
        ));
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(PLACED_SPIRIT_STONE_DEEP, new PlacedFeature(
                configured.getOrThrow(CFG_SPIRIT_STONE_DEEP),
                List.of(
                        CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-1)),
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_SPIRIT_STONE_BAND, new PlacedFeature(
                configured.getOrThrow(CFG_SPIRIT_STONE_BAND),
                List.of(
                        RarityFilter.onAverageOnceEvery(2),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(10)),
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
