package cn.star.penglai.entity.saint;

import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.entity.PenglaiBossEntity;
import cn.star.penglai.entity.PenglaiEntities;
import cn.star.penglai.entity.PenglaiEntityEvents;
import cn.star.penglai.entity.PenglaiMobSupport;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ShenliuBossEntity extends PenglaiBossEntity {
    private static final RawAnimation WHIP_CURTAIN_ANIM = RawAnimation.begin().thenPlay("animation.shenliu_shengyao.whip_curtain");
    private static final RawAnimation CAST_STAR_SILK_ANIM = RawAnimation.begin().thenPlay("animation.shenliu_shengyao.cast_star_silk");
    private static final RawAnimation SPEAR_THRUST_ANIM = RawAnimation.begin().thenPlay("animation.shenliu_shengyao.spear_thrust");
    private static final RawAnimation CAST_DOMAIN_ANIM = RawAnimation.begin().thenPlay("animation.shenliu_shengyao.cast_domain");
    private static final RawAnimation CAST_REFINE_ANIM = RawAnimation.begin().thenPlay("animation.shenliu_shengyao.cast_refine");

    private final Map<UUID, int[]> provokeHits = new ConcurrentHashMap<>();
    private final List<UUID> activeHeartIds = new ArrayList<>();
    private boolean enraged = false;
    private int domainTicks = 0;
    private int vulnerableTicks = 0;
    private int curtainCd = 80;
    private int silkRainCd = 160;
    private int domainCd = 280;
    private int halberdCd = 220;

    public ShenliuBossEntity(EntityType<? extends ShenliuBossEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
        this.xpReward = 2000;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1150.0)
                .add(Attributes.ARMOR, 22.0)
                .add(Attributes.ARMOR_TOUGHNESS, 16.0)
                .add(Attributes.ATTACK_DAMAGE, 31.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.00)
                .add(Attributes.FOLLOW_RANGE, 56.0);
    }

    @Override
    protected boolean isNaturallyHostile() {
        return false;
    }

    @Override
    protected boolean shouldShowBossBar() {
        return enraged;
    }

    @Override
    public String modelKey() {
        return "shenliu_shengyao";
    }

    @Override
    protected String moveAnimationKey() {
        return "walk_graceful";
    }

    @Override
    protected void registerActionAnimations(AnimationController<PenglaiBossEntity> controller) {
        controller.triggerableAnim("whip_curtain", WHIP_CURTAIN_ANIM)
                .triggerableAnim("cast_star_silk", CAST_STAR_SILK_ANIM)
                .triggerableAnim("spear_thrust", SPEAR_THRUST_ANIM)
                .triggerableAnim("cast_domain", CAST_DOMAIN_ANIM)
                .triggerableAnim("cast_refine", CAST_REFINE_ANIM);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            triggerAction("whip_curtain");
        }
        return hit;
    }

    @Override
    public RefiningState.Tier refiningTier() {
        return RefiningState.Tier.SAINT;
    }

    @Override
    public RefiningState.Style refiningStyle() {
        return RefiningState.Style.WILLOW_COCOON;
    }

    @Override
    public int equivalentCultivationStage() {
        return 24;
    }

    @Override
    public boolean canUseLiveRefining() {
        return enraged && vulnerableTicks <= 0;
    }

    public boolean canBeSubjugatedByXushen() {
        return this.isAlive() && this.getHealth() <= this.getMaxHealth() * 0.20F;
    }

    public boolean subjugateByXushen(ServerPlayer player) {
        if (!canBeSubjugatedByXushen() || !(this.level() instanceof ServerLevel level)) {
            return false;
        }
        PenglaiMobSupport.bindSaintToPlayer(player, "shenliu");
        PenglaiEntityEvents.markBossDefeated(this);
        cleanupHearts(level);
        dropShenliuRewards(level);
        PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.HAPPY_VILLAGER, 45, 2.5);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.05F);
        player.displayClientMessage(Component.translatable("message.penglai.xushen.bound_shenliu"), false);
        this.discard();
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!enraged) {
            if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                return super.hurt(source, amount);
            }
            if (!(source.getEntity() instanceof ServerPlayer attacker)) {
                return false;
            }
            if (amount >= 38.0F) {
                enterEnraged(attacker);
            } else {
                int[] record = provokeHits.computeIfAbsent(attacker.getUUID(), id -> new int[]{0, 0});
                int now = this.tickCount;
                if (now - record[1] > 160) {
                    record[0] = 0;
                }
                record[0]++;
                record[1] = now;
                if (record[0] >= 2) {
                    enterEnraged(attacker);
                } else {
                    attacker.displayClientMessage(Component.translatable("message.penglai.shenliu.warning"), true);
                    return false;
                }
            }
        }
        float adjusted = vulnerableTicks > 0 ? amount * 1.35F : amount;
        return super.hurt(source, adjusted);
    }

    public boolean isEnraged() {
        return enraged;
    }

    private void enterEnraged(ServerPlayer attacker) {
        this.enraged = true;
        this.setAggressive(true);
        this.setTarget(attacker);
        syncBossBarVisibility();
        if (this.level() instanceof ServerLevel level) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.2F, 0.72F);
        }
        attacker.displayClientMessage(Component.translatable("message.penglai.shenliu.enraged"), true);
    }

    public void onWillowHeartDestroyed(UUID heartId) {
        activeHeartIds.remove(heartId);
        if (domainTicks > 0 && activeHeartIds.isEmpty()) {
            domainTicks = 0;
            vulnerableTicks = 100;
            if (this.level() instanceof ServerLevel level) {
                PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.END_ROD, 30, 3.0);
                level.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.ANVIL_BREAK, SoundSource.HOSTILE, 1.2F, 0.9F);
                PenglaiMobSupport.sendMessageNearby(level, this.position(), 22.0,
                        Component.translatable("message.penglai.shenliu.domain_broken"), true);
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        if (!enraged) {
            // 中立状态平和游走，绝不主动锁敌
            this.setTarget(null);
            if (this.isAggressive()) {
                this.setAggressive(false);
            }
            syncBossBarVisibility();
            if (this.tickCount % 40 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(this.getMaxHealth() * 0.02F);
            }
            return;
        }
        // 原版 MeleeAttackGoal.stop() 会在目标短暂丢失时重置 aggressive，此处维持激怒态同步
        if (!this.isAggressive()) {
            this.setAggressive(true);
        }
        if (vulnerableTicks > 0) {
            vulnerableTicks--;
            this.getNavigation().stop();
            syncBossBarVisibility();
            return;
        }
        // 温和自愈：每秒 6 HP
        if (this.tickCount % 20 == 0 && this.isAlive() && this.getHealth() < this.getMaxHealth()) {
            this.heal(6.0F);
        }
        super.customServerAiStep();
    }

    @Override
    protected void tickBossCombat(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);

        if (domainTicks > 0) {
            domainTicks--;
            if (domainTicks % 20 == 0) {
                PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 10.0, 28, ParticleTypes.HAPPY_VILLAGER);
                for (LivingEntity hit : nearbyPlayers(level, this.position(), 10.0)) {
                    hit.hurt(this.damageSources().magic(), atk * 0.50F);
                    this.heal(12.0F);
                }
            }
            if (domainTicks == 0) {
                cleanupHearts(level);
            }
        }

        if (curtainCd > 0) curtainCd--;
        if (silkRainCd > 0) silkRainCd--;
        if (domainCd > 0) domainCd--;
        if (halberdCd > 0) halberdCd--;

        if (domainCd <= 0 && domainTicks <= 0) {
            // 枯荣轮转：召唤 3 枚青玉柳心击碎破防
            triggerAction("cast_domain");
            spawnWillowHearts(level);
            domainTicks = 240;
            domainCd = 440;
            return;
        }
        if (halberdCd <= 0) {
            // 绝命枝戟：1.90x 贯刺
            triggerAction("spear_thrust");
            Vec3 dir = target.position().subtract(this.position()).normalize();
            PenglaiMobSupport.spawnTelegraphLine(level, this.position().add(0, 1.2, 0), this.position().add(dir.scale(16.0)), 22, ParticleTypes.HAPPY_VILLAGER);
            for (LivingEntity hit : nearbyPlayers(level, target.position(), 4.5)) {
                hit.hurt(this.damageSources().mobAttack(this), atk * 1.90F);
            }
            halberdCd = 360;
            return;
        }
        if (silkRainCd <= 0) {
            // 星落青丝：1.30x 半穿甲
            triggerAction("cast_star_silk");
            PenglaiMobSupport.spawnBurst(level, target.position(), ParticleTypes.END_ROD, 24, 3.0);
            for (LivingEntity hit : nearbyPlayers(level, target.position(), 6.0)) {
                PenglaiMobSupport.applyHalfArmorMagicDamage(hit, this.damageSources().magic(), atk * 1.30F);
            }
            silkRainCd = 260;
            return;
        }
        if (curtainCd <= 0 && this.distanceToSqr(target) <= 100.0) {
            // 碧玉柳幕：横扫
            triggerAction("whip_curtain");
            PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 7.0, 24, ParticleTypes.HAPPY_VILLAGER);
            for (LivingEntity hit : nearbyPlayers(level, this.position(), 7.0)) {
                hit.hurt(this.damageSources().mobAttack(this), atk * 1.15F);
            }
            curtainCd = 140;
        }
    }

    private void spawnWillowHearts(ServerLevel level) {
        cleanupHearts(level);
        for (int i = 0; i < 3; i++) {
            double angle = i * (Math.PI * 2.0 / 3.0);
            double x = this.getX() + Math.cos(angle) * 6.5;
            double z = this.getZ() + Math.sin(angle) * 6.5;
            WillowHeartEntity heart = PenglaiEntities.WILLOW_HEART.get().create(level);
            if (heart != null) {
                heart.setPos(x, this.getY() + 1.2, z);
                heart.setOwnerBoss(this.getUUID(), 80.0F);
                level.addFreshEntity(heart);
                activeHeartIds.add(heart.getUUID());
            }
        }
        PenglaiMobSupport.sendMessageNearby(level, this.position(), 24.0,
                Component.translatable("message.penglai.shenliu.hearts_spawned"), true);
    }

    private void cleanupHearts(ServerLevel level) {
        for (UUID id : activeHeartIds) {
            Entity e = level.getEntity(id);
            if (e != null) {
                e.discard();
            }
        }
        activeHeartIds.clear();
    }

    private List<LivingEntity> nearbyPlayers(ServerLevel level, Vec3 center, double radius) {
        return PenglaiMobSupport.getNearbySurvivalPlayers(level, center, radius);
    }

    private void dropShenliuRewards(ServerLevel level) {
        PenglaiMobSupport.dropItemById(level, this.position(), "incomplete_shenliu_herb", 2);
        PenglaiMobSupport.dropItemById(level, this.position(), "shenliu_core", 1);
        PenglaiMobSupport.dropItemById(level, this.position(), "void_shard", 8 + level.random.nextInt(5));
        PenglaiMobSupport.dropItemById(level, this.position(), "spirit_stone", 32 + level.random.nextInt(9));
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        cleanupHearts(level);
        dropShenliuRewards(level);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Enraged", enraged);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        enraged = tag.getBoolean("Enraged");
        if (enraged) {
            this.setAggressive(true);
        }
    }
}
