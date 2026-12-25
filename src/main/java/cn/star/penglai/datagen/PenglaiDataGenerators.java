package cn.star.penglai.datagen;

import cn.star.penglai.Penglai;
import cn.star.penglai.herb.PenglaiHerbFeatures;
import cn.star.penglai.loot.PenglaiGlobalLootModifiersProvider;
import cn.star.penglai.rift.PenglaiRiftFeatures;
import cn.star.penglai.worldgen.biome.PenglaiBiomes;
import cn.star.penglai.worldgen.density.PenglaiNoiseSettings;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.feature.PenglaiFeatures;
import cn.star.penglai.worldgen.overworld.PenglaiOverworldOres;
import cn.star.penglai.worldgen.structure.PenglaiStructures;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public final class PenglaiDataGenerators {
    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.DIMENSION_TYPE, PenglaiDimensions::bootstrapDimensionType)
            .add(Registries.CONFIGURED_FEATURE, ctx -> {
                PenglaiFeatures.bootstrapConfigured(ctx);
                PenglaiOverworldOres.bootstrapConfigured(ctx);
                PenglaiRiftFeatures.bootstrapConfigured(ctx);
                PenglaiHerbFeatures.bootstrapConfigured(ctx);
            })
            .add(Registries.PLACED_FEATURE, ctx -> {
                PenglaiFeatures.bootstrapPlaced(ctx);
                PenglaiOverworldOres.bootstrapPlaced(ctx);
                PenglaiRiftFeatures.bootstrapPlaced(ctx);
                PenglaiHerbFeatures.bootstrapPlaced(ctx);
            })
            .add(Registries.BIOME, PenglaiBiomes::bootstrap)
            .add(Registries.NOISE_SETTINGS, PenglaiNoiseSettings::bootstrap)
            .add(Registries.LEVEL_STEM, PenglaiDimensions::bootstrapLevelStem)
            .add(Registries.STRUCTURE, PenglaiStructures::bootstrapStructures)
            .add(Registries.STRUCTURE_SET, PenglaiStructures::bootstrapStructureSets);

    private PenglaiDataGenerators() {
    }

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        DatapackBuiltinEntriesProvider datapackProvider = new DatapackBuiltinEntriesProvider(
                output, lookupProvider, BUILDER, Set.of(Penglai.MODID)
        );
        CompletableFuture<HolderLookup.Provider> registries = datapackProvider.getRegistryProvider();

        generator.addProvider(event.includeServer(), datapackProvider);
        generator.addProvider(event.includeServer(), new PenglaiBiomeTagsProvider(
                output, registries, existingFileHelper
        ));
        generator.addProvider(event.includeServer(), new PenglaiBlockTagsProvider(
                output, registries, existingFileHelper
        ));
        generator.addProvider(event.includeServer(), new PenglaiLootTableProvider(
                output, registries
        ));
        generator.addProvider(event.includeServer(), new PenglaiGlobalLootModifiersProvider(
                output, registries
        ));
        generator.addProvider(event.includeServer(), new PenglaiRecipeProvider(
                output, registries
        ));

        generator.addProvider(event.includeClient(), new PenglaiBlockStateProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new PenglaiItemModelProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new PenglaiLanguageProvider(output, "en_us"));
        generator.addProvider(event.includeClient(), new PenglaiLanguageProvider(output, "zh_cn"));
    }
}
