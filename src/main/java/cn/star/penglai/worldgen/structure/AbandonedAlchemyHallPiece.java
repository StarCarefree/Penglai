package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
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
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class AbandonedAlchemyHallPiece extends StructurePiece {
    private static final int HALF = 7;
    private static final int FOUNDATION_DEPTH = 14;
    private static final int HEIGHT = 12;

    private final Rotation rotation;

    public AbandonedAlchemyHallPiece(int cx, int baseY, int cz) {
        this(cx, baseY, cz, Rotation.NONE);
    }

    public AbandonedAlchemyHallPiece(int cx, int baseY, int cz, Rotation rotation) {
        super(PenglaiWorldgenRegistries.ABANDONED_ALCHEMY_HALL_PIECE.get(), 0,
                new BoundingBox(cx - HALF, baseY - FOUNDATION_DEPTH, cz - HALF, cx + HALF, baseY + HEIGHT, cz + HALF));
        this.rotation = rotation;
    }

    public AbandonedAlchemyHallPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.ABANDONED_ALCHEMY_HALL_PIECE.get(), tag);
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

        BlockState rammedEarth = PenglaiRusticBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState rammedSlabBot = PenglaiBuildKit.slab(PenglaiRusticBlocks.RAMMED_EARTH_SLAB.get(), SlabType.BOTTOM);
        BlockState plasterWall = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState plasterTrim = PenglaiRusticBlocks.LIME_PLASTER_TRIM.get().defaultBlockState();
        BlockState bambooPlanks = PenglaiRusticBlocks.SEASONED_BAMBOO_PLANKS.get().defaultBlockState();
        BlockState bambooLattice = PenglaiRusticBlocks.BAMBOO_LATTICE.get().defaultBlockState();
        BlockState flagstone = PenglaiRusticBlocks.SEA_WORN_FLAGSTONE.get().defaultBlockState();
        BlockState stone = PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState mossy = PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState cracked = PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get().defaultBlockState();
        BlockState bluestoneSlabBot = PenglaiBuildKit.slab(PenglaiTileBlocks.BLUESTONE_SLAB.get(), SlabType.BOTTOM);
        BlockState mossSoil = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
        BlockState starStone = PenglaiTileBlocks.EXTINGUISHED_STAR_STONE.get().defaultBlockState();
        BlockState copper = Blocks.OXIDIZED_COPPER.defaultBlockState();
        BlockState bars = Blocks.IRON_BARS.defaultBlockState();
        BlockState cauldron = Blocks.CAULDRON.defaultBlockState();
        BlockState wood = PenglaiNatureBlocks.AZURE_PINE_LOG.get().defaultBlockState();
        BlockState woodX = PenglaiBuildKit.pillar(PenglaiNatureBlocks.AZURE_PINE_LOG.get(), Direction.Axis.X);
        BlockState shelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState web = Blocks.COBWEB.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 潮蚀青石与古青石地基，焦蚀丹炉台与东南塌土
        for (int lx = -HALF; lx <= HALF; lx++) {
            for (int lz = -HALF; lz <= HALF; lz++) {
                int ax = Math.abs(lx);
                int az = Math.abs(lz);
                BlockState sub = (PenglaiBuildKit.posHash(lx, -1, lz) & 1) == 0
                        ? flagstone
                        : PenglaiBuildKit.weathered(lx, -1, lz, stone, mossy, cracked);
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation,
                        lx, lz, -1, FOUNDATION_DEPTH, sub);
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, lx, HEIGHT - 1, lz, air);
                BlockState floor;
                if (ax <= 2 && az <= 2) {
                    floor = (PenglaiBuildKit.posHash(lx, 0, lz) & 7) == 0 ? cracked : starStone;
                } else if (lx >= 2 && lz >= 1 && (PenglaiBuildKit.posHash(lx, 0, lz) & 3) != 0) {
                    floor = (PenglaiBuildKit.posHash(lx, 1, lz) & 1) == 0 ? mossSoil : rammedEarth;
                } else {
                    floor = (PenglaiBuildKit.posHash(lx, 0, lz) & 3) == 0
                            ? flagstone
                            : PenglaiBuildKit.weathered(lx, 0, lz, stone, mossy, cracked);
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, floor);
            }
        }

        // 北墙：夯土/古青石墙裙 + 斑驳粉墙 + 熟竹残窗，东端渐次坍塌
        for (int lx = -6; lx <= 6; lx++) {
            BlockState base = (PenglaiBuildKit.posHash(lx, 1, -6) & 1) == 0
                    ? rammedEarth
                    : PenglaiBuildKit.weathered(lx, 1, -6, stone, mossy, cracked);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, -6, base);

            int wallH = lx <= 1 ? 4 : (lx <= 4 ? 3 : 2);
            for (int ly = 2; ly <= wallH; ly++) {
                BlockState wallBlock;
                if (ly == 4) {
                    wallBlock = (PenglaiBuildKit.posHash(lx, ly, -6) & 3) == 0 ? cracked : plasterTrim;
                } else {
                    wallBlock = weatheredPlaster(lx, ly, -6, plasterWall, rammedEarth, cracked);
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, ly, -6, wallBlock);
            }
            if (lx == 5) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, -6, rammedSlabBot);
            }
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 2, -6, bambooLattice);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 2, -6, bambooLattice);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 2, -6, bambooLattice);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 2, -6, air);

        // 西墙：保存较完整，夯土墙基 + 粉墙 + 熟竹窗棂
        for (int lz = -5; lz <= 5; lz++) {
            BlockState base = (PenglaiBuildKit.posHash(-6, 1, lz) & 1) == 0
                    ? rammedEarth
                    : PenglaiBuildKit.weathered(-6, 1, lz, stone, mossy, cracked);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 1, lz, base);
            int wallH = lz <= 2 ? 4 : 3;
            for (int ly = 2; ly <= wallH; ly++) {
                BlockState wallBlock = ly == 4
                        ? plasterTrim
                        : weatheredPlaster(-6, ly, lz, plasterWall, rammedEarth, cracked);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, ly, lz, wallBlock);
            }
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 2, -2, bambooLattice);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 2, 0, bambooLattice);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -6, 2, 2, air);

        // 南墙残壁与破损门框
        for (int lx = -6; lx <= 6; lx++) {
            if (Math.abs(lx) <= 1) {
                continue;
            }
            if (Math.abs(lx) == 2) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 1, 6, lx, lx < 0 ? 3 : 2, 6, wood);
                continue;
            }
            BlockState base = (PenglaiBuildKit.posHash(lx, 1, 6) & 1) == 0
                    ? rammedEarth
                    : PenglaiBuildKit.weathered(lx, 1, 6, stone, mossy, cracked);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, 6, base);
            if (lx < -2) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, 6,
                        weatheredPlaster(lx, 2, 6, plasterWall, rammedEarth, cracked));
                if (lx <= -4) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, 6, rammedSlabBot);
                }
            } else if (lx <= 4) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, 6,
                        PenglaiBuildKit.wall(PenglaiRusticBlocks.RAMMED_EARTH_WALL.get(),
                                false, false, lx < 4, lx > 2, lx == 3));
            }
        }

        // 东墙严重坍塌与东南瓦砾堆
        for (int lz = -5; lz <= 1; lz++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 6, 1, lz,
                    (lz & 1) == 0 ? mossy : rammedEarth);
            if (lz <= -2) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 6, 2, lz, rammedSlabBot);
            }
        }
        int[][] rubble = {{5, 3}, {4, 4}, {3, 5}, {5, 1}, {2, 3}};
        for (int[] r : rubble) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, r[0], 1, r[1],
                    ((r[0] + r[1]) & 1) == 0 ? rammedSlabBot : bluestoneSlabBot);
        }

        // 四根内柱与断梁
        for (int sx : new int[]{-4, 4}) {
            for (int sz : new int[]{-4, 4}) {
                int colH = (sx > 0 && sz > 0) ? 3 : 5;
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, sx, 1, sz, sx, colH, sz, wood);
            }
        }
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -4, 5, -4, 2, 5, -4, woodX);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -4, 5, 4, 0, 5, 4, woodX);

        // 茅草与黛瓦破败混搭半塌屋顶（东南坍塌露空）
        buildRuinedRusticRoof(level, box, pos, cx, baseY, cz);

        // 熄灭古丹炉与冷灶余烬
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -1, 1, -1, 1, 1, 1, starStone);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, 0, cauldron);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 2, 0, copper);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 2, 0, copper);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, -1, copper);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, 1, bars);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -1, 3, -1, bars);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 1, 3, -1, bars);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, 2,
                Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));

        // 西墙残药架、药罐、蛛网与墙角一盏素竹落地灯
        for (int lz = -2; lz <= 2; lz++) {
            BlockState baseItem = switch (lz) {
                case -2, 2 -> shelf;
                case 0 -> Blocks.DECORATED_POT.defaultBlockState();
                default -> bambooPlanks;
            };
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 1, lz, baseItem);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 2, lz, lz == 0 ? web :
                    PenglaiBuildKit.slab(PenglaiNatureBlocks.AZURE_PINE_SLAB.get(), SlabType.BOTTOM));
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 3, -5, web);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 1, -5,
                PenglaiRusticBlocks.BAMBOO_LANTERN.get().defaultBlockState().setValue(LanternBlock.HANGING, false));

        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                3, 1, -4, Direction.SOUTH, PenglaiStructures.LOOT_ABANDONED_ALCHEMY_HALL);
    }

    private void buildRuinedRusticRoof(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                       int cx, int baseY, int cz) {
        BlockState thatchSlabBot = PenglaiBuildKit.slab(PenglaiRusticBlocks.REED_THATCH_SLAB.get(), SlabType.BOTTOM);
        BlockState thatchSlabTop = PenglaiBuildKit.slab(PenglaiRusticBlocks.REED_THATCH_SLAB.get(), SlabType.TOP);
        BlockState inkSlabBot = PenglaiBuildKit.slab(PenglaiSlateBlocks.INK_TILE_SLAB.get(), SlabType.BOTTOM);
        BlockState inkSlabTop = PenglaiBuildKit.slab(PenglaiSlateBlocks.INK_TILE_SLAB.get(), SlabType.TOP);
        BlockState ridgeNS = PenglaiSlateBlocks.SLATE_RIDGE_TILE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);

        int startLy = 5;
        int half = 6;
        for (int layer = 0; layer <= 4; layer++) {
            int span = half - layer;
            int ly = startLy + layer;
            for (int lx = -span; lx <= span; lx++) {
                if (Math.abs(lx) < span) {
                    placeRuinedSlope(level, box, pos, cx, baseY, cz, lx, ly, -span, Direction.SOUTH, layer == 0);
                    placeRuinedSlope(level, box, pos, cx, baseY, cz, lx, ly, span, Direction.NORTH, layer == 0);
                }
            }
            for (int lz = -span; lz <= span; lz++) {
                if (Math.abs(lz) < span) {
                    placeRuinedSlope(level, box, pos, cx, baseY, cz, -span, ly, lz, Direction.EAST, layer == 0);
                    placeRuinedSlope(level, box, pos, cx, baseY, cz, span, ly, lz, Direction.WEST, layer == 0);
                }
            }
            for (int sx : new int[]{-span, span}) {
                for (int sz : new int[]{-span, span}) {
                    if (isCollapsed(sx, ly, sz)) {
                        continue;
                    }
                    boolean inkPatch = (PenglaiBuildKit.posHash(sx, ly, sz) & 3) == 0;
                    BlockState corner = layer == 0
                            ? (inkPatch ? inkSlabTop : thatchSlabTop)
                            : (inkPatch ? inkSlabBot : thatchSlabBot);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, sx, ly, sz, corner);
                }
            }
        }
        // 西北残存顶胎与正脊，避免屋脊瓦悬空
        BlockState thatchBlock = PenglaiRusticBlocks.REED_THATCH_BLOCK.get().defaultBlockState();
        for (int lx = -1; lx <= 0; lx++) {
            for (int lz = -1; lz <= 0; lz++) {
                if (!isCollapsed(lx, 9, lz)) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 9, lz, thatchBlock);
                }
            }
        }
        for (int lx = -1; lx <= 0; lx++) {
            if (!isCollapsed(lx, 9, 0)) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 10, 0,
                        lx == 0 ? inkSlabBot : ridgeNS);
            }
        }
    }

    private void placeRuinedSlope(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                  int cx, int baseY, int cz,
                                  int lx, int ly, int lz, Direction stairFacing, boolean eaveLayer) {
        if (isCollapsed(lx, ly, lz)) {
            return;
        }
        int h = PenglaiBuildKit.posHash(lx, ly, lz) & 7;
        if (h == 0) {
            return;
        }
        BlockState state;
        if (eaveLayer && h <= 3) {
            state = PenglaiRusticBlocks.REED_THATCH_EAVE.get().defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, stairFacing.getOpposite());
        } else if (h >= 6) {
            state = PenglaiBuildKit.stair(PenglaiSlateBlocks.INK_TILE_STAIRS.get(), stairFacing, Half.BOTTOM);
        } else {
            state = PenglaiBuildKit.stair(PenglaiRusticBlocks.REED_THATCH_STAIRS.get(), stairFacing, Half.BOTTOM);
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, ly, lz, state);
    }

    private static boolean isCollapsed(int lx, int ly, int lz) {
        // 东南象限大面积坍塌，西北保留主要残顶轮廓
        if (lx >= 2 && lz >= -1) {
            return true;
        }
        if (lx >= 4 || (lz >= 3 && lx >= 0)) {
            return true;
        }
        if (ly >= 8 && lx >= 1) {
            return true;
        }
        return lx >= 1 && lz >= 1 && (PenglaiBuildKit.posHash(lx, ly, lz) & 1) == 0;
    }

    private static BlockState weatheredPlaster(int lx, int ly, int lz,
                                               BlockState plaster, BlockState earth, BlockState cracked) {
        int h = PenglaiBuildKit.posHash(lx, ly, lz) & 7;
        if (h == 0 || h == 1) {
            return earth;
        }
        if (h == 2) {
            return cracked;
        }
        return plaster;
    }
}
