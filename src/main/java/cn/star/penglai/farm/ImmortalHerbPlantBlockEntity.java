package cn.star.penglai.farm;

import cn.star.penglai.herb.HerbBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ImmortalHerbPlantBlockEntity extends HerbBlockEntity {
    public ImmortalHerbPlantBlockEntity(BlockPos pos, BlockState state) {
        super(PenglaiFarmBlocks.IMMORTAL_HERB_PLANT_BE.get(), pos, state);
    }
}
