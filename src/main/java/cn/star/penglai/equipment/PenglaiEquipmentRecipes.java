package cn.star.penglai.equipment;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.Optional;

public final class PenglaiEquipmentRecipes {
    private PenglaiEquipmentRecipes() {
    }

    public static void buildAllEquipmentAndSystemRecipes(RecipeOutput output) {
        buildSpiritTierRecipes(output);
        buildHalfImmortalRecipes(output);
        buildImmortalRecipes(output);
        buildFormationAndSystemRecipes(output);
    }

    private static void buildSpiritTierRecipes(RecipeOutput output) {
        Item spiritStone = PenglaiSpiritItems.SPIRIT_STONE.get();
        Item voidShard = PenglaiSpiritItems.VOID_SHARD.get();

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.QINGFENG_SPIRIT_SWORD.get())
                .pattern(" H ")
                .pattern("SVS")
                .pattern(" D ")
                .define('H', PenglaiHerbItems.SWORDLEAF_IRON_ORCHID.get())
                .define('S', spiritStone)
                .define('V', voidShard)
                .define('D', Items.DIAMOND_SWORD)
                .unlockedBy("has_spirit_stone", has(spiritStone))
                .save(output, Penglai.id("qingfeng_spirit_sword"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.LIEKONG_HEAVY_AXE.get())
                .pattern(" H ")
                .pattern("SVS")
                .pattern(" D ")
                .define('H', PenglaiHerbItems.DRAGON_SCALE_ALOE.get())
                .define('S', spiritStone)
                .define('V', voidShard)
                .define('D', Items.DIAMOND_AXE)
                .unlockedBy("has_spirit_stone", has(spiritStone))
                .save(output, Penglai.id("liekong_heavy_axe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.LIUYUN_HALBERD.get())
                .pattern("IHI")
                .pattern("STS")
                .pattern(" T ")
                .define('I', Items.IRON_INGOT)
                .define('H', PenglaiHerbItems.AZURE_WIND_ORCHID.get())
                .define('S', spiritStone)
                .define('T', Items.STICK)
                .unlockedBy("has_spirit_stone", has(spiritStone))
                .save(output, Penglai.id("liuyun_halberd"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, PenglaiEquipmentItems.JULING_JADE_PENDANT.get())
                .pattern("MJM")
                .pattern("SJS")
                .pattern("DSD")
                .define('M', PenglaiHerbItems.MOONLIGHT_ORCHID.get())
                .define('J', PenglaiJadeBlocks.WHITE_JADE_BLOCK.get())
                .define('S', spiritStone)
                .define('D', PenglaiHerbItems.DEW_CONDENSE_GRASS.get())
                .unlockedBy("has_spirit_stone", has(spiritStone))
                .save(output, Penglai.id("juling_jade_pendant"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, PenglaiEquipmentItems.BIXIE_JADE_TALISMAN.get())
                .pattern("EJE")
                .pattern("SNS")
                .pattern(" J ")
                .define('E', PenglaiHerbItems.EMERALD_LINGZHI.get())
                .define('J', PenglaiJadeBlocks.CHISELED_WHITE_JADE.get())
                .define('S', spiritStone)
                .define('N', PenglaiHerbItems.NETHER_LANTERN_FRUIT.get())
                .unlockedBy("has_spirit_stone", has(spiritStone))
                .save(output, Penglai.id("bixie_jade_talisman"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.LINGCAN_ROBE.get())
                .pattern("F F")
                .pattern("PWP")
                .pattern("FSF")
                .define('F', PenglaiHerbItems.FROST_SILKWORM_HERB.get())
                .define('P', PenglaiHerbItems.PHOENIX_FEATHER_GRASS.get())
                .define('W', Items.STRING)
                .define('S', spiritStone)
                .unlockedBy("has_frost_silkworm", has(PenglaiHerbItems.FROST_SILKWORM_HERB.get()))
                .save(output, Penglai.id("lingcan_robe"));
    }

    private static void buildHalfImmortalRecipes(RecipeOutput output) {
        Item spiritStone = PenglaiSpiritItems.SPIRIT_STONE.get();
        Item voidShard = PenglaiSpiritItems.VOID_SHARD.get();

        // 跨模块不完整仙药优先引用，未注册时回退至对应紫水晶/原版铸材以保障独立可用
        Item qianheHerb = optionalItem("incomplete_qianhe_herb").orElse(Items.AMETHYST_SHARD);
        Item shenhuangHerb = optionalItem("incomplete_shenhuang_herb").orElse(Items.BLAZE_POWDER);
        Item xuanwuHerb = optionalItem("incomplete_xuanwu_herb").orElse(Items.HEART_OF_THE_SEA);
        Item qinglianHerb = optionalItem("incomplete_qinglian_herb").orElse(Items.PRISMARINE_CRYSTALS);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.QIANHE_FEATHER_FAN.get())
                .pattern("SHS")
                .pattern("SES")
                .pattern(" A ")
                .define('S', spiritStone)
                .define('H', qianheHerb)
                .define('E', PenglaiEquipmentItems.QIANHE_FAN_EMBRYO.get())
                .define('A', PenglaiHerbItems.AZURE_WIND_ORCHID.get())
                .unlockedBy("has_embryo", has(PenglaiEquipmentItems.QIANHE_FAN_EMBRYO.get()))
                .save(output, Penglai.id("qianhe_feather_fan"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.HUANGYAN_SPIRIT_SWORD.get())
                .pattern("SHS")
                .pattern("SES")
                .pattern(" P ")
                .define('S', spiritStone)
                .define('H', shenhuangHerb)
                .define('E', PenglaiEquipmentItems.HUANGYAN_SWORD_EMBRYO.get())
                .define('P', PenglaiHerbItems.PHOENIX_FEATHER_GRASS.get())
                .unlockedBy("has_embryo", has(PenglaiEquipmentItems.HUANGYAN_SWORD_EMBRYO.get()))
                .save(output, Penglai.id("huangyan_spirit_sword"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.XUANWU_ZHENYUE_SHIELD.get())
                .pattern("SJS")
                .pattern("JEJ")
                .pattern("SHS")
                .define('S', spiritStone)
                .define('J', PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get())
                .define('E', PenglaiEquipmentItems.XUANWU_SHIELD_EMBRYO.get())
                .define('H', xuanwuHerb)
                .unlockedBy("has_embryo", has(PenglaiEquipmentItems.XUANWU_SHIELD_EMBRYO.get()))
                .save(output, Penglai.id("xuanwu_zhenyue_shield"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, PenglaiEquipmentItems.QINGLIAN_PURE_VASE.get())
                .pattern("SFS")
                .pattern("FEF")
                .pattern("SHS")
                .define('S', spiritStone)
                .define('F', PenglaiHerbItems.FROST_JADE_LOTUS.get())
                .define('E', PenglaiEquipmentItems.QINGLIAN_VASE_EMBRYO.get())
                .define('H', qinglianHerb)
                .unlockedBy("has_embryo", has(PenglaiEquipmentItems.QINGLIAN_VASE_EMBRYO.get()))
                .save(output, Penglai.id("qinglian_pure_vase"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.LUOXING_SPIRIT_BOW.get())
                .pattern("SGS")
                .pattern("VEV")
                .pattern("SGS")
                .define('S', spiritStone)
                .define('G', PenglaiHerbItems.STARLIGHT_GINKGO.get())
                .define('V', voidShard)
                .define('E', PenglaiEquipmentItems.LUOXING_BOW_EMBRYO.get())
                .unlockedBy("has_embryo", has(PenglaiEquipmentItems.LUOXING_BOW_EMBRYO.get()))
                .save(output, Penglai.id("luoxing_spirit_bow"));
    }

    private static void buildImmortalRecipes(RecipeOutput output) {
        Item spiritStone = PenglaiSpiritItems.SPIRIT_STONE.get();
        Item voidShard = PenglaiSpiritItems.VOID_SHARD.get();
        Item shenliuHerb = optionalItem("incomplete_shenliu_herb").orElse(Items.NETHER_STAR);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get())
                .pattern("VSV")
                .pattern("SCS")
                .pattern("NSN")
                .define('V', voidShard)
                .define('S', spiritStone)
                .define('C', PenglaiEquipmentItems.ZHENLONG_CORE.get())
                .define('N', Items.NETHERITE_INGOT)
                .unlockedBy("has_core", has(PenglaiEquipmentItems.ZHENLONG_CORE.get()))
                .save(output, Penglai.id("zhenlong_yuangu_sword"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.WUSHANG_BIAN_BLADE.get())
                .pattern("VSV")
                .pattern("SCS")
                .pattern("LSL")
                .define('V', voidShard)
                .define('S', spiritStone)
                .define('C', PenglaiEquipmentItems.WUSHANG_CORE.get())
                .define('L', PenglaiHerbItems.LUNAR_MIRROR_LOTUS.get())
                .unlockedBy("has_core", has(PenglaiEquipmentItems.WUSHANG_CORE.get()))
                .save(output, Penglai.id("wushang_bian_blade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, PenglaiEquipmentItems.QINGMING_IMMORTAL_BELL.get())
                .pattern(" Q ")
                .pattern("PEP")
                .pattern("SYS")
                .define('Q', PenglaiEquipmentItems.SAINT_ESSENCE_QILIN.get())
                .define('P', PenglaiEquipmentItems.SAINT_ESSENCE_PUTI.get())
                .define('Y', PenglaiEquipmentItems.SAINT_ESSENCE_YUTU.get())
                .define('E', PenglaiEquipmentItems.QINGMING_BELL_EMBRYO.get())
                .define('S', spiritStone)
                .unlockedBy("has_embryo", has(PenglaiEquipmentItems.QINGMING_BELL_EMBRYO.get()))
                .save(output, Penglai.id("qingming_immortal_bell"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PenglaiEquipmentItems.SHENLIU_BRANCH_STAFF.get())
                .pattern("VHV")
                .pattern("SCS")
                .pattern("SSS")
                .define('V', voidShard)
                .define('H', shenliuHerb)
                .define('S', spiritStone)
                .define('C', PenglaiEquipmentItems.SHENLIU_CORE.get())
                .unlockedBy("has_core", has(PenglaiEquipmentItems.SHENLIU_CORE.get()))
                .save(output, Penglai.id("shenliu_branch_staff"));
    }

    private static void buildFormationAndSystemRecipes(RecipeOutput output) {
        Item spiritStone = PenglaiSpiritItems.SPIRIT_STONE.get();
        Item voidShard = PenglaiSpiritItems.VOID_SHARD.get();

        optionalItem("formation_core").ifPresent(core ->
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, core)
                        .pattern("JSJ")
                        .pattern("SVS")
                        .pattern("JSJ")
                        .define('J', PenglaiJadeBlocks.WHITE_JADE_BLOCK.get())
                        .define('S', spiritStone)
                        .define('V', voidShard)
                        .unlockedBy("has_void_shard", has(voidShard))
                        .save(output, Penglai.id("formation_core"))
        );

        optionalItem("formation_pillar").ifPresent(pillar ->
                ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, pillar, 2)
                        .pattern("P")
                        .pattern("S")
                        .pattern("P")
                        .define('P', PenglaiJadeBlocks.WHITE_JADE_PILLAR.get())
                        .define('S', spiritStone)
                        .unlockedBy("has_spirit_stone", has(spiritStone))
                        .save(output, Penglai.id("formation_pillar"))
        );

        optionalItem("spirit_farmland").ifPresent(farmland ->
                ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, farmland, 2)
                        .requires(PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get())
                        .requires(spiritStone)
                        .unlockedBy("has_spirit_stone", has(spiritStone))
                        .save(output, Penglai.id("spirit_farmland"))
        );

        optionalItem("saint_summon_incense").ifPresent(incense ->
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, incense)
                        .pattern("SVS")
                        .pattern("DGD")
                        .pattern("SVS")
                        .define('S', spiritStone)
                        .define('V', voidShard)
                        .define('D', PenglaiHerbItems.DEW_CONDENSE_GRASS.get())
                        .define('G', Items.GOLD_INGOT)
                        .unlockedBy("has_void_shard", has(voidShard))
                        .save(output, Penglai.id("saint_summon_incense"))
        );
    }

    private static Optional<Item> optionalItem(String path) {
        return BuiltInRegistries.ITEM.getOptional(Penglai.id(path));
    }

    private static net.minecraft.advancements.Criterion<?> has(ItemLike item) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }
}
