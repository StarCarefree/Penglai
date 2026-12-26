package cn.star.penglai.art;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.HashSet;
import java.util.Set;

public final class ArtPlayerState implements INBTSerializable<CompoundTag> {
    private static final int HP_HISTORY_SAMPLES = 20;

    private int weaponArtCooldownTicks = 0;
    private int douzhanTicks = 0;
    private int phasingTicks = 0;
    private int critWindowTicks = 0;
    private int guardParryTicks = 0;
    private int lotusBladesTicks = 0;
    private int lotusBladeAttackTimer = 0;
    private int jiyiPendingTicks = 0;
    private int luanguPendingTicks = 0;
    private int shieldHp = 0;
    private int shieldExpireTicks = 0;
    private int tribulationWardTicks = 0;
    private int wanxianBuffTicks = 0;

    // V2 扩展瞬态战斗与法则状态
    private int stealthTicks = 0;
    private int trueSightNextHitTicks = 0;
    private int iceHeartTicks = 0;
    private int thunderDrumTicks = 0;
    private int starFeathersTicks = 0;
    private int starFeathersLeft = 0;
    private int starFeatherTimer = 0;
    private int goldenBellBurstHp = 0;
    private int goldenBellTicks = 0;
    private boolean goldenBellReflect = false;
    private int whirlwindTicks = 0;
    private int xuanjiaCounterTicks = 0;
    private boolean xuanjiaCounterTriggered = false;
    private int lotusStrideTicks = 0;
    private int lotusStrideTimer = 0;
    private int thousandPlumeTicks = 0;
    private int thousandPlumeCharges = 0;
    private int bloodLastStandTicks = 0;
    private int karmaGraftTicks = 0;
    private int tijieAvatarTicks = 0;
    private int taixuMirrorTicks = 0;
    private int voidFormTicks = 0;
    private int chronosHasteTicks = 0;
    private int dragonBodyTicks = 0;
    private int qiankunArrayTicks = 0;
    private int xuanwuSanctuaryTicks = 0;
    private int wanmuHealBoostTicks = 0;

    private long lastHpSampleGameTime = -1;
    private final float[] hpHistory = new float[HP_HISTORY_SAMPLES];
    private int hpHistoryCursor = 0;
    private boolean hpHistoryFilled = false;

    private final Set<Long> claimedSteles = new HashSet<>();
    private ItemStack pendingWeaponStack = ItemStack.EMPTY;

    public int weaponArtCooldownTicks() {
        return weaponArtCooldownTicks;
    }

    public void setWeaponArtCooldownTicks(int ticks) {
        this.weaponArtCooldownTicks = Math.max(0, ticks);
    }

    public int douzhanTicks() {
        return douzhanTicks;
    }

    public void setDouzhanTicks(int ticks) {
        this.douzhanTicks = Math.max(0, ticks);
    }

    public int phasingTicks() {
        return phasingTicks;
    }

    public void setPhasingTicks(int ticks) {
        this.phasingTicks = Math.max(0, ticks);
    }

    public int critWindowTicks() {
        return critWindowTicks;
    }

    public void setCritWindowTicks(int ticks) {
        this.critWindowTicks = Math.max(0, ticks);
    }

    public int guardParryTicks() {
        return guardParryTicks;
    }

    public void setGuardParryTicks(int ticks) {
        this.guardParryTicks = Math.max(0, ticks);
    }

    public int lotusBladesTicks() {
        return lotusBladesTicks;
    }

    public void setLotusBladesTicks(int ticks) {
        this.lotusBladesTicks = Math.max(0, ticks);
    }

    public int lotusBladeAttackTimer() {
        return lotusBladeAttackTimer;
    }

    public void setLotusBladeAttackTimer(int ticks) {
        this.lotusBladeAttackTimer = Math.max(0, ticks);
    }

    public int jiyiPendingTicks() {
        return jiyiPendingTicks;
    }

    public void setJiyiPendingTicks(int ticks) {
        this.jiyiPendingTicks = Math.max(0, ticks);
    }

    public int luanguPendingTicks() {
        return luanguPendingTicks;
    }

    public void setLuanguPendingTicks(int ticks) {
        this.luanguPendingTicks = Math.max(0, ticks);
    }

    public ItemStack pendingWeaponStack() {
        return pendingWeaponStack;
    }

    public void setPendingWeaponStack(ItemStack stack) {
        this.pendingWeaponStack = stack == null ? ItemStack.EMPTY : stack.copy();
    }

    public int shieldHp() {
        return shieldExpireTicks > 0 ? shieldHp : 0;
    }

