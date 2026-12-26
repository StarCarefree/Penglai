package cn.star.penglai.herb;

import cn.star.penglai.Penglai;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiHerbBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);

    // 药材统一由 PenglaiHerbItems 注册 ItemNameBlockItem，此处不创建冗余 BlockItem
    public static final DeferredBlock<HerbBlock> DEW_CONDENSE_GRASS =
            registerHerb("dew_condense_grass", false, MobEffects.REGENERATION, 4.0F, MapColor.PLANT, 0);
    public static final DeferredBlock<HerbBlock> CRIMSON_BLOOD_VINE =
            registerHerb("crimson_blood_vine", false, MobEffects.DAMAGE_BOOST, 4.0F, MapColor.CRIMSON_NYLIUM, 0);
    public static final DeferredBlock<HerbBlock> MOONLIGHT_ORCHID =
            registerHerb("moonlight_orchid", false, MobEffects.NIGHT_VISION, 6.0F, MapColor.COLOR_LIGHT_BLUE, 0);
    public static final DeferredBlock<HerbBlock> STONE_MARROW_MOSS =
            registerHerb("stone_marrow_moss", false, MobEffects.DAMAGE_RESISTANCE, 4.0F, MapColor.STONE, 0);
    public static final DeferredBlock<HerbBlock> CLEARHEART_BAMBOO_SHOOT =
            registerHerb("clearheart_bamboo_shoot", false, MobEffects.MOVEMENT_SPEED, 4.0F, MapColor.COLOR_LIGHT_GREEN, 0);
    public static final DeferredBlock<HerbBlock> GOLDEN_CUP_LINGZHI =
            registerHerb("golden_cup_lingzhi", false, MobEffects.ABSORPTION, 4.0F, MapColor.GOLD, 0);
    public static final DeferredBlock<HerbBlock> AZURE_CLOUD_FERN =
            registerHerb("azure_cloud_fern", false, MobEffects.JUMP, 5.0F, MapColor.COLOR_CYAN, 0);
    public static final DeferredBlock<HerbBlock> AMBER_CICADA_FLOWER =
            registerHerb("amber_cicada_flower", false, MobEffects.DIG_SPEED, 5.0F, MapColor.COLOR_ORANGE, 0);
    public static final DeferredBlock<HerbBlock> FROST_SILKWORM_HERB =
            registerHerb("frost_silkworm_herb", false, MobEffects.SLOW_FALLING, 5.0F, MapColor.SNOW, 0);
    public static final DeferredBlock<HerbBlock> CINNABAR_KNOTWEED =
            registerHerb("cinnabar_knotweed", false, MobEffects.HEALTH_BOOST, 5.0F, MapColor.TERRACOTTA_RED, 0);
    public static final DeferredBlock<HerbBlock> JADE_CALAMUS =
            registerHerb("jade_calamus", false, MobEffects.WATER_BREATHING, 6.0F, MapColor.EMERALD, 0);
    public static final DeferredBlock<HerbBlock> MIST_BELL_GRASS =
            registerHerb("mist_bell_grass", false, MobEffects.LUCK, 6.0F, MapColor.ICE, 0);

    public static final DeferredBlock<HerbBlock> CRIMSON_FLAME_BERRY =
            registerHerb("crimson_flame_berry", true, MobEffects.FIRE_RESISTANCE, 8.0F, MapColor.FIRE, 5);
    public static final DeferredBlock<HerbBlock> FROST_JADE_LOTUS =
            registerHerb("frost_jade_lotus", true, MobEffects.WATER_BREATHING, 8.0F, MapColor.DIAMOND, 4);
    public static final DeferredBlock<HerbBlock> THUNDER_PURPLE_BAMBOO =
            registerHerb("thunder_purple_bamboo", true, MobEffects.MOVEMENT_SPEED, 8.0F, MapColor.COLOR_PURPLE, 4);
    public static final DeferredBlock<HerbBlock> SPIRIT_DEVOUR_VINE =
            registerHerb("spirit_devour_vine", true, MobEffects.WITHER, 5.0F, MapColor.COLOR_MAGENTA, 4);
    public static final DeferredBlock<HerbBlock> SWORDLEAF_IRON_ORCHID =
            registerHerb("swordleaf_iron_orchid", true, MobEffects.DAMAGE_BOOST, 8.0F, MapColor.METAL, 4);
    public static final DeferredBlock<HerbBlock> EMERALD_LINGZHI =
            registerHerb("emerald_lingzhi", true, MobEffects.REGENERATION, 8.0F, MapColor.EMERALD, 5);
    public static final DeferredBlock<HerbBlock> NINE_APERTURE_GINSENG =
            registerHerb("nine_aperture_ginseng", true, MobEffects.HEALTH_BOOST, 8.0F, MapColor.COLOR_RED, 5);
    public static final DeferredBlock<HerbBlock> STARLIGHT_GINKGO =
            registerHerb("starlight_ginkgo", true, MobEffects.GLOWING, 8.0F, MapColor.GOLD, 6);
    public static final DeferredBlock<HerbBlock> PHOENIX_FEATHER_GRASS =
            registerHerb("phoenix_feather_grass", true, MobEffects.MOVEMENT_SPEED, 8.0F, MapColor.FIRE, 6);
    public static final DeferredBlock<HerbBlock> LUNAR_MIRROR_LOTUS =
            registerHerb("lunar_mirror_lotus", true, MobEffects.NIGHT_VISION, 10.0F, MapColor.QUARTZ, 6);
    public static final DeferredBlock<HerbBlock> DRAGON_SCALE_ALOE =
            registerHerb("dragon_scale_aloe", true, MobEffects.DAMAGE_RESISTANCE, 8.0F, MapColor.WARPED_NYLIUM, 5);
    public static final DeferredBlock<HerbBlock> NETHER_LANTERN_FRUIT =
            registerHerb("nether_lantern_fruit", true, MobEffects.INVISIBILITY, 8.0F, MapColor.COLOR_PURPLE, 6);
    public static final DeferredBlock<HerbBlock> AZURE_WIND_ORCHID =
            registerHerb("azure_wind_orchid", true, MobEffects.SLOW_FALLING, 8.0F, MapColor.DIAMOND, 5);

    // 新增 6 种普通凡草
    public static final DeferredBlock<HerbBlock> SNOW_PLUME_GRASS =
            registerHerb("snow_plume_grass", false, MobEffects.SLOW_FALLING, 5.0F, MapColor.SNOW, 0);
    public static final DeferredBlock<HerbBlock> SAND_GOLD_CISTANCHE =
            registerHerb("sand_gold_cistanche", false, MobEffects.DAMAGE_BOOST, 5.0F, MapColor.SAND, 0);
    public static final DeferredBlock<HerbBlock> CAVE_GLOW_AGARIC =
            registerHerb("cave_glow_agaric", false, MobEffects.NIGHT_VISION, 7.0F, MapColor.COLOR_LIGHT_GREEN, 5);
    public static final DeferredBlock<HerbBlock> SAKURA_SPIRIT_TEA =
            registerHerb("sakura_spirit_tea", false, MobEffects.REGENERATION, 5.0F, MapColor.COLOR_PINK, 0);
    public static final DeferredBlock<HerbBlock> TIDAL_KELP_BUD =
            registerHerb("tidal_kelp_bud", false, MobEffects.WATER_BREATHING, 6.0F, MapColor.COLOR_LIGHT_BLUE, 0);
    public static final DeferredBlock<HerbBlock> SWAMP_MIASMA_REED =
            registerHerb("swamp_miasma_reed", false, MobEffects.DAMAGE_RESISTANCE, 5.0F, MapColor.COLOR_PURPLE, 0);

    // 新增 6 种外岛天材灵药
    public static final DeferredBlock<HerbBlock> JADE_DEW_PEONY =
            registerHerb("jade_dew_peony", true, MobEffects.REGENERATION, 8.0F, MapColor.QUARTZ, 4);
    public static final DeferredBlock<HerbBlock> WIND_CHIME_BAMBOO =
            registerHerb("wind_chime_bamboo", true, MobEffects.MOVEMENT_SPEED, 8.0F, MapColor.COLOR_LIGHT_GREEN, 4);
    public static final DeferredBlock<HerbBlock> CORAL_PEARL_SEAWEED =
            registerHerb("coral_pearl_seaweed", true, MobEffects.DOLPHINS_GRACE, 8.0F, MapColor.COLOR_PINK, 5);
    public static final DeferredBlock<HerbBlock> SUNFIRE_MARIGOLD =
            registerHerb("sunfire_marigold", true, MobEffects.FIRE_RESISTANCE, 8.0F, MapColor.COLOR_ORANGE, 5);
    public static final DeferredBlock<HerbBlock> TURTLE_SHELL_MOSS =
            registerHerb("turtle_shell_moss", true, MobEffects.DAMAGE_RESISTANCE, 9.0F, MapColor.EMERALD, 4);
    public static final DeferredBlock<HerbBlock> PHANTOM_FOX_TAIL =
            registerHerb("phantom_fox_tail", true, MobEffects.INVISIBILITY, 8.0F, MapColor.COLOR_PURPLE, 5);

    // 新增 12 种内岛/核心岛珍稀灵药
    public static final DeferredBlock<HerbBlock> CLOUD_SEA_SNOW_LOTUS =
            registerHerb("cloud_sea_snow_lotus", true, MobEffects.FIRE_RESISTANCE, 10.0F, MapColor.SNOW, 6);
    public static final DeferredBlock<HerbBlock> GINKGO_GOLDEN_FRUIT =
            registerHerb("ginkgo_golden_fruit", true, MobEffects.REGENERATION, 10.0F, MapColor.GOLD, 6);
    public static final DeferredBlock<HerbBlock> MISTY_ORCHID_HEART =
            registerHerb("misty_orchid_heart", true, MobEffects.INVISIBILITY, 10.0F, MapColor.COLOR_BLUE, 5);
    public static final DeferredBlock<HerbBlock> JADE_VEIN_FUNGUS =
            registerHerb("jade_vein_fungus", true, MobEffects.DIG_SPEED, 10.0F, MapColor.DIAMOND, 6);
    public static final DeferredBlock<HerbBlock> STARFALL_ASTROLABE_GRASS =
            registerHerb("starfall_astrolabe_grass", true, MobEffects.GLOWING, 10.0F, MapColor.COLOR_LIGHT_BLUE, 7);
    public static final DeferredBlock<HerbBlock> SUNKEN_ABYSS_LOTUS =
            registerHerb("sunken_abyss_lotus", true, MobEffects.WATER_BREATHING, 12.0F, MapColor.COLOR_CYAN, 6);
    public static final DeferredBlock<HerbBlock> ALCHEMY_ASH_BLOOM =
            registerHerb("alchemy_ash_bloom", true, MobEffects.FIRE_RESISTANCE, 10.0F, MapColor.FIRE, 7);
    public static final DeferredBlock<HerbBlock> SCRIPTURE_INK_FERN =
            registerHerb("scripture_ink_fern", true, MobEffects.LUCK, 10.0F, MapColor.STONE, 5);
    public static final DeferredBlock<HerbBlock> TRANSCENDENCE_DEW_LILY =
            registerHerb("transcendence_dew_lily", true, MobEffects.ABSORPTION, 10.0F, MapColor.DIAMOND, 7);
    public static final DeferredBlock<HerbBlock> BELL_CHIME_GRASS =
            registerHerb("bell_chime_grass", true, MobEffects.DAMAGE_RESISTANCE, 10.0F, MapColor.GOLD, 6);
    public static final DeferredBlock<HerbBlock> IMMORTAL_PALACE_AGARWOOD =
            registerHerb("immortal_palace_agarwood", true, MobEffects.HEALTH_BOOST, 10.0F, MapColor.COLOR_ORANGE, 6);
    public static final DeferredBlock<HerbBlock> PURPLE_THUNDER_DENDROBIUM =
            registerHerb("purple_thunder_dendrobium", true, MobEffects.DAMAGE_BOOST, 10.0F, MapColor.COLOR_MAGENTA, 7);

    private static final List<DeferredBlock<? extends Block>> COMMON_BLOCKS = List.of(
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

    private static final List<DeferredBlock<? extends Block>> SPIRIT_BLOCKS = List.of(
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

    private static final List<DeferredBlock<? extends Block>> RARE_SPIRIT_BLOCKS = List.of(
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

    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = List.of(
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

    private PenglaiHerbBlocks() {
    }

    private static DeferredBlock<HerbBlock> registerHerb(String name,
                                                         boolean spirit,
                                                         Holder<MobEffect> effect,
                                                         float effectSeconds,
                                                         MapColor mapColor,
                                                         int lightLevel) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .mapColor(mapColor)
                .noCollission()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.DESTROY);
        if (lightLevel > 0) {
            properties = properties.lightLevel(state -> lightLevel);
        }
        BlockBehaviour.Properties finalProperties = properties;
        return BLOCKS.register(name, () -> new HerbBlock(name, spirit, effect, effectSeconds, finalProperties));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    public static List<DeferredBlock<? extends Block>> allBlocks() {
        return ALL_BLOCKS;
    }

    public static Block[] allBlockArray() {
        return ALL_BLOCKS.stream().map(DeferredBlock::get).toArray(Block[]::new);
    }

    public static List<DeferredBlock<? extends Block>> commonBlocks() {
        return COMMON_BLOCKS;
    }

    public static List<DeferredBlock<? extends Block>> spiritBlocks() {
        return SPIRIT_BLOCKS;
    }

    public static List<DeferredBlock<? extends Block>> rareSpiritBlocks() {
        return RARE_SPIRIT_BLOCKS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("block.penglai.dew_condense_grass", "凝露草");
        zh.accept("block.penglai.crimson_blood_vine", "赤血藤");
        zh.accept("block.penglai.moonlight_orchid", "月华兰");
        zh.accept("block.penglai.stone_marrow_moss", "石髓苔");
        zh.accept("block.penglai.clearheart_bamboo_shoot", "清心竹芽");
        zh.accept("block.penglai.golden_cup_lingzhi", "金盏灵芝");
        zh.accept("block.penglai.azure_cloud_fern", "青云蕨");
        zh.accept("block.penglai.amber_cicada_flower", "琥珀蝉花");
        zh.accept("block.penglai.frost_silkworm_herb", "冰蚕草");
        zh.accept("block.penglai.cinnabar_knotweed", "朱砂首乌");
        zh.accept("block.penglai.jade_calamus", "玉髓菖蒲");
        zh.accept("block.penglai.mist_bell_grass", "烟铃草");
        zh.accept("block.penglai.crimson_flame_berry", "赤焰朱果");
        zh.accept("block.penglai.frost_jade_lotus", "玄冰碧莲");
        zh.accept("block.penglai.thunder_purple_bamboo", "雷鸣紫竹");
        zh.accept("block.penglai.spirit_devour_vine", "噬灵鬼藤");
        zh.accept("block.penglai.swordleaf_iron_orchid", "剑叶铁兰");
        zh.accept("block.penglai.emerald_lingzhi", "碧玉灵芝");
        zh.accept("block.penglai.nine_aperture_ginseng", "九窍血参");
        zh.accept("block.penglai.starlight_ginkgo", "星辉银杏");
        zh.accept("block.penglai.phoenix_feather_grass", "凤羽灵草");
        zh.accept("block.penglai.lunar_mirror_lotus", "素月镜莲");
        zh.accept("block.penglai.dragon_scale_aloe", "龙鳞灵荟");
        zh.accept("block.penglai.nether_lantern_fruit", "幽冥鬼灯果");
        zh.accept("block.penglai.azure_wind_orchid", "青霄风铃兰");
        zh.accept("block.penglai.snow_plume_grass", "雪羽草");
        zh.accept("block.penglai.sand_gold_cistanche", "金沙苁蓉");
        zh.accept("block.penglai.cave_glow_agaric", "荧光洞蕈");
        zh.accept("block.penglai.sakura_spirit_tea", "落樱灵茗");
        zh.accept("block.penglai.tidal_kelp_bud", "潮音海芽");
        zh.accept("block.penglai.swamp_miasma_reed", "瘴泽紫苇");
        zh.accept("block.penglai.jade_dew_peony", "玉露白芍");
        zh.accept("block.penglai.wind_chime_bamboo", "吟风翠竹参");
        zh.accept("block.penglai.coral_pearl_seaweed", "珊瑚珠藻");
        zh.accept("block.penglai.sunfire_marigold", "阳炎金盏");
        zh.accept("block.penglai.turtle_shell_moss", "灵龟甲苔");
        zh.accept("block.penglai.phantom_fox_tail", "幻狐尾草");
        zh.accept("block.penglai.cloud_sea_snow_lotus", "云海天山莲");
        zh.accept("block.penglai.ginkgo_golden_fruit", "帝杏金果");
        zh.accept("block.penglai.misty_orchid_heart", "幽谷雾心兰");
        zh.accept("block.penglai.jade_vein_fungus", "玉脉灵髓芝");
        zh.accept("block.penglai.starfall_astrolabe_grass", "陨星观天草");
        zh.accept("block.penglai.sunken_abyss_lotus", "沉渊玄水莲");
        zh.accept("block.penglai.alchemy_ash_bloom", "丹烬火灵花");
        zh.accept("block.penglai.scripture_ink_fern", "藏经墨韵蕨");
        zh.accept("block.penglai.transcendence_dew_lily", "化仙玉露百合");
        zh.accept("block.penglai.bell_chime_grass", "钟鸣镇魂草");
        zh.accept("block.penglai.immortal_palace_agarwood", "仙苑沉香芽");
        zh.accept("block.penglai.purple_thunder_dendrobium", "紫电铁皮斛");

        en.accept("block.penglai.dew_condense_grass", "Dew Condense Grass");
        en.accept("block.penglai.crimson_blood_vine", "Crimson Blood Vine");
        en.accept("block.penglai.moonlight_orchid", "Moonlight Orchid");
        en.accept("block.penglai.stone_marrow_moss", "Stone Marrow Moss");
        en.accept("block.penglai.clearheart_bamboo_shoot", "Clearheart Bamboo Shoot");
        en.accept("block.penglai.golden_cup_lingzhi", "Golden Cup Lingzhi");
        en.accept("block.penglai.azure_cloud_fern", "Azure Cloud Fern");
        en.accept("block.penglai.amber_cicada_flower", "Amber Cicada Flower");
        en.accept("block.penglai.frost_silkworm_herb", "Frost Silkworm Herb");
        en.accept("block.penglai.cinnabar_knotweed", "Cinnabar Knotweed");
        en.accept("block.penglai.jade_calamus", "Jade Calamus");
        en.accept("block.penglai.mist_bell_grass", "Mist Bell Grass");
        en.accept("block.penglai.crimson_flame_berry", "Crimson Flame Berry");
        en.accept("block.penglai.frost_jade_lotus", "Frost Jade Lotus");
        en.accept("block.penglai.thunder_purple_bamboo", "Thunder Purple Bamboo");
        en.accept("block.penglai.spirit_devour_vine", "Spirit Devour Vine");
        en.accept("block.penglai.swordleaf_iron_orchid", "Swordleaf Iron Orchid");
        en.accept("block.penglai.emerald_lingzhi", "Emerald Lingzhi");
        en.accept("block.penglai.nine_aperture_ginseng", "Nine-Aperture Ginseng");
        en.accept("block.penglai.starlight_ginkgo", "Starlight Ginkgo");
        en.accept("block.penglai.phoenix_feather_grass", "Phoenix Feather Grass");
        en.accept("block.penglai.lunar_mirror_lotus", "Lunar Mirror Lotus");
        en.accept("block.penglai.dragon_scale_aloe", "Dragon-Scale Aloe");
        en.accept("block.penglai.nether_lantern_fruit", "Nether Lantern Fruit");
        en.accept("block.penglai.azure_wind_orchid", "Azure Wind Orchid");
        en.accept("block.penglai.snow_plume_grass", "Snow-Plume Grass");
        en.accept("block.penglai.sand_gold_cistanche", "Sand-Gold Cistanche");
        en.accept("block.penglai.cave_glow_agaric", "Cave-Glow Agaric");
        en.accept("block.penglai.sakura_spirit_tea", "Sakura Spirit Tea");
        en.accept("block.penglai.tidal_kelp_bud", "Tidal-Chime Bud");
        en.accept("block.penglai.swamp_miasma_reed", "Miasma Purple Reed");
        en.accept("block.penglai.jade_dew_peony", "Jade-Dew White Peony");
        en.accept("block.penglai.wind_chime_bamboo", "Wind-Chime Bamboo");
        en.accept("block.penglai.coral_pearl_seaweed", "Coral-Pearl Seaweed");
        en.accept("block.penglai.sunfire_marigold", "Sunfire Marigold");
        en.accept("block.penglai.turtle_shell_moss", "Spirit-Tortoise Moss");
        en.accept("block.penglai.phantom_fox_tail", "Phantom Fox-Tail");
        en.accept("block.penglai.cloud_sea_snow_lotus", "Cloud-Sea Snow Lotus");
        en.accept("block.penglai.ginkgo_golden_fruit", "Imperial Ginkgo Fruit");
        en.accept("block.penglai.misty_orchid_heart", "Misty-Glen Heart Orchid");
        en.accept("block.penglai.jade_vein_fungus", "Jade-Vein Marrow Fungus");
        en.accept("block.penglai.starfall_astrolabe_grass", "Starfall Astrolabe Herb");
        en.accept("block.penglai.sunken_abyss_lotus", "Sunken-Abyss Dark Lotus");
        en.accept("block.penglai.alchemy_ash_bloom", "Alchemy-Ash Flame Bloom");
        en.accept("block.penglai.scripture_ink_fern", "Scripture Ink-Rhyme Fern");
        en.accept("block.penglai.transcendence_dew_lily", "Transcendence Dew Lily");
        en.accept("block.penglai.bell_chime_grass", "Bell-Chime Soul Herb");
        en.accept("block.penglai.immortal_palace_agarwood", "Palace Agarwood Shoot");
        en.accept("block.penglai.purple_thunder_dendrobium", "Violet-Thunder Dendrobium");
    }
}
