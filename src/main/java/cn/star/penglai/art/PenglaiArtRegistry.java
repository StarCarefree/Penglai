package cn.star.penglai.art;

import cn.star.penglai.Penglai;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public final class PenglaiArtRegistry {
    // 道宫 6 门小法术
    public static final ResourceLocation YULEI_SHU = Penglai.id("yulei_shu");
    public static final ResourceLocation SHENHUO_JUE = Penglai.id("shenhuo_jue");
    public static final ResourceLocation LUOSHUI_FU = Penglai.id("luoshui_fu");
    public static final ResourceLocation QINGFENG_REN = Penglai.id("qingfeng_ren");
    public static final ResourceLocation HUICHUN_LU = Penglai.id("huichun_lu");
    public static final ResourceLocation XUANSHI_ZHANG = Penglai.id("xuanshi_zhang");

    // 四极 5 门武器烙印神通
    public static final ResourceLocation JIYI_ZHAN = Penglai.id("jiyi_zhan");
    public static final ResourceLocation LUANGU_AXE = Penglai.id("luangu_axe");
    public static final ResourceLocation LIUYUN_CI = Penglai.id("liuyun_ci");
    public static final ResourceLocation ZHENYUE_BENG = Penglai.id("zhenyue_beng");
    public static final ResourceLocation QINGLIAN_HUIFENG = Penglai.id("qinglian_huifeng");

    // 化龙 6 门高阶术法
    public static final ResourceLocation DOUZHAN_SHENGFA = Penglai.id("douzhan_shengfa");
    public static final ResourceLocation LIANGYI_SWORD_ARRAY = Penglai.id("liangyi_sword_array");
    public static final ResourceLocation QIUTIAN_FINGER = Penglai.id("qiutian_finger");
    public static final ResourceLocation WANXIAN_LAICHAO = Penglai.id("wanxian_laichao");
    public static final ResourceLocation XUANBING_FENGCHUAN = Penglai.id("xuanbing_fengchuan");
    public static final ResourceLocation LIHUO_FENKONG = Penglai.id("lihuo_fenkong");

    // 仙台 8 门全服唯一仙术池（4法则 + 4天象）
    public static final ResourceLocation DINGXIAN_SHU = Penglai.id("dingxian_shu");
    public static final ResourceLocation SUSHI_GUIYUAN = Penglai.id("sushi_guiyuan");
    public static final ResourceLocation DUANYIN_ZHANGUO = Penglai.id("duanyin_zhanguo");
    public static final ResourceLocation SUODI_CHENGCUN = Penglai.id("suodi_chengcun");
    public static final ResourceLocation JIUXIAO_THUNDER = Penglai.id("jiuxiao_thunder");
    public static final ResourceLocation CANGHAI_FUTIAN = Penglai.id("canghai_futian");
    public static final ResourceLocation XINGHE_QINGXIE = Penglai.id("xinghe_qingxie");
    public static final ResourceLocation QINGLIAN_JINGSHI = Penglai.id("qinglian_jingshi");

    // 特殊秘术 1 门
    public static final ResourceLocation XUSHEN_SHU = Penglai.id("xushen_shu");

    private static final Map<ResourceLocation, AbstractPenglaiArt> ARTS = new LinkedHashMap<>();
    private static final Map<ArtTier, List<ResourceLocation>> BY_TIER = new EnumMap<>(ArtTier.class);

    static {
        for (ArtTier tier : ArtTier.values()) {
            BY_TIER.put(tier, new ArrayList<>());
        }

        // 道宫 6 门
        registerArt(YULEI_SHU, ArtTier.DAOGONG_MINOR, 160, 0, 0xFF8BE8FF,
                "御雷术", "Thunder Control Art",
                "锁定18格引落清雷，对水中目标增伤并麻痹减速", "Strikes target within 18m with a clear lightning bolt; +25% in water.",
                ArtExecutionHandler::castYuleiShu);
        registerArt(SHENHUO_JUE, ArtTier.DAOGONG_MINOR, 140, 0, 0xFFFF8F52,
                "神火诀", "Divine Flame Art",
                "扇形射出三缕灵火羽弹，造成灵火灼烧", "Launches a fan of 3 spirit flame plumes that ignite foes.",
                ArtExecutionHandler::castShenhuoJue);
        registerArt(LUOSHUI_FU, ArtTier.DAOGONG_MINOR, 240, 0, 0xFF7FDAD2,
                "洛水赋", "Luoshui Ode",
                "瞬回生命、凝水灵护盾并荡开周围敌军", "Heals, grants a water shield, and pushes nearby foes back.",
                ArtExecutionHandler::castLuoshuiFu);
        registerArt(QINGFENG_REN, ArtTier.DAOGONG_MINOR, 120, 0, 0xFFA2E8D8,
                "青风刃", "Azure Gale Blades",
                "斩出两道穿透性微弧青风刃", "Slices two piercing azure wind blades ahead.",
                ArtExecutionHandler::castQingfengRen);
        registerArt(HUICHUN_LU, ArtTier.DAOGONG_MINOR, 280, 0, 0xFF86E89B,
                "回春露", "Rejuvenation Dew",
                "凝聚玉露恢复20%生命并附温和再生", "Restores 20% HP and applies gentle regeneration.",
                ArtExecutionHandler::castHuichunLu);
        registerArt(XUANSHI_ZHANG, ArtTier.DAOGONG_MINOR, 260, 0, 0xFF9AC0B8,
                "玄石障", "Profound Stone Ward",
                "前方立起三块青石虚影碑障，阻挡投射物并护体", "Raises 3 jade-stone phantom wards blocking projectiles.",
                ArtExecutionHandler::castXuanshiZhang);

        // 四极 5 门武器烙印神通（物理兵刃技，100%穿透寂法体）
        registerArt(JIYI_ZHAN, ArtTier.SIJI_WEAPON, 180, 2, 0xFFEAF7F2,
                "极易斩", "Jiyi Slash",
                "300%攻击力直线穿透剑气（穿透衰减30%）", "300% ATK piercing crescent sword wave.",
                ArtExecutionHandler::castJiyiZhan);
        registerArt(LUANGU_AXE, ArtTier.SIJI_WEAPON, 440, 5, 0xFFE6BE6B,
                "乱古一斧", "Luangu Sundering Axe",
                "蓄势0.6s斩出500%攻击力裂波并眩晕（Boss衰减1s）", "Charges 0.6s for a 500% ATK wave and stun (reduced on bosses).",
                ArtExecutionHandler::castLuanguAxe);
        registerArt(LIUYUN_CI, ArtTier.SIJI_WEAPON, 200, 2, 0xFFD9F3F0,
                "流云刺", "Flowing Cloud Thrust",
                "疾突7格造成260%攻击力伤害，破盾并附流血", "Dashes 7m for 260% ATK, breaks shields and inflicts bleed.",
                ArtExecutionHandler::castLiuyunCi);
        registerArt(ZHENYUE_BENG, ArtTier.SIJI_WEAPON, 260, 3, 0xFF9ED4C2,
                "镇岳崩", "Mountain-Quelling Rend",
                "1s减伤架招并震出240%攻击力破甲波纹", "1s parry stance then releases a 240% ATK armor-breaking quake.",
                ArtExecutionHandler::castZhenyueBeng);
        registerArt(QINGLIAN_HUIFENG, ArtTier.SIJI_WEAPON, 280, 3, 0xFF7CE0BD,
                "青莲回锋", "Azure Lotus Returning Edge",
                "唤五柄青莲飞剑护身6s，减伤远程并自动斩击", "Summons 5 orbiting lotus blades for 6s.",
                ArtExecutionHandler::castQinglianHuifeng);

        // 化龙 6 门高阶术法
        registerArt(DOUZHAN_SHENGFA, ArtTier.HUALONG_HIGH, 320, 0, 0xFFF2C85B,
                "斗战圣法", "Fighting Saint Art",
                "战意燃体10s（全伤+25%）并砸落演化金光圣印", "10s +25% DMG aura and drops a golden saint seal.",
                ArtExecutionHandler::castDouzhanShengfa);
        registerArt(LIANGYI_SWORD_ARRAY, ArtTier.HUALONG_HIGH, 400, 0, 0xFFDAEBF5,
                "两仪剑阵", "Two-Polarity Sword Array",
                "展开6.5格太极剑阵4s，八段剑影绞杀并减速", "4s taiji sword array dealing 8 waves and slowing foes.",
                ArtExecutionHandler::castLiangyiSwordArray);
        registerArt(QIUTIAN_FINGER, ArtTier.HUALONG_HIGH, 440, 0, 0xFF83DEC2,
                "囚天指", "Heaven-Imprisoning Finger",
                "延迟0.6s垂天巨指按落，半穿甲重伤并禁空定身", "Drops a colossal jade finger suppressing flight and movement.",
                ArtExecutionHandler::castQiutianFinger);
        registerArt(WANXIAN_LAICHAO, ArtTier.HUALONG_HIGH, 600, 0, 0xFFF7DC8B,
                "万仙来朝", "Ten Thousand Immortals Pay Homage",
                "展开10格玉金大阵10s：攻击+25%、减伤20%、加速冷却", "10s golden domain buffing allies and hastening cooldowns.",
                ArtExecutionHandler::castWanxianLaichao);
        registerArt(XUANBING_FENGCHUAN, ArtTier.HUALONG_HIGH, 320, 0, 0xFF9BE7FF,
                "玄冰封川", "Profound Ice Sealing River",
                "沿直线依次绽放五朵寒玉冰莲，重伤并深度冻缓", "Blooms 5 frost jade lotuses ahead, chilling foes.",
                ArtExecutionHandler::castXuanbingFengchuan);
        registerArt(LIHUO_FENKONG, ArtTier.HUALONG_HIGH, 340, 0, 0xFFFF7A3B,
                "离火焚空", "Vermilion Fire Scorching Sky",
                "展开赤金火凤双翼向前席卷18格并留离火带", "Sweeps blazing phoenix wings 18m leaving a burning trail.",
                ArtExecutionHandler::castLihuoFenkong);

        // 仙台 8 门全服唯一仙术池（4法则 + 4天象）
        registerArt(DINGXIAN_SHU, ArtTier.XIANTAI_IMMORTAL, 900, 0, 0xFFE9F2FF,
                "定仙术", "Immortal-Freezing Art",
                "绝对时停定身（常规5s/Boss3.2s），无视霸体与寂法体", "Absolute stasis ignoring super-armor and spell immunity.",
                ArtExecutionHandler::castDingxianShu);
        registerArt(SUSHI_GUIYUAN, ArtTier.XIANTAI_IMMORTAL, 1000, 0, 0xFFFFE59E,
                "溯时归元", "Time-Reversal Origin",
                "回溯至近5s生命峰值（保底35%），净化负面并减半其他CD", "Restores peak HP from last 5s, cleanses, halves other CDs.",
                ArtExecutionHandler::castSushiGuiyuan);
        registerArt(DUANYIN_ZHANGUO, ArtTier.XIANTAI_IMMORTAL, 840, 0, 0xFFE6E9F5,
                "断因斩果", "Karma-Severing Slash",
                "无视护甲与寂法体的因果必中真伤斩，封锁回血8s", "Guaranteed true-damage cut blocking all healing for 8s.",
                ArtExecutionHandler::castDuanyinZhanguo);
        registerArt(SUODI_CHENGCUN, ArtTier.XIANTAI_IMMORTAL, 560, 0, 0xFF8BEAD8,
                "缩地成寸", "Folded-Earth Step",
                "瞬移24格留空间折痕合拢割裂，获2s虚化免伤与暴击窗", "Blinks 24m with a closing spatial rift and 2s phasing.",
                ArtExecutionHandler::castSuodiChengcun);
        registerArt(JIUXIAO_THUNDER, ArtTier.XIANTAI_IMMORTAL, 1000, 0, 0xFFC599FF,
                "九霄引雷诀", "Nine-Heavens Thunder Call",
                "聚起紫霄劫云降下十道九霄神雷洗地，雨中友军缓回", "Summons a violet thundercloud with 10 heaven strikes.",
                ArtExecutionHandler::castJiuxiaoThunder);
        registerArt(CANGHAI_FUTIAN, ArtTier.XIANTAI_IMMORTAL, 720, 0, 0xFF4CD6C8,
                "沧海覆天印", "Ocean-Overturning Seal",
                "召百尺碧青云涛巨浪推进22格，碾压破甲并强击退", "Pushes a colossal jade tidal wave crushing and breaking armor.",
                ArtExecutionHandler::castCanghaiFutian);
        registerArt(XINGHE_QINGXIE, ArtTier.XIANTAI_IMMORTAL, 1000, 0, 0xFF9EC5FF,
                "星河倾泻", "Star-River Cascade",
                "倾泻二十四柄星辰光剑雨覆压半径11格区域", "Rains 24 astral swords across an 11m star-river dome.",
                ArtExecutionHandler::castXingheQingxie);
        registerArt(QINGLIAN_JINGSHI, ArtTier.XIANTAI_IMMORTAL, 960, 0, 0xFF7CE8C5,
                "青莲净世", "Azure Lotus World Purification",
                "十二品玉青莲台绽放8s：净伤破甲敌军、治愈净化友军", "12-petal jade lotus purifying foes and healing allies for 8s.",
                ArtExecutionHandler::castQinglianJingshi);

        // 特殊秘术 1 门
        registerArt(XUSHEN_SHU, ArtTier.SPECIAL_SECRET, 400, 0, 0xFFD98CEB,
                "虚神术", "Void-Spirit Enslaving Art",
                "对血量≤20%的仙二圣药施放缔结护道奴仆（或渡劫献祭）", "Binds a <=20% HP Xiantai-II Saint herb as a guardian servant.",
                ArtExecutionHandler::castXushenShu);
    }

    private PenglaiArtRegistry() {
    }

    private static void registerArt(ResourceLocation id,
                                    ArtTier tier,
                                    int cooldownTicks,
                                    int durabilityCost,
                                    int accentColor,
                                    String zhName,
                                    String enName,
                                    String zhDesc,
                                    String enDesc,
                                    Predicate<ServerPlayer> handler) {
        AbstractPenglaiArt art = new AbstractPenglaiArt(id, tier, cooldownTicks, durabilityCost, accentColor, zhName, enName, zhDesc, enDesc) {
            @Override
            public boolean execute(ServerPlayer caster) {
                return handler.test(caster);
            }
        };
        ARTS.put(id, art);
        BY_TIER.get(tier).add(id);
    }

    public static Optional<AbstractPenglaiArt> get(ResourceLocation id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(ARTS.get(id));
    }

    public static Collection<AbstractPenglaiArt> all() {
        return Collections.unmodifiableCollection(ARTS.values());
    }

    public static List<ResourceLocation> getIdsByTier(ArtTier tier) {
        return Collections.unmodifiableList(BY_TIER.getOrDefault(tier, List.of()));
    }

    public static int size() {
        return ARTS.size();
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("art_tier.penglai.daogong_minor", "道宫 · 小法术");
        en.accept("art_tier.penglai.daogong_minor", "Daogong Minor Art");
        zh.accept("art_tier.penglai.siji_weapon", "四极 · 武器神通");
        en.accept("art_tier.penglai.siji_weapon", "Siji Weapon Art");
        zh.accept("art_tier.penglai.hualong_high", "化龙 · 高阶术法");
        en.accept("art_tier.penglai.hualong_high", "Hualong High Art");
        zh.accept("art_tier.penglai.xiantai_immortal", "仙台 · 唯一仙术");
        en.accept("art_tier.penglai.xiantai_immortal", "Xiantai Unique Immortal Art");
        zh.accept("art_tier.penglai.special_secret", "仙殿 · 传承秘术");
        en.accept("art_tier.penglai.special_secret", "Secret Dao Art");

        for (AbstractPenglaiArt art : ARTS.values()) {
            zh.accept(art.translationKey(), art.zhName());
            en.accept(art.translationKey(), art.enName());
            zh.accept(art.descTranslationKey(), art.zhDesc());
            en.accept(art.descTranslationKey(), art.enDesc());
        }
    }
}