    public void grantShield(int amount, int durationTicks) {
        this.shieldHp = Math.max(this.shieldHp, amount);
        this.shieldExpireTicks = Math.max(this.shieldExpireTicks, durationTicks);
    }

    public float absorbShieldDamage(float incoming) {
        if (shieldExpireTicks <= 0 || shieldHp <= 0 || incoming <= 0.0F) {
            return incoming;
        }
        float absorbed = Math.min(incoming, shieldHp);
        shieldHp = Math.max(0, Math.round(shieldHp - absorbed));
        if (shieldHp == 0) {
            shieldExpireTicks = 0;
        }
        return incoming - absorbed;
    }

    public int tribulationWardTicks() {
        return tribulationWardTicks;
    }

    public void setTribulationWardTicks(int ticks) {
        this.tribulationWardTicks = Math.max(0, ticks);
    }

    public int wanxianBuffTicks() {
        return wanxianBuffTicks;
    }

    public void setWanxianBuffTicks(int ticks) {
        this.wanxianBuffTicks = Math.max(0, ticks);
    }

    public int stealthTicks() {
        return stealthTicks;
    }

    public void setStealthTicks(int ticks) {
        this.stealthTicks = Math.max(0, ticks);
    }

    public int trueSightNextHitTicks() {
        return trueSightNextHitTicks;
    }

    public void setTrueSightNextHitTicks(int ticks) {
        this.trueSightNextHitTicks = Math.max(0, ticks);
    }

    public int iceHeartTicks() {
        return iceHeartTicks;
    }

    public void setIceHeartTicks(int ticks) {
        this.iceHeartTicks = Math.max(0, ticks);
    }

    public int thunderDrumTicks() {
        return thunderDrumTicks;
    }

    public void setThunderDrumTicks(int ticks) {
        this.thunderDrumTicks = Math.max(0, ticks);
    }

    public int starFeathersTicks() {
        return starFeathersTicks;
    }

    public int starFeathersLeft() {
        return starFeathersLeft;
    }

    public void startStarFeathers(int count, int durationTicks) {
        this.starFeathersLeft = Math.max(0, count);
        this.starFeathersTicks = Math.max(0, durationTicks);
        this.starFeatherTimer = 10;
    }

    public boolean tryFireStarFeather() {
        if (starFeathersTicks <= 0 || starFeathersLeft <= 0 || starFeatherTimer > 0) {
            return false;
        }
        starFeathersLeft--;
        starFeatherTimer = 14;
        if (starFeathersLeft == 0) {
            starFeathersTicks = 0;
        }
        return true;
    }

    public int goldenBellTicks() {
        return goldenBellTicks;
    }

    public int goldenBellBurstHp() {
        return goldenBellBurstHp;
    }

    public boolean goldenBellReflect() {
        return goldenBellReflect;
    }

    public void setGoldenBell(int durationTicks, int burstDamage, boolean reflect) {
        this.goldenBellTicks = Math.max(0, durationTicks);
        this.goldenBellBurstHp = burstDamage;
        this.goldenBellReflect = reflect;
    }

    public void clearGoldenBell() {
        this.goldenBellTicks = 0;
        this.goldenBellBurstHp = 0;
        this.goldenBellReflect = false;
    }

    public int whirlwindTicks() {
        return whirlwindTicks;
    }

    public void setWhirlwindTicks(int ticks) {
        this.whirlwindTicks = Math.max(0, ticks);
    }

    public int xuanjiaCounterTicks() {
        return xuanjiaCounterTicks;
    }

    public boolean xuanjiaCounterTriggered() {
        return xuanjiaCounterTriggered;
    }

    public void startXuanjiaCounter(int ticks) {
        this.xuanjiaCounterTicks = Math.max(0, ticks);
        this.xuanjiaCounterTriggered = false;
    }

    public void markXuanjiaTriggered() {
        this.xuanjiaCounterTriggered = true;
        this.xuanjiaCounterTicks = 0;
    }

    public int lotusStrideTicks() {
        return lotusStrideTicks;
    }

    public int lotusStrideTimer() {
        return lotusStrideTimer;
    }

    public void setLotusStrideTicks(int ticks) {
        this.lotusStrideTicks = Math.max(0, ticks);
        this.lotusStrideTimer = 10;
    }

    public void setLotusStrideTimer(int ticks) {
        this.lotusStrideTimer = Math.max(0, ticks);
    }

    public int thousandPlumeTicks() {
        return thousandPlumeTicks;
    }

