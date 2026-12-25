package cn.star.penglai.worldgen.structure.palace;

import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.worldgen.structure.PenglaiBuildKit;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

public final class PalaceCourtyardBuilder {
    // 7x7x8 宽腹短足、外展卷云双耳、素青玉颈环玄黄母气巨鼎逐层矩阵 (ly = 4..11)
    private static final String[][] DING_LAYERS = {
            {
                    ".......",
                    "...D...",
                    ".......",
                    ".......",
                    ".......",
                    ".D...D.",
                    "......."
            },
            {
                    ".......",
                    ".CCCCC.",
                    ".CDDDC.",
                    ".CDDDC.",
                    ".CDDDC.",
                    ".CCCCC.",
                    "......."
            },
            {
                    "..CCC..",
                    ".CDDDC.",
                    "CDDODDC",
                    "CDOFODC",
                    "CDDODDC",
                    ".CDDDC.",
                    "..CCC.."
            },
            {
                    "..CCC..",
                    ".C...C.",
                    "C.....C",
                    "C.....C",
                    "C.....C",
                    ".C...C.",
                    "..CCC.."
            },
            {
                    ".......",
                    "..JJJ..",
                    ".J...J.",
                    ".J...J.",
                    ".J...J.",
                    "..JJJ..",
                    "......."
            },
            {
                    ".......",
                    "..CCC..",
                    "CC...CC",
                    ".C...C.",
                    "CC...CC",
                    "..CCC..",
                    "......."
            },
            {
                    ".......",
                    ".......",
                    "C.....C",
                    ".......",
                    "C.....C",
                    ".......",
                    "......."
            },
            {
                    ".......",
                    ".......",
                    ".C...C.",
                    ".C...C.",
                    ".C...C.",
                    ".......",
                    "......."
            }
    };

    private PalaceCourtyardBuilder() {
    }

    public static void build(PalaceChunkPlacer placer) {
        buildRitualAltarAndDing(placer);
        buildCourtyardPlazas(placer);
        buildBackGarden(placer);
        buildPineGardens(placer);
        buildStoneCourts(placer);
    }

