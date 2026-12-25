package cn.star.penglai.tribulation;

import cn.star.penglai.cultivation.CultivationService;
import net.neoforged.bus.api.IEventBus;

import java.util.function.BiConsumer;

public final class PenglaiTribulationModule {
    private PenglaiTribulationModule() {
    }

    public static void register(IEventBus modEventBus) {
        PenglaiTribulationEntities.register(modEventBus);
        CultivationService.registerTribulationStarter(TribulationManager::startTribulation);
        CultivationService.registerPoolUnsealedChecker(TranscendencePoolEvents::isInUnsealedPool);
    }

    public static void registerForgeEvents(IEventBus forgeEventBus) {
        TranscendencePoolEvents.registerForgeEvents(forgeEventBus);
        TribulationManager.registerForgeEvents(forgeEventBus);
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("entity.penglai.tribulation_lightning", "九天紫霄神雷");
        en.accept("entity.penglai.tribulation_lightning", "Zixiao Tribulation Lightning");

        zh.accept("notice.penglai.pool.unsealed", "无殇已败，化仙池禁制消散，池中仙韵重归于世！");
        en.accept("notice.penglai.pool.unsealed", "Wushang has fallen. The Transcendence Pool is permanently unsealed!");

        zh.accept("notice.penglai.pool.sealed_by_wushang", "圣药无殇正镇守化仙池，需先败之方能引动池中仙韵");
        en.accept("notice.penglai.pool.sealed_by_wushang", "Saint Herb Wushang guards the Transcendence Pool. Defeat it first.");

        zh.accept("notice.penglai.pool.sealed_locked", "化仙池禁制未解，请先击败镇守此地的圣药无殇");
        en.accept("notice.penglai.pool.sealed_locked", "The Transcendence Pool remains sealed until Wushang is defeated.");

        zh.accept("notice.penglai.pool.first_bonus", "玉清仙柱贯体，借化仙池之力直破至 %s！");
        en.accept("notice.penglai.pool.first_bonus", "A jade pillar surges through you, advancing directly to %s!");

        zh.accept("notice.penglai.pool.first_bonus_xiantai2", "化仙池洗练神魂，修为补满并赐十分钟化仙润体（仙三须渡雷劫）");
        en.accept("notice.penglai.pool.first_bonus_xiantai2", "Your soul is tempered to full XP with a 10-minute ward. Xiantai III still requires tribulation.");

        zh.accept("notice.penglai.tribulation.already_active", "紫霄劫云已在头顶盘旋，专心渡劫！");
        en.accept("notice.penglai.tribulation.already_active", "The Zixiao tribulation is already active!");

        zh.accept("notice.penglai.tribulation.need_sky", "渡劫需置身露天之处，直面九天劫云");
        en.accept("notice.penglai.tribulation.need_sky", "You must stand beneath the open sky to summon the tribulation.");

        zh.accept("notice.penglai.tribulation.started", "九天紫霄神雷聚顶！共九波劫雷，切勿踏出雷域或依赖图腾！");
        en.accept("notice.penglai.tribulation.started", "Nine-Heaven Zixiao Lightning gathers! Survive 9 waves inside the arena. Totems will shatter!");

        zh.accept("notice.penglai.tribulation.wave_cleared", "已抗下第 %s 道紫霄神雷");
        en.accept("notice.penglai.tribulation.wave_cleared", "Endured Zixiao Lightning wave %s");

        zh.accept("notice.penglai.tribulation.wave7_warning", "灭仙绝雷将至！若有虚神术绑定的仙二圣药，请速准备献祭护道！");
        en.accept("notice.penglai.tribulation.wave7_warning", "Lethal annihilation lightning approaches! Prepare to sacrifice your bound Saint Herb!");

        zh.accept("notice.penglai.tribulation.interference", "检测到 %s 名仙台级生灵闯入雷域，天劫震怒，雷伤倍增！");
        en.accept("notice.penglai.tribulation.interference", "%s Xiantai-level being(s) entered the arena. Lightning damage multiplied!");

        zh.accept("notice.penglai.tribulation.out_of_bounds", "警告：已脱离渡劫雷域，三秒内不归将判渡劫失败！");
        en.accept("notice.penglai.tribulation.out_of_bounds", "Warning: Outside tribulation arena! Return within 3 seconds or fail!");

        zh.accept("notice.penglai.tribulation.totem_shattered", "紫霄神雷之下，凡俗不死图腾瞬间崩碎失效！");
        en.accept("notice.penglai.tribulation.totem_shattered", "Your Totem of Undying shatters uselessly beneath Zixiao Lightning!");

        zh.accept("notice.penglai.tribulation.sacrifice_manual", "你催动虚神术献祭仙二圣药，圣药金身护体十秒！");
        en.accept("notice.penglai.tribulation.sacrifice_manual", "You sacrifice your bound Saint Herb! Golden ward granted for 10 seconds!");

        zh.accept("notice.penglai.tribulation.sacrifice_auto", "生死一线，虚神术自动献祭仙二圣药，满血凝盾挡下绝杀！");
        en.accept("notice.penglai.tribulation.sacrifice_auto", "At death's door, your bound Saint Herb sacrifices itself to grant full HP and a golden ward!");

        zh.accept("notice.penglai.tribulation.success", "九雷尽散，斩道成功！晋升仙台 · 仙三（斩道）！");
        en.accept("notice.penglai.tribulation.success", "The storm parts! You have ascended to Xiantai III (Dao-Severing)!");

        zh.accept("notice.penglai.tribulation.failed", "渡劫失败！境界跌落至仙一，修为归零，道基受损虚弱二十分钟（装备与术法完好保留）");
        en.accept("notice.penglai.tribulation.failed", "Tribulation failed! Fallen to Xiantai I with 0 XP and 20-minute weakness (items and arts kept).");

        zh.accept("notice.penglai.tribulation.weakness_blocked", "道基受损未愈（剩余约 %s 分钟），暂时无法突破");
        en.accept("notice.penglai.tribulation.weakness_blocked", "Dao foundation cracked (~%s min remaining). Cannot break through.");

        zh.accept("notice.penglai.tribulation.weakness_recovered", "道基裂痕已弥合，虚弱状态解除");
        en.accept("notice.penglai.tribulation.weakness_recovered", "Your Dao foundation has mended.");
    }
}
