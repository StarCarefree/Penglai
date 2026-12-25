package cn.star.penglai.worldgen.structure.palace;

import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class PalaceFoundation {
    private PalaceFoundation() {
    }

    public static void build(PalaceChunkPlacer placer) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState();
        BlockState mistBluestone = PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get().defaultBlockState();
        BlockState ancientBluestone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState();

        for (PalaceLayout.Zone zone : PalaceLayout.allZones()) {
            if (!placer.intersectsWithFoundation(zone)) {
                continue;
            }
            placer.fillInZone(zone, zone.x0(), 1, zone.z0(), zone.x1(), zone.y1(), zone.z1(), air);

            int lx0 = Math.max(zone.x0(), placer.chunkBox().minX() - placer.cx());
            int lx1 = Math.min(zone.x1(), placer.chunkBox().maxX() - placer.cx());
            int lz0 = Math.max(zone.z0(), placer.chunkBox().minZ() - placer.cz());
            int lz1 = Math.min(zone.z1(), placer.chunkBox().maxZ() - placer.cz());
            for (int lx = lx0; lx <= lx1; lx++) {
                boolean axis = Math.abs(lx) <= 6;
                BlockState floor = axis ? mistBluestone : ancientBluestone;
                for (int lz = lz0; lz <= lz1; lz++) {
                    placer.fillFoundationDown(lx, lz, -1, PalaceLayout.DEPTH, jadeRock);
                    placer.setInZone(zone, lx, 0, lz, floor);
                }
            }
        }
    }
}
