package cn.star.penglai.cultivation;

import cn.star.penglai.Penglai;
import cn.star.penglai.config.PenglaiConfig;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

public final class CultivationService {
    public static final int TRIBULATION_WEAKNESS_DURATION_TICKS = 20 * 60 * 20;
    private static final int GREATER_BARRIER_REFUND_EXP = 3000;

    private static final ResourceLocation MOD_ATTACK = Penglai.id("realm_attack");
    private static final ResourceLocation MOD_ARMOR = Penglai.id("realm_armor");
    private static final ResourceLocation MOD_TOUGHNESS = Penglai.id("realm_armor_toughness");
    private static final ResourceLocation MOD_MAX_HEALTH = Penglai.id("realm_max_health");
    private static final ResourceLocation MOD_WEAKNESS_ATTACK = Penglai.id("dao_foundation_weakness_attack");
    private static final ResourceLocation MOD_WEAKNESS_MAX_HEALTH = Penglai.id("dao_foundation_weakness_health");
    private static final ResourceLocation MOD_FLIGHT = Penglai.id("daogong_flight");

    private static final double STAND_SPEED_SQR_THRESHOLD = 0.0009;

    private static volatile BiConsumer<ServerPlayer, Integer> artExecutor;
    private static volatile Consumer<ServerPlayer> alchemyExecutor;
    private static volatile ToDoubleFunction<ServerPlayer> formationSpiritProvider;
    private static volatile ToDoubleFunction<ServerPlayer> formationExpMultiplierProvider;
    private static volatile ToIntFunction<ServerPlayer> alchemyFormationBonusProvider;
    private static volatile ToIntFunction<ServerPlayer> alchemyPillBonusProvider;
    private static volatile Consumer<ServerPlayer> immortalArtAwakener;
    private static volatile Predicate<ServerPlayer> tribulationStarter;
    private static volatile Predicate<ServerPlayer> poolUnsealedChecker;
    private static final List<BiConsumer<ServerPlayer, CultivationStage>> BREAKTHROUGH_LISTENERS = new CopyOnWriteArrayList<>();

    private CultivationService() {
    }

    public static void registerArtExecutor(BiConsumer<ServerPlayer, Integer> handler) {
        artExecutor = handler;
    }

    public static void registerAlchemyExecutor(Consumer<ServerPlayer> handler) {
        alchemyExecutor = handler;
    }

    public static void registerFormationSpiritProvider(ToDoubleFunction<ServerPlayer> provider) {
        formationSpiritProvider = provider;
    }

    public static void registerFormationExpMultiplierProvider(ToDoubleFunction<ServerPlayer> provider) {
        formationExpMultiplierProvider = provider;
    }

    public static void registerAlchemyBonusProvider(ToIntFunction<ServerPlayer> formationBonus,
                                                      ToIntFunction<ServerPlayer> pillBonus) {
        alchemyFormationBonusProvider = formationBonus;
        alchemyPillBonusProvider = pillBonus;
    }

    public static void registerImmortalArtAwakener(Consumer<ServerPlayer> awakener) {
        immortalArtAwakener = awakener;
    }

    public static void registerTribulationStarter(Predicate<ServerPlayer> starter) {
        tribulationStarter = starter;
    }

    public static void registerPoolUnsealedChecker(Predicate<ServerPlayer> checker) {
        poolUnsealedChecker = checker;
    }

    public static void registerBreakthroughListener(BiConsumer<ServerPlayer, CultivationStage> listener) {
        if (listener != null) {
            BREAKTHROUGH_LISTENERS.add(listener);
        }
    }

    public static void refreshEnvironmentAndModifiers(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        updateEnvironmentSnapshot(player, data);
        applyRealmModifiers(player, data);
        sync(player, data);
    }

