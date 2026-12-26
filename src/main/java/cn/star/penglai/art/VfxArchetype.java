package cn.star.penglai.art;

import java.util.Map;

public enum VfxArchetype {
    SPIRIT_ARC_SLASH(0xFF5ED8BC, 0xFF266E64, 0xFFF2FFFC, 0.10F, 0.72F, 1.0F),
    LIGHTNING_FRACTAL_BOLT(0xFFC599FF, 0xFF451475, 0xFFFFF5FF, 0.10F, 0.55F, 1.25F),
    JADE_RIPPLE_WARD(0xFF38B8AE, 0xFF1F6863, 0xFFEFFFFC, 0.14F, 0.73F, 0.9F),
    TALISMAN_VEIL_BARRIER(0xFF4DA699, 0xFF1D4B45, 0xFFECFFF9, 0.15F, 0.74F, 0.85F),
    GALE_SPIRAL_VORTEX(0xFF8BE2CB, 0xFF2A6459, 0xFFF2FFFC, 0.14F, 0.73F, 1.0F),
    SUNDERING_WAVE_CLEAVE(0xFFE8B044, 0xFF6B4214, 0xFFFFF6DC, 0.10F, 0.72F, 1.1F),
    SPEAR_STREAK_PIERCE(0xFFCBE8F0, 0xFF2E5566, 0xFFFFFFFF, 0.08F, 0.70F, 1.05F),
    ORBITING_SWORD_CROWN(0xFF7CE0BD, 0xFF266B5A, 0xFFF2FFFA, 0.15F, 0.74F, 1.0F),
    ANCIENT_ARRAY_DOMAIN(0xFF78D2C8, 0xFF16323B, 0xFFF5FAFF, 0.14F, 0.74F, 1.15F),
    FROST_LOTUS_CRYSTAL(0xFF8CE0FF, 0xFF286C8F, 0xFFF2FAFF, 0.16F, 0.74F, 1.05F),
    PHOENIX_FLAME_WINGS(0xFFE6531E, 0xFF6E1B12, 0xFFFFE6A8, 0.12F, 0.72F, 1.15F),
    COLOSSAL_JADE_PILLAR(0xFF4ED4A4, 0xFF1B5E4E, 0xFFEFFFF9, 0.16F, 0.74F, 1.2F),
    TRIBULATION_STORM_DOME(0xFFA87BFF, 0xFF24113D, 0xFFF8ECFF, 0.15F, 0.74F, 1.3F),
    STAR_RIVER_SANCTUARY(0xFF9AC8FF, 0xFF0D1938, 0xFFFFFFFF, 0.15F, 0.74F, 1.3F),
    CANGHAI_TIDAL_CURTAIN(0xFF3CCAC4, 0xFF0E3C52, 0xFFECFFFD, 0.15F, 0.72F, 1.25F),
    TWELVE_PETAL_JADE_LOTUS(0xFF6BD8B8, 0xFF1E6B5C, 0xFFF2FFF9, 0.22F, 0.74F, 1.2F),
    STASIS_CHRONO_SPHERE(0xFFCFE8FF, 0xFF172B47, 0xFFFFFFFF, 0.08F, 0.74F, 1.1F),
    ARMILLARY_TIME_REVERSAL(0xFFF2C96B, 0xFF58B8AE, 0xFFFFF6D6, 0.18F, 0.74F, 1.15F),
    CAUSAL_RIFT_SEVER(0xFFDDE8FF, 0xFF120A24, 0xFFFFFFFF, 0.10F, 0.72F, 1.15F),
    SOLAR_INK_VINE_REALM(0xFFD694EB, 0xFF2A1042, 0xFFFDF2FF, 0.16F, 0.74F, 1.2F);

