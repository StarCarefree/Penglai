package cn.star.penglai.worldgen.structure;

import cn.star.penglai.registry.PenglaiWorldgenRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

import java.util.Optional;

public final class AnnulusSpreadStructurePlacement extends StructurePlacement {
    public static final MapCodec<AnnulusSpreadStructurePlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> {
        var base = placementCodec(instance);
        return instance.group(
                base.t1(),
                base.t2(),
                base.t3(),
                base.t4(),
                base.t5(),
                Codec.intRange(2, 4096).fieldOf("spacing").forGetter(p -> p.spacing),
                Codec.intRange(0, 4095).fieldOf("separation").forGetter(p -> p.separation),
                Codec.DOUBLE.fieldOf("min_radius").forGetter(p -> p.minRadius),
                Codec.DOUBLE.fieldOf("max_radius").forGetter(p -> p.maxRadius)
        ).apply(instance, AnnulusSpreadStructurePlacement::new);
    });

    private final int spacing;
    private final int separation;
    private final double minRadius;
    private final double maxRadius;
    private final double minRadiusSq;
    private final double maxRadiusSq;

    public AnnulusSpreadStructurePlacement(Vec3i locateOffset,
                                           FrequencyReductionMethod frequencyReductionMethod,
                                           float frequency,
                                           int salt,
                                           Optional<ExclusionZone> exclusionZone,
                                           int spacing,
                                           int separation,
                                           double minRadius,
                                           double maxRadius) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone);
        if (separation >= spacing) {
            throw new IllegalArgumentException("separation must be less than spacing");
        }
        this.spacing = spacing;
        this.separation = separation;
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.minRadiusSq = minRadius * minRadius;
        this.maxRadiusSq = maxRadius * maxRadius;
    }

    public AnnulusSpreadStructurePlacement(int spacing, int separation, double minRadius, double maxRadius, int salt) {
        this(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1.0F, salt, Optional.empty(), spacing, separation, minRadius, maxRadius);
    }

    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
        double cx = (chunkX << 4) + 8.0;
        double cz = (chunkZ << 4) + 8.0;
        double r2 = cx * cx + cz * cz;
        // 先用环带平方距离快速剪枝，避免在无效区域构造随机源
        if (r2 < minRadiusSq || r2 > maxRadiusSq) {
            return false;
        }
        return isGridSelected(state.getLevelSeed(), chunkX, chunkZ, spacing, separation, salt());
    }

    public static boolean isGridSelected(long levelSeed, int chunkX, int chunkZ, int spacing, int separation, int salt) {
        int regionX = Math.floorDiv(chunkX, spacing);
        int regionZ = Math.floorDiv(chunkZ, spacing);
        int range = spacing - separation;
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureWithSalt(levelSeed, regionX, regionZ, salt);
        int targetX = regionX * spacing + random.nextInt(range);
        int targetZ = regionZ * spacing + random.nextInt(range);
        return chunkX == targetX && chunkZ == targetZ;
    }

    @Override
    public StructurePlacementType<?> type() {
        return PenglaiWorldgenRegistries.ANNULUS_SPREAD_PLACEMENT.get();
    }
}
