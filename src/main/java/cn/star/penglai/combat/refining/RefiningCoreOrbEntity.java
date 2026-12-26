package cn.star.penglai.combat.refining;

import cn.star.penglai.alchemy.AlchemyBuffData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Collections;
import java.util.UUID;

public final class RefiningCoreOrbEntity extends LivingEntity implements GeoEntity {
    private static final RawAnimation ANIM_IDLE =
            RawAnimation.begin().thenLoop("animation.refining_core_orb.idle");
    private static final RawAnimation ANIM_HIT =
            RawAnimation.begin().thenPlay("animation.refining_core_orb.hit");
    private static final RawAnimation ANIM_BREAK =
            RawAnimation.begin().thenPlayAndHold("animation.refining_core_orb.break");

    private static final EntityDataAccessor<Integer> DATA_STYLE =
            SynchedEntityData.defineId(RefiningCoreOrbEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_INDEX =
            SynchedEntityData.defineId(RefiningCoreOrbEntity.class, EntityDataSerializers.INT);

    private UUID ownerPlayerId;
    private Vec3 orbitCenter = Vec3.ZERO;
    private float baseAngle = 0.0F;
    private int lifeTicks = 0;
    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);

    public RefiningCoreOrbEntity(EntityType<? extends RefiningCoreOrbEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 45.0)
                .add(Attributes.ARMOR, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STYLE, 0);
        builder.define(DATA_INDEX, 0);
    }

    public void configure(UUID ownerPlayerId, Vec3 orbitCenter, int index, float hp, RefiningState.Style style) {
        this.ownerPlayerId = ownerPlayerId;
        this.orbitCenter = orbitCenter;
        this.baseAngle = index * (Mth.TWO_PI / 3.0F);
        this.entityData.set(DATA_INDEX, index);
        this.entityData.set(DATA_STYLE, style.id());
        var maxHpAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHpAttr != null) {
            maxHpAttr.setBaseValue(hp);
        }
        this.setHealth(hp);
        updateOrbitPos(0.0F);
    }

    public RefiningState.Style getStyle() {
        return RefiningState.Style.byId(this.entityData.get(DATA_STYLE));
    }

    public int getOrbitIndex() {
        return this.entityData.get(DATA_INDEX);
    }

    public UUID getOwnerPlayerId() {
        return ownerPlayerId;
    }

    private void updateOrbitPos(float time) {
        float angle = baseAngle + time * 0.085F;
        double orbitR = Math.max(2.35, RefiningState.ORB_ORBIT_RADIUS);
        double x = orbitCenter.x + Math.cos(angle) * orbitR;
        double z = orbitCenter.z + Math.sin(angle) * orbitR;
        double y = orbitCenter.y + 1.55 + Math.sin(time * 0.14F + baseAngle) * 0.25;
        this.setPos(x, y, z);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            lifeTicks++;
            boolean qaDummy = this.getTags().contains("penglai_qa_dummy");
            if (qaDummy) {
                if (orbitCenter.lengthSqr() < 1.0E-4) {
                    orbitCenter = this.position();
                    baseAngle = getOrbitIndex() * (Mth.TWO_PI / 3.0F);
                }
                updateOrbitPos(lifeTicks);
            } else if (ownerPlayerId != null && RefiningManager.isPlayerInActivePrison(ownerPlayerId)) {
                updateOrbitPos(lifeTicks);
            } else {
                discard();
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || !this.isAlive()) {
            return false;
        }
        if (source.getEntity() instanceof cn.star.penglai.entity.PenglaiBossEntity
                || source.getEntity() instanceof cn.star.penglai.entity.immortal.ImmortalHerbMobEntity) {
            return false;
        }
        float effectiveAmount = amount;
        if (source.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
            effectiveAmount *= (float) cn.star.penglai.equipment.AccessoryLookup.getRefiningCoreDamageMultiplier(player);
            if (player instanceof ServerPlayer sp) {
                effectiveAmount *= AlchemyBuffData.getShieldOrCoreDamageMultiplier(sp);
            }
        }
        // 炼炉灵核无视护甲与击退，任何攻击均可 100% 稳定削减
        float remaining = this.getHealth() - effectiveAmount;
        this.hurtTime = 6;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 0.9F, 1.3F);
        if (remaining <= 0.0F) {
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.35, this.getZ(),
                        14, 0.25, 0.25, 0.25, 0.08);
            }
            this.discard();
            if (ownerPlayerId != null) {
                RefiningManager.onCoreOrbDestroyed(ownerPlayerId, this.getUUID());
            }
        } else {
            this.setHealth(remaining);
        }
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return Collections.emptyList();
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OwnerPlayer")) {
            ownerPlayerId = tag.getUUID("OwnerPlayer");
        }
        orbitCenter = new Vec3(tag.getDouble("CX"), tag.getDouble("CY"), tag.getDouble("CZ"));
        baseAngle = tag.getFloat("Angle");
        this.entityData.set(DATA_STYLE, tag.getInt("Style"));
        this.entityData.set(DATA_INDEX, tag.getInt("Idx"));
        lifeTicks = tag.getInt("Life");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerPlayerId != null) {
            tag.putUUID("OwnerPlayer", ownerPlayerId);
        }
        tag.putDouble("CX", orbitCenter.x);
        tag.putDouble("CY", orbitCenter.y);
        tag.putDouble("CZ", orbitCenter.z);
        tag.putFloat("Angle", baseAngle);
        tag.putInt("Style", this.entityData.get(DATA_STYLE));
        tag.putInt("Idx", this.entityData.get(DATA_INDEX));
        tag.putInt("Life", lifeTicks);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "orb_main", 1, state -> {
            if (getHealth() <= 0.0F || isRemoved()) {
                return state.setAndContinue(ANIM_BREAK);
            }
            if (this.hurtTime > 0) {
                return state.setAndContinue(ANIM_HIT);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }
}
