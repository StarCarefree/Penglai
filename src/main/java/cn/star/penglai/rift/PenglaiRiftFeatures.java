package cn.star.penglai.rift;

import cn.star.penglai.Penglai;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class PenglaiRiftFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, Penglai.MODID);

    public static final DeferredHolder<Feature<?>, SpaceRiftFeature> SPACE_RIFT =
            FEATURES.register("space_rift", SpaceRiftFeature::new);

    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_UNSTABLE_SPACE_RIFT = configuredKey("unstable_space_rift");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_STABLE_SPACE_RIFT = configuredKey("stable_space_rift");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CFG_RETURN_SPACE_RIFT = configuredKey("return_space_rift");

    public static final ResourceKey<PlacedFeature> PLACED_UNSTABLE_SPACE_RIFT = placedKey("unstable_space_rift");
    public static final ResourceKey<PlacedFeature> PLACED_STABLE_SPACE_RIFT = placedKey("stable_space_rift");
    public static final ResourceKey<PlacedFeature> PLACED_RETURN_SPACE_RIFT = placedKey("return_space_rift");

    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);

    private PenglaiRiftFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        if (REGISTERED.compareAndSet(false, true)) {
            FEATURES.register(modEventBus);
        }
    }

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(CFG_UNSTABLE_SPACE_RIFT, new ConfiguredFeature<>(
                SPACE_RIFT.get(),
                new SpaceRiftFeature.Config(SpaceRiftFeature.KIND_UNSTABLE)
        ));
        context.register(CFG_STABLE_SPACE_RIFT, new ConfiguredFeature<>(
                SPACE_RIFT.get(),
                new SpaceRiftFeature.Config(SpaceRiftFeature.KIND_STABLE)
        ));
        context.register(CFG_RETURN_SPACE_RIFT, new ConfiguredFeature<>(
                SPACE_RIFT.get(),
                new SpaceRiftFeature.Config(SpaceRiftFeature.KIND_RETURN)
        ));
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(PLACED_UNSTABLE_SPACE_RIFT, new PlacedFeature(
                configured.getOrThrow(CFG_UNSTABLE_SPACE_RIFT),
                List.of(
                        RarityFilter.onAverageOnceEvery(24),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(40)),
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_STABLE_SPACE_RIFT, new PlacedFeature(
                configured.getOrThrow(CFG_STABLE_SPACE_RIFT),
                List.of(
                        RarityFilter.onAverageOnceEvery(48),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));

        context.register(PLACED_RETURN_SPACE_RIFT, new PlacedFeature(
                configured.getOrThrow(CFG_RETURN_SPACE_RIFT),
                List.of(
                        RarityFilter.onAverageOnceEvery(64),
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
