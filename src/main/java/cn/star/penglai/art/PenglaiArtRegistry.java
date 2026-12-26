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
    // 既有 26 门静态 ID 常量（100% 兼容）
    public static final ResourceLocation YULEI_SHU = Penglai.id("yulei_shu");
    public static final ResourceLocation SHENHUO_JUE = Penglai.id("shenhuo_jue");
    public static final ResourceLocation LUOSHUI_FU = Penglai.id("luoshui_fu");
    public static final ResourceLocation QINGFENG_REN = Penglai.id("qingfeng_ren");
    public static final ResourceLocation HUICHUN_LU = Penglai.id("huichun_lu");
    public static final ResourceLocation XUANSHI_ZHANG = Penglai.id("xuanshi_zhang");

    public static final ResourceLocation JIYI_ZHAN = Penglai.id("jiyi_zhan");
    public static final ResourceLocation LUANGU_AXE = Penglai.id("luangu_axe");
    public static final ResourceLocation LIUYUN_CI = Penglai.id("liuyun_ci");
    public static final ResourceLocation ZHENYUE_BENG = Penglai.id("zhenyue_beng");
    public static final ResourceLocation QINGLIAN_HUIFENG = Penglai.id("qinglian_huifeng");

    public static final ResourceLocation DOUZHAN_SHENGFA = Penglai.id("douzhan_shengfa");
    public static final ResourceLocation LIANGYI_SWORD_ARRAY = Penglai.id("liangyi_sword_array");
    public static final ResourceLocation QIUTIAN_FINGER = Penglai.id("qiutian_finger");
    public static final ResourceLocation WANXIAN_LAICHAO = Penglai.id("wanxian_laichao");
    public static final ResourceLocation XUANBING_FENGCHUAN = Penglai.id("xuanbing_fengchuan");
    public static final ResourceLocation LIHUO_FENKONG = Penglai.id("lihuo_fenkong");

    public static final ResourceLocation DINGXIAN_SHU = Penglai.id("dingxian_shu");
    public static final ResourceLocation SUSHI_GUIYUAN = Penglai.id("sushi_guiyuan");
    public static final ResourceLocation DUANYIN_ZHANGUO = Penglai.id("duanyin_zhanguo");
    public static final ResourceLocation SUODI_CHENGCUN = Penglai.id("suodi_chengcun");
    public static final ResourceLocation JIUXIAO_THUNDER = Penglai.id("jiuxiao_thunder");
    public static final ResourceLocation CANGHAI_FUTIAN = Penglai.id("canghai_futian");
    public static final ResourceLocation XINGHE_QINGXIE = Penglai.id("xinghe_qingxie");
    public static final ResourceLocation QINGLIAN_JINGSHI = Penglai.id("qinglian_jingshi");

    public static final ResourceLocation XUSHEN_SHU = Penglai.id("xushen_shu");

    private static final Map<ResourceLocation, AbstractPenglaiArt> ARTS = new LinkedHashMap<>(160);
    private static final Map<ArtTier, List<ResourceLocation>> BY_TIER = new EnumMap<>(ArtTier.class);

    static {
        for (ArtTier tier : ArtTier.values()) {
            BY_TIER.put(tier, new ArrayList<>());
        }

        // 道宫 · 小法术（30 门 = 既有 6 + 新增 24）
        registerArt(YULEI_SHU, ArtTier.DAOGONG_MINOR, 160, 0, 0xFF8BE8FF,
                "御雷术", "Thunder Control Art",
                "18格引雷，涉水增伤并麻痹", "Strikes within 18m; +25% dmg in water and briefly slows.",
                ArtExecutionHandler::castYuleiShu);
        registerArt(SHENHUO_JUE, ArtTier.DAOGONG_MINOR, 140, 0, 0xFFFF8F52,
                "神火诀", "Divine Flame Art",
                "扇射三缕灵火，灼烧前方敌军", "Fires a 3-plume spirit flame fan that ignites foes.",
                ArtExecutionHandler::castShenhuoJue);
        registerArt(LUOSHUI_FU, ArtTier.DAOGONG_MINOR, 240, 0, 0xFF7FDAD2,
                "洛水赋", "Luoshui Ode",
                "回血凝水盾，震退周身敌军", "Heals, grants a water shield, and pushes nearby foes.",
                ArtExecutionHandler::castLuoshuiFu);
        registerArt(QINGFENG_REN, ArtTier.DAOGONG_MINOR, 120, 0, 0xFFA2E8D8,
                "青风刃", "Azure Gale Blades",
                "连斩两道青风刃穿透前方", "Launches two piercing azure wind blades ahead.",
                ArtExecutionHandler::castQingfengRen);
        registerArt(HUICHUN_LU, ArtTier.DAOGONG_MINOR, 280, 0, 0xFF86E89B,
                "回春露", "Rejuvenation Dew",
                "凝玉露回20%生命并持续再生", "Restores 20% Max HP and grants brief Regeneration II.",
                ArtExecutionHandler::castHuichunLu);
        registerArt(XUANSHI_ZHANG, ArtTier.DAOGONG_MINOR, 260, 0, 0xFF9AC0B8,
                "玄石障", "Profound Stone Ward",
                "立青石碑障挡弹道并小幅护体", "Raises a 45-HP jade stone barrier blocking projectiles.",
                ArtExecutionHandler::castXuanshiZhang);

        reg("gengjin_jianzhi", ArtTier.DAOGONG_MINOR, 110, 0, 0xFFF5E6A8,
                "庚金剑指", "Gengjin Sword Finger",
                "点射极速金芒，无视部分护甲", "Fires a fast golden beam ignoring 25% armor.",
                ArtExecutionHandler::castGengjinJianzhi);
        reg("qingmu_fuling", ArtTier.DAOGONG_MINOR, 240, 0, 0xFF5CE07A,
                "青木缚灵", "Verdant Vine Bind",
                "灵藤破土伤敌，定身牵制目标", "Roots foes for 2s (slows bosses) with sprouting vines.",
                ArtExecutionHandler::castQingmuFuling);
        reg("xuanbing_ci", ArtTier.DAOGONG_MINOR, 130, 0, 0xFFA6ECFF,
                "玄冰刺", "Frost Spike Art",
                "射出寒玉冰棱，重创并冻缓", "Hurls a frost spike that chills and slows the target.",
                ArtExecutionHandler::castXuanbingCi);
        reg("yufeng_bu", ArtTier.DAOGONG_MINOR, 140, 0, 0xFFB8F5E6,
                "御风步", "Gale Step Art",
                "轻灵冲刺8格，提速并免摔伤", "Dashes 8.5m forward, boosting speed and negating fall dmg.",
                ArtExecutionHandler::castYufengBu);
        reg("xinghui_dan", ArtTier.DAOGONG_MINOR, 100, 0, 0xFFBFD4FF,
                "星辉弹", "Starlight Bolt",
                "微追踪星弹伤敌并标记微光", "Homing starlight bolt dealing damage and marking target.",
                ArtExecutionHandler::castXinghuiDan);
        reg("liuhuo_fu", ArtTier.DAOGONG_MINOR, 160, 0, 0xFFFF6B4A,
                "流火符", "Flowing Fire Talisman",
                "掷出灵符爆燃，小范围炸伤", "Throws an explosive fire talisman dealing small AoE dmg.",
                ArtExecutionHandler::castLiuhuoFu);
        reg("hanwu_yin", ArtTier.DAOGONG_MINOR, 200, 0, 0xFF8CD8E8,
                "寒雾引", "Chill Mist Pull",
                "散出寒雾伤敌，削弱敌方攻速", "Releases freezing mist that damages and slows enemy attacks.",
                ArtExecutionHandler::castHanwuYin);
        reg("jinzhong_hu", ArtTier.DAOGONG_MINOR, 300, 0, 0xFFF2CC66,
                "金钟护", "Golden Bell Ward",
                "凝10点金钟护盾，破盾反震", "Grants a 10-HP golden shield that pulses when broken.",
                ArtExecutionHandler::castJinzhongHu);
        reg("qingyin_zhen", ArtTier.DAOGONG_MINOR, 180, 0, 0xFFD4C2FF,
                "清音震", "Clear-Tone Pulse",
                "清音震荡周身，打断蓄力净目", "Sonic ring damages nearby foes, interrupts, clears blindness.",
                ArtExecutionHandler::castQingyinZhen);
        reg("dikun_ci", ArtTier.DAOGONG_MINOR, 150, 0, 0xFFC9A66B,
                "地坤刺", "Earth-Ridge Thorn",
                "地脉岩刺前突，伤敌并小挑飞", "Erupts a line of stone spikes knocking enemies upward.",
                ArtExecutionHandler::castDikunCi);
        reg("feiye_liu", ArtTier.DAOGONG_MINOR, 110, 0, 0xFF72D968,
                "飞叶流", "Razor Leaf Volley",
                "疾射四枚翠叶，灵巧连击目标", "Rapidly fires 4 razor leaves in a tight stream.",
                ArtExecutionHandler::castFeiyeLiu);
        reg("zidian_shan", ArtTier.DAOGONG_MINOR, 170, 0, 0xFFC98BFF,
                "紫电闪", "Violet Spark Flash",
                "后撤5格避锋，原处留雷炸裂", "Backsteps 5m while leaving a detonating lightning orb.",
                ArtExecutionHandler::castZidianShan);
        reg("yulu_jing", ArtTier.DAOGONG_MINOR, 260, 0, 0xFF9DF2D6,
                "玉露净", "Jade Dew Cleanse",
                "恢复5点生命，净化两项负面", "Restores 5 HP and cleanses up to 2 negative effects.",
                ArtExecutionHandler::castYuluJing);
        reg("powang_mou", ArtTier.DAOGONG_MINOR, 220, 0, 0xFFFFE885,
                "破妄眸", "True-Sight Gaze",
                "洞察周围生灵，下次攻击增伤", "Highlights foes within 24m, grants Night Vision & next-hit buff.",
                ArtExecutionHandler::castPowangMou);
        reg("yanxia_yin", ArtTier.DAOGONG_MINOR, 320, 0, 0xFFB6C8D9,
                "烟霞隐", "Mist-Glow Cloak",
                "烟霞敛息4秒，提速脱离锁定", "Cloaks in mist for 4s, shedding aggro and boosting speed.",
                ArtExecutionHandler::castYanxiaYin);
        reg("chiyan_huan", ArtTier.DAOGONG_MINOR, 190, 0, 0xFFFF5E3A,
                "赤炎环", "Crimson Flame Ring",
                "火环横扫周身，燃敌并解冰缓", "Expands a flame ring that ignites foes and clears slowness.",
                ArtExecutionHandler::castChiyanHuan);
        reg("bihai_bo", ArtTier.DAOGONG_MINOR, 150, 0, 0xFF4AC9C9,
                "碧海波", "Jade Wave Surge",
                "碧浪前推8格，伤敌击退灭火", "Pushes an 8m jade wave knocking foes back and dousing fire.",
                ArtExecutionHandler::castBihaiBo);
        reg("xingchen_yu", ArtTier.DAOGONG_MINOR, 220, 0, 0xFFA8C4FF,
                "星辰羽", "Astral Feather Guard",
                "三枚星羽环身，自动飞刺近敌", "Summons 3 orbiting star feathers that strike approaching foes.",
                ArtExecutionHandler::castXingchenYu);
        reg("zhenhun_ling", ArtTier.DAOGONG_MINOR, 200, 0, 0xFFE0B3FF,
                "镇魂铃", "Soul-Calming Chime",
                "铃音震慑单体，削弱其攻击力", "Chimes at a target within 14m, dealing dmg and weakening atk.",
                ArtExecutionHandler::castZhenhunLing);
        reg("qingping_jianqi", ArtTier.DAOGONG_MINOR, 120, 0, 0xFF8FF0B8,
                "青萍剑气", "Duckweed Sword Qi",
                "轻灵剑气斩敌，命中微回气血", "Launches a nimble sword arc that heals 1.5 HP on hit.",
                ArtExecutionHandler::castQingpingJianqi);
        reg("huangsha_zhang", ArtTier.DAOGONG_MINOR, 210, 0, 0xFFE0BD79,
                "黄沙障", "Golden Sand Curtain",
                "扬沙成域4秒，减速并割裂敌军", "Creates a 4s sand zone slowing foes by 30% with grit dmg.",
                ArtExecutionHandler::castHuangshaZhang);
        reg("bingxin_jue", ArtTier.DAOGONG_MINOR, 280, 0, 0xFFB3F0FF,
                "冰心诀", "Ice-Heart Mantra",
                "冰心护体6秒，减伤并反冻近敌", "Reduces damage taken by 18% for 6s and chills melee attackers.",
                ArtExecutionHandler::castBingxinJue);
        reg("leiyin_gu", ArtTier.DAOGONG_MINOR, 240, 0, 0xFF99BAFF,
                "雷音鼓", "Thunder-Drum Beat",
                "雷音激荡6秒，增攻速附雷伤", "Buffs attack speed by 12% and adds 2.5 lightning on-hit for 6s.",
                ArtExecutionHandler::castLeiyinGu);
        reg("luohua_xuan", ArtTier.DAOGONG_MINOR, 160, 0, 0xFFFFB3C6,
                "落花旋", "Falling Petal Spin",
                "灵瓣旋舞伤敌，自身轻身缓降", "Spins spirit petals around for AoE damage and brief Slow Falling.",
                ArtExecutionHandler::castLuohuaXuan);

        // 四极 · 武器烙印神通（30 门 = 既有 5 + 新增 25）
        registerArt(JIYI_ZHAN, ArtTier.SIJI_WEAPON, 180, 2, 0xFFEAF7F2,
                "极易斩", "Jiyi Slash",
                "300%剑气直斩，穿透衰减30%", "300% ATK piercing sword wave (30% falloff after first hit).",
                ArtExecutionHandler::castJiyiZhan);
        registerArt(LUANGU_AXE, ArtTier.SIJI_WEAPON, 440, 5, 0xFFE6BE6B,
                "乱古一斧", "Luangu Sundering Axe",
                "蓄势斩500%裂波并强力眩晕", "0.6s charge for a 500% ATK sundering wave and stun.",
                ArtExecutionHandler::castLuanguAxe);
        registerArt(LIUYUN_CI, ArtTier.SIJI_WEAPON, 200, 2, 0xFFD9F3F0,
                "流云刺", "Flowing Cloud Thrust",
                "疾突7格260%伤，破盾并流血", "Dashes 7m for 260% ATK, disables shields, and inflicts bleed.",
                ArtExecutionHandler::castLiuyunCi);
        registerArt(ZHENYUE_BENG, ArtTier.SIJI_WEAPON, 260, 3, 0xFF9ED4C2,
                "镇岳崩", "Mountain-Quelling Rend",
                "减伤架招，震240%破甲冲击", "1s 75% DR stance releasing a 240% ATK armor-breaking quake.",
                ArtExecutionHandler::castZhenyueBeng);
        registerArt(QINGLIAN_HUIFENG, ArtTier.SIJI_WEAPON, 280, 3, 0xFF7CE0BD,
                "青莲回锋", "Azure Lotus Returning Edge",
                "五剑护身6秒，挡弹并自动斩击", "5 orbiting blades for 6s: 30% ranged DR and 95% ATK strikes.",
                ArtExecutionHandler::castQinglianHuifeng);

        reg("badao_yishan", ArtTier.SIJI_WEAPON, 140, 1, 0xFFF0F4FF,
                "拔刀一闪", "Draw-Blade Flash",
                "瞬步居合210%斩，残血增伤", "Instant 5m draw-slash for 210% ATK (270% vs low-HP foes).",
                ArtExecutionHandler::castBadaoYishan);
        reg("liehai_qiangmang", ArtTier.SIJI_WEAPON, 180, 2, 0xFF66E0E0,
                "裂海枪芒", "Sea-Splitting Spear",
                "9格贯通枪芒275%伤并聚敌", "9m piercing spear beam dealing 275% ATK and skewering foes.",
                ArtExecutionHandler::castLiehaiQiangmang);
        reg("hengsao_qianjun", ArtTier.SIJI_WEAPON, 220, 3, 0xFFE8A85A,
                "横扫千军", "Sweeping Thousands",
                "大范围横扫290%伤并强击退", "Wide 270-degree cleave for 290% ATK with heavy knockback.",
                ArtExecutionHandler::castHengsaoQianjun);
        reg("liuguang_huanjian", ArtTier.SIJI_WEAPON, 240, 3, 0xFFBDF2FF,
                "流光幻剑", "Flowing Star Flurry",
                "四连剑影共340%伤，命中回血", "4-hit cone flurry totaling 340% ATK, healing 1 HP per hit.",
                ArtExecutionHandler::castLiuguangHuanjian);
        reg("poyun_jianyu", ArtTier.SIJI_WEAPON, 160, 2, 0xFF99CCFF,
                "破云箭雨", "Cloud-Piercing Volley",
                "抛射三波灵箭雨共240%范围伤", "Rains 3 waves of spirit arrows over 4m for 240% total ATK.",
                ArtExecutionHandler::castPoyunJianyu);
        reg("guangri_chuanyun", ArtTier.SIJI_WEAPON, 300, 3, 0xFFFFC266,
                "贯日穿云", "Sun-Piercing Shot",
                "24格超距贯射380%高破甲伤", "24m high-velocity shot for 380% ATK, ignoring 40% armor.",
                ArtExecutionHandler::castGuangriChuanyun);
        reg("shuangling_shanwu", ArtTier.SIJI_WEAPON, 160, 2, 0xFFA8F0FF,
                "霜翎扇舞", "Frost-Plume Fan Dance",
                "扇出五枚霜羽共240%伤并冻缓", "Fans out 5 returning frost plumes (up to 240% ATK) + Slow II.",
                ArtExecutionHandler::castShuanglingShanwu);
        reg("xuanjia_fanzhen", ArtTier.SIJI_WEAPON, 200, 2, 0xFF7FA8B8,
                "玄甲反震", "Xuanjia Counter Bash",
                "格挡反击最高310%伤并震晕", "1.2s guard (80% DR); counters for 310% ATK if hit (160% base).",
                ArtExecutionHandler::castXuanjiaFanzhen);
        reg("hongzhong_zhenpo", ArtTier.SIJI_WEAPON, 280, 3, 0xFFF5D77F,
                "洪钟震魄", "Great Bell Soul-Quake",
                "金钟震波260%伤，迟滞敌军", "5.5m bell shockwave for 260% ATK, slowing move & attack 30%.",
                ArtExecutionHandler::castHongzhongZhenpo);
        reg("qingmu_panlong", ArtTier.SIJI_WEAPON, 200, 2, 0xFF6CD98B,
                "青木盘龙杖", "Coiling Wood Staff Strike",
                "盘木击230%伤，定身并凝木盾", "230% ATK ground strike rooting for 1.8s and granting 6-HP shield.",
                ArtExecutionHandler::castQingmuPanlong);
        reg("shizi_duankong", ArtTier.SIJI_WEAPON, 220, 2, 0xFFFFE0B2,
                "十字断空斩", "Cross Sky-Sever",
                "十字双刃斩，中心满中330%伤", "Crossed twin waves dealing 190% ATK (330% at center overlap).",
                ArtExecutionHandler::castShiziDuankong);
        reg("benlei_tujin", ArtTier.SIJI_WEAPON, 150, 2, 0xFF9BE0FF,
                "奔雷突进", "Thunder-Rush Assault",
                "奔雷突进8格200%伤，麻痹1秒", "8m lightning dash for 200% ATK, briefly paralyzing targets.",
                ArtExecutionHandler::castBenleiTujin);
        reg("chiyan_liezhan", ArtTier.SIJI_WEAPON, 200, 2, 0xFFFF7847,
                "赤炎裂斩", "Blazing Cleave",
                "燃刃重劈270%伤并掀火浪灼敌", "Flaming downward cleave for 270% ATK plus an igniting wave.",
                ArtExecutionHandler::castChiyanLiezhan);
        reg("hanbing_poyue", ArtTier.SIJI_WEAPON, 260, 3, 0xFF9EE8FF,
                "寒冰破岳", "Glacier Shatter",
                "寒霜砸320%伤，破冰达400%", "320% ATK frost smash; deals 400% ATK against chilled targets.",
                ArtExecutionHandler::castHanbingPoyue);
        reg("xuanfeng_lianzhan", ArtTier.SIJI_WEAPON, 240, 3, 0xFFB8E6D8,
                "旋风连斩", "Whirlwind Spin Slash",
                "移动旋斩五段共350%伤免击退", "1.5s moving whirlwind hitting 5 times (350% ATK) with KB immunity.",
                ArtExecutionHandler::castXuanfengLianzhan);
        reg("pojia_zhongji", ArtTier.SIJI_WEAPON, 180, 2, 0xFFD99B52,
                "破甲重击", "Sundering Heavy Blow",
                "重击240%伤，破盾并削甲45%", "240% ATK heavy strike breaking shields and shredding 45% armor.",
                ArtExecutionHandler::castPojiaZhongji);
        reg("feixing_duoyue", ArtTier.SIJI_WEAPON, 120, 1, 0xFFC7D9FF,
                "飞星夺月", "Falling-Star Lunge",
                "轻跃疾刺165%伤，击杀返冷却", "Nimble 165% ATK lunge; refunds 70% cooldown on kill.",
                ArtExecutionHandler::castFeixingDuoyue);
        reg("zhenlong_pozhen", ArtTier.SIJI_WEAPON, 340, 4, 0xFFF5CA63,
                "真龙破阵枪", "Dragon-Lance Charge",
                "霸体龙枪冲锋9格造成410%伤", "9m super-armor dragon lance charge dealing 410% ATK.",
                ArtExecutionHandler::castZhenlongPozhen);
        reg("bian_duanhun", ArtTier.SIJI_WEAPON, 260, 3, 0xFFFF6B8B,
                "彼岸断魂刃", "Spider-Lily Sever",
                "绯影斩290%伤，减疗并夺血", "290% ATK crimson slash cutting target healing by 50% & draining 4 HP.",
                ArtExecutionHandler::castBianDuanhun);
        reg("jinlun_xuanzhan", ArtTier.SIJI_WEAPON, 180, 2, 0xFFFFDF80,
                "金轮旋斩", "Golden Chakram Throw",
                "回旋光轮折返，往返共270%伤", "Boomerang blade wheel dealing 135% ATK out and 135% back.",
                ArtExecutionHandler::castJinlunXuanzhan);
        reg("tianwai_feixian", ArtTier.SIJI_WEAPON, 360, 4, 0xFFE6FAFF,
                "天外飞仙", "Skyward Immortal Dive",
                "腾空俯冲剑落，造成430%范围伤", "Leaps skyward and dives onto target point for 430% AoE ATK.",
                ArtExecutionHandler::castTianwaiFeixian);
        reg("kuangfeng_juexi", ArtTier.SIJI_WEAPON, 320, 4, 0xFF8FF5D9,
                "狂风绝息斩", "Gale-Breath Barrage",
                "疾闪六连斩共390%伤并避弹道", "6-hit rapid blink combo on nearby target for 390% total ATK.",
                ArtExecutionHandler::castKuangfengJuexi);
        reg("bawang_xiezhen", ArtTier.SIJI_WEAPON, 380, 4, 0xFFE07A48,
                "霸王卸甲劈", "Overlord Armor-Strip",
                "蓄势劈450%伤，附5秒物理易伤", "0.4s windup 450% ATK slam applying +20% physical vulnerability.",
                ArtExecutionHandler::castBawangXiezhen);
        reg("xingluo_sanlian", ArtTier.SIJI_WEAPON, 140, 1, 0xFF85B8FF,
                "星落三连矢", "Starfall Triple Shot",
                "瞬射三道星芒，近身满中240%", "Fires a 3-bolt weapon qi spread (up to 240% ATK point-blank).",
                ArtExecutionHandler::castXingluoSanlian);
        reg("wanren_guizong", ArtTier.SIJI_WEAPON, 400, 5, 0xFFD4F5EE,
                "万刃归宗", "Myriad Blades Return",
                "八道兵影齐射准星共460%重伤", "Projects 8 phantom weapon blades converging for 460% total ATK.",
                ArtExecutionHandler::castWanrenGuizong);

        // 化龙 · 高阶秘术（30 门 = 既有 6 + 新增 24）
        registerArt(DOUZHAN_SHENGFA, ArtTier.HUALONG_HIGH, 320, 0, 0xFFF2C85B,
                "斗战圣法", "Fighting Saint Art",
                "战意增伤10秒并砸落金光圣印", "+25% DMG for 10s and slams a golden saint seal ahead.",
                ArtExecutionHandler::castDouzhanShengfa);
        registerArt(LIANGYI_SWORD_ARRAY, ArtTier.HUALONG_HIGH, 400, 0, 0xFFDAEBF5,
                "两仪剑阵", "Two-Polarity Sword Array",
                "展开太极剑阵，八段绞杀减速", "4s Taiji sword domain dealing 8 waves and slowing 30%.",
                ArtExecutionHandler::castLiangyiSwordArray);
        registerArt(QIUTIAN_FINGER, ArtTier.HUALONG_HIGH, 440, 0, 0xFF83DEC2,
                "囚天指", "Heaven-Imprisoning Finger",
                "巨指垂落重创，禁空并定身", "Colossal finger strike dealing half-pierce dmg and grounding.",
                ArtExecutionHandler::castQiutianFinger);
        registerArt(WANXIAN_LAICHAO, ArtTier.HUALONG_HIGH, 600, 0, 0xFFF7DC8B,
                "万仙来朝", "Ten Thousand Immortals Homage",
                "十秒仙阵：增攻减伤并缩冷却", "10s golden domain: +25% ATK, 20% DR, faster art cooldowns.",
                ArtExecutionHandler::castWanxianLaichao);
        registerArt(XUANBING_FENGCHUAN, ArtTier.HUALONG_HIGH, 320, 0, 0xFF9BE7FF,
                "玄冰封川", "Profound Ice Sealing River",
                "连绽五朵冰莲，重创并深冻缓", "Blooms 5 frost jade lotuses in a line, heavily chilling foes.",
                ArtExecutionHandler::castXuanbingFengchuan);
        registerArt(LIHUO_FENKONG, ArtTier.HUALONG_HIGH, 340, 0, 0xFFFF7A3B,
                "离火焚空", "Vermilion Fire Scorching Sky",
                "火凤席卷18格并留离火焚烧", "Blazing phoenix sweeps 18m ahead, leaving a burning trail.",
                ArtExecutionHandler::castLihuoFenkong);

        reg("hualong_jiubian_yin", ArtTier.HUALONG_HIGH, 480, 0, 0xFFF5C242,
                "化龙九变吟", "Nine-Shift Dragon Roar",
                "龙吟解控震退，凝14点龙鳞盾", "Breaks roots, roars for AoE knockback, grants 14-HP dragon shield.",
                ArtExecutionHandler::castHualongJiubianYin);
        reg("wulei_zhengfa", ArtTier.HUALONG_HIGH, 360, 0, 0xFF8FB8FF,
                "五雷正法", "Five-Thunders Orthodox Art",
                "引五道正雷连轰，半穿甲重创", "Calls 5 rapid orthodox lightning strikes over target area.",
                ArtExecutionHandler::castWuleiZhengfa);
        reg("qinglian_jianyu_zhen", ArtTier.HUALONG_HIGH, 380, 0, 0xFF66E8B5,
                "青莲剑雨阵", "Azure Lotus Sword Rain",
                "青莲剑雨覆域，七波穿刺群敌", "Rains 7 waves of lotus spirit swords over a 6m zone.",
                ArtExecutionHandler::castQinglianJianyuZhen);
        reg("xuanwu_zhenhai_jie", ArtTier.HUALONG_HIGH, 560, 0, 0xFF4CA6B8,
                "玄武镇海结界", "Xuanwu Sea-Quelling Ward",
                "八秒镇海结界：减伤免退回血", "8s sanctuary granting 25% DR, KB immunity, and 1.5 HP/s regen.",
                ArtExecutionHandler::castXuanwuZhenhaiJie);
        reg("kuangfeng_longjuan", ArtTier.HUALONG_HIGH, 340, 0, 0xFF99F0DC,
                "狂风龙卷", "Tempest Cyclone",
                "龙卷风柱牵引绞杀沿途敌军", "Moving cyclone pulls in nearby enemies over 4s for multi-hit dmg.",
                ArtExecutionHandler::castKuangfengLongjuan);
        reg("chiyan_liuxing", ArtTier.HUALONG_HIGH, 400, 0, 0xFFFF5C33,
                "赤炎流星坠", "Crimson Meteor Impact",
                "赤炎陨石轰击并留熔火灼地", "Calls a fiery meteor impact leaving a 4s scorching pool.",
                ArtExecutionHandler::castChiyanLiuxing);
        reg("senluo_wanxiang", ArtTier.HUALONG_HIGH, 440, 0, 0xFF4CD964,
                "森罗万象缚", "Myriad Forest Prison",
                "古木荆棘成牢，群控并蚀血", "6.5m briar prison rooting enemies and dealing nature DoT.",
                ArtExecutionHandler::castSenluoWanxiang);
        reg("qingshang_pozhen_qu", ArtTier.HUALONG_HIGH, 360, 0, 0xFFD9B3FF,
                "清商破阵曲", "Qingshang Array-Breaker",
                "三叠破阵琴音，群伤并削护甲", "3 expanding sonic waves damaging and shredding 30% armor.",
                ArtExecutionHandler::castQingshangPozhenQu);
        reg("jingxiang_huanying", ArtTier.HUALONG_HIGH, 520, 0, 0xFFBFE6FF,
                "镜像幻影身", "Mirror Phantom Decoy",
                "瞬移留嘲讽幻影，碎裂时爆伤", "Blinks 6m leaving a taunting decoy that explodes for AoE dmg.",
                ArtExecutionHandler::castJingxiangHuanying);
        reg("bubu_shenglian", ArtTier.HUALONG_HIGH, 500, 0, 0xFF88F2C2,
                "步步生莲", "Lotus-Blooming Stride",
                "疾行足下生莲，愈友并伤追敌", "+35% speed for 6s, leaving 6 lotuses that heal allies or hurt foes.",
                ArtExecutionHandler::castBubuShenglian);
        reg("fumo_jinzhong", ArtTier.HUALONG_HIGH, 540, 0, 0xFFFFD166,
                "伏魔金钟罩", "Demon-Subduing Bell",
                "凝22点金钟盾反伤并可震爆", "22-HP golden bell shield reflecting 35% melee dmg and bursting.",
                ArtExecutionHandler::castFumoJinzhong);
        reg("zidian_kuanglan", ArtTier.HUALONG_HIGH, 300, 0, 0xFFC285FF,
                "紫电狂澜", "Violet Lightning Surge",
                "连锁紫电弹跳六次半穿甲轰击", "Chain lightning bouncing up to 6 times with 50% armor pierce.",
                ArtExecutionHandler::castZidianKuanglan);
        reg("xuangang_jianlun", ArtTier.HUALONG_HIGH, 340, 0, 0xFFE0F2FE,
                "玄罡剑轮", "Profound Sword Wheel",
                "掷出悬停剑轮，持续切割三秒", "Launches a spinning sword wheel that shreds a zone for 3s.",
                ArtExecutionHandler::castXuangangJianlun);
        reg("taiyin_yuehua_jie", ArtTier.HUALONG_HIGH, 580, 0, 0xFFC7D2FE,
                "太阴月华界", "Taiyin Moonlight Field",
                "月华覆域七秒，群疗并净负面", "7s moonlight sanctuary cleansing debuffs and healing 2.2 HP/s.",
                ArtExecutionHandler::castTaiyinYuehuaJie);
        reg("huangquan_mingwu", ArtTier.HUALONG_HIGH, 420, 0, 0xFF9370DB,
                "黄泉冥雾", "Nether-Spring Miasma",
                "冥雾笼罩五秒，减敌伤并蚀血", "5s miasma cloud reducing enemy damage 20% with wither DoT.",
                ArtExecutionHandler::castHuangquanMingwu);
        reg("tiangang_zhenyue_yin", ArtTier.HUALONG_HIGH, 400, 0, 0xFFD4AF37,
                "天罡镇岳印", "Tiangang Mountain Seal",
                "天罡重印轰砸，重力镇压五秒", "Heavy seal slam dealing AoE dmg and 50% gravity slow for 5s.",
                ArtExecutionHandler::castTiangangZhenyueYin);
        reg("zhoutian_xinghui", ArtTier.HUALONG_HIGH, 280, 0, 0xFF7DD3FC,
                "周天星辉引", "Celestial Starlight Beam",
                "星柱锁定贯射，缩短他槽冷却", "Focused starlight pillar (half-pierce) that shaves 2s off other CD.",
                ArtExecutionHandler::castZhoutianXinghui);
        reg("bihai_chaosheng", ArtTier.HUALONG_HIGH, 440, 0, 0xFF38BDF8,
                "碧海潮生曲", "Jade-Sea Tidal Song",
                "碧浪合围聚敌，拍击并挂潮湿", "Converging waves pull enemies together and soak them.",
                ArtExecutionHandler::castBihaiChaosheng);
        reg("jinwu_huayi", ArtTier.HUALONG_HIGH, 480, 0, 0xFFFF9F1C,
                "金乌化翼诀", "Golden-Crow Wings",
                "火翼腾空冲刺，洒火羽并缓降", "Launches 14m airborne flame-wing dash with 8s Fire Res & glide.",
                ArtExecutionHandler::castJinwuHuayi);
        reg("bingpo_yinlei", ArtTier.HUALONG_HIGH, 360, 0, 0xFFA5F3FC,
                "冰魄阴雷", "Frost-Soul Yin Thunder",
                "冰雷交轰半穿甲，冻结敌攻速", "Frost-lightning blast dealing half-pierce dmg and slowing enemy atk.",
                ArtExecutionHandler::castBingpoYinlei);
        reg("wanmu_huichun_zhen", ArtTier.HUALONG_HIGH, 640, 0, 0xFF4ADE80,
                "万木回春阵", "Myriad-Trees Renewal",
                "立青木阵回25%血并增受疗量", "Heals 25% Max HP instantly and boosts healing received in zone 30%.",
                ArtExecutionHandler::castWanmuHuichunZhen);
        reg("pofuchenzhou_jue", ArtTier.HUALONG_HIGH, 560, 0, 0xFFEF4444,
                "破釜沉舟诀", "Last-Stand Battle Blood",
                "燃血化盾八秒，提攻速并吸血", "Converts 15% current HP into 25% MaxHP shield, +30% AS & leech.",
                ArtExecutionHandler::castPofuchenzhouJue);
        reg("qianyu_hushen_gang", ArtTier.HUALONG_HIGH, 460, 0, 0xFFE2E8F0,
                "千羽护身罡", "Thousand-Plume Aegis",
                "灵羽环护提速，挡三次弹并反击", "+20% speed for 8s; blocks 3 projectiles and fires counter-feathers.",
                ArtExecutionHandler::castQianyuHushenGang);
        reg("jiugong_suoling_zhen", ArtTier.HUALONG_HIGH, 480, 0, 0xFFFBBF24,
                "九宫锁灵阵", "Nine-Palace Spirit Lock",
                "九宫阵禁瞬移，持续伤并易伤", "5s array blocking mob teleports, dealing DoT and +15% dmg taken.",
                ArtExecutionHandler::castJiugongSuolingZhen);

        // 仙台 · 全服唯一仙术池（30 门 = 12 法则 + 18 天象）
        registerArt(DINGXIAN_SHU, ArtTier.XIANTAI_IMMORTAL, 900, 0, 0xFFE9F2FF,
                "定仙术", "Immortal-Freezing Art",
                "绝对时停定身，解冻爆概念伤", "Absolute stasis (5s / 3.2s boss) ending in conceptual burst.",
                ArtExecutionHandler::castDingxianShu);
        registerArt(SUSHI_GUIYUAN, ArtTier.XIANTAI_IMMORTAL, 1000, 0, 0xFFFFE59E,
                "溯时归元", "Time-Reversal Origin",
                "回溯近五秒血峰，净体减半冷却", "Restores 5s peak HP (min +35%), cleanses, halves other art CDs.",
                ArtExecutionHandler::castSushiGuiyuan);
        registerArt(DUANYIN_ZHANGUO, ArtTier.XIANTAI_IMMORTAL, 840, 0, 0xFFE6E9F5,
                "断因斩果", "Karma-Severing Slash",
                "必中因果真伤斩，禁绝回血八秒", "Guaranteed conceptual true-damage cut blocking all healing 8s.",
                ArtExecutionHandler::castDuanyinZhanguo);
        registerArt(SUODI_CHENGCUN, ArtTier.XIANTAI_IMMORTAL, 560, 0, 0xFF8BEAD8,
                "缩地成寸", "Folded-Earth Step",
                "瞬移24格割裂空间并虚化免伤", "Blinks 24m with a spatial rift slash, 2s phasing & crit window.",
                ArtExecutionHandler::castSuodiChengcun);

        reg("fengtian_suoling", ArtTier.XIANTAI_IMMORTAL, 880, 0, 0xFFFDE68A,
                "封天锁灵", "Heaven-Sealing Lock",
                "封天金枷真伤，禁敌神通活炼", "Conceptual chains dealing true dmg and silencing enemy skills 6s.",
                ArtExecutionHandler::castFengtianSuoling);
        reg("yihua_jiemu", ArtTier.XIANTAI_IMMORTAL, 760, 0, 0xFFF9A8D4,
                "移花接木", "Karma-Transfer Graft",
                "嫁接伤害减免75%并反噬强敌", "3.5s karma ward: 75% DR while redirecting damage back to foes.",
                ArtExecutionHandler::castYihuaJiemu);
        reg("tijie_huashen", ArtTier.XIANTAI_IMMORTAL, 1040, 0, 0xFFD8B4FE,
                "替劫化身", "Tribulation-Bearing Avatar",
                "十二秒替死印记，免死回血反爆", "12s death-defying avatar mark: prevents lethal blow & heals 40%.",
                ArtExecutionHandler::castTijieHuashen);
        reg("zhanxian_feidao", ArtTier.XIANTAI_IMMORTAL, 920, 0, 0xFFFFF1F2,
                "斩仙飞刀", "Immortal-Slaying Blade",
                "白光锁头瞬斩高额概念真伤", "White-light conceptual blade dealing heavy single-target true dmg.",
                ArtExecutionHandler::castZhanxianFeidao);
        reg("taixu_mingjing", ArtTier.XIANTAI_IMMORTAL, 680, 0, 0xFFBAE6FD,
                "太虚明镜", "Taixu Mirror Reflection",
                "太虚仙镜护体，反射弹道轰敌", "5s 20-HP mirror ward reflecting projectiles and firing a beam.",
                ArtExecutionHandler::castTaixuMingjing);
        reg("huadao_guixu", ArtTier.XIANTAI_IMMORTAL, 720, 0, 0xFF94A3B8,
                "化道归虚", "Dao-Dissolving Void",
                "遁入太虚三秒无敌，现身震爆", "Enters untargetable void for 3s (+60% spd), emerging with true AoE.",
                ArtExecutionHandler::castHuadaoGuixu);
        reg("yanchu_fasui", ArtTier.XIANTAI_IMMORTAL, 860, 0, 0xFFFACC15,
                "言出法随", "Word-Becomes-Law Decree",
                "敕令真言震域，真伤并削敌属性", "Golden decree dealing true AoE dmg and cutting enemy armor/atk 35%.",
                ArtExecutionHandler::castYanchuFasui);
        reg("guangyin_chizhi", ArtTier.XIANTAI_IMMORTAL, 960, 0, 0xFFE2E8F0,
                "光阴迟滞", "Chronos Dilation Field",
                "岁月泥沼：慢敌65%快己35%", "10m time dome slowing foes/projectiles 65% while hasting caster 35%.",
                ArtExecutionHandler::castGuangyinChizhi);

        registerArt(JIUXIAO_THUNDER, ArtTier.XIANTAI_IMMORTAL, 1000, 0, 0xFFC599FF,
                "九霄引雷诀", "Nine-Heavens Thunder Call",
                "紫霄劫云十波神雷，雨中回血", "12m violet storm dropping 10 half-pierce thunder waves & healing.",
                ArtExecutionHandler::castJiuxiaoThunder);
        registerArt(CANGHAI_FUTIAN, ArtTier.XIANTAI_IMMORTAL, 720, 0, 0xFF4CD6C8,
                "沧海覆天印", "Ocean-Overturning Seal",
                "百尺云涛推进22格，破甲碾压", "Colossal tidal wave surging 22m, crushing foes and shredding armor.",
                ArtExecutionHandler::castCanghaiFutian);
        registerArt(XINGHE_QINGXIE, ArtTier.XIANTAI_IMMORTAL, 1000, 0, 0xFF9EC5FF,
                "星河倾泻", "Star-River Cascade",
                "倾泻二十四柄星剑覆压大范围", "Rains 24 astral light-swords across an 11m celestial dome.",
                ArtExecutionHandler::castXingheQingxie);
        registerArt(QINGLIAN_JINGSHI, ArtTier.XIANTAI_IMMORTAL, 960, 0, 0xFF7CE8C5,
                "青莲净世", "Azure Lotus Purification",
                "十二品青莲绽八秒，伤敌愈友", "8s 12-petal jade lotus purifying enemies and healing allies.",
                ArtExecutionHandler::castQinglianJingshi);

        reg("fenglei_wanli", ArtTier.XIANTAI_IMMORTAL, 920, 0, 0xFF7DD3FC,
                "风雷万里", "Gale-Thunder Ten-Thousand Miles",
                "万里风雷席卷五秒，牵引电轰", "10m thunderstorm vortex pulling and electrocuting foes for 5s.",
                ArtExecutionHandler::castFengleiWanli);
        reg("chidi_qianli", ArtTier.XIANTAI_IMMORTAL, 960, 0, 0xFFFF5722,
                "赤地千里", "Scorched-Earth Expanse",
                "焚天赤地十一格，爆燃并持续灼烧", "Erupts an 11m volcanic expanse with heavy blast and 6s burn.",
                ArtExecutionHandler::castChidiQianli);
        reg("jiyuan_bingfeng", ArtTier.XIANTAI_IMMORTAL, 880, 0, 0xFF67E8F9,
                "极渊冰封", "Abyssal Permafrost",
                "极寒冰封十格，冻锢并增易伤", "Freezes a 10m zone, immobilizing foes and adding 20% shatter dmg.",
                ArtExecutionHandler::castJiyuanBingfeng);
        reg("yunxing_zhuishi", ArtTier.XIANTAI_IMMORTAL, 1100, 0, 0xFFF59E0B,
                "陨星坠世", "World-Falling Meteor",
                "召唤太古陨星轰世，超大范围重伤", "Calls an ancient colossal meteor dealing massive half-pierce blast.",
                ArtExecutionHandler::castYunxingZhuishi);
        reg("jianhai_xuantian", ArtTier.XIANTAI_IMMORTAL, 940, 0, 0xFFE0F2FE,
                "剑海悬天", "Sky-Hanging Sword Sea",
                "十六柄仙剑悬天，集火贯射目标", "Suspends 16 immortal swords overhead that barrage locked target.",
                ArtExecutionHandler::castJianhaiXuantian);
        reg("shanhe_zhenmoyin", ArtTier.XIANTAI_IMMORTAL, 840, 0, 0xFFEAB308,
                "山河镇魔印", "Mountains-Rivers Demon Seal",
                "山河古印镇落，重创禁空并眩晕", "Drops a landscape seal crushing foes, stunning, and grounding 6s.",
                ArtExecutionHandler::castShanheZhenmoyin);
        reg("ziwei_xingluo", ArtTier.XIANTAI_IMMORTAL, 780, 0, 0xFFC084FC,
                "紫薇星落", "Ziwei Emperor Starbeam",
                "紫薇天柱追射三秒，六段半穿甲", "Tracking imperial starlight pillar scorching target 6 times in 3s.",
                ArtExecutionHandler::castZiweiXingluo);
        reg("taigu_qingtengjie", ArtTier.XIANTAI_IMMORTAL, 900, 0, 0xFF22C55E,
                "太古青藤界", "Primordial World-Vine",
                "太古树界缠敌六秒，持续伤敌汲血", "6s primordial forest domain binding enemies and draining life.",
                ArtExecutionHandler::castTaiguQingtengjie);
        reg("jinwu_hengkong", ArtTier.XIANTAI_IMMORTAL, 800, 0, 0xFFFB923C,
                "金乌横空", "Golden-Crow Crossing Sky",
                "大日金乌掠空22格，焚敌并凝炎盾", "Solar crow sweeps 22m ahead leaving sunfire and granting 18-HP shield.",
                ArtExecutionHandler::castJinwuHengkong);
        reg("xuanming_chaoxi", ArtTier.XIANTAI_IMMORTAL, 860, 0, 0xFF2DD4BF,
                "玄冥潮汐", "Xuanming Nether Tide",
                "玄冥重水三叠怒潮，重创并迟滞", "3 heavy nether-water tidal pulses dealing AoE dmg and 45% slow.",
                ArtExecutionHandler::castXuanmingChaoxi);
        reg("bahuang_longyin", ArtTier.XIANTAI_IMMORTAL, 760, 0, 0xFFFBBF24,
                "八荒龙吟", "Eight-Wastes Dragon Roar",
                "九龙齐啸震十格，解控霸体增伤", "Nine-dragon roar dealing half-pierce AoE, breaking CC & +20% DMG.",
                ArtExecutionHandler::castBahuangLongyin);
        reg("kunlun_yuxue", ArtTier.XIANTAI_IMMORTAL, 920, 0, 0xFFE0F7FA,
                "昆仑玉雪", "Kunlun Jade Blizzard",
                "昆仑暴雪覆十一格，霜割并护友", "6s jade blizzard slicing enemies while granting allies 20% DR.",
                ArtExecutionHandler::castKunlunYuxue);
        reg("qiankun_xingdou", ArtTier.XIANTAI_IMMORTAL, 1040, 0, 0xFF818CF8,
                "乾坤星斗阵", "Qiankun Star-Dipper Array",
                "八秒星斗仙阵：攻防大增并落星", "8s grand star array: +30% DMG, 25% DR, and automatic star strikes.",
                ArtExecutionHandler::castQiankunXingdou);
        reg("hongmeng_jianyu", ArtTier.XIANTAI_IMMORTAL, 1080, 0, 0xFFA7F3D0,
                "鸿蒙剑雨", "Primordial Sword Deluge",
                "鸿蒙紫青剑雨十二波穿甲洗地", "12 waves of primordial purple-jade sword rain piercing 35% armor.",
                ArtExecutionHandler::castHongmengJianyu);

        // 仙殿 · 传承秘术（1 门）
        registerArt(XUSHEN_SHU, ArtTier.SPECIAL_SECRET, 400, 0, 0xFFD98CEB,
                "虚神术", "Void-Spirit Enslaving Art",
                "收服残血仙二圣药，或献祭抗劫", "Binds a <=20% HP Xiantai-II Saint, or sacrifices it against tribulation.",
                ArtExecutionHandler::castXushenShu);
    }

    private PenglaiArtRegistry() {
    }

    private static void reg(String path,
                            ArtTier tier,
                            int cooldownTicks,
                            int durabilityCost,
                            int accentColor,
                            String zhName,
                            String enName,
                            String zhDesc,
                            String enDesc,
                            Predicate<ServerPlayer> handler) {
        registerArt(Penglai.id(path), tier, cooldownTicks, durabilityCost, accentColor, zhName, enName, zhDesc, enDesc, handler);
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
