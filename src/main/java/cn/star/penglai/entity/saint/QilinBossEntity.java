package cn.star.penglai.entity.saint;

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

public final class QilinBossEntity extends PenglaiBossEntity {
    private static final RawAnimation ATTACK_CLAW_ANIM = RawAnimation.begin().thenPlay("animation.qilin_shengyao.attack_claw");
    private static final RawAnimation CAST_RING_ANIM = RawAnimation.begin().thenPlay("animation.qilin_shengyao.cast_ring");
    private static final RawAnimation CAST_REFINE_ANIM = RawAnimation.begin().thenPlay("animation.qilin_shengyao.cast_refine");

    private int stompCd = 110;
    private int chargeCd = 220;
    private int flameRingCd = 260;

    public QilinBossEntity(EntityType<? extends QilinBossEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
        this.xpReward = 480;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 440.0)
                .add(Attributes.ARMOR, 18.0)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 22.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    public String modelKey() {
        return "qilin_shengyao";
    }

    @Override
    protected void registerActionAnimations(AnimationController<PenglaiBossEntity> controller) {
        controller.triggerableAnim("attack_claw", ATTACK_CLAW_ANIM)
                .triggerableAnim("cast_ring", CAST_RING_ANIM)
                .triggerableAnim("cast_refine", CAST_REFINE_ANIM);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            triggerAction("attack_claw");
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
        return 23;
    }

    @Override
    protected void tickBossCombat(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (stompCd > 0) stompCd--;
        if (chargeCd > 0) chargeCd--;
        if (flameRingCd > 0) flameRingCd--;

        if (chargeCd <= 0 && this.distanceToSqr(target) <= 196.0) {
            // 瑞兽破军冲：1.70x
            triggerAction("attack_claw");
            Vec3 dir = target.position().subtract(this.position()).normalize();
            PenglaiMobSupport.spawnTelegraphLine(level, this.position(), this.position().add(dir.scale(10.0)), 14, ParticleTypes.FLAME);
            this.setDeltaMovement(dir.x * 1.2, 0.2, dir.z * 1.2);
            target.hurt(this.damageSources().mobAttack(this), atk * 1.70F);
            target.knockback(1.2, -dir.x, -dir.z);
            chargeCd = 300;
            return;
        }
        if (stompCd <= 0) {
            // 紫电裂地踏：1.45x
            triggerAction("cast_ring");
            PenglaiMobSupport.spawnTelegraphLine(level, this.position(), target.position(), 16, ParticleTypes.ELECTRIC_SPARK);
            for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, target.position(), 4.0)) {
                PenglaiMobSupport.applyHalfArmorMagicDamage(hit, this.damageSources().magic(), atk * 1.45F);
            }
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.8F, 1.1F);
            stompCd = 180;
            return;
        }
        if (flameRingCd <= 0) {
            triggerAction("cast_ring");
            PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 6.0, 24, ParticleTypes.FLAME);
            for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, this.position(), 6.0)) {
                hit.hurt(this.damageSources().mobAttack(this), atk * 1.15F);
                hit.igniteForSeconds(4.0F);
            }
            flameRingCd = 260;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        PenglaiMobSupport.dropItemById(level, this.position(), "incomplete_qilin_herb", 1);
        PenglaiMobSupport.dropItemById(level, this.position(), "saint_essence_qilin", 1);
        PenglaiMobSupport.dropItemById(level, this.position(), "void_shard", 2 + level.random.nextInt(2));
        PenglaiMobSupport.dropItemById(level, this.position(), "spirit_stone", 8 + level.random.nextInt(5));
    }
}
