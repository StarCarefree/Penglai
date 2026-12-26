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
            CelestialArchetype celestial,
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
            VfxArchetype.JADE_RIPPLE_WARD, CelestialArchetype.NONE, "vfx_default",
            0xFF38B8AE, 0xFF1F6863, 0xFFEFFFFC,
            4.5F, 4.0F, 18, 0.9F, S2CVfxBurstPayload.BURST_RUNE_PULSE
    );

    static {
        // 道宫 30 门（NONE 天象）：灵巧凝华，半径 3.0~7.0，高 3.5~9.0（直射雷/剑指保留射程）
        put("yulei_shu", VfxArchetype.LIGHTNING_FRACTAL_BOLT, "yulei_bolt", 0xFF8BE8FF, 3.2F, 14.0F, 14, 0.88F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("shenhuo_jue", VfxArchetype.GALE_SPIRAL_VORTEX, "shenhuo_plume", 0xFFFF8F52, 3.0F, 4.2F, 22, 0.86F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("luoshui_fu", VfxArchetype.JADE_RIPPLE_WARD, "luoshui_ring", 0xFF38B8AE, 6.5F, 3.5F, 22, 0.86F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("qingfeng_ren", VfxArchetype.SPIRIT_ARC_SLASH, "qingfeng_blade", 0xFF5ED8BC, 3.6F, 5.2F, 18, 0.84F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("huichun_lu", VfxArchetype.JADE_RIPPLE_WARD, "huichun_dew", 0xFF72E0A8, 3.8F, 3.8F, 36, 0.82F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("xuanshi_zhang", VfxArchetype.TALISMAN_VEIL_BARRIER, "xuanshi_wall", 0xFF4DA699, 4.0F, 4.5F, 90, 0.85F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("gengjin_jianzhi", VfxArchetype.SPEAR_STREAK_PIERCE, "vfx_gengjin", 0xFFF5E6A8, 3.0F, 22.0F, 14, 0.86F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("qingmu_fuling", VfxArchetype.SOLAR_INK_VINE_REALM, "vfx_qingmu", 0xFF5CE07A, 5.5F, 5.0F, 32, 0.84F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("xuanbing_ci", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_xuanbing", 0xFF8CE0FF, 3.8F, 14.0F, 18, 0.85F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("yufeng_bu", VfxArchetype.GALE_SPIRAL_VORTEX, "vfx_yufeng", 0xFF8BE2CB, 3.6F, 8.5F, 18, 0.80F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("xinghui_dan", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_xinghui", 0xFFBFD4FF, 3.2F, 4.5F, 16, 0.80F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("liuhuo_fu", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_liuhuo", 0xFFFF6B4A, 4.8F, 4.8F, 18, 0.88F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("hanwu_yin", VfxArchetype.GALE_SPIRAL_VORTEX, "vfx_hanwu", 0xFF8CD8E8, 6.0F, 5.0F, 28, 0.82F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("jinzhong_hu", VfxArchetype.TALISMAN_VEIL_BARRIER, "vfx_jinzhong", 0xFFF2CC66, 3.8F, 4.2F, 34, 0.84F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("qingyin_zhen", VfxArchetype.JADE_RIPPLE_WARD, "vfx_qingyin", 0xFFD4C2FF, 6.0F, 3.5F, 22, 0.82F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("dikun_ci", VfxArchetype.SUNDERING_WAVE_CLEAVE, "vfx_dikun", 0xFFC9A66B, 4.2F, 9.0F, 18, 0.86F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("feiye_liu", VfxArchetype.SPIRIT_ARC_SLASH, "vfx_feiye", 0xFF72D968, 3.4F, 12.0F, 16, 0.78F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("zidian_shan", VfxArchetype.CAUSAL_RIFT_SEVER, "vfx_zidian", 0xFFC98BFF, 4.0F, 6.5F, 18, 0.86F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("yulu_jing", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, "vfx_yulu", 0xFF6BD8B8, 4.2F, 4.2F, 28, 0.80F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("powang_mou", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_powang", 0xFFFFE885, 3.8F, 8.5F, 20, 0.82F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("yanxia_yin", VfxArchetype.GALE_SPIRAL_VORTEX, "vfx_yanxia", 0xFFB6C8D9, 4.0F, 4.8F, 24, 0.76F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        put("chiyan_huan", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_chiyan", 0xFFFF5E3A, 5.5F, 4.2F, 20, 0.88F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("bihai_bo", VfxArchetype.CANGHAI_TIDAL_CURTAIN, "vfx_bihai", 0xFF4AC9C9, 5.2F, 8.0F, 20, 0.85F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("xingchen_yu", VfxArchetype.ORBITING_SWORD_CROWN, "vfx_xingchen", 0xFFA8C4FF, 3.5F, 4.2F, 160, 0.80F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("zhenhun_ling", VfxArchetype.STASIS_CHRONO_SPHERE, "vfx_zhenhun", 0xFFE0B3FF, 3.8F, 4.6F, 22, 0.82F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("qingping_jianqi", VfxArchetype.SPIRIT_ARC_SLASH, "vfx_qingping", 0xFF8FF0B8, 3.6F, 10.0F, 16, 0.84F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("huangsha_zhang", VfxArchetype.ANCIENT_ARRAY_DOMAIN, "vfx_huangsha", 0xFFE0BD79, 6.8F, 4.2F, 80, 0.80F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        put("bingxin_jue", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_bingxin", 0xFF9EE8FF, 4.2F, 4.5F, 28, 0.82F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("leiyin_gu", VfxArchetype.JADE_RIPPLE_WARD, "vfx_leiyin", 0xFF99BAFF, 7.0F, 3.8F, 22, 0.88F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("luohua_xuan", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, "vfx_luohua", 0xFFFFB3C6, 5.8F, 4.5F, 24, 0.82F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);

        // 四极 30 门（NONE 天象）：破阵震野，半径 8.0~15.0，高 8.0~16.0
        put("jiyi_zhan", VfxArchetype.SPIRIT_ARC_SLASH, "jiyi_wave", 0xFFEAF7F2, 9.0F, 10.5F, 18, 1.08F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("luangu_axe", VfxArchetype.SUNDERING_WAVE_CLEAVE, "luangu_wave", 0xFFE8B044, 10.0F, 9.5F, 22, 1.20F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("liuyun_ci", VfxArchetype.SPEAR_STREAK_PIERCE, "liuyun_trail", 0xFFCBE8F0, 8.2F, 12.0F, 16, 1.06F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("zhenyue_beng", VfxArchetype.JADE_RIPPLE_WARD, "zhenyue_quake", 0xFF9ED4C2, 12.0F, 8.0F, 24, 1.08F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("qinglian_huifeng", VfxArchetype.ORBITING_SWORD_CROWN, "qinglian_orbit", 0xFF7CE0BD, 8.0F, 8.0F, 120, 1.04F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("badao_yishan", VfxArchetype.SPIRIT_ARC_SLASH, "vfx_badao", 0xFFF0F4FF, 9.5F, 11.0F, 16, 1.10F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("liehai_qiangmang", VfxArchetype.SPEAR_STREAK_PIERCE, "vfx_liehai", 0xFF66E0E0, 8.5F, 14.0F, 18, 1.08F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        put("hengsao_qianjun", VfxArchetype.SUNDERING_WAVE_CLEAVE, "vfx_hengsao", 0xFFE8A85A, 12.5F, 9.0F, 20, 1.12F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("liuguang_huanjian", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_liuguang", 0xFFBDF2FF, 9.0F, 12.0F, 20, 1.06F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("poyun_jianyu", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_poyun", 0xFF99CCFF, 11.0F, 14.0F, 30, 1.04F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("guangri_chuanyun", VfxArchetype.LIGHTNING_FRACTAL_BOLT, "vfx_guangri", 0xFFFFC266, 8.0F, 24.0F, 16, 1.14F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("shuangling_shanwu", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_shuangling", 0xFFA8F0FF, 9.5F, 10.5F, 22, 1.02F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("xuanjia_fanzhen", VfxArchetype.TALISMAN_VEIL_BARRIER, "vfx_xuanjia", 0xFF7FA8B8, 8.5F, 9.0F, 26, 1.06F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("hongzhong_zhenpo", VfxArchetype.JADE_RIPPLE_WARD, "vfx_hongzhong", 0xFFF5D77F, 14.0F, 8.5F, 24, 1.08F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        put("qingmu_panlong", VfxArchetype.SOLAR_INK_VINE_REALM, "vfx_panlong", 0xFF6CD98B, 10.0F, 11.0F, 26, 1.04F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        put("shizi_duankong", VfxArchetype.SPIRIT_ARC_SLASH, "vfx_shizi", 0xFFFFE0B2, 10.5F, 12.0F, 18, 1.10F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("benlei_tujin", VfxArchetype.LIGHTNING_FRACTAL_BOLT, "vfx_benlei", 0xFF9BE0FF, 8.0F, 14.0F, 16, 1.08F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        put("chiyan_liezhan", VfxArchetype.PHOENIX_FLAME_WINGS, "vfx_chiyan_zhan", 0xFFFF7847, 10.0F, 10.5F, 20, 1.10F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        put("hanbing_poyue", VfxArchetype.FROST_LOTUS_CRYSTAL, "vfx_hanbing_py", 0xFF9EE8FF, 10.5F, 11.0F, 22, 1.12F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        put("xuanfeng_lianzhan", VfxArchetype.GALE_SPIRAL_VORTEX, "vfx_xuanfeng", 0xFFB8E6D8, 9.5F, 12.0F, 32, 1.06F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("pojia_zhongji", VfxArchetype.SUNDERING_WAVE_CLEAVE, "vfx_pojia", 0xFFD99B52, 9.0F, 10.0F, 18, 1.08F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("feixing_duoyue", VfxArchetype.SPEAR_STREAK_PIERCE, "vfx_feixing", 0xFFC7D9FF, 8.0F, 12.0F, 16, 1.00F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("zhenlong_pozhen", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_zhenlong_pz", 0xFFF5CA63, 11.0F, 15.0F, 22, 1.18F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("bian_duanhun", VfxArchetype.CAUSAL_RIFT_SEVER, "vfx_bian_dh", 0xFFFF6B8B, 9.0F, 11.5F, 18, 1.08F, S2CVfxBurstPayload.BURST_RIFT_TEAR);
        put("jinlun_xuanzhan", VfxArchetype.ORBITING_SWORD_CROWN, "vfx_jinlun", 0xFFFFDF80, 9.5F, 12.0F, 24, 1.06F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("tianwai_feixian", VfxArchetype.COLOSSAL_JADE_PILLAR, "vfx_tianwai", 0xFFE6FAFF, 12.0F, 16.0F, 22, 1.16F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("kuangfeng_juexi", VfxArchetype.CAUSAL_RIFT_SEVER, "vfx_kuangfeng_jx", 0xFF8FF5D9, 10.0F, 12.0F, 20, 1.12F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        put("bawang_xiezhen", VfxArchetype.SUNDERING_WAVE_CLEAVE, "vfx_bawang", 0xFFE07A48, 12.0F, 11.5F, 22, 1.16F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        put("xingluo_sanlian", VfxArchetype.SPEAR_STREAK_PIERCE, "vfx_xingluo", 0xFF85B8FF, 8.2F, 16.0F, 16, 1.02F, S2CVfxBurstPayload.BURST_STAR_BURST);
        put("wanren_guizong", VfxArchetype.STAR_RIVER_SANCTUARY, "vfx_wanren", 0xFFD4F5EE, 14.0F, 15.0F, 26, 1.18F, S2CVfxBurstPayload.BURST_SWORD_SLASH);

        // 化龙 30 门（局部染天 weight=0.38~0.48）：山河镇压，半径 18.0~30.0，高 24.0~42.0
        putC("douzhan_shengfa", VfxArchetype.COLOSSAL_JADE_PILLAR, CelestialArchetype.SOLAR_INFERNO_SKY, "douzhan_seal", 0xFFF2C85B, 20.0F, 34.0F, 26, 1.26F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        putC("liangyi_sword_array", VfxArchetype.ANCIENT_ARRAY_DOMAIN, CelestialArchetype.PURE_LOTUS_EPOCH, "liangyi_array", 0xFFDAEBF5, 22.0F, 26.0F, 82, 1.24F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        putC("qiutian_finger", VfxArchetype.COLOSSAL_JADE_PILLAR, CelestialArchetype.PURE_LOTUS_EPOCH, "qiutian_finger", 0xFF4ED4A4, 20.0F, 40.0F, 30, 1.30F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        putC("wanxian_laichao", VfxArchetype.ANCIENT_ARRAY_DOMAIN, CelestialArchetype.PURE_LOTUS_EPOCH, "wanxian_array", 0xFFF7DC8B, 28.0F, 32.0F, 200, 1.34F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        putC("xuanbing_fengchuan", VfxArchetype.FROST_LOTUS_CRYSTAL, CelestialArchetype.ABYSSAL_DELUGE, "xuanbing_lotus", 0xFF8CE0FF, 22.0F, 24.0F, 36, 1.22F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        putC("lihuo_fenkong", VfxArchetype.PHOENIX_FLAME_WINGS, CelestialArchetype.SOLAR_INFERNO_SKY, "lihuo_phoenix", 0xFFE6531E, 22.0F, 26.0F, 26, 1.28F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        putC("hualong_jiubian_yin", VfxArchetype.COLOSSAL_JADE_PILLAR, CelestialArchetype.SOLAR_INFERNO_SKY, "vfx_hualong_yin", 0xFFF5C242, 24.0F, 36.0F, 28, 1.28F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        putC("wulei_zhengfa", VfxArchetype.TRIBULATION_STORM_DOME, CelestialArchetype.THUNDER_CATACLYSM, "vfx_wulei", 0xFF8FB8FF, 22.0F, 36.0F, 48, 1.28F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        putC("qinglian_jianyu_zhen", VfxArchetype.STAR_RIVER_SANCTUARY, CelestialArchetype.STAR_RIVER_DESCENT, "vfx_qinglian_jy", 0xFF66E8B5, 22.0F, 34.0F, 70, 1.24F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        putC("xuanwu_zhenhai_jie", VfxArchetype.TALISMAN_VEIL_BARRIER, CelestialArchetype.ABYSSAL_DELUGE, "vfx_xuanwu_jie", 0xFF4CA6B8, 22.0F, 26.0F, 160, 1.22F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        putC("kuangfeng_longjuan", VfxArchetype.GALE_SPIRAL_VORTEX, CelestialArchetype.ABYSSAL_DELUGE, "vfx_longjuan", 0xFF99F0DC, 18.0F, 34.0F, 80, 1.26F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        putC("chiyan_liuxing", VfxArchetype.PHOENIX_FLAME_WINGS, CelestialArchetype.SOLAR_INFERNO_SKY, "vfx_liuxing", 0xFFFF5C33, 22.0F, 32.0F, 80, 1.30F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        putC("senluo_wanxiang", VfxArchetype.SOLAR_INK_VINE_REALM, CelestialArchetype.PURE_LOTUS_EPOCH, "vfx_senluo", 0xFF4CD964, 22.0F, 28.0F, 80, 1.22F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        putC("qingshang_pozhen_qu", VfxArchetype.JADE_RIPPLE_WARD, CelestialArchetype.PURE_LOTUS_EPOCH, "vfx_qingshang", 0xFFD9B3FF, 24.0F, 24.0F, 36, 1.22F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        putC("jingxiang_huanying", VfxArchetype.CAUSAL_RIFT_SEVER, CelestialArchetype.CAUSAL_SKY_REND, "vfx_jingxiang", 0xFFBFE6FF, 18.0F, 24.0F, 100, 1.18F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        putC("bubu_shenglian", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, CelestialArchetype.PURE_LOTUS_EPOCH, "vfx_bubu", 0xFF88F2C2, 18.0F, 24.0F, 90, 1.18F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        putC("fumo_jinzhong", VfxArchetype.TALISMAN_VEIL_BARRIER, CelestialArchetype.SOLAR_INFERNO_SKY, "vfx_fumo", 0xFFFFD166, 18.0F, 26.0F, 160, 1.24F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        putC("zidian_kuanglan", VfxArchetype.LIGHTNING_FRACTAL_BOLT, CelestialArchetype.THUNDER_CATACLYSM, "vfx_kuanglan", 0xFFC285FF, 20.0F, 38.0F, 22, 1.28F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        putC("xuangang_jianlun", VfxArchetype.ORBITING_SWORD_CROWN, CelestialArchetype.STAR_RIVER_DESCENT, "vfx_xuangang", 0xFFE0F2FE, 20.0F, 26.0F, 60, 1.24F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        putC("taiyin_yuehua_jie", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, CelestialArchetype.STAR_RIVER_DESCENT, "vfx_taiyin", 0xFFC7D2FE, 24.0F, 28.0F, 140, 1.24F, S2CVfxBurstPayload.BURST_STAR_BURST);
        putC("huangquan_mingwu", VfxArchetype.SOLAR_INK_VINE_REALM, CelestialArchetype.XUSHEN_SOUL_ECLIPSE, "vfx_huangquan", 0xFF9370DB, 24.0F, 28.0F, 100, 1.20F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        putC("tiangang_zhenyue_yin", VfxArchetype.SUNDERING_WAVE_CLEAVE, CelestialArchetype.SOLAR_INFERNO_SKY, "vfx_tiangang", 0xFFD4AF37, 22.0F, 30.0F, 100, 1.28F, S2CVfxBurstPayload.BURST_IMPACT_RING);
        putC("zhoutian_xinghui", VfxArchetype.COLOSSAL_JADE_PILLAR, CelestialArchetype.STAR_RIVER_DESCENT, "vfx_zhoutian", 0xFF7DD3FC, 20.0F, 38.0F, 26, 1.26F, S2CVfxBurstPayload.BURST_STAR_BURST);
        putC("bihai_chaosheng", VfxArchetype.CANGHAI_TIDAL_CURTAIN, CelestialArchetype.ABYSSAL_DELUGE, "vfx_chaosheng", 0xFF38BDF8, 26.0F, 24.0F, 34, 1.26F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        putC("jinwu_huayi", VfxArchetype.PHOENIX_FLAME_WINGS, CelestialArchetype.SOLAR_INFERNO_SKY, "vfx_jinwu_hy", 0xFFFF9F1C, 24.0F, 32.0F, 32, 1.28F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        putC("bingpo_yinlei", VfxArchetype.FROST_LOTUS_CRYSTAL, CelestialArchetype.THUNDER_CATACLYSM, "vfx_bingpo", 0xFFA5F3FC, 22.0F, 28.0F, 30, 1.26F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        putC("wanmu_huichun_zhen", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, CelestialArchetype.PURE_LOTUS_EPOCH, "vfx_wanmu", 0xFF4ADE80, 26.0F, 26.0F, 120, 1.22F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        putC("pofuchenzhou_jue", VfxArchetype.PHOENIX_FLAME_WINGS, CelestialArchetype.SOLAR_INFERNO_SKY, "vfx_pofu", 0xFFEF4444, 22.0F, 26.0F, 36, 1.26F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        putC("qianyu_hushen_gang", VfxArchetype.ORBITING_SWORD_CROWN, CelestialArchetype.STAR_RIVER_DESCENT, "vfx_qianyu", 0xFFE2E8F0, 18.0F, 24.0F, 160, 1.20F, S2CVfxBurstPayload.BURST_STAR_BURST);
        putC("jiugong_suoling_zhen", VfxArchetype.ANCIENT_ARRAY_DOMAIN, CelestialArchetype.CHRONO_STASIS_REALM, "vfx_jiugong", 0xFFFBBF24, 26.0F, 28.0F, 100, 1.26F, S2CVfxBurstPayload.BURST_RUNE_PULSE);

        // 仙台 30 门 + 虚神 1 门：严格按 V3 7.2 节映射 8 大改天换地天穹异象，实体宽 26~68m / 高 30~115m
        // 1. THUNDER_CATACLYSM（劫渊压天）
        putC("jiuxiao_thunder", VfxArchetype.TRIBULATION_STORM_DOME, CelestialArchetype.THUNDER_CATACLYSM, "jiuxiao_cloud", 0xFFC599FF, 38.0F, 110.0F, 110, 1.55F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        putC("fenglei_wanli", VfxArchetype.TRIBULATION_STORM_DOME, CelestialArchetype.THUNDER_CATACLYSM, "vfx_fenglei", 0xFF7DD3FC, 36.0F, 102.0F, 100, 1.50F, S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE);
        putC("bahuang_longyin", VfxArchetype.COLOSSAL_JADE_PILLAR, CelestialArchetype.THUNDER_CATACLYSM, "vfx_bahuang", 0xFFFBBF24, 34.0F, 95.0F, 44, 1.52F, S2CVfxBurstPayload.BURST_IMPACT_RING);

        // 2. STAR_RIVER_DESCENT（永夜星穹）
        putC("xinghe_qingxie", VfxArchetype.STAR_RIVER_SANCTUARY, CelestialArchetype.STAR_RIVER_DESCENT, "xinghe_dome", 0xFF9EC5FF, 38.0F, 96.0F, 108, 1.55F, S2CVfxBurstPayload.BURST_STAR_BURST);
        putC("jianhai_xuantian", VfxArchetype.STAR_RIVER_SANCTUARY, CelestialArchetype.STAR_RIVER_DESCENT, "vfx_jianhai", 0xFFE0F2FE, 34.0F, 92.0F, 64, 1.48F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        putC("ziwei_xingluo", VfxArchetype.COLOSSAL_JADE_PILLAR, CelestialArchetype.STAR_RIVER_DESCENT, "vfx_ziwei", 0xFFC084FC, 32.0F, 105.0F, 62, 1.50F, S2CVfxBurstPayload.BURST_STAR_BURST);
        putC("qiankun_xingdou", VfxArchetype.ANCIENT_ARRAY_DOMAIN, CelestialArchetype.STAR_RIVER_DESCENT, "vfx_qiankun", 0xFF818CF8, 40.0F, 88.0F, 160, 1.54F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        putC("hongmeng_jianyu", VfxArchetype.STAR_RIVER_SANCTUARY, CelestialArchetype.STAR_RIVER_DESCENT, "vfx_hongmeng", 0xFFA7F3D0, 38.0F, 108.0F, 92, 1.55F, S2CVfxBurstPayload.BURST_SWORD_SLASH);

        // 3. ABYSSAL_DELUGE（沧海覆天）
        putC("canghai_futian", VfxArchetype.CANGHAI_TIDAL_CURTAIN, CelestialArchetype.ABYSSAL_DELUGE, "canghai_wave", 0xFF3CCAC4, 30.0F, 30.0F, 38, 1.52F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        putC("xuanming_chaoxi", VfxArchetype.CANGHAI_TIDAL_CURTAIN, CelestialArchetype.ABYSSAL_DELUGE, "vfx_xuanming", 0xFF2DD4BF, 34.0F, 34.0F, 60, 1.50F, S2CVfxBurstPayload.BURST_WATER_SPLASH);
        putC("jiyuan_bingfeng", VfxArchetype.FROST_LOTUS_CRYSTAL, CelestialArchetype.ABYSSAL_DELUGE, "vfx_jiyuan", 0xFF67E8F9, 32.0F, 34.0F, 80, 1.50F, S2CVfxBurstPayload.BURST_FROST_SHATTER);
        putC("kunlun_yuxue", VfxArchetype.FROST_LOTUS_CRYSTAL, CelestialArchetype.ABYSSAL_DELUGE, "vfx_kunlun", 0xFFE0F7FA, 36.0F, 36.0F, 120, 1.50F, S2CVfxBurstPayload.BURST_FROST_SHATTER);

        // 4. PURE_LOTUS_EPOCH（青莲重塑净土）
        putC("qinglian_jingshi", VfxArchetype.TWELVE_PETAL_JADE_LOTUS, CelestialArchetype.PURE_LOTUS_EPOCH, "qinglian_sanctuary", 0xFF6BD8B8, 28.0F, 30.0F, 160, 1.50F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        putC("taigu_qingtengjie", VfxArchetype.SOLAR_INK_VINE_REALM, CelestialArchetype.PURE_LOTUS_EPOCH, "taigu_vine", 0xFF22C55E, 30.0F, 38.0F, 120, 1.48F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        putC("yihua_jiemu", VfxArchetype.TALISMAN_VEIL_BARRIER, CelestialArchetype.PURE_LOTUS_EPOCH, "vfx_yihua", 0xFFF9A8D4, 26.0F, 32.0F, 70, 1.42F, S2CVfxBurstPayload.BURST_LOTUS_BLOOM);
        putC("shanhe_zhenmoyin", VfxArchetype.COLOSSAL_JADE_PILLAR, CelestialArchetype.PURE_LOTUS_EPOCH, "vfx_shanhe", 0xFFEAB308, 34.0F, 55.0F, 48, 1.54F, S2CVfxBurstPayload.BURST_IMPACT_RING);

        // 5. CHRONO_STASIS_REALM（太初时停 / 逆转）
        putC("dingxian_shu", VfxArchetype.STASIS_CHRONO_SPHERE, CelestialArchetype.CHRONO_STASIS_REALM, "dingxian_seal", 0xFFCFE8FF, 28.0F, 42.0F, 100, 1.48F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        putC("sushi_guiyuan", VfxArchetype.ARMILLARY_TIME_REVERSAL, CelestialArchetype.CHRONO_STASIS_REALM, "sushi_astrolabe", 0xFFF2C96B, 30.0F, 46.0F, 48, 1.48F, S2CVfxBurstPayload.BURST_STAR_BURST);
        putC("tijie_huashen", VfxArchetype.ARMILLARY_TIME_REVERSAL, CelestialArchetype.CHRONO_STASIS_REALM, "vfx_tijie", 0xFFD8B4FE, 26.0F, 38.0F, 52, 1.44F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        putC("huadao_guixu", VfxArchetype.STASIS_CHRONO_SPHERE, CelestialArchetype.CHRONO_STASIS_REALM, "vfx_huadao", 0xFF94A3B8, 32.0F, 48.0F, 60, 1.46F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        putC("yanchu_fasui", VfxArchetype.ARMILLARY_TIME_REVERSAL, CelestialArchetype.CHRONO_STASIS_REALM, "vfx_yanchu", 0xFFFACC15, 34.0F, 56.0F, 46, 1.50F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
        putC("guangyin_chizhi", VfxArchetype.STASIS_CHRONO_SPHERE, CelestialArchetype.CHRONO_STASIS_REALM, "vfx_guangyin", 0xFFE2E8F0, 36.0F, 60.0F, 120, 1.48F, S2CVfxBurstPayload.BURST_STAR_BURST);

        // 6. CAUSAL_SKY_REND（苍穹撕裂）
        putC("duanyin_zhanguo", VfxArchetype.CAUSAL_RIFT_SEVER, CelestialArchetype.CAUSAL_SKY_REND, "duanyin_line", 0xFFDDE8FF, 28.0F, 52.0F, 32, 1.50F, S2CVfxBurstPayload.BURST_RIFT_TEAR);
        putC("suodi_chengcun", VfxArchetype.CAUSAL_RIFT_SEVER, CelestialArchetype.CAUSAL_SKY_REND, "suodi_rift", 0xFF8BEAD8, 28.0F, 42.0F, 32, 1.46F, S2CVfxBurstPayload.BURST_RIFT_TEAR);
        putC("zhanxian_feidao", VfxArchetype.SPEAR_STREAK_PIERCE, CelestialArchetype.CAUSAL_SKY_REND, "vfx_zhanxian", 0xFFFFF1F2, 24.0F, 48.0F, 24, 1.50F, S2CVfxBurstPayload.BURST_SWORD_SLASH);
        putC("taixu_mingjing", VfxArchetype.CAUSAL_RIFT_SEVER, CelestialArchetype.CAUSAL_SKY_REND, "taixu_mirror", 0xFFBAE6FD, 30.0F, 40.0F, 100, 1.46F, S2CVfxBurstPayload.BURST_STAR_BURST);

        // 7. SOLAR_INFERNO_SKY（焚天大日）
        putC("jinwu_hengkong", VfxArchetype.PHOENIX_FLAME_WINGS, CelestialArchetype.SOLAR_INFERNO_SKY, "jinwu_sun", 0xFFFB923C, 34.0F, 92.0F, 46, 1.54F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        putC("chidi_qianli", VfxArchetype.PHOENIX_FLAME_WINGS, CelestialArchetype.SOLAR_INFERNO_SKY, "vfx_chidi", 0xFFFF5722, 38.0F, 82.0F, 120, 1.52F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);
        putC("yunxing_zhuishi", VfxArchetype.TRIBULATION_STORM_DOME, CelestialArchetype.SOLAR_INFERNO_SKY, "vfx_yunxing", 0xFFF59E0B, 36.0F, 105.0F, 56, 1.55F, S2CVfxBurstPayload.BURST_FLAME_ERUPT);

        // 8. XUSHEN_SOUL_ECLIPSE（虚神蚀天）
        putC("xushen_shu", VfxArchetype.SOLAR_INK_VINE_REALM, CelestialArchetype.XUSHEN_SOUL_ECLIPSE, "xushen_chain", 0xFFD98CEB, 28.0F, 72.0F, 44, 1.50F, S2CVfxBurstPayload.BURST_INK_DISPERSE);
        putC("fengtian_suoling", VfxArchetype.SOLAR_INK_VINE_REALM, CelestialArchetype.XUSHEN_SOUL_ECLIPSE, "vfx_fengtian", 0xFFFDE68A, 30.0F, 85.0F, 120, 1.48F, S2CVfxBurstPayload.BURST_RUNE_PULSE);
    }

    private ArtVfxProfiles() {
    }

    private static void put(String path, VfxArchetype arch, String kind, int primary,
                            float radius, float length, int durationTicks, float intensity, int burstKind) {
        putC(path, arch, CelestialArchetype.NONE, kind, primary, radius, length, durationTicks, intensity, burstKind);
    }

    private static void putC(String path, VfxArchetype arch, CelestialArchetype celestial, String kind, int primary,
                             float radius, float length, int durationTicks, float intensity, int burstKind) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("penglai", path);
        int secondary = VfxArchetype.deriveSecondaryRgb(primary);
        int accent = VfxArchetype.deriveAccentRgb(primary);
        PROFILES.put(id, new VfxProfile(arch, celestial, kind, primary, secondary, accent, radius, length, durationTicks, intensity, burstKind));
    }

    public static VfxProfile get(ResourceLocation artId) {
        return PROFILES.getOrDefault(artId, DEFAULT_PROFILE);
    }

    public static ArtEffectEntity spawn(ServerLevel level, ServerPlayer owner, ResourceLocation artId,
                                        ArtTier tier, Vec3 pos, float baseDamage) {
        VfxProfile p = get(artId);
        ArtEffectEntity e = ArtEffectEntity.spawn(level, owner, p.effectKind(), p.archetype(), p.celestial(), tier, pos,
                p.radius(), p.length(), p.durationTicks(),
                p.primaryColor(), p.secondaryColor(), p.accentColor(), p.intensity(), baseDamage);
        e.setArtId(artId);
        return e;
    }

    public static ArtEffectEntity spawnOverride(ServerLevel level, ServerPlayer owner, ResourceLocation artId,
                                                ArtTier tier, Vec3 pos, float radius, float length,
                                                int durationTicks, float baseDamage) {
        VfxProfile p = get(artId);
        ArtEffectEntity e = ArtEffectEntity.spawn(level, owner, p.effectKind(), p.archetype(), p.celestial(), tier, pos,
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
        S2CVfxBurstPayload.sendNear(level, pos.x, pos.y, pos.z, Math.max(96.0, radius * 6.0), payload);
    }

    public static int size() {
        return PROFILES.size();
    }
}