    public static void applyRealmModifiers(ServerPlayer player, CultivationData data) {
        CultivationStage stage = data.stage();
        boolean weakened = data.tribulationWeaknessTicks() > 0;

        AttributeInstance atk = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atk != null) {
            atk.removeModifier(MOD_ATTACK);
            atk.removeModifier(MOD_WEAKNESS_ATTACK);
            if (stage.attackBonus() > 0.0) {
                atk.addTransientModifier(new AttributeModifier(MOD_ATTACK, stage.attackBonus(), AttributeModifier.Operation.ADD_VALUE));
            }
            if (weakened) {
                atk.addTransientModifier(new AttributeModifier(MOD_WEAKNESS_ATTACK, -0.20, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }

        AttributeInstance armor = player.getAttribute(Attributes.ARMOR);
        if (armor != null) {
            armor.removeModifier(MOD_ARMOR);
            if (stage.armorBonus() > 0.0) {
                armor.addTransientModifier(new AttributeModifier(MOD_ARMOR, stage.armorBonus(), AttributeModifier.Operation.ADD_VALUE));
            }
        }

        AttributeInstance toughness = player.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (toughness != null) {
            toughness.removeModifier(MOD_TOUGHNESS);
            if (stage.armorToughnessBonus() > 0.0) {
                toughness.addTransientModifier(new AttributeModifier(MOD_TOUGHNESS, stage.armorToughnessBonus(), AttributeModifier.Operation.ADD_VALUE));
            }
        }

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.removeModifier(MOD_MAX_HEALTH);
            maxHealth.removeModifier(MOD_WEAKNESS_MAX_HEALTH);
            if (stage.maxHealthBonus() > 0.0) {
                maxHealth.addTransientModifier(new AttributeModifier(MOD_MAX_HEALTH, stage.maxHealthBonus(), AttributeModifier.Operation.ADD_VALUE));
            }
            if (weakened) {
                maxHealth.addTransientModifier(new AttributeModifier(MOD_WEAKNESS_MAX_HEALTH, -0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            if (player.getHealth() > player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        }

        // 道宫飞行仅在非蓬莱维度生效，入蓬莱须移除修饰符并关闭飞行状态
        boolean allowFlight = stage.canFlyOutsidePenglai() && !isInPenglai(player);
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight != null) {
            flight.removeModifier(MOD_FLIGHT);
            if (allowFlight) {
                flight.addTransientModifier(new AttributeModifier(MOD_FLIGHT, 1.0, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        if (!allowFlight && !player.isCreative() && !player.isSpectator() && player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
    }

    public static void tickPlayer(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        boolean dirty = false;

        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            if (data.decrementCooldown(i)) {
                dirty = true;
            }
        }
        if (data.hasActiveCooldown() && player.tickCount % 20 == 0) {
            dirty = true;
        }

        if (data.tribulationWeaknessTicks() > 0 && data.decrementTribulationWeakness()) {
            applyRealmModifiers(player, data);
            sendNotice(player, PenglaiNetwork.NoticeKind.INFO, Component.translatable("notice.penglai.tribulation.weakness_recovered"));
            dirty = true;
        }

        if (player.tickCount % 20 == 0) {
            boolean prevInPenglai = data.inPenglai();
            boolean prevAbsorbing = data.passivelyAbsorbing();
            double prevDensity = data.spiritDensity();
            String prevZone = data.ringZoneKey();
            int prevExp = data.exp();
            boolean prevPool = data.inUnsealedPool();
            int prevFormBonus = data.alchemyFormationBonus();
            int prevPillBonus = data.alchemyPillBonus();

            updateEnvironmentSnapshot(player, data);

            if (prevInPenglai != data.inPenglai()) {
                applyRealmModifiers(player, data);
                dirty = true;
            }

            CultivationStage stage = data.stage();
            boolean standingStill = player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() < STAND_SPEED_SQR_THRESHOLD;
            if (data.inPenglai() && standingStill && !stage.isMaxStage() && data.exp() < stage.requiredExp()) {
                double baseGain = stage.passiveExpPerSecond(data.spiritDensity());
                double formMult = queryFormationExpMultiplier(player);
                int gain = baseGain <= 0.0 ? 0 : Math.max(1, (int) Math.round(baseGain * formMult * PenglaiConfig.cultivationExpGainMultiplier));
                data.setPassivelyAbsorbing(gain > 0);
                if (gain > 0) {
                    data.setExp(data.exp() + gain);
                }
            } else {
                data.setPassivelyAbsorbing(false);
            }

            if (prevAbsorbing != data.passivelyAbsorbing()
                    || Math.abs(prevDensity - data.spiritDensity()) >= 0.005
                    || !prevZone.equals(data.ringZoneKey())
                    || prevExp != data.exp()
                    || prevPool != data.inUnsealedPool()
                    || prevFormBonus != data.alchemyFormationBonus()
                    || prevPillBonus != data.alchemyPillBonus()) {
                dirty = true;
            }
        }

        if (dirty) {
            sync(player, data);
        }
    }

    public static void attemptBreakthrough(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        updateEnvironmentSnapshot(player, data);

        if (data.tribulationWeaknessTicks() > 0) {
            int mins = Math.max(1, (data.tribulationWeaknessTicks() + 1199) / 1200);
            sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.tribulation.weakness_blocked", mins));
            sync(player, data);
            return;
        }

        BreakthroughStatus status = data.breakthroughStatus();
        if (status == BreakthroughStatus.NEED_TRIBULATION) {
            Predicate<ServerPlayer> starter = tribulationStarter;
            if (starter != null && starter.test(player)) {
                sync(player, data);
                return;
            }
            sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.breakthrough.need_tribulation"));
            sync(player, data);
            return;
        }

        if (status != BreakthroughStatus.CAN_BREAKTHROUGH) {
            Component msg = switch (status) {
                case NEED_EXP -> Component.translatable("notice.penglai.breakthrough.need_exp");
                case NEED_PENGLAI -> Component.translatable("notice.penglai.breakthrough.need_penglai");
                case NEED_HIGHER_SPIRIT -> Component.translatable(
                        "notice.penglai.breakthrough.need_spirit",
                        (int) Math.round(data.stage().minSpiritDensityToAdvance() * 100.0)
                );
                case MAX_REALM -> Component.translatable("notice.penglai.breakthrough.max_realm");
                default -> Component.translatable("notice.penglai.breakthrough.need_exp");
            };
            sendNotice(player, PenglaiNetwork.NoticeKind.WARNING, msg);
            sync(player, data);
            return;
        }

        long gameTime = player.level().getGameTime();
        CultivationStage oldStage = data.stage();
        CultivationStage nextStage = CultivationStage.byIndex(oldStage.index() + 1);
        int leftover = Math.max(0, data.exp() - oldStage.requiredExp());
        if (oldStage == CultivationStage.HUALONG_9 && data.activePoeBuffTier(gameTime) >= 2) {
            leftover += GREATER_BARRIER_REFUND_EXP;
        }
        data.setStageIndex(nextStage.index());
        data.setExp(leftover);
        data.setPassivelyAbsorbing(false);

        applyRealmModifiers(player, data);
        onStageAdvanced(player, oldStage, nextStage);
        sync(player, data);
    }

    public static void triggerPoolBreakthroughBonus(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        if (data.firstPoolUsed()) {
            return;
        }
        data.setFirstPoolUsed(true);
        CultivationStage oldStage = data.stage();

        if (oldStage.index() >= CultivationStage.XIANTAI_2.index()) {
            if (!oldStage.isMaxStage()) {
                data.setExp(oldStage.requiredExp());
            }
            // 仙二不跳过九天紫霄神雷，改为补满修为并赐予 10 分钟化仙润体护佑
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 12000, 0, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 12000, 1, false, true));
            player.setAbsorptionAmount(Math.max(player.getAbsorptionAmount(), 8.0F));
            sendNotice(player, PenglaiNetwork.NoticeKind.BREAKTHROUGH,
                    Component.translatable("notice.penglai.pool.first_bonus_xiantai2"));
        } else {
            CultivationStage nextStage = CultivationStage.byIndex(oldStage.index() + 1);
            data.setStageIndex(nextStage.index());
            data.setExp(0);
            data.setPassivelyAbsorbing(false);
            applyRealmModifiers(player, data);
            onStageAdvanced(player, oldStage, nextStage);
            sendNotice(player, PenglaiNetwork.NoticeKind.BREAKTHROUGH,
                    Component.translatable("notice.penglai.pool.first_bonus",
                            Component.translatable(nextStage.translationKey())));
        }

        player.setHealth(player.getMaxHealth());
        sync(player, data);
    }

    public static void applyTribulationResult(ServerPlayer player, boolean success) {
        CultivationData data = PenglaiAttachments.get(player);
        CultivationStage oldStage = data.stage();

        if (success) {
            data.setStageIndex(CultivationStage.XIANTAI_3.index());
            data.setExp(0);
            data.setTribulationWeaknessTicks(0);
            data.setPassivelyAbsorbing(false);
            applyRealmModifiers(player, data);
            player.setHealth(player.getMaxHealth());
            player.getFoodData().setFoodLevel(20);
            player.getFoodData().setSaturation(20.0F);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.05F);
            if (player.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(),
                        48, 1.5, 2.0, 1.5, 0.08);
                sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.2, player.getZ(),
                        32, 1.2, 1.6, 1.2, 0.15);
            }
            sendNotice(player, PenglaiNetwork.NoticeKind.BREAKTHROUGH,
                    Component.translatable("notice.penglai.tribulation.success"));
            onStageAdvanced(player, oldStage, CultivationStage.XIANTAI_3);
            Consumer<ServerPlayer> awakener = immortalArtAwakener;
            if (awakener != null) {
                awakener.accept(player);
            }
        } else {
            data.setStageIndex(CultivationStage.XIANTAI_1.index());
            data.setExp(0);
            data.setTribulationWeaknessTicks(TRIBULATION_WEAKNESS_DURATION_TICKS);
            data.setPassivelyAbsorbing(false);
            applyRealmModifiers(player, data);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.8F, 0.7F);
            sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.tribulation.failed"));
        }

        sync(player, data);
    }

    public static boolean addLearnedArt(ServerPlayer player, ResourceLocation artId) {
        if (artId == null || CultivationData.EMPTY_ID.equals(artId)) {
            return false;
        }
        CultivationData data = PenglaiAttachments.get(player);
        boolean added = data.learnedArts().add(artId);
        if (added) {
            sync(player, data);
        }
        return added;
    }

    public static void handleCastArt(ServerPlayer player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= CultivationData.ART_SLOTS) {
            return;
        }
        CultivationData data = PenglaiAttachments.get(player);
        if (data.stage().unlockedArtSlots() <= slotIndex) {
            sendNotice(player, PenglaiNetwork.NoticeKind.WARNING, Component.translatable("notice.penglai.art.locked"));
            return;
        }
        ResourceLocation artId = data.equippedArt(slotIndex);
        if (CultivationData.EMPTY_ID.equals(artId)) {
            sendNotice(player, PenglaiNetwork.NoticeKind.INFO, Component.translatable("notice.penglai.art.empty_slot", slotIndex + 1));
            return;
        }
        if (data.slotCooldownTicks(slotIndex) > 0) {
            sendNotice(player, PenglaiNetwork.NoticeKind.INFO, Component.translatable("notice.penglai.art.cooldown"));
            return;
        }
        BiConsumer<ServerPlayer, Integer> executor = artExecutor;
        if (executor != null) {
            executor.accept(player, slotIndex);
            return;
        }
        sendNotice(player, PenglaiNetwork.NoticeKind.INFO, Component.translatable("notice.penglai.art.placeholder"));
    }

    public static void handleTriggerAlchemy(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        if (!data.alchemyCodexLearned()) {
            sendNotice(player, PenglaiNetwork.NoticeKind.WARNING, Component.translatable("notice.penglai.alchemy.no_codex"));
            return;
        }
        Consumer<ServerPlayer> executor = alchemyExecutor;
        if (executor != null) {
            executor.accept(player);
            return;
        }
        sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                Component.translatable("notice.penglai.alchemy.placeholder", data.stage().alchemySuccessPercent()));
    }

