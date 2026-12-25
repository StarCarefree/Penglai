package cn.star.penglai.entity.saint;

import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.entity.PenglaiBossEntity;
import cn.star.penglai.entity.PenglaiEntityEvents;
import cn.star.penglai.entity.PenglaiMobSupport;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;

public final class ZhenlongBossEntity extends PenglaiBossEntity {
    public static final double P1_MAX_HP = 420.0;
    public static final double P2_MAX_HP = 560.0;
    public static final int TRANSFORM_TICKS = 60;

    private static final RawAnimation P1_ATTACK_CLAW = RawAnimation.begin().thenPlay("animation.zhenlong_shengyao_boss.attack_claw");
    private static final RawAnimation P1_CAST_SWORD = RawAnimation.begin().thenPlay("animation.zhenlong_shengyao_boss.cast_sword");
    private static final RawAnimation P1_CAST_PALM = RawAnimation.begin().thenPlay("animation.zhenlong_shengyao_boss.cast_palm");
    private static final RawAnimation P1_TRANSFORM_DRAGON = RawAnimation.begin().thenPlay("animation.zhenlong_shengyao_boss.transform_dragon");
    private static final RawAnimation P2_ROAR_THUNDER = RawAnimation.begin().thenPlay("animation.zhenlong_true_form.roar_thunder");
    private static final RawAnimation P2_TAIL_SWEEP = RawAnimation.begin().thenPlay("animation.zhenlong_true_form.tail_sweep");
    private static final RawAnimation P2_CAST_DOMAIN = RawAnimation.begin().thenPlay("animation.zhenlong_true_form.cast_domain");
    private static final RawAnimation P2_CAST_REFINE = RawAnimation.begin().thenPlay("animation.zhenlong_true_form.cast_refine");