    private static final Map<String, VfxArchetype> LEGACY_KIND_MAP = Map.ofEntries(
            Map.entry("qingfeng_blade", SPIRIT_ARC_SLASH),
            Map.entry("jiyi_wave", SPIRIT_ARC_SLASH),
            Map.entry("yulei_bolt", LIGHTNING_FRACTAL_BOLT),
            Map.entry("jiuxiao_bolt", LIGHTNING_FRACTAL_BOLT),
            Map.entry("luoshui_ring", JADE_RIPPLE_WARD),
            Map.entry("huichun_dew", JADE_RIPPLE_WARD),
            Map.entry("zhenyue_quake", JADE_RIPPLE_WARD),
            Map.entry("xuanshi_wall", TALISMAN_VEIL_BARRIER),
            Map.entry("shenhuo_plume", GALE_SPIRAL_VORTEX),
            Map.entry("luangu_wave", SUNDERING_WAVE_CLEAVE),
            Map.entry("liuyun_trail", SPEAR_STREAK_PIERCE),
            Map.entry("qinglian_orbit", ORBITING_SWORD_CROWN),
            Map.entry("liangyi_array", ANCIENT_ARRAY_DOMAIN),
            Map.entry("wanxian_array", ANCIENT_ARRAY_DOMAIN),
            Map.entry("xuanbing_lotus", FROST_LOTUS_CRYSTAL),
            Map.entry("lihuo_phoenix", PHOENIX_FLAME_WINGS),
            Map.entry("lihuo_trail", PHOENIX_FLAME_WINGS),
            Map.entry("qiutian_finger", COLOSSAL_JADE_PILLAR),
            Map.entry("douzhan_seal", COLOSSAL_JADE_PILLAR),
            Map.entry("jiuxiao_cloud", TRIBULATION_STORM_DOME),
            Map.entry("xinghe_dome", STAR_RIVER_SANCTUARY),
            Map.entry("xinghe_sword", STAR_RIVER_SANCTUARY),
            Map.entry("canghai_wave", CANGHAI_TIDAL_CURTAIN),
            Map.entry("qinglian_sanctuary", TWELVE_PETAL_JADE_LOTUS),
            Map.entry("dingxian_seal", STASIS_CHRONO_SPHERE),
            Map.entry("sushi_astrolabe", ARMILLARY_TIME_REVERSAL),
            Map.entry("duanyin_line", CAUSAL_RIFT_SEVER),
            Map.entry("suodi_rift", CAUSAL_RIFT_SEVER),
            Map.entry("taixu_mirror", CAUSAL_RIFT_SEVER),
            Map.entry("xushen_chain", SOLAR_INK_VINE_REALM),
            Map.entry("jinwu_sun", SOLAR_INK_VINE_REALM),
            Map.entry("taigu_vine", SOLAR_INK_VINE_REALM),
            Map.entry("ink_scroll_realm", SOLAR_INK_VINE_REALM)
    );

    private static final Map<String, VfxArchetype> BY_NAME = buildByName();

    private final int defaultPrimaryArgb;
    private final int defaultSecondaryArgb;
    private final int defaultAccentArgb;
    private final float fadeInEnd;
    private final float fadeOutStart;
    private final float defaultIntensity;

    VfxArchetype(int defaultPrimaryArgb, int defaultSecondaryArgb, int defaultAccentArgb,
                 float fadeInEnd, float fadeOutStart, float defaultIntensity) {
        this.defaultPrimaryArgb = defaultPrimaryArgb;
        this.defaultSecondaryArgb = defaultSecondaryArgb;
        this.defaultAccentArgb = defaultAccentArgb;
        this.fadeInEnd = fadeInEnd;
        this.fadeOutStart = fadeOutStart;
        this.defaultIntensity = defaultIntensity;
    }

    private static Map<String, VfxArchetype> buildByName() {
        var map = new java.util.HashMap<String, VfxArchetype>(values().length * 2);
        for (VfxArchetype a : values()) {
            map.put(a.name(), a);
        }
        return Map.copyOf(map);
    }

    public int defaultPrimaryArgb() {
        return defaultPrimaryArgb;
    }

    public int defaultSecondaryArgb() {
        return defaultSecondaryArgb;
    }

    public int defaultAccentArgb() {
        return defaultAccentArgb;
    }

    public float fadeInEnd() {
        return fadeInEnd;
    }

    public float fadeOutStart() {
        return fadeOutStart;
    }

    public float defaultIntensity() {
        return defaultIntensity;
    }

    public static VfxArchetype fromNameOrNull(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        return BY_NAME.get(name);
    }

    public static VfxArchetype fromKind(String kind) {
        if (kind == null || kind.isEmpty()) {
            return JADE_RIPPLE_WARD;
        }
        VfxArchetype exact = LEGACY_KIND_MAP.get(kind);
        if (exact != null) {
            return exact;
        }
        VfxArchetype byEnum = BY_NAME.get(kind);
        return byEnum != null ? byEnum : JADE_RIPPLE_WARD;
    }

    public static int deriveSecondaryRgb(int primaryArgb) {
        int r = (primaryArgb >> 16) & 0xFF;
        int g = (primaryArgb >> 8) & 0xFF;
        int b = primaryArgb & 0xFF;
        int sr = Math.max(10, (int) (r * 0.34F));
        int sg = Math.max(14, (int) (g * 0.40F));
        int sb = Math.max(20, (int) (b * 0.46F));
        return 0xFF000000 | (sr << 16) | (sg << 8) | sb;
    }

    public static int deriveAccentRgb(int primaryArgb) {
        int r = (primaryArgb >> 16) & 0xFF;
        int g = (primaryArgb >> 8) & 0xFF;
        int b = primaryArgb & 0xFF;
        int ar = Math.min(255, r + (int) ((255 - r) * 0.82F));
        int ag = Math.min(255, g + (int) ((255 - g) * 0.84F));
        int ab = Math.min(255, b + (int) ((255 - b) * 0.86F));
        return 0xFF000000 | (ar << 16) | (ag << 8) | ab;
    }
}
