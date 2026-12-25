package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.registry.PenglaiWorldgenRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class InheritanceSteleRuinPiece extends StructurePiece {
    private static final int HALF = 5;
    private static final int HEIGHT = 12;

    private final Rotation rotation;

    public InheritanceSteleRuinPiece(int cx, int baseY, int cz) {
        this(cx, baseY, cz, Rotation.NONE);
    }

    public InheritanceSteleRuinPiece(int cx, int baseY, int cz, Rotation rotation) {
        super(PenglaiWorldgenRegistries.INHERITANCE_STELE_RUIN_PIECE.get(), 0,
                new BoundingBox(cx - HALF, baseY - 14, cz - HALF, cx + HALF, baseY + HEIGHT, cz + HALF));
        this.rotation = rotation;
    }

    public InheritanceSteleRuinPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.INHERITANCE_STELE_RUIN_PIECE.get(), tag);
        this.rotation = PenglaiBuildKit.readRotation(tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Rot", rotation.ordinal());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int baseY = boundingBox.minY() + 14;
        int cx = boundingBox.minX() + HALF;
        int cz = boundingBox.minZ() + HALF;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState stone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState mossy = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState cracked = PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState jadeBlock = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get().defaultBlockState();
        BlockState pillar = PenglaiJadeBlocks.WHITE_JADE_PILLAR.get().defaultBlockState();
        BlockState steleWall = PenglaiJadeBlocks.CELADON_JADE_STELE_WALL.get().defaultBlockState();
        BlockState chiseled = PenglaiJadeBlocks.CHISELED_WHITE_JADE.get().defaultBlockState();
        BlockState jadeLamp = PenglaiJadeBlocks.JADE_LAMP.get().defaultBlockState();
        BlockState starStone = PenglaiTileBlocks.EXTINGUISHED_STAR_STONE.get().defaultBlockState();
        BlockState carpet = Blocks.CYAN_CARPET.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int lx = -HALF; lx <= HALF; lx++) {
            for (int lz = -HALF; lz <= HALF; lz++) {
                int ax = Math.abs(lx);
                int az = Math.abs(lz);
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, lz, -1, 14,
                        PenglaiBuildKit.weathered(lx, -1, lz, stone, mossy, cracked));
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, lx, HEIGHT, lz, air);
                boolean bladeLine = (lx == 0 || lz == 0) && Math.max(ax, az) <= 4;
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz,
                        bladeLine ? starStone : PenglaiBuildKit.weathered(lx, 0, lz, stone, mossy, cracked));
                if (ax <= 3 && az <= 3) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz,
                            bladeLine ? steleWall : ((ax == 3 || az == 3) ? stone : jadeBlock));
                }
            }
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, 3,
                PenglaiBuildKit.stair(PenglaiTileBlocks.BLUESTONE_STAIRS.get(), Direction.NORTH, Half.BOTTOM));

        int[][] corners = {{-4, -4, 6}, {4, -4, 3}, {-4, 4, 2}, {4, 4, 4}};
        for (int[] c : corners) {
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, c[0], 1, c[1], c[0], c[2], c[1], pillar);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, c[0], c[2] + 1, c[1],
                    PenglaiBuildKit.slab(PenglaiJadeBlocks.WHITE_JADE_SLAB.get(), SlabType.BOTTOM));
        }

        for (int lx = -1; lx <= 1; lx++) {
            for (int ly = 2; ly <= 7; ly++) {
                boolean border = lx == -1 || lx == 1 || ly == 2 || ly == 7;
                BlockState st;
                if (border) {
                    st = steleWall;
                } else if (ly == 5) {
                    st = jadeLamp;
                } else if (ly == 4 || ly == 6) {
                    st = chiseled;
                } else {
                    st = stone;
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, ly, -1, st);
            }
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 8, -1,
                PenglaiBuildKit.slab(PenglaiTileBlocks.CELADON_TILE_SLAB.get(), SlabType.BOTTOM));

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, 1, carpet);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 2, 2, chiseled);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 3, 2, PenglaiBuildKit.jadeLantern(false));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 2, 2, chiseled);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 3, 2, PenglaiBuildKit.jadeLantern(false));
    }
}
