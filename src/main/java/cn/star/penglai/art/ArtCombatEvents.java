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
import cn.star.penglai.tribulation.PenglaiWorldStateSavedData;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.UUID;

public final class ArtCombatEvents {
    private ArtCombatEvents() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(ArtCombatEvents::onPlayerTickPost);
        forgeBus.addListener(ArtCombatEvents::onEntityTickPost);
        forgeBus.addListener(ArtCombatEvents::onLivingIncomingDamage);
        forgeBus.addListener(ArtCombatEvents::onLivingHeal);
        forgeBus.addListener(ArtCombatEvents::onRightClickItem);
        forgeBus.addListener(ArtCombatEvents::onRightClickBlock);
        forgeBus.addListener(ArtCombatEvents::onItemTooltip);
    }

    private static void onPlayerTickPost(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        int prevLuangu = state.luanguPendingTicks();
        state.tickTimers();
        state.recordHealthSample(player.level().getGameTime(), player.getHealth());

        // 乱古一斧 0.6s 蓄势到期释放
        if (prevLuangu == 1) {
            ArtExecutionHandler.executeLuanguRelease(player, state.pendingWeaponStack());
            state.setPendingWeaponStack(ItemStack.EMPTY);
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
                player.level().playSound(null, closest.getX(), closest.getY(), closest.getZ(),
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.45F, 1.55F);
            }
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
        }
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ArtPlayerState state = PenglaiArtEntities.getState(player);
        float dmg = event.getAmount();

        if (state.tribulationWardTicks() > 0) {
            dmg *= 0.15F;
        }
        if (state.phasingTicks() > 0) {
            dmg *= 0.40F;
        }
        if (state.guardParryTicks() > 0) {
            dmg *= 0.25F;
        }
        if (state.wanxianBuffTicks() > 0) {
            dmg *= 0.80F;
        }
        if (state.lotusBladesTicks() > 0 && event.getSource().getDirectEntity() != event.getSource().getEntity()) {
            dmg *= 0.70F;
        }
        dmg = state.absorbShieldDamage(dmg);
        event.setAmount(dmg);
    }

    private static void onLivingHeal(LivingHealEvent event) {
        LivingEntity living = event.getEntity();
        if (living.level().isClientSide()) {
            return;
        }
        long noHealUntil = living.getPersistentData().getLong(ArtDamageHelper.TAG_NO_HEAL_UNTIL);
        if (noHealUntil > living.level().getGameTime()) {
            event.setCanceled(true);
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

        // 1. 仙殿北壁剑痕青玉石壁：击败真龙（持久化）或持召圣香/仙一以上可直接参悟《虚神术》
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

        // 2. 传承石碑遗迹：四极境右键参悟四极武器神通玉印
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
        WeaponArtComponent comp = event.getItemStack().get(PenglaiArtDataComponents.WEAPON_ART.get());
        if (comp == null || comp.isEmpty()) {
            return;
        }
        PenglaiArtRegistry.get(comp.artId()).ifPresent(art -> {
            event.getToolTip().add(Component.translatable("tooltip.penglai.weapon_art_prefix")
                    .withStyle(ChatFormatting.GOLD)
                    .append(art.displayName().copy().withStyle(ChatFormatting.AQUA)));
            event.getToolTip().add(Component.translatable(art.descTranslationKey()).withStyle(ChatFormatting.GRAY));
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
        // 按 16 格网格归一化同一座石碑的多格点击
        return BlockPos.asLong(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
    }
}
