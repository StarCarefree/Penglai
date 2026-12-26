package cn.star.penglai.alchemy;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.ore.PenglaiOreBlocks;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.herb.HerbBlock;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Containers;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntBiFunction;

public final class AlchemyBuffData {
    // 全局防膨胀上限（V2_EXPANSION_BALANCE_SPEC 0.1）
    public static final double MAX_COOLDOWN_REDUCTION = 0.45;
    public static final float MAX_EXTRA_DAMAGE_REDUCTION = 0.55F;

    private static final ResourceLocation MOD_LONGXIANG_HP = Penglai.id("pill_longxiang_hp");
    private static final ResourceLocation MOD_LONGXIANG_ATK = Penglai.id("pill_longxiang_atk");
    private static final ResourceLocation MOD_LONGXIANG_TOUGH = Penglai.id("pill_longxiang_tough");
    private static final ResourceLocation MOD_LONGXIANG_KB = Penglai.id("pill_longxiang_kb");
    private static final ResourceLocation MOD_KUANGZHAN_AS = Penglai.id("pill_kuangzhan_as");
    private static final ResourceLocation MOD_XUANWU_ARMOR = Penglai.id("pill_xuanwu_armor");
    private static final ResourceLocation MOD_XUANWU_TOUGH = Penglai.id("pill_xuanwu_tough");
    private static final ResourceLocation MOD_YUFENG_SPEED = Penglai.id("pill_yufeng_speed");
    private static final ResourceLocation MOD_SUISHUI_SWIM = Penglai.id("pill_suishui_swim");
    private static final ResourceLocation MOD_SUISHUI_MINE = Penglai.id("pill_suishui_mine");

    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();

    // Wave 2 可绑定至 CultivationData，保持编译期跨包解耦
    private static PoeBuffSetter poeBuffSetter = null;
    private static ToIntBiFunction<ServerPlayer, String> pityGetter = null;
    private static BiConsumer<ServerPlayer, String> pityIncrementer = null;
    private static BiConsumer<ServerPlayer, String> pityResetter = null;
    private static ObjIntConsumer<ServerPlayer> cooldownShortener = null;

    @FunctionalInterface
    public interface PoeBuffSetter {
        void set(ServerPlayer player, int tier, long expireTick);
    }

    private static final class State {
        int poeTier = 0;
        long poeExpireTick = 0L;
        long ningshenExpireTick = 0L;
        long longxiangExpireTick = 0L;
        boolean longxiangApplied = false;
        long julingExpireTick = 0L;
        long yunlingExpireTick = 0L;
        long jiuzhuanExpireTick = 0L;
        long hujieExpireTick = 0L;
        int hujieShieldCharges = 0;

        long baisuiExpireTick = 0L;
        long nirvanaExpireTick = 0L;
        long gengjinExpireTick = 0L;
        long chiyanExpireTick = 0L;
        long xuanbingExpireTick = 0L;
        long kuangzhanExpireTick = 0L;
        boolean kuangzhanApplied = false;
        long pojunExpireTick = 0L;
        long xuanwuExpireTick = 0L;
        boolean xuanwuApplied = false;
        long biduExpireTick = 0L;
        long bingxinExpireTick = 0L;
        long jingangExpireTick = 0L;
        long taiyiExpireTick = 0L;
        long yufengExpireTick = 0L;
        boolean yufengApplied = false;
        long guiyingExpireTick = 0L;
        long mingmuExpireTick = 0L;
        long suishuiExpireTick = 0L;
        boolean suishuiApplied = false;
        long lingtaiExpireTick = 0L;
        long cuishengExpireTick = 0L;
        long fengnianExpireTick = 0L;
        long lianxiExpireTick = 0L;
        long jindanExpireTick = 0L;
        long xunmaiExpireTick = 0L;
        long lastDamagedTick = -10_000L;
        long shieldAbsorptionExpireTick = 0L;

        final Map<String, Integer> pityCounts = new HashMap<>();