    public static void handleEquipArt(ServerPlayer player, int slotIndex, ResourceLocation artId) {
        if (slotIndex < 0 || slotIndex >= CultivationData.ART_SLOTS) {
            return;
        }
        CultivationData data = PenglaiAttachments.get(player);
        if (data.stage().unlockedArtSlots() <= slotIndex) {
            sendNotice(player, PenglaiNetwork.NoticeKind.WARNING, Component.translatable("notice.penglai.art.locked"));
            return;
        }
        if (data.slotCooldownTicks(slotIndex) > 0) {
            sendNotice(player, PenglaiNetwork.NoticeKind.WARNING, Component.translatable("notice.penglai.art.cooldown"));
            return;
        }
        if (artId == null || CultivationData.EMPTY_ID.equals(artId)) {
            data.setEquippedArt(slotIndex, CultivationData.EMPTY_ID);
            sync(player, data);
            return;
        }
        if (!data.learnedArts().contains(artId)) {
            sendNotice(player, PenglaiNetwork.NoticeKind.WARNING, Component.translatable("notice.penglai.art.not_learned"));
            return;
        }
        var artOpt = cn.star.penglai.art.PenglaiArtRegistry.get(artId);
        if (artOpt.isEmpty() || artOpt.get().tier() == cn.star.penglai.art.ArtTier.SIJI_WEAPON) {
            return;
        }
        data.setEquippedArt(slotIndex, artId);
        sync(player, data);
    }

