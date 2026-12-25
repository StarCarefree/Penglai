package cn.star.penglai.art;

import cn.star.penglai.alchemy.AlchemyBuffData;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.entity.saint.ShenliuBossEntity;
import cn.star.penglai.entity.saint.ZhenlongBossEntity;
import cn.star.penglai.equipment.AccessoryLookup;
import cn.star.penglai.equipment.PenglaiEquipmentItems;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.tribulation.TribulationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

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
        if (!art.execute(player)) {
            return;
        }
        int cd = art.cooldownTicks();
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        double cdMult = AccessoryLookup.getArtCooldownMultiplier(player)
                * (1.0 - AlchemyBuffData.getCooldownReductionRatio(player));
        if (state.wanxianBuffTicks() > 0) {
            cdMult *= 0.75;
        }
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
        int cd = Math.max(20, (int) Math.round(art.cooldownTicks() * cdMult));
        state.setWeaponArtCooldownTicks(cd);
        if (!player.getAbilities().instabuild && weapon.isDamageableItem()) {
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
            sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(),
                    36, 1.2, 1.5, 1.2, 0.08);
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
        ArtEffectEntity e = ArtEffectEntity.spawn(level, player, "luangu_wave", ArtTier.SIJI_WEAPON,
                start, 2.2F, 8.0F, 18, 0xFFE6BE6B, dmg);
        e.setVelocityVec(look.scale(0.85));
        e.setYRotDeg(player.getYRot());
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
            sl.sendParticles(ParticleTypes.WITCH, saint.getX(), saint.getY() + 1.0, saint.getZ(),
                    40, 1.0, 1.4, 1.0, 0.06);
            sl.playSound(null, saint.getX(), saint.getY(), saint.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.2F);
        }
        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.UNLOCK,
                Component.translatable("notice.penglai.xushen.bound", saint.getDisplayName()));
    }

    // ---- 道宫 6 门小法术 ----

    static boolean castYuleiShu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 18.0);
        Vec3 pos = target != null ? target.position() : raycastPoint(player, 18.0);
        float pAtk = ArtDamageHelper.getPlayerTotalAttack(player);
        float dmg = 8.0F + 0.85F * pAtk;
        ArtEffectEntity.spawn(level, player, "yulei_bolt", ArtTier.DAOGONG_MINOR,
                pos, 1.2F, 12.0F, 10, 0xFF8BE8FF, 0.0F);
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
        float pAtk = ArtDamageHelper.getPlayerTotalAttack(player);
        float fireMult = player.getMainHandItem().is(PenglaiEquipmentItems.HUANGYAN_SPIRIT_SWORD.get()) ? 1.15F : 1.0F;
        float dmg = (5.0F + 0.45F * pAtk) * fireMult;
        Vec3 baseLook = player.getLookAngle().normalize();
        Vec3 start = player.getEyePosition().add(baseLook.scale(0.8));
        for (int i = -1; i <= 1; i++) {
            float yawOffset = i * 14.0F * Mth.DEG_TO_RAD;
            Vec3 dir = baseLook.yRot(yawOffset);
            ArtEffectEntity e = ArtEffectEntity.spawn(level, player, "shenhuo_plume", ArtTier.DAOGONG_MINOR,
                    start, 0.9F, 1.2F, 22, 0xFFFF8F52, dmg);
            e.setVelocityVec(dir.scale(0.85));
            e.setYRotDeg(player.getYRot() + i * 14.0F);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7F, 1.2F);
        return true;
    }

    static boolean castLuoshuiFu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.heal(4.0F * (float) AccessoryLookup.getHealingBonusMultiplier(player));
        player.clearFire();
        player.removeEffect(MobEffects.POISON);
        PenglaiArtEntities.getState(player).grantShield(8, 120);
        ArtEffectEntity.spawn(level, player, "luoshui_ring", ArtTier.DAOGONG_MINOR,
                player.position().add(0.0, 0.12, 0.0), 5.0F, 0.5F, 18, 0xFF7FDAD2, 0.0F);
        float waterMult = player.getMainHandItem().is(PenglaiEquipmentItems.QIANHE_FEATHER_FAN.get()) ? 1.15F : 1.0F;
        float dmg = (6.0F + 0.50F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterMult;
        for (LivingEntity e : nearbyEnemies(level, player, player.position(), 5.0)) {
            ArtDamageHelper.dealMagicDamage(player, e, dmg, false);
            Vec3 push = e.position().subtract(player.position()).normalize().scale(0.65);
            e.setDeltaMovement(push.x, 0.25, push.z);
            e.hurtMarked = true;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true, true));
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_SPLASH, SoundSource.PLAYERS, 0.85F, 1.2F);
        return true;
    }

    static boolean castQingfengRen(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float windMult = player.getMainHandItem().is(PenglaiEquipmentItems.QIANHE_FEATHER_FAN.get()) ? 1.15F : 1.0F;
        float dmg = (5.0F + 0.65F * ArtDamageHelper.getPlayerTotalAttack(player)) * windMult;
        Vec3 dir = player.getLookAngle().normalize();
        Vec3 start = player.getEyePosition().add(dir.scale(0.9));
        for (int i = 0; i < 2; i++) {
            float offset = i == 0 ? -0.25F : 0.25F;
            ArtEffectEntity e = ArtEffectEntity.spawn(level, player, "qingfeng_blade", ArtTier.DAOGONG_MINOR,
                    start.add(0.0, offset, 0.0), 1.1F, 1.8F, 18, 0xFFA2E8D8, dmg);
            e.setVelocityVec(dir.scale(1.05));
            e.setYRotDeg(player.getYRot());
            e.setXRotDeg(i == 0 ? 18.0F : -18.0F);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.75F, 1.45F);
        return true;
    }

    static boolean castHuichunLu(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.heal(player.getMaxHealth() * 0.20F * (float) AccessoryLookup.getHealingBonusMultiplier(player));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, true, true));
        ArtEffectEntity.spawn(level, player, "huichun_dew", ArtTier.DAOGONG_MINOR,
                player.position().add(0.0, 2.2, 0.0), 1.0F, 1.2F, 36, 0xFF86E89B, 0.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.35F);
        return true;
    }

    static boolean castXuanshiZhang(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 wallPos = player.position().add(look.scale(2.5));
        ArtEffectEntity wall = ArtEffectEntity.spawn(level, player, "xuanshi_wall", ArtTier.DAOGONG_MINOR,
                wallPos, 1.8F, 2.5F, 90, 0xFF9AC0B8, 0.0F);
        wall.setYRotDeg(player.getYRot());
        wall.setWardHp(45);
        level.playSound(null, wallPos.x, wallPos.y, wallPos.z, SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 0.9F, 0.75F);
        return true;
    }

    // ---- 四极 5 门武器烙印神通 ----

    static boolean castJiyiZhan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float mult = 3.0F * (float) AccessoryLookup.getWeaponArtDamageMultiplier(player, PenglaiArtRegistry.JIYI_ZHAN);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * mult;
        ArtEffectEntity wave = ArtEffectEntity.spawn(level, player, "jiyi_wave", ArtTier.SIJI_WEAPON,
                player.position().add(look.scale(1.2)).add(0.0, 1.0, 0.0), 1.8F, 3.6F, 16, 0xFFEAF7F2, dmg);
        wave.setVelocityVec(look.scale(0.92));
        wave.setYRotDeg(player.getYRot());
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.95F, 1.25F);
        return true;
    }

    static boolean castLuanguAxe(ServerPlayer player) {
        // 正常施放由 castWeaponArt 走 0.6s 霸体蓄力；若从槽位误调则直接释放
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
        ArtEffectEntity trail = ArtEffectEntity.spawn(level, player, "liuyun_trail", ArtTier.SIJI_WEAPON,
                origin.add(0.0, 0.9, 0.0), 1.5F, (float) origin.distanceTo(dest), 14, 0xFFD9F3F0, 0.0F);
        trail.setTargetPos(dest.add(0.0, 0.9, 0.0));
        trail.setYRotDeg(player.getYRot());
        int steps = Math.max(4, (int) Math.ceil(origin.distanceTo(dest)));
        for (int i = 0; i <= steps; i++) {
            Vec3 p = origin.lerp(dest, (double) i / steps);
            for (LivingEntity e : nearbyEnemies(level, player, p, 1.8)) {
                ArtDamageHelper.dealWeaponArtDamage(player, e, dmg);
                ArtDamageHelper.applyBleed(player, e, 60);
                if (e instanceof Player other && other.isBlocking()) {
                    other.disableShield();
                }
            }
        }
        player.teleportTo(dest.x, dest.y, dest.z);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, false, true, true));
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 1.6F);
        return true;
    }

    static boolean castZhenyueBeng(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setGuardParryTicks(20);
        float mult = 2.4F * (float) AccessoryLookup.getWeaponArtDamageMultiplier(player, PenglaiArtRegistry.ZHENYUE_BENG);
        float dmg = ArtDamageHelper.getPlayerTotalAttack(player) * mult;
        ArtEffectEntity.spawn(level, player, "zhenyue_quake", ArtTier.SIJI_WEAPON,
                player.position().add(0.0, 0.12, 0.0), 4.5F, 1.5F, 20, 0xFF9ED4C2, 0.0F);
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
        ArtEffectEntity.spawn(level, player, "qinglian_orbit", ArtTier.SIJI_WEAPON,
                player.position().add(0.0, 0.9, 0.0), 2.2F, 1.8F, 120, 0xFF7CE0BD, 0.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.85F, 1.4F);
        return true;
    }

    // ---- 化龙 6 门高阶术法 ----

    static boolean castDouzhanShengfa(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PenglaiArtEntities.getState(player).setDouzhanTicks(200);
        Vec3 look = flattenLook(player.getLookAngle());
        Vec3 pos = player.position().add(look.scale(6.0));
        float dmg = 18.0F + 1.80F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity.spawn(level, player, "douzhan_seal", ArtTier.HUALONG_HIGH,
                pos, 4.0F, 6.0F, 24, 0xFFF2C85B, dmg);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.9F, 0.9F);
        return true;
    }

    static boolean castLiangyiSwordArray(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = raycastPoint(player, 18.0);
        float dmg = 4.0F + 0.45F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity.spawn(level, player, "liangyi_array", ArtTier.HUALONG_HIGH,
                pos, 6.5F, 5.5F, 82, 0xFFDAEBF5, dmg);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.9F, 0.85F);
        return true;
    }

    static boolean castQiutianFinger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = raycastLiving(player, 20.0);
        Vec3 pos = target != null ? target.position() : raycastPoint(player, 20.0);
        float dmg = 22.0F + 2.10F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity.spawn(level, player, "qiutian_finger", ArtTier.HUALONG_HIGH,
                pos, 3.8F, 12.0F, 28, 0xFF83DEC2, dmg);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 0.7F, 1.3F);
        return true;
    }

    static boolean castWanxianLaichao(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ArtEffectEntity.spawn(level, player, "wanxian_array", ArtTier.HUALONG_HIGH,
                player.position().add(0.0, 0.12, 0.0), 10.0F, 6.0F, 200, 0xFFF7DC8B, 0.0F);
        PenglaiArtEntities.getState(player).setWanxianBuffTicks(40);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.9F, 1.1F);
        return true;
    }

    static boolean castXuanbingFengchuan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float waterMult = player.getMainHandItem().is(PenglaiEquipmentItems.QIANHE_FEATHER_FAN.get()) ? 1.15F : 1.0F;
        float dmg = (10.0F + 0.90F * ArtDamageHelper.getPlayerTotalAttack(player)) * waterMult;
        for (int i = 1; i <= 5; i++) {
            Vec3 pos = player.position().add(look.scale(i * 3.1));
            ArtEffectEntity.spawn(level, player, "xuanbing_lotus", ArtTier.HUALONG_HIGH,
                    pos, 2.3F, 2.8F, 30 + i * 4, 0xFF9BE7FF, dmg);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 0.85F, 1.4F);
        return true;
    }

    static boolean castLihuoFenkong(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float fireMult = player.getMainHandItem().is(PenglaiEquipmentItems.HUANGYAN_SPIRIT_SWORD.get()) ? 1.15F : 1.0F;
        float dmg = (16.0F + 1.35F * ArtDamageHelper.getPlayerTotalAttack(player)) * fireMult;
        ArtEffectEntity bird = ArtEffectEntity.spawn(level, player, "lihuo_phoenix", ArtTier.HUALONG_HIGH,
                player.position().add(look.scale(1.5)).add(0.0, 1.2, 0.0), 3.6F, 7.5F, 24, 0xFFFF7A3B, dmg);
        bird.setVelocityVec(look.scale(0.8));
        bird.setYRotDeg(player.getYRot());
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.9F, 1.2F);
        return true;
    }

    // ---- 仙台 8 门全服唯一仙术 ----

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
        ArtEffectEntity seal = ArtEffectEntity.spawn(level, player, "dingxian_seal", ArtTier.XIANTAI_IMMORTAL,
                main.position().add(0.0, main.getBbHeight() + 0.6, 0.0), 2.8F, 4.5F,
                ArtDamageHelper.isBossLike(main) ? 64 : 100, 0xFFE9F2FF, 0.0F);
        seal.setTargetEntityUuid(main.getUUID());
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
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        player.removeEffect(MobEffects.WEAKNESS);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.removeEffect(MobEffects.BLINDNESS);
        CultivationData data = PenglaiAttachments.get(player);
        for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
            if (!PenglaiArtRegistry.SUSHI_GUIYUAN.equals(data.equippedArt(i)) && data.slotCooldownTicks(i) > 0) {
                data.setSlotCooldown(i, data.slotCooldownTicks(i) / 2, data.slotMaxCooldownTicks(i));
            }
        }
        ArtEffectEntity.spawn(level, player, "sushi_astrolabe", ArtTier.XIANTAI_IMMORTAL,
                player.position().add(0.0, 0.4, 0.0), 3.6F, 4.0F, 40, 0xFFFFE59E, 0.0F);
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
        ArtEffectEntity line = ArtEffectEntity.spawn(level, player, "duanyin_line", ArtTier.XIANTAI_IMMORTAL,
                player.getEyePosition().add(0.0, -0.3, 0.0), 1.0F, 32.0F, 26, 0xFFE6E9F5, base);
        line.setTargetPos(target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
        line.setTargetEntityUuid(target.getUUID());
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 0.75F, 1.8F);
        return true;
    }

    static boolean castSuodiChengcun(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 dest = findSafeStep(player, origin, player.getLookAngle().normalize(), 24.0);
        float dmg = 22.0F + 1.40F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity rift = ArtEffectEntity.spawn(level, player, "suodi_rift", ArtTier.XIANTAI_IMMORTAL,
                origin.add(0.0, 1.0, 0.0), 2.6F, (float) origin.distanceTo(dest), 26, 0xFF8BEAD8, dmg);
        rift.setTargetPos(dest.add(0.0, 1.0, 0.0));
        player.teleportTo(dest.x, dest.y, dest.z);
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        state.setPhasingTicks(40);
        state.setCritWindowTicks(100);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 2, false, true, true));
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.25F);
        return true;
    }

    static boolean castJiuxiaoThunder(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = raycastPoint(player, 24.0);
        float dmg = 12.0F + 0.75F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity.spawn(level, player, "jiuxiao_cloud", ArtTier.XIANTAI_IMMORTAL,
                pos, 12.0F, 18.0F, 110, 0xFFC599FF, dmg);
        level.playSound(null, pos.x, pos.y + 8.0, pos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.9F, 0.65F);
        return true;
    }

    static boolean castCanghaiFutian(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = flattenLook(player.getLookAngle());
        float dmg = 26.0F + 1.80F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity wave = ArtEffectEntity.spawn(level, player, "canghai_wave", ArtTier.XIANTAI_IMMORTAL,
                player.position().add(look.scale(2.0)), 6.0F, 7.0F, 34, 0xFF4CD6C8, dmg);
        wave.setVelocityVec(look.scale(0.68));
        wave.setYRotDeg(player.getYRot());
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.PLAYERS, 1.0F, 0.6F);
        return true;
    }

    static boolean castXingheQingxie(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = raycastPoint(player, 24.0);
        float dmg = 10.0F + 0.65F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity.spawn(level, player, "xinghe_dome", ArtTier.XIANTAI_IMMORTAL,
                pos, 11.0F, 15.0F, 108, 0xFF9EC5FF, dmg);
        level.playSound(null, pos.x, pos.y + 6.0, pos.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.45F);
        return true;
    }

    static boolean castQinglianJingshi(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        float dmg = 8.0F + 0.45F * ArtDamageHelper.getPlayerTotalAttack(player);
        ArtEffectEntity.spawn(level, player, "qinglian_sanctuary", ArtTier.XIANTAI_IMMORTAL,
                player.position().add(0.0, 0.12, 0.0), 7.0F, 5.0F, 160, 0xFF7CE8C5, dmg);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.15F);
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
        ArtEffectEntity chain = ArtEffectEntity.spawn(player.serverLevel(), player, "xushen_chain", ArtTier.SPECIAL_SECRET,
                player.position().add(0.0, 1.2, 0.0), 1.5F, 24.0F, 42, 0xFFD98CEB, 0.0F);
        chain.setTargetEntityUuid(target.getUUID());
        chain.setTargetPos(target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.9F, 0.7F);
        return true;
    }

    // ---- 工具方法 ----

    static void notify(ServerPlayer player, String key) {
        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO, Component.translatable(key));
    }

    private static boolean isSijiGreatsword(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getItemHolder().unwrapKey()
                .map(k -> k.location().getPath().equals("siji_imprint_greatsword"))
                .orElse(false);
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
