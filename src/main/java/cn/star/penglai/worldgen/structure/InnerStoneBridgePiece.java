package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.prop.PenglaiPropBlocks;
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

public final class InnerStoneBridgePiece extends StructurePiece {
    private static final int HALF = 11;
    private static final int DEPTH = 14;
    private static final int HEIGHT = 15;

    private final Rotation rotation;

    public InnerStoneBridgePiece(int centerX, int baseY, int centerZ) {
        this(centerX, baseY, centerZ, Rotation.NONE);
    }

    public InnerStoneBridgePiece(int centerX, int baseY, int centerZ, Rotation rotation) {
        super(PenglaiWorldgenRegistries.INNER_STONE_BRIDGE_PIECE.get(), 0,
                new BoundingBox(centerX - HALF, baseY - DEPTH, centerZ - HALF,
                        centerX + HALF, baseY + HEIGHT, centerZ + HALF));
        this.rotation = rotation;
    }

    public InnerStoneBridgePiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.INNER_STONE_BRIDGE_PIECE.get(), tag);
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
        BlockState nanmuPillarY = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(), Direction.Axis.Y);
        BlockState nanmuBeamX = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.X);
        BlockState nanmuBeamZ = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.Z);
        BlockState nanmuFence = PenglaiTimberBlocks.AGED_NANMU_FENCE.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        Block slateStairs = PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get();
        Block slateSlab = PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get();
        Block slateWall = PenglaiSlateBlocks.WEATHERED_SLATE_WALL.get();
        Block inkStairs = PenglaiSlateBlocks.INK_TILE_STAIRS.get();
        Block inkSlab = PenglaiSlateBlocks.INK_TILE_SLAB.get();

        // 清理桥身与拱孔空间，保证单孔拱桥在平地或浅谷均通透
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -9, 0, -4, 9, HEIGHT, 4, air);

        // 两端桥墩向下接地（lx = -9..-6 与 6..9）
        for (int lx = -9; lx <= 9; lx++) {
            int ax = Math.abs(lx);
            if (ax >= 6) {
                for (int lz = -3; lz <= 3; lz++) {
                    PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, lz, -1, DEPTH, slate);
                }
            }
        }

        // 单孔石拱桥体与雾青石逐级踏步
        for (int lx = -9; lx <= 9; lx++) {
            int ax = Math.abs(lx);
            Direction inward = lx < 0 ? Direction.EAST : Direction.WEST;
            Direction outward = lx < 0 ? Direction.WEST : Direction.EAST;

            for (int lz = -3; lz <= 3; lz++) {
                boolean sideEdge = Math.abs(lz) == 3;
                switch (ax) {
                    case 9 -> {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz,
                                sideEdge ? chiseledSlate : mistTile);
                    }
                    case 8 -> {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, slate);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz,
                                sideEdge ? slate : PenglaiBuildKit.stair(slateStairs, inward, Half.BOTTOM));
                    }
                    case 7 -> {
                        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, lx, 1, lz,
                                sideEdge ? slate : mistTile);
                        if (!sideEdge) {
                            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, slate);
                        }
                    }
                    case 6 -> {
                        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, lx, 1, lz,
                                sideEdge ? chiseledSlate : slate);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz,
                                sideEdge ? slate : PenglaiBuildKit.stair(slateStairs, inward, Half.BOTTOM));
                    }
                    case 5 -> {
                        // 拱脚起券倒置楼梯
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz,
                                PenglaiBuildKit.stair(slateStairs, outward, Half.TOP));
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz,
                                sideEdge ? chiseledSlate : mistTile);
                    }
                    case 4 -> {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz,
                                sideEdge ? chiseledSlate : slate);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz,
                                sideEdge ? slate : PenglaiBuildKit.stair(slateStairs, inward, Half.BOTTOM));
                    }
                    case 3 -> {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz,
                                PenglaiBuildKit.stair(slateStairs, outward, Half.TOP));
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz,
                                sideEdge ? chiseledSlate : mistTile);
                    }
                    case 2 -> {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz,
                                sideEdge ? chiseledSlate : slate);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, lz,
                                sideEdge ? chiseledSlate : PenglaiBuildKit.stair(slateStairs, inward, Half.BOTTOM));
                    }
                    default -> {
                        // 拱顶券石（ax = 0, 1），拱心置雕纹青石锁石
                        BlockState archCrown = (ax == 0 && sideEdge)
                                ? chiseledSlate
                                : PenglaiBuildKit.slab(slateSlab, SlabType.TOP);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz, archCrown);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, lz,
                                sideEdge ? slate : mistTile);
                    }
                }
            }
        }

        // 桥两侧石护栏与望柱，随坡势抬升
        int[] railY = {4, 4, 4, 4, 4, 3, 3, 2, 2, 1};
        for (int lx = -9; lx <= 9; lx++) {
            int ax = Math.abs(lx);
            if (ax <= 2) {
                continue;
            }
            int ly = railY[ax];
            boolean pierPost = ax == 9 || ax == 6 || ax == 3;
            for (int lz : new int[]{-3, 3}) {
                if (ax == 9) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, chiseledSlate);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz,
                            PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState());
                } else {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, ly, lz,
                            PenglaiBuildKit.wall(slateWall, false, false, true, true, pierPost));
                    if (pierPost) {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, ly + 1, lz,
                                PenglaiBuildKit.slab(slateSlab, SlabType.BOTTOM));
                    }
                }
            }
        }

        // 桥心古楠木黛瓦小廊亭（lx = -2..2, lz = -3..3）
        for (int px : new int[]{-2, 2}) {
            for (int pz : new int[]{-3, 3}) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, px, 5, pz, px, 8, pz, nanmuPillarY);
            }
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, px, 8, -3, px, 8, 3, nanmuBeamZ);
        }
        for (int pz : new int[]{-3, 3}) {
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -2, 8, pz, 2, 8, pz, nanmuBeamX);
            Direction windowDir = pz < 0 ? Direction.NORTH : Direction.SOUTH;
            for (int lx = -1; lx <= 1; lx++) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, pz, nanmuFence);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, pz,
                        facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), windowDir));
            }
        }
        // 亭内临水素石长凳与悬垂青玉风铃
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 5, -2,
                facing(PenglaiPropBlocks.STONE_BENCH.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 5, 2,
                facing(PenglaiPropBlocks.STONE_BENCH.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 8, 0,
                PenglaiPropBlocks.JADE_WIND_CHIME.get().defaultBlockState());

        // 四角斗拱外挑
        for (int px : new int[]{-2, 2}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, px, 8, -4,
                    facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, px, 8, 4,
                    facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH));
        }

        // 桥亭黛瓦歇山攒尖顶（ly = 9..13，四角飞檐 + 顶正中吻兽宝顶）
        for (int layer = 0; layer <= 2; layer++) {
            int ly = 9 + layer;
            int sx = 3 - layer;
            int sz = 4 - layer;
            for (int lx = -sx; lx <= sx; lx++) {
                if (Math.abs(lx) < sx) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, ly, -sz,
                            PenglaiBuildKit.stair(inkStairs, Direction.SOUTH, Half.BOTTOM));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, ly, sz,
                            PenglaiBuildKit.stair(inkStairs, Direction.NORTH, Half.BOTTOM));
                }
            }
            for (int lz = -sz; lz <= sz; lz++) {
                if (Math.abs(lz) < sz) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -sx, ly, lz,
                            PenglaiBuildKit.stair(inkStairs, Direction.EAST, Half.BOTTOM));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, ly, lz,
                            PenglaiBuildKit.stair(inkStairs, Direction.WEST, Half.BOTTOM));
                }
            }
            BlockState corner = layer == 0
                    ? PenglaiBuildKit.slab(inkSlab, SlabType.TOP)
                    : PenglaiBuildKit.slab(inkSlab, SlabType.BOTTOM);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -sx, ly, -sz, corner);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, ly, -sz, corner);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -sx, ly, sz, corner);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, ly, sz, corner);
        }
        // 顶脊（沿 Z 轴，与桥亭进深一致）
        for (int lz = -1; lz <= 1; lz++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 12, lz, inkBlock);
            BlockState ridge = (lz == 0)
                    ? facing(PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(), Direction.SOUTH)
                    : facing(PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), Direction.EAST);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 13, lz, ridge);
        }
        // 外檐四角起翘黛瓦飞檐
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 9, -4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 9, -4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 9, 4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 9, 4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.SOUTH));
    }

    private static BlockState facing(Block block, Direction dir) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, dir);
    }
}
