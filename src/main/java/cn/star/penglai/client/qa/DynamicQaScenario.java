package cn.star.penglai.client.qa;

import cn.star.penglai.art.ArtTier;

import java.util.List;
import java.util.Locale;

public final class DynamicQaScenario {
    public enum SpawnKind {
        ART_EFFECT,
        TRIBULATION_LIGHTNING,
        REFINING_CAGE,
        FORMATION_ARRAY
    }

    public enum CameraPreset {
        CLOSE_FRONT(0.5, 1.0, 1.0, 180.0F, -6.0F, 74, false),
        MID_FRONT_LOW(0.5, 1.5, 4.0, 180.0F, -6.0F, 74, false),
        HUALONG_WIDE(0.5, 4.0, 14.0, 180.0F, -14.0F, 82, false),
        COSMIC_SKY(0.5, 5.0, 24.0, 180.0F, -22.0F, 88, false),
        SELF_THIRD_BACK(0.5, 0.0, -10.0, 180.0F, -8.0F, 74, true),
        COSMIC_ORBIT(0.5, 0.0, -10.0, 180.0F, -10.0F, 88, false),
        XUSHEN_SIDE(-2.5, 0.0, -10.5, -102.0F, -7.0F, 86, false),
        FORMATION_OVERLOOK(0.5, 3.5, 3.0, 180.0F, 8.0F, 76, false);

        public final double playerX;
        public final double playerYOffset;
        public final double playerZ;
        public final float yaw;
        public final float pitch;
        public final int fov;
        public final boolean thirdPersonBack;

        CameraPreset(double playerX, double playerYOffset, double playerZ,
                     float yaw, float pitch, int fov, boolean thirdPersonBack) {
            this.playerX = playerX;
            this.playerYOffset = playerYOffset;
            this.playerZ = playerZ;
            this.yaw = yaw;
            this.pitch = pitch;
            this.fov = fov;
            this.thirdPersonBack = thirdPersonBack;
        }
    }

    public enum LightingMode {
        DAY("day", "白昼晴空", 6000L),
        DUSK("dusk", "黄昏暮霭", 12600L);

        public final String id;
        public final String labelZh;
        public final long dayTime;

        LightingMode(String id, String labelZh, long dayTime) {
            this.id = id;
            this.labelZh = labelZh;
            this.dayTime = dayTime;
        }

        public static List<LightingMode> resolve(String setting) {
            if (setting == null || setting.isBlank() || setting.equalsIgnoreCase("both")) {
                return List.of(DAY, DUSK);
            }
            String norm = setting.trim().toLowerCase(Locale.ROOT);
            if (norm.equals("day")) {
                return List.of(DAY);
            }
            if (norm.equals("dusk")) {
                return List.of(DUSK);
            }
            return List.of(DAY, DUSK);
        }
    }

    public record VfxCase(
            String id,
            String displayName,
            String tierLabel,
            String archetypeLabel,
            SpawnKind spawnKind,
            String effectKind,
            ArtTier tier,
            float radius,
            float length,
            int durationTicks,
            int colorHex,
            CameraPreset camera,
            double offsetY,
            float velX,
            float velZ,
            boolean special
    ) {
        public int[] captureTicks() {
            int dur = Math.max(10, durationTicks);
            int f1 = Math.max(1, Math.round(dur * 0.18F));
            int f2 = Math.max(f1 + 1, Math.round(dur * 0.48F));
            int f3 = Math.max(f2 + 1, Math.round(dur * 0.75F));
            int f4 = Math.max(f3 + 1, Math.min(dur - 1, Math.round(dur * 0.92F)));
            return new int[]{f1, f2, f3, f4};
        }

        public boolean matchesFilter(String filter) {
            if (filter == null || filter.isBlank()) {
                return true;
            }
            String norm = filter.trim().toLowerCase(Locale.ROOT);
            return id.toLowerCase(Locale.ROOT).startsWith(norm)
                    || id.toLowerCase(Locale.ROOT).contains(norm)
                    || archetypeLabel.toLowerCase(Locale.ROOT).contains(norm)
                    || effectKind.toLowerCase(Locale.ROOT).contains(norm);
        }
    }

