package cn.star.penglai.farm;

import cn.star.penglai.Penglai;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

public final class PenglaiFarmItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    // 13 incomplete spirit herbs
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_CRIMSON_FLAME_BERRY = register("incomplete_crimson_flame_berry", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_FROST_JADE_LOTUS = register("incomplete_frost_jade_lotus", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_THUNDER_PURPLE_BAMBOO = register("incomplete_thunder_purple_bamboo", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_SPIRIT_DEVOUR_VINE = register("incomplete_spirit_devour_vine", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_SWORDLEAF_IRON_ORCHID = register("incomplete_swordleaf_iron_orchid", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_EMERALD_LINGZHI = register("incomplete_emerald_lingzhi", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_NINE_APERTURE_GINSENG = register("incomplete_nine_aperture_ginseng", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_STARLIGHT_GINKGO = register("incomplete_starlight_ginkgo", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_PHOENIX_FEATHER_GRASS = register("incomplete_phoenix_feather_grass", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_LUNAR_MIRROR_LOTUS = register("incomplete_lunar_mirror_lotus", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_DRAGON_SCALE_ALOE = register("incomplete_dragon_scale_aloe", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_NETHER_LANTERN_FRUIT = register("incomplete_nether_lantern_fruit", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_AZURE_WIND_ORCHID = register("incomplete_azure_wind_orchid", HerbTier.SPIRIT_INCOMPLETE, Rarity.UNCOMMON);

    // 7 incomplete immortal herbs
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_GINSENG_HERB = register("incomplete_ginseng_herb", HerbTier.IMMORTAL_MINOR_INCOMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_QINGLIAN_HERB = register("incomplete_qinglian_herb", HerbTier.IMMORTAL_MINOR_INCOMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_XUANWU_HERB = register("incomplete_xuanwu_herb", HerbTier.IMMORTAL_MAJOR_INCOMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_PANTAO_HERB = register("incomplete_pantao_herb", HerbTier.IMMORTAL_MAJOR_INCOMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_WUDAO_HERB = register("incomplete_wudao_herb", HerbTier.IMMORTAL_SUPREME_INCOMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_QIANHE_HERB = register("incomplete_qianhe_herb", HerbTier.IMMORTAL_SUPREME_INCOMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_SHENHUANG_HERB = register("incomplete_shenhuang_herb", HerbTier.IMMORTAL_SUPREME_INCOMPLETE, Rarity.RARE);

    // 6 incomplete saint herbs
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_ZHENLONG_HERB = register("incomplete_zhenlong_herb", HerbTier.SAINT_2_INCOMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_SHENLIU_HERB = register("incomplete_shenliu_herb", HerbTier.SAINT_2_INCOMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_WUSHANG_HERB = register("incomplete_wushang_herb", HerbTier.SAINT_1_INCOMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_QILIN_HERB = register("incomplete_qilin_herb", HerbTier.SAINT_1_INCOMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_PUTI_HERB = register("incomplete_puti_herb", HerbTier.SAINT_1_INCOMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> INCOMPLETE_YUTU_HERB = register("incomplete_yutu_herb", HerbTier.SAINT_1_INCOMPLETE, Rarity.EPIC);

    // 7 complete immortal herbs
    public static final DeferredItem<PlantableHerbItem> IMMORTAL_GINSENG_HERB = registerComplete("immortal_ginseng_herb", HerbTier.IMMORTAL_MINOR_COMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> IMMORTAL_QINGLIAN_HERB = registerComplete("immortal_qinglian_herb", HerbTier.IMMORTAL_MINOR_COMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> IMMORTAL_XUANWU_HERB = registerComplete("immortal_xuanwu_herb", HerbTier.IMMORTAL_MAJOR_COMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> IMMORTAL_PANTAO_HERB = registerComplete("immortal_pantao_herb", HerbTier.IMMORTAL_MAJOR_COMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> IMMORTAL_WUDAO_HERB = registerComplete("immortal_wudao_herb", HerbTier.IMMORTAL_SUPREME_COMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> IMMORTAL_QIANHE_HERB = registerComplete("immortal_qianhe_herb", HerbTier.IMMORTAL_SUPREME_COMPLETE, Rarity.RARE);
    public static final DeferredItem<PlantableHerbItem> IMMORTAL_SHENHUANG_HERB = registerComplete("immortal_shenhuang_herb", HerbTier.IMMORTAL_SUPREME_COMPLETE, Rarity.RARE);

    // 6 complete saint herbs
    public static final DeferredItem<PlantableHerbItem> SAINT_ZHENLONG_HERB = registerComplete("saint_zhenlong_herb", HerbTier.SAINT_2_COMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> SAINT_SHENLIU_HERB = registerComplete("saint_shenliu_herb", HerbTier.SAINT_2_COMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> SAINT_WUSHANG_HERB = registerComplete("saint_wushang_herb", HerbTier.SAINT_1_COMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> SAINT_QILIN_HERB = registerComplete("saint_qilin_herb", HerbTier.SAINT_1_COMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> SAINT_PUTI_HERB = registerComplete("saint_puti_herb", HerbTier.SAINT_1_COMPLETE, Rarity.EPIC);
    public static final DeferredItem<PlantableHerbItem> SAINT_YUTU_HERB = registerComplete("saint_yutu_herb", HerbTier.SAINT_1_COMPLETE, Rarity.EPIC);

    private static final List<DeferredItem<? extends Item>> INCOMPLETE_SPIRIT = List.of(
            INCOMPLETE_CRIMSON_FLAME_BERRY, INCOMPLETE_FROST_JADE_LOTUS, INCOMPLETE_THUNDER_PURPLE_BAMBOO,
            INCOMPLETE_SPIRIT_DEVOUR_VINE, INCOMPLETE_SWORDLEAF_IRON_ORCHID, INCOMPLETE_EMERALD_LINGZHI,
            INCOMPLETE_NINE_APERTURE_GINSENG, INCOMPLETE_STARLIGHT_GINKGO, INCOMPLETE_PHOENIX_FEATHER_GRASS,
            INCOMPLETE_LUNAR_MIRROR_LOTUS, INCOMPLETE_DRAGON_SCALE_ALOE, INCOMPLETE_NETHER_LANTERN_FRUIT,
            INCOMPLETE_AZURE_WIND_ORCHID
    );

    private static final List<DeferredItem<? extends Item>> INCOMPLETE_IMMORTAL = List.of(
            INCOMPLETE_GINSENG_HERB, INCOMPLETE_QINGLIAN_HERB, INCOMPLETE_XUANWU_HERB,
            INCOMPLETE_PANTAO_HERB, INCOMPLETE_WUDAO_HERB, INCOMPLETE_QIANHE_HERB,
            INCOMPLETE_SHENHUANG_HERB
    );

    private static final List<DeferredItem<? extends Item>> INCOMPLETE_SAINT = List.of(
            INCOMPLETE_ZHENLONG_HERB, INCOMPLETE_SHENLIU_HERB, INCOMPLETE_WUSHANG_HERB,
            INCOMPLETE_QILIN_HERB, INCOMPLETE_PUTI_HERB, INCOMPLETE_YUTU_HERB
    );

    private static final List<DeferredItem<? extends Item>> COMPLETE_IMMORTAL = List.of(
            IMMORTAL_GINSENG_HERB, IMMORTAL_QINGLIAN_HERB, IMMORTAL_XUANWU_HERB,
            IMMORTAL_PANTAO_HERB, IMMORTAL_WUDAO_HERB, IMMORTAL_QIANHE_HERB,
            IMMORTAL_SHENHUANG_HERB
    );

    private static final List<DeferredItem<? extends Item>> COMPLETE_SAINT = List.of(
            SAINT_ZHENLONG_HERB, SAINT_SHENLIU_HERB, SAINT_WUSHANG_HERB,
            SAINT_QILIN_HERB, SAINT_PUTI_HERB, SAINT_YUTU_HERB
    );

    private static final List<DeferredItem<? extends Item>> ALL_ITEMS = List.of(
            INCOMPLETE_CRIMSON_FLAME_BERRY, INCOMPLETE_FROST_JADE_LOTUS, INCOMPLETE_THUNDER_PURPLE_BAMBOO,
            INCOMPLETE_SPIRIT_DEVOUR_VINE, INCOMPLETE_SWORDLEAF_IRON_ORCHID, INCOMPLETE_EMERALD_LINGZHI,
            INCOMPLETE_NINE_APERTURE_GINSENG, INCOMPLETE_STARLIGHT_GINKGO, INCOMPLETE_PHOENIX_FEATHER_GRASS,
            INCOMPLETE_LUNAR_MIRROR_LOTUS, INCOMPLETE_DRAGON_SCALE_ALOE, INCOMPLETE_NETHER_LANTERN_FRUIT,
            INCOMPLETE_AZURE_WIND_ORCHID,
            INCOMPLETE_GINSENG_HERB, INCOMPLETE_QINGLIAN_HERB, INCOMPLETE_XUANWU_HERB,
            INCOMPLETE_PANTAO_HERB, INCOMPLETE_WUDAO_HERB, INCOMPLETE_QIANHE_HERB,
            INCOMPLETE_SHENHUANG_HERB,
            INCOMPLETE_ZHENLONG_HERB, INCOMPLETE_SHENLIU_HERB, INCOMPLETE_WUSHANG_HERB,
            INCOMPLETE_QILIN_HERB, INCOMPLETE_PUTI_HERB, INCOMPLETE_YUTU_HERB,
            IMMORTAL_GINSENG_HERB, IMMORTAL_QINGLIAN_HERB, IMMORTAL_XUANWU_HERB,
            IMMORTAL_PANTAO_HERB, IMMORTAL_WUDAO_HERB, IMMORTAL_QIANHE_HERB,
            IMMORTAL_SHENHUANG_HERB,
            SAINT_ZHENLONG_HERB, SAINT_SHENLIU_HERB, SAINT_WUSHANG_HERB,
            SAINT_QILIN_HERB, SAINT_PUTI_HERB, SAINT_YUTU_HERB
    );

    private static final Map<String, String> HARVEST_MAP = new HashMap<>();

    static {
        HARVEST_MAP.put("incomplete_crimson_flame_berry", "crimson_flame_berry");
        HARVEST_MAP.put("incomplete_frost_jade_lotus", "frost_jade_lotus");
        HARVEST_MAP.put("incomplete_thunder_purple_bamboo", "thunder_purple_bamboo");
        HARVEST_MAP.put("incomplete_spirit_devour_vine", "spirit_devour_vine");
        HARVEST_MAP.put("incomplete_swordleaf_iron_orchid", "swordleaf_iron_orchid");
        HARVEST_MAP.put("incomplete_emerald_lingzhi", "emerald_lingzhi");
        HARVEST_MAP.put("incomplete_nine_aperture_ginseng", "nine_aperture_ginseng");
        HARVEST_MAP.put("incomplete_starlight_ginkgo", "starlight_ginkgo");
        HARVEST_MAP.put("incomplete_phoenix_feather_grass", "phoenix_feather_grass");
        HARVEST_MAP.put("incomplete_lunar_mirror_lotus", "lunar_mirror_lotus");
        HARVEST_MAP.put("incomplete_dragon_scale_aloe", "dragon_scale_aloe");
        HARVEST_MAP.put("incomplete_nether_lantern_fruit", "nether_lantern_fruit");
        HARVEST_MAP.put("incomplete_azure_wind_orchid", "azure_wind_orchid");

        HARVEST_MAP.put("incomplete_ginseng_herb", "immortal_ginseng_herb");
        HARVEST_MAP.put("incomplete_qinglian_herb", "immortal_qinglian_herb");
        HARVEST_MAP.put("incomplete_xuanwu_herb", "immortal_xuanwu_herb");
        HARVEST_MAP.put("incomplete_pantao_herb", "immortal_pantao_herb");
        HARVEST_MAP.put("incomplete_wudao_herb", "immortal_wudao_herb");
        HARVEST_MAP.put("incomplete_qianhe_herb", "immortal_qianhe_herb");
        HARVEST_MAP.put("incomplete_shenhuang_herb", "immortal_shenhuang_herb");

        HARVEST_MAP.put("incomplete_zhenlong_herb", "saint_zhenlong_herb");
        HARVEST_MAP.put("incomplete_shenliu_herb", "saint_shenliu_herb");
        HARVEST_MAP.put("incomplete_wushang_herb", "saint_wushang_herb");
        HARVEST_MAP.put("incomplete_qilin_herb", "saint_qilin_herb");
        HARVEST_MAP.put("incomplete_puti_herb", "saint_puti_herb");
        HARVEST_MAP.put("incomplete_yutu_herb", "saint_yutu_herb");
    }

    private PenglaiFarmItems() {
    }

    private static DeferredItem<PlantableHerbItem> register(String name, HerbTier tier, Rarity rarity) {
        return ITEMS.register(name, () -> new PlantableHerbItem(tier, true, new Item.Properties().rarity(rarity)));
    }

    private static DeferredItem<PlantableHerbItem> registerComplete(String name, HerbTier tier, Rarity rarity) {
        return ITEMS.register(name, () -> new PlantableHerbItem(tier, false, new Item.Properties().rarity(rarity)));
    }

    public static ItemStack createHarvestStack(ResourceLocation plantedItemId) {
        String path = plantedItemId.getPath();
        String targetPath = HARVEST_MAP.get(path);
        if (targetPath != null) {
            Optional<Item> target = BuiltInRegistries.ITEM.getOptional(Penglai.id(targetPath));
            return target.map(ItemStack::new).orElse(ItemStack.EMPTY);
        }
        Optional<Item> self = BuiltInRegistries.ITEM.getOptional(plantedItemId);
        return self.map(item -> {
            int count = (item instanceof PlantableHerbItem phi && !phi.isPlantable()) ? 1 : 2;
            return new ItemStack(item, count);
        }).orElse(ItemStack.EMPTY);
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> allItems() {
        return ALL_ITEMS;
    }

    public static List<DeferredItem<? extends Item>> incompleteSpiritItems() {
        return INCOMPLETE_SPIRIT;
    }

    public static List<DeferredItem<? extends Item>> incompleteImmortalItems() {
        return INCOMPLETE_IMMORTAL;
    }

    public static List<DeferredItem<? extends Item>> incompleteSaintItems() {
        return INCOMPLETE_SAINT;
    }

    public static List<DeferredItem<? extends Item>> completeImmortalItems() {
        return COMPLETE_IMMORTAL;
    }

    public static List<DeferredItem<? extends Item>> completeSaintItems() {
        return COMPLETE_SAINT;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        add(zh, en, "incomplete_crimson_flame_berry", "不完整赤焰朱果", "Incomplete Crimson Flame Berry");
        add(zh, en, "incomplete_frost_jade_lotus", "不完整玄冰碧莲", "Incomplete Frost Jade Lotus");
        add(zh, en, "incomplete_thunder_purple_bamboo", "不完整雷鸣紫竹", "Incomplete Thunder Purple Bamboo");
        add(zh, en, "incomplete_spirit_devour_vine", "不完整噬灵鬼藤", "Incomplete Spirit Devour Vine");
        add(zh, en, "incomplete_swordleaf_iron_orchid", "不完整剑叶铁兰", "Incomplete Swordleaf Iron Orchid");
        add(zh, en, "incomplete_emerald_lingzhi", "不完整碧玉灵芝", "Incomplete Emerald Lingzhi");
        add(zh, en, "incomplete_nine_aperture_ginseng", "不完整九窍血参", "Incomplete Nine-Aperture Ginseng");
        add(zh, en, "incomplete_starlight_ginkgo", "不完整星辉银杏", "Incomplete Starlight Ginkgo");
        add(zh, en, "incomplete_phoenix_feather_grass", "不完整凤羽灵草", "Incomplete Phoenix Feather Grass");
        add(zh, en, "incomplete_lunar_mirror_lotus", "不完整素月镜莲", "Incomplete Lunar Mirror Lotus");
        add(zh, en, "incomplete_dragon_scale_aloe", "不完整龙鳞灵荟", "Incomplete Dragon Scale Aloe");
        add(zh, en, "incomplete_nether_lantern_fruit", "不完整幽冥鬼灯果", "Incomplete Nether Lantern Fruit");
        add(zh, en, "incomplete_azure_wind_orchid", "不完整青霄风铃兰", "Incomplete Azure Wind Orchid");

        add(zh, en, "incomplete_ginseng_herb", "不完整九转参仙药", "Incomplete Ginseng Immortal Herb");
        add(zh, en, "incomplete_qinglian_herb", "不完整青莲仙药", "Incomplete Qinglian Immortal Herb");
        add(zh, en, "incomplete_xuanwu_herb", "不完整玄武仙药", "Incomplete Xuanwu Immortal Herb");
        add(zh, en, "incomplete_pantao_herb", "不完整蟠桃仙药", "Incomplete Pantao Immortal Herb");
        add(zh, en, "incomplete_wudao_herb", "不完整悟道古树仙药", "Incomplete Wudao Immortal Herb");
        add(zh, en, "incomplete_qianhe_herb", "不完整千鹤仙药", "Incomplete Qianhe Immortal Herb");
        add(zh, en, "incomplete_shenhuang_herb", "不完整神凰仙药", "Incomplete Shenhuang Immortal Herb");

        add(zh, en, "incomplete_zhenlong_herb", "不完整真龙圣药", "Incomplete Zhenlong Saint Herb");
        add(zh, en, "incomplete_shenliu_herb", "不完整神柳圣药", "Incomplete Shenliu Saint Herb");
        add(zh, en, "incomplete_wushang_herb", "不完整无殇圣药", "Incomplete Wushang Saint Herb");
        add(zh, en, "incomplete_qilin_herb", "不完整麒麟圣药", "Incomplete Qilin Saint Herb");
        add(zh, en, "incomplete_puti_herb", "不完整菩提圣药", "Incomplete Puti Saint Herb");
        add(zh, en, "incomplete_yutu_herb", "不完整玉兔圣药", "Incomplete Yutu Saint Herb");

        add(zh, en, "immortal_ginseng_herb", "九转参仙药", "Immortal Ginseng Herb");
        add(zh, en, "immortal_qinglian_herb", "青莲仙药", "Immortal Qinglian Herb");
        add(zh, en, "immortal_xuanwu_herb", "玄武仙药", "Immortal Xuanwu Herb");
        add(zh, en, "immortal_pantao_herb", "蟠桃仙药", "Immortal Pantao Herb");
        add(zh, en, "immortal_wudao_herb", "悟道古树仙药", "Immortal Wudao Herb");
        add(zh, en, "immortal_qianhe_herb", "千鹤仙药", "Immortal Qianhe Herb");
        add(zh, en, "immortal_shenhuang_herb", "神凰仙药", "Immortal Shenhuang Herb");

        add(zh, en, "saint_zhenlong_herb", "真龙圣药", "Saint Zhenlong Herb");
        add(zh, en, "saint_shenliu_herb", "神柳圣药", "Saint Shenliu Herb");
        add(zh, en, "saint_wushang_herb", "无殇圣药", "Saint Wushang Herb");
        add(zh, en, "saint_qilin_herb", "麒麟圣药", "Saint Qilin Herb");
        add(zh, en, "saint_puti_herb", "菩提圣药", "Saint Puti Herb");
        add(zh, en, "saint_yutu_herb", "玉兔圣药", "Saint Yutu Herb");

        zh.accept("tooltip.penglai.herb.incomplete", "不完整药材（可炼化 / 入丹 / 种入药田复生）");
        en.accept("tooltip.penglai.herb.incomplete", "Incomplete Herb (Refine / Alchemy / Replant)");
        zh.accept("tooltip.penglai.herb.tier.immortal", "完整仙药");
        en.accept("tooltip.penglai.herb.tier.immortal", "Immortal Herb");
        zh.accept("tooltip.penglai.herb.tier.saint", "无上圣药");
        en.accept("tooltip.penglai.herb.tier.saint", "Saint Herb");
        zh.accept("tooltip.penglai.herb.line.incomplete", "残损药株 · 炼化 +%s 修为");
        en.accept("tooltip.penglai.herb.line.incomplete", "Incomplete Herb · Refine +%s Exp");
        zh.accept("tooltip.penglai.herb.line.immortal", "完整仙药 · 炼化 +%s 修为");
        en.accept("tooltip.penglai.herb.line.immortal", "Immortal Herb · Refine +%s Exp");
        zh.accept("tooltip.penglai.herb.line.saint", "无上圣药 · 炼化 +%s 修为");
        en.accept("tooltip.penglai.herb.line.saint", "Saint Herb · Refine +%s Exp");
        zh.accept("tooltip.penglai.herb.detail.incomplete", "种入药田灵壤可复生为完整药株，亦可直接入丹或炼化");
        en.accept("tooltip.penglai.herb.detail.incomplete", "Grow on Spirit Farmland to revive, or use in alchemy/refining.");
        zh.accept("tooltip.penglai.herb.detail.immortal", "天地化形大药；用于炼制破厄/仙丹或长按吸纳海量修为");
        en.accept("tooltip.penglai.herb.detail.immortal", "Use for high-tier pills or hold RC to absorb vast Exp.");
        zh.accept("tooltip.penglai.herb.detail.saint", "蓬莱绝巅圣物；用于终局渡劫仙丹或长按吸纳圣道修为");
        en.accept("tooltip.penglai.herb.detail.saint", "Endgame sacred herb for tribulation pills or massive Exp.");
        zh.accept("tooltip.penglai.herb.plantable", "右键种植于灵苔土或药田灵壤");
        en.accept("tooltip.penglai.herb.plantable", "Right-click Spirit Moss Soil or Spirit Farmland to plant");
    }

    private static void add(BiConsumer<String, String> zh, BiConsumer<String, String> en,
                            String id, String zhName, String enName) {
        zh.accept("item.penglai." + id, zhName);
        en.accept("item.penglai." + id, enName);
    }
}
