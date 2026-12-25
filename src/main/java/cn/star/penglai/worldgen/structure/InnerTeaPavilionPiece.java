package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.registry.PenglaiWorldgenRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class InnerTeaPavilionPiece extends StructurePiece {
    private static final int HALF = 8;
    private static final int DEPTH = 14;
    private static final int HEIGHT = 17;

    private final Rotation rotation;

    public InnerTeaPavilionPiece(int centerX, int baseY, int centerZ) {
        this(centerX, baseY, centerZ, Rotation.NONE);
    }

    public InnerTeaPavilionPiece(int centerX, int baseY, int centerZ, Rotation rotation) {
        super(PenglaiWorldgenRegistries.INNER_TEA_PAVILION_PIECE.get(), 0,
                new BoundingBox(centerX - HALF, baseY - DEPTH, centerZ - HALF,
                        centerX + HALF, baseY + HEIGHT, centerZ + HALF));
        this.rotation = rotation;
    }

    public InnerTeaPavilionPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.INNER_TEA_PAVILION_PIECE.get(), tag);
        this.rotation = PenglaiBuildKit.readRotation(tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Rot", rotation.ordinal());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int baseY = boundingBox.minY() + DEPTH;
        int cx = boundingBox.minX() + HALF;
        int cz = boundingBox.minZ() + HALF;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState slate = PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get().defaultBlockState();
        BlockState chiseledSlate = PenglaiSlateBlocks.CHISELED_SLATE_STONE.get().defaultBlockState();
        BlockState mistTile = PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get().defaultBlockState();
        BlockState inkBlock = PenglaiSlateBlocks.INK_TILE_BLOCK.get().defaultBlockState();
        BlockState plasterWall = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState nanmuPillarY = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(), Direction.Axis.Y);
        BlockState nanmuBeamX = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.X);
        BlockState nanmuBeamZ = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.Z);
        BlockState nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get().defaultBlockState();
        BlockState nanmuPanel = PenglaiTimberBlocks.CARVED_NANMU_PANEL.get().defaultBlockState();
        BlockState nanmuFence = PenglaiTimberBlocks.AGED_NANMU_FENCE.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        Block slateStairs = PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get();
        Block inkStairs = PenglaiSlateBlocks.INK_TILE_STAIRS.get();
        Block inkSlab = PenglaiSlateBlocks.INK_TILE_SLAB.get();

        // 八角双层青灰石台基与净空
        for (int lx = -6; lx <= 6; lx++) {
            for (int lz = -6; lz <= 6; lz++) {
                int ax = Math.abs(lx);
                int az = Math.abs(lz);
                if (ax + az <= 10) {
                    PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, lx, HEIGHT, lz, air);
                }
                if (ax <= 5 && az <= 5 && ax + az <= 8) {
                    PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, lz, -1, DEPTH, slate);
                    boolean octCorner = (ax == 5 && az == 3) || (ax == 3 && az == 5);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz,
                            octCorner ? chiseledSlate : slate);
                }
                if (ax <= 4 && az <= 4 && ax + az <= 6) {
                    boolean innerEdge = ax == 4 || az == 4 || ax + az == 6;
                    boolean centerFloor = ax <= 2 && az <= 2;
                    BlockState topState;
                    if (ax == 4 && az == 2 || ax == 2 && az == 4) {
                        topState = chiseledSlate;
                    } else if (innerEdge) {
                        topState = slate;
                    } else if (centerFloor) {
                        topState = nanmuPlanks;
                    } else {
                        topState = mistTile;
                    }
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, topState);
                }
            }
        }

        // 南主阶与北东西三向单步青石踏阶
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, 5,
                    PenglaiBuildKit.stair(slateStairs, Direction.NORTH, Half.BOTTOM));
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, -5,
                PenglaiBuildKit.stair(slateStairs, Direction.SOUTH, Half.BOTTOM));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 1, 0,
                PenglaiBuildKit.stair(slateStairs, Direction.EAST, Half.BOTTOM));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 1, 0,
                PenglaiBuildKit.stair(slateStairs, Direction.WEST, Half.BOTTOM));

        // 八角古楠木柱阵（八柱落于八角台基顶角）
        int[][] octCols = {
                {-2, -4}, {2, -4}, {-4, -2}, {4, -2},
                {-4, 2}, {4, 2}, {-2, 4}, {2, 4}
        };
        for (int[] col : octCols) {
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, col[0], 2, col[1], col[0], 5, col[1], nanmuPillarY);
        }

        // 斜向角壁与北面茶屏回纹窗棂、东西低栏与回纹挂落
        int[][] diagWalls = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        Direction[] diagFacing = {Direction.NORTH, Direction.NORTH, Direction.SOUTH, Direction.SOUTH};
        for (int i = 0; i < diagWalls.length; i++) {
            int dx = diagWalls[i][0];
            int dz = diagWalls[i][1];
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, dx, 2, dz, nanmuPanel);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, dx, 3, dz,
                    facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), diagFacing[i]));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, dx, 4, dz,
                    facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), diagFacing[i]));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, dx, 5, dz, nanmuPillarY);
        }
        for (int i = -1; i <= 1; i++) {
            // 北面挡风回纹花窗壁
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 2, -4, nanmuPanel);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 3, -4,
                    facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.SOUTH));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 4, -4,
                    facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.SOUTH));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 5, -4, nanmuBeamX);
            // 南入口额枋
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 5, 4, nanmuBeamX);
            // 东西通透听风低栏与上挂落
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 2, i, nanmuFence);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 4, i,
                    facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.WEST));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 5, i, nanmuBeamZ);

            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 2, i, nanmuFence);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 4, i,
                    facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.EAST));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 5, i, nanmuBeamZ);
        }

        // 下檐四向古楠斗拱外挑
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 5, -5,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 5, 5,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 5, 0,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 5, 0,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.EAST));

        // 第一重檐：宽展八角黛瓦下檐（ly = 6..7）
        for (int lx = -6; lx <= 6; lx++) {
            for (int lz = -6; lz <= 6; lz++) {
                int ax = Math.abs(lx);
                int az = Math.abs(lz);
                if (ax + az > 9) {
                    continue;
                }
                if (az == 6 && ax <= 3) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, lz,
                            PenglaiBuildKit.stair(inkStairs, lz < 0 ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM));
                } else if (ax == 6 && az <= 3) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, lz,
                            PenglaiBuildKit.stair(inkStairs, lx < 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM));
                } else if (ax + az == 9) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, lz,
                            PenglaiBuildKit.slab(inkSlab, SlabType.TOP));
                } else if (ax == 5 && az <= 3) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, lz,
                            PenglaiBuildKit.stair(inkStairs, lx < 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM));
                } else if (az == 5 && ax <= 3) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, lz,
                            PenglaiBuildKit.stair(inkStairs, lz < 0 ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM));
                } else if (ax + az == 8 && ax <= 5 && az <= 5) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, lz,
                            PenglaiBuildKit.slab(inkSlab, SlabType.BOTTOM));
                } else if (ax <= 4 && az <= 4 && ax + az <= 7 && (ax >= 3 || az >= 3)) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, lz, inkBlock);
                }
            }
        }
        // 下檐八角外挑黛瓦飞檐
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 6, -6,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 6, -6,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 6, 6,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 6, 6,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 6, -4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 6, 4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 6, 6, -4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 6, 6, 4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));

        // 重檐中腰明层（收分方亭鼓座 + 粉墙回纹高窗 + 额枋）
        for (int sx : new int[]{-3, 3}) {
            for (int sz : new int[]{-3, 3}) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, sx, 8, sz, sx, 9, sz, nanmuPillarY);
            }
        }
        for (int i = -2; i <= 2; i++) {
            boolean mid = Math.abs(i) <= 1;
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 8, -3,
                    mid ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.NORTH) : plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 8, 3,
                    mid ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.SOUTH) : plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 8, i,
                    mid ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.WEST) : plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 8, i,
                    mid ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.EAST) : plasterWall);

            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 9, -3, nanmuBeamX);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 9, 3, nanmuBeamX);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 9, i, nanmuBeamZ);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 9, i, nanmuBeamZ);
        }

        // 第二重檐：攒尖黛瓦上顶（ly = 10..15）
        for (int layer = 0; layer <= 3; layer++) {
            int ly = 10 + layer;
            int span = 4 - layer;
            for (int i = -span; i <= span; i++) {
                if (Math.abs(i) < span) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, ly, -span,
                            PenglaiBuildKit.stair(inkStairs, Direction.SOUTH, Half.BOTTOM));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, ly, span,
                            PenglaiBuildKit.stair(inkStairs, Direction.NORTH, Half.BOTTOM));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -span, ly, i,
                            PenglaiBuildKit.stair(inkStairs, Direction.EAST, Half.BOTTOM));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, span, ly, i,
                            PenglaiBuildKit.stair(inkStairs, Direction.WEST, Half.BOTTOM));
                }
            }
            BlockState corner = layer == 0
                    ? PenglaiBuildKit.slab(inkSlab, SlabType.TOP)
                    : PenglaiBuildKit.slab(inkSlab, SlabType.BOTTOM);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -span, ly, -span, corner);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, span, ly, -span, corner);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -span, ly, span, corner);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, span, ly, span, corner);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 14, 0, inkBlock);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 15, 0,
                facing(PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(), Direction.SOUTH));
        // 上檐四角黛瓦飞檐
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 10, -5,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 10, -5,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 10, 5,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 10, 5,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.SOUTH));

        // 亭内听风茶席：素木矮几、博山炉、素石长凳、青玉风铃与宝箱
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, 0,
                facing(PenglaiPropBlocks.SCHOLAR_LOW_TABLE.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, -2, nanmuPanel);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 3, -2,
                PenglaiPropBlocks.JADE_INCENSE_CENSER.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 2, 0,
                facing(PenglaiPropBlocks.STONE_BENCH.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 2, 0,
                facing(PenglaiPropBlocks.STONE_BENCH.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 5, 0,
                PenglaiPropBlocks.JADE_WIND_CHIME.get().defaultBlockState());

        // 南阶两侧双青石庭灯（克制布光）
        for (int lx : new int[]{-2, 2}) {
            PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, 6, -1, DEPTH, slate);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, 6, chiseledSlate);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, 6,
                    PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState());
        }

        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                -2, 2, -2, Direction.SOUTH, PenglaiStructures.LOOT_INNER_TEA_PAVILION);
    }

    private static BlockState facing(Block block, Direction dir) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, dir);
    }
}
