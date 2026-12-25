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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

public final class YutuBossEntity extends PenglaiBossEntity {
    private static final RawAnimation THROW_PESTLE_ANIM = RawAnimation.begin().thenPlay("animation.yutu_shengyao.throw_pestle");
    private static final RawAnimation CAST_FROST_ANIM = RawAnimation.begin().thenPlay("animation.yutu_shengyao.cast_frost");
    private static final RawAnimation CAST_REFINE_ANIM = RawAnimation.begin().thenPlay("animation.yutu_shengyao.cast_refine");

    private int moonSlashCd = 100;
    private int slamCd = 200;
    private int blinkCd = 160;

    public YutuBossEntity(EntityType<? extends YutuBossEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
        this.xpReward = 450;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 380.0)
                .add(Attributes.ARMOR, 15.0)
                .add(Attributes.ARMOR_TOUGHNESS, 10.0)
                .add(Attributes.ATTACK_DAMAGE, 20.5)
                .add(Attributes.MOVEMENT_SPEED, 0.38)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    public String modelKey() {
        return "yutu_shengyao";
    }

    @Override
    protected void registerActionAnimations(AnimationController<PenglaiBossEntity> controller) {
        controller.triggerableAnim("throw_pestle", THROW_PESTLE_ANIM)
                .triggerableAnim("cast_frost", CAST_FROST_ANIM)
                .triggerableAnim("cast_refine", CAST_REFINE_ANIM);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            triggerAction("throw_pestle");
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
        if (moonSlashCd > 0) moonSlashCd--;
        if (slamCd > 0) slamCd--;
        if (blinkCd > 0) blinkCd--;

        if (slamCd <= 0) {
            // 广寒捣药震：1.60x
            triggerAction("throw_pestle");
            Vec3 center = target.position();
            PenglaiMobSupport.spawnTelegraphRing(level, center, 4.5, 20, ParticleTypes.SNOWFLAKE);
            this.teleportTo(center.x, center.y + 0.5, center.z);
            for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, center, 4.5)) {
                hit.hurt(this.damageSources().mobAttack(this), atk * 1.60F);
                hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 16, 5, false, true));
            }
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.7F, 1.35F);
            slamCd = 260;
            return;
        }
        if (blinkCd <= 0) {
            // 太阴幻月步
            triggerAction("cast_frost");
            double angle = level.random.nextDouble() * Math.PI * 2.0;
            PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.END_ROD, 14, 0.6);
            this.teleportTo(target.getX() + Math.cos(angle) * 5.0, target.getY(), target.getZ() + Math.sin(angle) * 5.0);
            blinkCd = 180;
            return;
        }
        if (moonSlashCd <= 0) {
            // 太阴月轮斩：折返双段 1.25x + 0.90x
            triggerAction("cast_frost");
            PenglaiMobSupport.spawnTelegraphLine(level, this.position(), target.position(), 12, ParticleTypes.END_ROD);
            target.hurt(this.damageSources().mobAttack(this), atk * 1.25F);
            PenglaiMobSupport.applyHalfArmorMagicDamage(target, this.damageSources().indirectMagic(this, this), atk * 0.90F);
            moonSlashCd = 160;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        PenglaiMobSupport.dropItemById(level, this.position(), "incomplete_yutu_herb", 1);
        PenglaiMobSupport.dropItemById(level, this.position(), "saint_essence_yutu", 1);
        PenglaiMobSupport.dropItemById(level, this.position(), "void_shard", 2 + level.random.nextInt(2));
        PenglaiMobSupport.dropItemById(level, this.position(), "spirit_stone", 8 + level.random.nextInt(5));
    }
}
