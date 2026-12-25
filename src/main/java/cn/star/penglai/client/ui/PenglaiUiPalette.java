package cn.star.penglai.client.ui;

import cn.star.penglai.Penglai;
import cn.star.penglai.cultivation.CultivationMajorRealm;
import net.minecraft.resources.ResourceLocation;

public final class PenglaiUiPalette {
    // 《蓬莱素卷 · 清雅画轴》素雅色板（严禁纯白 #FFFFFF）
    public static final int PAPER = 0xFFE8DEC7;
    public static final int PAPER_NOTE = 0xFFF0E7D3;
    public static final int PAPER_LIGHT = 0xFFF4EBD8;
    public static final int SILK = 0xFFD8CBAE;
    public static final int SILK_SHADE = 0xFFC3B392;
    public static final int RULE_LIGHT = 0xFFAA9B7D;
    public static final int RULE_DARK = 0xFF81735C;
    public static final int OUTLINE = 0xFF51483B;
    public static final int HUD_OUTLINE = 0xFF342F29;

    public static final int TEXT_PRIMARY = 0xFF302F29;
    public static final int TEXT_SECONDARY = 0xFF5E584C;
    public static final int TEXT_DISABLED = 0xFF575449;
    public static final int CINNABAR = 0xFF91372B;
    public static final int JADE_INK = 0xFF2D6054;
    public static final int JADE = 0xFF96B39D;
    public static final int JADE_LIGHT = 0xFFD6E1C7;
    public static final int JADE_SHADE = 0xFF567462;
    public static final int BRASS = 0xFFB28D51;
    public static final int BRASS_LIGHT = 0xFFE5C88E;

    public static final int COOLDOWN_VEIL = 0x992F2923;
    public static final int SCRIM = 0x8C241F1B;

    public static final int ATLAS_SIZE = 256;
    public static final ResourceLocation WIDGETS_TEX = Penglai.id("textures/gui/penglai_ui_widgets.png");

    private PenglaiUiPalette() {
    }

    public static int realmInkColor(CultivationMajorRealm realm) {
        if (realm == null) {
            return TEXT_PRIMARY;
        }
        return switch (realm) {
            case MORTAL -> 0xFF5D5243;
            case LUNHAI -> 0xFF265771;
            case DAOGONG -> 0xFF285F48;
            case SIJI -> 0xFF584872;
            case HUALONG -> 0xFF91372B;
            case XIANTAI -> 0xFF76511B;
        };
    }

    public static int withAlpha(int argb, float alpha) {
        int a = Math.round(clamp01(alpha) * 255.0F);
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static int scaleAlpha(int argb, float factor) {
        int baseA = (argb >>> 24) & 0xFF;
        int outA = Math.round(baseA * clamp01(factor));
        return (outA << 24) | (argb & 0x00FFFFFF);
    }

    public static int lerpColor(int fromArgb, int toArgb, float t) {
        float f = clamp01(t);
        int a0 = (fromArgb >>> 24) & 0xFF;
        int r0 = (fromArgb >>> 16) & 0xFF;
        int g0 = (fromArgb >>> 8) & 0xFF;
        int b0 = fromArgb & 0xFF;
        int a1 = (toArgb >>> 24) & 0xFF;
        int r1 = (toArgb >>> 16) & 0xFF;
        int g1 = (toArgb >>> 8) & 0xFF;
        int b1 = toArgb & 0xFF;
        int a = Math.round(a0 + (a1 - a0) * f);
        int r = Math.round(r0 + (r1 - r0) * f);
        int g = Math.round(g0 + (g1 - g0) * f);
        int b = Math.round(b0 + (b1 - b0) * f);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static float easeOutCubic(float t) {
        float c = clamp01(t);
        float inv = 1.0F - c;
        return 1.0F - inv * inv * inv;
    }

    public static float clamp01(float v) {
        if (v < 0.0F) {
            return 0.0F;
        }
        return Math.min(1.0F, v);
    }
}
