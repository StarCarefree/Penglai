package cn.star.penglai.block.tile;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FlyingEaveBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<FlyingEaveBlock> CODEC = simpleCodec(FlyingEaveBlock::new);

    private static final VoxelShape SHAPE_NORTH = createShape(Direction.NORTH);
    private static final VoxelShape SHAPE_EAST = createShape(Direction.EAST);
    private static final VoxelShape SHAPE_SOUTH = createShape(Direction.SOUTH);
    private static final VoxelShape SHAPE_WEST = createShape(Direction.WEST);

    public FlyingEaveBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case EAST -> SHAPE_EAST;
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }

    private static VoxelShape createShape(Direction facing) {
        return Shapes.or(
                rotatedBox(facing, 0.0, 0.0, 6.0, 16.0, 6.0, 16.0),
                rotatedBox(facing, 1.0, 4.0, 2.0, 15.0, 10.0, 12.0),
                rotatedBox(facing, 2.0, 8.0, 0.0, 14.0, 14.0, 6.0)
        );
    }

    // 以 NORTH（-Z 为檐尖）为基准按水平朝向顺时针旋转碰撞盒
    private static VoxelShape rotatedBox(Direction facing,
                                         double x1, double y1, double z1,
                                         double x2, double y2, double z2) {
        return switch (facing) {
            case EAST -> Block.box(16.0 - z2, y1, x1, 16.0 - z1, y2, x2);
            case SOUTH -> Block.box(16.0 - x2, y1, 16.0 - z2, 16.0 - x1, y2, 16.0 - z1);
            case WEST -> Block.box(z1, y1, 16.0 - x2, z2, y2, 16.0 - x1);
            default -> Block.box(x1, y1, z1, x2, y2, z2);
        };
    }
}