        boolean hasAnyActive(long now) {
            return now < poeExpireTick
                    || now < ningshenExpireTick
                    || longxiangApplied || now < longxiangExpireTick
                    || now < julingExpireTick
                    || now < yunlingExpireTick
                    || now < jiuzhuanExpireTick
                    || now < hujieExpireTick
                    || now < baisuiExpireTick
                    || now < nirvanaExpireTick
                    || now < gengjinExpireTick
                    || now < chiyanExpireTick
                    || now < xuanbingExpireTick
                    || kuangzhanApplied || now < kuangzhanExpireTick
                    || now < pojunExpireTick
                    || xuanwuApplied || now < xuanwuExpireTick
                    || now < biduExpireTick
                    || now < bingxinExpireTick
                    || now < jingangExpireTick
                    || now < taiyiExpireTick
                    || yufengApplied || now < yufengExpireTick
                    || now < guiyingExpireTick
                    || now < mingmuExpireTick
                    || suishuiApplied || now < suishuiExpireTick
                    || now < lingtaiExpireTick
                    || now < cuishengExpireTick
                    || now < fengnianExpireTick
                    || now < lianxiExpireTick
                    || now < jindanExpireTick
                    || now < xunmaiExpireTick
                    || now < shieldAbsorptionExpireTick
                    || (now - lastDamagedTick) < 120L
                    || !pityCounts.isEmpty();
        }
    }

    private AlchemyBuffData() {
    }

    public static void bindCultivationPoeBuff(PoeBuffSetter setter) {
        poeBuffSetter = setter;
    }

    public static void bindCultivationPity(ToIntBiFunction<ServerPlayer, String> getter,
                                           BiConsumer<ServerPlayer, String> incrementer,
                                           BiConsumer<ServerPlayer, String> resetter) {
        pityGetter = getter;
        pityIncrementer = incrementer;
        pityResetter = resetter;
    }

    public static void bindCooldownShortener(ObjIntConsumer<ServerPlayer> shortener) {
        cooldownShortener = shortener;
    }

