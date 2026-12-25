package cn.star.penglai.entity.immortal;

import cn.star.penglai.combat.refining.RefiningManager;
import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.entity.PenglaiMobSupport;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ImmortalHerbMobEntity extends Monster implements GeoEntity {
    public enum Lineage {
        GINSENG("ginseng_immortal", "ginseng", 1.12, 1.00, 0.0, 1.00),
        QINGLIAN("qinglian_immortal", "qinglian", 1.00, 1.10, 0.0, 1.00),
        XUANWU("xuanwu_immortal", "xuanwu", 1.10, 1.00, 4.0, 0.90),
        PANTAO("pantao_immortal", "pantao", 1.00, 1.00, 0.0, 1.02),
        WUDAO("wudao_immortal", "wudao", 1.00, 1.00, 0.0, 1.00);

        public final String entityId;
        public final String herbKey;
        public final double hpMult;
        public final double atkMult;
        public final double armorBonus;
        public final double speedMult;
        public final RawAnimation idleAnim;
        public final RawAnimation walkAnim;
        public final RawAnimation attackAnim;
        public final RawAnimation castAnim;
        public final RawAnimation refineAnim;

        Lineage(String entityId, String herbKey, double hpMult, double atkMult, double armorBonus, double speedMult) {
            this.entityId = entityId;
            this.herbKey = herbKey;
            this.hpMult = hpMult;
            this.atkMult = atkMult;
            this.armorBonus = armorBonus;
            this.speedMult = speedMult;
            String prefix = "animation." + entityId + ".";
            this.idleAnim = RawAnimation.begin().thenLoop(prefix + "idle");
            this.walkAnim = RawAnimation.begin().thenLoop(prefix + "walk");
            this.attackAnim = RawAnimation.begin().thenPlay(prefix + "attack");
            this.castAnim = RawAnimation.begin().thenPlay(prefix + "cast");
            this.refineAnim = RawAnimation.begin().thenLoop(prefix + "refine");
        }
    }

    private static final EntityDataAccessor<Integer> DATA_TIER =
            SynchedEntityData.defineId(ImmortalHerbMobEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_REFINING =
            SynchedEntityData.defineId(ImmortalHerbMobEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int REFINE_ANIM_TICKS = 40;

    private final Lineage lineage;
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int skillCooldown = 60;
    private int guardTicks = 0;
    private int refineAnimTicks = 0;

    public ImmortalHerbMobEntity(EntityType<? extends ImmortalHerbMobEntity> type, Level level, Lineage lineage) {
        super(type, level);
        this.lineage = lineage;
        this.xpReward = ImmortalHerbTier.MINOR.xp;
    }

    public static AttributeSupplier.Builder createBaseAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, ImmortalHerbTier.MINOR.maxHp)
                .add(Attributes.ARMOR, ImmortalHerbTier.MINOR.armor)
                .add(Attributes.ARMOR_TOUGHNESS, ImmortalHerbTier.MINOR.toughness)
                .add(Attributes.ATTACK_DAMAGE, ImmortalHerbTier.MINOR.attack)
                .add(Attributes.MOVEMENT_SPEED, ImmortalHerbTier.MINOR.moveSpeed)
                .add(Attributes.KNOCKBACK_RESISTANCE, ImmortalHerbTier.MINOR.knockbackRes)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TIER, ImmortalHerbTier.MINOR.id);
        builder.define(DATA_REFINING, false);
    }

    public Lineage lineage() {
        return lineage;
    }

    public ImmortalHerbTier getTier() {
        return ImmortalHerbTier.byId(this.entityData.get(DATA_TIER));
    }

    public void setTier(ImmortalHerbTier tier) {
        this.entityData.set(DATA_TIER, tier.id);
        applyTierAttributes(tier);
        this.refreshDimensions();
    }

    private void applyTierAttributes(ImmortalHerbTier tier) {
        double maxHp = tier.maxHp * lineage.hpMult;
        double armor = tier.armor + lineage.armorBonus;
        double atk = tier.attack * lineage.atkMult;
        double spd = tier.moveSpeed * lineage.speedMult;

        var hpAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(maxHp);
        }
        var armorAttr = this.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.setBaseValue(armor);
        }
        var toughAttr = this.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (toughAttr != null) {
            toughAttr.setBaseValue(tier.toughness);
        }
        var atkAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) {
            atkAttr.setBaseValue(atk);
        }
        var spdAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spdAttr != null) {
            spdAttr.setBaseValue(spd);
        }
        var kbAttr = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbAttr != null) {
            kbAttr.setBaseValue(tier.knockbackRes);
        }
        this.xpReward = tier.xp;
        this.setHealth((float) maxHp);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level,
                                                  DifficultyInstance difficulty,
                                                  MobSpawnType reason,
                                                  @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        double rSq = this.getX() * this.getX() + this.getZ() * this.getZ();
        if (rSq < 760.0 * 760.0) {
            setTier(level.getRandom().nextFloat() < 0.65F ? ImmortalHerbTier.SUPREME : ImmortalHerbTier.MAJOR);
        } else if (rSq < 1180.0 * 1180.0) {
            setTier(level.getRandom().nextFloat() < 0.65F ? ImmortalHerbTier.MAJOR : ImmortalHerbTier.MINOR);
        } else {
            setTier(ImmortalHerbTier.MINOR);
        }
        return data;
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return super.getDefaultDimensions(pose).scale(getTier().renderScale);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float adjusted = guardTicks > 0 ? amount * 0.50F : amount;
        return super.hurt(source, adjusted);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (RefiningManager.isCasterStunned(this)) {
            if (refineAnimTicks > 0) {
                refineAnimTicks = 0;
                this.entityData.set(DATA_REFINING, false);
            }
            this.getNavigation().stop();
            return;
        }
        if (refineAnimTicks > 0) {
            refineAnimTicks--;
            if (refineAnimTicks == 0) {
                this.entityData.set(DATA_REFINING, false);
            }
        }
        if (guardTicks > 0) {
            guardTicks--;
        }
        if (skillCooldown > 0) {
            skillCooldown--;
        }
        // 人参系残血每秒自愈 1.5 HP
        if (lineage == Lineage.GINSENG && this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth() * 0.65F) {
            this.heal(1.5F);
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || !(this.level() instanceof ServerLevel level)) {
            return;
        }

        if (target instanceof ServerPlayer serverPlayer && (this.tickCount + this.getId()) % 16 == 0) {
            if (serverPlayer.getHealth() < serverPlayer.getMaxHealth() * RefiningState.TRIGGER_HP_RATIO
                    && RefiningManager.tryStartRefining(this, serverPlayer, getTier().refiningTier,
                            RefiningState.Style.FURNACE, getTier().equivalentStageIndex)) {
                this.refineAnimTicks = REFINE_ANIM_TICKS;
                this.entityData.set(DATA_REFINING, true);
            }
        }

        if (skillCooldown <= 0 && this.distanceToSqr(target) <= 225.0) {
            performLineageSkill(level, target);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            this.triggerAnim("action", "attack");
        }
        return hit;
    }

    private void performLineageSkill(ServerLevel level, LivingEntity target) {
        this.triggerAnim("action", "cast");
        float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        ImmortalHerbTier tier = getTier();
        switch (lineage) {
            case GINSENG -> {
                PenglaiMobSupport.spawnTelegraphRing(level, target.position(), 2.8, 16, ParticleTypes.CRIT);
                target.hurt(this.damageSources().mobAttack(this), atk * 1.15F);
                if (tier.id >= ImmortalHerbTier.MAJOR.id) {
                    this.heal(this.getMaxHealth() * 0.08F);
                }
                skillCooldown = 110;
            }
            case QINGLIAN -> {
                PenglaiMobSupport.spawnTelegraphLine(level, this.position().add(0, 1.0, 0), target.position().add(0, 1.0, 0), 12, ParticleTypes.ENCHANT);
                // 青莲系剑气无视目标 25% 护甲
                PenglaiMobSupport.applyHalfArmorMagicDamage(target, this.damageSources().mobAttack(this), atk * 1.10F);
                if (tier == ImmortalHerbTier.SUPREME) {
                    PenglaiMobSupport.spawnTelegraphRing(level, target.position(), 3.6, 18, ParticleTypes.SPLASH);
                }
                skillCooldown = 95;
            }
            case XUANWU -> {
                guardTicks = 50;
                PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 3.8, 16, ParticleTypes.SPLASH);
                for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, this.position(), 4.0)) {
                    hit.hurt(this.damageSources().mobAttack(this), atk * 0.95F);
                    hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, true));
                }
                skillCooldown = 125;
            }
            case PANTAO -> {
                PenglaiMobSupport.spawnBurst(level, target.position(), ParticleTypes.CHERRY_LEAVES, 22, 1.4);
                target.hurt(this.damageSources().magic(), atk);
                target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, 0, false, true));
                skillCooldown = 100;
            }
            case WUDAO -> {
                PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 4.5, 18, ParticleTypes.HAPPY_VILLAGER);
                target.hurt(this.damageSources().indirectMagic(this, this), atk);
                if (target instanceof ServerPlayer sp) {
                    CultivationData data = PenglaiAttachments.get(sp);
                    boolean changed = false;
                    for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
                        int cd = data.slotCooldownTicks(i);
                        if (cd > 0) {
                            data.setSlotCooldown(i, cd + 20, Math.max(data.slotMaxCooldownTicks(i), cd + 20));
                            changed = true;
                        }
                    }
                    if (changed) {
                        cn.star.penglai.cultivation.CultivationService.sync(sp, data);
                    }
                }
                skillCooldown = 115;
            }
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.HOSTILE, 0.85F, 1.0F);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        ImmortalHerbTier tier = getTier();
        Vec3 pos = this.position();
        PenglaiMobSupport.dropItemById(level, pos, "incomplete_" + lineage.herbKey + "_herb", 1);
        if (tier == ImmortalHerbTier.SUPREME) {
            PenglaiMobSupport.dropItemByIdChance(level, pos, "spirit_stone", 8, 12, 1.0F);
            PenglaiMobSupport.dropItemByIdChance(level, pos, "immortal_" + lineage.herbKey + "_herb", 1, 1, 0.10F);
        } else {
            PenglaiMobSupport.dropItemByIdChance(level, pos, "spirit_stone", 3, 6, 0.75F);
            PenglaiMobSupport.dropItemByIdChance(level, pos, "immortal_" + lineage.herbKey + "_herb", 1, 1, 0.08F);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            // refine 为 loop=true 动画，经同步态切入/退出以免触发器永久循环卡死
            if (this.entityData.get(DATA_REFINING)) {
                return state.setAndContinue(lineage.refineAnim);
            }
            return state.setAndContinue(state.isMoving() ? lineage.walkAnim : lineage.idleAnim);
        }));
        controllers.add(new AnimationController<>(this, "action", 2, state -> PlayState.STOP)
                .triggerableAnim("attack", lineage.attackAnim)
                .triggerableAnim("cast", lineage.castAnim));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ImmortalTier", getTier().id);
        tag.putInt("SkillCd", skillCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setTier(ImmortalHerbTier.byId(tag.getInt("ImmortalTier")));
        skillCooldown = tag.getInt("SkillCd");
    }
}
