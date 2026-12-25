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

public final class PalaceGateGalleryBuilder {
    private PalaceGateGalleryBuilder() {
    }

    public static void build(PalaceChunkPlacer placer) {
        buildSouthGate(placer);
        buildCornerTower(placer, PalaceLayout.T_NW, -54, -70);
        buildCornerTower(placer, PalaceLayout.T_NE, 54, -70);
        buildCornerTower(placer, PalaceLayout.T_SW, -54, 70);
        buildCornerTower(placer, PalaceLayout.T_SE, 54, 70);

        buildGallerySegment(placer, PalaceLayout.N_GALLERY, false, -70, -47, 47, new int[]{-35, -34, -33, 33, 34, 35});
        buildGallerySegment(placer, PalaceLayout.S_GALLERY_W, false, 70, -47, -17, new int[]{-35, -34, -33});
        buildGallerySegment(placer, PalaceLayout.S_GALLERY_E, false, 70, 17, 47, new int[]{33, 34, 35});
        buildGallerySegment(placer, PalaceLayout.L_W, true, -54, -63, 63, new int[]{-45, -44, -43, -32, -31, -30, -29, -28, -27, -26, -2, -1, 0, 1, 2, 3, 4, 23, 24, 25, 26, 27, 28, 29});
        buildGallerySegment(placer, PalaceLayout.L_E, true, 54, -63, 63, new int[]{-45, -44, -43, -32, -31, -30, -29, -28, -27, -26, -2, -1, 0, 1, 2, 3, 4, 23, 24, 25, 26, 27, 28, 29});

        buildCrossGallery(placer, PalaceLayout.K_N_W, -29, -47, -31, true, -1);
        buildCrossGallery(placer, PalaceLayout.K_N_E, -29, 31, 47, true, 1);
        buildCrossGallery(placer, PalaceLayout.K_S_W, 26, -47, -23, false, -1);
        buildCrossGallery(placer, PalaceLayout.K_S_E, 26, 23, 47, false, 1);
    }

    private static void buildSouthGate(PalaceChunkPlacer placer) {
        PalaceLayout.Zone z = PalaceLayout.G_GATE;
        if (!placer.intersects(z)) {
            return;
        }
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState weatheredSlate = PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get().defaultBlockState();
        BlockState nanmuPillar = PenglaiTimberBlocks.AGED_NANMU_PILLAR.get().defaultBlockState();
        BlockState nanmuBeam = PenglaiTimberBlocks.AGED_NANMU_BEAM.get().defaultBlockState();
        BlockState limePlaster = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState chain = Blocks.CHAIN.defaultBlockState();
        Block nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get();

        // 两道门墙 z=65, 75 与三洞门口
        for (int wz : new int[]{65, 75}) {
            for (int lx = -14; lx <= 14; lx++) {
                boolean mainHole = Math.abs(lx) <= 4;
                boolean sideHole = Math.abs(lx) >= 10 && Math.abs(lx) <= 12;
                if (mainHole) {
                    placer.fillInZone(z, lx, 1, wz, lx, 9, wz, air);
                    placer.setInZone(z, lx, 10, wz, nanmuBeam);
                } else if (sideHole) {
                    placer.fillInZone(z, lx, 1, wz, lx, 7, wz, air);
                    placer.fillInZone(z, lx, 8, wz, lx, 10, wz, weatheredSlate);
                } else {
                    placer.fillInZone(z, lx, 1, wz, lx, 3, wz, whiteJadeBricks);
                    placer.fillInZone(z, lx, 4, wz, lx, 10, wz, weatheredSlate);
                }
            }
        }
        for (int px : new int[]{-14, -9, -5, 5, 9, 14}) {
            placer.fillInZone(z, px, 1, 66, px, 10, 66, nanmuPillar);
            placer.fillInZone(z, px, 1, 74, px, 10, 74, nanmuPillar);
            placer.setInZone(z, px, 10, 76, PenglaiBuildKit.facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH));
            placer.setInZone(z, px, 10, 64, PenglaiBuildKit.facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        }

        // 下檐黛瓦 (eaveY=11, rise=3)
        PalaceRoofBuilder.buildClosedHipRoof(placer, z, -16, 64, 16, 76, 11, 3,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks,
                PenglaiSlateBlocks.INK_TILE_EAVE.get(),
                null,
                false);

        // 上层围护 |x|<=11, z=68..72, y=15..17
        for (int lx = -11; lx <= 11; lx++) {
            for (int lz = 68; lz <= 72; lz++) {
                boolean bx = Math.abs(lx) == 11;
                boolean bz = (lz == 68 || lz == 72);
                if (!bx && !bz) {
                    continue;
                }
                placer.fillInZone(z, lx, 15, lz, lx, 17, lz, (bx && bz) ? nanmuPillar : limePlaster);
            }
        }
        // 上檐 (eaveY=18, rise=4 -> 脊 23, 吻 24)
        PalaceRoofBuilder.buildClosedHipRoof(placer, z, -13, 66, 13, 74, 18, 4,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks,
                PenglaiSlateBlocks.INK_TILE_EAVE.get(),
                PenglaiTileBlocks.CELADON_RIDGE_FINIAL.get(),
                true);

        // 两盏克制山门玉灯
        for (int lx : new int[]{-7, 7}) {
            placer.fillInZone(z, lx, 8, 70, lx, 9, 70, chain);
            placer.setInZone(z, lx, 7, 70, PenglaiBuildKit.jadeLantern(true));
        }
    }

