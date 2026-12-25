package cn.star.penglai.rift;

import cn.star.penglai.worldgen.biome.PenglaiBiomeTags;
import cn.star.penglai.worldgen.biome.PenglaiBiomes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;

public class SpaceRiftFeature extends Feature<SpaceRiftFeature.Config> {
    public static final String KIND_UNSTABLE = "unstable";
    public static final String KIND_STABLE = "stable";
    public static final String KIND_RETURN = "return";
    private static final double MIN_DUPLICATE_SPACING = 24.0;

    public record Config(String kind) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Codec.STRING.fieldOf("kind").forGetter(Config::kind)
                ).apply(instance, Config::new)
        );
    }

    public SpaceRiftFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        return switch (context.config().kind()) {
            case KIND_UNSTABLE -> placeUnstable(level, origin);
            case KIND_STABLE -> placeStable(level, origin, random);
            case KIND_RETURN -> placeReturn(level, origin);
            default -> false;
        };
    }

    private boolean placeUnstable(WorldGenLevel level, BlockPos origin) {
        int minY = Math.max(level.getMinBuildHeight() + 8, origin.getY() - 12);
        int maxY = Math.min(level.getMaxBuildHeight() - 8, origin.getY() + 12);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int y = maxY; y >= minY; y--) {
            cursor.set(origin.getX(), y, origin.getZ());
            if (!level.isEmptyBlock(cursor) || !level.isEmptyBlock(cursor.above())) {
                continue;
            }
            if (!level.getFluidState(cursor).isEmpty() || level.canSeeSky(cursor)) {
                continue;
            }
            BlockPos below = cursor.below();
            BlockState belowState = level.getBlockState(below);
            if (!belowState.isFaceSturdy(level, below, Direction.UP) || !level.getFluidState(below).isEmpty()) {
                continue;
            }
            if (countHorizontalAir(level, cursor) < 2) {
                continue;
            }

            BlockPos placePos = cursor.immutable();
            if (hasNearbyRift(level, placePos)) {
                return false;
            }
            return spawnRift(level, placePos, 0.15, SpaceRiftEntity.RiftType.UNSTABLE, 0);
        }
        return false;
    }

    private boolean placeStable(WorldGenLevel level, BlockPos origin, RandomSource random) {
        if (!level.getBiome(origin).is(BiomeTags.IS_OCEAN)) {
            return false;
        }

        BlockPos.MutableBlockPos cursor = origin.mutable();
        // 向下寻找到海面水体正上方第一格空气
        while (cursor.getY() > level.getMinBuildHeight() + 4 && level.isEmptyBlock(cursor.below())) {
            cursor.move(Direction.DOWN);
        }
        BlockPos below = cursor.below();
        if (!level.getFluidState(below).is(Fluids.WATER)) {
            return false;
        }
        if (!level.isEmptyBlock(cursor) || !level.isEmptyBlock(cursor.above())) {
            return false;
        }

        BlockPos placePos = cursor.immutable();
        if (hasNearbyRift(level, placePos)) {
            return false;
        }
        int initialStage = random.nextFloat() < 0.2F ? 2 : 0;
        return spawnRift(level, placePos, 0.35, SpaceRiftEntity.RiftType.STABLE, initialStage);
    }

    private boolean placeReturn(WorldGenLevel level, BlockPos origin) {
        Holder<Biome> biome = level.getBiome(origin);
        if (!biome.is(PenglaiBiomeTags.IS_PENGLAI)
                || biome.is(PenglaiBiomes.CORE_TRANSCENDENCE_POOL)
                || biome.is(PenglaiBiomes.CORE_IMMORTAL_PALACE)) {
            return false;
        }

        BlockPos below = origin.below();
        BlockState belowState = level.getBlockState(below);
        if (!belowState.isFaceSturdy(level, below, Direction.UP)
                || belowState.is(Blocks.WATER)
                || !level.getFluidState(below).isEmpty()) {
            return false;
        }
        if (!level.isEmptyBlock(origin) || !level.isEmptyBlock(origin.above()) || !level.getFluidState(origin).isEmpty()) {
            return false;
        }

        BlockPos placePos = origin.immutable();
        if (hasNearbyRift(level, placePos)) {
            return false;
        }
        return spawnRift(level, placePos, 0.15, SpaceRiftEntity.RiftType.RETURN, 2);
    }

    private static boolean hasNearbyRift(WorldGenLevel level, BlockPos pos) {
        AABB box = new AABB(pos).inflate(MIN_DUPLICATE_SPACING);
        return !level.getEntitiesOfClass(SpaceRiftEntity.class, box).isEmpty();
    }

    private static boolean spawnRift(WorldGenLevel level, BlockPos placePos, double yOffset,
                                     SpaceRiftEntity.RiftType type, int initialStage) {
        SpaceRiftEntity rift = SpaceRiftEntity.create(level.getLevel(), type, initialStage);
        rift.setPos(placePos.getX() + 0.5, placePos.getY() + yOffset, placePos.getZ() + 0.5);
        // 必须向 WorldGenLevel 写入实体以进入当前区块缓存，避免后台线程直写 ServerLevel 死锁
        if (!level.addFreshEntity(rift)) {
            return false;
        }
        RiftIndexSavedData.scheduleRegister(level, placePos, type.stable());
        return true;
    }

    private static int countHorizontalAir(WorldGenLevel level, BlockPos pos) {
        int air = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (level.isEmptyBlock(pos.relative(dir))) {
                air++;
            }
        }
        return air;
    }
}
