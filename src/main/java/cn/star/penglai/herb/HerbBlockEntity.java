package cn.star.penglai.herb;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HerbBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final Map<String, RawAnimation> IDLE_ANIMATIONS = new ConcurrentHashMap<>();

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public HerbBlockEntity(BlockPos pos, BlockState state) {
        this(PenglaiHerbBlockEntities.HERB.get(), pos, state);
    }

    protected HerbBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public String herbId() {
        if (getBlockState().getBlock() instanceof HerbBlock herbBlock) {
            return herbBlock.herbId();
        }
        return "dew_condense_grass";
    }

    public boolean isSpirit() {
        return getBlockState().getBlock() instanceof HerbBlock herbBlock && herbBlock.isSpirit();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle_controller", 0, state -> {
            String id = herbId();
            RawAnimation anim = IDLE_ANIMATIONS.computeIfAbsent(
                    id, key -> RawAnimation.begin().thenLoop("animation." + key + ".idle"));
            return state.setAndContinue(anim);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
