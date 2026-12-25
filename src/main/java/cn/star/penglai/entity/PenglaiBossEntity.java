package cn.star.penglai.entity;

import cn.star.penglai.combat.refining.RefiningManager;
import cn.star.penglai.combat.refining.RefiningState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public abstract class PenglaiBossEntity extends Monster implements GeoEntity {
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    protected final ServerBossEvent bossEvent;
    protected int skillCheckTicker = 0;
    private String cachedModelKey;
    private String cachedMoveKey;
    private RawAnimation cachedIdleAnim;
    private RawAnimation cachedMoveAnim;
    private String cachedIdleAnimName;
    private float lastBossProgress = -1.0F;
    private boolean lastBossVisible = true;

    protected PenglaiBossEntity(EntityType<? extends Monster> type, Level level, BossEvent.BossBarColor color) {
        super(type, level);
        this.bossEvent = new ServerBossEvent(this.getDisplayName(), color, BossEvent.BossBarOverlay.PROGRESS);
        this.setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        if (isNaturallyHostile()) {
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }
    }

    protected boolean isNaturallyHostile() {
        return true;
    }

    public abstract String modelKey();

    public abstract RefiningState.Tier refiningTier();

    public abstract RefiningState.Style refiningStyle();

    public abstract int equivalentCultivationStage();

    public boolean canUseLiveRefining() {
        return true;
    }

    protected String moveAnimationKey() {
        return "walk";
    }

    private void ensureMainAnims() {
        String key = modelKey();
        String moveKey = moveAnimationKey();
        if (!key.equals(cachedModelKey) || !moveKey.equals(cachedMoveKey)) {
            cachedModelKey = key;
            cachedMoveKey = moveKey;
            String prefix = "animation." + key + ".";
            cachedIdleAnimName = prefix + "idle";
            cachedIdleAnim = RawAnimation.begin().thenLoop(cachedIdleAnimName);
            cachedMoveAnim = RawAnimation.begin().thenLoop(prefix + moveKey);
        }
    }

    public String idleAnimationName() {
        ensureMainAnims();
        return cachedIdleAnimName;
    }

    protected final void triggerAction(String actionName) {
        if (!this.level().isClientSide) {
            this.triggerAnim("action", actionName);
        }
    }

    protected void onStartLiveRefining() {
        triggerAction("cast_refine");
    }

    protected void registerActionAnimations(AnimationController<PenglaiBossEntity> controller) {
    }

    protected PlayState handleMainAnimation(AnimationState<PenglaiBossEntity> state) {
        ensureMainAnims();
        return state.setAndContinue(state.isMoving() ? cachedMoveAnim : cachedIdleAnim);
    }

    @Override
    public void setCustomName(Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (shouldShowBossBar()) {
            this.bossEvent.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    protected boolean shouldShowBossBar() {
        return true;
    }

    protected void syncBossBarVisibility() {
        if (this.level().isClientSide) {
            return;
        }
        float progress = getBossBarProgress();
        boolean visible = shouldShowBossBar();
        if (Math.abs(progress - lastBossProgress) > 0.001F) {
            lastBossProgress = progress;
            this.bossEvent.setProgress(progress);
        }
        if (visible != lastBossVisible) {
            lastBossVisible = visible;
            this.bossEvent.setVisible(visible);
        }
    }

    protected float getBossBarProgress() {
        return this.getHealth() / Math.max(1.0F, this.getMaxHealth());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        syncBossBarVisibility();

        if (RefiningManager.isCasterStunned(this)) {
            this.getNavigation().stop();
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            // 脱战后缓慢回灵，绝不瞬回满血
            if (this.tickCount % 40 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(this.getMaxHealth() * 0.01F);
            }
            return;
        }

        skillCheckTicker++;
        if (canUseLiveRefining() && target instanceof ServerPlayer serverPlayer && (skillCheckTicker + this.getId()) % 15 == 0) {
            if (serverPlayer.getHealth() < serverPlayer.getMaxHealth() * RefiningState.TRIGGER_HP_RATIO
                    && RefiningManager.tryStartRefining(this, serverPlayer, refiningTier(), refiningStyle(), equivalentCultivationStage())) {
                onStartLiveRefining();
            }
        }

        tickBossCombat(target);
    }

    protected abstract void tickBossCombat(LivingEntity target);

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, this::handleMainAnimation));
        AnimationController<PenglaiBossEntity> action =
                new AnimationController<>(this, "action", 2, state -> PlayState.STOP);
        registerActionAnimations(action);
        controllers.add(action);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }
}
