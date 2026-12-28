package cn.star.penglai.client.ui;

import cn.star.penglai.Penglai;
import cn.star.penglai.art.ArtTargetResolver;
import cn.star.penglai.client.ArtTargetHudState;
import cn.star.penglai.client.PenglaiClientState;
import cn.star.penglai.client.PenglaiKeybinds;
import cn.star.penglai.config.PenglaiConfig;
import cn.star.penglai.cultivation.BreakthroughStatus;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationStage;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import java.util.Arrays;

public final class PenglaiHudOverlay {
    public static final ResourceLocation HUD_LAYER_ID = Penglai.id("cultivation_hud");

    private static final int MARGIN = 4;
    private static final int OBSTACLE_PAD = 4;

    private static final int PLAQUE_H = 20;
    private static final int PLAQUE_MIN_W = 60;
    private static final int PLAQUE_MAX_W = 132;
    private static final int PLAQUE_PAD_L = 8;
    private static final int PLAQUE_PAD_R = 8;
    private static final int PLAQUE_GAP = 3;
    private static final int KEY_BADGE_W = 14;
    private static final int RACK_W = 40;
    private static final int BANNER_W = 160;
    private static final int BANNER_H = 18;

    private static final String[] PERCENT_STRINGS = new String[101];
    private static final String[] SUBSECOND_CD_STRINGS = new String[20];
    private static final String[] SECOND_CD_STRINGS = new String[121];
    private static final String[] STAGE_TITLE_CACHE = new String[CultivationStage.values().length];

    // HUD 仅在主渲染线程串行绘制，复用扁平数组消除每帧 Rect/ArrayList 堆分配
    private static int[] obX = new int[16];
    private static int[] obY = new int[16];
    private static int[] obR = new int[16];
    private static int[] obB = new int[16];
    private static int obCount = 0;
    private static final int[] RESOLVED_POS = new int[2];

    static {
        for (int i = 0; i <= 100; i++) {
            PERCENT_STRINGS[i] = i + "%";
        }
        SUBSECOND_CD_STRINGS[0] = "";
        for (int i = 1; i < 20; i++) {
            int tenths = Math.max(1, Math.min(9, i / 2));
            SUBSECOND_CD_STRINGS[i] = "0." + tenths;
        }
        for (int i = 0; i <= 120; i++) {
            SECOND_CD_STRINGS[i] = Integer.toString(i);
        }
    }

