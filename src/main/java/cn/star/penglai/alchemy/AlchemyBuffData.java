package cn.star.penglai.alchemy;

import cn.star.penglai.Penglai;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntBiFunction;

public final class AlchemyBuffData {
    private static final ResourceLocation MOD_LONGXIANG_HP = Penglai.id("pill_longxiang_hp");
    private static final ResourceLocation MOD_LONGXIANG_ATK = Penglai.id("pill_longxiang_atk");
    private static final ResourceLocation MOD_LONGXIANG_TOUGH = Penglai.id("pill_longxiang_tough");
    private static final ResourceLocation MOD_LONGXIANG_KB = Penglai.id("pill_longxiang_kb");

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
        long julingExpireTick = 0L;
        long hujieExpireTick = 0L;
        int hujieShieldCharges = 0;
        boolean longxiangApplied = false;
        final Map<String, Integer> pityCounts = new HashMap<>();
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

    public static void activateNingshen(ServerPlayer player, int durationTicks) {
        state(player).ningshenExpireTick = player.level().getGameTime() + durationTicks;
        player.removeEffect(MobEffects.BLINDNESS);
        player.removeEffect(MobEffects.CONFUSION);
    }

    public static boolean isNingshenActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.ningshenExpireTick;
    }

    public static int getAlchemyBonusPercent(ServerPlayer player) {
        return isNingshenActive(player) ? 5 : 0;
    }

    public static double getCooldownReductionRatio(ServerPlayer player) {
        return isNingshenActive(player) ? 0.18 : 0.0;
    }

    public static void activateLongxiang(ServerPlayer player, int durationTicks) {
        State s = state(player);
        s.longxiangExpireTick = player.level().getGameTime() + durationTicks;
        applyLongxiangAttributes(player, true);
        s.longxiangApplied = true;
    }

    public static void activateJuling(ServerPlayer player, int durationTicks) {
        state(player).julingExpireTick = player.level().getGameTime() + durationTicks;
    }

    public static double getPassiveExpMultiplier(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return (s != null && player.level().getGameTime() < s.julingExpireTick) ? 1.5 : 1.0;
    }

    public static void activateHujie(ServerPlayer player, int durationTicks) {
        State s = state(player);
        s.hujieExpireTick = player.level().getGameTime() + durationTicks;
        s.hujieShieldCharges = 3;
    }

    public static boolean isHujieActive(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.hujieExpireTick;
    }

    public static float getTribulationDamageMultiplier(ServerPlayer player) {
        float mult = 1.0F;
        if (isHujieActive(player)) {
            mult *= 0.75F;
        }
        if (getPoeBuffTier(player) >= 3) {
            mult *= 0.85F;
        }
        return mult;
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
        if (now < s.ningshenExpireTick) {
            if (player.hasEffect(MobEffects.BLINDNESS)) {
                player.removeEffect(MobEffects.BLINDNESS);
            }
            if (player.hasEffect(MobEffects.CONFUSION)) {
                player.removeEffect(MobEffects.CONFUSION);
            }
        } else if (!s.longxiangApplied
                && now >= s.poeExpireTick
                && now >= s.julingExpireTick
                && now >= s.hujieExpireTick
                && s.pityCounts.isEmpty()) {
            STATES.remove(player.getUUID(), s);
        }
    }

    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (STATES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!isHujieActive(player)) {
            return;
        }
        String msgId = event.getSource().getMsgId();
        if (msgId.contains("lightning") || msgId.contains("magic") || msgId.contains("indirectMagic")) {
            float dmg = event.getAmount() * 0.75F;
            float shield = consumeHujieShield(player);
            event.setAmount(Math.max(0.0F, dmg - shield));
        }
    }

    private static void applyLongxiangAttributes(ServerPlayer player, boolean active) {
        AttributeInstance maxHp = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) {
            maxHp.removeModifier(MOD_LONGXIANG_HP);
            if (active) {
                maxHp.addTransientModifier(new AttributeModifier(MOD_LONGXIANG_HP, 10.0, AttributeModifier.Operation.ADD_VALUE));
            } else if (player.getHealth() > player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        }
        AttributeInstance atk = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atk != null) {
            atk.removeModifier(MOD_LONGXIANG_ATK);
            if (active) {
                atk.addTransientModifier(new AttributeModifier(MOD_LONGXIANG_ATK, 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
        AttributeInstance tough = player.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (tough != null) {
            tough.removeModifier(MOD_LONGXIANG_TOUGH);
            if (active) {
                tough.addTransientModifier(new AttributeModifier(MOD_LONGXIANG_TOUGH, 4.0, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        AttributeInstance kb = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kb != null) {
            kb.removeModifier(MOD_LONGXIANG_KB);
            if (active) {
                kb.addTransientModifier(new AttributeModifier(MOD_LONGXIANG_KB, 0.50, AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }
}
