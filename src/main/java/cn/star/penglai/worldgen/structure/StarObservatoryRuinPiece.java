package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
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

public final class StarObservatoryRuinPiece extends StructurePiece {
    private static final int HALF = 6;
    private static final int HEIGHT = 14;

    private final Rotation rotation;

    public StarObservatoryRuinPiece(int cx, int baseY, int cz) {
        this(cx, baseY, cz, Rotation.NONE);
    }

    public StarObservatoryRuinPiece(int cx, int baseY, int cz, Rotation rotation) {
        super(PenglaiWorldgenRegistries.STAR_OBSERVATORY_RUIN_PIECE.get(), 0,
                new BoundingBox(cx - HALF, baseY - 18, cz - HALF, cx + HALF, baseY + HEIGHT, cz + HALF));
        this.rotation = rotation;
    }

    public StarObservatoryRuinPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.STAR_OBSERVATORY_RUIN_PIECE.get(), tag);
        this.rotation = PenglaiBuildKit.readRotation(tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Rot", rotation.ordinal());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int baseY = boundingBox.minY() + 18;
        int cx = boundingBox.minX() + HALF;
        int cz = boundingBox.minZ() + HALF;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState slate = PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get().defaultBlockState();
        BlockState chiseledSlate = PenglaiSlateBlocks.CHISELED_SLATE_STONE.get().defaultBlockState();
        BlockState mistTile = PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get().defaultBlockState();
        BlockState mossy = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState cracked = PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState starStone = PenglaiTileBlocks.EXTINGUISHED_STAR_STONE.get().defaultBlockState();
        BlockState nanmuPillarY = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(), Direction.Axis.Y);
        BlockState nanmuBeamX = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.X);
        BlockState lapis = Blocks.LAPIS_BLOCK.defaultBlockState();
        BlockState amethyst = Blocks.AMETHYST_BLOCK.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        Block slateStairs = PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get();
        Block slateSlab = PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get();
        Block inkStairs = PenglaiSlateBlocks.INK_TILE_STAIRS.get();
        Block inkSlab = PenglaiSlateBlocks.INK_TILE_SLAB.get();

        // 苍古圆形观星台基：风化青灰石砖 + 雕花青石外缘 + 雾青石星盘 + 熄灭星石星轨
        for (int lx = -HALF; lx <= HALF; lx++) {
            for (int lz = -HALF; lz <= HALF; lz++) {
                double d = Math.hypot(lx, lz);
                if (d > 6.2) {
                    continue;
                }
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, lz, -1, 18,
                        PenglaiBuildKit.weathered(lx, -1, lz, slate, mossy, cracked));
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, lx, HEIGHT, lz, air);

                BlockState floor;
                if (lx == 0 && lz == 0) {
                    floor = starStone;
                } else if (d <= 1.5) {
                    floor = chiseledSlate;
                } else if (d <= 2.3) {
                    floor = (lx == 0 || lz == 0) ? lapis : starStone;
                } else if (d >= 4.9) {
                    floor = (lx == 0 || lz == 0)
                            ? chiseledSlate
                            : PenglaiBuildKit.weathered(lx, 0, lz, slate, mossy, cracked);
                } else {
                    floor = (Math.abs(lx) == Math.abs(lz)) ? starStone : mistTile;
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, floor);
            }
        }
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, 6,
                    PenglaiBuildKit.stair(slateStairs, Direction.NORTH, Half.BOTTOM));
        }

        // 北高南断的八柱星台残廊：雕花青石柱础 + 古楠木柱身 + 黛瓦残檐
        int[][] ring = {
                {0, -5, 7}, {-4, -4, 6}, {4, -4, 6},
                {-5, 0, 5}, {5, 0, 4},
                {-4, 4, 3}, {4, 4, 2}, {0, 5, 1}
        };
        for (int[] p : ring) {
            int px = p[0];
            int pz = p[1];
            int topY = p[2];
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, px, 1, pz, chiseledSlate);
            if (topY >= 2) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, px, 2, pz, px, topY, pz, nanmuPillarY);
            }
            if (topY >= 5) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, px, topY + 1, pz,
                        PenglaiBuildKit.slab(inkSlab, SlabType.BOTTOM));
            }
        }

        // 北弧残存额枋、斗拱与黛瓦飞檐（西偏完整，东侧断落）
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -3, 6, -4, -1, 6, -4, nanmuBeamX);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 1, 6, -4, 3, 6, -4, nanmuBeamX);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 6, -4,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 5, -3,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH));

        for (int lx = -3; lx <= 2; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, -5,
                    PenglaiBuildKit.stair(inkStairs, Direction.SOUTH, Half.BOTTOM));
            if (lx <= 0) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, -4,
                        PenglaiBuildKit.slab(inkSlab, SlabType.TOP));
            }
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 8, -5,
                facing(PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 7, -4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 7, -5,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));

        // 东南散落瓦砾与残石
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 1, 3,
                PenglaiBuildKit.slab(inkSlab, SlabType.BOTTOM));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 1, 1,
                PenglaiBuildKit.slab(slateSlab, SlabType.BOTTOM));

        // 天心星石古座、一盏孤寂青石庭灯与博山炉
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, 0, chiseledSlate);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, 0, amethyst);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 1, -2,
                PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 1, -3,
                PenglaiPropBlocks.JADE_INCENSE_CENSER.get().defaultBlockState());

        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                -2, 1, -3, Direction.SOUTH, PenglaiStructures.LOOT_STAR_OBSERVATORY_RUIN);
    }

    private static BlockState facing(Block block, Direction dir) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, dir);
    }
}
