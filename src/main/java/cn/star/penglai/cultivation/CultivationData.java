package cn.star.penglai.cultivation;

import cn.star.penglai.Penglai;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class CultivationData implements INBTSerializable<CompoundTag> {
    public static final int ART_SLOTS = 3;
    public static final ResourceLocation EMPTY_ID = Penglai.id("empty");

    private int stageIndex = 0;
    private int exp = 0;
    private final ResourceLocation[] equippedArts = {EMPTY_ID, EMPTY_ID, EMPTY_ID};
    private final Set<ResourceLocation> learnedArts = new LinkedHashSet<>();
    private final int[] slotCooldownTicks = new int[ART_SLOTS];
    private final int[] slotMaxCooldownTicks = new int[ART_SLOTS];
    private boolean alchemyCodexLearned = false;
    private boolean firstPoolUsed = false;
    private ResourceLocation immortalArtId = EMPTY_ID;
    private boolean xushenLearned = false;
    private String boundSaintId = "";
    private int poeBuffTier = 0;
    private long poeBuffExpireTick = 0L;
    private int tribulationWeaknessTicks = 0;
    private final Map<String, Integer> alchemyPityMap = new LinkedHashMap<>();

    // 由服务端每秒刷新并随包同步的瞬态环境状态，不写入 NBT
    private boolean inPenglai = false;
    private boolean passivelyAbsorbing = false;
    private double spiritDensity = 0.0;
    private String ringZoneKey = "overworld";
    private boolean inUnsealedPool = false;
    private long gameTimeSnapshot = 0L;
    private int alchemyFormationBonus = 0;
    private int alchemyPillBonus = 0;

    public int stageIndex() {
        return stageIndex;
    }

    public CultivationStage stage() {
        return CultivationStage.byIndex(stageIndex);
    }

    public void setStageIndex(int stageIndex) {
        int clamped = Math.max(0, Math.min(CultivationStage.MAX_INDEX, stageIndex));
        this.stageIndex = clamped;
        CultivationStage s = stage();
        if (s.isMaxStage()) {
            this.exp = 0;
        } else if (this.exp > s.requiredExp()) {
            this.exp = s.requiredExp();
        }
    }

    public int exp() {
        return exp;
    }

    public void setExp(int exp) {
        CultivationStage s = stage();
        if (s.isMaxStage()) {
            this.exp = 0;
        } else {
            this.exp = Math.max(0, Math.min(s.requiredExp(), exp));
        }
    }

    public ResourceLocation equippedArt(int slot) {
        if (slot < 0 || slot >= ART_SLOTS) {
            return EMPTY_ID;
        }
        return equippedArts[slot];
    }

    public void setEquippedArt(int slot, ResourceLocation artId) {
        if (slot >= 0 && slot < ART_SLOTS) {
            equippedArts[slot] = artId == null ? EMPTY_ID : artId;
        }
    }

    public Set<ResourceLocation> learnedArts() {
        return learnedArts;
    }

    public int slotCooldownTicks(int slot) {
        if (slot < 0 || slot >= ART_SLOTS) {
            return 0;
        }
        return slotCooldownTicks[slot];
    }

    public int slotMaxCooldownTicks(int slot) {
        if (slot < 0 || slot >= ART_SLOTS) {
            return 0;
        }
        return slotMaxCooldownTicks[slot];
    }

    public void setSlotCooldown(int slot, int ticks, int maxTicks) {
        if (slot >= 0 && slot < ART_SLOTS) {
            int clamped = Math.max(0, ticks);
            slotCooldownTicks[slot] = clamped;
            slotMaxCooldownTicks[slot] = clamped == 0 ? 0 : Math.max(clamped, maxTicks);
        }
    }

    public boolean decrementCooldown(int slot) {
        if (slot < 0 || slot >= ART_SLOTS || slotCooldownTicks[slot] <= 0) {
            return false;
        }
        slotCooldownTicks[slot]--;
        if (slotCooldownTicks[slot] == 0) {
            slotMaxCooldownTicks[slot] = 0;
            return true;
        }
        return false;
    }

    public boolean hasActiveCooldown() {
        for (int i = 0; i < ART_SLOTS; i++) {
            if (slotCooldownTicks[i] > 0) {
                return true;
            }
        }
        return false;
    }

    public boolean alchemyCodexLearned() {
        return alchemyCodexLearned;
    }

    public void setAlchemyCodexLearned(boolean learned) {
        this.alchemyCodexLearned = learned;
    }

    public boolean firstPoolUsed() {
        return firstPoolUsed;
    }

    public void setFirstPoolUsed(boolean used) {
        this.firstPoolUsed = used;
    }

    public ResourceLocation immortalArtId() {
        return immortalArtId;
    }

    public void setImmortalArtId(ResourceLocation id) {
        this.immortalArtId = id == null ? EMPTY_ID : id;
    }

    public boolean xushenLearned() {
        return xushenLearned;
    }

    public void setXushenLearned(boolean learned) {
        this.xushenLearned = learned;
    }

    public String boundSaintId() {
        return boundSaintId;
    }

    public void setBoundSaintId(String boundSaintId) {
        this.boundSaintId = boundSaintId == null ? "" : boundSaintId;
    }

    public int poeBuffTier() {
        return poeBuffTier;
    }

    public long poeBuffExpireTick() {
        return poeBuffExpireTick;
    }

    public void setPoeBuff(int tier, long expireTick) {
        int clampedTier = Math.max(0, Math.min(3, tier));
        this.poeBuffTier = clampedTier;
        this.poeBuffExpireTick = clampedTier == 0 ? 0L : Math.max(0L, expireTick);
    }

    public int activePoeBuffTier(long currentGameTime) {
        if (poeBuffTier <= 0 || poeBuffExpireTick <= currentGameTime) {
            return 0;
        }
        return poeBuffTier;
    }

    public int tribulationWeaknessTicks() {
        return tribulationWeaknessTicks;
    }

    public void setTribulationWeaknessTicks(int ticks) {
        this.tribulationWeaknessTicks = Math.max(0, ticks);
    }

    public boolean decrementTribulationWeakness() {
        if (tribulationWeaknessTicks <= 0) {
            return false;
        }
        tribulationWeaknessTicks--;
        return tribulationWeaknessTicks == 0;
    }

    public int getAlchemyPity(String recipeId) {
        if (recipeId == null || recipeId.isEmpty()) {
            return 0;
        }
        return alchemyPityMap.getOrDefault(recipeId, 0);
    }

    public void incrementAlchemyPity(String recipeId) {
        if (recipeId == null || recipeId.isEmpty()) {
            return;
        }
        int next = Math.min(3, alchemyPityMap.getOrDefault(recipeId, 0) + 1);
        alchemyPityMap.put(recipeId, next);
    }

    public void resetAlchemyPity(String recipeId) {
        if (recipeId == null || recipeId.isEmpty()) {
            return;
        }
        alchemyPityMap.remove(recipeId);
    }

    public Map<String, Integer> alchemyPityMap() {
        return Collections.unmodifiableMap(alchemyPityMap);
    }

    public boolean inPenglai() {
        return inPenglai;
    }

    public void setInPenglai(boolean inPenglai) {
        this.inPenglai = inPenglai;
    }

    public boolean passivelyAbsorbing() {
        return passivelyAbsorbing;
    }

    public void setPassivelyAbsorbing(boolean passivelyAbsorbing) {
        this.passivelyAbsorbing = passivelyAbsorbing;
    }

    public double spiritDensity() {
        return spiritDensity;
    }

    public void setSpiritDensity(double spiritDensity) {
        this.spiritDensity = Math.max(0.0, Math.min(1.0, spiritDensity));
    }

    public String ringZoneKey() {
        return ringZoneKey;
    }

    public void setRingZoneKey(String ringZoneKey) {
        this.ringZoneKey = ringZoneKey == null || ringZoneKey.isEmpty() ? "overworld" : ringZoneKey;
    }

    public boolean inUnsealedPool() {
        return inUnsealedPool;
    }

    public void setInUnsealedPool(boolean inUnsealedPool) {
        this.inUnsealedPool = inUnsealedPool;
    }

    public long gameTimeSnapshot() {
        return gameTimeSnapshot;
    }

    public void setGameTimeSnapshot(long gameTimeSnapshot) {
        this.gameTimeSnapshot = Math.max(0L, gameTimeSnapshot);
    }

    public int alchemyFormationBonus() {
        return alchemyFormationBonus;
    }

    public void setAlchemyFormationBonus(int alchemyFormationBonus) {
        this.alchemyFormationBonus = Math.max(0, alchemyFormationBonus);
    }

    public int alchemyPillBonus() {
        return alchemyPillBonus;
    }

    public void setAlchemyPillBonus(int alchemyPillBonus) {
        this.alchemyPillBonus = Math.max(0, alchemyPillBonus);
    }

    public BreakthroughStatus breakthroughStatus() {
        return BreakthroughStatus.evaluate(this, inPenglai, spiritDensity, inUnsealedPool, gameTimeSnapshot);
    }

    public void copyFrom(CultivationData other) {
        this.stageIndex = other.stageIndex;
        this.exp = other.exp;
        System.arraycopy(other.equippedArts, 0, this.equippedArts, 0, ART_SLOTS);
        this.learnedArts.clear();
        this.learnedArts.addAll(other.learnedArts);
        System.arraycopy(other.slotCooldownTicks, 0, this.slotCooldownTicks, 0, ART_SLOTS);
        System.arraycopy(other.slotMaxCooldownTicks, 0, this.slotMaxCooldownTicks, 0, ART_SLOTS);
        this.alchemyCodexLearned = other.alchemyCodexLearned;
        this.firstPoolUsed = other.firstPoolUsed;
        this.immortalArtId = other.immortalArtId;
        this.xushenLearned = other.xushenLearned;
        this.boundSaintId = other.boundSaintId;
        this.poeBuffTier = other.poeBuffTier;
        this.poeBuffExpireTick = other.poeBuffExpireTick;
        this.tribulationWeaknessTicks = other.tribulationWeaknessTicks;
        this.alchemyPityMap.clear();
        this.alchemyPityMap.putAll(other.alchemyPityMap);
        this.inPenglai = other.inPenglai;
        this.passivelyAbsorbing = other.passivelyAbsorbing;
        this.spiritDensity = other.spiritDensity;
        this.ringZoneKey = other.ringZoneKey;
        this.inUnsealedPool = other.inUnsealedPool;
        this.gameTimeSnapshot = other.gameTimeSnapshot;
        this.alchemyFormationBonus = other.alchemyFormationBonus;
        this.alchemyPillBonus = other.alchemyPillBonus;
    }

    public CultivationData copy() {
        CultivationData copy = new CultivationData();
        copy.copyFrom(this);
        return copy;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("StageIndex", stageIndex);
        tag.putInt("Exp", exp);
        ListTag equippedTag = new ListTag();
        for (int i = 0; i < ART_SLOTS; i++) {
            equippedTag.add(StringTag.valueOf(equippedArts[i].toString()));
        }
        tag.put("EquippedArts", equippedTag);
        ListTag learnedTag = new ListTag();
        for (ResourceLocation id : learnedArts) {
            learnedTag.add(StringTag.valueOf(id.toString()));
        }
        tag.put("LearnedArts", learnedTag);
        tag.putIntArray("Cooldowns", slotCooldownTicks.clone());
        tag.putIntArray("MaxCooldowns", slotMaxCooldownTicks.clone());
        tag.putBoolean("AlchemyCodexLearned", alchemyCodexLearned);
        tag.putBoolean("FirstPoolUsed", firstPoolUsed);
        tag.putString("ImmortalArtId", immortalArtId.toString());
        tag.putBoolean("XushenLearned", xushenLearned);
        tag.putString("BoundSaintId", boundSaintId);
        tag.putInt("PoeBuffTier", poeBuffTier);
        tag.putLong("PoeBuffExpireTick", poeBuffExpireTick);
        tag.putInt("TribulationWeaknessTicks", tribulationWeaknessTicks);
        CompoundTag pityTag = new CompoundTag();
        for (Map.Entry<String, Integer> entry : alchemyPityMap.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                pityTag.putInt(entry.getKey(), entry.getValue());
            }
        }
        tag.put("AlchemyPityMap", pityTag);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        setStageIndex(tag.getInt("StageIndex"));
        setExp(tag.getInt("Exp"));
        ListTag equippedTag = tag.getList("EquippedArts", Tag.TAG_STRING);
        for (int i = 0; i < ART_SLOTS; i++) {
            if (i < equippedTag.size()) {
                ResourceLocation parsed = ResourceLocation.tryParse(equippedTag.getString(i));
                equippedArts[i] = parsed == null ? EMPTY_ID : parsed;
            } else {
                equippedArts[i] = EMPTY_ID;
            }
        }
        learnedArts.clear();
        ListTag learnedTag = tag.getList("LearnedArts", Tag.TAG_STRING);
        for (int i = 0; i < learnedTag.size(); i++) {
            ResourceLocation parsed = ResourceLocation.tryParse(learnedTag.getString(i));
            if (parsed != null && !EMPTY_ID.equals(parsed)) {
                learnedArts.add(parsed);
            }
        }
        int[] cds = tag.getIntArray("Cooldowns");
        int[] maxCds = tag.getIntArray("MaxCooldowns");
        for (int i = 0; i < ART_SLOTS; i++) {
            int cd = i < cds.length ? Math.max(0, cds[i]) : 0;
            int maxCd = i < maxCds.length ? Math.max(0, maxCds[i]) : cd;
            slotCooldownTicks[i] = cd;
            slotMaxCooldownTicks[i] = cd == 0 ? 0 : Math.max(cd, maxCd);
        }
        alchemyCodexLearned = tag.getBoolean("AlchemyCodexLearned");
        firstPoolUsed = tag.getBoolean("FirstPoolUsed");
        ResourceLocation immortal = ResourceLocation.tryParse(tag.getString("ImmortalArtId"));
        immortalArtId = immortal == null ? EMPTY_ID : immortal;
        xushenLearned = tag.contains("XushenLearned") && tag.getBoolean("XushenLearned");
        boundSaintId = tag.contains("BoundSaintId") ? tag.getString("BoundSaintId") : "";
        if (tag.contains("PoeBuffTier")) {
            setPoeBuff(tag.getInt("PoeBuffTier"), tag.getLong("PoeBuffExpireTick"));
        } else {
            setPoeBuff(0, 0L);
        }
        tribulationWeaknessTicks = tag.contains("TribulationWeaknessTicks")
                ? Math.max(0, tag.getInt("TribulationWeaknessTicks")) : 0;
        alchemyPityMap.clear();
        if (tag.contains("AlchemyPityMap", Tag.TAG_COMPOUND)) {
            CompoundTag pityTag = tag.getCompound("AlchemyPityMap");
            for (String key : pityTag.getAllKeys()) {
                int val = Math.max(0, Math.min(3, pityTag.getInt(key)));
                if (val > 0) {
                    alchemyPityMap.put(key, val);
                }
            }
        }
    }

    public void writeToBuf(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(stageIndex);
        buf.writeVarInt(exp);
        for (int i = 0; i < ART_SLOTS; i++) {
            buf.writeResourceLocation(equippedArts[i]);
            buf.writeVarInt(slotCooldownTicks[i]);
            buf.writeVarInt(slotMaxCooldownTicks[i]);
        }
        buf.writeVarInt(learnedArts.size());
        for (ResourceLocation id : learnedArts) {
            buf.writeResourceLocation(id);
        }
        buf.writeBoolean(alchemyCodexLearned);
        buf.writeBoolean(firstPoolUsed);
        buf.writeResourceLocation(immortalArtId);
        buf.writeBoolean(xushenLearned);
        buf.writeUtf(boundSaintId, 64);
        buf.writeVarInt(poeBuffTier);
        buf.writeVarLong(poeBuffExpireTick);
        buf.writeVarInt(tribulationWeaknessTicks);
        buf.writeVarInt(alchemyPityMap.size());
        for (Map.Entry<String, Integer> entry : alchemyPityMap.entrySet()) {
            buf.writeUtf(entry.getKey(), 64);
            buf.writeVarInt(entry.getValue());
        }
        buf.writeBoolean(inPenglai);
        buf.writeBoolean(passivelyAbsorbing);
        buf.writeDouble(spiritDensity);
        buf.writeUtf(ringZoneKey, 64);
        buf.writeBoolean(inUnsealedPool);
        buf.writeVarLong(gameTimeSnapshot);
        buf.writeVarInt(alchemyFormationBonus);
        buf.writeVarInt(alchemyPillBonus);
    }

    public static CultivationData readFromBuf(RegistryFriendlyByteBuf buf) {
        CultivationData data = new CultivationData();
        data.setStageIndex(buf.readVarInt());
        data.setExp(buf.readVarInt());
        for (int i = 0; i < ART_SLOTS; i++) {
            data.equippedArts[i] = buf.readResourceLocation();
            data.slotCooldownTicks[i] = Math.max(0, buf.readVarInt());
            data.slotMaxCooldownTicks[i] = Math.max(0, buf.readVarInt());
        }
        int count = Math.min(256, Math.max(0, buf.readVarInt()));
        for (int i = 0; i < count; i++) {
            data.learnedArts.add(buf.readResourceLocation());
        }
        data.alchemyCodexLearned = buf.readBoolean();
        data.firstPoolUsed = buf.readBoolean();
        data.immortalArtId = buf.readResourceLocation();
        data.xushenLearned = buf.readBoolean();
        data.boundSaintId = buf.readUtf(64);
        data.setPoeBuff(buf.readVarInt(), buf.readVarLong());
        data.tribulationWeaknessTicks = Math.max(0, buf.readVarInt());
        int pityCount = Math.min(128, Math.max(0, buf.readVarInt()));
        for (int i = 0; i < pityCount; i++) {
            String key = buf.readUtf(64);
            int val = Math.max(0, Math.min(3, buf.readVarInt()));
            if (val > 0) {
                data.alchemyPityMap.put(key, val);
            }
        }
        data.inPenglai = buf.readBoolean();
        data.passivelyAbsorbing = buf.readBoolean();
        data.spiritDensity = Math.max(0.0, Math.min(1.0, buf.readDouble()));
        data.ringZoneKey = buf.readUtf(64);
        data.inUnsealedPool = buf.readBoolean();
        data.gameTimeSnapshot = Math.max(0L, buf.readVarLong());
        data.alchemyFormationBonus = Math.max(0, buf.readVarInt());
        data.alchemyPillBonus = Math.max(0, buf.readVarInt());
        return data;
    }
}