    private static void buildCornerTower(PalaceChunkPlacer placer, PalaceLayout.Zone zone, int cx, int cz) {
        if (!placer.intersects(zone)) {
            return;
        }
        BlockState nanmuPillar = PenglaiTimberBlocks.AGED_NANMU_PILLAR.get().defaultBlockState();
        BlockState weatheredSlate = PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get().defaultBlockState();
        BlockState limePlaster = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState chain = Blocks.CHAIN.defaultBlockState();
        Block nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get();

        // 中心柱与四角柱，底层廊道平交贯通
        placer.fillInZone(zone, cx, 1, cz, cx, 27, cz, nanmuPillar);
        for (int dx : new int[]{-4, 4}) {
            for (int dz : new int[]{-4, 4}) {
                placer.fillInZone(zone, cx + dx, 1, cz + dz, cx + dx, 14, cz + dz, nanmuPillar);
                placer.setInZone(zone, cx + dx, 1, cz + dz, weatheredSlate);
            }
        }
        // 楼板 y=9, 21
        placer.fillInZone(zone, cx - 4, 9, cz - 4, cx + 4, 9, cz + 4, nanmuPlanks.defaultBlockState());
        placer.fillInZone(zone, cx - 4, 21, cz - 4, cx + 4, 21, cz + 4, nanmuPlanks.defaultBlockState());

        // 中层围护 y=10..14
        buildTowerWallRing(placer, zone, cx, cz, 4, 10, 14, nanmuPillar, limePlaster);
        // 下檐 eaveY=15, rise=3
        PalaceRoofBuilder.buildClosedHipRoof(placer, zone, zone.x0(), zone.z0(), zone.x1(), zone.z1(), 15, 3,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks,
                PenglaiSlateBlocks.INK_TILE_EAVE.get(),
                null,
                false);

        // 上层围护 y=22..27
        buildTowerWallRing(placer, zone, cx, cz, 4, 22, 27, nanmuPillar, limePlaster);
        // 上檐 11x11 eaveY=28, rise=5 -> 顶座 34, 刹 35
        PalaceRoofBuilder.buildClosedHipRoof(placer, zone, cx - 5, cz - 5, cx + 5, cz + 5, 28, 5,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks,
                PenglaiSlateBlocks.INK_TILE_EAVE.get(),
                PenglaiTileBlocks.CELADON_RIDGE_FINIAL.get(),
                true);

        placer.setInZone(zone, cx, 7, cz + 2, chain);
        placer.setInZone(zone, cx, 6, cz + 2, PenglaiBuildKit.jadeLantern(true));
    }