    private static final EntityDataAccessor<Boolean> DATA_DRAGON_FORM =
            SynchedEntityData.defineId(ZhenlongBossEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_TRANSFORMING =
            SynchedEntityData.defineId(ZhenlongBossEntity.class, EntityDataSerializers.BOOLEAN);

    private int transformTimer = 0;
    private int skillPrimaryCd = 70;
    private int skillSecondaryCd = 150;
    private int skillUltimateCd = 240;
    private final List<Vec3> pendingLightningSpots = new ArrayList<>();
    private int lightningWindup = 0;

    public ZhenlongBossEntity(EntityType<? extends ZhenlongBossEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
        this.xpReward = 1500;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, P1_MAX_HP)
                .add(Attributes.ARMOR, 18.0)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.90)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DRAGON_FORM, false);
        builder.define(DATA_TRANSFORMING, false);
    }

    public boolean isDragonForm() {
        return this.entityData.get(DATA_DRAGON_FORM);
    }

    public boolean isTransforming() {
        return this.entityData.get(DATA_TRANSFORMING);
    }

    public void setDragonForm(boolean dragonForm) {
        this.entityData.set(DATA_DRAGON_FORM, dragonForm);
        applyPhaseAttributes(dragonForm);
        this.refreshDimensions();
    }

    private void applyPhaseAttributes(boolean dragonForm) {
        var hpAttr = this.getAttribute(Attributes.MAX_HEALTH);
        var armorAttr = this.getAttribute(Attributes.ARMOR);
        var toughAttr = this.getAttribute(Attributes.ARMOR_TOUGHNESS);
        var atkAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        var spdAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
        var kbAttr = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (dragonForm) {
            if (hpAttr != null) hpAttr.setBaseValue(P2_MAX_HP);
            if (armorAttr != null) armorAttr.setBaseValue(20.0);
            if (toughAttr != null) toughAttr.setBaseValue(14.0);
            if (atkAttr != null) atkAttr.setBaseValue(27.5);
            if (spdAttr != null) spdAttr.setBaseValue(0.38);
            if (kbAttr != null) kbAttr.setBaseValue(0.95);
        } else {
            if (hpAttr != null) hpAttr.setBaseValue(P1_MAX_HP);
            if (armorAttr != null) armorAttr.setBaseValue(18.0);
            if (toughAttr != null) toughAttr.setBaseValue(12.0);
            if (atkAttr != null) atkAttr.setBaseValue(24.0);
            if (spdAttr != null) spdAttr.setBaseValue(0.35);
            if (kbAttr != null) kbAttr.setBaseValue(0.90);
        }
    }

    @Override
    public String modelKey() {
        return isDragonForm() ? "zhenlong_true_form" : "zhenlong_shengyao_boss";
    }

    @Override
    protected String moveAnimationKey() {
        return isDragonForm() ? "fly_hover" : "walk";
    }

    @Override
    protected void onStartLiveRefining() {
        // 仅 P2 真龙形态包含 cast_refine 动画
        if (isDragonForm()) {
            super.onStartLiveRefining();
        }
    }

    @Override
    protected void registerActionAnimations(AnimationController<PenglaiBossEntity> controller) {
        controller.triggerableAnim("attack_claw", P1_ATTACK_CLAW)
                .triggerableAnim("cast_sword", P1_CAST_SWORD)
                .triggerableAnim("cast_palm", P1_CAST_PALM)
                .triggerableAnim("transform_dragon", P1_TRANSFORM_DRAGON)
                .triggerableAnim("roar_thunder", P2_ROAR_THUNDER)
                .triggerableAnim("tail_sweep", P2_TAIL_SWEEP)
                .triggerableAnim("cast_domain", P2_CAST_DOMAIN)
                .triggerableAnim("cast_refine", P2_CAST_REFINE);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide && !isTransforming()) {
            triggerAction(isDragonForm() ? "tail_sweep" : "attack_claw");
        }
        return hit;
    }

    @Override
    public RefiningState.Tier refiningTier() {
        return RefiningState.Tier.SAINT;
    }

    @Override
    public RefiningState.Style refiningStyle() {
        return RefiningState.Style.FURNACE;
    }

    @Override
    public int equivalentCultivationStage() {
        return 24;
    }

    @Override
    public boolean canUseLiveRefining() {
        return !isTransforming();
    }

    public boolean canBeSubjugatedByXushen() {
        return this.isAlive() && isDragonForm() && !isTransforming()
                && this.getHealth() <= this.getMaxHealth() * 0.20F;
    }

    public boolean subjugateByXushen(ServerPlayer player) {
        if (!canBeSubjugatedByXushen() || !(this.level() instanceof ServerLevel level)) {
            return false;
        }
        PenglaiMobSupport.bindSaintToPlayer(player, "zhenlong");
        PenglaiMobSupport.notifyPalaceTrialCleared(level);
        PenglaiEntityEvents.markBossDefeated(this);
        dropZhenlongRewards(level);
        PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.END_ROD, 40, 2.2);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.1F);
        player.displayClientMessage(Component.translatable("message.penglai.xushen.bound_zhenlong"), false);
        this.discard();
        return true;
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return isDragonForm() ? EntityDimensions.scalable(2.4F, 3.2F) : super.getDefaultDimensions(pose);
    }

    @Override
    protected float getBossBarProgress() {
        if (isTransforming()) {
            return 0.5F;
        }
        if (!isDragonForm()) {
            return (float) ((P2_MAX_HP + this.getHealth()) / (P1_MAX_HP + P2_MAX_HP));
        }
        return (float) (this.getHealth() / (P1_MAX_HP + P2_MAX_HP));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isTransforming() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void actuallyHurt(DamageSource damageSource, float damageAmount) {
        super.actuallyHurt(damageSource, damageAmount);
        if (!isDragonForm()
                && !damageSource.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                && this.getHealth() <= 0.0F) {
            this.setHealth(1.0F);
            if (!isTransforming()) {
                beginDragonTransform();
            }
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!isDragonForm() && !damageSource.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.setHealth(1.0F);
            this.dead = false;
            if (!isTransforming()) {
                beginDragonTransform();
            }
            return;
        }
        super.die(damageSource);
    }

    @Override
    protected void customServerAiStep() {
        if (isTransforming() && this.level() instanceof ServerLevel level) {
            transformTimer--;
            this.getNavigation().stop();
            this.setDeltaMovement(0.0, 0.08, 0.0);
            PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 4.5, 24, ParticleTypes.GLOW);
            if (transformTimer <= 0) {
                finishDragonTransform(level);
            }
            syncBossBarVisibility();
            return;
        }
        super.customServerAiStep();
    }

    private void beginDragonTransform() {
        this.setHealth(1.0F);
        this.entityData.set(DATA_TRANSFORMING, true);
        this.transformTimer = TRANSFORM_TICKS;
        this.setNoGravity(true);
        this.setDeltaMovement(0.0, 0.25, 0.0);
        triggerAction("transform_dragon");
        if (this.level() instanceof ServerLevel level) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.6F, 0.85F);
            PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.END_ROD, 36, 2.0);
            for (ServerPlayer p : level.players()) {
                if (p.distanceToSqr(this) <= 28.0 * 28.0) {
                    p.displayClientMessage(Component.translatable("message.penglai.zhenlong.transform"), true);
                    p.removeAllEffects();
                }
            }
        }
    }

    @Override
    protected void tickBossCombat(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level) || isTransforming()) {
            return;
        }

        if (lightningWindup > 0) {
            lightningWindup--;
            for (Vec3 spot : pendingLightningSpots) {
                PenglaiMobSupport.spawnTelegraphRing(level, spot, 2.5, 14, ParticleTypes.ELECTRIC_SPARK);
            }
            if (lightningWindup == 0) {
                float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                for (Vec3 spot : pendingLightningSpots) {
                    PenglaiMobSupport.spawnBurst(level, spot, ParticleTypes.ELECTRIC_SPARK, 24, 1.2);
                    level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.0F, 0.9F);
                    for (LivingEntity hit : nearbyPlayers(level, spot, 2.8)) {
                        PenglaiMobSupport.applyHalfArmorMagicDamage(hit, this.damageSources().magic(), atk * 1.20F);
                    }
                }
                pendingLightningSpots.clear();
            }
        }

        if (skillPrimaryCd > 0) skillPrimaryCd--;
        if (skillSecondaryCd > 0) skillSecondaryCd--;
        if (skillUltimateCd > 0) skillUltimateCd--;

        float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (!isDragonForm()) {
            tickHumanPhase(level, target, atk);
        } else {
            tickDragonPhase(level, target, atk);
        }
    }

    private void finishDragonTransform(ServerLevel level) {
        this.entityData.set(DATA_TRANSFORMING, false);
        this.setNoGravity(false);
        setDragonForm(true);
        this.setHealth((float) P2_MAX_HP);
        // 若在仙殿主殿室内，自动移至殿前宽阔玉台防止大体型卡顶
        if (Math.abs(this.getX() - PenglaiRingGeometry.PALACE_CENTER_X) < 32.0
                && this.getZ() < PenglaiRingGeometry.PALACE_CENTER_Z - 20.0) {
            this.teleportTo(PenglaiRingGeometry.PALACE_CENTER_X, PenglaiRingGeometry.PALACE_PLATFORM_Y + 4.0,
                    PenglaiRingGeometry.PALACE_CENTER_Z - 8.0);
        }
        PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.EXPLOSION_EMITTER, 2, 1.0);
        for (LivingEntity hit : nearbyPlayers(level, this.position(), 12.0)) {
            hit.hurt(this.damageSources().mobAttack(this), 24.0F * 1.40F);
            Vec3 push = hit.position().subtract(this.position()).normalize().scale(1.1);
            hit.push(push.x, 0.35, push.z);
        }
    }

    private void tickHumanPhase(ServerLevel level, LivingEntity target, float atk) {
        if (skillUltimateCd <= 0) {
            // 九霄敕雷令：3 道延迟落雷
            triggerAction("cast_sword");
            pendingLightningSpots.clear();
            for (int i = 0; i < 3; i++) {
                double ox = (level.random.nextDouble() - 0.5) * 6.0;
                double oz = (level.random.nextDouble() - 0.5) * 6.0;
                pendingLightningSpots.add(target.position().add(ox, 0.0, oz));
            }
            lightningWindup = 18;
            skillUltimateCd = 240;
            return;
        }
        if (skillPrimaryCd <= 0 && this.distanceToSqr(target) <= 64.0) {
            // 帝君龙爪印：1.35x
            triggerAction("attack_claw");
            PenglaiMobSupport.spawnTelegraphLine(level, this.position(), target.position(), 12, ParticleTypes.CRIT);
            for (LivingEntity hit : nearbyPlayers(level, target.position(), 3.8)) {
                hit.hurt(this.damageSources().mobAttack(this), atk * 1.35F);
            }
            skillPrimaryCd = 140;
        } else if (skillSecondaryCd <= 0) {
            // 龙尾扫云步
            triggerAction("cast_palm");
            PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 5.5, 20, ParticleTypes.SWEEP_ATTACK);
            for (LivingEntity hit : nearbyPlayers(level, this.position(), 5.5)) {
                hit.hurt(this.damageSources().mobAttack(this), atk * 1.05F);
            }
            skillSecondaryCd = 180;
        }
    }

    private void tickDragonPhase(ServerLevel level, LivingEntity target, float atk) {
        if (skillUltimateCd <= 0) {
            // 紫金龙渊坠：1.85x 中心 / 1.0x 外圈
            triggerAction("cast_domain");
            Vec3 center = target.position();
            PenglaiMobSupport.spawnTelegraphRing(level, center, 9.0, 32, ParticleTypes.ELECTRIC_SPARK);
            this.teleportTo(center.x, center.y + 1.5, center.z);
            for (LivingEntity hit : nearbyPlayers(level, center, 9.0)) {
                double d = hit.distanceTo(this);
                float mult = d <= 4.0 ? 1.85F : 1.00F;
                hit.hurt(this.damageSources().mobAttack(this), atk * mult);
            }
            skillUltimateCd = 400;
            return;
        }
        if (skillSecondaryCd <= 0) {
            // 苍穹龙息扫射 / 金鳞剑域
            triggerAction("roar_thunder");
            PenglaiMobSupport.spawnTelegraphLine(level, this.position().add(0, 1.5, 0), target.position().add(0, 0.8, 0), 22, ParticleTypes.FLAME);
            for (LivingEntity hit : nearbyPlayers(level, target.position(), 4.5)) {
                PenglaiMobSupport.applyHalfArmorMagicDamage(hit, this.damageSources().magic(), atk * 0.65F);
                hit.igniteForSeconds(4.0F);
            }
            skillSecondaryCd = 220;
            return;
        }
        if (skillPrimaryCd <= 0 && this.distanceToSqr(target) <= 49.0) {
            // 神龙摆尾 · 镇殿：1.55x
            triggerAction("tail_sweep");
            PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 5.5, 22, ParticleTypes.SWEEP_ATTACK);
            for (LivingEntity hit : nearbyPlayers(level, this.position(), 5.5)) {
                hit.hurt(this.damageSources().mobAttack(this), atk * 1.55F);
                hit.knockback(1.2, this.getX() - hit.getX(), this.getZ() - hit.getZ());
            }
            skillPrimaryCd = 180;
        }
    }

    private List<LivingEntity> nearbyPlayers(ServerLevel level, Vec3 center, double radius) {
        return PenglaiMobSupport.getNearbySurvivalPlayers(level, center, radius);
    }

    private void dropZhenlongRewards(ServerLevel level) {
        PenglaiMobSupport.dropItemById(level, this.position(), "incomplete_zhenlong_herb", 2);
        PenglaiMobSupport.dropItemById(level, this.position(), "zhenlong_core", 1);
        PenglaiMobSupport.dropItemById(level, this.position(), "void_shard", 6 + level.random.nextInt(4));
        PenglaiMobSupport.dropItemById(level, this.position(), "spirit_stone", 24 + level.random.nextInt(9));
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        dropZhenlongRewards(level);
        PenglaiMobSupport.notifyPalaceTrialCleared(level);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("DragonForm", isDragonForm());
        tag.putBoolean("Transforming", isTransforming());
        tag.putInt("TransformTimer", transformTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("DragonForm")) {
            setDragonForm(true);
        }
        this.entityData.set(DATA_TRANSFORMING, tag.getBoolean("Transforming"));
        this.transformTimer = tag.getInt("TransformTimer");
    }
}
