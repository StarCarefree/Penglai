package cn.star.penglai.entity.saint;

import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.entity.PenglaiBossEntity;
import cn.star.penglai.entity.PenglaiMobSupport;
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
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.List;

public final class WushangBossEntity extends PenglaiBossEntity {
    public static final int VULNERABLE_WINDOW_TICKS = 120;
    public static final float PHYSICAL_BREAK_THRESHOLD = 90.0F;
    private static final int PHYSICAL_WINDOW_TICKS = 160;
    private static final int MAX_SCATTER_STACKS = 5;

    private static final RawAnimation CAST_VINE_ANIM = RawAnimation.begin().thenPlay("animation.wushang_shengyao.cast_vine");
    private static final RawAnimation CAST_SCATTER_ANIM = RawAnimation.begin().thenPlay("animation.wushang_shengyao.cast_scatter");
    private static final RawAnimation DASH_SLASH_ANIM = RawAnimation.begin().thenPlay("animation.wushang_shengyao.dash_slash");
    private static final RawAnimation STAGGER_OPEN_ANIM = RawAnimation.begin().thenLoop("animation.wushang_shengyao.stagger_open");
    private static final RawAnimation CAST_REFINE_ANIM = RawAnimation.begin().thenPlay("animation.wushang_shengyao.cast_refine");

    private static final EntityDataAccessor<Boolean> DATA_WARD_BROKEN =
            SynchedEntityData.defineId(WushangBossEntity.class, EntityDataSerializers.BOOLEAN);

    private int vulnerableTicks = 0;
    private float recentPhysicalDamage = 0.0F;
    private int physicalWindowTimer = 0;
    private int scatterStacks = 0;
    private long lastReflectTick = -100L;
    private int bindCd = 100;
    private int slashCd = 180;
    private int scatterCd = 240;

