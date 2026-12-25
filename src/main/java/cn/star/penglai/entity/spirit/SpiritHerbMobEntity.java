package cn.star.penglai.entity.spirit;

import cn.star.penglai.entity.PenglaiMobSupport;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

public class SpiritHerbMobEntity extends Monster implements GeoEntity {
    public enum Species {
        CRIMSON_FLAME_BERRY("crimson_flame_berry", 1, 28.0, 2.0, 0.0, 6.0, 0.24, 0.35, 15, 0.12F),
        SWORDLEAF_IRON_ORCHID("swordleaf_iron_orchid", 1, 28.0, 3.0, 0.0, 6.5, 0.25, 0.35, 15, 0.12F),
        STARLIGHT_GINKGO("starlight_ginkgo", 1, 30.0, 2.0, 0.0, 5.5, 0.25, 0.35, 15, 0.12F),
        EMERALD_LINGZHI("emerald_lingzhi", 1, 30.0, 2.0, 0.0, 5.5, 0.22, 0.40, 15, 0.12F),
        FROST_JADE_LOTUS("frost_jade_lotus", 2, 36.0, 4.0, 0.0, 7.5, 0.26, 0.45, 20, 0.18F),
        SPIRIT_DEVOUR_VINE("spirit_devour_vine", 2, 38.0, 4.0, 0.0, 7.5, 0.27, 0.45, 20, 0.18F),
        NINE_APERTURE_GINSENG("nine_aperture_ginseng", 2, 34.0, 3.0, 0.0, 8.0, 0.27, 0.45, 20, 0.18F),
        PHOENIX_FEATHER_GRASS("phoenix_feather_grass", 2, 36.0, 4.0, 0.0, 7.5, 0.28, 0.45, 20, 0.18F),
        LUNAR_MIRROR_LOTUS("lunar_mirror_lotus", 2, 36.0, 5.0, 0.0, 7.0, 0.27, 0.45, 20, 0.18F),
        THUNDER_PURPLE_BAMBOO("thunder_purple_bamboo", 3, 44.0, 5.0, 2.0, 9.0, 0.29, 0.55, 28, 0.25F),
        DRAGON_SCALE_ALOE("dragon_scale_aloe", 3, 48.0, 8.0, 2.0, 8.5, 0.25, 0.65, 28, 0.25F),
        NETHER_LANTERN_FRUIT("nether_lantern_fruit", 3, 44.0, 5.0, 2.0, 9.0, 0.29, 0.55, 28, 0.25F),
        AZURE_WIND_ORCHID("azure_wind_orchid", 3, 46.0, 5.0, 2.0, 9.0, 0.31, 0.55, 28, 0.25F);

        public final String herbId;
        public final int tier;
        public final double maxHp;
        public final double armor;
        public final double toughness;
        public final double attack;
        public final double moveSpeed;
        public final double knockbackRes;
        public final int xp;
        public final float fullHerbDropChance;
        public final RawAnimation idleAnim;
        public final RawAnimation moveAnim;
        public final RawAnimation attackAnim;
        public final RawAnimation skillAnim;

        Species(String herbId, int tier, double maxHp, double armor, double toughness,
                double attack, double moveSpeed, double knockbackRes, int xp, float fullHerbDropChance) {
            this.herbId = herbId;
            this.tier = tier;
            this.maxHp = maxHp;
            this.armor = armor;
            this.toughness = toughness;
            this.attack = attack;
            this.moveSpeed = moveSpeed;
            this.knockbackRes = knockbackRes;
            this.xp = xp;
            this.fullHerbDropChance = fullHerbDropChance;
            String prefix = "animation." + herbId + "_spirit.";
            this.idleAnim = RawAnimation.begin().thenLoop(prefix + "idle");
            this.moveAnim = RawAnimation.begin().thenLoop(prefix + "move");
            this.attackAnim = RawAnimation.begin().thenPlay(prefix + "attack");
            this.skillAnim = RawAnimation.begin().thenPlay(prefix + "skill");
        }

        public String entityId() {
            return herbId + "_spirit";
        }

