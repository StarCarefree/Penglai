package cn.star.penglai.herb;

import cn.star.penglai.Penglai;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiHerbItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredItem<HerbItem> DEW_CONDENSE_GRASS =
            registerCommon("dew_condense_grass", PenglaiHerbBlocks.DEW_CONDENSE_GRASS);
    public static final DeferredItem<HerbItem> CRIMSON_BLOOD_VINE =
            registerCommon("crimson_blood_vine", PenglaiHerbBlocks.CRIMSON_BLOOD_VINE);
    public static final DeferredItem<HerbItem> MOONLIGHT_ORCHID =
            registerCommon("moonlight_orchid", PenglaiHerbBlocks.MOONLIGHT_ORCHID);
    public static final DeferredItem<HerbItem> STONE_MARROW_MOSS =
            registerCommon("stone_marrow_moss", PenglaiHerbBlocks.STONE_MARROW_MOSS);
    public static final DeferredItem<HerbItem> CLEARHEART_BAMBOO_SHOOT =
            registerCommon("clearheart_bamboo_shoot", PenglaiHerbBlocks.CLEARHEART_BAMBOO_SHOOT);
    public static final DeferredItem<HerbItem> GOLDEN_CUP_LINGZHI =
            registerCommon("golden_cup_lingzhi", PenglaiHerbBlocks.GOLDEN_CUP_LINGZHI);
    public static final DeferredItem<HerbItem> AZURE_CLOUD_FERN =
            registerCommon("azure_cloud_fern", PenglaiHerbBlocks.AZURE_CLOUD_FERN);
    public static final DeferredItem<HerbItem> AMBER_CICADA_FLOWER =
            registerCommon("amber_cicada_flower", PenglaiHerbBlocks.AMBER_CICADA_FLOWER);
    public static final DeferredItem<HerbItem> FROST_SILKWORM_HERB =
            registerCommon("frost_silkworm_herb", PenglaiHerbBlocks.FROST_SILKWORM_HERB);
    public static final DeferredItem<HerbItem> CINNABAR_KNOTWEED =
            registerCommon("cinnabar_knotweed", PenglaiHerbBlocks.CINNABAR_KNOTWEED);
    public static final DeferredItem<HerbItem> JADE_CALAMUS =
            registerCommon("jade_calamus", PenglaiHerbBlocks.JADE_CALAMUS);
    public static final DeferredItem<HerbItem> MIST_BELL_GRASS =
            registerCommon("mist_bell_grass", PenglaiHerbBlocks.MIST_BELL_GRASS);

    public static final DeferredItem<HerbItem> CRIMSON_FLAME_BERRY =
            registerSpirit("crimson_flame_berry", PenglaiHerbBlocks.CRIMSON_FLAME_BERRY);
    public static final DeferredItem<HerbItem> FROST_JADE_LOTUS =
            registerSpirit("frost_jade_lotus", PenglaiHerbBlocks.FROST_JADE_LOTUS);
    public static final DeferredItem<HerbItem> THUNDER_PURPLE_BAMBOO =
            registerSpirit("thunder_purple_bamboo", PenglaiHerbBlocks.THUNDER_PURPLE_BAMBOO);
    public static final DeferredItem<HerbItem> SPIRIT_DEVOUR_VINE =
            registerSpirit("spirit_devour_vine", PenglaiHerbBlocks.SPIRIT_DEVOUR_VINE);
    public static final DeferredItem<HerbItem> SWORDLEAF_IRON_ORCHID =
            registerSpirit("swordleaf_iron_orchid", PenglaiHerbBlocks.SWORDLEAF_IRON_ORCHID);
    public static final DeferredItem<HerbItem> EMERALD_LINGZHI =
            registerSpirit("emerald_lingzhi", PenglaiHerbBlocks.EMERALD_LINGZHI);
    public static final DeferredItem<HerbItem> NINE_APERTURE_GINSENG =
            registerSpirit("nine_aperture_ginseng", PenglaiHerbBlocks.NINE_APERTURE_GINSENG);
    public static final DeferredItem<HerbItem> STARLIGHT_GINKGO =
            registerSpirit("starlight_ginkgo", PenglaiHerbBlocks.STARLIGHT_GINKGO);
    public static final DeferredItem<HerbItem> PHOENIX_FEATHER_GRASS =
            registerSpirit("phoenix_feather_grass", PenglaiHerbBlocks.PHOENIX_FEATHER_GRASS);
    public static final DeferredItem<HerbItem> LUNAR_MIRROR_LOTUS =
            registerSpirit("lunar_mirror_lotus", PenglaiHerbBlocks.LUNAR_MIRROR_LOTUS);
    public static final DeferredItem<HerbItem> DRAGON_SCALE_ALOE =
            registerSpirit("dragon_scale_aloe", PenglaiHerbBlocks.DRAGON_SCALE_ALOE);
    public static final DeferredItem<HerbItem> NETHER_LANTERN_FRUIT =
            registerSpirit("nether_lantern_fruit", PenglaiHerbBlocks.NETHER_LANTERN_FRUIT);
    public static final DeferredItem<HerbItem> AZURE_WIND_ORCHID =
            registerSpirit("azure_wind_orchid", PenglaiHerbBlocks.AZURE_WIND_ORCHID);

    private static final List<DeferredItem<? extends Item>> COMMON_ITEMS = List.of(
            DEW_CONDENSE_GRASS,
            CRIMSON_BLOOD_VINE,
            MOONLIGHT_ORCHID,
            STONE_MARROW_MOSS,
            CLEARHEART_BAMBOO_SHOOT,
            GOLDEN_CUP_LINGZHI,
            AZURE_CLOUD_FERN,
            AMBER_CICADA_FLOWER,
            FROST_SILKWORM_HERB,
            CINNABAR_KNOTWEED,
            JADE_CALAMUS,
            MIST_BELL_GRASS
    );

    private static final List<DeferredItem<? extends Item>> SPIRIT_ITEMS = List.of(
            CRIMSON_FLAME_BERRY,
            FROST_JADE_LOTUS,
            THUNDER_PURPLE_BAMBOO,
            SPIRIT_DEVOUR_VINE,
            SWORDLEAF_IRON_ORCHID,
            EMERALD_LINGZHI,
            NINE_APERTURE_GINSENG,
            STARLIGHT_GINKGO,
            PHOENIX_FEATHER_GRASS,
            LUNAR_MIRROR_LOTUS,
            DRAGON_SCALE_ALOE,
            NETHER_LANTERN_FRUIT,
            AZURE_WIND_ORCHID
    );

    private static final List<DeferredItem<? extends Item>> ALL_ITEMS = List.of(
            DEW_CONDENSE_GRASS,
            CRIMSON_BLOOD_VINE,
            MOONLIGHT_ORCHID,
            STONE_MARROW_MOSS,
            CLEARHEART_BAMBOO_SHOOT,
            GOLDEN_CUP_LINGZHI,
            AZURE_CLOUD_FERN,
            AMBER_CICADA_FLOWER,
            FROST_SILKWORM_HERB,
            CINNABAR_KNOTWEED,
            JADE_CALAMUS,
            MIST_BELL_GRASS,
            CRIMSON_FLAME_BERRY,
            FROST_JADE_LOTUS,
            THUNDER_PURPLE_BAMBOO,
            SPIRIT_DEVOUR_VINE,
            SWORDLEAF_IRON_ORCHID,
            EMERALD_LINGZHI,
            NINE_APERTURE_GINSENG,
            STARLIGHT_GINKGO,
            PHOENIX_FEATHER_GRASS,
            LUNAR_MIRROR_LOTUS,
            DRAGON_SCALE_ALOE,
            NETHER_LANTERN_FRUIT,
            AZURE_WIND_ORCHID
    );

    private PenglaiHerbItems() {
    }

    private static DeferredItem<HerbItem> registerCommon(String name, DeferredBlock<? extends Block> block) {
        return ITEMS.register(name, () -> new HerbItem(
                block.get(),
                HerbItem.COMMON_EXP_GAIN,
                false,
                new Item.Properties().rarity(Rarity.COMMON)
        ));
    }

    private static DeferredItem<HerbItem> registerSpirit(String name, DeferredBlock<? extends Block> block) {
        return ITEMS.register(name, () -> new HerbItem(
                block.get(),
                HerbItem.SPIRIT_EXP_GAIN,
                true,
                new Item.Properties().rarity(Rarity.UNCOMMON)
        ));
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> allItems() {
        return ALL_ITEMS;
    }

    public static List<DeferredItem<? extends Item>> commonItems() {
        return COMMON_ITEMS;
    }

    public static List<DeferredItem<? extends Item>> spiritItems() {
        return SPIRIT_ITEMS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("item.penglai.dew_condense_grass", "凝露草");
        zh.accept("item.penglai.crimson_blood_vine", "赤血藤");
        zh.accept("item.penglai.moonlight_orchid", "月华兰");
        zh.accept("item.penglai.stone_marrow_moss", "石髓苔");
        zh.accept("item.penglai.clearheart_bamboo_shoot", "清心竹芽");
        zh.accept("item.penglai.golden_cup_lingzhi", "金盏灵芝");
        zh.accept("item.penglai.azure_cloud_fern", "青云蕨");
        zh.accept("item.penglai.amber_cicada_flower", "琥珀蝉花");
        zh.accept("item.penglai.frost_silkworm_herb", "冰蚕草");
        zh.accept("item.penglai.cinnabar_knotweed", "朱砂首乌");
        zh.accept("item.penglai.jade_calamus", "玉髓菖蒲");
        zh.accept("item.penglai.mist_bell_grass", "烟铃草");
        zh.accept("item.penglai.crimson_flame_berry", "赤焰朱果");
        zh.accept("item.penglai.frost_jade_lotus", "玄冰碧莲");
        zh.accept("item.penglai.thunder_purple_bamboo", "雷鸣紫竹");
        zh.accept("item.penglai.spirit_devour_vine", "噬灵鬼藤");
        zh.accept("item.penglai.swordleaf_iron_orchid", "剑叶铁兰");
        zh.accept("item.penglai.emerald_lingzhi", "碧玉灵芝");
        zh.accept("item.penglai.nine_aperture_ginseng", "九窍血参");
        zh.accept("item.penglai.starlight_ginkgo", "星辉银杏");
        zh.accept("item.penglai.phoenix_feather_grass", "凤羽灵草");
        zh.accept("item.penglai.lunar_mirror_lotus", "素月镜莲");
        zh.accept("item.penglai.dragon_scale_aloe", "龙鳞灵荟");
        zh.accept("item.penglai.nether_lantern_fruit", "幽冥鬼灯果");
        zh.accept("item.penglai.azure_wind_orchid", "青霄风铃兰");
        zh.accept("tooltip.penglai.herb.tier.common", "普通药材");
        zh.accept("tooltip.penglai.herb.tier.spirit", "天材灵药");
        zh.accept("tooltip.penglai.herb.refine", "右键长按炼化：修为 +%s");
        zh.accept("notice.penglai.herb.refined", "炼化%s：修为 +%s");
        zh.accept("notice.penglai.herb.stage_full", "当前小境修为已满，请先破境");
        zh.accept("notice.penglai.herb.max_realm", "已登仙三之境，无需再炼药草");

        en.accept("item.penglai.dew_condense_grass", "Dew Condense Grass");
        en.accept("item.penglai.crimson_blood_vine", "Crimson Blood Vine");
        en.accept("item.penglai.moonlight_orchid", "Moonlight Orchid");
        en.accept("item.penglai.stone_marrow_moss", "Stone Marrow Moss");
        en.accept("item.penglai.clearheart_bamboo_shoot", "Clearheart Bamboo Shoot");
        en.accept("item.penglai.golden_cup_lingzhi", "Golden Cup Lingzhi");
        en.accept("item.penglai.azure_cloud_fern", "Azure Cloud Fern");
        en.accept("item.penglai.amber_cicada_flower", "Amber Cicada Flower");
        en.accept("item.penglai.frost_silkworm_herb", "Frost Silkworm Herb");
        en.accept("item.penglai.cinnabar_knotweed", "Cinnabar Knotweed");
        en.accept("item.penglai.jade_calamus", "Jade Calamus");
        en.accept("item.penglai.mist_bell_grass", "Mist Bell Grass");
        en.accept("item.penglai.crimson_flame_berry", "Crimson Flame Berry");
        en.accept("item.penglai.frost_jade_lotus", "Frost Jade Lotus");
        en.accept("item.penglai.thunder_purple_bamboo", "Thunder Purple Bamboo");
        en.accept("item.penglai.spirit_devour_vine", "Spirit Devour Vine");
        en.accept("item.penglai.swordleaf_iron_orchid", "Swordleaf Iron Orchid");
        en.accept("item.penglai.emerald_lingzhi", "Emerald Lingzhi");
        en.accept("item.penglai.nine_aperture_ginseng", "Nine-Aperture Ginseng");
        en.accept("item.penglai.starlight_ginkgo", "Starlight Ginkgo");
        en.accept("item.penglai.phoenix_feather_grass", "Phoenix Feather Grass");
        en.accept("item.penglai.lunar_mirror_lotus", "Lunar Mirror Lotus");
        en.accept("item.penglai.dragon_scale_aloe", "Dragon-Scale Aloe");
        en.accept("item.penglai.nether_lantern_fruit", "Nether Lantern Fruit");
        en.accept("item.penglai.azure_wind_orchid", "Azure Wind Orchid");
        en.accept("tooltip.penglai.herb.tier.common", "Common Herb");
        en.accept("tooltip.penglai.herb.tier.spirit", "Spirit Herb");
        en.accept("tooltip.penglai.herb.refine", "Hold Right-Click to refine: Exp +%s");
        en.accept("notice.penglai.herb.refined", "Refined %s: Exp +%s");
        en.accept("notice.penglai.herb.stage_full", "Stage exp is full; advance realm first");
        en.accept("notice.penglai.herb.max_realm", "Peak realm reached");
    }
}
