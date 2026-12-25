package cn.star.penglai.block.rustic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BambooLanternBlock extends LanternBlock {
    public static final BooleanProperty HANGING = LanternBlock.HANGING;

    private static final VoxelShape STANDING_SHAPE = Shapes.or(
            Block.box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0),
            Block.box(5.0, 10.0, 5.0, 11.0, 12.0, 11.0)
    );

    private static final VoxelShape HANGING_SHAPE = Shapes.or(
            Block.box(4.0, 2.0, 4.0, 12.0, 12.0, 12.0),
            Block.box(5.0, 12.0, 5.0, 11.0, 14.0, 11.0)
    );

    public BambooLanternBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : STANDING_SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(24) != 0) {
            return;
        }
        double x = pos.getX() + 0.4 + random.nextDouble() * 0.2;
        double y = pos.getY() + (state.getValue(HANGING) ? 0.5 : 0.4) + random.nextDouble() * 0.1;
        double z = pos.getZ() + 0.4 + random.nextDouble() * 0.2;
        level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0, 0.004, 0.0);
    }
}
