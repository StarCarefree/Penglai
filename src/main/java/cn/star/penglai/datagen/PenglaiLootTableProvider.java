package cn.star.penglai.datagen;

import cn.star.penglai.loot.PenglaiStructureChestLoot;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class PenglaiLootTableProvider extends LootTableProvider {
    public PenglaiLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(
                new SubProviderEntry(PenglaiBlockLootSubProvider::new, LootContextParamSets.BLOCK),
                new SubProviderEntry(PenglaiChestLoot::new, LootContextParamSets.CHEST)
        ), registries);
    }

    private record PenglaiChestLoot(HolderLookup.Provider registries) implements LootTableSubProvider {
        @Override
        public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
            PenglaiStructureChestLoot.generateAllStructureChests(output);
        }
    }
}
