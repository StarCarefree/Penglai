package cn.star.penglai.entity.immortal;

import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.entity.PenglaiBossEntity;
import cn.star.penglai.entity.PenglaiMobSupport;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

public final class ShenhuangBossEntity extends PenglaiBossEntity {
    private static final RawAnimation FLAME_SLASH_ANIM = RawAnimation.begin().thenPlay("animation.shenhuang_xianyao.flame_slash");
    private static final RawAnimation CAST_RAIN_ANIM = RawAnimation.begin().thenPlay("animation.shenhuang_xianyao.cast_rain");
    private static final RawAnimation DIVE_RING_ANIM = RawAnimation.begin().thenPlay("animation.shenhuang_xianyao.dive_ring");
    private static final RawAnimation CAST_REFINE_ANIM = RawAnimation.begin().thenPlay("animation.shenhuang_xianyao.cast_refine");

    private boolean nirvanaUsed = false;
    private int nirvanaWindup = 0;
    private int arcCd = 80;
    private int wingWaveCd = 160;
    private int diveCd = 260;

    public ShenhuangBossEntity(EntityType<? extends ShenhuangBossEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
        this.xpReward = 260;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 310.0)
                .add(Attributes.ARMOR, 15.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 19.5)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    public String modelKey() {
        return "shenhuang_xianyao";
    }

    @Override
    protected void registerActionAnimations(AnimationController<PenglaiBossEntity> controller) {
        controller.triggerableAnim("flame_slash", FLAME_SLASH_ANIM)
                .triggerableAnim("cast_rain", CAST_RAIN_ANIM)
                .triggerableAnim("dive_ring", DIVE_RING_ANIM)
                .triggerableAnim("cast_refine", CAST_REFINE_ANIM);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide && nirvanaWindup <= 0) {
            triggerAction("flame_slash");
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
    public boolean hurt(DamageSource source, float amount) {
        if (nirvanaWindup > 0 && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void actuallyHurt(DamageSource damageSource, float damageAmount) {
        super.actuallyHurt(damageSource, damageAmount);
        if (!nirvanaUsed
                && !damageSource.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                && this.getHealth() < this.getMaxHealth() * 0.15F) {
            nirvanaUsed = true;
            nirvanaWindup = 20;
            this.setHealth(Math.max(1.0F, this.getMaxHealth() * 0.15F));
            triggerAction("cast_rain");
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.3F, 0.85F);
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!nirvanaUsed && !damageSource.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            nirvanaUsed = true;
            nirvanaWindup = 20;
            this.dead = false;
            this.setHealth(Math.max(1.0F, this.getMaxHealth() * 0.15F));
            triggerAction("cast_rain");
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.3F, 0.85F);
            return;
        }
        super.die(damageSource);
    }

    @Override
    protected void customServerAiStep() {
        if (nirvanaWindup > 0 && this.level() instanceof ServerLevel level) {
            nirvanaWindup--;
            this.getNavigation().stop();
            PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 7.0, 28, ParticleTypes.FLAME);
            if (nirvanaWindup == 0) {
                float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                this.heal(this.getMaxHealth() * 0.20F);
                PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.LAVA, 28, 3.0);
                level.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2F, 0.9F);
                for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, this.position(), 7.0)) {
                    PenglaiMobSupport.applyHalfArmorMagicDamage(hit, this.damageSources().magic(), atk * 1.50F);
                    hit.igniteForSeconds(5.0F);
                }
            }
            syncBossBarVisibility();
            return;
        }
        super.customServerAiStep();
    }

    @Override
    protected void tickBossCombat(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level) || nirvanaWindup > 0) {
            return;
        }
        float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);

        if (arcCd > 0) arcCd--;
        if (wingWaveCd > 0) wingWaveCd--;
        if (diveCd > 0) diveCd--;

        if (diveCd <= 0) {
            triggerAction("dive_ring");
            PenglaiMobSupport.spawnTelegraphRing(level, target.position(), 5.0, 22, ParticleTypes.FLAME);
            this.teleportTo(target.getX(), target.getY() + 0.5, target.getZ());
            for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, this.position(), 5.2)) {
                hit.hurt(this.damageSources().mobAttack(this), atk * 1.25F);
                hit.igniteForSeconds(4.0F);
            }
            diveCd = 300;
            return;
        }

        if (wingWaveCd <= 0 && this.distanceToSqr(target) <= 64.0) {
            // 凰炎燎原翼：1.30x
            triggerAction("cast_rain");
            PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.FLAME, 28, 2.8);
            for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, this.position(), 6.0)) {
                hit.hurt(this.damageSources().mobAttack(this), atk * 1.30F);
                hit.igniteForSeconds(5.0F);
            }
            wingWaveCd = 160;
            return;
        }

        if (arcCd <= 0 && this.distanceToSqr(target) <= 196.0) {
            triggerAction("flame_slash");
            PenglaiMobSupport.spawnTelegraphLine(level, this.position().add(0, 1.2, 0), target.position().add(0, 1.0, 0), 12, ParticleTypes.FLAME);
            target.hurt(this.damageSources().mobAttack(this), atk * 0.90F);
            target.igniteForSeconds(3.0F);
            arcCd = 110;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        PenglaiMobSupport.dropItemById(level, this.position(), "incomplete_shenhuang_herb", 1 + level.random.nextInt(2));
        PenglaiMobSupport.dropItemById(level, this.position(), "spirit_stone", 16 + level.random.nextInt(9));
        PenglaiMobSupport.dropItemByIdChance(level, this.position(), "huangyan_sword_embryo", 1, 1, 0.50F);
        PenglaiMobSupport.dropItemByIdChance(level, this.position(), "immortal_shenhuang_herb", 1, 1, 0.25F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("NirvanaUsed", nirvanaUsed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        nirvanaUsed = tag.getBoolean("NirvanaUsed");
    }
}
