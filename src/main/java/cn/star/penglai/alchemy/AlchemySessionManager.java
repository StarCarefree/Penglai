package cn.star.penglai.alchemy;

import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.formation.FormationManager;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AlchemySessionManager {
    private static final int SESSION_DURATION_TICKS = 50;
    private static final double SCAN_FORWARD_OFFSET = 1.8;
    private static final double SCAN_RADIUS = 3.0;
    private static final double MAX_PLAYER_DISTANCE_SQR = 64.0;

    private static final Map<UUID, Session> ACTIVE_SESSIONS = new ConcurrentHashMap<>();

    private static final class Session {
        final UUID playerId;
        final ServerLevel level;
        final Vec3 center;
        final AlchemyRecipe recipe;
        final List<ItemStack> consumedStacks;
        final UUID phantomEntityId;
        int ticksRemaining;

        Session(UUID playerId,
                ServerLevel level,
                Vec3 center,
                AlchemyRecipe recipe,
                List<ItemStack> consumedStacks,
                UUID phantomEntityId) {
            this.playerId = playerId;
            this.level = level;
            this.center = center;
            this.recipe = recipe;
            this.consumedStacks = consumedStacks;
            this.phantomEntityId = phantomEntityId;
            this.ticksRemaining = SESSION_DURATION_TICKS;
        }
    }

    private AlchemySessionManager() {
    }

    public static void tryStartAlchemy(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        if (!data.alchemyCodexLearned()) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.alchemy.no_codex"));
            return;
        }
        if (ACTIVE_SESSIONS.containsKey(player.getUUID())) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable("notice.penglai.alchemy.busy"));
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Vec3 scanCenter = player.getEyePosition().add(player.getLookAngle().scale(SCAN_FORWARD_OFFSET));
        AABB box = new AABB(scanCenter, scanCenter).inflate(SCAN_RADIUS);
        List<ItemEntity> nearbyItems = serverLevel.getEntitiesOfClass(ItemEntity.class, box,
                e -> e.isAlive() && e.position().distanceToSqr(scanCenter) <= SCAN_RADIUS * SCAN_RADIUS);

        AlchemyRecipeRegistry.MatchResult match = AlchemyRecipeRegistry.findBestMatch(nearbyItems);
        if (match == null) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.alchemy.no_match"));
            return;
        }

        // 计算丹炉虚影生成中心（材料重心贴地）
        Vec3 center = computeCenter(nearbyItems, scanCenter);
        List<ItemStack> consumed = consumeExact(nearbyItems, match.consumptionPlan());

        AlchemyCauldronPhantomEntity phantom = PenglaiAlchemyEntities.CAULDRON_PHANTOM.get().create(serverLevel);
        UUID phantomId = null;
        if (phantom != null) {
            phantom.moveTo(center.x, center.y, center.z, 0.0F, 0.0F);
            phantom.setMaxLife(SESSION_DURATION_TICKS);
            serverLevel.addFreshEntity(phantom);
            phantomId = phantom.getUUID();
        }

        serverLevel.playSound(null, center.x, center.y, center.z,
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.85F, 1.25F);
        serverLevel.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 0.8, center.z,
                16, 0.6, 0.4, 0.6, 0.03);

        Session session = new Session(player.getUUID(), serverLevel, center, match.recipe(), consumed, phantomId);
        ACTIVE_SESSIONS.put(player.getUUID(), session);

        CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                Component.translatable("notice.penglai.alchemy.started",
                        match.recipe().createOutput(1).getHoverName(),
                        computeSuccessRate(player, match.recipe().id())));
    }

    public static int computeSuccessRate(ServerPlayer player, String recipeId) {
        CultivationData data = PenglaiAttachments.get(player);
        int base = data.stage().alchemySuccessPercent();
        int formationBonus = FormationManager.getAlchemySuccessBonusPercent(player);
        int pillBonus = AlchemyBuffData.getAlchemyBonusPercent(player);
        int pityBonus = AlchemyBuffData.getPityCount(player, recipeId) * 15;
        return Math.min(99, Math.max(5, base + formationBonus + pillBonus + pityBonus));
    }

    public static void tickAll(net.minecraft.server.MinecraftServer server) {
        if (ACTIVE_SESSIONS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Session>> it = ACTIVE_SESSIONS.entrySet().iterator();
        while (it.hasNext()) {
            Session session = it.next().getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(session.playerId);
            if (player == null || !player.isAlive() || player.level() != session.level
                    || player.position().distanceToSqr(session.center) > MAX_PLAYER_DISTANCE_SQR) {
                refundSession(session);
                cleanupPhantom(session);
                if (player != null) {
                    CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                            Component.translatable("notice.penglai.alchemy.cancelled"));
                }
                it.remove();
                continue;
            }

            session.ticksRemaining--;
            if (session.ticksRemaining <= 0) {
                resolveSession(player, session);
                cleanupPhantom(session);
                it.remove();
            }
        }
    }

    private static void resolveSession(ServerPlayer player, Session session) {
        String recipeId = session.recipe.id();
        int rate = computeSuccessRate(player, recipeId);
        int roll = session.level.random.nextInt(100);
        boolean success = roll < rate;

        if (success) {
            AlchemyBuffData.resetPity(player, recipeId);
            int count = 1;
            if (PenglaiAttachments.get(player).stage().index() >= 14 && session.level.random.nextFloat() < 0.15F) {
                count = 2;
            }
            ItemStack result = session.recipe.createOutput(count);
            giveOrDrop(player, result);
            CultivationService.addExp(player, session.recipe.successExpBonus());

            session.level.playSound(null, session.center.x, session.center.y, session.center.z,
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.9F, 1.35F);
            session.level.sendParticles(ParticleTypes.END_ROD, session.center.x, session.center.y + 1.0, session.center.z,
                    32, 0.7, 0.7, 0.7, 0.08);
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable(count > 1 ? "notice.penglai.alchemy.double_success" : "notice.penglai.alchemy.success",
                            result.getHoverName(), count));
        } else {
            AlchemyBuffData.incrementPity(player, recipeId);
            int ashCount = 1 + session.level.random.nextInt(2);
            giveOrDrop(player, new ItemStack(PenglaiPillItems.ALCHEMY_SPIRIT_ASH.get(), ashCount));

            boolean refundedRare = false;
            float refundChance = AlchemyBuffData.getRarePrimaryRefundChance(player);
            for (ItemStack consumed : session.consumedStacks) {
                if (session.recipe.isRarePrimary(consumed.getItem())) {
                    if (session.level.random.nextFloat() < refundChance) {
                        giveOrDrop(player, consumed.copyWithCount(1));
                        refundedRare = true;
                    }
                    break;
                }
            }

            session.level.playSound(null, session.center.x, session.center.y, session.center.z,
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.9F, 0.9F);
            session.level.sendParticles(ParticleTypes.SMOKE, session.center.x, session.center.y + 0.9, session.center.z,
                    20, 0.5, 0.5, 0.5, 0.03);
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable(refundedRare ? "notice.penglai.alchemy.fail_kept_rare" : "notice.penglai.alchemy.fail",
                            ashCount, AlchemyBuffData.getPityCount(player, recipeId) * 15));
        }
    }

    private static List<ItemStack> consumeExact(List<ItemEntity> entities, Map<Item, Integer> plan) {
        List<ItemStack> consumed = new ArrayList<>();
        Map<Item, Integer> left = new HashMap<>(plan);
        for (ItemEntity entity : entities) {
            if (!entity.isAlive() || entity.getItem().isEmpty()) {
                continue;
            }
            ItemStack stack = entity.getItem();
            int need = left.getOrDefault(stack.getItem(), 0);
            if (need <= 0) {
                continue;
            }
            int take = Math.min(need, stack.getCount());
            consumed.add(stack.copyWithCount(take));
            stack.shrink(take);
            if (stack.isEmpty()) {
                entity.discard();
            } else {
                entity.setItem(stack);
            }
            left.put(stack.getItem(), need - take);
        }
        return consumed;
    }

    private static void refundSession(Session session) {
        for (ItemStack stack : session.consumedStacks) {
            ItemEntity drop = new ItemEntity(session.level, session.center.x, session.center.y + 0.4, session.center.z, stack.copy());
            session.level.addFreshEntity(drop);
        }
    }

    private static void cleanupPhantom(Session session) {
        if (session.phantomEntityId != null) {
            var entity = session.level.getEntity(session.phantomEntityId);
            if (entity != null) {
                entity.discard();
            }
        }
    }

    private static void giveOrDrop(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static Vec3 computeCenter(List<ItemEntity> entities, Vec3 fallback) {
        if (entities.isEmpty()) {
            return fallback;
        }
        double sx = 0, sy = 0, sz = 0;
        int n = 0;
        for (ItemEntity e : entities) {
            sx += e.getX();
            sy += e.getY();
            sz += e.getZ();
            n++;
        }
        return n > 0 ? new Vec3(sx / n, sy / n, sz / n) : fallback;
    }

    public static void clearAll() {
        ACTIVE_SESSIONS.clear();
    }

    public static void addTranslations(java.util.function.BiConsumer<String, String> zh,
                                       java.util.function.BiConsumer<String, String> en) {
        zh.accept("notice.penglai.alchemy.busy", "当前正在开炉炼丹，请稍候");
        en.accept("notice.penglai.alchemy.busy", "Already refining a pill");
        zh.accept("notice.penglai.alchemy.no_match", "面前 3 格内材料不足以匹配任何丹方");
        en.accept("notice.penglai.alchemy.no_match", "No matching alchemy recipe within 3 blocks");
        zh.accept("notice.penglai.alchemy.started", "开炉炼制「%s」，当前成功率 %s%%");
        en.accept("notice.penglai.alchemy.started", "Refining %s (Success rate: %s%%)");
        zh.accept("notice.penglai.alchemy.success", "丹成！「%s」x%s 已收入囊中");
        en.accept("notice.penglai.alchemy.success", "Success! Crafted %s x%s");
        zh.accept("notice.penglai.alchemy.double_success", "福缘深厚，一炉双丹！「%s」x%s");
        en.accept("notice.penglai.alchemy.double_success", "Twin pills! Crafted %s x%s");
        zh.accept("notice.penglai.alchemy.fail", "炉火微散，凝得灵丹残灰 x%s（保底加成 +%s%%）");
        en.accept("notice.penglai.alchemy.fail", "Refining failed—got Spirit Ash x%s (Pity +%s%%)");
        zh.accept("notice.penglai.alchemy.fail_kept_rare", "丹成失利，但护主留根保住了主药！得残灰 x%s（保底 +%s%%）");
        en.accept("notice.penglai.alchemy.fail_kept_rare", "Failed, but rare primary herb preserved! Got Spirit Ash x%s (Pity +%s%%)");
        zh.accept("notice.penglai.alchemy.cancelled", "远离丹炉，炼丹中断，材料已全额退还");
        en.accept("notice.penglai.alchemy.cancelled", "Moved too far—alchemy cancelled and ingredients refunded");
    }
}
