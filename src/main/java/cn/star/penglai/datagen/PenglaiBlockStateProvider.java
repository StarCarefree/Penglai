package cn.star.penglai.datagen;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.jade.JadeBalustradeBlock;
import cn.star.penglai.block.jade.JadeLanternBlock;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.ore.PenglaiOreBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.farm.ImmortalHerbPlantBlock;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.herb.PenglaiHerbBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public final class PenglaiBlockStateProvider extends BlockStateProvider {
    public PenglaiBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Penglai.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        registerJadeBlocks();
        registerTileBlocks();
        registerNatureBlocks();
        registerRusticBlocks();
        registerTimberBlocks();
        registerSlateBlocks();
        registerPropBlocks();
        registerFloraBlocks();
        registerOreBlocks();
        registerHerbBlocks();
        registerFormationBlocks();
        registerFarmBlocks();
    }

    private void registerJadeBlocks() {
        ResourceLocation whiteJadeTex = modLoc("block/jade/white_jade_block");

        cubeAllBlock(PenglaiJadeBlocks.WHITE_JADE_BLOCK, "block/jade/white_jade_block");
        cubeAllBlock(PenglaiJadeBlocks.WHITE_JADE_BRICKS, "block/jade/white_jade_bricks");
        cubeAllBlock(PenglaiJadeBlocks.CHISELED_WHITE_JADE, "block/jade/chiseled_white_jade");
        axisBlock(
                PenglaiJadeBlocks.WHITE_JADE_PILLAR.get(),
                modLoc("block/jade/white_jade_pillar_side"),
                modLoc("block/jade/white_jade_pillar_top")
        );
        stairsBlock(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), whiteJadeTex);
        slabBlock(PenglaiJadeBlocks.WHITE_JADE_SLAB.get(), modLoc("block/white_jade_block"), whiteJadeTex);
        wallBlock(PenglaiJadeBlocks.WHITE_JADE_WALL.get(), whiteJadeTex);
        cubeAllBlock(PenglaiJadeBlocks.CELADON_JADE_STELE_WALL, "block/jade/celadon_jade_stele_wall");
        cubeAllBlock(PenglaiJadeBlocks.JADE_LAMP, "block/jade/jade_lamp");

        ModelFile balustradeModel = models().getExistingFile(modLoc("block/jade/white_jade_balustrade"));
        getVariantBuilder(PenglaiJadeBlocks.WHITE_JADE_BALUSTRADE.get()).forAllStatesExcept(state ->
                ConfiguredModel.builder()
                        .modelFile(balustradeModel)
                        .rotationY(((int) state.getValue(HorizontalDirectionalBlock.FACING).toYRot() + 180) % 360)
                        .build(),
                JadeBalustradeBlock.WATERLOGGED
        );

        ModelFile lanternModel = models().getExistingFile(modLoc("block/jade/jade_lantern"));
        ModelFile lanternHangingModel = models().getExistingFile(modLoc("block/jade/jade_lantern_hanging"));
        getVariantBuilder(PenglaiJadeBlocks.JADE_LANTERN.get()).forAllStatesExcept(state ->
                ConfiguredModel.builder()
                        .modelFile(state.getValue(JadeLanternBlock.HANGING) ? lanternHangingModel : lanternModel)
                        .build(),
                LanternBlock.WATERLOGGED
        );
    }

    private void registerTileBlocks() {
        ResourceLocation celadonTex = modLoc("block/tile/celadon_tile_block");
        ResourceLocation bluestoneTex = modLoc("block/tile/ancient_bluestone_bricks");

        cubeAllBlock(PenglaiTileBlocks.CELADON_TILE_BLOCK, "block/tile/celadon_tile_block");
        stairsBlock(PenglaiTileBlocks.CELADON_TILE_STAIRS.get(), celadonTex);
        slabBlock(PenglaiTileBlocks.CELADON_TILE_SLAB.get(), modLoc("block/celadon_tile_block"), celadonTex);

        horizontalBlock(
                PenglaiTileBlocks.CELADON_FLYING_EAVE.get(),
                models().getExistingFile(modLoc("block/tile/celadon_flying_eave"))
        );
        simpleBlock(
                PenglaiTileBlocks.CELADON_RIDGE_FINIAL.get(),
                models().getExistingFile(modLoc("block/tile/celadon_ridge_finial"))
        );

        cubeAllBlock(PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS, "block/tile/ancient_bluestone_bricks");
        cubeAllBlock(PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS, "block/tile/mossy_bluestone_bricks");
        cubeAllBlock(PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS, "block/tile/cracked_bluestone_bricks");
        stairsBlock(PenglaiTileBlocks.BLUESTONE_STAIRS.get(), bluestoneTex);
        slabBlock(PenglaiTileBlocks.BLUESTONE_SLAB.get(), modLoc("block/ancient_bluestone_bricks"), bluestoneTex);
        wallBlock(PenglaiTileBlocks.BLUESTONE_WALL.get(), bluestoneTex);
        cubeAllBlock(PenglaiTileBlocks.EXTINGUISHED_STAR_STONE, "block/tile/extinguished_star_stone");
    }

    private void registerNatureBlocks() {
        ResourceLocation peachPlanksTex = modLoc("block/nature/penglai_peach_planks");
        ResourceLocation peachLogSide = modLoc("block/nature/penglai_peach_log_side");
        ResourceLocation peachLogTop = modLoc("block/nature/penglai_peach_log_top");

        axisBlock(PenglaiNatureBlocks.PENGLAI_PEACH_LOG.get(), peachLogSide, peachLogTop);
        axisBlock(PenglaiNatureBlocks.PENGLAI_PEACH_WOOD.get(), peachLogSide, peachLogSide);
        cubeAllBlock(PenglaiNatureBlocks.PENGLAI_PEACH_PLANKS, "block/nature/penglai_peach_planks");
        leavesBlock(PenglaiNatureBlocks.PENGLAI_PEACH_LEAVES, "block/nature/penglai_peach_leaves");
        crossBlock(PenglaiNatureBlocks.PENGLAI_PEACH_SAPLING, "block/nature/penglai_peach_sapling");
        stairsBlock(PenglaiNatureBlocks.PENGLAI_PEACH_STAIRS.get(), peachPlanksTex);
        slabBlock(PenglaiNatureBlocks.PENGLAI_PEACH_SLAB.get(), modLoc("block/penglai_peach_planks"), peachPlanksTex);
        fenceBlock(PenglaiNatureBlocks.PENGLAI_PEACH_FENCE.get(), peachPlanksTex);

        ResourceLocation pinePlanksTex = modLoc("block/nature/azure_pine_planks");
        ResourceLocation pineLogSide = modLoc("block/nature/azure_pine_log_side");
        ResourceLocation pineLogTop = modLoc("block/nature/azure_pine_log_top");

        axisBlock(PenglaiNatureBlocks.AZURE_PINE_LOG.get(), pineLogSide, pineLogTop);
        axisBlock(PenglaiNatureBlocks.AZURE_PINE_WOOD.get(), pineLogSide, pineLogSide);
        cubeAllBlock(PenglaiNatureBlocks.AZURE_PINE_PLANKS, "block/nature/azure_pine_planks");
        leavesBlock(PenglaiNatureBlocks.AZURE_PINE_LEAVES, "block/nature/azure_pine_leaves");
        crossBlock(PenglaiNatureBlocks.AZURE_PINE_SAPLING, "block/nature/azure_pine_sapling");
        stairsBlock(PenglaiNatureBlocks.AZURE_PINE_STAIRS.get(), pinePlanksTex);
        slabBlock(PenglaiNatureBlocks.AZURE_PINE_SLAB.get(), modLoc("block/azure_pine_planks"), pinePlanksTex);
        fenceBlock(PenglaiNatureBlocks.AZURE_PINE_FENCE.get(), pinePlanksTex);

        cubeAllBlock(PenglaiNatureBlocks.IMMORTAL_JADE_ROCK, "block/nature/immortal_jade_rock");
        cubeAllBlock(PenglaiNatureBlocks.SPIRIT_MOSS_SOIL, "block/nature/spirit_moss_soil");
        crossBlock(PenglaiNatureBlocks.SPIRIT_ORCHID, "block/nature/spirit_orchid");
        crossBlock(PenglaiNatureBlocks.MIST_LILY, "block/nature/mist_lily");
    }

    private void registerRusticBlocks() {
        ResourceLocation rammedEarthTex = modLoc("block/rustic/rammed_earth");
        ResourceLocation reedThatchTex = modLoc("block/rustic/reed_thatch_block");

        cubeAllBlock(PenglaiRusticBlocks.RAMMED_EARTH, "block/rustic/rammed_earth");
        stairsBlock(PenglaiRusticBlocks.RAMMED_EARTH_STAIRS.get(), rammedEarthTex);
        slabBlock(PenglaiRusticBlocks.RAMMED_EARTH_SLAB.get(), modLoc("block/rammed_earth"), rammedEarthTex);
        wallBlock(PenglaiRusticBlocks.RAMMED_EARTH_WALL.get(), rammedEarthTex);

        cubeAllBlock(PenglaiRusticBlocks.LIME_PLASTER_WALL, "block/rustic/lime_plaster_wall");
        cubeAllBlock(PenglaiRusticBlocks.LIME_PLASTER_TRIM, "block/rustic/lime_plaster_trim");

        cubeAllBlock(PenglaiRusticBlocks.REED_THATCH_BLOCK, "block/rustic/reed_thatch_block");
        stairsBlock(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), reedThatchTex);
        slabBlock(PenglaiRusticBlocks.REED_THATCH_SLAB.get(), modLoc("block/reed_thatch_block"), reedThatchTex);
        horizontalWaterloggedBlock(
                PenglaiRusticBlocks.REED_THATCH_EAVE.get(),
                models().getExistingFile(modLoc("block/rustic/reed_thatch_eave"))
        );

        cubeAllBlock(PenglaiRusticBlocks.SEASONED_BAMBOO_PLANKS, "block/rustic/seasoned_bamboo_planks");
        cubeAllCutoutBlock(PenglaiRusticBlocks.BAMBOO_LATTICE, "block/rustic/bamboo_lattice");

        ModelFile bambooLanternModel = models().getExistingFile(modLoc("block/rustic/bamboo_lantern"));
        ModelFile bambooLanternHangingModel = models().getExistingFile(modLoc("block/rustic/bamboo_lantern_hanging"));
        getVariantBuilder(PenglaiRusticBlocks.BAMBOO_LANTERN.get()).forAllStatesExcept(state ->
                ConfiguredModel.builder()
                        .modelFile(state.getValue(LanternBlock.HANGING) ? bambooLanternHangingModel : bambooLanternModel)
                        .build(),
                LanternBlock.WATERLOGGED
        );

        cubeAllBlock(PenglaiRusticBlocks.SEA_WORN_FLAGSTONE, "block/rustic/sea_worn_flagstone");
        simpleWaterloggedBlock(
                PenglaiRusticBlocks.STONE_STEPPING_SLAB.get(),
                models().getExistingFile(modLoc("block/rustic/stone_stepping_slab"))
        );
    }

    private void registerTimberBlocks() {
        ResourceLocation nanmuPlanksTex = modLoc("block/timber/aged_nanmu_planks");

        axisBlock(
                PenglaiTimberBlocks.AGED_NANMU_LOG.get(),
                modLoc("block/timber/aged_nanmu_log_side"),
                modLoc("block/timber/aged_nanmu_log_top")
        );
        axisBlock(
                PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(),
                modLoc("block/timber/aged_nanmu_pillar_side"),
                modLoc("block/timber/aged_nanmu_pillar_top")
        );
        axisBlock(
                PenglaiTimberBlocks.AGED_NANMU_BEAM.get(),
                modLoc("block/timber/aged_nanmu_beam_side"),
                modLoc("block/timber/aged_nanmu_beam_top")
        );
        cubeAllBlock(PenglaiTimberBlocks.AGED_NANMU_PLANKS, "block/timber/aged_nanmu_planks");
        stairsBlock(PenglaiTimberBlocks.AGED_NANMU_STAIRS.get(), nanmuPlanksTex);
        slabBlock(PenglaiTimberBlocks.AGED_NANMU_SLAB.get(), modLoc("block/aged_nanmu_planks"), nanmuPlanksTex);
        fenceBlock(PenglaiTimberBlocks.AGED_NANMU_FENCE.get(), nanmuPlanksTex);
        cubeAllBlock(PenglaiTimberBlocks.CARVED_NANMU_PANEL, "block/timber/carved_nanmu_panel");

        horizontalWaterloggedBlock(
                PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(),
                models().getExistingFile(modLoc("block/timber/lattice_window_ice"))
        );
        horizontalWaterloggedBlock(
                PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(),
                models().getExistingFile(modLoc("block/timber/lattice_window_fret"))
        );
        horizontalWaterloggedBlock(
                PenglaiTimberBlocks.NANMU_DOUGONG.get(),
                models().getExistingFile(modLoc("block/timber/nanmu_dougong"))
        );
        horizontalWaterloggedBlock(
                PenglaiTimberBlocks.JADE_DOUGONG.get(),
                models().getExistingFile(modLoc("block/timber/jade_dougong"))
        );
    }

    private void registerSlateBlocks() {
        ResourceLocation inkTileTex = modLoc("block/slate/ink_tile_block");
        ResourceLocation weatheredSlateTex = modLoc("block/slate/weathered_slate_bricks");

        cubeAllBlock(PenglaiSlateBlocks.INK_TILE_BLOCK, "block/slate/ink_tile_block");
        stairsBlock(PenglaiSlateBlocks.INK_TILE_STAIRS.get(), inkTileTex);
        slabBlock(PenglaiSlateBlocks.INK_TILE_SLAB.get(), modLoc("block/ink_tile_block"), inkTileTex);
        wallBlock(PenglaiSlateBlocks.INK_TILE_WALL.get(), inkTileTex);
        horizontalWaterloggedBlock(
                PenglaiSlateBlocks.INK_TILE_EAVE.get(),
                models().getExistingFile(modLoc("block/slate/ink_tile_eave"))
        );
        horizontalWaterloggedBlock(
                PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(),
                models().getExistingFile(modLoc("block/slate/ink_ridge_finial"))
        );
        horizontalWaterloggedBlock(
                PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(),
                models().getExistingFile(modLoc("block/slate/slate_ridge_tile"))
        );

        cubeAllBlock(PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS, "block/slate/weathered_slate_bricks");
        stairsBlock(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), weatheredSlateTex);
        slabBlock(PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get(), modLoc("block/weathered_slate_bricks"), weatheredSlateTex);
        wallBlock(PenglaiSlateBlocks.WEATHERED_SLATE_WALL.get(), weatheredSlateTex);
        cubeAllBlock(PenglaiSlateBlocks.CHISELED_SLATE_STONE, "block/slate/chiseled_slate_stone");
        cubeAllBlock(PenglaiSlateBlocks.MIST_BLUESTONE_TILES, "block/slate/mist_bluestone_tiles");
    }

    private void registerPropBlocks() {
        simpleWaterloggedBlock(
                PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get(),
                models().getExistingFile(modLoc("block/prop/stone_courtyard_lantern"))
        );
        horizontalWaterloggedBlock(
                PenglaiPropBlocks.STONE_BENCH.get(),
                models().getExistingFile(modLoc("block/prop/stone_bench"))
        );
        simpleWaterloggedBlock(
                PenglaiPropBlocks.JADE_INCENSE_CENSER.get(),
                models().getExistingFile(modLoc("block/prop/jade_incense_censer"))
        );
        simpleWaterloggedBlock(
                PenglaiPropBlocks.JADE_WIND_CHIME.get(),
                models().getExistingFile(modLoc("block/prop/jade_wind_chime"))
        );
        horizontalWaterloggedBlock(
                PenglaiPropBlocks.JADE_SCREEN_PANEL.get(),
                models().getExistingFile(modLoc("block/prop/jade_screen_panel"))
        );
        horizontalWaterloggedBlock(
                PenglaiPropBlocks.SCHOLAR_LOW_TABLE.get(),
                models().getExistingFile(modLoc("block/prop/scholar_low_table"))
        );
        simpleWaterloggedBlock(
                PenglaiPropBlocks.LOTUS_STONE_BASIN.get(),
                models().getExistingFile(modLoc("block/prop/lotus_stone_basin"))
        );
        cubeAllBlock(PenglaiPropBlocks.CLOUD_JADE_TILES, "block/prop/cloud_jade_tiles");
        simpleWaterloggedBlock(
                PenglaiPropBlocks.IMMORTAL_TRIPOD_DING.get(),
                models().getExistingFile(modLoc("block/prop/immortal_tripod_ding"))
        );
        horizontalWaterloggedBlock(
                PenglaiPropBlocks.IMMORTAL_JADE_THRONE.get(),
                models().getExistingFile(modLoc("block/prop/immortal_jade_throne"))
        );
        horizontalWaterloggedBlock(
                PenglaiPropBlocks.IMMORTAL_HALL_CHAIR.get(),
                models().getExistingFile(modLoc("block/prop/immortal_hall_chair"))
        );
    }

    private void registerFloraBlocks() {
        ResourceLocation ginkgoPlanksTex = modLoc("block/flora/ginkgo_planks");
        ResourceLocation ginkgoLogSide = modLoc("block/flora/ginkgo_log_side");
        ResourceLocation ginkgoLogTop = modLoc("block/flora/ginkgo_log_top");

        axisBlock(PenglaiFloraBlocks.GINKGO_LOG.get(), ginkgoLogSide, ginkgoLogTop);
        axisBlock(PenglaiFloraBlocks.GINKGO_WOOD.get(), ginkgoLogSide, ginkgoLogSide);
        cubeAllBlock(PenglaiFloraBlocks.GINKGO_PLANKS, "block/flora/ginkgo_planks");
        leavesBlock(PenglaiFloraBlocks.GINKGO_LEAVES, "block/flora/ginkgo_leaves");
        crossBlock(PenglaiFloraBlocks.GINKGO_SAPLING, "block/flora/ginkgo_sapling");
        stairsBlock(PenglaiFloraBlocks.GINKGO_STAIRS.get(), ginkgoPlanksTex);
        slabBlock(PenglaiFloraBlocks.GINKGO_SLAB.get(), modLoc("block/ginkgo_planks"), ginkgoPlanksTex);
        fenceBlock(PenglaiFloraBlocks.GINKGO_FENCE.get(), ginkgoPlanksTex);

        axisBlock(
                PenglaiFloraBlocks.WILLOW_LOG.get(),
                modLoc("block/flora/willow_log_side"),
                modLoc("block/flora/willow_log_top")
        );
        cubeAllBlock(PenglaiFloraBlocks.WILLOW_PLANKS, "block/flora/willow_planks");
        leavesBlock(PenglaiFloraBlocks.WILLOW_LEAVES, "block/flora/willow_leaves");
        crossBlock(PenglaiFloraBlocks.WILLOW_SAPLING, "block/flora/willow_sapling");
        crossBlock(PenglaiFloraBlocks.WILLOW_DRAPE, "block/flora/willow_drape");

        cubeAllBlock(PenglaiFloraBlocks.COASTAL_SILT_SAND, "block/flora/coastal_silt_sand");
        cubeAllBlock(PenglaiFloraBlocks.MOSSY_CLIFF_STONE, "block/flora/mossy_cliff_stone");
        crossBlock(PenglaiFloraBlocks.COASTAL_REED, "block/flora/coastal_reed");
    }

    private void registerOreBlocks() {
        cubeAllBlock(PenglaiOreBlocks.SPIRIT_STONE_ORE, "block/ore/spirit_stone_ore");
        cubeAllBlock(PenglaiOreBlocks.DEEPSLATE_SPIRIT_STONE_ORE, "block/ore/deepslate_spirit_stone_ore");
        cubeAllBlock(PenglaiOreBlocks.PENGLAI_SPIRIT_STONE_ORE, "block/ore/penglai_spirit_stone_ore");
        cubeAllBlock(PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE, "block/ore/jade_spirit_stone_ore");
        cubeAllBlock(PenglaiOreBlocks.SPIRIT_STONE_BLOCK, "block/ore/spirit_stone_block");
    }

    private void registerHerbBlocks() {
        for (DeferredBlock<? extends Block> herb : PenglaiHerbBlocks.allBlocks()) {
            String name = herb.getId().getPath();
            // 本体由 GeckoLib 动态渲染，方块模型仅保留破坏粒子纹理
            ModelFile particleOnly = models().getBuilder(name)
                    .texture("particle", modLoc("block/herb/" + name));
            simpleBlock(herb.get(), particleOnly);
        }
    }

    private void registerFormationBlocks() {
        ResourceLocation coreTop = modLoc("block/system/formation_core_top");
        ResourceLocation coreSide = modLoc("block/system/formation_core_side");
        ModelFile coreModel = models().withExistingParent("formation_core", mcLoc("block/block"))
                .texture("top", coreTop)
                .texture("side", coreSide)
                .texture("particle", coreSide)
                .element()
                    .from(1, 0, 1).to(15, 3, 15)
                    .face(Direction.UP).texture("#top").uvs(1, 1, 15, 15).end()
                    .face(Direction.DOWN).texture("#top").uvs(1, 1, 15, 15).cullface(Direction.DOWN).end()
                    .face(Direction.NORTH).texture("#side").uvs(1, 13, 15, 16).end()
                    .face(Direction.SOUTH).texture("#side").uvs(1, 13, 15, 16).end()
                    .face(Direction.WEST).texture("#side").uvs(1, 13, 15, 16).end()
                    .face(Direction.EAST).texture("#side").uvs(1, 13, 15, 16).end()
                .end()
                .element()
                    .from(3, 3, 3).to(13, 6, 13)
                    .face(Direction.UP).texture("#top").uvs(2, 2, 14, 14).end()
                    .face(Direction.DOWN).texture("#top").uvs(2, 2, 14, 14).end()
                    .face(Direction.NORTH).texture("#side").uvs(3, 5, 13, 11).end()
                    .face(Direction.SOUTH).texture("#side").uvs(3, 5, 13, 11).end()
                    .face(Direction.WEST).texture("#side").uvs(3, 5, 13, 11).end()
                    .face(Direction.EAST).texture("#side").uvs(3, 5, 13, 11).end()
                .end()
                .element()
                    .from(5, 6, 5).to(11, 8, 11)
                    .face(Direction.UP).texture("#top").uvs(0, 0, 16, 16).end()
                    .face(Direction.DOWN).texture("#top").uvs(0, 0, 16, 16).end()
                    .face(Direction.NORTH).texture("#side").uvs(5, 12, 11, 14).end()
                    .face(Direction.SOUTH).texture("#side").uvs(5, 12, 11, 14).end()
                    .face(Direction.WEST).texture("#side").uvs(5, 12, 11, 14).end()
                    .face(Direction.EAST).texture("#side").uvs(5, 12, 11, 14).end()
                .end();
        getVariantBuilder(PenglaiFormationBlocks.FORMATION_CORE.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(coreModel).build()
        );

        ResourceLocation pillarTop = modLoc("block/system/formation_pillar_top");
        ResourceLocation pillarSide = modLoc("block/system/formation_pillar_side");
        ModelFile pillarModel = models().withExistingParent("formation_pillar", mcLoc("block/block"))
                .texture("top", pillarTop)
                .texture("side", pillarSide)
                .texture("particle", pillarSide)
                .element()
                    .from(3, 0, 3).to(13, 2, 13)
                    .face(Direction.UP).texture("#top").uvs(3, 3, 13, 13).end()
                    .face(Direction.DOWN).texture("#top").uvs(3, 3, 13, 13).cullface(Direction.DOWN).end()
                    .face(Direction.NORTH).texture("#side").uvs(3, 14, 13, 16).end()
                    .face(Direction.SOUTH).texture("#side").uvs(3, 14, 13, 16).end()
                    .face(Direction.WEST).texture("#side").uvs(3, 14, 13, 16).end()
                    .face(Direction.EAST).texture("#side").uvs(3, 14, 13, 16).end()
                .end()
                .element()
                    .from(5, 2, 5).to(11, 13, 11)
                    .face(Direction.UP).texture("#top").uvs(4, 4, 12, 12).end()
                    .face(Direction.DOWN).texture("#top").uvs(4, 4, 12, 12).end()
                    .face(Direction.NORTH).texture("#side").uvs(2, 2, 14, 14).end()
                    .face(Direction.SOUTH).texture("#side").uvs(2, 2, 14, 14).end()
                    .face(Direction.WEST).texture("#side").uvs(2, 2, 14, 14).end()
                    .face(Direction.EAST).texture("#side").uvs(2, 2, 14, 14).end()
                .end()
                .element()
                    .from(4, 13, 4).to(12, 15, 12)
                    .face(Direction.UP).texture("#top").uvs(0, 0, 16, 16).end()
                    .face(Direction.DOWN).texture("#top").uvs(2, 2, 14, 14).end()
                    .face(Direction.NORTH).texture("#side").uvs(2, 0, 14, 2).end()
                    .face(Direction.SOUTH).texture("#side").uvs(2, 0, 14, 2).end()
                    .face(Direction.WEST).texture("#side").uvs(2, 0, 14, 2).end()
                    .face(Direction.EAST).texture("#side").uvs(2, 0, 14, 2).end()
                .end()
                .element()
                    .from(6, 15, 6).to(10, 19, 10)
                    .face(Direction.UP).texture("#top").uvs(0, 0, 16, 16).end()
                    .face(Direction.DOWN).texture("#top").uvs(4, 4, 12, 12).end()
                    .face(Direction.NORTH).texture("#side").uvs(5, 2, 11, 6).end()
                    .face(Direction.SOUTH).texture("#side").uvs(5, 2, 11, 6).end()
                    .face(Direction.WEST).texture("#side").uvs(5, 2, 11, 6).end()
                    .face(Direction.EAST).texture("#side").uvs(5, 2, 11, 6).end()
                .end();
        simpleBlock(PenglaiFormationBlocks.FORMATION_PILLAR.get(), pillarModel);
    }

    private void registerFarmBlocks() {
        ModelFile farmlandDry = models().withExistingParent("spirit_farmland", mcLoc("block/template_farmland"))
                .texture("dirt", modLoc("block/system/spirit_farmland_side"))
                .texture("top", modLoc("block/system/spirit_farmland_top"));
        // 预生成湿润变体模型以便 ExistingFileHelper 校验 spirit_farmland_moist_top（待后续 MOISTURE 属性接入）
        models().withExistingParent("spirit_farmland_moist", mcLoc("block/template_farmland"))
                .texture("dirt", modLoc("block/system/spirit_farmland_side"))
                .texture("top", modLoc("block/system/spirit_farmland_moist_top"));
        simpleBlock(PenglaiFarmBlocks.SPIRIT_FARMLAND.get(), farmlandDry);

        ModelFile cultivatedParticle = models().getBuilder("cultivated_herb")
                .texture("particle", modLoc("block/nature/spirit_moss_soil"));
        getVariantBuilder(PenglaiFarmBlocks.CULTIVATED_HERB.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(cultivatedParticle).build()
        );

        for (DeferredBlock<ImmortalHerbPlantBlock> plant : PenglaiFarmBlocks.immortalPlantBlocks()) {
            String name = plant.getId().getPath();
            String itemTex = name.replaceFirst("_plant$", "_herb");
            // 本体由 GeckoLib 动态渲染，方块模型仅保留破坏粒子纹理
            ModelFile particleOnly = models().getBuilder(name)
                    .texture("particle", modLoc("item/immortal_herb/" + itemTex));
            simpleBlock(plant.get(), particleOnly);
        }
    }

    private void cubeAllBlock(DeferredBlock<? extends Block> block, String texturePath) {
        String name = block.getId().getPath();
        simpleBlock(block.get(), models().cubeAll(name, modLoc(texturePath)));
    }

    private void cubeAllCutoutBlock(DeferredBlock<? extends Block> block, String texturePath) {
        String name = block.getId().getPath();
        simpleBlock(block.get(), models().cubeAll(name, modLoc(texturePath)).renderType("cutout"));
    }

    private void simpleWaterloggedBlock(Block block, ModelFile model) {
        getVariantBuilder(block).forAllStatesExcept(
                state -> ConfiguredModel.builder().modelFile(model).build(),
                BlockStateProperties.WATERLOGGED
        );
    }

    private void horizontalWaterloggedBlock(Block block, ModelFile model) {
        getVariantBuilder(block).forAllStatesExcept(
                state -> ConfiguredModel.builder()
                        .modelFile(model)
                        .rotationY(((int) state.getValue(HorizontalDirectionalBlock.FACING).toYRot() + 180) % 360)
                        .build(),
                BlockStateProperties.WATERLOGGED
        );
    }

    private void leavesBlock(DeferredBlock<? extends Block> block, String texturePath) {
        String name = block.getId().getPath();
        ModelFile model = models().withExistingParent(name, mcLoc("block/leaves"))
                .texture("all", modLoc(texturePath))
                .renderType("cutout_mipped");
        simpleBlock(block.get(), model);
    }

    private void crossBlock(DeferredBlock<? extends Block> block, String texturePath) {
        String name = block.getId().getPath();
        ModelFile model = models().cross(name, modLoc(texturePath))
                .renderType("cutout");
        simpleBlock(block.get(), model);
    }
}
