package cn.star.penglai.equipment;

import cn.star.penglai.tribulation.TribulationManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class EquipmentActiveSkills {
    public static final int CD_QIANHE_FAN = 200;
    public static final int CD_HUANGYAN_SWORD = 200;
    public static final int CD_QINGLIAN_VASE = 500;
    public static final int CD_LUOXING_VOLLEY = 160;
    public static final int CD_ZHENLONG_SWORD = 360;
    public static final int CD_WUSHANG_BLADE = 240;
    public static final int CD_QINGMING_BELL = 600;
    public static final int CD_SHENLIU_STAFF = 440;

    private static final int BELL_GUARD_DURATION = 80;
    private static final int CURTAIN_DURATION = 120;

    private static final Map<UUID, Long> BELL_GUARD_EXPIRE = new ConcurrentHashMap<>();
    private static final List<CurtainZone> ACTIVE_CURTAINS = new ArrayList<>();
    private static volatile boolean hasActiveCurtains = false;

    private record CurtainZone(ResourceKey<Level> dimension, UUID ownerId, Vec3 center, long expireGameTime) {
    }

    private EquipmentActiveSkills() {
    }

    public static boolean isBellGuardActive(Player player) {
        if (player == null) {
            return false;
        }
        Long expire = BELL_GUARD_EXPIRE.get(player.getUUID());
        return expire != null && player.level().getGameTime() < expire;
    }

    public static void clearPlayerState(UUID uuid) {
        BELL_GUARD_EXPIRE.remove(uuid);
    }

    public static void clearAll() {
        BELL_GUARD_EXPIRE.clear();
        synchronized (ACTIVE_CURTAINS) {
            ACTIVE_CURTAINS.clear();
            hasActiveCurtains = false;
        }
    }

    public static boolean triggerInherentSkill(ServerPlayer player, ItemStack stack, String skillKey) {
        Item item = stack.getItem();
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        int baseCd;
        boolean fired = switch (skillKey) {
            case "qianhe_feather_fan" -> {
                baseCd = CD_QIANHE_FAN;
                yield castQianheGale(player);
            }
            case "huangyan_spirit_sword" -> {
                baseCd = CD_HUANGYAN_SWORD;
                yield castHuangyanArc(player);
            }
            case "qinglian_pure_vase" -> {
                baseCd = CD_QINGLIAN_VASE;
                yield castQinglianDew(player);
            }
            case "luoxing_spirit_bow" -> {
                baseCd = CD_LUOXING_VOLLEY;
                yield castLuoxingVolley(player, stack);
            }
            case "zhenlong_yuangu_sword" -> {
                baseCd = CD_ZHENLONG_SWORD;
                yield castZhenlongDomain(player);
            }
            case "wushang_bian_blade" -> {
                baseCd = CD_WUSHANG_BLADE;
                yield castWushangDash(player);
            }
            case "qingming_immortal_bell" -> {
                baseCd = CD_QINGMING_BELL;
                yield castQingmingBell(player);
            }
            case "shenliu_branch_staff" -> {
                baseCd = CD_SHENLIU_STAFF;
                yield castShenliuCurtain(player);
            }
            default -> {
                baseCd = 0;
                yield false;
            }
        };
        if (fired && baseCd > 0) {
            int finalCd = Math.max(20, (int) Math.round(baseCd * AccessoryLookup.getArtCooldownMultiplier(player)));
            player.getCooldowns().addCooldown(item, finalCd);
        }
        return fired;
    }

    private static float playerAttack(ServerPlayer player) {
        return (float) Math.max(1.0, player.getAttributeValue(Attributes.ATTACK_DAMAGE));
    }

    private static boolean castQianheGale(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        float dmg = playerAttack(player) * 0.90F * (float) AccessoryLookup.getArtDamageMultiplier(player, "wind");

        AABB box = player.getBoundingBox().inflate(9.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> isValidEnemy(player, e))) {
            Vec3 toTarget = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(eye);
            double dist = toTarget.length();
            if (dist <= 9.0 && toTarget.normalize().dot(look) > 0.35) {
                target.hurt(level.damageSources().indirectMagic(player, player), dmg);
                target.push(look.x * 1.15, 0.25, look.z * 1.15);
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
        }
        for (int i = 1; i <= 7; i++) {
            Vec3 p = eye.add(look.scale(i * 1.1));
            level.sendParticles(ParticleTypes.CLOUD, p.x, p.y - 0.2, p.z, 5, 0.6, 0.2, 0.6, 0.04);
            level.sendParticles(ParticleTypes.SNOWFLAKE, p.x, p.y - 0.1, p.z, 3, 0.5, 0.25, 0.5, 0.02);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 1.0F, 1.25F);
        player.displayClientMessage(Component.translatable("notice.penglai.equip.qianhe_gale"), true);
        return true;
    }

    private static boolean castHuangyanArc(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        float dmg = playerAttack(player) * 1.10F * (float) AccessoryLookup.getArtDamageMultiplier(player, "fire");

        AABB box = player.getBoundingBox().inflate(7.5);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> isValidEnemy(player, e))) {
            Vec3 toTarget = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(eye);
            if (toTarget.length() <= 7.0 && toTarget.normalize().dot(look) > 0.20) {
                target.hurt(level.damageSources().inFire(), dmg);
                target.igniteForSeconds(4.0F);
                target.push(look.x * 0.5, 0.15, look.z * 0.5);
                target.hurtMarked = true;
            }
        }
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        for (int i = -4; i <= 4; i++) {
            Vec3 p = eye.add(look.scale(3.6 - Math.abs(i) * 0.22)).add(right.scale(i * 0.55));
            level.sendParticles(ParticleTypes.FLAME, p.x, p.y - 0.2, p.z, 4, 0.15, 0.15, 0.15, 0.03);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9F, 1.05F);
        player.displayClientMessage(Component.translatable("notice.penglai.equip.huangyan_arc"), true);
        return true;
    }

    private static boolean castQinglianDew(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float heal = player.getMaxHealth() * 0.30F * (float) AccessoryLookup.getHealingBonusMultiplier(player);
        player.heal(heal);
        removeNegativeEffects(player, 2);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.6, 0.7, 0.6, 0.05);
        level.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + 0.8, player.getZ(), 14, 0.5, 0.5, 0.5, 0.06);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.35F);
        player.displayClientMessage(Component.translatable("notice.penglai.equip.qinglian_dew"), true);
        return true;
    }

    private static boolean castLuoxingVolley(ServerPlayer player, ItemStack bow) {
        ServerLevel level = player.serverLevel();
        ArrowItem arrowItem = (ArrowItem) Items.ARROW;
        float[] yawOffsets = {-7.5F, 0.0F, 7.5F};
        for (float yawOff : yawOffsets) {
            AbstractArrow arrow = arrowItem.createArrow(level, new ItemStack(Items.ARROW), player, bow);
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            arrow.setBaseDamage(3.8);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot() + yawOff, 0.0F, 2.8F, 0.6F);
            arrow.getPersistentData().putBoolean("penglai_luoxing_full", true);
            level.addFreshEntity(arrow);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.3F);
        player.displayClientMessage(Component.translatable("notice.penglai.equip.luoxing_volley"), true);
        return true;
    }

    private static boolean castZhenlongDomain(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float dmg = playerAttack(player) * 1.80F;
        AABB box = player.getBoundingBox().inflate(6.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> isValidEnemy(player, e))) {
            if (target.distanceToSqr(player) <= 36.0) {
                target.hurt(level.damageSources().playerAttack(player), dmg);
                Vec3 knock = target.position().subtract(player.position());
                if (knock.lengthSqr() > 1.0E-4) {
                    knock = knock.normalize();
                    target.push(knock.x * 1.1, 0.35, knock.z * 1.1);
                    target.hurtMarked = true;
                }
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
            }
        }
        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0 * i) / 24.0;
            double px = player.getX() + Math.cos(angle) * 4.5;
            double pz = player.getZ() + Math.sin(angle) * 4.5;
            level.sendParticles(ParticleTypes.WAX_ON, px, player.getY() + 0.5, pz, 2, 0.15, 0.3, 0.15, 0.02);
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, px, player.getY() + 0.9, pz, 1, 0.1, 0.2, 0.1, 0.05);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.85F, 1.15F);
        player.displayClientMessage(Component.translatable("notice.penglai.equip.zhenlong_domain"), true);
        return true;
    }

    private static boolean castWushangDash(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 start = player.position();
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        if (flat.lengthSqr() < 1.0E-4) {
            flat = new Vec3(0, 0, 1);
        } else {
            flat = flat.normalize();
        }
        float dmg = playerAttack(player) * 1.60F;
        double dashLen = 8.0;
        Vec3 end = start.add(flat.scale(dashLen));
        AABB sweep = new AABB(start, end).inflate(1.8, 1.5, 1.8);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, sweep, e -> isValidEnemy(player, e))) {
            target.hurt(level.damageSources().playerAttack(player), dmg);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
        }
        for (int i = 0; i <= 10; i++) {
            Vec3 p = start.add(flat.scale(i * 0.75)).add(0, 0.9, 0);
            level.sendParticles(ParticleTypes.CRIMSON_SPORE, p.x, p.y, p.z, 6, 0.35, 0.35, 0.35, 0.04);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
        }
        player.setDeltaMovement(flat.x * 1.85, 0.18, flat.z * 1.85);
        player.hurtMarked = true;
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 12, 2, false, false));
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.1F, 1.35F);
        player.displayClientMessage(Component.translatable("notice.penglai.equip.wushang_dash"), true);
        return true;
    }

    private static boolean castQingmingBell(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        long expire = level.getGameTime() + BELL_GUARD_DURATION;
        BELL_GUARD_EXPIRE.put(player.getUUID(), expire);
        player.getPersistentData().putLong(TribulationManager.NBT_IMMORTAL_BELL_EXPIRE, expire);
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, BELL_GUARD_DURATION, 1, false, true));
        player.setAbsorptionAmount(Math.max(player.getAbsorptionAmount(), 8.0F));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, BELL_GUARD_DURATION, 1));

        AABB box = player.getBoundingBox().inflate(6.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> isValidEnemy(player, e))) {
            Vec3 knock = target.position().subtract(player.position());
            if (knock.lengthSqr() > 1.0E-4) {
                knock = knock.normalize();
                target.push(knock.x * 1.35, 0.4, knock.z * 1.35);
                target.hurtMarked = true;
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
        }
        for (Projectile proj : level.getEntitiesOfClass(Projectile.class, box, p -> p.getOwner() != player)) {
            level.sendParticles(ParticleTypes.END_ROD, proj.getX(), proj.getY(), proj.getZ(), 2, 0.1, 0.1, 0.1, 0.02);
            proj.discard();
        }
        for (int i = 0; i < 20; i++) {
            double angle = (Math.PI * 2.0 * i) / 20.0;
            level.sendParticles(ParticleTypes.WAX_ON,
                    player.getX() + Math.cos(angle) * 3.0,
                    player.getY() + 1.0,
                    player.getZ() + Math.sin(angle) * 3.0,
                    2, 0.15, 0.25, 0.15, 0.02);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.4F, 0.85F);
        player.displayClientMessage(Component.translatable("notice.penglai.equip.qingming_bell"), true);
        return true;
    }

    private static boolean castShenliuCurtain(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        synchronized (ACTIVE_CURTAINS) {
            ACTIVE_CURTAINS.add(new CurtainZone(level.dimension(), player.getUUID(), player.position(), level.getGameTime() + CURTAIN_DURATION));
            hasActiveCurtains = true;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.PLAYERS, 1.1F, 1.0F);
        player.displayClientMessage(Component.translatable("notice.penglai.equip.shenliu_curtain"), true);
        return true;
    }

    public static void tickActiveCurtains(ServerLevel level) {
        if (!hasActiveCurtains) {
            return;
        }
        long now = level.getGameTime();
        if (now % 10 != 0) {
            return;
        }
        List<CurtainZone> snapshot;
        synchronized (ACTIVE_CURTAINS) {
            if (ACTIVE_CURTAINS.isEmpty()) {
                hasActiveCurtains = false;
                return;
            }
            Iterator<CurtainZone> it = ACTIVE_CURTAINS.iterator();
            snapshot = new ArrayList<>();
            while (it.hasNext()) {
                CurtainZone zone = it.next();
                if (now >= zone.expireGameTime()) {
                    it.remove();
                } else if (zone.dimension().equals(level.dimension())) {
                    snapshot.add(zone);
                }
            }
            if (ACTIVE_CURTAINS.isEmpty()) {
                hasActiveCurtains = false;
            }
        }
        for (CurtainZone zone : snapshot) {
            Player owner = level.getPlayerByUUID(zone.ownerId());
            if (owner != null) {
                AABB healBox = new AABB(zone.center(), zone.center()).inflate(5.5, 3.0, 5.5);
                if (now % 20 == 0) {
                    for (Player ally : level.getEntitiesOfClass(Player.class, healBox)) {
                        ally.heal(1.5F * (float) AccessoryLookup.getHealingBonusMultiplier(owner));
                    }
                }
                AABB slowBox = new AABB(zone.center(), zone.center()).inflate(8.0, 3.5, 8.0);
                for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, slowBox, e -> isValidEnemy(owner, e))) {
                    enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
                }
            }
            level.sendParticles(ParticleTypes.CHERRY_LEAVES,
                    zone.center().x, zone.center().y + 1.4, zone.center().z,
                    6, 3.0, 0.8, 3.0, 0.02);
        }
    }

    public static int removeNegativeEffects(LivingEntity entity, int maxCount) {
        int removed = 0;
        List<net.minecraft.core.Holder<MobEffect>> toRemove = new ArrayList<>();
        for (MobEffectInstance inst : entity.getActiveEffects()) {
            if (!inst.getEffect().value().isBeneficial()) {
                toRemove.add(inst.getEffect());
                if (toRemove.size() >= maxCount) {
                    break;
                }
            }
        }
        for (net.minecraft.core.Holder<MobEffect> holder : toRemove) {
            entity.removeEffect(holder);
            removed++;
        }
        return removed;
    }

    private static boolean isValidEnemy(Player owner, LivingEntity entity) {
        return entity != owner && entity.isAlive() && !entity.isAlliedTo(owner) && !(entity instanceof Player);
    }
}
