package cn.star.penglai.client;

import cn.star.penglai.art.ArtDamageHelper;
import cn.star.penglai.art.ArtTargetResolver;
import cn.star.penglai.config.PenglaiConfig;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.equipment.WeaponArtBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class ArtTargetHudState {
    private static final int MAX_NAME_CHARS = 12;

    private static int lockedEntityId = -1;
    private static boolean directRayHit = false;
    private static boolean calmShenliuHint = false;
    private static ArtTargetResolver.TargetCategory category = ArtTargetResolver.TargetCategory.INVALID;
    private static boolean xushenSubjugatable = false;
    private static float lockLerp = 0.0F;
    private static float hpRatio = 0.0F;
    private static int lastHpInt = -1;
    private static int lastMaxHpInt = -1;
    private static String cachedName = "";
    private static String cachedHpText = "";
    private static int tickDivider = 0;

    private ArtTargetHudState() {
    }

    public static boolean isVisible() {
        return lockLerp > 0.02F && lockedEntityId != -1;
    }

    public static boolean directRayHit() {
        return directRayHit;
    }

    public static boolean isCalmShenliuHint() {
        return calmShenliuHint;
    }

    public static ArtTargetResolver.TargetCategory category() {
        return category;
    }

    public static boolean isXushenSubjugatable() {
        return xushenSubjugatable;
    }

    public static float lockLerp() {
        return lockLerp;
    }

    public static float hpRatio() {
        return hpRatio;
    }

    public static String cachedName() {
        return cachedName;
    }

    public static String cachedHpText() {
        return cachedHpText;
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.player == null || mc.level == null
                || mc.options.hideGui || mc.player.isSpectator() || mc.screen != null
                || !PenglaiConfig.enableTargetReticleHud
                || !isReticleUnlocked(mc)) {
            fadeOut();
            return;
        }

        if ((++tickDivider & 1) == 0) {
            ArtTargetResolver.ResolvedTarget resolved = ArtTargetResolver.resolveTargetDetailed(
                    mc.player,
                    ArtTargetResolver.HUD_LOCK_PREVIEW_RANGE,
                    ArtTargetResolver.DEFAULT_CONE_HALF_ANGLE_DEG,
                    null);
            if (resolved != null) {
                LivingEntity target = resolved.entity();
                ArtTargetResolver.TargetCategory cat = ArtTargetResolver.classifyTarget(mc.player, target);
                boolean isCalmWillow = resolved.directRayHit() && ArtTargetResolver.isCalmShenliu(target);
                if (cat == ArtTargetResolver.TargetCategory.PASSIVE_OR_CALM && !isCalmWillow) {
                    fadeOut();
                    return;
                }
                updateFromEntity(target, resolved.directRayHit(), cat, isCalmWillow);
            } else {
                fadeOut();
                return;
            }
        } else if (lockedEntityId != -1) {
            Entity existing = mc.level.getEntity(lockedEntityId);
            if (existing instanceof LivingEntity living && living.isAlive()) {
                refreshHealth(living);
                lockLerp = Math.min(1.0F, lockLerp + 0.28F);
            } else {
                fadeOut();
            }
        } else {
            fadeOut();
        }
    }

    private static boolean isReticleUnlocked(Minecraft mc) {
        CultivationData data = PenglaiClientState.snapshot();
        if (data.stage().unlockedArtSlots() > 0) {
            return true;
        }
        return WeaponArtBridge.hasWeaponArt(mc.player.getMainHandItem())
                || WeaponArtBridge.hasWeaponArt(mc.player.getOffhandItem());
    }

    private static void updateFromEntity(LivingEntity target, boolean direct,
                                         ArtTargetResolver.TargetCategory cat, boolean calmWillow) {
        int id = target.getId();
        if (id != lockedEntityId) {
            lockedEntityId = id;
            String raw = target.getDisplayName().getString();
            cachedName = truncateDisplayName(raw);
            lastHpInt = -1;
            lastMaxHpInt = -1;
        }
        directRayHit = direct;
        category = cat;
        calmShenliuHint = calmWillow;
        refreshHealth(target);
        lockLerp = Math.min(1.0F, lockLerp + 0.28F);
    }

    private static void refreshHealth(LivingEntity target) {
        float hp = Math.max(0.0F, target.getHealth());
        float maxHp = Math.max(1.0F, target.getMaxHealth());
        hpRatio = Math.max(0.0F, Math.min(1.0F, hp / maxHp));
        xushenSubjugatable = ArtDamageHelper.isXiantaiTwoSaint(target) && hp <= maxHp * 0.20F;
        int hpInt = (int) Math.ceil(hp);
        int maxInt = (int) Math.ceil(maxHp);
        if (hpInt != lastHpInt || maxInt != lastMaxHpInt) {
            lastHpInt = hpInt;
            lastMaxHpInt = maxInt;
            cachedHpText = hpInt + "/" + maxInt;
        }
    }

    private static String truncateDisplayName(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        int units = 0;
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            units += ch > 127 ? 2 : 1;
            if (units > MAX_NAME_CHARS * 2) {
                return raw.substring(0, i);
            }
        }
        return raw;
    }

    private static void fadeOut() {
        lockLerp = Math.max(0.0F, lockLerp - 0.25F);
        if (lockLerp <= 0.02F) {
            clearState();
        }
    }

    public static void clear() {
        clearState();
        tickDivider = 0;
    }

    private static void clearState() {
        lockedEntityId = -1;
        directRayHit = false;
        calmShenliuHint = false;
        category = ArtTargetResolver.TargetCategory.INVALID;
        xushenSubjugatable = false;
        lockLerp = 0.0F;
        hpRatio = 0.0F;
        lastHpInt = -1;
        lastMaxHpInt = -1;
        cachedName = "";
        cachedHpText = "";
    }
}
