package cn.star.penglai.herb;

import cn.star.penglai.Penglai;
import cn.star.penglai.farm.HerbTier;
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

    // 新增 6 种普通凡草
    public static final DeferredItem<HerbItem> SNOW_PLUME_GRASS =
            registerCommon("snow_plume_grass", PenglaiHerbBlocks.SNOW_PLUME_GRASS);
    public static final DeferredItem<HerbItem> SAND_GOLD_CISTANCHE =
            registerCommon("sand_gold_cistanche", PenglaiHerbBlocks.SAND_GOLD_CISTANCHE);
    public static final DeferredItem<HerbItem> CAVE_GLOW_AGARIC =
            registerCommon("cave_glow_agaric", PenglaiHerbBlocks.CAVE_GLOW_AGARIC);
    public static final DeferredItem<HerbItem> SAKURA_SPIRIT_TEA =
            registerCommon("sakura_spirit_tea", PenglaiHerbBlocks.SAKURA_SPIRIT_TEA);
    public static final DeferredItem<HerbItem> TIDAL_KELP_BUD =
            registerCommon("tidal_kelp_bud", PenglaiHerbBlocks.TIDAL_KELP_BUD);
    public static final DeferredItem<HerbItem> SWAMP_MIASMA_REED =
            registerCommon("swamp_miasma_reed", PenglaiHerbBlocks.SWAMP_MIASMA_REED);

    // 新增 6 种外岛天材灵药
    public static final DeferredItem<HerbItem> JADE_DEW_PEONY =
            registerSpirit("jade_dew_peony", PenglaiHerbBlocks.JADE_DEW_PEONY);
    public static final DeferredItem<HerbItem> WIND_CHIME_BAMBOO =
            registerSpirit("wind_chime_bamboo", PenglaiHerbBlocks.WIND_CHIME_BAMBOO);
    public static final DeferredItem<HerbItem> CORAL_PEARL_SEAWEED =
            registerSpirit("coral_pearl_seaweed", PenglaiHerbBlocks.CORAL_PEARL_SEAWEED);
    public static final DeferredItem<HerbItem> SUNFIRE_MARIGOLD =
            registerSpirit("sunfire_marigold", PenglaiHerbBlocks.SUNFIRE_MARIGOLD);
    public static final DeferredItem<HerbItem> TURTLE_SHELL_MOSS =
            registerSpirit("turtle_shell_moss", PenglaiHerbBlocks.TURTLE_SHELL_MOSS);
    public static final DeferredItem<HerbItem> PHANTOM_FOX_TAIL =
            registerSpirit("phantom_fox_tail", PenglaiHerbBlocks.PHANTOM_FOX_TAIL);

    // 新增 12 种内岛/核心岛珍稀灵药
    public static final DeferredItem<HerbItem> CLOUD_SEA_SNOW_LOTUS =
            registerRareSpirit("cloud_sea_snow_lotus", PenglaiHerbBlocks.CLOUD_SEA_SNOW_LOTUS);
    public static final DeferredItem<HerbItem> GINKGO_GOLDEN_FRUIT =
            registerRareSpirit("ginkgo_golden_fruit", PenglaiHerbBlocks.GINKGO_GOLDEN_FRUIT);
    public static final DeferredItem<HerbItem> MISTY_ORCHID_HEART =
            registerRareSpirit("misty_orchid_heart", PenglaiHerbBlocks.MISTY_ORCHID_HEART);
    public static final DeferredItem<HerbItem> JADE_VEIN_FUNGUS =
            registerRareSpirit("jade_vein_fungus", PenglaiHerbBlocks.JADE_VEIN_FUNGUS);
    public static final DeferredItem<HerbItem> STARFALL_ASTROLABE_GRASS =
            registerRareSpirit("starfall_astrolabe_grass", PenglaiHerbBlocks.STARFALL_ASTROLABE_GRASS);
    public static final DeferredItem<HerbItem> SUNKEN_ABYSS_LOTUS =
            registerRareSpirit("sunken_abyss_lotus", PenglaiHerbBlocks.SUNKEN_ABYSS_LOTUS);
    public static final DeferredItem<HerbItem> ALCHEMY_ASH_BLOOM =
            registerRareSpirit("alchemy_ash_bloom", PenglaiHerbBlocks.ALCHEMY_ASH_BLOOM);
    public static final DeferredItem<HerbItem> SCRIPTURE_INK_FERN =
            registerRareSpirit("scripture_ink_fern", PenglaiHerbBlocks.SCRIPTURE_INK_FERN);
    public static final DeferredItem<HerbItem> TRANSCENDENCE_DEW_LILY =
            registerRareSpirit("transcendence_dew_lily", PenglaiHerbBlocks.TRANSCENDENCE_DEW_LILY);
    public static final DeferredItem<HerbItem> BELL_CHIME_GRASS =
            registerRareSpirit("bell_chime_grass", PenglaiHerbBlocks.BELL_CHIME_GRASS);
    public static final DeferredItem<HerbItem> IMMORTAL_PALACE_AGARWOOD =
            registerRareSpirit("immortal_palace_agarwood", PenglaiHerbBlocks.IMMORTAL_PALACE_AGARWOOD);
    public static final DeferredItem<HerbItem> PURPLE_THUNDER_DENDROBIUM =
            registerRareSpirit("purple_thunder_dendrobium", PenglaiHerbBlocks.PURPLE_THUNDER_DENDROBIUM);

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
            MIST_BELL_GRASS,
            SNOW_PLUME_GRASS,
            SAND_GOLD_CISTANCHE,
            CAVE_GLOW_AGARIC,
            SAKURA_SPIRIT_TEA,
            TIDAL_KELP_BUD,
            SWAMP_MIASMA_REED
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
            AZURE_WIND_ORCHID,
            JADE_DEW_PEONY,
            WIND_CHIME_BAMBOO,
            CORAL_PEARL_SEAWEED,
            SUNFIRE_MARIGOLD,
            TURTLE_SHELL_MOSS,
            PHANTOM_FOX_TAIL
    );

    private static final List<DeferredItem<? extends Item>> RARE_SPIRIT_ITEMS = List.of(
            CLOUD_SEA_SNOW_LOTUS,
            GINKGO_GOLDEN_FRUIT,
            MISTY_ORCHID_HEART,
            JADE_VEIN_FUNGUS,
            STARFALL_ASTROLABE_GRASS,
            SUNKEN_ABYSS_LOTUS,
            ALCHEMY_ASH_BLOOM,
            SCRIPTURE_INK_FERN,
            TRANSCENDENCE_DEW_LILY,
            BELL_CHIME_GRASS,
            IMMORTAL_PALACE_AGARWOOD,
            PURPLE_THUNDER_DENDROBIUM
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
            SNOW_PLUME_GRASS,
            SAND_GOLD_CISTANCHE,
            CAVE_GLOW_AGARIC,
            SAKURA_SPIRIT_TEA,
            TIDAL_KELP_BUD,
            SWAMP_MIASMA_REED,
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
            AZURE_WIND_ORCHID,
            JADE_DEW_PEONY,
            WIND_CHIME_BAMBOO,
            CORAL_PEARL_SEAWEED,
            SUNFIRE_MARIGOLD,
            TURTLE_SHELL_MOSS,
            PHANTOM_FOX_TAIL,
            CLOUD_SEA_SNOW_LOTUS,
            GINKGO_GOLDEN_FRUIT,
            MISTY_ORCHID_HEART,
            JADE_VEIN_FUNGUS,
            STARFALL_ASTROLABE_GRASS,
            SUNKEN_ABYSS_LOTUS,
            ALCHEMY_ASH_BLOOM,
            SCRIPTURE_INK_FERN,
            TRANSCENDENCE_DEW_LILY,
            BELL_CHIME_GRASS,
            IMMORTAL_PALACE_AGARWOOD,
            PURPLE_THUNDER_DENDROBIUM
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

    private static DeferredItem<HerbItem> registerRareSpirit(String name, DeferredBlock<? extends Block> block) {
        return ITEMS.register(name, () -> new HerbItem(
                block.get(),
                HerbTier.SPIRIT_RARE_COMPLETE,
                new Item.Properties().rarity(Rarity.RARE)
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

    public static List<DeferredItem<? extends Item>> rareSpiritItems() {
        return RARE_SPIRIT_ITEMS;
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
        zh.accept("item.penglai.snow_plume_grass", "雪羽草");
        zh.accept("item.penglai.sand_gold_cistanche", "金沙苁蓉");
        zh.accept("item.penglai.cave_glow_agaric", "荧光洞蕈");
        zh.accept("item.penglai.sakura_spirit_tea", "落樱灵茗");
        zh.accept("item.penglai.tidal_kelp_bud", "潮音海芽");
        zh.accept("item.penglai.swamp_miasma_reed", "瘴泽紫苇");
        zh.accept("item.penglai.jade_dew_peony", "玉露白芍");
        zh.accept("item.penglai.wind_chime_bamboo", "吟风翠竹参");
        zh.accept("item.penglai.coral_pearl_seaweed", "珊瑚珠藻");
        zh.accept("item.penglai.sunfire_marigold", "阳炎金盏");
        zh.accept("item.penglai.turtle_shell_moss", "灵龟甲苔");
        zh.accept("item.penglai.phantom_fox_tail", "幻狐尾草");
        zh.accept("item.penglai.cloud_sea_snow_lotus", "云海天山莲");
        zh.accept("item.penglai.ginkgo_golden_fruit", "帝杏金果");
        zh.accept("item.penglai.misty_orchid_heart", "幽谷雾心兰");
        zh.accept("item.penglai.jade_vein_fungus", "玉脉灵髓芝");
        zh.accept("item.penglai.starfall_astrolabe_grass", "陨星观天草");
        zh.accept("item.penglai.sunken_abyss_lotus", "沉渊玄水莲");
        zh.accept("item.penglai.alchemy_ash_bloom", "丹烬火灵花");
        zh.accept("item.penglai.scripture_ink_fern", "藏经墨韵蕨");
        zh.accept("item.penglai.transcendence_dew_lily", "化仙玉露百合");
        zh.accept("item.penglai.bell_chime_grass", "钟鸣镇魂草");
        zh.accept("item.penglai.immortal_palace_agarwood", "仙苑沉香芽");
        zh.accept("item.penglai.purple_thunder_dendrobium", "紫电铁皮斛");
        zh.accept("tooltip.penglai.herb.tier.common", "普通凡草");
        zh.accept("tooltip.penglai.herb.tier.spirit", "天材灵药");
        zh.accept("tooltip.penglai.herb.tier.spirit_rare", "珍稀灵药");
        zh.accept("tooltip.penglai.herb.line.common", "普通凡草 · 炼化 +%s 修为");
        zh.accept("tooltip.penglai.herb.line.spirit", "天材灵药 · 炼化 +%s 修为");
        zh.accept("tooltip.penglai.herb.line.spirit_rare", "珍稀灵药 · 炼化 +%s 修为");
        zh.accept("tooltip.penglai.herb.detail.common_or_spirit", "右键长按吸纳修为；可入丹或种于药田灵壤扩繁");
        zh.accept("tooltip.penglai.herb.detail.spirit_rare", "蓬莱内陆奇珍；长按炼化修为，可入高阶丹方或种田扩繁");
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
        en.accept("item.penglai.snow_plume_grass", "Snow-Plume Grass");
        en.accept("item.penglai.sand_gold_cistanche", "Sand-Gold Cistanche");
        en.accept("item.penglai.cave_glow_agaric", "Cave-Glow Agaric");
        en.accept("item.penglai.sakura_spirit_tea", "Sakura Spirit Tea");
        en.accept("item.penglai.tidal_kelp_bud", "Tidal-Chime Bud");
        en.accept("item.penglai.swamp_miasma_reed", "Miasma Purple Reed");
        en.accept("item.penglai.jade_dew_peony", "Jade-Dew White Peony");
        en.accept("item.penglai.wind_chime_bamboo", "Wind-Chime Bamboo");
        en.accept("item.penglai.coral_pearl_seaweed", "Coral-Pearl Seaweed");
        en.accept("item.penglai.sunfire_marigold", "Sunfire Marigold");
        en.accept("item.penglai.turtle_shell_moss", "Spirit-Tortoise Moss");
        en.accept("item.penglai.phantom_fox_tail", "Phantom Fox-Tail");
        en.accept("item.penglai.cloud_sea_snow_lotus", "Cloud-Sea Snow Lotus");
        en.accept("item.penglai.ginkgo_golden_fruit", "Imperial Ginkgo Fruit");
        en.accept("item.penglai.misty_orchid_heart", "Misty-Glen Heart Orchid");
        en.accept("item.penglai.jade_vein_fungus", "Jade-Vein Marrow Fungus");
        en.accept("item.penglai.starfall_astrolabe_grass", "Starfall Astrolabe Herb");
        en.accept("item.penglai.sunken_abyss_lotus", "Sunken-Abyss Dark Lotus");
        en.accept("item.penglai.alchemy_ash_bloom", "Alchemy-Ash Flame Bloom");
        en.accept("item.penglai.scripture_ink_fern", "Scripture Ink-Rhyme Fern");
        en.accept("item.penglai.transcendence_dew_lily", "Transcendence Dew Lily");
        en.accept("item.penglai.bell_chime_grass", "Bell-Chime Soul Herb");
        en.accept("item.penglai.immortal_palace_agarwood", "Palace Agarwood Shoot");
        en.accept("item.penglai.purple_thunder_dendrobium", "Violet-Thunder Dendrobium");
        en.accept("tooltip.penglai.herb.tier.common", "Common Herb");
        en.accept("tooltip.penglai.herb.tier.spirit", "Spirit Herb");
        en.accept("tooltip.penglai.herb.tier.spirit_rare", "Rare Spirit Herb");
        en.accept("tooltip.penglai.herb.line.common", "Common Herb · Refine +%s Exp");
        en.accept("tooltip.penglai.herb.line.spirit", "Spirit Herb · Refine +%s Exp");
        en.accept("tooltip.penglai.herb.line.spirit_rare", "Rare Spirit Herb · Refine +%s Exp");
        en.accept("tooltip.penglai.herb.detail.common_or_spirit", "Hold RC to refine Exp; use in alchemy or grow on Spirit Farmland.");
        en.accept("tooltip.penglai.herb.detail.spirit_rare", "Penglai rare herb; refine Exp, brew high pills, or multiply on farms.");
        en.accept("tooltip.penglai.herb.refine", "Hold Right-Click to refine: Exp +%s");
        en.accept("notice.penglai.herb.refined", "Refined %s: Exp +%s");
        en.accept("notice.penglai.herb.stage_full", "Stage exp is full; advance realm first");
        en.accept("notice.penglai.herb.max_realm", "Peak realm reached");
    }
}
