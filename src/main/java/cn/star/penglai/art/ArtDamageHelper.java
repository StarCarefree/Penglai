package cn.star.penglai.art;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.AlchemyBuffData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

public final class ArtDamageHelper {
    public static final String TAG_FREEZE_UNTIL = "penglai_art_freeze_until";
    public static final String TAG_STUN_UNTIL = "penglai_art_stun_until";
    public static final String TAG_STUN_IMMUNE_UNTIL = "penglai_art_stun_immune_until";
    public static final String TAG_NO_HEAL_UNTIL = "penglai_art_no_heal_until";
    public static final String TAG_ARMOR_BREAK_UNTIL = "penglai_art_armor_break_until";
    public static final String TAG_SIJI_HIT_TICK = "penglai_siji_weapon_art_tick";
    public static final String TAG_FREEZE_BURST_DAMAGE = "penglai_art_freeze_burst_dmg";
    public static final String TAG_FREEZE_BURST_OWNER = "penglai_art_freeze_burst_owner";
    public static final String TAG_BLEED_UNTIL = "penglai_art_bleed_until";
    public static final String TAG_BLEED_OWNER = "penglai_art_bleed_owner";
    public static final String TAG_GROUND_LOCK_UNTIL = "penglai_art_ground_lock_until";

    private static final ResourceLocation ARMOR_BREAK_MOD = Penglai.id("art_armor_break");

    private static final Set<String> BOSS_ENTITY_PATHS = Set.of(
            "qianhe_xianyao", "shenhuang_xianyao",
            "qilin_shengyao", "puti_shengyao", "yutu_shengyao",
            "wushang_shengyao", "zhenlong_boss", "zhenlong_dragon_form",
            "shenliu_shengyao"
    );

    private static final Set<String> SAINT_ENTITY_PATHS = Set.of(
            "zhenlong_boss", "zhenlong_dragon_form", "shenliu_shengyao"
    );

    private static final Set<String> FIRE_THUNDER_ARTS = Set.of(
            "yulei_shu", "shenhuo_jue", "liuhuo_fu", "zidian_shan", "chiyan_huan", "leiyin_gu",
            "lihuo_fenkong", "wulei_zhengfa", "chiyan_liuxing", "zidian_kuanglan", "jinwu_huayi", "bingpo_yinlei",
            "jiuxiao_thunder", "fenglei_wanli", "chidi_qianli", "yunxing_zhuishi", "jinwu_hengkong"
    );

    private static final Set<String> WATER_ICE_WIND_ARTS = Set.of(
            "luoshui_fu", "qingfeng_ren", "xuanbing_ci", "yufeng_bu", "hanwu_yin", "bihai_bo", "bingxin_jue",
            "xuanbing_fengchuan", "kuangfeng_longjuan", "bihai_chaosheng", "bingpo_yinlei",
            "canghai_futian", "fenglei_wanli", "jiyuan_bingfeng", "xuanming_chaoxi", "kunlun_yuxue"
    );

    private static final ThreadLocal<ResourceLocation> CURRENT_ART_ID = new ThreadLocal<>();

    private ArtDamageHelper() {
    }

    public static ResourceLocation currentArtId() {
        return CURRENT_ART_ID.get();
    }

    public static ResourceLocation pushCurrentArt(ResourceLocation artId) {
        ResourceLocation prev = CURRENT_ART_ID.get();
        if (artId != null) {
            CURRENT_ART_ID.set(artId);
        } else {
            CURRENT_ART_ID.remove();
        }
        return prev;
    }

    public static void popCurrentArt(ResourceLocation previous) {
        if (previous != null) {
            CURRENT_ART_ID.set(previous);
        } else {
            CURRENT_ART_ID.remove();
        }
    }

    private static float getElementalPillMultiplier(ServerPlayer caster, ResourceLocation artId) {
        if (artId == null) {
            return 1.0F;
        }
        String path = artId.getPath();
        boolean fireThunder = FIRE_THUNDER_ARTS.contains(path);
        boolean waterIceWind = WATER_ICE_WIND_ARTS.contains(path);
        if (!fireThunder && !waterIceWind) {
            VfxArchetype arch = ArtVfxProfiles.get(artId).archetype();
            fireThunder = arch == VfxArchetype.PHOENIX_FLAME_WINGS
                    || arch == VfxArchetype.LIGHTNING_FRACTAL_BOLT
                    || arch == VfxArchetype.TRIBULATION_STORM_DOME;
            waterIceWind = arch == VfxArchetype.FROST_LOTUS_CRYSTAL
                    || arch == VfxArchetype.CANGHAI_TIDAL_CURTAIN
                    || arch == VfxArchetype.GALE_SPIRAL_VORTEX;
        }
        float mult = 1.0F;
        if (fireThunder) {
            mult *= AlchemyBuffData.getFireThunderArtMultiplier(caster);
        }
        if (waterIceWind) {
            mult *= AlchemyBuffData.getWaterIceWindArtMultiplier(caster);
        }
        return mult;
    }

