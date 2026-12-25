package cn.star.penglai.tribulation;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class PenglaiWorldStateSavedData extends SavedData {
    private static final String DATA_NAME = "penglai_world_state";

    private boolean poolUnsealed = false;
    private long poolUnsealedGameTime = 0L;
    private boolean palaceTrialCleared = false;
    private long palaceTrialClearedGameTime = 0L;

    public PenglaiWorldStateSavedData() {
    }

    public static PenglaiWorldStateSavedData get(ServerLevel level) {
        MinecraftServer server = level.getServer();
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new Factory<>(PenglaiWorldStateSavedData::new, PenglaiWorldStateSavedData::load, null),
                DATA_NAME
        );
    }

    public static PenglaiWorldStateSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        PenglaiWorldStateSavedData data = new PenglaiWorldStateSavedData();
        data.poolUnsealed = tag.getBoolean("PoolUnsealed");
        data.poolUnsealedGameTime = tag.getLong("PoolUnsealedGameTime");
        data.palaceTrialCleared = tag.getBoolean("PalaceTrialCleared");
        data.palaceTrialClearedGameTime = tag.getLong("PalaceTrialClearedGameTime");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putBoolean("PoolUnsealed", poolUnsealed);
        tag.putLong("PoolUnsealedGameTime", poolUnsealedGameTime);
        tag.putBoolean("PalaceTrialCleared", palaceTrialCleared);
        tag.putLong("PalaceTrialClearedGameTime", palaceTrialClearedGameTime);
        return tag;
    }

    public boolean isPoolUnsealed() {
        return poolUnsealed;
    }

    public long poolUnsealedGameTime() {
        return poolUnsealedGameTime;
    }

    public void unsealPool(long gameTime) {
        if (!this.poolUnsealed) {
            this.poolUnsealed = true;
            this.poolUnsealedGameTime = gameTime;
            setDirty();
        }
    }

    public void setPoolUnsealed(boolean unsealed, long gameTime) {
        if (this.poolUnsealed != unsealed) {
            this.poolUnsealed = unsealed;
            this.poolUnsealedGameTime = unsealed ? gameTime : 0L;
            setDirty();
        }
    }

    public boolean isPalaceTrialCleared() {
        return palaceTrialCleared;
    }

    public long palaceTrialClearedGameTime() {
        return palaceTrialClearedGameTime;
    }

    public void markPalaceTrialCleared(long gameTime) {
        if (!this.palaceTrialCleared) {
            this.palaceTrialCleared = true;
            this.palaceTrialClearedGameTime = gameTime;
            setDirty();
        }
    }

    public void setPalaceTrialCleared(boolean cleared, long gameTime) {
        if (this.palaceTrialCleared != cleared) {
            this.palaceTrialCleared = cleared;
            this.palaceTrialClearedGameTime = cleared ? gameTime : 0L;
            setDirty();
        }
    }
}
