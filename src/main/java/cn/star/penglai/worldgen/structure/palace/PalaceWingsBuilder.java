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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

public final class PalaceWingsBuilder {
    private PalaceWingsBuilder() {
    }

    public static void build(PalaceChunkPlacer placer) {
        buildSideHall(placer, PalaceLayout.H_W, -1);
        buildSideHall(placer, PalaceLayout.H_E, 1);
        buildEarHall(placer, PalaceLayout.E_W, -1);
        buildEarHall(placer, PalaceLayout.E_E, 1);
    }

    private static void buildSideHall(PalaceChunkPlacer placer, PalaceLayout.Zone zone, int s) {
        if (!placer.intersects(zone)) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState whiteJade = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get().defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState cloudJadeTiles = PenglaiBuildKit.cloudJadeTiles();
        BlockState limePlaster = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState nanmuPillar = PenglaiTimberBlocks.AGED_NANMU_PILLAR.get().defaultBlockState();
        BlockState nanmuBeam = PenglaiTimberBlocks.AGED_NANMU_BEAM.get().defaultBlockState();
        BlockState nanmuPanel = PenglaiTimberBlocks.CARVED_NANMU_PANEL.get().defaultBlockState();
        BlockState chain = Blocks.CHAIN.defaultBlockState();
        Block jadeStair = PenglaiJadeBlocks.WHITE_JADE_STAIRS.get();
        Block nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get();

        Direction faceCourt = s < 0 ? Direction.EAST : Direction.WEST;
        Direction faceBack = faceCourt.getOpposite();

        // 台面 u=3..21, |t|<=18, y=3 (x = s*(23+u), z = 1+t)
        for (int u = 3; u <= 21; u++) {
            int lx = s * (23 + u);
            for (int t = -18; t <= 18; t++) {
                int lz = 1 + t;
                placer.fillInZone(zone, lx, 1, lz, lx, 2, lz, whiteJadeBricks);
                boolean rim = (u == 3 || u == 21 || Math.abs(t) == 18);
                placer.setInZone(zone, lx, 3, lz, rim ? whiteJade : cloudJadeTiles);
            }
        }
        // 正阶 u=0..2、背阶 u=22..24 (|t|<=3)
        for (int u = 0; u <= 2; u++) {
            int lx = s * (23 + u);
            for (int t = -3; t <= 3; t++) {
                int lz = 1 + t;
                if (u > 0) {
                    placer.fillInZone(zone, lx, 1, lz, lx, u, lz, whiteJadeBricks);
                }
                placer.setInZone(zone, lx, u + 1, lz, PenglaiBuildKit.stair(jadeStair, faceBack, Half.BOTTOM));
            }
        }
        for (int u = 22; u <= 24; u++) {
            int lx = s * (23 + u);
            int topY = 25 - u;
            for (int t = -3; t <= 3; t++) {
                int lz = 1 + t;
                if (topY > 1) {
                    placer.fillInZone(zone, lx, 1, lz, lx, topY - 1, lz, whiteJadeBricks);
                }
                placer.setInZone(zone, lx, topY, lz, PenglaiBuildKit.stair(jadeStair, faceCourt, Half.BOTTOM));
            }
        }
        // 南阶 u=11..13, t=19..20 (向北升)
        for (int t = 19; t <= 20; t++) {
            int lz = 1 + t;
            int topY = 22 - t;
            for (int u = 11; u <= 13; u++) {
                int lx = s * (23 + u);
                if (topY > 1) {
                    placer.fillInZone(zone, lx, 1, lz, lx, topY - 1, lz, whiteJadeBricks);
                }
                placer.setInZone(zone, lx, topY, lz, PenglaiBuildKit.stair(jadeStair, Direction.NORTH, Half.BOTTOM));
            }
        }

        // 台缘望柱栏板立于台面之上 (y=4)
        int xFront = s * (23 + 3);
        int xBack = s * (23 + 21);
        placer.buildBalustradeLine(zone, xFront, 1 - 18, xFront, 1 - 4, 4, true);
        placer.buildBalustradeLine(zone, xFront, 1 + 4, xFront, 1 + 18, 4, true);
        placer.buildBalustradeLine(zone, xBack, 1 - 18, xBack, 1 - 4, 4, true);
        placer.buildBalustradeLine(zone, xBack, 1 + 4, xBack, 1 + 18, 4, true);
        placer.buildBalustradeLine(zone, xFront, 1 - 18, xBack, 1 - 18, 4, true);
        placer.buildBalustradeLine(zone, xFront, 1 + 18, s * (23 + 10), 1 + 18, 4, true);
        placer.buildBalustradeLine(zone, s * (23 + 14), 1 + 18, xBack, 1 + 18, 4, true);

        // 五开间柱网 u={5,20}, t={-16,-10,-4,4,10,16}, y=4..12
        int[] colT = {-16, -10, -4, 4, 10, 16};
        for (int t : colT) {
            int lz = 1 + t;
            placer.fillInZone(zone, s * (23 + 5), 4, lz, s * (23 + 5), 12, lz, nanmuPillar);
            placer.fillInZone(zone, s * (23 + 20), 4, lz, s * (23 + 20), 12, lz, nanmuPillar);
            placer.setInZone(zone, s * (23 + 4), 13, lz, PenglaiBuildKit.facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), faceCourt));
            placer.setInZone(zone, s * (23 + 21), 13, lz, PenglaiBuildKit.facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), faceBack));
        }
        // 前后及山墙
        for (int t = -16; t <= 16; t++) {
            int lz = 1 + t;
            boolean isCol = (t == -16 || t == -10 || t == -4 || t == 4 || t == 10 || t == 16);
            if (isCol) {
                continue;
            }
            if (Math.abs(t) <= 3) {
                placer.fillInZone(zone, s * (23 + 5), 4, lz, s * (23 + 5), 9, lz, air);
                placer.fillInZone(zone, s * (23 + 5), 10, lz, s * (23 + 5), 12, lz, limePlaster);
                placer.fillInZone(zone, s * (23 + 20), 4, lz, s * (23 + 20), 9, lz, air);
                placer.fillInZone(zone, s * (23 + 20), 10, lz, s * (23 + 20), 12, lz, limePlaster);
            } else {
                placer.fillInZone(zone, s * (23 + 5), 4, lz, s * (23 + 5), 5, lz, whiteJadeBricks);
                placer.fillInZone(zone, s * (23 + 5), 6, lz, s * (23 + 5), 12, lz, limePlaster);
                placer.fillInZone(zone, s * (23 + 20), 4, lz, s * (23 + 20), 5, lz, whiteJadeBricks);
                placer.fillInZone(zone, s * (23 + 20), 6, lz, s * (23 + 20), 12, lz, limePlaster);
                if (Math.abs(t) == 7 || Math.abs(t) == 13) {
                    BlockState win = s < 0
                            ? PenglaiBuildKit.latticeWindowFret(faceCourt)
                            : PenglaiBuildKit.latticeWindowIce(faceCourt);
                    placer.fillInZone(zone, s * (23 + 5), 7, lz, s * (23 + 5), 9, lz, win);
                    placer.fillInZone(zone, s * (23 + 20), 7, lz, s * (23 + 20), 9, lz, win);
                }
            }
        }
        for (int u = 6; u <= 19; u++) {
            int lx = s * (23 + u);
            placer.fillInZone(zone, lx, 4, 1 - 17, lx, 12, 1 - 17, limePlaster);
            if (u >= 11 && u <= 13) {
                placer.fillInZone(zone, lx, 4, 1 + 17, lx, 9, 1 + 17, air);
                placer.fillInZone(zone, lx, 10, 1 + 17, lx, 12, 1 + 17, limePlaster);
            } else {
                placer.fillInZone(zone, lx, 4, 1 + 17, lx, 12, 1 + 17, limePlaster);
            }
        }
        // 额枋 y=13
        placer.fillInZone(zone, s * (23 + 5), 13, 1 - 17, s * (23 + 5), 13, 1 + 17, nanmuBeam);
        placer.fillInZone(zone, s * (23 + 20), 13, 1 - 17, s * (23 + 20), 13, 1 + 17, nanmuBeam);

        // 下檐黛瓦封闭顶棚 (eaveY=15, rise=5)
        int wx0 = Math.min(s * 23, s * 47);
        int wx1 = Math.max(s * 23, s * 47);
        PalaceRoofBuilder.buildClosedHipRoof(placer, zone, wx0, -19, wx1, 21, 15, 5,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks,
                PenglaiSlateBlocks.INK_TILE_EAVE.get(),
                null,
                false);

        // 上层围护 u=6..18, |t|<=14, y=20..21
        for (int u = 6; u <= 18; u++) {
            int lx = s * (23 + u);
            for (int t = -14; t <= 14; t++) {
                boolean bu = (u == 6 || u == 18);
                boolean bt = (Math.abs(t) == 14);
                if (!bu && !bt) {
                    continue;
                }
                placer.fillInZone(zone, lx, 20, 1 + t, lx, 21, 1 + t,
                        (bu && bt) ? nanmuPillar : ((t + u) % 2 == 0 ? limePlaster : nanmuPanel));
            }
        }
        // 上檐黛瓦配青瓷宝顶 (eaveY=22, rise=9 -> 顶 y=33)
        int ux0 = Math.min(s * (23 + 3), s * (23 + 21));
        int ux1 = Math.max(s * (23 + 3), s * (23 + 21));
        PalaceRoofBuilder.buildClosedHipRoof(placer, zone, ux0, 1 - 16, ux1, 1 + 16, 22, 9,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks,
                PenglaiSlateBlocks.INK_TILE_EAVE.get(),
                PenglaiTileBlocks.CELADON_RIDGE_FINIAL.get(),
                true);

        // 8 椅 8 案面向院心
        for (int u : new int[]{11, 16}) {
            for (int t : new int[]{-11, -5, 5, 11}) {
                placer.setInZone(zone, s * (23 + u), 4, 1 + t, PenglaiBuildKit.immortalHallChair(faceCourt));
                placer.setInZone(zone, s * (23 + u - 2), 4, 1 + t, PenglaiBuildKit.scholarTable(faceCourt));
            }
        }
        // 西问道殿讲道屏风；东藏经清修殿经橱立面
        for (int u = 9; u <= 15; u++) {
            int lx = s * (23 + u);
            if (s < 0) {
                placer.setInZone(zone, lx, 4, 1 - 16, PenglaiBuildKit.jadeScreen(Direction.SOUTH));
            } else {
                placer.fillInZone(zone, lx, 4, 1 - 16, lx, 8, 1 - 16, nanmuPanel);
            }
        }
        // 每殿两盏克制悬灯
        for (int t : new int[]{-8, 8}) {
            int lx = s * (23 + 12);
            placer.fillInZone(zone, lx, 11, 1 + t, lx, 13, 1 + t, chain);
            placer.setInZone(zone, lx, 10, 1 + t, PenglaiBuildKit.jadeLantern(true));
        }
    }

    private static void buildEarHall(PalaceChunkPlacer placer, PalaceLayout.Zone zone, int s) {
        if (!placer.intersects(zone)) {
            return;
        }
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState limePlaster = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState limeTrim = PenglaiRusticBlocks.LIME_PLASTER_TRIM.get().defaultBlockState();
        BlockState nanmuPillar = PenglaiTimberBlocks.AGED_NANMU_PILLAR.get().defaultBlockState();
        BlockState nanmuPanel = PenglaiTimberBlocks.CARVED_NANMU_PANEL.get().defaultBlockState();
        BlockState cloudJade = PenglaiBuildKit.cloudJadeTiles();
        Block nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get();

        int xMin = Math.min(s * 33, s * 45);
        int xMax = Math.max(s * 33, s * 45);
        placer.fillInZone(zone, xMin, 1, -51, xMax, 1, -37, cloudJade);

        for (int lx = xMin; lx <= xMax; lx++) {
            for (int lz = -51; lz <= -37; lz++) {
                boolean bx = (lx == xMin || lx == xMax);
                boolean bz = (lz == -51 || lz == -37);
                if (!bx && !bz) {
                    continue;
                }
                if (bx && bz) {
                    placer.fillInZone(zone, lx, 1, lz, lx, 10, lz, nanmuPillar);
                } else {
                    boolean southDoor = (lz == -37 && Math.abs(lx) >= 38 && Math.abs(lx) <= 40);
                    boolean sideDoor = (Math.abs(lx) == 45 && lz >= -45 && lz <= -43);
                    if (southDoor || sideDoor) {
                        placer.fillInZone(zone, lx, 1, lz, lx, 5, lz, air);
                        placer.fillInZone(zone, lx, 6, lz, lx, 10, lz, limePlaster);
                    } else {
                        placer.setInZone(zone, lx, 1, lz, whiteJadeBricks);
                        placer.setInZone(zone, lx, 2, lz, limeTrim);
                        placer.setInZone(zone, lx, 3, lz, nanmuPanel);
                        placer.fillInZone(zone, lx, 4, lz, lx, 10, lz, limePlaster);
                        if ((bz && (Math.abs(lx) == 35 || Math.abs(lx) == 43)) || (bx && (lz == -48 || lz == -40))) {
                            Direction outDir = bz ? (lz == -51 ? Direction.NORTH : Direction.SOUTH) : (lx < 0 ? Direction.WEST : Direction.EAST);
                            BlockState win = s < 0
                                    ? PenglaiBuildKit.latticeWindowFret(outDir)
                                    : PenglaiBuildKit.latticeWindowIce(outDir);
                            placer.fillInZone(zone, lx, 5, lz, lx, 7, lz, win);
                        }
                    }
                }
            }
        }
        PalaceRoofBuilder.buildClosedHipRoof(placer, zone, zone.x0(), zone.z0(), zone.x1(), zone.z1(), 12, 8,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks,
                PenglaiSlateBlocks.INK_TILE_EAVE.get(),
                PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(),
                true);
    }
}
