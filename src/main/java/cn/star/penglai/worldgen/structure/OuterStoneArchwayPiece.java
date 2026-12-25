package cn.star.penglai.worldgen.structure;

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

public final class OuterStoneArchwayPiece extends StructurePiece {
    private static final int BOUND_HALF = 6;
    private static final int FOUNDATION_DEPTH = 14;
    private static final int HEIGHT = 11;

    private final Rotation rotation;

    public OuterStoneArchwayPiece(int centerX, int baseY, int centerZ) {
        this(centerX, baseY, centerZ, Rotation.NONE);
    }

    public OuterStoneArchwayPiece(int centerX, int baseY, int centerZ, Rotation rotation) {
        super(PenglaiWorldgenRegistries.OUTER_STONE_ARCHWAY_PIECE.get(), 0,
                new BoundingBox(centerX - BOUND_HALF, baseY - FOUNDATION_DEPTH, centerZ - BOUND_HALF,
                        centerX + BOUND_HALF, baseY + HEIGHT, centerZ + BOUND_HALF));
        this.rotation = rotation;
    }

    public OuterStoneArchwayPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.OUTER_STONE_ARCHWAY_PIECE.get(), tag);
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
        BlockState steppingStone = PenglaiRusticBlocks.STONE_STEPPING_SLAB.get().defaultBlockState();
        BlockState plasterWall = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState plasterTrim = PenglaiRusticBlocks.LIME_PLASTER_TRIM.get().defaultBlockState();
        BlockState slateBricks = PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get().defaultBlockState();
        BlockState chiseledSlate = PenglaiSlateBlocks.CHISELED_SLATE_STONE.get().defaultBlockState();
        BlockState mistTiles = PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get().defaultBlockState();
        BlockState inkBlock = PenglaiSlateBlocks.INK_TILE_BLOCK.get().defaultBlockState();
        BlockState ancientStone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState mossyStone = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState crackedStone = PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -5, 1, -3, 5, HEIGHT - 1, 3, air);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -2, 0, -4, 2, 4, 4, air);

        // 潮蚀青石基座与前后踏道
        for (int lx = -5; lx <= 5; lx++) {
            for (int lz = -2; lz <= 2; lz++) {
                BlockState foundation = (PenglaiBuildKit.posHash(lx, -1, lz) & 3) == 0 ? mossyStone : flagstone;
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                        lx, lz, -1, FOUNDATION_DEPTH, foundation);
                BlockState surface;
                if (Math.abs(lx) == 5 || Math.abs(lz) == 2) {
                    surface = flagstone;
                } else if (Math.abs(lx) <= 1) {
                    surface = (PenglaiBuildKit.posHash(lx, 0, lz) & 3) == 0 ? flagstone : mistTiles;
                } else {
                    surface = PenglaiBuildKit.weathered(lx, 0, lz, slateBricks, mossyStone, crackedStone);
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, surface);
            }
        }
        for (int lx = -2; lx <= 2; lx++) {
            PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                    lx, -3, -1, FOUNDATION_DEPTH, flagstone);
            PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                    lx, 3, -1, FOUNDATION_DEPTH, flagstone);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, -3,
                    PenglaiBuildKit.stair(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, 3,
                    PenglaiBuildKit.stair(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        }
        for (int lx : new int[]{-1, 0, 1}) {
            for (int lz : new int[]{-4, 4}) {
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                        lx, lz, -1, FOUNDATION_DEPTH, flagstone);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, steppingStone);
            }
        }

        // 四柱三间石构：两主柱 (±2) 与两副柱 (±4)
        BlockState bluestoneSlabBot = PenglaiBuildKit.slab(PenglaiTileBlocks.BLUESTONE_SLAB.get(), SlabType.BOTTOM);
        BlockState slateSlabTop = PenglaiBuildKit.slab(PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get(), SlabType.TOP);

        for (int sx : new int[]{-2, 2}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 1, -1,
                    PenglaiBuildKit.stair(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 1, 1,
                    PenglaiBuildKit.stair(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            for (int ly = 1; ly <= 6; ly++) {
                BlockState col = ly == 4
                        ? chiseledSlate
                        : PenglaiBuildKit.weathered(sx, ly, 0, slateBricks, ancientStone, crackedStone);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, ly, 0, col);
            }
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 5, -1,
                    PenglaiBuildKit.stair(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), Direction.SOUTH, Half.TOP));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 5, 1,
                    PenglaiBuildKit.stair(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), Direction.NORTH, Half.TOP));
        }

        for (int sx : new int[]{-4, 4}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 1, -1, bluestoneSlabBot);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 1, 1, bluestoneSlabBot);
            for (int ly = 1; ly <= 4; ly++) {
                BlockState col = PenglaiBuildKit.weathered(sx, ly, 0, ancientStone, mossyStone, slateBricks);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, ly, 0, col);
            }
        }

        // 次间石过梁与小黛瓦硬山顶
        BlockState inkStairS = PenglaiBuildKit.stair(PenglaiSlateBlocks.INK_TILE_STAIRS.get(), Direction.SOUTH, Half.BOTTOM);
        BlockState inkStairN = PenglaiBuildKit.stair(PenglaiSlateBlocks.INK_TILE_STAIRS.get(), Direction.NORTH, Half.BOTTOM);
        BlockState inkSlabTop = PenglaiBuildKit.slab(PenglaiSlateBlocks.INK_TILE_SLAB.get(), SlabType.TOP);
        BlockState inkSlabBot = PenglaiBuildKit.slab(PenglaiSlateBlocks.INK_TILE_SLAB.get(), SlabType.BOTTOM);
        BlockState ridgeNS = PenglaiSlateBlocks.SLATE_RIDGE_TILE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);

        for (int side : new int[]{-1, 1}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, side * 3, 4, 0, slateSlabTop);
            for (int offset = 3; offset <= 5; offset++) {
                int lx = side * offset;
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -1, inkStairS);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 1, inkStairN);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 0, offset == 5 ? inkSlabTop : slateBricks);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, 0, offset == 5 ? inkSlabBot : ridgeNS);
            }
        }

        // 主间下额枋 + 素白无字留白匾额 + 承檐上枋
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 0, slateSlabTop);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, 0, lx == 0 ? plasterWall : plasterTrim);
        }
        for (int lx = -2; lx <= 2; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, 0, slateBricks);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 7, 0,
                PenglaiBuildKit.stair(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), Direction.EAST, Half.TOP));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 7, 0,
                PenglaiBuildKit.stair(PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get(), Direction.WEST, Half.TOP));

        // 主间黛瓦单檐硬山顶（外檐 ly=7 -> 坡面 ly=8 -> 正脊 ly=9 平滑单坡）
        BlockState inkEaveN = PenglaiSlateBlocks.INK_TILE_EAVE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        BlockState inkEaveS = PenglaiSlateBlocks.INK_TILE_EAVE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH);
        for (int lx = -3; lx <= 3; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, -2, inkEaveN);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, 2, inkEaveS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, -1, slateSlabTop);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, 1, slateSlabTop);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 8, -1, inkStairS);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 8, 1, inkStairN);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 8, 0, inkBlock);
        }
        for (int lx = -2; lx <= 2; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 9, 0, ridgeNS);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 9, 0,
                PenglaiSlateBlocks.INK_RIDGE_FINIAL.get().defaultBlockState()
                        .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 9, 0,
                PenglaiSlateBlocks.INK_RIDGE_FINIAL.get().defaultBlockState()
                        .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));

        // 两盏素竹挂灯悬于次间过梁之下
        BlockState hangingLantern = PenglaiRusticBlocks.BAMBOO_LANTERN.get().defaultBlockState()
                .setValue(LanternBlock.HANGING, true);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 3, 0, hangingLantern);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 3, 0, hangingLantern);
    }
}
