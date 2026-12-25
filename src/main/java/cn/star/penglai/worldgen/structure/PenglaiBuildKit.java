package cn.star.penglai.worldgen.structure;

import cn.star.penglai.block.jade.JadeLanternBlock;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public final class PenglaiBuildKit {
    private PenglaiBuildKit() {
    }

    public static Rotation readRotation(CompoundTag tag) {
        Rotation[] values = Rotation.values();
        return values[Math.floorMod(tag.getInt("Rot"), values.length)];
    }

    public static int wx(int cx, int lx, int lz, Rotation rot) {
        return switch (rot) {
            case NONE -> cx + lx;
            case CLOCKWISE_90 -> cx - lz;
            case CLOCKWISE_180 -> cx - lx;
            case COUNTERCLOCKWISE_90 -> cx + lz;
        };
    }

    public static int wz(int cz, int lx, int lz, Rotation rot) {
        return switch (rot) {
            case NONE -> cz + lz;
            case CLOCKWISE_90 -> cz + lx;
            case CLOCKWISE_180 -> cz - lz;
            case COUNTERCLOCKWISE_90 -> cz - lx;
        };
    }

    public static void set(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                           int cx, int baseY, int cz, Rotation rot,
                           int lx, int ly, int lz, BlockState state) {
        int x = wx(cx, lx, lz, rot);
        int y = baseY + ly;
        int z = wz(cz, lx, lz, rot);
        if (box.isInside(x, y, z)) {
            BlockState placed = rot == Rotation.NONE ? state : state.rotate(rot);
            level.setBlock(pos.set(x, y, z), placed, 2);
        }
    }

    public static void fill(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                            int cx, int baseY, int cz, Rotation rot,
                            int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        BlockState placed = rot == Rotation.NONE ? state : state.rotate(rot);
        for (int lx = x0; lx <= x1; lx++) {
            for (int lz = z0; lz <= z1; lz++) {
                int x = wx(cx, lx, lz, rot);
                int z = wz(cz, lx, lz, rot);
                if (x < box.minX() || x > box.maxX() || z < box.minZ() || z > box.maxZ()) {
                    continue;
                }
                for (int ly = y0; ly <= y1; ly++) {
                    int y = baseY + ly;
                    if (y >= box.minY() && y <= box.maxY()) {
                        level.setBlock(pos.set(x, y, z), placed, 2);
                    }
                }
            }
        }
    }

    public static void fillFoundationDown(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                          int cx, int baseY, int cz, Rotation rot,
                                          int lx, int lz, int startLy, int maxDepth, BlockState state) {
        int x = wx(cx, lx, lz, rot);
        int z = wz(cz, lx, lz, rot);
        if (x < box.minX() || x > box.maxX() || z < box.minZ() || z > box.maxZ()) {
            return;
        }
        int startY = baseY + startLy;
        int minY = Math.max(box.minY(), startY - maxDepth);
        for (int y = startY; y >= minY; y--) {
            pos.set(x, y, z);
            BlockState cur = level.getBlockState(pos);
            if (!cur.isAir() && cur.getFluidState().isEmpty()) {
                break;
            }
            if (y <= box.maxY()) {
                level.setBlock(pos, state, 2);
            }
        }
    }

    public static void chest(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                             RandomSource random, int cx, int baseY, int cz, Rotation rot,
                             int lx, int ly, int lz, Direction localFacing, ResourceKey<LootTable> lootTable) {
        int x = wx(cx, lx, lz, rot);
        int y = baseY + ly;
        int z = wz(cz, lx, lz, rot);
        if (!box.isInside(x, y, z)) {
            return;
        }
        BlockState state = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, localFacing).rotate(rot);
        pos.set(x, y, z);
        level.setBlock(pos, state, 2);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chestEntity) {
            chestEntity.setLootTable(lootTable, random.nextLong());
        }
    }

    public static BlockState stair(Block block, Direction facing, Half half) {
        return stair(block, facing, half, StairsShape.STRAIGHT);
    }

    public static BlockState stair(Block block, Direction facing, Half half, StairsShape shape) {
        return block.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half)
                .setValue(StairBlock.SHAPE, shape);
    }

    public static BlockState slab(Block block, SlabType type) {
        return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    public static BlockState slab(Block block, SlabType type, boolean waterlogged) {
        return block.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(BlockStateProperties.WATERLOGGED, waterlogged);
    }

    public static BlockState wall(Block block, boolean n, boolean s, boolean e, boolean w, boolean up) {
        return block.defaultBlockState()
                .setValue(WallBlock.NORTH_WALL, n ? WallSide.LOW : WallSide.NONE)
                .setValue(WallBlock.SOUTH_WALL, s ? WallSide.LOW : WallSide.NONE)
                .setValue(WallBlock.EAST_WALL, e ? WallSide.LOW : WallSide.NONE)
                .setValue(WallBlock.WEST_WALL, w ? WallSide.LOW : WallSide.NONE)
                .setValue(WallBlock.UP, up);
    }

    public static BlockState lantern(boolean hanging) {
        return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hanging);
    }

    public static BlockState jadeLantern(boolean hanging) {
        return PenglaiJadeBlocks.JADE_LANTERN.get().defaultBlockState().setValue(JadeLanternBlock.HANGING, hanging);
    }

    public static BlockState flyingEave(Direction facing) {
        return PenglaiTileBlocks.CELADON_FLYING_EAVE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, facing);
    }

    public static BlockState ridgeFinial() {
        return PenglaiTileBlocks.CELADON_RIDGE_FINIAL.get().defaultBlockState();
    }

    public static BlockState jadeBalustrade(Direction facing) {
        return PenglaiJadeBlocks.WHITE_JADE_BALUSTRADE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, facing);
    }

    public static BlockState pillar(Block block, Direction.Axis axis) {
        return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState weatheredBluestone(int lx, int ly, int lz) {
        return weathered(lx, ly, lz,
                PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState(),
                PenglaiTileBlocks.MOSSY_BLUESTONE_BRICKS.get().defaultBlockState(),
                PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get().defaultBlockState());
    }

    public static BlockState trapdoor(Block block, Direction facing, Half half, boolean open) {
        return block.defaultBlockState()
                .setValue(TrapDoorBlock.FACING, facing)
                .setValue(TrapDoorBlock.HALF, half)
                .setValue(TrapDoorBlock.OPEN, open);
    }

    public static BlockState weathered(int lx, int ly, int lz, BlockState stone, BlockState mossy, BlockState cracked) {
        int h = posHash(lx, ly, lz) & 7;
        if (h == 0 || h == 1) {
            return mossy;
        }
        if (h == 2) {
            return cracked;
        }
        return stone;
    }

    public static int posHash(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 2147483647;
        h = (h ^ (h >>> 13)) * 1274126177;
        return h ^ (h >>> 16);
    }

    public static void buildHipRoof(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                    int cx, int baseY, int cz, Rotation rot,
                                    int startLy, int halfX, int halfZ,
                                    Block roofStair, Block roofSlab, Block trimSlab, BlockState ridgeBlock) {
        int layers = Math.min(halfX, halfZ);
        for (int layer = 0; layer <= layers; layer++) {
            int sx = halfX - layer;
            int sz = halfZ - layer;
            int ly = startLy + layer;
            if (sx <= 0 || sz <= 0) {
                break;
            }
            for (int lx = -sx; lx <= sx; lx++) {
                boolean endX = Math.abs(lx) == sx;
                if (!endX) {
                    set(level, box, pos, cx, baseY, cz, rot, lx, ly, -sz, stair(roofStair, Direction.SOUTH, Half.BOTTOM));
                    set(level, box, pos, cx, baseY, cz, rot, lx, ly, sz, stair(roofStair, Direction.NORTH, Half.BOTTOM));
                }
            }
            for (int lz = -sz; lz <= sz; lz++) {
                boolean endZ = Math.abs(lz) == sz;
                if (!endZ) {
                    set(level, box, pos, cx, baseY, cz, rot, -sx, ly, lz, stair(roofStair, Direction.EAST, Half.BOTTOM));
                    set(level, box, pos, cx, baseY, cz, rot, sx, ly, lz, stair(roofStair, Direction.WEST, Half.BOTTOM));
                }
            }
            // 四角外挑起翘飞檐
            BlockState cornerState = layer == 0 ? slab(trimSlab, SlabType.TOP) : slab(roofSlab, SlabType.BOTTOM);
            set(level, box, pos, cx, baseY, cz, rot, -sx, ly, -sz, cornerState);
            set(level, box, pos, cx, baseY, cz, rot, sx, ly, -sz, cornerState);
            set(level, box, pos, cx, baseY, cz, rot, -sx, ly, sz, cornerState);
            set(level, box, pos, cx, baseY, cz, rot, sx, ly, sz, cornerState);
        }
        int ridgeX = Math.max(0, halfX - layers);
        int ridgeZ = Math.max(0, halfZ - layers);
        int topLy = startLy + layers;
        if (ridgeX >= ridgeZ) {
            for (int lx = -ridgeX; lx <= ridgeX; lx++) {
                boolean end = Math.abs(lx) == ridgeX;
                set(level, box, pos, cx, baseY, cz, rot, lx, topLy, 0, end ? ridgeBlock : slab(roofSlab, SlabType.BOTTOM));
                if (end) {
                    set(level, box, pos, cx, baseY, cz, rot, lx, topLy + 1, 0, slab(trimSlab, SlabType.BOTTOM));
                }
            }
        } else {
            for (int lz = -ridgeZ; lz <= ridgeZ; lz++) {
                boolean end = Math.abs(lz) == ridgeZ;
                set(level, box, pos, cx, baseY, cz, rot, 0, topLy, lz, end ? ridgeBlock : slab(roofSlab, SlabType.BOTTOM));
                if (end) {
                    set(level, box, pos, cx, baseY, cz, rot, 0, topLy + 1, lz, slab(trimSlab, SlabType.BOTTOM));
                }
            }
        }
        // 外檐四角额外上扬一格半砖强化飞檐剪影
        set(level, box, pos, cx, baseY, cz, rot, -halfX - 1, startLy, -halfZ - 1, slab(trimSlab, SlabType.TOP));
        set(level, box, pos, cx, baseY, cz, rot, halfX + 1, startLy, -halfZ - 1, slab(trimSlab, SlabType.TOP));
        set(level, box, pos, cx, baseY, cz, rot, -halfX - 1, startLy, halfZ + 1, slab(trimSlab, SlabType.TOP));
        set(level, box, pos, cx, baseY, cz, rot, halfX + 1, startLy, halfZ + 1, slab(trimSlab, SlabType.TOP));
    }

    public static void buildPagodaRoof(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                       int cx, int baseY, int cz, Rotation rot,
                                       int startLy, int half,
                                       Block roofStair, Block roofSlab, Block trimSlab, BlockState finial) {
        buildHipRoof(level, box, pos, cx, baseY, cz, rot, startLy, half, half, roofStair, roofSlab, trimSlab, finial);
        set(level, box, pos, cx, baseY, cz, rot, 0, startLy + half + 1, 0, finial);
    }

    public static void placeCornerFlyingEaves(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                              int cx, int baseY, int cz, Rotation rot,
                                              int ly, int offsetX, int offsetZ) {
        set(level, box, pos, cx, baseY, cz, rot, -offsetX, ly, -offsetZ, flyingEave(Direction.NORTH));
        set(level, box, pos, cx, baseY, cz, rot, offsetX, ly, -offsetZ, flyingEave(Direction.EAST));
        set(level, box, pos, cx, baseY, cz, rot, -offsetX, ly, offsetZ, flyingEave(Direction.WEST));
        set(level, box, pos, cx, baseY, cz, rot, offsetX, ly, offsetZ, flyingEave(Direction.SOUTH));
    }

    public static void buildCeladonPagodaRoof(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                              int cx, int baseY, int cz, Rotation rot,
                                              int startLy, int half) {
        buildHipRoof(level, box, pos, cx, baseY, cz, rot, startLy, half, half,
                PenglaiTileBlocks.CELADON_TILE_STAIRS.get(),
                PenglaiTileBlocks.CELADON_TILE_SLAB.get(),
                PenglaiTileBlocks.BLUESTONE_SLAB.get(),
                PenglaiTileBlocks.CELADON_TILE_BLOCK.get().defaultBlockState());
        placeCornerFlyingEaves(level, box, pos, cx, baseY, cz, rot, startLy, half + 1, half + 1);
        set(level, box, pos, cx, baseY, cz, rot, 0, startLy + half + 1, 0, ridgeFinial());
    }

    public static void buildBalustradeLine(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                           int cx, int baseY, int cz, Rotation rot,
                                           int x0, int z0, int x1, int z1, int ly,
                                           Block wallBlock, Block slabBlock, BlockState postTop) {
        boolean alongX = z0 == z1;
        int len = alongX ? Math.abs(x1 - x0) : Math.abs(z1 - z0);
        int dx = Integer.compare(x1, x0);
        int dz = Integer.compare(z1, z0);
        for (int i = 0; i <= len; i++) {
            int lx = x0 + dx * i;
            int lz = z0 + dz * i;
            boolean isPost = i == 0 || i == len || i % 3 == 0;
            if (isPost) {
                set(level, box, pos, cx, baseY, cz, rot, lx, ly, lz,
                        wall(wallBlock, !alongX && i > 0, !alongX && i < len, alongX && i < len, alongX && i > 0, true));
                set(level, box, pos, cx, baseY, cz, rot, lx, ly + 1, lz, postTop);
            } else {
                set(level, box, pos, cx, baseY, cz, rot, lx, ly, lz, slab(slabBlock, SlabType.BOTTOM));
            }
        }
    }

    public static void buildEaveBrackets(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                         int cx, int baseY, int cz, Rotation rot,
                                         int lx, int ly, int lz, Block stairBlock) {
        set(level, box, pos, cx, baseY, cz, rot, lx - 1, ly, lz, stair(stairBlock, Direction.WEST, Half.TOP));
        set(level, box, pos, cx, baseY, cz, rot, lx + 1, ly, lz, stair(stairBlock, Direction.EAST, Half.TOP));
        set(level, box, pos, cx, baseY, cz, rot, lx, ly, lz - 1, stair(stairBlock, Direction.NORTH, Half.TOP));
        set(level, box, pos, cx, baseY, cz, rot, lx, ly, lz + 1, stair(stairBlock, Direction.SOUTH, Half.TOP));
    }

    public static void buildMoonGate(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                     int cx, int baseY, int cz, Rotation rot,
                                     int lx0, int ly0, int lz, Block frameBlock, Block stairBlock, Block slabBlock) {
        set(level, box, pos, cx, baseY, cz, rot, lx0 - 1, ly0, lz, frameBlock.defaultBlockState());
        set(level, box, pos, cx, baseY, cz, rot, lx0 + 1, ly0, lz, frameBlock.defaultBlockState());
        set(level, box, pos, cx, baseY, cz, rot, lx0 - 1, ly0 + 1, lz, frameBlock.defaultBlockState());
        set(level, box, pos, cx, baseY, cz, rot, lx0 + 1, ly0 + 1, lz, frameBlock.defaultBlockState());
        set(level, box, pos, cx, baseY, cz, rot, lx0 - 1, ly0 + 2, lz, stair(stairBlock, Direction.EAST, Half.TOP));
        set(level, box, pos, cx, baseY, cz, rot, lx0 + 1, ly0 + 2, lz, stair(stairBlock, Direction.WEST, Half.TOP));
        set(level, box, pos, cx, baseY, cz, rot, lx0, ly0 + 2, lz, slab(slabBlock, SlabType.TOP));
    }

    public static BlockState facing(Block block, Direction facing) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
    }

    public static BlockState jadeDougong(Direction facing) {
        return facing(PenglaiTimberBlocks.JADE_DOUGONG.get(), facing);
    }

    public static BlockState latticeWindowIce(Direction facing) {
        return facing(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), facing);
    }

    public static BlockState latticeWindowFret(Direction facing) {
        return facing(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), facing);
    }

    public static BlockState jadeScreen(Direction facing) {
        return facing(PenglaiPropBlocks.JADE_SCREEN_PANEL.get(), facing);
    }

    public static BlockState scholarTable(Direction facing) {
        return facing(PenglaiPropBlocks.SCHOLAR_LOW_TABLE.get(), facing);
    }

    public static BlockState stoneBench(Direction facing) {
        return facing(PenglaiPropBlocks.STONE_BENCH.get(), facing);
    }

    public static BlockState jadeCenser() {
        return PenglaiPropBlocks.JADE_INCENSE_CENSER.get().defaultBlockState();
    }

    public static BlockState jadeWindChime() {
        return PenglaiPropBlocks.JADE_WIND_CHIME.get().defaultBlockState();
    }

    public static BlockState lotusBasin() {
        return PenglaiPropBlocks.LOTUS_STONE_BASIN.get().defaultBlockState();
    }

    public static BlockState stoneCourtyardLantern() {
        return PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get().defaultBlockState();
    }

    public static BlockState cloudJadeTiles() {
        return PenglaiPropBlocks.CLOUD_JADE_TILES.get().defaultBlockState();
    }

    public static BlockState immortalTripodDing() {
        return PenglaiPropBlocks.IMMORTAL_TRIPOD_DING.get().defaultBlockState();
    }

    public static BlockState immortalJadeThrone(Direction facing) {
        return facing(PenglaiPropBlocks.IMMORTAL_JADE_THRONE.get(), facing);
    }

    public static BlockState immortalHallChair(Direction facing) {
        return facing(PenglaiPropBlocks.IMMORTAL_HALL_CHAIR.get(), facing);
    }

    public static void buildJadeBalustradeLine(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                               int cx, int baseY, int cz, Rotation rot,
                                               int x0, int z0, int x1, int z1, int ly) {
        boolean alongX = z0 == z1;
        int len = alongX ? Math.abs(x1 - x0) : Math.abs(z1 - z0);
        int dx = Integer.compare(x1, x0);
        int dz = Integer.compare(z1, z0);
        BlockState state = jadeBalustrade(alongX ? Direction.NORTH : Direction.EAST);
        for (int i = 0; i <= len; i++) {
            set(level, box, pos, cx, baseY, cz, rot, x0 + dx * i, ly, z0 + dz * i, state);
        }
    }

    public static void buildRefinedCeladonHipRoof(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                                  int cx, int baseY, int cz, Rotation rot,
                                                  int startLy, int halfX, int halfZ) {
        Block tileBlock = PenglaiTileBlocks.CELADON_TILE_BLOCK.get();
        Block tileStair = PenglaiTileBlocks.CELADON_TILE_STAIRS.get();
        Block tileSlab = PenglaiTileBlocks.CELADON_TILE_SLAB.get();
        BlockState solidTile = tileBlock.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        buildHipRoof(level, box, pos, cx, baseY, cz, rot,
                startLy, halfX, halfZ, tileStair, tileSlab, tileSlab, solidTile);

        // 移除 buildHipRoof 四角悬空对角半砖，实体化檐角并紧贴衔接飞檐
        set(level, box, pos, cx, baseY, cz, rot, -halfX - 1, startLy, -halfZ - 1, air);
        set(level, box, pos, cx, baseY, cz, rot, halfX + 1, startLy, -halfZ - 1, air);
        set(level, box, pos, cx, baseY, cz, rot, -halfX - 1, startLy, halfZ + 1, air);
        set(level, box, pos, cx, baseY, cz, rot, halfX + 1, startLy, halfZ + 1, air);

        set(level, box, pos, cx, baseY, cz, rot, -halfX, startLy, -halfZ, solidTile);
        set(level, box, pos, cx, baseY, cz, rot, halfX, startLy, -halfZ, solidTile);
        set(level, box, pos, cx, baseY, cz, rot, -halfX, startLy, halfZ, solidTile);
        set(level, box, pos, cx, baseY, cz, rot, halfX, startLy, halfZ, solidTile);

        set(level, box, pos, cx, baseY, cz, rot, -halfX - 1, startLy, -halfZ, flyingEave(Direction.WEST));
        set(level, box, pos, cx, baseY, cz, rot, -halfX - 1, startLy, halfZ, flyingEave(Direction.WEST));
        set(level, box, pos, cx, baseY, cz, rot, halfX + 1, startLy, -halfZ, flyingEave(Direction.EAST));
        set(level, box, pos, cx, baseY, cz, rot, halfX + 1, startLy, halfZ, flyingEave(Direction.EAST));

        int layers = Math.min(halfX, halfZ);
        int ridgeX = Math.max(0, halfX - layers);
        int ridgeZ = Math.max(0, halfZ - layers);
        int topLy = startLy + layers;
        if (ridgeX >= ridgeZ) {
            for (int lx = -ridgeX; lx <= ridgeX; lx++) {
                set(level, box, pos, cx, baseY, cz, rot, lx, topLy, 0, solidTile);
                if (lx == 0) {
                    set(level, box, pos, cx, baseY, cz, rot, 0, topLy + 1, 0, ridgeFinial());
                } else if (lx == -ridgeX) {
                    set(level, box, pos, cx, baseY, cz, rot, lx, topLy + 1, 0, stair(tileStair, Direction.EAST, Half.BOTTOM));
                } else if (lx == ridgeX) {
                    set(level, box, pos, cx, baseY, cz, rot, lx, topLy + 1, 0, stair(tileStair, Direction.WEST, Half.BOTTOM));
                } else {
                    set(level, box, pos, cx, baseY, cz, rot, lx, topLy + 1, 0, slab(tileSlab, SlabType.BOTTOM));
                }
            }
        } else {
            for (int lz = -ridgeZ; lz <= ridgeZ; lz++) {
                set(level, box, pos, cx, baseY, cz, rot, 0, topLy, lz, solidTile);
                if (lz == 0) {
                    set(level, box, pos, cx, baseY, cz, rot, 0, topLy + 1, 0, ridgeFinial());
                } else if (lz == -ridgeZ) {
                    set(level, box, pos, cx, baseY, cz, rot, 0, topLy + 1, lz, stair(tileStair, Direction.SOUTH, Half.BOTTOM));
                } else if (lz == ridgeZ) {
                    set(level, box, pos, cx, baseY, cz, rot, 0, topLy + 1, lz, stair(tileStair, Direction.NORTH, Half.BOTTOM));
                } else {
                    set(level, box, pos, cx, baseY, cz, rot, 0, topLy + 1, lz, slab(tileSlab, SlabType.BOTTOM));
                }
            }
        }
    }
}
