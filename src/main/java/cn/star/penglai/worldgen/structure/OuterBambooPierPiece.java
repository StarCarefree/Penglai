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
import net.minecraft.world.level.block.BarrelBlock;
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

public final class OuterBambooPierPiece extends StructurePiece {
    private static final int BOUND_HALF = 9;
    private static final int FOUNDATION_DEPTH = 18;
    private static final int HEIGHT = 10;

    private final Rotation rotation;

    public OuterBambooPierPiece(int centerX, int seaLevel, int centerZ) {
        this(centerX, seaLevel, centerZ, Rotation.NONE);
    }

    public OuterBambooPierPiece(int centerX, int seaLevel, int centerZ, Rotation rotation) {
        super(PenglaiWorldgenRegistries.OUTER_BAMBOO_PIER_PIECE.get(), 0,
                new BoundingBox(centerX - BOUND_HALF, seaLevel - FOUNDATION_DEPTH, centerZ - BOUND_HALF,
                        centerX + BOUND_HALF, seaLevel + HEIGHT, centerZ + BOUND_HALF));
        this.rotation = rotation;
    }

    public OuterBambooPierPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.OUTER_BAMBOO_PIER_PIECE.get(), tag);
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

        BlockState flagstone = PenglaiRusticBlocks.SEA_WORN_FLAGSTONE.get().defaultBlockState();
        BlockState bambooPlanks = PenglaiRusticBlocks.SEASONED_BAMBOO_PLANKS.get().defaultBlockState();
        BlockState bambooLattice = PenglaiRusticBlocks.BAMBOO_LATTICE.get().defaultBlockState();
        BlockState thatchBlock = PenglaiRusticBlocks.REED_THATCH_BLOCK.get().defaultBlockState();
        BlockState pineLog = PenglaiNatureBlocks.AZURE_PINE_LOG.get().defaultBlockState();
        BlockState pinePlanks = PenglaiNatureBlocks.AZURE_PINE_PLANKS.get().defaultBlockState();
        BlockState pineSlabTop = PenglaiBuildKit.slab(PenglaiNatureBlocks.AZURE_PINE_SLAB.get(), SlabType.TOP);
        BlockState pineSlabBot = PenglaiBuildKit.slab(PenglaiNatureBlocks.AZURE_PINE_SLAB.get(), SlabType.BOTTOM);
        BlockState mossyStone = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState ancientStone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState inkSlabTop = PenglaiBuildKit.slab(PenglaiSlateBlocks.INK_TILE_SLAB.get(), SlabType.TOP);
        BlockState inkSlabBot = PenglaiBuildKit.slab(PenglaiSlateBlocks.INK_TILE_SLAB.get(), SlabType.BOTTOM);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 仅清空水面以上的栈桥与亭台净空，保留原有海面水体
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -9, 2, -2, -4, 6, 2, air);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -3, 2, -3, 3, HEIGHT - 1, 3, air);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 4, 2, -1, 9, 6, 1, air);

        // 西端岸边潮蚀青石引桥与石砌驳岸
        for (int lx = -9; lx <= -4; lx++) {
            for (int lz = -2; lz <= 2; lz++) {
                boolean border = Math.abs(lz) == 2 || lx == -9;
                BlockState sub = (PenglaiBuildKit.posHash(lx, 0, lz) & 3) == 0 ? mossyStone : flagstone;
                if (border || lx <= -6) {
                    PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                            lx, lz, 0, FOUNDATION_DEPTH, sub);
                }
                if (lx == -9 && Math.abs(lz) <= 1) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz,
                            PenglaiBuildKit.stair(PenglaiTileBlocks.BLUESTONE_STAIRS.get(), Direction.EAST, Half.BOTTOM));
                } else {
                    BlockState deck = (PenglaiBuildKit.posHash(lx, 1, lz) & 5) == 0 ? ancientStone : flagstone;
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, deck);
                }
            }
        }
        for (int lx = -8; lx <= -5; lx++) {
            boolean post = lx == -8 || lx == -5;
            BlockState stoneWall = PenglaiBuildKit.wall(PenglaiSlateBlocks.WEATHERED_SLATE_WALL.get(),
                    false, false, lx < -5, lx > -8, post);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, -2, stoneWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, 2, stoneWall);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -8, 3, -2, bambooLantern(false));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -8, 3, 2, bambooLantern(false));

        // 候渡小亭基台（水面之上 1 格，潮蚀青石镶边 + 熟竹铺板）
        for (int lx = -3; lx <= 3; lx++) {
            for (int lz = -3; lz <= 3; lz++) {
                boolean rim = Math.abs(lx) == 3 || Math.abs(lz) == 3;
                BlockState deck = rim ? flagstone : bambooPlanks;
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, deck);
            }
        }

        // 东段水面熟竹木桩栈桥
        for (int lx = 4; lx <= 9; lx++) {
            for (int lz = -1; lz <= 1; lz++) {
                BlockState deck = (Math.abs(lz) == 1 && (lx & 1) == 0) ? pineSlabTop : bambooPlanks;
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, deck);
            }
        }

        // 水下实心木桩直插海底
        int[][] pilings = {
                {-3, -3}, {3, -3}, {-3, 3}, {3, 3},
                {-3, -1}, {-3, 1}, {0, -3}, {0, 3}, {3, -1}, {3, 1},
                {6, -1}, {6, 1}, {9, -1}, {9, 1}
        };
        for (int[] p : pilings) {
            PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                    p[0], p[1], 0, FOUNDATION_DEPTH, pineLog);
        }

        // 栈桥栏杆、系缆木桩与南侧泊船缺口
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 2, -1, pineFence(false, false, true, false));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 2, -1, pineFence(false, false, true, true));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 6, 2, -1, pineLog);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 7, 2, -1, pineFence(false, false, true, true));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 8, 2, -1, pineFence(false, false, false, true));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 9, 2, -1, pineLog);

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 2, 1, pineFence(false, false, true, false));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 2, 1, pineFence(false, false, true, true));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 6, 2, 1, pineLog);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 9, 2, 1, pineLog);

        // 栈桥端头挑灯杆与素竹挂灯
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 8, 3, -1, pineFence(false, false, false, false));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 8, 4, -1, pineFence(false, true, false, false));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 8, 4, 0, pineSlabTop);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 8, 3, 0, bambooLantern(true));

        // 简朴候渡小亭：四柱 + 北侧竹格栅挡风 + 候渡长凳
        for (int sx : new int[]{-2, 2}) {
            for (int sz : new int[]{-2, 2}) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, sx, 2, sz, sx, 5, sz, pineLog);
            }
        }
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, -2, bambooPlanks);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, -2, bambooLattice);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -2, pinePlanks);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 2, pinePlanks);
        }
        for (int lz = -1; lz <= 1; lz++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 5, lz, pinePlanks);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 5, lz, pinePlanks);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 2, 2, pineSlabBot);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 2, 2, pineSlabBot);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 6, 0, pinePlanks);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 5, 0, bambooLantern(true));

        // 茅草主坡 + 黛瓦收边亭顶
        BlockState eaveN = reedEave(Direction.NORTH);
        BlockState eaveS = reedEave(Direction.SOUTH);
        BlockState eaveW = reedEave(Direction.WEST);
        BlockState eaveE = reedEave(Direction.EAST);
        BlockState stairS = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.SOUTH, Half.BOTTOM);
        BlockState stairN = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.NORTH, Half.BOTTOM);
        BlockState stairE = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.EAST, Half.BOTTOM);
        BlockState stairW = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), Direction.WEST, Half.BOTTOM);
        BlockState thatchSlabBot = PenglaiBuildKit.slab(PenglaiRusticBlocks.REED_THATCH_SLAB.get(), SlabType.BOTTOM);

        for (int i = -2; i <= 2; i++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 5, -3, eaveN);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 5, 3, eaveS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 5, i, eaveW);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 5, i, eaveE);
        }
        for (int sx : new int[]{-3, 3}) {
            for (int sz : new int[]{-3, 3}) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 5, sz, inkSlabTop);
            }
        }
        for (int i = -1; i <= 1; i++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 6, -2, stairS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 6, 2, stairN);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 6, i, stairE);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 6, i, stairW);
        }
        for (int sx : new int[]{-2, 2}) {
            for (int sz : new int[]{-2, 2}) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 6, sz, thatchSlabBot);
            }
        }
        for (int lx = -1; lx <= 1; lx++) {
            for (int lz = -1; lz <= 1; lz++) {
                if (lx != 0 || lz != 0) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, lz, thatchBlock);
                }
            }
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 7, -1, stairS);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 7, 1, stairN);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 7, 0, stairE);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 7, 0, stairW);
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 7, sz, thatchSlabBot);
            }
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 7, 0, thatchBlock);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 8, 0, inkSlabBot);

        // 亭内补给箱与渡口木桶
        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                -1, 2, -1, Direction.SOUTH, PenglaiStructures.LOOT_OUTER_BAMBOO_PIER);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 2, -1,
                Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));

        // 浅水面睡莲点缀（仅当下方确为水体且当前为空气时放置）
        int[][] lilies = {{-4, -3}, {5, -3}, {7, -3}, {5, 3}, {8, 3}};
        BlockState lily = Blocks.LILY_PAD.defaultBlockState();
        for (int[] l : lilies) {
            int wx = PenglaiBuildKit.wx(cx, l[0], l[1], rotation);
            int wz = PenglaiBuildKit.wz(cz, l[0], l[1], rotation);
            if (box.isInside(wx, baseY + 1, wz)
                    && level.getBlockState(pos.set(wx, baseY, wz)).is(Blocks.WATER)
                    && level.getBlockState(pos.set(wx, baseY + 1, wz)).isAir()) {
                level.setBlock(pos, lily, 2);
            }
        }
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
