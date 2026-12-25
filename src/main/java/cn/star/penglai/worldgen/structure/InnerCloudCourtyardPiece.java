package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.registry.PenglaiWorldgenRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class InnerCloudCourtyardPiece extends StructurePiece {
    private static final int HALF = 11;
    private static final int DEPTH = 14;
    private static final int HEIGHT = 15;

    private final Rotation rotation;

    public InnerCloudCourtyardPiece(int centerX, int baseY, int centerZ) {
        this(centerX, baseY, centerZ, Rotation.NONE);
    }

    public InnerCloudCourtyardPiece(int centerX, int baseY, int centerZ, Rotation rotation) {
        super(PenglaiWorldgenRegistries.INNER_CLOUD_COURTYARD_PIECE.get(), 0,
                new BoundingBox(centerX - HALF, baseY - DEPTH, centerZ - HALF,
                        centerX + HALF, baseY + HEIGHT, centerZ + HALF));
        this.rotation = rotation;
    }

    public InnerCloudCourtyardPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.INNER_CLOUD_COURTYARD_PIECE.get(), tag);
        this.rotation = PenglaiBuildKit.readRotation(tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Rot", rotation.ordinal());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int baseY = boundingBox.minY() + DEPTH;
        int cx = boundingBox.minX() + HALF;
        int cz = boundingBox.minZ() + HALF;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState slate = PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get().defaultBlockState();
        BlockState chiseledSlate = PenglaiSlateBlocks.CHISELED_SLATE_STONE.get().defaultBlockState();
        BlockState mistTile = PenglaiSlateBlocks.MIST_BLUESTONE_TILES.get().defaultBlockState();
        BlockState inkBlock = PenglaiSlateBlocks.INK_TILE_BLOCK.get().defaultBlockState();
        BlockState plasterWall = PenglaiRusticBlocks.LIME_PLASTER_WALL.get().defaultBlockState();
        BlockState plasterTrim = PenglaiRusticBlocks.LIME_PLASTER_TRIM.get().defaultBlockState();
        BlockState stepping = PenglaiRusticBlocks.STONE_STEPPING_SLAB.get().defaultBlockState();
        BlockState nanmuPillarY = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_PILLAR.get(), Direction.Axis.Y);
        BlockState nanmuBeamX = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.X);
        BlockState nanmuBeamZ = PenglaiBuildKit.pillar(PenglaiTimberBlocks.AGED_NANMU_BEAM.get(), Direction.Axis.Z);
        BlockState nanmuPlanks = PenglaiTimberBlocks.AGED_NANMU_PLANKS.get().defaultBlockState();
        BlockState nanmuPanel = PenglaiTimberBlocks.CARVED_NANMU_PANEL.get().defaultBlockState();
        BlockState nanmuFence = PenglaiTimberBlocks.AGED_NANMU_FENCE.get().defaultBlockState();
        BlockState soil = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
        BlockState spiritOrchid = PenglaiNatureBlocks.SPIRIT_ORCHID.get().defaultBlockState();
        BlockState mistLily = PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState();
        BlockState shelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        Block inkStairs = PenglaiSlateBlocks.INK_TILE_STAIRS.get();
        Block inkSlab = PenglaiSlateBlocks.INK_TILE_SLAB.get();
        Block slateStairs = PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get();
        Block nanmuSlab = PenglaiTimberBlocks.AGED_NANMU_SLAB.get();

        // 地基、庭院青灰石铺地与静雅苔圃
        for (int lx = -9; lx <= 9; lx++) {
            for (int lz = -9; lz <= 9; lz++) {
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, lz, -1, DEPTH, slate);
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, lx, HEIGHT, lz, air);

                boolean gardenBed = Math.abs(lx) >= 3 && Math.abs(lx) <= 5 && lz >= 3 && lz <= 7;
                BlockState floor;
                if (gardenBed) {
                    floor = soil;
                } else if (Math.abs(lx) <= 1 || lz == 2 || Math.abs(lx) == 8 || lz == 8) {
                    floor = mistTile;
                } else if (Math.abs(lx) == 2 && lz >= 1 && lz <= 8) {
                    floor = (lz % 2 == 0) ? chiseledSlate : slate;
                } else {
                    floor = slate;
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, floor);
            }
        }
        // 门前踏步与两侧飞檐净空
        for (int lx = -10; lx <= 10; lx++) {
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 4, -10, lx, HEIGHT, -10, air);
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 4, 10, lx, HEIGHT, 10, air);
        }
        for (int lx = -2; lx <= 2; lx++) {
            PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, 10, -1, DEPTH, slate);
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 0, 10, lx, 4, 10, air);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, -1, 10, slate);
            if (Math.abs(lx) <= 1) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, 10,
                        PenglaiBuildKit.stair(slateStairs, Direction.NORTH, Half.BOTTOM));
            }
        }

        // 粉墙黛瓦围墙（四角青石角柱 + 粉墙本体 + 黛瓦压顶 + 东西漏窗）
        for (int i = -9; i <= 9; i++) {
            boolean southGate = Math.abs(i) <= 2;
            if (!southGate) {
                boolean southPilaster = Math.abs(i) == 5 || Math.abs(i) == 9;
                placeYardWallColumn(level, box, pos, cx, baseY, cz, i, 9, southPilaster,
                        slate, chiseledSlate, plasterTrim, plasterWall, nanmuPillarY, inkSlab, Direction.NORTH);
            }
            if (i >= -8) {
                boolean sidePilaster = i == -8 || i == -3 || i == 1 || i == 5 || i == 9;
                placeYardWallColumn(level, box, pos, cx, baseY, cz, -9, i, sidePilaster,
                        slate, chiseledSlate, plasterTrim, plasterWall, nanmuPillarY, inkSlab, Direction.EAST);
                placeYardWallColumn(level, box, pos, cx, baseY, cz, 9, i, sidePilaster,
                        slate, chiseledSlate, plasterTrim, plasterWall, nanmuPillarY, inkSlab, Direction.WEST);
            }
            if (Math.abs(i) >= 7) {
                boolean northPilaster = Math.abs(i) == 9 || Math.abs(i) == 7;
                placeYardWallColumn(level, box, pos, cx, baseY, cz, i, -8, northPilaster,
                        slate, chiseledSlate, plasterTrim, plasterWall, nanmuPillarY, inkSlab, Direction.SOUTH);
            }
        }
        // 东西院墙冰裂漏窗与花窗压边
        for (int lz : new int[]{3, 7}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -9, 2, lz,
                    facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.WEST));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 9, 2, lz,
                    facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.EAST));
        }

        // 南面门楼（古楠立柱 + 雕花夹板 + 斗拱 + 黛瓦飞檐脊饰）
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -2, 1, 9, -2, 5, 9, nanmuPillarY);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 2, 1, 9, 2, 5, 9, nanmuPillarY);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -3, 1, 9, -3, 4, 9, nanmuPanel);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 3, 1, 9, 3, 4, 9, nanmuPanel);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -2, 4, 9, 2, 4, 9, nanmuBeamX);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 4, 8,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 4, 8,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 4, 10,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 4, 10,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH));
        for (int lx = -3; lx <= 3; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 8,
                    PenglaiBuildKit.stair(inkStairs, Direction.SOUTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 10,
                    PenglaiBuildKit.stair(inkStairs, Direction.NORTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, 9, inkBlock);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, 9,
                    lx == 0
                            ? facing(PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(), Direction.SOUTH)
                            : facing(PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), Direction.NORTH));
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 5, 8,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 5, 8,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 5, 10,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 5, 10,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));

        // 东西抄手游廊（贴院墙双侧形成三合院围合层次）
        for (int side : new int[]{-1, 1}) {
            int colX = side * 6;
            int deckX0 = side < 0 ? -8 : 6;
            int deckX1 = side < 0 ? -6 : 8;
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, deckX0, 1, -1, deckX1, 1, 5, mistTile);
            for (int lz : new int[]{-1, 2, 5}) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, colX, 2, lz, colX, 4, lz, nanmuPillarY);
            }
            for (int lz = 0; lz <= 4; lz++) {
                if (lz != 2) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, colX, 2, lz, nanmuFence);
                }
            }
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, colX, 4, -1, colX, 4, 5, nanmuBeamZ);
            Direction slopeDir = side < 0 ? Direction.WEST : Direction.EAST;
            for (int lz = -1; lz <= 5; lz++) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, side * 6, 5, lz,
                        PenglaiBuildKit.stair(inkStairs, slopeDir, Half.BOTTOM));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, side * 7, 5, lz, inkBlock);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, side * 8, 5, lz, inkBlock);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, side * 7, 6, lz,
                        PenglaiBuildKit.stair(inkStairs, slopeDir, Half.BOTTOM));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, side * 8, 6, lz,
                        PenglaiBuildKit.slab(inkSlab, SlabType.BOTTOM));
            }
        }

        // 正房台基与前廊（lz = -8..-2, 中心脊线位于 lz = -5）
        for (int lx = -7; lx <= 7; lx++) {
            for (int lz = -8; lz <= -2; lz++) {
                boolean edge = Math.abs(lx) == 7 || lz == -8 || lz == -2;
                BlockState baseBlock;
                if ((Math.abs(lx) == 7 && (lz == -8 || lz == -2)) || (Math.abs(lx) == 2 && lz == -2)) {
                    baseBlock = chiseledSlate;
                } else if (edge || lz == -3) {
                    baseBlock = mistTile;
                } else {
                    baseBlock = nanmuPlanks;
                }
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, baseBlock);
            }
        }
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, -1,
                    PenglaiBuildKit.stair(slateStairs, Direction.NORTH, Half.BOTTOM));
        }

        // 正房古楠木柱架、额枋与斗拱
        int[] hallCols = {-6, -2, 2, 6};
        for (int hx : hallCols) {
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, hx, 2, -2, hx, 6, -2, nanmuPillarY);
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, hx, 2, -4, hx, 6, -4, nanmuPillarY);
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, hx, 2, -8, hx, 6, -8, nanmuPillarY);
            PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, hx, 6, -8, hx, 6, -2, nanmuBeamZ);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, hx, 6, -1,
                    facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, hx, 6, -9,
                    facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        }
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -6, 6, -2, 6, 6, -2, nanmuBeamX);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -6, 6, -4, 6, 6, -4, nanmuBeamX);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -6, 6, -8, 6, 6, -8, nanmuBeamX);
        for (int lx = -5; lx <= -3; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, -2, nanmuFence);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -lx, 2, -2, nanmuFence);
        }

        // 正房粉墙、雕花护墙板与冰裂/回纹花格窗
        for (int lx = -5; lx <= 5; lx++) {
            if (Math.abs(lx) == 2) {
                continue;
            }
            // 后墙
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, -8, plasterTrim);
            if (Math.abs(lx) <= 1) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, -8,
                        facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.NORTH));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, -8,
                        facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), Direction.NORTH));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -8, plasterWall);
            } else {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 3, -8, lx, 5, -8, plasterWall);
            }

            // 前檐立面（中开阔门，两侧冰裂花窗）
            if (Math.abs(lx) <= 1) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -4,
                        PenglaiBuildKit.slab(nanmuSlab, SlabType.TOP));
            } else {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, -4, nanmuPanel);
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, -4,
                        facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.SOUTH));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, -4,
                        facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), Direction.SOUTH));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, -4, plasterWall);
            }
        }
        // 正房山墙与回纹侧窗
        for (int lz = -7; lz <= -5; lz++) {
            for (int side : new int[]{-1, 1}) {
                int wx = side * 6;
                Direction dir = side < 0 ? Direction.WEST : Direction.EAST;
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, wx, 2, lz, plasterTrim);
                if (lz == -6) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, wx, 3, lz,
                            facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), dir));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, wx, 4, lz,
                            facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), dir));
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, wx, 5, lz, plasterWall);
                } else {
                    PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, wx, 3, lz, wx, 5, lz, plasterWall);
                }
            }
        }

        // 正房宋式悬山黛瓦大顶（lz = -9..-1，正脊居中 lz = -5，正中置 INK_RIDGE_FINIAL）
        for (int layer = 0; layer < 4; layer++) {
            int ly = 7 + layer;
            int zNorth = -9 + layer;
            int zSouth = -1 - layer;
            for (int lx = -7; lx <= 7; lx++) {
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, ly, zNorth,
                        PenglaiBuildKit.stair(inkStairs, Direction.SOUTH, Half.BOTTOM));
                PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, ly, zSouth,
                        PenglaiBuildKit.stair(inkStairs, Direction.NORTH, Half.BOTTOM));
                if (Math.abs(lx) == 6 && layer > 0) {
                    PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, ly, zNorth + 1, lx, ly, zSouth - 1,
                            plasterWall);
                }
            }
        }
        // 山墙脊部封顶与黛瓦正脊
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -6, 10, -5, -6, 10, -5, plasterWall);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 6, 10, -5, 6, 10, -5, plasterWall);
        for (int lx = -7; lx <= 7; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 11, -5, inkBlock);
            BlockState ridge = (lx == 0)
                    ? facing(PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(), Direction.SOUTH)
                    : (Math.abs(lx) == 7
                    ? PenglaiBuildKit.slab(inkSlab, SlabType.BOTTOM)
                    : facing(PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), Direction.NORTH));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 12, -5, ridge);
        }
        // 四角外翘黛瓦飞檐
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -8, 7, -9,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 8, 7, -9,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -8, 7, -1,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 8, 7, -1,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.SOUTH));

        // 庭院清雅器物：莲钵、青石庭灯、素石长凳、汀步与少许灵花
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 0, 2, chiseledSlate);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, 2,
                PenglaiPropBlocks.LOTUS_STONE_BASIN.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 1, 6,
                PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 1, 6,
                PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 1, 1,
                facing(PenglaiPropBlocks.STONE_BENCH.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 1, 1,
                facing(PenglaiPropBlocks.STONE_BENCH.get(), Direction.WEST));

        // 苔圃汀步与疏朗草木
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 1, 4, stepping);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 1, 6, stepping);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 1, 4, stepping);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 1, 6, stepping);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 1, 5, spiritOrchid);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -5, 1, 7, mistLily);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 1, 5, mistLily);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 5, 1, 3, spiritOrchid);

        // 正房内文人雅陈：青玉屏风、素木矮几、雕楠案座博山炉、书架、风铃与宝箱
        for (int lx = -1; lx <= 1; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, -7,
                    facing(PenglaiPropBlocks.JADE_SCREEN_PANEL.get(), Direction.SOUTH));
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 2, -6,
                facing(PenglaiPropBlocks.SCHOLAR_LOW_TABLE.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 2, -7, nanmuPanel);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 3, -7,
                PenglaiPropBlocks.JADE_INCENSE_CENSER.get().defaultBlockState());
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -5, 2, -7, -5, 3, -7, shelf);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 5, 2, -7, 5, 3, -7, shelf);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 5, -2,
                PenglaiPropBlocks.JADE_WIND_CHIME.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 5, -2,
                PenglaiPropBlocks.JADE_WIND_CHIME.get().defaultBlockState());

        PenglaiBuildKit.chest(level, box, pos, random, cx, baseY, cz, rotation,
                -3, 2, -7, Direction.SOUTH, PenglaiStructures.LOOT_INNER_CLOUD_COURTYARD);
    }

    private void placeYardWallColumn(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                     int cx, int baseY, int cz, int lx, int lz, boolean pilaster,
                                     BlockState slate, BlockState chiseledSlate, BlockState plasterTrim,
                                     BlockState plasterWall, BlockState nanmuPillarY, Block inkSlab,
                                     Direction ridgeFacing) {
        if (pilaster) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, chiseledSlate);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz, nanmuPillarY);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz, nanmuPillarY);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, lz,
                    PenglaiBuildKit.slab(inkSlab, SlabType.BOTTOM));
        } else {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, slate);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz, plasterWall);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz, plasterTrim);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 4, lz,
                    facing(PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), ridgeFacing));
        }
    }

    private static BlockState facing(Block block, Direction dir) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, dir);
    }
}
