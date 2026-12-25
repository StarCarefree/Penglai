package cn.star.penglai.client.ui;

import cn.star.penglai.art.AbstractPenglaiArt;
import cn.star.penglai.art.PenglaiArtRegistry;
import cn.star.penglai.client.PenglaiClientState;
import cn.star.penglai.client.PenglaiKeybinds;
import cn.star.penglai.cultivation.BreakthroughStatus;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationMajorRealm;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PenglaiCultivationScreen extends Screen {
    private static final int BASE_W = 360;
    private static final int BASE_H = 224;
    private static final int TAB_W = 28;
    private static final int TAB_H = 64;
    private static final int TAB_START_Y = 12;
    private static final int TAB_STEP_Y = 68;
    private static final int ROD_OFFSET_X = 32;
    private static final long OPEN_DURATION_MS = 160L;

    private static final int RITUAL_Y = 22;
    private static final int DETAIL_Y = 88;
    private static final int DETAIL_H = 76;
    private static final int ACTION_Y = 166;
    private static final int ART_VISIBLE_ROWS = 4;
    private static final int ART_ROW_H = 17;
    private static final int REALM_BTN_W = 88;

    private enum Tab {
        REALM("gui.penglai.tab.realm"),
        ARTS("gui.penglai.tab.arts"),
        ALCHEMY("gui.penglai.tab.alchemy");

        final String labelKey;

        Tab(String labelKey) {
            this.labelKey = labelKey;
        }
    }

    private static final CultivationMajorRealm[] LADDER_REALMS = {
            CultivationMajorRealm.LUNHAI,
            CultivationMajorRealm.DAOGONG,
            CultivationMajorRealm.SIJI,
            CultivationMajorRealm.HUALONG,
            CultivationMajorRealm.XIANTAI
    };

    private Tab activeTab = Tab.REALM;
    private int previewStageIndex = 0;
    private int selectedArtSlot = 0;
    private int artScrollOffset = 0;
    private List<Component> pendingTooltip = null;

    private long openStartMs = -1L;
    private boolean finishOpening = false;

    private int winX;
    private int winY;
    private int winW;
    private int winH;
    private int scrollOuterX;
    private int scrollOuterW;
    private int contentX;
    private int contentY;
    private int contentW;

    public PenglaiCultivationScreen() {
        super(Component.translatable("gui.penglai.screen.title"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        super.init();
        this.previewStageIndex = PenglaiClientState.snapshot().stageIndex();
        recomputeLayout();
    }

    private void recomputeLayout() {
        this.winW = Math.min(BASE_W, Math.max(304, this.width - 16));
        this.winH = Math.min(BASE_H, Math.max(180, this.height - 8));
        this.winX = (this.width - this.winW) / 2;
        this.winY = (this.height - this.winH) / 2;
        this.scrollOuterX = winX + ROD_OFFSET_X;
        this.scrollOuterW = winW - ROD_OFFSET_X;
        this.contentX = scrollOuterX + PenglaiUiRenderer.SCROLL_ROD_W + 10;
        this.contentY = winY + PenglaiUiRenderer.SCROLL_ROD_EXTEND_Y + 8;
        this.contentW = Math.max(180, scrollOuterW - PenglaiUiRenderer.SCROLL_ROD_W * 2 - 20);
    }

    private float getOpenEase() {
        long now = Util.getMillis();
        if (openStartMs < 0L) {
            openStartMs = now;
        }
        if (finishOpening) {
            return 1.0F;
        }
        float t = (float) (now - openStartMs) / (float) OPEN_DURATION_MS;
        return PenglaiUiPalette.easeOutCubic(t);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        recomputeLayout();
        CultivationData data = PenglaiClientState.snapshot();
        float openEase = getOpenEase();
        pendingTooltip = null;

        g.fill(0, 0, this.width, this.height, PenglaiUiPalette.SCRIM);
        renderJadeTabs(g, mouseX, mouseY);

        int sx = contentX;
        int sy = contentY;
        int d = contentW;

        PenglaiUiRenderer.drawScrollWindow(g, scrollOuterX, winY, scrollOuterW, winH, openEase, () -> {
            renderHeader(g, sx, sy, d, mouseX, mouseY);
            // 仅详录区使用单层素笺，题首、主仪轨与操作带直接落主宣纸以保留留白
            PenglaiUiRenderer.drawInsetBox(g, sx, sy + DETAIL_Y, d, DETAIL_H);

            switch (activeTab) {
                case REALM -> renderRealmTab(g, data, sx, sy, d, mouseX, mouseY, partialTick);
                case ARTS -> renderArtsTab(g, data, sx, sy, d, mouseX, mouseY);
                case ALCHEMY -> renderAlchemyTab(g, data, sx, sy, d, mouseX, mouseY);
            }
        });

        if (pendingTooltip != null && !pendingTooltip.isEmpty()) {
            g.renderComponentTooltip(this.font, pendingTooltip, mouseX, mouseY);
        }
    }

    private void renderJadeTabs(GuiGraphics g, int mouseX, int mouseY) {
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            int tx = winX;
            int ty = winY + TAB_START_Y + TAB_STEP_Y * i;
            boolean selected = tab == activeTab;
            boolean hovered = !selected && hit(mouseX, mouseY, tx, ty, TAB_W, TAB_H);
            PenglaiUiRenderer.drawJadeTab(g, tx, ty, TAB_W, TAB_H, selected, hovered);

            String label = Component.translatable(tab.labelKey).getString();
            int color = selected ? PenglaiUiPalette.TEXT_PRIMARY
                    : (hovered ? PenglaiUiPalette.JADE_INK : PenglaiUiPalette.TEXT_SECONDARY);
            int charCount = Math.min(4, label.length());
            int startY = ty + (TAB_H - (charCount - 1) * 12 - 9) / 2;
            for (int c = 0; c < charCount; c++) {
                String ch = label.substring(c, c + 1);
                int cw = this.font.width(ch);
                g.drawString(this.font, ch, tx + (TAB_W - cw) / 2 - (selected ? 1 : 0), startY + c * 12, color, false);
            }
        }
    }

    private void renderHeader(GuiGraphics g, int sx, int sy, int d, int mouseX, int mouseY) {
        String tabTitle = Component.translatable(activeTab.labelKey).getString();
        g.drawString(this.font, tabTitle, sx + 4, sy + 4, PenglaiUiPalette.TEXT_PRIMARY, false);

        // 标题后 4x4 朱砂空心小印
        int sealX = sx + 4 + this.font.width(tabTitle) + 4;
        int sealY = sy + 6;
        g.fill(sealX, sealY, sealX + 4, sealY + 4, PenglaiUiPalette.CINNABAR);
        g.fill(sealX + 1, sealY + 1, sealX + 3, sealY + 3, PenglaiUiPalette.PAPER);

        // 右上角素雅关闭按钮（7x7 对称像素叉号）
        int closeX = sx + d - 13;
        int closeY = sy + 2;
        boolean closeHover = hit(mouseX, mouseY, closeX, closeY, 12, 12);
        if (closeHover) {
            g.fill(closeX, closeY, closeX + 12, closeY + 12, PenglaiUiPalette.withAlpha(PenglaiUiPalette.SILK, 0.75F));
        }
        int crossColor = closeHover ? PenglaiUiPalette.CINNABAR : PenglaiUiPalette.TEXT_SECONDARY;
        for (int i = 0; i < 7; i++) {
            g.fill(closeX + 3 + i, closeY + 3 + i, closeX + 4 + i, closeY + 4 + i, crossColor);
            g.fill(closeX + 9 - i, closeY + 3 + i, closeX + 10 - i, closeY + 4 + i, crossColor);
        }

        g.fill(sx + 2, sy + 18, sx + d - 2, sy + 19, PenglaiUiPalette.RULE_LIGHT);
    }

    private void renderRealmTab(GuiGraphics g, CultivationData data, int sx, int sy, int d, int mouseX, int mouseY, float partialTick) {
        int railX = sx;
        int railY = sy + RITUAL_Y;

        int prevCx = railX + 9;
        int prevCy = railY + 48;
        int startColor = PenglaiUiPalette.realmInkColor(CultivationMajorRealm.MORTAL);
        g.fill(prevCx - 2, prevCy - 2, prevCx + 2, prevCy + 2,
                previewStageIndex == 0 ? PenglaiUiPalette.CINNABAR : startColor);

        for (int i = 0; i < LADDER_REALMS.length; i++) {
            CultivationMajorRealm realm = LADDER_REALMS[i];
            int cx = railX + 18 + (int) Math.floor((i + 0.5) * (d - 18) / 5.0);
            int topY = railY + 34 - 7 * i;
            int px = cx - 20;
            int cy = topY + 12;

            drawPixelLine(g, prevCx, prevCy, px, cy, PenglaiUiPalette.RULE_LIGHT);
            prevCx = px + 40;
            prevCy = cy;

            int realmColor = PenglaiUiPalette.realmInkColor(realm);
            boolean isPreview = CultivationStage.byIndex(previewStageIndex).majorRealm() == realm;
            PenglaiUiRenderer.drawStagePlaque(g, px, topY, 40, 24, realmColor, isPreview);

            String name = Component.translatable(realm.translationKey()).getString();
            int nw = this.font.width(name);
            int nameColor = isPreview ? PenglaiUiPalette.CINNABAR : realmColor;
            g.drawString(this.font, name, px + (40 - nw) / 2, topY + 5, nameColor, false);

            int count = realm.stageCount();
            int dotW = count * 2 + (count - 1);
            int dotStartX = px + (40 - dotW) / 2;
            int dotY = topY + 18;
            for (int k = 0; k < count; k++) {
                int sIdx = realm.firstStageIndex() + k;
                int col;
                if (sIdx == previewStageIndex) {
                    col = PenglaiUiPalette.CINNABAR;
                } else if (sIdx <= data.stageIndex()) {
                    col = PenglaiUiPalette.JADE_INK;
                } else {
                    col = PenglaiUiPalette.RULE_LIGHT;
                }
                g.fill(dotStartX + k * 3, dotY, dotStartX + k * 3 + 2, dotY + 2, col);
            }
        }

        int detX = sx;
        int detY = sy + DETAIL_Y;
        CultivationStage preview = CultivationStage.byIndex(previewStageIndex);
        boolean isCurrent = previewStageIndex == data.stageIndex();

        String expLine;
        if (isCurrent) {
            expLine = preview.isMaxStage()
                    ? Component.translatable("gui.penglai.realm.exp_max").getString()
                    : Component.translatable("gui.penglai.realm.exp", data.exp(), preview.requiredExp()).getString();
        } else {
            expLine = Component.translatable("gui.penglai.realm.preview",
                    Component.translatable(preview.translationKey()).getString(),
                    preview.requiredExp()).getString();
        }
        g.drawString(this.font, expLine, detX + 8, detY + 5, PenglaiUiPalette.TEXT_PRIMARY, false);

        float barRatio = isCurrent
                ? PenglaiClientState.currentExpRatio(partialTick)
                : (previewStageIndex < data.stageIndex() ? 1.0F : 0.0F);
        PenglaiUiRenderer.drawExpBar(g, detX + 8, detY + 17, d - 16, barRatio,
                PenglaiUiPalette.realmInkColor(preview.majorRealm()), 1.0F);

        String statLine = Component.translatable("gui.penglai.realm.stats_full",
                String.format("%.1f", preview.attackBonus()),
                String.format("%.1f", preview.armorBonus()),
                String.format("%.1f", preview.armorToughnessBonus()),
                String.format("%.1f", preview.maxHealthBonus())).getString();
        String descLine = Component.translatable(preview.majorRealm().descTranslationKey()).getString();
        CultivationStage current = data.stage();
        String saintLabel = formatBoundSaintLabel(data.boundSaintId());
        String realmLine = Component.translatable("gui.penglai.realm.current_saint",
                Component.translatable(current.translationKey()).getString(),
                saintLabel).getString();

        drawClampedLine(g, statLine, detX + 8, detY + 27, d - 16, PenglaiUiPalette.JADE_INK);
        drawClampedLine(g, descLine, detX + 8, detY + 39, d - 16, PenglaiUiPalette.TEXT_SECONDARY);
        drawClampedLine(g, realmLine, detX + 8, detY + 51, d - 16,
                PenglaiUiPalette.realmInkColor(current.majorRealm()));
        if (data.tribulationWeaknessTicks() > 0) {
            drawClampedLine(g, Component.translatable("gui.penglai.realm.weakness",
                            formatDuration(data.tribulationWeaknessTicks())).getString(),
                    detX + 8, detY + 63, d - 16, PenglaiUiPalette.CINNABAR);
        } else {
            drawClampedLine(g, Component.translatable("gui.penglai.realm.env",
                            Component.translatable("zone.penglai." + data.ringZoneKey()).getString(),
                            (int) Math.round(data.spiritDensity() * 100.0)).getString(),
                    detX + 8, detY + 63, d - 16, PenglaiUiPalette.TEXT_SECONDARY);
        }

        int actX = sx;
        int actY = sy + ACTION_Y;
        BreakthroughStatus status = data.breakthroughStatus();
        boolean weakened = data.tribulationWeaknessTicks() > 0;
        boolean canAction = !weakened
                && (status == BreakthroughStatus.CAN_BREAKTHROUGH || status == BreakthroughStatus.NEED_TRIBULATION)
                && !PenglaiClientState.isAwaitingBreakthroughReply();
        String hint;
        int hintColor;
        if (weakened) {
            hint = Component.translatable("gui.penglai.breakthrough.hint_weakness",
                    formatDuration(data.tribulationWeaknessTicks())).getString();
            hintColor = PenglaiUiPalette.CINNABAR;
        } else {
            hint = switch (status) {
                case CAN_BREAKTHROUGH -> Component.translatable("gui.penglai.breakthrough.hint_ready").getString();
                case NEED_EXP -> Component.translatable("gui.penglai.breakthrough.hint_exp").getString();
                case NEED_PENGLAI -> Component.translatable("gui.penglai.breakthrough.hint_penglai").getString();
                case NEED_HIGHER_SPIRIT -> Component.translatable("gui.penglai.breakthrough.hint_spirit",
                        (int) Math.round(data.stage().minSpiritDensityToAdvance() * 100.0)).getString();
                case NEED_TRIBULATION -> Component.translatable("gui.penglai.breakthrough.hint_tribulation").getString();
                case MAX_REALM -> Component.translatable("gui.penglai.breakthrough.hint_max").getString();
            };
            hintColor = switch (status) {
                case CAN_BREAKTHROUGH, NEED_PENGLAI, NEED_HIGHER_SPIRIT, NEED_TRIBULATION -> PenglaiUiPalette.CINNABAR;
                case MAX_REALM -> PenglaiUiPalette.JADE_INK;
                default -> PenglaiUiPalette.TEXT_SECONDARY;
            };
        }
        drawClampedLine(g, hint, actX + 4, actY + 11, d - REALM_BTN_W - 14, hintColor);

        int bx = actX + d - REALM_BTN_W - 2;
        int by = actY + 3;
        boolean bHover = canAction && hit(mouseX, mouseY, bx, by, REALM_BTN_W, 24);
        PenglaiUiRenderer.drawButton(g, bx, by, REALM_BTN_W, 24,
                !canAction ? PenglaiUiRenderer.ButtonState.DISABLED
                        : (bHover ? PenglaiUiRenderer.ButtonState.HOVER : PenglaiUiRenderer.ButtonState.NORMAL));
        String btnText = status == BreakthroughStatus.NEED_TRIBULATION
                ? Component.translatable("gui.penglai.btn.tribulation").getString()
                : (status == BreakthroughStatus.NEED_PENGLAI
                ? Component.translatable("gui.penglai.btn.need_penglai").getString()
                : Component.translatable("gui.penglai.btn.breakthrough").getString());
        int btnColor = !canAction ? PenglaiUiPalette.TEXT_DISABLED : PenglaiUiPalette.CINNABAR;
        drawCenteredClamped(g, btnText, bx + REALM_BTN_W / 2, by + 8, REALM_BTN_W - 8, btnColor);
    }

    private void renderArtsTab(GuiGraphics g, CultivationData data, int sx, int sy, int d, int mouseX, int mouseY) {
        int railX = sx;
        int railY = sy + RITUAL_Y;
        int cellW = d / 3;
        int unlocked = data.stage().unlockedArtSlots();

        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            int cx = railX + i * cellW + cellW / 2;
            int bx = cx - 12;
            int by = railY + 4;
            PenglaiUiRenderer.drawArtSlotBase(g, bx, by, 1.0F);
            ResourceLocation equipped = data.equippedArt(i);
            if (i >= unlocked) {
                PenglaiUiRenderer.drawLockIcon(g, bx + 4, by + 4, 0.9F);
            } else if (CultivationData.EMPTY_ID.equals(equipped)) {
                PenglaiUiRenderer.drawArtSlotEmpty(g, bx, by, 1.0F);
            } else {
                PenglaiUiRenderer.drawArtIcon(g, this.font, equipped, bx + 4, by + 4, 16, 1.0F);
            }
            if (i == selectedArtSlot) {
                PenglaiUiRenderer.drawArtSlotSelected(g, bx, by, 1.0F);
            }

            String keyStr = "[" + PenglaiKeybinds.shortKeyLabel(PenglaiKeybinds.artSlotKey(i)) + "]";
            g.drawString(this.font, keyStr, cx - this.font.width(keyStr) / 2, by + 28, PenglaiUiPalette.TEXT_SECONDARY, false);

            String artName = i >= unlocked
                    ? Component.translatable("gui.penglai.arts.locked").getString()
                    : (CultivationData.EMPTY_ID.equals(equipped)
                    ? Component.translatable("gui.penglai.arts.empty").getString()
                    : resolveArtDisplayName(equipped));
            drawCenteredClamped(g, artName, cx, by + 40, cellW - 8,
                    i >= unlocked ? PenglaiUiPalette.TEXT_SECONDARY : PenglaiUiPalette.TEXT_PRIMARY);

            int cd = data.slotCooldownTicks(i);
            String cdLine = cd > 0 ? String.format("%.1fs", cd / 20.0F) : "CD --";
            g.drawString(this.font, cdLine, cx - this.font.width(cdLine) / 2, by + 51, PenglaiUiPalette.TEXT_SECONDARY, false);
        }

        int detX = sx;
        int detY = sy + DETAIL_Y;
        List<ResourceLocation> learned = new ArrayList<>(data.learnedArts());
        if (learned.isEmpty()) {
            drawClampedLine(g, Component.translatable("gui.penglai.arts.list_empty_1").getString(),
                    detX + 10, detY + 18, d - 20, PenglaiUiPalette.TEXT_SECONDARY);
            drawClampedLine(g, Component.translatable("gui.penglai.arts.list_empty_2").getString(),
                    detX + 10, detY + 36, d - 20, PenglaiUiPalette.JADE_INK);
        } else {
            int maxOffset = Math.max(0, learned.size() - ART_VISIBLE_ROWS);
            artScrollOffset = Math.max(0, Math.min(maxOffset, artScrollOffset));
            int listW = maxOffset > 0 ? d - 18 : d - 8;
            for (int row = 0; row < ART_VISIBLE_ROWS; row++) {
                int idx = artScrollOffset + row;
                if (idx >= learned.size()) {
                    break;
                }
                ResourceLocation id = learned.get(idx);
                int ry = detY + 4 + row * ART_ROW_H;
                boolean hov = hit(mouseX, mouseY, detX + 4, ry, listW, 16);
                if (hov) {
                    g.fill(detX + 4, ry, detX + 4 + listW, ry + 16,
                            PenglaiUiPalette.withAlpha(PenglaiUiPalette.JADE_LIGHT, 0.55F));
                }
                PenglaiUiRenderer.drawArtIcon(g, this.font, id, detX + 6, ry, 16, 1.0F);

                Optional<AbstractPenglaiArt> artOpt = PenglaiArtRegistry.get(id);
                String name = artOpt.map(a -> a.displayName().getString()).orElse(id.getPath());
                int equippedSlot = findEquippedSlot(data, id);
                String tag = equippedSlot >= 0
                        ? Component.translatable("gui.penglai.arts.equipped_badge", equippedSlot + 1).getString()
                        : artOpt.map(a -> Component.translatable(a.tier().translationKey()).getString()).orElse("");
                int tagW = tag.isEmpty() ? 0 : this.font.width(tag);
                int tagColor = equippedSlot >= 0 ? PenglaiUiPalette.CINNABAR : PenglaiUiPalette.TEXT_SECONDARY;
                if (!tag.isEmpty()) {
                    g.drawString(this.font, tag, detX + 4 + listW - tagW - 4, ry + 4, tagColor, false);
                }
                drawClampedLine(g, name, detX + 26, ry + 4, Math.max(20, listW - tagW - 32), PenglaiUiPalette.TEXT_PRIMARY);

                if (hov) {
                    List<Component> tip = new ArrayList<>();
                    if (artOpt.isPresent()) {
                        AbstractPenglaiArt art = artOpt.get();
                        tip.add(art.displayName().copy().withStyle(ChatFormatting.GOLD));
                        tip.add(Component.translatable(art.tier().translationKey()).withStyle(ChatFormatting.AQUA));
                        tip.add(Component.translatable(art.descTranslationKey()).withStyle(ChatFormatting.GRAY));
                        tip.add(Component.translatable("gui.penglai.arts.click_to_equip", selectedArtSlot + 1)
                                .withStyle(ChatFormatting.GREEN));
                    } else {
                        tip.add(Component.literal(id.toString()).withStyle(ChatFormatting.GRAY));
                    }
                    pendingTooltip = tip;
                }
            }
            if (maxOffset > 0) {
                int indX = detX + d - 12;
                g.drawString(this.font, "▲", indX, detY + 6,
                        artScrollOffset > 0 ? PenglaiUiPalette.TEXT_PRIMARY : PenglaiUiPalette.RULE_LIGHT, false);
                String posStr = (artScrollOffset + 1) + "/" + learned.size();
                g.drawString(this.font, posStr, detX + d - this.font.width(posStr) - 3, detY + 34,
                        PenglaiUiPalette.TEXT_SECONDARY, false);
                g.drawString(this.font, "▼", indX, detY + DETAIL_H - 14,
                        artScrollOffset < maxOffset ? PenglaiUiPalette.TEXT_PRIMARY : PenglaiUiPalette.RULE_LIGHT, false);
            }
        }

        int actX = sx;
        int actY = sy + ACTION_Y;
        int halfW = d / 2;

        PenglaiUiRenderer.drawArtSlotBase(g, actX + 4, actY + 3, 1.0F);
        if (!data.stage().canImprintWeaponArt()) {
            PenglaiUiRenderer.drawLockIcon(g, actX + 8, actY + 7, 0.9F);
        } else {
            PenglaiUiRenderer.drawArtIcon(g, this.font, PenglaiArtRegistry.JIYI_ZHAN, actX + 8, actY + 7, 16, 1.0F);
        }
        drawClampedLine(g, Component.translatable("gui.penglai.arts.siji_imprint").getString(),
                actX + 32, actY + 5, halfW - 36,
                data.stage().canImprintWeaponArt()
                        ? PenglaiUiPalette.realmInkColor(CultivationMajorRealm.SIJI)
                        : PenglaiUiPalette.TEXT_SECONDARY);
        drawClampedLine(g, Component.translatable(data.stage().canImprintWeaponArt()
                        ? "gui.penglai.arts.siji_unlocked" : "gui.penglai.arts.siji_locked").getString(),
                actX + 32, actY + 16, halfW - 36, PenglaiUiPalette.TEXT_SECONDARY);

        int rx = actX + halfW;
        PenglaiUiRenderer.drawArtSlotBase(g, rx + 4, actY + 3, 1.0F);
        boolean hasImmortal = !CultivationData.EMPTY_ID.equals(data.immortalArtId());
        if (!data.stage().canAwakenImmortalArt() && !hasImmortal) {
            PenglaiUiRenderer.drawLockIcon(g, rx + 8, actY + 7, 0.9F);
        } else if (hasImmortal) {
            PenglaiUiRenderer.drawArtIcon(g, this.font, data.immortalArtId(), rx + 8, actY + 7, 16, 1.0F);
        }
        String immortalLabel = hasImmortal
                ? Component.translatable("gui.penglai.arts.immortal_status", resolveArtDisplayName(data.immortalArtId())).getString()
                : Component.translatable("gui.penglai.arts.xiantai_art").getString();
        drawClampedLine(g, immortalLabel, rx + 32, actY + 5, halfW - 36,
                hasImmortal || data.stage().canAwakenImmortalArt()
                        ? PenglaiUiPalette.realmInkColor(CultivationMajorRealm.XIANTAI)
                        : PenglaiUiPalette.TEXT_SECONDARY);
        String xushenLine = Component.translatable(data.xushenLearned()
                ? "gui.penglai.arts.xushen_yes" : "gui.penglai.arts.xushen_no").getString();
        drawClampedLine(g, xushenLine, rx + 32, actY + 16, halfW - 36,
                data.xushenLearned() ? PenglaiUiPalette.JADE_INK : PenglaiUiPalette.TEXT_SECONDARY);
    }

    private void renderAlchemyTab(GuiGraphics g, CultivationData data, int sx, int sy, int d, int mouseX, int mouseY) {
        int railX = sx;
        int railY = sy + RITUAL_Y;

        int rulerX = railX + 10;
        int rulerY = railY + 22;
        int rulerW = d - 20;
        g.drawString(this.font, Component.translatable("gui.penglai.alchemy.rate_title").getString(),
                rulerX, railY + 6, PenglaiUiPalette.TEXT_PRIMARY, false);
        int baseRate = data.alchemyCodexLearned() ? data.stage().alchemySuccessPercent() : 0;
        int formBonus = data.alchemyCodexLearned() ? data.alchemyFormationBonus() : 0;
        int pillBonus = data.alchemyCodexLearned() ? data.alchemyPillBonus() : 0;
        int maxPity = 0;
        for (int p : data.alchemyPityMap().values()) {
            if (p > maxPity) {
                maxPity = p;
            }
        }
        int pityBonus = maxPity * 15;
        int rate = data.alchemyCodexLearned() ? Math.min(99, Math.max(5, baseRate + formBonus + pillBonus)) : 0;
        String rateStr = rate + "%";
        g.drawString(this.font, rateStr, rulerX + rulerW - this.font.width(rateStr), railY + 6, PenglaiUiPalette.CINNABAR, false);

        g.fill(rulerX, rulerY, rulerX + rulerW, rulerY + 6, PenglaiUiPalette.OUTLINE);
        g.fill(rulerX + 1, rulerY + 1, rulerX + rulerW - 1, rulerY + 5, PenglaiUiPalette.SILK);
        for (int pct = 0; pct <= 100; pct += 5) {
            int tx = rulerX + (int) Math.round(pct * (rulerW - 1) / 100.0);
            int th = (pct % 20 == 0) ? 5 : 2;
            g.fill(tx, rulerY + 6, tx + 1, rulerY + 6 + th,
                    pct % 20 == 0 ? PenglaiUiPalette.RULE_DARK : PenglaiUiPalette.RULE_LIGHT);
        }
        int x80 = rulerX + (int) Math.round(80 * (rulerW - 1) / 100.0);
        int x99 = rulerX + (int) Math.round(99 * (rulerW - 1) / 100.0);
        g.drawString(this.font, "80%", x80 - 9, rulerY + 13,
                PenglaiUiPalette.realmInkColor(CultivationMajorRealm.HUALONG), false);
        g.drawString(this.font, "99%", x99 - 14, rulerY + 13,
                PenglaiUiPalette.realmInkColor(CultivationMajorRealm.XIANTAI), false);

        int needleX = rulerX + (int) Math.round(rate * (rulerW - 1) / 100.0);
        g.fill(needleX, rulerY - 3, needleX + 1, rulerY + 8, PenglaiUiPalette.CINNABAR);

        String breakdown = Component.translatable("gui.penglai.alchemy.rate_breakdown",
                baseRate, formBonus, pillBonus, pityBonus).getString();
        drawClampedLine(g, breakdown, rulerX, railY + 49, rulerW,
                (formBonus > 0 || pillBonus > 0 || pityBonus > 0) ? PenglaiUiPalette.JADE_INK : PenglaiUiPalette.TEXT_SECONDARY);

        int detX = sx;
        int detY = sy + DETAIL_Y;
        int cx = detX + 38;
        int cy = detY + 38;
        String zone = data.ringZoneKey();
        boolean inPenglai = data.inPenglai();
        int idleRing = PenglaiUiPalette.RULE_LIGHT;
        drawOctagonRing(g, cx, cy, 30, inPenglai && zone.contains("outer") ? PenglaiUiPalette.JADE_SHADE : idleRing);
        drawOctagonRing(g, cx, cy, 20, inPenglai && zone.contains("inner") ? PenglaiUiPalette.JADE_INK : idleRing);
        drawOctagonRing(g, cx, cy, 10, inPenglai && zone.contains("core") ? PenglaiUiPalette.CINNABAR : idleRing);
        g.fill(cx - 2, cy - 2, cx + 2, cy + 2, inPenglai ? PenglaiUiPalette.CINNABAR : PenglaiUiPalette.RULE_DARK);

        int rx = detX + 80;
        int rw = d - 86;
        drawClampedLine(g, Component.translatable("gui.penglai.alchemy.zone",
                Component.translatable("zone.penglai." + zone).getString()).getString(),
                rx, detY + 9, rw, PenglaiUiPalette.TEXT_PRIMARY);
        drawClampedLine(g, Component.translatable("gui.penglai.alchemy.spirit",
                (int) Math.round(data.spiritDensity() * 100.0)).getString(),
                rx, detY + 24, rw, PenglaiUiPalette.JADE_INK);
        drawClampedLine(g, Component.translatable(data.passivelyAbsorbing()
                ? "gui.penglai.alchemy.absorbing_on" : "gui.penglai.alchemy.absorbing_off").getString(),
                rx, detY + 39, rw, data.passivelyAbsorbing() ? PenglaiUiPalette.JADE_INK : PenglaiUiPalette.TEXT_SECONDARY);
        drawClampedLine(g, Component.translatable(data.alchemyCodexLearned()
                ? "gui.penglai.alchemy.codex_yes" : "gui.penglai.alchemy.codex_no").getString(),
                rx, detY + 54, rw, data.alchemyCodexLearned() ? PenglaiUiPalette.JADE_INK : PenglaiUiPalette.CINNABAR);

        int actX = sx;
        int actY = sy + ACTION_Y;
        PenglaiUiRenderer.drawFurnaceIcon(g, actX + 6, actY + 7, data.alchemyCodexLearned() ? 1.0F : 0.65F);
        drawClampedLine(g, Component.translatable("gui.penglai.alchemy.hint").getString(),
                actX + 26, actY + 11, d - 114, PenglaiUiPalette.TEXT_SECONDARY);

        int bx = actX + d - 82;
        int by = actY + 3;
        boolean enabled = data.alchemyCodexLearned();
        boolean hov = enabled && hit(mouseX, mouseY, bx, by, 80, 24);
        PenglaiUiRenderer.drawButton(g, bx, by, 80, 24,
                !enabled ? PenglaiUiRenderer.ButtonState.DISABLED
                        : (hov ? PenglaiUiRenderer.ButtonState.HOVER : PenglaiUiRenderer.ButtonState.NORMAL));
        String label = Component.translatable("gui.penglai.btn.alchemy",
                PenglaiKeybinds.shortKeyLabel(PenglaiKeybinds.ALCHEMY)).getString();
        int btnColor = !enabled ? PenglaiUiPalette.TEXT_DISABLED
                : (hov ? PenglaiUiPalette.JADE_INK : PenglaiUiPalette.TEXT_PRIMARY);
        g.drawString(this.font, label, bx + (80 - this.font.width(label)) / 2, by + 8, btnColor, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        finishOpening = true;
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            int tx = winX;
            int ty = winY + TAB_START_Y + TAB_STEP_Y * i;
            if (hit(mouseX, mouseY, tx, ty, TAB_W, TAB_H)) {
                activeTab = tabs[i];
                return true;
            }
        }

        int sx = contentX;
        int sy = contentY;
        int d = contentW;
        if (button == 0 && hit(mouseX, mouseY, sx + d - 13, sy + 2, 12, 12)) {
            onClose();
            return true;
        }
        CultivationData data = PenglaiClientState.snapshot();

        if (activeTab == Tab.REALM) {
            int railY = sy + RITUAL_Y;
            if (hit(mouseX, mouseY, sx + 3, railY + 42, 12, 12)) {
                previewStageIndex = 0;
                return true;
            }
            for (int i = 0; i < LADDER_REALMS.length; i++) {
                int cx = sx + 18 + (int) Math.floor((i + 0.5) * (d - 18) / 5.0);
                int topY = railY + 34 - 7 * i;
                if (hit(mouseX, mouseY, cx - 20, topY, 40, 24)) {
                    previewStageIndex = LADDER_REALMS[i].firstStageIndex();
                    return true;
                }
            }
            int bx = sx + d - REALM_BTN_W - 2;
            int by = sy + ACTION_Y + 3;
            BreakthroughStatus status = data.breakthroughStatus();
            boolean canAction = data.tribulationWeaknessTicks() <= 0
                    && (status == BreakthroughStatus.CAN_BREAKTHROUGH || status == BreakthroughStatus.NEED_TRIBULATION)
                    && !PenglaiClientState.isAwaitingBreakthroughReply();
            if (button == 0 && hit(mouseX, mouseY, bx, by, REALM_BTN_W, 24) && canAction) {
                PenglaiClientState.markBreakthroughSent();
                PenglaiNetwork.sendToServer(new PenglaiNetwork.AttemptBreakthroughPayload());
                return true;
            }
        } else if (activeTab == Tab.ARTS) {
            int cellW = d / 3;
            for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
                int cx = sx + i * cellW + cellW / 2;
                int bx = cx - 12;
                int by = sy + RITUAL_Y + 4;
                if (hit(mouseX, mouseY, bx, by, 24, 24)) {
                    if (button == 1) {
                        PenglaiNetwork.sendToServer(new PenglaiNetwork.EquipArtPayload(i, CultivationData.EMPTY_ID));
                    } else {
                        selectedArtSlot = i;
                    }
                    return true;
                }
            }
            if (button == 0 && !data.learnedArts().isEmpty()) {
                List<ResourceLocation> learned = new ArrayList<>(data.learnedArts());
                int maxOffset = Math.max(0, learned.size() - ART_VISIBLE_ROWS);
                artScrollOffset = Math.max(0, Math.min(maxOffset, artScrollOffset));
                if (maxOffset > 0 && hit(mouseX, mouseY, sx + d - 16, sy + DETAIL_Y, 16, 20)) {
                    artScrollOffset = Math.max(0, artScrollOffset - 1);
                    return true;
                }
                if (maxOffset > 0 && hit(mouseX, mouseY, sx + d - 16, sy + DETAIL_Y + DETAIL_H - 20, 16, 20)) {
                    artScrollOffset = Math.min(maxOffset, artScrollOffset + 1);
                    return true;
                }
                int listW = maxOffset > 0 ? d - 18 : d - 8;
                for (int row = 0; row < ART_VISIBLE_ROWS; row++) {
                    int idx = artScrollOffset + row;
                    if (idx >= learned.size()) {
                        break;
                    }
                    if (hit(mouseX, mouseY, sx + 4, sy + DETAIL_Y + 4 + row * ART_ROW_H, listW, 16)) {
                        PenglaiNetwork.sendToServer(new PenglaiNetwork.EquipArtPayload(selectedArtSlot, learned.get(idx)));
                        return true;
                    }
                }
            }
        } else if (activeTab == Tab.ALCHEMY) {
            int bx = sx + d - 82;
            int by = sy + ACTION_Y + 3;
            if (button == 0 && data.alchemyCodexLearned() && hit(mouseX, mouseY, bx, by, 80, 24)) {
                PenglaiNetwork.sendToServer(new PenglaiNetwork.TriggerAlchemyPayload());
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (activeTab == Tab.ARTS && hit(mouseX, mouseY, contentX, contentY + DETAIL_Y, contentW, DETAIL_H)) {
            int size = PenglaiClientState.snapshot().learnedArts().size();
            int maxOffset = Math.max(0, size - ART_VISIBLE_ROWS);
            if (maxOffset > 0 && scrollY != 0.0) {
                artScrollOffset = Math.max(0, Math.min(maxOffset, artScrollOffset + (scrollY > 0.0 ? -1 : 1)));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (PenglaiKeybinds.OPEN_CULTIVATION.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        finishOpening = true;
        if (activeTab == Tab.REALM) {
            if (keyCode == GLFW.GLFW_KEY_LEFT) {
                previewStageIndex = Math.max(0, previewStageIndex - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_RIGHT) {
                previewStageIndex = Math.min(CultivationStage.MAX_INDEX, previewStageIndex + 1);
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void drawClampedLine(GuiGraphics g, String text, int x, int y, int maxW, int color) {
        String out = this.font.width(text) > maxW ? this.font.plainSubstrByWidth(text, maxW) : text;
        g.drawString(this.font, out, x, y, color, false);
    }

    private void drawCenteredClamped(GuiGraphics g, String text, int cx, int y, int maxW, int color) {
        String out = this.font.width(text) > maxW ? this.font.plainSubstrByWidth(text, maxW) : text;
        g.drawString(this.font, out, cx - this.font.width(out) / 2, y, color, false);
    }

    private static void drawPixelLine(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        if (steps <= 0) {
            g.fill(x0, y0, x0 + 1, y0 + 1, color);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            int px = x0 + (x1 - x0) * i / steps;
            int py = y0 + (y1 - y0) * i / steps;
            g.fill(px, py, px + 1, py + 1, color);
        }
    }

    private static void drawOctagonRing(GuiGraphics g, int cx, int cy, int r, int color) {
        int k = (int) Math.round(r * 0.414);
        int[][] pts = {
                {cx - k, cy - r}, {cx + k, cy - r},
                {cx + r, cy - k}, {cx + r, cy + k},
                {cx + k, cy + r}, {cx - k, cy + r},
                {cx - r, cy + k}, {cx - r, cy - k}
        };
        for (int i = 0; i < pts.length; i++) {
            int[] a = pts[i];
            int[] b = pts[(i + 1) % pts.length];
            drawPixelLine(g, a[0], a[1], b[0], b[1], color);
        }
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static String resolveArtDisplayName(ResourceLocation id) {
        return PenglaiArtRegistry.get(id)
                .map(art -> art.displayName().getString())
                .orElse(id.getPath());
    }

    private static int findEquippedSlot(CultivationData data, ResourceLocation id) {
        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            if (id.equals(data.equippedArt(i))) {
                return i;
            }
        }
        return -1;
    }

    private static String formatBoundSaintLabel(String saintId) {
        if (saintId == null || saintId.isEmpty()) {
            return Component.translatable("gui.penglai.realm.saint_none").getString();
        }
        return switch (saintId) {
            case "zhenlong" -> Component.translatable("entity.penglai.zhenlong_boss").getString();
            case "shenliu" -> Component.translatable("entity.penglai.shenliu_shengyao").getString();
            default -> saintId;
        };
    }

    private static String formatDuration(int ticks) {
        int totalSec = Math.max(1, (ticks + 19) / 20);
        int mins = totalSec / 60;
        int secs = totalSec % 60;
        if (mins > 0) {
            return mins + "m" + String.format("%02ds", secs);
        }
        return secs + "s";
    }
}
