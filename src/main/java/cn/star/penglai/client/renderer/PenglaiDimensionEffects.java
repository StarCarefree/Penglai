package cn.star.penglai.client.renderer;

import cn.star.penglai.config.PenglaiConfig;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

public final class PenglaiDimensionEffects extends DimensionSpecialEffects {
    private static final double NIGHT_FLOOR_R = 0.17;
    private static final double NIGHT_FLOOR_G = 0.25;
    private static final double NIGHT_FLOOR_B = 0.31;

    public PenglaiDimensionEffects() {
        super(196.0F, true, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        if (!PenglaiConfig.enableCustomFog) {
            return fogColor.multiply(brightness * 0.94F + 0.06F, brightness * 0.94F + 0.06F, brightness * 0.91F + 0.09F);
        }
        // 使用平滑曲线过渡昼夜雾色，避免黄昏到月夜出现硬切
        double b = Math.max(0.0, Math.min(1.0, brightness));
        double t = b * b * (3.0 - 2.0 * b);
        double r = NIGHT_FLOOR_R + (fogColor.x - NIGHT_FLOOR_R) * t;
        double g = NIGHT_FLOOR_G + (fogColor.y - NIGHT_FLOOR_G) * t;
        double bl = NIGHT_FLOOR_B + (fogColor.z - NIGHT_FLOOR_B) * t;
        return new Vec3(r, g, bl);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }
}
