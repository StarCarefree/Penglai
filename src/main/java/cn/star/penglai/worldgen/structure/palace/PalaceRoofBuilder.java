package cn.star.penglai.worldgen.structure.palace;

import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.worldgen.structure.PenglaiBuildKit;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

public final class PalaceRoofBuilder {
    private PalaceRoofBuilder() {
    }

    public static void buildClosedHipRoof(PalaceChunkPlacer placer, PalaceLayout.Zone zone,
                                          int x0, int z0, int x1, int z1, int eaveY, int rise,
                                          Block tileBlock, Block tileStair, Block tileSlab, Block ceilingBlock,
                                          Block flyingEave, Block finial, boolean addRidgeTile) {
        BlockState solidTile = tileBlock.defaultBlockState();
        BlockState ceiling = ceilingBlock.defaultBlockState();

        // 满封实心顶棚，彻底杜绝上下重檐与四角漏天
        placer.fillInZone(zone, x0, eaveY - 1, z0, x1, eaveY - 1, z1, ceiling);

        for (int lx = x0; lx <= x1; lx++) {
            for (int lz = z0; lz <= z1; lz++) {
                int dn = lz - z0;
                int ds = z1 - lz;
                int dw = lx - x0;
                int de = x1 - lx;
                int d = Math.min(Math.min(dn, ds), Math.min(dw, de));
                int h = eaveY + Math.min(d, rise);

                if (d == 0) {
                    placer.setInZone(zone, lx, h - 1, lz, solidTile);
                } else if (d <= rise) {
                    placer.setInZone(zone, lx, h - 1, lz, solidTile);
                } else {
                    placer.setInZone(zone, lx, h, lz, solidTile);
                    continue;
                }

                boolean isMinZ = dn == d;
                boolean isMaxZ = ds == d;
                boolean isMinX = dw == d;
                boolean isMaxX = de == d;
                int ties = (isMinZ ? 1 : 0) + (isMaxZ ? 1 : 0) + (isMinX ? 1 : 0) + (isMaxX ? 1 : 0);

                if (d >= rise || ties >= 2) {
                    placer.setInZone(zone, lx, h, lz, solidTile);
                } else {
                    Direction dir = isMinZ ? Direction.SOUTH : isMaxZ ? Direction.NORTH : isMinX ? Direction.EAST : Direction.WEST;
                    placer.setInZone(zone, lx, h, lz, PenglaiBuildKit.stair(tileStair, dir, Half.BOTTOM));
                }
            }
        }

        // 飞檐内退 1 格紧贴实心檐角，杜绝对角悬空
        if (flyingEave != null) {
            placer.setInZone(zone, x0, eaveY, z0 + 1, flyingEave.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
            placer.setInZone(zone, x0, eaveY, z1 - 1, flyingEave.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
            placer.setInZone(zone, x1, eaveY, z0 + 1, flyingEave.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
            placer.setInZone(zone, x1, eaveY, z1 - 1, flyingEave.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        }

        int rx0 = x0 + rise;
        int rx1 = x1 - rise;
        int rz0 = z0 + rise;
        int rz1 = z1 - rise;
        int ridgeY = eaveY + rise + 1;
        if (rx0 <= rx1 && rz0 <= rz1 && ridgeY <= zone.y1()) {
            BlockState ridgeState = addRidgeTile
                    ? PenglaiSlateBlocks.SLATE_RIDGE_TILE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                    : PenglaiBuildKit.slab(tileSlab, SlabType.BOTTOM);
            if (rx1 - rx0 >= rz1 - rz0) {
                int midZ = (rz0 + rz1) / 2;
                for (int lx = rx0; lx <= rx1; lx++) {
                    placer.setInZone(zone, lx, ridgeY - 1, midZ, solidTile);
                    placer.setInZone(zone, lx, ridgeY, midZ, ridgeState);
                }
                if (finial != null && ridgeY + 1 <= zone.y1()) {
                    if (rx1 - rx0 >= 4) {
                        placer.setInZone(zone, rx0, ridgeY, midZ, solidTile);
                        placer.setInZone(zone, rx1, ridgeY, midZ, solidTile);
                        placer.setInZone(zone, rx0, ridgeY + 1, midZ, finial.defaultBlockState());
                        placer.setInZone(zone, rx1, ridgeY + 1, midZ, finial.defaultBlockState());
                    } else {
                        int midX = (rx0 + rx1) / 2;
                        placer.setInZone(zone, midX, ridgeY, midZ, solidTile);
                        placer.setInZone(zone, midX, ridgeY + 1, midZ, finial.defaultBlockState());
                    }
                }
            } else {
                int midX = (rx0 + rx1) / 2;
                BlockState ridgeZ = addRidgeTile
                        ? PenglaiSlateBlocks.SLATE_RIDGE_TILE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                        : PenglaiBuildKit.slab(tileSlab, SlabType.BOTTOM);
                for (int lz = rz0; lz <= rz1; lz++) {
                    placer.setInZone(zone, midX, ridgeY - 1, lz, solidTile);
                    placer.setInZone(zone, midX, ridgeY, lz, ridgeZ);
                }
                if (finial != null && ridgeY + 1 <= zone.y1()) {
                    if (rz1 - rz0 >= 4) {
                        placer.setInZone(zone, midX, ridgeY, rz0, solidTile);
                        placer.setInZone(zone, midX, ridgeY, rz1, solidTile);
                        placer.setInZone(zone, midX, ridgeY + 1, rz0, finial.defaultBlockState());
                        placer.setInZone(zone, midX, ridgeY + 1, rz1, finial.defaultBlockState());
                    } else {
                        int midZ = (rz0 + rz1) / 2;
                        placer.setInZone(zone, midX, ridgeY, midZ, solidTile);
                        placer.setInZone(zone, midX, ridgeY + 1, midZ, finial.defaultBlockState());
                    }
                }
            }
        }
    }

    public static void buildGalleryRoof(PalaceChunkPlacer placer, PalaceLayout.Zone zone,
                                        boolean alongZ, int axisCenter, int startCoord, int endCoord,
                                        int ceilingY, int ridgeY,
                                        Block tileBlock, Block tileStair, Block tileSlab, Block ceilingBlock) {
        BlockState solidTile = tileBlock.defaultBlockState();
        BlockState ceiling = ceilingBlock.defaultBlockState();
        BlockState ridgeState = PenglaiSlateBlocks.SLATE_RIDGE_TILE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, alongZ ? Direction.EAST : Direction.NORTH);

        for (int c = startCoord; c <= endCoord; c++) {
            for (int q = -4; q <= 4; q++) {
                int lx = alongZ ? axisCenter + q : c;
                int lz = alongZ ? c : axisCenter + q;
                placer.setInZone(zone, lx, ceilingY, lz, ceiling);

                int aq = Math.abs(q);
                int wy = ridgeY - aq;
                if (wy > ceilingY) {
                    placer.fillInZone(zone, lx, ceilingY + 1, lz, lx, wy - 1, lz, solidTile);
                }
                if (q == 0) {
                    placer.setInZone(zone, lx, wy - 1, lz, solidTile);
                    placer.setInZone(zone, lx, wy, lz, ridgeState);
                } else {
                    Direction upDir;
                    if (alongZ) {
                        upDir = q < 0 ? Direction.EAST : Direction.WEST;
                    } else {
                        upDir = q < 0 ? Direction.SOUTH : Direction.NORTH;
                    }
                    placer.setInZone(zone, lx, wy, lz, PenglaiBuildKit.stair(tileStair, upDir, Half.BOTTOM));
                }
            }
        }
    }
}
