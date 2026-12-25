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

        // 9. 护劫紫霄丹 (最高优先级)
        RECIPES.add(new AlchemyRecipe(
                "hujie_zixiao_pill", 90,
                PenglaiPillItems.HUJIE_ZIXIAO_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiHerbItems.THUNDER_PURPLE_BAMBOO.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.FROST_SILKWORM_HERB.get(), 2),
                        IngredientSlot.exact(PenglaiSpiritItems.VOID_SHARD.get(), 2),
                        IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 5),
                        IngredientSlot.tagged("tag.penglai.immortal_or_incomplete_saint",
                                AlchemyRecipeRegistry::isCompleteImmortalOrIncompleteSaint, 1, true)
                ),
                300
        ));

        // 3. 极品破厄丹（完整仙药 x2）
        RECIPES.add(new AlchemyRecipe(
                "supreme_poe_pill_complete", 85,
                PenglaiPillItems.SUPREME_POE_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 6),
                        IngredientSlot.exact(PenglaiSpiritItems.VOID_SHARD.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.LUNAR_MIRROR_LOTUS.get(), 2),
                        IngredientSlot.tagged("tag.penglai.complete_immortal",
                                AlchemyRecipeRegistry::isCompleteImmortal, 2, true)
                ),
                280
        ));

        // 3b. 极品破厄丹（不完整仙药 x3）
        RECIPES.add(new AlchemyRecipe(
                "supreme_poe_pill_incomplete", 84,
                PenglaiPillItems.SUPREME_POE_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 6),
                        IngredientSlot.exact(PenglaiSpiritItems.VOID_SHARD.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.LUNAR_MIRROR_LOTUS.get(), 2),
                        IngredientSlot.tagged("tag.penglai.incomplete_immortal",
                                AlchemyRecipeRegistry::isIncompleteImmortal, 3, true)
                ),
                280
        ));

        // 2. 大破厄丹
        RECIPES.add(new AlchemyRecipe(
                "major_poe_pill", 75,
                PenglaiPillItems.MAJOR_POE_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 4),
                        IngredientSlot.exact(PenglaiHerbItems.NINE_APERTURE_GINSENG.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.STARLIGHT_GINKGO.get(), 1),
                        IngredientSlot.tagged("tag.penglai.any_immortal",
                                AlchemyRecipeRegistry::isAnyImmortal, 1, true)
                ),
                200
        ));

        // 5. 归元大还丹
        RECIPES.add(new AlchemyRecipe(
                "guiyuan_dahuan_pill", 70,
                PenglaiPillItems.GUIYUAN_DAHUAN_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiHerbItems.GOLDEN_CUP_LINGZHI.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.PHOENIX_FEATHER_GRASS.get(), 1),
                        IngredientSlot.exact(PenglaiHerbItems.FROST_JADE_LOTUS.get(), 1),
                        IngredientSlot.tagged("tag.penglai.incomplete_immortal",
                                AlchemyRecipeRegistry::isIncompleteImmortal, 1, true)
                ),
                160
        ));

        // 7. 龙象锻体丹
        RECIPES.add(new AlchemyRecipe(
                "longxiang_duanti_pill", 60,
                PenglaiPillItems.LONGXIANG_DUANTI_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiHerbItems.CINNABAR_KNOTWEED.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.STONE_MARROW_MOSS.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.DRAGON_SCALE_ALOE.get(), 1),
                        IngredientSlot.exact(PenglaiHerbItems.CRIMSON_FLAME_BERRY.get(), 1)
                ),
                120
        ));

        // 8. 聚灵培元丹
        RECIPES.add(new AlchemyRecipe(
                "juling_peiyuan_pill", 55,
                PenglaiPillItems.JULING_PEIYUAN_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 3),
                        IngredientSlot.exact(PenglaiHerbItems.JADE_CALAMUS.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.AZURE_CLOUD_FERN.get(), 1),
                        IngredientSlot.exact(PenglaiHerbItems.AMBER_CICADA_FLOWER.get(), 1)
                ),
                100
        ));

        // 6. 凝神清心丹
        RECIPES.add(new AlchemyRecipe(
                "ningshen_qingxin_pill", 50,
                PenglaiPillItems.NINGSHEN_QINGXIN_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiHerbItems.CLEARHEART_BAMBOO_SHOOT.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.MOONLIGHT_ORCHID.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.MIST_BELL_GRASS.get(), 1),
                        IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 1)
                ),
                100
        ));

        // 1. 小破厄丹
        RECIPES.add(new AlchemyRecipe(
                "minor_poe_pill", 45,
                PenglaiPillItems.MINOR_POE_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.DEW_CONDENSE_GRASS.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.GOLDEN_CUP_LINGZHI.get(), 1),
                        IngredientSlot.tagged("tag.penglai.any_spirit_herb",
                                AlchemyRecipeRegistry::isAnySpiritHerb, 1, false)
                ),
                80
        ));

        // 4. 回春玉露丹
        RECIPES.add(new AlchemyRecipe(
                "rejuvenation_jade_pill", 40,
                PenglaiPillItems.REJUVENATION_JADE_PILL::get,
                List.of(
                        IngredientSlot.exact(PenglaiHerbItems.DEW_CONDENSE_GRASS.get(), 2),
                        IngredientSlot.exact(PenglaiHerbItems.CRIMSON_BLOOD_VINE.get(), 1),
                        IngredientSlot.exact(PenglaiHerbItems.EMERALD_LINGZHI.get(), 1),
                        IngredientSlot.exact(PenglaiSpiritItems.SPIRIT_STONE.get(), 1)
                ),
                70
        ));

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
