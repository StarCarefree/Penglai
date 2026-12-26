package cn.star.penglai.art;

import cn.star.penglai.network.S2CVfxBurstPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

public final class ArtVfxProfiles {
    public record VfxProfile(
            VfxArchetype archetype,
            String effectKind,
            int primaryColor,
            int secondaryColor,
            int accentColor,
            float radius,
            float length,
            int durationTicks,
            float intensity,
            int burstKind
    ) {
    }

    private static final Map<ResourceLocation, VfxProfile> PROFILES = new HashMap<>(160);
    private static final VfxProfile DEFAULT_PROFILE = new VfxProfile(
            VfxArchetype.JADE_RIPPLE_WARD, "vfx_default",
            0xFF7FDAD2, 0xFF2E7D73, 0xFFF2FFF9,
            2.5F, 3.0F, 18, 0.9F, S2CVfxBurstPayload.BURST_RUNE_PULSE
    );

    static {
        // 道宫 30 门：克制清雅，半径 1.0~5.0，强度 0.72~0.96
        put("yulei_shu", VfxArchetype.LIGHTNING_FRACTAL_BOLT, "yulei_bolt", 0xFF8BE8FF, 1.4F, 12.0F, 12, 0.88F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("shenhuo_jue", VfxArchetype.PHOENIX_FLAME_WINGS, "shenhuo_plume", 0xFFFF8F52, 0.95F, 1.4F, 22, 0.84F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("luoshui_fu", VfxArchetype.JADE_RIPPLE_WARD, "luoshui_ring", 0xFF7FDAD2, 5.0F, 0.8F, 20, 0.86F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("qingfeng_ren", VfxArchetype.SPIRIT_ARC_SLASH, "qingfeng_blade", 0xFFA2E8D8, 1.2F, 2.0F, 18, 0.82F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("huichun_lu", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, "huichun_dew", 0xFF86E89B, 1.4F, 1.6F, 36, 0.80F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("xuanshi_zhang", VfxArchetype.TALISMAN_VEIL_BARRIER, "xuanshi_wall", 0xFF9AC0B8, 1.8F, 2.5F, 90, 0.82F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("gengjin_jianzhi", VfxArchetype.SPEAR_STREAK_PIERCE, "vfx_gengjin", 0xFFF5E6A8, 0.9F, 22.0F, 12, 0.86F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("qingmu_fuling", VfxArchetype.SOLAR_INK_VINE_REALM, "vfx_qingmu", 0xFF5CE07A, 3.0F, 2.2F, 32, 0.82F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("xuanbing_ci", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_xuanbing", 0xFFA6ECFF, 1.3F, 14.0F, 16, 0.85F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("yufeng_bu", VfxArchetype.GALE_SPIRAL_VORTEX, "vfx_yufeng", 0xFFB8F5E6, 1.6F, 8.5F, 16, 0.78F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("xinghui_dan", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_xinghui", 0xFFBFD4FF, 1.2F, 2.0F, 14, 0.80F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("liuhuo_fu", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_liuhuo", 0xFFFF6B4A, 2.8F, 2.5F, 18, 0.88F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("hanwu_yin", VfxArchetype.GALE_SPIRAL_VORTEX, "vfx_hanwu", 0xFF8CD8E8, 4.5F, 2.4F, 28, 0.80F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("jinzhong_hu", VfxArchetype.TALISMAN_VEIL_BARRIER, "vfx_jinzhong", 0xFFF2CC66, 1.6F, 2.2F, 34, 0.84F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("qingyin_zhen", VfxArchetype.JADE_RIPPLE_WARD, "vfx_qingyin", 0xFFD4C2FF, 4.5F, 1.0F, 20, 0.82F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("dikun_ci", VfxArchetype.SUNDERING_WAVE_CLEAVE, "vfx_dikun", 0xFFC9A66B, 1.8F, 9.0F, 18, 0.86F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("feiye_liu", VfxArchetype.SPIRIT_ARC_SLASH, "vfx_feiye", 0xFF72D968, 1.1F, 12.0F, 14, 0.78F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("zidian_shan", VfxArchetype.CAUSAL_RIFT_SEVER, "vfx_zidian", 0xFFC98BFF, 2.4F, 5.0F, 18, 0.86F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("yulu_jing", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, "vfx_yulu", 0xFF9DF2D6, 2.0F, 1.8F, 28, 0.78F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("powang_mou", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_powang", 0xFFFFE885, 1.8F, 8.0F, 20, 0.82F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("yanxia_yin", VfxArchetype.GALE_SPIRAL_VORTEX, "vfx_yanxia", 0xFFB6C8D9, 2.2F, 2.0F, 24, 0.72F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        put("chiyan_huan", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_chiyan", 0xFFFF5E3A, 4.0F, 1.5F, 20, 0.88F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("bihai_bo", VfxArchetype.CANGHAI_TIDAL_CURTAIN, "vfx_bihai", 0xFF4AC9C9, 2.8F, 8.0F, 20, 0.85F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("xingchen_yu", VfxArchetype.ORBITING_SWORD_CROWN, "vfx_xingchen", 0xFFA8C4FF, 1.8F, 1.5F, 160, 0.80F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("zhenhun_ling", VfxArchetype.STASIS_CHRONO_SPHERE, "vfx_zhenhun", 0xFFE0B3FF, 2.0F, 2.4F, 22, 0.82F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("qingping_jianqi", VfxArchetype.SPIRIT_ARC_SLASH, "vfx_qingping", 0xFF8FF0B8, 1.5F, 10.0F, 16, 0.84F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("huangsha_zhang", VfxArchetype.ANCIENT_ARRAY_DOMAIN, "vfx_huangsha", 0xFFE0BD79, 5.0F, 2.0F, 80, 0.78F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        put("bingxin_jue", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_bingxin", 0xFFB3F0FF, 2.0F, 2.0F, 28, 0.82F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("leiyin_gu", VfxArchetype.JADE_RIPPLE_WARD, "vfx_leiyin", 0xFF99BAFF, 6.0F, 1.2F, 22, 0.88F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("luohua_xuan", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, "vfx_luohua", 0xFFFFB3C6, 4.0F, 1.8F, 24, 0.82F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);

        // 四极 30 门：锋锐凝实，强度 0.96~1.18
        put("jiyi_zhan", VfxArchetype.SPIRIT_ARC_SLASH, "jiyi_wave", 0xFFEAF7F2, 1.8F, 3.8F, 16, 1.06F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("luangu_axe", VfxArchetype.SUNDERING_WAVE_CLEAVE, "luangu_wave", 0xFFE6BE6B, 2.4F, 8.5F, 20, 1.18F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("liuyun_ci", VfxArchetype.SPEAR_STREAK_PIERCE, "liuyun_trail", 0xFFD9F3F0, 1.5F, 7.0F, 14, 1.04F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("zhenyue_beng", VfxArchetype.JADE_RIPPLE_WARD, "zhenyue_quake", 0xFF9ED4C2, 4.5F, 1.5F, 22, 1.05F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("qinglian_huifeng", VfxArchetype.ORBITING_SWORD_CROWN, "qinglian_orbit", 0xFF7CE0BD, 2.2F, 1.8F, 120, 1.02F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("badao_yishan", VfxArchetype.SPIRIT_ARC_SLASH, "vfx_badao", 0xFFF0F4FF, 2.4F, 5.0F, 14, 1.08F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("liehai_qiangmang", VfxArchetype.SPEAR_STREAK_PIERCE, "vfx_liehai", 0xFF66E0E0, 1.6F, 9.0F, 16, 1.08F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("hengsao_qianjun", VfxArchetype.SUNDERING_WAVE_CLEAVE, "vfx_hengsao", 0xFFE8A85A, 4.5F, 3.0F, 18, 1.12F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("liuguang_huanjian", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_liuguang", 0xFFBDF2FF, 2.6F, 5.0F, 18, 1.06F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("poyun_jianyu", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_poyun", 0xFF99CCFF, 4.0F, 9.0F, 30, 1.02F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("guangri_chuanyun", VfxArchetype.LIGHTNING_FRACTAL_BOLT, "vfx_guangri", 0xFFFFC266, 1.3F, 24.0F, 16, 1.14F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("shuangling_shanwu", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_shuangling", 0xFFA8F0FF, 3.2F, 6.0F, 22, 1.00F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("xuanjia_fanzhen", VfxArchetype.TALISMAN_VEIL_BARRIER, "vfx_xuanjia", 0xFF7FA8B8, 2.6F, 2.4F, 26, 1.05F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("hongzhong_zhenpo", VfxArchetype.JADE_RIPPLE_WARD, "vfx_hongzhong", 0xFFF5D77F, 5.5F, 2.0F, 24, 1.08F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("qingmu_panlong", VfxArchetype.SOLAR_INK_VINE_REALM, "vfx_panlong", 0xFF6CD98B, 3.5F, 3.0F, 26, 1.02F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("shizi_duankong", VfxArchetype.SPIRIT_ARC_SLASH, "vfx_shizi", 0xFFFFE0B2, 2.8F, 9.0F, 18, 1.10F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("benlei_tujin", VfxArchetype.LIGHTNING_FRACTAL_BOLT, "vfx_benlei", 0xFF9BE0FF, 1.8F, 8.0F, 16, 1.08F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("chiyan_liezhan", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_chiyan_zhan", 0xFFFF7847, 3.2F, 6.0F, 20, 1.10F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("hanbing_poyue", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_hanbing_py", 0xFF9EE8FF, 3.6F, 4.0F, 22, 1.12F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("xuanfeng_lianzhan", VfxArchetype.GALE_SPIRAL_VORTEX, "vfx_xuanfeng", 0xFFB8E6D8, 3.4F, 2.2F, 32, 1.06F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("pojia_zhongji", VfxArchetype.SUNDERING_WAVE_CLEAVE, "vfx_pojia", 0xFFD99B52, 2.8F, 4.5F, 18, 1.08F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("feixing_duoyue", VfxArchetype.SPEAR_STREAK_PIERCE, "vfx_feixing", 0xFFC7D9FF, 1.6F, 6.0F, 14, 0.98F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("zhenlong_pozhen", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_zhenlong_pz", 0xFFF5CA63, 2.8F, 9.0F, 22, 1.18F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("bian_duanhun", VfxArchetype.CAUSAL_RIFT_SEVER, "vfx_bian_dh", 0xFFFF6B8B, 2.4F, 6.5F, 18, 1.08F, S2CVfxBurstPayload.BURST_RIFT_TEAR);
        put("jinlun_xuanzhan", VfxArchetype.ORBITING_SWORD_CROWN, "vfx_jinlun", 0xFFFFDF80, 2.2F, 10.0F, 24, 1.04F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("tianwai_feixian", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_tianwai", 0xFFE6FAFF, 4.0F, 12.0F, 22, 1.16F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("kuangfeng_juexi", VfxArchetype.CAUSAL_RIFT_SEVER, "vfx_kuangfeng_jx", 0xFF8FF5D9, 2.6F, 6.0F, 20, 1.12F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("bawang_xiezhen", VfxArchetype.SUNDERING_WAVE_CLEAVE, "vfx_bawang", 0xFFE07A48, 3.6F, 6.0F, 22, 1.16F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("xingluo_sanlian", VfxArchetype.SPEAR_STREAK_PIERCE, "vfx_xingluo", 0xFF85B8FF, 1.4F, 16.0F, 14, 1.00F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("wanren_guizong", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_wanren", 0xFFD4F5EE, 4.0F, 10.0F, 26, 1.18F, S2CVfxBurstPayload.BURST_SWORD_SLASH);

        // 化龙 30 门：恢弘阵域，半径 3.8~10.0，强度 1.12~1.34
        put("douzhan_shengfa", VfxArchetype.COLOSSAL_JADE_PILLAR, "douzhan_seal", 0xFFF2C85B, 4.0F, 6.5F, 24, 1.24F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("liangyi_sword_array", VfxArchetype.ANCIENT_ARRAY_DOMAIN, "liangyi_array", 0xFFDAEBF5, 6.5F, 5.5F, 82, 1.22F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("qiutian_finger", VfxArchetype.COLOSSAL_JADE_PILLAR, "qiutian_finger", 0xFF83DEC2, 3.8F, 12.0F, 28, 1.28F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("wanxian_laichao", VfxArchetype.ANCIENT_ARRAY_DOMAIN, "wanxian_array", 0xFFF7DC8B, 10.0F, 6.0F, 200, 1.32F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("xuanbing_fengchuan", VfxArchetype.FROST_LOTUS_CRYSTAL, "xuanbing_lotus", 0xFF8CE0FF, 4.2F, 4.8F, 34, 1.18F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("lihuo_fenkong", VfxArchetype.PHOENIX_FLAME_WINGS, "lihuo_phoenix", 0xFFFF7A3B, 3.6F, 7.5F, 24, 1.26F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("hualong_jiubian_yin", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_hualong_yin", 0xFFF5C242, 7.0F, 7.0F, 28, 1.28F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("wulei_zhengfa", VfxArchetype.TRIBULATION_STORM_DOME, "vfx_wulei", 0xFF8FB8FF, 6.0F, 14.0F, 48, 1.26F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("qinglian_jianyu_zhen", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_qinglian_jy", 0xFF66E8B5, 6.0F, 10.0F, 70, 1.22F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("xuanwu_zhenhai_jie", VfxArchetype.TALISMAN_VEIL_BARRIER, "vfx_xuanwu_jie", 0xFF4CA6B8, 7.0F, 4.5F, 160, 1.20F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("kuangfeng_longjuan", VfxArchetype.GALE_SPIRAL_VORTEX, "vfx_longjuan", 0xFF99F0DC, 4.8F, 9.0F, 80, 1.24F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("chiyan_liuxing", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_liuxing", 0xFFFF5C33, 5.0F, 10.0F, 80, 1.30F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("senluo_wanxiang", VfxArchetype.SOLAR_INK_VINE_REALM, "vfx_senluo", 0xFF4CD964, 6.5F, 5.0F, 80, 1.20F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("qingshang_pozhen_qu", VfxArchetype.JADE_RIPPLE_WARD, "vfx_qingshang", 0xFFD9B3FF, 9.0F, 2.5F, 36, 1.20F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("jingxiang_huanying", VfxArchetype.CAUSAL_RIFT_SEVER, "vfx_jingxiang", 0xFFBFE6FF, 3.8F, 3.5F, 100, 1.15F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        put("bubu_shenglian", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, "vfx_bubu", 0xFF88F2C2, 2.2F, 1.8F, 90, 1.14F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("fumo_jinzhong", VfxArchetype.TALISMAN_VEIL_BARRIER, "vfx_fumo", 0xFFFFD166, 2.8F, 3.5F, 160, 1.24F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("zidian_kuanglan", VfxArchetype.LIGHTNING_FRACTAL_BOLT, "vfx_kuanglan", 0xFFC285FF, 3.0F, 10.0F, 20, 1.26F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("xuangang_jianlun", VfxArchetype.ORBITING_SWORD_CROWN, "vfx_xuangang", 0xFFE0F2FE, 4.2F, 3.0F, 60, 1.22F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("taiyin_yuehua_jie", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, "vfx_taiyin", 0xFFC7D2FE, 8.0F, 5.0F, 140, 1.24F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("huangquan_mingwu", VfxArchetype.SOLAR_INK_VINE_REALM, "vfx_huangquan", 0xFF9370DB, 7.0F, 4.5F, 100, 1.18F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        put("tiangang_zhenyue_yin", VfxArchetype.SUNDERING_WAVE_CLEAVE, "vfx_tiangang", 0xFFD4AF37, 5.0F, 8.0F, 100, 1.28F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("zhoutian_xinghui", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_zhoutian", 0xFF7DD3FC, 3.2F, 14.0F, 24, 1.24F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("bihai_chaosheng", VfxArchetype.CANGHAI_TIDAL_CURTAIN, "vfx_chaosheng", 0xFF38BDF8, 7.0F, 4.5F, 34, 1.24F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("jinwu_huayi", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_jinwu_hy", 0xFFFF9F1C, 4.5F, 14.0F, 32, 1.26F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("bingpo_yinlei", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_bingpo", 0xFFA5F3FC, 4.5F, 6.0F, 30, 1.26F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("wanmu_huichun_zhen", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, "vfx_wanmu", 0xFF4ADE80, 6.5F, 4.5F, 120, 1.20F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("pofuchenzhou_jue", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_pofu", 0xFFEF4444, 4.0F, 4.0F, 36, 1.26F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("qianyu_hushen_gang", VfxArchetype.ORBITING_SWORD_CROWN, "vfx_qianyu", 0xFFE2E8F0, 2.8F, 2.4F, 160, 1.18F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("jiugong_suoling_zhen", VfxArchetype.ANCIENT_ARRAY_DOMAIN, "vfx_jiugong", 0xFFFBBF24, 6.0F, 4.5F, 100, 1.24F, S2CVfxBurstPayload.BURST_RUNE_PULSE);

        // 仙台 30 门：天地法相，半径 6.0~12.0，强度 1.32~1.55
        put("dingxian_shu", VfxArchetype.STASIS_CHRONO_SPHERE, "dingxian_seal", 0xFFE9F2FF, 2.8F, 4.5F, 100, 1.40F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("sushi_guiyuan", VfxArchetype.ARMILLARY_TIME_REVERSAL, "sushi_astrolabe", 0xFFFFE59E, 3.8F, 4.5F, 44, 1.38F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("duanyin_zhanguo", VfxArchetype.CAUSAL_RIFT_SEVER, "duanyin_line", 0xFFE6E9F5, 1.4F, 32.0F, 28, 1.44F, S2CVfxBurstPayload.BURST_RIFT_TEAR);
        put("suodi_chengcun", VfxArchetype.CAUSAL_RIFT_SEVER, "suodi_rift", 0xFF8BEAD8, 2.8F, 24.0F, 28, 1.40F, S2CVfxBurstPayload.BURST_RIFT_TEAR);
        put("fengtian_suoling", VfxArchetype.SOLAR_INK_VINE_REALM, "vfx_fengtian", 0xFFFDE68A, 4.2F, 8.0F, 120, 1.42F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("yihua_jiemu", VfxArchetype.TALISMAN_VEIL_BARRIER, "vfx_yihua", 0xFFF9A8D4, 3.2F, 3.6F, 70, 1.36F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("tijie_huashen", VfxArchetype.ARMILLARY_TIME_REVERSAL, "vfx_tijie", 0xFFD8B4FE, 3.4F, 4.2F, 52, 1.38F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        put("zhanxian_feidao", VfxArchetype.SPEAR_STREAK_PIERCE, "vfx_zhanxian", 0xFFFFF1F2, 1.8F, 28.0F, 22, 1.48F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("taixu_mingjing", VfxArchetype.CAUSAL_RIFT_SEVER, "taixu_mirror", 0xFFBAE6FD, 3.4F, 4.2F, 100, 1.40F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("huadao_guixu", VfxArchetype.STASIS_CHRONO_SPHERE, "vfx_huadao", 0xFF94A3B8, 4.0F, 4.5F, 60, 1.42F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        put("yanchu_fasui", VfxArchetype.ARMILLARY_TIME_REVERSAL, "vfx_yanchu", 0xFFFACC15, 9.0F, 8.0F, 46, 1.46F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("guangyin_chizhi", VfxArchetype.STASIS_CHRONO_SPHERE, "vfx_guangyin", 0xFFE2E8F0, 10.0F, 8.0F, 120, 1.44F, S2CVfxBurstPayload.BURST_STAR_BURST);

        put("jiuxiao_thunder", VfxArchetype.TRIBULATION_STORM_DOME, "jiuxiao_cloud", 0xFFC599FF, 12.0F, 18.0F, 110, 1.50F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("canghai_futian", VfxArchetype.CANGHAI_TIDAL_CURTAIN, "canghai_wave", 0xFF4CD6C8, 6.5F, 7.5F, 34, 1.48F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("xinghe_qingxie", VfxArchetype.STAR_RIVER_SANCTUARY, "xinghe_dome", 0xFF9EC5FF, 11.0F, 15.0F, 108, 1.50F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("qinglian_jingshi", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, "qinglian_sanctuary", 0xFF7CE8C5, 7.5F, 5.5F, 160, 1.45F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("fenglei_wanli", VfxArchetype.TRIBULATION_STORM_DOME, "vfx_fenglei", 0xFF7DD3FC, 10.0F, 16.0F, 100, 1.48F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("chidi_qianli", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_chidi", 0xFFFF5722, 11.0F, 10.0F, 120, 1.48F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("jiyuan_bingfeng", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_jiyuan", 0xFF67E8F9, 10.0F, 9.0F, 80, 1.48F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("yunxing_zhuishi", VfxArchetype.TRIBULATION_STORM_DOME, "vfx_yunxing", 0xFFF59E0B, 8.0F, 22.0F, 56, 1.55F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("jianhai_xuantian", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_jianhai", 0xFFE0F2FE, 6.0F, 12.0F, 64, 1.46F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("shanhe_zhenmoyin", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_shanhe", 0xFFEAB308, 7.5F, 18.0F, 48, 1.52F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("ziwei_xingluo", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_ziwei", 0xFFC084FC, 3.8F, 22.0F, 62, 1.48F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("taigu_qingtengjie", VfxArchetype.SOLAR_INK_VINE_REALM, "taigu_vine", 0xFF22C55E, 9.5F, 10.0F, 120, 1.46F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("jinwu_hengkong", VfxArchetype.PHOENIX_FLAME_WINGS, "jinwu_sun", 0xFFFB923C, 6.0F, 22.0F, 42, 1.52F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("xuanming_chaoxi", VfxArchetype.CANGHAI_TIDAL_CURTAIN, "vfx_xuanming", 0xFF2DD4BF, 9.0F, 8.5F, 60, 1.46F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("bahuang_longyin", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_bahuang", 0xFFFBBF24, 10.0F, 12.0F, 40, 1.50F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("kunlun_yuxue", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_kunlun", 0xFFE0F7FA, 11.0F, 12.0F, 120, 1.48F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("qiankun_xingdou", VfxArchetype.ANCIENT_ARRAY_DOMAIN, "vfx_qiankun", 0xFF818CF8, 11.0F, 10.0F, 160, 1.52F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("hongmeng_jianyu", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_hongmeng", 0xFFA7F3D0, 10.0F, 18.0F, 92, 1.55F, S2CVfxBurstPayload.BURST_SWORD_SLASH);

        // 仙殿秘术 1 门
        put("xushen_shu", VfxArchetype.SOLAR_INK_VINE_REALM, "xushen_chain", 0xFFD98CEB, 1.8F, 24.0F, 42, 1.45F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
    }

    private ArtVfxProfiles() {
    }

    private static void put(String path, VfxArchetype arch, String kind, int primary,
                            float radius, float length, int durationTicks, float intensity, int burstKind) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("penglai", path);
        int secondary = VfxArchetype.deriveSecondaryRgb(primary);
        int accent = VfxArchetype.deriveAccentRgb(primary);
        PROFILES.put(id, new VfxProfile(arch, kind, primary, secondary, accent, radius, length, durationTicks, intensity, burstKind));
    }

    public static VfxProfile get(ResourceLocation artId) {
        return PROFILES.getOrDefault(artId, DEFAULT_PROFILE);
    }

    public static ArtEffectEntity spawn(ServerLevel level, ServerPlayer owner, ResourceLocation artId,
                                        ArtTier tier, Vec3 pos, float baseDamage) {
        VfxProfile p = get(artId);
        ArtEffectEntity e = ArtEffectEntity.spawn(level, owner, p.effectKind(), p.archetype(), tier, pos,
                p.radius(), p.length(), p.durationTicks(),
                p.primaryColor(), p.secondaryColor(), p.accentColor(), p.intensity(), baseDamage);
        e.setArtId(artId);
        return e;
    }

    public static ArtEffectEntity spawnOverride(ServerLevel level, ServerPlayer owner, ResourceLocation artId,
                                                ArtTier tier, Vec3 pos, float radius, float length,
                                                int durationTicks, float baseDamage) {
        VfxProfile p = get(artId);
        ArtEffectEntity e = ArtEffectEntity.spawn(level, owner, p.effectKind(), p.archetype(), tier, pos,
                radius, length, durationTicks,
                p.primaryColor(), p.secondaryColor(), p.accentColor(), p.intensity(), baseDamage);
        e.setArtId(artId);
        return e;
    }

    public static void burst(ServerLevel level, ResourceLocation artId, Vec3 pos, float radius, int count) {
        VfxProfile p = get(artId);
        burst(level, p.burstKind(), pos, p.primaryColor(), p.secondaryColor(), radius, count);
    }

    public static void burst(ServerLevel level, int burstKind, Vec3 pos, int primaryArgb, int secondaryArgb,
                             float radius, int count) {
        S2CVfxBurstPayload payload = new S2CVfxBurstPayload(
                burstKind,
                (float) pos.x, (float) pos.y, (float) pos.z,
                primaryArgb & 0x00FFFFFF,
                secondaryArgb & 0x00FFFFFF,
                Math.max(0.2F, radius),
                Math.min(180, Math.max(4, count))
        );
        S2CVfxBurstPayload.sendNear(level, pos.x, pos.y, pos.z, Math.max(64.0, radius * 6.0), payload);
    }

    public static int size() {
        return PROFILES.size();
    }
}
