package cn.star.penglai.entity.saint;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

import java.util.Collections;
import java.util.UUID;

public final class WillowHeartEntity extends LivingEntity {
    private UUID ownerBossId;
    private int lifeTicks = 0;

    public WillowHeartEntity(EntityType<? extends WillowHeartEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.ARMOR, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    public void setOwnerBoss(UUID ownerBossId, float maxHp) {
        this.ownerBossId = ownerBossId;
        var attr = this.getAttribute(Attributes.MAX_HEALTH);
        if (attr != null) {
            attr.setBaseValue(maxHp);
        }
        this.setHealth(maxHp);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            lifeTicks++;
            if (lifeTicks > 260) {
                discard();
            } else if (this.tickCount % 12 == 0 && this.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 0.6, this.getZ(),
                        2, 0.2, 0.25, 0.2, 0.01);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || !this.isAlive()
                || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) {
            return false;
        }
        float next = this.getHealth() - amount;
        this.hurtTime = 6;
        if (next <= 0.0F) {
            if (this.level() instanceof ServerLevel level) {
                level.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.9F, 1.25F);
                level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.5, this.getZ(),
                        16, 0.35, 0.35, 0.35, 0.08);
                if (ownerBossId != null) {
                    Entity owner = level.getEntity(ownerBossId);
                    if (owner instanceof ShenliuBossEntity shenliu) {
                        shenliu.onWillowHeartDestroyed(this.getUUID());
                    } else if (owner instanceof PutiBossEntity puti) {
                        puti.onLotusPearlDestroyed(this.getUUID());
                    }
                }
            }
            this.discard();
        } else {
            this.setHealth(next);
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
        if (tag.hasUUID("OwnerBoss")) {
            ownerBossId = tag.getUUID("OwnerBoss");
        }
        lifeTicks = tag.getInt("Life");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerBossId != null) {
            tag.putUUID("OwnerBoss", ownerBossId);
        }
        tag.putInt("Life", lifeTicks);
    }
}
