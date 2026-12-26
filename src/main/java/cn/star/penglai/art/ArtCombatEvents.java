package cn.star.penglai.art;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.entity.PenglaiMobSupport;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.network.S2CVfxBurstPayload;
import cn.star.penglai.tribulation.PenglaiWorldStateSavedData;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public final class ArtCombatEvents {
    public static final String TAG_SILENCE_UNTIL = "penglai_art_silence_until";
    public static final String TAG_HEAL_CUT_UNTIL = "penglai_art_heal_cut_until";
    public static final String TAG_PHYS_VULN_UNTIL = "penglai_art_phys_vuln_until";
    public static final String TAG_SHATTER_VULN_UNTIL = "penglai_art_shatter_vuln_until";
    public static final String TAG_ARRAY_VULN_UNTIL = "penglai_art_array_vuln_until";
    public static final String TAG_ANTI_TP_UNTIL = "penglai_art_anti_tp_until";
    public static final String TAG_WEAK_ATK_UNTIL = "penglai_art_weak_atk_until";
    public static final String TAG_WEAK_ATK_MULT = "penglai_art_weak_atk_mult";
    public static final String TAG_SOAKED_UNTIL = "penglai_art_soaked_until";
    public static final String TAG_FEIXING_MARK_UNTIL = "penglai_art_feixing_until";
    public static final String TAG_FEIXING_OWNER = "penglai_art_feixing_owner";

    // 防止双人同时开启移花接木/金钟罩/玄甲反伤互击引发同步递归 StackOverflowError
    private static final ThreadLocal<Boolean> IN_REFLECT = ThreadLocal.withInitial(() -> false);

    private static void runWithoutReflectRecursion(Runnable action) {
        if (IN_REFLECT.get()) {
            return;
        }
        IN_REFLECT.set(true);
        try {
            action.run();
        } finally {
            IN_REFLECT.set(false);
        }
    }

    @FunctionalInterface
    public interface ArtTaskAction {
        boolean run(ServerLevel level, ServerPlayer owner, int elapsedTicks);
    }

    private static final class ScheduledArtTask {
        final ResourceKey<Level> dimension;
        final UUID ownerId;
        final int delayTicks;
        final int intervalTicks;
        final int maxTicks;
        final ResourceLocation artId;
        final ArtTaskAction action;
        int ageTicks = 0;

        ScheduledArtTask(ResourceKey<Level> dimension, UUID ownerId, int delayTicks,
                         int intervalTicks, int maxTicks, ResourceLocation artId, ArtTaskAction action) {
            this.dimension = dimension;
            this.ownerId = ownerId;
            this.delayTicks = Math.max(0, delayTicks);
            this.intervalTicks = Math.max(1, intervalTicks);
            this.maxTicks = Math.max(1, maxTicks);
            this.artId = artId;
            this.action = action;
        }
    }

    private static final List<ScheduledArtTask> ACTIVE_TASKS = new ArrayList<>();
    private static final List<ScheduledArtTask> PENDING_TASKS = new ArrayList<>();

    private ArtCombatEvents() {
    }

    public static void scheduleTask(ServerPlayer owner, int delayTicks, int intervalTicks,
                                    int maxTicks, ArtTaskAction action) {
        PENDING_TASKS.add(new ScheduledArtTask(
                owner.serverLevel().dimension(), owner.getUUID(), delayTicks, intervalTicks, maxTicks,
                ArtDamageHelper.currentArtId(), action));
    }

    public static void scheduleOnce(ServerPlayer owner, int delayTicks, ArtTaskAction action) {
        scheduleTask(owner, delayTicks, 1, delayTicks + 1, action);
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(ArtCombatEvents::onServerTickPost);
        forgeBus.addListener(ArtCombatEvents::onServerStopping);
        forgeBus.addListener(ArtCombatEvents::onPlayerLoggedOut);
        forgeBus.addListener(ArtCombatEvents::onPlayerTickPost);
        forgeBus.addListener(ArtCombatEvents::onEntityTickPost);
        forgeBus.addListener(ArtCombatEvents::onLivingIncomingDamage);
        forgeBus.addListener(ArtCombatEvents::onLivingDamagePost);
        forgeBus.addListener(ArtCombatEvents::onLivingHeal);
        forgeBus.addListener(ArtCombatEvents::onLivingDeath);
        forgeBus.addListener(ArtCombatEvents::onLivingChangeTarget);
        forgeBus.addListener(ArtCombatEvents::onEntityTeleport);
        forgeBus.addListener(ArtCombatEvents::onProjectileImpact);
        forgeBus.addListener(ArtCombatEvents::onRightClickItem);
        forgeBus.addListener(ArtCombatEvents::onRightClickBlock);
        forgeBus.addListener(ArtCombatEvents::onItemTooltip);
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        if (!PENDING_TASKS.isEmpty()) {
            ACTIVE_TASKS.addAll(PENDING_TASKS);
            PENDING_TASKS.clear();
        }
        if (ACTIVE_TASKS.isEmpty()) {
            return;
        }
        var server = event.getServer();
        Iterator<ScheduledArtTask> it = ACTIVE_TASKS.iterator();
        while (it.hasNext()) {
            ScheduledArtTask task = it.next();
            task.ageTicks++;
            if (task.ageTicks > task.maxTicks) {
                it.remove();
                continue;
            }
            if (task.ageTicks < task.delayTicks) {
                continue;
            }
            int elapsed = task.ageTicks - task.delayTicks;
            if (elapsed % task.intervalTicks != 0) {
                continue;
            }
            ServerPlayer owner = server.getPlayerList().getPlayer(task.ownerId);
            if (owner == null || !owner.isAlive()) {
                it.remove();
                continue;
            }
            ServerLevel level = server.getLevel(task.dimension);
            if (level == null) {
                it.remove();
                continue;
            }
            ResourceLocation prevArt = ArtDamageHelper.pushCurrentArt(task.artId);
            boolean keep;
            try {
                keep = task.action.run(level, owner, elapsed);
            } finally {
                ArtDamageHelper.popCurrentArt(prevArt);
            }
            if (!keep) {
                it.remove();
            }
        }
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE_TASKS.clear();
        PENDING_TASKS.clear();
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PenglaiArtEntities.getState(player).clearTransientCombatState();
        }
    }

    private static void onPlayerTickPost(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        int prevLuangu = state.luanguPendingTicks();
        int prevXuanjia = state.xuanjiaCounterTicks();
        int prevVoid = state.voidFormTicks();
        boolean wasXuanjiaTriggered = state.xuanjiaCounterTriggered();
        state.tickTimers();
        state.recordHealthSample(player.level().getGameTime(), player.getHealth());

        if (prevLuangu == 1) {
            ArtExecutionHandler.executeLuanguRelease(player, state.pendingWeaponStack());
            state.setPendingWeaponStack(ItemStack.EMPTY);
        }

        if (prevXuanjia == 1 && !wasXuanjiaTriggered) {
            ArtExecutionHandler.triggerXuanjiaCounterPulse(player, false);
        }

        if (prevVoid == 1) {
            ArtExecutionHandler.triggerVoidFormExitBurst(player);
        }

        // 青莲回锋护身飞剑每 0.8s 自动斩击近敌
        if (state.lotusBladesTicks() > 0 && state.lotusBladeAttackTimer() <= 0) {
            state.setLotusBladeAttackTimer(16);
            AABB box = player.getBoundingBox().inflate(3.5);
            List<LivingEntity> foes = player.serverLevel().getEntitiesOfClass(LivingEntity.class, box,
                    e -> e.isAlive() && !ArtDamageHelper.isFriendlyTarget(player, e));
            if (!foes.isEmpty()) {
                LivingEntity closest = foes.get(0);
                float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 0.95F;
                ArtDamageHelper.dealWeaponArtDamage(player, closest, dmg);
                ArtVfxProfiles.burst(player.serverLevel(), S2CVfxBurstPayload.BURST_SWORD_SLASH,
                        closest.position().add(0.0, closest.getBbHeight() * 0.5, 0.0), 0xFF7CE0BD, 0xFF266B5A, 1.2F, 8);
                player.level().playSound(null, closest.getX(), closest.getY(), closest.getZ(),
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.45F, 1.55F);
            }
        }

        // 星辰羽自动飞刺近敌
        if (state.starFeathersTicks() > 0 && state.starFeathersLeft() > 0) {
            AABB box = player.getBoundingBox().inflate(6.0);
            List<LivingEntity> foes = player.serverLevel().getEntitiesOfClass(LivingEntity.class, box,
                    e -> e.isAlive() && !ArtDamageHelper.isFriendlyTarget(player, e));
            if (!foes.isEmpty() && state.tryFireStarFeather()) {
                LivingEntity target = foes.get(0);
                float dmg = 3.2F + 0.25F * ArtDamageHelper.getPlayerTotalAttack(player);
                ArtDamageHelper.dealMagicDamage(player, target, dmg, false);
                ArtVfxProfiles.burst(player.serverLevel(), S2CVfxBurstPayload.BURST_STAR_BURST,
                        target.position().add(0.0, target.getBbHeight() * 0.6, 0.0), 0xFFA8C4FF, 0xFF334A75, 1.1F, 10);
                player.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.45F, 1.6F);
            }
        }

        // 步步生莲足下留莲
        if (state.lotusStrideTicks() > 0 && state.lotusStrideTimer() <= 0) {
            state.setLotusStrideTimer(20);
            ArtExecutionHandler.spawnStepLotus(player);
        }

        // 仙一自动觉醒全服唯一仙术
        if (player.tickCount % 20 == 0) {
            CultivationData data = PenglaiAttachments.get(player);
            if (data.stageIndex() >= 23 && CultivationData.EMPTY_ID.equals(data.immortalArtId())) {
                ArtExecutionHandler.awakenImmortalArt(player);
            }
        }
    }

    private static void onEntityTickPost(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        CompoundTag data = living.getPersistentData();
        long now = living.level().getGameTime();

        long freezeUntil = data.getLong(ArtDamageHelper.TAG_FREEZE_UNTIL);
        if (freezeUntil > 0) {
            if (now < freezeUntil) {
                living.setDeltaMovement(0.0, 0.0, 0.0);
                living.hurtMarked = true;
            } else {
                data.remove(ArtDamageHelper.TAG_FREEZE_UNTIL);
                if (living instanceof Mob mob) {
                    mob.setNoAi(false);
                }
                float burst = data.getFloat(ArtDamageHelper.TAG_FREEZE_BURST_DAMAGE);
                if (burst > 0.0F && data.hasUUID(ArtDamageHelper.TAG_FREEZE_BURST_OWNER)
                        && living.level() instanceof ServerLevel sl) {
                    UUID ownerId = data.getUUID(ArtDamageHelper.TAG_FREEZE_BURST_OWNER);
                    ServerPlayer owner = sl.getServer().getPlayerList().getPlayer(ownerId);
                    if (owner != null) {
                        ArtDamageHelper.dealConceptualDamage(owner, living, burst);
                        ArtVfxProfiles.burst(sl, S2CVfxBurstPayload.BURST_RUNE_PULSE,
                                living.position().add(0.0, living.getBbHeight() * 0.5, 0.0), 0xFFE9F2FF, 0xFF334466, 2.2F, 18);
                    }
                }
                data.remove(ArtDamageHelper.TAG_FREEZE_BURST_DAMAGE);
                data.remove(ArtDamageHelper.TAG_FREEZE_BURST_OWNER);
            }
        }

        long groundLock = data.getLong(ArtDamageHelper.TAG_GROUND_LOCK_UNTIL);
        if (groundLock > 0) {
            if (now < groundLock) {
                if (living.getDeltaMovement().y > 0.05) {
                    living.setDeltaMovement(living.getDeltaMovement().x, -0.35, living.getDeltaMovement().z);
                    living.hurtMarked = true;
                }
            } else {
                data.remove(ArtDamageHelper.TAG_GROUND_LOCK_UNTIL);
            }
        }

        long bleedUntil = data.getLong(ArtDamageHelper.TAG_BLEED_UNTIL);
        if (bleedUntil > 0) {
            if (now < bleedUntil && now % 20 == 0 && data.hasUUID(ArtDamageHelper.TAG_BLEED_OWNER)
                    && living.level() instanceof ServerLevel sl) {
                ServerPlayer owner = sl.getServer().getPlayerList().getPlayer(data.getUUID(ArtDamageHelper.TAG_BLEED_OWNER));
                if (owner != null) {
                    living.hurt(sl.damageSources().playerAttack(owner), 2.5F);
                }
            } else if (now >= bleedUntil) {
                data.remove(ArtDamageHelper.TAG_BLEED_UNTIL);
                data.remove(ArtDamageHelper.TAG_BLEED_OWNER);
            }
        }

        if (now % 10 == 0) {
            ArtDamageHelper.removeArmorBreakIfExpired(living);
            cleanupTagIfExpired(data, TAG_SILENCE_UNTIL, now);
            cleanupTagIfExpired(data, TAG_HEAL_CUT_UNTIL, now);
            cleanupTagIfExpired(data, TAG_PHYS_VULN_UNTIL, now);
            cleanupTagIfExpired(data, TAG_SHATTER_VULN_UNTIL, now);
            cleanupTagIfExpired(data, TAG_ARRAY_VULN_UNTIL, now);
            cleanupTagIfExpired(data, TAG_ANTI_TP_UNTIL, now);
            cleanupTagIfExpired(data, TAG_SOAKED_UNTIL, now);
            if (data.getLong(TAG_WEAK_ATK_UNTIL) > 0 && now >= data.getLong(TAG_WEAK_ATK_UNTIL)) {
                data.remove(TAG_WEAK_ATK_UNTIL);
                data.remove(TAG_WEAK_ATK_MULT);
            }
            if (data.getLong(TAG_FEIXING_MARK_UNTIL) > 0 && now >= data.getLong(TAG_FEIXING_MARK_UNTIL)) {
                data.remove(TAG_FEIXING_MARK_UNTIL);
                data.remove(TAG_FEIXING_OWNER);
            }
        }
    }

    private static void cleanupTagIfExpired(CompoundTag tag, String key, long now) {
        long until = tag.getLong(key);
        if (until > 0 && now >= until) {
            tag.remove(key);
        }
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }
        long now = victim.level().getGameTime();
        float dmg = event.getAmount();
        Entity attackerEntity = event.getSource().getEntity();
        Entity directEntity = event.getSource().getDirectEntity();

        // 攻击方状态处理（玩家出招破隐 / 破妄眸 / 战意）
        if (attackerEntity instanceof ServerPlayer attacker) {
            ArtPlayerState atkState = PenglaiArtEntities.getState(attacker);
            if (atkState.stealthTicks() > 0) {
                atkState.setStealthTicks(0);
                attacker.removeEffect(MobEffects.INVISIBILITY);
            }
            if (atkState.trueSightNextHitTicks() > 0) {
                dmg *= 1.35F;
                atkState.setTrueSightNextHitTicks(0);
            }
            if (atkState.dragonBodyTicks() > 0) {
                dmg *= 1.20F;
            }
            if (atkState.qiankunArrayTicks() > 0) {
                dmg *= 1.30F;
            }
        } else if (attackerEntity instanceof LivingEntity atkLiving) {
            long weakUntil = atkLiving.getPersistentData().getLong(TAG_WEAK_ATK_UNTIL);
            if (weakUntil > now) {
                float mult = atkLiving.getPersistentData().getFloat(TAG_WEAK_ATK_MULT);
                dmg *= (mult > 0.05F && mult < 1.0F) ? mult : 0.80F;
            }
        }

        // 受击方易伤处理
        if (!(victim instanceof ServerPlayer)) {
            CompoundTag vTag = victim.getPersistentData();
            if (vTag.getLong(TAG_PHYS_VULN_UNTIL) > now && attackerEntity instanceof ServerPlayer) {
                dmg *= 1.20F;
            }
            if (vTag.getLong(TAG_SHATTER_VULN_UNTIL) > now) {
                dmg *= 1.20F;
            }
            if (vTag.getLong(TAG_ARRAY_VULN_UNTIL) > now) {
                dmg *= 1.15F;
            }
            if (vTag.getLong(TAG_SOAKED_UNTIL) > now) {
                dmg *= 1.15F;
            }
        }

        // 受害者是玩家：防御、反射、护盾与上限红线
        if (victim instanceof ServerPlayer player) {
            ArtPlayerState state = PenglaiArtEntities.getState(player);
            if (state.voidFormTicks() > 0) {
                event.setCanceled(true);
                return;
            }
            if (state.stealthTicks() > 0) {
                state.setStealthTicks(0);
                player.removeEffect(MobEffects.INVISIBILITY);
            }
            boolean isProjectile = directEntity instanceof Projectile
                    || (directEntity != null && directEntity != attackerEntity);

            if (isProjectile && state.taixuMirrorTicks() > 0) {
                event.setCanceled(true);
                if (attackerEntity instanceof LivingEntity atk && atk.isAlive()) {
                    float beam = 24.0F + 1.30F * ArtDamageHelper.getPlayerTotalAttack(player);
                    runWithoutReflectRecursion(() -> {
                        ArtDamageHelper.dealConceptualDamage(player, atk, beam);
                        ArtVfxProfiles.burst(player.serverLevel(), S2CVfxBurstPayload.BURST_STAR_BURST,
                                atk.position().add(0.0, atk.getBbHeight() * 0.5, 0.0), 0xFFBAE6FD, 0xFF284866, 2.0F, 16);
                    });
                }
                return;
            }
            if (isProjectile && state.consumeThousandPlumeCharge()) {
                event.setCanceled(true);
                if (attackerEntity instanceof LivingEntity atk && atk.isAlive()) {
                    runWithoutReflectRecursion(() -> ArtDamageHelper.dealMagicDamage(player, atk, 9.0F, false));
                }
                ArtVfxProfiles.burst(player.serverLevel(), S2CVfxBurstPayload.BURST_STAR_BURST,
                        player.position().add(0.0, 1.2, 0.0), 0xFFE2E8F0, 0xFF475569, 1.6F, 10);
                return;
            }
            if (state.iceHeartTicks() > 0 && event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
                event.setCanceled(true);
                return;
            }
            if (state.xuanjiaCounterTicks() > 0) {
                state.markXuanjiaTriggered();
                dmg *= 0.20F;
                runWithoutReflectRecursion(() -> ArtExecutionHandler.triggerXuanjiaCounterPulse(player, true));
            } else if (state.karmaGraftTicks() > 0) {
                float reflect = Math.min(75.0F, dmg * 1.20F);
                dmg *= 0.25F;
                LivingEntity graftTarget = attackerEntity instanceof LivingEntity atk && atk.isAlive()
                        ? atk : ArtExecutionHandler.findClosestEnemy(player, 16.0);
                if (graftTarget != null) {
                    runWithoutReflectRecursion(() -> {
                        ArtDamageHelper.dealConceptualDamage(player, graftTarget, reflect);
                        ArtVfxProfiles.burst(player.serverLevel(), S2CVfxBurstPayload.BURST_LOTUS_BLOOM,
                                graftTarget.position().add(0.0, 1.0, 0.0), 0xFFF9A8D4, 0xFF6B2848, 2.0F, 14);
                    });
                }
            } else if (state.tribulationWardTicks() > 0) {
                dmg *= 0.15F;
            } else {
                // 非献祭/法则状态下的额外百分比减伤上限封顶 55%
                float drMult = 1.0F;
                if (state.phasingTicks() > 0) drMult *= 0.40F;
                if (state.guardParryTicks() > 0) drMult *= 0.25F;
                if (state.wanxianBuffTicks() > 0) drMult *= 0.80F;
                if (state.xuanwuSanctuaryTicks() > 0) drMult *= 0.75F;
                if (state.qiankunArrayTicks() > 0) drMult *= 0.75F;
                if (state.iceHeartTicks() > 0) drMult *= 0.82F;
                if (state.lotusBladesTicks() > 0 && isProjectile) drMult *= 0.70F;
                dmg *= Math.max(0.45F, drMult);
            }

            if (state.iceHeartTicks() > 0 && !isProjectile && attackerEntity instanceof LivingEntity atk && atk.isAlive()) {
                atk.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, true, true));
            }
            if (state.goldenBellTicks() > 0 && state.goldenBellReflect() && !isProjectile
                    && attackerEntity instanceof LivingEntity atk && atk.isAlive()) {
                float bellReflect = Math.max(2.0F, event.getAmount() * 0.35F);
                runWithoutReflectRecursion(() -> ArtDamageHelper.dealMagicDamage(player, atk, bellReflect, false));
            }

            int prevShield = state.shieldHp();
            dmg = state.absorbShieldDamage(dmg);
            if (prevShield > 0 && state.shieldHp() == 0 && state.goldenBellTicks() > 0) {
                int burst = state.goldenBellBurstHp();
                state.clearGoldenBell();
                if (burst > 0) {
                    runWithoutReflectRecursion(() -> ArtExecutionHandler.pulseBellShockwave(player, burst));
                }
            }
        }

        event.setAmount(dmg);
    }

    private static void onLivingDamagePost(LivingDamageEvent.Post event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof ServerPlayer player)) {
            return;
        }
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        float dealt = event.getNewDamage();
        if (dealt <= 0.0F) {
            return;
        }
        if (state.thunderDrumTicks() > 0 && event.getEntity().isAlive()) {
            // 仅在普通近战攻击触发附加雷伤（避免递归）
            if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                    && event.getEntity().getPersistentData().getLong(ArtDamageHelper.TAG_SIJI_HIT_TICK) != player.level().getGameTime()) {
                ArtDamageHelper.dealMagicDamage(player, event.getEntity(), 2.5F, false);
            }
        }
        if (state.bloodLastStandTicks() > 0
                && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) {
            player.heal(Math.min(4.0F, dealt * 0.10F));
        }
    }

    private static void onLivingHeal(LivingHealEvent event) {
        LivingEntity living = event.getEntity();
        if (living.level().isClientSide()) {
            return;
        }
        long now = living.level().getGameTime();
        CompoundTag data = living.getPersistentData();
        if (data.getLong(ArtDamageHelper.TAG_NO_HEAL_UNTIL) > now) {
            event.setCanceled(true);
            return;
        }
        if (data.getLong(TAG_HEAL_CUT_UNTIL) > now || data.getLong(TAG_SILENCE_UNTIL) > now) {
            event.setAmount(event.getAmount() * 0.5F);
        }
        if (living instanceof ServerPlayer player && PenglaiArtEntities.getState(player).wanmuHealBoostTicks() > 0) {
            event.setAmount(event.getAmount() * 1.30F);
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        // 替劫化身免死
        if (entity instanceof ServerPlayer player) {
            ArtPlayerState state = PenglaiArtEntities.getState(player);
            if (state.tijieAvatarTicks() > 0) {
                state.setTijieAvatarTicks(0);
                event.setCanceled(true);
                ArtExecutionHandler.triggerTijieEscape(player);
                return;
            }
        }
        // 飞星夺月击杀返还 70% 冷却
        CompoundTag data = entity.getPersistentData();
        if (data.getLong(TAG_FEIXING_MARK_UNTIL) > entity.level().getGameTime()
                && data.hasUUID(TAG_FEIXING_OWNER)
                && entity.level() instanceof ServerLevel sl) {
            ServerPlayer owner = sl.getServer().getPlayerList().getPlayer(data.getUUID(TAG_FEIXING_OWNER));
            if (owner != null) {
                ArtPlayerState state = PenglaiArtEntities.getState(owner);
                int cur = state.weaponArtCooldownTicks();
                state.setWeaponArtCooldownTicks((int) Math.round(cur * 0.30));
            }
        }
    }

    private static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getNewAboutToBeSetTarget() instanceof ServerPlayer player)) {
            return;
        }
        if (PenglaiArtEntities.getState(player).stealthTicks() > 0
                && !ArtDamageHelper.isBossLike(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static void onEntityTeleport(EntityTeleportEvent event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        long now = living.level().getGameTime();
        CompoundTag data = living.getPersistentData();
        if (data.getLong(TAG_ANTI_TP_UNTIL) > now || data.getLong(TAG_SILENCE_UNTIL) > now) {
            if (!ArtDamageHelper.isBossLike(living) || data.getLong(TAG_SILENCE_UNTIL) > now) {
                event.setCanceled(true);
            }
        }
    }

    private static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit) || event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(hit.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        Projectile proj = event.getProjectile();
        if (state.taixuMirrorTicks() > 0 && proj.getOwner() != player) {
            event.setCanceled(true);
            proj.setOwner(player);
            proj.setDeltaMovement(proj.getDeltaMovement().scale(-1.25));
            proj.hurtMarked = true;
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.7F, 1.8F);
            return;
        }
        if (state.consumeThousandPlumeCharge() && proj.getOwner() != player) {
            event.setCanceled(true);
            Entity shooter = proj.getOwner();
            proj.discard();
            if (shooter instanceof LivingEntity living && living.isAlive()) {
                ArtDamageHelper.dealMagicDamage(player, living, 9.0F, false);
            }
        }
    }

    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        ItemStack stack = event.getItemStack();
        var item = stack.getItem();
        if (item instanceof cn.star.penglai.equipment.SpiritWeaponItem
                || item instanceof cn.star.penglai.equipment.LuoxingSpiritBowItem
                || item instanceof cn.star.penglai.equipment.XuanwuShieldItem) {
            return;
        }
        WeaponArtComponent comp = stack.get(PenglaiArtDataComponents.WEAPON_ART.get());
        if (comp == null || comp.isEmpty()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            if (ArtExecutionHandler.castWeaponArt(player, stack)) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Level level = event.getLevel();
        if (level.isClientSide() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        BlockPos pos = event.getPos();
        Block block = level.getBlockState(pos).getBlock();

        if (isPalaceSwordScarWall(level, pos, block)) {
            ServerLevel sl = (ServerLevel) level;
            boolean cleared = PenglaiWorldStateSavedData.get(sl).isPalaceTrialCleared();
            boolean hasIncense = PenglaiMobSupport.hasItemInHandsOrInventory(player, "saint_summon_incense");
            boolean isXiantai = PenglaiAttachments.get(player).stageIndex() >= CultivationStage.XIANTAI_1.index();
            if (!cleared && !hasIncense && !isXiantai && isTrueDragonAliveNearby(sl, pos)) {
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.palace_wall.boss_alive"));
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
                return;
            }
            if (ArtCultivationBridge.isXushenLearned(player)) {
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.palace_wall.already"));
            } else {
                ArtCultivationBridge.setXushenLearned(player, true);
                ItemStack slip = new ItemStack(PenglaiArtItems.XUSHEN_JADE_SLIP.get());
                if (!player.getInventory().add(slip)) {
                    player.drop(slip, false);
                }
                level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.7F, 1.35F);
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK,
                        Component.translatable("notice.penglai.xushen.learned"));
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }

        if (isInheritanceSteleBlock(level, pos, block)) {
            CultivationData data = PenglaiAttachments.get(player);
            if (data.stageIndex() < ArtTier.SIJI_WEAPON.minStageIndex()) {
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.stele.need_siji"));
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
                return;
            }
            long anchor = normalizeSteleAnchor(pos);
            ArtPlayerState state = PenglaiArtEntities.getState(player);
            if (state.hasClaimedStele(anchor)) {
                CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.stele.already"));
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.PASS);
                return;
            }
            state.markSteleClaimed(anchor);
            List<ResourceLocation> sijiIds = PenglaiArtRegistry.getIdsByTier(ArtTier.SIJI_WEAPON);
            ResourceLocation chosen = sijiIds.get(Math.floorMod((int) (anchor ^ (anchor >>> 32)), sijiIds.size()));
            for (ResourceLocation candidate : sijiIds) {
                if (!data.learnedArts().contains(candidate)) {
                    chosen = candidate;
                    break;
                }
            }
            ItemStack seal = PenglaiArtItems.createSeal(chosen);
            if (!player.getInventory().add(seal)) {
                player.drop(seal, false);
            }
            level.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.9F, 1.15F);
            ResourceLocation finalChosen = chosen;
            PenglaiArtRegistry.get(finalChosen).ifPresent(art ->
                    CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK,
                            Component.translatable("notice.penglai.stele.claimed", art.displayName())));
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        WeaponArtComponent comp = stack.get(PenglaiArtDataComponents.WEAPON_ART.get());
        boolean shiftDown = event.getFlags().hasShiftDown();
        if (comp == null || comp.isEmpty()) {
            if (shiftDown && PenglaiArtItems.isImprintableWeapon(stack)) {
                event.getToolTip().add(Component.translatable("tooltip.penglai.weapon_art_imprintable_hint")
                        .withStyle(ChatFormatting.DARK_AQUA));
            }
            return;
        }
        PenglaiArtRegistry.get(comp.artId()).ifPresent(art -> {
            String cdSec = PenglaiArtItems.formatSeconds(art.cooldownTicks());
            event.getToolTip().add(Component.translatable("tooltip.penglai.weapon_art_prefix")
                    .withStyle(ChatFormatting.GOLD)
                    .append(art.displayName().copy().withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(" (" + cdSec + "s)").withStyle(ChatFormatting.DARK_GRAY)));
            if (shiftDown) {
                event.getToolTip().add(Component.translatable(art.descTranslationKey()).withStyle(ChatFormatting.GRAY));
            }
        });
    }

    private static boolean isPalaceSwordScarWall(Level level, BlockPos pos, Block block) {
        if (!level.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            return false;
        }
        if (block != PenglaiJadeBlocks.CELADON_JADE_STELE_WALL.get()
                && block != PenglaiTileBlocks.CRACKED_BLUESTONE_BRICKS.get()
                && block != PenglaiTileBlocks.ANCIENT_BLUESTONE_BRICKS.get()) {
            return false;
        }
        int lx = pos.getX() - PenglaiRingGeometry.PALACE_CENTER_X;
        int ly = pos.getY() - PenglaiRingGeometry.PALACE_PLATFORM_Y;
        int lz = pos.getZ() - PenglaiRingGeometry.PALACE_CENTER_Z;
        return Math.abs(lx) <= 14 && ly >= 5 && ly <= 17 && lz >= -49 && lz <= -47;
    }

    private static boolean isTrueDragonAliveNearby(ServerLevel level, BlockPos pos) {
        AABB box = new AABB(pos).inflate(128.0);
        return !level.getEntitiesOfClass(LivingEntity.class, box, e -> {
            if (!e.isAlive()) {
                return false;
            }
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
            return Penglai.MODID.equals(id.getNamespace())
                    && ("zhenlong_boss".equals(id.getPath()) || "zhenlong_dragon_form".equals(id.getPath()));
        }).isEmpty();
    }

    private static boolean isInheritanceSteleBlock(Level level, BlockPos pos, Block block) {
        if (!level.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            return false;
        }
        if (block != PenglaiJadeBlocks.CELADON_JADE_STELE_WALL.get()
                && block != PenglaiJadeBlocks.CHISELED_WHITE_JADE.get()
                && block != PenglaiJadeBlocks.JADE_LAMP.get()) {
            return false;
        }
        boolean hasLamp = false;
        boolean hasStarStone = false;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -5; dy <= 3; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    Block b = level.getBlockState(pos.offset(dx, dy, dz)).getBlock();
                    if (b == PenglaiJadeBlocks.JADE_LAMP.get()) {
                        hasLamp = true;
                    } else if (b == PenglaiTileBlocks.EXTINGUISHED_STAR_STONE.get()) {
                        hasStarStone = true;
                    }
                    if (hasLamp && hasStarStone) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static long normalizeSteleAnchor(BlockPos pos) {
        return BlockPos.asLong(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
    }
}
