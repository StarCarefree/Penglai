package cn.star.penglai.equipment;

import cn.star.penglai.Penglai;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiEquipmentItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    // 一档：灵器（6 件）
    public static final DeferredItem<SpiritWeaponItem> QINGFENG_SPIRIT_SWORD = ITEMS.register(
            "qingfeng_spirit_sword",
            () -> new SpiritWeaponItem(
                    new Item.Properties().durability(650).rarity(Rarity.UNCOMMON),
                    6.5, 1.65, 0.75, null,
                    "tooltip.penglai.qingfeng_spirit_sword", false, 14, "qingfeng_spirit_sword"
            )
    );
    public static final DeferredItem<SpiritWeaponItem> LIEKONG_HEAVY_AXE = ITEMS.register(
            "liekong_heavy_axe",
            () -> new SpiritWeaponItem(
                    new Item.Properties().durability(700).rarity(Rarity.UNCOMMON),
                    9.0, 0.95, 0.0, null,
                    "tooltip.penglai.liekong_heavy_axe", true, 14, "liekong_heavy_axe"
            )
    );
    public static final DeferredItem<SpiritWeaponItem> LIUYUN_HALBERD = ITEMS.register(
            "liuyun_halberd",
            () -> new SpiritWeaponItem(
                    new Item.Properties().durability(680).rarity(Rarity.UNCOMMON),
                    7.5, 1.30, 1.50, null,
                    "tooltip.penglai.liuyun_halberd", false, 14, "liuyun_halberd"
            )
    );
    public static final DeferredItem<SpiritAccessoryItem> JULING_JADE_PENDANT = ITEMS.register(
            "juling_jade_pendant",
            () -> new SpiritAccessoryItem(
                    new Item.Properties().rarity(Rarity.UNCOMMON),
                    null, "tooltip.penglai.juling_jade_pendant"
            )
    );
    public static final DeferredItem<SpiritAccessoryItem> BIXIE_JADE_TALISMAN = ITEMS.register(
            "bixie_jade_talisman",
            () -> new SpiritAccessoryItem(
                    new Item.Properties().rarity(Rarity.UNCOMMON),
                    null, "tooltip.penglai.bixie_jade_talisman"
            )
    );
    public static final DeferredItem<LingcanRobeItem> LINGCAN_ROBE = ITEMS.register(
            "lingcan_robe",
            () -> new LingcanRobeItem(
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(26)).rarity(Rarity.UNCOMMON)
            )
    );

    // 二档：半仙兵（5 件）
    public static final DeferredItem<SpiritWeaponItem> QIANHE_FEATHER_FAN = ITEMS.register(
            "qianhe_feather_fan",
            () -> new SpiritWeaponItem(
                    new Item.Properties().durability(1850).rarity(Rarity.RARE),
                    8.0, 1.65, 0.25, "qianhe_feather_fan",
                    "tooltip.penglai.qianhe_feather_fan", false, 18, "qianhe_feather_fan"
            )
    );
    public static final DeferredItem<SpiritWeaponItem> HUANGYAN_SPIRIT_SWORD = ITEMS.register(
            "huangyan_spirit_sword",
            () -> new SpiritWeaponItem(
                    new Item.Properties().durability(1900).rarity(Rarity.RARE),
                    8.5, 1.70, 0.25, "huangyan_spirit_sword",
                    "tooltip.penglai.huangyan_spirit_sword", false, 18, "huangyan_spirit_sword"
            )
    );
    public static final DeferredItem<XuanwuShieldItem> XUANWU_ZHENYUE_SHIELD = ITEMS.register(
            "xuanwu_zhenyue_shield",
            () -> new XuanwuShieldItem(new Item.Properties().durability(1200).rarity(Rarity.RARE), "xuanwu_zhenyue_shield")
    );
    public static final DeferredItem<SpiritAccessoryItem> QINGLIAN_PURE_VASE = ITEMS.register(
            "qinglian_pure_vase",
            () -> new SpiritAccessoryItem(
                    new Item.Properties().rarity(Rarity.RARE),
                    "qinglian_pure_vase", "tooltip.penglai.qinglian_pure_vase", "qinglian_pure_vase"
            )
    );
    public static final DeferredItem<LuoxingSpiritBowItem> LUOXING_SPIRIT_BOW = ITEMS.register(
            "luoxing_spirit_bow",
            () -> new LuoxingSpiritBowItem(new Item.Properties().durability(1400).rarity(Rarity.RARE), "luoxing_spirit_bow")
    );

    // 三档：仙兵（4 件，攻击严格锚定 BALANCE_SPEC 10.0~11.0 封顶）
    public static final DeferredItem<SpiritWeaponItem> ZHENLONG_YUANGU_SWORD = ITEMS.register(
            "zhenlong_yuangu_sword",
            () -> new SpiritWeaponItem(
                    new Item.Properties().durability(4096).fireResistant().rarity(Rarity.EPIC),
                    11.0, 1.65, 0.50, "zhenlong_yuangu_sword",
                    "tooltip.penglai.zhenlong_yuangu_sword", false, 22, "zhenlong_yuangu_sword"
            )
    );
    public static final DeferredItem<SpiritWeaponItem> WUSHANG_BIAN_BLADE = ITEMS.register(
            "wushang_bian_blade",
            () -> new SpiritWeaponItem(
                    new Item.Properties().durability(3600).fireResistant().rarity(Rarity.EPIC),
                    10.5, 1.80, 0.25, "wushang_bian_blade",
                    "tooltip.penglai.wushang_bian_blade", false, 22, "wushang_bian_blade"
            )
    );
    public static final DeferredItem<SpiritAccessoryItem> QINGMING_IMMORTAL_BELL = ITEMS.register(
            "qingming_immortal_bell",
            () -> new SpiritAccessoryItem(
                    new Item.Properties().fireResistant().rarity(Rarity.EPIC),
                    "qingming_immortal_bell", "tooltip.penglai.qingming_immortal_bell", "qingming_immortal_bell"
            )
    );
    public static final DeferredItem<SpiritWeaponItem> SHENLIU_BRANCH_STAFF = ITEMS.register(
            "shenliu_branch_staff",
            () -> new SpiritWeaponItem(
                    new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)
                            .component(DataComponents.UNBREAKABLE, new net.minecraft.world.item.component.Unbreakable(true)),
                    10.0, 1.70, 1.00, "shenliu_branch_staff",
                    "tooltip.penglai.shenliu_branch_staff", false, 24, "shenliu_branch_staff"
            )
    );

    // 铸材：器胚、核心与圣药精华（12 件）
    public static final DeferredItem<Item> QIANHE_FAN_EMBRYO = registerMat("qianhe_fan_embryo", Rarity.RARE);
    public static final DeferredItem<Item> HUANGYAN_SWORD_EMBRYO = registerMat("huangyan_sword_embryo", Rarity.RARE);
    public static final DeferredItem<Item> XUANWU_SHIELD_EMBRYO = registerMat("xuanwu_shield_embryo", Rarity.RARE);
    public static final DeferredItem<Item> QINGLIAN_VASE_EMBRYO = registerMat("qinglian_vase_embryo", Rarity.RARE);
    public static final DeferredItem<Item> LUOXING_BOW_EMBRYO = registerMat("luoxing_bow_embryo", Rarity.RARE);
    public static final DeferredItem<Item> QINGMING_BELL_EMBRYO = registerMat("qingming_bell_embryo", Rarity.EPIC);
    public static final DeferredItem<Item> ZHENLONG_CORE = registerMat("zhenlong_core", Rarity.EPIC);
    public static final DeferredItem<Item> WUSHANG_CORE = registerMat("wushang_core", Rarity.EPIC);
    public static final DeferredItem<Item> SHENLIU_CORE = registerMat("shenliu_core", Rarity.EPIC);
    public static final DeferredItem<Item> SAINT_ESSENCE_QILIN = registerMat("saint_essence_qilin", Rarity.EPIC);
    public static final DeferredItem<Item> SAINT_ESSENCE_PUTI = registerMat("saint_essence_puti", Rarity.EPIC);
    public static final DeferredItem<Item> SAINT_ESSENCE_YUTU = registerMat("saint_essence_yutu", Rarity.EPIC);

    private static final List<DeferredItem<? extends Item>> EQUIPMENT_ITEMS = List.of(
            QINGFENG_SPIRIT_SWORD,
            LIEKONG_HEAVY_AXE,
            LIUYUN_HALBERD,
            JULING_JADE_PENDANT,
            BIXIE_JADE_TALISMAN,
            LINGCAN_ROBE,
            QIANHE_FEATHER_FAN,
            HUANGYAN_SPIRIT_SWORD,
            XUANWU_ZHENYUE_SHIELD,
            QINGLIAN_PURE_VASE,
            LUOXING_SPIRIT_BOW,
            ZHENLONG_YUANGU_SWORD,
            WUSHANG_BIAN_BLADE,
            QINGMING_IMMORTAL_BELL,
            SHENLIU_BRANCH_STAFF
    );

    private static final List<DeferredItem<? extends Item>> MATERIAL_ITEMS = List.of(
            QIANHE_FAN_EMBRYO,
            HUANGYAN_SWORD_EMBRYO,
            XUANWU_SHIELD_EMBRYO,
            QINGLIAN_VASE_EMBRYO,
            LUOXING_BOW_EMBRYO,
            QINGMING_BELL_EMBRYO,
            ZHENLONG_CORE,
            WUSHANG_CORE,
            SHENLIU_CORE,
            SAINT_ESSENCE_QILIN,
            SAINT_ESSENCE_PUTI,
            SAINT_ESSENCE_YUTU
    );

    private PenglaiEquipmentItems() {
    }

    private static DeferredItem<Item> registerMat(String name, Rarity rarity) {
        return ITEMS.registerSimpleItem(name, new Item.Properties().rarity(rarity));
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> allEquipmentItems() {
        return EQUIPMENT_ITEMS;
    }

    public static List<DeferredItem<? extends Item>> allMaterialItems() {
        return MATERIAL_ITEMS;
    }

    public static boolean isImprintableWeapon(Item item) {
        return item == QINGFENG_SPIRIT_SWORD.get()
                || item == LIEKONG_HEAVY_AXE.get()
                || item == LIUYUN_HALBERD.get()
                || item == QIANHE_FEATHER_FAN.get()
                || item == HUANGYAN_SPIRIT_SWORD.get()
                || item == XUANWU_ZHENYUE_SHIELD.get()
                || item == LUOXING_SPIRIT_BOW.get()
                || item == ZHENLONG_YUANGU_SWORD.get()
                || item == WUSHANG_BIAN_BLADE.get()
                || item == SHENLIU_BRANCH_STAFF.get();
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("item.penglai.qingfeng_spirit_sword", "青锋灵剑");
        en.accept("item.penglai.qingfeng_spirit_sword", "Qingfeng Spirit Sword");
        zh.accept("item.penglai.liekong_heavy_axe", "裂空重斧");
        en.accept("item.penglai.liekong_heavy_axe", "Liekong Heavy Axe");
        zh.accept("item.penglai.liuyun_halberd", "流云长戟");
        en.accept("item.penglai.liuyun_halberd", "Liuyun Halberd");
        zh.accept("item.penglai.juling_jade_pendant", "聚灵玉佩");
        en.accept("item.penglai.juling_jade_pendant", "Spirit-Gathering Jade Pendant");
        zh.accept("item.penglai.bixie_jade_talisman", "辟邪玉符");
        en.accept("item.penglai.bixie_jade_talisman", "Evil-Warding Jade Talisman");
        zh.accept("item.penglai.lingcan_robe", "灵蚕法衣");
        en.accept("item.penglai.lingcan_robe", "Spirit Silkworm Robe");

        zh.accept("item.penglai.qianhe_feather_fan", "千鹤羽扇");
        en.accept("item.penglai.qianhe_feather_fan", "Thousand-Crane Feather Fan");
        zh.accept("item.penglai.huangyan_spirit_sword", "凰炎灵剑");
        en.accept("item.penglai.huangyan_spirit_sword", "Phoenix Flame Spirit Sword");
        zh.accept("item.penglai.xuanwu_zhenyue_shield", "玄武镇岳盾");
        en.accept("item.penglai.xuanwu_zhenyue_shield", "Xuanwu Mountain-Quelling Shield");
        zh.accept("item.penglai.qinglian_pure_vase", "青莲净瓶");
        en.accept("item.penglai.qinglian_pure_vase", "Green Lotus Pure Vase");
        zh.accept("item.penglai.luoxing_spirit_bow", "落星灵弓");
        en.accept("item.penglai.luoxing_spirit_bow", "Starfall Spirit Bow");

        zh.accept("item.penglai.zhenlong_yuangu_sword", "真龙渊古剑");
        en.accept("item.penglai.zhenlong_yuangu_sword", "True Dragon Abyss Sword");
        zh.accept("item.penglai.wushang_bian_blade", "无殇彼岸刃");
        en.accept("item.penglai.wushang_bian_blade", "Wushang Spider-Lily Blade");
        zh.accept("item.penglai.qingming_immortal_bell", "青冥仙钟");
        en.accept("item.penglai.qingming_immortal_bell", "Qingming Immortal Bell");
        zh.accept("item.penglai.shenliu_branch_staff", "神柳青枝杖");
        en.accept("item.penglai.shenliu_branch_staff", "Divine Willow Branch Staff");

        zh.accept("item.penglai.qianhe_fan_embryo", "千鹤羽扇器胚");
        en.accept("item.penglai.qianhe_fan_embryo", "Qianhe Fan Embryo");
        zh.accept("item.penglai.huangyan_sword_embryo", "凰炎剑胚");
        en.accept("item.penglai.huangyan_sword_embryo", "Huangyan Sword Embryo");
        zh.accept("item.penglai.xuanwu_shield_embryo", "玄武盾胚");
        en.accept("item.penglai.xuanwu_shield_embryo", "Xuanwu Shield Embryo");
        zh.accept("item.penglai.qinglian_vase_embryo", "青莲瓶胚");
        en.accept("item.penglai.qinglian_vase_embryo", "Qinglian Vase Embryo");
        zh.accept("item.penglai.luoxing_bow_embryo", "落星弓胚");
        en.accept("item.penglai.luoxing_bow_embryo", "Luoxing Bow Embryo");
        zh.accept("item.penglai.qingming_bell_embryo", "青冥钟胚");
        en.accept("item.penglai.qingming_bell_embryo", "Qingming Bell Embryo");
        zh.accept("item.penglai.zhenlong_core", "真龙帝剑核心");
        en.accept("item.penglai.zhenlong_core", "True Dragon Core");
        zh.accept("item.penglai.wushang_core", "寂法寒银核");
        en.accept("item.penglai.wushang_core", "Wushang Core");
        zh.accept("item.penglai.shenliu_core", "太初柳神核");
        en.accept("item.penglai.shenliu_core", "Divine Willow Core");
        zh.accept("item.penglai.saint_essence_qilin", "麒麟圣药精华");
        en.accept("item.penglai.saint_essence_qilin", "Qilin Saint Essence");
        zh.accept("item.penglai.saint_essence_puti", "菩提圣药精华");
        en.accept("item.penglai.saint_essence_puti", "Puti Saint Essence");
        zh.accept("item.penglai.saint_essence_yutu", "玉兔圣药精华");
        en.accept("item.penglai.saint_essence_yutu", "Yutu Saint Essence");

        zh.accept("tooltip.penglai.qingfeng_spirit_sword", "灵器 · 斩蓬莱生灵+15%，命中微加速");
        en.accept("tooltip.penglai.qingfeng_spirit_sword", "Spirit · +15% vs Penglai mobs, brief Speed");
        zh.accept("tooltip.penglai.qingfeng_spirit_sword.shift", "对蓬莱灵/仙药伤害+15%，命中获短暂迅捷");
        en.accept("tooltip.penglai.qingfeng_spirit_sword.shift", "+15% dmg to Penglai creatures; grants brief Speed on hit.");

        zh.accept("tooltip.penglai.liekong_heavy_axe", "灵器 · 重劈必破盾，乱古斧伤+12%");
        en.accept("tooltip.penglai.liekong_heavy_axe", "Spirit · Breaks shields; +12% Luangu Axe");
        zh.accept("tooltip.penglai.liekong_heavy_axe.shift", "攻击必定破盾；承载《乱古一斧》伤害+12%");
        en.accept("tooltip.penglai.liekong_heavy_axe.shift", "100% shield disable; +12% dmg when imprinted with Luangu Axe.");

        zh.accept("tooltip.penglai.liuyun_halberd", "灵器 · 距+1.5，穿甲15%");
        en.accept("tooltip.penglai.liuyun_halberd", "Spirit · +1.5 Reach, 15% armor pierce");
        zh.accept("tooltip.penglai.liuyun_halberd.shift", "攻击距离+1.5，无视15%护甲；《流云刺》冷却-15%");
        en.accept("tooltip.penglai.liuyun_halberd.shift", "+1.5 reach, ignores 15% armor; -15% Liuyun Thrust CD.");

        zh.accept("tooltip.penglai.juling_jade_pendant", "灵器饰品 · 吐纳与灵石修为+25%");
        en.accept("tooltip.penglai.juling_jade_pendant", "Relic · +25% passive & stone Qi gain");
        zh.accept("tooltip.penglai.juling_jade_pendant.shift", "置于副手或快捷栏生效：被动吐纳与吸纳灵石修为+25%");
        en.accept("tooltip.penglai.juling_jade_pendant.shift", "Active in offhand/hotbar: +25% passive Qi & Spirit Stone Exp.");

        zh.accept("tooltip.penglai.bixie_jade_talisman", "灵器饰品 · 毒凋减半，活炼伤-20%");
        en.accept("tooltip.penglai.bixie_jade_talisman", "Relic · -50% Poison/Wither, -20% cage burn");
        zh.accept("tooltip.penglai.bixie_jade_talisman.shift", "置于副手或快捷栏生效：中毒/凋零时长减半，活炼灼烧-20%");
        en.accept("tooltip.penglai.bixie_jade_talisman.shift", "Active in offhand/hotbar: halves Poison/Wither & -20% refining burn.");

        zh.accept("tooltip.penglai.lingcan_robe", "灵器法衣 · 全术法冷却-10%，移速+8%");
        en.accept("tooltip.penglai.lingcan_robe", "Robe · -10% all Art CD, +8% move speed");
        zh.accept("tooltip.penglai.lingcan_robe.shift", "穿戴生效：全部术法与武器神通冷却-10%，移动速度+8%");
        en.accept("tooltip.penglai.lingcan_robe.shift", "Worn: -10% Art & Weapon-Art cooldowns, +8% movement speed.");

        zh.accept("tooltip.penglai.qianhe_feather_fan", "半仙兵 · 风水术+15%｜技：霜翎风波");
        en.accept("tooltip.penglai.qianhe_feather_fan", "Half-Immortal · +15% Wind/Water｜Frost Gale");
        zh.accept("tooltip.penglai.qianhe_feather_fan.shift", "风/水术法伤害+15%｜Shift+右键：霜翎风波 (冷却10s)");
        en.accept("tooltip.penglai.qianhe_feather_fan.shift", "+15% Wind/Water art dmg｜Shift+RC: Frost Gale wave (10s CD).");

        zh.accept("tooltip.penglai.huangyan_spirit_sword", "半仙兵 · 火术+15%｜技：凰炎弧斩");
        en.accept("tooltip.penglai.huangyan_spirit_sword", "Half-Immortal · +15% Fire & blast｜Flame Arc");
        zh.accept("tooltip.penglai.huangyan_spirit_sword.shift", "火术伤害+15%，三击爆燃｜Shift+右键：凰炎弧斩 (冷却10s)");
        en.accept("tooltip.penglai.huangyan_spirit_sword.shift", "+15% Fire art dmg, 3-hit blast｜Shift+RC: Flame Arc (10s CD).");

        zh.accept("tooltip.penglai.xuanwu_zhenyue_shield", "半仙兵 · 副手+2甲韧，举盾完美弹反");
        en.accept("tooltip.penglai.xuanwu_zhenyue_shield", "Half-Immortal · +2 Armor/Tough & Perfect Parry");
        zh.accept("tooltip.penglai.xuanwu_zhenyue_shield.shift", "副手+2护甲/+2韧性；举盾0.4s内受击弹反40%伤并回10%血");
        en.accept("tooltip.penglai.xuanwu_zhenyue_shield.shift", "Offhand +2 Armor/Tough; 0.4s parry reflects 40% dmg & heals 10%.");
        zh.accept("tooltip.penglai.xuanwu_zhenyue_shield.parry", "0.4s 内完美格挡：弹反 40% 伤害并回复 10% 生命");
        en.accept("tooltip.penglai.xuanwu_zhenyue_shield.parry", "0.4s Perfect Parry: reflect 40% dmg & heal 10% HP");

        zh.accept("tooltip.penglai.qinglian_pure_vase", "半仙兵法宝 · 自净负面，右键回30%血");
        en.accept("tooltip.penglai.qinglian_pure_vase", "Relic · Auto-cleanse; RC heals 30% HP");
        zh.accept("tooltip.penglai.qinglian_pure_vase.shift", "副手/快捷栏每6s净1项负面；手持右键甘露回30%血 (25s)");
        en.accept("tooltip.penglai.qinglian_pure_vase.shift", "Hotbar/offhand cleanses 1 debuff/6s; RC restores 30% HP (25s CD).");

        zh.accept("tooltip.penglai.luoxing_spirit_bow", "半仙兵 · 免箭凝星矢，满蓄落星柱");
        en.accept("tooltip.penglai.luoxing_spirit_bow", "Half-Immortal · Arrowless starlight pillar bow");
        zh.accept("tooltip.penglai.luoxing_spirit_bow.shift", "无需箭矢，满蓄唤星柱轰击｜Shift+右键：神通或三矢星雨 (8s)");
        en.accept("tooltip.penglai.luoxing_spirit_bow.shift", "No arrows needed; full draw calls star pillar｜Shift+RC: Star Volley (8s).");

        zh.accept("tooltip.penglai.zhenlong_yuangu_sword", "仙兵 · 破寂法，神通+25%｜技：龙渊域");
        en.accept("tooltip.penglai.zhenlong_yuangu_sword", "Immortal · Pierces ward, +25% Art｜Dragon Domain");
        zh.accept("tooltip.penglai.zhenlong_yuangu_sword.shift", "无视寂法体，神通伤+25%，三击剑气｜Shift+右键：龙渊金鳞域 (18s)");
        en.accept("tooltip.penglai.zhenlong_yuangu_sword.shift", "Pierces Wushang ward, +25% Art dmg, 3-hit wave｜Shift+RC: Domain (18s).");

        zh.accept("tooltip.penglai.wushang_bian_blade", "仙兵 · 破灵核双倍，命中回血｜技：瞬斩");
        en.accept("tooltip.penglai.wushang_bian_blade", "Immortal · 2x vs cores, hit-heal｜Bian Dash");
        zh.accept("tooltip.penglai.wushang_bian_blade.shift", "对活炼灵核2×伤害，命中回血｜Shift+右键：彼岸瞬斩 (12s)");
        en.accept("tooltip.penglai.wushang_bian_blade.shift", "2x dmg to refining cores, heals on hit｜Shift+RC: Bian Dash (12s).");

        zh.accept("tooltip.penglai.qingming_immortal_bell", "仙兵法宝 · 减伤12%缩冷却｜右键抗劫盾");
        en.accept("tooltip.penglai.qingming_immortal_bell", "Immortal Relic · 12% DR, -15% CD｜RC Bell Ward");
        zh.accept("tooltip.penglai.qingming_immortal_bell.shift", "副手/快捷栏常驻减伤12%、冷却-15%｜右键：镇魂盾抗劫雷35% (30s)");
        en.accept("tooltip.penglai.qingming_immortal_bell.shift", "Passive 12% DR & -15% CD｜RC: Soul Bell blocks 35% tribulation (30s).");

        zh.accept("tooltip.penglai.shenliu_branch_staff", "仙兵 · 永固，术法+25%增疗｜技：垂碧幕");
        en.accept("tooltip.penglai.shenliu_branch_staff", "Immortal · Unbreakable, +25% Art/Heal｜Curtain");
        zh.accept("tooltip.penglai.shenliu_branch_staff.shift", "永不损坏，术法+25%、治疗+30%｜Shift+右键：垂碧生机幕 (22s)");
        en.accept("tooltip.penglai.shenliu_branch_staff.shift", "Unbreakable, +25% Art & +30% Heal｜Shift+RC: Verdant Curtain (22s).");

        zh.accept("tooltip.penglai.equip.accessory_slot", "置入副手或快捷栏 1~9 即生效");
        en.accept("tooltip.penglai.equip.accessory_slot", "Active in offhand or hotbar slots 1-9");
        zh.accept("tooltip.penglai.equip.imprint_hint", "右键优先释放烙印神通，Shift+右键触发兵器技");
        en.accept("tooltip.penglai.equip.imprint_hint", "RC casts imprinted art; Shift+RC always triggers weapon skill");
        zh.accept("tooltip.penglai.equip.imprint_simple", "可烙印四极武器神通（右键触发）");
        en.accept("tooltip.penglai.equip.imprint_simple", "Supports Siji Weapon Art imprint (Right-Click)");
        zh.accept("tooltip.penglai.equip.imprinted_art", "已烙印：%s");
        en.accept("tooltip.penglai.equip.imprinted_art", "Imprinted: %s");
        zh.accept("tooltip.penglai.equip.imprinted_generic", "已烙印四极神通");
        en.accept("tooltip.penglai.equip.imprinted_generic", "Imprinted with a Siji Weapon Art");

        zh.accept("notice.penglai.equip.qianhe_gale", "千鹤羽扇 · 霜翎风波");
        en.accept("notice.penglai.equip.qianhe_gale", "Feather Fan · Frost Gale");
        zh.accept("notice.penglai.equip.huangyan_arc", "凰炎灵剑 · 凰炎弧斩");
        en.accept("notice.penglai.equip.huangyan_arc", "Huangyan Sword · Flame Arc");
        zh.accept("notice.penglai.equip.qinglian_dew", "青莲净瓶 · 甘露回春");
        en.accept("notice.penglai.equip.qinglian_dew", "Pure Vase · Lotus Dew");
        zh.accept("notice.penglai.equip.luoxing_volley", "落星灵弓 · 星雨连珠");
        en.accept("notice.penglai.equip.luoxing_volley", "Starfall Bow · Star Volley");
        zh.accept("notice.penglai.equip.zhenlong_domain", "真龙渊古剑 · 龙渊金鳞域");
        en.accept("notice.penglai.equip.zhenlong_domain", "Dragon Sword · Golden Scale Domain");
        zh.accept("notice.penglai.equip.wushang_dash", "无殇彼岸刃 · 彼岸瞬斩");
        en.accept("notice.penglai.equip.wushang_dash", "Wushang Blade · Bian Dash");
        zh.accept("notice.penglai.equip.qingming_bell", "青冥仙钟 · 镇魂钟鸣");
        en.accept("notice.penglai.equip.qingming_bell", "Immortal Bell · Soul-Quelling Toll");
        zh.accept("notice.penglai.equip.shenliu_curtain", "神柳青枝杖 · 垂碧生机幕");
        en.accept("notice.penglai.equip.shenliu_curtain", "Willow Staff · Verdant Curtain");
    }
}