    public static void setStage(ServerPlayer player, int stageIndex) {
        CultivationData data = PenglaiAttachments.get(player);
        data.setStageIndex(stageIndex);
        data.setExp(0);
        updateEnvironmentSnapshot(player, data);
        applyRealmModifiers(player, data);
        sync(player, data);
    }

    public static void addExp(ServerPlayer player, int delta) {
        CultivationData data = PenglaiAttachments.get(player);
        int adjusted = delta > 0
                ? Math.max(1, (int) Math.round(delta * PenglaiConfig.cultivationExpGainMultiplier))
                : delta;
        data.setExp(data.exp() + adjusted);
        updateEnvironmentSnapshot(player, data);
        sync(player, data);
    }

    public static void setAlchemyCodex(ServerPlayer player, boolean learned) {
        CultivationData data = PenglaiAttachments.get(player);
        data.setAlchemyCodexLearned(learned);
        sync(player, data);
    }

    public static void setTestCooldown(ServerPlayer player, int slotIndex, int ticks) {
        if (slotIndex < 0 || slotIndex >= CultivationData.ART_SLOTS) {
            return;
        }
        CultivationData data = PenglaiAttachments.get(player);
        int clamped = Math.max(0, ticks);
        data.setSlotCooldown(slotIndex, clamped, clamped);
        sync(player, data);
    }