    private static void buildTowerWallRing(PalaceChunkPlacer placer, PalaceLayout.Zone zone,
                                           int cx, int cz, int r, int y0, int y1,
                                           BlockState pillar, BlockState wall) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                boolean bx = Math.abs(dx) == r;
                boolean bz = Math.abs(dz) == r;
                if (!bx && !bz) {
                    continue;
                }
                if (bx && bz) {
                    placer.fillInZone(zone, cx + dx, y0, cz + dz, cx + dx, y1, cz + dz, pillar);
                } else {
                    placer.fillInZone(zone, cx + dx, y0, cz + dz, cx + dx, y1, cz + dz, wall);
                    if ((bx && Math.abs(dz) <= 1) || (bz && Math.abs(dx) <= 1)) {
                        Direction outDir = bz ? (dz < 0 ? Direction.NORTH : Direction.SOUTH) : (dx < 0 ? Direction.WEST : Direction.EAST);
                        placer.fillInZone(zone, cx + dx, y0 + 2, cz + dz, cx + dx, y1 - 2, cz + dz,
                                PenglaiBuildKit.latticeWindowIce(outDir));
                    }
                }
            }
        }
    }

    private static void buildGallerySegment(PalaceChunkPlacer placer, PalaceLayout.Zone zone,
                                            boolean alongZ, int axisCenter, int start, int end, int[] openings) {
        if (!placer.intersects(zone)) {
            return;
        }
        BlockState nanmuPillar = PenglaiTimberBlocks.AGED_NANMU_PILLAR.get().defaultBlockState();
        BlockState nanmuBeam = PenglaiTimberBlocks.AGED_NANMU_BEAM.get().defaultBlockState();
        Block nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get();

        for (int c = start; c <= end; c++) {
            if (Math.floorMod(c - start, 5) == 0) {
                boolean isOpen = contains(openings, c);
                for (int q : new int[]{-4, 0, 4}) {
                    int lx = alongZ ? axisCenter + q : c;
                    int lz = alongZ ? c : axisCenter + q;
                    boolean skipInner = isOpen && ((alongZ && (axisCenter < 0 ? q == 4 : q == -4))
                            || (!alongZ && (axisCenter < 0 ? q == 4 : q == -4)));
                    if (!skipInner) {
                        placer.fillInZone(zone, lx, 1, lz, lx, 7, lz, nanmuPillar);
                    } else {
                        placer.setInZone(zone, lx, 7, lz, nanmuBeam);
                    }
                }
            }
        }
        PalaceRoofBuilder.buildGalleryRoof(placer, zone, alongZ, axisCenter, start, end, 8, 13,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks);
    }

    private static void buildCrossGallery(PalaceChunkPlacer placer, PalaceLayout.Zone zone,
                                          int axisZ, int x0, int x1, boolean isNorth, int sideSign) {
        if (!placer.intersects(zone)) {
            return;
        }
        BlockState nanmuPillar = PenglaiTimberBlocks.AGED_NANMU_PILLAR.get().defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        Block jadeStair = PenglaiJadeBlocks.WHITE_JADE_STAIRS.get();
        Block nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get();

        for (int lx = x0; lx <= x1; lx++) {
            if (Math.floorMod(lx - x0, 5) == 0) {
                for (int q : new int[]{-4, 0, 4}) {
                    if (isNorth && q == 0 && Math.abs(lx) <= 35) {
                        continue;
                    }
                    if (q == -4 && ((isNorth && Math.abs(lx) >= 38 && Math.abs(lx) <= 40)
                            || (!isNorth && Math.abs(lx) >= 34 && Math.abs(lx) <= 36))) {
                        continue;
                    }
                    placer.fillInZone(zone, lx, 1, axisZ + q, lx, 7, axisZ + q, nanmuPillar);
                }
            }
        }
        // K-N 登阶衔接主殿侧台 y=4
        if (isNorth) {
            for (int ax = 31; ax <= 34; ax++) {
                int lx = sideSign * ax;
                int topY = 35 - ax;
                if (topY > 1) {
                    placer.fillInZone(zone, lx, 1, -32, lx, topY - 1, -30, whiteJadeBricks);
                }
                placer.fillInZone(zone, lx, topY, -32, lx, topY, -30,
                        PenglaiBuildKit.stair(jadeStair, sideSign > 0 ? Direction.WEST : Direction.EAST, Half.BOTTOM));
            }
        }
        PalaceRoofBuilder.buildGalleryRoof(placer, zone, false, axisZ, x0, x1, 8, 13,
                PenglaiSlateBlocks.INK_TILE_BLOCK.get(),
                PenglaiSlateBlocks.INK_TILE_STAIRS.get(),
                PenglaiSlateBlocks.INK_TILE_SLAB.get(),
                nanmuPlanks);
    }

    private static boolean contains(int[] arr, int v) {
        for (int x : arr) {
            if (x == v) {
                return true;
            }
        }
        return false;
    }
}
