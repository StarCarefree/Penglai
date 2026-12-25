package cn.star.penglai.farm;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

public final class FarmGrowthConfig {
    private static DoubleSupplier speedMultiplierSupplier = () -> 1.0;
    private static BooleanSupplier loreThousandDaySupplier = () -> false;
    private static DoubleSupplier penglaiBonusSupplier = () -> 5.0;

    private FarmGrowthConfig() {
    }

    public static void bind(DoubleSupplier speedMultiplier,
                            BooleanSupplier loreThousandDay,
                            DoubleSupplier penglaiBonus) {
        if (speedMultiplier != null) {
            speedMultiplierSupplier = speedMultiplier;
        }
        if (loreThousandDay != null) {
            loreThousandDaySupplier = loreThousandDay;
        }
        if (penglaiBonus != null) {
            penglaiBonusSupplier = penglaiBonus;
        }
    }

    public static double speedMultiplier() {
        return Math.max(0.01, speedMultiplierSupplier.getAsDouble());
    }

    public static boolean isLoreThousandDayGrowth() {
        return loreThousandDaySupplier.getAsBoolean();
    }

    public static double penglaiDimensionBonus() {
        return Math.max(1.0, penglaiBonusSupplier.getAsDouble());
    }
}
