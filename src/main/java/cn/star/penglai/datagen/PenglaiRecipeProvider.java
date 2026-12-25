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
import cn.star.penglai.equipment.PenglaiEquipmentRecipes;
import cn.star.penglai.item.compass.PenglaiCompassItems;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

public final class PenglaiRecipeProvider extends RecipeProvider {
    public PenglaiRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        buildSpiritAndCompassRecipes(output);
        buildWoodSetRecipes(
                output,
                "penglai_peach",
                PenglaiNatureBlocks.PENGLAI_PEACH_LOG.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_WOOD.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_PLANKS.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_STAIRS.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_SLAB.get(),
                PenglaiNatureBlocks.PENGLAI_PEACH_FENCE.get()
        );
        buildWoodSetRecipes(
                output,
                "azure_pine",
                PenglaiNatureBlocks.AZURE_PINE_LOG.get(),
                PenglaiNatureBlocks.AZURE_PINE_WOOD.get(),
                PenglaiNatureBlocks.AZURE_PINE_PLANKS.get(),
                PenglaiNatureBlocks.AZURE_PINE_STAIRS.get(),
                PenglaiNatureBlocks.AZURE_PINE_SLAB.get(),
                PenglaiNatureBlocks.AZURE_PINE_FENCE.get()
        );
        buildWoodSetRecipes(
                output,
                "ginkgo",
                PenglaiFloraBlocks.GINKGO_LOG.get(),
                PenglaiFloraBlocks.GINKGO_WOOD.get(),
                PenglaiFloraBlocks.GINKGO_PLANKS.get(),
                PenglaiFloraBlocks.GINKGO_STAIRS.get(),
                PenglaiFloraBlocks.GINKGO_SLAB.get(),
                PenglaiFloraBlocks.GINKGO_FENCE.get()
        );
        buildJadeRecipes(output);
        buildTileAndBluestoneRecipes(output);
        buildRusticRecipes(output);
        buildTimberRecipes(output);
        buildSlateRecipes(output);
        buildPropRecipes(output);
        buildFloraExtraRecipes(output);
        PenglaiEquipmentRecipes.buildAllEquipmentAndSystemRecipes(output);
    }

    private void buildSpiritAndCompassRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, PenglaiCompassItems.SPACE_COMPASS.get())
                .pattern("IVI")
                .pattern("VSV")
                .pattern("IVI")
                .define('I', Items.IRON_INGOT)
                .define('V', PenglaiSpiritItems.VOID_SHARD.get())
                .define('S', PenglaiSpiritItems.SPIRIT_STONE.get())
                .unlockedBy("has_void_shard", has(PenglaiSpiritItems.VOID_SHARD.get()))
                .save(output, Penglai.id("space_compass"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiOreBlocks.SPIRIT_STONE_BLOCK.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', PenglaiSpiritItems.SPIRIT_STONE.get())
                .unlockedBy("has_spirit_stone", has(PenglaiSpiritItems.SPIRIT_STONE.get()))
                .save(output, Penglai.id("spirit_stone_block_from_spirit_stone"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PenglaiSpiritItems.SPIRIT_STONE.get(), 9)
                .requires(PenglaiOreBlocks.SPIRIT_STONE_BLOCK.get())
                .unlockedBy("has_spirit_stone_block", has(PenglaiOreBlocks.SPIRIT_STONE_BLOCK.get()))
                .save(output, Penglai.id("spirit_stone_from_block"));

        smeltAndBlast(
                output,
                PenglaiOreBlocks.SPIRIT_STONE_ORE.get(),
                PenglaiSpiritItems.SPIRIT_STONE.get(),
                0.7F,
                "spirit_stone_from_spirit_stone_ore"
        );
        smeltAndBlast(
                output,
                PenglaiOreBlocks.DEEPSLATE_SPIRIT_STONE_ORE.get(),
                PenglaiSpiritItems.SPIRIT_STONE.get(),
                0.7F,
                "spirit_stone_from_deepslate_spirit_stone_ore"
        );
        smeltAndBlast(
                output,
                PenglaiOreBlocks.PENGLAI_SPIRIT_STONE_ORE.get(),
                PenglaiSpiritItems.SPIRIT_STONE.get(),
                1.0F,
                "spirit_stone_from_penglai_spirit_stone_ore"
        );
        smeltAndBlast(
                output,
                PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE.get(),
                PenglaiSpiritItems.SPIRIT_STONE.get(),
                1.2F,
                "spirit_stone_from_jade_spirit_stone_ore"
        );
    }

    private void buildWoodSetRecipes(RecipeOutput output,
                                     String prefix,
                                     ItemLike log,
                                     ItemLike wood,
                                     ItemLike planks,
                                     ItemLike stairs,
                                     ItemLike slab,
                                     ItemLike fence) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
                .requires(log)
                .unlockedBy("has_log", has(log))
                .save(output, Penglai.id(prefix + "_planks_from_log"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
                .requires(wood)
                .unlockedBy("has_wood", has(wood))
                .save(output, Penglai.id(prefix + "_planks_from_wood"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, wood, 3)
                .pattern("##")
                .pattern("##")
                .define('#', log)
                .unlockedBy("has_log", has(log))
                .save(output, Penglai.id(prefix + "_wood"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, stairs, 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', planks)
                .unlockedBy("has_planks", has(planks))
                .save(output, Penglai.id(prefix + "_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, slab, 6)
                .pattern("###")
                .define('#', planks)
                .unlockedBy("has_planks", has(planks))
                .save(output, Penglai.id(prefix + "_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, fence, 3)
                .pattern("#S#")
                .pattern("#S#")
                .define('#', planks)
                .define('S', Items.STICK)
                .unlockedBy("has_planks", has(planks))
                .save(output, Penglai.id(prefix + "_fence"));

        buildPlanksUtilityRecipes(output, prefix, planks);
        smeltCharcoal(output, log, prefix + "_log");
        smeltCharcoal(output, wood, prefix + "_wood");
    }

    private void buildPlanksUtilityRecipes(RecipeOutput output, String prefix, ItemLike planks) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.STICK, 4)
                .pattern("#")
                .pattern("#")
                .define('#', planks)
                .unlockedBy("has_planks", has(planks))
                .save(output, Penglai.id(prefix + "_sticks"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.CRAFTING_TABLE)
                .pattern("##")
                .pattern("##")
                .define('#', planks)
                .unlockedBy("has_planks", has(planks))
                .save(output, Penglai.id(prefix + "_crafting_table"));
    }

    private void smeltCharcoal(RecipeOutput output, ItemLike log, String sourceName) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(log), RecipeCategory.MISC, Items.CHARCOAL, 0.15F, 200)
                .unlockedBy("has_log", has(log))
                .save(output, Penglai.id("charcoal_from_smelting_" + sourceName));
    }

    private void smeltAndBlast(RecipeOutput output, ItemLike input, ItemLike result, float xp, String baseName) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), RecipeCategory.MISC, result, xp, 200)
                .unlockedBy("has_input", has(input))
                .save(output, Penglai.id(baseName + "_smelting"));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(input), RecipeCategory.MISC, result, xp, 100)
                .unlockedBy("has_input", has(input))
                .save(output, Penglai.id(baseName + "_blasting"));
    }

    private void buildJadeRecipes(RecipeOutput output) {
        ItemLike jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get();
        ItemLike jade = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get();
        ItemLike jadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get();
        ItemLike jadePillar = PenglaiJadeBlocks.WHITE_JADE_PILLAR.get();
        ItemLike jadeSlab = PenglaiJadeBlocks.WHITE_JADE_SLAB.get();

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, jadeRock, 4)
                .pattern("CQ")
                .pattern("QC")
                .define('C', Items.CALCITE)
                .define('Q', Items.QUARTZ)
                .unlockedBy("has_calcite", has(Items.CALCITE))
                .save(output, Penglai.id("immortal_jade_rock"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get(), 2)
                .requires(Items.DIRT)
                .requires(Items.MOSS_BLOCK)
                .unlockedBy("has_moss_block", has(Items.MOSS_BLOCK))
                .save(output, Penglai.id("spirit_moss_soil"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.LIGHT_BLUE_DYE)
                .requires(PenglaiNatureBlocks.SPIRIT_ORCHID.get())
                .unlockedBy("has_spirit_orchid", has(PenglaiNatureBlocks.SPIRIT_ORCHID.get()))
                .save(output, Penglai.id("light_blue_dye_from_spirit_orchid"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.WHITE_DYE)
                .requires(PenglaiNatureBlocks.MIST_LILY.get())
                .unlockedBy("has_mist_lily", has(PenglaiNatureBlocks.MIST_LILY.get()))
                .save(output, Penglai.id("white_dye_from_mist_lily"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, jade, 4)
                .pattern("##")
                .pattern("##")
                .define('#', jadeRock)
                .unlockedBy("has_jade_rock", has(jadeRock))
                .save(output, Penglai.id("white_jade_block_from_rock"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, jadeBricks, 4)
                .pattern("##")
                .pattern("##")
                .define('#', jade)
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("white_jade_bricks"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiJadeBlocks.CHISELED_WHITE_JADE.get())
                .pattern("#")
                .pattern("#")
                .define('#', jadeSlab)
                .unlockedBy("has_white_jade_slab", has(jadeSlab))
                .save(output, Penglai.id("chiseled_white_jade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, jadePillar, 2)
                .pattern("#")
                .pattern("#")
                .define('#', jade)
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("white_jade_pillar"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', jade)
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("white_jade_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, jadeSlab, 6)
                .pattern("###")
                .define('#', jade)
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("white_jade_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiJadeBlocks.WHITE_JADE_WALL.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', jade)
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("white_jade_wall"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiJadeBlocks.WHITE_JADE_BALUSTRADE.get(), 4)
                .pattern("P P")
                .pattern("###")
                .define('P', jadePillar)
                .define('#', jade)
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("white_jade_balustrade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiJadeBlocks.CELADON_JADE_STELE_WALL.get(), 4)
                .pattern("JC")
                .pattern("CJ")
                .define('J', jadeBricks)
                .define('C', PenglaiTileBlocks.CELADON_TILE_BLOCK.get())
                .unlockedBy("has_white_jade_bricks", has(jadeBricks))
                .save(output, Penglai.id("celadon_jade_stele_wall"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiJadeBlocks.JADE_LANTERN.get(), 2)
                .pattern(" # ")
                .pattern("#S#")
                .pattern(" # ")
                .define('#', jade)
                .define('S', PenglaiSpiritItems.SPIRIT_STONE.get())
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("jade_lantern"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiJadeBlocks.JADE_LAMP.get(), 2)
                .pattern("#S#")
                .pattern("S#S")
                .pattern("#S#")
                .define('#', jade)
                .define('S', PenglaiSpiritItems.SPIRIT_STONE.get())
                .unlockedBy("has_spirit_stone", has(PenglaiSpiritItems.SPIRIT_STONE.get()))
                .save(output, Penglai.id("jade_lamp"));

        stonecutting(output, jadeRock, jade, 1, "white_jade_block_from_rock");
        stonecutting(output, jade, jadeBricks, 1, "white_jade_bricks");
        stonecutting(output, jade, PenglaiJadeBlocks.CHISELED_WHITE_JADE.get(), 1, "chiseled_white_jade");
        stonecutting(output, jade, jadePillar, 1, "white_jade_pillar");
        stonecutting(output, jade, PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), 1, "white_jade_stairs");
        stonecutting(output, jade, jadeSlab, 2, "white_jade_slab");
        stonecutting(output, jade, PenglaiJadeBlocks.WHITE_JADE_WALL.get(), 1, "white_jade_wall");
        stonecutting(output, jade, PenglaiJadeBlocks.WHITE_JADE_BALUSTRADE.get(), 1, "white_jade_balustrade");
        stonecutting(output, jade, PenglaiTimberBlocks.JADE_DOUGONG.get(), 1, "jade_dougong");
        stonecutting(output, jadeBricks, PenglaiJadeBlocks.CHISELED_WHITE_JADE.get(), 1, "chiseled_white_jade_from_bricks");
        stonecutting(output, jadeBricks, PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), 1, "white_jade_stairs_from_bricks");
        stonecutting(output, jadeBricks, jadeSlab, 2, "white_jade_slab_from_bricks");
        stonecutting(output, jadeBricks, PenglaiJadeBlocks.WHITE_JADE_WALL.get(), 1, "white_jade_wall_from_bricks");
    }

    private void buildTileAndBluestoneRecipes(RecipeOutput output) {
        ItemLike tile = PenglaiTileBlocks.CELADON_TILE_BLOCK.get();
        ItemLike tileSlab = PenglaiTileBlocks.CELADON_TILE_SLAB.get();

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, tile, 4)
                .pattern("CD")
                .pattern("DC")
                .define('C', Items.CLAY_BALL)
                .define('D', Items.CYAN_DYE)
                .unlockedBy("has_cyan_dye", has(Items.CYAN_DYE))
                .save(output, Penglai.id("celadon_tile_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiTileBlocks.CELADON_TILE_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', tile)
                .unlockedBy("has_celadon_tile", has(tile))
                .save(output, Penglai.id("celadon_tile_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, tileSlab, 6)
                .pattern("###")
                .define('#', tile)
                .unlockedBy("has_celadon_tile", has(tile))
                .save(output, Penglai.id("celadon_tile_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiTileBlocks.CELADON_FLYING_EAVE.get(), 2)
                .pattern("  T")
                .pattern("SSS")
                .define('T', tile)
                .define('S', tileSlab)
                .unlockedBy("has_celadon_tile", has(tile))
                .save(output, Penglai.id("celadon_flying_eave"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiTileBlocks.CELADON_RIDGE_FINIAL.get())
                .pattern("S")
                .pattern("T")
                .define('T', tile)
                .define('S', tileSlab)
                .unlockedBy("has_celadon_tile", has(tile))
                .save(output, Penglai.id("celadon_ridge_finial"));

        stonecutting(output, tile, PenglaiTileBlocks.CELADON_TILE_STAIRS.get(), 1, "celadon_tile_stairs");
        stonecutting(output, tile, tileSlab, 2, "celadon_tile_slab");
        stonecutting(output, tile, PenglaiTileBlocks.CELADON_FLYING_EAVE.get(), 1, "celadon_flying_eave");
        stonecutting(output, tile, PenglaiTileBlocks.CELADON_RIDGE_FINIAL.get(), 1, "celadon_ridge_finial");

        ItemLike bluestone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get();

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, bluestone, 4)
                .pattern("CD")
                .pattern("DC")
                .define('C', Items.COBBLESTONE)
                .define('D', Items.DEEPSLATE)
                .unlockedBy("has_deepslate", has(Items.DEEPSLATE))
                .save(output, Penglai.id("ancient_bluestone_bricks"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiTileBlocks.EXTINGUISHED_STAR_STONE.get(), 2)
                .pattern("DA")
                .pattern("AD")
                .define('D', Items.DEEPSLATE)
                .define('A', Items.AMETHYST_SHARD)
                .unlockedBy("has_amethyst_shard", has(Items.AMETHYST_SHARD))
                .save(output, Penglai.id("extinguished_star_stone"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiTileBlocks.BLUESTONE_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', bluestone)
                .unlockedBy("has_bluestone", has(bluestone))
                .save(output, Penglai.id("bluestone_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiTileBlocks.BLUESTONE_SLAB.get(), 6)
                .pattern("###")
                .define('#', bluestone)
                .unlockedBy("has_bluestone", has(bluestone))
                .save(output, Penglai.id("bluestone_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiTileBlocks.BLUESTONE_WALL.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', bluestone)
                .unlockedBy("has_bluestone", has(bluestone))
                .save(output, Penglai.id("bluestone_wall"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get())
                .requires(bluestone)
                .requires(PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get())
                .unlockedBy("has_bluestone", has(bluestone))
                .save(output, Penglai.id("mossy_bluestone_bricks"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get())
                .requires(bluestone)
                .requires(Items.VINE)
                .unlockedBy("has_bluestone", has(bluestone))
                .save(output, Penglai.id("mossy_bluestone_bricks_from_vine"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get())
                .requires(bluestone)
                .requires(Items.MOSS_BLOCK)
                .unlockedBy("has_bluestone", has(bluestone))
                .save(output, Penglai.id("mossy_bluestone_bricks_from_moss_block"));

        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(bluestone),
                        RecipeCategory.BUILDING_BLOCKS,
                        PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get(),
                        0.1F,
                        200
                )
                .unlockedBy("has_bluestone", has(bluestone))
                .save(output, Penglai.id("cracked_bluestone_bricks_from_smelting"));

        stonecutting(output, bluestone, PenglaiTileBlocks.BLUESTONE_STAIRS.get(), 1, "bluestone_stairs");
        stonecutting(output, bluestone, PenglaiTileBlocks.BLUESTONE_SLAB.get(), 2, "bluestone_slab");
        stonecutting(output, bluestone, PenglaiTileBlocks.BLUESTONE_WALL.get(), 1, "bluestone_wall");
        stonecutting(output, bluestone, PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get(), 1, "mist_bluestone_tiles_from_bluestone");
    }

    private void buildRusticRecipes(RecipeOutput output) {
        ItemLike earth = PenglaiRusticBlocks.RAMMED_EARTH.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, earth, 4)
                .pattern("DS")
                .pattern("SD")
                .define('D', Items.DIRT)
                .define('S', Items.SAND)
                .unlockedBy("has_dirt", has(Items.DIRT))
                .save(output, Penglai.id("rammed_earth"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiRusticBlocks.RAMMED_EARTH_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', earth)
                .unlockedBy("has_rammed_earth", has(earth))
                .save(output, Penglai.id("rammed_earth_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiRusticBlocks.RAMMED_EARTH_SLAB.get(), 6)
                .pattern("###")
                .define('#', earth)
                .unlockedBy("has_rammed_earth", has(earth))
                .save(output, Penglai.id("rammed_earth_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiRusticBlocks.RAMMED_EARTH_WALL.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', earth)
                .unlockedBy("has_rammed_earth", has(earth))
                .save(output, Penglai.id("rammed_earth_wall"));

        stonecutting(output, earth, PenglaiRusticBlocks.RAMMED_EARTH_STAIRS.get(), 1, "rammed_earth_stairs");
        stonecutting(output, earth, PenglaiRusticBlocks.RAMMED_EARTH_SLAB.get(), 2, "rammed_earth_slab");
        stonecutting(output, earth, PenglaiRusticBlocks.RAMMED_EARTH_WALL.get(), 1, "rammed_earth_wall");

        ItemLike plaster = PenglaiRusticBlocks.LIME_PLASTER_WALL.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, plaster, 4)
                .pattern("CB")
                .pattern("BC")
                .define('C', Items.CLAY_BALL)
                .define('B', Items.BONE_MEAL)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output, Penglai.id("lime_plaster_wall"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiRusticBlocks.LIME_PLASTER_TRIM.get(), 4)
                .pattern("PP")
                .pattern("EE")
                .define('P', plaster)
                .define('E', earth)
                .unlockedBy("has_lime_plaster", has(plaster))
                .save(output, Penglai.id("lime_plaster_trim"));

        stonecutting(output, plaster, PenglaiRusticBlocks.LIME_PLASTER_TRIM.get(), 1, "lime_plaster_trim");

        ItemLike thatch = PenglaiRusticBlocks.REED_THATCH_BLOCK.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, thatch, 4)
                .pattern("##")
                .pattern("##")
                .define('#', PenglaiFloraBlocks.COASTAL_REED.get())
                .unlockedBy("has_coastal_reed", has(PenglaiFloraBlocks.COASTAL_REED.get()))
                .save(output, Penglai.id("reed_thatch_from_reed"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, thatch, 2)
                .pattern("##")
                .pattern("##")
                .define('#', Items.WHEAT)
                .unlockedBy("has_wheat", has(Items.WHEAT))
                .save(output, Penglai.id("reed_thatch_from_wheat"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', thatch)
                .unlockedBy("has_reed_thatch", has(thatch))
                .save(output, Penglai.id("reed_thatch_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiRusticBlocks.REED_THATCH_SLAB.get(), 6)
                .pattern("###")
                .define('#', thatch)
                .unlockedBy("has_reed_thatch", has(thatch))
                .save(output, Penglai.id("reed_thatch_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiRusticBlocks.REED_THATCH_EAVE.get(), 2)
                .pattern("  T")
                .pattern("SSS")
                .define('T', thatch)
                .define('S', PenglaiRusticBlocks.REED_THATCH_SLAB.get())
                .unlockedBy("has_reed_thatch", has(thatch))
                .save(output, Penglai.id("reed_thatch_eave"));

        ItemLike bamboo = PenglaiRusticBlocks.SEASONED_BAMBOO_PLANKS.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, bamboo, 4)
                .pattern("##")
                .pattern("##")
                .define('#', Items.BAMBOO)
                .unlockedBy("has_bamboo", has(Items.BAMBOO))
                .save(output, Penglai.id("seasoned_bamboo_planks"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.STICK, 4)
                .pattern("#")
                .pattern("#")
                .define('#', bamboo)
                .unlockedBy("has_seasoned_bamboo", has(bamboo))
                .save(output, Penglai.id("seasoned_bamboo_sticks"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiRusticBlocks.BAMBOO_LATTICE.get(), 4)
                .pattern("S#S")
                .pattern("#S#")
                .pattern("S#S")
                .define('#', bamboo)
                .define('S', Items.STICK)
                .unlockedBy("has_seasoned_bamboo", has(bamboo))
                .save(output, Penglai.id("bamboo_lattice"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiRusticBlocks.BAMBOO_LANTERN.get(), 2)
                .pattern(" S ")
                .pattern("STS")
                .pattern(" # ")
                .define('#', bamboo)
                .define('S', Items.STICK)
                .define('T', Items.TORCH)
                .unlockedBy("has_seasoned_bamboo", has(bamboo))
                .save(output, Penglai.id("bamboo_lantern"));

        ItemLike flagstone = PenglaiRusticBlocks.SEA_WORN_FLAGSTONE.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, flagstone, 4)
                .pattern("CS")
                .pattern("SC")
                .define('C', Items.COBBLESTONE)
                .define('S', PenglaiFloraBlocks.COASTAL_SILT_SAND.get())
                .unlockedBy("has_coastal_silt_sand", has(PenglaiFloraBlocks.COASTAL_SILT_SAND.get()))
                .save(output, Penglai.id("sea_worn_flagstone"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiRusticBlocks.STONE_STEPPING_SLAB.get(), 6)
                .pattern("# #")
                .define('#', flagstone)
                .unlockedBy("has_flagstone", has(flagstone))
                .save(output, Penglai.id("stone_stepping_slab"));

        stonecutting(output, flagstone, PenglaiRusticBlocks.STONE_STEPPING_SLAB.get(), 2, "stone_stepping_slab");
    }

    private void buildTimberRecipes(RecipeOutput output) {
        ItemLike log = PenglaiTimberBlocks.AGED_NANMU_LOG.get();
        ItemLike planks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get();

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
                .requires(log)
                .unlockedBy("has_nanmu_log", has(log))
                .save(output, Penglai.id("aged_nanmu_planks_from_log"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(), 2)
                .pattern("#")
                .pattern("#")
                .define('#', log)
                .unlockedBy("has_nanmu_log", has(log))
                .save(output, Penglai.id("aged_nanmu_pillar"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), 2)
                .pattern("##")
                .define('#', log)
                .unlockedBy("has_nanmu_log", has(log))
                .save(output, Penglai.id("aged_nanmu_beam"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiTimberBlocks.AGED_NANMU_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', planks)
                .unlockedBy("has_nanmu_planks", has(planks))
                .save(output, Penglai.id("aged_nanmu_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiTimberBlocks.AGED_NANMU_SLAB.get(), 6)
                .pattern("###")
                .define('#', planks)
                .unlockedBy("has_nanmu_planks", has(planks))
                .save(output, Penglai.id("aged_nanmu_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiTimberBlocks.AGED_NANMU_FENCE.get(), 3)
                .pattern("#S#")
                .pattern("#S#")
                .define('#', planks)
                .define('S', Items.STICK)
                .unlockedBy("has_nanmu_planks", has(planks))
                .save(output, Penglai.id("aged_nanmu_fence"));

        buildPlanksUtilityRecipes(output, "aged_nanmu", planks);
        smeltCharcoal(output, log, "aged_nanmu_log");
        smeltCharcoal(output, PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(), "aged_nanmu_pillar");
        smeltCharcoal(output, PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), "aged_nanmu_beam");

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiTimberBlocks.CARVED_NANMU_PANEL.get(), 2)
                .pattern("#")
                .pattern("#")
                .define('#', PenglaiTimberBlocks.AGED_NANMU_SLAB.get())
                .unlockedBy("has_nanmu_slab", has(PenglaiTimberBlocks.AGED_NANMU_SLAB.get()))
                .save(output, Penglai.id("carved_nanmu_panel"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), 4)
                .pattern("#S#")
                .pattern("SPS")
                .pattern("#S#")
                .define('#', planks)
                .define('S', Items.STICK)
                .define('P', Items.PAPER)
                .unlockedBy("has_nanmu_planks", has(planks))
                .save(output, Penglai.id("lattice_window_ice"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), 4)
                .pattern("S#S")
                .pattern("#P#")
                .pattern("S#S")
                .define('#', planks)
                .define('S', Items.STICK)
                .define('P', Items.PAPER)
                .unlockedBy("has_nanmu_planks", has(planks))
                .save(output, Penglai.id("lattice_window_fret"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiTimberBlocks.NANMU_DOUGONG.get(), 2)
                .pattern("###")
                .pattern(" S ")
                .define('#', PenglaiTimberBlocks.AGED_NANMU_SLAB.get())
                .define('S', planks)
                .unlockedBy("has_nanmu_planks", has(planks))
                .save(output, Penglai.id("nanmu_dougong"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiTimberBlocks.JADE_DOUGONG.get(), 2)
                .pattern("JJJ")
                .pattern(" # ")
                .define('J', PenglaiJadeBlocks.WHITE_JADE_SLAB.get())
                .define('#', PenglaiJadeBlocks.WHITE_JADE_BLOCK.get())
                .unlockedBy("has_white_jade", has(PenglaiJadeBlocks.WHITE_JADE_BLOCK.get()))
                .save(output, Penglai.id("jade_dougong"));
    }

    private void buildSlateRecipes(RecipeOutput output) {
        ItemLike inkTile = PenglaiSlateBlocks.INK_TILE_BLOCK.get();
        ItemLike inkSlab = PenglaiSlateBlocks.INK_TILE_SLAB.get();

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, inkTile, 4)
                .pattern("CB")
                .pattern("BC")
                .define('C', Items.CLAY_BALL)
                .define('B', Items.DEEPSLATE)
                .unlockedBy("has_deepslate", has(Items.DEEPSLATE))
                .save(output, Penglai.id("ink_tile_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiSlateBlocks.INK_TILE_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', inkTile)
                .unlockedBy("has_ink_tile", has(inkTile))
                .save(output, Penglai.id("ink_tile_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, inkSlab, 6)
                .pattern("###")
                .define('#', inkTile)
                .unlockedBy("has_ink_tile", has(inkTile))
                .save(output, Penglai.id("ink_tile_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiSlateBlocks.INK_TILE_WALL.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', inkTile)
                .unlockedBy("has_ink_tile", has(inkTile))
                .save(output, Penglai.id("ink_tile_wall"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiSlateBlocks.INK_TILE_EAVE.get(), 2)
                .pattern("  T")
                .pattern("SSS")
                .define('T', inkTile)
                .define('S', inkSlab)
                .unlockedBy("has_ink_tile", has(inkTile))
                .save(output, Penglai.id("ink_tile_eave"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiSlateBlocks.INK_RIDGE_FINIAL.get())
                .pattern("S")
                .pattern("T")
                .define('T', inkTile)
                .define('S', inkSlab)
                .unlockedBy("has_ink_tile", has(inkTile))
                .save(output, Penglai.id("ink_ridge_finial"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), 3)
                .pattern(" S ")
                .pattern("TTT")
                .define('T', inkTile)
                .define('S', inkSlab)
                .unlockedBy("has_ink_tile", has(inkTile))
                .save(output, Penglai.id("slate_ridge_tile"));

        stonecutting(output, inkTile, PenglaiSlateBlocks.INK_TILE_STAIRS.get(), 1, "ink_tile_stairs");
        stonecutting(output, inkTile, inkSlab, 2, "ink_tile_slab");
        stonecutting(output, inkTile, PenglaiSlateBlocks.INK_TILE_WALL.get(), 1, "ink_tile_wall");
        stonecutting(output, inkTile, PenglaiSlateBlocks.INK_TILE_EAVE.get(), 1, "ink_tile_eave");
        stonecutting(output, inkTile, PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(), 1, "ink_ridge_finial");
        stonecutting(output, inkTile, PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), 1, "slate_ridge_tile");

        ItemLike slate = PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, slate, 4)
                .pattern("##")
                .pattern("##")
                .define('#', PenglaiFloraBlocks.MOSSY_CLIFF_STONE.get())
                .unlockedBy("has_mossy_cliff_stone", has(PenglaiFloraBlocks.MOSSY_CLIFF_STONE.get()))
                .save(output, Penglai.id("weathered_slate_bricks"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', slate)
                .unlockedBy("has_weathered_slate", has(slate))
                .save(output, Penglai.id("weathered_slate_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get(), 6)
                .pattern("###")
                .define('#', slate)
                .unlockedBy("has_weathered_slate", has(slate))
                .save(output, Penglai.id("weathered_slate_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiSlateBlocks.WEATHERED_SLATE_WALL.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', slate)
                .unlockedBy("has_weathered_slate", has(slate))
                .save(output, Penglai.id("weathered_slate_wall"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiSlateBlocks.CHISELED_SLATE_STONE.get())
                .pattern("#")
                .pattern("#")
                .define('#', PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get())
                .unlockedBy("has_weathered_slate_slab", has(PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get()))
                .save(output, Penglai.id("chiseled_slate_stone"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get(), 4)
                .pattern("SB")
                .pattern("BS")
                .define('S', slate)
                .define('B', PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get())
                .unlockedBy("has_weathered_slate", has(slate))
                .save(output, Penglai.id("mist_bluestone_tiles"));

        stonecutting(output, PenglaiFloraBlocks.MOSSY_CLIFF_STONE.get(), slate, 1, "weathered_slate_bricks_from_cliff_stone");
        stonecutting(output, slate, PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), 1, "weathered_slate_stairs");
        stonecutting(output, slate, PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get(), 2, "weathered_slate_slab");
        stonecutting(output, slate, PenglaiSlateBlocks.WEATHERED_SLATE_WALL.get(), 1, "weathered_slate_wall");
        stonecutting(output, slate, PenglaiSlateBlocks.CHISELED_SLATE_STONE.get(), 1, "chiseled_slate_stone");
        stonecutting(output, slate, PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get(), 1, "mist_bluestone_tiles");
        stonecutting(output, slate, PenglaiPropBlocks.STONE_BENCH.get(), 1, "stone_bench");
        stonecutting(output, slate, PenglaiPropBlocks.LOTUS_STONE_BASIN.get(), 1, "lotus_stone_basin");
    }

    private void buildPropRecipes(RecipeOutput output) {
        ItemLike slate = PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get();
        ItemLike slateSlab = PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get();
        ItemLike jade = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get();
        ItemLike nanmu = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get();

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get())
                .pattern(" S ")
                .pattern(" T ")
                .pattern(" # ")
                .define('S', slateSlab)
                .define('T', Items.TORCH)
                .define('#', slate)
                .unlockedBy("has_weathered_slate", has(slate))
                .save(output, Penglai.id("stone_courtyard_lantern"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.STONE_BENCH.get(), 2)
                .pattern("SSS")
                .pattern("# #")
                .define('S', slateSlab)
                .define('#', slate)
                .unlockedBy("has_weathered_slate", has(slate))
                .save(output, Penglai.id("stone_bench"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.JADE_INCENSE_CENSER.get())
                .pattern(" J ")
                .pattern("JSJ")
                .pattern(" J ")
                .define('J', jade)
                .define('S', PenglaiSpiritItems.SPIRIT_STONE.get())
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("jade_incense_censer"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.JADE_WIND_CHIME.get(), 2)
                .pattern(" S ")
                .pattern("J J")
                .pattern(" J ")
                .define('S', Items.STRING)
                .define('J', PenglaiJadeBlocks.WHITE_JADE_SLAB.get())
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("jade_wind_chime"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.JADE_SCREEN_PANEL.get(), 2)
                .pattern("#J#")
                .pattern("#J#")
                .pattern("# #")
                .define('#', nanmu)
                .define('J', jade)
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("jade_screen_panel"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.SCHOLAR_LOW_TABLE.get(), 2)
                .pattern("SSS")
                .pattern("# #")
                .define('S', PenglaiTimberBlocks.AGED_NANMU_SLAB.get())
                .define('#', nanmu)
                .unlockedBy("has_nanmu_planks", has(nanmu))
                .save(output, Penglai.id("scholar_low_table"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.LOTUS_STONE_BASIN.get())
                .pattern("# #")
                .pattern("###")
                .define('#', slate)
                .unlockedBy("has_weathered_slate", has(slate))
                .save(output, Penglai.id("lotus_stone_basin"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiPropBlocks.CLOUD_JADE_TILES.get(), 4)
                .pattern("JC")
                .pattern("CJ")
                .define('J', jade)
                .define('C', PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get())
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("cloud_jade_tiles"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.IMMORTAL_TRIPOD_DING.get())
                .pattern("J J")
                .pattern("JSJ")
                .pattern("J J")
                .define('J', PenglaiTileBlocks.CELADON_TILE_BLOCK.get())
                .define('S', PenglaiSpiritItems.SPIRIT_STONE.get())
                .unlockedBy("has_spirit_stone", has(PenglaiSpiritItems.SPIRIT_STONE.get()))
                .save(output, Penglai.id("immortal_tripod_ding"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.IMMORTAL_JADE_THRONE.get())
                .pattern("JJJ")
                .pattern("J#J")
                .pattern("JJJ")
                .define('J', jade)
                .define('#', Items.CYAN_WOOL)
                .unlockedBy("has_white_jade", has(jade))
                .save(output, Penglai.id("immortal_jade_throne"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiPropBlocks.IMMORTAL_HALL_CHAIR.get(), 2)
                .pattern("#  ")
                .pattern("#J#")
                .pattern("# #")
                .define('#', nanmu)
                .define('J', PenglaiJadeBlocks.WHITE_JADE_SLAB.get())
                .unlockedBy("has_nanmu_planks", has(nanmu))
                .save(output, Penglai.id("immortal_hall_chair"));
    }

    private void buildFloraExtraRecipes(RecipeOutput output) {
        ItemLike willowLog = PenglaiFloraBlocks.WILLOW_LOG.get();
        ItemLike willowPlanks = PenglaiFloraBlocks.WILLOW_PLANKS.get();

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, willowPlanks, 4)
                .requires(willowLog)
                .unlockedBy("has_willow_log", has(willowLog))
                .save(output, Penglai.id("willow_planks_from_log"));

        buildPlanksUtilityRecipes(output, "willow", willowPlanks);
        smeltCharcoal(output, willowLog, "willow_log");

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiFloraBlocks.WILLOW_DRAPE.get(), 3)
                .pattern("#")
                .pattern("#")
                .pattern("#")
                .define('#', PenglaiFloraBlocks.WILLOW_LEAVES.get())
                .unlockedBy("has_willow_leaves", has(PenglaiFloraBlocks.WILLOW_LEAVES.get()))
                .save(output, Penglai.id("willow_drape"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PenglaiFloraBlocks.COASTAL_SILT_SAND.get(), 4)
                .pattern("SC")
                .pattern("CS")
                .define('S', Items.SAND)
                .define('C', Items.CLAY_BALL)
                .unlockedBy("has_sand", has(Items.SAND))
                .save(output, Penglai.id("coastal_silt_sand"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, PenglaiFloraBlocks.MOSSY_CLIFF_STONE.get())
                .requires(Items.STONE)
                .requires(Items.MOSS_BLOCK)
                .unlockedBy("has_moss_block", has(Items.MOSS_BLOCK))
                .save(output, Penglai.id("mossy_cliff_stone_from_moss_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, PenglaiFloraBlocks.MOSSY_CLIFF_STONE.get())
                .requires(Items.STONE)
                .requires(Items.VINE)
                .unlockedBy("has_vine", has(Items.VINE))
                .save(output, Penglai.id("mossy_cliff_stone_from_vine"));
    }

    private void stonecutting(RecipeOutput output, ItemLike input, ItemLike result, int count, String name) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(input), RecipeCategory.BUILDING_BLOCKS, result, count)
                .unlockedBy("has_input", has(input))
                .save(output, Penglai.id(name + "_stonecutting"));
    }
}
