package cn.star.penglai.equipment;

import cn.star.penglai.Penglai;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class EquipmentCombatEvents {
    private static final Map<UUID, Long> PARRY_START_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> HUANGYAN_STACKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> ZHENLONG_STACKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> HIT_HEAL_COOLDOWN = new ConcurrentHashMap<>();
    private static final Map<EntityType<?>, Boolean> PENGLAI_CREATURE_CACHE = new ConcurrentHashMap<>();
    private static final Map<EntityType<?>, Boolean> REFINING_CORE_ORB_CACHE = new ConcurrentHashMap<>();

    private static final int PERFECT_PARRY_WINDOW_TICKS = 8;
    private static final int HIT_HEAL_ICD_TICKS = 12;

    private EquipmentCombatEvents() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(EquipmentCombatEvents::onItemAttributeModifier);
        forgeBus.addListener(EquipmentCombatEvents::onLivingIncomingDamage);
        forgeBus.addListener(EquipmentCombatEvents::onLivingDamagePost);
        forgeBus.addListener(EquipmentCombatEvents::onProjectileImpact);
        forgeBus.addListener(EquipmentCombatEvents::onPlayerTickPost);
        forgeBus.addListener(EquipmentCombatEvents::onLevelTickPost);
        forgeBus.addListener(EquipmentCombatEvents::onPlayerLogout);
        forgeBus.addListener(EquipmentCombatEvents::onServerStopping);
    }

    private static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        if (event.getItemStack().is(PenglaiEquipmentItems.LINGCAN_ROBE.get())) {
            event.addModifier(
                    Attributes.MOVEMENT_SPEED,
                    new AttributeModifier(Penglai.id("lingcan_robe_speed"), 0.08, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                    EquipmentSlotGroup.CHEST
            );
        }
    }

    public static void markShieldParryStart(Player player) {
        if (player != null && !player.level().isClientSide()) {
            PARRY_START_TICK.put(player.getUUID(), player.level().getGameTime());
        }
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();

        if (victim instanceof ServerPlayer player) {
            if (AccessoryLookup.hasAccessory(player, PenglaiEquipmentItems.QINGMING_IMMORTAL_BELL.get())) {
                event.setAmount(event.getAmount() * 0.88F);
            }

            if (player.isBlocking() && player.getUseItem().is(PenglaiEquipmentItems.XUANWU_ZHENYUE_SHIELD.get())) {
                Long start = PARRY_START_TICK.get(player.getUUID());
                long now = player.level().getGameTime();
                if (start != null && (now - start) <= PERFECT_PARRY_WINDOW_TICKS) {
                    float raw = event.getAmount();
                    event.setAmount(0.0F);
                    player.heal(player.getMaxHealth() * 0.10F);
                    if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker != player) {
                        attacker.hurt(player.damageSources().thorns(player), raw * 0.40F);
                    }
                    ServerLevel level = player.serverLevel();
                    level.sendParticles(ParticleTypes.WAX_OFF, player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.5, 0.5, 0.5, 0.05);
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7F, 1.55F);
                    PARRY_START_TICK.remove(player.getUUID());
                    return;
                }
            }
        }

        if (event.getSource().getEntity() instanceof ServerPlayer attacker) {
            ItemStack main = attacker.getMainHandItem();
            if (main.is(PenglaiEquipmentItems.QINGFENG_SPIRIT_SWORD.get()) && isPenglaiCreature(victim)) {
                event.setAmount(event.getAmount() * 1.15F);
            }
            if (main.is(PenglaiEquipmentItems.WUSHANG_BIAN_BLADE.get()) && isRefiningCoreOrb(victim)) {
                event.setAmount(event.getAmount() * 2.0F);
            }
            if (main.is(PenglaiEquipmentItems.LIUYUN_HALBERD.get())) {
                // 流云长戟轻度无视 15% 护甲
                float armor = victim.getArmorValue();
                if (armor > 0) {
                    float bonus = event.getAmount() * Math.min(0.15F, armor * 0.006F);
                    event.setAmount(event.getAmount() + bonus);
                }
            }
        }
    }

    private static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) {
            return;
        }
        if (event.getNewDamage() <= 0.0F) {
            return;
        }
        LivingEntity victim = event.getEntity();
        ServerLevel level = attacker.serverLevel();
        ItemStack main = attacker.getMainHandItem();
        UUID id = attacker.getUUID();
        long now = level.getGameTime();

        if (main.is(PenglaiEquipmentItems.QINGFENG_SPIRIT_SWORD.get())) {
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 0, false, false));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, victim.getX(), victim.getY() + victim.getBbHeight() * 0.5, victim.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
        }

        if (main.is(PenglaiEquipmentItems.HUANGYAN_SPIRIT_SWORD.get())) {
            int stacks = HUANGYAN_STACKS.merge(id, 1, Integer::sum);
            if (stacks >= 3) {
                HUANGYAN_STACKS.put(id, 0);
                AABB area = victim.getBoundingBox().inflate(3.5);
                float blastDmg = 6.0F * (float) AccessoryLookup.getArtDamageMultiplier(attacker, "fire");
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area, t -> t != attacker && !(t instanceof Player) && t.isAlive())) {
                    e.hurt(level.damageSources().inFire(), blastDmg);
                    e.igniteForSeconds(3.0F);
                }
                level.sendParticles(ParticleTypes.FLAME, victim.getX(), victim.getY() + 0.8, victim.getZ(), 16, 0.8, 0.6, 0.8, 0.06);
                level.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                        SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.85F, 1.1F);
            }
        }

        if (main.is(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get())) {
            int stacks = ZHENLONG_STACKS.merge(id, 1, Integer::sum);
            if (stacks >= 3) {
                ZHENLONG_STACKS.put(id, 0);
                fireDragonSwordQi(attacker, level);
            }
        }

        if (main.is(PenglaiEquipmentItems.WUSHANG_BIAN_BLADE.get())
                || main.is(PenglaiEquipmentItems.SHENLIU_BRANCH_STAFF.get())) {
            long readyAt = HIT_HEAL_COOLDOWN.getOrDefault(id, 0L);
            if (now >= readyAt) {
                HIT_HEAL_COOLDOWN.put(id, now + HIT_HEAL_ICD_TICKS);
                attacker.heal(1.0F * (float) AccessoryLookup.getHealingBonusMultiplier(attacker));
            }
        }
    }

    private static void fireDragonSwordQi(ServerPlayer attacker, ServerLevel level) {
        Vec3 eye = attacker.getEyePosition();
        Vec3 look = attacker.getLookAngle().normalize();
        for (int i = 1; i <= 8; i++) {
            Vec3 p = eye.add(look.scale(i * 1.0));
            level.sendParticles(ParticleTypes.WAX_ON, p.x, p.y - 0.15, p.z, 2, 0.15, 0.15, 0.15, 0.02);
            AABB hitBox = new AABB(p, p).inflate(0.9);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != attacker && !(e instanceof Player) && e.isAlive())) {
                target.hurt(level.damageSources().playerAttack(attacker), 6.0F);
            }
        }
        level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 0.85F);
    }

    private static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow) || arrow.level().isClientSide()) {
            return;
        }
        if (!arrow.getPersistentData().getBoolean("penglai_luoxing_full")) {
            return;
        }
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) {
            return;
        }
        Entity victim = hit.getEntity();
        ServerLevel level = (ServerLevel) arrow.level();
        Entity owner = arrow.getOwner();
        AABB area = victim.getBoundingBox().inflate(3.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != owner && !(e instanceof Player) && e.isAlive())) {
            target.hurt(level.damageSources().indirectMagic(arrow, owner), 6.0F);
        }
        for (int y = 0; y < 8; y++) {
            level.sendParticles(ParticleTypes.END_ROD, victim.getX(), victim.getY() + y * 0.8, victim.getZ(), 2, 0.2, 0.15, 0.2, 0.01);
        }
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.9F, 1.4F);
        arrow.getPersistentData().remove("penglai_luoxing_full");
    }

    private static void onPlayerTickPost(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 20 == 0 && AccessoryLookup.hasAccessory(player, PenglaiEquipmentItems.BIXIE_JADE_TALISMAN.get())) {
            halveIfNewlyApplied(player, MobEffects.POISON);
            halveIfNewlyApplied(player, MobEffects.WITHER);
        }
        if (player.tickCount % 120 == 0 && AccessoryLookup.hasAccessory(player, PenglaiEquipmentItems.QINGLIAN_PURE_VASE.get())) {
            EquipmentActiveSkills.removeNegativeEffects(player, 1);
        }
    }

    private static void halveIfNewlyApplied(ServerPlayer player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        MobEffectInstance inst = player.getEffect(effect);
        if (inst == null) {
            return;
        }
        String key = "penglai_bixie_exp_" + effect.getRegisteredName();
        long now = player.level().getGameTime();
        long expectedEnd = player.getPersistentData().getLong(key);
        // 通过预期结束刻判断是否为新施加或延长的负面效果，避免每 20t 重复折半
        if (inst.getDuration() > 40 && now + inst.getDuration() > expectedEnd + 10L) {
            int halved = Math.max(20, inst.getDuration() / 2);
            player.getPersistentData().putLong(key, now + halved);
            player.removeEffect(effect);
            player.addEffect(new MobEffectInstance(effect, halved, inst.getAmplifier(), inst.isAmbient(), inst.isVisible(), inst.showIcon()));
        }
    }

    private static void onLevelTickPost(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            EquipmentActiveSkills.tickActiveCurtains(serverLevel);
        }
    }

    private static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        PARRY_START_TICK.remove(id);
        HUANGYAN_STACKS.remove(id);
        ZHENLONG_STACKS.remove(id);
        HIT_HEAL_COOLDOWN.remove(id);
        EquipmentActiveSkills.clearPlayerState(id);
        AccessoryLookup.clearPlayer(id);
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        PARRY_START_TICK.clear();
        HUANGYAN_STACKS.clear();
        ZHENLONG_STACKS.clear();
        HIT_HEAL_COOLDOWN.clear();
        EquipmentActiveSkills.clearAll();
        AccessoryLookup.clearAll();
    }

    private static boolean isPenglaiCreature(LivingEntity entity) {
        return PENGLAI_CREATURE_CACHE.computeIfAbsent(entity.getType(), type -> {
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            return Penglai.MODID.equals(key.getNamespace());
        });
    }

    private static boolean isRefiningCoreOrb(LivingEntity entity) {
        return REFINING_CORE_ORB_CACHE.computeIfAbsent(entity.getType(), type -> {
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            return Penglai.MODID.equals(key.getNamespace()) && "refining_core_orb".equals(key.getPath());
        });
    }
}
