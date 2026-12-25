package cn.star.penglai.worldgen.structure;

import cn.star.penglai.registry.PenglaiWorldgenRegistries;
import cn.star.penglai.worldgen.structure.palace.PalaceChunkPlacer;
import cn.star.penglai.worldgen.structure.palace.PalaceCourtyardBuilder;
import cn.star.penglai.worldgen.structure.palace.PalaceFoundation;
import cn.star.penglai.worldgen.structure.palace.PalaceGateGalleryBuilder;
import cn.star.penglai.worldgen.structure.palace.PalaceLayout;
import cn.star.penglai.worldgen.structure.palace.PalaceMainHallBuilder;
import cn.star.penglai.worldgen.structure.palace.PalaceWingsBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class ImmortalPalacePiece extends StructurePiece {
    private static final int HALF_X = PalaceLayout.HALF_X;
    private static final int HALF_Z = PalaceLayout.HALF_Z;
    private static final int HEIGHT = PalaceLayout.HEIGHT;

    public ImmortalPalacePiece(int cx, int baseY, int cz) {
        super(PenglaiWorldgenRegistries.IMMORTAL_PALACE_PIECE.get(), 0,
                new BoundingBox(cx - HALF_X, baseY - 16, cz - HALF_Z, cx + HALF_X, baseY + HEIGHT, cz + HALF_Z));
    }

    public ImmortalPalacePiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.IMMORTAL_PALACE_PIECE.get(), tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int cx = boundingBox.minX() + HALF_X;
        int baseY = boundingBox.minY() + 16;
        int cz = boundingBox.minZ() + HALF_Z;
        PalaceChunkPlacer placer = new PalaceChunkPlacer(level, box, cx, baseY, cz);
        PalaceFoundation.build(placer);
        PalaceGateGalleryBuilder.build(placer);
        PalaceMainHallBuilder.build(placer);
        PalaceWingsBuilder.build(placer);
        PalaceCourtyardBuilder.build(placer);
    }
}
