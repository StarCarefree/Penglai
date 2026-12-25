package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.registry.PenglaiWorldgenRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class OuterHermitCottagePiece extends StructurePiece {
    private static final int BOUND_HALF = 8;
    private static final int FOUNDATION_DEPTH = 14;
    private static final int HEIGHT = 11;

    private final Rotation rotation;

    public OuterHermitCottagePiece(int centerX, int baseY, int centerZ) {
        this(centerX, baseY, centerZ, Rotation.NONE);
    }

    public OuterHermitCottagePiece(int centerX, int baseY, int centerZ, Rotation rotation) {
        super(PenglaiWorldgenRegistries.OUTER_HERMIT_COTTAGE_PIECE.get(), 0,
                new BoundingBox(centerX - BOUND_HALF, baseY - FOUNDATION_DEPTH, centerZ - BOUND_HALF,
                        centerX + BOUND_HALF, baseY + HEIGHT, centerZ + BOUND_HALF));
        this.rotation = rotation;
    }

    public OuterHermitCottagePiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.OUTER_HERMIT_COTTAGE_PIECE.get(), tag);
        this.rotation = PenglaiBuildKit.readRotation(tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Rot", rotation.ordinal());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int baseY = boundingBox.minY() + FOUNDATION_DEPTH;
        int cx = boundingBox.minX() + BOUND_HALF;
        int cz = boundingBox.minZ() + BOUND_HALF;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState rammedEarth = PenglaiRusticBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState plasterWall = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState plasterTrim = PenglaiRusticBlocks.LIME_PLASTER_TRIM.get().defaultBlockState();
        BlockState thatchBlock = PenglaiRusticBlocks.REED_THATCH_BLOCK.get().defaultBlockState();
        BlockState bambooPlanks = PenglaiRusticBlocks.SEASONED_BAMBOO_PLANKS.get().defaultBlockState();
        BlockState bambooLattice = PenglaiRusticBlocks.BAMBOO_LATTICE.get().defaultBlockState();
        BlockState flagstone = PenglaiRusticBlocks.SEA_WORN_FLAGSTONE.get().defaultBlockState();
        BlockState steppingStone = PenglaiRusticBlocks.STONE_STEPPING_SLAB.get().defaultBlockState();
        BlockState pineLogY = PenglaiNatureBlocks.AZURE_PINE_LOG.get().defaultBlockState();
        BlockState pineLogX = PenglaiBuildKit.pillar(PenglaiNatureBlocks.AZURE_PINE_LOG.get(), Direction.Axis.X);
        BlockState mossSoil = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
        BlockState bluestone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState mossyStone = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 清空草庐与门前小院上方空间
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -6, 1, -5, 6, HEIGHT - 1, 3, air);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -4, 0, 3, 4, 7, 7, air);

        // 主屋夯土与潮蚀青石台基
        for (int lx = -5; lx <= 5; lx++) {
            for (int lz = -4; lz <= 2; lz++) {
                boolean rim = Math.abs(lx) == 5 || lz == -4 || lz == 2;
                BlockState foundation = rim
                        ? ((PenglaiBuildKit.posHash(lx, -1, lz) & 3) == 0 ? mossyStone : flagstone)
                        : rammedEarth;
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                        lx, lz, -1, FOUNDATION_DEPTH, foundation);
                BlockState floor = rim ? flagstone : bambooPlanks;
                if (lz == 2 && Math.abs(lx) <= 1) {
                    floor = (PenglaiBuildKit.posHash(lx, 0, lz) & 3) == 0 ? bluestone : flagstone;
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, floor);
            }
        }

        // 门前素朴小院与汀步石径，向下夯实防悬空
        for (int lx = -4; lx <= 4; lx++) {
            for (int lz = 3; lz <= 7; lz++) {
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                        lx, lz, -2, FOUNDATION_DEPTH - 1, rammedEarth);
                BlockState yardGround = (PenglaiBuildKit.posHash(lx, -1, lz) & 3) == 0
                        ? Blocks.GRASS_BLOCK.defaultBlockState()
                        : mossSoil;
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, -1, lz, yardGround);
            }
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 0, 3,
                PenglaiBuildKit.slab(PenglaiRusticBlocks.RAMMED_EARTH_SLAB.get(), SlabType.BOTTOM));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 0, 3,
                PenglaiBuildKit.stair(PenglaiRusticBlocks.RAMMED_EARTH_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 0, 3,
                PenglaiBuildKit.stair(PenglaiRusticBlocks.RAMMED_EARTH_STAIRS.get(), Direction.NORTH, Half.BOTTOM));

        int[][] steppingPath = {{-1, 4}, {0, 5}, {1, 6}, {0, 7}};
        for (int[] step : steppingPath) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, step[0], 0, step[1], steppingStone);
        }

        // 前院低矮竹木篱与海畔芦苇、雾百合点缀
        for (int lz = 3; lz <= 6; lz++) {
            boolean end = lz == 6;
            BlockState fence = pineFence(lz > 3, lz < 6, false, false);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 0, lz, end ? pineLogY : fence);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 0, lz, end ? pineLogY : fence);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 0, 6, pineFence(false, false, false, true));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 0, 6, pineFence(false, false, true, false));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 0, 4,
                PenglaiFloraBlocks.COASTAL_REED.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 0, 5,
                PenglaiFloraBlocks.COASTAL_REED.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 0, 5,
                PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 0, 4,
                PenglaiNatureBlocks.SPIRIT_ORCHID.get().defaultBlockState());

        // 夯土墙裙 + 素白粉墙 + 粉墙饰边
        for (int lx = -4; lx <= 4; lx++) {
            for (int lz : new int[]{-3, 1}) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, rammedEarth);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz, plasterWall);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz, plasterWall);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, lz, plasterTrim);
            }
        }
        for (int lz = -2; lz <= 0; lz++) {
            for (int lx : new int[]{-4, 4}) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, rammedEarth);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz, plasterWall);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz, plasterWall);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, lz, plasterTrim);
            }
        }

        // 木构立柱与东西人字山墙
        int[][] pillars = {{-4, -3}, {0, -3}, {4, -3}, {-4, 1}, {4, 1}};
        for (int[] p : pillars) {
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, p[0], 1, p[1], p[0], 4, p[1], pineLogY);
        }
        for (int sx : new int[]{-4, 4}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 5, -2, plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 5, -1, pineLogY);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 5, 0, plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 6, -1, plasterTrim);
        }

        // 熟竹格栅窗与南向竹门
        for (int wx : new int[]{-3, -2, 2, 3}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, wx, 2, 1, bambooLattice);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 2, -3, bambooLattice);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 2, -3, bambooLattice);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 2, -1, bambooLattice);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 2, -1, bambooLattice);

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 1, 1, pineLogY);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 2, 1, pineLogY);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 1, 1, pineLogY);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 2, 1, pineLogY);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 3, 1, bambooPlanks);
        BlockState doorLower = Blocks.BAMBOO_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
                .setValue(DoorBlock.OPEN, false);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, 1, doorLower);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, 1,
                doorLower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        // 屋脊横檩、室内通长中梁与南向门廊檐檩
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -5, 7, -1, 5, 7, -1, pineLogX);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -3, 5, -1, 3, 5, -1, pineLogX);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -5, 4, 2, 5, 4, 2,
                PenglaiBuildKit.slab(PenglaiNatureBlocks.AZURE_PINE_SLAB.get(), SlabType.TOP));

        // 茅草人字悬山顶 + REED_THATCH_EAVE 挑檐 + 端头少量黛瓦收边
        BlockState eaveNorth = reedEave(Direction.NORTH);
        BlockState eaveSouth = reedEave(Direction.SOUTH);
        BlockState thatchStairS = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.SOUTH, Half.BOTTOM);
        BlockState thatchStairN = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.NORTH, Half.BOTTOM);
        BlockState thatchSlabTop = PenglaiBuildKit.slab(PenglaiRusticBlocks.REED_THATCH_SLAB.get(), SlabType.TOP);
        BlockState thatchSlabBot = PenglaiBuildKit.slab(PenglaiRusticBlocks.REED_THATCH_SLAB.get(), SlabType.BOTTOM);
        BlockState inkSlabBot = PenglaiBuildKit.slab(PenglaiSlateBlocks.INK_TILE_SLAB.get(), SlabType.BOTTOM);

        for (int lx = -5; lx <= 5; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, -5, eaveNorth);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, 3, eaveSouth);
        }
        for (int sx : new int[]{-6, 6}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 4, -4, thatchSlabTop);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 4, 2, thatchSlabTop);
        }
        for (int lx = -6; lx <= 6; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -4, thatchStairS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 2, thatchStairN);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, -3, thatchStairS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, 1, thatchStairN);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, -2, thatchStairS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, 0, thatchStairN);

            boolean gableEnd = Math.abs(lx) == 6;
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 8, -1, gableEnd ? inkSlabBot : thatchSlabBot);
            if (!gableEnd) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -3, thatchBlock);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 1, thatchBlock);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, -2, thatchBlock);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, 0, thatchBlock);
            }
        }

        // 三盏素竹挂灯（门廊两侧 + 室内中梁）
        BlockState hangingLantern = bambooLantern(true);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 3, 2, hangingLantern);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 3, 2, hangingLantern);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 4, -1, hangingLantern);

        // 室内陈设：素布睡榻、竹几、朴素丹灶、药架与补给箱
        BlockState bedFoot = Blocks.BROWN_BED.defaultBlockState()
                .setValue(BedBlock.FACING, Direction.NORTH)
                .setValue(BedBlock.PART, BedPart.FOOT);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 1, -1, bedFoot);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 1, -2,
                bedFoot.setValue(BedBlock.PART, BedPart.HEAD));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 1, -2, bambooPlanks);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 2, -2, Blocks.POTTED_FERN.defaultBlockState());

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 1, -2,
                Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 1, -2, Blocks.CAULDRON.defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 1, -1, Blocks.DECORATED_POT.defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 1, 0, Blocks.BOOKSHELF.defaultBlockState());

        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                -3, 1, 0, Direction.EAST, PenglaiStructures.LOOT_OUTER_HERMIT_COTTAGE);
    }

    private static BlockState bambooLantern(boolean hanging) {
        return PenglaiRusticBlocks.BAMBOO_LANTERN.get().defaultBlockState()
                .setValue(LanternBlock.HANGING, hanging);
    }

    private static BlockState reedEave(Direction facing) {
        return PenglaiRusticBlocks.REED_THATCH_EAVE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, facing);
    }

    private static BlockState pineFence(boolean n, boolean s, boolean e, boolean w) {
        return PenglaiNatureBlocks.AZURE_PINE_FENCE.get().defaultBlockState()
                .setValue(FenceBlock.NORTH, n)
                .setValue(FenceBlock.SOUTH, s)
                .setValue(FenceBlock.EAST, e)
                .setValue(FenceBlock.WEST, w);
    }
}
