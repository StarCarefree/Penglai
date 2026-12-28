package cn.star.penglai.client;

import cn.star.penglai.client.ui.PenglaiUiPalette;
import cn.star.penglai.cultivation.BreakthroughStatus;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.ArrayDeque;
import java.util.Deque;

public final class PenglaiClientState {
    private static final int BANNER_TOTAL_TICKS = 42;
    private static final int IDLE_DELAY_TICKS = 100;
    private static final int FADE_TICKS = 12;
    private static final int FLASH_TICKS = 6;

    public record NoticeEntry(PenglaiNetwork.NoticeKind kind, Component title, int ageTicks) {
    }

    private static CultivationData snapshot = new CultivationData();
    private static boolean awaitingBreakthroughReply = false;

    private static float expDisplayFrom = 0.0F;
    private static float expDisplayTarget = 0.0F;
    private static int expEaseTicks = 8;
    private static int lastStageIndex = -1;

    private static final int[] prevCooldowns = new int[CultivationData.ART_SLOTS];
    private static final int[] slotFlashTicks = new int[CultivationData.ART_SLOTS];

    private static int idleTicks = 0;
    private static int lastHurtTime = 0;
    private static long animTicks = 0L;

    private static final Deque<NoticeEntry> noticeQueue = new ArrayDeque<>();
    private static int currentNoticeAge = 0;

    private static int lastBossBarBottomY = 0;

    private PenglaiClientState() {
    }

    public static CultivationData snapshot() {
        return snapshot;
    }

    public static boolean isAwaitingBreakthroughReply() {
        return awaitingBreakthroughReply;
    }

    public static void markBreakthroughSent() {
        awaitingBreakthroughReply = true;
        markInteraction();
    }

    public static void markInteraction() {
        idleTicks = 0;
    }

    public static long animTicks() {
        return animTicks;
    }

    public static int lastBossBarBottomY() {
        return lastBossBarBottomY;
    }

    public static void onSyncCultivation(CultivationData incoming) {
        awaitingBreakthroughReply = false;
        CultivationData next = incoming == null ? new CultivationData() : incoming.copy();

        int newStage = next.stageIndex();
        float newRatio = computeExpRatio(next);
        if (lastStageIndex != newStage) {
            lastStageIndex = newStage;
            expDisplayFrom = newRatio;
            expDisplayTarget = newRatio;
            expEaseTicks = 8;
            idleTicks = 0;
        } else if (Math.abs(newRatio - expDisplayTarget) > 0.0005F) {
            expDisplayFrom = currentExpRatio(0.0F);
            expDisplayTarget = newRatio;
            expEaseTicks = 0;
        }

        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            int localCd = snapshot.slotCooldownTicks(i);
            int nextCd = next.slotCooldownTicks(i);
            // 同一冷却周期内抑制 <=3 tick 的网络抖动正漂移，防止整秒边界数字回跳
            if (localCd > 0 && nextCd > localCd && nextCd - localCd <= 3
                    && next.slotMaxCooldownTicks(i) == snapshot.slotMaxCooldownTicks(i)) {
                next.setSlotCooldown(i, localCd, next.slotMaxCooldownTicks(i));
                nextCd = localCd;
            }
            if (prevCooldowns[i] > 0 && nextCd == 0) {
                slotFlashTicks[i] = FLASH_TICKS;
                idleTicks = 0;
            }
            if (nextCd > prevCooldowns[i]) {
                idleTicks = 0;
            }
            prevCooldowns[i] = nextCd;
        }

