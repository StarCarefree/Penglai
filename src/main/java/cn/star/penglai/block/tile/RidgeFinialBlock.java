package cn.star.penglai.block.tile;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RidgeFinialBlock extends Block {
    public static final MapCodec<RidgeFinialBlock> CODEC = simpleCodec(RidgeFinialBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(3.0, 0.0, 3.0, 13.0, 4.0, 13.0),
            Block.box(4.5, 4.0, 4.5, 11.5, 10.0, 11.5),
            Block.box(6.5, 10.0, 6.5, 9.5, 16.0, 9.5)
    );

    public RidgeFinialBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<RidgeFinialBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
