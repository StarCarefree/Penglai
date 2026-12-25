package cn.star.penglai.rift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class RiftIndexSavedData extends SavedData {
    private static final String DATA_NAME = "penglai_rift_index";
    private static final String KEY_ENTRIES = "Entries";
    private static final int GRID_SHIFT = 7; // 128x128 方块为一桶

    public record RiftEntry(BlockPos pos, boolean stable) {
    }

    private final Map<Long, RiftEntry> entries = new HashMap<>();
    private final Map<Long, List<RiftEntry>> grid = new HashMap<>();
    private long version = 0L;
    private long cachedVersion = -1L;
    private long cachedOriginLong = Long.MIN_VALUE;
    private int cachedRadius = -1;
    private Optional<RiftEntry> cachedResult = Optional.empty();

    public static RiftIndexSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(RiftIndexSavedData::new, RiftIndexSavedData::load),
                DATA_NAME
        );
    }

    // 区块生成运行在后台线程，必须投递到服务端主线程再写入 SavedData
    public static void scheduleRegister(WorldGenLevel level, BlockPos pos, boolean stable) {
        ServerLevel serverLevel = level.getLevel();
        BlockPos immutable = pos.immutable();
        MinecraftServer server = serverLevel.getServer();
        if (server.isSameThread()) {
            get(serverLevel).registerRift(immutable, stable);
        } else {
            server.execute(() -> get(serverLevel).registerRift(immutable, stable));
        }
    }

    private static long cellKey(int cellX, int cellZ) {
        return (((long) cellX) << 32) | (cellZ & 0xFFFFFFFFL);
    }

    private void indexAdd(RiftEntry entry) {
        long key = cellKey(entry.pos().getX() >> GRID_SHIFT, entry.pos().getZ() >> GRID_SHIFT);
        grid.computeIfAbsent(key, k -> new ArrayList<>(4)).add(entry);
    }

    private void indexRemove(RiftEntry entry) {
        long key = cellKey(entry.pos().getX() >> GRID_SHIFT, entry.pos().getZ() >> GRID_SHIFT);
        List<RiftEntry> bucket = grid.get(key);
        if (bucket != null) {
            bucket.remove(entry);
            if (bucket.isEmpty()) {
                grid.remove(key);
            }
        }
    }

    public void registerRift(BlockPos pos, boolean stable) {
        long key = pos.asLong();
        RiftEntry existing = entries.get(key);
        if (existing != null) {
            if (existing.stable() == stable) {
                return;
            }
            indexRemove(existing);
        }
        RiftEntry entry = new RiftEntry(pos.immutable(), stable);
        entries.put(key, entry);
        indexAdd(entry);
        version++;
        setDirty();
    }

    public void removeRift(BlockPos pos) {
        RiftEntry removed = entries.remove(pos.asLong());
        if (removed != null) {
            indexRemove(removed);
            version++;
            setDirty();
        }
    }

    public int size() {
        return entries.size();
    }

    public Optional<RiftEntry> findNearest(BlockPos origin, int maxChebyshevRadius) {
        if (entries.isEmpty()) {
            return Optional.empty();
        }
        long originKey = origin.asLong();
        if (cachedVersion == version && cachedOriginLong == originKey && cachedRadius == maxChebyshevRadius) {
            return cachedResult;
        }

        RiftEntry best = null;
        double bestDistSq = Double.MAX_VALUE;
        int ox = origin.getX();
        int oz = origin.getZ();
        int minCellX = (ox - maxChebyshevRadius) >> GRID_SHIFT;
        int maxCellX = (ox + maxChebyshevRadius) >> GRID_SHIFT;
        int minCellZ = (oz - maxChebyshevRadius) >> GRID_SHIFT;
        int maxCellZ = (oz + maxChebyshevRadius) >> GRID_SHIFT;

        for (int cx = minCellX; cx <= maxCellX; cx++) {
            double cellMinX = cx << GRID_SHIFT;
            double cellMaxX = cellMinX + (1 << GRID_SHIFT) - 1;
            double dxBound = ox < cellMinX ? cellMinX - ox : (ox > cellMaxX ? ox - cellMaxX : 0.0);
            double dxBoundSq = dxBound * dxBound;
            if (dxBoundSq >= bestDistSq) {
                continue;
            }
            for (int cz = minCellZ; cz <= maxCellZ; cz++) {
                double cellMinZ = cz << GRID_SHIFT;
                double cellMaxZ = cellMinZ + (1 << GRID_SHIFT) - 1;
                double dzBound = oz < cellMinZ ? cellMinZ - oz : (oz > cellMaxZ ? oz - cellMaxZ : 0.0);
                if (dxBoundSq + dzBound * dzBound >= bestDistSq) {
                    continue;
                }
                List<RiftEntry> bucket = grid.get(cellKey(cx, cz));
                if (bucket == null) {
                    continue;
                }
                for (RiftEntry entry : bucket) {
                    BlockPos p = entry.pos();
                    if (Math.abs(p.getX() - ox) > maxChebyshevRadius || Math.abs(p.getZ() - oz) > maxChebyshevRadius) {
                        continue;
                    }
                    double distSq = p.distSqr(origin);
                    if (distSq < bestDistSq) {
                        bestDistSq = distSq;
                        best = entry;
                    }
                }
            }
        }

        Optional<RiftEntry> result = Optional.ofNullable(best);
        cachedVersion = version;
        cachedOriginLong = originKey;
        cachedRadius = maxChebyshevRadius;
        cachedResult = result;
        return result;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (RiftEntry entry : entries.values()) {
            CompoundTag item = new CompoundTag();
            item.putLong("Pos", entry.pos().asLong());
            item.putBoolean("Stable", entry.stable());
            list.add(item);
        }
        tag.put(KEY_ENTRIES, list);
        return tag;
    }

    private static RiftIndexSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        RiftIndexSavedData data = new RiftIndexSavedData();
        ListTag list = tag.getList(KEY_ENTRIES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            BlockPos pos = BlockPos.of(item.getLong("Pos"));
            boolean stable = item.getBoolean("Stable");
            RiftEntry entry = new RiftEntry(pos, stable);
            data.entries.put(pos.asLong(), entry);
            data.indexAdd(entry);
        }
        return data;
    }
}
