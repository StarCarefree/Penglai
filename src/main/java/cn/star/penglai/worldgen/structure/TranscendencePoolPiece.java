package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.jade.JadeLanternBlock;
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
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class TranscendencePoolPiece extends StructurePiece {
    private static final int HALF = 11;
    private static final int HEIGHT = 11;

    public TranscendencePoolPiece(int cx, int baseY, int cz) {
        super(PenglaiWorldgenRegistries.TRANSCENDENCE_POOL_PIECE.get(), 0,
                new BoundingBox(cx - HALF, baseY - 16, cz - HALF, cx + HALF, baseY + HEIGHT, cz + HALF));
    }

    public TranscendencePoolPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.TRANSCENDENCE_POOL_PIECE.get(), tag);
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

        BlockState whiteJade = PenglaiJadeBlocks.WHITE_JADE_BLOCK.get().defaultBlockState();
        BlockState whiteJadeBricks = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState whiteJadePillar = PenglaiJadeBlocks.WHITE_JADE_PILLAR.get().defaultBlockState();
        BlockState chiseledJade = PenglaiJadeBlocks.CHISELED_WHITE_JADE.get().defaultBlockState();
        BlockState celadonSteleWall = PenglaiJadeBlocks.CELADON_JADE_STELE_WALL.get().defaultBlockState();
        BlockState jadeLamp = PenglaiJadeBlocks.JADE_LAMP.get().defaultBlockState();
        BlockState cloudJadeTiles = PenglaiBuildKit.cloudJadeTiles();
        BlockState hangingLantern = PenglaiJadeBlocks.JADE_LANTERN.get().defaultBlockState()
                .setValue(JadeLanternBlock.HANGING, true);
        BlockState standingLantern = PenglaiJadeBlocks.JADE_LANTERN.get().defaultBlockState()
                .setValue(JadeLanternBlock.HANGING, false);
        BlockState jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState();
        BlockState spiritMoss = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
        BlockState spiritOrchid = PenglaiNatureBlocks.SPIRIT_ORCHID.get().defaultBlockState();
        BlockState mistLily = PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState chain = Blocks.CHAIN.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int lx = -HALF; lx <= HALF; lx++) {
            for (int lz = -HALF; lz <= HALF; lz++) {
                int ax = Math.abs(lx);
                int az = Math.abs(lz);
                if (ax + az > 15) {
                    continue;
                }
                double dist = Math.hypot(ax, az);
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rot, lx, lz, -1, 16, jadeRock);
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rot, lx, 1, lz, lx, HEIGHT, lz, air);

                if (dist <= 5.4) {
                    boolean poolLight = (ax == 0 && az == 3) || (az == 0 && ax == 3);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, -2, lz, poolLight ? jadeLamp : celadonSteleWall);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, -1, lz, water);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, 0, lz, water);
                } else if (dist <= 6.6) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, 0, lz, whiteJade);
                    if (ax > 1 && az > 1) {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, 1, lz,
                                PenglaiBuildKit.slab(PenglaiJadeBlocks.WHITE_JADE_SLAB.get(), SlabType.BOTTOM));
                    }
                } else {
                    boolean isWalkway = ax <= 1 || az <= 1;
                    boolean isAltarArea = lz <= -8 && ax <= 1;
                    boolean isCornerPillar = ax == 6 && az == 6;
                    if (isWalkway || isAltarArea) {
                        BlockState pave = (ax == 0 || az == 0) ? cloudJadeTiles : whiteJadeBricks;
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, 0, lz, pave);
                    } else if (isCornerPillar) {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, 0, lz, whiteJadeBricks);
                    } else {
                        boolean moss = (ax + az) % 3 != 0;
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, 0, lz, moss ? spiritMoss : jadeRock);
                        if (moss && dist >= 7.8 && (PenglaiBuildKit.posHash(lx, 1, lz) & 7) == 0) {
                            BlockState flower = ((lx + lz) & 1) == 0 ? spiritOrchid : mistLily;
                            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, lx, 1, lz, flower);
                        }
                    }
                }
            }
        }

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 0, -1, 0, celadonSteleWall);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 0, 0, 0, jadeLamp);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 0, 1, 0,
                PenglaiBuildKit.slab(PenglaiJadeBlocks.WHITE_JADE_SLAB.get(), SlabType.BOTTOM));

        for (int sx : new int[]{-6, 6}) {
            for (int sz : new int[]{-6, 6}) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rot, sx, 1, sz, sx, 5, sz, whiteJadePillar);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, sx, 6, sz,
                        PenglaiBuildKit.slab(PenglaiTileBlocks.CELADON_TILE_SLAB.get(), SlabType.BOTTOM));
            }
        }
        // 对角双柱悬玉灯，另两柱挑檐悬玉风铃
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -5, 5, -6,
                PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.WEST, Half.TOP));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -5, 4, -6, chain);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -5, 3, -6, hangingLantern);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 5, 5, 6,
                PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.EAST, Half.TOP));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 5, 4, 6, chain);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 5, 3, 6, hangingLantern);

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -5, 5, 6,
                PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.WEST, Half.TOP));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -5, 4, 6, PenglaiBuildKit.jadeWindChime());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 5, 5, -6,
                PenglaiBuildKit.stair(PenglaiJadeBlocks.WHITE_JADE_STAIRS.get(), Direction.EAST, Half.TOP));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 5, 4, -6, PenglaiBuildKit.jadeWindChime());

        // 北侧供台配青玉博山炉与静灯，池畔克制点缀青石莲钵与庭院石灯
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rot, -1, 1, -8, 1, 1, -8,
                PenglaiBuildKit.slab(PenglaiJadeBlocks.WHITE_JADE_SLAB.get(), SlabType.TOP));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 0, 2, -8, PenglaiBuildKit.jadeCenser());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 0, 1, -9, chiseledJade);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 0, 2, -9, standingLantern);

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -2, 1, -6, PenglaiBuildKit.lotusBasin());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 2, 1, -6, PenglaiBuildKit.lotusBasin());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, -2, 1, 8, PenglaiBuildKit.stoneCourtyardLantern());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rot, 2, 1, 8, PenglaiBuildKit.stoneCourtyardLantern());
    }
}
