package cn.star.penglai.worldgen.structure.palace;

import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.worldgen.structure.PenglaiBuildKit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class PalaceChunkPlacer {
    private final WorldGenLevel level;
    private final BoundingBox chunkBox;
    private final int cx;
    private final int baseY;
    private final int cz;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    public PalaceChunkPlacer(WorldGenLevel level, BoundingBox chunkBox, int cx, int baseY, int cz) {
        this.level = level;
        this.chunkBox = chunkBox;
        this.cx = cx;
        this.baseY = baseY;
        this.cz = cz;
    }

    public int cx() {
        return cx;
    }

    public int baseY() {
        return baseY;
    }

    public int cz() {
        return cz;
    }

    public BoundingBox chunkBox() {
        return chunkBox;
    }

    public boolean intersects(PalaceLayout.Zone zone) {
        return zone.worldBox(cx, baseY, cz).intersects(chunkBox);
    }

    public boolean intersectsWithFoundation(PalaceLayout.Zone zone) {
        return zone.worldBoxWithFoundation(cx, baseY, cz).intersects(chunkBox);
    }

    public void set(int lx, int ly, int lz, BlockState state) {
        int wx = cx + lx;
        int wy = baseY + ly;
        int wz = cz + lz;
        if (chunkBox.isInside(wx, wy, wz)) {
            level.setBlock(pos.set(wx, wy, wz), state, 2);
        }
    }

    public void setInZone(PalaceLayout.Zone zone, int lx, int ly, int lz, BlockState state) {
        if (zone.containsLocal(lx, ly, lz)) {
            set(lx, ly, lz, state);
        }
    }

    public void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        int lx0 = Math.max(Math.min(x0, x1), chunkBox.minX() - cx);
        int lx1 = Math.min(Math.max(x0, x1), chunkBox.maxX() - cx);
        int ly0 = Math.max(Math.min(y0, y1), chunkBox.minY() - baseY);
        int ly1 = Math.min(Math.max(y0, y1), chunkBox.maxY() - baseY);
        int lz0 = Math.max(Math.min(z0, z1), chunkBox.minZ() - cz);
        int lz1 = Math.min(Math.max(z0, z1), chunkBox.maxZ() - cz);
        if (lx0 > lx1 || ly0 > ly1 || lz0 > lz1) {
            return;
        }
        for (int lx = lx0; lx <= lx1; lx++) {
            int wx = cx + lx;
            for (int lz = lz0; lz <= lz1; lz++) {
                int wz = cz + lz;
                for (int ly = ly0; ly <= ly1; ly++) {
                    level.setBlock(pos.set(wx, baseY + ly, wz), state, 2);
                }
            }
        }
    }

    public void fillInZone(PalaceLayout.Zone zone, int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        int cx0 = Math.max(Math.min(x0, x1), zone.x0());
        int cx1 = Math.min(Math.max(x0, x1), zone.x1());
        int cy0 = Math.max(Math.min(y0, y1), zone.y0());
        int cy1 = Math.min(Math.max(y0, y1), zone.y1());
        int cz0 = Math.max(Math.min(z0, z1), zone.z0());
        int cz1 = Math.min(Math.max(z0, z1), zone.z1());
        if (cx0 <= cx1 && cy0 <= cy1 && cz0 <= cz1) {
            fill(cx0, cy0, cz0, cx1, cy1, cz1, state);
        }
    }

    public void fillFoundationDown(int lx, int lz, int startLy, int maxDepth, BlockState state) {
        int wx = cx + lx;
        int wz = cz + lz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        int startY = baseY + startLy;
        int minY = Math.max(chunkBox.minY(), startY - maxDepth);
        for (int wy = startY; wy >= minY; wy--) {
            pos.set(wx, wy, wz);
            BlockState cur = level.getBlockState(pos);
            if (!cur.isAir() && cur.getFluidState().isEmpty()) {
                break;
            }
            if (wy <= chunkBox.maxY()) {
                level.setBlock(pos, state, 2);
            }
        }
    }

    public void buildBalustradeLine(PalaceLayout.Zone zone, int x0, int z0, int x1, int z1, int ly, boolean withPosts) {
        boolean alongX = z0 == z1;
        int len = alongX ? Math.abs(x1 - x0) : Math.abs(z1 - z0);
        int dx = Integer.compare(x1, x0);
        int dz = Integer.compare(z1, z0);
        BlockState rail = PenglaiBuildKit.jadeBalustrade(alongX ? Direction.NORTH : Direction.EAST);
        BlockState post = PenglaiJadeBlocks.WHITE_JADE_PILLAR.get().defaultBlockState();
        for (int i = 0; i <= len; i++) {
            int lx = x0 + dx * i;
            int lz = z0 + dz * i;
            if (withPosts && (i == 0 || i == len || i % 5 == 0)) {
                setInZone(zone, lx, ly, lz, post);
                setInZone(zone, lx, ly + 1, lz, post);
            } else {
                setInZone(zone, lx, ly, lz, rail);
            }
        }
    }
}
