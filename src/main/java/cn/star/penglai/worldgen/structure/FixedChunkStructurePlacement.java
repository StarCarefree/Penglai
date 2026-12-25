package cn.star.penglai.worldgen.structure;

import cn.star.penglai.registry.PenglaiWorldgenRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

import java.util.Optional;

public final class FixedChunkStructurePlacement extends StructurePlacement {
    public static final MapCodec<FixedChunkStructurePlacement> CODEC = RecordCodecBuilder.mapCodec(instance ->
            placementCodec(instance).and(instance.group(
                    Codec.INT.fieldOf("chunk_x").forGetter(p -> p.chunkX),
                    Codec.INT.fieldOf("chunk_z").forGetter(p -> p.chunkZ)
            )).apply(instance, FixedChunkStructurePlacement::new)
    );

    private final int chunkX;
    private final int chunkZ;

    public FixedChunkStructurePlacement(Vec3i locateOffset,
                                        FrequencyReductionMethod frequencyReductionMethod,
                                        float frequency,
                                        int salt,
                                        Optional<ExclusionZone> exclusionZone,
                                        int chunkX,
                                        int chunkZ) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone);
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }

    public FixedChunkStructurePlacement(int chunkX, int chunkZ, int salt) {
        this(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1.0F, salt, Optional.empty(), chunkX, chunkZ);
    }

    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int x, int z) {
        return x == chunkX && z == chunkZ;
    }

    @Override
    public StructurePlacementType<?> type() {
        return PenglaiWorldgenRegistries.FIXED_CHUNK_PLACEMENT.get();
    }
}
