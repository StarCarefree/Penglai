package cn.star.penglai.farm;

import cn.star.penglai.herb.HerbBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ImmortalHerbPlantBlock extends HerbBlock {
    public ImmortalHerbPlantBlock(String herbId,
                                  Holder<MobEffect> effect,
                                  float effectSeconds,
                                  BlockBehaviour.Properties properties) {
        super(herbId, true, effect, effectSeconds, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos) || state.is(PenglaiFarmBlocks.SPIRIT_FARMLAND.get());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ImmortalHerbPlantBlockEntity(pos, state);
    }
}
