package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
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
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class JadeCloudAltarPiece extends StructurePiece {
    private static final int HALF = 10;
    private static final int HEIGHT = 10;

    public JadeCloudAltarPiece(int cx, int baseY, int cz) {
        super(PenglaiWorldgenRegistries.JADE_CLOUD_ALTAR_PIECE.get(), 0,
                new BoundingBox(cx - HALF, baseY - 16, cz - HALF, cx + HALF, baseY + HEIGHT, cz + HALF));
    }

    public JadeCloudAltarPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.JADE_CLOUD_ALTAR_PIECE.get(), tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int baseY = boundingBox.minY() + 16;
        int cx = boundingBox.minX() + HALF;
        int cz = boundingBox.minZ() + HALF;
        Rotation rot = Rotation.NONE;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState chiseledJade = PenglaiJadeBlocks.CHISELED_WHITE_JADE.get().defaultBlockState();
        BlockState whiteJadePillar = PenglaiJadeBlocks.WHITE_JADE_PILLAR.get().defaultBlockState();
        BlockState celadonSteleWall = PenglaiJadeBlocks.CELADON_JADE_STELE_WALL.get().defaultBlockState();
        BlockState cloudJadeTiles = PenglaiBuildKit.cloudJadeTiles();
        BlockState jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState();
        BlockState bluestone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState crackedBluestone = PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState starStone = PenglaiTileBlocks.EXTINGUISHED_STAR_STONE.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int lx = -HALF; lx <= HALF; lx++) {
            for (int lz = -HALF; lz <= HALF; lz++) {
                double d = Math.hypot(lx, lz);
                if (d > 9.4) {
                    continue;
                }
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rot, lx, lz, -1, 16, jadeRock);
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rot, lx, 1, lz, lx, HEIGHT, lz, air);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, 0, lz, d > 8.2 ? bluestone : jadeRock);

                if (d <= 7.3) {
                    BlockState top;
                    if (d >= 5.3 && d <= 6.2) {
                        top = (PenglaiBuildKit.posHash(lx, 1, lz) % 5 == 0) ? crackedBluestone : starStone;
                    } else if (d <= 1.2) {
                        top = (lx == 0 && lz == 0) ? starStone : ((Math.abs(lx) + Math.abs(lz) == 1) ? celadonSteleWall : bluestone);
                    } else if (lx == 0 || lz == 0) {
                        top = chiseledJade;
                    } else {
                        top = d > 6.3 ? whiteJadeBricks : cloudJadeTiles;
                    }
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, 1, lz, top);
                }
            }
        }

        // 四向登台玉阶
        for (int i = -1; i <= 1; i++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, i, 1, 8,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, i, 1, -8,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -8, 1, i,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 8, 1, i,
                    PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.WEST, Half.BOTTOM));
        }

        // 白玉望柱栏板完整立于台面之上 (ly=2)，保留古台自然岁月缺口
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rot, -4, 6, -2, 6, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rot, 2, 6, 3, 6, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rot, -3, -6, -2, -6, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rot, 2, -6, 4, -6, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rot, -6, -4, -6, -2, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rot, -6, 2, -6, 4, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rot, 6, -4, 6, -2, 2);
        PenglaiBuildKit.buildJadeBalustradeLine(level, box, pos, cx, baseY, cz, rot, 6, 2, 6, 3, 2);

        // 四方残柱
        int[][] cols = {{6, 0, 3}, {-6, 0, 6}, {0, 6, 4}, {0, -6, 7}};
        for (int[] c : cols) {
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rot, c[0], 2, c[1], c[0], c[2], c[1], whiteJadePillar);
            Direction inward = c[0] > 0 ? Direction.WEST : (c[0] < 0 ? Direction.EAST : (c[1] > 0 ? Direction.NORTH : Direction.SOUTH));
            if (c[2] >= 5) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, c[0], c[2] + 1, c[1],
                        PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), inward, Half.BOTTOM));
            }
        }

        // 克制点缀青玉博山炉与低亮庭院石灯，保持熄灭星石古意
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 0, 2, -2, PenglaiBuildKit.jadeCenser());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -2, 1, 8, PenglaiBuildKit.stoneCourtyardLantern());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 2, 1, 8, PenglaiBuildKit.stoneCourtyardLantern());
    }
}
