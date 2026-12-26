package cn.star.penglai.alchemy;

import cn.star.penglai.Penglai;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.farm.CultivatedHerbBlockEntity;
import cn.star.penglai.farm.HerbTier;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.rift.RiftIndexSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

public final class PenglaiPillItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    // ==================== (一) 破境培元类 (6) ====================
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

    public static final DeferredItem<AlchemyPillItem> JULING_PEIYUAN_PILL = ITEMS.register(
            "juling_peiyuan_pill",
            () -> new AlchemyPillItem(24, 300, "tooltip.penglai.pill.juling_peiyuan", player -> {
                int gain = grantStageRatioExp(player, 0.28, 450, 12000);
                AlchemyBuffData.activateJuling(player, 3600);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.pill.exp_gain", gain));
            }, new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> YUNLING_QI_PILL = ITEMS.register(
            "yunling_qi_pill",
            () -> new AlchemyPillItem(20, 200, "tooltip.penglai.pill.yunling_qi", player -> {
                int gain = grantStageRatioExp(player, 0.22, 160, 1800);
                AlchemyBuffData.activateYunling(player, 2400);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.pill.exp_gain", gain));
            }, new Item.Properties().rarity(Rarity.COMMON))
    );

    public static final DeferredItem<AlchemyPillItem> JIUZHUAN_JINDAN_PILL = ITEMS.register(
            "jiuzhuan_jindan_pill",
            () -> new AlchemyPillItem(24, 600, "tooltip.penglai.pill.jiuzhuan_jindan", player -> {
                int gain = grantStageRatioExp(player, 0.45, 2500, 24000);
                AlchemyBuffData.activateJiuzhuan(player, 6000);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.pill.exp_gain", gain));
            }, new Item.Properties().rarity(Rarity.EPIC))
    );

    // ==================== (二) 疗伤续命类 (6) ====================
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
                AlchemyBuffData.cleanseHarmfulEffects(player);
                AlchemyBuffData.triggerShortestArtCooldownReset(player);
            }, new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> QINGLU_ZHIXUE_PILL = ITEMS.register(
            "qinglu_zhixue_pill",
            () -> new AlchemyPillItem(12, 200, "tooltip.penglai.pill.qinglu_zhixue", player -> {
                player.heal(6.0F + player.getMaxHealth() * 0.25F);
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WITHER);
            }, new Item.Properties().rarity(Rarity.COMMON))
    );

    public static final DeferredItem<AlchemyPillItem> SHENGJI_XUEMAI_PILL = ITEMS.register(
            "shengji_xuemai_pill",
            () -> new AlchemyPillItem(10, 320, "tooltip.penglai.pill.shengji_xuemai", player -> {
                player.heal(8.0F + player.getMaxHealth() * 0.38F);
                AlchemyBuffData.grantTempAbsorption(player, 6.0F, 300);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, false, true, true));
            }, new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> BAISUI_CHANGSHENG_PILL = ITEMS.register(
            "baisui_changsheng_pill",
            () -> new AlchemyPillItem(16, 600, "tooltip.penglai.pill.baisui_changsheng", player -> {
                player.heal(player.getMaxHealth() * 0.35F);
                AlchemyBuffData.activateBaisui(player, 1800);
            }, new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> NIEPAN_ZAOHUA_PILL = ITEMS.register(
            "niepan_zaohua_pill",
            () -> new AlchemyPillItem(8, 1800, "tooltip.penglai.pill.niepan_zaohua", player -> {
                player.heal(player.getMaxHealth() * 0.65F);
                AlchemyBuffData.activateNirvana(player, 1200);
            }, new Item.Properties().rarity(Rarity.EPIC))
    );

    // ==================== (三) 攻伐战意类 (6) ====================
    public static final DeferredItem<AlchemyPillItem> LONGXIANG_DUANTI_PILL = ITEMS.register(
            "longxiang_duanti_pill",
            () -> new AlchemyPillItem(20, 600, "tooltip.penglai.pill.longxiang_duanti",
                    player -> AlchemyBuffData.activateLongxiang(player, 6000),
                    new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> GENGJIN_FENGMANG_PILL = ITEMS.register(
            "gengjin_fengmang_pill",
            () -> new AlchemyPillItem(18, 480, "tooltip.penglai.pill.gengjin_fengmang",
                    player -> AlchemyBuffData.activateGengjin(player, 3600),
                    new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> CHIYAN_FENSUI_PILL = ITEMS.register(
            "chiyan_fensui_pill",
            () -> new AlchemyPillItem(18, 480, "tooltip.penglai.pill.chiyan_fensui",
                    player -> AlchemyBuffData.activateChiyan(player, 3600),
                    new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> XUANBING_NINGSHA_PILL = ITEMS.register(
            "xuanbing_ningsha_pill",
            () -> new AlchemyPillItem(18, 480, "tooltip.penglai.pill.xuanbing_ningsha",
                    player -> AlchemyBuffData.activateXuanbing(player, 3600),
                    new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> KUANGZHAN_XUELONG_PILL = ITEMS.register(
            "kuangzhan_xuelong_pill",
            () -> new AlchemyPillItem(16, 600, "tooltip.penglai.pill.kuangzhan_xuelong",
                    player -> AlchemyBuffData.activateKuangzhan(player, 1800),
                    new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> POJUN_ZHANXIAN_PILL = ITEMS.register(
            "pojun_zhanxian_pill",
            () -> new AlchemyPillItem(18, 900, "tooltip.penglai.pill.pojun_zhanxian",
                    player -> AlchemyBuffData.activatePojun(player, 2400),
                    new Item.Properties().rarity(Rarity.EPIC))
    );

    // ==================== (四) 护道抗劫类 (6) ====================
    public static final DeferredItem<AlchemyPillItem> HUJIE_ZIXIAO_PILL = ITEMS.register(
            "hujie_zixiao_pill",
            () -> new AlchemyPillItem(20, 1200, "tooltip.penglai.pill.hujie_zixiao", player -> {
                AlchemyBuffData.activateHujie(player, 3600);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.pill.hujie"));
            }, new Item.Properties().rarity(Rarity.EPIC))
    );

    public static final DeferredItem<AlchemyPillItem> XUANWU_HUDUN_PILL = ITEMS.register(
            "xuanwu_hudun_pill",
            () -> new AlchemyPillItem(18, 480, "tooltip.penglai.pill.xuanwu_hudun",
                    player -> AlchemyBuffData.activateXuanwu(player, 3600),
                    new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> BIDU_QINGLIAN_PILL = ITEMS.register(
            "bidu_qinglian_pill",
            () -> new AlchemyPillItem(16, 300, "tooltip.penglai.pill.bidu_qinglian",
                    player -> AlchemyBuffData.activateBidu(player, 6000),
                    new Item.Properties().rarity(Rarity.COMMON))
    );

    public static final DeferredItem<AlchemyPillItem> BINGXIN_BIHUO_PILL = ITEMS.register(
            "bingxin_bihuo_pill",
            () -> new AlchemyPillItem(16, 480, "tooltip.penglai.pill.bingxin_bihuo",
                    player -> AlchemyBuffData.activateBingxin(player, 6000),
                    new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> JINGANG_BUMIE_PILL = ITEMS.register(
            "jingang_bumie_pill",
            () -> new AlchemyPillItem(20, 900, "tooltip.penglai.pill.jingang_bumie",
                    player -> AlchemyBuffData.activateJingang(player, 2400),
                    new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> TAIYI_DUJIE_PILL = ITEMS.register(
            "taiyi_dujie_pill",
            () -> new AlchemyPillItem(20, 1200, "tooltip.penglai.pill.taiyi_dujie",
                    player -> AlchemyBuffData.activateTaiyi(player, 3600),
                    new Item.Properties().rarity(Rarity.EPIC))
    );

    // ==================== (五) 灵识身法类 (6) ====================
    public static final DeferredItem<AlchemyPillItem> NINGSHEN_QINGXIN_PILL = ITEMS.register(
            "ningshen_qingxin_pill",
            () -> new AlchemyPillItem(20, 600, "tooltip.penglai.pill.ningshen_qingxin",
                    player -> AlchemyBuffData.activateNingshen(player, 6000),
                    new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> YUFENG_QINGLING_PILL = ITEMS.register(
            "yufeng_qingling_pill",
            () -> new AlchemyPillItem(16, 300, "tooltip.penglai.pill.yufeng_qingling",
                    player -> AlchemyBuffData.activateYufeng(player, 4800),
                    new Item.Properties().rarity(Rarity.COMMON))
    );

    public static final DeferredItem<AlchemyPillItem> GUIYING_HUANBU_PILL = ITEMS.register(
            "guiying_huanbu_pill",
            () -> new AlchemyPillItem(16, 480, "tooltip.penglai.pill.guiying_huanbu",
                    player -> AlchemyBuffData.activateGuiying(player, 3600),
                    new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> MINGMU_DONGCHA_PILL = ITEMS.register(
            "mingmu_dongcha_pill",
            () -> new AlchemyPillItem(16, 300, "tooltip.penglai.pill.mingmu_dongcha",
                    player -> AlchemyBuffData.activateMingmu(player, 6000),
                    new Item.Properties().rarity(Rarity.COMMON))
    );

    public static final DeferredItem<AlchemyPillItem> SUISHUI_LIUYUN_PILL = ITEMS.register(
            "suishui_liuyun_pill",
            () -> new AlchemyPillItem(16, 300, "tooltip.penglai.pill.suishui_liuyun",
                    player -> AlchemyBuffData.activateSuishui(player, 6000),
                    new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> LINGTAI_WUDAO_PILL = ITEMS.register(
            "lingtai_wudao_pill",
            () -> new AlchemyPillItem(20, 900, "tooltip.penglai.pill.lingtai_wudao",
                    player -> AlchemyBuffData.activateLingtai(player, 3600),
                    new Item.Properties().rarity(Rarity.EPIC))
    );

    // ==================== (六) 奇效药田类 (6) ====================
    public static final DeferredItem<AlchemyPillItem> CUISHENG_LINGLU_PILL = ITEMS.register(
            "cuisheng_linglu_pill",
            () -> new AlchemyPillItem(16, 100, "tooltip.penglai.pill.cuisheng_linglu",
                    player -> AlchemyBuffData.activateCuisheng(player, 3600),
                    new Item.Properties().rarity(Rarity.COMMON)) {
                @Override
                public InteractionResult useOn(UseOnContext context) {
                    Level level = context.getLevel();
                    BlockPos pos = context.getClickedPos();
                    if (level.getBlockEntity(pos) instanceof CultivatedHerbBlockEntity be && !be.isMature()) {
                        if (!level.isClientSide) {
                            HerbTier tier = be.tier();
                            double ratio = tier.isSaint() ? 0.12 : (tier.isImmortal() ? 0.20 : 0.35);
                            be.boostProgress(be.requiredTicks() * ratio);
                            Player player = context.getPlayer();
                            if (player != null && !player.getAbilities().instabuild) {
                                context.getItemInHand().shrink(1);
                            }
                            level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 0.9F, 1.25F);
                            if (level instanceof ServerLevel sl) {
                                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                                        14, 0.35, 0.3, 0.35, 0.03);
                            }
                            if (player != null) {
                                player.displayClientMessage(
                                        Component.translatable("message.penglai.pill.cuisheng_boosted",
                                                String.format("%.1f", be.progressRatio() * 100.0))
                                                .withStyle(ChatFormatting.GREEN),
                                        true
                                );
                            }
                        }
                        return InteractionResult.sidedSuccess(level.isClientSide);
                    }
                    return super.useOn(context);
                }
            }
    );

    public static final DeferredItem<AlchemyPillItem> FENGNIAN_SHUANGSUI_PILL = ITEMS.register(
            "fengnian_shuangsui_pill",
            () -> new AlchemyPillItem(20, 600, "tooltip.penglai.pill.fengnian_shuangsui",
                    player -> AlchemyBuffData.activateFengnian(player, 6000),
                    new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> LIANXI_YINNI_PILL = ITEMS.register(
            "lianxi_yinni_pill",
            () -> new AlchemyPillItem(16, 480, "tooltip.penglai.pill.lianxi_yinni",
                    player -> AlchemyBuffData.activateLianxi(player, 3600),
                    new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> JINDAN_LUHUO_PILL = ITEMS.register(
            "jindan_luhuo_pill",
            () -> new AlchemyPillItem(20, 600, "tooltip.penglai.pill.jindan_luhuo",
                    player -> AlchemyBuffData.activateJindan(player, 6000),
                    new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<AlchemyPillItem> XUNMAI_CAIYU_PILL = ITEMS.register(
            "xunmai_caiyu_pill",
            () -> new AlchemyPillItem(18, 480, "tooltip.penglai.pill.xunmai_caiyu",
                    player -> AlchemyBuffData.activateXunmai(player, 6000),
                    new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<AlchemyPillItem> GUIXU_HUICHENG_PILL = ITEMS.register(
            "guixu_huicheng_pill",
            () -> new AlchemyPillItem(32, 1800, "tooltip.penglai.pill.guixu_huicheng",
                    PenglaiPillItems::performGuixuReturn,
                    new Item.Properties().rarity(Rarity.RARE)) {
                @Override
                protected boolean canStartUse(Level level, Player player) {
                    if (player instanceof ServerPlayer sp && !AlchemyBuffData.canUseGuixuReturn(sp)) {
                        CultivationService.sendNotice(sp, PenglaiNetwork.NoticeKind.WARNING,
                                Component.translatable("notice.penglai.pill.guixu_combat"));
                        return false;
                    }
                    return true;
                }
            }
    );

    // ==================== 保留炼丹附属物 (2) ====================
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
            JULING_PEIYUAN_PILL,
            YUNLING_QI_PILL,
            JIUZHUAN_JINDAN_PILL,
            REJUVENATION_JADE_PILL,
            GUIYUAN_DAHUAN_PILL,
            QINGLU_ZHIXUE_PILL,
            SHENGJI_XUEMAI_PILL,
            BAISUI_CHANGSHENG_PILL,
            NIEPAN_ZAOHUA_PILL,
            LONGXIANG_DUANTI_PILL,
            GENGJIN_FENGMANG_PILL,
            CHIYAN_FENSUI_PILL,
            XUANBING_NINGSHA_PILL,
            KUANGZHAN_XUELONG_PILL,
            POJUN_ZHANXIAN_PILL,
            HUJIE_ZIXIAO_PILL,
            XUANWU_HUDUN_PILL,
            BIDU_QINGLIAN_PILL,
            BINGXIN_BIHUO_PILL,
            JINGANG_BUMIE_PILL,
            TAIYI_DUJIE_PILL,
            NINGSHEN_QINGXIN_PILL,
            YUFENG_QINGLING_PILL,
            GUIYING_HUANBU_PILL,
            MINGMU_DONGCHA_PILL,
            SUISHUI_LIUYUN_PILL,
            LINGTAI_WUDAO_PILL,
            CUISHENG_LINGLU_PILL,
            FENGNIAN_SHUANGSUI_PILL,
            LIANXI_YINNI_PILL,
            JINDAN_LUHUO_PILL,
            XUNMAI_CAIYU_PILL,
            GUIXU_HUICHENG_PILL,
            ALCHEMY_SPIRIT_ASH,
            SAINT_SUMMON_INCENSE
    );

    private PenglaiPillItems() {
    }

    private static int grantStageRatioExp(ServerPlayer player, double ratio, int minExp, int maxExp) {
        CultivationData data = PenglaiAttachments.get(player);
        int req = Math.max(1, data.stage().requiredExp());
        int gain = Math.max(minExp, Math.min(maxExp, (int) Math.round(req * ratio)));
        CultivationService.addExp(player, gain);
        return gain;
    }

    private static void performGuixuReturn(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Optional<RiftIndexSavedData.RiftEntry> nearest =
                RiftIndexSavedData.get(serverLevel).findNearest(player.blockPosition(), 4096);
        if (nearest.isPresent()) {
            BlockPos dest = nearest.get().pos();
            player.teleportTo(serverLevel, dest.getX() + 0.5, dest.getY() + 1.0, dest.getZ() + 0.5,
                    player.getYRot(), player.getXRot());
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable("notice.penglai.pill.guixu_rift"));
            return;
        }
        ServerLevel respawnLevel = player.server.getLevel(player.getRespawnDimension());
        if (respawnLevel == null) {
            respawnLevel = player.server.overworld();
        }
        BlockPos target = player.getRespawnPosition();
        if (target == null) {
            target = respawnLevel.getSharedSpawnPos();
        }
        player.teleportTo(respawnLevel, target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5,
                player.getYRot(), player.getXRot());
        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                Component.translatable("notice.penglai.pill.guixu_spawn"));
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> allItems() {
        return ALL_ITEMS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        // 36 丹药名称
        addName(zh, en, "minor_poe_pill", "小破厄丹", "Minor Barrier-Breaking Pill");
        addName(zh, en, "major_poe_pill", "大破厄丹", "Major Barrier-Breaking Pill");
        addName(zh, en, "supreme_poe_pill", "极品破厄丹", "Supreme Barrier-Breaking Pill");
        addName(zh, en, "juling_peiyuan_pill", "聚灵培元丹", "Spirit-Gathering Pill");
        addName(zh, en, "yunling_qi_pill", "蕴灵启脉丹", "Qi-Awakening Pill");
        addName(zh, en, "jiuzhuan_jindan_pill", "九转紫金丹", "Nine-Turn Golden Pill");

        addName(zh, en, "rejuvenation_jade_pill", "回春玉露丹", "Rejuvenation Jade Pill");
        addName(zh, en, "guiyuan_dahuan_pill", "归元大还丹", "Guiyuan Great Restoration Pill");
        addName(zh, en, "qinglu_zhixue_pill", "青露止血丹", "Green-Dew Hemostatic Pill");
        addName(zh, en, "shengji_xuemai_pill", "生肌续脉丹", "Flesh-Mending Pulse Pill");
        addName(zh, en, "baisui_changsheng_pill", "百岁长生丹", "Longevity Vitality Pill");
        addName(zh, en, "niepan_zaohua_pill", "涅槃造化丹", "Nirvana Creation Pill");

        addName(zh, en, "longxiang_duanti_pill", "龙象锻体丹", "Dragon-Elephant Body Pill");
        addName(zh, en, "gengjin_fengmang_pill", "庚金锋芒丹", "Gengjin Razor-Edge Pill");
        addName(zh, en, "chiyan_fensui_pill", "赤炎焚髓丹", "Blazing Marrow Pill");
        addName(zh, en, "xuanbing_ningsha_pill", "玄冰凝煞丹", "Profound Frost-Spirit Pill");
        addName(zh, en, "kuangzhan_xuelong_pill", "狂战血龙丹", "Blood-Dragon Berserk Pill");
        addName(zh, en, "pojun_zhanxian_pill", "破军斩仙丹", "Army-Breaking Slaying Pill");

        addName(zh, en, "hujie_zixiao_pill", "护劫紫霄丹", "Purple-Sky Tribulation Pill");
        addName(zh, en, "xuanwu_hudun_pill", "玄武护体丹", "Xuanwu Aegis Pill");
        addName(zh, en, "bidu_qinglian_pill", "辟毒青莲丹", "Antivenom Lotus Pill");
        addName(zh, en, "bingxin_bihuo_pill", "冰心避火丹", "Ice-Heart Fireward Pill");
        addName(zh, en, "jingang_bumie_pill", "金刚不灭丹", "Vajra Indestructible Pill");
        addName(zh, en, "taiyi_dujie_pill", "太乙渡劫仙丹", "Taiyi Tribulation Immortal Pill");

        addName(zh, en, "ningshen_qingxin_pill", "凝神清心丹", "Clearmind Focus Pill");
        addName(zh, en, "yufeng_qingling_pill", "御风轻灵丹", "Wind-Riding Nimble Pill");
        addName(zh, en, "guiying_huanbu_pill", "鬼影幻步丹", "Phantom-Step Evasion Pill");
        addName(zh, en, "mingmu_dongcha_pill", "明目洞察丹", "Spirit-Sight Insight Pill");
        addName(zh, en, "suishui_liuyun_pill", "随水流云丹", "Tide-Gliding Pill");
        addName(zh, en, "lingtai_wudao_pill", "灵台悟道丹", "Dao-Enlightenment Pill");

        addName(zh, en, "cuisheng_linglu_pill", "催生灵露丸", "Growth-Dew Pellet");
        addName(zh, en, "fengnian_shuangsui_pill", "丰年双穗丹", "Bountiful Double-Harvest Pill");
        addName(zh, en, "lianxi_yinni_pill", "敛息隐匿丹", "Breath-Concealing Pill");
        addName(zh, en, "jindan_luhuo_pill", "金丹炉火丸", "Golden-Furnace Mastery Pill");
        addName(zh, en, "xunmai_caiyu_pill", "寻脉采玉丹", "Vein-Seeker Mining Pill");
        addName(zh, en, "guixu_huicheng_pill", "归墟引渡丹", "Rift-Return Passage Pill");

        addName(zh, en, "alchemy_spirit_ash", "灵丹残灰", "Alchemy Spirit Ash");
        addName(zh, en, "saint_summon_incense", "召圣香", "Saint-Summoning Incense");

        // 36 丹药极简双语 Tooltip (中文严格 <= 16 字)
        addTip(zh, en, "minor_poe", "5分钟破除仙台以下灵气门槛", "5m: Bypass spirit density gate below Xiantai.");
        addTip(zh, en, "major_poe", "5分钟破除化龙晋仙一门槛", "5m: Bypass Hualong to Xiantai-I density gate.");
        addTip(zh, en, "supreme_poe", "破仙二门槛，渡劫雷伤-15%", "5m: Bypass Xiantai-II gate; -15% tribulation dmg.");
        addTip(zh, en, "juling_peiyuan", "立得修为，3分钟吐纳+50%", "Gain 450-12000 Exp + 3m passive Qi +50%.");
        addTip(zh, en, "yunling_qi", "小幅增修为，2分钟吐纳+30%", "Gain 160-1800 Exp + 2m passive Qi +30%.");
        addTip(zh, en, "jiuzhuan_jindan", "大增修为，5分钟吐纳+80%", "Gain 2500-24000 Exp + 5m passive Qi +80%.");

        addTip(zh, en, "rejuvenation_jade", "0.4秒瞬回50%血并强再生", "0.4s use: Restore 50% HP + Regen II.");
        addTip(zh, en, "guiyuan_dahuan", "瞬回满血，净负面并缩冷却", "Restore 100% HP, cleanse all & reset 1 art CD.");
        addTip(zh, en, "qinglu_zhixue", "瞬回25%气血并解除流血中毒", "Restore 6 + 25% HP; cures bleed and poison.");
        addTip(zh, en, "shengji_xuemai", "速回38%血，附6点护盾再生", "0.5s use: Restore 8+38% HP, 6-HP shield & Regen II.");
        addTip(zh, en, "baisui_changsheng", "回35%血，90秒缓回并增疗", "Restore 35% HP; 90s 1 HP/s regen & +20% heal recv.");
        addTip(zh, en, "niepan_zaohua", "速回65%血，60秒免死一次", "0.4s use: +65% HP & 60s lethal-blow cheat death.");

        addTip(zh, en, "longxiang_duanti", "5分钟增血10点，增攻加韧性", "5m: +10 Max HP, +15% ATK, +4 Tough, +50% KB Res.");
        addTip(zh, en, "gengjin_fengmang", "3分钟兵刃与神通增伤并破甲", "3m: +15% melee/weapon-art dmg & 12% armor pierce.");
        addTip(zh, en, "chiyan_fensui", "3分钟火雷术法+20%并附灼烧", "3m: +20% Fire/Thunder art dmg and spirit burn.");
        addTip(zh, en, "xuanbing_ningsha", "3分钟水冰风术+20%并冻缓", "3m: +20% Water/Ice/Wind art dmg and 30% slow.");
        addTip(zh, en, "kuangzhan_xuelong", "90秒攻速+25%并吸血，微易伤", "90s: +25% AS & 8% melee leech; +10% dmg taken.");
        addTip(zh, en, "pojun_zhanxian", "2分钟高破甲，破盾破灵核增伤", "2m: 25% armor pierce, +50% vs shields/cores, +20% crit.");

        addTip(zh, en, "hujie_zixiao", "3分钟减雷法伤，挡三道劫雷", "3m: -25% lightning/magic dmg; 3x 12-HP thunder wards.");
        addTip(zh, en, "xuanwu_hudun", "3分钟加甲加韧，立凝12点盾", "3m: +4 Armor, +3 Tough, instant 12-HP shield.");
        addTip(zh, en, "bidu_qinglian", "净毒抗凋零，5分钟百毒不侵", "Cleanses & grants 5m immunity to Poison/Wither/Weakness.");
        addTip(zh, en, "bingxin_bihuo", "5分钟抗火，大幅削弱活炼灼烧", "5m Fire Immunity; -40% Live-Refining burn & +1.5s escape.");
        addTip(zh, en, "jingang_bumie", "2分钟减伤15%，防单次重击秒杀", "2m: 15% DR; caps single-hit damage at 45% Max HP.");
        addTip(zh, en, "taiyi_dujie", "3分钟减劫雷真伤，受雷回血", "3m: -20% tribulation true dmg; heal 6 HP after each bolt.");

        addTip(zh, en, "ningshen_qingxin", "5分钟缩冷却18%并增炼丹率", "5m: -18% Art CD, +5% Alchemy rate, immune to Blindness.");
        addTip(zh, en, "yufeng_qingling", "4分钟提速25%，轻身减摔伤", "4m: +25% move speed, Jump Boost I, -60% fall dmg.");
        addTip(zh, en, "guiying_huanbu", "3分钟25%避弹，受击瞬时加速", "3m: 25% projectile dodge; brief +40% speed when hit.");
        addTip(zh, en, "mingmu_dongcha", "5分钟夜视并感知32格内灵药", "5m Night Vision & highlights nearby spirit/immortal herbs.");
        addTip(zh, en, "suishui_liuyun", "5分钟水下呼吸，涉水疾行速掘", "5m Water Breathing, +45% swim speed & full aqua mining.");
        addTip(zh, en, "lingtai_wudao", "3分钟全冷却-25%，神通免耐久", "3m: -25% all Art/Weapon-Art CD & zero durability cost.");

        addTip(zh, en, "cuisheng_linglu", "右键药田催熟，或吞服增采药", "Right-click crops to boost growth, or eat for +25% wild yield.");
        addTip(zh, en, "fengnian_shuangsui", "5分钟药田丰收，增双株仙药率", "5m: +1 farm herb harvest & +25% double immortal herb chance.");
        addTip(zh, en, "lianxi_yinni", "3分钟敛息避怪，出招后显形", "3m: -55% mob aggro detection range (breaks on attack).");
        addTip(zh, en, "jindan_luhuo", "5分钟炼丹率+12%并保稀有主药", "5m: +12% Alchemy success & 85% rare primary refund on fail.");
        addTip(zh, en, "xunmai_caiyu", "5分钟急迫II，挖灵石矿增产", "5m Haste II & +30% bonus Spirit Stone drop when mining ore.");
        addTip(zh, en, "guixu_huicheng", "脱战引导传回最近裂缝或归处", "Out-of-combat 1.6s channel to warp to nearest rift or spawn.");

        zh.accept("tooltip.penglai.pill.cooldown", "冷却：%s 秒");
        en.accept("tooltip.penglai.pill.cooldown", "Cooldown: %ss");
        zh.accept("tooltip.penglai.pill.shift_hint", "满饱食度与活炼囚禁期间均可直接吞服（读条 %s 秒）");
        en.accept("tooltip.penglai.pill.shift_hint", "Usable at full hunger or inside Live Refining (%ss channel)");

        zh.accept("tooltip.penglai.alchemy_spirit_ash", "灵丹余烬 · 催熟药田或炼化 +40 修为");
        en.accept("tooltip.penglai.alchemy_spirit_ash", "Alchemy Ash · Boost crop or refine +40 Exp");
        zh.accept("tooltip.penglai.alchemy_spirit_ash.detail", "右键药田作物加速复生，或长按吸纳 40 修为");
        en.accept("tooltip.penglai.alchemy_spirit_ash.detail", "Right-click crops to speed growth, or hold RC for +40 Exp.");
        zh.accept("tooltip.penglai.saint_summon_incense", "仙殿召圣 · 唤醒真龙圣药");
        en.accept("tooltip.penglai.saint_summon_incense", "Saint Incense · Summons Zhenlong");
        zh.accept("tooltip.penglai.saint_summon_incense.detail", "于蓬莱仙殿青玉香炉附近右键燃香重新唤醒真龙");
        en.accept("tooltip.penglai.saint_summon_incense.detail", "Use near the Jade Incense Censer in the Immortal Palace.");

        zh.accept("notice.penglai.pill.poe", "破厄药力已起（%s 阶），5 分钟内突破豁免灵气门槛");
        en.accept("notice.penglai.pill.poe", "Barrier-breaking effect (Tier %s) active for 5m");
        zh.accept("notice.penglai.pill.exp_gain", "丹药化开：修为 +%s");
        en.accept("notice.penglai.pill.exp_gain", "Pill absorbed: +%s Exp");
        zh.accept("notice.penglai.pill.hujie", "紫霄御雷体已启！3 分钟内抵御雷劫");
        en.accept("notice.penglai.pill.hujie", "Purple-Sky Ward active for 3m");
        zh.accept("notice.penglai.pill.nirvana_saved", "涅槃印触发！免除致死一击并重塑三成生机");
        en.accept("notice.penglai.pill.nirvana_saved", "Nirvana Mark triggered! Survived lethal blow at 30% HP");
        zh.accept("notice.penglai.pill.lianxi_broken", "主动出招，敛息隐匿已提前解除");
        en.accept("notice.penglai.pill.lianxi_broken", "Concealment broken upon attacking");
        zh.accept("notice.penglai.pill.guixu_combat", "受击后 5 秒内无法引导归墟引渡丹");
        en.accept("notice.penglai.pill.guixu_combat", "Cannot channel Rift-Return Pill within 5s of taking damage");
        zh.accept("notice.penglai.pill.guixu_rift", "归墟引渡，已传回最近空间裂缝");
        en.accept("notice.penglai.pill.guixu_rift", "Returned to the nearest space rift");
        zh.accept("notice.penglai.pill.guixu_spawn", "归墟引渡，已传回重生归处");
        en.accept("notice.penglai.pill.guixu_spawn", "Returned to your respawn point");

        zh.accept("message.penglai.pill.cuisheng_boosted", "灵露催生，药田进度已推进至 %s%%");
        en.accept("message.penglai.pill.cuisheng_boosted", "Growth Dew applied; crop progress is now %s%%");
        zh.accept("message.penglai.ash.boosted", "撒入灵丹残灰，药田进度已推进至 %s%%");
        en.accept("message.penglai.ash.boosted", "Spirit Ash applied; growth is now %s%%");
        zh.accept("message.penglai.incense.wrong_place", "请在蓬莱仙殿青玉香炉附近燃起召圣香");
        en.accept("message.penglai.incense.wrong_place", "Use near the Jade Incense Censer in the Immortal Palace");
        zh.accept("message.penglai.incense.summoned", "青烟缭绕，真龙自仙殿苍穹降临！");
        en.accept("message.penglai.incense.summoned", "Incense rises—Zhenlong descends upon the Immortal Palace!");
        zh.accept("message.penglai.incense.already_present", "仙殿附近已有真龙坐镇，无需重召");
        en.accept("message.penglai.incense.already_present", "Zhenlong is already present near the palace");
    }

    private static void addName(BiConsumer<String, String> zh, BiConsumer<String, String> en,
                                String id, String zhName, String enName) {
        zh.accept("item.penglai." + id, zhName);
        en.accept("item.penglai." + id, enName);
    }

    private static void addTip(BiConsumer<String, String> zh, BiConsumer<String, String> en,
                               String key, String zhTip, String enTip) {
        zh.accept("tooltip.penglai.pill." + key, zhTip);
        en.accept("tooltip.penglai.pill." + key, enTip);
    }
}
