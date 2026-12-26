package cn.star.penglai.tribulation;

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
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TribulationLightningEntity extends Entity implements GeoEntity {
    @FunctionalInterface
    public interface ClientTickHook {
        void onClientTick(TribulationLightningEntity entity);
    }

    private static volatile ClientTickHook clientTickHook;

    public static void setClientTickHook(ClientTickHook hook) {
        clientTickHook = hook;
    }

    private static final RawAnimation ANIM_APPEAR_LOOP = RawAnimation.begin()
            .thenPlay("animation.fx_tribulation_zixiao_pillar.appear")
            .thenLoop("animation.fx_tribulation_zixiao_pillar.loop");
    private static final RawAnimation ANIM_DISSIPATE = RawAnimation.begin()
            .thenPlayAndHold("animation.fx_tribulation_zixiao_pillar.dissipate");

    private static final EntityDataAccessor<Integer> DATA_DURATION =
            SynchedEntityData.defineId(TribulationLightningEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_WAVE_INDEX =
            SynchedEntityData.defineId(TribulationLightningEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_WARNING =
            SynchedEntityData.defineId(TribulationLightningEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(TribulationLightningEntity.class, EntityDataSerializers.FLOAT);

    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);
    private boolean lastAnimDissipating = false;

    public TribulationLightningEntity(EntityType<? extends TribulationLightningEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public void configure(int durationTicks, int waveIndex, boolean warning, float radius) {
        this.entityData.set(DATA_DURATION, Math.max(1, durationTicks));
        this.entityData.set(DATA_WAVE_INDEX, Math.max(0, waveIndex));
        this.entityData.set(DATA_WARNING, warning);
        this.entityData.set(DATA_RADIUS, Math.max(0.5F, radius));
    }

    public int getDurationTicks() {
        return this.entityData.get(DATA_DURATION);
    }

    public int getWaveIndex() {
        return this.entityData.get(DATA_WAVE_INDEX);
    }

    public boolean isWarning() {
        return this.entityData.get(DATA_WARNING);
    }

    public float getEffectRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_DURATION, 20);
        builder.define(DATA_WAVE_INDEX, 0);
        builder.define(DATA_WARNING, false);
        builder.define(DATA_RADIUS, 2.5F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            ClientTickHook hook = clientTickHook;
            if (hook != null) {
                hook.onClientTick(this);
            }
        } else if (this.tickCount >= getDurationTicks()) {
            this.discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        configure(
                tag.getInt("Duration"),
                tag.getInt("WaveIndex"),
                tag.getBoolean("Warning"),
                tag.contains("Radius") ? tag.getFloat("Radius") : 2.5F
        );
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Duration", getDurationTicks());
        tag.putInt("WaveIndex", getWaveIndex());
        tag.putBoolean("Warning", isWarning());
        tag.putFloat("Radius", getEffectRadius());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256.0 * 256.0;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "pillar_main", 0, state -> {
            if (isWarning()) {
                return PlayState.STOP;
            }
            float progress = (float) this.tickCount / Math.max(1, getDurationTicks());
            boolean dissipating = progress >= 0.72F;
            if (dissipating != lastAnimDissipating) {
                lastAnimDissipating = dissipating;
                state.getController().forceAnimationReset();
            }
            return state.setAndContinue(dissipating ? ANIM_DISSIPATE : ANIM_APPEAR_LOOP);
        }));
    }

    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        double r = Math.max(24.0, getEffectRadius() + 16.0);
        return new net.minecraft.world.phys.AABB(
                getX() - r, getY() - 4.0, getZ() - r,
                getX() + r, getY() + 128.0, getZ() + r
        );
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }
}