    private static void buildRitualAltarAndDing(PalaceChunkPlacer placer) {
        PalaceLayout.Zone z = PalaceLayout.A_DING;
        if (!placer.intersects(z)) {
            return;
        }
        BlockState whiteJade = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get().defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        Block jadeStair = PenglaiJadeBlocks.WHITE_JADE_STAIRS.get();

        // 三层白玉礼坛（坛心 0,0,1）
        int[] halfs = {8, 6, 4};
        for (int tier = 0; tier < 3; tier++) {
            int ly = tier + 1;
            int r = halfs[tier];
            for (int lx = -r; lx <= r; lx++) {
                for (int v = -r; v <= r; v++) {
                    int lz = 1 + v;
                    int ring = Math.max(Math.abs(lx), Math.abs(v));
                    boolean isStair = ring == r && Math.min(Math.abs(lx), Math.abs(v)) <= 1;
                    if (isStair) {
                        Direction dir = Math.abs(lx) > Math.abs(v)
                                ? (lx < 0 ? Direction.EAST : Direction.WEST)
                                : (v < 0 ? Direction.SOUTH : Direction.NORTH);
                        placer.setInZone(z, lx, ly, lz, PenglaiBuildKit.stair(jadeStair, dir, Half.BOTTOM));
                    } else {
                        placer.setInZone(z, lx, ly, lz, ring == r ? whiteJade : whiteJadeBricks);
                    }
                }
            }
        }

        // 7x7x8 宽腹短足、外展双耳、素青玉颈环玄黄母气巨鼎 (base=4, x=-3..3, z=-2..4, y=4..11)
        BlockState exposedCopper = Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState();
        BlockState celadon = PenglaiTileBlocks.CELADON_TILE_BLOCK.get().defaultBlockState();
        BlockState starStone = PenglaiTileBlocks.EXTINGUISHED_STAR_STONE.get().defaultBlockState();
        BlockState ochreFroglight = Blocks.OCHRE_FROGLIGHT.defaultBlockState();
        BlockState campfire = Blocks.CAMPFIRE.defaultBlockState()
                .setValue(CampfireBlock.LIT, true)
                .setValue(CampfireBlock.WATERLOGGED, false);
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dy = 0; dy < DING_LAYERS.length; dy++) {
            String[] rows = DING_LAYERS[dy];
            int ly = 4 + dy;
            for (int row = 0; row < 7; row++) {
                int lz = -2 + row;
                String line = rows[row];
                for (int col = 0; col < 7; col++) {
                    int lx = -3 + col;
                    BlockState st = switch (line.charAt(col)) {
                        case 'C' -> exposedCopper;
                        case 'J' -> celadon;
                        case 'D' -> starStone;
                        case 'O' -> ochreFroglight;
                        case 'F' -> campfire;
                        default -> air;
                    };
                    placer.setInZone(z, lx, ly, lz, st);
                }
            }
        }
    }

    private static void buildCourtyardPlazas(PalaceChunkPlacer placer) {
        BlockState cloudJade = PenglaiBuildKit.cloudJadeTiles();
        BlockState whiteJade = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get().defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();

        // 北礼坪 C_N + 2 尊小鼎
        if (placer.intersects(PalaceLayout.C_N)) {
            PalaceLayout.Zone cn = PalaceLayout.C_N;
            placer.fillInZone(cn, -22, 0, -19, -7, 0, -8, cloudJade);
            placer.fillInZone(cn, 7, 0, -19, 22, 0, -8, cloudJade);
            for (int side : new int[]{-1, 1}) {
                int dx = side * 16;
                placer.fillInZone(cn, dx - 1, 1, -15, dx + 1, 1, -13, whiteJadeBricks);
                placer.setInZone(cn, dx, 1, -14, whiteJade);
                placer.setInZone(cn, dx, 2, -14, PenglaiBuildKit.immortalTripodDing());
                placer.setInZone(cn, side * 9, 1, -11, PenglaiBuildKit.lotusBasin());
            }
        }

        // 前广场 P_FRONT + 2 尊小鼎 + 克制石灯长凳
        if (placer.intersects(PalaceLayout.P_FRONT)) {
            PalaceLayout.Zone pf = PalaceLayout.P_FRONT;
            placer.fillInZone(pf, -22, 0, 22, -7, 0, 63, cloudJade);
            placer.fillInZone(pf, 7, 0, 22, 22, 0, 63, cloudJade);
            for (int side : new int[]{-1, 1}) {
                placer.setInZone(pf, side * 13, 1, 44, PenglaiBuildKit.immortalTripodDing());
                placer.setInZone(pf, side * 8, 1, 56, PenglaiBuildKit.stoneCourtyardLantern());
                placer.setInZone(pf, side * 8, 1, 28, PenglaiBuildKit.stoneCourtyardLantern());
                placer.setInZone(pf, side * 16, 1, 36, PenglaiBuildKit.stoneBench(side < 0 ? Direction.EAST : Direction.WEST));
            }
        }

        // 绕行坪 C_W / C_E / C_S
        if (placer.intersects(PalaceLayout.C_W)) {
            placer.fillInZone(PalaceLayout.C_W, -22, 0, -7, -9, 0, 9, cloudJade);
        }
        if (placer.intersects(PalaceLayout.C_E)) {
            placer.fillInZone(PalaceLayout.C_E, 9, 0, -7, 22, 0, 9, cloudJade);
        }
        if (placer.intersects(PalaceLayout.C_S)) {
            placer.fillInZone(PalaceLayout.C_S, -22, 0, 10, -7, 0, 21, cloudJade);
            placer.fillInZone(PalaceLayout.C_S, 7, 0, 10, 22, 0, 21, cloudJade);
        }
    }

    private static void buildBackGarden(PalaceChunkPlacer placer) {
        PalaceLayout.Zone z = PalaceLayout.B_BACK_GARDEN;
        if (!placer.intersects(z)) {
            return;
        }
        BlockState moss = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
        BlockState jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState();
        BlockState orchid = PenglaiNatureBlocks.SPIRIT_ORCHID.get().defaultBlockState();
        BlockState lily = PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState();

        for (int side : new int[]{-1, 1}) {
            int x0 = side < 0 ? -42 : 20;
            int x1 = side < 0 ? -20 : 42;
            placer.fillInZone(z, x0, 0, -63, x1, 0, -62, moss);
            placer.setInZone(z, side * 24, 1, -56, jadeRock);
            placer.setInZone(z, side * 25, 1, -56, jadeRock);
            placer.setInZone(z, side * 24, 2, -56, jadeRock);
            placer.setInZone(z, side * 26, 1, -56, orchid);
            placer.setInZone(z, side * 22, 1, -56, lily);
            placeClippedPine(placer, z, side * 31, -62);
        }
    }

    private static void buildPineGardens(PalaceChunkPlacer placer) {
        for (int side : new int[]{-1, 1}) {
            PalaceLayout.Zone z = side < 0 ? PalaceLayout.F_PINE_W : PalaceLayout.F_PINE_E;
            if (!placer.intersects(z)) {
                continue;
            }
            BlockState moss = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
            BlockState jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState();
            BlockState orchid = PenglaiNatureBlocks.SPIRIT_ORCHID.get().defaultBlockState();
            BlockState lily = PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState();

            int px0 = side < 0 ? -45 : 25;
            int px1 = side < 0 ? -25 : 45;
            placer.fillInZone(z, px0, 0, 35, px1, 0, 60, moss);
            // 留出 |x|=33..37 游径
            int walk0 = side < 0 ? -37 : 33;
            int walk1 = side < 0 ? -33 : 37;
            placer.fillInZone(z, walk0, 0, 31, walk1, 0, 63, PenglaiBuildKit.cloudJadeTiles());

            placeClippedPine(placer, z, side * 29, 41);
            placeClippedPine(placer, z, side * 41, 52);
            placer.setInZone(z, side * 28, 1, 55, jadeRock);
            placer.setInZone(z, side * 29, 1, 55, jadeRock);
            placer.setInZone(z, side * 28, 2, 55, jadeRock);
            placer.setInZone(z, side * 40, 1, 40, orchid);
            placer.setInZone(z, side * 41, 1, 42, lily);
            placer.setInZone(z, side * 35, 1, 47, PenglaiBuildKit.lotusBasin());
        }
    }

    private static void buildStoneCourts(PalaceChunkPlacer placer) {
        for (int side : new int[]{-1, 1}) {
            PalaceLayout.Zone z = side < 0 ? PalaceLayout.R_STONE_W : PalaceLayout.R_STONE_E;
            if (!placer.intersects(z)) {
                continue;
            }
            BlockState mossy = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
            BlockState jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState();
            BlockState lily = PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState();

            placer.setInZone(z, side * 39, 0, -22, mossy);
            placer.setInZone(z, side * 43, 1, -22, jadeRock);
            placer.setInZone(z, side * 43, 2, -22, jadeRock);
            placer.setInZone(z, side * 35, 1, -22, lily);
        }
    }

    private static void placeClippedPine(PalaceChunkPlacer placer, PalaceLayout.Zone zone, int tx, int tz) {
        BlockState log = PenglaiNatureBlocks.AZURE_PINE_LOG.get().defaultBlockState();
        BlockState leaves = PenglaiNatureBlocks.AZURE_PINE_LEAVES.get().defaultBlockState();
        placer.fillInZone(zone, tx, 1, tz, tx, 6, tz, log);
        for (int dy = 4; dy <= 8; dy++) {
            int r = dy >= 7 ? 1 : (dy >= 5 ? 2 : 3);
            if (dy == 8) {
                placer.setInZone(zone, tx, dy, tz, leaves);
                continue;
            }
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= r + 1) {
                        if (!(dx == 0 && dz == 0 && dy <= 6)) {
                            placer.setInZone(zone, tx + dx, dy, tz + dz, leaves);
                        }
                    }
                }
            }
        }
    }
}
