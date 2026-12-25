package cn.star.penglai.rift;

import cn.star.penglai.Penglai;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public final class RiftMobPool {
    private static final double MAX_BASE_HEALTH_EXCLUSIVE = 50.0;
    private static final double MAX_EMPOWERED_HEALTH = 32.0;
    private static final double MAX_EMPOWERED_ATTACK = 7.5;
    private static final ResourceLocation HEALTH_MODIFIER_ID = Penglai.id("rift_empowered_health");
    private static final ResourceLocation ATTACK_MODIFIER_ID = Penglai.id("rift_empowered_attack");
    private static final ResourceLocation ARMOR_MODIFIER_ID = Penglai.id("rift_empowered_armor");
    private static final ResourceLocation SPEED_MODIFIER_ID = Penglai.id("rift_empowered_speed");
    private static final ResourceLocation KNOCKBACK_MODIFIER_ID = Penglai.id("rift_empowered_knockback");

    private static volatile PoolSnapshot cachedPool;

    private record PoolSnapshot(List<EntityType<?>> monsters, List<EntityType<?>> others) {
        boolean isEmpty() {
            return monsters.isEmpty() && others.isEmpty();
        }
    }

    private RiftMobPool() {
    }

    public static boolean spawnEmpoweredMob(ServerLevel level, BlockPos riftPos, RandomSource random, @Nullable Player target) {
        PoolSnapshot pool = getOrBuildPool();
        if (pool.isEmpty()) {
            return false;
        }

        BlockPos spawnPos = findSpawnPos(level, riftPos, random);
        if (spawnPos == null) {
            return false;
        }

        for (int attempt = 0; attempt < 6; attempt++) {
            EntityType<?> type = pickType(pool, random);
            Entity created = type.create(level);
            if (!(created instanceof Mob mob)) {
                continue;
            }

            mob.moveTo(
                    spawnPos.getX() + 0.5,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5,
                    random.nextFloat() * 360.0F,
                    0.0F
            );
            if (!level.noCollision(mob)) {
                continue;
            }

            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.SPAWNER, null);
            empower(mob);
            if (target != null && !target.isCreative() && !target.isSpectator()) {
                mob.setTarget(target);
            }

            if (level.addFreshEntity(mob)) {
                level.sendParticles(
                        ParticleTypes.PORTAL,
                        spawnPos.getX() + 0.5,
                        spawnPos.getY() + 0.8,
                        spawnPos.getZ() + 0.5,
                        24,
                        0.4,
                        0.6,
                        0.4,
                        0.15
                );
                level.playSound(
                        null,
                        riftPos,
                        SoundEvents.ENDERMAN_TELEPORT,
                        SoundSource.HOSTILE,
                        0.85F,
                        0.72F + random.nextFloat() * 0.25F
                );
                return true;
            }
        }
        return false;
    }

    private static void empower(Mob mob) {
        AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && !health.hasModifier(HEALTH_MODIFIER_ID)) {
            double base = health.getBaseValue();
            double target = Math.max(1.0, Math.min(MAX_EMPOWERED_HEALTH, base * 1.6));
            health.addPermanentModifier(new AttributeModifier(
                    HEALTH_MODIFIER_ID,
                    target - base,
                    AttributeModifier.Operation.ADD_VALUE
            ));
            mob.setHealth(mob.getMaxHealth());
        }

        AttributeInstance attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null && !attack.hasModifier(ATTACK_MODIFIER_ID)) {
            double base = attack.getBaseValue();
            double target = Math.max(0.5, Math.min(MAX_EMPOWERED_ATTACK, base * 1.4));
            attack.addPermanentModifier(new AttributeModifier(
                    ATTACK_MODIFIER_ID,
                    target - base,
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }

        AttributeInstance armor = mob.getAttribute(Attributes.ARMOR);
        if (armor != null && !armor.hasModifier(ARMOR_MODIFIER_ID)) {
            armor.addPermanentModifier(new AttributeModifier(
                    ARMOR_MODIFIER_ID,
                    2.0,
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }

        AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && !speed.hasModifier(SPEED_MODIFIER_ID)) {
            speed.addPermanentModifier(new AttributeModifier(
                    SPEED_MODIFIER_ID,
                    0.05,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            ));
        }

        AttributeInstance knockback = mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (knockback != null && !knockback.hasModifier(KNOCKBACK_MODIFIER_ID)) {
            knockback.addPermanentModifier(new AttributeModifier(
                    KNOCKBACK_MODIFIER_ID,
                    0.10,
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }

        mob.getPersistentData().putBoolean(PenglaiRiftEvents.RIFT_MOB_TAG, true);
    }

    @Nullable
    private static BlockPos findSpawnPos(ServerLevel level, BlockPos center, RandomSource random) {
        for (int i = 0; i < 12; i++) {
            int dx = random.nextInt(9) - 4;
            int dz = random.nextInt(9) - 4;
            if (dx == 0 && dz == 0) {
                continue;
            }
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos candidate = center.offset(dx, dy, dz);
                if (!level.isEmptyBlock(candidate) || !level.isEmptyBlock(candidate.above())) {
                    continue;
                }
                BlockPos below = candidate.below();
                if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                        && level.getFluidState(candidate).isEmpty()) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static EntityType<?> pickType(PoolSnapshot pool, RandomSource random) {
        if (!pool.monsters().isEmpty() && (pool.others().isEmpty() || random.nextFloat() < 0.82F)) {
            return pool.monsters().get(random.nextInt(pool.monsters().size()));
        }
        return pool.others().get(random.nextInt(pool.others().size()));
    }

    private static PoolSnapshot getOrBuildPool() {
        PoolSnapshot snapshot = cachedPool;
        if (snapshot != null) {
            return snapshot;
        }
        synchronized (RiftMobPool.class) {
            if (cachedPool != null) {
                return cachedPool;
            }
            List<EntityType<?>> monsters = new ArrayList<>();
            List<EntityType<?>> others = new ArrayList<>();
            for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                if (!isEligible(type)) {
                    continue;
                }
                if (type.getCategory() == MobCategory.MONSTER) {
                    monsters.add(type);
                } else {
                    others.add(type);
                }
            }
            cachedPool = new PoolSnapshot(List.copyOf(monsters), List.copyOf(others));
            return cachedPool;
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean isEligible(EntityType<?> type) {
        if (!type.canSummon() || type == EntityType.PLAYER || type.is(Tags.EntityTypes.BOSSES)) {
            return false;
        }
        MobCategory category = type.getCategory();
        if (category != MobCategory.MONSTER && category != MobCategory.CREATURE) {
            return false;
        }
        if (!DefaultAttributes.hasSupplier(type)) {
            return false;
        }
        AttributeSupplier supplier = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type);
        if (!supplier.hasAttribute(Attributes.MAX_HEALTH)) {
            return false;
        }
        double baseHealth = supplier.getBaseValue(Attributes.MAX_HEALTH);
        return baseHealth > 0.0 && baseHealth < MAX_BASE_HEALTH_EXCLUSIVE;
    }
}
