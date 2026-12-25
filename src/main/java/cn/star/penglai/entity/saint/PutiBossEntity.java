package cn.star.penglai.entity.saint;

import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.entity.PenglaiBossEntity;
import cn.star.penglai.entity.PenglaiEntities;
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
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class PutiBossEntity extends PenglaiBossEntity {
    private static final RawAnimation ATTACK_PALM_ANIM = RawAnimation.begin().thenPlay("animation.puti_shengyao.attack_palm");
    private static final RawAnimation CAST_WHEEL_ANIM = RawAnimation.begin().thenPlay("animation.puti_shengyao.cast_wheel");
    private static final RawAnimation CAST_DOMAIN_ANIM = RawAnimation.begin().thenPlay("animation.puti_shengyao.cast_domain");
    private static final RawAnimation CAST_REFINE_ANIM = RawAnimation.begin().thenPlay("animation.puti_shengyao.cast_refine");

    private float shieldHp = 0.0F;
    private int shieldTicks = 0;
    private int domainTicks = 0;
    private int leafCd = 100;
    private int shieldCd = 240;
    private int domainCd = 320;
    private final List<UUID> activePearlIds = new ArrayList<>();

    public PutiBossEntity(EntityType<? extends PutiBossEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
        this.xpReward = 450;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 420.0)
                .add(Attributes.ARMOR, 17.0)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.31)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    public String modelKey() {
        return "puti_shengyao";
    }

    @Override
    protected void registerActionAnimations(AnimationController<PenglaiBossEntity> controller) {
        controller.triggerableAnim("attack_palm", ATTACK_PALM_ANIM)
                .triggerableAnim("cast_wheel", CAST_WHEEL_ANIM)
                .triggerableAnim("cast_domain", CAST_DOMAIN_ANIM)
                .triggerableAnim("cast_refine", CAST_REFINE_ANIM);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            triggerAction("attack_palm");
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
    public boolean hurt(DamageSource source, float amount) {
        if (shieldHp > 0.0F) {
            if (source.getEntity() instanceof LivingEntity attacker && source.isDirect()) {
                attacker.hurt(this.damageSources().magic(), 6.0F);
            }
            shieldHp -= amount;
            if (shieldHp <= 0.0F) {
                shieldHp = 0.0F;
                shieldTicks = 0;
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 5, false, true));
            }
            return true;
        }
        return super.hurt(source, amount);
    }

    public void onLotusPearlDestroyed(UUID pearlId) {
        activePearlIds.remove(pearlId);
        if (domainTicks > 0 && activePearlIds.isEmpty()) {
            domainTicks = 0;
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5, false, true));
            if (this.level() instanceof ServerLevel level) {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.0F, 1.2F);
            }
        }
    }

    @Override
    protected void tickBossCombat(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);

        if (shieldTicks > 0) {
            shieldTicks--;
            PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 2.2, 12, ParticleTypes.GLOW);
            if (shieldTicks == 0 && shieldHp > 0.0F) {
                // 盾存满则爆开金叶 AOE
                shieldHp = 0.0F;
                for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, this.position(), 6.0)) {
                    hit.hurt(this.damageSources().magic(), atk * 0.80F);
                }
            }
        }

        if (domainTicks > 0) {
            domainTicks--;
            if (domainTicks % 20 == 0) {
                PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 8.0, 26, ParticleTypes.HAPPY_VILLAGER);
                for (LivingEntity hit : PenglaiMobSupport.getNearbySurvivalPlayers(level, this.position(), 8.0)) {
                    PenglaiMobSupport.applyHalfArmorMagicDamage(hit, this.damageSources().magic(), atk * 0.45F);
                    hit.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 30, 1, false, true));
                    hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0, false, true));
                }
                this.heal(4.0F);
            }
            if (domainTicks == 0) {
                cleanupPearls(level);
            }
        }

        if (leafCd > 0) leafCd--;
        if (shieldCd > 0) shieldCd--;
        if (domainCd > 0) domainCd--;

        if (shieldCd <= 0) {
            triggerAction("cast_wheel");
            shieldHp = 60.0F;
            shieldTicks = 80;
            shieldCd = 320;
            return;
        }
        if (domainCd <= 0) {
            triggerAction("cast_domain");
            cleanupPearls(level);
            for (int i = 0; i < 2; i++) {
                WillowHeartEntity pearl = PenglaiEntities.WILLOW_HEART.get().create(level);
                if (pearl != null) {
                    pearl.setPos(this.getX() + (i == 0 ? 5.0 : -5.0), this.getY() + 1.2, this.getZ());
                    pearl.setOwnerBoss(this.getUUID(), 45.0F);
                    level.addFreshEntity(pearl);
                    activePearlIds.add(pearl.getUUID());
                }
            }
            domainTicks = 120;
            domainCd = 360;
            return;
        }
        if (leafCd <= 0) {
            triggerAction("attack_palm");
            PenglaiMobSupport.spawnTelegraphLine(level, this.position(), target.position(), 12, ParticleTypes.HAPPY_VILLAGER);
            target.hurt(this.damageSources().mobAttack(this), atk * 1.15F);
            leafCd = 140;
        }
    }

    private void cleanupPearls(ServerLevel level) {
        for (UUID id : activePearlIds) {
            Entity e = level.getEntity(id);
            if (e != null) {
                e.discard();
            }
        }
        activePearlIds.clear();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        cleanupPearls(level);
        PenglaiMobSupport.dropItemById(level, this.position(), "incomplete_puti_herb", 1);
        PenglaiMobSupport.dropItemById(level, this.position(), "saint_essence_puti", 1);
        PenglaiMobSupport.dropItemById(level, this.position(), "void_shard", 2 + level.random.nextInt(2));
        PenglaiMobSupport.dropItemById(level, this.position(), "spirit_stone", 8 + level.random.nextInt(5));
    }
}
