package cn.star.penglai.formation;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;

public final class FormationManager {
    private static final int REGION_SHIFT = 5;
    private static final int MAX_RADIUS;
    private static final int QUERY_PAD;

    static {
        int maxR = 0;
        for (FormationType type : FormationType.values()) {
            if (type.radius() > maxR) {
                maxR = type.radius();
            }
        }
        MAX_RADIUS = maxR;
        QUERY_PAD = maxR + 1;
    }

    private static final Map<ResourceKey<Level>, DimensionIndex> DIMENSIONS = new ConcurrentHashMap<>();

    private record CoreEntry(BlockPos pos, FormationType type, long bucketKey, double radiusSqr) {
    }

    private static final class DimensionIndex {
        final Map<Long, Map<BlockPos, CoreEntry>> buckets = new ConcurrentHashMap<>();
        final Map<BlockPos, CoreEntry> allByPos = new ConcurrentHashMap<>();
        final AtomicIntegerArray typeCounts = new AtomicIntegerArray(FormationType.values().length);
        final AtomicInteger herbBoostCount = new AtomicInteger();
        final AtomicInteger spiritDensityCount = new AtomicInteger();
        final AtomicInteger passiveExpCount = new AtomicInteger();
        final AtomicInteger alchemyCount = new AtomicInteger();

        void add(CoreEntry entry) {
            CoreEntry prev = allByPos.put(entry.pos(), entry);
            if (prev != null) {
                if (prev.type() == entry.type() && prev.bucketKey() == entry.bucketKey()) {
                    buckets.computeIfAbsent(entry.bucketKey(), k -> new ConcurrentHashMap<>())
                            .put(entry.pos(), entry);
                    return;
                }
                decrementCounters(prev.type());
                if (prev.bucketKey() != entry.bucketKey()) {
                    removeFromBucket(prev);
                }
            }
            buckets.computeIfAbsent(entry.bucketKey(), k -> new ConcurrentHashMap<>())
                    .put(entry.pos(), entry);
            incrementCounters(entry.type());
        }

        void remove(BlockPos pos) {
            CoreEntry prev = allByPos.remove(pos);
            if (prev == null) {
                return;
            }
            decrementCounters(prev.type());
            removeFromBucket(prev);
        }

        private void removeFromBucket(CoreEntry entry) {
            Map<BlockPos, CoreEntry> bucket = buckets.get(entry.bucketKey());
            if (bucket != null) {
                bucket.remove(entry.pos());
                if (bucket.isEmpty()) {
                    buckets.remove(entry.bucketKey(), bucket);
                }
            }
        }

        private void incrementCounters(FormationType type) {
            typeCounts.incrementAndGet(type.ordinal());
            if (type.herbGrowthMultiplier() > 1.0) {
                herbBoostCount.incrementAndGet();
            }
            if (type.spiritDensityBonus() > 0.0) {
                spiritDensityCount.incrementAndGet();
            }
            if (type.passiveExpBonusRatio() > 0.0) {
                passiveExpCount.incrementAndGet();
            }
            if (type.alchemyBonusPercent() > 0) {
                alchemyCount.incrementAndGet();
            }
        }

        private void decrementCounters(FormationType type) {
            typeCounts.decrementAndGet(type.ordinal());
            if (type.herbGrowthMultiplier() > 1.0) {
                herbBoostCount.decrementAndGet();
            }
            if (type.spiritDensityBonus() > 0.0) {
                spiritDensityCount.decrementAndGet();
            }
            if (type.passiveExpBonusRatio() > 0.0) {
                passiveExpCount.decrementAndGet();
            }
            if (type.alchemyBonusPercent() > 0) {
                alchemyCount.decrementAndGet();
            }
        }
    }

    private FormationManager() {
    }

    private static long bucketKey(int rx, int rz) {
        return (((long) rx) << 32) | (rz & 0xFFFFFFFFL);
    }

