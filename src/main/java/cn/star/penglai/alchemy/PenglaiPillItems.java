package cn.star.penglai.alchemy;

import cn.star.penglai.Penglai;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiPillItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredItem<AlchemyPillItem> MINOR_POE_PILL = ITEMS.register(
            "minor_poe_pill",
            () -> new AlchemyPillItem(24, 0, "tooltip.penglai.pill.minor_poe", player -> {
                AlchemyBuffData.setPoeBuff(player, 1, 6000);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.pill.poe", 1));
            }, new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> MAJOR_POE_PILL = ITEMS.register(
            "major_poe_pill",
            () -> new AlchemyPillItem(24, 0, "tooltip.penglai.pill.major_poe", player -> {
                AlchemyBuffData.setPoeBuff(player, 2, 6000);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.pill.poe", 2));
            }, new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> SUPREME_POE_PILL = ITEMS.register(
            "supreme_poe_pill",
            () -> new AlchemyPillItem(24, 0, "tooltip.penglai.pill.supreme_poe", player -> {
                AlchemyBuffData.setPoeBuff(player, 3, 6000);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.pill.poe", 3));
            }, new Item.Properties().rarity(Rarity.EPIC))
    );

    // 活炼脱困核心丹：0.4s 极速吞服、无视饱食度、瞬回 50% MaxHP + 强再生 II
    public static final DeferredItem<AlchemyPillItem> REJUVENATION_JADE_PILL = ITEMS.register(
            "rejuvenation_jade_pill",
            () -> new AlchemyPillItem(8, 240, "tooltip.penglai.pill.rejuvenation_jade", player -> {
                player.heal(Math.max(8.0F, player.getMaxHealth() * 0.50F));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 1, false, true, true));
            }, new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> GUIYUAN_DAHUAN_PILL = ITEMS.register(
            "guiyuan_dahuan_pill",
            () -> new AlchemyPillItem(12, 900, "tooltip.penglai.pill.guiyuan_dahuan", player -> {
                player.setHealth(player.getMaxHealth());
                player.removeAllEffects();
                AlchemyBuffData.triggerShortestArtCooldownReset(player);
            }, new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> NINGSHEN_QINGXIN_PILL = ITEMS.register(
            "ningshen_qingxin_pill",
            () -> new AlchemyPillItem(20, 600, "tooltip.penglai.pill.ningshen_qingxin",
                    player -> AlchemyBuffData.activateNingshen(player, 6000),
                    new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> LONGXIANG_DUANTI_PILL = ITEMS.register(
            "longxiang_duanti_pill",
            () -> new AlchemyPillItem(20, 600, "tooltip.penglai.pill.longxiang_duanti",
                    player -> AlchemyBuffData.activateLongxiang(player, 6000),
                    new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> JULING_PEIYUAN_PILL = ITEMS.register(
            "juling_peiyuan_pill",
            () -> new AlchemyPillItem(24, 300, "tooltip.penglai.pill.juling_peiyuan", player -> {
                CultivationData data = PenglaiAttachments.get(player);
                int req = Math.max(1, data.stage().requiredExp());
                int gain = Math.max(450, Math.min(12000, (int) Math.round(req * 0.28)));
                CultivationService.addExp(player, gain);
                AlchemyBuffData.activateJuling(player, 3600);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.pill.exp_gain", gain));
            }, new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> HUJIE_ZIXIAO_PILL = ITEMS.register(
            "hujie_zixiao_pill",
            () -> new AlchemyPillItem(20, 1200, "tooltip.penglai.pill.hujie_zixiao", player -> {
                AlchemyBuffData.activateHujie(player, 3600);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.pill.hujie"));
            }, new Item.Properties().rarity(Rarity.EPIC))
    );

    public static final DeferredItem<AlchemySpiritAshItem> ALCHEMY_SPIRIT_ASH = ITEMS.register(
            "alchemy_spirit_ash",
            () -> new AlchemySpiritAshItem(new Item.Properties().rarity(Rarity.COMMON))
    );

    public static final DeferredItem<SaintSummonIncenseItem> SAINT_SUMMON_INCENSE = ITEMS.register(
            "saint_summon_incense",
            () -> new SaintSummonIncenseItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE))
    );

    private static final List<DeferredItem<? extends Item>> ALL_ITEMS = List.of(
            MINOR_POE_PILL,
            MAJOR_POE_PILL,
            SUPREME_POE_PILL,
            REJUVENATION_JADE_PILL,
            GUIYUAN_DAHUAN_PILL,
            NINGSHEN_QINGXIN_PILL,
            LONGXIANG_DUANTI_PILL,
            JULING_PEIYUAN_PILL,
            HUJIE_ZIXIAO_PILL,
            ALCHEMY_SPIRIT_ASH,
            SAINT_SUMMON_INCENSE
    );

    private PenglaiPillItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> allItems() {
        return ALL_ITEMS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("item.penglai.minor_poe_pill", "小破厄丹");
        en.accept("item.penglai.minor_poe_pill", "Minor Barrier-Breaking Pill");
        zh.accept("item.penglai.major_poe_pill", "大破厄丹");
        en.accept("item.penglai.major_poe_pill", "Major Barrier-Breaking Pill");
        zh.accept("item.penglai.supreme_poe_pill", "极品破厄丹");
        en.accept("item.penglai.supreme_poe_pill", "Supreme Barrier-Breaking Pill");
        zh.accept("item.penglai.rejuvenation_jade_pill", "回春玉露丹");
        en.accept("item.penglai.rejuvenation_jade_pill", "Rejuvenation Jade Pill");
        zh.accept("item.penglai.guiyuan_dahuan_pill", "归元大还丹");
        en.accept("item.penglai.guiyuan_dahuan_pill", "Guiyuan Great Restoration Pill");
        zh.accept("item.penglai.ningshen_qingxin_pill", "凝神清心丹");
        en.accept("item.penglai.ningshen_qingxin_pill", "Clearmind Focus Pill");
        zh.accept("item.penglai.longxiang_duanti_pill", "龙象锻体丹");
        en.accept("item.penglai.longxiang_duanti_pill", "Dragon-Elephant Body Pill");
        zh.accept("item.penglai.juling_peiyuan_pill", "聚灵培元丹");
        en.accept("item.penglai.juling_peiyuan_pill", "Spirit-Gathering Pill");
        zh.accept("item.penglai.hujie_zixiao_pill", "护劫紫霄丹");
        en.accept("item.penglai.hujie_zixiao_pill", "Purple-Sky Tribulation Pill");
        zh.accept("item.penglai.alchemy_spirit_ash", "灵丹残灰");
        en.accept("item.penglai.alchemy_spirit_ash", "Alchemy Spirit Ash");
        zh.accept("item.penglai.saint_summon_incense", "召圣香");
        en.accept("item.penglai.saint_summon_incense", "Saint-Summoning Incense");

        zh.accept("tooltip.penglai.pill.minor_poe", "5分钟内破除道宫/四极/化龙灵气门槛");
        en.accept("tooltip.penglai.pill.minor_poe", "5m: Bypass spirit density gate below Immortal");
        zh.accept("tooltip.penglai.pill.major_poe", "5分钟内破除化龙→仙一灵气门槛");
        en.accept("tooltip.penglai.pill.major_poe", "5m: Bypass Hualong to Xiantai I density gate");
        zh.accept("tooltip.penglai.pill.supreme_poe", "5分钟内破除仙一→仙二门槛，渡劫雷伤 -15%");
        en.accept("tooltip.penglai.pill.supreme_poe", "5m: Bypass Xiantai I to II gate; -15% tribulation damage");
        zh.accept("tooltip.penglai.pill.rejuvenation_jade", "0.4s极速吞服：瞬回 50% 生命 + 强再生 II（活炼脱困核心）");
        en.accept("tooltip.penglai.pill.rejuvenation_jade", "0.4s consume: Restore 50% HP + Regen II");
        zh.accept("tooltip.penglai.pill.guiyuan_dahuan", "瞬回 100% 生命 + 净化负面状态 + 缩短术法冷却");
        en.accept("tooltip.penglai.pill.guiyuan_dahuan", "Restore 100% HP, cleanse debuffs & shorten cooldown");
        zh.accept("tooltip.penglai.pill.ningshen_qingxin", "5分钟：术法冷却 -18% | 炼丹成功率 +5% | 免疫失明反胃");
        en.accept("tooltip.penglai.pill.ningshen_qingxin", "5m: Art CD -18% | Alchemy +5% | Clear mind");
        zh.accept("tooltip.penglai.pill.longxiang_duanti", "5分钟：生命上限 +10 | 攻击 +15% | 韧性 +4 | 抗击退 +50%");
        en.accept("tooltip.penglai.pill.longxiang_duanti", "5m: Max HP +10 | Atk +15% | Tough +4 | KB Res +50%");
        zh.accept("tooltip.penglai.pill.juling_peiyuan", "立即获得修为（450~12000）+ 3分钟吐纳 +50%");
        en.accept("tooltip.penglai.pill.juling_peiyuan", "Gain 450-12000 Exp + 3m passive Qi +50%");
        zh.accept("tooltip.penglai.pill.hujie_zixiao", "3分钟：雷/法伤 -25%，前 3 道神雷各附 12 护盾");
        en.accept("tooltip.penglai.pill.hujie_zixiao", "3m: -25% lightning/magic dmg; 3x 12-HP ward charges");
        zh.accept("tooltip.penglai.pill.cooldown", "服用冷却：%s 秒");
        en.accept("tooltip.penglai.pill.cooldown", "Cooldown: %ss");

        zh.accept("tooltip.penglai.alchemy_spirit_ash", "右键药田加速复生，或长按吸收 +40 修为");
        en.accept("tooltip.penglai.alchemy_spirit_ash", "Use on herb farm to boost growth, or hold to absorb +40 Exp");
        zh.accept("tooltip.penglai.saint_summon_incense", "于仙殿香炉附近右键使用，重新唤醒真龙");
        en.accept("tooltip.penglai.saint_summon_incense", "Use near the Immortal Palace censer to summon Zhenlong");

        zh.accept("notice.penglai.pill.poe", "破厄药力已起（%s 阶），5 分钟内突破豁免灵气门槛");
        en.accept("notice.penglai.pill.poe", "Barrier-breaking effect (Tier %s) active for 5m");
        zh.accept("notice.penglai.pill.exp_gain", "聚灵培元丹化开：修为 +%s");
        en.accept("notice.penglai.pill.exp_gain", "Spirit-Gathering Pill absorbed: +%s Exp");
        zh.accept("notice.penglai.pill.hujie", "紫霄御雷体已启！3 分钟内抵御雷劫");
        en.accept("notice.penglai.pill.hujie", "Purple-Sky Ward active for 3m");

        zh.accept("message.penglai.ash.boosted", "撒入灵丹残灰，药田进度已推进至 %s%%");
        en.accept("message.penglai.ash.boosted", "Spirit Ash applied; growth is now %s%%");
        zh.accept("message.penglai.incense.wrong_place", "请在蓬莱仙殿青玉香炉附近燃起召圣香");
        en.accept("message.penglai.incense.wrong_place", "Use near the Jade Incense Censer in the Immortal Palace");
        zh.accept("message.penglai.incense.summoned", "青烟缭绕，真龙自仙殿苍穹降临！");
        en.accept("message.penglai.incense.summoned", "Incense rises—Zhenlong descends upon the Immortal Palace!");
        zh.accept("message.penglai.incense.already_present", "仙殿附近已有真龙坐镇，无需重召");
        en.accept("message.penglai.incense.already_present", "Zhenlong is already present near the palace");
    }
}
