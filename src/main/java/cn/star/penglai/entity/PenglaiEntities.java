package cn.star.penglai.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.combat.refining.PenglaiRefiningEntities;
import cn.star.penglai.entity.immortal.ImmortalHerbMobEntity;
import cn.star.penglai.entity.immortal.QianheBossEntity;
import cn.star.penglai.entity.immortal.ShenhuangBossEntity;
import cn.star.penglai.entity.saint.PutiBossEntity;
import cn.star.penglai.entity.saint.QilinBossEntity;
import cn.star.penglai.entity.saint.ShenliuBossEntity;
import cn.star.penglai.entity.saint.WillowHeartEntity;
import cn.star.penglai.entity.saint.WushangBossEntity;
import cn.star.penglai.entity.saint.YutuBossEntity;
import cn.star.penglai.entity.saint.ZhenlongBossEntity;
import cn.star.penglai.entity.saint.ZhenlongYouthEntity;
import cn.star.penglai.entity.spirit.SpiritHerbMobEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;

public final class PenglaiEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Penglai.MODID);

    public static final Map<SpiritHerbMobEntity.Species, DeferredHolder<EntityType<?>, EntityType<SpiritHerbMobEntity>>> SPIRIT_HERBS =
            new EnumMap<>(SpiritHerbMobEntity.Species.class);

    public static final Map<ImmortalHerbMobEntity.Lineage, DeferredHolder<EntityType<?>, EntityType<ImmortalHerbMobEntity>>> IMMORTAL_HERBS =
            new EnumMap<>(ImmortalHerbMobEntity.Lineage.class);

    static {
        for (SpiritHerbMobEntity.Species species : SpiritHerbMobEntity.Species.values()) {
            String id = species.entityId();
            SPIRIT_HERBS.put(species, ENTITIES.register(id, () ->
                    EntityType.Builder.<SpiritHerbMobEntity>of((type, level) -> new SpiritHerbMobEntity(type, level, species), MobCategory.MONSTER)
                            .sized(0.95F, 1.05F)
                            .clientTrackingRange(10)
                            .build(Penglai.id(id).toString())));
        }
        for (ImmortalHerbMobEntity.Lineage lineage : ImmortalHerbMobEntity.Lineage.values()) {
            String id = lineage.entityId;
            IMMORTAL_HERBS.put(lineage, ENTITIES.register(id, () ->
                    EntityType.Builder.<ImmortalHerbMobEntity>of((type, level) -> new ImmortalHerbMobEntity(type, level, lineage), MobCategory.MONSTER)
                            .sized(1.25F, 1.55F)
                            .clientTrackingRange(12)
                            .build(Penglai.id(id).toString())));
        }
    }

    public static final DeferredHolder<EntityType<?>, EntityType<QianheBossEntity>> QIANHE_XIANYAO =
            ENTITIES.register("qianhe_xianyao", () ->
                    EntityType.Builder.of(QianheBossEntity::new, MobCategory.MONSTER)
                            .sized(0.85F, 2.45F)
                            .clientTrackingRange(14)
                            .fireImmune()
                            .build(Penglai.id("qianhe_xianyao").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<ShenhuangBossEntity>> SHENHUANG_XIANYAO =
            ENTITIES.register("shenhuang_xianyao", () ->
                    EntityType.Builder.of(ShenhuangBossEntity::new, MobCategory.MONSTER)
                            .sized(0.90F, 2.45F)
                            .clientTrackingRange(14)
                            .fireImmune()
                            .build(Penglai.id("shenhuang_xianyao").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<ZhenlongBossEntity>> ZHENLONG_BOSS =
            ENTITIES.register("zhenlong_boss", () ->
                    EntityType.Builder.of(ZhenlongBossEntity::new, MobCategory.MONSTER)
                            .sized(0.95F, 2.55F)
                            .clientTrackingRange(16)
                            .fireImmune()
                            .build(Penglai.id("zhenlong_boss").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<ZhenlongYouthEntity>> ZHENLONG_YOUTH =
            ENTITIES.register("zhenlong_youth", () ->
                    EntityType.Builder.of(ZhenlongYouthEntity::new, MobCategory.CREATURE)
                            .sized(0.75F, 2.05F)
                            .clientTrackingRange(12)
                            .fireImmune()
                            .build(Penglai.id("zhenlong_youth").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<ShenliuBossEntity>> SHENLIU_SHENGYAO =
            ENTITIES.register("shenliu_shengyao", () ->
                    EntityType.Builder.of(ShenliuBossEntity::new, MobCategory.MONSTER)
                            .sized(1.0F, 2.60F)
                            .clientTrackingRange(16)
                            .fireImmune()
                            .build(Penglai.id("shenliu_shengyao").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<WushangBossEntity>> WUSHANG_SHENGYAO =
            ENTITIES.register("wushang_shengyao", () ->
                    EntityType.Builder.of(WushangBossEntity::new, MobCategory.MONSTER)
                            .sized(0.90F, 2.50F)
                            .clientTrackingRange(16)
                            .fireImmune()
                            .build(Penglai.id("wushang_shengyao").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<QilinBossEntity>> QILIN_SHENGYAO =
            ENTITIES.register("qilin_shengyao", () ->
                    EntityType.Builder.of(QilinBossEntity::new, MobCategory.MONSTER)
                            .sized(0.95F, 2.50F)
                            .clientTrackingRange(14)
                            .fireImmune()
                            .build(Penglai.id("qilin_shengyao").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<PutiBossEntity>> PUTI_SHENGYAO =
            ENTITIES.register("puti_shengyao", () ->
                    EntityType.Builder.of(PutiBossEntity::new, MobCategory.MONSTER)
                            .sized(0.95F, 2.55F)
                            .clientTrackingRange(14)
                            .fireImmune()
                            .build(Penglai.id("puti_shengyao").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<YutuBossEntity>> YUTU_SHENGYAO =
            ENTITIES.register("yutu_shengyao", () ->
                    EntityType.Builder.of(YutuBossEntity::new, MobCategory.MONSTER)
                            .sized(0.85F, 2.45F)
                            .clientTrackingRange(14)
                            .fireImmune()
                            .build(Penglai.id("yutu_shengyao").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<WillowHeartEntity>> WILLOW_HEART =
            ENTITIES.register("willow_heart", () ->
                    EntityType.Builder.of(WillowHeartEntity::new, MobCategory.MISC)
                            .sized(0.85F, 1.0F)
                            .clientTrackingRange(12)
                            .fireImmune()
                            .noSummon()
                            .build(Penglai.id("willow_heart").toString()));

    private PenglaiEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        PenglaiRefiningEntities.register(modEventBus);
        modEventBus.addListener(PenglaiEntities::onRegisterAttributes);
    }

    private static void onRegisterAttributes(EntityAttributeCreationEvent event) {
        // 原版 Attributes.MAX_HEALTH 硬上限 1024 会截断神柳(1150 HP)与配置倍率，放宽至 1,000,000
        if (net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH.value()
                instanceof net.minecraft.world.entity.ai.attributes.RangedAttribute ranged
                && ranged.getMaxValue() < 1_000_000.0) {
            ((cn.star.penglai.mixin.RangedAttributeAccessor) ranged).penglai$setMaxValue(1_000_000.0);
        }
        for (var entry : SPIRIT_HERBS.entrySet()) {
            event.put(entry.getValue().get(), entry.getKey().createAttributes().build());
        }
        for (var holder : IMMORTAL_HERBS.values()) {
            event.put(holder.get(), ImmortalHerbMobEntity.createBaseAttributes().build());
        }
        event.put(QIANHE_XIANYAO.get(), QianheBossEntity.createAttributes().build());
        event.put(SHENHUANG_XIANYAO.get(), ShenhuangBossEntity.createAttributes().build());
        event.put(ZHENLONG_BOSS.get(), ZhenlongBossEntity.createAttributes().build());
        event.put(ZHENLONG_YOUTH.get(), ZhenlongYouthEntity.createAttributes().build());
        event.put(SHENLIU_SHENGYAO.get(), ShenliuBossEntity.createAttributes().build());
        event.put(WUSHANG_SHENGYAO.get(), WushangBossEntity.createAttributes().build());
        event.put(QILIN_SHENGYAO.get(), QilinBossEntity.createAttributes().build());
        event.put(PUTI_SHENGYAO.get(), PutiBossEntity.createAttributes().build());
        event.put(YUTU_SHENGYAO.get(), YutuBossEntity.createAttributes().build());
        event.put(WILLOW_HEART.get(), WillowHeartEntity.createAttributes().build());
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        PenglaiRefiningEntities.addTranslations(zh, en);

        zh.accept("entity.penglai.crimson_flame_berry_spirit", "赤焰朱果灵");
        en.accept("entity.penglai.crimson_flame_berry_spirit", "Crimson Flame Berry Spirit");
        zh.accept("entity.penglai.frost_jade_lotus_spirit", "玄冰碧莲灵");
        en.accept("entity.penglai.frost_jade_lotus_spirit", "Frost Jade Lotus Spirit");
        zh.accept("entity.penglai.thunder_purple_bamboo_spirit", "雷鸣紫竹灵");
        en.accept("entity.penglai.thunder_purple_bamboo_spirit", "Thunder Purple Bamboo Spirit");
        zh.accept("entity.penglai.spirit_devour_vine_spirit", "噬灵鬼藤灵");
        en.accept("entity.penglai.spirit_devour_vine_spirit", "Spirit Devour Vine Spirit");
        zh.accept("entity.penglai.swordleaf_iron_orchid_spirit", "剑叶铁兰灵");
        en.accept("entity.penglai.swordleaf_iron_orchid_spirit", "Swordleaf Iron Orchid Spirit");
        zh.accept("entity.penglai.emerald_lingzhi_spirit", "碧玉灵芝灵");
        en.accept("entity.penglai.emerald_lingzhi_spirit", "Emerald Lingzhi Spirit");
        zh.accept("entity.penglai.nine_aperture_ginseng_spirit", "九窍血参灵");
        en.accept("entity.penglai.nine_aperture_ginseng_spirit", "Nine-Aperture Ginseng Spirit");
        zh.accept("entity.penglai.starlight_ginkgo_spirit", "星辉银杏灵");
        en.accept("entity.penglai.starlight_ginkgo_spirit", "Starlight Ginkgo Spirit");
        zh.accept("entity.penglai.phoenix_feather_grass_spirit", "凤羽灵草灵");
        en.accept("entity.penglai.phoenix_feather_grass_spirit", "Phoenix Feather Grass Spirit");
        zh.accept("entity.penglai.lunar_mirror_lotus_spirit", "素月镜莲灵");
        en.accept("entity.penglai.lunar_mirror_lotus_spirit", "Lunar Mirror Lotus Spirit");
        zh.accept("entity.penglai.dragon_scale_aloe_spirit", "龙鳞灵荟灵");
        en.accept("entity.penglai.dragon_scale_aloe_spirit", "Dragon Scale Aloe Spirit");
        zh.accept("entity.penglai.nether_lantern_fruit_spirit", "幽冥鬼灯灵");
        en.accept("entity.penglai.nether_lantern_fruit_spirit", "Nether Lantern Fruit Spirit");
        zh.accept("entity.penglai.azure_wind_orchid_spirit", "青霄风铃灵");
        en.accept("entity.penglai.azure_wind_orchid_spirit", "Azure Wind Orchid Spirit");

        zh.accept("entity.penglai.ginseng_immortal", "九转参灵龙");
        en.accept("entity.penglai.ginseng_immortal", "Nine-Turn Ginseng Dragon");
        zh.accept("entity.penglai.qinglian_immortal", "青莲灵蛟");
        en.accept("entity.penglai.qinglian_immortal", "Azure Lotus Wyrm");
        zh.accept("entity.penglai.xuanwu_immortal", "玄武灵龟");
        en.accept("entity.penglai.xuanwu_immortal", "Xuanwu Spirit Tortoise");
        zh.accept("entity.penglai.pantao_immortal", "蟠桃灵猿龙");
        en.accept("entity.penglai.pantao_immortal", "Flat-Peach Spirit Drakon");
        zh.accept("entity.penglai.wudao_immortal", "悟道古树灵");
        en.accept("entity.penglai.wudao_immortal", "Enlightenment Ancient Tree Spirit");

        zh.accept("entity.penglai.qianhe_xianyao", "千鹤仙药");
        en.accept("entity.penglai.qianhe_xianyao", "Qianhe Immortal Herb");
        zh.accept("entity.penglai.shenhuang_xianyao", "神凰仙药");
        en.accept("entity.penglai.shenhuang_xianyao", "Shenhuang Immortal Herb");
        zh.accept("entity.penglai.zhenlong_boss", "真龙圣药");
        en.accept("entity.penglai.zhenlong_boss", "Zhenlong Saint Herb");
        zh.accept("entity.penglai.zhenlong_youth", "少年真龙");
        en.accept("entity.penglai.zhenlong_youth", "Young Zhenlong");
        zh.accept("entity.penglai.shenliu_shengyao", "神柳圣药");
        en.accept("entity.penglai.shenliu_shengyao", "Shenliu Saint Herb");
        zh.accept("entity.penglai.wushang_shengyao", "无殇圣药");
        en.accept("entity.penglai.wushang_shengyao", "Wushang Saint Herb");
        zh.accept("entity.penglai.qilin_shengyao", "麒麟圣药");
        en.accept("entity.penglai.qilin_shengyao", "Qilin Saint Herb");
        zh.accept("entity.penglai.puti_shengyao", "菩提圣药");
        en.accept("entity.penglai.puti_shengyao", "Puti Saint Herb");
        zh.accept("entity.penglai.yutu_shengyao", "玉兔圣药");
        en.accept("entity.penglai.yutu_shengyao", "Yutu Saint Herb");
        zh.accept("entity.penglai.willow_heart", "青玉柳心");
        en.accept("entity.penglai.willow_heart", "Jade Willow Heart");

        zh.accept("message.penglai.zhenlong.transform", "帝君崩散仙冠，真龙真身降临！");
        en.accept("message.penglai.zhenlong.transform", "The sovereign sheds his crown — the True Dragon descends!");
        zh.accept("message.penglai.zhenlong.summoned", "召圣香烟袅袅，真龙已重临仙殿！");
        en.accept("message.penglai.zhenlong.summoned", "Incense curls skyward — Zhenlong returns to the Immortal Palace!");
        zh.accept("message.penglai.zhenlong_youth.bless", "少年真龙微笑挥袖，赐下灵露并催熟周边药田！");
        en.accept("message.penglai.zhenlong_youth.bless", "Young Zhenlong smiles and blesses you and nearby herbs!");
        zh.accept("message.penglai.zhenlong_youth.cooldown", "今日已领受过幼龙赐露。");
        en.accept("message.penglai.zhenlong_youth.cooldown", "You have already received today's dew blessing.");

        zh.accept("message.penglai.shenliu.warning", "神柳枝叶微颤，青眸淡漠地望了你一眼。");
        en.accept("message.penglai.shenliu.warning", "Shenliu's branches tremble; serene eyes glance at you coolly.");
        zh.accept("message.penglai.shenliu.enraged", "神柳轻叹一声，碧玉柳海骤然苏醒！");
        en.accept("message.penglai.shenliu.enraged", "Shenliu sighs softly — the jade willow sea awakens!");
        zh.accept("message.penglai.shenliu.hearts_spawned", "枯荣轮转展开！击碎 3 枚青玉柳心即可破防！");
        en.accept("message.penglai.shenliu.hearts_spawned", "Cycle of Decay & Bloom! Shatter the 3 Jade Willow Hearts!");
        zh.accept("message.penglai.shenliu.domain_broken", "枯荣阵破！神柳灵气散逸 5 秒！");
        en.accept("message.penglai.shenliu.domain_broken", "Domain shattered! Shenliu is vulnerable for 5s!");

        zh.accept("message.penglai.wushang.ward_reflect", "万法不侵！寂法体反弹了常规法术！");
        en.accept("message.penglai.wushang.ward_reflect", "Spellward barrier reflected your magic! Use physical/Four-Poles strikes!");
        zh.accept("message.penglai.wushang.ward_broken", "寂法溃散！6 秒内全伤有效且承伤 +20%！");
        en.accept("message.penglai.wushang.ward_broken", "Spellward shattered! Full damage +20% for 6s!");
        zh.accept("message.penglai.wushang.pool_unsealed", "无殇已败，化仙池封印随之松动解开！");
        en.accept("message.penglai.wushang.pool_unsealed", "Wushang is defeated — the Transcendence Pool is unsealed!");

        zh.accept("message.penglai.xushen.bound_zhenlong", "虚神术烙印已成！真龙已化流光收入识海！");
        en.accept("message.penglai.xushen.bound_zhenlong", "Xushen seal complete — Zhenlong now resides in your Sea of Consciousness!");
        zh.accept("message.penglai.xushen.bound_shenliu", "虚神术烙印已成！神柳已化流光收入识海！");
        en.accept("message.penglai.xushen.bound_shenliu", "Xushen seal complete — Shenliu now resides in your Sea of Consciousness!");
    }
}
