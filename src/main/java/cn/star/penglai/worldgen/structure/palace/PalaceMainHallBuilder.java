package cn.star.penglai.worldgen.structure.palace;

import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.worldgen.structure.PenglaiBuildKit;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

public final class PalaceMainHallBuilder {
    private PalaceMainHallBuilder() {
    }

    public static void build(PalaceChunkPlacer placer) {
        PalaceLayout.Zone z = PalaceLayout.M_MAIN_HALL;
        if (!placer.intersects(z)) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState whiteJade = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get().defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState chiseledJade = PenglaiJadeBlocks.CHISELED_WHITE_JADE.get().defaultBlockState();
        BlockState celadonStele = PenglaiJadeBlocks.CELADON_JADE_STELE_WALL.get().defaultBlockState();
        BlockState bluestone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState crackedBluestone = PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState cloudJadeTiles = PenglaiBuildKit.cloudJadeTiles();
        BlockState limePlaster = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState nanmuPillar = PenglaiTimberBlocks.AGED_NANMU_PILLAR.get().defaultBlockState();
        BlockState nanmuBeam = PenglaiTimberBlocks.AGED_NANMU_BEAM.get().defaultBlockState();
        BlockState nanmuPanel = PenglaiTimberBlocks.CARVED_NANMU_PANEL.get().defaultBlockState();
        BlockState chain = Blocks.CHAIN.defaultBlockState();
        Block jadeStair = PenglaiJadeBlocks.WHITE_JADE_STAIRS.get();
        Block nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get();

        // 台基 y=1..4，面层云纹青玉砖配白玉整块包边
        placer.fillInZone(z, -28, 1, -50, 28, 3, -24, whiteJadeBricks);
        for (int lx = -28; lx <= 28; lx++) {
            for (int lz = -50; lz <= -24; lz++) {
                boolean border = Math.abs(lx) == 28 || lz == -50 || lz == -24;
                boolean axis = Math.abs(lx) <= 4;
                BlockState floor = border ? whiteJade : (axis ? (lz % 3 == 0 ? chiseledJade : whiteJade) : cloudJadeTiles);
                placer.setInZone(z, lx, 4, lz, floor);
            }
        }
        // 东西廊口平台，衔接 K-N 高端
        placer.fillInZone(z, -30, 1, -32, -29, 4, -30, whiteJadeBricks);
        placer.fillInZone(z, 29, 1, -32, 30, 4, -30, whiteJadeBricks);

        // 南御阶 |x|<=5, z=-20..-23（朝北升 y=1..4）
        for (int lz = -20; lz >= -23; lz--) {
            int topY = -lz - 19;
            if (topY > 1) {
                placer.fillInZone(z, -5, 1, lz, 5, topY - 1, lz, whiteJadeBricks);
            }
            placer.fillInZone(z, -5, topY, lz, 5, topY, lz, PenglaiBuildKit.stair(jadeStair, Direction.NORTH, Half.BOTTOM));
            placer.fillInZone(z, -5, 1, lz, -5, topY, lz, whiteJadeBricks);
            placer.fillInZone(z, 5, 1, lz, 5, topY, lz, whiteJadeBricks);
        }
        // 北返阶 |x|=17..19, z=-54..-51（朝南升 y=1..4）
        for (int lz = -54; lz <= -51; lz++) {
            int topY = lz + 55;
            for (int side : new int[]{-1, 1}) {
                int x0 = side > 0 ? 17 : -19;
                int x1 = side > 0 ? 19 : -17;
                if (topY > 1) {
                    placer.fillInZone(z, x0, 1, lz, x1, topY - 1, lz, whiteJadeBricks);
                }
                placer.fillInZone(z, x0, topY, lz, x1, topY, lz, PenglaiBuildKit.stair(jadeStair, Direction.SOUTH, Half.BOTTOM));
            }
        }

        // 台缘望柱栏板完整立于台面之上 (y=5)
        placer.buildBalustradeLine(z, -28, -24, -6, -24, 5, true);
        placer.buildBalustradeLine(z, 6, -24, 28, -24, 5, true);
        placer.buildBalustradeLine(z, -28, -50, -20, -50, 5, true);
        placer.buildBalustradeLine(z, -16, -50, 16, -50, 5, true);
        placer.buildBalustradeLine(z, 20, -50, 28, -50, 5, true);
        placer.buildBalustradeLine(z, -28, -49, -28, -33, 5, true);
        placer.buildBalustradeLine(z, -28, -29, -28, -25, 5, true);
        placer.buildBalustradeLine(z, 28, -49, 28, -33, 5, true);
        placer.buildBalustradeLine(z, 28, -29, 28, -25, 5, true);

        // 外檐十轴九开间柱网 (y=5..21)
        int[] outerX = {-26, -21, -16, -11, -5, 5, 11, 16, 21, 26};
        for (int px : outerX) {
            placer.fillInZone(z, px, 5, -26, px, 21, -26, nanmuPillar);
            placer.fillInZone(z, px, 5, -49, px, 21, -49, nanmuPillar);
            boolean centerBay = Math.abs(px) == 5;
            BlockState dgS = centerBay ? PenglaiBuildKit.jadeDougong(Direction.SOUTH) : PenglaiBuildKit.facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH);
            BlockState dgN = centerBay ? PenglaiBuildKit.jadeDougong(Direction.NORTH) : PenglaiBuildKit.facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH);
            placer.setInZone(z, px, 22, -25, dgS);
            placer.setInZone(z, px, 22, -50, dgN);
        }
        for (int pz : new int[]{-43, -37, -33}) {
            placer.fillInZone(z, -26, 5, pz, -26, 21, pz, nanmuPillar);
            placer.fillInZone(z, 26, 5, pz, 26, 21, pz, nanmuPillar);
            placer.setInZone(z, -27, 22, pz, PenglaiBuildKit.facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.WEST));
            placer.setInZone(z, 27, 22, pz, PenglaiBuildKit.facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.EAST));
        }
        // 内金柱（退让宝座与两序座椅）
        for (int px : new int[]{-22, -10, 10, 22}) {
            for (int pz : new int[]{-44, -33}) {
                placer.fillInZone(z, px, 5, pz, px, 22, pz, nanmuPillar);
            }
        }

        // 外墙 y=5..19（保留南/北/侧通高门洞，嵌入冰裂与回纹高窗）
        for (int lx = -25; lx <= 25; lx++) {
            boolean isCol = (Math.abs(lx) == 21 || Math.abs(lx) == 16 || Math.abs(lx) == 11 || Math.abs(lx) == 5);
            if (!isCol) {
                if (Math.abs(lx) <= 4) {
                    placer.fillInZone(z, lx, 5, -26, lx, 12, -26, air);
                    placer.fillInZone(z, lx, 13, -26, lx, 19, -26, limePlaster);
                    placer.fillInZone(z, lx, 14, -26, lx, 17, -26, PenglaiBuildKit.latticeWindowFret(Direction.SOUTH));
                } else {
                    placer.fillInZone(z, lx, 5, -26, lx, 7, -26, whiteJadeBricks);
                    placer.fillInZone(z, lx, 8, -26, lx, 19, -26, limePlaster);
                    if (Math.abs(lx) == 18 || Math.abs(lx) == 13 || Math.abs(lx) == 8 || Math.abs(lx) == 23) {
                        placer.fillInZone(z, lx, 9, -26, lx, 14, -26, PenglaiBuildKit.latticeWindowIce(Direction.SOUTH));
                    }
                }

                if (Math.abs(lx) >= 17 && Math.abs(lx) <= 19) {
                    placer.fillInZone(z, lx, 5, -49, lx, 12, -49, air);
                    placer.fillInZone(z, lx, 13, -49, lx, 19, -49, limePlaster);
                } else {
                    placer.fillInZone(z, lx, 5, -49, lx, 7, -49, whiteJadeBricks);
                    placer.fillInZone(z, lx, 8, -49, lx, 19, -49, limePlaster);
                }
            }
        }
        for (int lz = -48; lz <= -27; lz++) {
            boolean isCol = (lz == -43 || lz == -37 || lz == -33);
            if (!isCol) {
                for (int side : new int[]{-1, 1}) {
                    int wx = side * 26;
                    Direction outX = side > 0 ? Direction.EAST : Direction.WEST;
                    if (lz >= -32 && lz <= -30) {
                        placer.fillInZone(z, wx, 5, lz, wx, 12, lz, air);
                        placer.fillInZone(z, wx, 13, lz, wx, 19, lz, limePlaster);
                    } else {
                        placer.fillInZone(z, wx, 5, lz, wx, 7, lz, whiteJadeBricks);
                        placer.fillInZone(z, wx, 8, lz, wx, 19, lz, limePlaster);
                        if (lz == -40 || lz == -35) {
                            placer.fillInZone(z, wx, 9, lz, wx, 14, lz, PenglaiBuildKit.latticeWindowFret(outX));
                        }
                    }
                }
            }
        }
        // 额枋 y=20..21
        placer.fillInZone(z, -26, 20, -26, 26, 21, -26, nanmuBeam);
        placer.fillInZone(z, -26, 20, -49, 26, 21, -49, nanmuBeam);
        placer.fillInZone(z, -26, 20, -49, -26, 21, -26, nanmuBeam);
        placer.fillInZone(z, 26, 20, -49, 26, 21, -26, nanmuBeam);

        // 下层黛瓦封闭腰檐 (eaveY=24, rise=6 -> 收平至 y=30)
        PalaceRoofBuilder.buildClosedHipRoof(placer, z, -30, -54, 30, -22, 24, 6,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks,
                PenglaiSlateBlocks.INK_TILE_EAVE.get(),
                null,
                false);

        // 上层明层围护 x=-22..22, z=-46..-30, y=31..37
        for (int lx = -22; lx <= 22; lx++) {
            for (int lz = -46; lz <= -30; lz++) {
                boolean bx = Math.abs(lx) == 22;
                boolean bz = lz == -46 || lz == -30;
                if (!bx && !bz) {
                    continue;
                }
                boolean isCorner = bx && bz;
                boolean isPost = isCorner || (bz && Math.abs(lx) % 6 == 0) || (bx && (lz == -41 || lz == -35));
                if (isPost) {
                    placer.fillInZone(z, lx, 31, lz, lx, 37, lz, nanmuPillar);
                } else {
                    placer.setInZone(z, lx, 31, lz, nanmuPanel);
                    placer.setInZone(z, lx, 32, lz, whiteJadeBricks);
                    Direction outDir = bz ? (lz == -46 ? Direction.NORTH : Direction.SOUTH) : (lx < 0 ? Direction.WEST : Direction.EAST);
                    BlockState win = ((lx + lz) & 1) == 0
                            ? PenglaiBuildKit.latticeWindowIce(outDir)
                            : PenglaiBuildKit.latticeWindowFret(outDir);
                    placer.fillInZone(z, lx, 33, lz, lx, 35, lz, win);
                    placer.fillInZone(z, lx, 36, lz, lx, 37, lz, nanmuBeam);
                }
            }
        }
        // 上檐青瓷大屋顶 (eaveY=39, rise=12 -> 顶脊 y=52, 吻兽 y=54)
        PalaceRoofBuilder.buildClosedHipRoof(placer, z, -26, -50, 26, -26, 39, 12,
                PenglaiTileBlocks.CELADON_TILE_BLOCK.get(),
                PenglaiTileBlocks.CELADON_TILE_STAIRS.get(),
                PenglaiTileBlocks.CELADON_TILE_SLAB.get(),
                nanmuPlanks,
                PenglaiTileBlocks.CELADON_FLYING_EAVE.get(),
                PenglaiTileBlocks.CELADON_RIDGE_FINIAL.get(),
                true);

        // 剑痕青玉石壁 29x13 (x=-14..14, z=-48, y=5..17)
        for (int lx = -14; lx <= 14; lx++) {
            for (int ly = 5; ly <= 17; ly++) {
                double slash = (lx + 2.0) * 0.36 + (ly - 11.2);
                BlockState wallState;
                if (Math.abs(slash) < 0.45) {
                    wallState = crackedBluestone;
                } else if (Math.abs(slash) < 1.15) {
                    wallState = ((lx + ly) & 1) == 0 ? celadonStele : bluestone;
                } else {
                    wallState = (ly == 5 || ly == 17) ? whiteJadeBricks : celadonStele;
                }
                placer.setInZone(z, lx, ly, -48, wallState);
            }
        }

        // 三层须弥宝座台 (y=5..7)
        placer.fillInZone(z, -7, 5, -47, 7, 5, -39, chiseledJade);
        placer.fillInZone(z, -6, 6, -47, 6, 6, -40, whiteJadeBricks);
        placer.fillInZone(z, -5, 7, -47, 5, 7, -41, whiteJade);
        placer.fillInZone(z, -2, 5, -39, 2, 5, -39, PenglaiBuildKit.stair(jadeStair, Direction.NORTH, Half.BOTTOM));
        placer.fillInZone(z, -2, 6, -40, 2, 6, -40, PenglaiBuildKit.stair(jadeStair, Direction.NORTH, Half.BOTTOM));
        placer.fillInZone(z, -2, 7, -41, 2, 7, -41, PenglaiBuildKit.stair(jadeStair, Direction.NORTH, Half.BOTTOM));

        // 五扇山水屏风与太虚素玉宝座
        for (int sx : new int[]{-4, -2, 0, 2, 4}) {
            placer.setInZone(z, sx, 8, -46, PenglaiBuildKit.jadeScreen(Direction.SOUTH));
        }
        placer.setInZone(z, 0, 8, -43, PenglaiBuildKit.immortalJadeThrone(Direction.SOUTH));
        placer.setInZone(z, -4, 8, -41, PenglaiBuildKit.jadeCenser());
        placer.setInZone(z, 4, 8, -41, PenglaiBuildKit.jadeCenser());

        // 东西两序 12 椅 12 案（坐席朝北 -Z 面向宝座）
        int[] chairRows = {-41, -36, -31};
        for (int px : new int[]{-18, -13, 13, 18}) {
            for (int rz : chairRows) {
                placer.setInZone(z, px, 5, rz, PenglaiBuildKit.immortalHallChair(Direction.NORTH));
                placer.setInZone(z, px, 5, rz - 2, PenglaiBuildKit.scholarTable(Direction.NORTH));
            }
        }

        // 明间梁下两盏克制悬灯
        for (int side : new int[]{-1, 1}) {
            int lx = side * 7;
            placer.fillInZone(z, lx, 19, -28, lx, 22, -28, chain);
            placer.setInZone(z, lx, 18, -28, PenglaiBuildKit.jadeLantern(true));
        }
    }
}
