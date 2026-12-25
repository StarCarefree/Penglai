package cn.star.penglai.art;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class ImmortalArtPoolSavedData extends SavedData {
    private static final String DATA_NAME = "penglai_immortal_art_pool";
    private static final String KEY_CLAIMS = "Claims";

    private final Map<ResourceLocation, UUID> claimedArts = new LinkedHashMap<>();

    public static ImmortalArtPoolSavedData get(MinecraftServer server) {
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            throw new IllegalStateException("Overworld is required for immortal art pool storage");
        }
        return overworld.getDataStorage().computeIfAbsent(
                new Factory<>(ImmortalArtPoolSavedData::new, ImmortalArtPoolSavedData::load),
                DATA_NAME
        );
    }

    public synchronized Optional<UUID> getOwner(ResourceLocation artId) {
        return Optional.ofNullable(claimedArts.get(artId));
    }

    public synchronized Map<ResourceLocation, UUID> snapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(claimedArts));
    }

    public synchronized ResourceLocation drawOrFallback(UUID playerId, RandomSource random) {
        List<ResourceLocation> pool = PenglaiArtRegistry.getIdsByTier(ArtTier.XIANTAI_IMMORTAL);
        if (pool.isEmpty()) {
            return PenglaiArtRegistry.DINGXIAN_SHU;
        }
        for (Map.Entry<ResourceLocation, UUID> entry : claimedArts.entrySet()) {
            if (playerId.equals(entry.getValue())) {
                return entry.getKey();
            }
        }
        List<ResourceLocation> unclaimed = new ArrayList<>();
        for (ResourceLocation id : pool) {
            if (!claimedArts.containsKey(id)) {
                unclaimed.add(id);
            }
        }
        if (!unclaimed.isEmpty()) {
            ResourceLocation chosen = unclaimed.get(random.nextInt(unclaimed.size()));
            claimedArts.put(chosen, playerId);
            setDirty();
            return chosen;
        }
        // 全服唯一仙术已被前人抽空时安全回退，不破坏既有归属记录
        return pool.get(random.nextInt(pool.size()));
    }

    public synchronized void resetForGameTest() {
        if (!net.neoforged.neoforge.gametest.GameTestHooks.isGametestServer()) {
            throw new IllegalStateException("resetForGameTest is restricted to GameTestServer");
        }
        claimedArts.clear();
        setDirty();
    }

    @Override
    public synchronized CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<ResourceLocation, UUID> entry : claimedArts.entrySet()) {
            CompoundTag item = new CompoundTag();
            item.putString("ArtId", entry.getKey().toString());
            item.putUUID("Owner", entry.getValue());
            list.add(item);
        }
        tag.put(KEY_CLAIMS, list);
        return tag;
    }

    private static ImmortalArtPoolSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        ImmortalArtPoolSavedData data = new ImmortalArtPoolSavedData();
        ListTag list = tag.getList(KEY_CLAIMS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(item.getString("ArtId"));
            if (id != null && item.hasUUID("Owner")) {
                data.claimedArts.put(id, item.getUUID("Owner"));
            }
        }
        return data;
    }
}