    private PenglaiHudOverlay() {
    }

    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        // 独立叠加层，绝不取消或移动任何原版 HUD（保留饱食度）
        event.registerAboveAll(HUD_LAYER_ID, PenglaiHudOverlay::render);
    }

    public static void clearResourceCache() {
        Arrays.fill(STAGE_TITLE_CACHE, null);
    }

    private static void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
            return;
        }
        int screenW = g.guiWidth();
        int screenH = g.guiHeight();
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        CultivationData data = PenglaiClientState.snapshot();
        collectVanillaObstacles(mc, screenW, screenH);

        // 1. 左下角精简境界玉牌（避开聊天框底部 h-28 线）
        String stageTitle = resolveStageTitle(data.stage());
        int pctSlotW = mc.font.width("100%");
        int plaqueW = computePlaqueWidth(mc.font, stageTitle, pctSlotW);
        int plaquePrefX = 6;
        int plaquePrefY = screenH - PLAQUE_H - 4;
        if (resolvePosition(screenW, screenH, plaquePrefX, plaquePrefY, plaqueW, PLAQUE_H)) {
            int px = RESOLVED_POS[0];
            int py = RESOLVED_POS[1];
            renderPlaque(g, mc.font, data, stageTitle, pctSlotW, px, py, plaqueW, partialTick);
            addObstacleExpanded(px, py, plaqueW, PLAQUE_H, 2);
        }

        // 2. 右侧技能悬架（未解锁则隐藏，解锁几个显示几个）
        int unlockedSlots = Math.min(CultivationData.ART_SLOTS, Math.max(0, data.stage().unlockedArtSlots()));
        boolean showAlchemy = data.alchemyCodexLearned();
        int rackH = computeRackHeight(unlockedSlots, showAlchemy);
        if (rackH > 0) {
            int rackPrefX = screenW - RACK_W - 8;
            int rackPrefY = (screenH - rackH) / 2;
            if (resolvePosition(screenW, screenH, rackPrefX, rackPrefY, RACK_W, rackH)) {
                int rx = RESOLVED_POS[0];
                int ry = RESOLVED_POS[1];
                renderArtRack(g, mc.font, data, unlockedSlots, showAlchemy, rx, ry, partialTick);
                addObstacleExpanded(rx, ry, RACK_W, rackH, 2);
            }
        }

        // 3. 浮字横幅（避让计入上浮 3px 范围）
        PenglaiClientState.NoticeEntry notice = PenglaiClientState.activeNotice();
        if (notice != null) {
            int age = PenglaiClientState.activeNoticeAge();
            int bossBottom = PenglaiClientState.lastBossBarBottomY();
            int prefX = (screenW - BANNER_W) / 2;
            int prefY = Math.max(16, bossBottom + 4);
            if (resolvePosition(screenW, screenH, prefX, prefY - 3, BANNER_W, BANNER_H + 3)) {
                float alpha = PenglaiClientState.computeBannerAlpha(age);
                int floatY = PenglaiClientState.computeBannerFloatOffsetY(age);
                renderBanner(g, mc.font, notice, RESOLVED_POS[0], RESOLVED_POS[1] + 3 + floatY, alpha);
            }
        }

        // 4. 极简灵识锁敌准星提示（不遮中心 7x7 原版准星，严格零堆分配）
        if (mc.screen == null && PenglaiConfig.enableTargetReticleHud && ArtTargetHudState.isVisible()) {
            renderTargetReticle(g, mc.font, screenW, screenH);
        }
    }

    private static void renderTargetReticle(GuiGraphics g, Font font, int screenW, int screenH) {
        int cx = screenW / 2;
        int cy = screenH / 2;
        float ease = PenglaiUiPalette.easeOutCubic(ArtTargetHudState.lockLerp());
        boolean direct = ArtTargetHudState.directRayHit();
        boolean calmHint = ArtTargetHudState.isCalmShenliuHint();

        if (!calmHint) {
            int r = direct ? Math.round(14.0F - 5.0F * ease) : Math.round(15.0F - 4.0F * ease);
            int arm = 4;
            int baseRgb;
            if (ArtTargetHudState.isXushenSubjugatable()) {
                baseRgb = 0x00D98CEB;
            } else if (ArtTargetHudState.category() == ArtTargetResolver.TargetCategory.MECHANIC_CORE) {
                baseRgb = PenglaiUiPalette.BRASS_LIGHT & 0x00FFFFFF;
            } else {
                baseRgb = 0x005EC9B4;
            }
            float baseAlpha = (direct ? 0.92F : 0.72F) * ease;
            int col = PenglaiUiPalette.withAlpha(baseRgb, baseAlpha);
            int shadow = PenglaiUiPalette.scaleAlpha(0x55241F1B, ease);

            // 4 角极细 L 形角标外带 1px 暗墨轻影，雪地与亮天皆清晰
            g.fill(cx - r - 1, cy - r - 1, cx - r + arm, cy - r, shadow);
            g.fill(cx - r - 1, cy - r - 1, cx - r, cy - r + arm, shadow);
            g.fill(cx + r - arm + 1, cy - r - 1, cx + r + 2, cy - r, shadow);
            g.fill(cx + r + 1, cy - r - 1, cx + r + 2, cy - r + arm, shadow);
            g.fill(cx - r - 1, cy + r + 1, cx - r + arm, cy + r + 2, shadow);
            g.fill(cx - r - 1, cy + r - arm + 1, cx - r, cy + r + 2, shadow);
            g.fill(cx + r - arm + 1, cy + r + 1, cx + r + 2, cy + r + 2, shadow);
            g.fill(cx + r + 1, cy + r - arm + 1, cx + r + 2, cy + r + 2, shadow);

            g.fill(cx - r, cy - r, cx - r + arm, cy - r + 1, col);
            g.fill(cx - r, cy - r, cx - r + 1, cy - r + arm, col);
            g.fill(cx + r - arm + 1, cy - r, cx + r + 1, cy - r + 1, col);
            g.fill(cx + r, cy - r, cx + r + 1, cy - r + arm, col);
            g.fill(cx - r, cy + r, cx - r + arm, cy + r + 1, col);
            g.fill(cx - r, cy + r - arm + 1, cx - r + 1, cy + r + 1, col);
            g.fill(cx + r - arm + 1, cy + r, cx + r + 1, cy + r + 1, col);
            g.fill(cx + r, cy + r - arm + 1, cx + r + 1, cy + r + 1, col);
        }

        if (!PenglaiConfig.showTargetReticleDetails || ease < 0.25F) {
            return;
        }

        // 极细血条位于 cy+16，严格避开 cy+7..12 原版攻击指示器
        if (!calmHint) {
            int barW = 38;
            int bx = cx - barW / 2;
            int by = cy + 16;
            g.fill(bx - 1, by - 1, bx + barW + 1, by + 3, PenglaiUiPalette.scaleAlpha(0x80241F1B, ease));
            int fillW = Math.round(barW * ArtTargetHudState.hpRatio());
            if (fillW > 0) {
                int barColor;
                if (ArtTargetHudState.isXushenSubjugatable()) {
                    barColor = 0xDDD98CEB;
                } else if (ArtTargetHudState.hpRatio() <= 0.35F) {
                    barColor = 0xDDC24B3C;
                } else {
                    barColor = 0xDD5EC9B4;
                }
                g.fill(bx, by, bx + fillW, by + 2, PenglaiUiPalette.scaleAlpha(barColor, ease));
            }
        }

        String name = ArtTargetHudState.cachedName();
        String hpText = calmHint ? "" : ArtTargetHudState.cachedHpText();
        if (name.isEmpty() && hpText.isEmpty()) {
            return;
        }
        float scale = 0.75F;
        int nameW = font.width(name);
        int gap = (!name.isEmpty() && !hpText.isEmpty()) ? 3 : 0;
        int hpW = hpText.isEmpty() ? 0 : font.width(hpText);
        int totalW = nameW + gap + hpW;
        int drawY = calmHint ? cy + 16 : cy + 20;

        g.pose().pushPose();
        g.pose().translate(cx - totalW * scale * 0.5F, drawY, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        if (!name.isEmpty()) {
            int nameColor = calmHint ? PenglaiUiPalette.JADE_LIGHT : PenglaiUiPalette.PAPER_LIGHT;
            g.drawString(font, name, 0, 0, PenglaiUiPalette.scaleAlpha(nameColor, 0.88F * ease), true);
        }
        if (!hpText.isEmpty()) {
            g.drawString(font, hpText, nameW + gap, 0,
                    PenglaiUiPalette.scaleAlpha(PenglaiUiPalette.SILK, 0.80F * ease), true);
        }
        g.pose().popPose();
    }

    private static String resolveStageTitle(CultivationStage stage) {
        int idx = stage.ordinal();
        String cached = STAGE_TITLE_CACHE[idx];
        if (cached == null) {
            cached = Component.translatable(stage.shortTranslationKey()).getString();
            STAGE_TITLE_CACHE[idx] = cached;
        }
        return cached;
    }

    private static int computePlaqueWidth(Font font, String title, int pctSlotW) {
        int fixedW = PLAQUE_PAD_L + PLAQUE_GAP + pctSlotW + PLAQUE_GAP + KEY_BADGE_W + PLAQUE_PAD_R;
        int maxTitleW = Math.max(16, PLAQUE_MAX_W - fixedW);
        int titleW = Math.min(font.width(title), maxTitleW);
        return Math.max(PLAQUE_MIN_W, titleW + fixedW);
    }

    private static String formatExpPercent(float partialTick) {
        int pct = Math.round(PenglaiClientState.currentExpRatio(partialTick) * 100.0F);
        return PERCENT_STRINGS[Math.max(0, Math.min(100, pct))];
    }

    private static String formatCooldown(int cd) {
        if (cd >= 20) {
            int sec = (cd + 19) / 20;
            return sec <= 120 ? SECOND_CD_STRINGS[sec] : Integer.toString(sec);
        }
        return SUBSECOND_CD_STRINGS[Math.max(0, cd)];
    }

    private static int computeRackHeight(int unlockedSlots, boolean showAlchemy) {
        if (unlockedSlots <= 0 && !showAlchemy) {
            return 0;
        }
        if (showAlchemy) {
            return (unlockedSlots > 0 ? unlockedSlots * 26 + 4 : 0) + 16;
        }
        return unlockedSlots * 26 - 2;
    }

    private static void renderPlaque(GuiGraphics g, Font font, CultivationData data,
                                     String rawTitle, int pctSlotW, int x, int y, int w, float partialTick) {
        float alpha = PenglaiClientState.plaqueAlpha(partialTick);
        CultivationStage stage = data.stage();
        BreakthroughStatus status = data.breakthroughStatus();
        int realmColor = PenglaiUiPalette.realmInkColor(stage.majorRealm());

        PenglaiUiRenderer.drawHudPlaque(g, x, y, w, PLAQUE_H, alpha);

        String pctText = formatExpPercent(partialTick);
        int pctW = font.width(pctText);
        int badgeX = x + w - PLAQUE_PAD_R - KEY_BADGE_W;
        int pctX = badgeX - PLAQUE_GAP - pctW;
        int pctSlotLeft = badgeX - PLAQUE_GAP - pctSlotW;

        String title = rawTitle;
        int maxTitleW = Math.max(16, pctSlotLeft - PLAQUE_GAP - (x + PLAQUE_PAD_L));
        if (font.width(title) > maxTitleW) {
            title = font.plainSubstrByWidth(title, maxTitleW);
        }
        g.drawString(font, title, x + PLAQUE_PAD_L, y + 6, PenglaiUiPalette.scaleAlpha(realmColor, alpha), false);

        int pctColor = switch (status) {
            case CAN_BREAKTHROUGH, NEED_PENGLAI, NEED_HIGHER_SPIRIT, NEED_TRIBULATION -> PenglaiUiPalette.CINNABAR;
            case MAX_REALM -> PenglaiUiPalette.JADE_INK;
            default -> PenglaiUiPalette.TEXT_PRIMARY;
        };
        g.drawString(font, pctText, pctX, y + 6, PenglaiUiPalette.scaleAlpha(pctColor, alpha), false);

        drawKeyBadgeWithLabel(g, font, badgeX, y + 4, PenglaiKeybinds.shortKeyLabel(PenglaiKeybinds.OPEN_CULTIVATION), alpha);
    }

    private static void renderArtRack(GuiGraphics g, Font font, CultivationData data,
                                      int unlockedSlots, boolean showAlchemy, int x, int y, float partialTick) {
        float alpha = PenglaiClientState.rackAlpha(partialTick);

        for (int i = 0; i < unlockedSlots; i++) {
            int t = 26 * i;
            int sx = x + 16;
            int sy = y + t;

            drawKeyBadgeWithLabel(g, font, x, sy + 6, PenglaiKeybinds.shortKeyLabel(PenglaiKeybinds.artSlotKey(i)), alpha);
            PenglaiUiRenderer.drawArtSlotBase(g, sx, sy, alpha);

            ResourceLocation artId = data.equippedArt(i);
            boolean equipped = !CultivationData.EMPTY_ID.equals(artId);
            int cd = data.slotCooldownTicks(i);
            int maxCd = data.slotMaxCooldownTicks(i);
            boolean onCooldown = cd > 0 && maxCd > 0;

            if (!equipped) {
                PenglaiUiRenderer.drawArtSlotEmpty(g, sx, sy, alpha);
            } else {
                PenglaiUiRenderer.drawArtIcon(g, font, artId, sx + 4, sy + 4, 16, onCooldown ? alpha * 0.55F : alpha);
            }

            if (onCooldown) {
                float ratio = Math.max(0.0F, Math.min(1.0F, (cd - partialTick) / (float) maxCd));
                PenglaiUiRenderer.drawCooldownSweep(g, sx + 2, sy + 2, ratio, alpha);
                String cdStr = formatCooldown(cd);
                int cw = font.width(cdStr);
                g.drawString(font, cdStr, sx + (24 - cw) / 2, sy + 8,
                        PenglaiUiPalette.scaleAlpha(PenglaiUiPalette.PAPER_LIGHT, Math.min(1.0F, alpha + 0.15F)), true);
            }

            float flash = PenglaiClientState.slotFlashAlpha(i);
            if (flash > 0.01F) {
                PenglaiUiRenderer.drawArtSlotFlash(g, sx, sy, flash * alpha);
            }
        }

        if (showAlchemy) {
            int alchemyOffsetY = unlockedSlots > 0 ? unlockedSlots * 26 + 4 : 0;
            float furnaceAlpha = Math.min(1.0F, alpha + 0.1F);
            drawKeyBadgeWithLabel(g, font, x, y + alchemyOffsetY + 2,
                    PenglaiKeybinds.shortKeyLabel(PenglaiKeybinds.ALCHEMY), furnaceAlpha);
            PenglaiUiRenderer.drawFurnaceIcon(g, x + 20, y + alchemyOffsetY, furnaceAlpha);
        }
    }

    private static void renderBanner(GuiGraphics g, Font font, PenglaiClientState.NoticeEntry notice, int x, int y, float alpha) {
        if (alpha <= 0.02F) {
            return;
        }
        PenglaiUiRenderer.drawNoticeBanner(g, x, y, BANNER_W, BANNER_H, alpha);
        int textColor = switch (notice.kind()) {
            case BREAKTHROUGH, WARNING -> PenglaiUiPalette.CINNABAR;
            case UNLOCK -> PenglaiUiPalette.JADE_INK;
            case INFO -> PenglaiUiPalette.TEXT_PRIMARY;
        };
        String text = notice.title().getString();
        int maxW = BANNER_W - 18;
        if (font.width(text) > maxW) {
            text = font.plainSubstrByWidth(text, maxW);
        }
        int tx = x + (BANNER_W - font.width(text)) / 2;
        g.drawString(font, text, tx, y + 5, PenglaiUiPalette.scaleAlpha(textColor, alpha), false);
    }

    private static void drawKeyBadgeWithLabel(GuiGraphics g, Font font, int x, int y, String label, float alpha) {
        PenglaiUiRenderer.drawKeyBadge(g, x, y, alpha);
        int w = font.width(label);
        int color = PenglaiUiPalette.scaleAlpha(PenglaiUiPalette.TEXT_PRIMARY, alpha);
        if (w <= 10) {
            g.drawString(font, label, x + (KEY_BADGE_W - w) / 2, y + 2, color, false);
            return;
        }
        float scale = Math.min(1.0F, 10.0F / Math.max(1, w));
        int drawX = x + Math.round((KEY_BADGE_W - w * scale) * 0.5F);
        int drawY = y + Math.round((12.0F - 8.0F * scale) * 0.5F);
        g.pose().pushPose();
        g.pose().translate(drawX, drawY, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(font, label, 0, 0, color, false);
        g.pose().popPose();
    }

    private static void addObstacleExpanded(int x, int y, int w, int h, int pad) {
        if (obCount >= obX.length) {
            int nextCap = obX.length * 2;
            obX = Arrays.copyOf(obX, nextCap);
            obY = Arrays.copyOf(obY, nextCap);
            obR = Arrays.copyOf(obR, nextCap);
            obB = Arrays.copyOf(obB, nextCap);
        }
        int idx = obCount++;
        obX[idx] = x - pad;
        obY[idx] = y - pad;
        obR[idx] = x + w + pad;
        obB[idx] = y + h + pad;
    }

    private static void collectVanillaObstacles(Minecraft mc, int w, int h) {
        obCount = 0;
        LocalPlayer player = mc.player;

        // 快捷栏 + 副手
        int hotbarLeft = w / 2 - 91;
        addObstacleExpanded(hotbarLeft, h - 22, 182, 22, OBSTACLE_PAD);
        if (player != null && !player.getOffhandItem().isEmpty()) {
            addObstacleExpanded(hotbarLeft - 29, h - 23, 29, 24, OBSTACLE_PAD);
        }

        // 经验条、血/甲/吸收、饱食度/坐骑/气泡
        int centerBottomTop = h - 39 - 10;
        if (player != null && player.getAbsorptionAmount() > 0.0F) {
            centerBottomTop -= 10;
        }
        int armorOffset = (player != null && player.getArmorValue() > 0) ? 10 : 0;
        int leftTop = centerBottomTop - armorOffset;
        int rightTop = h - Math.max(39, mc.gui.rightHeight) - 10;
        if (player != null && (player.getVehicle() instanceof LivingEntity || player.getAirSupply() < player.getMaxAirSupply())) {
            rightTop -= 10;
        }
        int statusTop = Math.min(leftTop, rightTop);
        addObstacleExpanded(w / 2 - 92, statusTop, 184, h - statusTop, OBSTACLE_PAD);

        // Boss 栏
        int bossBottom = PenglaiClientState.lastBossBarBottomY();
        if (bossBottom > 0) {
            addObstacleExpanded(w / 2 - 91, 0, 182, bossBottom, OBSTACLE_PAD);
        }

        // 右上角药水效果图标
        if (player != null && !player.getActiveEffects().isEmpty()) {
            int beneficial = 0;
            int harmful = 0;
            for (MobEffectInstance eff : player.getActiveEffects()) {
                if (!eff.showIcon()) {
                    continue;
                }
                if (eff.getEffect().value().isBeneficial()) {
                    beneficial++;
                } else {
                    harmful++;
                }
            }
            if (beneficial > 0) {
                int bw = Math.min(w, beneficial * 25 + 4);
                addObstacleExpanded(w - bw, 0, bw, 26, OBSTACLE_PAD);
            }
            if (harmful > 0) {
                int hw = Math.min(w, harmful * 25 + 4);
                addObstacleExpanded(w - hw, 26, hw, 26, OBSTACLE_PAD);
            }
        }

        // 左下角聊天框（含缩放与展开）
        var chat = mc.gui.getChat();
        if (chat != null && (chat.isChatFocused() || mc.options.chatOpacity().get() > 0.05)) {
            int chatW = chat.getWidth();
            int chatH = chat.isChatFocused() ? chat.getHeight() : Math.min(chat.getHeight(), 44);
            if (chatW > 0 && chatH > 0) {
                addObstacleExpanded(0, h - 40 - chatH, chatW + 8, chatH + 8, OBSTACLE_PAD);
            }
        }
    }

    private static boolean resolvePosition(int screenW, int screenH, int prefX, int prefY, int w, int h) {
        int clampedX = clampCoord(prefX, MARGIN, screenW - MARGIN - w);
        int clampedY = clampCoord(prefY, MARGIN, screenH - MARGIN - h);
        if (isClear(clampedX, clampedY, w, h, screenW, screenH)) {
            RESOLVED_POS[0] = clampedX;
            RESOLVED_POS[1] = clampedY;
            return true;
        }

        boolean found = false;
        int bestX = 0;
        int bestY = 0;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < obCount; i++) {
            int x0 = obX[i] - w;
            int x1 = obR[i];
            int y0 = obY[i] - h;
            int y1 = obB[i];
            for (int xi = 0; xi < 3; xi++) {
                int cx = xi == 0 ? x0 : (xi == 1 ? x1 : clampedX);
                if (cx < MARGIN || cx + w > screenW - MARGIN) {
                    continue;
                }
                for (int yi = 0; yi < 3; yi++) {
                    int cy = yi == 0 ? y0 : (yi == 1 ? y1 : clampedY);
                    if (cy < MARGIN || cy + h > screenH - MARGIN) {
                        continue;
                    }
                    if (!isClear(cx, cy, w, h, screenW, screenH)) {
                        continue;
                    }
                    int dist = Math.abs(cx - clampedX) + Math.abs(cy - clampedY);
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestX = cx;
                        bestY = cy;
                        found = true;
                    }
                }
            }
        }
        if (found) {
            RESOLVED_POS[0] = bestX;
            RESOLVED_POS[1] = bestY;
        }
        return found;
    }

    private static boolean isClear(int x, int y, int w, int h, int screenW, int screenH) {
        int r = x + w;
        int b = y + h;
        if (x < MARGIN || y < MARGIN || r > screenW - MARGIN || b > screenH - MARGIN) {
            return false;
        }
        for (int i = 0; i < obCount; i++) {
            if (x < obR[i] && r > obX[i] && y < obB[i] && b > obY[i]) {
                return false;
            }
        }
        return true;
    }

    private static int clampCoord(int val, int min, int max) {
        if (max < min) {
            return min;
        }
        return Math.max(min, Math.min(max, val));
    }
}
