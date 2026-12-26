package cn.star.penglai.art;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.AlchemyBuffData;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.entity.saint.ShenliuBossEntity;
import cn.star.penglai.entity.saint.ZhenlongBossEntity;
import cn.star.penglai.equipment.AccessoryLookup;
import cn.star.penglai.equipment.PenglaiEquipmentItems;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.network.S2CVfxBurstPayload;
import cn.star.penglai.tribulation.TribulationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class ArtExecutionHandler {
    private ArtExecutionHandler() {
    }

    public static void castSlot(ServerPlayer player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= CultivationData.ART_SLOTS) {
            return;
        }
        CultivationData data = PenglaiAttachments.get(player);
        if (data.stage().unlockedArtSlots() <= slotIndex) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.art.locked"));
            return;
        }
        ResourceLocation artId = data.equippedArt(slotIndex);
        if (CultivationData.EMPTY_ID.equals(artId)) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable("notice.penglai.art.empty_slot", slotIndex + 1));
            return;
        }
        if (data.slotCooldownTicks(slotIndex) > 0) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable("notice.penglai.art.cooldown"));
            return;
        }
        Optional<AbstractPenglaiArt> artOpt = PenglaiArtRegistry.get(artId);
        if (artOpt.isEmpty()) {
            return;
        }
        AbstractPenglaiArt art = artOpt.get();
        if (data.stageIndex() < art.minStageIndex()) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.art.realm_too_low", art.displayName()));
            return;
        }
        ResourceLocation prevArt = ArtDamageHelper.pushCurrentArt(art.id());
        boolean executed;
        try {
            executed = art.execute(player);
        } finally {
            ArtDamageHelper.popCurrentArt(prevArt);
        }
        if (!executed) {
            return;
        }
        int cd = art.cooldownTicks();
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        double cdMult = AccessoryLookup.getArtCooldownMultiplier(player)
                * (1.0 - AlchemyBuffData.getCooldownReductionRatio(player));
        if (state.wanxianBuffTicks() > 0) {
            cdMult *= 0.75;
        }
        if (state.chronosHasteTicks() > 0) {
            cdMult *= 0.65;
        }
        cdMult = Math.max(1.0 - AlchemyBuffData.MAX_COOLDOWN_REDUCTION, cdMult);
        cd = Math.max(20, (int) Math.round(cd * cdMult));
        data.setSlotCooldown(slotIndex, cd, cd);
        CultivationService.sync(player, data);
    }

    public static boolean castWeaponArt(ServerPlayer player, ItemStack weapon) {
        if (weapon == null || weapon.isEmpty()) {
            return false;
        }
        WeaponArtComponent comp = weapon.get(PenglaiArtDataComponents.WEAPON_ART.get());
        if (comp == null || comp.isEmpty()) {
            return false;
        }
        Optional<AbstractPenglaiArt> artOpt = PenglaiArtRegistry.get(comp.artId());
        if (artOpt.isEmpty() || artOpt.get().tier() != ArtTier.SIJI_WEAPON) {
            return false;
        }
        AbstractPenglaiArt art = artOpt.get();
        CultivationData data = PenglaiAttachments.get(player);
        if (data.stageIndex() < ArtTier.SIJI_WEAPON.minStageIndex()) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.art.realm_too_low", art.displayName()));
            return false;
        }
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        if (state.weaponArtCooldownTicks() > 0) {
            return false;
        }
        if (PenglaiArtRegistry.LUANGU_AXE.equals(art.id())) {
            state.setLuanguPendingTicks(12);
            state.setPendingWeaponStack(weapon);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 2, false, false, false));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.PLAYERS, 0.85F, 0.6F);
        } else if (!art.execute(player)) {
            return false;
        }
        double cdMult = AccessoryLookup.getWeaponArtCooldownMultiplier(player, art.id())
                * (1.0 - AlchemyBuffData.getCooldownReductionRatio(player));
        if (state.chronosHasteTicks() > 0) {
            cdMult *= 0.65;
        }
        cdMult = Math.max(1.0 - AlchemyBuffData.MAX_COOLDOWN_REDUCTION, cdMult);
        int cd = Math.max(20, (int) Math.round(art.cooldownTicks() * cdMult));
        state.setWeaponArtCooldownTicks(cd);
        if (!player.getAbilities().instabuild && weapon.isDamageableItem()
                && !AlchemyBuffData.isFreeWeaponArtDurability(player)) {
            int maxConsume = Math.max(0, weapon.getMaxDamage() - weapon.getDamageValue() - 1);
            int cost = Math.min(art.durabilityCost(), maxConsume);
            if (cost > 0) {
                weapon.hurtAndBreak(cost, player, EquipmentSlot.MAINHAND);
            }
        }
        player.getCooldowns().addCooldown(weapon.getItem(), Math.min(cd, 40));
        return true;
    }

    public static ResourceLocation awakenImmortalArt(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        if (!CultivationData.EMPTY_ID.equals(data.immortalArtId())) {
            return data.immortalArtId();
        }
        ResourceLocation drawn = ImmortalArtPoolSavedData.get(player.server)
                .drawOrFallback(player.getUUID(), player.getRandom());
        data.setImmortalArtId(drawn);
        data.learnedArts().add(drawn);
        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            if (CultivationData.EMPTY_ID.equals(data.equippedArt(i))) {
                data.setEquippedArt(i, drawn);
                break;
            }
        }
        CultivationService.sync(player, data);
        PenglaiArtRegistry.get(drawn).ifPresent(art -> {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK,
                    Component.translatable("notice.penglai.immortal_art.awakened", art.displayName()));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.9F, 1.0F);
        });
        return drawn;
    }

    public static boolean sacrificeBoundSaint(ServerPlayer player) {
        String saintId = ArtCultivationBridge.getBoundSaintId(player);
        if (saintId.isEmpty()) {
            return false;
        }
        ArtCultivationBridge.setBoundSaintId(player, "");
        player.setHealth(player.getMaxHealth());
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 5, false, true));
        player.setAbsorptionAmount(Math.max(player.getAbsorptionAmount(), 24.0F));
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        state.setTribulationWardTicks(200);
        state.grantShield(24, 200);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.05F);
        if (player.level() instanceof ServerLevel sl) {
            ArtVfxProfiles.burst(sl, S2CVfxBurstPayload.BURST_RUNE_PULSE,
                    player.position().add(0.0, 1.0, 0.0), 0xFFD98CEB, 0xFF3D1C52, 4.5F, 48);
        }
        notify(player, "notice.penglai.xushen.sacrifice");
        return true;
    }

    public static void executeLuanguRelease(ServerPlayer player, ItemStack weapon) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float mult = 5.0F * (float) AccessoryLookup.getWeaponArtDamageMultiplier(player, PenglaiArtRegistry.LUANGU_AXE);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * mult;
        Vec3 start = player.position().add(look.scale(1.6)).add(0.0, 0.6, 0.0);
        ArtEffectEntity e = ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.LUANGU_AXE, ArtTier.SIJI_WEAPON, start, dmg);
        e.setVelocityVec(look.scale(0.85));
        e.setYRotDeg(player.getYRot());
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.LUANGU_AXE, start, 3.2F, 22);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.IRON_GOLEM_ATTACK, SoundSource.PLAYERS, 1.0F, 0.55F);
    }

    public static boolean canSubjugateSaint(LivingEntity target) {
        if (target instanceof ZhenlongBossEntity zl) {
            return zl.canBeSubjugatedByXushen();
        }
        if (target instanceof ShenliuBossEntity sl) {
            return sl.canBeSubjugatedByXushen();
        }
        return ArtDamageHelper.isXiantaiTwoSaint(target) && target.getHealth() <= target.getMaxHealth() * 0.20F;
    }

    public static void completeXushenBind(ServerPlayer player, LivingEntity saint) {
        if (saint instanceof ZhenlongBossEntity zl) {
            if (!zl.subjugateByXushen(player)) {
                notify(player, "notice.penglai.xushen.interrupted");
            }
            return;
        }
        if (saint instanceof ShenliuBossEntity sl) {
            if (!sl.subjugateByXushen(player)) {
                notify(player, "notice.penglai.xushen.interrupted");
            }
            return;
        }
        String key = ArtDamageHelper.saintKeyForEntity(saint);
        if (key.isEmpty()) {
            return;
        }
        ArtCultivationBridge.setBoundSaintId(player, key);
        saint.getPersistentData().putUUID("penglai_master_uuid", player.getUUID());
        if (player.level() instanceof ServerLevel sl) {
            ArtVfxProfiles.burst(sl, PenglaiArtRegistry.XUSHEN_SHU, saint.position().add(0.0, 1.0, 0.0), 3.8F, 40);
            sl.playSound(null, saint.getX(), saint.getY(), saint.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.2F);
        }
        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK,
                Component.translatable("notice.penglai.xushen.bound", saint.getDisplayName()));
    }

    // ---- 事件回调触发器 ----

    static void pulseBellShockwave(ServerPlayer player, float damage) {
        ServerLevel level = player.serverLevel();
        ArtVfxProfiles.burst(level, S2CVfxBurstPayload.BURST_RUNE_PULSE,
                player.position().add(0.0, 1.0, 0.0), 0xFFF2CC66, 0xFF6E481B, 4.0F, 24);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 4.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, damage, false);
            pushFrom(e, player.position(), 0.75, 0.25);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.85F, 1.1F);
    }

    static void triggerXuanjiaCounterPulse(ServerPlayer player, boolean wasHit) {
        ServerLevel level = player.serverLevel();
        float mult = wasHit ? 3.1F : 1.6F;
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * mult;
        ArtVfxProfiles.burst(level, id("xuanjia_fanzhen"), player.position().add(0.0, 0.8, 0.0), 4.0F, wasHit ? 28 : 14);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 4.2)) {
            ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
            if (wasHit) {
                ArtDamageHelper.applyStun(e, 30, 15, 200);
            }
            pushFrom(e, player.position(), wasHit ? 0.85 : 0.45, 0.28);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0F, wasHit ? 0.7F : 1.0F);
    }

    static void triggerVoidFormExitBurst(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float dmg = 26.0F + 1.45F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.burst(level, id("huadao_guixu"), player.position().add(0.0, 1.0, 0.0), 6.0F, 36);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 6.0)) {
            ArtDamageHelper.dealConceptualDamage(player, e, dmg);
            pushFrom(e, player.position(), 0.75, 0.30);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.8F, 1.3F);
    }

    static void triggerTijieEscape(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 back = flattenLook(player.getLookAngle()).scale(-1.0);
        Vec3 dest = findSafeStep(player, origin, back, 6.0);
        ArtVfxProfiles.burst(level, id("tijie_huashen"), origin.add(0.0, 1.0, 0.0), 5.5F, 40);
        for (LivingEntity e : nearbyEnemies(level, player, origin, 5.5)) {
            ArtDamageHelper.dealConceptualDamage(player, e, 45.0F);
        }
        player.setHealth(Math.max(4.0F, player.getMaxHealth() * 0.40F));
        player.teleportTo(dest.x, dest.y, dest.z);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 2, false, true, true));
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    static void spawnStepLotus(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position().add(0.0, 0.1, 0.0);
        ArtVfxProfiles.spawnOverride(level, player, id("bubu_shenglian"), ArtTier.HUALONG_HIGH, pos, 1.8F, 1.2F, 50, 0.0F);
        ArtCombatEvents.scheduleTask(player, 4, 10, 50, (sl, owner, elapsed) -> {
            for (ServerPlayer ally : sl.players()) {
                if (ally.distanceToSqr(pos) <= 4.0 && (ally == owner || ally.isAlliedTo(owner))) {
                    ally.heal(3.5F * healBonus(owner));
                }
            }
            for (LivingEntity foe : nearbyEnemies(sl, owner, pos, 2.2)) {
                ArtDamageHelper.dealMagicDamage(owner, foe, 7.5F, false);
                return false;
            }
            return true;
        });
    }

    static LivingEntity findClosestEnemy(ServerPlayer player, double range) {
        LivingEntity best = null;
        double bestSq = range * range;
        for (LivingEntity e : nearbyEnemies(player.serverLevel(), player, player.position(), range)) {
            double d = e.distanceToSqr(player);
            if (d < bestSq) {
                bestSq = d;
                best = e;
            }
        }
        return best;
    }

    // =========================================================================
    // 道宫 · 小法术（30 门 = 既有 6 + 新增 24）
    // =========================================================================

    static boolean castYuleiShu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 18.0);
        Vec3 pos = target != null ? target.position() : raycastPoint(player, 18.0);
        float dmg = 8.0F + 0.85F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.YULEI_SHU, ArtTier.DAOGONG_MINOR, pos, 0.0F);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.YULEI_SHU, pos.add(0.0, 0.8, 0.0), 2.2F, 18);
        if (target != null) {
            float mult = target.isInWaterRainOrBubble() ? 1.25F : 1.0F;
            ArtDamageHelper.dealMagicDamage(player, target, dmg * mult, true);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2, false, true, true));
        } else {
            for (LivingEntity e : nearbyEnemies(level, player, pos, 2.2)) {
                float mult = e.isInWaterRainOrBubble() ? 1.25F : 1.0F;
                ArtDamageHelper.dealMagicDamage(player, e, dmg * mult, true);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2, false, true, true));
            }
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.65F, 1.35F);
        return true;
    }

    static boolean castShenhuoJue(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float dmg = (5.0F + 0.45F * ArtDamageHelper.getPlayerTotalAttack(player)) * fireEquipMult(player);
        Vec3 baseLook = player.getLookAngle().normalize();
        Vec3 start = player.getEyePosition().add(baseLook.scale(0.8));
        for (int i = -1; i <= 1; i++) {
            Vec3 dir = baseLook.yRot(i * 14.0F * Mth.DEG_TO_RAD);
            ArtEffectEntity e = ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.SHENHUO_JUE, ArtTier.DAOGONG_MINOR, start, dmg);
            e.setVelocityVec(dir.scale(0.85));
            e.setYRotDeg(player.getYRot() + i * 14.0F);
        }
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.SHENHUO_JUE, start, 1.6F, 14);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7F, 1.2F);
        return true;
    }

    static boolean castLuoshuiFu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.heal(4.0F * healBonus(player));
        player.clearFire();
        player.removeEffect(MobEffects.POISON);
        PenglaiArtEntities.getState(player).grantShield(8, 120);
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.LUOSHUI_FU, ArtTier.DAOGONG_MINOR,
                player.position().add(0.0, 0.12, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.LUOSHUI_FU, player.position().add(0.0, 0.5, 0.0), 4.5F, 22);
        float dmg = (6.0F + 0.50F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 5.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            pushFrom(e, player.position(), 0.65, 0.25);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true, true));
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_SPLASH, SoundSource.PLAYERS, 0.85F, 1.2F);
        return true;
    }

    static boolean castQingfengRen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float dmg = (5.0F + 0.65F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        Vec3 dir = player.getLookAngle().normalize();
        Vec3 start = player.getEyePosition().add(dir.scale(0.9));
        for (int i = 0; i < 2; i++) {
            float offset = i == 0 ? -0.25F : 0.25F;
            ArtEffectEntity e = ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.QINGFENG_REN, ArtTier.DAOGONG_MINOR,
                    start.add(0.0, offset, 0.0), dmg);
            e.setVelocityVec(dir.scale(1.05));
            e.setYRotDeg(player.getYRot());
            e.setXRotDeg(i == 0 ? 18.0F : -18.0F);
        }
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.QINGFENG_REN, start, 1.5F, 12);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.75F, 1.45F);
        return true;
    }

    static boolean castHuichunLu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.heal(player.getMaxHealth() * 0.20F * healBonus(player));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, true, true));
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.HUICHUN_LU, ArtTier.DAOGONG_MINOR,
                player.position().add(0.0, 2.2, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.HUICHUN_LU, player.position().add(0.0, 1.0, 0.0), 2.0F, 18);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.35F);
        return true;
    }

    static boolean castXuanshiZhang(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 wallPos = player.position().add(look.scale(2.5));
        ArtEffectEntity wall = ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.XUANSHI_ZHANG, ArtTier.DAOGONG_MINOR, wallPos, 0.0F);
        wall.setYRotDeg(player.getYRot());
        wall.setWardHp(45);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.XUANSHI_ZHANG, wallPos.add(0.0, 1.0, 0.0), 2.0F, 14);
        level.playSound(null, wallPos.x, wallPos.y, wallPos.z, SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 0.9F, 0.75F);
        return true;
    }

    static boolean castGengjinJianzhi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 22.0);
        Vec3 end = target != null ? target.position().add(0.0, target.getBbHeight() * 0.5, 0.0) : raycastPoint(player, 22.0);
        spawnBeam(level, player, id("gengjin_jianzhi"), ArtTier.DAOGONG_MINOR, player.getEyePosition(), end);
        if (target != null) {
            float dmg = 6.5F + 0.65F * ArtDamageHelper.getPlayerTotalAttack(player);
            dealPierceMagic(player, target, dmg, 0.25F);
            ArtVfxProfiles.burst(level, id("gengjin_jianzhi"), end, 1.5F, 14);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.85F, 1.7F);
        return true;
    }

    static boolean castQingmuFuling(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 16.0);
        ArtVfxProfiles.spawn(level, player, id("qingmu_fuling"), ArtTier.DAOGONG_MINOR, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("qingmu_fuling"), pos, 3.0F, 18);
        float dmg = 5.0F + 0.45F * ArtDamageHelper.getPlayerTotalAttack(player);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 3.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            if (ArtDamageHelper.isBossLike(e)) {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, true, true));
            } else {
                ArtDamageHelper.applyStun(e, 40, 20, 160);
            }
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.VINE_PLACE, SoundSource.PLAYERS, 0.9F, 0.9F);
        return true;
    }

    static boolean castXuanbingCi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 14.0);
        Vec3 pos = target != null ? target.position() : raycastPoint(player, 14.0);
        spawnBeam(level, player, id("xuanbing_ci"), ArtTier.DAOGONG_MINOR, player.getEyePosition(), pos.add(0.0, 0.8, 0.0));
        float dmg = (7.0F + 0.60F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        if (target != null) {
            ArtDamageHelper.dealMagicDamage(player, target, dmg, false);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, true, true));
            ArtVfxProfiles.burst(level, id("xuanbing_ci"), target.position().add(0.0, 0.9, 0.0), 1.8F, 16);
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.75F, 1.55F);
        return true;
    }

    static boolean castYufengBu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 dest = findSafeStep(player, origin, look, 8.5);
        spawnBeam(level, player, id("yufeng_bu"), ArtTier.DAOGONG_MINOR, origin.add(0.0, 0.9, 0.0), dest.add(0.0, 0.9, 0.0));
        player.teleportTo(dest.x, dest.y, dest.z);
        player.fallDistance = 0.0F;
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, false, true, true));
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.8F, 1.5F);
        return true;
    }

    static boolean castXinghuiDan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 20.0);
        if (target == null) {
            target = findClosestEnemy(player, 16.0);
        }
        Vec3 pos = target != null ? target.position() : raycastPoint(player, 18.0);
        spawnBeam(level, player, id("xinghui_dan"), ArtTier.DAOGONG_MINOR, player.getEyePosition(), pos.add(0.0, 0.9, 0.0));
        if (target != null) {
            float dmg = 6.0F + 0.55F * ArtDamageHelper.getPlayerTotalAttack(player);
            ArtDamageHelper.dealMagicDamage(player, target, dmg, false);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, false, false, true));
            ArtVfxProfiles.burst(level, id("xinghui_dan"), pos.add(0.0, 0.9, 0.0), 1.6F, 14);
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.6F);
        return true;
    }

    static boolean castLiuhuoFu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 16.0);
        float dmg = (7.5F + 0.65F * ArtDamageHelper.getPlayerTotalAttack(player)) * fireEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("liuhuo_fu"), ArtTier.DAOGONG_MINOR, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("liuhuo_fu"), pos.add(0.0, 0.5, 0.0), 2.8F, 22);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 2.8)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            e.igniteForSeconds(3.0F);
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.65F, 1.35F);
        return true;
    }

    static boolean castHanwuYin(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position().add(flattenLook(player.getLookAngle()).scale(2.8));
        ArtVfxProfiles.spawn(level, player, id("hanwu_yin"), ArtTier.DAOGONG_MINOR, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("hanwu_yin"), pos.add(0.0, 0.8, 0.0), 4.0F, 20);
        float dmg = (5.5F + 0.45F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 4.5)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, true, true));
            applyWeakAtk(e, 80, 0.80F);
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.SNOW_BREAK, SoundSource.PLAYERS, 0.85F, 0.8F);
        return true;
    }

    static boolean castJinzhongHu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        state.grantShield(10, 120);
        state.setGoldenBell(120, 5, false);
        ArtVfxProfiles.spawn(level, player, id("jinzhong_hu"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 0.8, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("jinzhong_hu"), player.position().add(0.0, 1.0, 0.0), 2.0F, 16);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.85F, 1.2F);
        return true;
    }

    static boolean castQingyinZhen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.removeEffect(MobEffects.BLINDNESS);
        ArtVfxProfiles.spawn(level, player, id("qingyin_zhen"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 0.2, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("qingyin_zhen"), player.position().add(0.0, 0.8, 0.0), 4.5F, 18);
        float dmg = 6.0F + 0.50F * ArtDamageHelper.getPlayerTotalAttack(player);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 4.5)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            if (e instanceof Mob mob && !ArtDamageHelper.isBossLike(mob)) {
                mob.getNavigation().stop();
                mob.setTarget(null);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.9F, 1.4F);
        return true;
    }

    static boolean castDikunCi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 origin = player.position();
        float dmg = 7.5F + 0.60F * ArtDamageHelper.getPlayerTotalAttack(player);
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 4; i++) {
            Vec3 p = origin.add(look.scale(i * 2.1));
            ArtVfxProfiles.spawnOverride(level, player, id("dikun_ci"), ArtTier.DAOGONG_MINOR, p, 1.4F, 2.2F, 18, 0.0F);
            for (LivingEntity e : nearbyEnemies(level, player, p, 1.8)) {
                if (hit.add(e.getUUID())) {
                    ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
                    e.setDeltaMovement(e.getDeltaMovement().x, 0.38, e.getDeltaMovement().z);
                    e.hurtMarked = true;
                }
            }
        }
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.GRAVEL_BREAK, SoundSource.PLAYERS, 0.95F, 0.65F);
        return true;
    }

    static boolean castFeiyeLiu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float dmg = 2.2F + 0.18F * ArtDamageHelper.getPlayerTotalAttack(player);
        Vec3 baseLook = player.getLookAngle().normalize();
        ArtCombatEvents.scheduleTask(player, 0, 3, 12, (sl, owner, elapsed) -> {
            Vec3 start = owner.getEyePosition().add(baseLook.scale(0.8));
            LivingEntity target = raycastLiving(owner, 14.0);
            if (target != null) {
                ArtDamageHelper.dealMagicDamage(owner, target, dmg, false);
                ArtVfxProfiles.burst(sl, id("feiye_liu"), target.position().add(0.0, 0.9, 0.0), 1.0F, 6);
            } else {
                ArtVfxProfiles.burst(sl, id("feiye_liu"), start.add(baseLook.scale(4.0)), 1.0F, 5);
            }
            sl.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.AZALEA_LEAVES_HIT, SoundSource.PLAYERS, 0.7F, 1.6F);
            return true;
        });
        return true;
    }

    static boolean castZidianShan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 back = flattenLook(player.getLookAngle()).scale(-1.0);
        Vec3 dest = findSafeStep(player, origin, back, 5.0);
        player.teleportTo(dest.x, dest.y, dest.z);
        ArtVfxProfiles.spawn(level, player, id("zidian_shan"), ArtTier.DAOGONG_MINOR, origin.add(0.0, 0.9, 0.0), 0.0F);
        float dmg = 6.5F + 0.55F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtCombatEvents.scheduleOnce(player, 10, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("zidian_shan"), origin.add(0.0, 0.9, 0.0), 2.8F, 22);
            for (LivingEntity e : nearbyEnemies(sl, owner, origin, 2.8)) {
                ArtDamageHelper.dealMagicDamage(owner, e, dmg, true);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1, false, true, true));
            }
            sl.playSound(null, origin.x, origin.y, origin.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.6F, 1.6F);
            return false;
        });
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.75F, 1.4F);
        return true;
    }

    static boolean castYuluJing(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.heal(5.0F * healBonus(player));
        cleanseCount(player, 2);
        ArtVfxProfiles.spawn(level, player, id("yulu_jing"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 1.0, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("yulu_jing"), player.position().add(0.0, 1.0, 0.0), 2.2F, 16);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.6F, 1.5F);
        return true;
    }

    static boolean castPowangMou(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, false, false, true));
        PenglaiArtEntities.getState(player).setTrueSightNextHitTicks(160);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 24.0)) {
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0, false, false, true));
        }
        ArtVfxProfiles.spawn(level, player, id("powang_mou"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 1.5, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("powang_mou"), player.position().add(0.0, 1.5, 0.0), 3.0F, 16);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.85F, 1.65F);
        return true;
    }

    static boolean castYanxiaYin(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setStealthTicks(80);
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 80, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0, false, false, true));
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(20.0))) {
            if (mob.getTarget() == player && !ArtDamageHelper.isBossLike(mob)) {
                mob.setTarget(null);
            }
        }
        ArtVfxProfiles.spawn(level, player, id("yanxia_yin"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 0.8, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("yanxia_yin"), player.position().add(0.0, 0.8, 0.0), 2.5F, 18);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.55F, 1.5F);
        return true;
    }

    static boolean castChiyanHuan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        float dmg = (7.0F + 0.55F * ArtDamageHelper.getPlayerTotalAttack(player)) * fireEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("chiyan_huan"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 0.3, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("chiyan_huan"), player.position().add(0.0, 0.6, 0.0), 4.0F, 22);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 4.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            e.igniteForSeconds(3.0F);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_AMBIENT, SoundSource.PLAYERS, 0.85F, 1.25F);
        return true;
    }

    static boolean castBihaiBo(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float dmg = (6.5F + 0.55F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        player.clearFire();
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 4; i++) {
            Vec3 p = player.position().add(look.scale(i * 2.0));
            for (LivingEntity e : nearbyEnemies(level, player, p, 2.2)) {
                if (hit.add(e.getUUID())) {
                    ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
                    e.clearFire();
                    pushAlong(e, look, 0.85, 0.22);
                }
            }
        }
        ArtEffectEntity wave = ArtVfxProfiles.spawn(level, player, id("bihai_bo"), ArtTier.DAOGONG_MINOR,
                player.position().add(look.scale(1.5)), 0.0F);
        wave.setYRotDeg(player.getYRot());
        ArtVfxProfiles.burst(level, id("bihai_bo"), player.position().add(look.scale(3.0)), 3.2F, 20);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 0.8F, 1.1F);
        return true;
    }

    static boolean castXingchenYu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).startStarFeathers(3, 160);
        ArtVfxProfiles.spawn(level, player, id("xingchen_yu"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 1.0, 0.0), 0.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.7F, 1.6F);
        return true;
    }

    static boolean castZhenhunLing(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 14.0);
        if (target == null) {
            return false;
        }
        float dmg = 6.5F + 0.50F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtDamageHelper.dealMagicDamage(player, target, dmg, false);
        applyWeakAtk(target, 80, 0.80F);
        ArtVfxProfiles.spawn(level, player, id("zhenhun_ling"), ArtTier.DAOGONG_MINOR,
                target.position().add(0.0, target.getBbHeight() * 0.5, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("zhenhun_ling"), target.position().add(0.0, 1.0, 0.0), 2.0F, 14);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.7F, 1.5F);
        return true;
    }

    static boolean castQingpingJianqi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float dmg = 6.5F + 0.60F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity e = ArtVfxProfiles.spawn(level, player, id("qingping_jianqi"), ArtTier.DAOGONG_MINOR,
                player.position().add(look.scale(1.6)).add(0.0, 1.0, 0.0), 0.0F);
        e.setYRotDeg(player.getYRot());
        boolean hitAny = false;
        for (LivingEntity t : nearbyEnemies(level, player, player.position().add(look.scale(4.5)), 3.2)) {
            if (ArtDamageHelper.dealMagicDamage(player, t, dmg, false)) {
                hitAny = true;
            }
        }
        if (hitAny) {
            player.heal(1.5F * healBonus(player));
        }
        ArtVfxProfiles.burst(level, id("qingping_jianqi"), player.position().add(look.scale(3.0)).add(0.0, 1.0, 0.0), 2.4F, 14);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.8F, 1.4F);
        return true;
    }

    static boolean castHuangshaZhang(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 14.0);
        ArtVfxProfiles.spawn(level, player, id("huangsha_zhang"), ArtTier.DAOGONG_MINOR, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 20, 80, (sl, owner, elapsed) -> {
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 5.0)) {
                ArtDamageHelper.dealMagicDamage(owner, e, 2.0F, false);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, false, true, true));
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.SAND_FALL, SoundSource.PLAYERS, 0.9F, 0.8F);
        return true;
    }

    static boolean castBingxinJue(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setIceHeartTicks(120);
        player.clearFire();
        ArtVfxProfiles.spawn(level, player, id("bingxin_jue"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 0.8, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("bingxin_jue"), player.position().add(0.0, 1.0, 0.0), 2.0F, 16);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 0.75F, 1.6F);
        return true;
    }

    static boolean castLeiyinGu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        for (ServerPlayer ally : level.players()) {
            if (ally.distanceToSqr(player) <= 36.0 && (ally == player || ally.isAlliedTo(player))) {
                PenglaiArtEntities.getState(ally).setThunderDrumTicks(120);
                ally.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 0, false, true, true));
            }
        }
        ArtVfxProfiles.spawn(level, player, id("leiyin_gu"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 0.2, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("leiyin_gu"), player.position().add(0.0, 0.8, 0.0), 5.5F, 20);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.PLAYERS, 1.0F, 0.9F);
        return true;
    }

    static boolean castLuohuaXuan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, true, true));
        float dmg = 6.5F + 0.55F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("luohua_xuan"), ArtTier.DAOGONG_MINOR, player.position().add(0.0, 0.6, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("luohua_xuan"), player.position().add(0.0, 1.0, 0.0), 4.0F, 22);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 4.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CHERRY_LEAVES_PLACE, SoundSource.PLAYERS, 0.9F, 1.4F);
        return true;
    }

    // =========================================================================
    // 四极 · 武器烙印神通（30 门 = 既有 5 + 新增 25，全走 WEAPON_PHYSICAL）
    // =========================================================================

    static boolean castJiyiZhan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float mult = 3.0F * (float) AccessoryLookup.getWeaponArtDamageMultiplier(player, PenglaiArtRegistry.JIYI_ZHAN);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * mult;
        ArtEffectEntity wave = ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.JIYI_ZHAN, ArtTier.SIJI_WEAPON,
                player.position().add(look.scale(1.2)).add(0.0, 1.0, 0.0), dmg);
        wave.setVelocityVec(look.scale(0.92));
        wave.setYRotDeg(player.getYRot());
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.JIYI_ZHAN, player.position().add(look.scale(2.0)).add(0.0, 1.0, 0.0), 2.5F, 16);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.95F, 1.25F);
        return true;
    }

    static boolean castLuanguAxe(ServerPlayer player) {
        executeLuanguRelease(player, player.getMainHandItem());
        return true;
    }

    static boolean castLiuyunCi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 origin = player.position();
        Vec3 dest = findSafeStep(player, origin, look, 7.0);
        float mult = 2.6F * (float) AccessoryLookup.getWeaponArtDamageMultiplier(player, PenglaiArtRegistry.LIUYUN_CI);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * mult;
        spawnBeam(level, player, PenglaiArtRegistry.LIUYUN_CI, ArtTier.SIJI_WEAPON,
                origin.add(0.0, 0.9, 0.0), dest.add(0.0, 0.9, 0.0));
        Set<UUID> hit = new HashSet<>();
        int steps = Math.max(4, (int) Math.ceil(origin.distanceTo(dest)));
        for (int i = 0; i <= steps; i++) {
            Vec3 p = origin.lerp(dest, (double) i / steps);
            for (LivingEntity e : nearbyEnemies(level, player, p, 1.8)) {
                if (hit.add(e.getUUID())) {
                    ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
                    ArtDamageHelper.applyBleed(player, e, 60);
                    disableShieldIfBlocking(e);
                }
            }
        }
        player.teleportTo(dest.x, dest.y, dest.z);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, false, true, true));
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.LIUYUN_CI, dest.add(0.0, 0.9, 0.0), 2.4F, 16);
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 1.6F);
        return true;
    }

    static boolean castZhenyueBeng(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setGuardParryTicks(20);
        float mult = 2.4F * (float) AccessoryLookup.getWeaponArtDamageMultiplier(player, PenglaiArtRegistry.ZHENYUE_BENG);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * mult;
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.ZHENYUE_BENG, ArtTier.SIJI_WEAPON,
                player.position().add(0.0, 0.12, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.ZHENYUE_BENG, player.position().add(0.0, 0.5, 0.0), 4.5F, 24);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 4.5)) {
            ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
            ArtDamageHelper.applyArmorBreak(e, 120, 0.35);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.75F, 0.75F);
        return true;
    }

    static boolean castQinglianHuifeng(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        state.setLotusBladesTicks(120);
        state.setLotusBladeAttackTimer(16);
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.QINGLIAN_HUIFENG, ArtTier.SIJI_WEAPON,
                player.position().add(0.0, 0.9, 0.0), 0.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.85F, 1.4F);
        return true;
    }

    static boolean castBadaoYishan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 origin = player.position();
        Vec3 dest = findSafeStep(player, origin, look, 5.0);
        float baseAtk = ArtDamageHelper.getPlayerTotalAttack(player);
        spawnBeam(level, player, id("badao_yishan"), ArtTier.SIJI_WEAPON, origin.add(0.0, 1.0, 0.0), dest.add(0.0, 1.0, 0.0));
        player.teleportTo(dest.x, dest.y, dest.z);
        for (LivingEntity e : nearbyEnemies(level, player, dest, 3.2)) {
            float mult = e.getHealth() < e.getMaxHealth() * 0.35F ? 2.7F : 2.1F;
            ArtDamageHelper.dealWeaponArtDamage(player, e, baseAtk * mult);
        }
        ArtVfxProfiles.burst(level, id("badao_yishan"), dest.add(0.0, 1.0, 0.0), 3.0F, 18);
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 1.4F);
        return true;
    }

    static boolean castLiehaiQiangmang(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 origin = player.position();
        Vec3 tip = origin.add(look.scale(8.5));
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 2.75F;
        spawnBeam(level, player, id("liehai_qiangmang"), ArtTier.SIJI_WEAPON, origin.add(0.0, 1.0, 0.0), tip.add(0.0, 1.0, 0.0));
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 5; i++) {
            Vec3 p = origin.add(look.scale(i * 1.8));
            for (LivingEntity e : nearbyEnemies(level, player, p, 1.9)) {
                if (hit.add(e.getUUID())) {
                    ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
                    Vec3 pull = tip.subtract(e.position()).normalize().scale(0.6);
                    e.setDeltaMovement(pull.x, 0.2, pull.z);
                    e.hurtMarked = true;
                }
            }
        }
        ArtVfxProfiles.burst(level, id("liehai_qiangmang"), tip.add(0.0, 1.0, 0.0), 2.8F, 18);
        level.playSound(null, tip.x, tip.y, tip.z, SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 0.9F, 1.2F);
        return true;
    }

    static boolean castHengsaoQianjun(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 2.90F;
        ArtVfxProfiles.spawn(level, player, id("hengsao_qianjun"), ArtTier.SIJI_WEAPON, player.position().add(0.0, 0.8, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("hengsao_qianjun"), player.position().add(0.0, 0.8, 0.0), 4.5F, 24);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 4.5)) {
            Vec3 to = flattenLook(e.position().subtract(player.position()));
            if (to.dot(look) > -0.707) {
                ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
                pushFrom(e, player.position(), 1.15, 0.30);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.7F);
        return true;
    }

    static boolean castLiuguangHuanjian(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float perHit = ArtDamageHelper.getPlayerTotalAttack(player) * 0.85F;
        Vec3 look = flattenLook(player.getLookAngle());
        ArtVfxProfiles.spawn(level, player, id("liuguang_huanjian"), ArtTier.SIJI_WEAPON, player.position().add(look.scale(2.5)).add(0.0, 1.0, 0.0), 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 4, 16, (sl, owner, elapsed) -> {
            Vec3 center = owner.position().add(flattenLook(owner.getLookAngle()).scale(2.8));
            boolean hit = false;
            for (LivingEntity e : nearbyEnemies(sl, owner, center, 2.8)) {
                if (ArtDamageHelper.dealWeaponArtDamage(owner, e, perHit)) {
                    hit = true;
                }
            }
            if (hit) {
                owner.heal(1.0F * healBonus(owner));
            }
            ArtVfxProfiles.burst(sl, id("liuguang_huanjian"), center.add(0.0, 1.0, 0.0), 2.2F, 10);
            sl.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6F, 1.7F);
            return true;
        });
        return true;
    }

    static boolean castPoyunJianyu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 18.0);
        float waveDmg = ArtDamageHelper.getPlayerTotalAttack(player) * 0.80F;
        ArtVfxProfiles.spawn(level, player, id("poyun_jianyu"), ArtTier.SIJI_WEAPON, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 4, 8, 28, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("poyun_jianyu"), pos.add(0.0, 1.0, 0.0), 4.0F, 18);
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 4.0)) {
                ArtDamageHelper.dealWeaponArtDamage(owner, e, waveDmg);
            }
            sl.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ARROW_HIT, SoundSource.PLAYERS, 0.8F, 1.2F);
            return true;
        });
        return true;
    }

    static boolean castGuangriChuanyun(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 24.0);
        Vec3 end = target != null ? target.position().add(0.0, target.getBbHeight() * 0.5, 0.0) : raycastPoint(player, 24.0);
        spawnBeam(level, player, id("guangri_chuanyun"), ArtTier.SIJI_WEAPON, player.getEyePosition(), end);
        if (target != null) {
            float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 3.80F * pierceCompensation(target, 0.40F);
            ArtDamageHelper.dealWeaponArtDamage(player, target, dmg);
            ArtVfxProfiles.burst(level, id("guangri_chuanyun"), end, 2.5F, 24);
        }
        level.playSound(null, end.x, end.y, end.z, SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.4F);
        return true;
    }

    static boolean castShuanglingShanwu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 baseLook = flattenLook(player.getLookAngle());
        float perPlume = ArtDamageHelper.getPlayerTotalAttack(player) * 0.48F * waterWindEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("shuangling_shanwu"), ArtTier.SIJI_WEAPON,
                player.position().add(baseLook.scale(2.5)).add(0.0, 1.0, 0.0), 0.0F);
        for (int i = -2; i <= 2; i++) {
            Vec3 dir = baseLook.yRot(i * 15.0F * Mth.DEG_TO_RAD);
            Vec3 p = player.position().add(dir.scale(3.5));
            for (LivingEntity e : nearbyEnemies(level, player, p, 2.2)) {
                ArtDamageHelper.dealWeaponArtDamage(player, e, perPlume);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, true, true));
            }
        }
        ArtVfxProfiles.burst(level, id("shuangling_shanwu"), player.position().add(baseLook.scale(3.0)).add(0.0, 1.0, 0.0), 3.4F, 20);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8F, 1.5F);
        return true;
    }

    static boolean castXuanjiaFanzhen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).startXuanjiaCounter(24);
        ArtVfxProfiles.spawn(level, player, id("xuanjia_fanzhen"), ArtTier.SIJI_WEAPON, player.position().add(0.0, 0.8, 0.0), 0.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.9F, 0.85F);
        return true;
    }

    static boolean castHongzhongZhenpo(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 2.60F;
        ArtVfxProfiles.spawn(level, player, id("hongzhong_zhenpo"), ArtTier.SIJI_WEAPON, player.position().add(0.0, 0.2, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("hongzhong_zhenpo"), player.position().add(0.0, 0.8, 0.0), 5.5F, 24);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 5.5)) {
            ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1, false, true, true));
            applyWeakAtk(e, 100, 0.70F);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0F, 0.75F);
        return true;
    }

    static boolean castQingmuPanlong(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position().add(flattenLook(player.getLookAngle()).scale(2.6));
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 2.30F;
        PenglaiArtEntities.getState(player).grantShield(6, 120);
        ArtVfxProfiles.spawn(level, player, id("qingmu_panlong"), ArtTier.SIJI_WEAPON, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("qingmu_panlong"), pos, 3.5F, 20);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 3.5)) {
            ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
            ArtDamageHelper.applyStun(e, 36, 18, 160);
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 0.9F, 0.7F);
        return true;
    }

    static boolean castShiziDuankong(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 right = new Vec3(-look.z, 0.0, look.x);
        Vec3 center = player.position().add(look.scale(4.5));
        float single = ArtDamageHelper.getPlayerTotalAttack(player) * 1.90F;
        float bonus = ArtDamageHelper.getPlayerTotalAttack(player) * 1.40F;
        ArtVfxProfiles.spawn(level, player, id("shizi_duankong"), ArtTier.SIJI_WEAPON, center.add(0.0, 1.0, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("shizi_duankong"), center.add(0.0, 1.0, 0.0), 3.6F, 22);
        for (LivingEntity e : nearbyEnemies(level, player, center, 4.2)) {
            boolean nearCenter = e.distanceToSqr(center) <= 4.0;
            boolean alongLine = Math.abs(e.position().subtract(center).dot(right)) <= 1.2
                    || Math.abs(e.position().subtract(center).dot(look)) <= 1.2;
            if (nearCenter) {
                ArtDamageHelper.dealWeaponArtDamage(player, e, single + bonus);
            } else if (alongLine) {
                ArtDamageHelper.dealWeaponArtDamage(player, e, single);
            }
        }
        level.playSound(null, center.x, center.y, center.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0F, 1.1F);
        return true;
    }

    static boolean castBenleiTujin(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 dest = findSafeStep(player, origin, flattenLook(player.getLookAngle()), 8.0);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 2.00F;
        spawnBeam(level, player, id("benlei_tujin"), ArtTier.SIJI_WEAPON, origin.add(0.0, 0.9, 0.0), dest.add(0.0, 0.9, 0.0));
        Set<UUID> hit = new HashSet<>();
        for (int i = 0; i <= 6; i++) {
            Vec3 p = origin.lerp(dest, i / 6.0);
            for (LivingEntity e : nearbyEnemies(level, player, p, 1.8)) {
                if (hit.add(e.getUUID())) {
                    ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
                    ArtDamageHelper.applyStun(e, 20, 10, 140);
                }
            }
        }
        player.teleportTo(dest.x, dest.y, dest.z);
        player.resetAttackStrengthTicker();
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.7F, 1.4F);
        return true;
    }

    static boolean castChiyanLiezhan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position().add(flattenLook(player.getLookAngle()).scale(2.8));
        float dmg = (ArtDamageHelper.getPlayerTotalAttack(player) * 2.70F + 6.0F) * fireEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("chiyan_liezhan"), ArtTier.SIJI_WEAPON, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("chiyan_liezhan"), pos.add(0.0, 0.5, 0.0), 3.4F, 22);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 3.4)) {
            ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
            e.igniteForSeconds(5.0F);
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.95F, 0.8F);
        return true;
    }

    static boolean castHanbingPoyue(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position().add(flattenLook(player.getLookAngle()).scale(2.6));
        float base = ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("hanbing_poyue"), ArtTier.SIJI_WEAPON, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("hanbing_poyue"), pos.add(0.0, 0.6, 0.0), 3.6F, 24);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 3.6)) {
            boolean chilled = e.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) || e.isInPowderSnow;
            ArtDamageHelper.dealWeaponArtDamage(player, e, base * (chilled ? 4.0F : 3.2F));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, true, true));
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.95F, 0.65F);
        return true;
    }

    static boolean castXuanfengLianzhan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setWhirlwindTicks(30);
        float perTick = ArtDamageHelper.getPlayerTotalAttack(player) * 0.70F;
        ArtVfxProfiles.spawn(level, player, id("xuanfeng_lianzhan"), ArtTier.SIJI_WEAPON, player.position().add(0.0, 0.8, 0.0), 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 6, 30, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("xuanfeng_lianzhan"), owner.position().add(0.0, 0.8, 0.0), 3.4F, 14);
            for (LivingEntity e : nearbyEnemies(sl, owner, owner.position(), 3.4)) {
                ArtDamageHelper.dealWeaponArtDamage(owner, e, perTick);
            }
            sl.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7F, 1.3F);
            return true;
        });
        return true;
    }

    static boolean castPojiaZhongji(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position().add(flattenLook(player.getLookAngle()).scale(2.2));
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 2.40F;
        ArtVfxProfiles.spawn(level, player, id("pojia_zhongji"), ArtTier.SIJI_WEAPON, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("pojia_zhongji"), pos.add(0.0, 0.8, 0.0), 2.8F, 18);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 2.8)) {
            disableShieldIfBlocking(e);
            ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
            ArtDamageHelper.applyArmorBreak(e, 160, 0.45);
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8F, 0.8F);
        return true;
    }

    static boolean castFeixingDuoyue(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 dest = findSafeStep(player, origin, flattenLook(player.getLookAngle()), 5.0);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 1.65F;
        long expire = level.getGameTime() + 40L;
        spawnBeam(level, player, id("feixing_duoyue"), ArtTier.SIJI_WEAPON, origin.add(0.0, 0.9, 0.0), dest.add(0.0, 0.9, 0.0));
        player.teleportTo(dest.x, dest.y, dest.z);
        for (LivingEntity e : nearbyEnemies(level, player, dest, 2.8)) {
            e.getPersistentData().putLong(ArtCombatEvents.TAG_FEIXING_MARK_UNTIL, expire);
            e.getPersistentData().putUUID(ArtCombatEvents.TAG_FEIXING_OWNER, player.getUUID());
            ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
        }
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.85F, 1.5F);
        return true;
    }

    static boolean castZhenlongPozhen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 dest = findSafeStep(player, origin, flattenLook(player.getLookAngle()), 9.0);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 4.10F;
        PenglaiArtEntities.getState(player).setGuardParryTicks(16);
        spawnBeam(level, player, id("zhenlong_pozhen"), ArtTier.SIJI_WEAPON, origin.add(0.0, 1.0, 0.0), dest.add(0.0, 1.0, 0.0));
        Set<UUID> hit = new HashSet<>();
        for (int i = 0; i <= 7; i++) {
            Vec3 p = origin.lerp(dest, i / 7.0);
            for (LivingEntity e : nearbyEnemies(level, player, p, 2.2)) {
                if (hit.add(e.getUUID())) {
                    ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
                    pushAlong(e, flattenLook(player.getLookAngle()), 0.75, 0.3);
                }
            }
        }
        player.teleportTo(dest.x, dest.y, dest.z);
        ArtVfxProfiles.burst(level, id("zhenlong_pozhen"), dest.add(0.0, 1.0, 0.0), 3.6F, 26);
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.75F, 1.35F);
        return true;
    }

    static boolean castBianDuanhun(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position().add(flattenLook(player.getLookAngle()).scale(2.8));
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 2.90F;
        ArtVfxProfiles.spawn(level, player, id("bian_duanhun"), ArtTier.SIJI_WEAPON, pos.add(0.0, 0.9, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("bian_duanhun"), pos.add(0.0, 0.9, 0.0), 3.0F, 20);
        boolean hit = false;
        for (LivingEntity e : nearbyEnemies(level, player, pos, 3.0)) {
            if (ArtDamageHelper.dealWeaponArtDamage(player, e, dmg)) {
                hit = true;
                e.getPersistentData().putLong(ArtCombatEvents.TAG_HEAL_CUT_UNTIL, level.getGameTime() + 120L);
            }
        }
        if (hit) {
            player.heal(4.0F * healBonus(player));
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 0.7F, 1.4F);
        return true;
    }

    static boolean castJinlunXuanzhan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 outPos = player.position().add(look.scale(10.0));
        float legDmg = ArtDamageHelper.getPlayerTotalAttack(player) * 1.35F;
        ArtVfxProfiles.spawn(level, player, id("jinlun_xuanzhan"), ArtTier.SIJI_WEAPON, player.position().add(look.scale(2.0)).add(0.0, 1.0, 0.0), 0.0F);
        Set<UUID> hitOut = new HashSet<>();
        for (int i = 1; i <= 5; i++) {
            Vec3 p = player.position().add(look.scale(i * 2.0));
            for (LivingEntity e : nearbyEnemies(level, player, p, 2.0)) {
                if (hitOut.add(e.getUUID())) {
                    ArtDamageHelper.dealWeaponArtDamage(player, e, legDmg);
                }
            }
        }
        ArtCombatEvents.scheduleOnce(player, 14, (sl, owner, elapsed) -> {
            Set<UUID> hitBack = new HashSet<>();
            for (int i = 0; i <= 5; i++) {
                Vec3 p = outPos.lerp(owner.position(), i / 5.0);
                for (LivingEntity e : nearbyEnemies(sl, owner, p, 2.0)) {
                    if (hitBack.add(e.getUUID())) {
                        ArtDamageHelper.dealWeaponArtDamage(owner, e, legDmg);
                    }
                }
            }
            ArtVfxProfiles.burst(sl, id("jinlun_xuanzhan"), owner.position().add(0.0, 1.0, 0.0), 2.4F, 14);
            return false;
        });
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.85F, 1.3F);
        return true;
    }

    static boolean castTianwaiFeixian(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 dest = targetPointOrLook(player, 14.0);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * 4.30F;
        spawnBeam(level, player, id("tianwai_feixian"), ArtTier.SIJI_WEAPON, dest.add(0.0, 10.0, 0.0), dest);
        player.teleportTo(dest.x, dest.y, dest.z);
        player.fallDistance = 0.0F;
        ArtVfxProfiles.burst(level, id("tianwai_feixian"), dest.add(0.0, 0.5, 0.0), 4.0F, 28);
        for (LivingEntity e : nearbyEnemies(level, player, dest, 4.0)) {
            ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
        }
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.9F);
        return true;
    }

    static boolean castKuangfengJuexi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 8.0);
        if (target == null) {
            target = findClosestEnemy(player, 6.0);
        }
        if (target == null) {
            return false;
        }
        UUID targetId = target.getUUID();
        float perHit = ArtDamageHelper.getPlayerTotalAttack(player) * 0.65F;
        PenglaiArtEntities.getState(player).setPhasingTicks(22);
        ArtCombatEvents.scheduleTask(player, 0, 3, 18, (sl, owner, elapsed) -> {
            if (sl.getEntity(targetId) instanceof LivingEntity t && t.isAlive()) {
                ArtDamageHelper.dealWeaponArtDamage(owner, t, perHit);
                ArtVfxProfiles.burst(sl, id("kuangfeng_juexi"), t.position().add(0.0, 1.0, 0.0), 1.6F, 10);
                sl.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6F, 1.7F);
                return true;
            }
            return false;
        });
        return true;
    }

    static boolean castBawangXiezhen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 8, 1, false, false, false));
        ArtCombatEvents.scheduleOnce(player, 8, (sl, owner, elapsed) -> {
            Vec3 pos = owner.position().add(flattenLook(owner.getLookAngle()).scale(2.8));
            float dmg = ArtDamageHelper.getPlayerTotalAttack(owner) * 4.50F;
            ArtVfxProfiles.spawn(sl, owner, id("bawang_xiezhen"), ArtTier.SIJI_WEAPON, pos, 0.0F);
            ArtVfxProfiles.burst(sl, id("bawang_xiezhen"), pos.add(0.0, 0.5, 0.0), 3.6F, 26);
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 3.6)) {
                disableShieldIfBlocking(e);
                ArtDamageHelper.dealWeaponArtDamage(owner, e, dmg);
                e.getPersistentData().putLong(ArtCombatEvents.TAG_PHYS_VULN_UNTIL, sl.getGameTime() + 100L);
            }
            sl.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.6F);
            return false;
        });
        return true;
    }

    static boolean castXingluoSanlian(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 baseLook = flattenLook(player.getLookAngle());
        float perBolt = ArtDamageHelper.getPlayerTotalAttack(player) * 0.80F;
        for (int i = -1; i <= 1; i++) {
            Vec3 dir = baseLook.yRot(i * 12.0F * Mth.DEG_TO_RAD);
            Vec3 end = player.position().add(dir.scale(10.0)).add(0.0, 1.0, 0.0);
            spawnBeam(level, player, id("xingluo_sanlian"), ArtTier.SIJI_WEAPON, player.getEyePosition(), end);
            for (LivingEntity e : nearbyEnemies(level, player, player.position().add(dir.scale(4.0)), 2.2)) {
                ArtDamageHelper.dealWeaponArtDamage(player, e, perBolt);
                pushAlong(e, dir, 0.35, 0.12);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.9F, 1.4F);
        return true;
    }

    static boolean castWanrenGuizong(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 targetPos = targetPointOrLook(player, 18.0);
        float perBlade = ArtDamageHelper.getPlayerTotalAttack(player) * 0.575F;
        ArtVfxProfiles.spawn(level, player, id("wanren_guizong"), ArtTier.SIJI_WEAPON, targetPos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 2, 3, 26, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("wanren_guizong"), targetPos.add(0.0, 1.0, 0.0), 3.6F, 12);
            for (LivingEntity e : nearbyEnemies(sl, owner, targetPos, 3.8)) {
                ArtDamageHelper.dealWeaponArtDamage(owner, e, perBlade);
            }
            sl.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.65F, 1.5F);
            return true;
        });
        return true;
    }

    // =========================================================================
    // 化龙 · 高阶秘术（30 门 = 既有 6 + 新增 24）
    // =========================================================================

    static boolean castDouzhanShengfa(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setDouzhanTicks(200);
        Vec3 pos = player.position().add(flattenLook(player.getLookAngle()).scale(6.0));
        float dmg = 18.0F + 1.80F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.DOUZHAN_SHENGFA, ArtTier.HUALONG_HIGH, pos, dmg);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.DOUZHAN_SHENGFA, pos.add(0.0, 0.5, 0.0), 4.0F, 26);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.9F, 0.9F);
        return true;
    }

    static boolean castLiangyiSwordArray(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = raycastPoint(player, 18.0);
        float dmg = 4.0F + 0.45F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.LIANGYI_SWORD_ARRAY, ArtTier.HUALONG_HIGH, pos, dmg);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.LIANGYI_SWORD_ARRAY, pos, 6.0F, 26);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.9F, 0.85F);
        return true;
    }

    static boolean castQiutianFinger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 20.0);
        Vec3 pos = target != null ? target.position() : raycastPoint(player, 20.0);
        float dmg = 22.0F + 2.10F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.QIUTIAN_FINGER, ArtTier.HUALONG_HIGH, pos, dmg);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.QIUTIAN_FINGER, pos.add(0.0, 1.0, 0.0), 3.8F, 28);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 0.7F, 1.3F);
        return true;
    }

    static boolean castWanxianLaichao(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.WANXIAN_LAICHAO, ArtTier.HUALONG_HIGH,
                player.position().add(0.0, 0.12, 0.0), 0.0F);
        PenglaiArtEntities.getState(player).setWanxianBuffTicks(40);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.WANXIAN_LAICHAO, player.position().add(0.0, 0.5, 0.0), 9.0F, 34);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.9F, 1.1F);
        return true;
    }

    static boolean castXuanbingFengchuan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float dmg = (10.0F + 0.90F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        for (int i = 1; i <= 5; i++) {
            Vec3 pos = player.position().add(look.scale(i * 3.1));
            ArtVfxProfiles.spawnOverride(level, player, PenglaiArtRegistry.XUANBING_FENGCHUAN, ArtTier.HUALONG_HIGH,
                    pos, 2.3F, 2.8F, 30 + i * 4, dmg);
        }
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.XUANBING_FENGCHUAN, player.position().add(look.scale(6.0)), 4.5F, 24);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 0.85F, 1.4F);
        return true;
    }

    static boolean castLihuoFenkong(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float dmg = (16.0F + 1.35F * ArtDamageHelper.getPlayerTotalAttack(player)) * fireEquipMult(player);
        ArtEffectEntity bird = ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.LIHUO_FENKONG, ArtTier.HUALONG_HIGH,
                player.position().add(look.scale(1.5)).add(0.0, 1.2, 0.0), dmg);
        bird.setVelocityVec(look.scale(0.8));
        bird.setYRotDeg(player.getYRot());
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.LIHUO_FENKONG, player.position().add(look.scale(3.0)).add(0.0, 1.2, 0.0), 4.0F, 24);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.9F, 1.2F);
        return true;
    }

    static boolean castHualongJiubianYin(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        PenglaiArtEntities.getState(player).grantShield(14, 160);
        float dmg = 15.0F + 1.10F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("hualong_jiubian_yin"), ArtTier.HUALONG_HIGH, player.position().add(0.0, 0.6, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("hualong_jiubian_yin"), player.position().add(0.0, 1.0, 0.0), 7.0F, 34);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 7.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            pushFrom(e, player.position(), 1.05, 0.35);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.9F, 1.05F);
        return true;
    }

    static boolean castWuleiZhengfa(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 center = targetPointOrLook(player, 20.0);
        float perBolt = 6.5F + 0.45F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("wulei_zhengfa"), ArtTier.HUALONG_HIGH, center, 0.0F);
        ArtCombatEvents.scheduleTask(player, 4, 8, 44, (sl, owner, elapsed) -> {
            double ang = sl.random.nextDouble() * Mth.TWO_PI;
            double r = sl.random.nextDouble() * 3.5;
            Vec3 p = center.add(Math.cos(ang) * r, 0.0, Math.sin(ang) * r);
            ArtVfxProfiles.burst(sl, id("wulei_zhengfa"), p.add(0.0, 1.0, 0.0), 3.6F, 20);
            for (LivingEntity e : nearbyEnemies(sl, owner, p, 4.2)) {
                ArtDamageHelper.dealMagicDamage(owner, e, perBolt, true);
            }
            sl.playSound(null, p.x, p.y, p.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.7F, 1.15F);
            return true;
        });
        return true;
    }

    static boolean castQinglianJianyuZhen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 20.0);
        float perWave = 4.5F + 0.35F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("qinglian_jianyu_zhen"), ArtTier.HUALONG_HIGH, pos, 0.0F);
        scheduleZoneTicks(player, id("qinglian_jianyu_zhen"), pos, 6.0, 10, 70, perWave, true, false);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.25F);
        return true;
    }

    static boolean castXuanwuZhenhaiJie(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();
        ArtVfxProfiles.spawn(level, player, id("xuanwu_zhenhai_jie"), ArtTier.HUALONG_HIGH, pos.add(0.0, 0.2, 0.0), 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 20, 160, (sl, owner, elapsed) -> {
            for (ServerPlayer ally : sl.players()) {
                if (ally.distanceToSqr(pos) <= 49.0 && (ally == owner || ally.isAlliedTo(owner))) {
                    PenglaiArtEntities.getState(ally).setXuanwuSanctuaryTicks(26);
                    ally.heal(1.5F * healBonus(owner));
                }
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.85F, 0.85F);
        return true;
    }

    static boolean castKuangfengLongjuan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position().add(flattenLook(player.getLookAngle()).scale(2.0));
        Vec3 dir = flattenLook(player.getLookAngle());
        float perTick = (32.0F + 1.4F * ArtDamageHelper.getPlayerTotalAttack(player)) / 8.0F;
        ArtEffectEntity fx = ArtVfxProfiles.spawn(level, player, id("kuangfeng_longjuan"), ArtTier.HUALONG_HIGH, origin, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 10, 80, (sl, owner, elapsed) -> {
            double progress = elapsed / 80.0;
            Vec3 p = origin.add(dir.scale(progress * 12.0));
            if (fx.isAlive()) {
                fx.setPos(p.x, p.y, p.z);
            }
            ArtVfxProfiles.burst(sl, id("kuangfeng_longjuan"), p.add(0.0, 1.0, 0.0), 4.0F, 14);
            for (LivingEntity e : nearbyEnemies(sl, owner, p, 4.8)) {
                ArtDamageHelper.dealMagicDamage(owner, e, perTick, false);
                Vec3 pull = p.subtract(e.position()).normalize().scale(0.45);
                e.setDeltaMovement(pull.x, 0.15, pull.z);
                e.hurtMarked = true;
            }
            return true;
        });
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, 0.85F, 0.75F);
        return true;
    }

    static boolean castChiyanLiuxing(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 20.0);
        float impact = (18.0F + 1.25F * ArtDamageHelper.getPlayerTotalAttack(player)) * fireEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("chiyan_liuxing"), ArtTier.HUALONG_HIGH, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("chiyan_liuxing"), pos.add(0.0, 0.6, 0.0), 5.0F, 34);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 5.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, impact, false);
            e.igniteForSeconds(4.0F);
        }
        ArtCombatEvents.scheduleTask(player, 20, 20, 80, (sl, owner, elapsed) -> {
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 5.0)) {
                ArtDamageHelper.dealMagicDamage(owner, e, 3.5F, false);
                e.igniteForSeconds(2.0F);
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 0.65F);
        return true;
    }

    static boolean castSenluoWanxiang(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 18.0);
        float perTick = (28.0F + 1.2F * ArtDamageHelper.getPlayerTotalAttack(player)) / 4.0F;
        ArtVfxProfiles.spawn(level, player, id("senluo_wanxiang"), ArtTier.HUALONG_HIGH, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("senluo_wanxiang"), pos, 6.5F, 28);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 6.5)) {
            ArtDamageHelper.applyStun(e, 50, 24, 180);
        }
        scheduleZoneTicks(player, id("senluo_wanxiang"), pos, 6.5, 20, 80, perTick, false, false);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.VINE_PLACE, SoundSource.PLAYERS, 1.0F, 0.6F);
        return true;
    }

    static boolean castQingshangPozhenQu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        float perWave = 6.5F + 0.45F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("qingshang_pozhen_qu"), ArtTier.HUALONG_HIGH, origin.add(0.0, 0.4, 0.0), 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 10, 30, (sl, owner, elapsed) -> {
            double r = 4.0 + (elapsed / 10.0) * 2.5;
            ArtVfxProfiles.burst(sl, id("qingshang_pozhen_qu"), origin.add(0.0, 0.8, 0.0), (float) r, 22);
            for (LivingEntity e : nearbyEnemies(sl, owner, origin, r)) {
                ArtDamageHelper.dealMagicDamage(owner, e, perWave, false);
                ArtDamageHelper.applyArmorBreak(e, 120, 0.30);
            }
            sl.playSound(null, origin.x, origin.y, origin.z, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.PLAYERS, 0.9F, 1.1F + elapsed * 0.015F);
            return true;
        });
        return true;
    }

    static boolean castJingxiangHuanying(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 dest = findSafeStep(player, origin, flattenLook(player.getLookAngle()), 6.0);
        ArtVfxProfiles.spawn(level, player, id("jingxiang_huanying"), ArtTier.HUALONG_HIGH, origin.add(0.0, 0.9, 0.0), 0.0F);
        player.teleportTo(dest.x, dest.y, dest.z);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(origin, origin).inflate(10.0))) {
            if (!ArtDamageHelper.isBossLike(mob)) {
                mob.setTarget(null);
                mob.getNavigation().moveTo(origin.x, origin.y, origin.z, 1.2);
            }
        }
        float burst = 16.0F + ArtDamageHelper.getPlayerTotalAttack(player);
        ArtCombatEvents.scheduleOnce(player, 80, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("jingxiang_huanying"), origin.add(0.0, 0.9, 0.0), 4.5F, 28);
            for (LivingEntity e : nearbyEnemies(sl, owner, origin, 4.5)) {
                ArtDamageHelper.dealMagicDamage(owner, e, burst, false);
            }
            sl.playSound(null, origin.x, origin.y, origin.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.9F, 1.2F);
            return false;
        });
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.85F, 1.3F);
        return true;
    }

    static boolean castBubuShenglian(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setLotusStrideTicks(120);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, false, true, true));
        spawnStepLotus(player);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.3F);
        return true;
    }

    static boolean castFumoJinzhong(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        if (state.goldenBellTicks() > 0 && state.goldenBellReflect()) {
            state.clearGoldenBell();
            pulseBellShockwave(player, 22.0F);
            return true;
        }
        state.grantShield(22, 160);
        state.setGoldenBell(160, 22, true);
        ArtVfxProfiles.spawn(level, player, id("fumo_jinzhong"), ArtTier.HUALONG_HIGH, player.position().add(0.0, 0.9, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("fumo_jinzhong"), player.position().add(0.0, 1.0, 0.0), 3.0F, 24);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0F, 0.8F);
        return true;
    }

    static boolean castZidianKuanglan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity current = raycastLiving(player, 18.0);
        if (current == null) {
            current = findClosestEnemy(player, 12.0);
        }
        if (current == null) {
            return false;
        }
        float dmg = 11.0F + 0.85F * ArtDamageHelper.getPlayerTotalAttack(player);
        Set<UUID> hit = new HashSet<>();
        Vec3 prevPos = player.getEyePosition();
        for (int bounce = 0; bounce < 6 && current != null; bounce++) {
            hit.add(current.getUUID());
            Vec3 curPos = current.position().add(0.0, current.getBbHeight() * 0.5, 0.0);
            spawnBeam(level, player, id("zidian_kuanglan"), ArtTier.HUALONG_HIGH, prevPos, curPos);
            ArtDamageHelper.dealMagicDamage(player, current, dmg, true);
            ArtVfxProfiles.burst(level, id("zidian_kuanglan"), curPos, 1.8F, 12);
            prevPos = curPos;
            LivingEntity next = null;
            double bestSq = 64.0;
            for (LivingEntity cand : nearbyEnemies(level, player, curPos, 8.0)) {
                if (!hit.contains(cand.getUUID())) {
                    double d = cand.distanceToSqr(curPos);
                    if (d < bestSq) {
                        bestSq = d;
                        next = cand;
                    }
                }
            }
            current = next;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.75F, 1.35F);
        return true;
    }

    static boolean castXuangangJianlun(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 16.0);
        float perTick = (24.0F + 1.5F * ArtDamageHelper.getPlayerTotalAttack(player)) / 6.0F;
        ArtVfxProfiles.spawn(level, player, id("xuangang_jianlun"), ArtTier.HUALONG_HIGH, pos.add(0.0, 0.6, 0.0), 0.0F);
        scheduleZoneTicks(player, id("xuangang_jianlun"), pos, 4.2, 10, 60, perTick, false, false);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GRINDSTONE_USE, SoundSource.PLAYERS, 0.9F, 1.4F);
        return true;
    }

    static boolean castTaiyinYuehuaJie(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();
        ArtVfxProfiles.spawn(level, player, id("taiyin_yuehua_jie"), ArtTier.HUALONG_HIGH, pos.add(0.0, 0.2, 0.0), 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 20, 140, (sl, owner, elapsed) -> {
            for (ServerPlayer ally : sl.players()) {
                if (ally.distanceToSqr(pos) <= 64.0 && (ally == owner || ally.isAlliedTo(owner))) {
                    ally.heal(2.2F * healBonus(owner));
                    cleanseCount(ally, 4);
                }
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 0.95F);
        return true;
    }

    static boolean castHuangquanMingwu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 18.0);
        float perTick = (25.0F + 1.2F * ArtDamageHelper.getPlayerTotalAttack(player)) / 5.0F;
        ArtVfxProfiles.spawn(level, player, id("huangquan_mingwu"), ArtTier.HUALONG_HIGH, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 20, 100, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("huangquan_mingwu"), pos.add(0.0, 1.0, 0.0), 7.0F, 16);
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 7.0)) {
                ArtDamageHelper.dealMagicDamage(owner, e, perTick, false);
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0, false, true, true));
                applyWeakAtk(e, 30, 0.80F);
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
        return true;
    }

    static boolean castTiangangZhenyueYin(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 18.0);
        float dmg = 17.0F + 1.20F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("tiangang_zhenyue_yin"), ArtTier.HUALONG_HIGH, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("tiangang_zhenyue_yin"), pos.add(0.0, 0.5, 0.0), 5.0F, 28);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 5.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            ArtDamageHelper.applyGroundLock(e, 100);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2, false, true, true));
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.5F);
        return true;
    }

    static boolean castZhoutianXinghui(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 22.0);
        Vec3 pos = target != null ? target.position() : raycastPoint(player, 22.0);
        ArtVfxProfiles.spawn(level, player, id("zhoutian_xinghui"), ArtTier.HUALONG_HIGH, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("zhoutian_xinghui"), pos.add(0.0, 1.0, 0.0), 3.2F, 24);
        if (target != null) {
            float dmg = 15.0F + 1.15F * ArtDamageHelper.getPlayerTotalAttack(player);
            ArtDamageHelper.dealMagicDamage(player, target, dmg, true);
        }
        shortenShortestOtherCooldown(player, id("zhoutian_xinghui"), 40);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.85F, 1.6F);
        return true;
    }

    static boolean castBihaiChaosheng(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 18.0);
        float dmg = (16.0F + 1.25F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("bihai_chaosheng"), ArtTier.HUALONG_HIGH, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("bihai_chaosheng"), pos.add(0.0, 0.8, 0.0), 6.5F, 28);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 7.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            e.getPersistentData().putLong(ArtCombatEvents.TAG_SOAKED_UNTIL, level.getGameTime() + 120L);
            Vec3 pull = pos.subtract(e.position()).normalize().scale(0.8);
            e.setDeltaMovement(pull.x, 0.25, pull.z);
            e.hurtMarked = true;
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1.0F, 0.8F);
        return true;
    }

    static boolean castJinwuHuayi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 dest = findSafeStep(player, origin, look, 14.0).add(0.0, 1.5, 0.0);
        float dmg = (15.0F + 1.10F * ArtDamageHelper.getPlayerTotalAttack(player)) * fireEquipMult(player);
        spawnBeam(level, player, id("jinwu_huayi"), ArtTier.HUALONG_HIGH, origin.add(0.0, 1.0, 0.0), dest);
        Set<UUID> hit = new HashSet<>();
        for (int i = 0; i <= 7; i++) {
            Vec3 p = origin.lerp(dest, i / 7.0);
            for (LivingEntity e : nearbyEnemies(level, player, p, 3.0)) {
                if (hit.add(e.getUUID())) {
                    ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
                    e.igniteForSeconds(4.0F);
                }
            }
        }
        player.teleportTo(dest.x, dest.y, dest.z);
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 160, 0, false, true, true));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, false, true, true));
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.0F, 1.3F);
        return true;
    }

    static boolean castBingpoYinlei(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 18.0);
        float dmg = (16.0F + 1.20F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("bingpo_yinlei"), ArtTier.HUALONG_HIGH, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("bingpo_yinlei"), pos.add(0.0, 0.8, 0.0), 4.5F, 26);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 4.5)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, true);
            applyWeakAtk(e, 80, 0.65F);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, false, true, true));
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.85F, 1.5F);
        return true;
    }

    static boolean castWanmuHuichunZhen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();
        player.heal(player.getMaxHealth() * 0.25F * healBonus(player));
        player.removeEffect(MobEffects.POISON);
        player.getPersistentData().remove(ArtDamageHelper.TAG_BLEED_UNTIL);
        ArtVfxProfiles.spawn(level, player, id("wanmu_huichun_zhen"), ArtTier.HUALONG_HIGH, pos.add(0.0, 0.2, 0.0), 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 20, 120, (sl, owner, elapsed) -> {
            for (ServerPlayer ally : sl.players()) {
                if (ally.distanceToSqr(pos) <= 42.25 && (ally == owner || ally.isAlliedTo(owner))) {
                    PenglaiArtEntities.getState(ally).setWanmuHealBoostTicks(26);
                }
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.9F, 1.25F);
        return true;
    }

    static boolean castPofuchenzhouJue(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float cost = player.getHealth() * 0.15F;
        if (player.getHealth() > cost + 2.0F) {
            player.setHealth(player.getHealth() - cost);
        }
        int shield = Math.max(8, Math.round(player.getMaxHealth() * 0.25F));
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        state.grantShield(shield, 160);
        state.setBloodLastStandTicks(160);
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 160, 1, false, true, true));
        ArtVfxProfiles.spawn(level, player, id("pofuchenzhou_jue"), ArtTier.HUALONG_HIGH, player.position().add(0.0, 0.9, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("pofuchenzhou_jue"), player.position().add(0.0, 1.0, 0.0), 3.6F, 24);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.85F, 1.15F);
        return true;
    }

    static boolean castQianyuHushenGang(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setThousandPlume(160, 3);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 0, false, true, true));
        ArtVfxProfiles.spawn(level, player, id("qianyu_hushen_gang"), ArtTier.HUALONG_HIGH, player.position().add(0.0, 0.9, 0.0), 0.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.9F, 1.4F);
        return true;
    }

    static boolean castJiugongSuolingZhen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 18.0);
        float perTick = 4.5F + 0.30F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("jiugong_suoling_zhen"), ArtTier.HUALONG_HIGH, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 20, 100, (sl, owner, elapsed) -> {
            long until = sl.getGameTime() + 30L;
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 6.0)) {
                ArtDamageHelper.dealMagicDamage(owner, e, perTick, false);
                e.getPersistentData().putLong(ArtCombatEvents.TAG_ANTI_TP_UNTIL, until);
                e.getPersistentData().putLong(ArtCombatEvents.TAG_ARRAY_VULN_UNTIL, until);
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.9F, 0.7F);
        return true;
    }

    // =========================================================================
    // 仙台 · 全服唯一仙术池（30 门 = 12 法则 + 18 天象）
    // =========================================================================

    static boolean castDingxianShu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity main = raycastLiving(player, 24.0);
        if (main == null) {
            return false;
        }
        float burst = 20.0F + 1.20F * ArtDamageHelper.getPlayerTotalAttack(player);
        List<LivingEntity> targets = nearbyEnemies(level, player, main.position(), 5.0);
        if (!targets.contains(main)) {
            ArtDamageHelper.applyConceptualFreeze(player, main, 100, 64, burst);
        }
        for (LivingEntity e : targets) {
            ArtDamageHelper.applyConceptualFreeze(player, e, 100, 64, burst);
        }
        ArtEffectEntity seal = ArtVfxProfiles.spawnOverride(level, player, PenglaiArtRegistry.DINGXIAN_SHU, ArtTier.XIANTAI_IMMORTAL,
                main.position().add(0.0, main.getBbHeight() + 0.6, 0.0), 2.8F, 4.5F,
                ArtDamageHelper.isBossLike(main) ? 64 : 100, 0.0F);
        seal.setTargetEntityUuid(main.getUUID());
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.DINGXIAN_SHU, main.position().add(0.0, 1.0, 0.0), 4.0F, 28);
        level.playSound(null, main.getX(), main.getY(), main.getZ(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0F, 0.6F);
        return true;
    }

    static boolean castSushiGuiyuan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        float peak = state.getPeakHealthLast5Seconds(player.getHealth());
        float minFloor = Math.min(player.getMaxHealth(), player.getHealth() + player.getMaxHealth() * 0.35F);
        player.setHealth(Math.max(player.getHealth(), Math.max(peak, minFloor)));
        player.clearFire();
        cleanseCount(player, 8);
        CultivationData data = PenglaiAttachments.get(player);
        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            if (!PenglaiArtRegistry.SUSHI_GUIYUAN.equals(data.equippedArt(i)) && data.slotCooldownTicks(i) > 0) {
                data.setSlotCooldown(i, data.slotCooldownTicks(i) / 2, data.slotMaxCooldownTicks(i));
            }
        }
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.SUSHI_GUIYUAN, ArtTier.XIANTAI_IMMORTAL,
                player.position().add(0.0, 0.4, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.SUSHI_GUIYUAN, player.position().add(0.0, 1.0, 0.0), 4.0F, 28);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, 0.85F, 1.5F);
        return true;
    }

    static boolean castDuanyinZhanguo(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 32.0);
        if (target == null) {
            return false;
        }
        float base = 28.0F + 1.60F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity line = ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.DUANYIN_ZHANGUO, ArtTier.XIANTAI_IMMORTAL,
                player.getEyePosition().add(0.0, -0.3, 0.0), base);
        line.setTargetPos(target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
        line.setTargetEntityUuid(target.getUUID());
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.DUANYIN_ZHANGUO, target.position().add(0.0, 1.0, 0.0), 2.8F, 22);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 0.75F, 1.8F);
        return true;
    }

    static boolean castSuodiChengcun(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 dest = findSafeStep(player, origin, player.getLookAngle().normalize(), 24.0);
        float dmg = 22.0F + 1.40F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity rift = ArtVfxProfiles.spawnOverride(level, player, PenglaiArtRegistry.SUODI_CHENGCUN, ArtTier.XIANTAI_IMMORTAL,
                origin.add(0.0, 1.0, 0.0), 2.6F, (float) origin.distanceTo(dest), 26, dmg);
        rift.setTargetPos(dest.add(0.0, 1.0, 0.0));
        player.teleportTo(dest.x, dest.y, dest.z);
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        state.setPhasingTicks(40);
        state.setCritWindowTicks(100);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 2, false, true, true));
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.SUODI_CHENGCUN, dest.add(0.0, 1.0, 0.0), 3.4F, 24);
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.25F);
        return true;
    }

    // 新增 8 门法则概念仙术
    static boolean castFengtianSuoling(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 20.0);
        if (target == null) {
            return false;
        }
        float dmg = 24.0F + 1.30F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtDamageHelper.dealConceptualDamage(player, target, dmg);
        target.getPersistentData().putLong(ArtCombatEvents.TAG_SILENCE_UNTIL, level.getGameTime() + 120L);
        ArtVfxProfiles.spawn(level, player, id("fengtian_suoling"), ArtTier.XIANTAI_IMMORTAL, target.position().add(0.0, 1.0, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("fengtian_suoling"), target.position().add(0.0, 1.0, 0.0), 4.0F, 30);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.0F, 0.55F);
        return true;
    }

    static boolean castYihuaJiemu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setKarmaGraftTicks(70);
        ArtVfxProfiles.spawn(level, player, id("yihua_jiemu"), ArtTier.XIANTAI_IMMORTAL, player.position().add(0.0, 0.9, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("yihua_jiemu"), player.position().add(0.0, 1.0, 0.0), 3.4F, 24);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.85F, 1.4F);
        return true;
    }

    static boolean castTijieHuashen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setTijieAvatarTicks(240);
        ArtVfxProfiles.spawn(level, player, id("tijie_huashen"), ArtTier.XIANTAI_IMMORTAL, player.position().add(0.0, 0.9, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("tijie_huashen"), player.position().add(0.0, 1.0, 0.0), 3.4F, 24);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.6F, 1.5F);
        return true;
    }

    static boolean castZhanxianFeidao(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 28.0);
        if (target == null) {
            return false;
        }
        float dmg = 32.0F + 1.75F * ArtDamageHelper.getPlayerTotalAttack(player);
        if (target.getHealth() < target.getMaxHealth() * 0.20F && !ArtDamageHelper.isXiantaiTwoSaint(target)) {
            dmg += 25.0F;
        }
        spawnBeam(level, player, id("zhanxian_feidao"), ArtTier.XIANTAI_IMMORTAL,
                player.getEyePosition(), target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
        ArtDamageHelper.dealConceptualDamage(player, target, dmg);
        ArtVfxProfiles.burst(level, id("zhanxian_feidao"), target.position().add(0.0, 1.0, 0.0), 3.8F, 32);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.9F, 1.8F);
        return true;
    }

    static boolean castTaixuMingjing(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        state.setTaixuMirrorTicks(100);
        state.grantShield(20, 100);
        ArtVfxProfiles.spawn(level, player, id("taixu_mingjing"), ArtTier.XIANTAI_IMMORTAL, player.position().add(0.0, 1.0, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("taixu_mingjing"), player.position().add(0.0, 1.0, 0.0), 3.5F, 26);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.7F);
        return true;
    }

    static boolean castHuadaoGuixu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setVoidFormTicks(60);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 2, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, false, true));
        ArtVfxProfiles.spawn(level, player, id("huadao_guixu"), ArtTier.XIANTAI_IMMORTAL, player.position().add(0.0, 1.0, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("huadao_guixu"), player.position().add(0.0, 1.0, 0.0), 4.0F, 28);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.6F, 1.6F);
        return true;
    }

    static boolean castYanchuFasui(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();
        float dmg = 22.0F + 1.25F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("yanchu_fasui"), ArtTier.XIANTAI_IMMORTAL, pos.add(0.0, 0.4, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("yanchu_fasui"), pos.add(0.0, 1.0, 0.0), 9.0F, 40);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 9.0)) {
            ArtDamageHelper.dealConceptualDamage(player, e, dmg);
            ArtDamageHelper.applyArmorBreak(e, 140, 0.35);
            applyWeakAtk(e, 140, 0.65F);
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0F, 0.5F);
        return true;
    }

    static boolean castGuangyinChizhi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 18.0);
        PenglaiArtEntities.getState(player).setChronosHasteTicks(120);
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 1, false, true, true));
        ArtVfxProfiles.spawn(level, player, id("guangyin_chizhi"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 10, 120, (sl, owner, elapsed) -> {
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 10.0)) {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3, false, true, true));
                applyWeakAtk(e, 20, 0.65F);
            }
            AABB box = new AABB(pos.x - 10.0, pos.y - 6.0, pos.z - 10.0, pos.x + 10.0, pos.y + 8.0, pos.z + 10.0);
            for (Projectile p : sl.getEntitiesOfClass(Projectile.class, box, pr -> pr.getOwner() != owner)) {
                p.setDeltaMovement(p.getDeltaMovement().scale(0.65));
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.9F, 0.5F);
        return true;
    }

    // 既有 4 门天象仙术
    static boolean castJiuxiaoThunder(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = raycastPoint(player, 24.0);
        float dmg = 12.0F + 0.75F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.JIUXIAO_THUNDER, ArtTier.XIANTAI_IMMORTAL, pos, dmg);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.JIUXIAO_THUNDER, pos.add(0.0, 2.0, 0.0), 10.0F, 36);
        level.playSound(null, pos.x, pos.y + 8.0, pos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.9F, 0.65F);
        return true;
    }

    static boolean castCanghaiFutian(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float dmg = 26.0F + 1.80F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity wave = ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.CANGHAI_FUTIAN, ArtTier.XIANTAI_IMMORTAL,
                player.position().add(look.scale(2.0)), dmg);
        wave.setVelocityVec(look.scale(0.68));
        wave.setYRotDeg(player.getYRot());
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.CANGHAI_FUTIAN, player.position().add(look.scale(4.0)), 6.0F, 34);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.PLAYERS, 1.0F, 0.6F);
        return true;
    }

    static boolean castXingheQingxie(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = raycastPoint(player, 24.0);
        float dmg = 10.0F + 0.65F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.XINGHE_QINGXIE, ArtTier.XIANTAI_IMMORTAL, pos, dmg);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.XINGHE_QINGXIE, pos.add(0.0, 2.0, 0.0), 9.0F, 36);
        level.playSound(null, pos.x, pos.y + 6.0, pos.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.45F);
        return true;
    }

    static boolean castQinglianJingshi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float dmg = 8.0F + 0.45F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, PenglaiArtRegistry.QINGLIAN_JINGSHI, ArtTier.XIANTAI_IMMORTAL,
                player.position().add(0.0, 0.12, 0.0), dmg);
        ArtVfxProfiles.burst(level, PenglaiArtRegistry.QINGLIAN_JINGSHI, player.position().add(0.0, 0.8, 0.0), 7.0F, 32);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.15F);
        return true;
    }

    // 新增 14 门天象仙术
    static boolean castFengleiWanli(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 24.0);
        float perTick = 9.5F + 0.55F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("fenglei_wanli"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 10, 100, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("fenglei_wanli"), pos.add(0.0, 1.5, 0.0), 9.0F, 22);
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 10.0)) {
                ArtDamageHelper.dealMagicDamage(owner, e, perTick, true);
                Vec3 pull = pos.subtract(e.position()).normalize().scale(0.35);
                e.setDeltaMovement(pull.x, 0.12, pull.z);
                e.hurtMarked = true;
            }
            if (elapsed % 20 == 0) {
                sl.playSound(null, pos.x, pos.y + 4.0, pos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.8F, 0.9F);
            }
            return true;
        });
        return true;
    }

    static boolean castChidiQianli(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 24.0);
        float burst = (24.0F + 1.40F * ArtDamageHelper.getPlayerTotalAttack(player)) * fireEquipMult(player);
        float dot = 9.0F + 0.35F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("chidi_qianli"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("chidi_qianli"), pos.add(0.0, 0.8, 0.0), 11.0F, 44);
        for (LivingEntity e : nearbyEnemies(level, player, pos, 11.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, burst, false);
            e.igniteForSeconds(6.0F);
        }
        scheduleZoneTicks(player, id("chidi_qianli"), pos, 11.0, 20, 120, dot, false, true);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 0.55F);
        return true;
    }

    static boolean castJiyuanBingfeng(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 22.0);
        float dmg = (25.0F + 1.55F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("jiyuan_bingfeng"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtVfxProfiles.burst(level, id("jiyuan_bingfeng"), pos.add(0.0, 1.0, 0.0), 10.0F, 44);
        long vulnUntil = level.getGameTime() + 100L;
        for (LivingEntity e : nearbyEnemies(level, player, pos, 10.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, true);
            ArtDamageHelper.applyStun(e, 60, 36, 200);
            e.getPersistentData().putLong(ArtCombatEvents.TAG_SHATTER_VULN_UNTIL, vulnUntil);
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.55F);
        return true;
    }

    static boolean castYunxingZhuishi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 26.0);
        float dmg = 38.0F + 2.20F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("yunxing_zhuishi"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtCombatEvents.scheduleOnce(player, 16, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("yunxing_zhuishi"), pos.add(0.0, 1.0, 0.0), 8.5F, 52);
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 8.0)) {
                ArtDamageHelper.dealMagicDamage(owner, e, dmg, true);
                pushFrom(e, pos, 1.1, 0.45);
                e.igniteForSeconds(5.0F);
            }
            sl.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.2F, 0.45F);
            return false;
        });
        return true;
    }

    static boolean castJianhaiXuantian(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity locked = raycastLiving(player, 26.0);
        Vec3 fallbackPos = targetPointOrLook(player, 22.0);
        UUID targetId = locked != null ? locked.getUUID() : null;
        float perSword = 6.5F + 0.38F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("jianhai_xuantian"), ArtTier.XIANTAI_IMMORTAL,
                player.position().add(0.0, 3.0, 0.0), 0.0F);
        ArtCombatEvents.scheduleTask(player, 4, 3, 52, (sl, owner, elapsed) -> {
            Vec3 hitPos = fallbackPos;
            LivingEntity t = targetId != null && sl.getEntity(targetId) instanceof LivingEntity le && le.isAlive() ? le : null;
            if (t != null) {
                hitPos = t.position().add(0.0, t.getBbHeight() * 0.5, 0.0);
                ArtDamageHelper.dealMagicDamage(owner, t, perSword, true);
            } else {
                for (LivingEntity e : nearbyEnemies(sl, owner, hitPos, 4.0)) {
                    ArtDamageHelper.dealMagicDamage(owner, e, perSword, true);
                }
            }
            ArtVfxProfiles.burst(sl, id("jianhai_xuantian"), hitPos, 2.2F, 10);
            if (elapsed % 6 == 0) {
                sl.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 0.65F, 1.6F);
            }
            return true;
        });
        return true;
    }

    static boolean castShanheZhenmoyin(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 24.0);
        float dmg = 32.0F + 1.95F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("shanhe_zhenmoyin"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtCombatEvents.scheduleOnce(player, 12, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("shanhe_zhenmoyin"), pos.add(0.0, 0.8, 0.0), 7.5F, 44);
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 7.5)) {
                ArtDamageHelper.dealMagicDamage(owner, e, dmg, true);
                ArtDamageHelper.applyGroundLock(e, 120);
                ArtDamageHelper.applyStun(e, 36, 20, 220);
            }
            sl.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.2F, 0.45F);
            return false;
        });
        return true;
    }

    static boolean castZiweiXingluo(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 26.0);
        Vec3 fallback = targetPointOrLook(player, 24.0);
        UUID targetId = target != null ? target.getUUID() : null;
        float perTick = 11.5F + 0.65F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("ziwei_xingluo"), ArtTier.XIANTAI_IMMORTAL,
                target != null ? target.position() : fallback, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 10, 60, (sl, owner, elapsed) -> {
            Vec3 p = fallback;
            if (targetId != null && sl.getEntity(targetId) instanceof LivingEntity t && t.isAlive()) {
                p = t.position();
            }
            ArtVfxProfiles.burst(sl, id("ziwei_xingluo"), p.add(0.0, 1.0, 0.0), 3.8F, 22);
            for (LivingEntity e : nearbyEnemies(sl, owner, p, 3.8)) {
                ArtDamageHelper.dealMagicDamage(owner, e, perTick, true);
            }
            sl.playSound(null, p.x, p.y, p.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.5F);
            return true;
        });
        return true;
    }

    static boolean castTaiguQingtengjie(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 20.0);
        float perTick = 10.0F + 0.50F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("taigu_qingtengjie"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 20, 120, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("taigu_qingtengjie"), pos.add(0.0, 0.8, 0.0), 9.0F, 24);
            boolean hit = false;
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 9.5)) {
                if (ArtDamageHelper.dealMagicDamage(owner, e, perTick, false)) {
                    hit = true;
                }
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 26, 2, false, true, true));
            }
            if (hit) {
                owner.heal(2.5F * healBonus(owner));
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.VINE_PLACE, SoundSource.PLAYERS, 1.0F, 0.55F);
        return true;
    }

    static boolean castJinwuHengkong(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 end = origin.add(look.scale(22.0));
        float dmg = (28.0F + 1.75F * ArtDamageHelper.getPlayerTotalAttack(player)) * fireEquipMult(player);
        PenglaiArtEntities.getState(player).grantShield(18, 160);
        ArtVfxProfiles.spawn(level, player, id("jinwu_hengkong"), ArtTier.XIANTAI_IMMORTAL, origin.add(look.scale(2.0)).add(0.0, 1.2, 0.0), 0.0F);
        spawnBeam(level, player, id("jinwu_hengkong"), ArtTier.XIANTAI_IMMORTAL, origin.add(0.0, 1.2, 0.0), end.add(0.0, 1.2, 0.0));
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 11; i++) {
            Vec3 p = origin.add(look.scale(i * 2.0));
            for (LivingEntity e : nearbyEnemies(level, player, p, 4.0)) {
                if (hit.add(e.getUUID())) {
                    ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
                    e.igniteForSeconds(5.0F);
                }
            }
        }
        ArtCombatEvents.scheduleTask(player, 20, 20, 100, (sl, owner, elapsed) -> {
            for (int i = 2; i <= 10; i += 2) {
                Vec3 p = origin.add(look.scale(i * 2.0));
                for (LivingEntity e : nearbyEnemies(sl, owner, p, 3.2)) {
                    ArtDamageHelper.dealMagicDamage(owner, e, 5.0F, false);
                }
            }
            return true;
        });
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.9F, 1.2F);
        return true;
    }

    static boolean castXuanmingChaoxi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 20.0);
        float perPulse = (14.0F + 0.85F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("xuanming_chaoxi"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 18, 54, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("xuanming_chaoxi"), pos.add(0.0, 0.8, 0.0), 9.0F, 34);
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 9.0)) {
                ArtDamageHelper.dealMagicDamage(owner, e, perPulse, false);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2, false, true, true));
                applyWeakAtk(e, 60, 0.55F);
            }
            sl.playSound(null, pos.x, pos.y, pos.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1.0F, 0.65F);
            return true;
        });
        return true;
    }

    static boolean castBahuangLongyin(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        cleanseCount(player, 4);
        PenglaiArtEntities.getState(player).setDragonBodyTicks(160);
        float dmg = 27.0F + 1.70F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("bahuang_longyin"), ArtTier.XIANTAI_IMMORTAL, player.position().add(0.0, 1.0, 0.0), 0.0F);
        ArtVfxProfiles.burst(level, id("bahuang_longyin"), player.position().add(0.0, 1.0, 0.0), 10.0F, 48);
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 10.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, true);
            pushFrom(e, player.position(), 1.25, 0.40);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.2F, 0.7F);
        return true;
    }

    static boolean castKunlunYuxue(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 22.0);
        float perTick = (9.0F + 0.50F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterWindEquipMult(player);
        ArtVfxProfiles.spawn(level, player, id("kunlun_yuxue"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 20, 120, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("kunlun_yuxue"), pos.add(0.0, 2.0, 0.0), 11.0F, 26);
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 11.0)) {
                ArtDamageHelper.dealMagicDamage(owner, e, perTick, false);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, false, true, true));
            }
            for (ServerPlayer ally : sl.players()) {
                if (ally.distanceToSqr(pos) <= 121.0 && (ally == owner || ally.isAlliedTo(owner))) {
                    ally.clearFire();
                    PenglaiArtEntities.getState(ally).setXuanwuSanctuaryTicks(26);
                }
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.SNOW_BREAK, SoundSource.PLAYERS, 1.0F, 0.65F);
        return true;
    }

    static boolean castQiankunXingdou(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();
        ArtVfxProfiles.spawn(level, player, id("qiankun_xingdou"), ArtTier.XIANTAI_IMMORTAL, pos.add(0.0, 0.2, 0.0), 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 20, 160, (sl, owner, elapsed) -> {
            for (ServerPlayer ally : sl.players()) {
                if (ally.distanceToSqr(pos) <= 121.0 && (ally == owner || ally.isAlliedTo(owner))) {
                    PenglaiArtEntities.getState(ally).setQiankunArrayTicks(26);
                }
            }
            List<LivingEntity> foes = nearbyEnemies(sl, owner, pos, 11.0);
            if (!foes.isEmpty()) {
                LivingEntity target = foes.get(sl.random.nextInt(foes.size()));
                ArtDamageHelper.dealMagicDamage(owner, target, 12.0F, true);
                ArtVfxProfiles.burst(sl, id("qiankun_xingdou"), target.position().add(0.0, 1.0, 0.0), 2.8F, 16);
            }
            return true;
        });
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
        return true;
    }

    static boolean castHongmengJianyu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = targetPointOrLook(player, 24.0);
        float perWave = 8.5F + 0.50F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtVfxProfiles.spawn(level, player, id("hongmeng_jianyu"), ArtTier.XIANTAI_IMMORTAL, pos, 0.0F);
        ArtCombatEvents.scheduleTask(player, 0, 7, 86, (sl, owner, elapsed) -> {
            ArtVfxProfiles.burst(sl, id("hongmeng_jianyu"), pos.add(0.0, 1.5, 0.0), 10.0F, 26);
            for (LivingEntity e : nearbyEnemies(sl, owner, pos, 10.0)) {
                dealPierceMagic(owner, e, perWave, 0.35F);
            }
            sl.playSound(null, pos.x, pos.y, pos.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.75F, 1.35F);
            return true;
        });
        return true;
    }

    // ---- 特殊秘术：虚神术 ----

    static boolean castXushenShu(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        if (data.stageIndex() < ArtTier.SPECIAL_SECRET.minStageIndex()) {
            notify(player, "notice.penglai.xushen.need_xiantai2");
            return false;
        }
        boolean hasBoundSaint = !ArtCultivationBridge.getBoundSaintId(player).isEmpty();
        if (hasBoundSaint && TribulationManager.isInTribulation(player.getUUID())) {
            return TribulationManager.trySacrificeBoundSaint(player);
        }
        if (player.isShiftKeyDown() && hasBoundSaint) {
            return sacrificeBoundSaint(player);
        }
        LivingEntity target = raycastLiving(player, 24.0);
        if (target == null || !canSubjugateSaint(target)) {
            notify(player, "notice.penglai.xushen.no_target");
            return false;
        }
        ArtDamageHelper.applyStun(target, 45, 45, 0);
        ArtEffectEntity chain = ArtVfxProfiles.spawn(player.serverLevel(), player, PenglaiArtRegistry.XUSHEN_SHU, ArtTier.SPECIAL_SECRET,
                player.position().add(0.0, 1.2, 0.0), 0.0F);
        chain.setTargetEntityUuid(target.getUUID());
        chain.setTargetPos(target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.9F, 0.7F);
        return true;
    }

    // ---- 工具与模板方法 ----

    private static ResourceLocation id(String path) {
        return Penglai.id(path);
    }

    static void notify(ServerPlayer player, String key) {
        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO, Component.translatable(key));
    }

    private static float healBonus(ServerPlayer player) {
        return (float) AccessoryLookup.getHealingBonusMultiplier(player);
    }

    private static float fireEquipMult(ServerPlayer player) {
        return player.getMainHandItem().is(PenglaiEquipmentItems.HUANGYAN_SPIRIT_SWORD.get()) ? 1.15F : 1.0F;
    }

    private static float waterWindEquipMult(ServerPlayer player) {
        return player.getMainHandItem().is(PenglaiEquipmentItems.QIANHE_FEATHER_FAN.get()) ? 1.15F : 1.0F;
    }

    private static void spawnBeam(ServerLevel level, ServerPlayer owner, ResourceLocation artId,
                                  ArtTier tier, Vec3 start, Vec3 end) {
        ArtEffectEntity fx = ArtVfxProfiles.spawnOverride(level, owner, artId, tier, start,
                1.0F, (float) start.distanceTo(end), 14, 0.0F);
        fx.setTargetPos(end);
    }

    private static void scheduleZoneTicks(ServerPlayer owner, ResourceLocation artId, Vec3 center,
                                          double radius, int interval, int duration,
                                          float dmgPerTick, boolean halfArmor, boolean ignite) {
        ArtCombatEvents.scheduleTask(owner, 0, interval, duration, (sl, player, elapsed) -> {
            ArtVfxProfiles.burst(sl, artId, center.add(0.0, 0.8, 0.0), (float) radius, 14);
            for (LivingEntity e : nearbyEnemies(sl, player, center, radius)) {
                ArtDamageHelper.dealMagicDamage(player, e, dmgPerTick, halfArmor);
                if (ignite) {
                    e.igniteForSeconds(2.0F);
                }
            }
            return true;
        });
    }

    private static void dealPierceMagic(ServerPlayer caster, LivingEntity target, float dmg, float ignoreRatio) {
        ArtDamageHelper.dealMagicDamage(caster, target, dmg * pierceCompensation(target, ignoreRatio), false);
    }

    private static float pierceCompensation(LivingEntity target, float ignoreRatio) {
        double armor = target.getArmorValue();
        if (armor <= 0.0) {
            return 1.0F;
        }
        double fullRed = Math.min(0.8, armor / 25.0);
        double penRed = Math.min(0.8, (armor * (1.0 - ignoreRatio)) / 25.0);
        return (float) Math.min(2.2, (1.0 - penRed) / Math.max(0.2, 1.0 - fullRed));
    }

    private static void applyWeakAtk(LivingEntity target, int durationTicks, float mult) {
        CompoundTag data = target.getPersistentData();
        data.putLong(ArtCombatEvents.TAG_WEAK_ATK_UNTIL, Math.max(data.getLong(ArtCombatEvents.TAG_WEAK_ATK_UNTIL), target.level().getGameTime() + durationTicks));
        data.putFloat(ArtCombatEvents.TAG_WEAK_ATK_MULT, mult);
    }

    private static void disableShieldIfBlocking(LivingEntity target) {
        if (target instanceof Player other && other.isBlocking()) {
            other.disableShield();
        }
    }

    private static void cleanseCount(ServerPlayer player, int maxCount) {
        int removed = 0;
        var candidates = List.of(
                MobEffects.POISON, MobEffects.WITHER, MobEffects.MOVEMENT_SLOWDOWN,
                MobEffects.WEAKNESS, MobEffects.BLINDNESS, MobEffects.CONFUSION,
                MobEffects.DIG_SLOWDOWN, MobEffects.HUNGER
        );
        for (var effect : candidates) {
            if (player.removeEffect(effect)) {
                removed++;
                if (removed >= maxCount) {
                    return;
                }
            }
        }
    }

    private static void shortenShortestOtherCooldown(ServerPlayer player, ResourceLocation excludeId, int ticks) {
        CultivationData data = PenglaiAttachments.get(player);
        int bestSlot = -1;
        int bestCd = Integer.MAX_VALUE;
        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            int cd = data.slotCooldownTicks(i);
            if (cd > 0 && !excludeId.equals(data.equippedArt(i)) && cd < bestCd) {
                bestCd = cd;
                bestSlot = i;
            }
        }
        if (bestSlot >= 0) {
            data.setSlotCooldown(bestSlot, Math.max(0, bestCd - ticks), data.slotMaxCooldownTicks(bestSlot));
        }
    }

    private static void pushFrom(LivingEntity target, Vec3 origin, double strength, double liftY) {
        Vec3 delta = target.position().subtract(origin);
        Vec3 dir = delta.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : delta.normalize();
        target.setDeltaMovement(dir.x * strength, liftY, dir.z * strength);
        target.hurtMarked = true;
    }

    private static void pushAlong(LivingEntity target, Vec3 dir, double strength, double liftY) {
        Vec3 norm = dir.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : dir.normalize();
        target.setDeltaMovement(norm.x * strength, liftY, norm.z * strength);
        target.hurtMarked = true;
    }

    private static Vec3 flattenLook(Vec3 look) {
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        return flat.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : flat.normalize();
    }

    private static LivingEntity raycastLiving(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 end = eye.add(look.scale(range));
        AABB search = player.getBoundingBox().expandTowards(look.scale(range)).inflate(2.5);
        LivingEntity best = null;
        double bestDist = range + 1.0;
        for (LivingEntity e : player.serverLevel().getEntitiesOfClass(LivingEntity.class, search,
                ent -> ent.isAlive() && !ArtDamageHelper.isFriendlyTarget(player, ent))) {
            AABB box = e.getBoundingBox().inflate(0.8);
            Optional<Vec3> hit = box.clip(eye, end);
            if (hit.isPresent()) {
                double d = hit.get().distanceTo(eye);
                if (d < bestDist) {
                    bestDist = d;
                    best = e;
                }
            }
        }
        return best;
    }

    private static Vec3 raycastPoint(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().normalize().scale(range));
        BlockHitResult hit = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.BLOCK) {
            return Vec3.atBottomCenterOf(hit.getBlockPos().above());
        }
        return end;
    }

    private static Vec3 targetPointOrLook(ServerPlayer player, double range) {
        LivingEntity target = raycastLiving(player, range);
        return target != null ? target.position() : raycastPoint(player, range);
    }

    private static Vec3 findSafeStep(ServerPlayer player, Vec3 origin, Vec3 dir, double maxDist) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(dir.scale(maxDist));
        BlockHitResult hit = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 candidate = hit.getType() == HitResult.Type.BLOCK
                ? hit.getLocation().subtract(dir.scale(0.8))
                : origin.add(dir.scale(maxDist));
        BlockPos bp = BlockPos.containing(candidate);
        for (int dy = 0; dy <= 2; dy++) {
            BlockPos check = bp.above(dy);
            if (player.level().getBlockState(check).getCollisionShape(player.level(), check).isEmpty()
                    && player.level().getBlockState(check.above()).getCollisionShape(player.level(), check.above()).isEmpty()) {
                return Vec3.atBottomCenterOf(check);
            }
        }
        return candidate;
    }

    private static List<LivingEntity> nearbyEnemies(ServerLevel level, ServerPlayer owner, Vec3 center, double radius) {
        AABB box = new AABB(center.x - radius, center.y - 3.5, center.z - radius,
                center.x + radius, center.y + 4.5, center.z + radius);
        double rSq = radius * radius;
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> {
            if (!e.isAlive() || ArtDamageHelper.isFriendlyTarget(owner, e)) {
                return false;
            }
            double dx = e.getX() - center.x;
            double dz = e.getZ() - center.z;
            return dx * dx + dz * dz <= rSq;
        });
    }
}