    public int thousandPlumeCharges() {
        return thousandPlumeTicks > 0 ? thousandPlumeCharges : 0;
    }

    public void setThousandPlume(int durationTicks, int charges) {
        this.thousandPlumeTicks = Math.max(0, durationTicks);
        this.thousandPlumeCharges = Math.max(0, charges);
    }

    public boolean consumeThousandPlumeCharge() {
        if (thousandPlumeTicks <= 0 || thousandPlumeCharges <= 0) {
            return false;
        }
        thousandPlumeCharges--;
        if (thousandPlumeCharges == 0) {
            thousandPlumeTicks = 0;
        }
        return true;
    }

    public int bloodLastStandTicks() {
        return bloodLastStandTicks;
    }

    public void setBloodLastStandTicks(int ticks) {
        this.bloodLastStandTicks = Math.max(0, ticks);
    }

    public int karmaGraftTicks() {
        return karmaGraftTicks;
    }

    public void setKarmaGraftTicks(int ticks) {
        this.karmaGraftTicks = Math.max(0, ticks);
    }

    public int tijieAvatarTicks() {
        return tijieAvatarTicks;
    }

    public void setTijieAvatarTicks(int ticks) {
        this.tijieAvatarTicks = Math.max(0, ticks);
    }

    public int taixuMirrorTicks() {
        return taixuMirrorTicks;
    }

    public void setTaixuMirrorTicks(int ticks) {
        this.taixuMirrorTicks = Math.max(0, ticks);
    }

    public int voidFormTicks() {
        return voidFormTicks;
    }

    public void setVoidFormTicks(int ticks) {
        this.voidFormTicks = Math.max(0, ticks);
    }

    public int chronosHasteTicks() {
        return chronosHasteTicks;
    }

    public void setChronosHasteTicks(int ticks) {
        this.chronosHasteTicks = Math.max(0, ticks);
    }

    public int dragonBodyTicks() {
        return dragonBodyTicks;
    }

    public void setDragonBodyTicks(int ticks) {
        this.dragonBodyTicks = Math.max(0, ticks);
    }

    public int qiankunArrayTicks() {
        return qiankunArrayTicks;
    }

    public void setQiankunArrayTicks(int ticks) {
        this.qiankunArrayTicks = Math.max(0, ticks);
    }

    public int xuanwuSanctuaryTicks() {
        return xuanwuSanctuaryTicks;
    }

    public void setXuanwuSanctuaryTicks(int ticks) {
        this.xuanwuSanctuaryTicks = Math.max(0, ticks);
    }

    public int wanmuHealBoostTicks() {
        return wanmuHealBoostTicks;
    }

    public void setWanmuHealBoostTicks(int ticks) {
        this.wanmuHealBoostTicks = Math.max(0, ticks);
    }

    public void clearTransientCombatState() {
        pendingWeaponStack = ItemStack.EMPTY;
        stealthTicks = 0;
        trueSightNextHitTicks = 0;
        iceHeartTicks = 0;
        thunderDrumTicks = 0;
        starFeathersTicks = 0;
        starFeathersLeft = 0;
        goldenBellTicks = 0;
        goldenBellBurstHp = 0;
        goldenBellReflect = false;
        whirlwindTicks = 0;
        xuanjiaCounterTicks = 0;
        xuanjiaCounterTriggered = false;
        lotusStrideTicks = 0;
        thousandPlumeTicks = 0;
        thousandPlumeCharges = 0;
        bloodLastStandTicks = 0;
        karmaGraftTicks = 0;
        tijieAvatarTicks = 0;
        taixuMirrorTicks = 0;
        voidFormTicks = 0;
        chronosHasteTicks = 0;
        dragonBodyTicks = 0;
        qiankunArrayTicks = 0;
        xuanwuSanctuaryTicks = 0;
        wanmuHealBoostTicks = 0;
    }

