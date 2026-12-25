package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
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

public final class RuinedScripturePavilionPiece extends StructurePiece {
    private static final int HALF = 8;
    private static final int HEIGHT = 17;

    private final Rotation rotation;

    public RuinedScripturePavilionPiece(int cx, int baseY, int cz) {
        this(cx, baseY, cz, Rotation.NONE);
    }

    public RuinedScripturePavilionPiece(int cx, int baseY, int cz, Rotation rotation) {
        super(PenglaiWorldgenRegistries.RUINED_SCRIPTURE_PAVILION_PIECE.get(), 0,
                new BoundingBox(cx - HALF, baseY - 16, cz - HALF, cx + HALF, baseY + HEIGHT, cz + HALF));
        this.rotation = rotation;
    }

    public RuinedScripturePavilionPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.RUINED_SCRIPTURE_PAVILION_PIECE.get(), tag);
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
        int cx = boundingBox.minX() + HALF;
        int cz = boundingBox.minZ() + HALF;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState slate = PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get().defaultBlockState();
        BlockState chiseledSlate = PenglaiSlateBlocks.CHISELED_SLATE_STONE.get().defaultBlockState();
        BlockState mistTile = PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get().defaultBlockState();
        BlockState mossy = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState cracked = PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState plasterWall = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState plasterTrim = PenglaiRusticBlocks.LIME_PLASTER_TRIM.get().defaultBlockState();
        BlockState pillar = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(), Direction.Axis.Y);
        BlockState beamX = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.X);
        BlockState beamZ = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.Z);
        BlockState plank = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get().defaultBlockState();
        BlockState fence = PenglaiTimberBlocks.AGED_NANMU_FENCE.get().defaultBlockState();
        BlockState inkBlock = PenglaiSlateBlocks.INK_TILE_BLOCK.get().defaultBlockState();
        BlockState shelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState web = Blocks.COBWEB.defaultBlockState();
        BlockState moss = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        Block slateStairs = PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get();
        Block slateSlab = PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get();
        Block inkStairs = PenglaiSlateBlocks.INK_TILE_STAIRS.get();
        Block inkSlab = PenglaiSlateBlocks.INK_TILE_SLAB.get();
        Block nanmuStairs = PenglaiTimberBlocks.AGED_NANMU_STAIRS.get();

        for (int lx = -HALF; lx <= HALF; lx++) {
            for (int lz = -HALF; lz <= HALF; lz++) {
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, lz, -1, 16,
                        PenglaiBuildKit.weathered(lx, -1, lz, slate, mossy, cracked));
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, lx, HEIGHT, lz, air);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz,
                        (Math.abs(lx) <= 1 && lz >= 6) ? mistTile : PenglaiBuildKit.weathered(lx, 0, lz, slate, mossy, cracked));
                if (Math.abs(lx) <= 6 && Math.abs(lz) <= 6) {
                    boolean rubble = lx >= 2 && lz >= 2 && (PenglaiBuildKit.posHash(lx, 1, lz) & 3) == 0;
                    boolean corner = Math.abs(lx) == 6 && Math.abs(lz) == 6;
                    BlockState floor;
                    if (rubble) {
                        floor = moss;
                    } else if (corner) {
                        floor = chiseledSlate;
                    } else if (Math.abs(lx) == 6 || Math.abs(lz) == 6) {
                        floor = mistTile;
                    } else {
                        floor = plank;
                    }
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, floor);
                }
            }
        }

        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, 7,
                    PenglaiBuildKit.stair(slateStairs, Direction.NORTH, Half.BOTTOM));
        }

        // 西北完好、东南残断的单向坍塌古楠木柱阵
        int[] ring = {-5, 0, 5};
        for (int ox : ring) {
            for (int oz : ring) {
                if (ox == 0 && oz == 0) {
                    continue;
                }
                int maxY = (ox == 5 && oz == 5) ? 4 : ((ox >= 0 && oz == 5) ? 5 : 6);
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, ox, 2, oz, ox, maxY, oz, pillar);
            }
        }

        // 粉墙石脚与冰裂纹花窗（东南侧维持残墙风貌）
        for (int i = -4; i <= 4; i++) {
            if (Math.abs(i) <= 1) {
                continue;
            }
            boolean windowSlot = Math.abs(i) == 3 || Math.abs(i) == 2;
            // 北墙（完好）
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 2, -5,
                    PenglaiBuildKit.weathered(i, 2, -5, slate, mossy, cracked));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 3, -5,
                    windowSlot ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.NORTH) : plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 4, -5,
                    windowSlot ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.NORTH) : plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 5, -5, plasterTrim);

            // 西墙（完好）
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 2, i,
                    PenglaiBuildKit.weathered(-5, 2, i, slate, mossy, cracked));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 3, i,
                    windowSlot ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.WEST) : plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 4, i,
                    windowSlot ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.WEST) : plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 5, i, plasterTrim);

            // 南墙（西半完好带冰裂窗，东半残断）
            int southH = i < 0 ? 4 : 2;
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 2, 5,
                    PenglaiBuildKit.weathered(i, 2, 5, slate, mossy, cracked));
            if (southH >= 4) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 3, 5,
                        windowSlot ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.SOUTH) : plasterWall);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 4, 5, plasterTrim);
            }

            // 东墙（北半残存冰裂窗，南半残断）
            int eastH = i < 0 ? 4 : 2;
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 2, i,
                    PenglaiBuildKit.weathered(5, 2, i, slate, mossy, cracked));
            if (eastH >= 4) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 3, i,
                        windowSlot ? facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.EAST) : plasterWall);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 4, i, plasterTrim);
            }
        }

        // 一层经架与古楠木梯
        for (int lz = -4; lz <= 2; lz++) {
            for (int ly = 2; ly <= 4; ly++) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, ly, lz,
                        (lz == 0 && ly == 3) ? web : shelf);
            }
        }
        for (int lx = -3; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, -4, shelf);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, -4, lx == 0 ? air : shelf);
        }
        for (int step = 0; step < 5; step++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 2 + step, -4 + step,
                    PenglaiBuildKit.stair(nanmuStairs, Direction.SOUTH, Half.BOTTOM));
        }

        // 二层古楠楼板、额枋与黛瓦腰檐
        for (int lx = -6; lx <= 6; lx++) {
            for (int lz = -6; lz <= 6; lz++) {
                boolean collapsed = lx >= 2 && lz >= 2;
                boolean stairHole = lx == 2 && lz >= -4 && lz <= -1;
                if (!collapsed && !stairHole && Math.abs(lx) <= 5 && Math.abs(lz) <= 5) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, lz, plank);
                } else if (!collapsed && (Math.abs(lx) == 6 || Math.abs(lz) == 6)) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, lz,
                            PenglaiBuildKit.slab(inkSlab, SlabType.TOP));
                }
            }
        }
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -4, 6, -5, 4, 6, -5, beamX);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -5, 6, -4, -5, 6, 4, beamZ);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 6, -6,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 6, 6, -6,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 6, 6,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));

        // 二层古楠柱、栏杆、斗拱与残经架
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -5, 7, -5, -5, 10, -5, pillar);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 5, 7, -5, 5, 10, -5, pillar);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -5, 7, 5, -5, 10, 5, pillar);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 5, 7, 5, 5, 8, 5, pillar);

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 10, -6,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 10, -6,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 10, 5,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.WEST));

        for (int i = -4; i <= 4; i++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 7, -5, fence);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 7, i, fence);
            if (i < 1) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 7, 5, fence);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 7, i, fence);
            }
        }
        for (int lx = -3; lx <= 3; lx++) {
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 7, -4, lx, 9, -4, shelf);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 7, -3, web);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 7, -1,
                facing(PenglaiPropBlocks.SCHOLAR_LOW_TABLE.get(), Direction.SOUTH));

        // 黛瓦飞檐残顶（保留东南单向坍塌，吻兽宝顶落于 HEIGHT=17 边界内）
        PenglaiBuildKit.buildHipRoof(level, box, pos, cx, baseY, cz, rotation, 11, 6, 6,
                inkStairs, inkSlab, slateSlab, inkBlock);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -7, 11, -7,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 7, 11, -7,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -7, 11, 7,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 17, 0,
                facing(PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(), Direction.SOUTH));
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 1, 11, 1, 7, 15, 7, air);

        // 阁前青石庭灯与素石长凳
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 1, 7,
                PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 1, 7,
                PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 1, 7,
                facing(PenglaiPropBlocks.STONE_BENCH.get(), Direction.SOUTH));

        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                0, 7, -2, Direction.SOUTH, PenglaiStructures.LOOT_RUINED_SCRIPTURE_PAVILION);
    }

    private static BlockState facing(Block block, Direction dir) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, dir);
    }
}
