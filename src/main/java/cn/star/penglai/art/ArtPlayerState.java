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

    private long lastHpSampleGameTime = -1;
    private final float[] hpHistory = new float[HP_HISTORY_SAMPLES];
    private int hpHistoryCursor = 0;
    private boolean hpHistoryFilled = false;

    private final Set<Long> claimedSteles = new HashSet<>();

    // 乱古蓄力期间暂存的武器快照，不序列化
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
