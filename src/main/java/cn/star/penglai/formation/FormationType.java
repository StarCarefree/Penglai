package cn.star.penglai.formation;

import cn.star.penglai.Penglai;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public enum FormationType {
    SPIRIT_GATHERING(
            "spirit_gathering",
            "blueprint_spirit_gathering",
            6,
            2.0,
            4.0,
            1,
            0.0,
            0.40,
            0,
            false,
            false,
            4,
            4,
            new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}},
            0x5EEAD4,
            "formation_tex_spirit_gathering"
    ),
    FIVE_ELEMENTS(
            "five_elements_vitality",
            "blueprint_five_elements",
            9,
            3.5,
            7.0,
            3,
            0.0,
            0.0,
            0,
            true,
            false,
            5,
            5,
            new int[][]{{-3, 0}, {3, 0}, {0, -3}, {0, 3}, {-2, -2}, {2, -2}, {-2, 2}, {2, 2}},
            0x4ADE80,
            "formation_tex_five_elements"
    ),
    STAR_ACCELERATING(
            "star_accelerating",
            "blueprint_star_accelerating",
            13,
            6.0,
            12.0,
            9,
            0.20,
            0.80,
            0,
            false,
            false,
            8,
            8,
            new int[][]{{-4, 0}, {4, 0}, {0, -4}, {0, 4}, {-3, -3}, {3, -3}, {-3, 3}, {3, 3}},
            0x60A5FA,
            "formation_tex_star_accelerating"
    ),
    CLEARHEART_GUARD(
            "clearheart_guard",
            "blueprint_clearheart_guard",
            10,
            1.0,
            1.0,
            0,
            0.0,
            0.0,
            8,
            false,
            false,
            4,
            4,
            new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}},
            0xFDE68A,
            "formation_tex_clearheart_guard"
    ),
    LIANGYI_LOCK(
            "liangyi_lock",
            "blueprint_liangyi_lock",
            10,
            1.0,
            1.0,
            0,
            0.0,
            0.0,
            0,
            false,
            true,
            8,
            8,
            new int[][]{{-3, 0}, {3, 0}, {0, -3}, {0, 3}, {-2, -2}, {2, -2}, {-2, 2}, {2, 2}},
            0xCBD5E1,
            "formation_tex_liangyi_lock"
    );

    private final String id;
    private final String blueprintItemId;
    private final int radius;
    private final double herbGrowthMultiplier;
    private final double overclockGrowthMultiplier;
    private final int stonesPerTenMinutes;
    private final double spiritDensityBonus;
    private final double passiveExpBonusRatio;
    private final int alchemyBonusPercent;
    private final boolean healsAllies;
    private final boolean suppressesLiveRefine;
    private final int minPillars;
    private final int fullPillars;
    private final int[][] pillarOffsets;
    private final int colorRgb;
    private final ResourceLocation textureLocation;

    FormationType(String id,
                  String blueprintItemId,
                  int radius,
                  double herbGrowthMultiplier,
                  double overclockGrowthMultiplier,
                  int stonesPerTenMinutes,
                  double spiritDensityBonus,
                  double passiveExpBonusRatio,
                  int alchemyBonusPercent,
                  boolean healsAllies,
                  boolean suppressesLiveRefine,
                  int minPillars,
                  int fullPillars,
                  int[][] pillarOffsets,
                  int colorRgb,
                  String textureName) {
        this.id = id;
        this.blueprintItemId = blueprintItemId;
        this.radius = radius;
        this.herbGrowthMultiplier = herbGrowthMultiplier;
        this.overclockGrowthMultiplier = overclockGrowthMultiplier;
        this.stonesPerTenMinutes = stonesPerTenMinutes;
        this.spiritDensityBonus = spiritDensityBonus;
        this.passiveExpBonusRatio = passiveExpBonusRatio;
        this.alchemyBonusPercent = alchemyBonusPercent;
        this.healsAllies = healsAllies;
        this.suppressesLiveRefine = suppressesLiveRefine;
        this.minPillars = minPillars;
        this.fullPillars = fullPillars;
        this.pillarOffsets = pillarOffsets;
        this.colorRgb = colorRgb;
        this.textureLocation = Penglai.id("textures/effect/formation/" + textureName + ".png");
    }

    public String id() {
        return id;
    }

    public String blueprintItemId() {
        return blueprintItemId;
    }

    public String translationKey() {
        return "formation.penglai." + id;
    }

    public int radius() {
        return radius;
    }

    public double herbGrowthMultiplier() {
        return herbGrowthMultiplier;
    }

    public double overclockGrowthMultiplier() {
        return overclockGrowthMultiplier;
    }

    public int stonesPerTenMinutes() {
        return stonesPerTenMinutes;
    }

    public double spiritDensityBonus() {
        return spiritDensityBonus;
    }

    public double passiveExpBonusRatio() {
        return passiveExpBonusRatio;
    }

    public int alchemyBonusPercent() {
        return alchemyBonusPercent;
    }

    public boolean healsAllies() {
        return healsAllies;
    }

    public boolean suppressesLiveRefine() {
        return suppressesLiveRefine;
    }

    public int minPillars() {
        return minPillars;
    }

    public int fullPillars() {
        return fullPillars;
    }

    public int[][] pillarOffsets() {
        return pillarOffsets;
    }

    public int colorRgb() {
        return colorRgb;
    }

    public ResourceLocation textureLocation() {
        return textureLocation;
    }

    public static @Nullable FormationType byId(@Nullable String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        for (FormationType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }

    public int countValidPillars(Level level, BlockPos center) {
        int found = 0;
        for (int[] offset : pillarOffsets) {
            BlockPos pos = center.offset(offset[0], 0, offset[1]);
            if (level.isLoaded(pos) && level.getBlockState(pos).is(PenglaiFormationBlocks.FORMATION_PILLAR.get())) {
                found++;
            }
        }
        return found;
    }

    public List<int[]> findMissingOffsets(Level level, BlockPos center) {
        List<int[]> missing = new ArrayList<>();
        for (int[] offset : pillarOffsets) {
            BlockPos pos = center.offset(offset[0], 0, offset[1]);
            if (!level.isLoaded(pos) || !level.getBlockState(pos).is(PenglaiFormationBlocks.FORMATION_PILLAR.get())) {
                missing.add(offset);
            }
        }
        return missing;
    }

    public boolean isValidLayout(Level level, BlockPos center) {
        return countValidPillars(level, center) >= minPillars;
    }

    public boolean isFullLayout(Level level, BlockPos center) {
        return countValidPillars(level, center) >= pillarOffsets.length;
    }
}
