package cn.star.penglai.combat.refining;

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

public final class RefiningCageEntity extends Entity implements GeoEntity {
    @FunctionalInterface
    public interface ClientTickHook {
        void onClientTick(RefiningCageEntity entity);
    }

    private static volatile ClientTickHook clientTickHook;

    public static void setClientTickHook(ClientTickHook hook) {
        clientTickHook = hook;
    }

    private static final RawAnimation ANIM_TELEGRAPH =
            RawAnimation.begin().thenLoop("animation.refining_furnace_cage.telegraph");
    private static final RawAnimation ANIM_IMPRISON =
            RawAnimation.begin().thenLoop("animation.refining_furnace_cage.imprison");
    private static final RawAnimation ANIM_SHATTER =
            RawAnimation.begin().thenPlayAndHold("animation.refining_furnace_cage.shatter");

    private static final EntityDataAccessor<Integer> DATA_STYLE =
            SynchedEntityData.defineId(RefiningCageEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PHASE =
            SynchedEntityData.defineId(RefiningCageEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_AGE_TICKS =
            SynchedEntityData.defineId(RefiningCageEntity.class, EntityDataSerializers.INT);

    private int maxLifeTicks = RefiningState.TELEGRAPH_TICKS + RefiningState.IMPRISON_PROTECT_TICKS + RefiningState.REFINING_DURATION_TICKS + 40;
    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);
    private int lastAnimPhase = -1;

    public RefiningCageEntity(EntityType<? extends RefiningCageEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_STYLE, 0);
        builder.define(DATA_PHASE, 0);
        builder.define(DATA_AGE_TICKS, 0);
    }

    public RefiningState.Style getStyle() {
        return RefiningState.Style.byId(this.entityData.get(DATA_STYLE));
    }

    public void setStyle(RefiningState.Style style) {
        this.entityData.set(DATA_STYLE, style.id());
    }

    public int getPhaseId() {
        return this.entityData.get(DATA_PHASE);
    }

    public void setPhaseId(int phaseId) {
        this.entityData.set(DATA_PHASE, phaseId);
    }

    public int getAgeTicks() {
        return this.entityData.get(DATA_AGE_TICKS);
    }

    public void addExtraLifeTicks(int ticks) {
        this.maxLifeTicks += Math.max(0, ticks);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            ClientTickHook hook = clientTickHook;
            if (hook != null) {
                hook.onClientTick(this);
            }
        } else {
            int nextAge = getAgeTicks() + 1;
            this.entityData.set(DATA_AGE_TICKS, nextAge);
            if (nextAge > maxLifeTicks) {
                discard();
            }
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setStyle(RefiningState.Style.byId(tag.getInt("Style")));
        setPhaseId(tag.getInt("Phase"));
        this.entityData.set(DATA_AGE_TICKS, tag.getInt("Age"));
        this.maxLifeTicks = tag.contains("MaxLife") ? tag.getInt("MaxLife") : maxLifeTicks;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Style", getStyle().id());
        tag.putInt("Phase", getPhaseId());
        tag.putInt("Age", getAgeTicks());
        tag.putInt("MaxLife", maxLifeTicks);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "cage_main", 2, state -> {
            int phase = getPhaseId();
            int bucket = phase <= 0 ? 0 : (phase >= 3 ? 3 : 1);
            if (bucket != lastAnimPhase) {
                lastAnimPhase = bucket;
                state.getController().forceAnimationReset();
            }
            return state.setAndContinue(switch (bucket) {
                case 0 -> ANIM_TELEGRAPH;
                case 3 -> ANIM_SHATTER;
                default -> ANIM_IMPRISON;
            });
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }
}