        public AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, maxHp)
                    .add(Attributes.ARMOR, armor)
                    .add(Attributes.ARMOR_TOUGHNESS, toughness)
                    .add(Attributes.ATTACK_DAMAGE, attack)
                    .add(Attributes.MOVEMENT_SPEED, moveSpeed)
                    .add(Attributes.KNOCKBACK_RESISTANCE, knockbackRes)
                    .add(Attributes.FOLLOW_RANGE, 28.0);
        }
    }

    private final Species species;
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int skillCooldown = 50;
    private int telegraphTicks = 0;
    private Vec3 pendingTargetPos = Vec3.ZERO;
    private boolean burrowed = false;
    private int mirrorTicks = 0;
    private int burstRemaining = 0;
    private int burstTicker = 0;

    public SpiritHerbMobEntity(EntityType<? extends SpiritHerbMobEntity> type, Level level, Species species) {
        super(type, level);
        this.species = species;
        this.xpReward = species.xp;
    }

    public Species species() {
        return species;
    }

    public String modelKey() {
        return species.entityId();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float adjusted = amount;
        if (burrowed) {
            adjusted *= 0.50F;
        }
        if (mirrorTicks > 0 && source.getEntity() instanceof LivingEntity attacker && !source.isDirect()) {
            // 素月镜莲镜面折光：远程弹射反伤
            attacker.hurt(this.damageSources().magic(), 5.0F);
            mirrorTicks = 0;
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.9F, 1.4F);
            return false;
        }
        boolean hit = super.hurt(source, adjusted);
        if (hit && species == Species.DRAGON_SCALE_ALOE && source.isDirect() && source.getEntity() instanceof LivingEntity attacker) {
            // 龙鳞灵荟正面近战反弹 20%
            attacker.hurt(this.damageSources().thorns(this), Math.max(1.0F, adjusted * 0.20F));
        }
        return hit;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (mirrorTicks > 0) {
            mirrorTicks--;
        }
        if (skillCooldown > 0) {
            skillCooldown--;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || !(this.level() instanceof ServerLevel level)) {
            burrowed = false;
            telegraphTicks = 0;
            burstRemaining = 0;
            return;
        }

        if (burstRemaining > 0) {
            burstTicker--;
            if (burstTicker <= 0) {
                burstTicker = 5;
                burstRemaining--;
                performWindBladeShot(level, target);
            }
        }

        if (telegraphTicks > 0) {
            telegraphTicks--;
            if (species == Species.THUNDER_PURPLE_BAMBOO) {
                PenglaiMobSupport.spawnTelegraphRing(level, pendingTargetPos, 2.0, 14, ParticleTypes.ELECTRIC_SPARK);
            } else if (species == Species.NINE_APERTURE_GINSENG) {
                level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 4, 0.25, 0.1, 0.25, 0.02);
            }
            if (telegraphTicks == 0) {
                resolveDelayedSkill(level, target);
            }
            return;
        }

        double distSq = this.distanceToSqr(target);
        if (skillCooldown <= 0 && distSq <= 196.0) {
            triggerLightMechanic(level, target, distSq);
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

    private void triggerLightMechanic(ServerLevel level, LivingEntity target, double distSq) {
        float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        int prevCooldown = skillCooldown;
        switch (species) {
            case CRIMSON_FLAME_BERRY -> {
                if (distSq <= 144.0) {
                    PenglaiMobSupport.spawnTelegraphLine(level, this.position().add(0, 0.8, 0), target.position().add(0, 0.8, 0), 10, ParticleTypes.FLAME);
                    target.hurt(this.damageSources().mobAttack(this), atk);
                    target.igniteForSeconds(3.0F);
                    level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.7F, 1.1F);
                    skillCooldown = 44;
                }
            }
            case SWORDLEAF_IRON_ORCHID -> {
                PenglaiMobSupport.spawnTelegraphLine(level, this.position().add(0, 0.8, 0), target.position().add(0, 0.8, 0), 12, ParticleTypes.SWEEP_ATTACK);
                target.hurt(this.damageSources().mobAttack(this), atk);
                skillCooldown = 36;
            }
            case STARLIGHT_GINKGO -> {
                PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.END_ROD, 12, 0.7);
                for (LivingEntity hit : getNearbyPlayers(level, target.position(), 3.2)) {
                    hit.hurt(this.damageSources().indirectMagic(this, this), 4.5F * 2.0F);
                }
                skillCooldown = 50;
            }
            case EMERALD_LINGZHI -> {
                if (distSq <= 20.25) {
                    PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 3.5, 16, ParticleTypes.SPORE_BLOSSOM_AIR);
                    for (LivingEntity hit : getNearbyPlayers(level, this.position(), 4.5)) {
                        hit.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0, false, true));
                    }
                    skillCooldown = 70;
                }
            }
            case FROST_JADE_LOTUS -> {
                PenglaiMobSupport.spawnBurst(level, target.position(), ParticleTypes.SNOWFLAKE, 14, 0.8);
                target.hurt(this.damageSources().magic(), atk);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, true));
                skillCooldown = 64;
            }
            case SPIRIT_DEVOUR_VINE -> {
                if (distSq <= 36.0) {
                    PenglaiMobSupport.spawnTelegraphLine(level, this.position(), target.position(), 8, ParticleTypes.HAPPY_VILLAGER);
                    target.hurt(this.damageSources().mobAttack(this), atk);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 24, 5, false, true));
                    skillCooldown = 160;
                }
            }
            case NINE_APERTURE_GINSENG -> {
                burrowed = true;
                telegraphTicks = 22;
                pendingTargetPos = target.position();
                this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 22, 0, false, false));
                skillCooldown = 130;
            }
            case PHOENIX_FEATHER_GRASS -> {
                PenglaiMobSupport.spawnBurst(level, target.position(), ParticleTypes.FLAME, 18, 1.3);
                for (LivingEntity hit : getNearbyPlayers(level, target.position(), 3.0)) {
                    hit.hurt(this.damageSources().mobAttack(this), atk);
                    hit.igniteForSeconds(4.0F);
                }
                skillCooldown = 72;
            }
            case LUNAR_MIRROR_LOTUS -> {
                mirrorTicks = 24;
                PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 1.6, 12, ParticleTypes.GLOW);
                PenglaiMobSupport.applyHalfArmorMagicDamage(target, this.damageSources().magic(), 7.0F);
                skillCooldown = 80;
            }
            case THUNDER_PURPLE_BAMBOO -> {
                telegraphTicks = 20;
                pendingTargetPos = target.position();
                level.playSound(null, pendingTargetPos.x, pendingTargetPos.y, pendingTargetPos.z,
                        SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.5F, 1.6F);
                skillCooldown = 90;
            }
            case DRAGON_SCALE_ALOE -> {
                if (distSq <= 25.0) {
                    Vec3 lunge = target.position().subtract(this.position()).normalize().scale(0.55);
                    this.setDeltaMovement(lunge.x, 0.15, lunge.z);
                    for (LivingEntity hit : getNearbyPlayers(level, this.position(), 3.2)) {
                        hit.hurt(this.damageSources().mobAttack(this), atk);
                        hit.knockback(0.65, this.getX() - hit.getX(), this.getZ() - hit.getZ());
                    }
                    PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 3.0, 14, ParticleTypes.CRIT);
                    skillCooldown = 80;
                }
            }
            case NETHER_LANTERN_FRUIT -> {
                PenglaiMobSupport.applyHalfArmorMagicDamage(target, this.damageSources().indirectMagic(this, this), atk);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, true));
                PenglaiMobSupport.spawnBurst(level, target.position(), ParticleTypes.SOUL_FIRE_FLAME, 12, 0.6);
                skillCooldown = 95;
            }
            case AZURE_WIND_ORCHID -> {
                burstRemaining = 3;
                burstTicker = 0;
                skillCooldown = 78;
            }
        }
        if (skillCooldown > prevCooldown) {
            this.triggerAnim("action", "skill");
        }
    }

    private void resolveDelayedSkill(ServerLevel level, LivingEntity target) {
        if (species == Species.THUNDER_PURPLE_BAMBOO) {
            PenglaiMobSupport.spawnBurst(level, pendingTargetPos, ParticleTypes.ELECTRIC_SPARK, 22, 1.0);
            level.playSound(null, pendingTargetPos.x, pendingTargetPos.y, pendingTargetPos.z,
                    SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.85F, 1.2F);
            for (LivingEntity hit : getNearbyPlayers(level, pendingTargetPos, 2.2)) {
                PenglaiMobSupport.applyHalfArmorMagicDamage(hit, this.damageSources().magic(), 11.0F);
            }
        } else if (species == Species.NINE_APERTURE_GINSENG) {
            burrowed = false;
            this.teleportTo(target.getX(), target.getY(), target.getZ());
            PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.CRIT, 14, 0.8);
            target.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.25F);
        }
    }

    private void performWindBladeShot(ServerLevel level, LivingEntity target) {
        PenglaiMobSupport.spawnTelegraphLine(level, this.position().add(0, 0.8, 0), target.position().add(0, 0.8, 0), 8, ParticleTypes.CLOUD);
        target.hurt(this.damageSources().mobAttack(this), 4.5F);
        Vec3 push = target.position().subtract(this.position()).normalize().scale(0.35);
        target.push(push.x, 0.1, push.z);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.7F, 1.35F);
    }

    private List<LivingEntity> getNearbyPlayers(ServerLevel level, Vec3 center, double radius) {
        return PenglaiMobSupport.getNearbySurvivalPlayers(level, center, radius);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        PenglaiMobSupport.dropItemById(level, this.position(), "incomplete_" + species.herbId, 1);
        PenglaiMobSupport.dropItemByIdChance(level, this.position(), "spirit_stone", 1, 2, 0.45F);
        PenglaiMobSupport.dropItemByIdChance(level, this.position(), species.herbId, 1, 1, species.fullHerbDropChance);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state ->
                state.setAndContinue(state.isMoving() ? species.moveAnim : species.idleAnim)
        ));
        controllers.add(new AnimationController<>(this, "action", 2, state -> PlayState.STOP)
                .triggerableAnim("attack", species.attackAnim)
                .triggerableAnim("skill", species.skillAnim));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SkillCd", skillCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        skillCooldown = tag.getInt("SkillCd");
    }
}
