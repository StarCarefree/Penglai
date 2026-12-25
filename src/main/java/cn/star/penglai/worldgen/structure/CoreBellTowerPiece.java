package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class CoreBellTowerPiece extends StructurePiece {
    private static final int HALF = 8;
    private static final int HEIGHT = 20;
    private static final int FOUNDATION_DEPTH = 14;

    private final Rotation rotation;

    public CoreBellTowerPiece(int centerX, int baseY, int centerZ, Rotation rotation) {
        super(PenglaiWorldgenRegistries.CORE_BELL_TOWER_PIECE.get(), 0,
                new BoundingBox(centerX - HALF, baseY - FOUNDATION_DEPTH, centerZ - HALF,
                        centerX + HALF, baseY + HEIGHT, centerZ + HALF));
        this.rotation = rotation;
    }

    public CoreBellTowerPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.CORE_BELL_TOWER_PIECE.get(), tag);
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

        BlockState jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState();
        BlockState whiteJade = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get().defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState whiteJadePillar = PenglaiJadeBlocks.WHITE_JADE_PILLAR.get().defaultBlockState();
        BlockState chiseledJade = PenglaiJadeBlocks.CHISELED_WHITE_JADE.get().defaultBlockState();
        BlockState cloudJadeTiles = PenglaiBuildKit.cloudJadeTiles();
        BlockState celadonTile = PenglaiTileBlocks.CELADON_TILE_BLOCK.get().defaultBlockState();
        BlockState nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get().defaultBlockState();
        BlockState nanmuBeamX = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.X);
        BlockState nanmuBeamZ = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.Z);
        BlockState carvedNanmu = PenglaiTimberBlocks.CARVED_NANMU_PANEL.get().defaultBlockState();
        BlockState chain = Blocks.CHAIN.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -HALF, 1, -HALF, HALF, HEIGHT, HALF, air);

        // 双层白玉须弥台基与云纹青玉铺地
        for (int lx = -7; lx <= 7; lx++) {
            for (int lz = -7; lz <= 7; lz++) {
                int ax = Math.abs(lx);
                int az = Math.abs(lz);
                if (ax == 7 && az == 7) {
                    continue;
                }
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, lz, -1, FOUNDATION_DEPTH, jadeRock);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz,
                        (ax == 7 || az == 7) ? whiteJadeBricks : jadeRock);
                if (ax <= 6 && az <= 6) {
                    BlockState floor;
                    if (ax == 6 || az == 6) {
                        floor = whiteJadeBricks;
                    } else if (ax == 0 && az == 0) {
                        floor = chiseledJade;
                    } else if (ax == 0 || az == 0) {
                        floor = whiteJade;
                    } else {
                        floor = cloudJadeTiles;
                    }
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, floor);
                }
            }
        }

        // 南北白玉踏阶
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, 7,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, 6,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, -7,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, -6,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        }

        // 台面之上 (ly=2) 白玉望柱栏板完整露出
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, -6, 6, -2, 6, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, 2, 6, 6, 6, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, -6, -6, -2, -6, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, 2, -6, 6, -6, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, -6, -5, -6, 5, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, 6, -5, 6, 5, 2);

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 1, 7, PenglaiBuildKit.stoneCourtyardLantern());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 1, 7, PenglaiBuildKit.stoneCourtyardLantern());

        // 首层方阁 (ly=2..6)：白玉柱网、冰裂/回纹窗棂、楠木额枋与云纹玉斗拱
        int[][] firstPillars = {
                {-4, -4}, {-2, -4}, {2, -4}, {4, -4},
                {-4, 4}, {-2, 4}, {2, 4}, {4, 4},
                {-4, -2}, {-4, 2}, {4, -2}, {4, 2}
        };
        for (int[] p : firstPillars) {
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, p[0], 2, p[1], p[0], 6, p[1], whiteJadePillar);
            if (p[1] == 4) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, p[0], 6, 5, PenglaiBuildKit.jadeDougong(Direction.SOUTH));
            } else if (p[1] == -4) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, p[0], 6, -5, PenglaiBuildKit.jadeDougong(Direction.NORTH));
            }
            if (p[0] == 4) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 6, p[1], PenglaiBuildKit.jadeDougong(Direction.EAST));
            } else if (p[0] == -4) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 6, p[1], PenglaiBuildKit.jadeDougong(Direction.WEST));
            }
        }

        // 首层南北墙体：南正门敞开，其余配冰裂/回纹花窗
        for (int lx = -3; lx <= 3; lx++) {
            if (Math.abs(lx) == 2) {
                continue;
            }
            boolean isCenterBay = Math.abs(lx) <= 1;
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, 4, nanmuBeamX);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, -4, nanmuBeamX);
            if (isCenterBay) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 4, carvedNanmu);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, -4, carvedNanmu);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, -4, PenglaiBuildKit.latticeWindowFret(Direction.NORTH));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, -4, PenglaiBuildKit.latticeWindowFret(Direction.NORTH));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -4, carvedNanmu);
            } else {
                for (int sz : new int[]{-4, 4}) {
                    Direction face = sz > 0 ? Direction.SOUTH : Direction.NORTH;
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, sz, whiteJadeBricks);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, sz, PenglaiBuildKit.latticeWindowIce(face));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, sz, PenglaiBuildKit.latticeWindowIce(face));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, sz, carvedNanmu);
                }
            }
        }
        // 首层东西墙体（西侧中位留实心木板承托室内登阁木梯）
        for (int lz = -3; lz <= 3; lz++) {
            if (Math.abs(lz) == 2) {
                continue;
            }
            boolean isCenterBay = Math.abs(lz) <= 1;
            for (int sx : new int[]{-4, 4}) {
                Direction face = sx > 0 ? Direction.EAST : Direction.WEST;
                boolean ladderBacking = sx == -4 && lz == 0;
                BlockState win = ladderBacking
                        ? carvedNanmu
                        : (isCenterBay ? PenglaiBuildKit.latticeWindowFret(face) : PenglaiBuildKit.latticeWindowIce(face));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 2, lz, whiteJadeBricks);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 3, lz, win);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 4, lz, win);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 5, lz, carvedNanmu);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 6, lz, nanmuBeamZ);
            }
        }

        // 首层雅设：素玉屏风、素木矮几、青玉博山炉、悬玉灯与登阁木梯
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 2, -3, PenglaiBuildKit.jadeScreen(Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, -3, PenglaiBuildKit.jadeScreen(Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 2, -3, PenglaiBuildKit.jadeScreen(Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, -1, PenglaiBuildKit.scholarTable(Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 2, -1, PenglaiBuildKit.jadeCenser());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 6, 0, PenglaiBuildKit.jadeLantern(true));

        // 首层重檐青瓷腰檐 (ly=7..8) + 四角内收飞檐 + 檐下悬玉风铃
        buildLowerEaveSkirt(level, box, pos, cx, baseY, cz, rotation, 7, 6);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 6, -5, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 6, -5, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 6, 5, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 6, 5, PenglaiBuildKit.jadeWindChime());

        // 二层楼板 (ly=7) 与平座白玉栏板回廊 (ly=8)
        for (int lx = -4; lx <= 4; lx++) {
            for (int lz = -4; lz <= 4; lz++) {
                boolean innerFloor = Math.abs(lx) <= 2 && Math.abs(lz) <= 2;
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 7, lz,
                        innerFloor ? cloudJadeTiles : nanmuPlanks);
            }
        }
        // 西侧室内木梯直通二层
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 7, 0, air);
        BlockState ladderEast = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST);
        for (int ly = 2; ly <= 7; ly++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, ly, 0, ladderEast);
        }

        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, -4, 4, 4, 4, 8);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, -4, -4, 4, -4, 8);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, -4, -3, -4, 3, 8);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rotation, 4, -3, 4, 3, 8);

        // 二层玉阁主体 (lx, lz in [-3, 3], ly=8..12)
        for (int sx : new int[]{-3, 3}) {
            for (int sz : new int[]{-3, 3}) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, sx, 8, sz, sx, 12, sz, whiteJadePillar);
            }
        }
        for (int i = -2; i <= 2; i++) {
            // 北面与东西面嵌回纹/冰裂花窗
            boolean mid = i == 0;
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 8, -3, whiteJadeBricks);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 9, -3,
                    mid ? PenglaiBuildKit.latticeWindowFret(Direction.NORTH) : PenglaiBuildKit.latticeWindowIce(Direction.NORTH));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 10, -3,
                    mid ? PenglaiBuildKit.latticeWindowFret(Direction.NORTH) : PenglaiBuildKit.latticeWindowIce(Direction.NORTH));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 11, -3, carvedNanmu);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 12, -3, nanmuBeamX);

            // 南面中央开轩门通向平座
            if (!mid) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 8, 3, whiteJadeBricks);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 9, 3, PenglaiBuildKit.latticeWindowIce(Direction.SOUTH));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 10, 3, PenglaiBuildKit.latticeWindowIce(Direction.SOUTH));
            }
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 11, 3, carvedNanmu);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, i, 12, 3, nanmuBeamX);

            for (int sx : new int[]{-3, 3}) {
                Direction face = sx > 0 ? Direction.EAST : Direction.WEST;
                boolean ladderEntry = sx == -3 && mid;
                if (!ladderEntry) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 8, i, whiteJadeBricks);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 9, i,
                            mid ? PenglaiBuildKit.latticeWindowFret(face) : PenglaiBuildKit.latticeWindowIce(face));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 10, i,
                            mid ? PenglaiBuildKit.latticeWindowFret(face) : PenglaiBuildKit.latticeWindowIce(face));
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 11, i, carvedNanmu);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 12, i, nanmuBeamZ);
            }
        }

        // 二层檐下云纹玉斗拱
        for (int p : new int[]{-3, 0, 3}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, p, 12, 4, PenglaiBuildKit.jadeDougong(Direction.SOUTH));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, p, 12, -4, PenglaiBuildKit.jadeDougong(Direction.NORTH));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 12, p, PenglaiBuildKit.jadeDougong(Direction.EAST));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 12, p, PenglaiBuildKit.jadeDougong(Direction.WEST));
        }

        // 二层清磬与宝匣陈设
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -2, 12, 0, 2, 12, 0, nanmuBeamX);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 11, 0, chain);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 10, 0, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                0, 8, -2, Direction.SOUTH, PenglaiStructures.LOOT_CORE_BELL_TOWER);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 8, -2, PenglaiBuildKit.jadeCenser());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 8, -2, PenglaiBuildKit.scholarTable(Direction.WEST));

        // 二层重檐攒尖青瓷宝顶（正中单宝顶 + 内收衔接四角飞檐）
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -3, 13, -3, 3, 13, 3, celadonTile);
        PenglaiBuildKit.buildRefinedCeladonHipRoof(level, box, pos, cx, baseY, cz, rotation, 13, 4, 4);

        // 二层四角檐下悬玉风铃
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 12, -4, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 12, -4, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 12, 4, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 12, 4, PenglaiBuildKit.jadeWindChime());
    }

    private static void buildLowerEaveSkirt(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                            int cx, int baseY, int cz, Rotation rot, int startLy, int half) {
        var tileBlock = PenglaiTileBlocks.CELADON_TILE_BLOCK.get();
        var tileStair = PenglaiTileBlocks.CELADON_TILE_STAIRS.get();
        var tileSlab = PenglaiTileBlocks.CELADON_TILE_SLAB.get();
        BlockState solidTile = tileBlock.defaultBlockState();

        for (int lx = -half + 1; lx <= half - 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, startLy, -half,
                    PenglaiBuildKit.stair(tileStair, Direction.SOUTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, startLy, half,
                    PenglaiBuildKit.stair(tileStair, Direction.NORTH, Half.BOTTOM));
        }
        for (int lz = -half + 1; lz <= half - 1; lz++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -half, startLy, lz,
                    PenglaiBuildKit.stair(tileStair, Direction.EAST, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, half, startLy, lz,
                    PenglaiBuildKit.stair(tileStair, Direction.WEST, Half.BOTTOM));
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -half, startLy, -half, solidTile);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, half, startLy, -half, solidTile);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -half, startLy, half, solidTile);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, half, startLy, half, solidTile);

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -half - 1, startLy, -half,
                PenglaiBuildKit.flyingEave(Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -half - 1, startLy, half,
                PenglaiBuildKit.flyingEave(Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, half + 1, startLy, -half,
                PenglaiBuildKit.flyingEave(Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, half + 1, startLy, half,
                PenglaiBuildKit.flyingEave(Direction.EAST));

        int upperHalf = half - 1;
        // 补实四角内檐底托，承托檐下悬玉风铃
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -upperHalf, startLy, -upperHalf, solidTile);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, upperHalf, startLy, -upperHalf, solidTile);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -upperHalf, startLy, upperHalf, solidTile);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, upperHalf, startLy, upperHalf, solidTile);
        for (int lx = -upperHalf; lx <= upperHalf; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, startLy + 1, -upperHalf,
                    PenglaiBuildKit.slab(tileSlab, SlabType.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, startLy + 1, upperHalf,
                    PenglaiBuildKit.slab(tileSlab, SlabType.BOTTOM));
        }
        for (int lz = -upperHalf + 1; lz <= upperHalf - 1; lz++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -upperHalf, startLy + 1, lz,
                    PenglaiBuildKit.slab(tileSlab, SlabType.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, upperHalf, startLy + 1, lz,
                    PenglaiBuildKit.slab(tileSlab, SlabType.BOTTOM));
        }
    }
}
