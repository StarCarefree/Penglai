package cn.star.penglai.client.qa;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class DynamicQaSheetComposer {
    private static final Color BG_INK = new Color(18, 22, 30);
    private static final Color HEADER_BG = new Color(25, 31, 42);
    private static final Color BORDER_JADE = new Color(98, 168, 160, 170);
    private static final Color TEXT_GOLD = new Color(242, 214, 146);
    private static final Color TEXT_LIGHT = new Color(228, 236, 242);
    private static final Color TEXT_MUTED = new Color(162, 178, 194);
    private static final Color TAG_BG = new Color(12, 16, 22, 200);

    public record HeldItemEntry(
            String itemId,
            String displayName,
            BufferedImage firstPerson,
            BufferedImage thirdBack,
            BufferedImage thirdFront
    ) {
    }

    private DynamicQaSheetComposer() {
    }

    public static void writePng(BufferedImage image, Path target) throws IOException {
        Path parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        ImageIO.write(image, "PNG", target.toFile());
    }

    public static BufferedImage downscale(BufferedImage src, int maxW, int maxH) {
        if (src == null) {
            return null;
        }
        double sx = (double) maxW / src.getWidth();
        double sy = (double) maxH / src.getHeight();
        double s = Math.min(1.0, Math.min(sx, sy));
        if (s >= 0.999) {
            return src;
        }
        int dw = Math.max(1, (int) Math.round(src.getWidth() * s));
        int dh = Math.max(1, (int) Math.round(src.getHeight() * s));
        BufferedImage dst = new BufferedImage(dw, dh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dst.createGraphics();
        try {
            applyQualityHints(g);
            g.drawImage(src, 0, 0, dw, dh, null);
        } finally {
            g.dispose();
        }
        return dst;
    }

    public static BufferedImage cropCenteredGui(BufferedImage full, int guiWidthPx, int guiHeightPx, int scale) {
        int fw = full.getWidth();
        int fh = full.getHeight();
        int cw = Math.min(fw, Math.max(16, guiWidthPx));
        int ch = Math.min(fh, Math.max(16, guiHeightPx));
        int x0 = Math.max(0, (fw - cw) / 2);
        int y0 = Math.max(0, (fh - ch) / 2);
        BufferedImage sub = full.getSubimage(x0, y0, cw, ch);
        int outW = Math.max(1, cw * Math.max(1, scale));
        int outH = Math.max(1, ch * Math.max(1, scale));
        BufferedImage scaled = new BufferedImage(outW, outH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        try {
            // 像素槽位放大采用最近邻，保留 16x16 贴图原始锐度
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(sub, 0, 0, outW, outH, null);
        } finally {
            g.dispose();
        }
        return scaled;
    }

    public static BufferedImage composeTimelineSheet(
            DynamicQaScenario.LightingMode lighting,
            DynamicQaScenario.VfxCase vfxCase,
            BufferedImage[] frames,
            float minFps,
            float avgFps,
            float avgFrameMs,
            String particleSummary
    ) {
        int cellW = 628;
        int cellH = 354;
        int pad = 8;
        int headerH = 56;
        int totalW = pad * 5 + cellW * 4;
        int totalH = headerH + cellH + pad * 2;

        BufferedImage canvas = new BufferedImage(totalW, totalH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        try {
            applyQualityHints(g);
            g.setColor(BG_INK);
            g.fillRect(0, 0, totalW, totalH);

            g.setColor(HEADER_BG);
            g.fillRect(0, 0, totalW, headerH);
            g.setColor(BORDER_JADE);
            g.drawLine(0, headerH - 1, totalW, headerH - 1);

            String title = String.format("[%s] %s (%s)  |  %s  |  %s",
                    lighting.labelZh, vfxCase.displayName(), vfxCase.id(), vfxCase.tierLabel(), vfxCase.archetypeLabel());
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            g.setColor(TEXT_GOLD);
            g.drawString(title, pad + 6, 26);

            String metrics = String.format("FPS min=%.1f avg=%.1f (%.2f ms/frame)  |  Particles: %s  |  dur=%dt r=%.1f l=%.1f",
                    minFps, avgFps, avgFrameMs, particleSummary,
                    vfxCase.durationTicks(), vfxCase.radius(), vfxCase.length());
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            g.setColor(TEXT_MUTED);
            g.drawString(metrics, pad + 6, 46);

            String[] frameTags = {"F1 · 15% 起势", "F2 · 45% 鼎盛", "F3 · 72% 流转", "F4 · 90% 羽化"};
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            for (int i = 0; i < 4; i++) {
                int x = pad + i * (cellW + pad);
                int y = headerH + pad;
                g.setColor(new Color(10, 12, 16));
                g.fillRect(x, y, cellW, cellH);

                BufferedImage frame = (frames != null && i < frames.length) ? frames[i] : null;
                if (frame != null) {
                    drawFitted(g, frame, x, y, cellW, cellH);
                } else {
                    g.setColor(new Color(180, 90, 90));
                    drawCenteredText(g, "MISSING FRAME " + (i + 1), x, y, cellW, cellH);
                }

                g.setColor(TAG_BG);
                g.fillRoundRect(x + 8, y + 8, 126, 24, 6, 6);
                g.setColor(TEXT_LIGHT);
                g.drawString(frameTags[i], x + 16, y + 25);

                g.setColor(BORDER_JADE);
                g.setStroke(new BasicStroke(1.0F));
                g.drawRect(x, y, cellW - 1, cellH - 1);
            }
        } finally {
            g.dispose();
        }
        return canvas;
    }

    public static BufferedImage composeEquipmentOverview(List<HeldItemEntry> entries) {
        int rows = Math.max(1, entries.size());
        int labelW = 240;
        int cellW = 420;
        int cellH = 236;
        int pad = 8;
        int headerH = 54;
        int colHeaderH = 28;
        int totalW = pad * 5 + labelW + cellW * 3;
        int totalH = headerH + colHeaderH + pad + rows * (cellH + pad);

        BufferedImage canvas = new BufferedImage(totalW, totalH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        try {
            applyQualityHints(g);
            g.setColor(BG_INK);
            g.fillRect(0, 0, totalW, totalH);

            g.setColor(HEADER_BG);
            g.fillRect(0, 0, totalW, headerH);
            g.setColor(BORDER_JADE);
            g.drawLine(0, headerH - 1, totalW, headerH - 1);

            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
            g.setColor(TEXT_GOLD);
            g.drawString("蓬莱装备实机手持与穿戴总览  |  First-Person / Third-Person Back / Third-Person Front", pad + 6, 33);

            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            g.setColor(TEXT_LIGHT);
            int colY = headerH + 20;
            g.drawString("装备名称 / ID", pad + 10, colY);
            g.drawString("第一人称 (FIRST_PERSON)", pad * 2 + labelW + 10, colY);
            g.drawString("第三人称后视 (THIRD_PERSON_BACK)", pad * 3 + labelW + cellW + 10, colY);
            g.drawString("第三人称前视 (THIRD_PERSON_FRONT)", pad * 4 + labelW + cellW * 2 + 10, colY);

            for (int r = 0; r < entries.size(); r++) {
                HeldItemEntry e = entries.get(r);
                int y = headerH + colHeaderH + pad + r * (cellH + pad);

                g.setColor(HEADER_BG);
                g.fillRect(pad, y, labelW, cellH);
                g.setColor(BORDER_JADE);
                g.drawRect(pad, y, labelW - 1, cellH - 1);

                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
                g.setColor(TEXT_GOLD);
                g.drawString(e.displayName(), pad + 14, y + cellH / 2 - 8);
                g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
                g.setColor(TEXT_MUTED);
                g.drawString(e.itemId(), pad + 14, y + cellH / 2 + 14);

                BufferedImage[] shots = {e.firstPerson(), e.thirdBack(), e.thirdFront()};
                for (int c = 0; c < 3; c++) {
                    int x = pad * (2 + c) + labelW + c * cellW;
                    g.setColor(new Color(10, 12, 16));
                    g.fillRect(x, y, cellW, cellH);
                    if (shots[c] != null) {
                        drawFitted(g, shots[c], x, y, cellW, cellH);
                    } else {
                        g.setColor(TEXT_MUTED);
                        drawCenteredText(g, "N/A", x, y, cellW, cellH);
                    }
                    g.setColor(BORDER_JADE);
                    g.drawRect(x, y, cellW - 1, cellH - 1);
                }
            }
        } finally {
            g.dispose();
        }
        return canvas;
    }

    private static void applyQualityHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    private static void drawFitted(Graphics2D g, BufferedImage img, int x, int y, int boxW, int boxH) {
        double sx = (double) boxW / img.getWidth();
        double sy = (double) boxH / img.getHeight();
        double s = Math.min(sx, sy);
        int dw = Math.max(1, (int) Math.round(img.getWidth() * s));
        int dh = Math.max(1, (int) Math.round(img.getHeight() * s));
        int dx = x + (boxW - dw) / 2;
        int dy = y + (boxH - dh) / 2;
        g.drawImage(img, dx, dy, dw, dh, null);
    }

    private static void drawCenteredText(Graphics2D g, String text, int x, int y, int w, int h) {
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (w - fm.stringWidth(text)) / 2;
        int ty = y + (h + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(text, tx, ty);
    }
}
