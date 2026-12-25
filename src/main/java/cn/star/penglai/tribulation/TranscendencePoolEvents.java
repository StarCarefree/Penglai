package cn.star.penglai.tribulation;

import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.entity.PenglaiEntities;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TranscendencePoolEvents {
    private static final double POOL_WATER_RADIUS = 5.5;
    private static final double POOL_WATER_RADIUS_SQR = POOL_WATER_RADIUS * POOL_WATER_RADIUS;
    private static final double GUARD_CHECK_RADIUS = 48.0;
    private static final int FIRST_POOL_REQUIRED_TICKS = 40;
    private static final long GUARD_CACHE_TICKS = 20L;
    private static final AABB POOL_GUARD_BOX = new AABB(
            PenglaiRingGeometry.POOL_CENTER_X - GUARD_CHECK_RADIUS,
            PenglaiRingGeometry.POOL_PLATFORM_Y - 24.0,
            PenglaiRingGeometry.POOL_CENTER_Z - GUARD_CHECK_RADIUS,
            PenglaiRingGeometry.POOL_CENTER_X + GUARD_CHECK_RADIUS,
            PenglaiRingGeometry.POOL_PLATFORM_Y + 32.0,
            PenglaiRingGeometry.POOL_CENTER_Z + GUARD_CHECK_RADIUS
    );

    private static final Map<UUID, Integer> IMMERSION_TICKS = new HashMap<>();
    private static final Map<UUID, Long> LAST_SEALED_NOTICE_TICK = new HashMap<>();
    private static ResourceKey<Level> cachedGuardDim = null;
    private static long cachedGuardTick = Long.MIN_VALUE;
    private static boolean cachedGuardAlive = false;

    private TranscendencePoolEvents() {
    }

    public static void registerForgeEvents(IEventBus forgeEventBus) {
        forgeEventBus.addListener(TranscendencePoolEvents::onPlayerTickPost);
        forgeEventBus.addListener(TranscendencePoolEvents::onLivingDeath);
        forgeEventBus.addListener(TranscendencePoolEvents::onEntityJoinLevel);
    }

    public static void invalidateGuardCache() {
        cachedGuardDim = null;
        cachedGuardTick = Long.MIN_VALUE;
        cachedGuardAlive = false;
    }

    private static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity().getType() == PenglaiEntities.WUSHANG_SHENGYAO.get()) {
            invalidateGuardCache();
        }
    }

    public static boolean isInPoolWater(ServerPlayer player) {
        if (!player.level().dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            return false;
        }
        double dx = player.getX() - PenglaiRingGeometry.POOL_CENTER_X;
        double dz = player.getZ() - PenglaiRingGeometry.POOL_CENTER_Z;
        if (dx * dx + dz * dz > POOL_WATER_RADIUS_SQR) {
            return false;
        }
        double y = player.getY();
        if (y < PenglaiRingGeometry.POOL_PLATFORM_Y - 1.5 || y > PenglaiRingGeometry.POOL_PLATFORM_Y + 1.5) {
            return false;
        }
        BlockPos pos = player.blockPosition();
        return player.level().getBlockState(pos).is(Blocks.WATER)
                || player.level().getBlockState(pos.below()).is(Blocks.WATER);
    }

    public static boolean isPoolUnsealed(ServerLevel level) {
        return PenglaiWorldStateSavedData.get(level).isPoolUnsealed() && !hasLivingWushangNearPool(level);
    }

    public static void unsealPool(ServerLevel level) {
        PenglaiWorldStateSavedData.get(level).unsealPool(level.getGameTime());
    }

    public static boolean isInUnsealedPool(ServerPlayer player) {
        if (!isInPoolWater(player)) {
            return false;
        }
        if (!(player.level() instanceof ServerLevel sl)) {
            return false;
        }
        return PenglaiWorldStateSavedData.get(sl).isPoolUnsealed() && !hasLivingWushangNearPool(sl);
    }

    private static boolean hasLivingWushangNearPool(ServerLevel level) {
        ServerLevel checkLevel = level.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)
                ? level
                : level.getServer().getLevel(PenglaiDimensions.PENGLAI_LEVEL);
        if (checkLevel == null) {
            checkLevel = level;
        }
        long now = checkLevel.getGameTime();
        if (checkLevel.dimension().equals(cachedGuardDim)
                && now >= cachedGuardTick && now - cachedGuardTick < GUARD_CACHE_TICKS) {
            return cachedGuardAlive;
        }
        boolean alive = !checkLevel.getEntities(
                PenglaiEntities.WUSHANG_SHENGYAO.get(),
                POOL_GUARD_BOX,
                Entity::isAlive
        ).isEmpty();
        cachedGuardDim = checkLevel.dimension();
        cachedGuardTick = now;
        cachedGuardAlive = alive;
        return alive;
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        Entity entity = event.getEntity();
        if (entity.getType() != PenglaiEntities.WUSHANG_SHENGYAO.get()) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel sl)) {
            return;
        }
        if (!sl.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            return;
        }
        double dx = entity.getX() - PenglaiRingGeometry.POOL_CENTER_X;
        double dz = entity.getZ() - PenglaiRingGeometry.POOL_CENTER_Z;
        if (dx * dx + dz * dz > 72.0 * 72.0) {
            return;
        }
        cachedGuardTick = Long.MIN_VALUE;
        cachedGuardAlive = false;
        PenglaiWorldStateSavedData state = PenglaiWorldStateSavedData.get(sl);
        if (!state.isPoolUnsealed()) {
            state.unsealPool(sl.getGameTime());
            sl.playSound(null, PenglaiRingGeometry.POOL_CENTER_X, PenglaiRingGeometry.POOL_PLATFORM_Y,
                    PenglaiRingGeometry.POOL_CENTER_Z, SoundEvents.BEACON_ACTIVATE, SoundSource.AMBIENT, 1.4F, 1.15F);
            sl.sendParticles(ParticleTypes.END_ROD,
                    PenglaiRingGeometry.POOL_CENTER_X + 0.5,
                    PenglaiRingGeometry.POOL_PLATFORM_Y + 1.5,
                    PenglaiRingGeometry.POOL_CENTER_Z + 0.5,
                    48, 3.0, 2.0, 3.0, 0.05);
            for (ServerPlayer player : sl.players()) {
                if (player.distanceToSqr(PenglaiRingGeometry.POOL_CENTER_X,
                        PenglaiRingGeometry.POOL_PLATFORM_Y, PenglaiRingGeometry.POOL_CENTER_Z) <= 96.0 * 96.0) {
                    CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK,
                            Component.translatable("notice.penglai.pool.unsealed"));
                }
            }
        }
    }

    private static void onPlayerTickPost(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel sl)) {
            return;
        }
        UUID id = player.getUUID();
        if (!isInPoolWater(player)) {
            IMMERSION_TICKS.remove(id);
            return;
        }

        PenglaiWorldStateSavedData state = PenglaiWorldStateSavedData.get(sl);
        boolean wushangAlive = hasLivingWushangNearPool(sl);
        if (wushangAlive || !state.isPoolUnsealed()) {
            IMMERSION_TICKS.remove(id);
            long gameTime = sl.getGameTime();
            long last = LAST_SEALED_NOTICE_TICK.getOrDefault(id, -200L);
            if (gameTime - last >= 100L) {
                LAST_SEALED_NOTICE_TICK.put(id, gameTime);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable(wushangAlive
                                ? "notice.penglai.pool.sealed_by_wushang"
                                : "notice.penglai.pool.sealed_locked"));
            }
            if (sl.getGameTime() % 10 == 0) {
                sl.sendParticles(ParticleTypes.CRIMSON_SPORE,
                        player.getX(), player.getY() + 0.4, player.getZ(),
                        4, 0.8, 0.2, 0.8, 0.01);
            }
            return;
        }

        CultivationData data = PenglaiAttachments.get(player);
        if (data.firstPoolUsed()) {
            IMMERSION_TICKS.remove(id);
            return;
        }

        int ticks = IMMERSION_TICKS.getOrDefault(id, 0) + 1;
        IMMERSION_TICKS.put(id, ticks);

        if (ticks % 4 == 0) {
            sl.sendParticles(ParticleTypes.END_ROD,
                    player.getX(), player.getY() + 0.2 + (ticks / 40.0) * 2.2, player.getZ(),
                    5, 0.6, 0.2, 0.6, 0.02);
        }
        if (ticks >= FIRST_POOL_REQUIRED_TICKS) {
            IMMERSION_TICKS.remove(id);
            spawnPillarEffect(sl, player);
            CultivationService.triggerPoolBreakthroughBonus(player);
        }
    }

    private static void spawnPillarEffect(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 16; i++) {
            level.sendParticles(ParticleTypes.END_ROD,
                    player.getX(), player.getY() + i * 0.75, player.getZ(),
                    6, 0.45, 0.2, 0.45, 0.03);
        }
        level.sendParticles(ParticleTypes.GLOW,
                player.getX(), player.getY() + 1.5, player.getZ(),
                24, 1.0, 1.5, 1.0, 0.04);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.2F, 1.3F);
    }

    public static void clearPlayerState(UUID uuid) {
        IMMERSION_TICKS.remove(uuid);
        LAST_SEALED_NOTICE_TICK.remove(uuid);
    }

    public static void clearAllState() {
        IMMERSION_TICKS.clear();
        LAST_SEALED_NOTICE_TICK.clear();
        invalidateGuardCache();
    }
}