        snapshot = next;
    }

    public static void onNotice(PenglaiNetwork.NoticeKind kind, Component title) {
        if (title == null) {
            return;
        }
        if (noticeQueue.size() >= 6) {
            noticeQueue.pollFirst();
        }
        noticeQueue.addLast(new NoticeEntry(kind == null ? PenglaiNetwork.NoticeKind.INFO : kind, title, 0));
        idleTicks = 0;
    }

    public static void onClientTickPost(ClientTickEvent.Post event) {
        animTicks++;

        if (expEaseTicks < 8) {
            expEaseTicks++;
        }
        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            if (slotFlashTicks[i] > 0) {
                slotFlashTicks[i]--;
            }
        }

        if (!noticeQueue.isEmpty()) {
            currentNoticeAge++;
            if (currentNoticeAge >= BANNER_TOTAL_TICKS) {
                noticeQueue.pollFirst();
                currentNoticeAge = 0;
            }
        } else {
            currentNoticeAge = 0;
        }

        Minecraft mc = Minecraft.getInstance();
        ArtTargetHudState.tick(mc);
        // 客户端仅预递减至 1 tick，由服务端权威归零包唯一触发就绪闪光，防低 TPS 假就绪与二次闪光
        if (mc != null && mc.level != null && !mc.isPaused()) {
            for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
                int cur = snapshot.slotCooldownTicks(i);
                if (cur > 1) {
                    snapshot.setSlotCooldown(i, cur - 1, snapshot.slotMaxCooldownTicks(i));
                    prevCooldowns[i] = cur - 1;
                }
            }
        }

        boolean active = false;
        if (mc != null && mc.player != null) {
            int hurt = mc.player.hurtTime;
            if (hurt > lastHurtTime) {
                active = true;
            }
            lastHurtTime = hurt;
        }
        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            if (snapshot.slotCooldownTicks(i) > 0 || slotFlashTicks[i] > 0) {
                active = true;
                break;
            }
        }
        if (snapshot.breakthroughStatus() == BreakthroughStatus.CAN_BREAKTHROUGH) {
            active = true;
        }
        if (active) {
            idleTicks = 0;
        } else if (idleTicks < IDLE_DELAY_TICKS + FADE_TICKS) {
            idleTicks++;
        }
    }

    public static void onRenderGuiPre(RenderGuiEvent.Pre event) {
        lastBossBarBottomY = 0;
    }

    public static void onRenderBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        int bottom = event.getY() + event.getIncrement();
        if (bottom > lastBossBarBottomY) {
            lastBossBarBottomY = bottom;
        }
    }

    public static float currentExpRatio(float partialTick) {
        if (expEaseTicks >= 8) {
            return expDisplayTarget;
        }
        float t = (expEaseTicks + partialTick) / 8.0F;
        return expDisplayFrom + (expDisplayTarget - expDisplayFrom) * PenglaiUiPalette.easeOutCubic(t);
    }

    public static float slotFlashAlpha(int slot) {
        if (slot < 0 || slot >= CultivationData.ART_SLOTS || slotFlashTicks[slot] <= 0) {
            return 0.0F;
        }
        return (float) slotFlashTicks[slot] / (float) FLASH_TICKS;
    }

    public static float plaqueAlpha(float partialTick) {
        return computeIdleFade(0.65F, partialTick);
    }

    public static float rackAlpha(float partialTick) {
        return computeIdleFade(0.45F, partialTick);
    }

    public static NoticeEntry activeNotice() {
        return noticeQueue.peekFirst();
    }

    public static int activeNoticeAge() {
        return currentNoticeAge;
    }

    public static float computeBannerAlpha(int age) {
        if (age < 4) {
            return PenglaiUiPalette.clamp01((age + 1) / 4.0F);
        }
        if (age < 36) {
            return 1.0F;
        }
        return PenglaiUiPalette.clamp01(1.0F - (age - 36) / 6.0F);
    }

    public static int computeBannerFloatOffsetY(int age) {
        if (age < 36) {
            return 0;
        }
        float t = PenglaiUiPalette.clamp01((age - 36) / 6.0F);
        return -Math.round(3.0F * t);
    }

    public static void clearForDisconnect() {
        snapshot = new CultivationData();
        awaitingBreakthroughReply = false;
        expDisplayFrom = 0.0F;
        expDisplayTarget = 0.0F;
        expEaseTicks = 8;
        noticeQueue.clear();
        currentNoticeAge = 0;
        lastStageIndex = -1;
        idleTicks = 0;
        lastHurtTime = 0;
        animTicks = 0L;
        lastBossBarBottomY = 0;
        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            prevCooldowns[i] = 0;
            slotFlashTicks[i] = 0;
        }
        ArtTargetHudState.clear();
    }

    private static float computeIdleFade(float minAlpha, float partialTick) {
        float cur = idleTicks + partialTick;
        if (cur <= IDLE_DELAY_TICKS) {
            return 1.0F;
        }
        float t = PenglaiUiPalette.clamp01((cur - IDLE_DELAY_TICKS) / (float) FADE_TICKS);
        return 1.0F + (minAlpha - 1.0F) * t;
    }

    private static float computeExpRatio(CultivationData data) {
        if (data.stage().isMaxStage()) {
            return 1.0F;
        }
        int req = data.stage().requiredExp();
        if (req <= 0) {
            return 1.0F;
        }
        return PenglaiUiPalette.clamp01((float) data.exp() / (float) req);
    }
}
