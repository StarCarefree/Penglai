package cn.star.penglai.client.ui;

import cn.star.penglai.art.AbstractPenglaiArt;
import cn.star.penglai.art.PenglaiArtRegistry;
import cn.star.penglai.cultivation.CultivationData;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PenglaiUiRenderer {
    private static final int TEX_SIZE = PenglaiUiPalette.ATLAS_SIZE;
    public static final int SCROLL_ROD_W = 12;
    public static final int SCROLL_ROD_EXTEND_Y = 4;
    private static final int MAX_ICON_CACHE = 256;
    private static final Map<ResourceLocation, ArtIconEntry> ART_ICON_CACHE = new ConcurrentHashMap<>();

    private record ArtIconEntry(ResourceLocation tex, boolean exists, int accent, String glyph) {
    }

    public enum ButtonState {
        NORMAL(64, 32),
        HOVER(96, 32),
        DISABLED(128, 32);

        final int u;
        final int v;

        ButtonState(int u, int v) {
            this.u = u;
            this.v = v;
        }
    }

    private PenglaiUiRenderer() {
    }

    public static void clearCache() {
        ART_ICON_CACHE.clear();
    }

    public static void drawScrollWindow(GuiGraphics g, int outerX, int y, int outerW, int totalH,
                                        float openEase, Runnable drawContent) {
        int paperX = outerX + SCROLL_ROD_W;
        int paperY = y + SCROLL_ROD_EXTEND_Y;
        int paperW = Math.max(0, outerW - SCROLL_ROD_W * 2);
        int paperH = Math.max(24, totalH - SCROLL_ROD_EXTEND_Y * 2);
        int center = paperX + paperW / 2;
        float p = PenglaiUiPalette.clamp01(openEase);

        int left = center - Math.round((center - paperX) * p);
        int right = center + Math.round((paperX + paperW - center) * p);

        if (right > left) {
            g.enableScissor(left, paperY, right, paperY + paperH);
            try {
                drawMainWindow(g, paperX, paperY, paperW, paperH);
                if (drawContent != null) {
                    drawContent.run();
                }
            } finally {
                g.disableScissor();
            }
        }

        drawScrollRod(g, 184, left - SCROLL_ROD_W, y, totalH);
        drawScrollRod(g, 196, right, y, totalH);
    }

    public static void drawScrollRod(GuiGraphics g, int u, int x, int y, int height) {
        if (height < 16) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        g.blit(PenglaiUiPalette.WIDGETS_TEX, x, y, (float) u, 64.0F, SCROLL_ROD_W, 8, TEX_SIZE, TEX_SIZE);
        int bodyH = height - 16;
        for (int dy = 0; dy < bodyH; dy += 16) {
            int seg = Math.min(16, bodyH - dy);
            g.blit(PenglaiUiPalette.WIDGETS_TEX, x, y + 8 + dy, (float) u, 72.0F, SCROLL_ROD_W, seg, TEX_SIZE, TEX_SIZE);
        }
        g.blit(PenglaiUiPalette.WIDGETS_TEX, x, y + height - 8, (float) u, 88.0F, SCROLL_ROD_W, 8, TEX_SIZE, TEX_SIZE);
    }

    public static void drawMainWindow(GuiGraphics g, int x, int y, int w, int h) {
        drawNineSlice(g, x, y, w, h, 0, 0, 64, 64, 10, 1.0F);
    }

    public static void drawInsetBox(GuiGraphics g, int x, int y, int w, int h) {
        drawNineSlice(g, x, y, w, h, 64, 0, 32, 32, 5, 1.0F);
    }

    public static void drawHudPlaque(GuiGraphics g, int x, int y, int w, int h, float alpha) {
        drawNineSlice(g, x, y, w, h, 96, 0, 48, 32, 6, alpha);
    }

    public static void drawNoticeBanner(GuiGraphics g, int x, int y, int w, int h, float alpha) {
        drawNineSlice(g, x, y, w, h, 144, 0, 48, 18, 5, alpha);
    }

    public static void drawJadeTab(GuiGraphics g, int x, int y, int w, int h, boolean selected, boolean hovered) {
        int u = selected ? 220 : 192;
        drawNineSlice(g, x, y, w, h, u, 0, 28, 64, 6, 1.0F);
        if (hovered && !selected) {
            g.fill(x + 2, y + 2, x + w - 2, y + h - 2, PenglaiUiPalette.withAlpha(PenglaiUiPalette.PAPER_LIGHT, 0.35F));
        }
    }

    public static void drawButton(GuiGraphics g, int x, int y, int w, int h, ButtonState state) {
        ButtonState resolved = state == null ? ButtonState.NORMAL : state;
        drawNineSlice(g, x, y, w, h, resolved.u, resolved.v, 32, 24, 5, 1.0F);
    }

    public static void drawStagePlaque(GuiGraphics g, int x, int y, int w, int h, int tintArgb, boolean selected) {
        drawNineSlice(g, x, y, w, h, 160, 32, 32, 24, 4, 1.0F);
        if (selected) {
            g.fill(x + 2, y + 4, x + 3, y + h - 4, PenglaiUiPalette.withAlpha(PenglaiUiPalette.CINNABAR, 0.85F));
        }
    }

    public static void drawArtSlotBase(GuiGraphics g, int x, int y, float alpha) {
        drawSprite(g, x, y, 0, 64, 24, 24, alpha);
    }

    public static void drawArtSlotEmpty(GuiGraphics g, int x, int y, float alpha) {
        drawSprite(g, x, y, 24, 64, 24, 24, alpha);
    }

    public static void drawArtSlotSelected(GuiGraphics g, int x, int y, float alpha) {
        drawSprite(g, x, y, 48, 64, 24, 24, alpha);
    }

    public static void drawArtSlotFlash(GuiGraphics g, int x, int y, float alpha) {
        drawSprite(g, x, y, 72, 64, 24, 24, alpha);
    }

    public static void drawArtIcon(GuiGraphics g, Font font, ResourceLocation artId, int x, int y, int size, float alpha) {
        if (artId == null || CultivationData.EMPTY_ID.equals(artId) || alpha <= 0.01F) {
            return;
        }
        ArtIconEntry entry = resolveArtIcon(artId);
        if (entry.exists) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, PenglaiUiPalette.clamp01(alpha));
            try {
                g.blit(entry.tex, x, y, 0.0F, 0.0F, size, size, size, size);
            } finally {
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
            return;
        }

        int border = PenglaiUiPalette.scaleAlpha(PenglaiUiPalette.OUTLINE, 0.85F * alpha);
        int bg = PenglaiUiPalette.scaleAlpha(PenglaiUiPalette.lerpColor(PenglaiUiPalette.PAPER, entry.accent, 0.42F), alpha);
        int bar = PenglaiUiPalette.scaleAlpha(entry.accent, alpha);
        g.fill(x, y, x + size, y + size, border);
        g.fill(x + 1, y + 1, x + size - 1, y + size - 1, bg);
        g.fill(x + 1, y + 1, x + size - 1, y + Math.min(3, size - 1), bar);
        if (size >= 12) {
            int gw = font.width(entry.glyph);
            int textColor = PenglaiUiPalette.scaleAlpha(PenglaiUiPalette.TEXT_PRIMARY, alpha);
            g.drawString(font, entry.glyph, x + (size - gw) / 2, y + (size - 7) / 2 + 1, textColor, false);
        }
    }

    private static ArtIconEntry resolveArtIcon(ResourceLocation artId) {
        ArtIconEntry cached = ART_ICON_CACHE.get(artId);
        if (cached != null) {
            return cached;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getResourceManager() == null) {
            return buildIconEntry(artId, false);
        }
        if (ART_ICON_CACHE.size() >= MAX_ICON_CACHE) {
            ART_ICON_CACHE.clear();
        }
        return ART_ICON_CACHE.computeIfAbsent(artId, id -> {
            ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(
                    id.getNamespace(), "textures/gui/art/" + id.getPath() + ".png");
            boolean exists = mc.getResourceManager().getResource(tex).isPresent();
            if (exists) {
                return new ArtIconEntry(tex, true, PenglaiUiPalette.JADE_INK, "术");
            }
            return buildIconEntry(id, false);
        });
    }

    private static ArtIconEntry buildIconEntry(ResourceLocation artId, boolean exists) {
        ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(
                artId.getNamespace(), "textures/gui/art/" + artId.getPath() + ".png");
        var artOpt = PenglaiArtRegistry.get(artId);
        int accent = artOpt.map(AbstractPenglaiArt::accentColor).orElse(PenglaiUiPalette.JADE_INK);
        String name = artOpt.map(a -> a.displayName().getString()).orElse(artId.getPath());
        String glyph = name.isEmpty() ? "术" : name.substring(0, 1);
        return new ArtIconEntry(tex, exists, accent, glyph);
    }

    public static void drawKeyBadge(GuiGraphics g, int x, int y, float alpha) {
        drawSprite(g, x, y, 96, 64, 14, 12, alpha);
    }

    public static void drawExpBar(GuiGraphics g, int x, int y, int w, float ratio, int endpointColor, float alpha) {
        if (w < 8 || alpha <= 0.01F) {
            return;
        }
        drawNineSlice(g, x, y, w, 6, 112, 64, 24, 6, 2, alpha);
        int innerW = w - 2;
        int fillW = (int) Math.floor(innerW * PenglaiUiPalette.clamp01(ratio));
        if (fillW > 0) {
            drawFillStrip(g, x + 1, y + 1, fillW, alpha);
        }
    }

    public static void drawLockIcon(GuiGraphics g, int x, int y, float alpha) {
        drawSprite(g, x, y, 136, 64, 16, 16, alpha);
    }

    public static void drawFurnaceIcon(GuiGraphics g, int x, int y, float alpha) {
        drawSprite(g, x, y, 152, 64, 16, 16, alpha);
    }

    public static void drawBreathIcon(GuiGraphics g, int x, int y, float alpha) {
        drawSprite(g, x, y, 168, 64, 8, 8, alpha);
    }

    public static void drawCrackIcon(GuiGraphics g, int x, int y, float alpha) {
        drawSprite(g, x, y, 176, 64, 8, 8, alpha);
    }

    public static void drawCooldownSweep(GuiGraphics g, int x, int y, float remainingRatio, float alpha) {
        float r = PenglaiUiPalette.clamp01(remainingRatio);
        if (r <= 0.0F || alpha <= 0.01F) {
            return;
        }
        int n = Math.min(95, Math.max(0, (int) Math.ceil(96.0F * r) - 1));
        int u = 20 * (n % 12);
        int v = 96 + 20 * (n / 12);
        drawSprite(g, x, y, u, v, 20, 20, alpha);
    }

    public static void drawSprite(GuiGraphics g, int x, int y, int u, int v, int w, int h, float alpha) {
        if (w <= 0 || h <= 0 || alpha <= 0.01F) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, PenglaiUiPalette.clamp01(alpha));
        try {
            g.blit(PenglaiUiPalette.WIDGETS_TEX, x, y, (float) u, (float) v, w, h, TEX_SIZE, TEX_SIZE);
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static void drawFillStrip(GuiGraphics g, int x, int y, int w, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, PenglaiUiPalette.clamp01(alpha));
        try {
            for (int off = 0; off < w; off += 24) {
                int seg = Math.min(24, w - off);
                g.blit(PenglaiUiPalette.WIDGETS_TEX, x + off, y, 112.0F, 72.0F, seg, 4, TEX_SIZE, TEX_SIZE);
            }
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    public static void drawNineSlice(GuiGraphics g, int x, int y, int w, int h, int u, int v, int tw, int th, int b, float alpha) {
        if (w <= 0 || h <= 0 || alpha <= 0.01F) {
            return;
        }
        int border = Math.min(b, Math.min(w / 2, h / 2));
        int srcMidW = Math.max(1, tw - 2 * b);
        int srcMidH = Math.max(1, th - 2 * b);
        int dstMidW = Math.max(0, w - 2 * border);
        int dstMidH = Math.max(0, h - 2 * border);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, PenglaiUiPalette.clamp01(alpha));
        try {
            g.blit(PenglaiUiPalette.WIDGETS_TEX, x, y, (float) u, (float) v, border, border, TEX_SIZE, TEX_SIZE);
            g.blit(PenglaiUiPalette.WIDGETS_TEX, x + w - border, y, (float) (u + tw - border), (float) v, border, border, TEX_SIZE, TEX_SIZE);
            g.blit(PenglaiUiPalette.WIDGETS_TEX, x, y + h - border, (float) u, (float) (v + th - border), border, border, TEX_SIZE, TEX_SIZE);
            g.blit(PenglaiUiPalette.WIDGETS_TEX, x + w - border, y + h - border, (float) (u + tw - border), (float) (v + th - border), border, border, TEX_SIZE, TEX_SIZE);

            for (int dx = 0; dx < dstMidW; dx += srcMidW) {
                int sw = Math.min(srcMidW, dstMidW - dx);
                g.blit(PenglaiUiPalette.WIDGETS_TEX, x + border + dx, y, (float) (u + b), (float) v, sw, border, TEX_SIZE, TEX_SIZE);
                g.blit(PenglaiUiPalette.WIDGETS_TEX, x + border + dx, y + h - border, (float) (u + b), (float) (v + th - border), sw, border, TEX_SIZE, TEX_SIZE);
            }

            for (int dy = 0; dy < dstMidH; dy += srcMidH) {
                int sh = Math.min(srcMidH, dstMidH - dy);
                g.blit(PenglaiUiPalette.WIDGETS_TEX, x, y + border + dy, (float) u, (float) (v + b), border, sh, TEX_SIZE, TEX_SIZE);
                g.blit(PenglaiUiPalette.WIDGETS_TEX, x + w - border, y + border + dy, (float) (u + tw - border), (float) (v + b), border, sh, TEX_SIZE, TEX_SIZE);
            }

            for (int dy = 0; dy < dstMidH; dy += srcMidH) {
                int sh = Math.min(srcMidH, dstMidH - dy);
                for (int dx = 0; dx < dstMidW; dx += srcMidW) {
                    int sw = Math.min(srcMidW, dstMidW - dx);
                    g.blit(PenglaiUiPalette.WIDGETS_TEX, x + border + dx, y + border + dy, (float) (u + b), (float) (v + b), sw, sh, TEX_SIZE, TEX_SIZE);
                }
            }
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
