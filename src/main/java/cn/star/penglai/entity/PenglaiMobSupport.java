package cn.star.penglai.entity;

import cn.star.penglai.Penglai;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class PenglaiMobSupport {
    private static final double PARTICLE_CULL_DIST_SQR = 36.0 * 36.0;
    private static final Map<String, Optional<Item>> ITEM_CACHE = new ConcurrentHashMap<>();

    private static BiConsumer<ServerPlayer, String> saintBindHandler = (player, saintId) -> {
    };
    private static Consumer<ServerLevel> poolUnsealHandler = level -> {
    };
    private static Consumer<ServerLevel> palaceTrialClearHandler = level -> {
    };

    private PenglaiMobSupport() {
    }

    public static void setSaintBindHandler(BiConsumer<ServerPlayer, String> handler) {
        if (handler != null) {
            saintBindHandler = handler;
        }
    }

    public static void bindSaintToPlayer(ServerPlayer player, String saintId) {
        saintBindHandler.accept(player, saintId);
    }

    public static void setPoolUnsealHandler(Consumer<ServerLevel> handler) {
        if (handler != null) {
            poolUnsealHandler = handler;
        }
    }

    public static void notifyPoolUnsealed(ServerLevel level) {
        poolUnsealHandler.accept(level);
    }

    public static void setPalaceTrialClearHandler(Consumer<ServerLevel> handler) {
        if (handler != null) {
            palaceTrialClearHandler = handler;
        }
    }

    public static void notifyPalaceTrialCleared(ServerLevel level) {
        palaceTrialClearHandler.accept(level);
    }

    public static void dropItemById(Level level, Vec3 pos, String itemPath, int count) {
        if (level.isClientSide || count <= 0) {
            return;
        }
        Optional<Item> opt = resolveItem(itemPath);
        if (opt.isEmpty()) {
            return;
        }
        ItemStack stack = new ItemStack(opt.get(), count);
        ItemEntity entity = new ItemEntity(level, pos.x, pos.y + 0.35, pos.z, stack);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }

    private static Optional<Item> resolveItem(String itemPath) {
        return ITEM_CACHE.computeIfAbsent(itemPath, p -> BuiltInRegistries.ITEM.getOptional(Penglai.id(p)));
    }

    public static void dropItemByIdChance(Level level, Vec3 pos, String itemPath, int minCount, int maxCount, float chance) {
        if (level.isClientSide || level.random.nextFloat() >= chance) {
            return;
        }
        int count = minCount >= maxCount ? minCount : minCount + level.random.nextInt(maxCount - minCount + 1);
        dropItemById(level, pos, itemPath, count);
    }

    public static boolean isConceptSpellDamage(DamageSource source) {
        return source.is(DamageTypes.SONIC_BOOM);
    }

    public static boolean isRegularMagicDamage(DamageSource source) {
        return (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC))
                && !isConceptSpellDamage(source);
    }

    public static boolean isPhysicalWeaponDamage(DamageSource source) {
        return source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.TRIDENT);
    }

    public static float applyHalfArmorMagicDamage(LivingEntity target, DamageSource source, float rawDamage) {
        double armor = target.getAttributeValue(Attributes.ARMOR);
        double effectiveArmor = armor * 0.5;
        // 原版护甲减伤公式的半甲等效修正，确保术法/雷电兼顾打击感与防具价值
        double reduction = Math.min(0.80, effectiveArmor * 0.04);
        float finalDmg = (float) Math.max(1.0, rawDamage * (1.0 - reduction));
        target.hurt(source, finalDmg);
        return finalDmg;
    }

    public static boolean hasNearbyPlayer(ServerLevel level, Vec3 center, double maxDist) {
        double maxDistSqr = maxDist * maxDist;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center) <= maxDistSqr) {
                return true;
            }
        }
        return false;
    }

    public static List<LivingEntity> getNearbySurvivalPlayers(ServerLevel level, Vec3 center, double radius) {
        double radiusSqr = radius * radius;
        List<LivingEntity> result = null;
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isCreative() && !player.isSpectator()
                    && player.distanceToSqr(center) <= radiusSqr) {
                if (result == null) {
                    result = new ArrayList<>(4);
                }
                result.add(player);
            }
        }
        return result != null ? result : List.of();
    }

    public static void sendMessageNearby(ServerLevel level, Vec3 center, double radius, Component msg, boolean actionBar) {
        double radiusSqr = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center) <= radiusSqr) {
                player.displayClientMessage(msg, actionBar);
            }
        }
    }

    public static void spawnTelegraphRing(ServerLevel level, Vec3 center, double radius, int points, ParticleOptions particle) {
        // 默认 sendParticles 仅向 32 格内玩家发包，远处无人直接跳过
        if (!hasNearbyPlayer(level, center, 36.0 + radius)) {
            return;
        }
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0 * i) / points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            level.sendParticles(particle, x, center.y + 0.12, z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    public static void spawnTelegraphLine(ServerLevel level, Vec3 start, Vec3 end, int points, ParticleOptions particle) {
        if (!hasNearbyPlayer(level, start, 36.0) && !hasNearbyPlayer(level, end, 36.0)) {
            return;
        }
        for (int i = 0; i <= points; i++) {
            double t = (double) i / points;
            double x = start.x + (end.x - start.x) * t;
            double y = start.y + (end.y - start.y) * t;
            double z = start.z + (end.z - start.z) * t;
            level.sendParticles(particle, x, y + 0.18, z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    public static void spawnBurst(ServerLevel level, Vec3 center, ParticleOptions particle, int count, double spread) {
        if (!hasNearbyPlayer(level, center, 36.0)) {
            return;
        }
        level.sendParticles(particle, center.x, center.y + 0.6, center.z, count, spread, spread * 0.6, spread, 0.05);
    }

    public static void spawnDefaultHitFx(ServerLevel level, Vec3 pos) {
        if (!hasNearbyPlayer(level, pos, 36.0)) {
            return;
        }
        level.sendParticles(ParticleTypes.CRIT, pos.x, pos.y + 0.9, pos.z, 8, 0.35, 0.35, 0.35, 0.08);
    }

    public static boolean hasItemInHandsOrInventory(ServerPlayer player, String itemPath) {
        Optional<Item> opt = resolveItem(itemPath);
        if (opt.isEmpty()) {
            return false;
        }
        Item item = opt.get();
        if (player.getMainHandItem().is(item) || player.getOffhandItem().is(item)) {
            return true;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                return true;
            }
        }
        return false;
    }

    public static ResourceLocation safeId(String path) {
        return Penglai.id(path);
    }
}
