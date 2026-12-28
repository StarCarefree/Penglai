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
    private static final Color BG_INK = new Color(16, 20, 28);
    private static final Color HEADER_BG = new Color(23, 29, 40);
    private static final Color BORDER_JADE = new Color(98, 168, 160, 185);
    private static final Color BORDER_BASELINE = new Color(180, 208, 224, 190);
    private static final Color TEXT_GOLD = new Color(242, 214, 146);
    private static final Color TEXT_LIGHT = new Color(232, 240, 246);
    private static final Color TEXT_MUTED = new Color(162, 178, 194);
    private static final Color TAG_BG = new Color(10, 14, 20, 210);

    public record HeldItemEntry(
            String itemId,
            String displayName,
            BufferedImage firstPerson,
            BufferedImage thirdSide,
            BufferedImage thirdFront,
            BufferedImage thirdBack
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
            float f0AvgFps,
            float minFps,
            float avgFps,
            float avgFrameMs,
            String particleSummary,
            int debrisCount,
            String skyState
    ) {
        int cols = 5;
        int cellW = 630;
        int cellH = 354;
        int pad = 8;
        int headerH = 60;
        int totalW = pad * (cols + 1) + cellW * cols;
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

            String title = String.format("[%s] %s (%s)  |  %s  |  %s  |  Sky: %s",
                    lighting.labelZh, vfxCase.displayName(), vfxCase.id(),
                    vfxCase.tierLabel(), vfxCase.archetypeLabel(), skyState);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
            g.setColor(TEXT_GOLD);
            g.drawString(title, pad + 6, 27);

            float dropPct = f0AvgFps > 1.0F ? ((f0AvgFps - avgFps) / f0AvgFps) * 100.0F : 0.0F;
            String metrics = String.format(
                    "F0 Baseline=%.1f FPS  |  Cast min=%.1f avg=%.1f (%.2f ms, delta=%.1f%%)  |  Particles: %s  |  Debris: %d  |  dur=%dt r=%.1f l=%.1f FOV=%d",
                    f0AvgFps, minFps, avgFps, avgFrameMs, dropPct,
                    particleSummary, debrisCount,
                    vfxCase.durationTicks(), vfxCase.radius(), vfxCase.length(), vfxCase.camera().fov);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            g.setColor(TEXT_MUTED);
            g.drawString(metrics, pad + 6, 49);

            String[] frameTags = {
                    "F0 Baseline · 0% 晴空原景",
                    "F1 Cast · 18% 起势天变",
                    "F2 Peak · 48% 鼎盛改天",
                    "F3 Sustain · 75% 浮石联动",
                    "F4 Fadeout · 92% 天清复明"
            };
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            for (int i = 0; i < cols; i++) {
                int x = pad + i * (cellW + pad);
                int y = headerH + pad;
                g.setColor(new Color(10, 12, 16));
                g.fillRect(x, y, cellW, cellH);

                BufferedImage frame = (frames != null && i < frames.length) ? frames[i] : null;
                if (frame != null) {
                    drawFitted(g, frame, x, y, cellW, cellH);
                } else {
                    g.setColor(new Color(190, 96, 96));
                    drawCenteredText(g, "MISSING FRAME F" + i, x, y, cellW, cellH);
                }

                g.setColor(TAG_BG);
                g.fillRoundRect(x + 8, y + 8, 212, 24, 6, 6);
                g.setColor(i == 0 ? BORDER_BASELINE : TEXT_LIGHT);
                g.drawString(frameTags[i], x + 16, y + 25);

                g.setColor(i == 0 ? BORDER_BASELINE : BORDER_JADE);
                g.setStroke(new BasicStroke(i == 0 ? 1.5F : 1.0F));
                g.drawRect(x, y, cellW - 1, cellH - 1);
            }
        } finally {
            g.dispose();
        }
        return canvas;
    }

    public static BufferedImage cropNearest(BufferedImage full, int x, int y, int w, int h, int scale) {
        int fw = full.getWidth();
        int fh = full.getHeight();
        int x0 = Math.max(0, Math.min(fw - 1, x));
        int y0 = Math.max(0, Math.min(fh - 1, y));
        int cw = Math.max(1, Math.min(fw - x0, w));
        int ch = Math.max(1, Math.min(fh - y0, h));
        BufferedImage sub = full.getSubimage(x0, y0, cw, ch);
        int s = Math.max(1, scale);
        int outW = cw * s;
        int outH = ch * s;
        BufferedImage scaled = new BufferedImage(outW, outH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(sub, 0, 0, outW, outH, null);
        } finally {
            g.dispose();
        }
        return scaled;
    }

    public static BufferedImage composeEquipmentOverview(List<HeldItemEntry> entries) {
        int rows = Math.max(1, entries.size());
        int labelW = 220;
        int cellW = 360;
        int cellH = 202;
        int pad = 8;
        int headerH = 54;
        int colHeaderH = 28;
        int totalW = pad * 6 + labelW + cellW * 4;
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
            g.drawString("蓬莱装备实机手持四视角总览  |  1P / 3P Right-Side / 3P Front / 3P Back", pad + 6, 33);

            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            g.setColor(TEXT_LIGHT);
            int colY = headerH + 20;
            g.drawString("装备名称 / ID", pad + 10, colY);
            g.drawString("第一人称 (1P)", pad * 2 + labelW + 10, colY);
            g.drawString("第三人称右侧特写 (3P_SIDE)", pad * 3 + labelW + cellW + 10, colY);
            g.drawString("第三人称正前 (3P_FRONT)", pad * 4 + labelW + cellW * 2 + 10, colY);
            g.drawString("第三人称背面 (3P_BACK)", pad * 5 + labelW + cellW * 3 + 10, colY);

            for (int r = 0; r < entries.size(); r++) {
                HeldItemEntry e = entries.get(r);
                int y = headerH + colHeaderH + pad + r * (cellH + pad);

                g.setColor(HEADER_BG);
                g.fillRect(pad, y, labelW, cellH);
                g.setColor(BORDER_JADE);
                g.drawRect(pad, y, labelW - 1, cellH - 1);

                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
                g.setColor(TEXT_GOLD);
                g.drawString(e.displayName(), pad + 12, y + cellH / 2 - 8);
                g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
                g.setColor(TEXT_MUTED);
                g.drawString(e.itemId(), pad + 12, y + cellH / 2 + 12);

                BufferedImage[] shots = {e.firstPerson(), e.thirdSide(), e.thirdFront(), e.thirdBack()};
                for (int c = 0; c < 4; c++) {
                    int x = pad * (2 + c) + labelW + c * cellW;
                    g.setColor(new Color(10, 12, 16));
                    g.fillRect(x, y, cellW, cellH);
                    if (shots[c] != null) {
                        drawFitted(g, shots[c], x, y, cellW, cellH);
                    } else {
                        g.setColor(TEXT_MUTED);
                        drawCenteredText(g, "N/A", x, y, cellW, cellH);
                    }
                    g.setColor(c == 1 ? BORDER_BASELINE : BORDER_JADE);
                    g.setStroke(new BasicStroke(c == 1 ? 1.5F : 1.0F));
                    g.drawRect(x, y, cellW - 1, cellH - 1);
                }
            }
        } finally {
            g.dispose();
        }
        return canvas;
    }

    public static BufferedImage composeV4HudSheet(BufferedImage[] frames, String[] labels, double guiScale) {
        double gs = Math.max(1.0, guiScale);
        int cols = 3;
        int thumbW = 600;
        int thumbH = 338;
        int pad = 10;
        int headerH = 56;
        int topRows = 2;
        int detailHeaderH = 30;
        int detailH = 320;
        int totalW = pad * (cols + 1) + thumbW * cols;
        int totalH = headerH + pad + topRows * (thumbH + pad) + detailHeaderH + detailH + pad;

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
            g.drawString(String.format("V4 HUD 冷却读秒 / 境界短名 / 新版图标 / 灵识锁敌准星实拍  (guiScale=%.1f)", gs), pad + 6, 35);

            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            for (int i = 0; i < 6; i++) {
                int r = i / cols;
                int c = i % cols;
                int x = pad + c * (thumbW + pad);
                int y = headerH + pad + r * (thumbH + pad);
                g.setColor(new Color(10, 12, 16));
                g.fillRect(x, y, thumbW, thumbH);

                BufferedImage frame = (frames != null && i < frames.length) ? frames[i] : null;
                if (frame != null) {
                    drawFitted(g, frame, x, y, thumbW, thumbH);
                } else {
                    g.setColor(new Color(190, 96, 96));
                    drawCenteredText(g, "MISSING FRAME " + i, x, y, thumbW, thumbH);
                }

                String tag = (labels != null && i < labels.length && labels[i] != null) ? labels[i] : ("Frame " + i);
                int tagW = Math.max(160, g.getFontMetrics().stringWidth(tag) + 20);
                g.setColor(TAG_BG);
                g.fillRoundRect(x + 8, y + 8, tagW, 24, 6, 6);
                g.setColor(TEXT_LIGHT);
                g.drawString(tag, x + 16, y + 25);

                g.setColor(BORDER_JADE);
                g.setStroke(new BasicStroke(1.2F));
                g.drawRect(x, y, thumbW - 1, thumbH - 1);
            }

            int detailTitleY = headerH + pad + topRows * (thumbH + pad) + 20;
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            g.setColor(TEXT_GOLD);
            g.drawString("局部放大特写（最近邻像素保留）：左下境界玉牌 / 右侧技能槽与 50→49→48→47→0.6 读秒 / 中心青玉锁敌准星", pad + 6, detailTitleY);

            int dy = detailTitleY + 10;
            BufferedImage ref = (frames != null && frames.length > 0) ? frames[0] : null;
            if (ref != null) {
                int fw = ref.getWidth();
                int fh = ref.getHeight();
                int zoom = 2;

                // 左列：境界玉牌特写（仙三 + 一极 + 苦海）
                int col1W = 460;
                g.setColor(HEADER_BG);
                g.fillRect(pad, dy, col1W, detailH);
                g.setColor(BORDER_JADE);
                g.drawRect(pad, dy, col1W - 1, detailH - 1);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                int[] plaqueIdx = {0, 5, 6};
                String[] plaqueNames = {"仙三 (XIANTAI_3)", "一极 (SIJI_1)", "苦海 (LUNHAI_KUHAI)"};
                int pyCursor = dy + 10;
                for (int k = 0; k < plaqueIdx.length; k++) {
                    int fi = plaqueIdx[k];
                    BufferedImage pf = (fi < frames.length) ? frames[fi] : null;
                    g.setColor(TEXT_LIGHT);
                    g.drawString(plaqueNames[k], pad + 12, pyCursor + 12);
                    if (pf != null) {
                        int cw = (int) Math.ceil(136 * gs);
                        int ch = (int) Math.ceil(32 * gs);
                        BufferedImage crop = cropNearest(pf, 0, pf.getHeight() - ch, cw, ch, zoom);
                        drawFitted(g, crop, pad + 12, pyCursor + 16, col1W - 24, 72);
                    }
                    pyCursor += 100;
                }

                // 中列：右侧技能槽连拍特写（50 → 49 → 48 → 47 → 0.6 → 第二组）
                int col2X = pad * 2 + col1W;
                int col2W = totalW - pad * 4 - col1W - 430;
                g.setColor(HEADER_BG);
                g.fillRect(col2X, dy, col2W, detailH);
                g.setColor(BORDER_JADE);
                g.drawRect(col2X, dy, col2W - 1, detailH - 1);
                String[] cdLabels = {"T=0t (50)", "T=20t (49)", "T=40t (48)", "T=60t (47)", "亚秒 (0.6)", "二组 (一极)"};
                int slotCellW = (col2W - 14) / 6;
                for (int i = 0; i < 6; i++) {
                    int sx = col2X + 7 + i * slotCellW;
                    g.setColor(TEXT_MUTED);
                    g.drawString(cdLabels[i], sx + 4, dy + 22);
                    BufferedImage sf = (i < frames.length) ? frames[i] : null;
                    if (sf != null) {
                        int cw = (int) Math.ceil(56 * gs);
                        int ch = (int) Math.ceil(96 * gs);
                        int cx0 = Math.max(0, sf.getWidth() - cw);
                        int cy0 = Math.max(0, (sf.getHeight() - ch) / 2);
                        BufferedImage crop = cropNearest(sf, cx0, cy0, cw, ch, zoom);
                        drawFitted(g, crop, sx + 2, dy + 30, slotCellW - 4, detailH - 42);
                    }
                    g.setColor(BORDER_BASELINE);
                    g.drawRect(sx + 1, dy + 28, slotCellW - 3, detailH - 38);
                }

                // 右列：中心准星青玉锁敌特写
                int col3X = col2X + col2W + pad;
                int col3W = 430;
                g.setColor(HEADER_BG);
                g.fillRect(col3X, dy, col3W, detailH);
                g.setColor(BORDER_JADE);
                g.drawRect(col3X, dy, col3W - 1, detailH - 1);
                g.setColor(TEXT_LIGHT);
                g.drawString("灵识锁敌准星特写 (僵尸 9m)", col3X + 12, dy + 22);
                int rw = (int) Math.ceil(124 * gs);
                int rh = (int) Math.ceil(68 * gs);
                int rx0 = Math.max(0, (fw - rw) / 2);
                int ry0 = Math.max(0, (fh - rh) / 2);
                BufferedImage rCrop = cropNearest(ref, rx0, ry0, rw, rh, 2);
                drawFitted(g, rCrop, col3X + 10, dy + 34, col3W - 20, detailH - 48);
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