    public static float getPlayerTotalAttack(ServerPlayer player) {
        double raw = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        double mult = 1.0;
        if (state.douzhanTicks() > 0) {
            mult += 0.25;
        }
        if (state.wanxianBuffTicks() > 0) {
            mult += 0.25;
        }
        return (float) Math.max(1.0, raw * mult);
    }

    public static float getPlayerSpellScale(ServerPlayer player) {
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        float scale = 1.0F;
        if (state.douzhanTicks() > 0) {
            scale += 0.25F;
        }
        if (state.wanxianBuffTicks() > 0) {
            scale += 0.25F;
        }
        return scale * (float) cn.star.penglai.equipment.AccessoryLookup.getArtDamageMultiplier(player, "");
    }

    public static boolean isFriendlyTarget(Entity attacker, LivingEntity target) {
        if (target == attacker) {
            return true;
        }
        if (attacker instanceof Player p && target instanceof Player other) {
            return p.getTeam() != null && p.getTeam().isAlliedTo(other.getTeam());
        }
        if (target.isAlliedTo(attacker)) {
            return true;
        }
        CompoundTag persistent = target.getPersistentData();
        return persistent.hasUUID("penglai_master_uuid")
                && persistent.getUUID("penglai_master_uuid").equals(attacker.getUUID());
    }

    public static boolean isBossLike(LivingEntity entity) {
        if (entity instanceof EnderDragon || entity instanceof WitherBoss) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (Penglai.MODID.equals(key.getNamespace()) && BOSS_ENTITY_PATHS.contains(key.getPath())) {
            return true;
        }
        return entity.getMaxHealth() >= 180.0F;
    }

    public static boolean isXiantaiTwoSaint(LivingEntity entity) {
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return Penglai.MODID.equals(key.getNamespace()) && SAINT_ENTITY_PATHS.contains(key.getPath());
    }

    public static String saintKeyForEntity(LivingEntity entity) {
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (!Penglai.MODID.equals(key.getNamespace())) {
            return "";
        }
        return switch (key.getPath()) {
            case "zhenlong_boss", "zhenlong_dragon_form" -> "zhenlong";
            case "shenliu_shengyao" -> "shenliu";
            default -> "";
        };
    }

    public static boolean dealMagicDamage(ServerPlayer caster, LivingEntity target, float amount, boolean halfArmor) {
        return dealMagicDamage(caster, target, amount, halfArmor, CURRENT_ART_ID.get());
    }

    public static boolean dealMagicDamage(ServerPlayer caster, LivingEntity target, float amount, boolean halfArmor, ResourceLocation artId) {
        if (target == null || !target.isAlive() || target.isDeadOrDying() || isFriendlyTarget(caster, target)) {
            return false;
        }
        ServerLevel level = caster.serverLevel();
        float scaled = amount * getPlayerSpellScale(caster) * getElementalPillMultiplier(caster, artId);
        if (halfArmor) {
            scaled *= armorPenCompensation(target, 0.5F);
        }
        DamageSource source = level.damageSources().source(DamageTypes.INDIRECT_MAGIC, caster, caster);
        boolean hit = target.hurt(source, Math.max(0.5F, scaled));
        if (hit) {
            AlchemyBuffData.onArtHit(caster, target);
        }
        return hit;
    }

    public static boolean dealWeaponArtDamage(ServerPlayer caster, LivingEntity target, float amount) {
        if (target == null || !target.isAlive() || target.isDeadOrDying() || isFriendlyTarget(caster, target)) {
            return false;
        }
        ServerLevel level = caster.serverLevel();
        target.getPersistentData().putLong(TAG_SIJI_HIT_TICK, level.getGameTime());
        float scaled = amount * AlchemyBuffData.getWeaponArtDamageMultiplier(caster);
        ArtPlayerState state = PenglaiArtEntities.getState(caster);
        if (state.critWindowTicks() > 0) {
            scaled *= 1.75F;
            state.setCritWindowTicks(0);
        }
        // 四极神通走物理兵刃技，100% 穿透无殇寂法体
        DamageSource source = level.damageSources().playerAttack(caster);
        return target.hurt(source, Math.max(0.5F, scaled));
    }

