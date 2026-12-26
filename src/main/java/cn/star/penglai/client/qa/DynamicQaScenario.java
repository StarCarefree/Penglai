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
        CLOSE_FRONT(0.5, -2.5, 180.0F, -4.0F, false),
        MID_FRONT(0.5, 2.0, 180.0F, -11.0F, false),
        WIDE_SKY(0.5, 8.0, 180.0F, -18.0F, false),
        SELF_THIRD_BACK(0.5, -10.0, 180.0F, -8.0F, true),
        XUSHEN_SIDE(-2.6, -9.8, -106.0F, 0.0F, false);

        public final double playerX;
        public final double playerZ;
        public final float yaw;
        public final float pitch;
        public final boolean thirdPersonBack;

        CameraPreset(double playerX, double playerZ, float yaw, float pitch, boolean thirdPersonBack) {
            this.playerX = playerX;
            this.playerZ = playerZ;
            this.yaw = yaw;
            this.pitch = pitch;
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
            int dur = Math.max(8, durationTicks);
            int f1 = Math.max(1, Math.round(dur * 0.15F));
            int f2 = Math.max(f1 + 1, Math.round(dur * 0.45F));
            int f3 = Math.max(f2 + 1, Math.round(dur * 0.72F));
            int f4 = Math.max(f3 + 1, Math.min(dur - 1, Math.round(dur * 0.90F)));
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

    public static final float[] FRAME_PROGRESS_LABELS = {0.15F, 0.45F, 0.72F, 0.90F};
    public static final double ARENA_CENTER_X = 0.5;
    public static final double ARENA_FLOOR_Y = -60.0;
    public static final double ARENA_CENTER_Z = -10.0;

    private static final List<VfxCase> CORE_VFX_CASES = List.of(
            // 道宫 5 大母版
            art("qingfeng_blade", "青风刃", "道宫", "SPIRIT_ARC_SLASH",
                    "qingfeng_blade", ArtTier.DAOGONG_MINOR, 1.3F, 2.0F, 28, 0xFFA2E8D8,
                    CameraPreset.CLOSE_FRONT, 1.2, 0.08F, 0.0F),
            art("yulei_bolt", "御雷术", "道宫", "LIGHTNING_FRACTAL_BOLT",
                    "yulei_bolt", ArtTier.DAOGONG_MINOR, 1.5F, 12.0F, 24, 0xFF8BE8FF,
                    CameraPreset.MID_FRONT, 0.0, 0.0F, 0.0F),
            art("luoshui_ring", "洛水赋", "道宫", "JADE_RIPPLE_WARD",
                    "luoshui_ring", ArtTier.DAOGONG_MINOR, 4.8F, 0.6F, 28, 0xFF7FDAD2,
                    CameraPreset.CLOSE_FRONT, 0.12, 0.0F, 0.0F),
            art("xuanshi_wall", "玄石障", "道宫", "TALISMAN_VEIL_BARRIER",
                    "xuanshi_wall", ArtTier.DAOGONG_MINOR, 2.0F, 2.6F, 44, 0xFF9AC0B8,
                    CameraPreset.CLOSE_FRONT, 0.0, 0.0F, 0.0F),
            art("shenhuo_plume", "神火诀", "道宫", "GALE_SPIRAL_VORTEX",
                    "shenhuo_plume", ArtTier.DAOGONG_MINOR, 1.4F, 2.4F, 30, 0xFFFF8F52,
                    CameraPreset.CLOSE_FRONT, 1.0, 0.05F, 0.0F),

            // 四极 3 大母版
            art("luangu_wave", "乱古斧罡", "四极", "SUNDERING_WAVE_CLEAVE",
                    "luangu_wave", ArtTier.SIJI_WEAPON, 2.4F, 7.5F, 28, 0xFFE6BE6B,
                    CameraPreset.CLOSE_FRONT, 0.4, 0.12F, 0.0F),
            art("liuyun_trail", "流云刺", "四极", "SPEAR_STREAK_PIERCE",
                    "liuyun_trail", ArtTier.SIJI_WEAPON, 1.6F, 7.6F, 26, 0xFFD9F3F0,
                    CameraPreset.CLOSE_FRONT, 1.6, 0.0F, 0.0F),
            art("qinglian_orbit", "青莲回锋", "四极", "ORBITING_SWORD_CROWN",
                    "qinglian_orbit", ArtTier.SIJI_WEAPON, 2.3F, 1.8F, 44, 0xFF7CE0BD,
                    CameraPreset.SELF_THIRD_BACK, 0.9, 0.0F, 0.0F),

            // 化龙 4 大母版
            art("liangyi_array", "两仪剑阵", "化龙", "ANCIENT_ARRAY_DOMAIN",
                    "liangyi_array", ArtTier.HUALONG_HIGH, 6.2F, 5.5F, 64, 0xFFDAEBF5,
                    CameraPreset.MID_FRONT, 0.08, 0.0F, 0.0F),
            art("xuanbing_lotus", "玄冰封川", "化龙", "FROST_LOTUS_CRYSTAL",
                    "xuanbing_lotus", ArtTier.HUALONG_HIGH, 4.2F, 4.8F, 40, 0xFF9BE7FF,
                    CameraPreset.MID_FRONT, 0.0, 0.0F, 0.0F),
            art("lihuo_phoenix", "离火焚空", "化龙", "PHOENIX_FLAME_WINGS",
                    "lihuo_phoenix", ArtTier.HUALONG_HIGH, 3.6F, 7.5F, 32, 0xFFFF7A3B,
                    CameraPreset.MID_FRONT, 1.6, 0.06F, 0.06F),
            art("qiutian_finger", "囚天指", "化龙", "COLOSSAL_JADE_PILLAR",
                    "qiutian_finger", ArtTier.HUALONG_HIGH, 3.8F, 12.0F, 36, 0xFF83DEC2,
                    CameraPreset.WIDE_SKY, 0.0, 0.0F, 0.0F),

            // 仙台与秘术 8 大母版
            art("jiuxiao_cloud", "九霄神雷·云雷解耦", "仙台", "TRIBULATION_STORM_DOME",
                    "jiuxiao_cloud", ArtTier.XIANTAI_IMMORTAL, 10.5F, 17.0F, 68, 0xFFC599FF,
                    CameraPreset.WIDE_SKY, 0.0, 0.0F, 0.0F),
            art("xinghe_dome", "星河倾泻·穹剑解耦", "仙台", "STAR_RIVER_SANCTUARY",
                    "xinghe_dome", ArtTier.XIANTAI_IMMORTAL, 10.0F, 14.5F, 64, 0xFF9EC5FF,
                    CameraPreset.WIDE_SKY, 0.0, 0.0F, 0.0F),
            art("canghai_wave", "沧海覆天", "仙台", "CANGHAI_TIDAL_CURTAIN",
                    "canghai_wave", ArtTier.XIANTAI_IMMORTAL, 6.0F, 7.0F, 36, 0xFF4CD6C8,
                    CameraPreset.MID_FRONT, 0.0, 0.05F, 0.07F),
            art("qinglian_sanctuary", "青莲净世", "仙台", "TWELVE_PETAL_JADE_LOTUS",
                    "qinglian_sanctuary", ArtTier.XIANTAI_IMMORTAL, 6.5F, 5.0F, 60, 0xFF7CE8C5,
                    CameraPreset.MID_FRONT, 0.10, 0.0F, 0.0F),
            art("dingxian_seal", "定仙术", "仙台", "STASIS_CHRONO_SPHERE",
                    "dingxian_seal", ArtTier.XIANTAI_IMMORTAL, 2.2F, 4.5F, 48, 0xFFE9F2FF,
                    CameraPreset.CLOSE_FRONT, 0.95, 0.0F, 0.0F),
            art("sushi_astrolabe", "溯时归元", "仙台", "ARMILLARY_TIME_REVERSAL",
                    "sushi_astrolabe", ArtTier.XIANTAI_IMMORTAL, 3.6F, 4.0F, 44, 0xFFFFE59E,
                    CameraPreset.SELF_THIRD_BACK, 0.4, 0.0F, 0.0F),
            art("duanyin_rift", "断因斩果·缩地折痕", "仙台", "CAUSAL_RIFT_SEVER",
                    "duanyin_line", ArtTier.XIANTAI_IMMORTAL, 2.6F, 12.0F, 36, 0xFFE6E9F5,
                    CameraPreset.MID_FRONT, 1.4, 0.0F, 0.0F),
            art("xushen_chain", "虚神缚魂链", "秘术", "SOLAR_INK_VINE_REALM",
                    "xushen_chain", ArtTier.SPECIAL_SECRET, 1.8F, 12.0F, 36, 0xFFD98CEB,
                    CameraPreset.XUSHEN_SIDE, 1.2, 0.0F, 0.0F),

            // 3 组特殊核心系统
            special("tribulation_zixiao", "仙三渡劫·紫霄神雷", "渡劫", "TRIBULATION_LIGHTNING",
                    SpawnKind.TRIBULATION_LIGHTNING, "tribulation_zixiao", 4.0F, 24.0F, 40, 0xFFD69EFF,
                    CameraPreset.WIDE_SKY),
            special("refining_cage", "活炼·炼妖丹炉与灵核", "活炼", "REFINING_FURNACE_CAGE",
                    SpawnKind.REFINING_CAGE, "refining_cage", 2.6F, 3.0F, 52, 0xFFFF9B47,
                    CameraPreset.CLOSE_FRONT),
            special("formation_spirit", "阵法·灵玉聚灵大阵", "阵法", "FORMATION_CORE_ARRAY",
                    SpawnKind.FORMATION_ARRAY, "spirit_gathering", 6.0F, 4.0F, 48, 0xFF5EEAD4,
                    CameraPreset.MID_FRONT)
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
        if (normPhase.equals("items")) {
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
        return normPhase.equals("all") || normPhase.equals("items");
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