    public static void registerActiveCore(Level level, BlockPos pos) {
        if (level.isClientSide) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof FormationCoreBlockEntity be && be.isActive()) {
            registerActiveCore(level, pos, be.formationType());
        }
    }

    public static void registerActiveCore(Level level, BlockPos pos, FormationType type) {
        if (level.isClientSide || type == null) {
            return;
        }
        BlockPos immutable = pos.immutable();
        long key = bucketKey(immutable.getX() >> REGION_SHIFT, immutable.getZ() >> REGION_SHIFT);
        double r = type.radius() + 0.5;
        DIMENSIONS.computeIfAbsent(level.dimension(), k -> new DimensionIndex())
                .add(new CoreEntry(immutable, type, key, r * r));
    }

    public static void unregisterActiveCore(Level level, BlockPos pos) {
        if (level.isClientSide) {
            return;
        }
        DimensionIndex index = DIMENSIONS.get(level.dimension());
        if (index != null) {
            index.remove(pos);
            if (index.allByPos.isEmpty()) {
                DIMENSIONS.remove(level.dimension(), index);
            }
        }
    }

    public static void clearDimension(ResourceKey<Level> dimension) {
        DIMENSIONS.remove(dimension);
    }

    public static void clearAll() {
        DIMENSIONS.clear();
    }

    public static double getHerbGrowthMultiplier(ServerLevel level, BlockPos targetPos) {
        DimensionIndex index = DIMENSIONS.get(level.dimension());
        if (index == null || index.herbBoostCount.get() <= 0) {
            return 1.0;
        }
        double best = 1.0;
        int tx = targetPos.getX();
        int ty = targetPos.getY();
        int tz = targetPos.getZ();
        int minRx = (tx - QUERY_PAD) >> REGION_SHIFT;
        int maxRx = (tx + QUERY_PAD) >> REGION_SHIFT;
        int minRz = (tz - QUERY_PAD) >> REGION_SHIFT;
        int maxRz = (tz + QUERY_PAD) >> REGION_SHIFT;

        for (int rx = minRx; rx <= maxRx; rx++) {
            for (int rz = minRz; rz <= maxRz; rz++) {
                Map<BlockPos, CoreEntry> bucket = index.buckets.get(bucketKey(rx, rz));
                if (bucket == null || bucket.isEmpty()) {
                    continue;
                }
                for (CoreEntry entry : bucket.values()) {
                    FormationType type = entry.type();
                    if (type.herbGrowthMultiplier() <= 1.0
                            || !isWithinRadius(entry.pos(), tx, ty, tz, entry.radiusSqr())) {
                        continue;
                    }
                    FormationCoreBlockEntity be = getActiveCoreOrPrune(level, index, entry);
                    if (be == null) {
                        continue;
                    }
                    double mult = be.isOverclocked() ? type.overclockGrowthMultiplier() : type.herbGrowthMultiplier();
                    if (mult > best) {
                        best = mult;
                    }
                }
            }
        }
        return best;
    }

    public static boolean hasDoubleImmortalHarvestBonus(ServerLevel level, BlockPos targetPos) {
        DimensionIndex index = DIMENSIONS.get(level.dimension());
        if (index == null || index.typeCounts.get(FormationType.FIVE_ELEMENTS.ordinal()) <= 0) {
            return false;
        }
        int tx = targetPos.getX();
        int ty = targetPos.getY();
        int tz = targetPos.getZ();
        int pad = FormationType.FIVE_ELEMENTS.radius() + 1;
        int minRx = (tx - pad) >> REGION_SHIFT;
        int maxRx = (tx + pad) >> REGION_SHIFT;
        int minRz = (tz - pad) >> REGION_SHIFT;
        int maxRz = (tz + pad) >> REGION_SHIFT;

        for (int rx = minRx; rx <= maxRx; rx++) {
            for (int rz = minRz; rz <= maxRz; rz++) {
                Map<BlockPos, CoreEntry> bucket = index.buckets.get(bucketKey(rx, rz));
                if (bucket == null || bucket.isEmpty()) {
                    continue;
                }
                for (CoreEntry entry : bucket.values()) {
                    if (entry.type() != FormationType.FIVE_ELEMENTS
                            || !isWithinRadius(entry.pos(), tx, ty, tz, entry.radiusSqr())) {
                        continue;
                    }
                    if (getActiveCoreOrPrune(level, index, entry) != null) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static double getSpiritDensityBonus(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return 0.0;
        }
        DimensionIndex index = DIMENSIONS.get(level.dimension());
        if (index == null || index.spiritDensityCount.get() <= 0) {
            return 0.0;
        }
        double best = 0.0;
        Vec3 pos = player.position();
        int bx = Mth.floor(pos.x);
        int bz = Mth.floor(pos.z);
        int minRx = (bx - QUERY_PAD) >> REGION_SHIFT;
        int maxRx = (bx + QUERY_PAD) >> REGION_SHIFT;
        int minRz = (bz - QUERY_PAD) >> REGION_SHIFT;
        int maxRz = (bz + QUERY_PAD) >> REGION_SHIFT;

        for (int rx = minRx; rx <= maxRx; rx++) {
            for (int rz = minRz; rz <= maxRz; rz++) {
                Map<BlockPos, CoreEntry> bucket = index.buckets.get(bucketKey(rx, rz));
                if (bucket == null || bucket.isEmpty()) {
                    continue;
                }
                for (CoreEntry entry : bucket.values()) {
                    FormationType type = entry.type();
                    if (type.spiritDensityBonus() <= best
                            || !isWithinRadius(entry.pos(), pos, entry.radiusSqr())) {
                        continue;
                    }
                    if (getActiveCoreOrPrune(level, index, entry) != null) {
                        best = type.spiritDensityBonus();
                    }
                }
            }
        }
        return best;
    }

    public static double getPassiveExpMultiplier(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return 1.0;
        }
        DimensionIndex index = DIMENSIONS.get(level.dimension());
        if (index == null || index.passiveExpCount.get() <= 0) {
            return 1.0;
        }
        double bestRatio = 0.0;
        Vec3 pos = player.position();
        int bx = Mth.floor(pos.x);
        int bz = Mth.floor(pos.z);
        int minRx = (bx - QUERY_PAD) >> REGION_SHIFT;
        int maxRx = (bx + QUERY_PAD) >> REGION_SHIFT;
        int minRz = (bz - QUERY_PAD) >> REGION_SHIFT;
        int maxRz = (bz + QUERY_PAD) >> REGION_SHIFT;

        for (int rx = minRx; rx <= maxRx; rx++) {
            for (int rz = minRz; rz <= maxRz; rz++) {
                Map<BlockPos, CoreEntry> bucket = index.buckets.get(bucketKey(rx, rz));
                if (bucket == null || bucket.isEmpty()) {
                    continue;
                }
                for (CoreEntry entry : bucket.values()) {
                    FormationType type = entry.type();
                    if (type.passiveExpBonusRatio() <= 0.0
                            || !isWithinRadius(entry.pos(), pos, entry.radiusSqr())) {
                        continue;
                    }
                    FormationCoreBlockEntity be = getActiveCoreOrPrune(level, index, entry);
                    if (be == null) {
                        continue;
                    }
                    double ratio = type.passiveExpBonusRatio();
                    if (be.isOverclocked()) {
                        ratio *= 1.5;
                    }
                    if (ratio > bestRatio) {
                        bestRatio = ratio;
                    }
                }
            }
        }
        return 1.0 + bestRatio;
    }

    public static int getAlchemySuccessBonusPercent(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return 0;
        }
        DimensionIndex index = DIMENSIONS.get(level.dimension());
        if (index == null || index.alchemyCount.get() <= 0) {
            return 0;
        }
        int best = 0;
        Vec3 pos = player.position();
        int bx = Mth.floor(pos.x);
        int bz = Mth.floor(pos.z);
        int minRx = (bx - QUERY_PAD) >> REGION_SHIFT;
        int maxRx = (bx + QUERY_PAD) >> REGION_SHIFT;
        int minRz = (bz - QUERY_PAD) >> REGION_SHIFT;
        int maxRz = (bz + QUERY_PAD) >> REGION_SHIFT;

        for (int rx = minRx; rx <= maxRx; rx++) {
            for (int rz = minRz; rz <= maxRz; rz++) {
                Map<BlockPos, CoreEntry> bucket = index.buckets.get(bucketKey(rx, rz));
                if (bucket == null || bucket.isEmpty()) {
                    continue;
                }
                for (CoreEntry entry : bucket.values()) {
                    FormationType type = entry.type();
                    if (type.alchemyBonusPercent() <= best
                            || !isWithinRadius(entry.pos(), pos, entry.radiusSqr())) {
                        continue;
                    }
                    if (getActiveCoreOrPrune(level, index, entry) != null) {
                        best = type.alchemyBonusPercent();
                    }
                }
            }
        }
        return best;
    }

    public static boolean isInLiangyiLock(ServerLevel level, Vec3 pos) {
        DimensionIndex index = DIMENSIONS.get(level.dimension());
        if (index == null || index.typeCounts.get(FormationType.LIANGYI_LOCK.ordinal()) <= 0) {
            return false;
        }
        int bx = Mth.floor(pos.x);
        int bz = Mth.floor(pos.z);
        int pad = FormationType.LIANGYI_LOCK.radius() + 1;
        int minRx = (bx - pad) >> REGION_SHIFT;
        int maxRx = (bx + pad) >> REGION_SHIFT;
        int minRz = (bz - pad) >> REGION_SHIFT;
        int maxRz = (bz + pad) >> REGION_SHIFT;

        for (int rx = minRx; rx <= maxRx; rx++) {
            for (int rz = minRz; rz <= maxRz; rz++) {
                Map<BlockPos, CoreEntry> bucket = index.buckets.get(bucketKey(rx, rz));
                if (bucket == null || bucket.isEmpty()) {
                    continue;
                }
                for (CoreEntry entry : bucket.values()) {
                    if (entry.type() != FormationType.LIANGYI_LOCK
                            || !isWithinRadius(entry.pos(), pos, entry.radiusSqr())) {
                        continue;
                    }
                    if (getActiveCoreOrPrune(level, index, entry) != null) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        DimensionIndex index = DIMENSIONS.get(level.dimension());
        if (index == null || index.typeCounts.get(FormationType.LIANGYI_LOCK.ordinal()) <= 0) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker instanceof Enemy) {
            if (isInLiangyiLock(level, attacker.position())) {
                event.setAmount(event.getAmount() * 0.88F);
            }
        }
    }

    private static FormationCoreBlockEntity getActiveCoreOrPrune(ServerLevel level, DimensionIndex index, CoreEntry entry) {
        BlockPos corePos = entry.pos();
        if (!level.isLoaded(corePos)) {
            return null;
        }
        if (level.getBlockEntity(corePos) instanceof FormationCoreBlockEntity be
                && be.isActive()
                && be.formationType() == entry.type()) {
            return be;
        }
        index.remove(corePos);
        if (index.allByPos.isEmpty()) {
            DIMENSIONS.remove(level.dimension(), index);
        }
        return null;
    }

    private static boolean isWithinRadius(BlockPos center, int tx, int ty, int tz, double radiusSqr) {
        int dy = center.getY() - ty;
        if (dy > 6 || dy < -6) {
            return false;
        }
        double dx = center.getX() - tx;
        double dz = center.getZ() - tz;
        return dx * dx + dz * dz <= radiusSqr;
    }

    private static boolean isWithinRadius(BlockPos center, Vec3 target, double radiusSqr) {
        double dy = (center.getY() + 0.5) - target.y;
        if (dy > 6.0 || dy < -6.0) {
            return false;
        }
        double dx = (center.getX() + 0.5) - target.x;
        double dz = (center.getZ() + 0.5) - target.z;
        return dx * dx + dz * dz <= radiusSqr;
    }
}