    public WushangBossEntity(EntityType<? extends WushangBossEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
        this.xpReward = 750;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 520.0)
                .add(Attributes.ARMOR, 17.0)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 23.5)
                .add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.88)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_WARD_BROKEN, false);
    }

    public boolean isWardBroken() {
        return this.entityData.get(DATA_WARD_BROKEN);
    }

    @Override
    public String modelKey() {
        return "wushang_shengyao";
    }

    @Override
    protected PlayState handleMainAnimation(AnimationState<PenglaiBossEntity> state) {
        // stagger_open 为 loop=true，由同步态 DATA_WARD_BROKEN 驱动 6s 破防窗口
        if (isWardBroken()) {
            return state.setAndContinue(STAGGER_OPEN_ANIM);
        }
        return super.handleMainAnimation(state);
    }

    @Override
    protected void registerActionAnimations(AnimationController<PenglaiBossEntity> controller) {
        controller.triggerableAnim("cast_vine", CAST_VINE_ANIM)
                .triggerableAnim("cast_scatter", CAST_SCATTER_ANIM)
                .triggerableAnim("dash_slash", DASH_SLASH_ANIM)
                .triggerableAnim("cast_refine", CAST_REFINE_ANIM);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide && !isWardBroken()) {
            triggerAction("dash_slash");
        }
        return hit;
    }

    @Override
    public RefiningState.Tier refiningTier() {
        return RefiningState.Tier.SAINT;
    }

    @Override
    public RefiningState.Style refiningStyle() {
        return RefiningState.Style.LOTUS_BUD;
    }

    @Override
    public int equivalentCultivationStage() {
        return 23;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isWardBroken()) {
            // 寂法溃散破防窗口：全伤有效且 +20% 承伤
            return super.hurt(source, amount * 1.20F);
        }

        if (PenglaiMobSupport.isConceptSpellDamage(source)) {
            return super.hurt(source, amount);
        }

        boolean piercingWeapon = source.getEntity() instanceof LivingEntity attacker
                && cn.star.penglai.equipment.AccessoryLookup.isWushangPiercingWeapon(attacker.getMainHandItem());

        if (!piercingWeapon && PenglaiMobSupport.isRegularMagicDamage(source)) {
            // 【万法不侵·寂法体】常规法伤减免 90%，并触发可控反震
            float reduced = amount * 0.10F;
            scatterStacks = Math.min(MAX_SCATTER_STACKS, scatterStacks + 1);
            if (this.level() instanceof ServerLevel level) {
                PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.CHERRY_LEAVES, 10, 0.7);
                long now = level.getGameTime();
                if (now - lastReflectTick >= 20L && source.getEntity() instanceof LivingEntity attacker) {
                    lastReflectTick = now;
                    attacker.hurt(this.damageSources().magic(), 6.0F);
                    if (attacker instanceof ServerPlayer sp) {
                        sp.displayClientMessage(Component.translatable("message.penglai.wushang.ward_reflect"), true);
                    }
                }
            }
            return super.hurt(source, reduced);
        }

        boolean hit = super.hurt(source, amount);
        if (hit && (piercingWeapon || PenglaiMobSupport.isPhysicalWeaponDamage(source))) {
            recentPhysicalDamage += amount;
            physicalWindowTimer = PHYSICAL_WINDOW_TICKS;
            if (recentPhysicalDamage >= PHYSICAL_BREAK_THRESHOLD) {
                enterVulnerableWindow();
            }
        }
        return hit;
    }

    private void enterVulnerableWindow() {
        vulnerableTicks = VULNERABLE_WINDOW_TICKS;
        recentPhysicalDamage = 0.0F;
        physicalWindowTimer = 0;
        this.entityData.set(DATA_WARD_BROKEN, true);
        if (this.level() instanceof ServerLevel level) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.2F, 0.85F);
            PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.END_ROD, 28, 1.8);
            PenglaiMobSupport.sendMessageNearby(level, this.position(), 22.0,
                    Component.translatable("message.penglai.wushang.ward_broken"), true);
        }
    }

    @Override
    protected void customServerAiStep() {
        if (physicalWindowTimer > 0) {
            physicalWindowTimer--;
            if (physicalWindowTimer == 0) {
                recentPhysicalDamage = 0.0F;
            }
        }
        if (vulnerableTicks > 0) {
            vulnerableTicks--;
            if (vulnerableTicks == 0) {
                this.entityData.set(DATA_WARD_BROKEN, false);
            }
        }
        super.customServerAiStep();
    }

    @Override
    protected void tickBossCombat(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        float atk = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (bindCd > 0) bindCd--;
        if (slashCd > 0) slashCd--;
        if (scatterCd > 0) scatterCd--;

        if (scatterCd <= 0) {
            // 万法归寂·散华：吸收法术层数增幅，放完进入 6.0s 破防窗口
            triggerAction("cast_scatter");
            float mult = 1.40F + scatterStacks * 0.12F;
            scatterStacks = 0;
            PenglaiMobSupport.spawnTelegraphRing(level, this.position(), 7.0, 28, ParticleTypes.CHERRY_LEAVES);
            for (LivingEntity hit : nearbyPlayers(level, this.position(), 7.0)) {
                PenglaiMobSupport.applyHalfArmorMagicDamage(hit, this.damageSources().magic(), atk * mult);
            }
            scatterCd = 280;
            enterVulnerableWindow();
            return;
        }

        if (slashCd <= 0) {
            // 花叶永隔·残影斩：3 连瞬斩并小幅延长术法 CD，收势进入破防窗口
            triggerAction("dash_slash");
            Vec3 pos = target.position();
            PenglaiMobSupport.spawnBurst(level, this.position(), ParticleTypes.CHERRY_LEAVES, 16, 0.9);
            this.teleportTo(pos.x + (level.random.nextDouble() - 0.5) * 3.0, pos.y, pos.z + (level.random.nextDouble() - 0.5) * 3.0);
            target.hurt(this.damageSources().mobAttack(this), atk * 0.85F * 2.0F);
            if (target instanceof ServerPlayer sp) {
                CultivationData data = PenglaiAttachments.get(sp);
                boolean changed = false;
                for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
                    int cd = data.slotCooldownTicks(i);
                    if (cd > 0) {
                        data.setSlotCooldown(i, cd + 40, Math.max(data.slotMaxCooldownTicks(i), cd + 40));
                        changed = true;
                    }
                }
                if (changed) {
                    cn.star.penglai.cultivation.CultivationService.sync(sp, data);
                }
            }
            slashCd = 240;
            enterVulnerableWindow();
            return;
        }

        if (bindCd <= 0 && this.distanceToSqr(target) <= 196.0) {
            // 幽丝缚·曼珠
            triggerAction("cast_vine");
            PenglaiMobSupport.spawnTelegraphRing(level, target.position(), 2.2, 14, ParticleTypes.CHERRY_LEAVES);
            target.hurt(this.damageSources().mobAttack(this), atk * 1.10F);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 36, 4, false, true));
            bindCd = 200;
        }
    }

    private List<LivingEntity> nearbyPlayers(ServerLevel level, Vec3 center, double radius) {
        return PenglaiMobSupport.getNearbySurvivalPlayers(level, center, radius);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        PenglaiMobSupport.dropItemById(level, this.position(), "incomplete_wushang_herb", 1 + level.random.nextInt(2));
        PenglaiMobSupport.dropItemById(level, this.position(), "wushang_core", 1);
        PenglaiMobSupport.dropItemById(level, this.position(), "void_shard", 4 + level.random.nextInt(3));
        PenglaiMobSupport.dropItemById(level, this.position(), "spirit_stone", 16 + level.random.nextInt(9));
        PenglaiMobSupport.dropItemByIdChance(level, this.position(), "wushang_bian_blade", 1, 1, 0.40F);
        PenglaiMobSupport.notifyPoolUnsealed(level);
        PenglaiMobSupport.sendMessageNearby(level, this.position(), 48.0,
                Component.translatable("message.penglai.wushang.pool_unsealed"), false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ScatterStacks", scatterStacks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        scatterStacks = tag.getInt("ScatterStacks");
    }
}
