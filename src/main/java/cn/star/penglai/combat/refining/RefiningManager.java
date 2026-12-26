package cn.star.penglai.combat.refining;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.AlchemyBuffData;
import cn.star.penglai.art.ArtCombatEvents;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.cultivation.PenglaiAttachments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RefiningManager {
    private static final int PRUNE_INTERVAL_TICKS = 1200;

    private static final Map<UUID, RefiningState> ACTIVE_BY_PLAYER = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PLAYER_IMMUNE_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> CASTER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> CASTER_STUNNED_UNTIL = new ConcurrentHashMap<>();
    private static volatile Item cachedBixieTalisman;
    private static volatile boolean bixieResolved;

    private RefiningManager() {
    }

    public static void registerForgeEvents(IEventBus forgeBus) {
        forgeBus.addListener(RefiningManager::onPlayerTick);
        forgeBus.addListener(RefiningManager::onServerTick);
        forgeBus.addListener(RefiningManager::onLivingDamagePre);
        forgeBus.addListener(RefiningManager::onLivingDeath);
        forgeBus.addListener(RefiningManager::onEntityLeaveLevel);
        forgeBus.addListener(RefiningManager::onPlayerLoggedOut);
        forgeBus.addListener(RefiningManager::onServerStopping);
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE_BY_PLAYER.clear();
        PLAYER_IMMUNE_UNTIL.clear();
        CASTER_COOLDOWN_UNTIL.clear();
        CASTER_STUNNED_UNTIL.clear();
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % PRUNE_INTERVAL_TICKS != 0) {
            return;
        }
        if (PLAYER_IMMUNE_UNTIL.isEmpty() && CASTER_COOLDOWN_UNTIL.isEmpty() && CASTER_STUNNED_UNTIL.isEmpty()) {
            return;
        }
        long now = event.getServer().overworld().getGameTime();
        PLAYER_IMMUNE_UNTIL.entrySet().removeIf(e -> now >= e.getValue());
        CASTER_COOLDOWN_UNTIL.entrySet().removeIf(e -> now >= e.getValue());
        CASTER_STUNNED_UNTIL.entrySet().removeIf(e -> now >= e.getValue());
    }

    private static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        Entity entity = event.getEntity();
        Entity.RemovalReason reason = entity.getRemovalReason();
        if (reason == null || !reason.shouldDestroy()) {
            return;
        }
        UUID id = entity.getUUID();
        CASTER_COOLDOWN_UNTIL.remove(id);
        CASTER_STUNNED_UNTIL.remove(id);
    }

    public static boolean isPlayerInActivePrison(UUID playerId) {
        RefiningState state = ACTIVE_BY_PLAYER.get(playerId);
        return state != null && state.phase != RefiningState.Phase.TELEGRAPH;
    }

    public static boolean isCasterStunned(LivingEntity caster) {
        if (CASTER_STUNNED_UNTIL.isEmpty()) {
            return false;
        }
        UUID id = caster.getUUID();
        Long until = CASTER_STUNNED_UNTIL.get(id);
        if (until == null) {
            return false;
        }
        if (caster.level().getGameTime() < until) {
            return true;
        }
        CASTER_STUNNED_UNTIL.remove(id, until);
        return false;
    }

    public static boolean isCasterOnCooldown(LivingEntity caster) {
        if (CASTER_COOLDOWN_UNTIL.isEmpty()) {
            return false;
        }
        UUID id = caster.getUUID();
        Long until = CASTER_COOLDOWN_UNTIL.get(id);
        if (until == null) {
            return false;
        }
        if (caster.level().getGameTime() < until) {
            return true;
        }
        CASTER_COOLDOWN_UNTIL.remove(id, until);
        return false;
    }

    public static boolean tryStartRefining(Mob caster,
                                           ServerPlayer target,
                                           RefiningState.Tier tier,
                                           RefiningState.Style style,
                                           int casterEquivalentStage) {
        if (caster.level().isClientSide || !target.isAlive() || target.isCreative() || target.isSpectator()) {
            return false;
        }
        CultivationData data = PenglaiAttachments.get(target);
        if (data.stageIndex() >= CultivationStage.MAX_INDEX) {
            return false;
        }
        long now = caster.level().getGameTime();
        if (caster.getPersistentData().getLong(ArtCombatEvents.TAG_SILENCE_UNTIL) > now) {
            return false;
        }
        if (ACTIVE_BY_PLAYER.containsKey(target.getUUID())) {
            return false;
        }
        Long immuneUntil = PLAYER_IMMUNE_UNTIL.get(target.getUUID());
        if (immuneUntil != null && now < immuneUntil) {
            return false;
        }
        Long cdUntil = CASTER_COOLDOWN_UNTIL.get(caster.getUUID());
        if (cdUntil != null && now < cdUntil) {
            return false;
        }
        if (caster.distanceToSqr(target) > RefiningState.MAX_RANGE * RefiningState.MAX_RANGE) {
            return false;
        }
        if (caster.level() instanceof ServerLevel sl
                && (cn.star.penglai.formation.FormationManager.isInLiangyiLock(sl, target.position())
                || cn.star.penglai.formation.FormationManager.isInLiangyiLock(sl, caster.position()))) {
            return false;
        }
        float triggerRatio = (float) cn.star.penglai.config.PenglaiConfig.liveRefineTriggerHpRatio;
        if (target.getHealth() >= target.getMaxHealth() * triggerRatio) {
            return false;
        }

        RefiningState state = new RefiningState(
                target.getUUID(),
                caster.getUUID(),
                tier,
                style,
                casterEquivalentStage,
                data.stageIndex(),
                target.position()
        );
        ACTIVE_BY_PLAYER.put(target.getUUID(), state);

        if (caster.level() instanceof ServerLevel serverLevel) {
            RefiningCageEntity cage = PenglaiRefiningEntities.REFINING_CAGE.get().create(serverLevel);
            if (cage != null) {
                cage.setPos(state.anchorPos.x, state.anchorPos.y, state.anchorPos.z);
                cage.setStyle(style);
                cage.setPhaseId(0);
                cage.addExtraLifeTicks(AlchemyBuffData.getLiveRefiningEscapeBonusTicks(target) * 2);
                serverLevel.addFreshEntity(cage);
                state.cageEntityId = cage.getUUID();
            }
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 1.2F, 0.85F);
            serverLevel.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + 0.5, target.getZ(),
                    20, 1.0, 0.6, 1.0, 0.03);
        }

        target.displayClientMessage(Component.translatable("message.penglai.refining.telegraph"), true);
        return true;
    }

    public static void onCoreOrbDestroyed(UUID playerId, UUID orbId) {
        RefiningState state = ACTIVE_BY_PLAYER.get(playerId);
        if (state == null) {
            return;
        }
        state.orbEntityIds.remove(orbId);
    }

    public static void onPlayerBreakthrough(ServerPlayer player, CultivationStage newStage) {
        if (player == null || newStage == null) {
            return;
        }
        RefiningState state = ACTIVE_BY_PLAYER.get(player.getUUID());
        if (state == null || newStage.index() <= state.casterEquivalentStage) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Entity casterEntity = level.getEntity(state.casterId);
        if (casterEntity instanceof LivingEntity caster && caster.isAlive()) {
            float backlash = Math.min(400.0F, caster.getMaxHealth() * 0.10F);
            caster.hurt(player.damageSources().magic(), backlash);
            breakFree(player, state, level, caster,
                    Component.translatable("message.penglai.refining.escape_breakthrough"));
        } else {
            cleanupSession(player, state, level, casterEntity, false,
                    Component.translatable("message.penglai.refining.escape_breakthrough"));
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        RefiningState state = ACTIVE_BY_PLAYER.get(player.getUUID());
        if (state == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Entity casterEntity = level.getEntity(state.casterId);
        if (!(casterEntity instanceof LivingEntity caster) || !caster.isAlive() || !player.isAlive()) {
            cleanupSession(player, state, level, casterEntity, false, null);
            return;
        }

        state.phaseTicks++;

        if (state.phase == RefiningState.Phase.TELEGRAPH) {
            updateCageEntity(level, state, 0, player.position());
            if (player.getHealth() >= player.getMaxHealth() * RefiningState.CANCEL_HP_RATIO
                    || caster.distanceToSqr(player) > RefiningState.MAX_RANGE * RefiningState.MAX_RANGE) {
                CASTER_COOLDOWN_UNTIL.put(caster.getUUID(), level.getGameTime() + RefiningState.CASTER_COOLDOWN_TICKS);
                cleanupSession(player, state, level, caster, false,
                        Component.translatable("message.penglai.refining.cancelled"));
                return;
            }
            if (state.phaseTicks % 6 == 0) {
                level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.2, player.getZ(),
                        10, 1.1, 0.1, 1.1, 0.01);
            }
            if (state.phaseTicks >= RefiningState.TELEGRAPH_TICKS + AlchemyBuffData.getLiveRefiningEscapeBonusTicks(player)) {
                enterImprisonProtect(player, state, level);
            }
            return;
        }

        // 成炉后水平限制在囚笼半径内，但允许自由吃药、普攻灵核与按 K 破境
        Vec3 delta = player.position().subtract(state.anchorPos);
        double horizDist = Math.hypot(delta.x, delta.z);
        if (horizDist > RefiningState.CAGE_MOVE_RADIUS) {
            double scale = RefiningState.CAGE_MOVE_RADIUS / horizDist;
            player.teleportTo(
                    state.anchorPos.x + delta.x * scale,
                    Math.max(state.anchorPos.y, player.getY()),
                    state.anchorPos.z + delta.z * scale
            );
            player.setDeltaMovement(Vec3.ZERO);
        }

        CultivationData data = PenglaiAttachments.get(player);
        // 脱困路径 2：临阵破境高于怪对应小境
        if (data.stageIndex() > state.casterEquivalentStage && data.stageIndex() > state.initialPlayerStage) {
            float backlash = Math.min(400.0F, caster.getMaxHealth() * 0.10F);
            caster.hurt(player.damageSources().magic(), backlash);
            breakFree(player, state, level, caster,
                    Component.translatable("message.penglai.refining.escape_breakthrough"));
            return;
        }

        // 脱困路径 1：服丹/回血拉至 >= 50% MaxHP
        float escapeRatio = (float) cn.star.penglai.config.PenglaiConfig.liveRefineEscapeHpRatio;
        if (player.getHealth() >= player.getMaxHealth() * escapeRatio) {
            breakFree(player, state, level, caster,
                    Component.translatable("message.penglai.refining.escape_hp"));
            return;
        }

        // 脱困路径 3：击碎 3 枚环绕炼炉灵核
        if (state.orbEntityIds.isEmpty()) {
            breakFree(player, state, level, caster,
                    Component.translatable("message.penglai.refining.escape_orbs"));
            return;
        }

        if (state.phase == RefiningState.Phase.IMPRISON_PROTECT) {
            updateCageEntity(level, state, 1, state.anchorPos);
            if (player.getHealth() < RefiningState.PROTECT_MIN_HP) {
                player.setHealth(RefiningState.PROTECT_MIN_HP);
            }
            if (state.phaseTicks >= RefiningState.IMPRISON_PROTECT_TICKS + AlchemyBuffData.getLiveRefiningEscapeBonusTicks(player)) {
                state.phase = RefiningState.Phase.REFINING;
                state.phaseTicks = 0;
            }
            return;
        }

        updateCageEntity(level, state, 2, state.anchorPos);
        if (state.phaseTicks % 20 == 0) {
            float dmg = state.tier.burnPerSecond() * getRefiningDamageFactor(player);
            player.hurt(level.damageSources().magic(), dmg);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 0.9, player.getZ(),
                    10, 0.55, 0.55, 0.55, 0.02);
        }

        if (state.phaseTicks >= RefiningState.REFINING_DURATION_TICKS) {
            CASTER_COOLDOWN_UNTIL.put(caster.getUUID(), level.getGameTime() + RefiningState.CASTER_COOLDOWN_TICKS);
            PLAYER_IMMUNE_UNTIL.put(player.getUUID(), level.getGameTime() + RefiningState.PLAYER_IMMUNE_TICKS);
            cleanupSession(player, state, level, caster, false,
                    Component.translatable("message.penglai.refining.timeout"));
        }
    }

    private static void enterImprisonProtect(ServerPlayer player, RefiningState state, ServerLevel level) {
        state.phase = RefiningState.Phase.IMPRISON_PROTECT;
        state.phaseTicks = 0;
        state.anchorPos = player.position();
        if (player.getHealth() < RefiningState.PROTECT_MIN_HP) {
            player.setHealth(RefiningState.PROTECT_MIN_HP);
        }
        updateCageEntity(level, state, 1, state.anchorPos);
        // 刷出 3 枚环绕炼炉灵核
        state.orbEntityIds.clear();
        for (int i = 0; i < 3; i++) {
            RefiningCoreOrbEntity orb = PenglaiRefiningEntities.REFINING_CORE_ORB.get().create(level);
            if (orb != null) {
                orb.configure(player.getUUID(), state.anchorPos, i, state.tier.coreOrbHp(), state.style);
                level.addFreshEntity(orb);
                state.orbEntityIds.add(orb.getUUID());
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.7F, 0.75F);
        player.displayClientMessage(Component.translatable("message.penglai.refining.imprisoned"), true);
    }

    private static void breakFree(ServerPlayer player,
                                  RefiningState state,
                                  ServerLevel level,
                                  LivingEntity caster,
                                  Component message) {
        long now = level.getGameTime();
        CASTER_COOLDOWN_UNTIL.put(caster.getUUID(), now + RefiningState.CASTER_COOLDOWN_TICKS);
        CASTER_STUNNED_UNTIL.put(caster.getUUID(), now + RefiningState.BACKLASH_STUN_TICKS);
        PLAYER_IMMUNE_UNTIL.put(player.getUUID(), now + RefiningState.PLAYER_IMMUNE_TICKS);

        caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, RefiningState.BACKLASH_STUN_TICKS, 5, false, true));
        caster.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, RefiningState.BACKLASH_STUN_TICKS, 2, false, true));
        Vec3 push = caster.position().subtract(player.position()).normalize().scale(0.85);
        caster.push(push.x, 0.35, push.z);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8F, 1.35F);
        level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 1.0, player.getZ(),
                4, 0.5, 0.4, 0.5, 0.05);
        cleanupSession(player, state, level, caster, true, message);
    }

    private static void cleanupSession(ServerPlayer player,
                                       RefiningState state,
                                       ServerLevel level,
                                       Entity casterEntity,
                                       boolean alreadyAppliedImmunity,
                                       Component message) {
        ACTIVE_BY_PLAYER.remove(player.getUUID());
        if (!alreadyAppliedImmunity) {
            long now = level.getGameTime();
            PLAYER_IMMUNE_UNTIL.put(player.getUUID(), now + RefiningState.PLAYER_IMMUNE_TICKS);
            if (casterEntity != null) {
                CASTER_COOLDOWN_UNTIL.put(casterEntity.getUUID(), now + RefiningState.CASTER_COOLDOWN_TICKS);
            }
        }
        if (state.cageEntityId != null) {
            Entity cage = level.getEntity(state.cageEntityId);
            if (cage != null) {
                cage.discard();
            }
        }
        for (UUID orbId : state.orbEntityIds) {
            Entity orb = level.getEntity(orbId);
            if (orb != null) {
                orb.discard();
            }
        }
        state.orbEntityIds.clear();
        if (message != null) {
            player.displayClientMessage(message, true);
        }
    }

    private static void updateCageEntity(ServerLevel level, RefiningState state, int phaseId, Vec3 pos) {
        if (state.cageEntityId == null) {
            return;
        }
        Entity cage = level.getEntity(state.cageEntityId);
        if (cage instanceof RefiningCageEntity cageEntity) {
            cageEntity.setPhaseId(phaseId);
            cageEntity.setPos(pos.x, pos.y, pos.z);
        }
    }

    private static float getRefiningDamageFactor(ServerPlayer player) {
        float factor = AlchemyBuffData.getLiveRefiningBurnMultiplier(player);
        if (hasBixieTalisman(player)) {
            factor *= 0.80F;
        }
        return factor;
    }

    private static boolean hasBixieTalisman(ServerPlayer player) {
        if (!bixieResolved) {
            cachedBixieTalisman = BuiltInRegistries.ITEM.getOptional(Penglai.id("bixie_jade_talisman")).orElse(null);
            bixieResolved = true;
        }
        Item targetItem = cachedBixieTalisman;
        if (targetItem == null) {
            return false;
        }
        if (player.getOffhandItem().is(targetItem) || player.getMainHandItem().is(targetItem)) {
            return true;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(targetItem)) {
                return true;
            }
        }
        return false;
    }

    private static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        // 破炉反噬眩晕期间施术怪承伤 +25%
        if (!CASTER_STUNNED_UNTIL.isEmpty() && isCasterStunned(event.getEntity())) {
            event.setNewDamage(event.getNewDamage() * 1.25F);
        }
        if (ACTIVE_BY_PLAYER.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        RefiningState state = ACTIVE_BY_PLAYER.get(player.getUUID());
        if (state != null && state.phase == RefiningState.Phase.IMPRISON_PROTECT) {
            float maxAllowed = Math.max(0.0F, player.getHealth() - RefiningState.PROTECT_MIN_HP);
            if (event.getNewDamage() > maxAllowed) {
                event.setNewDamage(maxAllowed);
            }
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RefiningState state = ACTIVE_BY_PLAYER.get(player.getUUID());
            if (state != null) {
                ServerLevel level = player.serverLevel();
                Entity caster = level.getEntity(state.casterId);
                if (caster instanceof LivingEntity livingCaster && livingCaster.isAlive()) {
                    livingCaster.heal(livingCaster.getMaxHealth() * 0.15F);
                }
                cleanupSession(player, state, level, caster, false, null);
            }
        } else {
            UUID deadId = event.getEntity().getUUID();
            if (!ACTIVE_BY_PLAYER.isEmpty() && event.getEntity().level() instanceof ServerLevel level) {
                MinecraftServer server = level.getServer();
                Iterator<Map.Entry<UUID, RefiningState>> it = ACTIVE_BY_PLAYER.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<UUID, RefiningState> entry = it.next();
                    if (deadId.equals(entry.getValue().casterId)) {
                        ServerPlayer target = server.getPlayerList().getPlayer(entry.getKey());
                        if (target != null) {
                            cleanupSession(target, entry.getValue(), level, null, false, null);
                        } else {
                            it.remove();
                        }
                    }
                }
            }
            CASTER_COOLDOWN_UNTIL.remove(deadId);
            CASTER_STUNNED_UNTIL.remove(deadId);
        }
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RefiningState state = ACTIVE_BY_PLAYER.get(player.getUUID());
            if (state != null) {
                cleanupSession(player, state, player.serverLevel(), null, false, null);
            }
            PLAYER_IMMUNE_UNTIL.remove(player.getUUID());
        }
    }
}