    public static final float[] FRAME_PROGRESS_LABELS = {0.00F, 0.18F, 0.48F, 0.75F, 0.92F};
    public static final double ARENA_CENTER_X = 0.5;
    public static final double ARENA_FLOOR_Y = -60.0;
    public static final double ARENA_CENTER_Z = -10.0;

    private static final List<VfxCase> CORE_VFX_CASES = List.of(
            // 道宫 5 大母版（中近景 FOV 74°，展示清晰像素纹理、贴地爬坡与碎屑）
            art("qingfeng_blade", "青风刃", "道宫", "SPIRIT_ARC_SLASH",
                    "qingfeng_blade", ArtTier.DAOGONG_MINOR, 3.6F, 5.5F, 28, 0xFFA2E8D8,
                    CameraPreset.CLOSE_FRONT, 1.4, 0.08F, 0.0F),
            art("yulei_bolt", "御雷术", "道宫", "LIGHTNING_FRACTAL_BOLT",
                    "yulei_bolt", ArtTier.DAOGONG_MINOR, 3.8F, 14.0F, 26, 0xFF8BE8FF,
                    CameraPreset.MID_FRONT_LOW, 0.0, 0.0F, 0.0F),
            art("luoshui_ring", "洛水赋", "道宫", "JADE_RIPPLE_WARD",
                    "luoshui_ring", ArtTier.DAOGONG_MINOR, 6.5F, 1.2F, 30, 0xFF7FDAD2,
                    CameraPreset.MID_FRONT_LOW, 0.12, 0.0F, 0.0F),
            art("xuanshi_wall", "玄石障", "道宫", "TALISMAN_VEIL_BARRIER",
                    "xuanshi_wall", ArtTier.DAOGONG_MINOR, 3.6F, 4.2F, 44, 0xFF9AC0B8,
                    CameraPreset.CLOSE_FRONT, 0.0, 0.0F, 0.0F),
            art("shenhuo_plume", "神火诀", "道宫", "GALE_SPIRAL_VORTEX",
                    "shenhuo_plume", ArtTier.DAOGONG_MINOR, 3.2F, 4.8F, 32, 0xFFFF8F52,
                    CameraPreset.CLOSE_FRONT, 1.2, 0.06F, 0.0F),

            // 四极 3 大母版（中近景 FOV 74°）
            art("luangu_wave", "乱古斧罡", "四极", "SUNDERING_WAVE_CLEAVE",
                    "luangu_wave", ArtTier.SIJI_WEAPON, 8.5F, 10.0F, 30, 0xFFE6BE6B,
                    CameraPreset.MID_FRONT_LOW, 0.4, 0.12F, 0.0F),
            art("liuyun_trail", "流云刺", "四极", "SPEAR_STREAK_PIERCE",
                    "liuyun_trail", ArtTier.SIJI_WEAPON, 4.2F, 12.0F, 28, 0xFFD9F3F0,
                    CameraPreset.CLOSE_FRONT, 1.8, 0.0F, 0.0F),
            art("qinglian_orbit", "青莲回锋", "四极", "ORBITING_SWORD_CROWN",
                    "qinglian_orbit", ArtTier.SIJI_WEAPON, 3.6F, 3.0F, 44, 0xFF7CE0BD,
                    CameraPreset.SELF_THIRD_BACK, 0.9, 0.0F, 0.0F),

            // 化龙 4 大母版（中广角 FOV 82°, pitch=-14°, 镇压山河尺度）
            art("liangyi_array", "两仪剑阵", "化龙", "ANCIENT_ARRAY_DOMAIN",
                    "liangyi_array", ArtTier.HUALONG_HIGH, 22.0F, 26.0F, 64, 0xFFDAEBF5,
                    CameraPreset.HUALONG_WIDE, 0.08, 0.0F, 0.0F),
            art("xuanbing_lotus", "玄冰封川", "化龙", "FROST_LOTUS_CRYSTAL",
                    "xuanbing_lotus", ArtTier.HUALONG_HIGH, 18.0F, 24.0F, 44, 0xFF9BE7FF,
                    CameraPreset.HUALONG_WIDE, 0.0, 0.0F, 0.0F),
            art("lihuo_phoenix", "离火焚空", "化龙", "PHOENIX_FLAME_WINGS",
                    "lihuo_phoenix", ArtTier.HUALONG_HIGH, 20.0F, 26.0F, 36, 0xFFFF7A3B,
                    CameraPreset.HUALONG_WIDE, 5.0, 0.10F, 0.10F),
            art("qiutian_finger", "囚天指", "化龙", "COLOSSAL_JADE_PILLAR",
                    "qiutian_finger", ArtTier.HUALONG_HIGH, 20.0F, 40.0F, 40, 0xFF83DEC2,
                    CameraPreset.HUALONG_WIDE, 0.0, 0.0F, 0.0F),

            // 仙台与秘术 8 大母版（广角仰望苍穹 FOV 88°, pitch=-22°, 改天换地全览）
            art("jiuxiao_cloud", "九霄神雷·劫渊压天", "仙台", "TRIBULATION_STORM_DOME",
                    "jiuxiao_cloud", ArtTier.XIANTAI_IMMORTAL, 34.0F, 98.0F, 72, 0xFFC599FF,
                    CameraPreset.COSMIC_SKY, 0.0, 0.0F, 0.0F),
            art("xinghe_dome", "星河倾泻·永夜星穹", "仙台", "STAR_RIVER_SANCTUARY",
                    "xinghe_dome", ArtTier.XIANTAI_IMMORTAL, 36.0F, 92.0F, 68, 0xFF9EC5FF,
                    CameraPreset.COSMIC_SKY, 0.0, 0.0F, 0.0F),
            art("canghai_wave", "沧海覆天·巨浪横扫", "仙台", "CANGHAI_TIDAL_CURTAIN",
                    "canghai_wave", ArtTier.XIANTAI_IMMORTAL, 30.0F, 32.0F, 44, 0xFF4CD6C8,
                    CameraPreset.COSMIC_SKY, 0.0, 0.08F, 0.14F),
            art("qinglian_sanctuary", "青莲净世·重塑净土", "仙台", "TWELVE_PETAL_JADE_LOTUS",
                    "qinglian_sanctuary", ArtTier.XIANTAI_IMMORTAL, 28.0F, 30.0F, 64, 0xFF7CE8C5,
                    CameraPreset.COSMIC_SKY, 0.10, 0.0F, 0.0F),
            art("dingxian_seal", "定仙术·太初时停", "仙台", "STASIS_CHRONO_SPHERE",
                    "dingxian_seal", ArtTier.XIANTAI_IMMORTAL, 24.0F, 38.0F, 52, 0xFFE9F2FF,
                    CameraPreset.COSMIC_SKY, 0.95, 0.0F, 0.0F),
            art("sushi_astrolabe", "溯时归元·逆转浑天", "仙台", "ARMILLARY_TIME_REVERSAL",
                    "sushi_astrolabe", ArtTier.XIANTAI_IMMORTAL, 26.0F, 40.0F, 48, 0xFFFFE59E,
                    CameraPreset.COSMIC_ORBIT, 0.4, 0.0F, 0.0F),
            art("duanyin_rift", "断因斩果·苍穹撕裂", "仙台", "CAUSAL_RIFT_SEVER",
                    "duanyin_line", ArtTier.XIANTAI_IMMORTAL, 26.0F, 46.0F, 44, 0xFFE6E9F5,
                    CameraPreset.COSMIC_SKY, 2.5, 0.0F, 0.0F),
            art("xushen_chain", "虚神缚魂链·蚀天", "秘术", "SOLAR_INK_VINE_REALM",
                    "xushen_chain", ArtTier.SPECIAL_SECRET, 24.0F, 68.0F, 38, 0xFFD98CEB,
                    CameraPreset.XUSHEN_SIDE, 1.2, 0.0F, 0.0F),

            // 3 组特殊核心系统
            special("tribulation_zixiao", "仙三渡劫·紫霄神雷", "渡劫", "TRIBULATION_LIGHTNING",
                    SpawnKind.TRIBULATION_LIGHTNING, "tribulation_zixiao", 14.0F, 115.0F, 44, 0xFFD69EFF,
                    CameraPreset.COSMIC_SKY),
            special("refining_cage", "活炼·炼妖丹炉与灵核", "活炼", "REFINING_FURNACE_CAGE",
                    SpawnKind.REFINING_CAGE, "refining_cage", 6.5F, 8.0F, 52, 0xFFFF9B47,
                    CameraPreset.CLOSE_FRONT),
            special("formation_spirit", "阵法·灵玉聚灵大阵", "阵法", "FORMATION_CORE_ARRAY",
                    SpawnKind.FORMATION_ARRAY, "spirit_gathering", 8.0F, 6.0F, 48, 0xFF5EEAD4,
                    CameraPreset.FORMATION_OVERLOOK)
    );

