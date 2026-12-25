package cn.star.penglai.datagen;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.PenglaiPillItems;
import cn.star.penglai.art.PenglaiArtItems;
import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.ore.PenglaiOreBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.equipment.PenglaiEquipmentItems;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.farm.PenglaiFarmItems;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.formation.PenglaiFormationItems;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public final class PenglaiItemModelProvider extends ItemModelProvider {
    public PenglaiItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Penglai.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        registerJadeItems();
        registerTileItems();
        registerNatureItems();
        registerRusticItems();
        registerTimberItems();
        registerSlateItems();
        registerPropItems();
        registerFloraItems();
        registerOreItems();
        registerSpiritItems();
        registerHerbItems();
        registerSystemBlockItems();
        registerEquipmentItems();
        registerMaterialItems();
        registerPillItems();
        registerFarmHerbItems();
        registerArtAndFormationItems();
        // space_compass 与 alchemy_codex 已由手工模型 JSON 定义，此处跳过以免覆盖
    }

    private void registerJadeItems() {
        blockItem(PenglaiJadeBlocks.WHITE_JADE_BLOCK);
        blockItem(PenglaiJadeBlocks.WHITE_JADE_BRICKS);
        blockItem(PenglaiJadeBlocks.CHISELED_WHITE_JADE);
        blockItem(PenglaiJadeBlocks.WHITE_JADE_PILLAR);
        blockItem(PenglaiJadeBlocks.WHITE_JADE_STAIRS);
        blockItem(PenglaiJadeBlocks.WHITE_JADE_SLAB);
        wallInventory("white_jade_wall", modLoc("block/jade/white_jade_block"));
        withExistingParent("white_jade_balustrade", modLoc("block/jade/white_jade_balustrade"));
        blockItem(PenglaiJadeBlocks.CELADON_JADE_STELE_WALL);
        withExistingParent("jade_lantern", modLoc("block/jade/jade_lantern"));
        blockItem(PenglaiJadeBlocks.JADE_LAMP);
    }

    private void registerTileItems() {
        blockItem(PenglaiTileBlocks.CELADON_TILE_BLOCK);
        blockItem(PenglaiTileBlocks.CELADON_TILE_STAIRS);
        blockItem(PenglaiTileBlocks.CELADON_TILE_SLAB);
        withExistingParent("celadon_flying_eave", modLoc("block/tile/celadon_flying_eave"));
        withExistingParent("celadon_ridge_finial", modLoc("block/tile/celadon_ridge_finial"));
        blockItem(PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS);
        blockItem(PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS);
        blockItem(PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS);
        blockItem(PenglaiTileBlocks.BLUESTONE_STAIRS);
        blockItem(PenglaiTileBlocks.BLUESTONE_SLAB);
        wallInventory("bluestone_wall", modLoc("block/tile/ancient_bluestone_bricks"));
        blockItem(PenglaiTileBlocks.EXTINGUISHED_STAR_STONE);
    }

    private void registerNatureItems() {
        blockItem(PenglaiNatureBlocks.PENGLAI_PEACH_LOG);
        blockItem(PenglaiNatureBlocks.PENGLAI_PEACH_WOOD);
        blockItem(PenglaiNatureBlocks.PENGLAI_PEACH_PLANKS);
        blockItem(PenglaiNatureBlocks.PENGLAI_PEACH_LEAVES);
        flatItem("penglai_peach_sapling", "block/nature/penglai_peach_sapling");
        blockItem(PenglaiNatureBlocks.PENGLAI_PEACH_STAIRS);
        blockItem(PenglaiNatureBlocks.PENGLAI_PEACH_SLAB);
        fenceInventory("penglai_peach_fence", modLoc("block/nature/penglai_peach_planks"));

        blockItem(PenglaiNatureBlocks.AZURE_PINE_LOG);
        blockItem(PenglaiNatureBlocks.AZURE_PINE_WOOD);
        blockItem(PenglaiNatureBlocks.AZURE_PINE_PLANKS);
        blockItem(PenglaiNatureBlocks.AZURE_PINE_LEAVES);
        flatItem("azure_pine_sapling", "block/nature/azure_pine_sapling");
        blockItem(PenglaiNatureBlocks.AZURE_PINE_STAIRS);
        blockItem(PenglaiNatureBlocks.AZURE_PINE_SLAB);
        fenceInventory("azure_pine_fence", modLoc("block/nature/azure_pine_planks"));

        blockItem(PenglaiNatureBlocks.IMMORTAL_JADE_ROCK);
        blockItem(PenglaiNatureBlocks.SPIRIT_MOSS_SOIL);
        flatItem("spirit_orchid", "block/nature/spirit_orchid");
        flatItem("mist_lily", "block/nature/mist_lily");
    }

    private void registerRusticItems() {
        blockItem(PenglaiRusticBlocks.RAMMED_EARTH);
        blockItem(PenglaiRusticBlocks.RAMMED_EARTH_STAIRS);
        blockItem(PenglaiRusticBlocks.RAMMED_EARTH_SLAB);
        wallInventory("rammed_earth_wall", modLoc("block/rustic/rammed_earth"));
        blockItem(PenglaiRusticBlocks.LIME_PLASTER_WALL);
        blockItem(PenglaiRusticBlocks.LIME_PLASTER_TRIM);
        blockItem(PenglaiRusticBlocks.REED_THATCH_BLOCK);
        blockItem(PenglaiRusticBlocks.REED_THATCH_STAIRS);
        blockItem(PenglaiRusticBlocks.REED_THATCH_SLAB);
        withExistingParent("reed_thatch_eave", modLoc("block/rustic/reed_thatch_eave"));
        blockItem(PenglaiRusticBlocks.SEASONED_BAMBOO_PLANKS);
        blockItem(PenglaiRusticBlocks.BAMBOO_LATTICE);
        withExistingParent("bamboo_lantern", modLoc("block/rustic/bamboo_lantern"));
        blockItem(PenglaiRusticBlocks.SEA_WORN_FLAGSTONE);
        withExistingParent("stone_stepping_slab", modLoc("block/rustic/stone_stepping_slab"));
    }

    private void registerTimberItems() {
        blockItem(PenglaiTimberBlocks.AGED_NANMU_LOG);
        blockItem(PenglaiTimberBlocks.AGED_NANMU_PILLAR);
        blockItem(PenglaiTimberBlocks.AGED_NANMU_BEAM);
        blockItem(PenglaiTimberBlocks.AGED_NANMU_PLANKS);
        blockItem(PenglaiTimberBlocks.AGED_NANMU_STAIRS);
        blockItem(PenglaiTimberBlocks.AGED_NANMU_SLAB);
        fenceInventory("aged_nanmu_fence", modLoc("block/timber/aged_nanmu_planks"));
        blockItem(PenglaiTimberBlocks.CARVED_NANMU_PANEL);
        withExistingParent("lattice_window_ice", modLoc("block/timber/lattice_window_ice"));
        withExistingParent("lattice_window_fret", modLoc("block/timber/lattice_window_fret"));
        withExistingParent("nanmu_dougong", modLoc("block/timber/nanmu_dougong"));
        withExistingParent("jade_dougong", modLoc("block/timber/jade_dougong"));
    }

    private void registerSlateItems() {
        blockItem(PenglaiSlateBlocks.INK_TILE_BLOCK);
        blockItem(PenglaiSlateBlocks.INK_TILE_STAIRS);
        blockItem(PenglaiSlateBlocks.INK_TILE_SLAB);
        wallInventory("ink_tile_wall", modLoc("block/slate/ink_tile_block"));
        withExistingParent("ink_tile_eave", modLoc("block/slate/ink_tile_eave"));
        withExistingParent("ink_ridge_finial", modLoc("block/slate/ink_ridge_finial"));
        withExistingParent("slate_ridge_tile", modLoc("block/slate/slate_ridge_tile"));
        blockItem(PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS);
        blockItem(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS);
        blockItem(PenglaiSlateBlocks.WEATHERED_SLATE_SLAB);
        wallInventory("weathered_slate_wall", modLoc("block/slate/weathered_slate_bricks"));
        blockItem(PenglaiSlateBlocks.CHISELED_SLATE_STONE);
        blockItem(PenglaiSlateBlocks.MIST_BLUESTONE_TILES);
    }

    private void registerPropItems() {
        withExistingParent("stone_courtyard_lantern", modLoc("block/prop/stone_courtyard_lantern"));
        withExistingParent("stone_bench", modLoc("block/prop/stone_bench"));
        withExistingParent("jade_incense_censer", modLoc("block/prop/jade_incense_censer"));
        withExistingParent("jade_wind_chime", modLoc("block/prop/jade_wind_chime"));
        withExistingParent("jade_screen_panel", modLoc("block/prop/jade_screen_panel"));
        withExistingParent("scholar_low_table", modLoc("block/prop/scholar_low_table"));
        withExistingParent("lotus_stone_basin", modLoc("block/prop/lotus_stone_basin"));
        blockItem(PenglaiPropBlocks.CLOUD_JADE_TILES);
        withExistingParent("immortal_tripod_ding", modLoc("block/prop/immortal_tripod_ding"));
        withExistingParent("immortal_jade_throne", modLoc("block/prop/immortal_jade_throne"));
        withExistingParent("immortal_hall_chair", modLoc("block/prop/immortal_hall_chair"));
    }

    private void registerFloraItems() {
        blockItem(PenglaiFloraBlocks.GINKGO_LOG);
        blockItem(PenglaiFloraBlocks.GINKGO_WOOD);
        blockItem(PenglaiFloraBlocks.GINKGO_PLANKS);
        blockItem(PenglaiFloraBlocks.GINKGO_LEAVES);
        flatItem("ginkgo_sapling", "block/flora/ginkgo_sapling");
        blockItem(PenglaiFloraBlocks.GINKGO_STAIRS);
        blockItem(PenglaiFloraBlocks.GINKGO_SLAB);
        fenceInventory("ginkgo_fence", modLoc("block/flora/ginkgo_planks"));

        blockItem(PenglaiFloraBlocks.WILLOW_LOG);
        blockItem(PenglaiFloraBlocks.WILLOW_PLANKS);
        blockItem(PenglaiFloraBlocks.WILLOW_LEAVES);
        flatItem("willow_sapling", "block/flora/willow_sapling");
        flatItem("willow_drape", "block/flora/willow_drape");

        blockItem(PenglaiFloraBlocks.COASTAL_SILT_SAND);
        blockItem(PenglaiFloraBlocks.MOSSY_CLIFF_STONE);
        flatItem("coastal_reed", "block/flora/coastal_reed");
    }

    private void registerOreItems() {
        blockItem(PenglaiOreBlocks.SPIRIT_STONE_ORE);
        blockItem(PenglaiOreBlocks.DEEPSLATE_SPIRIT_STONE_ORE);
        blockItem(PenglaiOreBlocks.PENGLAI_SPIRIT_STONE_ORE);
        blockItem(PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE);
        blockItem(PenglaiOreBlocks.SPIRIT_STONE_BLOCK);
    }

    private void registerSpiritItems() {
        flatItem(PenglaiSpiritItems.SPIRIT_STONE.getId().getPath(), "item/spirit/spirit_stone");
        flatItem(PenglaiSpiritItems.VOID_SHARD.getId().getPath(), "item/spirit/void_shard");
    }

    private void registerHerbItems() {
        for (DeferredItem<? extends Item> herb : PenglaiHerbItems.allItems()) {
            String name = herb.getId().getPath();
            flatItem(name, "item/herb/" + name);
        }
    }

    private void registerSystemBlockItems() {
        blockItem(PenglaiFormationBlocks.FORMATION_CORE);
        blockItem(PenglaiFormationBlocks.FORMATION_PILLAR);
        blockItem(PenglaiFarmBlocks.SPIRIT_FARMLAND);
    }

    private void registerEquipmentItems() {
        handheldItem(PenglaiEquipmentItems.QINGFENG_SPIRIT_SWORD);
        handheldItem(PenglaiEquipmentItems.LIEKONG_HEAVY_AXE);
        handheldItem(PenglaiEquipmentItems.LIUYUN_HALBERD);
        flatItem(PenglaiEquipmentItems.JULING_JADE_PENDANT, "item/equipment/");
        flatItem(PenglaiEquipmentItems.BIXIE_JADE_TALISMAN, "item/equipment/");
        flatItem(PenglaiEquipmentItems.LINGCAN_ROBE, "item/equipment/");

        handheldItem(PenglaiEquipmentItems.QIANHE_FEATHER_FAN);
        handheldItem(PenglaiEquipmentItems.HUANGYAN_SPIRIT_SWORD);
        flatItem(PenglaiEquipmentItems.XUANWU_ZHENYUE_SHIELD, "item/equipment/");
        flatItem(PenglaiEquipmentItems.QINGLIAN_PURE_VASE, "item/equipment/");
        flatItem(PenglaiEquipmentItems.LUOXING_SPIRIT_BOW, "item/equipment/");

        handheldItem(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD);
        handheldItem(PenglaiEquipmentItems.WUSHANG_BIAN_BLADE);
        flatItem(PenglaiEquipmentItems.QINGMING_IMMORTAL_BELL, "item/equipment/");
        handheldItem(PenglaiEquipmentItems.SHENLIU_BRANCH_STAFF);
    }

    private void registerMaterialItems() {
        for (DeferredItem<? extends Item> mat : PenglaiEquipmentItems.allMaterialItems()) {
            flatItem(mat, "item/material/");
        }
    }

    private void registerPillItems() {
        for (DeferredItem<? extends Item> pill : PenglaiPillItems.allItems()) {
            flatItem(pill, "item/pill/");
        }
    }

    private void registerFarmHerbItems() {
        for (DeferredItem<? extends Item> herb : PenglaiFarmItems.incompleteSpiritItems()) {
            flatItem(herb, "item/incomplete_herb/");
        }
        for (DeferredItem<? extends Item> herb : PenglaiFarmItems.incompleteImmortalItems()) {
            flatItem(herb, "item/incomplete_herb/");
        }
        for (DeferredItem<? extends Item> herb : PenglaiFarmItems.incompleteSaintItems()) {
            flatItem(herb, "item/incomplete_herb/");
        }
        for (DeferredItem<? extends Item> herb : PenglaiFarmItems.completeImmortalItems()) {
            flatItem(herb, "item/immortal_herb/");
        }
        for (DeferredItem<? extends Item> herb : PenglaiFarmItems.completeSaintItems()) {
            flatItem(herb, "item/immortal_herb/");
        }
    }

    private void registerArtAndFormationItems() {
        flatItem(PenglaiArtItems.ART_SCROLL.getId().getPath(), "item/art/scroll_minor_art");
        flatItem(PenglaiArtItems.WEAPON_ART_SEAL.getId().getPath(), "item/art/seal_weapon_art");
        flatItem(PenglaiArtItems.XUSHEN_JADE_SLIP.getId().getPath(), "item/art/xushen_jade_slip");
        for (DeferredItem<? extends Item> blueprint : PenglaiFormationItems.allItems()) {
            flatItem(blueprint, "item/art/");
        }
    }

    private void blockItem(DeferredBlock<? extends Block> block) {
        String name = block.getId().getPath();
        // 使用 UncheckedModelFile 引用同轮 BlockStateProvider 生成的方块模型，避免 provider 顺序依赖
        getBuilder(name).parent(new ModelFile.UncheckedModelFile(modLoc("block/" + name)));
    }

    private void flatItem(DeferredItem<? extends Item> item, String textureDir) {
        String name = item.getId().getPath();
        flatItem(name, textureDir + name);
    }

    private void flatItem(String itemName, String texturePath) {
        withExistingParent(itemName, mcLoc("item/generated"))
                .texture("layer0", modLoc(texturePath));
    }

    private void handheldItem(DeferredItem<? extends Item> item) {
        String name = item.getId().getPath();
        withExistingParent(name, mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/equipment/" + name));
    }
}
