package cn.star.penglai.client.ui;

import cn.star.penglai.alchemy.AlchemyRecipe;
import cn.star.penglai.alchemy.AlchemyRecipeRegistry;
import cn.star.penglai.art.AbstractPenglaiArt;
import cn.star.penglai.art.ArtTier;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
    private static final int FILTER_BAR_H = 15;
    private static final int LIST_TOP_OFFSET = 18;
    private static final int LIST_VISIBLE_ROWS = 3;
    private static final int LIST_ROW_H = 18;
    private static final int SCROLL_TRACK_X_OFF = 9;
    private static final int SCROLL_TRACK_W = 4;
    private static final int SCROLL_TRACK_TOP_OFF = 25;
    private static final int SCROLL_TRACK_BOTTOM_PAD = 10;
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

    private enum ArtFilter {
        ALL("gui.penglai.arts.filter.all", "全部", null),
        DAOGONG("gui.penglai.arts.filter.daogong", "道宫", ArtTier.DAOGONG_MINOR),
        SIJI("gui.penglai.arts.filter.siji", "四极", ArtTier.SIJI_WEAPON),
        HUALONG("gui.penglai.arts.filter.hualong", "化龙", ArtTier.HUALONG_HIGH),
        XIANTAI("gui.penglai.arts.filter.xiantai", "仙台", ArtTier.XIANTAI_IMMORTAL);

        final String labelKey;
        final String fallback;
        final ArtTier tier;

        ArtFilter(String labelKey, String fallback, ArtTier tier) {
            this.labelKey = labelKey;
            this.fallback = fallback;
            this.tier = tier;
        }

        boolean matches(ArtTier candidate) {
            if (tier == null) {
                return true;
            }
            if (this == XIANTAI) {
                return candidate == ArtTier.XIANTAI_IMMORTAL || candidate == ArtTier.SPECIAL_SECRET;
            }
            return candidate == tier;
        }
    }

    private enum PillCategory {
        ALL("gui.penglai.alchemy.cat.all", "全部"),
        BREAKTHROUGH("gui.penglai.alchemy.cat.breakthrough", "破境"),
        HEALING("gui.penglai.alchemy.cat.healing", "疗伤"),
        COMBAT("gui.penglai.alchemy.cat.combat", "攻伐"),
        DEFENSE("gui.penglai.alchemy.cat.defense", "护道"),
        SENSE("gui.penglai.alchemy.cat.sense", "灵识"),
        MISC("gui.penglai.alchemy.cat.misc", "奇效");

        final String labelKey;
        final String fallback;

        PillCategory(String labelKey, String fallback) {
            this.labelKey = labelKey;
            this.fallback = fallback;
        }
    }

    private record RecipeEntry(
            ItemStack outputStack,
            String displayName,
            PillCategory category,
            String categoryLabel,
            int expBonus,
            String shortIngredients,
            List<Component> tooltipLines
    ) {
    }

    private static final ArtFilter[] ART_FILTERS = ArtFilter.values();
    private static final PillCategory[] PILL_CATEGORIES = PillCategory.values();
    private static final Map<String, PillCategory> PILL_CATEGORY_MAP = buildPillCategoryMap();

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
    private ArtFilter artFilter = ArtFilter.ALL;
    private int artScrollOffset = 0;
    private PillCategory pillCategory = PillCategory.ALL;
    private int recipeScrollOffset = 0;
    private List<Component> pendingTooltip = null;

    // 复用列表与筛选布局数组，避免在 render 中逐帧堆分配
    private String cachedLangCode = "";
    private Set<ResourceLocation> cachedLearnedSnapshot = Set.of();
    private ArtFilter cachedArtFilter = null;
    private final List<ResourceLocation> filteredLearnedArts = new ArrayList<>();
    private final Map<ResourceLocation, List<Component>> artTooltipCache = new HashMap<>();
    private ResourceLocation lastTipArtId = null;
    private int lastTipSlot = -1;
    private List<Component> lastTipLines = List.of();

    private int cachedRecipeSourceSize = -1;
    private boolean cachedRecipeWithPlayer = false;
    private final List<RecipeEntry> cachedRecipeEntries = new ArrayList<>();
    private PillCategory cachedPillCategory = null;
    private final List<RecipeEntry> filteredRecipes = new ArrayList<>();

    private final int[] artFilterX = new int[ART_FILTERS.length];
    private final int[] artFilterW = new int[ART_FILTERS.length];
    private final String[] artFilterLabels = new String[ART_FILTERS.length];
    private int cachedArtFilterW = -1;

    private final int[] pillCatX = new int[PILL_CATEGORIES.length];
    private final int[] pillCatW = new int[PILL_CATEGORIES.length];
    private final String[] pillCatLabels = new String[PILL_CATEGORIES.length];
    private int cachedPillCatW = -1;

    private boolean draggingArtScroll = false;
    private boolean draggingRecipeScroll = false;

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
        ensureLocaleCaches();
        ensureFilteredArts(data.learnedArts());
        ensureArtFilterLayout(detX, d);
        renderArtFilterBar(g, detX, detY, d, data.learnedArts().size(), filteredLearnedArts.size(), mouseX, mouseY);

        if (data.learnedArts().isEmpty()) {
            drawClampedLine(g, Component.translatable("gui.penglai.arts.list_empty_1").getString(),
                    detX + 10, detY + 28, d - 20, PenglaiUiPalette.TEXT_SECONDARY);
            drawClampedLine(g, Component.translatable("gui.penglai.arts.list_empty_2").getString(),
                    detX + 10, detY + 46, d - 20, PenglaiUiPalette.JADE_INK);
        } else if (filteredLearnedArts.isEmpty()) {
            drawClampedLine(g, Component.translatableWithFallback("gui.penglai.arts.filter_empty",
                            "当前品阶暂无已习得术法").getString(),
                    detX + 10, detY + 36, d - 20, PenglaiUiPalette.TEXT_SECONDARY);
        } else {
            int maxOffset = Math.max(0, filteredLearnedArts.size() - LIST_VISIBLE_ROWS);
            artScrollOffset = Math.max(0, Math.min(maxOffset, artScrollOffset));
            int listW = maxOffset > 0 ? d - 18 : d - 8;
            for (int row = 0; row < LIST_VISIBLE_ROWS; row++) {
                int idx = artScrollOffset + row;
                if (idx >= filteredLearnedArts.size()) {
                    break;
                }
                ResourceLocation id = filteredLearnedArts.get(idx);
                int ry = detY + LIST_TOP_OFFSET + row * LIST_ROW_H;
                boolean hov = hit(mouseX, mouseY, detX + 4, ry, listW, LIST_ROW_H - 1);
                if (hov) {
                    g.fill(detX + 4, ry, detX + 4 + listW, ry + LIST_ROW_H - 1,
                            PenglaiUiPalette.withAlpha(PenglaiUiPalette.JADE_LIGHT, 0.55F));
                }
                PenglaiUiRenderer.drawArtIcon(g, this.font, id, detX + 6, ry + 1, 16, 1.0F);

                Optional<AbstractPenglaiArt> artOpt = PenglaiArtRegistry.get(id);
                String name = artOpt.map(a -> a.displayName().getString()).orElse(id.getPath());
                int equippedSlot = findEquippedSlot(data, id);
                String tag = equippedSlot >= 0
                        ? Component.translatable("gui.penglai.arts.equipped_badge", equippedSlot + 1).getString()
                        : artOpt.map(a -> formatTierAndCd(a)).orElse("");
                int tagW = tag.isEmpty() ? 0 : this.font.width(tag);
                int tagColor = equippedSlot >= 0 ? PenglaiUiPalette.CINNABAR : PenglaiUiPalette.TEXT_SECONDARY;
                if (!tag.isEmpty()) {
                    g.drawString(this.font, tag, detX + 4 + listW - tagW - 4, ry + 5, tagColor, false);
                }
                drawClampedLine(g, name, detX + 26, ry + 5, Math.max(20, listW - tagW - 32), PenglaiUiPalette.TEXT_PRIMARY);

                if (hov) {
                    pendingTooltip = getArtTooltip(id, artOpt);
                }
            }
            if (maxOffset > 0) {
                renderScrollbar(g, detX + d - SCROLL_TRACK_X_OFF, detY, artScrollOffset, maxOffset,
                        filteredLearnedArts.size(), mouseX, mouseY);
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

        int rulerX = railX + 6;
        int rulerY = railY + 15;
        int rulerW = d - 12;
        g.drawString(this.font, Component.translatable("gui.penglai.alchemy.rate_title").getString(),
                rulerX, railY + 3, PenglaiUiPalette.TEXT_PRIMARY, false);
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
        g.drawString(this.font, rateStr, rulerX + rulerW - this.font.width(rateStr), railY + 3, PenglaiUiPalette.CINNABAR, false);

        g.fill(rulerX, rulerY, rulerX + rulerW, rulerY + 6, PenglaiUiPalette.OUTLINE);
        g.fill(rulerX + 1, rulerY + 1, rulerX + rulerW - 1, rulerY + 5, PenglaiUiPalette.SILK);
        for (int pct = 0; pct <= 100; pct += 5) {
            int tx = rulerX + (int) Math.round(pct * (rulerW - 1) / 100.0);
            int th = (pct % 20 == 0) ? 4 : 2;
            g.fill(tx, rulerY + 6, tx + 1, rulerY + 6 + th,
                    pct % 20 == 0 ? PenglaiUiPalette.RULE_DARK : PenglaiUiPalette.RULE_LIGHT);
        }
        int x80 = rulerX + (int) Math.round(80 * (rulerW - 1) / 100.0);
        int x99 = rulerX + (int) Math.round(99 * (rulerW - 1) / 100.0);
        g.drawString(this.font, "80%", x80 - 9, rulerY + 11,
                PenglaiUiPalette.realmInkColor(CultivationMajorRealm.HUALONG), false);
        g.drawString(this.font, "99%", x99 - 14, rulerY + 11,
                PenglaiUiPalette.realmInkColor(CultivationMajorRealm.XIANTAI), false);

        int needleX = rulerX + (int) Math.round(rate * (rulerW - 1) / 100.0);
        g.fill(needleX, rulerY - 2, needleX + 1, rulerY + 8, PenglaiUiPalette.CINNABAR);

        String breakdown = Component.translatable("gui.penglai.alchemy.rate_breakdown",
                baseRate, formBonus, pillBonus, pityBonus).getString();
        drawClampedLine(g, breakdown, rulerX, railY + 35, rulerW,
                (formBonus > 0 || pillBonus > 0 || pityBonus > 0) ? PenglaiUiPalette.JADE_INK : PenglaiUiPalette.TEXT_SECONDARY);

        String codexStr = Component.translatable(data.alchemyCodexLearned()
                ? "gui.penglai.alchemy.codex_yes" : "gui.penglai.alchemy.codex_no").getString();
        int codexW = this.font.width(codexStr);
        g.drawString(this.font, codexStr, rulerX + rulerW - codexW, railY + 48,
                data.alchemyCodexLearned() ? PenglaiUiPalette.JADE_INK : PenglaiUiPalette.CINNABAR, false);
        int dotCol = data.passivelyAbsorbing() ? PenglaiUiPalette.JADE_INK : PenglaiUiPalette.RULE_DARK;
        g.fill(rulerX, railY + 50, rulerX + 4, railY + 54, dotCol);
        String envStr = Component.translatable("zone.penglai." + data.ringZoneKey()).getString()
                + " · " + (int) Math.round(data.spiritDensity() * 100.0) + "%";
        drawClampedLine(g, envStr, rulerX + 7, railY + 48, Math.max(40, rulerW - codexW - 14),
                PenglaiUiPalette.TEXT_SECONDARY);

        int detX = sx;
        int detY = sy + DETAIL_Y;
        ensureLocaleCaches();
        ensureRecipeCatalog();
        ensurePillCatLayout(detX, d);
        renderPillCatBar(g, detX, detY, d, filteredRecipes.size(), mouseX, mouseY);

        if (filteredRecipes.isEmpty()) {
            drawClampedLine(g, Component.translatableWithFallback("gui.penglai.alchemy.catalog_empty",
                            "当前分类暂无丹方").getString(),
                    detX + 10, detY + 36, d - 20, PenglaiUiPalette.TEXT_SECONDARY);
        } else {
            int maxOffset = Math.max(0, filteredRecipes.size() - LIST_VISIBLE_ROWS);
            recipeScrollOffset = Math.max(0, Math.min(maxOffset, recipeScrollOffset));
            int listW = maxOffset > 0 ? d - 18 : d - 8;
            for (int row = 0; row < LIST_VISIBLE_ROWS; row++) {
                int idx = recipeScrollOffset + row;
                if (idx >= filteredRecipes.size()) {
                    break;
                }
                RecipeEntry entry = filteredRecipes.get(idx);
                int ry = detY + LIST_TOP_OFFSET + row * LIST_ROW_H;
                boolean hov = hit(mouseX, mouseY, detX + 4, ry, listW, LIST_ROW_H - 1);
                if (hov) {
                    g.fill(detX + 4, ry, detX + 4 + listW, ry + LIST_ROW_H - 1,
                            PenglaiUiPalette.withAlpha(PenglaiUiPalette.JADE_LIGHT, 0.55F));
                }
                g.renderItem(entry.outputStack, detX + 6, ry + 1);

                String badge = entry.categoryLabel;
                int badgeW = this.font.width(badge);
                g.drawString(this.font, badge, detX + 4 + listW - badgeW - 3, ry + 1,
                        PenglaiUiPalette.JADE_INK, false);
                drawClampedLine(g, entry.displayName, detX + 25, ry + 1,
                        Math.max(30, listW - badgeW - 30), PenglaiUiPalette.TEXT_PRIMARY);

                drawScaledClampedLine(g, entry.shortIngredients, detX + 25, ry + 10,
                        Math.max(30, listW - 28), 0.78F, PenglaiUiPalette.TEXT_SECONDARY);

                if (hov) {
                    pendingTooltip = entry.tooltipLines;
                }
            }
            if (maxOffset > 0) {
                renderScrollbar(g, detX + d - SCROLL_TRACK_X_OFF, detY, recipeScrollOffset, maxOffset,
                        filteredRecipes.size(), mouseX, mouseY);
            }
        }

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
            if (button == 0) {
                int detY = sy + DETAIL_Y;
                ensureLocaleCaches();
                ensureArtFilterLayout(sx, d);
                for (int i = 0; i < ART_FILTERS.length; i++) {
                    if (hit(mouseX, mouseY, artFilterX[i], detY + 2, artFilterW[i], FILTER_BAR_H - 1)) {
                        if (artFilter != ART_FILTERS[i]) {
                            artFilter = ART_FILTERS[i];
                            artScrollOffset = 0;
                        }
                        return true;
                    }
                }
                ensureFilteredArts(data.learnedArts());
                if (!filteredLearnedArts.isEmpty()) {
                    int maxOffset = Math.max(0, filteredLearnedArts.size() - LIST_VISIBLE_ROWS);
                    artScrollOffset = Math.max(0, Math.min(maxOffset, artScrollOffset));
                    if (maxOffset > 0 && handleScrollbarClick(mouseX, mouseY, sx + d - SCROLL_TRACK_X_OFF, detY, maxOffset, true)) {
                        return true;
                    }
                    int listW = maxOffset > 0 ? d - 18 : d - 8;
                    for (int row = 0; row < LIST_VISIBLE_ROWS; row++) {
                        int idx = artScrollOffset + row;
                        if (idx >= filteredLearnedArts.size()) {
                            break;
                        }
                        if (hit(mouseX, mouseY, sx + 4, detY + LIST_TOP_OFFSET + row * LIST_ROW_H, listW, LIST_ROW_H - 1)) {
                            PenglaiNetwork.sendToServer(new PenglaiNetwork.EquipArtPayload(selectedArtSlot, filteredLearnedArts.get(idx)));
                            return true;
                        }
                    }
                }
            }
        } else if (activeTab == Tab.ALCHEMY) {
            int detY = sy + DETAIL_Y;
            if (button == 0) {
                ensureLocaleCaches();
                ensurePillCatLayout(sx, d);
                for (int i = 0; i < PILL_CATEGORIES.length; i++) {
                    if (hit(mouseX, mouseY, pillCatX[i], detY + 2, pillCatW[i], FILTER_BAR_H - 1)) {
                        if (pillCategory != PILL_CATEGORIES[i]) {
                            pillCategory = PILL_CATEGORIES[i];
                            recipeScrollOffset = 0;
                        }
                        return true;
                    }
                }
                ensureRecipeCatalog();
                int maxOffset = Math.max(0, filteredRecipes.size() - LIST_VISIBLE_ROWS);
                if (maxOffset > 0 && handleScrollbarClick(mouseX, mouseY, sx + d - SCROLL_TRACK_X_OFF, detY, maxOffset, false)) {
                    return true;
                }
            }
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
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            int detY = contentY + DETAIL_Y;
            if (draggingArtScroll && activeTab == Tab.ARTS) {
                int maxOffset = Math.max(0, filteredLearnedArts.size() - LIST_VISIBLE_ROWS);
                artScrollOffset = scrollOffsetFromMouseY(mouseY, detY, maxOffset);
                return true;
            }
            if (draggingRecipeScroll && activeTab == Tab.ALCHEMY) {
                int maxOffset = Math.max(0, filteredRecipes.size() - LIST_VISIBLE_ROWS);
                recipeScrollOffset = scrollOffsetFromMouseY(mouseY, detY, maxOffset);
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            draggingArtScroll = false;
            draggingRecipeScroll = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0.0 && hit(mouseX, mouseY, contentX, contentY + DETAIL_Y, contentW, DETAIL_H)) {
            int step = hasShiftDown() ? LIST_VISIBLE_ROWS : 1;
            int delta = scrollY > 0.0 ? -step : step;
            if (activeTab == Tab.ARTS) {
                ensureFilteredArts(PenglaiClientState.snapshot().learnedArts());
                int maxOffset = Math.max(0, filteredLearnedArts.size() - LIST_VISIBLE_ROWS);
                if (maxOffset > 0) {
                    artScrollOffset = Math.max(0, Math.min(maxOffset, artScrollOffset + delta));
                    return true;
                }
            } else if (activeTab == Tab.ALCHEMY) {
                ensureRecipeCatalog();
                int maxOffset = Math.max(0, filteredRecipes.size() - LIST_VISIBLE_ROWS);
                if (maxOffset > 0) {
                    recipeScrollOffset = Math.max(0, Math.min(maxOffset, recipeScrollOffset + delta));
                    return true;
                }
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

    private void ensureLocaleCaches() {
        Minecraft mc = Minecraft.getInstance();
        String lang = (mc != null && mc.getLanguageManager() != null)
                ? mc.getLanguageManager().getSelected()
                : "";
        if (!lang.equals(cachedLangCode)) {
            cachedLangCode = lang;
            cachedArtFilterW = -1;
            cachedPillCatW = -1;
            cachedRecipeSourceSize = -1;
            cachedArtFilter = null;
            artTooltipCache.clear();
            lastTipArtId = null;
            lastTipSlot = -1;
        }
    }

    private void ensureFilteredArts(Set<ResourceLocation> learned) {
        if (cachedArtFilter == artFilter && cachedLearnedSnapshot.equals(learned)) {
            return;
        }
        cachedLearnedSnapshot = learned.isEmpty() ? Set.of() : Set.copyOf(learned);
        cachedArtFilter = artFilter;
        filteredLearnedArts.clear();
        for (ResourceLocation id : cachedLearnedSnapshot) {
            if (artFilter == ArtFilter.ALL) {
                filteredLearnedArts.add(id);
                continue;
            }
            Optional<AbstractPenglaiArt> artOpt = PenglaiArtRegistry.get(id);
            if (artOpt.isPresent() && artFilter.matches(artOpt.get().tier())) {
                filteredLearnedArts.add(id);
            }
        }
        int maxOffset = Math.max(0, filteredLearnedArts.size() - LIST_VISIBLE_ROWS);
        if (artScrollOffset > maxOffset) {
            artScrollOffset = maxOffset;
        }
    }

    private void ensureRecipeCatalog() {
        List<AlchemyRecipe> all = AlchemyRecipeRegistry.allRecipes();
        Minecraft mc = Minecraft.getInstance();
        boolean hasPlayer = mc != null && mc.player != null;
        if (cachedRecipeSourceSize != all.size() || (hasPlayer && !cachedRecipeWithPlayer)) {
            cachedRecipeSourceSize = all.size();
            cachedRecipeWithPlayer = hasPlayer;
            cachedRecipeEntries.clear();
            cachedPillCategory = null;
            Item.TooltipContext tipCtx = (mc != null && mc.level != null)
                    ? Item.TooltipContext.of(mc.level)
                    : Item.TooltipContext.EMPTY;

            for (AlchemyRecipe recipe : all) {
                ItemStack stack = recipe.createOutput(1);
                Item item = stack.getItem();
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
                String path = itemId != null ? itemId.getPath() : recipe.id();
                PillCategory cat = PILL_CATEGORY_MAP.getOrDefault(path, PillCategory.MISC);
                String catLabel = Component.translatableWithFallback(cat.labelKey, cat.fallback).getString();
                String name = stack.getHoverName().getString();

                StringBuilder shortIng = new StringBuilder();
                List<Component> tip = new ArrayList<>();
                tip.add(stack.getHoverName().copy().withStyle(stack.getRarity().getStyleModifier()));

                if (mc != null && mc.player != null) {
                    List<Component> rawLines = stack.getTooltipLines(tipCtx, mc.player, TooltipFlag.NORMAL);
                    for (int i = 1; i < rawLines.size(); i++) {
                        Component line = rawLines.get(i);
                        if (!line.getString().isBlank()) {
                            tip.add(line.copy());
                        }
                    }
                }
                tip.add(Component.translatableWithFallback("gui.penglai.alchemy.recipe_meta",
                                "%s · 成丹修为 +%s", catLabel, recipe.successExpBonus())
                        .withStyle(ChatFormatting.AQUA));
                tip.add(Component.translatableWithFallback("gui.penglai.alchemy.recipe_reagents", "炼制材料：")
                        .withStyle(ChatFormatting.DARK_GRAY));

                List<AlchemyRecipe.IngredientSlot> slots = recipe.ingredients();
                for (int i = 0; i < slots.size(); i++) {
                    AlchemyRecipe.IngredientSlot slot = slots.get(i);
                    String label = resolveIngredientLabel(slot.label());
                    if (i > 0) {
                        shortIng.append(" · ");
                    }
                    shortIng.append(label).append('×').append(slot.count());
                    Component line = slot.rarePrimary()
                            ? Component.literal("• " + label + " ×" + slot.count() + " ")
                                    .withStyle(ChatFormatting.GRAY)
                                    .append(Component.translatableWithFallback("gui.penglai.alchemy.rare_refund", "（主药保底）")
                                            .withStyle(ChatFormatting.GOLD))
                            : Component.literal("• " + label + " ×" + slot.count())
                                    .withStyle(ChatFormatting.GRAY);
                    tip.add(line);
                }

                cachedRecipeEntries.add(new RecipeEntry(
                        stack, name, cat, catLabel, recipe.successExpBonus(), shortIng.toString(), tip
                ));
            }
        }
        if (cachedPillCategory != pillCategory) {
            cachedPillCategory = pillCategory;
            filteredRecipes.clear();
            for (RecipeEntry entry : cachedRecipeEntries) {
                if (pillCategory == PillCategory.ALL || entry.category == pillCategory) {
                    filteredRecipes.add(entry);
                }
            }
            int maxOffset = Math.max(0, filteredRecipes.size() - LIST_VISIBLE_ROWS);
            if (recipeScrollOffset > maxOffset) {
                recipeScrollOffset = maxOffset;
            }
        }
    }

    private void ensureArtFilterLayout(int detX, int d) {
        if (cachedArtFilterW == d) {
            // 仅同步横坐标偏移（窗口居中或尺寸微调时）
            int cursor = detX + 6;
            for (int i = 0; i < ART_FILTERS.length; i++) {
                artFilterX[i] = cursor;
                cursor += artFilterW[i] + 3;
            }
            return;
        }
        cachedArtFilterW = d;
        int cursor = detX + 6;
        for (int i = 0; i < ART_FILTERS.length; i++) {
            String label = Component.translatableWithFallback(ART_FILTERS[i].labelKey, ART_FILTERS[i].fallback).getString();
            artFilterLabels[i] = label;
            artFilterW[i] = this.font.width(label) + 8;
            artFilterX[i] = cursor;
            cursor += artFilterW[i] + 3;
        }
    }

    private void ensurePillCatLayout(int detX, int d) {
        if (cachedPillCatW == d) {
            int cursor = detX + 6;
            for (int i = 0; i < PILL_CATEGORIES.length; i++) {
                pillCatX[i] = cursor;
                cursor += pillCatW[i] + 2;
            }
            return;
        }
        cachedPillCatW = d;
        int cursor = detX + 6;
        for (int i = 0; i < PILL_CATEGORIES.length; i++) {
            String label = Component.translatableWithFallback(PILL_CATEGORIES[i].labelKey, PILL_CATEGORIES[i].fallback).getString();
            pillCatLabels[i] = label;
            pillCatW[i] = this.font.width(label) + 6;
            pillCatX[i] = cursor;
            cursor += pillCatW[i] + 2;
        }
    }

    private void renderArtFilterBar(GuiGraphics g, int detX, int detY, int d, int totalCount, int shownCount, int mouseX, int mouseY) {
        int barY = detY + 2;
        for (int i = 0; i < ART_FILTERS.length; i++) {
            int fx = artFilterX[i];
            int fw = artFilterW[i];
            boolean selected = artFilter == ART_FILTERS[i];
            boolean hov = !selected && hit(mouseX, mouseY, fx, barY, fw, FILTER_BAR_H - 1);
            if (selected) {
                g.fill(fx, barY, fx + fw, barY + 12, PenglaiUiPalette.withAlpha(PenglaiUiPalette.JADE_LIGHT, 0.55F));
                g.fill(fx + 2, barY + 12, fx + fw - 2, barY + 13, PenglaiUiPalette.CINNABAR);
            } else if (hov) {
                g.fill(fx, barY, fx + fw, barY + 12, PenglaiUiPalette.withAlpha(PenglaiUiPalette.SILK, 0.55F));
            }
            int col = selected ? PenglaiUiPalette.CINNABAR
                    : (hov ? PenglaiUiPalette.TEXT_PRIMARY : PenglaiUiPalette.TEXT_SECONDARY);
            g.drawString(this.font, artFilterLabels[i], fx + 4, barY + 2, col, false);
        }
        String countStr = artFilter == ArtFilter.ALL ? Integer.toString(totalCount) : (shownCount + "/" + totalCount);
        g.drawString(this.font, countStr, detX + d - this.font.width(countStr) - 6, barY + 2,
                PenglaiUiPalette.TEXT_SECONDARY, false);
        g.fill(detX + 4, detY + FILTER_BAR_H + 1, detX + d - 4, detY + FILTER_BAR_H + 2, PenglaiUiPalette.RULE_LIGHT);
    }

    private void renderPillCatBar(GuiGraphics g, int detX, int detY, int d, int shownCount, int mouseX, int mouseY) {
        int barY = detY + 2;
        for (int i = 0; i < PILL_CATEGORIES.length; i++) {
            int fx = pillCatX[i];
            int fw = pillCatW[i];
            boolean selected = pillCategory == PILL_CATEGORIES[i];
            boolean hov = !selected && hit(mouseX, mouseY, fx, barY, fw, FILTER_BAR_H - 1);
            if (selected) {
                g.fill(fx, barY, fx + fw, barY + 12, PenglaiUiPalette.withAlpha(PenglaiUiPalette.JADE_LIGHT, 0.55F));
                g.fill(fx + 2, barY + 12, fx + fw - 2, barY + 13, PenglaiUiPalette.CINNABAR);
            } else if (hov) {
                g.fill(fx, barY, fx + fw, barY + 12, PenglaiUiPalette.withAlpha(PenglaiUiPalette.SILK, 0.55F));
            }
            int col = selected ? PenglaiUiPalette.CINNABAR
                    : (hov ? PenglaiUiPalette.TEXT_PRIMARY : PenglaiUiPalette.TEXT_SECONDARY);
            g.drawString(this.font, pillCatLabels[i], fx + 3, barY + 2, col, false);
        }
        String countStr = Integer.toString(shownCount);
        g.drawString(this.font, countStr, detX + d - this.font.width(countStr) - 6, barY + 2,
                PenglaiUiPalette.TEXT_SECONDARY, false);
        g.fill(detX + 4, detY + FILTER_BAR_H + 1, detX + d - 4, detY + FILTER_BAR_H + 2, PenglaiUiPalette.RULE_LIGHT);
    }

    private void renderScrollbar(GuiGraphics g, int trackX, int detY, int offset, int maxOffset, int totalItems, int mouseX, int mouseY) {
        int upY = detY + LIST_TOP_OFFSET;
        int downY = detY + DETAIL_H - 9;
        int trackTop = detY + SCROLL_TRACK_TOP_OFF;
        int trackBottom = detY + DETAIL_H - SCROLL_TRACK_BOTTOM_PAD;
        int trackH = Math.max(10, trackBottom - trackTop);

        g.fill(trackX + 1, upY + 2, trackX + 3, upY + 3, offset > 0 ? PenglaiUiPalette.TEXT_PRIMARY : PenglaiUiPalette.RULE_LIGHT);
        g.fill(trackX, upY + 3, trackX + 4, upY + 4, offset > 0 ? PenglaiUiPalette.TEXT_PRIMARY : PenglaiUiPalette.RULE_LIGHT);

        g.fill(trackX, trackTop, trackX + SCROLL_TRACK_W, trackBottom,
                PenglaiUiPalette.withAlpha(PenglaiUiPalette.SILK_SHADE, 0.7F));
        int thumbH = Math.max(8, (trackH * LIST_VISIBLE_ROWS) / Math.max(1, totalItems));
        int travel = Math.max(0, trackH - thumbH);
        int thumbY = trackTop + (maxOffset > 0 ? (travel * offset) / maxOffset : 0);
        boolean hov = hit(mouseX, mouseY, trackX - 2, trackTop, SCROLL_TRACK_W + 4, trackH);
        g.fill(trackX, thumbY, trackX + SCROLL_TRACK_W, thumbY + thumbH,
                hov ? PenglaiUiPalette.CINNABAR : PenglaiUiPalette.JADE_SHADE);

        g.fill(trackX, downY, trackX + 4, downY + 1, offset < maxOffset ? PenglaiUiPalette.TEXT_PRIMARY : PenglaiUiPalette.RULE_LIGHT);
        g.fill(trackX + 1, downY + 1, trackX + 3, downY + 2, offset < maxOffset ? PenglaiUiPalette.TEXT_PRIMARY : PenglaiUiPalette.RULE_LIGHT);
    }

    private boolean handleScrollbarClick(double mouseX, double mouseY, int trackX, int detY, int maxOffset, boolean isArt) {
        if (mouseX < trackX - 3 || mouseX > trackX + SCROLL_TRACK_W + 3) {
            return false;
        }
        int upBottom = detY + SCROLL_TRACK_TOP_OFF;
        int downTop = detY + DETAIL_H - SCROLL_TRACK_BOTTOM_PAD;
        if (mouseY >= detY + LIST_TOP_OFFSET - 1 && mouseY < upBottom) {
            if (isArt) {
                artScrollOffset = Math.max(0, artScrollOffset - 1);
            } else {
                recipeScrollOffset = Math.max(0, recipeScrollOffset - 1);
            }
            return true;
        }
        if (mouseY > downTop && mouseY <= detY + DETAIL_H) {
            if (isArt) {
                artScrollOffset = Math.min(maxOffset, artScrollOffset + 1);
            } else {
                recipeScrollOffset = Math.min(maxOffset, recipeScrollOffset + 1);
            }
            return true;
        }
        if (mouseY >= upBottom && mouseY <= downTop) {
            int mapped = scrollOffsetFromMouseY(mouseY, detY, maxOffset);
            if (isArt) {
                artScrollOffset = mapped;
                draggingArtScroll = true;
            } else {
                recipeScrollOffset = mapped;
                draggingRecipeScroll = true;
            }
            return true;
        }
        return false;
    }

    private static int scrollOffsetFromMouseY(double mouseY, int detY, int maxOffset) {
        int trackTop = detY + SCROLL_TRACK_TOP_OFF;
        int trackH = Math.max(1, (detY + DETAIL_H - SCROLL_TRACK_BOTTOM_PAD) - trackTop);
        float ratio = PenglaiUiPalette.clamp01((float) (mouseY - trackTop) / (float) trackH);
        return Math.max(0, Math.min(maxOffset, Math.round(ratio * maxOffset)));
    }

    private List<Component> getArtTooltip(ResourceLocation id, Optional<AbstractPenglaiArt> artOpt) {
        if (id.equals(lastTipArtId) && lastTipSlot == selectedArtSlot) {
            return lastTipLines;
        }
        List<Component> base = artTooltipCache.computeIfAbsent(id, key -> {
            List<Component> list = new ArrayList<>();
            if (artOpt.isPresent()) {
                AbstractPenglaiArt art = artOpt.get();
                list.add(art.displayName().copy().withStyle(ChatFormatting.GOLD));
                list.add(Component.literal(formatTierAndCdLong(art)).withStyle(ChatFormatting.AQUA));
                list.add(Component.translatable(art.descTranslationKey()).withStyle(ChatFormatting.GRAY));
            } else {
                list.add(Component.literal(key.toString()).withStyle(ChatFormatting.GRAY));
            }
            return list;
        });
        List<Component> out;
        if (artOpt.isEmpty()) {
            out = base;
        } else {
            out = new ArrayList<>(base.size() + 1);
            out.addAll(base);
            out.add(Component.translatable("gui.penglai.arts.click_to_equip", selectedArtSlot + 1)
                    .withStyle(ChatFormatting.GREEN));
        }
        lastTipArtId = id;
        lastTipSlot = selectedArtSlot;
        lastTipLines = out;
        return out;
    }

    private static String formatTierAndCd(AbstractPenglaiArt art) {
        String tier = Component.translatable(art.tier().translationKey()).getString();
        int sep = tier.indexOf('·');
        String shortTier = sep > 0 ? tier.substring(0, sep).trim() : tier;
        return shortTier + " " + formatCdSeconds(art.cooldownTicks());
    }

    private static String formatTierAndCdLong(AbstractPenglaiArt art) {
        return Component.translatable(art.tier().translationKey()).getString()
                + " · CD " + formatCdSeconds(art.cooldownTicks());
    }

    private static String formatCdSeconds(int ticks) {
        if (ticks % 20 == 0) {
            return (ticks / 20) + "s";
        }
        return String.format("%.1fs", ticks / 20.0F);
    }

    private static String resolveIngredientLabel(String labelKey) {
        return switch (labelKey) {
            case "tag.penglai.immortal_or_incomplete_saint" ->
                    Component.translatableWithFallback(labelKey, "仙药/残圣药").getString();
            case "tag.penglai.complete_immortal" ->
                    Component.translatableWithFallback(labelKey, "完整仙药").getString();
            case "tag.penglai.incomplete_immortal" ->
                    Component.translatableWithFallback(labelKey, "残损仙药").getString();
            case "tag.penglai.any_immortal" ->
                    Component.translatableWithFallback(labelKey, "任意仙药").getString();
            case "tag.penglai.any_spirit_herb" ->
                    Component.translatableWithFallback(labelKey, "任意灵药").getString();
            default -> Component.translatable(labelKey).getString();
        };
    }

    private void drawScaledClampedLine(GuiGraphics g, String text, int x, int y, int maxW, float scale, int color) {
        int scaledMaxW = Math.max(10, Math.floorDiv((int) (maxW / scale), 1));
        String out = this.font.width(text) > scaledMaxW ? this.font.plainSubstrByWidth(text, scaledMaxW) : text;
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(this.font, out, 0, 0, color, false);
        g.pose().popPose();
    }

    private static Map<String, PillCategory> buildPillCategoryMap() {
        Map<String, PillCategory> map = new HashMap<>(48);
        // 破境培元类（6）
        map.put("minor_poe_pill", PillCategory.BREAKTHROUGH);
        map.put("major_poe_pill", PillCategory.BREAKTHROUGH);
        map.put("supreme_poe_pill", PillCategory.BREAKTHROUGH);
        map.put("juling_peiyuan_pill", PillCategory.BREAKTHROUGH);
        map.put("yunling_qi_pill", PillCategory.BREAKTHROUGH);
        map.put("jiuzhuan_jindan_pill", PillCategory.BREAKTHROUGH);
        // 疗伤续命类（6）
        map.put("rejuvenation_jade_pill", PillCategory.HEALING);
        map.put("guiyuan_dahuan_pill", PillCategory.HEALING);
        map.put("qinglu_zhixue_pill", PillCategory.HEALING);
        map.put("shengji_xuemai_pill", PillCategory.HEALING);
        map.put("baisui_changsheng_pill", PillCategory.HEALING);
        map.put("niepan_zaohua_pill", PillCategory.HEALING);
        // 攻伐战意类（6）
        map.put("longxiang_duanti_pill", PillCategory.COMBAT);
        map.put("gengjin_fengmang_pill", PillCategory.COMBAT);
        map.put("chiyan_fensui_pill", PillCategory.COMBAT);
        map.put("xuanbing_ningsha_pill", PillCategory.COMBAT);
        map.put("kuangzhan_xuelong_pill", PillCategory.COMBAT);
        map.put("pojun_zhanxian_pill", PillCategory.COMBAT);
        // 护道抗劫类（6）
        map.put("hujie_zixiao_pill", PillCategory.DEFENSE);
        map.put("xuanwu_hudun_pill", PillCategory.DEFENSE);
        map.put("bidu_qinglian_pill", PillCategory.DEFENSE);
        map.put("bingxin_bihuo_pill", PillCategory.DEFENSE);
        map.put("jingang_bumie_pill", PillCategory.DEFENSE);
        map.put("taiyi_dujie_pill", PillCategory.DEFENSE);
        // 灵识身法类（6）
        map.put("ningshen_qingxin_pill", PillCategory.SENSE);
        map.put("yufeng_qingling_pill", PillCategory.SENSE);
        map.put("guiying_huanbu_pill", PillCategory.SENSE);
        map.put("mingmu_dongcha_pill", PillCategory.SENSE);
        map.put("suishui_liuyun_pill", PillCategory.SENSE);
        map.put("lingtai_wudao_pill", PillCategory.SENSE);
        // 奇效药田类（6）
        map.put("cuisheng_linglu_pill", PillCategory.MISC);
        map.put("fengnian_shuangsui_pill", PillCategory.MISC);
        map.put("lianxi_yinni_pill", PillCategory.MISC);
        map.put("jindan_luhuo_pill", PillCategory.MISC);
        map.put("xunmai_caiyu_pill", PillCategory.MISC);
        map.put("guixu_huicheng_pill", PillCategory.MISC);
        return map;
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
