package cn.star.penglai.herb;

import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class HerbBlock extends FlowerBlock implements EntityBlock {
    private final String herbId;
    private final boolean spirit;

    public HerbBlock(String herbId,
                     boolean spirit,
                     Holder<MobEffect> effect,
                     float effectSeconds,
                     BlockBehaviour.Properties properties) {
        super(effect, effectSeconds, properties);
        this.herbId = herbId;
        this.spirit = spirit;
    }

    public String herbId() {
        return herbId;
    }

    public boolean isSpirit() {
        return spirit;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // 植物本体改由 GeckoLib BlockEntityRenderer 绘制，屏蔽原版交叉面片
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos) || state.is(PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HerbBlockEntity(pos, state);
    }
}
