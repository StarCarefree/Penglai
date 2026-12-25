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

public final class SunkenCorridorRuinPiece extends StructurePiece {
    private static final int HALF_X = 9;
    private static final int HALF_Z = 5;
    private static final int BOUND_HALF = Math.max(HALF_X, HALF_Z);
    private static final int HEIGHT = 11;

    private final Rotation rotation;

    public SunkenCorridorRuinPiece(int cx, int seaLevel, int cz) {
        this(cx, seaLevel, cz, Rotation.NONE);
    }

    public SunkenCorridorRuinPiece(int cx, int seaLevel, int cz, Rotation rotation) {
        super(PenglaiWorldgenRegistries.SUNKEN_CORRIDOR_RUIN_PIECE.get(), 0,
                new BoundingBox(cx - BOUND_HALF, seaLevel - 16, cz - BOUND_HALF, cx + BOUND_HALF, seaLevel + HEIGHT, cz + BOUND_HALF));
        this.rotation = rotation;
    }

    public SunkenCorridorRuinPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.SUNKEN_CORRIDOR_RUIN_PIECE.get(), tag);
        this.rotation = PenglaiBuildKit.readRotation(tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Rot", rotation.ordinal());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int baseY = boundingBox.minY() + 16;
        int cx = boundingBox.minX() + BOUND_HALF;
        int cz = boundingBox.minZ() + BOUND_HALF;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState jadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState jadeBlock = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get().defaultBlockState();
        BlockState pillar = PenglaiJadeBlocks.WHITE_JADE_PILLAR.get().defaultBlockState();
        BlockState mossy = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState lily = Blocks.LILY_PAD.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int lx = -HALF_X; lx <= HALF_X; lx++) {
            for (int lz = -1; lz <= 1; lz++) {
                boolean broken = Math.abs(lx) >= 5 && (PenglaiBuildKit.posHash(lx, 1, lz) % 4 == 0);
                if (!broken) {
                    boolean edge = Math.abs(lz) == 1;
                    BlockState deck = edge ? PenglaiBuildKit.slab(PenglaiJadeBlocks.WHITE_JADE_SLAB.get(), SlabType.TOP) : jadeBricks;
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, deck);
                }
            }
        }

        for (int lx = -3; lx <= 3; lx++) {
            for (int lz = -3; lz <= 3; lz++) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, jadeBlock);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz,
                        (Math.abs(lx) == 3 || Math.abs(lz) == 3) ? jadeBricks : jadeBlock);
            }
        }
        for (int lz = -1; lz <= 1; lz++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 2, lz,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 2, lz,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.WEST, Half.BOTTOM));
        }

        int[][] piers = {{-8, -1}, {-8, 1}, {-5, -1}, {-5, 1}, {5, -1}, {5, 1}, {8, -1}, {8, 1},
                {-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        for (int[] p : piers) {
            PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, p[0], p[1], 0, 16, mossy);
        }

        for (int sx : new int[]{-3, 3}) {
            for (int sz : new int[]{-3, 3}) {
                int top = (sx > 0 && sz > 0) ? 5 : 6;
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, sx, 3, sz, sx, top, sz, pillar);
            }
        }
        PenglaiBuildKit.buildCeladonPagodaRoof(level, box, pos, cx, baseY, cz, rotation, 7, 4);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 1, 7, 1, 5, 11, 5, air);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 6, -2, PenglaiBuildKit.jadeLantern(true));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 6, -2, PenglaiBuildKit.jadeLantern(true));

        int[][] lilies = {{-6, -3}, {-4, -4}, {-2, -4}, {1, -4}};
        for (int[] l : lilies) {
            int wx = PenglaiBuildKit.wx(cx, l[0], l[1], rotation);
            int wz = PenglaiBuildKit.wz(cz, l[0], l[1], rotation);
            if (box.isInside(wx, baseY + 1, wz) && level.getBlockState(pos.set(wx, baseY + 1, wz)).isAir()) {
                level.setBlock(pos, lily, 2);
            }
        }

        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                -2, 3, -2, Direction.SOUTH, PenglaiStructures.LOOT_SUNKEN_CORRIDOR_RUIN);
    }
}
