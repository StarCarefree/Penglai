package cn.star.penglai.alchemy;

import cn.star.penglai.alchemy.AlchemyRecipe.IngredientSlot;
import cn.star.penglai.farm.PlantableHerbItem;
import cn.star.penglai.herb.HerbItem;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AlchemyRecipeRegistry {
    public record MatchResult(AlchemyRecipe recipe, Map<Item, Integer> consumptionPlan) {
    }

    private static final List<AlchemyRecipe> RECIPES = new ArrayList<>();
    private static boolean initialized = false;

    private AlchemyRecipeRegistry() {
    }

    public static synchronized void ensureInitialized() {
        if (initialized) {
            return;
        }
        initialized = true;
        RECIPES.clear();

        // 37 条零冲突 L 键丹方（priority 370 -> 30，按 V2_EXPANSION_BALANCE_SPEC 3.3）
        RECIPES.add(new AlchemyRecipe("hujie_zixiao_pill", 370, PenglaiPillItems.HUJIE_ZIXIAO_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.THUNDER_PURPLE_BAMBOO.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.FROST_SILKWORM_HERB.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.VOID_SHARD.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 5),
                IngredientSlot.tagged("tag.penglai.immortal_or_incomplete_saint",
                        AlchemyRecipeRegistry::isCompleteImmortalOrIncompleteSaint, 1, true)
        ), 300));

        RECIPES.add(new AlchemyRecipe("taiyi_dujie_pill", 365, PenglaiPillItems.TAIYI_DUJIE_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.PURPLE_THUNDER_DENDROBIUM.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.BELL_CHIME_GRASS.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.VOID_SHARD.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 6),
                IngredientSlot.tagged("tag.penglai.immortal_or_incomplete_saint",
                        AlchemyRecipeRegistry::isCompleteImmortalOrIncompleteSaint, 1, true)
        ), 320));

        RECIPES.add(new AlchemyRecipe("supreme_poe_pill_complete", 360, PenglaiPillItems.SUPREME_POE_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.LUNAR_MIRROR_LOTUS.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.VOID_SHARD.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 6),
                IngredientSlot.tagged("tag.penglai.complete_immortal",
                        AlchemyRecipeRegistry::isCompleteImmortal, 2, true)
        ), 280));

        RECIPES.add(new AlchemyRecipe("supreme_poe_pill_incomplete", 355, PenglaiPillItems.SUPREME_POE_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.LUNAR_MIRROR_LOTUS.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.VOID_SHARD.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 6),
                IngredientSlot.tagged("tag.penglai.incomplete_immortal",
                        AlchemyRecipeRegistry::isIncompleteImmortal, 3, true)
        ), 280));

        RECIPES.add(new AlchemyRecipe("jiuzhuan_jindan_pill", 350, PenglaiPillItems.JIUZHUAN_JINDAN_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.IMMORTAL_PALACE_AGARWOOD.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.TRANSCENDENCE_DEW_LILY.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 6),
                IngredientSlot.tagged("tag.penglai.immortal_or_incomplete_saint",
                        AlchemyRecipeRegistry::isCompleteImmortalOrIncompleteSaint, 1, true)
        ), 300));

        RECIPES.add(new AlchemyRecipe("niepan_zaohua_pill", 340, PenglaiPillItems.NIEPAN_ZAOHUA_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.TRANSCENDENCE_DEW_LILY.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.ALCHEMY_ASH_BLOOM.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.PHOENIX_FEATHER_GRASS.get(), 2),
                IngredientSlot.tagged("tag.penglai.complete_immortal",
                        AlchemyRecipeRegistry::isCompleteImmortal, 1, true)
        ), 260));

        RECIPES.add(new AlchemyRecipe("lingtai_wudao_pill", 330, PenglaiPillItems.LINGTAI_WUDAO_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.SCRIPTURE_INK_FERN.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.STARFALL_ASTROLABE_GRASS.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.GINKGO_GOLDEN_FRUIT.get(), 1),
                IngredientSlot.tagged("tag.penglai.any_immortal",
                        AlchemyRecipeRegistry::isAnyImmortal, 1, true)
        ), 220));

        RECIPES.add(new AlchemyRecipe("pojun_zhanxian_pill", 320, PenglaiPillItems.POJUN_ZHANXIAN_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.PURPLE_THUNDER_DENDROBIUM.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.SWORDLEAF_IRON_ORCHID.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.VOID_SHARD.get(), 1),
                IngredientSlot.tagged("tag.penglai.any_immortal",
                        AlchemyRecipeRegistry::isAnyImmortal, 1, true)
        ), 220));

        RECIPES.add(new AlchemyRecipe("jingang_bumie_pill", 310, PenglaiPillItems.JINGANG_BUMIE_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.BELL_CHIME_GRASS.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.DRAGON_SCALE_ALOE.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.TURTLE_SHELL_MOSS.get(), 1),
                IngredientSlot.tagged("tag.penglai.incomplete_immortal",
                        AlchemyRecipeRegistry::isIncompleteImmortal, 1, true)
        ), 180));

        RECIPES.add(new AlchemyRecipe("major_poe_pill", 300, PenglaiPillItems.MAJOR_POE_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.NINE_APERTURE_GINSENG.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.STARLIGHT_GINKGO.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 4),
                IngredientSlot.tagged("tag.penglai.any_immortal",
                        AlchemyRecipeRegistry::isAnyImmortal, 1, true)
        ), 200));

        RECIPES.add(new AlchemyRecipe("guiyuan_dahuan_pill", 280, PenglaiPillItems.GUIYUAN_DAHUAN_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.GOLDEN_CUP_LINGZHI.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.PHOENIX_FEATHER_GRASS.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.FROST_JADE_LOTUS.get(), 1),
                IngredientSlot.tagged("tag.penglai.incomplete_immortal",
                        AlchemyRecipeRegistry::isIncompleteImmortal, 1, true)
        ), 160));

        RECIPES.add(new AlchemyRecipe("guixu_huicheng_pill", 275, PenglaiPillItems.GUIXU_HUICHENG_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.SUNKEN_ABYSS_LOTUS.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.STARFALL_ASTROLABE_GRASS.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.VOID_SHARD.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 3)
        ), 150));

        RECIPES.add(new AlchemyRecipe("baisui_changsheng_pill", 260, PenglaiPillItems.BAISUI_CHANGSHENG_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.GINKGO_GOLDEN_FRUIT.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.NINE_APERTURE_GINSENG.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.JADE_DEW_PEONY.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 3)
        ), 150));

        RECIPES.add(new AlchemyRecipe("jindan_luhuo_pill", 250, PenglaiPillItems.JINDAN_LUHUO_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.ALCHEMY_ASH_BLOOM.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.SCRIPTURE_INK_FERN.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.SUNFIRE_MARIGOLD.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 3)
        ), 140));

        RECIPES.add(new AlchemyRecipe("lianxi_yinni_pill", 240, PenglaiPillItems.LIANXI_YINNI_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.MISTY_ORCHID_HEART.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.NETHER_LANTERN_FRUIT.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.SWAMP_MIASMA_REED.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2)
        ), 130));

        RECIPES.add(new AlchemyRecipe("kuangzhan_xuelong_pill", 230, PenglaiPillItems.KUANGZHAN_XUELONG_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.ALCHEMY_ASH_BLOOM.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.SPIRIT_DEVOUR_VINE.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.CRIMSON_BLOOD_VINE.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 3)
        ), 135));

        RECIPES.add(new AlchemyRecipe("fengnian_shuangsui_pill", 220, PenglaiPillItems.FENGNIAN_SHUANGSUI_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.JADE_VEIN_FUNGUS.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.WIND_CHIME_BAMBOO.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.GOLDEN_CUP_LINGZHI.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 3)
        ), 130));

        RECIPES.add(new AlchemyRecipe("longxiang_duanti_pill", 210, PenglaiPillItems.LONGXIANG_DUANTI_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.CINNABAR_KNOTWEED.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.STONE_MARROW_MOSS.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.DRAGON_SCALE_ALOE.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.CRIMSON_FLAME_BERRY.get(), 1)
        ), 120));

        RECIPES.add(new AlchemyRecipe("bingxin_bihuo_pill", 200, PenglaiPillItems.BINGXIN_BIHUO_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.CLOUD_SEA_SNOW_LOTUS.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.CORAL_PEARL_SEAWEED.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.FROST_SILKWORM_HERB.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2)
        ), 120));

        RECIPES.add(new AlchemyRecipe("xunmai_caiyu_pill", 195, PenglaiPillItems.XUNMAI_CAIYU_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.JADE_VEIN_FUNGUS.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.CAVE_GLOW_AGARIC.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.SAND_GOLD_CISTANCHE.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2)
        ), 115));

        RECIPES.add(new AlchemyRecipe("guiying_huanbu_pill", 190, PenglaiPillItems.GUIYING_HUANBU_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.PHANTOM_FOX_TAIL.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.AZURE_WIND_ORCHID.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.MIST_BELL_GRASS.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2)
        ), 110));

        RECIPES.add(new AlchemyRecipe("juling_peiyuan_pill", 180, PenglaiPillItems.JULING_PEIYUAN_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.JADE_CALAMUS.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.AZURE_CLOUD_FERN.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.AMBER_CICADA_FLOWER.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 3)
        ), 100));

        RECIPES.add(new AlchemyRecipe("ningshen_qingxin_pill", 170, PenglaiPillItems.NINGSHEN_QINGXIN_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.CLEARHEART_BAMBOO_SHOOT.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.MOONLIGHT_ORCHID.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.MIST_BELL_GRASS.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 1)
        ), 100));

        RECIPES.add(new AlchemyRecipe("shengji_xuemai_pill", 160, PenglaiPillItems.SHENGJI_XUEMAI_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.JADE_DEW_PEONY.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.CINNABAR_KNOTWEED.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.EMERALD_LINGZHI.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2)
        ), 95));

        RECIPES.add(new AlchemyRecipe("xuanwu_hudun_pill", 150, PenglaiPillItems.XUANWU_HUDUN_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.TURTLE_SHELL_MOSS.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.STONE_MARROW_MOSS.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2)
        ), 90));

        RECIPES.add(new AlchemyRecipe("xuanbing_ningsha_pill", 145, PenglaiPillItems.XUANBING_NINGSHA_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.SNOW_PLUME_GRASS.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.FROST_JADE_LOTUS.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.FROST_SILKWORM_HERB.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2)
        ), 95));

        RECIPES.add(new AlchemyRecipe("chiyan_fensui_pill", 140, PenglaiPillItems.CHIYAN_FENSUI_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.SUNFIRE_MARIGOLD.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.CRIMSON_FLAME_BERRY.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.AMBER_CICADA_FLOWER.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2)
        ), 95));

        RECIPES.add(new AlchemyRecipe("gengjin_fengmang_pill", 130, PenglaiPillItems.GENGJIN_FENGMANG_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.SWORDLEAF_IRON_ORCHID.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.SAND_GOLD_CISTANCHE.get(), 2),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2)
        ), 90));

        RECIPES.add(new AlchemyRecipe("minor_poe_pill", 120, PenglaiPillItems.MINOR_POE_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.DEW_CONDENSE_GRASS.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.GOLDEN_CUP_LINGZHI.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2),
                IngredientSlot.tagged("tag.penglai.any_spirit_herb",
                        AlchemyRecipeRegistry::isAnySpiritHerb, 1, false)
        ), 80));

        RECIPES.add(new AlchemyRecipe("rejuvenation_jade_pill", 110, PenglaiPillItems.REJUVENATION_JADE_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.DEW_CONDENSE_GRASS.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.CRIMSON_BLOOD_VINE.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.EMERALD_LINGZHI.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 1)
        ), 70));

        RECIPES.add(new AlchemyRecipe("suishui_liuyun_pill", 100, PenglaiPillItems.SUISHUI_LIUYUN_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.CORAL_PEARL_SEAWEED.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.TIDAL_KELP_BUD.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.JADE_CALAMUS.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 1)
        ), 75));

        RECIPES.add(new AlchemyRecipe("bidu_qinglian_pill", 90, PenglaiPillItems.BIDU_QINGLIAN_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.SWAMP_MIASMA_REED.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.CLEARHEART_BAMBOO_SHOOT.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.JADE_CALAMUS.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 1)
        ), 65));

        RECIPES.add(new AlchemyRecipe("yufeng_qingling_pill", 70, PenglaiPillItems.YUFENG_QINGLING_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.WIND_CHIME_BAMBOO.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.AZURE_CLOUD_FERN.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.SNOW_PLUME_GRASS.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 1)
        ), 65));

        RECIPES.add(new AlchemyRecipe("mingmu_dongcha_pill", 60, PenglaiPillItems.MINGMU_DONGCHA_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.CAVE_GLOW_AGARIC.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.MOONLIGHT_ORCHID.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.STARLIGHT_GINKGO.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 1)
        ), 65));

        RECIPES.add(new AlchemyRecipe("cuisheng_linglu_pill", 50, PenglaiPillItems.CUISHENG_LINGLU_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.SAKURA_SPIRIT_TEA.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.DEW_CONDENSE_GRASS.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.TIDAL_KELP_BUD.get(), 1)
        ), 50));

        RECIPES.add(new AlchemyRecipe("yunling_qi_pill", 40, PenglaiPillItems.YUNLING_QI_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.SAKURA_SPIRIT_TEA.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.SNOW_PLUME_GRASS.get(), 1),
                IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 1)
        ), 50));

        RECIPES.add(new AlchemyRecipe("qinglu_zhixue_pill", 30, PenglaiPillItems.QINGLU_ZHIXUE_PILL::get, List.of(
                IngredientSlot.exact(PenglaiHerbItems.CRIMSON_BLOOD_VINE.get(), 2),
                IngredientSlot.exact(PenglaiHerbItems.TIDAL_KELP_BUD.get(), 1),
                IngredientSlot.exact(PenglaiHerbItems.DEW_CONDENSE_GRASS.get(), 1)
        ), 45));

        RECIPES.sort(Comparator.comparingInt(AlchemyRecipe::priority).reversed());
    }

    public static List<AlchemyRecipe> allRecipes() {
        ensureInitialized();
        return List.copyOf(RECIPES);
    }

    public static @Nullable MatchResult findBestMatch(List<ItemEntity> entities) {
        ensureInitialized();
        Map<Item, Integer> counts = new LinkedHashMap<>();
        for (ItemEntity entity : entities) {
            if (!entity.isAlive() || entity.getItem().isEmpty()) {
                continue;
            }
            counts.merge(entity.getItem().getItem(), entity.getItem().getCount(), Integer::sum);
        }
        return findBestMatch(counts);
    }

    public static @Nullable MatchResult findBestMatch(Map<Item, Integer> availableCounts) {
        ensureInitialized();
        if (availableCounts.isEmpty()) {
            return null;
        }
        for (AlchemyRecipe recipe : RECIPES) {
            Map<Item, Integer> plan = recipe.computeConsumption(availableCounts);
            if (plan != null) {
                return new MatchResult(recipe, plan);
            }
        }
        return null;
    }

    private static boolean isAnySpiritHerb(Item item) {
        if (item instanceof HerbItem herb && herb.isSpirit()) {
            return true;
        }
        return item instanceof PlantableHerbItem plantable && plantable.tier().isSpirit();
    }

    private static boolean isIncompleteImmortal(Item item) {
        return item instanceof PlantableHerbItem plantable
                && plantable.tier().isImmortal()
                && plantable.tier().isIncomplete();
    }

    private static boolean isCompleteImmortal(Item item) {
        return item instanceof PlantableHerbItem plantable
                && plantable.tier().isImmortal()
                && !plantable.tier().isIncomplete();
    }

    private static boolean isAnyImmortal(Item item) {
        return item instanceof PlantableHerbItem plantable && plantable.tier().isImmortal();
    }

    private static boolean isCompleteImmortalOrIncompleteSaint(Item item) {
        if (isCompleteImmortal(item)) {
            return true;
        }
        return item instanceof PlantableHerbItem plantable
                && plantable.tier().isSaint()
                && plantable.tier().isIncomplete();
    }
}
