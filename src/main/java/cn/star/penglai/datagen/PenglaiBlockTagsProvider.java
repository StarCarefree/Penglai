package cn.star.penglai.datagen;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.ore.PenglaiOreBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.herb.PenglaiHerbBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public final class PenglaiBlockTagsProvider extends BlockTagsProvider {
    public PenglaiBlockTagsProvider(PackOutput output,
                                    CompletableFuture<HolderLookup.Provider> lookupProvider,
                                    @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Penglai.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // 让灵苔土与药田灵壤支持化仙池畔与药园花草药材自然存活和种植
        tag(BlockTags.DIRT).add(
                PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get(),
                PenglaiFarmBlocks.SPIRIT_FARMLAND.get()
        );
        tag(BlockTags.SAND).add(PenglaiFloraBlocks.COASTAL_SILT_SAND.get());

        IntrinsicTagAppender<Block> pickaxe = tag(BlockTags.MINEABLE_WITH_PICKAXE);
        PenglaiJadeBlocks.allBlocks().forEach(b -> pickaxe.add(b.get()));
        PenglaiTileBlocks.allBlocks().forEach(b -> pickaxe.add(b.get()));
        PenglaiSlateBlocks.allBlocks().forEach(b -> pickaxe.add(b.get()));
        PenglaiOreBlocks.allBlocks().forEach(b -> pickaxe.add(b.get()));
        PenglaiFormationBlocks.allBlocks().forEach(b -> pickaxe.add(b.get()));
        pickaxe.add(
                PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get(),
                PenglaiRusticBlocks.RAMMED_EARTH.get(),
                PenglaiRusticBlocks.RAMMED_EARTH_STAIRS.get(),
                PenglaiRusticBlocks.RAMMED_EARTH_SLAB.get(),
                PenglaiRusticBlocks.RAMMED_EARTH_WALL.get(),
                PenglaiRusticBlocks.LIME_PLASTER_WALL.get(),
                PenglaiRusticBlocks.LIME_PLASTER_TRIM.get(),
                PenglaiRusticBlocks.SEA_WORN_FLAGSTONE.get(),
                PenglaiRusticBlocks.STONE_STEPPING_SLAB.get(),
                PenglaiTimberBlocks.JADE_DOUGONG.get(),
                PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get(),
                PenglaiPropBlocks.STONE_BENCH.get(),
                PenglaiPropBlocks.JADE_INCENSE_CENSER.get(),
                PenglaiPropBlocks.JADE_WIND_CHIME.get(),
                PenglaiPropBlocks.JADE_SCREEN_PANEL.get(),
                PenglaiPropBlocks.LOTUS_STONE_BASIN.get(),
                PenglaiPropBlocks.CLOUD_JADE_TILES.get(),
                PenglaiPropBlocks.IMMORTAL_TRIPOD_DING.get(),
                PenglaiPropBlocks.IMMORTAL_JADE_THRONE.get(),
                PenglaiFloraBlocks.MOSSY_CLIFF_STONE.get()
        );

        tag(BlockTags.NEEDS_STONE_TOOL).add(PenglaiOreBlocks.SPIRIT_STONE_BLOCK.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(
                PenglaiOreBlocks.SPIRIT_STONE_ORE.get(),
                PenglaiOreBlocks.DEEPSLATE_SPIRIT_STONE_ORE.get(),
                PenglaiOreBlocks.PENGLAI_SPIRIT_STONE_ORE.get(),
                PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE.get()
        );

        tag(BlockTags.MINEABLE_WITH_AXE).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_LOG.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_WOOD.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_PLANKS.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_STAIRS.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_SLAB.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_FENCE.get(),
                PenglaiNatureBlocks.AZURE_PINE_LOG.get(),
                PenglaiNatureBlocks.AZURE_PINE_WOOD.get(),
                PenglaiNatureBlocks.AZURE_PINE_PLANKS.get(),
                PenglaiNatureBlocks.AZURE_PINE_STAIRS.get(),
                PenglaiNatureBlocks.AZURE_PINE_SLAB.get(),
                PenglaiNatureBlocks.AZURE_PINE_FENCE.get(),
                PenglaiRusticBlocks.SEASONED_BAMBOO_PLANKS.get(),
                PenglaiRusticBlocks.BAMBOO_LATTICE.get(),
                PenglaiRusticBlocks.BAMBOO_LANTERN.get(),
                PenglaiTimberBlocks.AGED_NANMU_LOG.get(),
                PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(),
                PenglaiTimberBlocks.AGED_NANMU_BEAM.get(),
                PenglaiTimberBlocks.AGED_NANMU_PLANKS.get(),
                PenglaiTimberBlocks.AGED_NANMU_STAIRS.get(),
                PenglaiTimberBlocks.AGED_NANMU_SLAB.get(),
                PenglaiTimberBlocks.AGED_NANMU_FENCE.get(),
                PenglaiTimberBlocks.CARVED_NANMU_PANEL.get(),
                PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(),
                PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(),
                PenglaiTimberBlocks.NANMU_DOUGONG.get(),
                PenglaiPropBlocks.SCHOLAR_LOW_TABLE.get(),
                PenglaiPropBlocks.IMMORTAL_HALL_CHAIR.get(),
                PenglaiFloraBlocks.GINKGO_LOG.get(),
                PenglaiFloraBlocks.GINKGO_WOOD.get(),
                PenglaiFloraBlocks.GINKGO_PLANKS.get(),
                PenglaiFloraBlocks.GINKGO_STAIRS.get(),
                PenglaiFloraBlocks.GINKGO_SLAB.get(),
                PenglaiFloraBlocks.GINKGO_FENCE.get(),
                PenglaiFloraBlocks.WILLOW_LOG.get(),
                PenglaiFloraBlocks.WILLOW_PLANKS.get()
        );

        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(
                PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get(),
                PenglaiFarmBlocks.SPIRIT_FARMLAND.get(),
                PenglaiRusticBlocks.RAMMED_EARTH.get(),
                PenglaiRusticBlocks.RAMMED_EARTH_STAIRS.get(),
                PenglaiRusticBlocks.RAMMED_EARTH_SLAB.get(),
                PenglaiRusticBlocks.RAMMED_EARTH_WALL.get(),
                PenglaiFloraBlocks.COASTAL_SILT_SAND.get()
        );
        tag(BlockTags.MINEABLE_WITH_HOE).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_LEAVES.get(),
                PenglaiNatureBlocks.AZURE_PINE_LEAVES.get(),
                PenglaiRusticBlocks.REED_THATCH_BLOCK.get(),
                PenglaiRusticBlocks.REED_THATCH_STAIRS.get(),
                PenglaiRusticBlocks.REED_THATCH_SLAB.get(),
                PenglaiRusticBlocks.REED_THATCH_EAVE.get(),
                PenglaiFloraBlocks.GINKGO_LEAVES.get(),
                PenglaiFloraBlocks.WILLOW_LEAVES.get()
        );

        tag(BlockTags.LOGS).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_LOG.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_WOOD.get(),
                PenglaiNatureBlocks.AZURE_PINE_LOG.get(),
                PenglaiNatureBlocks.AZURE_PINE_WOOD.get(),
                PenglaiTimberBlocks.AGED_NANMU_LOG.get(),
                PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(),
                PenglaiTimberBlocks.AGED_NANMU_BEAM.get(),
                PenglaiFloraBlocks.GINKGO_LOG.get(),
                PenglaiFloraBlocks.GINKGO_WOOD.get(),
                PenglaiFloraBlocks.WILLOW_LOG.get()
        );
        tag(BlockTags.LOGS_THAT_BURN).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_LOG.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_WOOD.get(),
                PenglaiNatureBlocks.AZURE_PINE_LOG.get(),
                PenglaiNatureBlocks.AZURE_PINE_WOOD.get(),
                PenglaiTimberBlocks.AGED_NANMU_LOG.get(),
                PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(),
                PenglaiTimberBlocks.AGED_NANMU_BEAM.get(),
                PenglaiFloraBlocks.GINKGO_LOG.get(),
                PenglaiFloraBlocks.GINKGO_WOOD.get(),
                PenglaiFloraBlocks.WILLOW_LOG.get()
        );
        tag(BlockTags.PLANKS).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_PLANKS.get(),
                PenglaiNatureBlocks.AZURE_PINE_PLANKS.get(),
                PenglaiRusticBlocks.SEASONED_BAMBOO_PLANKS.get(),
                PenglaiTimberBlocks.AGED_NANMU_PLANKS.get(),
                PenglaiFloraBlocks.GINKGO_PLANKS.get(),
                PenglaiFloraBlocks.WILLOW_PLANKS.get()
        );
        tag(BlockTags.LEAVES).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_LEAVES.get(),
                PenglaiNatureBlocks.AZURE_PINE_LEAVES.get(),
                PenglaiFloraBlocks.GINKGO_LEAVES.get(),
                PenglaiFloraBlocks.WILLOW_LEAVES.get()
        );
        tag(BlockTags.SAPLINGS).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_SAPLING.get(),
                PenglaiNatureBlocks.AZURE_PINE_SAPLING.get(),
                PenglaiFloraBlocks.GINKGO_SAPLING.get(),
                PenglaiFloraBlocks.WILLOW_SAPLING.get()
        );

        tag(BlockTags.STAIRS).add(
                PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(),
                PenglaiTileBlocks.CELADON_TILE_STAIRS.get(),
                PenglaiTileBlocks.BLUESTONE_STAIRS.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_STAIRS.get(),
                PenglaiNatureBlocks.AZURE_PINE_STAIRS.get(),
                PenglaiRusticBlocks.RAMMED_EARTH_STAIRS.get(),
                PenglaiRusticBlocks.REED_THATCH_STAIRS.get(),
                PenglaiTimberBlocks.AGED_NANMU_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(),
                PenglaiFloraBlocks.GINKGO_STAIRS.get()
        );
        tag(BlockTags.WOODEN_STAIRS).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_STAIRS.get(),
                PenglaiNatureBlocks.AZURE_PINE_STAIRS.get(),
                PenglaiTimberBlocks.AGED_NANMU_STAIRS.get(),
                PenglaiFloraBlocks.GINKGO_STAIRS.get()
        );

        tag(BlockTags.SLABS).add(
                PenglaiJadeBlocks.WHITE_JADE_SLAB.get(),
                PenglaiTileBlocks.CELADON_TILE_SLAB.get(),
                PenglaiTileBlocks.BLUESTONE_SLAB.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_SLAB.get(),
                PenglaiNatureBlocks.AZURE_PINE_SLAB.get(),
                PenglaiRusticBlocks.RAMMED_EARTH_SLAB.get(),
                PenglaiRusticBlocks.REED_THATCH_SLAB.get(),
                PenglaiTimberBlocks.AGED_NANMU_SLAB.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get(),
                PenglaiFloraBlocks.GINKGO_SLAB.get()
        );
        tag(BlockTags.WOODEN_SLABS).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_SLAB.get(),
                PenglaiNatureBlocks.AZURE_PINE_SLAB.get(),
                PenglaiTimberBlocks.AGED_NANMU_SLAB.get(),
                PenglaiFloraBlocks.GINKGO_SLAB.get()
        );

        tag(BlockTags.WALLS).add(
                PenglaiJadeBlocks.WHITE_JADE_WALL.get(),
                PenglaiTileBlocks.BLUESTONE_WALL.get(),
                PenglaiRusticBlocks.RAMMED_EARTH_WALL.get(),
                PenglaiSlateBlocks.INK_TILE_WALL.get(),
                PenglaiSlateBlocks.WEATHERED_SLATE_WALL.get()
        );
        tag(BlockTags.FENCES).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_FENCE.get(),
                PenglaiNatureBlocks.AZURE_PINE_FENCE.get(),
                PenglaiTimberBlocks.AGED_NANMU_FENCE.get(),
                PenglaiFloraBlocks.GINKGO_FENCE.get()
        );
        tag(BlockTags.WOODEN_FENCES).add(
                PenglaiNatureBlocks.PENGLAI_PEACH_FENCE.get(),
                PenglaiNatureBlocks.AZURE_PINE_FENCE.get(),
                PenglaiTimberBlocks.AGED_NANMU_FENCE.get(),
                PenglaiFloraBlocks.GINKGO_FENCE.get()
        );

        IntrinsicTagAppender<Block> smallFlowers = tag(BlockTags.SMALL_FLOWERS);
        IntrinsicTagAppender<Block> flowers = tag(BlockTags.FLOWERS);
        smallFlowers.add(PenglaiNatureBlocks.SPIRIT_ORCHID.get(), PenglaiNatureBlocks.MIST_LILY.get());
        flowers.add(PenglaiNatureBlocks.SPIRIT_ORCHID.get(), PenglaiNatureBlocks.MIST_LILY.get());
        for (DeferredBlock<? extends Block> herb : PenglaiHerbBlocks.allBlocks()) {
            smallFlowers.add(herb.get());
            flowers.add(herb.get());
        }
    }
}