    public void tickTimers() {
        if (weaponArtCooldownTicks > 0) weaponArtCooldownTicks--;
        if (douzhanTicks > 0) douzhanTicks--;
        if (phasingTicks > 0) phasingTicks--;
        if (critWindowTicks > 0) critWindowTicks--;
        if (guardParryTicks > 0) guardParryTicks--;
        if (lotusBladesTicks > 0) lotusBladesTicks--;
        if (lotusBladeAttackTimer > 0) lotusBladeAttackTimer--;
        if (jiyiPendingTicks > 0) jiyiPendingTicks--;
        if (luanguPendingTicks > 0) luanguPendingTicks--;
        if (tribulationWardTicks > 0) tribulationWardTicks--;
        if (wanxianBuffTicks > 0) wanxianBuffTicks--;
        if (shieldExpireTicks > 0) {
            shieldExpireTicks--;
            if (shieldExpireTicks == 0) {
                shieldHp = 0;
            }
        }
        if (stealthTicks > 0) stealthTicks--;
        if (trueSightNextHitTicks > 0) trueSightNextHitTicks--;
        if (iceHeartTicks > 0) iceHeartTicks--;
        if (thunderDrumTicks > 0) thunderDrumTicks--;
        if (starFeathersTicks > 0) starFeathersTicks--;
        if (starFeatherTimer > 0) starFeatherTimer--;
        if (goldenBellTicks > 0) {
            goldenBellTicks--;
            if (goldenBellTicks == 0) {
                goldenBellBurstHp = 0;
                goldenBellReflect = false;
            }
        }
        if (whirlwindTicks > 0) whirlwindTicks--;
        if (xuanjiaCounterTicks > 0) xuanjiaCounterTicks--;
        if (lotusStrideTicks > 0) lotusStrideTicks--;
        if (lotusStrideTimer > 0) lotusStrideTimer--;
        if (thousandPlumeTicks > 0) {
            thousandPlumeTicks--;
            if (thousandPlumeTicks == 0) {
                thousandPlumeCharges = 0;
            }
        }
        if (bloodLastStandTicks > 0) bloodLastStandTicks--;
        if (karmaGraftTicks > 0) karmaGraftTicks--;
        if (tijieAvatarTicks > 0) tijieAvatarTicks--;
        if (taixuMirrorTicks > 0) taixuMirrorTicks--;
        if (voidFormTicks > 0) voidFormTicks--;
        if (chronosHasteTicks > 0) chronosHasteTicks--;
        if (dragonBodyTicks > 0) dragonBodyTicks--;
        if (qiankunArrayTicks > 0) qiankunArrayTicks--;
        if (xuanwuSanctuaryTicks > 0) xuanwuSanctuaryTicks--;
        if (wanmuHealBoostTicks > 0) wanmuHealBoostTicks--;
    }

    public void recordHealthSample(long gameTime, float health) {
        if (lastHpSampleGameTime >= 0 && gameTime - lastHpSampleGameTime < 5L) {
            return;
        }
        lastHpSampleGameTime = gameTime;
        hpHistory[hpHistoryCursor] = health;
        hpHistoryCursor = (hpHistoryCursor + 1) % HP_HISTORY_SAMPLES;
        if (hpHistoryCursor == 0) {
            hpHistoryFilled = true;
        }
    }

    public float getPeakHealthLast5Seconds(float currentHealth) {
        float peak = currentHealth;
        int count = hpHistoryFilled ? HP_HISTORY_SAMPLES : hpHistoryCursor;
        for (int i = 0; i < count; i++) {
            peak = Math.max(peak, hpHistory[i]);
        }
        return peak;
    }

    public boolean hasClaimedStele(long posKey) {
        return claimedSteles.contains(posKey);
    }

    public void markSteleClaimed(long posKey) {
        claimedSteles.add(posKey);
    }

    public int claimedSteleCount() {
        return claimedSteles.size();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("WeaponArtCd", weaponArtCooldownTicks);
        tag.putInt("Douzhan", douzhanTicks);
        tag.putInt("Phasing", phasingTicks);
        tag.putInt("CritWin", critWindowTicks);
        tag.putInt("ShieldHp", shieldHp);
        tag.putInt("ShieldTicks", shieldExpireTicks);
        tag.putInt("TribWard", tribulationWardTicks);
        ListTag list = new ListTag();
        for (Long pos : claimedSteles) {
            list.add(LongTag.valueOf(pos));
        }
        tag.put("ClaimedSteles", list);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        weaponArtCooldownTicks = Math.max(0, tag.getInt("WeaponArtCd"));
        douzhanTicks = Math.max(0, tag.getInt("Douzhan"));
        phasingTicks = Math.max(0, tag.getInt("Phasing"));
        critWindowTicks = Math.max(0, tag.getInt("CritWin"));
        shieldHp = Math.max(0, tag.getInt("ShieldHp"));
        shieldExpireTicks = Math.max(0, tag.getInt("ShieldTicks"));
        tribulationWardTicks = Math.max(0, tag.getInt("TribWard"));
        claimedSteles.clear();
        ListTag list = tag.getList("ClaimedSteles", Tag.TAG_LONG);
        for (int i = 0; i < list.size(); i++) {
            claimedSteles.add(((LongTag) list.get(i)).getAsLong());
        }
    }
}
