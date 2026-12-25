package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.herb.PenglaiHerbBlocks;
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

public final class HerbGardenPiece extends StructurePiece {
    private static final int HALF = 11;
    private static final int HEIGHT = 12;

    private final Rotation rotation;

    public HerbGardenPiece(int cx, int baseY, int cz) {
        this(cx, baseY, cz, Rotation.NONE);
    }

    public HerbGardenPiece(int cx, int baseY, int cz, Rotation rotation) {
        super(PenglaiWorldgenRegistries.HERB_GARDEN_PIECE.get(), 0,
                new BoundingBox(cx - HALF, baseY - 16, cz - HALF, cx + HALF, baseY + HEIGHT, cz + HALF));
        this.rotation = rotation;
    }

    public HerbGardenPiece(CompoundTag tag) {
        super(PenglaiWorldgenRegistries.HERB_GARDEN_PIECE.get(), tag);
        this.rotation = PenglaiBuildKit.readRotation(tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Rot", rotation.ordinal());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int baseY = boundingBox.minY() + 16;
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
        BlockState jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState();
        BlockState soil = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
        BlockState dewGrass = PenglaiHerbBlocks.DEW_CONDENSE_GRASS.get().defaultBlockState();
        BlockState moonlightOrchid = PenglaiHerbBlocks.MOONLIGHT_ORCHID.get().defaultBlockState();
        BlockState bambooShoot = PenglaiHerbBlocks.CLEARHEART_BAMBOO_SHOOT.get().defaultBlockState();
        BlockState frostLotus = PenglaiHerbBlocks.FROST_JADE_LOTUS.get().defaultBlockState();
        BlockState swordOrchid = PenglaiHerbBlocks.SWORDLEAF_IRON_ORCHID.get().defaultBlockState();
        BlockState spiritOrchid = PenglaiNatureBlocks.SPIRIT_ORCHID.get().defaultBlockState();
        BlockState mistLily = PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        Block inkStairs = PenglaiSlateBlocks.INK_TILE_STAIRS.get();
        Block inkSlab = PenglaiSlateBlocks.INK_TILE_SLAB.get();
        Block slateStairs = PenglaiSlateBlocks.WEATHERED_SLATE_STAIRS.get();
        Block slateSlab = PenglaiSlateBlocks.WEATHERED_SLATE_SLAB.get();

        // 药园保留安然整洁的灵药田与灌溉水渠，建筑围廊升级为宋式粉墙黛瓦与古楠木构
        for (int lx = -HALF; lx <= HALF; lx++) {
            for (int lz = -HALF; lz <= HALF; lz++) {
                int ax = Math.abs(lx);
                int az = Math.abs(lz);
                PenglaiBuildKit.fillFoundationDown(level, box, pos, cx, baseY, cz, rotation, lx, lz, -1, 16, slate);
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, lx, HEIGHT, lz, air);

                boolean isWall = ax == HALF || az == HALF;
                boolean isGate = lz == HALF && ax <= 1;
                if (isWall && !isGate) {
                    boolean pilaster = (ax == HALF && (az == 0 || az == 5 || az == HALF))
                            || (az == HALF && (ax == 0 || ax == 5 || ax == HALF));
                    boolean leakWindow = (ax == HALF && (az == 3 || az == 8))
                            || (az == HALF && (ax == 3 || ax == 8));
                    Direction ridgeDir = ax == HALF ? Direction.EAST : Direction.NORTH;
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz,
                            pilaster ? chiseledSlate : slate);
                    if (pilaster) {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, nanmuPillarY);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz, nanmuPillarY);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz,
                                PenglaiBuildKit.slab(inkSlab, SlabType.BOTTOM));
                    } else {
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, plasterTrim);
                        BlockState midBlock;
                        if (leakWindow) {
                            Direction winDir = ax == HALF
                                    ? (lx < 0 ? Direction.WEST : Direction.EAST)
                                    : (lz < 0 ? Direction.NORTH : Direction.SOUTH);
                            midBlock = facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), winDir);
                        } else {
                            midBlock = plasterWall;
                        }
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 2, lz, midBlock);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 3, lz,
                                facing(PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), ridgeDir));
                    }
                    continue;
                }

                if (ax <= 1 || az <= 1) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz,
                            (ax == 0 || az == 0) ? mistTile : slate);
                } else if (ax == 5 || az == 5) {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, -1, lz, jadeRock);
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, water);
                } else {
                    PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, lz, soil);
                    if (ax >= 2 && ax <= 9 && az >= 2 && az <= 9 && ((ax + az) & 1) == 0) {
                        BlockState plant = pickGardenPlant(lx, lz, ax, az,
                                dewGrass, moonlightOrchid, bambooShoot, frostLotus, swordOrchid, spiritOrchid, mistLily);
                        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, lz, plant);
                    }
                }
            }
        }

        // 十字雾青石小径点缀汀步石（避开亭心与水渠）
        for (int d : new int[]{4, 6, 8}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, d, stepping);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, -d, stepping);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, d, 1, 0, stepping);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -d, 1, 0, stepping);
        }

        // 南面古楠木黛瓦门楼（屋顶整体收于 BoundingBox 内避免裁切）
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -2, 1, HALF, -2, 4, HALF, nanmuPillarY);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 2, 1, HALF, 2, 4, HALF, nanmuPillarY);
        PenglaiBuildKit.buildMoonGate(level, box, pos, cx, baseY, cz, rotation, 0, 1, HALF,
                PenglaiSlateBlocks.WEATHERED_SLATE_BRICKS.get(), slateStairs, slateSlab);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -2, 4, HALF, 2, 4, HALF, nanmuBeamX);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 4, HALF - 1,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 4, HALF - 1,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        for (int lx = -3; lx <= 3; lx++) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, HALF - 2,
                    PenglaiBuildKit.stair(inkStairs, Direction.SOUTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, HALF,
                    PenglaiBuildKit.stair(inkStairs, Direction.NORTH, Half.BOTTOM));
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 5, HALF - 1, inkBlock);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 6, HALF - 1,
                    lx == 0
                            ? facing(PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(), Direction.SOUTH)
                            : facing(PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), Direction.NORTH));
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 5, HALF - 2,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 5, HALF - 2,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 5, HALF,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 5, HALF,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));

        // 门内青石庭灯与北园素石长凳（落于 az=10 净边带，不占药畦）
        for (int lx : new int[]{-3, 3}) {
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 0, HALF - 1, chiseledSlate);
            PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, lx, 1, HALF - 1,
                    PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState());
        }
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 0, -(HALF - 1), mistTile);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -2, 1, -(HALF - 1),
                facing(PenglaiPropBlocks.STONE_BENCH.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 0, -(HALF - 1), mistTile);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 2, 1, -(HALF - 1),
                facing(PenglaiPropBlocks.STONE_BENCH.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 0, -(HALF - 1), chiseledSlate);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, -(HALF - 1),
                PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState());

        // 中央古楠木黛瓦观药小亭与亭心莲钵
        for (int sx : new int[]{-2, 2}) {
            for (int sz : new int[]{-2, 2}) {
                PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, sx, 1, sz, sx, 4, sz, nanmuPillarY);
            }
        }
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -1, 4, -2, 1, 4, -2, nanmuBeamX);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -1, 4, 2, 1, 4, 2, nanmuBeamX);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, -2, 4, -1, -2, 4, 1, nanmuBeamZ);
        PenglaiBuildKit.fill(level, box, pos, cx, baseY, cz, rotation, 2, 4, -1, 2, 4, 1, nanmuBeamZ);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 4, -3,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 4, 3,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -3, 4, 0,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 3, 4, 0,
                facing(PenglaiTimberBlocks.NANMU_DOUGONG.get(), Direction.EAST));

        // buildPagodaRoof 会在屋顶心和其上一格同时放 finial，先用黛瓦块托底再覆写吻兽宝顶
        PenglaiBuildKit.buildPagodaRoof(level, box, pos, cx, baseY, cz, rotation,
                5, 3, inkStairs, inkSlab, slateSlab, inkBlock);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 9, 0,
                facing(PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(), Direction.SOUTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 5, -4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.NORTH));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 5, -4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.EAST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, -4, 5, 4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.WEST));
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 4, 5, 4,
                facing(PenglaiSlateBlocks.INK_TILE_EAVE.get(), Direction.SOUTH));

        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 0, 0, chiseledSlate);
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 1, 0,
                PenglaiPropBlocks.LOTUS_STONE_BASIN.get().defaultBlockState());
        PenglaiBuildKit.set(level, box, pos, cx, baseY, cz, rotation, 0, 4, 0,
                PenglaiPropBlocks.JADE_WIND_CHIME.get().defaultBlockState());
    }

    private static BlockState pickGardenPlant(int lx, int lz, int ax, int az,
                                              BlockState dewGrass, BlockState moonlightOrchid, BlockState bambooShoot,
                                              BlockState frostLotus, BlockState swordOrchid,
                                              BlockState spiritOrchid, BlockState mistLily) {
        if (ax <= 4 && az <= 4) {
            if (ax == 3 && az == 3) {
                if (lx < 0 && lz < 0) {
                    return cn.star.penglai.farm.PenglaiFarmBlocks.IMMORTAL_GINSENG_PLANT.get().defaultBlockState();
                }
                if (lx > 0 && lz < 0) {
                    return cn.star.penglai.farm.PenglaiFarmBlocks.IMMORTAL_QINGLIAN_PLANT.get().defaultBlockState();
                }
                if (lx < 0) {
                    return cn.star.penglai.farm.PenglaiFarmBlocks.IMMORTAL_PANTAO_PLANT.get().defaultBlockState();
                }
                return cn.star.penglai.farm.PenglaiFarmBlocks.IMMORTAL_WUDAO_PLANT.get().defaultBlockState();
            }
            if (lx < 0 && lz < 0) {
                return (ax == 4 || az == 4) ? frostLotus : dewGrass;
            }
            if (lx > 0 && lz < 0) {
                return (ax == 4 || az == 4) ? swordOrchid : moonlightOrchid;
            }
            if (lx < 0) {
                return (ax == 4 || az == 4) ? bambooShoot : spiritOrchid;
            }
            return (ax == 4 || az == 4) ? moonlightOrchid : mistLily;
        }
        return switch ((ax * 3 + az) % 5) {
            case 0 -> dewGrass;
            case 1 -> moonlightOrchid;
            case 2 -> bambooShoot;
            case 3 -> spiritOrchid;
            default -> mistLily;
        };
    }

    private static BlockState facing(Block block, Direction dir) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, dir);
    }
}
