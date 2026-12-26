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
        zh.accept("tooltip.penglai.blueprint.radius", "半径 %s 格");
        en.accept("tooltip.penglai.blueprint.radius", "Radius %sm");
        zh.accept("tooltip.penglai.blueprint.shift_hint", " · 按住 Shift 查看布阵");
        en.accept("tooltip.penglai.blueprint.shift_hint", " · Hold Shift for layout");
        zh.accept("tooltip.penglai.blueprint.layout", "%s 阵柱方位：%s（半径 %s 格）");
        en.accept("tooltip.penglai.blueprint.layout", "%s Pillars: %s (Radius %sm)");
        zh.accept("tooltip.penglai.blueprint.pillars_compact", "阵柱（%s根）：%s");
        en.accept("tooltip.penglai.blueprint.pillars_compact", "Pillars (%s): %s");

        zh.accept("tooltip.penglai.blueprint.usage.spirit_gathering", "用法：右键灵玉阵盘刻入（每10分钟耗1灵石，超频4倍速）");
        en.accept("tooltip.penglai.blueprint.usage.spirit_gathering", "Use: RC Jade Core (1 Stone/10m, 4x overclock)");
        zh.accept("tooltip.penglai.blueprint.usage.five_elements_vitality", "用法：右键灵玉阵盘刻入（每10分钟耗3灵石，超频7倍速）");
        en.accept("tooltip.penglai.blueprint.usage.five_elements_vitality", "Use: RC Jade Core (3 Stones/10m, 7x overclock)");
        zh.accept("tooltip.penglai.blueprint.usage.star_accelerating", "用法：右键灵玉阵盘刻入（每10分钟耗9灵石，超频12倍速）");
        en.accept("tooltip.penglai.blueprint.usage.star_accelerating", "Use: RC Jade Core (9 Stones/10m, 12x overclock)");
        zh.accept("tooltip.penglai.blueprint.usage.clearheart_guard", "用法：右键灵玉阵盘刻入（零灵石维持消耗）");
        en.accept("tooltip.penglai.blueprint.usage.clearheart_guard", "Use: RC Jade Core (no upkeep cost)");
        zh.accept("tooltip.penglai.blueprint.usage.liangyi_lock", "用法：右键灵玉阵盘刻入（零灵石维持消耗）");
        en.accept("tooltip.penglai.blueprint.usage.liangyi_lock", "Use: RC Jade Core (no upkeep cost)");

        zh.accept("tooltip.penglai.blueprint.effect.spirit_gathering", "药田2倍速｜吐纳+40%");
        en.accept("tooltip.penglai.blueprint.effect.spirit_gathering", "Herb growth 2x｜Passive Qi +40%");
        zh.accept("tooltip.penglai.blueprint.effect.five_elements_vitality", "药田3.5倍速｜缓回血｜双株仙药+15%");
        en.accept("tooltip.penglai.blueprint.effect.five_elements_vitality", "Herb growth 3.5x｜Regen｜+15% double herb");
        zh.accept("tooltip.penglai.blueprint.effect.star_accelerating", "药田6倍速｜灵气+20%｜吐纳+80%");
        en.accept("tooltip.penglai.blueprint.effect.star_accelerating", "Herb growth 6x｜Density +20%｜Qi +80%");
        zh.accept("tooltip.penglai.blueprint.effect.clearheart_guard", "炼丹率+8%｜友方抗性I｜敌减速25%");
        en.accept("tooltip.penglai.blueprint.effect.clearheart_guard", "Alchemy +8%｜Ally Res I｜Foe Slow 25%");
        zh.accept("tooltip.penglai.blueprint.effect.liangyi_lock", "敌方攻击-12%｜压制妖仙活炼");
        en.accept("tooltip.penglai.blueprint.effect.liangyi_lock", "Foe ATK -12%｜Suppresses Live Refining");
    }
}