    private static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> new State());
    }

    public static void clearPlayer(UUID uuid) {
        STATES.remove(uuid);
    }

    public static void clearAll() {
        STATES.clear();
    }

    // ==================== 破境培元类 ====================

    public static void setPoeBuff(ServerPlayer player, int tier, int durationTicks) {
        long expire = player.level().getGameTime() + Math.max(0, durationTicks);
        State s = state(player);
        s.poeTier = tier;
        s.poeExpireTick = expire;
        if (poeBuffSetter != null) {
            poeBuffSetter.set(player, tier, expire);
        }
    }

    public static int getPoeBuffTier(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        if (s == null || s.poeTier <= 0) {
            return 0;
        }
        if (player.level().getGameTime() >= s.poeExpireTick) {
            s.poeTier = 0;
            return 0;
        }
        return s.poeTier;
    }

    public static void activateJuling(ServerPlayer player, int durationTicks) {
        state(player).julingExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static void activateYunling(ServerPlayer player, int durationTicks) {
        state(player).yunlingExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static void activateJiuzhuan(ServerPlayer player, int durationTicks) {
        state(player).jiuzhuanExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static double getPassiveExpMultiplier(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        if (s == null) {
            return 1.0;
        }
        long now = player.level().getGameTime();
        double mult = 1.0;
        if (now < s.yunlingExpireTick) {
            mult = Math.max(mult, 1.3);
        }
        if (now < s.julingExpireTick) {
            mult = Math.max(mult, 1.5);
        }
        if (now < s.jiuzhuanExpireTick) {
            mult = Math.max(mult, 1.8);
        }
        return mult;
    }

    // ==================== 疗伤续命类 ====================

    public static void activateBaisui(ServerPlayer player, int durationTicks) {
        state(player).baisuiExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static boolean isBaisuiActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.baisuiExpireTick;
    }

    public static void activateNirvana(ServerPlayer player, int durationTicks) {
        state(player).nirvanaExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static void grantTempAbsorption(ServerPlayer player, float shieldPoints, int durationTicks) {
        if (player.getAbsorptionAmount() < shieldPoints) {
            player.setAbsorptionAmount(shieldPoints);
        }
        state(player).shieldAbsorptionExpireTick = player.level().getGameTime() + Math.max(0, durationTicks);
    }

    public static void cleanseHarmfulEffects(ServerPlayer player) {
        List<Holder<MobEffect>> toRemove = new ArrayList<>();
        for (MobEffectInstance inst : player.getActiveEffects()) {
            if (!inst.getEffect().value().isBeneficial()) {
                toRemove.add(inst.getEffect());
            }
        }
        for (Holder<MobEffect> effect : toRemove) {
            player.removeEffect(effect);
        }
    }

    // ==================== 攻伐战意类 ====================

    public static void activateLongxiang(ServerPlayer player, int durationTicks) {
        State s = state(player);
        s.longxiangExpireTick = player.level().getGameTime() + durationTicks;
        applyLongxiangAttributes(player, true);
        s.longxiangApplied = true;
    }

    public static void activateGengjin(ServerPlayer player, int durationTicks) {
        state(player).gengjinExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static void activateChiyan(ServerPlayer player, int durationTicks) {
        state(player).chiyanExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static void activateXuanbing(ServerPlayer player, int durationTicks) {
        state(player).xuanbingExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static void activateKuangzhan(ServerPlayer player, int durationTicks) {
        State s = state(player);
        s.kuangzhanExpireTick = player.level().getGameTime() + durationTicks;
        applyModifier(player, Attributes.ATTACK_SPEED, MOD_KUANGZHAN_AS, 0.25,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, true);
        s.kuangzhanApplied = true;
    }

    public static void activatePojun(ServerPlayer player, int durationTicks) {
        state(player).pojunExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static boolean isGengjinActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.gengjinExpireTick;
    }

    public static boolean isChiyanActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.chiyanExpireTick;
    }

    public static boolean isXuanbingActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.xuanbingExpireTick;
    }

    public static boolean isKuangzhanActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.kuangzhanExpireTick;
    }

    public static boolean isPojunActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.pojunExpireTick;
    }

    // 术法系统集成钩子：四极武器神通增伤
    public static float getWeaponArtDamageMultiplier(ServerPlayer player) {
        return isGengjinActive(player) ? 1.15F : 1.0F;
    }

    // 术法系统集成钩子：火/雷系术法增伤
    public static float getFireThunderArtMultiplier(ServerPlayer player) {
        return isChiyanActive(player) ? 1.20F : 1.0F;
    }

    // 术法系统集成钩子：水/冰/风系术法增伤
    public static float getWaterIceWindArtMultiplier(ServerPlayer player) {
        return isXuanbingActive(player) ? 1.20F : 1.0F;
    }

    // 术法系统集成钩子：物理/全攻击破甲比例（同子类取最高不叠乘）
    public static float getArmorPierceRatio(ServerPlayer player) {
        float pierce = 0.0F;
        if (isGengjinActive(player)) {
            pierce = Math.max(pierce, 0.12F);
        }
        if (isPojunActive(player)) {
            pierce = Math.max(pierce, 0.25F);
        }
        return pierce;
    }

    // 术法/Boss 系统集成钩子：对护盾与活炼灵核伤害倍率
    public static float getShieldOrCoreDamageMultiplier(ServerPlayer player) {
        return isPojunActive(player) ? 1.50F : 1.0F;
    }

    // 术法系统集成钩子：术法命中附带赤炎灵火/玄冰减速
    public static void onArtHit(ServerPlayer attacker, LivingEntity target) {
        if (attacker == null || target == null || !target.isAlive() || attacker == target) {
            return;
        }
        if (isChiyanActive(attacker)) {
            target.igniteForSeconds(4.0F);
        }
        if (isXuanbingActive(attacker)) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, true, true));
        }
    }

    // ==================== 护道抗劫类 ====================

    public static void activateHujie(ServerPlayer player, int durationTicks) {
        State s = state(player);
        s.hujieExpireTick = player.level().getGameTime() + durationTicks;
        s.hujieShieldCharges = 3;
    }

    public static boolean isHujieActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.hujieExpireTick;
    }

    public static void activateXuanwu(ServerPlayer player, int durationTicks) {
        State s = state(player);
        s.xuanwuExpireTick = player.level().getGameTime() + durationTicks;
        applyModifier(player, Attributes.ARMOR, MOD_XUANWU_ARMOR, 4.0,
                AttributeModifier.Operation.ADD_VALUE, true);
        applyModifier(player, Attributes.ARMOR_TOUGHNESS, MOD_XUANWU_TOUGH, 3.0,
                AttributeModifier.Operation.ADD_VALUE, true);
        s.xuanwuApplied = true;
        grantTempAbsorption(player, 12.0F, 600);
    }

    public static void activateBidu(ServerPlayer player, int durationTicks) {
        state(player).biduExpireTick = player.level().getGameTime() + durationTicks;
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        player.removeEffect(MobEffects.WEAKNESS);
        player.removeEffect(MobEffects.HUNGER);
    }

    public static boolean isBiduActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.biduExpireTick;
    }

    public static void activateBingxin(ServerPlayer player, int durationTicks) {
        state(player).bingxinExpireTick = player.level().getGameTime() + durationTicks;
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, durationTicks, 0, false, true, true));
        player.clearFire();
    }

    public static boolean isBingxinActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.bingxinExpireTick;
    }

    // 活炼集成钩子：灼烧伤害倍率与爆炉逃生延长
    public static float getLiveRefiningBurnMultiplier(ServerPlayer player) {
        return isBingxinActive(player) ? 0.60F : 1.0F;
    }

    public static int getLiveRefiningEscapeBonusTicks(ServerPlayer player) {
        return isBingxinActive(player) ? 30 : 0;
    }

    public static void activateJingang(ServerPlayer player, int durationTicks) {
        state(player).jingangExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static boolean isJingangActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.jingangExpireTick;
    }

    public static void activateTaiyi(ServerPlayer player, int durationTicks) {
        state(player).taiyiExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static boolean isTaiyiActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.taiyiExpireTick;
    }

    public static float getTribulationDamageMultiplier(ServerPlayer player) {
        float mult = 1.0F;
        if (isHujieActive(player)) {
            mult *= 0.75F;
        }
        if (getPoeBuffTier(player) >= 3) {
            mult *= 0.85F;
        }
        if (isTaiyiActive(player)) {
            mult *= 0.80F;
        }
        return mult;
    }

    public static void onTribulationBoltHit(ServerPlayer player) {
        if (isTaiyiActive(player) && player.isAlive()) {
            player.heal(6.0F);
        }
    }

    public static float consumeHujieShield(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        if (s != null && player.level().getGameTime() < s.hujieExpireTick && s.hujieShieldCharges > 0) {
            s.hujieShieldCharges--;
            return 12.0F;
        }
        return 0.0F;
    }

    public static float peekHujieShield(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        if (s != null && player.level().getGameTime() < s.hujieExpireTick && s.hujieShieldCharges > 0) {
            return 12.0F;
        }
        return 0.0F;
    }

    // ==================== 灵识身法类 ====================

    public static void activateNingshen(ServerPlayer player, int durationTicks) {
        state(player).ningshenExpireTick = player.level().getGameTime() + durationTicks;
        player.removeEffect(MobEffects.BLINDNESS);
        player.removeEffect(MobEffects.CONFUSION);
    }

    public static boolean isNingshenActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.ningshenExpireTick;
    }

    public static void activateYufeng(ServerPlayer player, int durationTicks) {
        State s = state(player);
        s.yufengExpireTick = player.level().getGameTime() + durationTicks;
        applyModifier(player, Attributes.MOVEMENT_SPEED, MOD_YUFENG_SPEED, 0.25,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, true);
        s.yufengApplied = true;
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, durationTicks, 0, false, true, true));
    }

    public static void activateGuiying(ServerPlayer player, int durationTicks) {
        state(player).guiyingExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static void activateMingmu(ServerPlayer player, int durationTicks) {
        state(player).mingmuExpireTick = player.level().getGameTime() + durationTicks;
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, durationTicks, 0, false, true, true));
    }

    public static void activateSuishui(ServerPlayer player, int durationTicks) {
        State s = state(player);
        s.suishuiExpireTick = player.level().getGameTime() + durationTicks;
        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, durationTicks, 0, false, true, true));
        applyModifier(player, NeoForgeMod.SWIM_SPEED, MOD_SUISHUI_SWIM, 0.45,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, true);
        applyModifier(player, Attributes.SUBMERGED_MINING_SPEED, MOD_SUISHUI_MINE, 0.80,
                AttributeModifier.Operation.ADD_VALUE, true);
        s.suishuiApplied = true;
    }

    public static void activateLingtai(ServerPlayer player, int durationTicks) {
        state(player).lingtaiExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static boolean isLingtaiActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.lingtaiExpireTick;
    }

    public static boolean isFreeWeaponArtDurability(ServerPlayer player) {
        return isLingtaiActive(player);
    }

    public static double getCooldownReductionRatio(ServerPlayer player) {
        double cdr = 0.0;
        if (isNingshenActive(player)) {
            cdr = Math.max(cdr, 0.18);
        }
        if (isLingtaiActive(player)) {
            cdr = Math.max(cdr, 0.25);
        }
        return Math.min(MAX_COOLDOWN_REDUCTION, cdr);
    }

    // ==================== 奇效药田类 ====================

    public static void activateCuisheng(ServerPlayer player, int durationTicks) {
        state(player).cuishengExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static boolean isCuishengActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.cuishengExpireTick;
    }

    public static void activateFengnian(ServerPlayer player, int durationTicks) {
        state(player).fengnianExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static boolean isFengnianActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.fengnianExpireTick;
    }

    public static void activateLianxi(ServerPlayer player, int durationTicks) {
        state(player).lianxiExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static boolean isLianxiActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.lianxiExpireTick;
    }

    public static void activateJindan(ServerPlayer player, int durationTicks) {
        state(player).jindanExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static boolean isJindanActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.jindanExpireTick;
    }

    public static int getAlchemyBonusPercent(ServerPlayer player) {
        int bonus = 0;
        if (isNingshenActive(player)) {
            bonus += 5;
        }
        if (isJindanActive(player)) {
            bonus += 12;
        }
        return bonus;
    }

    public static float getRarePrimaryRefundChance(ServerPlayer player) {
        return isJindanActive(player) ? 0.85F : 0.50F;
    }

    public static void activateXunmai(ServerPlayer player, int durationTicks) {
        state(player).xunmaiExpireTick = player.level().getGameTime() + durationTicks;
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, durationTicks, 1, false, true, true));
    }

    public static boolean isXunmaiActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.xunmaiExpireTick;
    }

    public static boolean canUseGuixuReturn(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        if (s == null) {
            return true;
        }
        return (player.level().getGameTime() - s.lastDamagedTick) >= 100L;
    }

    // ==================== 炼丹保底与冷却 ====================

    public static int getPityCount(ServerPlayer player, String recipeId) {
        if (pityGetter != null) {
            return Math.min(3, Math.max(0, pityGetter.applyAsInt(player, recipeId)));
        }
        State s = STATES.get(player.getUUID());
        if (s == null) {
            return 0;
        }
        return Math.min(3, s.pityCounts.getOrDefault(recipeId, 0));
    }

    public static void incrementPity(ServerPlayer player, String recipeId) {
        if (pityIncrementer != null) {
            pityIncrementer.accept(player, recipeId);
            return;
        }
        State s = state(player);
        s.pityCounts.merge(recipeId, 1, (a, b) -> Math.min(3, a + b));
    }

    public static void resetPity(ServerPlayer player, String recipeId) {
        if (pityResetter != null) {
            pityResetter.accept(player, recipeId);
            return;
        }
        State s = STATES.get(player.getUUID());
        if (s != null) {
            s.pityCounts.remove(recipeId);
        }
    }

    public static void triggerShortestArtCooldownReset(ServerPlayer player) {
        if (cooldownShortener != null) {
            cooldownShortener.accept(player, 1);
        }
    }

    // ==================== 周期与事件驱动 ====================

    public static void tickPlayer(ServerPlayer player) {
        if (STATES.isEmpty()) {
            return;
        }
        State s = STATES.get(player.getUUID());
        if (s == null) {
            return;
        }
        long now = player.level().getGameTime();

        if (s.longxiangApplied && now >= s.longxiangExpireTick) {
            applyLongxiangAttributes(player, false);
            s.longxiangApplied = false;
        }
        if (s.kuangzhanApplied && now >= s.kuangzhanExpireTick) {
            applyModifier(player, Attributes.ATTACK_SPEED, MOD_KUANGZHAN_AS, 0.25,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, false);
            s.kuangzhanApplied = false;
        }
        if (s.xuanwuApplied && now >= s.xuanwuExpireTick) {
            applyModifier(player, Attributes.ARMOR, MOD_XUANWU_ARMOR, 4.0,
                    AttributeModifier.Operation.ADD_VALUE, false);
            applyModifier(player, Attributes.ARMOR_TOUGHNESS, MOD_XUANWU_TOUGH, 3.0,
                    AttributeModifier.Operation.ADD_VALUE, false);
            s.xuanwuApplied = false;
        }
        if (s.yufengApplied && now >= s.yufengExpireTick) {
            applyModifier(player, Attributes.MOVEMENT_SPEED, MOD_YUFENG_SPEED, 0.25,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, false);
            s.yufengApplied = false;
        }
        if (s.suishuiApplied && now >= s.suishuiExpireTick) {
            applyModifier(player, NeoForgeMod.SWIM_SPEED, MOD_SUISHUI_SWIM, 0.45,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, false);
            applyModifier(player, Attributes.SUBMERGED_MINING_SPEED, MOD_SUISHUI_MINE, 0.80,
                    AttributeModifier.Operation.ADD_VALUE, false);
            s.suishuiApplied = false;
        }
        if (s.shieldAbsorptionExpireTick > 0L && now >= s.shieldAbsorptionExpireTick) {
            s.shieldAbsorptionExpireTick = 0L;
            if (player.getAbsorptionAmount() > 0.0F && !player.hasEffect(MobEffects.ABSORPTION)) {
                player.setAbsorptionAmount(0.0F);
            }
        }

        if (now < s.ningshenExpireTick) {
            player.removeEffect(MobEffects.BLINDNESS);
            player.removeEffect(MobEffects.CONFUSION);
        }
        if (now < s.biduExpireTick) {
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(MobEffects.WITHER);
            player.removeEffect(MobEffects.WEAKNESS);
            player.removeEffect(MobEffects.HUNGER);
        }
        if (now < s.baisuiExpireTick && now % 20L == 0L && player.isAlive()) {
            player.heal(1.0F);
        }
        if (now < s.mingmuExpireTick && now % 40L == 0L && player.level() instanceof ServerLevel sl) {
            highlightNearbyHerbs(player, sl);
        }

        if (!s.hasAnyActive(now)) {
            STATES.remove(player.getUUID(), s);
        }
    }

    private static void highlightNearbyHerbs(ServerPlayer player, ServerLevel level) {
        AABB box = player.getBoundingBox().inflate(32.0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                entity -> entity != player && entity.isAlive())) {
            String key = e.getType().builtInRegistryHolder().key().location().toString();
            if (key.startsWith("penglai:") && (key.contains("herb") || key.contains("spirit")
                    || key.contains("immortal") || key.contains("saint")
                    || key.contains("qianhe") || key.contains("shenhuang")
                    || key.contains("yutu") || key.contains("puti")
                    || key.contains("qilin") || key.contains("wushang")
                    || key.contains("zhenlong") || key.contains("shenliu"))) {
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 55, 0, false, false, false));
            }
        }
        // 小范围灵光提示野生灵草位置，避免大半径方块扫描拖垮 tick
        BlockPos origin = player.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -12; dx <= 12; dx += 2) {
            for (int dz = -12; dz <= 12; dz += 2) {
                for (int dy = -4; dy <= 5; dy++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }
                    BlockState st = level.getBlockState(cursor);
                    if (st.getBlock() instanceof HerbBlock hb && hb.isSpirit()) {
                        level.sendParticles(player, ParticleTypes.END_ROD, true,
                                cursor.getX() + 0.5, cursor.getY() + 0.6, cursor.getZ() + 0.5,
                                1, 0.1, 0.15, 0.1, 0.01);
                    }
                }
            }
        }
    }

    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (STATES.isEmpty()) {
            return;
        }
        DamageSource source = event.getSource();

        // 攻击者增益：破甲 / 庚金近战增伤 / 破除敛息
        if (source.getEntity() instanceof ServerPlayer attacker) {
            State as = STATES.get(attacker.getUUID());
            if (as != null) {
                long now = attacker.level().getGameTime();
                if (now < as.lianxiExpireTick) {
                    as.lianxiExpireTick = 0L;
                    CultivationService.sendNotice(attacker, PenglaiNetwork.NoticeKind.INFO,
                            Component.translatable("notice.penglai.pill.lianxi_broken"));
                }
                if (event.getEntity() != attacker) {
                    float amt = event.getAmount();
                    boolean isPhysical = !source.is(DamageTypeTags.BYPASSES_ARMOR) && !source.is(DamageTypeTags.WITCH_RESISTANT_TO);
                    if (now < as.gengjinExpireTick && isPhysical) {
                        amt *= 1.15F;
                    }
                    float pierce = getArmorPierceRatio(attacker);
                    if (pierce > 0.0F && isPhysical) {
                        amt = applyArmorPierceCompensation(event.getEntity(), source, amt, pierce);
                    }
                    event.setAmount(amt);
                }
            }
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.getUUID());
        if (s == null) {
            return;
        }
        long now = player.level().getGameTime();
        s.lastDamagedTick = now;

        // 冰心避火丹：火/岩浆免疫
        if (now < s.bingxinExpireTick && source.is(DamageTypeTags.IS_FIRE)) {
            event.setCanceled(true);
            return;
        }

        // 鬼影幻步丹：25% 闪避远程投射物
        if (now < s.guiyingExpireTick && source.getDirectEntity() instanceof Projectile
                && player.getRandom().nextFloat() < 0.25F) {
            event.setCanceled(true);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.45F, 1.5F);
            return;
        }

        float dmg = event.getAmount();

        // 御风轻灵丹：摔落伤 -60%
        if (now < s.yufengExpireTick && source.is(DamageTypeTags.IS_FALL)) {
            dmg *= 0.40F;
        }

        // 狂战血龙丹：受伤 +10%
        if (now < s.kuangzhanExpireTick) {
            dmg *= 1.10F;
        }

        // 护劫紫霄丹：雷/法伤 -25% + 3 层 12 点护盾
        if (now < s.hujieExpireTick) {
            String msgId = source.getMsgId();
            if (msgId.contains("lightning") || msgId.contains("magic") || msgId.contains("indirectMagic")) {
                dmg *= 0.75F;
                float shield = consumeHujieShield(player);
                dmg = Math.max(0.0F, dmg - shield);
            }
        }

        // 金刚不灭丹：15% 全伤减免（受全局 55% 额外减伤上限约束）+ 单次伤 <= 45% MaxHP
        if (now < s.jingangExpireTick) {
            dmg *= Math.max(1.0F - MAX_EXTRA_DAMAGE_REDUCTION, 0.85F);
            float cap = player.getMaxHealth() * 0.45F;
            if (dmg > cap) {
                dmg = cap;
            }
        }

        // 鬼影幻步丹：受击获 1.5s +40% 移速脱战
        if (now < s.guiyingExpireTick && dmg > 0.0F) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, false, true, true));
        }

        event.setAmount(Math.max(0.0F, dmg));
    }

    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (STATES.isEmpty() || !(event.getSource().getEntity() instanceof ServerPlayer attacker)) {
            return;
        }
        State s = STATES.get(attacker.getUUID());
        if (s == null || attacker.level().getGameTime() >= s.kuangzhanExpireTick) {
            return;
        }
        if (event.getEntity() != attacker && event.getSource().getDirectEntity() == attacker) {
            float heal = Math.min(2.5F, event.getNewDamage() * 0.08F);
            if (heal > 0.0F) {
                attacker.heal(heal);
            }
        }
    }

    public static void onLivingHeal(LivingHealEvent event) {
        if (STATES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (isBaisuiActive(player)) {
            event.setAmount(event.getAmount() * 1.20F);
        }
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (STATES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.getUUID());
        if (s == null || player.level().getGameTime() >= s.nirvanaExpireTick) {
            return;
        }
        s.nirvanaExpireTick = 0L;
        event.setCanceled(true);
        player.setHealth(Math.max(1.0F, player.getMaxHealth() * 0.30F));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1, false, true, true));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.9F, 1.15F);
        if (player.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(),
                    32, 0.6, 0.6, 0.6, 0.08);
        }
        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                Component.translatable("notice.penglai.pill.nirvana_saved"));
    }

    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (STATES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.getUUID());
        if (s == null) {
            return;
        }
        long now = player.level().getGameTime();
        Holder<MobEffect> effect = event.getEffectInstance().getEffect();
        if (now < s.biduExpireTick && (effect == MobEffects.POISON || effect == MobEffects.WITHER
                || effect == MobEffects.WEAKNESS || effect == MobEffects.HUNGER)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        } else if (now < s.ningshenExpireTick && (effect == MobEffects.BLINDNESS || effect == MobEffects.CONFUSION)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    public static void onCriticalHit(CriticalHitEvent event) {
        if (STATES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (event.isCriticalHit() && isPojunActive(player)) {
            event.setDamageMultiplier(event.getDamageMultiplier() * 1.20F);
        }
    }

    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (STATES.isEmpty() || !(event.getNewAboutToBeSetTarget() instanceof ServerPlayer player)) {
            return;
        }
        if (!isLianxiActive(player)) {
            return;
        }
        if (event.getEntity() instanceof Mob mob) {
            double followRange = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
            double allowed = followRange * 0.45;
            if (mob.distanceToSqr(player) > allowed * allowed) {
                event.setCanceled(true);
            }
        }
    }

    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (STATES.isEmpty() || !(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        if (player.getAbilities().instabuild || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockState state = event.getState();
        BlockPos pos = event.getPos();
        if (isXunmaiActive(player) && (state.is(PenglaiOreBlocks.SPIRIT_STONE_ORE.get())
                || state.is(PenglaiOreBlocks.DEEPSLATE_SPIRIT_STONE_ORE.get())
                || state.is(PenglaiOreBlocks.PENGLAI_SPIRIT_STONE_ORE.get())
                || state.is(PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE.get()))) {
            if (level.random.nextFloat() < 0.30F) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        new ItemStack(PenglaiSpiritItems.SPIRIT_STONE.get(), 1));
            }
        } else if (isCuishengActive(player) && state.getBlock() instanceof HerbBlock) {
            if (level.random.nextFloat() < 0.25F) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5,
                        new ItemStack(state.getBlock().asItem(), 1));
            }
        }
    }

    private static float applyArmorPierceCompensation(LivingEntity target, DamageSource source, float raw, float pierce) {
        float armor = (float) target.getArmorValue();
        if (armor <= 0.0F || raw <= 0.0F) {
            return raw;
        }
        float toughness = (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float normalAfter = CombatRules.getDamageAfterAbsorb(target, raw, source, armor, toughness);
        float piercedAfter = CombatRules.getDamageAfterAbsorb(target, raw, source, armor * (1.0F - pierce), toughness);
        if (normalAfter <= 0.001F) {
            return raw;
        }
        return raw * Math.min(2.0F, piercedAfter / normalAfter);
    }

    private static void applyModifier(ServerPlayer player,
                                      Holder<Attribute> attribute,
                                      ResourceLocation id,
                                      double amount,
                                      AttributeModifier.Operation op,
                                      boolean active) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst == null) {
            return;
        }
        inst.removeModifier(id);
        if (active) {
            inst.addTransientModifier(new AttributeModifier(id, amount, op));
        }
    }

    private static void applyLongxiangAttributes(ServerPlayer player, boolean active) {
        applyModifier(player, Attributes.MAX_HEALTH, MOD_LONGXIANG_HP, 10.0,
                AttributeModifier.Operation.ADD_VALUE, active);
        if (!active && player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
        applyModifier(player, Attributes.ATTACK_DAMAGE, MOD_LONGXIANG_ATK, 0.15,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, active);
        applyModifier(player, Attributes.ARMOR_TOUGHNESS, MOD_LONGXIANG_TOUGH, 4.0,
                AttributeModifier.Operation.ADD_VALUE, active);
        applyModifier(player, Attributes.KNOCKBACK_RESISTANCE, MOD_LONGXIANG_KB, 0.50,
                AttributeModifier.Operation.ADD_VALUE, active);
    }
}
