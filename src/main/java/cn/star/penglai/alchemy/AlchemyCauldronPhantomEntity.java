package cn.star.penglai.alchemy;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AlchemyCauldronPhantomEntity extends Entity implements GeoEntity {
    public static final int DEFAULT_DURATION = 50;

    private static final EntityDataAccessor<Integer> DATA_MAX_LIFE =
            SynchedEntityData.defineId(AlchemyCauldronPhantomEntity.class, EntityDataSerializers.INT);
    private static final RawAnimation ANIM_APPEAR_BREWING = RawAnimation.begin()
            .thenPlay("animation.alchemy_cauldron_phantom.appear")
            .thenLoop("animation.alchemy_cauldron_phantom.brewing");
    private static final RawAnimation ANIM_COMPLETE_IDLE = RawAnimation.begin()
            .thenPlay("animation.alchemy_cauldron_phantom.complete")
            .thenLoop("animation.alchemy_cauldron_phantom.idle");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private boolean lastCompletePhase = false;

    public AlchemyCauldronPhantomEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setMaxLife(int ticks) {
        this.entityData.set(DATA_MAX_LIFE, Math.max(10, ticks));
    }

    public int maxLife() {
        return this.entityData.get(DATA_MAX_LIFE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_MAX_LIFE, DEFAULT_DURATION);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (tickCount % 2 == 0) {
                double angle = tickCount * 0.35;
                double r = 0.85;
                double px = getX() + Math.cos(angle) * r;
                double pz = getZ() + Math.sin(angle) * r;
                level().addParticle(ParticleTypes.FLAME, px, getY() + 0.35, pz, 0.0, 0.04, 0.0);
                level().addParticle(ParticleTypes.END_ROD,
                        getX() - Math.cos(angle) * r * 0.75,
                        getY() + 0.9 + Math.sin(angle * 0.5) * 0.25,
                        getZ() - Math.sin(angle) * r * 0.75,
                        0.0, 0.02, 0.0);
            }
        } else if (tickCount > maxLife() + 10) {
            discard();
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setMaxLife(tag.getInt("MaxLife"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("MaxLife", maxLife());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "cauldron_main", 0, state -> {
            boolean completePhase = this.tickCount >= Math.max(12, maxLife() - 16);
            if (completePhase != lastCompletePhase) {
                lastCompletePhase = completePhase;
                state.getController().forceAnimationReset();
            }
            return state.setAndContinue(completePhase ? ANIM_COMPLETE_IDLE : ANIM_APPEAR_BREWING);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
