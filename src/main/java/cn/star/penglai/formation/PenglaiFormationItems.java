package cn.star.penglai.formation;

import cn.star.penglai.Penglai;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiFormationItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredItem<FormationBlueprintItem> BLUEPRINT_SPIRIT_GATHERING = registerBlueprint(
            FormationType.SPIRIT_GATHERING, Rarity.UNCOMMON);
    public static final DeferredItem<FormationBlueprintItem> BLUEPRINT_FIVE_ELEMENTS = registerBlueprint(
            FormationType.FIVE_ELEMENTS, Rarity.RARE);
    public static final DeferredItem<FormationBlueprintItem> BLUEPRINT_STAR_ACCELERATING = registerBlueprint(
            FormationType.STAR_ACCELERATING, Rarity.EPIC);
    public static final DeferredItem<FormationBlueprintItem> BLUEPRINT_CLEARHEART_GUARD = registerBlueprint(
            FormationType.CLEARHEART_GUARD, Rarity.RARE);
    public static final DeferredItem<FormationBlueprintItem> BLUEPRINT_LIANGYI_LOCK = registerBlueprint(
            FormationType.LIANGYI_LOCK, Rarity.RARE);

    private static final List<DeferredItem<? extends Item>> ALL_ITEMS = List.of(
            BLUEPRINT_SPIRIT_GATHERING,
            BLUEPRINT_FIVE_ELEMENTS,
            BLUEPRINT_STAR_ACCELERATING,
            BLUEPRINT_CLEARHEART_GUARD,
            BLUEPRINT_LIANGYI_LOCK
    );

    private PenglaiFormationItems() {
    }

    private static DeferredItem<FormationBlueprintItem> registerBlueprint(FormationType type, Rarity rarity) {
        return ITEMS.register(
                type.blueprintItemId(),
                () -> new FormationBlueprintItem(type, new Item.Properties().stacksTo(1).rarity(rarity))
        );
    }

    public static @Nullable Item blueprintItemFor(FormationType type) {
        return switch (type) {
            case SPIRIT_GATHERING -> BLUEPRINT_SPIRIT_GATHERING.get();
            case FIVE_ELEMENTS -> BLUEPRINT_FIVE_ELEMENTS.get();
            case STAR_ACCELERATING -> BLUEPRINT_STAR_ACCELERATING.get();
            case CLEARHEART_GUARD -> BLUEPRINT_CLEARHEART_GUARD.get();
            case LIANGYI_LOCK -> BLUEPRINT_LIANGYI_LOCK.get();
        };
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> allItems() {
        return ALL_ITEMS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("item.penglai.blueprint_spirit_gathering", "聚灵阵图玉符");
        en.accept("item.penglai.blueprint_spirit_gathering", "Spirit Gathering Blueprint Jade");
        zh.accept("item.penglai.blueprint_five_elements", "五行生机阵图玉符");
        en.accept("item.penglai.blueprint_five_elements", "Five Elements Vitality Blueprint Jade");
        zh.accept("item.penglai.blueprint_star_accelerating", "周天星辰阵图玉符");
        en.accept("item.penglai.blueprint_star_accelerating", "Celestial Star Blueprint Jade");
        zh.accept("item.penglai.blueprint_clearheart_guard", "清心护道阵图玉符");
        en.accept("item.penglai.blueprint_clearheart_guard", "Clearheart Guard Blueprint Jade");
        zh.accept("item.penglai.blueprint_liangyi_lock", "两仪锁灵阵图玉符");
        en.accept("item.penglai.blueprint_liangyi_lock", "Liangyi Lock Blueprint Jade");

        zh.accept("tooltip.penglai.blueprint.usage", "右键灵玉阵盘刻入并激活对应阵法");
        en.accept("tooltip.penglai.blueprint.usage", "Right-click a Jade Formation Core to inscribe");
        zh.accept("tooltip.penglai.blueprint.radius", "覆盖半径：%s 格");
        en.accept("tooltip.penglai.blueprint.radius", "Radius: %s blocks");
        zh.accept("tooltip.penglai.blueprint.layout", "%s 阵柱偏移：%s（半径 %s 格）");
        en.accept("tooltip.penglai.blueprint.layout", "%s Pillar Offsets: %s (Radius %s)");

        zh.accept("tooltip.penglai.blueprint.effect.spirit_gathering", "药田生长 2x（超频 4x）| 吐纳速度 +40%");
        en.accept("tooltip.penglai.blueprint.effect.spirit_gathering", "Herb growth 2x (4x overclock) | Passive Qi +40%");
        zh.accept("tooltip.penglai.blueprint.effect.five_elements_vitality", "药田生长 3.5x（超频 7x）| 友方缓回血 | 仙药双株 +15%");
        en.accept("tooltip.penglai.blueprint.effect.five_elements_vitality", "Herb growth 3.5x (7x overclock) | Ally regen | +15% double immortal harvest");
        zh.accept("tooltip.penglai.blueprint.effect.star_accelerating", "药田生长 6x（超频 12x）| 灵气浓度 +20% | 吐纳 +80%");
        en.accept("tooltip.penglai.blueprint.effect.star_accelerating", "Herb growth 6x (12x overclock) | Spirit density +20% | Passive Qi +80%");
        zh.accept("tooltip.penglai.blueprint.effect.clearheart_guard", "炼丹成功率 +8% | 友方抗性 I | 敌方减速 25%");
        en.accept("tooltip.penglai.blueprint.effect.clearheart_guard", "Alchemy rate +8% | Ally Resistance I | Enemies slowed 25%");
        zh.accept("tooltip.penglai.blueprint.effect.liangyi_lock", "敌方攻击 -12% | 压制敌方活炼凶性");
        en.accept("tooltip.penglai.blueprint.effect.liangyi_lock", "Enemy damage -12% | Suppresses Live Refining");
    }
}
