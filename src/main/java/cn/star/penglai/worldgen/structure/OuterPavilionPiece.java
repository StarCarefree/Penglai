package cn.star.penglai.worldgen.structure;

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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class OuterPavilionPiece extends StructurePiece {
    private static final int HALF = 5;
    private static final int FOUNDATION_DEPTH = 12;
    private static final int HEIGHT = 11;

    private final Rotation rotation;

    public OuterPavilionPiece(int cx, int baseY, int cz) {
        this(cx, baseY, cz, Rotation.NONE);
    }

    public OuterPavilionPiece(int cx, int baseY, int cz, Rotation rotation) {
        super(PenglaiWorldgenRegistries.OUTER_PAVILION_PIECE.get(), 0,
                new BoundingBox(cx - HALF, baseY - FOUNDATION_DEPTH, cz - HALF, cx + HALF, baseY + HEIGHT, cz + HALF));
        this.rotation = rotation;
    }

    public OuterPavilionPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.OUTER_PAVILION_PIECE.get(), tag);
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
        int cx = boundingBox.minX() + HALF;
        int cz = boundingBox.minZ() + HALF;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState rammedEarth = PenglaiRusticBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState flagstone = PenglaiRusticBlocks.SEA_WORN_FLAGSTONE.get().defaultBlockState();
        BlockState bambooPlanks = PenglaiRusticBlocks.SEASONED_BAMBOO_PLANKS.get().defaultBlockState();
        BlockState bambooLattice = PenglaiRusticBlocks.BAMBOO_LATTICE.get().defaultBlockState();
        BlockState plasterWall = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState plasterTrim = PenglaiRusticBlocks.LIME_PLASTER_TRIM.get().defaultBlockState();
        BlockState thatchBlock = PenglaiRusticBlocks.REED_THATCH_BLOCK.get().defaultBlockState();
        BlockState pineLog = PenglaiNatureBlocks.AZURE_PINE_LOG.get().defaultBlockState();
        BlockState pinePlanks = PenglaiNatureBlocks.AZURE_PINE_PLANKS.get().defaultBlockState();
        BlockState pineSlabBot = PenglaiBuildKit.slab(PenglaiNatureBlocks.AZURE_PINE_SLAB.get(), SlabType.BOTTOM);
        BlockState pineSlabTop = PenglaiBuildKit.slab(PenglaiNatureBlocks.AZURE_PINE_SLAB.get(), SlabType.TOP);
        BlockState mossyStone = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState inkSlabBot = PenglaiBuildKit.slab(PenglaiSlateBlocks.INK_TILE_SLAB.get(), SlabType.BOTTOM);
        BlockState air = Blocks.AIR.defaultBlockState();

        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -4, 1, -4, 4, HEIGHT - 1, 4, air);

        // 夯土与潮蚀青石台基
        for (int lx = -3; lx <= 3; lx++) {
            for (int lz = -3; lz <= 3; lz++) {
                boolean rim = Math.abs(lx) == 3 || Math.abs(lz) == 3;
                BlockState sub = rim
                        ? ((PenglaiBuildKit.posHash(lx, -1, lz) & 3) == 0 ? mossyStone : flagstone)
                        : rammedEarth;
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                        lx, lz, -1, FOUNDATION_DEPTH, sub);
                BlockState floor;
                if (rim) {
                    floor = flagstone;
                } else if (Math.abs(lx) <= 1 && Math.abs(lz) <= 1) {
                    floor = bambooPlanks;
                } else {
                    floor = rammedEarth;
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, floor);
            }
        }
        // 南向夯土踏步
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                    lx, 4, -1, FOUNDATION_DEPTH, rammedEarth);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, 4,
                    PenglaiBuildKit.stair(PenglaiRusticBlocks.RAMMED_EARTH_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        }

        // 四根青冥仙松立柱与顶圈梁
        for (int sx : new int[]{-3, 3}) {
            for (int sz : new int[]{-3, 3}) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, sx, 1, sz, sx, 4, sz, pineLog);
            }
        }
        for (int i = -2; i <= 2; i++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 4, -3, pinePlanks);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 4, 3, pinePlanks);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 4, i, pinePlanks);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 4, i, pinePlanks);
        }

        // 三面素朴栏基、美人靠与熟竹花格；南面敞开加木雀替
        for (int lx = -2; lx <= 2; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, -3,
                    PenglaiBuildKit.wall(PenglaiRusticBlocks.RAMMED_EARTH_WALL.get(),
                            false, false, lx < 2, lx > -2, Math.abs(lx) == 2));
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 2, -3, bambooLattice);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 2, -3, bambooLattice);
        for (int lz = -2; lz <= 2; lz++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 1, lz, pineSlabBot);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 1, lz, pineSlabBot);
        }
        for (int sz : new int[]{-2, 2}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 2, sz, pineFence(false, false, false, false));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 3, sz, pineFence(false, false, false, false));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 2, sz, pineFence(false, false, false, false));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 3, sz, pineFence(false, false, false, false));
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 1, 3, pineFence(false, false, false, true));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 1, 3, pineFence(false, false, true, false));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 3, 3,
                PenglaiBuildKit.stair(PenglaiNatureBlocks.AZURE_PINE_STAIRS.get(), Direction.WEST, Half.TOP));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 3, 3,
                PenglaiBuildKit.stair(PenglaiNatureBlocks.AZURE_PINE_STAIRS.get(), Direction.EAST, Half.TOP));

        // 亭心横梁与素竹挂灯
        for (int lx = -2; lx <= 2; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 0, pineSlabTop);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 4, 0,
                PenglaiRusticBlocks.BAMBOO_LANTERN.get().defaultBlockState().setValue(LanternBlock.HANGING, true));

        // 茅草主坡 + 黛瓦飞檐/正脊歇山顶
        BlockState eaveN = reedEave(Direction.NORTH);
        BlockState eaveS = reedEave(Direction.SOUTH);
        BlockState eaveW = reedEave(Direction.WEST);
        BlockState eaveE = reedEave(Direction.EAST);
        BlockState stairS = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.SOUTH, Half.BOTTOM);
        BlockState stairN = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.NORTH, Half.BOTTOM);
        BlockState stairE = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.EAST, Half.BOTTOM);
        BlockState stairW = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.WEST, Half.BOTTOM);

        for (int i = -3; i <= 3; i++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 4, -4, eaveN);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 4, 4, eaveS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 4, i, eaveW);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 4, i, eaveE);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 4, -4, inkEave(Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 4, -4, inkEave(Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 4, 4, inkEave(Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 4, 4, inkEave(Direction.SOUTH));

        for (int i = -2; i <= 2; i++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 5, -3, stairS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 5, 3, stairN);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 5, i, stairE);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 5, i, stairW);
        }
        for (int sx : new int[]{-3, 3}) {
            for (int sz : new int[]{-3, 3}) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 5, sz, inkSlabBot);
            }
        }
        for (int lx = -2; lx <= 2; lx++) {
            for (int lz = -2; lz <= 2; lz++) {
                if (Math.abs(lx) == 2 || Math.abs(lz) == 2) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, lz, thatchBlock);
                }
            }
        }

        // 歇山收腰层：南北茅草坡面 + 东西竹格栅/粉墙山花
        for (int lx = -2; lx <= 2; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, -2, stairS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, 2, stairN);
        }
        for (int sx : new int[]{-2, 2}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 6, -1, plasterTrim);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 6, 0, bambooLattice);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 6, 1, plasterTrim);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 7, 0, plasterWall);
        }
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, -1, thatchBlock);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, 1, thatchBlock);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, 0, thatchBlock);
        }

        // 上坡与黛瓦正脊
        for (int lx = -3; lx <= 3; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, -1, stairS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, 1, stairN);
        }
        BlockState ridgeNS = PenglaiSlateBlocks.SLATE_RIDGE_TILE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        for (int lx = -2; lx <= 2; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 8, 0, ridgeNS);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 8, 0, inkSlabBot);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 8, 0, inkSlabBot);

        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                -2, 1, -2, Direction.SOUTH, PenglaiStructures.LOOT_OUTER_PAVILION);
    }

    private static BlockState reedEave(Direction facing) {
        return PenglaiRusticBlocks.REED_THATCH_EAVE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, facing);
    }

    private static BlockState inkEave(Direction facing) {
        return PenglaiSlateBlocks.INK_TILE_EAVE.get().defaultBlockState()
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