    public static boolean dealConceptualDamage(ServerPlayer caster, LivingEntity target, float amount) {
        if (target == null || !target.isAlive() || target.isDeadOrDying() || isFriendlyTarget(caster, target)) {
            return false;
        }
        ServerLevel level = caster.serverLevel();
        float scaled = amount * getPlayerSpellScale(caster) * getElementalPillMultiplier(caster, CURRENT_ART_ID.get());
        // 概念仙术走 SONIC_BOOM 无视护甲与常规法免，可穿透无殇寂法体
        DamageSource source = level.damageSources().source(DamageTypes.SONIC_BOOM, caster, caster);
        boolean hit = target.hurt(source, Math.max(1.0F, scaled));
        if (hit) {
            AlchemyBuffData.onArtHit(caster, target);
        }
        return hit;
    }

    public static boolean applyStun(LivingEntity target, int normalTicks, int bossTicks, int bossImmuneTicks) {
        if (target == null || !target.isAlive() || target.isDeadOrDying()) {
            return false;
        }
        long now = target.level().getGameTime();
        CompoundTag data = target.getPersistentData();
        boolean boss = isBossLike(target);
        if (boss && data.getLong(TAG_STUN_IMMUNE_UNTIL) > now) {
            return false;
        }
        int dur = boss ? bossTicks : normalTicks;
        data.putLong(TAG_STUN_UNTIL, Math.max(data.getLong(TAG_STUN_UNTIL), now + dur));
        if (boss) {
            data.putLong(TAG_STUN_IMMUNE_UNTIL, now + bossImmuneTicks);
        }
        if (target instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setTarget(null);
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, dur, 6, false, true, true));
        return true;
    }

    public static void applyConceptualFreeze(ServerPlayer caster, LivingEntity target, int normalTicks, int bossTicks, float burstDamage) {
        long now = target.level().getGameTime();
        int dur = isBossLike(target) ? bossTicks : normalTicks;
        CompoundTag data = target.getPersistentData();
        data.putLong(TAG_FREEZE_UNTIL, now + dur);
        data.putFloat(TAG_FREEZE_BURST_DAMAGE, burstDamage);
        data.putUUID(TAG_FREEZE_BURST_OWNER, caster.getUUID());
        if (target instanceof Mob mob) {
            mob.setNoAi(true);
            mob.getNavigation().stop();
        }
        target.setDeltaMovement(0.0, 0.0, 0.0);
        target.hurtMarked = true;
    }

    public static void applyNoHeal(LivingEntity target, int durationTicks) {
        long now = target.level().getGameTime();
        target.getPersistentData().putLong(TAG_NO_HEAL_UNTIL, Math.max(target.getPersistentData().getLong(TAG_NO_HEAL_UNTIL), now + durationTicks));
    }

    public static void applyBleed(ServerPlayer caster, LivingEntity target, int durationTicks) {
        long now = target.level().getGameTime();
        CompoundTag data = target.getPersistentData();
        data.putLong(TAG_BLEED_UNTIL, Math.max(data.getLong(TAG_BLEED_UNTIL), now + durationTicks));
        data.putUUID(TAG_BLEED_OWNER, caster.getUUID());
    }

    public static void applyGroundLock(LivingEntity target, int durationTicks) {
        long now = target.level().getGameTime();
        target.getPersistentData().putLong(TAG_GROUND_LOCK_UNTIL, Math.max(target.getPersistentData().getLong(TAG_GROUND_LOCK_UNTIL), now + durationTicks));
    }

    public static void applyArmorBreak(LivingEntity target, int durationTicks, double ratio) {
        long now = target.level().getGameTime();
        target.getPersistentData().putLong(TAG_ARMOR_BREAK_UNTIL, Math.max(target.getPersistentData().getLong(TAG_ARMOR_BREAK_UNTIL), now + durationTicks));
        AttributeInstance armor = target.getAttribute(Attributes.ARMOR);
        if (armor != null) {
            armor.removeModifier(ARMOR_BREAK_MOD);
            armor.addTransientModifier(new AttributeModifier(ARMOR_BREAK_MOD, -Math.max(0.0, Math.min(0.8, ratio)), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    public static void removeArmorBreakIfExpired(LivingEntity target) {
        long now = target.level().getGameTime();
        long until = target.getPersistentData().getLong(TAG_ARMOR_BREAK_UNTIL);
        if (until > 0 && now >= until) {
            target.getPersistentData().remove(TAG_ARMOR_BREAK_UNTIL);
            AttributeInstance armor = target.getAttribute(Attributes.ARMOR);
            if (armor != null) {
                armor.removeModifier(ARMOR_BREAK_MOD);
            }
        }
    }

    private static float armorPenCompensation(LivingEntity target, float ignoreRatio) {
        double armor = target.getArmorValue();
        if (armor <= 0.0) {
            return 1.0F;
        }
        double fullReduction = Math.min(0.8, armor / 25.0);
        double penReduction = Math.min(0.8, (armor * (1.0 - ignoreRatio)) / 25.0);
        double denom = Math.max(0.2, 1.0 - fullReduction);
        return (float) Math.min(2.2, (1.0 - penReduction) / denom);
    }
}
