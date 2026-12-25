package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class CoreMoonGateGardenPiece extends StructurePiece {
    private static final int HALF = 9;
    private static final int HEIGHT = 12;
    private static final int FOUNDATION_DEPTH = 14;

    private final Rotation rotation;

    public CoreMoonGateGardenPiece(int centerX, int baseY, int centerZ, Rotation rotation) {
        super(PenglaiWorldgenRegistries.CORE_MOON_GATE_GARDEN_PIECE.get(), 0,
                new BoundingBox(centerX - HALF, baseY - FOUNDATION_DEPTH, centerZ - HALF,
                        centerX + HALF, baseY + HEIGHT, centerZ + HALF));
        this.rotation = rotation;
    }

    public CoreMoonGateGardenPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.CORE_MOON_GATE_GARDEN_PIECE.get(), tag);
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
        BlockState spiritMoss = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
        BlockState spiritOrchid = PenglaiNatureBlocks.SPIRIT_ORCHID.get().defaultBlockState();
        BlockState mistLily = PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState();
        BlockState whiteJade = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get().defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState whiteJadePillar = PenglaiJadeBlocks.WHITE_JADE_PILLAR.get().defaultBlockState();
        BlockState chiseledJade = PenglaiJadeBlocks.CHISELED_WHITE_JADE.get().defaultBlockState();
        BlockState bluestone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState celadonTile = PenglaiTileBlocks.CELADON_TILE_BLOCK.get().defaultBlockState();
        BlockState celadonSlab = PenglaiBuildKit.slab(PenglaiTileBlocks.CELADON_TILE_SLAB.get(), SlabType.BOTTOM);
        BlockState plasterWall = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState steppingSlab = PenglaiRusticBlocks.STONE_STEPPING_SLAB.get().defaultBlockState();
        BlockState mistBluestone = PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get().defaultBlockState();
        BlockState nanmuBeamX = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.X);
        BlockState nanmuBeamZ = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.Z);
        BlockState carvedNanmu = PenglaiTimberBlocks.CARVED_NANMU_PANEL.get().defaultBlockState();
        BlockState cloudJadeTiles = PenglaiBuildKit.cloudJadeTiles();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -HALF, 1, -HALF, HALF, HEIGHT, HALF, air);

        // 园基、云纹青玉地砖步道、中央莲钵水池与四角灵苔花圃
        for (int lx = -8; lx <= 8; lx++) {
            for (int lz = -8; lz <= 8; lz++) {
                int ax = Math.abs(lx);
                int az = Math.abs(lz);
                if (ax == 8 && az == 8) {
                    continue;
                }
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, lz, -1, FOUNDATION_DEPTH, jadeRock);
                boolean isPool = ax <= 2 && lz >= -1 && lz <= 2;
                boolean isPoolRim = !isPool && ax <= 3 && lz >= -2 && lz <= 3;
                boolean isWallBase = ax == 7 || lz == 7;
                boolean isNorthPavilion = ax <= 5 && lz <= -3 && lz >= -7;
                boolean isWalkway = ax <= 1 || (lz == 5 && ax <= 5) || (lz == 3 && ax <= 4) || (ax == 4 && lz >= -2 && lz <= 5);

                if (isPool) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, -1, lz, mistBluestone);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, water);
                } else if (isPoolRim) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, whiteJadeBricks);
                } else if (isWallBase) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, bluestone);
                } else if (isNorthPavilion || isWalkway) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz,
                            (ax == 0 && lz > 2) ? whiteJade : cloudJadeTiles);
                } else {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, spiritMoss);
                    if (ax < 7 && lz < 7 && lz > -7) {
                        if (ax == 5 && (lz == 0 || lz == 2)) {
                            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, steppingSlab);
                        } else if ((PenglaiBuildKit.posHash(lx, 1, lz) & 7) == 0) {
                            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz,
                                    ((lx + lz) & 1) == 0 ? spiritOrchid : mistLily);
                        }
                    }
                }
            }
        }

        // 池心雕玉矶与青石莲钵水景
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 0, 0, chiseledJade);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, 0, PenglaiBuildKit.lotusBasin());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 1, -2, PenglaiBuildKit.lotusBasin());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 1, -2, PenglaiBuildKit.lotusBasin());

        // 南向粉墙青砖院墙与白玉月洞门
        for (int lx = -7; lx <= 7; lx++) {
            int ax = Math.abs(lx);
            if (ax <= 1) {
                continue;
            }
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, 7, ax == 2 ? whiteJadeBricks : bluestone);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, 7, ax == 2 ? whiteJadeBricks : plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, 7, ax == 2 ? whiteJadeBricks : plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, 7, celadonSlab);
        }
        // 月洞门圆弧拱框与门额小青瓷脊顶
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 1, 7,
                PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.WEST, Half.BOTTOM));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 1, 7,
                PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.EAST, Half.BOTTOM));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 4, 7,
                PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.EAST, Half.TOP));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 4, 7,
                PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.WEST, Half.TOP));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 4, 7,
                PenglaiBuildKit.slab(PenglaiJadeBlocks.WHITE_JADE_SLAB.get(), SlabType.TOP));
        for (int lx = -2; lx <= 2; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 7,
                    Math.abs(lx) == 2 ? celadonSlab : celadonTile);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 6, 7, celadonSlab);
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, 8,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 1, 8, PenglaiBuildKit.stoneCourtyardLantern());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 1, 8, PenglaiBuildKit.stoneCourtyardLantern());

        // 东西两侧粉墙与冰裂花格漏窗
        for (int sx : new int[]{-7, 7}) {
            Direction windowFacing = sx < 0 ? Direction.EAST : Direction.WEST;
            for (int lz = -6; lz <= 6; lz++) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 1, lz, bluestone);
                if (Math.abs(lz) <= 1) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 2, lz,
                            PenglaiBuildKit.latticeWindowIce(windowFacing));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 3, lz,
                            PenglaiBuildKit.latticeWindowIce(windowFacing));
                } else {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 2, lz, plasterWall);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 3, lz, plasterWall);
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 4, lz, celadonSlab);
            }
        }

        // 入门素玉屏风影壁（障景绕行）
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, 4,
                    lx == 0 ? chiseledJade : whiteJadeBricks);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, 4,
                    PenglaiBuildKit.jadeScreen(Direction.SOUTH));
        }

        // 北侧冰裂花格窗清逸亭廊
        for (int lx = -5; lx <= 5; lx++) {
            for (int lz = -7; lz <= -3; lz++) {
                boolean rim = Math.abs(lx) == 5 || lz == -7 || lz == -3;
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz,
                        rim ? whiteJadeBricks : cloudJadeTiles);
            }
        }
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, -3,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        }

        int[] colX = {-5, -2, 2, 5};
        int[] colZ = {-7, -3};
        for (int px : colX) {
            for (int pz : colZ) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, px, 2, pz, px, 5, pz, whiteJadePillar);
            }
        }
        for (int lx = -4; lx <= 4; lx++) {
            if (Math.abs(lx) != 2) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, -7, carvedNanmu);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, -7,
                        PenglaiBuildKit.latticeWindowIce(Direction.SOUTH));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, -7,
                        PenglaiBuildKit.latticeWindowIce(Direction.SOUTH));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -7, nanmuBeamX);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -3, nanmuBeamX);
            }
        }
        for (int sx : new int[]{-5, 5}) {
            Direction sideFacing = sx < 0 ? Direction.EAST : Direction.WEST;
            for (int lz = -6; lz <= -4; lz++) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 2, lz, carvedNanmu);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 3, lz,
                        PenglaiBuildKit.latticeWindowIce(sideFacing));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 4, lz,
                        PenglaiBuildKit.latticeWindowIce(sideFacing));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, 5, lz, nanmuBeamZ);
            }
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 5, -2, PenglaiBuildKit.jadeDougong(Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 5, -2, PenglaiBuildKit.jadeDougong(Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 5, -2, PenglaiBuildKit.jadeDougong(Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 5, -2, PenglaiBuildKit.jadeDougong(Direction.SOUTH));

        // 亭廊青瓷歇山屋顶（中心在 lz=-5，避开越界）与悬灯承梁
        buildOffsetPavilionRoof(level, box, pos, cx, baseY, cz, rotation, -5, 6, 6, 3);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 0, 6, -6, 0, 6, -4, nanmuBeamZ);

        // 檐下悬玉风铃与廊内雅设（矮几、青玉博山炉、石凳、单盏悬玉灯）
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 5, -2, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 6, 5, -2, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, -5, PenglaiBuildKit.scholarTable(Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 2, -5, PenglaiBuildKit.jadeCenser());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 2, -5, PenglaiBuildKit.stoneBench(Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 2, -5, PenglaiBuildKit.stoneBench(Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 5, -5, PenglaiBuildKit.jadeLantern(true));
    }

    private static void buildOffsetPavilionRoof(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                                int cx, int baseY, int cz, Rotation rot,
                                                int centerZ, int startLy, int halfX, int halfZ) {
        var tileBlock = PenglaiTileBlocks.CELADON_TILE_BLOCK.get();
        var tileStair = PenglaiTileBlocks.CELADON_TILE_STAIRS.get();
        var tileSlab = PenglaiTileBlocks.CELADON_TILE_SLAB.get();
        BlockState solidTile = tileBlock.defaultBlockState();
        int layers = Math.min(halfX, halfZ);

        for (int layer = 0; layer <= layers; layer++) {
            int sx = halfX - layer;
            int sz = halfZ - layer;
            int ly = startLy + layer;
            if (sx <= 0 || sz <= 0) {
                break;
            }
            for (int lx = -sx; lx <= sx; lx++) {
                if (Math.abs(lx) != sx) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, ly, centerZ - sz,
                            PenglaiBuildKit.stair(tileStair, Direction.SOUTH, Half.BOTTOM));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, ly, centerZ + sz,
                            PenglaiBuildKit.stair(tileStair, Direction.NORTH, Half.BOTTOM));
                }
            }
            for (int dz = -sz; dz <= sz; dz++) {
                if (Math.abs(dz) != sz) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -sx, ly, centerZ + dz,
                            PenglaiBuildKit.stair(tileStair, Direction.EAST, Half.BOTTOM));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, sx, ly, centerZ + dz,
                            PenglaiBuildKit.stair(tileStair, Direction.WEST, Half.BOTTOM));
                }
            }
            BlockState corner = layer == 0 ? solidTile : PenglaiBuildKit.slab(tileSlab, SlabType.BOTTOM);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -sx, ly, centerZ - sz, corner);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, sx, ly, centerZ - sz, corner);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -sx, ly, centerZ + sz, corner);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, sx, ly, centerZ + sz, corner);
        }

        // 内收紧贴角部的四角飞檐
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -halfX - 1, startLy, centerZ - halfZ,
                PenglaiBuildKit.flyingEave(Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -halfX - 1, startLy, centerZ + halfZ,
                PenglaiBuildKit.flyingEave(Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, halfX + 1, startLy, centerZ - halfZ,
                PenglaiBuildKit.flyingEave(Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, halfX + 1, startLy, centerZ + halfZ,
                PenglaiBuildKit.flyingEave(Direction.EAST));

        int ridgeX = Math.max(0, halfX - layers);
        int topLy = startLy + layers;
        for (int lx = -ridgeX; lx <= ridgeX; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, topLy, centerZ, solidTile);
            if (lx == 0) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 0, topLy + 1, centerZ, PenglaiBuildKit.ridgeFinial());
            } else if (lx == -ridgeX) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, topLy + 1, centerZ,
                        PenglaiBuildKit.stair(tileStair, Direction.EAST, Half.BOTTOM));
            } else if (lx == ridgeX) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, topLy + 1, centerZ,
                        PenglaiBuildKit.stair(tileStair, Direction.WEST, Half.BOTTOM));
            } else {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, topLy + 1, centerZ,
                        PenglaiBuildKit.slab(tileSlab, SlabType.BOTTOM));
            }
        }
    }
}