    public static void sync(ServerPlayer player, CultivationData data) {
        PenglaiNetwork.sendToPlayer(player, new PenglaiNetwork.SyncCultivationPayload(data.copy()));
    }

    public static void sendNotice(ServerPlayer player, PenglaiNetwork.NoticeKind kind, Component title) {
        PenglaiNetwork.sendToPlayer(player, new PenglaiNetwork.CultivationNoticePayload(kind, title));
    }

    private static void onStageAdvanced(ServerPlayer player, CultivationStage oldStage, CultivationStage nextStage) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.85F, 1.15F);
        sendNotice(player, PenglaiNetwork.NoticeKind.BREAKTHROUGH,
                Component.translatable("notice.penglai.breakthrough.success", Component.translatable(nextStage.translationKey())));

        if (oldStage.index() < 5 && nextStage.index() >= 5) {
            sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK, Component.translatable("notice.penglai.unlock.daogong"));
        } else if (oldStage.index() < 10 && nextStage.index() >= 10) {
            sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK, Component.translatable("notice.penglai.unlock.siji"));
        } else if (oldStage.index() < 14 && nextStage.index() >= 14) {
            sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK, Component.translatable("notice.penglai.unlock.hualong"));
        } else if (oldStage.index() < 23 && nextStage.index() >= 23) {
            sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK, Component.translatable("notice.penglai.unlock.xiantai"));
            Consumer<ServerPlayer> awakener = immortalArtAwakener;
            if (awakener != null) {
                awakener.accept(player);
            }
        }

        for (BiConsumer<ServerPlayer, CultivationStage> listener : BREAKTHROUGH_LISTENERS) {
            listener.accept(player, nextStage);
        }
    }

    private static void updateEnvironmentSnapshot(ServerPlayer player, CultivationData data) {
        boolean inPenglai = isInPenglai(player);
        data.setInPenglai(inPenglai);
        data.setGameTimeSnapshot(player.level().getGameTime());

        Predicate<ServerPlayer> poolChecker = poolUnsealedChecker;
        data.setInUnsealedPool(inPenglai && poolChecker != null && poolChecker.test(player));

        double formationBonus = 0.0;
        ToDoubleFunction<ServerPlayer> spiritProvider = formationSpiritProvider;
        if (spiritProvider != null) {
            formationBonus = Math.max(0.0, spiritProvider.applyAsDouble(player));
        }

        ToIntFunction<ServerPlayer> alchForm = alchemyFormationBonusProvider;
        data.setAlchemyFormationBonus(alchForm == null ? 0 : alchForm.applyAsInt(player));
        ToIntFunction<ServerPlayer> alchPill = alchemyPillBonusProvider;
        data.setAlchemyPillBonus(alchPill == null ? 0 : alchPill.applyAsInt(player));

        if (inPenglai) {
            double density = PenglaiRingGeometry.getSpiritDensity(player.getX(), player.getZ());
            data.setSpiritDensity(Math.min(1.0, density + formationBonus));
            data.setRingZoneKey(PenglaiRingGeometry.getRingZone(player.getX(), player.getZ()).key());
        } else {
            data.setSpiritDensity(Math.min(1.0, formationBonus));
            data.setPassivelyAbsorbing(false);
            if (player.level().dimension().equals(Level.OVERWORLD)) {
                data.setRingZoneKey("overworld");
            } else {
                data.setRingZoneKey(player.level().dimension().location().getPath());
            }
        }
    }

    private static double queryFormationExpMultiplier(ServerPlayer player) {
        ToDoubleFunction<ServerPlayer> provider = formationExpMultiplierProvider;
        if (provider == null) {
            return 1.0;
        }
        return Math.max(1.0, provider.applyAsDouble(player));
    }

    private static boolean isInPenglai(ServerPlayer player) {
        return player.level().dimension().equals(PenglaiDimensions.PENGLAI_LEVEL);
    }
}
