package cn.star.penglai.entity.immortal;

import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.entity.PenglaiBossEntity;
import cn.star.penglai.entity.PenglaiMobSupport;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

public final class QianheBossEntity extends PenglaiBossEntity {
    private static final RawAnimation FAN_SLASH_ANIM = RawAnimation.begin().thenPlay("animation.qianhe_xianyao.fan_slash");
    private static final RawAnimation CAST_FEATHERS_ANIM = RawAnimation.begin().thenPlay("animation.qianhe_xianyao.cast_feathers");
    private static final RawAnimation DASH_CRANE_ANIM = RawAnimation.begin().thenPlay("animation.qianhe_xianyao.dash_crane");
    private static final RawAnimation CAST_REFINE_ANIM = RawAnimation.begin().thenPlay("animation.qianhe_xianyao.cast_refine");

    private int featherCd = 60;
    private int dashCd = 140;
    private int stormCd = 240;
    private int stormRemaining = 0;
    private int stormTicker = 0;
    private Vec3 stormCenter = Vec3.ZERO;

    public QianheBossEntity(EntityType<? extends QianheBossEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.WHITE);
        this.xpReward = 260;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 290.0)
                .add(Attributes.ARMOR, 14.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 18.5)
                .add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.70)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    public String modelKey() {
        return "qianhe_xianyao";
    }

    @Override
    protected void registerActionAnimations(AnimationController<PenglaiBossEntity> controller) {
        controller.triggerableAnim("fan_slash", FAN_SLASH_ANIM)
                .triggerableAnim("cast_feathers", CAST_FEATHERS_ANIM)
                .triggerableAnim("dash_crane", DASH_CRANE_ANIM)
                .triggerableAnim("cast_refine", CAST_REFINE_ANIM);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            triggerAction("fan_slash");
        }
        return hit;
    }

    @Override
    public RefiningState.Tier refiningTier() {
        return RefiningState.Tier.SUPREME;
    }

    @Override
    public RefiningState.Style refiningStyle() {
        return RefiningState.Style.FURNACE;
    }

    @Override
    public int equivalentCultivationStage() {
        return 22;
    }

    @Override
    protected void tickBossCombat(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);

        if (stormRemaining > 0) {
            stormTicker--;
            if (stormTicker <= 0) {
                stormTicker = 12;
                stormRemaining--;
                PenglaiMobSupport.spawnTelegraphRing(level, stormCenter, 6.0, 24, ParticleTypes.CLOUD);
                for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, stormCenter, 6.0)) {
                    hit.hurt(this.damageSources().mobAttack(this), atk * 0.55F);
                }
            }
        }

        if (featherCd > 0) featherCd--;
        if (dashCd > 0) dashCd--;
        if (stormCd > 0) stormCd--;

        if (stormCd <= 0) {
            // 千羽风剑阵：0.55x × 4段
            triggerAction("cast_feathers");
            stormCenter = target.position();
            stormRemaining = 4;
            stormTicker = 10;
            stormCd = 280;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELYTRA_FLYING, SoundSource.HOSTILE, 1.0F, 1.3F);
            return;
        }

        if (dashCd <= 0 && this.distanceToSqr(target) <= 196.0) {
            // 鹤影掠空斩：1.35x
            triggerAction("dash_crane");
            Vec3 dir = target.position().subtract(this.position()).normalize();
            PenglaiMobSupport.spawnTelegraphLine(level, this.position(), this.position().add(dir.scale(10.0)), 14, ParticleTypes.END_ROD);
            this.setDeltaMovement(dir.x * 1.15, 0.25, dir.z * 1.15);
            target.hurt(this.damageSources().mobAttack(this), atk * 1.35F);
            target.knockback(0.9, -dir.x, -dir.z);
            dashCd = 140;
            return;
        }

        if (featherCd <= 0 && this.distanceToSqr(target) <= 256.0) {
            // 素羽连斩
            triggerAction("fan_slash");
            PenglaiMobSupport.spawnTelegraphLine(level, this.position().add(0, 1.2, 0), target.position().add(0, 1.0, 0), 12, ParticleTypes.SNOWFLAKE);
            target.hurt(this.damageSources().mobAttack(this), atk * 0.78F);
            featherCd = 100;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        PenglaiMobSupport.dropItemById(level, this.position(), "incomplete_qianhe_herb", 1 + level.random.nextInt(2));
        PenglaiMobSupport.dropItemById(level, this.position(), "spirit_stone", 16 + level.random.nextInt(9));
        PenglaiMobSupport.dropItemByIdChance(level, this.position(), "qianhe_fan_embryo", 1, 1, 0.50F);
        PenglaiMobSupport.dropItemByIdChance(level, this.position(), "immortal_qianhe_herb", 1, 1, 0.25F);
    }
}