    private DynamicQaScenario() {
    }

    private static VfxCase art(String id, String displayName, String tierLabel, String archetypeLabel,
                               String effectKind, ArtTier tier, float radius, float length,
                               int durationTicks, int colorHex, CameraPreset camera,
                               double offsetY, float velX, float velZ) {
        return new VfxCase(id, displayName, tierLabel, archetypeLabel, SpawnKind.ART_EFFECT,
                effectKind, tier, radius, length, durationTicks, colorHex, camera, offsetY, velX, velZ, false);
    }

    private static VfxCase special(String id, String displayName, String tierLabel, String archetypeLabel,
                                   SpawnKind spawnKind, String effectKind, float radius, float length,
                                   int durationTicks, int colorHex, CameraPreset camera) {
        return new VfxCase(id, displayName, tierLabel, archetypeLabel, spawnKind,
                effectKind, ArtTier.XIANTAI_IMMORTAL, radius, length, durationTicks, colorHex, camera,
                0.0, 0.0F, 0.0F, true);
    }

    public static List<VfxCase> allCases() {
        return CORE_VFX_CASES;
    }

    public static List<VfxCase> selectCases(String phase, String filter) {
        String normPhase = phase == null ? "all" : phase.trim().toLowerCase(Locale.ROOT);
        if (normPhase.equals("items") || normPhase.equals("v4_hud") || normPhase.equals("v4_all")) {
            return List.of();
        }
        return CORE_VFX_CASES.stream()
                .filter(c -> {
                    if (normPhase.equals("special")) {
                        return c.special();
                    }
                    if (normPhase.equals("vfx")) {
                        return !c.special();
                    }
                    return true;
                })
                .filter(c -> c.matchesFilter(filter))
                .toList();
    }

    public static boolean shouldRunItems(String phase) {
        String normPhase = phase == null ? "all" : phase.trim().toLowerCase(Locale.ROOT);
        return normPhase.equals("all") || normPhase.equals("items") || normPhase.equals("v4_all");
    }

    public static boolean shouldRunUiTabs(String phase) {
        String normPhase = phase == null ? "all" : phase.trim().toLowerCase(Locale.ROOT);
        return normPhase.equals("all") || normPhase.equals("items");
    }

    public static boolean shouldRunV4Hud(String phase) {
        String normPhase = phase == null ? "all" : phase.trim().toLowerCase(Locale.ROOT);
        return normPhase.equals("v4_hud") || normPhase.equals("v4_all");
    }

    public static boolean isV4AllPhase(String phase) {
        String normPhase = phase == null ? "all" : phase.trim().toLowerCase(Locale.ROOT);
        return normPhase.equals("v4_all");
    }

    public static boolean matchesItemFilter(String itemId, String filter) {
        if (filter == null || filter.isBlank()) {
            return true;
        }
        String norm = filter.trim().toLowerCase(Locale.ROOT);
        String id = itemId.toLowerCase(Locale.ROOT);
        return id.startsWith(norm) || id.contains(norm);
    }
}
