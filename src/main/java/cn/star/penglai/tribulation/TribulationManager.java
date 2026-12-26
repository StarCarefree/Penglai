package cn.star.penglai.tribulation;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.AlchemyBuffData;
import cn.star.penglai.config.PenglaiConfig;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.equipment.AccessoryLookup;
import cn.star.penglai.equipment.PenglaiEquipmentItems;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TribulationManager {
    public enum Phase {
        GATHERING,
        WAVE_1_TO_3,
        WAVE_4_TO_6,
        WAVE_7_TO_9,
        ASCENDING
    }

    public static final double ARENA_RADIUS = 32.0;
    private static final double ARENA_RADIUS_SQR = ARENA_RADIUS * ARENA_RADIUS;
    private static final int OUT_OF_BOUNDS_LIMIT_TICKS = 60;
    private static final int WARNING_LEAD_TICKS = 24;
    private static final int WAVE_7_ALERT_TICK = 510;
    private static final int ASCEND_END_TICK = 740;
    private static final int SACRIFICE_DURATION_TICKS = 200;
    private static final float SACRIFICE_SHIELD_AMOUNT = 24.0F;
    private static final float SACRIFICE_DAMAGE_MULTIPLIER = 0.15F;

    private static final int[] WAVE_TICKS = {60, 140, 220, 300, 380, 460, 540, 620, 700};
    private static final float[] WAVE_RAW_DAMAGES = {14.0F, 16.0F, 18.0F, 22.0F, 26.0F, 32.0F, 44.0F, 54.0F, 78.0F};

    // 可由丹药/法宝模块写入的持久 NBT 过期时间键（单位：gameTime）
    public static final String NBT_ZIXIAO_WARD_EXPIRE = "penglai_zixiao_ward_expire";
    public static final String NBT_IMMORTAL_BELL_EXPIRE = "penglai_immortal_bell_expire";

    private static final Map<UUID, TribulationSession> ACTIVE = new ConcurrentHashMap<>();
    private static final Map<UUID, ListTag> SAVED_INVENTORIES = new ConcurrentHashMap<>();
    private static volatile Set<EntityType<?>> cachedXiantaiTypes;

    public static final class TribulationSession {
        private final UUID playerId;
        private final ResourceKey<Level> dimension;
        private final Vec3 center;
        private int elapsedTicks = 0;
        private int nextWarningIndex = 0;
        private int nextStrikeIndex = 0;
        private int outOfBoundsTicks = 0;
        private boolean alertWave7Sent = false;
        private boolean sacrificed = false;
        private long sacrificeExpireGameTime = 0L;
        private Phase phase = Phase.GATHERING;

        private TribulationSession(UUID playerId, ResourceKey<Level> dimension, Vec3 center) {
            this.playerId = playerId;
            this.dimension = dimension;
            this.center = center;
        }

        public Phase phase() {
            return phase;
        }

        public int elapsedTicks() {
            return elapsedTicks;
        }

        public int completedWaves() {
            return nextStrikeIndex;
        }

        public boolean hasSacrificed() {
            return sacrificed;
        }

        public Vec3 center() {
            return center;
        }
    }

    private TribulationManager() {
    }

    public static void registerForgeEvents(IEventBus forgeEventBus) {
        forgeEventBus.addListener(TribulationManager::onServerTickPost);
        // LOWEST 且不接收已取消事件，避免在涅槃造化丹/替劫化身免死前误判渡劫失败并残留背包快照
        forgeEventBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, false, TribulationManager::onLivingDeath);
        forgeEventBus.addListener(TribulationManager::onLivingDrops);
        forgeEventBus.addListener(TribulationManager::onPlayerClone);
        forgeEventBus.addListener(TribulationManager::onLivingUseTotem);
        forgeEventBus.addListener(TribulationManager::onPlayerLoggedOut);
        forgeEventBus.addListener(TribulationManager::onPlayerChangedDimension);
        forgeEventBus.addListener(TribulationManager::onServerStopping);
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        if (!ACTIVE.isEmpty() && event.getServer() != null) {
            for (UUID uuid : List.copyOf(ACTIVE.keySet())) {
                ServerPlayer sp = event.getServer().getPlayerList().getPlayer(uuid);
                if (sp != null && ACTIVE.remove(uuid) != null) {
                    CultivationService.applyTribulationResult(sp, false);
                }
            }
        }
        if (!SAVED_INVENTORIES.isEmpty() && event.getServer() != null) {
            for (Map.Entry<UUID, ListTag> entry : List.copyOf(SAVED_INVENTORIES.entrySet())) {
                ServerPlayer sp = event.getServer().getPlayerList().getPlayer(entry.getKey());
                if (sp != null) {
                    sp.getInventory().load(entry.getValue());
                }
            }
        }
        ACTIVE.clear();
        SAVED_INVENTORIES.clear();
        TranscendencePoolEvents.clearAllState();
    }

    public static boolean isInTribulation(UUID playerId) {
        return ACTIVE.containsKey(playerId);
    }

    public static TribulationSession getSession(UUID playerId) {
        return ACTIVE.get(playerId);
    }

    public static boolean startTribulation(ServerPlayer player) {
        if (ACTIVE.containsKey(player.getUUID())) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.tribulation.already_active"));
            return true;
        }

        CultivationData data = PenglaiAttachments.get(player);
        if (data.stage() != CultivationStage.XIANTAI_2) {
            return false;
        }
        if (data.tribulationWeaknessTicks() > 0) {
            int mins = Math.max(1, (data.tribulationWeaknessTicks() + 1199) / 1200);
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.tribulation.weakness_blocked", mins));
            return false;
        }
        if (data.exp() < CultivationStage.XIANTAI_2.requiredExp()) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.breakthrough.need_exp"));
            return false;
        }
        if (!(player.level() instanceof ServerLevel sl) || !sl.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.breakthrough.need_penglai"));
            return false;
        }
        if (data.spiritDensity() + 1e-6 < CultivationStage.XIANTAI_2.minSpiritDensityToAdvance()) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.breakthrough.need_spirit",
                            (int) Math.round(CultivationStage.XIANTAI_2.minSpiritDensityToAdvance() * 100.0)));
            return false;
        }
        if (!sl.canSeeSky(player.blockPosition())) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.tribulation.need_sky"));
            return false;
        }

        TribulationSession session = new TribulationSession(player.getUUID(), sl.dimension(), player.position());
        ACTIVE.put(player.getUUID(), session);

        sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.8F, 0.65F);
        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                Component.translatable("notice.penglai.tribulation.started"));
        return true;
    }

    // 仅供非生产 GameTestServer（未挂载自定义维度）执行渡劫状态机闭环实测
    public static boolean startTribulationForGameTest(ServerPlayer player) {
        if (!net.neoforged.neoforge.gametest.GameTestHooks.isGametestServer()) {
            throw new IllegalStateException("startTribulationForGameTest is restricted to GameTestServer");
        }
        if (ACTIVE.containsKey(player.getUUID())) {
            return true;
        }
        CultivationData data = PenglaiAttachments.get(player);
        if (data.stage() != CultivationStage.XIANTAI_2
                || data.tribulationWeaknessTicks() > 0
                || data.exp() < CultivationStage.XIANTAI_2.requiredExp()) {
            return false;
        }
        if (!(player.level() instanceof ServerLevel sl) || !sl.canSeeSky(player.blockPosition())) {
            return false;
        }
        ACTIVE.put(player.getUUID(), new TribulationSession(player.getUUID(), sl.dimension(), player.position()));
        return true;
    }

    public static void cancelForGameTest(UUID playerId) {
        if (!net.neoforged.neoforge.gametest.GameTestHooks.isGametestServer()) {
            throw new IllegalStateException("cancelForGameTest is restricted to GameTestServer");
        }
        ACTIVE.remove(playerId);
    }

    public static boolean trySacrificeBoundSaint(ServerPlayer player) {
        TribulationSession session = ACTIVE.get(player.getUUID());
        if (session == null || session.sacrificed) {
            return false;
        }
        CultivationData data = PenglaiAttachments.get(player);
        String saintId = data.boundSaintId();
        if (saintId == null || saintId.isEmpty()) {
            return false;
        }
        performSacrifice(player, session, data, false);
        return true;
    }

    private static void performSacrifice(ServerPlayer player, TribulationSession session, CultivationData data, boolean autoTriggered) {
        session.sacrificed = true;
        long gameTime = player.level().getGameTime();
        session.sacrificeExpireGameTime = gameTime + SACRIFICE_DURATION_TICKS;

        data.setBoundSaintId("");
        player.setHealth(player.getMaxHealth());
        // MC 1.21.1 MAX_ABSORPTION 默认为 0，须先施加 ABSORPTION 效果(VI级=24 HP)再设吸收值
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, SACRIFICE_DURATION_TICKS, 5, false, true));
        player.setAbsorptionAmount(Math.max(player.getAbsorptionAmount(), SACRIFICE_SHIELD_AMOUNT));
        player.removeEffect(MobEffects.WITHER);
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.removeEffect(MobEffects.BLINDNESS);
        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            data.setSlotCooldown(i, 0, 0);
        }
        CultivationService.sync(player, data);

        if (player.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    player.getX(), player.getY() + 1.3, player.getZ(),
                    64, 1.8, 2.2, 1.8, 0.18);
            sl.sendParticles(ParticleTypes.END_ROD,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    40, 2.0, 2.5, 2.0, 0.08);
            sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.5F, 0.85F);
        }

        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.BREAKTHROUGH,
                Component.translatable(autoTriggered
                        ? "notice.penglai.tribulation.sacrifice_auto"
                        : "notice.penglai.tribulation.sacrifice_manual"));
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        // 快照遍历避免 strikeWave 同步触发 LivingDeathEvent 修改 ACTIVE 时抛出 CME
        for (UUID playerId : List.copyOf(ACTIVE.keySet())) {
            TribulationSession session = ACTIVE.get(playerId);
            if (session == null) {
                continue;
            }
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(playerId);
            if (player == null || !player.isAlive()) {
                ACTIVE.remove(playerId, session);
                continue;
            }
            if (!(player.level() instanceof ServerLevel sl) || !sl.dimension().equals(session.dimension)) {
                if (ACTIVE.remove(playerId, session)) {
                    CultivationService.applyTribulationResult(player, false);
                }
                continue;
            }

            session.elapsedTicks++;
            updatePhase(session);

            double dx = player.getX() - session.center.x;
            double dz = player.getZ() - session.center.z;
            if (dx * dx + dz * dz > ARENA_RADIUS_SQR) {
                session.outOfBoundsTicks++;
                if (session.outOfBoundsTicks % 20 == 1) {
                    CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                            Component.translatable("notice.penglai.tribulation.out_of_bounds"));
                }
                if (session.outOfBoundsTicks >= OUT_OF_BOUNDS_LIMIT_TICKS) {
                    if (ACTIVE.remove(playerId, session)) {
                        CultivationService.applyTribulationResult(player, false);
                    }
                    continue;
                }
            } else {
                session.outOfBoundsTicks = 0;
            }

            if (session.elapsedTicks % 10 == 0 && session.phase != Phase.ASCENDING) {
                spawnArenaRingParticles(sl, session);
            }

            if (!session.alertWave7Sent && session.elapsedTicks >= WAVE_7_ALERT_TICK) {
                session.alertWave7Sent = true;
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.tribulation.wave7_warning"));
            }

            if (session.nextWarningIndex < WAVE_TICKS.length
                    && session.elapsedTicks >= WAVE_TICKS[session.nextWarningIndex] - WARNING_LEAD_TICKS) {
                int w = session.nextWarningIndex;
                spawnLightningEntity(sl, player.getX(), player.getY(), player.getZ(), WARNING_LEAD_TICKS, w, true, 2.6F + w * 0.25F);
                sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BEACON_AMBIENT, SoundSource.WEATHER, 1.1F, 0.7F + w * 0.05F);
                session.nextWarningIndex++;
            }

            if (session.nextStrikeIndex < WAVE_TICKS.length
                    && session.elapsedTicks >= WAVE_TICKS[session.nextStrikeIndex]) {
                int w = session.nextStrikeIndex;
                session.nextStrikeIndex++;
                strikeWave(sl, player, session, w);
                if (!player.isAlive()) {
                    ACTIVE.remove(playerId, session);
                    continue;
                }
            }

            if (session.elapsedTicks >= ASCEND_END_TICK) {
                if (ACTIVE.remove(playerId, session)) {
                    CultivationService.applyTribulationResult(player, true);
                }
            }
        }
    }

    private static void strikeWave(ServerLevel sl, ServerPlayer player, TribulationSession session, int waveIndex) {
        float radius = 2.6F + waveIndex * 0.28F;
        spawnLightningEntity(sl, player.getX(), player.getY(), player.getZ(), 18, waveIndex, false, radius);

        sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2.0F, 0.6F + waveIndex * 0.04F);
        sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 2.0F, 0.55F);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                player.getX(), player.getY() + 1.0, player.getZ(),
                36, 1.2, 2.4, 1.2, 0.25);

        float raw = WAVE_RAW_DAMAGES[waveIndex] * (float) PenglaiConfig.tribulationDamageScale;
        int extraXiantai = countExtraXiantaiUnits(sl, player, session.center);
        if (extraXiantai > 0) {
            float penalty = (float) Math.pow(2.0, Math.min(4, extraXiantai));
            raw *= penalty;
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.tribulation.interference", extraXiantai));
        }

        CultivationData data = PenglaiAttachments.get(player);
        long gameTime = sl.getGameTime();
        float dmg = applyMitigation(player, data, session, gameTime, raw);
        float previewShield = AlchemyBuffData.peekHujieShield(player);
        float previewDmg = Math.max(0.0F, dmg - previewShield);
        // 常驻青冥仙钟 12% 减伤由 EquipmentCombatEvents 在 LivingIncomingDamageEvent 中统一结算
        float passiveBellFactor = AccessoryLookup.hasAccessory(player, PenglaiEquipmentItems.QINGMING_IMMORTAL_BELL.get()) ? 0.88F : 1.0F;

        float absorption = player.getAbsorptionAmount();
        float hpLoss = Math.max(0.0F, previewDmg - absorption) * passiveBellFactor;

        // 致命雷劫瞬间自动触发虚神术仙二圣药献祭保底，防止手抖或延迟导致白给
        if (hpLoss >= player.getHealth() && !session.sacrificed && !data.boundSaintId().isEmpty()) {
            performSacrifice(player, session, data, true);
            dmg = applyMitigation(player, data, session, gameTime, raw);
            absorption = player.getAbsorptionAmount();
        }

        float consumedShield = AlchemyBuffData.consumeHujieShield(player);
        float afterShield = Math.max(0.0F, dmg - consumedShield);
        float finalHpLoss = Math.max(0.0F, afterShield - absorption);

        player.setAbsorptionAmount(Math.max(0.0F, absorption - afterShield));
        if (finalHpLoss > 0.0F) {
            player.hurt(sl.damageSources().fellOutOfWorld(), finalHpLoss);
        }

        if (player.isAlive()) {
            AlchemyBuffData.onTribulationBoltHit(player);
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable("notice.penglai.tribulation.wave_cleared", waveIndex + 1));
        }
    }

    private static float applyMitigation(ServerPlayer player,
                                         CultivationData data,
                                         TribulationSession session,
                                         long gameTime,
                                         float raw) {
        // outOfWorld 伤害绕过 AlchemyBuffData 的伤害事件过滤，须在此显式结算丹药减伤并避免重复叠乘
        float dmg = raw * AlchemyBuffData.getTribulationDamageMultiplier(player);
        if (data.activePoeBuffTier(gameTime) >= 3 && AlchemyBuffData.getPoeBuffTier(player) < 3) {
            dmg *= 0.85F;
        }
        if (!AlchemyBuffData.isHujieActive(player)
                && player.getPersistentData().getLong(NBT_ZIXIAO_WARD_EXPIRE) > gameTime) {
            dmg *= 0.75F;
        }
        double bellActiveMult = AccessoryLookup.getTribulationLightningMultiplier(player);
        if (bellActiveMult < 1.0) {
            dmg *= (float) bellActiveMult;
        } else if (player.getPersistentData().getLong(NBT_IMMORTAL_BELL_EXPIRE) > gameTime) {
            dmg *= 0.65F;
        }
        if (session.sacrificed && session.sacrificeExpireGameTime > gameTime) {
            dmg *= SACRIFICE_DAMAGE_MULTIPLIER;
        }
        return Math.max(0.0F, dmg);
    }

    private static Set<EntityType<?>> getXiantaiBossTypes() {
        Set<EntityType<?>> types = cachedXiantaiTypes;
        if (types != null) {
            return types;
        }
        Set<EntityType<?>> built = new HashSet<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (key != null && Penglai.MODID.equals(key.getNamespace())) {
                String path = key.getPath();
                if (path.contains("shengyao") || path.equals("zhenlong_boss") || path.equals("zhenlong_dragon_form")) {
                    built.add(type);
                }
            }
        }
        cachedXiantaiTypes = Set.copyOf(built);
        return cachedXiantaiTypes;
    }

    private static int countExtraXiantaiUnits(ServerLevel sl, ServerPlayer owner, Vec3 center) {
        AABB box = new AABB(
                center.x - ARENA_RADIUS, center.y - 24.0, center.z - ARENA_RADIUS,
                center.x + ARENA_RADIUS, center.y + 32.0, center.z + ARENA_RADIUS
        );
        Set<EntityType<?>> xiantaiTypes = getXiantaiBossTypes();
        UUID ownerId = owner.getUUID();
        int count = 0;
        List<LivingEntity> entities = sl.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
        for (LivingEntity e : entities) {
            if (e.getUUID().equals(ownerId)) {
                continue;
            }
            if (e instanceof ServerPlayer other) {
                if (PenglaiAttachments.get(other).stageIndex() >= CultivationStage.XIANTAI_1.index()) {
                    count++;
                }
            } else if (xiantaiTypes.contains(e.getType())) {
                count++;
            }
        }
        return count;
    }

    private static void spawnLightningEntity(ServerLevel sl, double x, double y, double z,
                                             int duration, int waveIndex, boolean warning, float radius) {
        TribulationLightningEntity entity = PenglaiTribulationEntities.TRIBULATION_LIGHTNING.get().create(sl);
        if (entity == null) {
            return;
        }
        entity.moveTo(x, y, z, 0.0F, 0.0F);
        entity.configure(duration, waveIndex, warning, radius);
        sl.addFreshEntity(entity);
    }

    private static void spawnArenaRingParticles(ServerLevel sl, TribulationSession session) {
        int points = 24;
        double y = session.center.y + 0.3;
        for (int i = 0; i < points; i++) {
            double angle = (i * Math.PI * 2.0) / points + session.elapsedTicks * 0.02;
            double px = session.center.x + Math.cos(angle) * ARENA_RADIUS;
            double pz = session.center.z + Math.sin(angle) * ARENA_RADIUS;
            sl.sendParticles(ParticleTypes.WITCH, px, y, pz, 1, 0.0, 0.2, 0.0, 0.01);
        }
    }

    private static void updatePhase(TribulationSession session) {
        if (session.elapsedTicks < WAVE_TICKS[0]) {
            session.phase = Phase.GATHERING;
        } else if (session.elapsedTicks <= WAVE_TICKS[2]) {
            session.phase = Phase.WAVE_1_TO_3;
        } else if (session.elapsedTicks <= WAVE_TICKS[5]) {
            session.phase = Phase.WAVE_4_TO_6;
        } else if (session.elapsedTicks <= WAVE_TICKS[8]) {
            session.phase = Phase.WAVE_7_TO_9;
        } else {
            session.phase = Phase.ASCENDING;
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (ACTIVE.remove(player.getUUID()) != null) {
            if (player.level() instanceof ServerLevel sl
                    && !sl.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
                SAVED_INVENTORIES.put(player.getUUID(), player.getInventory().save(new ListTag()));
            }
            CultivationService.applyTribulationResult(player, false);
        }
    }

    private static void onLivingDrops(LivingDropsEvent event) {
        if (SAVED_INVENTORIES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (SAVED_INVENTORIES.containsKey(player.getUUID())) {
            event.setCanceled(true);
        }
    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath() || SAVED_INVENTORIES.isEmpty()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer newPlayer) {
            ListTag saved = SAVED_INVENTORIES.remove(newPlayer.getUUID());
            if (saved != null) {
                newPlayer.getInventory().load(saved);
            }
        }
    }

    private static void onLivingUseTotem(LivingUseTotemEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!ACTIVE.containsKey(player.getUUID())) {
            return;
        }
        // 不死图腾在紫霄神雷下直接崩碎失效，防止绕过斩道生死线
        InteractionHand hand = event.getHandHolding();
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.TOTEM_OF_UNDYING)) {
            stack.shrink(1);
        }
        event.setCanceled(true);
        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                Component.translatable("notice.penglai.tribulation.totem_shattered"));
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        TranscendencePoolEvents.clearPlayerState(player.getUUID());
        if (player instanceof ServerPlayer sp) {
            if (ACTIVE.remove(sp.getUUID()) != null) {
                CultivationService.applyTribulationResult(sp, false);
            }
            ListTag saved = SAVED_INVENTORIES.remove(sp.getUUID());
            if (saved != null) {
                sp.getInventory().load(saved);
            }
        }
    }

    private static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && ACTIVE.remove(sp.getUUID()) != null) {
            CultivationService.applyTribulationResult(sp, false);
        }
    }
}
