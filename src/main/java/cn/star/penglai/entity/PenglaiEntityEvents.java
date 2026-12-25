package cn.star.penglai.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.combat.refining.RefiningManager;
import cn.star.penglai.entity.immortal.ImmortalHerbMobEntity;
import cn.star.penglai.entity.saint.ZhenlongBossEntity;
import cn.star.penglai.entity.spirit.SpiritHerbMobEntity;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PenglaiEntityEvents {
    private static final int SPAWN_STAGGER_INTERVAL_TICKS = 20;
    private static final int SPAWN_BUCKET_COUNT = 6;
    private static final int LANDMARK_STEP_TICKS = 40;
    private static final int LANDMARK_SLOT_COUNT = 6;
    private static final long ZHENLONG_RESPAWN_TICKS = 72000L;
    private static final long BOSS_RESPAWN_TICKS = 24000L;
    private static final double GARDEN_MIN_R_SQR = PenglaiRingGeometry.HERB_GARDEN_MIN_R * PenglaiRingGeometry.HERB_GARDEN_MIN_R;
    private static final double GARDEN_MAX_R_SQR = PenglaiRingGeometry.HERB_GARDEN_MAX_R * PenglaiRingGeometry.HERB_GARDEN_MAX_R;

    private static final Map<EntityType<?>, Long> BOSS_RESPAWN_READY_TICK = new ConcurrentHashMap<>();
    private static volatile Item cachedIncenseItem;
    private static volatile boolean incenseResolved;

    private PenglaiEntityEvents() {
    }

    public static void registerForgeEvents(IEventBus forgeBus) {
        RefiningManager.registerForgeEvents(forgeBus);
        forgeBus.addListener(PenglaiEntityEvents::onLevelTick);
        forgeBus.addListener(PenglaiEntityEvents::onRightClickItem);
        forgeBus.addListener(PenglaiEntityEvents::onBossDeath);
        forgeBus.addListener(PenglaiEntityEvents::onServerStopping);
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        BOSS_RESPAWN_READY_TICK.clear();
    }

    public static void markBossDefeated(PenglaiBossEntity boss) {
        if (!(boss.level() instanceof ServerLevel level)) {
            return;
        }
        long delay = boss instanceof ZhenlongBossEntity ? ZHENLONG_RESPAWN_TICKS : BOSS_RESPAWN_TICKS;
        BOSS_RESPAWN_READY_TICK.put(boss.getType(), level.getGameTime() + delay);
    }

    private static void onBossDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof PenglaiBossEntity boss) {
            markBossDefeated(boss);
        }
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!level.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            return;
        }
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }
        long time = level.getGameTime();
        if (time % SPAWN_STAGGER_INTERVAL_TICKS == 0) {
            int bucket = (int) ((time / SPAWN_STAGGER_INTERVAL_TICKS) % SPAWN_BUCKET_COUNT);
            tickWildHerbSpawns(level, players, bucket);
        }
        if (time % LANDMARK_STEP_TICKS == 0) {
            int slot = (int) ((time / LANDMARK_STEP_TICKS) % LANDMARK_SLOT_COUNT);
            ensureLandmarkGuardianSlot(level, slot);
            if (slot == 0) {
                ensureGardenGuardians(level, players);
            }
        }
    }

    private static void tickWildHerbSpawns(ServerLevel level, List<ServerPlayer> players, int bucket) {
        RandomSource random = level.random;
        for (ServerPlayer player : players) {
            if (player.isSpectator() || Math.floorMod(player.getId(), SPAWN_BUCKET_COUNT) != bucket) {
                continue;
            }
            double px = player.getX();
            double pz = player.getZ();
            PenglaiRingGeometry.RingZone zone = PenglaiRingGeometry.getRingZone(px, pz);
            if (zone == PenglaiRingGeometry.RingZone.OUTER_SEA || zone == PenglaiRingGeometry.RingZone.INNER_SEA
                    || zone == PenglaiRingGeometry.RingZone.ENDLESS_SEA) {
                continue;
            }

            double py = player.getY();
            AABB nearbyBox = new AABB(px - 44.0, py - 24.0, pz - 44.0, px + 44.0, py + 24.0, pz + 44.0);
            int existing = level.getEntitiesOfClass(Mob.class, nearbyBox,
                    e -> e instanceof SpiritHerbMobEntity || e instanceof ImmortalHerbMobEntity).size();
            if (existing >= 7) {
                continue;
            }

            int dx = random.nextIntBetweenInclusive(-32, 32);
            int dz = random.nextIntBetweenInclusive(-32, 32);
            if (dx * dx + dz * dz < 14 * 14) {
                continue;
            }
            int x = player.getBlockX() + dx;
            int z = player.getBlockZ() + dz;
            if (!level.isLoaded(new BlockPos(x, 64, z))) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y <= PenglaiRingGeometry.SEA_LEVEL) {
                continue;
            }

            if (zone == PenglaiRingGeometry.RingZone.OUTER_RING) {
                spawnRandomSpiritHerb(level, x + 0.5, y, z + 0.5, Math.hypot(px, pz));
            } else if (zone == PenglaiRingGeometry.RingZone.INNER_RING) {
                if (random.nextFloat() < 0.65F) {
                    spawnRandomImmortalHerb(level, x + 0.5, y, z + 0.5);
                } else {
                    spawnRandomSpiritHerb(level, x + 0.5, y, z + 0.5, Math.hypot(px, pz));
                }
            } else if (zone == PenglaiRingGeometry.RingZone.CORE_ISLE && random.nextFloat() < 0.35F) {
                spawnRandomImmortalHerb(level, x + 0.5, y, z + 0.5);
            }
        }
    }

    private static void spawnRandomSpiritHerb(ServerLevel level, double x, double y, double z, double r) {
        SpiritHerbMobEntity.Species[] all = SpiritHerbMobEntity.Species.values();
        int maxTier = r < 1750.0 ? 3 : (r < 2250.0 ? 2 : 1);
        SpiritHerbMobEntity.Species chosen = all[level.random.nextInt(all.length)];
        if (chosen.tier > maxTier) {
            chosen = all[level.random.nextInt(4)];
        }
        SpiritHerbMobEntity mob = PenglaiEntities.SPIRIT_HERBS.get(chosen).get().create(level);
        if (mob != null) {
            mob.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(mob);
        }
    }

    private static void spawnRandomImmortalHerb(ServerLevel level, double x, double y, double z) {
        ImmortalHerbMobEntity.Lineage[] all = ImmortalHerbMobEntity.Lineage.values();
        ImmortalHerbMobEntity.Lineage chosen = all[level.random.nextInt(all.length)];
        ImmortalHerbMobEntity mob = PenglaiEntities.IMMORTAL_HERBS.get(chosen).get().create(level);
        if (mob != null) {
            mob.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.NATURAL, null);
            level.addFreshEntity(mob);
        }
    }

    private static void ensureLandmarkGuardianSlot(ServerLevel level, int slot) {
        switch (slot) {
            case 0 -> ensureUniqueBossNear(level,
                    PenglaiRingGeometry.POOL_CENTER_X + 0.5,
                    PenglaiRingGeometry.POOL_PLATFORM_Y + 1.0,
                    PenglaiRingGeometry.POOL_CENTER_Z + 0.5,
                    false, 40.0, PenglaiEntities.WUSHANG_SHENGYAO.get());
            case 1 -> ensureUniqueBossNear(level,
                    PenglaiRingGeometry.PALACE_CENTER_X + 0.5,
                    PenglaiRingGeometry.PALACE_PLATFORM_Y + 8.0,
                    PenglaiRingGeometry.PALACE_CENTER_Z - 42.0,
                    false, 64.0, PenglaiEntities.ZHENLONG_BOSS.get());
            case 2 -> ensureUniqueBossNear(level, 180.5, 64.0, -180.5, true, 96.0, PenglaiEntities.QILIN_SHENGYAO.get());
            case 3 -> ensureUniqueBossNear(level, 0.5, 64.0, 220.5, true, 96.0, PenglaiEntities.PUTI_SHENGYAO.get());
            case 4 -> ensureUniqueBossNear(level, -140.5, 64.0, -190.5, true, 96.0, PenglaiEntities.YUTU_SHENGYAO.get());
            case 5 -> ensureUniqueBossNear(level, -20.5, 64.0, 40.5, true, 160.0, PenglaiEntities.SHENLIU_SHENGYAO.get());
            default -> {
            }
        }
    }

    private static void ensureGardenGuardians(ServerLevel level, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            double px = player.getX();
            double pz = player.getZ();
            double rSq = px * px + pz * pz;
            if (rSq >= GARDEN_MIN_R_SQR && rSq <= GARDEN_MAX_R_SQR) {
                if (level.random.nextFloat() >= 0.08F) {
                    continue;
                }
                double py = player.getY();
                AABB box = new AABB(px - 56.0, py - 28.0, pz - 56.0, px + 56.0, py + 28.0, pz + 56.0);
                boolean hasGardenGuard = !level.getEntitiesOfClass(Mob.class, box,
                        e -> e.getType() == PenglaiEntities.QIANHE_XIANYAO.get()
                                || e.getType() == PenglaiEntities.SHENHUANG_XIANYAO.get()).isEmpty();
                if (!hasGardenGuard) {
                    int gx = player.getBlockX() + level.random.nextIntBetweenInclusive(-24, 24);
                    int gz = player.getBlockZ() + level.random.nextIntBetweenInclusive(-24, 24);
                    if (level.isLoaded(new BlockPos(gx, 64, gz))) {
                        int gy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, gx, gz);
                        if (gy > PenglaiRingGeometry.SEA_LEVEL) {
                            EntityType<? extends Mob> guardType = level.random.nextBoolean()
                                    ? PenglaiEntities.QIANHE_XIANYAO.get()
                                    : PenglaiEntities.SHENHUANG_XIANYAO.get();
                            Mob guard = guardType.create(level);
                            if (guard != null) {
                                guard.moveTo(gx + 0.5, gy, gz + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
                                level.addFreshEntity(guard);
                            }
                        }
                    }
                }
            }
        }
    }

    private static <T extends Mob> void ensureUniqueBossNear(ServerLevel level,
                                                             double x, double y, double z,
                                                             boolean useHeightmap,
                                                             double checkRadius,
                                                             EntityType<T> type) {
        Long readyTick = BOSS_RESPAWN_READY_TICK.get(type);
        if (readyTick != null) {
            if (level.getGameTime() < readyTick) {
                return;
            }
            BOSS_RESPAWN_READY_TICK.remove(type, readyTick);
        }
        BlockPos pos = BlockPos.containing(x, Math.max(64.0, y), z);
        if (!level.isLoaded(pos)) {
            return;
        }
        // 先判断附近有无玩家再查大范围 AABB，避免无人区域空扫
        if (level.getNearestPlayer(x, y, z, 80.0, false) == null) {
            return;
        }
        double spawnY = useHeightmap
                ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ())
                : y;
        AABB box = new AABB(x - checkRadius, spawnY - 48, z - checkRadius, x + checkRadius, spawnY + 48, z + checkRadius);
        if (!level.getEntities(type, box, e -> true).isEmpty()) {
            return;
        }
        T boss = type.create(level);
        if (boss != null) {
            boss.moveTo(x, Math.max(PenglaiRingGeometry.SEA_LEVEL + 1, spawnY), z, 0.0F, 0.0F);
            level.addFreshEntity(boss);
        }
    }

    private static Item getIncenseItem() {
        if (!incenseResolved) {
            cachedIncenseItem = BuiltInRegistries.ITEM.getOptional(Penglai.id("saint_summon_incense")).orElse(null);
            incenseResolved = true;
        }
        return cachedIncenseItem;
    }

    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Item incense = getIncenseItem();
        if (incense == null || !event.getItemStack().is(incense)) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!level.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            return;
        }
        double dx = event.getEntity().getX() - PenglaiRingGeometry.PALACE_CENTER_X;
        double dz = event.getEntity().getZ() - PenglaiRingGeometry.PALACE_CENTER_Z;
        if (dx * dx + dz * dz > 96.0 * 96.0) {
            return;
        }
        AABB box = new AABB(PenglaiRingGeometry.PALACE_CENTER_X - 80, 60, PenglaiRingGeometry.PALACE_CENTER_Z - 90,
                PenglaiRingGeometry.PALACE_CENTER_X + 80, 160, PenglaiRingGeometry.PALACE_CENTER_Z + 80);
        if (!level.getEntitiesOfClass(ZhenlongBossEntity.class, box).isEmpty()) {
            return;
        }
        ZhenlongBossEntity boss = PenglaiEntities.ZHENLONG_BOSS.get().create(level);
        if (boss != null) {
            boss.moveTo(PenglaiRingGeometry.PALACE_CENTER_X + 0.5, PenglaiRingGeometry.PALACE_PLATFORM_Y + 8.0,
                    PenglaiRingGeometry.PALACE_CENTER_Z - 42.0, 0.0F, 0.0F);
            level.addFreshEntity(boss);
            if (!event.getEntity().getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.playSound(null, boss.getX(), boss.getY(), boss.getZ(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.4F, 0.9F);
            event.getEntity().displayClientMessage(Component.translatable("message.penglai.zhenlong.summoned"), false);
        }
    }
}
