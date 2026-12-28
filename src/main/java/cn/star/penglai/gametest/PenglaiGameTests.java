package cn.star.penglai.gametest;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.AlchemyBuffData;
import cn.star.penglai.alchemy.AlchemyCauldronPhantomEntity;
import cn.star.penglai.alchemy.AlchemyRecipeRegistry;
import cn.star.penglai.alchemy.AlchemySessionManager;
import cn.star.penglai.alchemy.PenglaiAlchemyEntities;
import cn.star.penglai.alchemy.PenglaiPillItems;
import cn.star.penglai.art.ArtDamageHelper;
import cn.star.penglai.art.ArtEffectEntity;
import cn.star.penglai.art.ArtExecutionHandler;
import cn.star.penglai.art.ArtPlayerState;
import cn.star.penglai.art.ArtTargetResolver;
import cn.star.penglai.art.ArtTier;
import cn.star.penglai.art.ImmortalArtPoolSavedData;
import cn.star.penglai.art.PenglaiArtDataComponents;
import cn.star.penglai.art.PenglaiArtEntities;
import cn.star.penglai.art.PenglaiArtItems;
import cn.star.penglai.art.PenglaiArtRegistry;
import cn.star.penglai.art.WeaponArtComponent;
import cn.star.penglai.combat.refining.RefiningManager;
import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.entity.PenglaiEntities;
import cn.star.penglai.entity.saint.ShenliuBossEntity;
import cn.star.penglai.entity.saint.WushangBossEntity;
import cn.star.penglai.entity.saint.ZhenlongBossEntity;
import cn.star.penglai.equipment.PenglaiEquipmentItems;
import cn.star.penglai.equipment.SpiritWeaponItem;
import cn.star.penglai.equipment.WeaponArtBridge;
import cn.star.penglai.farm.CultivatedHerbBlock;
import cn.star.penglai.farm.CultivatedHerbBlockEntity;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.farm.PenglaiFarmItems;
import cn.star.penglai.farm.PlantableHerbItem;
import cn.star.penglai.formation.FormationCoreBlockEntity;
import cn.star.penglai.formation.FormationManager;
import cn.star.penglai.formation.FormationType;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.item.compass.CompassTarget;
import cn.star.penglai.item.compass.PenglaiCompassItems;
import cn.star.penglai.item.compass.SpaceCompassItem;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import cn.star.penglai.rift.PenglaiRiftEvents;
import cn.star.penglai.rift.RiftIndexSavedData;
import cn.star.penglai.rift.RiftMobPool;
import cn.star.penglai.rift.SpaceRiftEntity;
import cn.star.penglai.tribulation.PenglaiWorldStateSavedData;
import cn.star.penglai.tribulation.TranscendencePoolEvents;
import cn.star.penglai.tribulation.TribulationManager;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@GameTestHolder(Penglai.MODID)
@PrefixGameTestTemplate(false)
public final class PenglaiGameTests {

    private static ServerPlayer createSurvivalPlayer(ServerLevel level, String name, Vec3 pos) {
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), name), false);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        player.teleportTo(level, pos.x, pos.y, pos.z, 0.0F, 0.0F);
        // 合法走完原版 60 tick 出生无敌保护期，确保伤害反震/雷劫等战斗判定立即生效
        for (int i = 0; i < 61; i++) {
            player.tick();
        }
        return player;
    }

    private static void removeTestPlayer(ServerPlayer player) {
        if (player == null) {
            return;
        }
        if (TribulationManager.isInTribulation(player.getUUID())) {
            try {
                TribulationManager.cancelForGameTest(player.getUUID());
            } catch (IllegalStateException ignored) {
            }
        }
        AlchemyBuffData.clearPlayer(player.getUUID());
        TranscendencePoolEvents.clearPlayerState(player.getUUID());
        if (player.server != null) {
            player.server.getPlayerList().remove(player);
        }
    }

    private static double readWeaponTotalAttack(Item item) {
        ItemStack stack = new ItemStack(item);
        ItemAttributeModifiers mods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        double bonus = 0.0;
        for (ItemAttributeModifiers.Entry entry : mods.modifiers()) {
            if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)
                    && entry.slot() == EquipmentSlotGroup.MAINHAND
                    && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                bonus += entry.modifier().amount();
            }
        }
        return 1.0 + bonus;
    }

    private static double readItemAttributeBonus(Item item,
                                                 net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr,
                                                 EquipmentSlotGroup slot) {
        ItemStack stack = new ItemStack(item);
        ItemAttributeModifiers mods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        double total = 0.0;
        for (ItemAttributeModifiers.Entry entry : mods.modifiers()) {
            if (entry.attribute().equals(attr) && entry.slot() == slot) {
                total += entry.modifier().amount();
            }
        }
        return total;
    }

    private static void assertClose(GameTestHelper helper, double actual, double expected, double eps, String msg) {
        helper.assertTrue(Math.abs(actual - expected) <= eps,
                msg + " (expected=" + expected + ", actual=" + actual + ")");
    }

    // =========================================================================
    // T1: 空间裂缝实体传送门、指南针索引与裂缝强化怪上限
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t1_rift", timeoutTicks = 120)
    public static void t1SpaceRiftAndCompass(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        // 1. 确认空间裂缝无物品形态
        for (ResourceLocation key : BuiltInRegistries.ITEM.keySet()) {
            helper.assertFalse(
                    Penglai.MODID.equals(key.getNamespace()) && key.getPath().contains("space_rift"),
                    "Space rift must not have an item form: " + key
            );
        }

        // 2. 生成三类 SpaceRiftEntity 并校验无拾取物品、免疫常规伤害
        Vec3 basePos = helper.absoluteVec(new Vec3(7.5, 1.5, 7.5));
        SpaceRiftEntity unstable = SpaceRiftEntity.spawnAt(level, basePos.add(-3.0, 0.0, 0.0), SpaceRiftEntity.RiftType.UNSTABLE, 0);
        SpaceRiftEntity stable = SpaceRiftEntity.spawnAt(level, basePos, SpaceRiftEntity.RiftType.STABLE, 0);
        SpaceRiftEntity ret = SpaceRiftEntity.spawnAt(level, basePos.add(3.0, 0.0, 0.0), SpaceRiftEntity.RiftType.RETURN, 2);

        helper.assertTrue(unstable.getRiftType() == SpaceRiftEntity.RiftType.UNSTABLE, "Unstable rift type mismatch");
        helper.assertTrue(stable.getRiftType() == SpaceRiftEntity.RiftType.STABLE && stable.getStage() == 0, "Stable rift should start narrow stage=0");
        helper.assertTrue(ret.getRiftType() == SpaceRiftEntity.RiftType.RETURN && ret.getStage() == 2, "Return rift should be stage=2");
        helper.assertTrue(unstable.getPickResult() == null && stable.getPickResult() == null && ret.getPickResult() == null,
                "Space rift entities must have null pick result");
        helper.assertFalse(stable.hurt(level.damageSources().generic(), 100.0F), "Rift must ignore regular damage");
        helper.assertTrue(stable.isInvulnerableTo(level.damageSources().magic()), "Rift must be invulnerable to magic");

        // 3. 验证 RiftIndexSavedData 索引与 512x512 (±256) 检索范围 + SpaceCompassItem 写入
        RiftIndexSavedData index = RiftIndexSavedData.get(level);
        Optional<RiftIndexSavedData.RiftEntry> near = index.findNearest(stable.blockPosition(), SpaceCompassItem.SCAN_RADIUS);
        helper.assertTrue(near.isPresent() && near.get().pos().equals(stable.blockPosition()) && near.get().stable(),
                "RiftIndexSavedData should find exact stable rift at origin");

        BlockPos within512 = stable.blockPosition().offset(255, 0, -255);
        helper.assertTrue(index.findNearest(within512, SpaceCompassItem.SCAN_RADIUS).isPresent(),
                "RiftIndexSavedData should find rift within 512x512 (+-256) Chebyshev range");
        BlockPos outside512 = stable.blockPosition().offset(265, 0, 0);
        helper.assertFalse(index.findNearest(outside512, SpaceCompassItem.SCAN_RADIUS).isPresent(),
                "RiftIndexSavedData must not return rift outside +-256 range");

        ServerPlayer scout = createSurvivalPlayer(level, "t1_scout", basePos.add(0.0, 0.0, 4.0));
        ItemStack compass = new ItemStack(PenglaiCompassItems.SPACE_COMPASS.get());
        scout.setItemInHand(InteractionHand.MAIN_HAND, compass);
        compass.getItem().use(level, scout, InteractionHand.MAIN_HAND);
        CompassTarget target = compass.get(PenglaiCompassItems.COMPASS_TARGET.get());
        helper.assertTrue(target != null && target.dimension().equals(level.dimension()),
                "SpaceCompassItem must write CompassTarget component on server use");

        // 4. 验证 RiftMobPool 强化怪严格 <= 32 HP、<= 7.5 Atk
        BlockPos riftBlockPos = unstable.blockPosition();
        int spawnedCount = 0;
        for (int i = 0; i < 12; i++) {
            if (RiftMobPool.spawnEmpoweredMob(level, riftBlockPos, level.random, scout)) {
                spawnedCount++;
            }
        }
        helper.assertTrue(spawnedCount >= 6, "RiftMobPool should spawn empowered mobs cleanly, spawned=" + spawnedCount);
        List<LivingEntity> riftMobs = level.getEntitiesOfClass(
                LivingEntity.class,
                new AABB(riftBlockPos).inflate(10.0),
                e -> e.isAlive() && e.getPersistentData().getBoolean(PenglaiRiftEvents.RIFT_MOB_TAG)
        );
        helper.assertTrue(riftMobs.size() >= 6, "Empowered mobs should carry rift tag");
        for (LivingEntity mob : riftMobs) {
            helper.assertTrue(mob.getMaxHealth() <= 32.001F,
                    "Empowered mob HP exceeded 32: " + mob.getType() + " hp=" + mob.getMaxHealth());
            var atkInst = mob.getAttribute(Attributes.ATTACK_DAMAGE);
            if (atkInst != null) {
                helper.assertTrue(atkInst.getValue() <= 7.501,
                        "Empowered mob ATK exceeded 7.5: " + mob.getType() + " atk=" + atkInst.getValue());
            }
            mob.discard();
        }

        // 5. 向狭小稳定裂缝投入 16 颗灵石，验证自动扩张至 stage=2
        ItemEntity stones = new ItemEntity(level, stable.getX(), stable.getY() + 1.0, stable.getZ(),
                new ItemStack(PenglaiSpiritItems.SPIRIT_STONE.get(), SpaceRiftEntity.REQUIRED_STONES));
        stones.setNoPickUpDelay();
        level.addFreshEntity(stones);

        helper.runAfterDelay(20, () -> {
            try {
                helper.assertValueEqual(stable.getStage(), 2, "Stable rift stage after 16 spirit stones");
                helper.assertValueEqual(stable.getStonesFed(), 16, "Stable rift stonesFed");

                BlockPos stablePos = stable.blockPosition();
                unstable.discard();
                stable.discard();
                ret.discard();
                helper.assertFalse(RiftIndexSavedData.get(level).findNearest(stablePos, 8).isPresent(),
                        "Discarded rifts should be cleaned from RiftIndexSavedData");
                helper.succeed();
            } finally {
                removeTestPlayer(scout);
            }
        });
    }

    // =========================================================================
    // T2: 26 级修仙数值与化仙池解封闭环
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t2_cultivation", timeoutTicks = 200)
    public static void t2Cultivation26StagesAndPool(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 2.0, 7.5));
        ServerPlayer player = createSurvivalPlayer(level, "t2_cultivator", pos);
        ServerLevel poolLevel = level.getServer().getLevel(PenglaiDimensions.PENGLAI_LEVEL);
        if (poolLevel == null) {
            poolLevel = level;
        }
        final ServerLevel finalPoolLevel = poolLevel;

        // 1. 全量验证 26 级境界修饰符
        CultivationStage[] stages = CultivationStage.values();
        helper.assertValueEqual(stages.length, 26, "Total CultivationStage count");
        for (CultivationStage stage : stages) {
            CultivationService.setStage(player, stage.index());
            assertClose(helper, player.getAttributeValue(Attributes.ATTACK_DAMAGE), 1.0 + stage.attackBonus(), 1e-4,
                    "Attack mismatch at " + stage.key());
            assertClose(helper, player.getAttributeValue(Attributes.ARMOR), stage.armorBonus(), 1e-4,
                    "Armor mismatch at " + stage.key());
            assertClose(helper, player.getAttributeValue(Attributes.ARMOR_TOUGHNESS), stage.armorToughnessBonus(), 1e-4,
                    "Toughness mismatch at " + stage.key());
            assertClose(helper, player.getAttributeValue(Attributes.MAX_HEALTH), 20.0 + stage.maxHealthBonus(), 1e-4,
                    "MaxHP mismatch at " + stage.key());
        }
        CultivationStage x3 = CultivationStage.XIANTAI_3;
        assertClose(helper, x3.attackBonus(), 11.0, 1e-6, "Xiantai3 attackBonus");
        assertClose(helper, x3.armorBonus(), 12.0, 1e-6, "Xiantai3 armorBonus");
        assertClose(helper, x3.armorToughnessBonus(), 8.0, 1e-6, "Xiantai3 toughnessBonus");
        assertClose(helper, x3.maxHealthBonus(), 28.0, 1e-6, "Xiantai3 maxHealthBonus");

        // 2. 加载化仙池区块并主动排空 ChunkSource 异步队列，使 EntitySection 在 GameTestServer 零节流循环中立刻升级至 LOADED
        net.minecraft.world.level.ChunkPos poolChunkPos = new net.minecraft.world.level.ChunkPos(
                PenglaiRingGeometry.POOL_CHUNK_X, PenglaiRingGeometry.POOL_CHUNK_Z);
        finalPoolLevel.getChunkSource().addRegionTicket(
                net.minecraft.server.level.TicketType.START, poolChunkPos, 3, net.minecraft.util.Unit.INSTANCE);
        finalPoolLevel.getChunk(PenglaiRingGeometry.POOL_CHUNK_X, PenglaiRingGeometry.POOL_CHUNK_Z);
        long poolChunkLong = poolChunkPos.toLong();

        helper.succeedWhen(() -> {
            finalPoolLevel.getChunkSource().tick(() -> true, false);
            for (int i = 0; i < 16 && finalPoolLevel.getChunkSource().pollTask(); i++) {
                // drain pending chunk status promotions
            }
            helper.assertTrue(finalPoolLevel.areEntitiesLoaded(poolChunkLong), "Waiting for pool chunk entities to load");
            WushangBossEntity wushang = null;
            try {
                PenglaiWorldStateSavedData worldState = PenglaiWorldStateSavedData.get(finalPoolLevel);
                worldState.setPoolUnsealed(false, 0L);
                TranscendencePoolEvents.invalidateGuardCache();
                helper.assertFalse(TranscendencePoolEvents.isPoolUnsealed(finalPoolLevel), "Pool must start sealed");

                wushang = PenglaiEntities.WUSHANG_SHENGYAO.get().create(finalPoolLevel);
                helper.assertTrue(wushang != null, "Failed to create WushangBossEntity");
                wushang.moveTo(PenglaiRingGeometry.POOL_CENTER_X + 0.5, PenglaiRingGeometry.POOL_PLATFORM_Y + 1.0,
                        PenglaiRingGeometry.POOL_CENTER_Z + 0.5, 0.0F, 0.0F);
                boolean added = finalPoolLevel.addFreshEntity(wushang);
                helper.assertTrue(added && wushang.isAlive(), "Wushang failed to enter loaded pool chunk");
                worldState.setPoolUnsealed(true, finalPoolLevel.getGameTime());
                TranscendencePoolEvents.invalidateGuardCache();
                helper.assertFalse(TranscendencePoolEvents.isPoolUnsealed(finalPoolLevel),
                        "Living Wushang near Transcendence Pool must keep pool sealed");

                // 重置为未解封后真实击杀无殇，验证 SavedData 永久解封
                worldState.setPoolUnsealed(false, 0L);
                TranscendencePoolEvents.invalidateGuardCache();
                wushang.hurt(finalPoolLevel.damageSources().fellOutOfWorld(), 9999.0F);
                helper.assertFalse(wushang.isAlive(), "Wushang should be defeated");
                helper.assertTrue(worldState.isPoolUnsealed(), "Defeating Wushang must permanently unseal PenglaiWorldStateSavedData");
                helper.assertTrue(TranscendencePoolEvents.isPoolUnsealed(finalPoolLevel), "Pool should report unsealed after Wushang defeat");

                // 3. 验证首次化仙池直破一小境且仅生效一次
                CultivationService.setStage(player, CultivationStage.LUNHAI_KUHAI.index());
                CultivationData data = PenglaiAttachments.get(player);
                data.setFirstPoolUsed(false);
                CultivationService.triggerPoolBreakthroughBonus(player);
                helper.assertValueEqual(data.stageIndex(), CultivationStage.LUNHAI_MINGQUAN.index(),
                        "First pool bonus should advance 1 minor stage");
                helper.assertTrue(data.firstPoolUsed(), "firstPoolUsed flag must be set");

                CultivationService.triggerPoolBreakthroughBonus(player);
                helper.assertValueEqual(data.stageIndex(), CultivationStage.LUNHAI_MINGQUAN.index(),
                        "Second pool bonus must not advance again");

                CultivationService.setStage(player, CultivationStage.XIANTAI_2.index());
                data.setFirstPoolUsed(false);
                CultivationService.triggerPoolBreakthroughBonus(player);
                helper.assertValueEqual(data.stageIndex(), CultivationStage.XIANTAI_2.index(),
                        "Pool bonus must not skip Xiantai-3 tribulation");
                helper.assertValueEqual(data.exp(), CultivationStage.XIANTAI_2.requiredExp(),
                        "Xiantai-2 pool bonus should fill exp");
                helper.assertTrue(player.hasEffect(MobEffects.DAMAGE_RESISTANCE),
                        "Xiantai-2 pool bonus should grant damage resistance");
                helper.assertTrue(player.getAbsorptionAmount() >= 8.0F - 0.01F,
                        "Xiantai-2 pool bonus should grant real 8 HP absorption shield");

                // 4. 验证修仙同步网络包 RegistryFriendlyByteBuf 编解码无损往返
                net.minecraft.network.RegistryFriendlyByteBuf buf = new net.minecraft.network.RegistryFriendlyByteBuf(
                        io.netty.buffer.Unpooled.buffer(), level.registryAccess(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE);
                cn.star.penglai.network.PenglaiNetwork.SyncCultivationPayload.STREAM_CODEC.encode(
                        buf, new cn.star.penglai.network.PenglaiNetwork.SyncCultivationPayload(data.copy()));
                cn.star.penglai.network.PenglaiNetwork.SyncCultivationPayload decoded =
                        cn.star.penglai.network.PenglaiNetwork.SyncCultivationPayload.STREAM_CODEC.decode(buf);
                helper.assertValueEqual(decoded.snapshot().stageIndex(), data.stageIndex(), "Payload roundtrip stageIndex");
                helper.assertValueEqual(decoded.snapshot().exp(), data.exp(), "Payload roundtrip exp");
                helper.assertValueEqual(decoded.snapshot().firstPoolUsed(), data.firstPoolUsed(), "Payload roundtrip firstPoolUsed");
                buf.release();
            } finally {
                if (wushang != null && !wushang.isRemoved()) {
                    wushang.discard();
                }
                finalPoolLevel.getChunkSource().removeRegionTicket(
                        net.minecraft.server.level.TicketType.START, poolChunkPos, 3, net.minecraft.util.Unit.INSTANCE);
                removeTestPlayer(player);
            }
        });
    }

    // =========================================================================
    // T3: 26 门术法、全服唯一仙术池、四极武器烙印与 15 件灵器仙兵面板
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t3_arts_equip", timeoutTicks = 100)
    public static void t3ArtsPoolImprintAndEquipment(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 1.0, 7.5));
        ServerPlayer p1 = createSurvivalPlayer(level, "t3_player1", pos);
        ServerPlayer p2 = createSurvivalPlayer(level, "t3_player2", pos.add(2.0, 0.0, 0.0));
        try {
            // 1. 校验 121 门术法按阶级完整注册（30 / 30 / 30 / 30 / 1）
            helper.assertValueEqual(PenglaiArtRegistry.size(), 121, "Total registered Penglai arts");
            helper.assertValueEqual(PenglaiArtRegistry.getIdsByTier(ArtTier.DAOGONG_MINOR).size(), 30, "Daogong arts count");
            helper.assertValueEqual(PenglaiArtRegistry.getIdsByTier(ArtTier.SIJI_WEAPON).size(), 30, "Siji weapon arts count");
            helper.assertValueEqual(PenglaiArtRegistry.getIdsByTier(ArtTier.HUALONG_HIGH).size(), 30, "Hualong high arts count");
            helper.assertValueEqual(PenglaiArtRegistry.getIdsByTier(ArtTier.XIANTAI_IMMORTAL).size(), 30, "Xiantai immortal arts count");
            helper.assertValueEqual(PenglaiArtRegistry.getIdsByTier(ArtTier.SPECIAL_SECRET).size(), 1, "Special secret arts count");
            helper.assertTrue(PenglaiArtRegistry.get(PenglaiArtRegistry.XUSHEN_SHU).isPresent(), "Xushen art must be registered");

            // 2. 全服唯一仙术池排他抽签校验（清理历史测试持久化存档确保幂等）
            ImmortalArtPoolSavedData pool = ImmortalArtPoolSavedData.get(level.getServer());
            if (net.neoforged.neoforge.gametest.GameTestHooks.isGametestServer()) {
                pool.resetForGameTest();
            }
            CultivationService.setStage(p1, CultivationStage.XIANTAI_1.index());
            CultivationService.setStage(p2, CultivationStage.XIANTAI_1.index());
            ResourceLocation art1 = ArtExecutionHandler.awakenImmortalArt(p1);
            ResourceLocation art2 = ArtExecutionHandler.awakenImmortalArt(p2);
            helper.assertTrue(PenglaiArtRegistry.get(art1).map(a -> a.tier() == ArtTier.XIANTAI_IMMORTAL).orElse(false),
                    "P1 awakened art must be XIANTAI_IMMORTAL: " + art1);
            helper.assertTrue(PenglaiArtRegistry.get(art2).map(a -> a.tier() == ArtTier.XIANTAI_IMMORTAL).orElse(false),
                    "P2 awakened art must be XIANTAI_IMMORTAL: " + art2);
            helper.assertFalse(art1.equals(art2), "Two players must receive distinct unique immortal arts: " + art1);
            helper.assertValueEqual(ArtExecutionHandler.awakenImmortalArt(p1), art1,
                    "Re-awakening for same player must be idempotent");

            // 抽满 30 人唯一池 + 第 31 人安全回退不破坏归属
            Set<ResourceLocation> uniqueDrawn = new HashSet<>();
            uniqueDrawn.add(art1);
            uniqueDrawn.add(art2);
            for (int i = 0; i < 28; i++) {
                uniqueDrawn.add(pool.drawOrFallback(UUID.randomUUID(), level.random));
            }
            helper.assertValueEqual(uniqueDrawn.size(), 30, "30 players must exhaust all 30 unique immortal arts without duplicates");
            Map<ResourceLocation, UUID> snapshotBefore31st = pool.snapshot();
            ResourceLocation fallback31st = pool.drawOrFallback(UUID.randomUUID(), level.random);
            helper.assertTrue(PenglaiArtRegistry.get(fallback31st).isPresent(), "31st player fallback must be a valid art");
            helper.assertValueEqual(pool.snapshot(), snapshotBefore31st, "31st player fallback must not overwrite existing owners");

            // 2b. 抽测 V2 新增法则/天象术法真实执行及《封天锁灵》禁活炼联动
            WushangBossEntity silenceDummy = PenglaiEntities.WUSHANG_SHENGYAO.get().create(level);
            helper.assertTrue(silenceDummy != null, "Failed to create dummy for V2 art test");
            silenceDummy.moveTo(p1.getX(), p1.getY(), p1.getZ() + 4.0, 180.0F, 0.0F);
            silenceDummy.setNoAi(true);
            level.addFreshEntity(silenceDummy);
            p1.setYRot(0.0F);
            p1.setXRot(0.0F);
            CultivationData p1Data = PenglaiAttachments.get(p1);
            for (String path : List.of("fengtian_suoling", "zhanxian_feidao", "yunxing_zhuishi")) {
                ResourceLocation testArtId = Penglai.id(path);
                helper.assertTrue(PenglaiArtRegistry.get(testArtId).isPresent(), "V2 art missing: " + path);
                p1Data.learnedArts().add(testArtId);
                p1Data.setEquippedArt(0, testArtId);
                p1Data.setSlotCooldown(0, 0, 0);
                silenceDummy.invulnerableTime = 0;
                ArtExecutionHandler.castSlot(p1, 0);
            }
            helper.assertTrue(silenceDummy.getPersistentData().getLong(cn.star.penglai.art.ArtCombatEvents.TAG_SILENCE_UNTIL) > level.getGameTime(),
                    "fengtian_suoling must apply TAG_SILENCE_UNTIL");
            p2.setHealth(2.0F);
            p2.teleportTo(level, silenceDummy.getX(), silenceDummy.getY(), silenceDummy.getZ() + 2.0, 0.0F, 0.0F);
            helper.assertFalse(RefiningManager.tryStartRefining(silenceDummy, p2, RefiningState.Tier.MINOR, RefiningState.Style.FURNACE, 23),
                    "Silenced boss must not be able to start live refining");
            p2.setHealth(p2.getMaxHealth());
            silenceDummy.discard();
            level.getEntitiesOfClass(ArtEffectEntity.class, new AABB(p1.blockPosition()).inflate(24.0))
                    .forEach(ArtEffectEntity::discard);

            // 3. 四极武器神通烙印 DataComponent 与实战释放
            CultivationService.setStage(p1, CultivationStage.SIJI_1.index());
            ItemStack seal = PenglaiArtItems.createSeal(PenglaiArtRegistry.JIYI_ZHAN);
            ItemStack dragonSword = new ItemStack(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get());
            p1.setItemInHand(InteractionHand.MAIN_HAND, seal);
            p1.setItemInHand(InteractionHand.OFF_HAND, dragonSword);
            seal.getItem().use(level, p1, InteractionHand.MAIN_HAND);

            WeaponArtComponent comp = dragonSword.get(PenglaiArtDataComponents.WEAPON_ART.get());
            helper.assertTrue(comp != null && PenglaiArtRegistry.JIYI_ZHAN.equals(comp.artId()),
                    "WeaponArtSealItem must imprint JIYI_ZHAN into WEAPON_ART component");
            helper.assertTrue(WeaponArtBridge.hasWeaponArt(dragonSword), "WeaponArtBridge must recognize imprinted weapon");

            p1.setItemInHand(InteractionHand.MAIN_HAND, dragonSword);
            boolean castOk = ArtExecutionHandler.castWeaponArt(p1, dragonSword);
            helper.assertTrue(castOk, "Imprinted Siji weapon art should execute cleanly");
            helper.assertTrue(PenglaiArtEntities.getState(p1).weaponArtCooldownTicks() > 0,
                    "Weapon art execution must enter cooldown");
            List<ArtEffectEntity> effects = level.getEntitiesOfClass(ArtEffectEntity.class, new AABB(p1.blockPosition()).inflate(10.0));
            helper.assertFalse(effects.isEmpty(), "Jiyi Slash should spawn ArtEffectEntity");
            effects.forEach(ArtEffectEntity::discard);

            // 4. 15 件灵器/半仙兵/仙兵属性面板核验（仙兵主武严格 <= 11.0）
            helper.assertValueEqual(PenglaiEquipmentItems.allEquipmentItems().size(), 15, "Total equipment items count");
            assertClose(helper, readWeaponTotalAttack(PenglaiEquipmentItems.QINGFENG_SPIRIT_SWORD.get()), 6.5, 1e-4, "qingfeng_spirit_sword atk");
            assertClose(helper, readWeaponTotalAttack(PenglaiEquipmentItems.LIEKONG_HEAVY_AXE.get()), 9.0, 1e-4, "liekong_heavy_axe atk");
            assertClose(helper, readWeaponTotalAttack(PenglaiEquipmentItems.LIUYUN_HALBERD.get()), 7.5, 1e-4, "liuyun_halberd atk");
            assertClose(helper, readWeaponTotalAttack(PenglaiEquipmentItems.QIANHE_FEATHER_FAN.get()), 8.0, 1e-4, "qianhe_feather_fan atk");
            assertClose(helper, readWeaponTotalAttack(PenglaiEquipmentItems.HUANGYAN_SPIRIT_SWORD.get()), 8.5, 1e-4, "huangyan_spirit_sword atk");
            assertClose(helper, readWeaponTotalAttack(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get()), 11.0, 1e-4, "zhenlong_yuangu_sword atk");
            assertClose(helper, readWeaponTotalAttack(PenglaiEquipmentItems.WUSHANG_BIAN_BLADE.get()), 10.5, 1e-4, "wushang_bian_blade atk");
            assertClose(helper, readWeaponTotalAttack(PenglaiEquipmentItems.SHENLIU_BRANCH_STAFF.get()), 10.0, 1e-4, "shenliu_branch_staff atk");

            for (var itemHolder : PenglaiEquipmentItems.allEquipmentItems()) {
                Item item = itemHolder.get();
                if (item instanceof SpiritWeaponItem) {
                    double totalAtk = readWeaponTotalAttack(item);
                    helper.assertTrue(totalAtk <= 11.0001,
                            "Spirit/Immortal weapon attack exceeded 11.0 cap: " + item + " atk=" + totalAtk);
                }
            }
            helper.assertTrue(new ItemStack(PenglaiEquipmentItems.SHENLIU_BRANCH_STAFF.get()).has(DataComponents.UNBREAKABLE),
                    "Shenliu branch staff must be unbreakable");
            assertClose(helper,
                    readItemAttributeBonus(PenglaiEquipmentItems.XUANWU_ZHENYUE_SHIELD.get(), Attributes.ARMOR, EquipmentSlotGroup.OFFHAND),
                    2.0, 1e-4, "Xuanwu shield offhand armor");
            assertClose(helper,
                    readItemAttributeBonus(PenglaiEquipmentItems.XUANWU_ZHENYUE_SHIELD.get(), Attributes.ARMOR_TOUGHNESS, EquipmentSlotGroup.OFFHAND),
                    2.0, 1e-4, "Xuanwu shield offhand toughness");

            helper.succeed();
        } finally {
            removeTestPlayer(p1);
            removeTestPlayer(p2);
        }
    }

    // =========================================================================
    // T4: 面向材料按 L 炼丹、9 丹配方精确匹配与高阶优先、保底与极速回春丹
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t4_alchemy", timeoutTicks = 120)
    public static void t4AlchemyRecipesPityAndJadePill(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 1.0, 7.5));
        ServerPlayer alchemist = createSurvivalPlayer(level, "t4_alchemist", pos);

        // 1. 验证全部 37 条丹方精确匹配、零冲突且 ID 唯一
        List<cn.star.penglai.alchemy.AlchemyRecipe> allRecipes = AlchemyRecipeRegistry.allRecipes();
        helper.assertValueEqual(allRecipes.size(), 37, "Alchemy recipe rule count");
        Set<String> seenRecipeIds = new HashSet<>();
        for (cn.star.penglai.alchemy.AlchemyRecipe recipe : allRecipes) {
            helper.assertTrue(seenRecipeIds.add(recipe.id()), "Duplicate recipe id: " + recipe.id());
            Map<Item, Integer> exactInputs = buildSampleInputsForRecipe(helper, recipe);
            assertRecipeMatch(helper, recipe.id(), exactInputs);
        }

        // 抽测新增 V2 丹药真实服用与微连线钩子生效
        ItemStack gengjinPill = new ItemStack(PenglaiPillItems.GENGJIN_FENGMANG_PILL.get());
        gengjinPill.getItem().finishUsingItem(gengjinPill, level, alchemist);
        assertClose(helper, AlchemyBuffData.getWeaponArtDamageMultiplier(alchemist), 1.15, 1e-4, "Gengjin weapon art mult");

        ItemStack chiyanPill = new ItemStack(PenglaiPillItems.CHIYAN_FENSUI_PILL.get());
        chiyanPill.getItem().finishUsingItem(chiyanPill, level, alchemist);
        assertClose(helper, AlchemyBuffData.getFireThunderArtMultiplier(alchemist), 1.20, 1e-4, "Chiyan fire/thunder mult");

        ItemStack xuanbingPill = new ItemStack(PenglaiPillItems.XUANBING_NINGSHA_PILL.get());
        xuanbingPill.getItem().finishUsingItem(xuanbingPill, level, alchemist);
        assertClose(helper, AlchemyBuffData.getWaterIceWindArtMultiplier(alchemist), 1.20, 1e-4, "Xuanbing water/ice/wind mult");

        ItemStack pojunPill = new ItemStack(PenglaiPillItems.POJUN_ZHANXIAN_PILL.get());
        pojunPill.getItem().finishUsingItem(pojunPill, level, alchemist);
        assertClose(helper, AlchemyBuffData.getShieldOrCoreDamageMultiplier(alchemist), 1.50, 1e-4, "Pojun shield/core mult");

        ItemStack bingxinPill = new ItemStack(PenglaiPillItems.BINGXIN_BIHUO_PILL.get());
        bingxinPill.getItem().finishUsingItem(bingxinPill, level, alchemist);
        assertClose(helper, AlchemyBuffData.getLiveRefiningBurnMultiplier(alchemist), 0.60, 1e-4, "Bingxin refining burn mult");
        helper.assertValueEqual(AlchemyBuffData.getLiveRefiningEscapeBonusTicks(alchemist), 30, "Bingxin escape bonus ticks");

        ItemStack lingtaiPill = new ItemStack(PenglaiPillItems.LINGTAI_WUDAO_PILL.get());
        lingtaiPill.getItem().finishUsingItem(lingtaiPill, level, alchemist);
        helper.assertTrue(AlchemyBuffData.isFreeWeaponArtDurability(alchemist), "Lingtai free weapon art durability");

        ItemStack taiyiPill = new ItemStack(PenglaiPillItems.TAIYI_DUJIE_PILL.get());
        taiyiPill.getItem().finishUsingItem(taiyiPill, level, alchemist);
        alchemist.setHealth(Math.max(1.0F, alchemist.getMaxHealth() - 10.0F));
        float hpBeforeBolt = alchemist.getHealth();
        AlchemyBuffData.onTribulationBoltHit(alchemist);
        helper.assertTrue(alchemist.getHealth() > hpBeforeBolt, "Taiyi pill must heal on tribulation bolt hit");
        AlchemyBuffData.clearPlayer(alchemist.getUUID());

        // 2. 验证高阶优先匹配（同时具备护劫紫霄丹与回春玉露丹材料）
        Map<Item, Integer> combined = new LinkedHashMap<>();
        combined.put(PenglaiHerbItems.THUNDER_PURPLE_BAMBOO.get(), 2);
        combined.put(PenglaiHerbItems.FROST_SILKWORM_HERB.get(), 2);
        combined.put(PenglaiSpiritItems.VOID_SHARD.get(), 2);
        combined.put(PenglaiSpiritItems.SPIRIT_STONE.get(), 6);
        combined.put(PenglaiFarmItems.IMMORTAL_GINSENG_HERB.get(), 1);
        combined.put(PenglaiHerbItems.DEW_CONDENSE_GRASS.get(), 2);
        combined.put(PenglaiHerbItems.CRIMSON_BLOOD_VINE.get(), 1);
        combined.put(PenglaiHerbItems.EMERALD_LINGZHI.get(), 1);
        assertRecipeMatch(helper, "hujie_zixiao_pill", combined);

        // 3. 验证炼丹保底叠加（每失败一次 +15%，封顶 3 层 +45%）
        CultivationService.setStage(alchemist, CultivationStage.DAOGONG_HEART.index()); // 基础 40%
        AlchemyBuffData.resetPity(alchemist, "rejuvenation_jade_pill");
        helper.assertValueEqual(AlchemySessionManager.computeSuccessRate(alchemist, "rejuvenation_jade_pill"), 40, "Base Daogong alchemy rate");
        AlchemyBuffData.incrementPity(alchemist, "rejuvenation_jade_pill");
        helper.assertValueEqual(AlchemySessionManager.computeSuccessRate(alchemist, "rejuvenation_jade_pill"), 55, "Rate after 1 pity");
        AlchemyBuffData.incrementPity(alchemist, "rejuvenation_jade_pill");
        helper.assertValueEqual(AlchemySessionManager.computeSuccessRate(alchemist, "rejuvenation_jade_pill"), 70, "Rate after 2 pity");
        AlchemyBuffData.incrementPity(alchemist, "rejuvenation_jade_pill");
        AlchemyBuffData.incrementPity(alchemist, "rejuvenation_jade_pill"); // cap at 3
        helper.assertValueEqual(AlchemySessionManager.computeSuccessRate(alchemist, "rejuvenation_jade_pill"), 85, "Rate capped at 3 pity");
        AlchemyBuffData.resetPity(alchemist, "rejuvenation_jade_pill");

        // 4. 验证回春玉露丹 0.4s (8 ticks) 极速回血将 <15% 残血拉过 50% 脱困
        CultivationService.setStage(alchemist, CultivationStage.XIANTAI_2.index()); // 44.0 MaxHP
        ItemStack jadePill = new ItemStack(PenglaiPillItems.REJUVENATION_JADE_PILL.get());
        helper.assertValueEqual(jadePill.getItem().getUseDuration(jadePill, alchemist), 8, "Rejuvenation Jade Pill use ticks (0.4s)");
        alchemist.setHealth(5.0F); // 11.36% < 15%
        helper.assertTrue(alchemist.getHealth() < alchemist.getMaxHealth() * 0.15F, "Precondition <15% HP");
        jadePill.getItem().finishUsingItem(jadePill, level, alchemist);
        helper.assertTrue(alchemist.getHealth() >= alchemist.getMaxHealth() * 0.50F,
                "Rejuvenation Jade Pill must pull <15% HP above 50%: hp=" + alchemist.getHealth() + "/" + alchemist.getMaxHealth());
        helper.assertTrue(alchemist.hasEffect(MobEffects.REGENERATION), "Rejuvenation Jade Pill must apply Regeneration");

        // 5. 验证面向地面材料按 L 真实开炉炼丹并结算
        CultivationService.setAlchemyCodex(alchemist, true);
        CultivationService.setStage(alchemist, CultivationStage.XIANTAI_3.index()); // 99% 成功率
        alchemist.setYRot(0.0F);
        alchemist.setXRot(0.0F);
        Vec3 front = alchemist.getEyePosition().add(alchemist.getLookAngle().scale(1.8));
        spawnDrop(level, front, new ItemStack(PenglaiHerbItems.DEW_CONDENSE_GRASS.get(), 2));
        spawnDrop(level, front, new ItemStack(PenglaiHerbItems.CRIMSON_BLOOD_VINE.get(), 1));
        spawnDrop(level, front, new ItemStack(PenglaiHerbItems.EMERALD_LINGZHI.get(), 1));
        spawnDrop(level, front, new ItemStack(PenglaiSpiritItems.SPIRIT_STONE.get(), 1));

        AlchemySessionManager.tryStartAlchemy(alchemist);
        List<AlchemyCauldronPhantomEntity> phantoms = level.getEntitiesOfClass(
                AlchemyCauldronPhantomEntity.class, new AABB(BlockPos.containing(front)).inflate(4.0));
        helper.assertFalse(phantoms.isEmpty(), "Alchemy session should spawn cauldron phantom");

        helper.runAfterDelay(56, () -> {
            try {
                boolean gotPill = countItemInInventory(alchemist, PenglaiPillItems.REJUVENATION_JADE_PILL.get()) > 0;
                boolean gotAsh = countItemInInventory(alchemist, PenglaiPillItems.ALCHEMY_SPIRIT_ASH.get()) > 0;
                helper.assertTrue(gotPill || gotAsh, "Alchemy session must resolve into pill or spirit ash");
                List<AlchemyCauldronPhantomEntity> leftover = level.getEntitiesOfClass(
                        AlchemyCauldronPhantomEntity.class, new AABB(BlockPos.containing(front)).inflate(4.0));
                helper.assertTrue(leftover.isEmpty(), "Cauldron phantom must be cleaned up after resolution");
                helper.succeed();
            } finally {
                removeTestPlayer(alchemist);
            }
        });
    }

    private static void assertRecipeMatch(GameTestHelper helper, String expectedId, Map<Item, Integer> inputs) {
        AlchemyRecipeRegistry.MatchResult match = AlchemyRecipeRegistry.findBestMatch(inputs);
        helper.assertTrue(match != null && expectedId.equals(match.recipe().id()),
                "Expected recipe " + expectedId + " but got " + (match == null ? "null" : match.recipe().id()));
    }

    private static Map<Item, Integer> buildSampleInputsForRecipe(GameTestHelper helper,
                                                                 cn.star.penglai.alchemy.AlchemyRecipe recipe) {
        Map<Item, Integer> inputs = new LinkedHashMap<>();
        for (cn.star.penglai.alchemy.AlchemyRecipe.IngredientSlot slot : recipe.ingredients()) {
            Item picked = switch (slot.label()) {
                case "tag.penglai.immortal_or_incomplete_saint", "tag.penglai.complete_immortal", "tag.penglai.any_immortal" ->
                        PenglaiFarmItems.IMMORTAL_GINSENG_HERB.get();
                case "tag.penglai.incomplete_immortal" ->
                        PenglaiFarmItems.INCOMPLETE_GINSENG_HERB.get();
                case "tag.penglai.any_spirit_herb" ->
                        PenglaiFarmItems.INCOMPLETE_CRIMSON_FLAME_BERRY.get();
                default -> {
                    Item found = null;
                    for (Item candidate : BuiltInRegistries.ITEM) {
                        if (slot.matcher().test(candidate)) {
                            found = candidate;
                            break;
                        }
                    }
                    yield found;
                }
            };
            helper.assertTrue(picked != null && slot.matcher().test(picked),
                    "Could not resolve reagent for recipe " + recipe.id() + " slot=" + slot.label());
            inputs.merge(picked, slot.count(), Integer::sum);
        }
        return inputs;
    }

    private static void spawnDrop(ServerLevel level, Vec3 pos, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, pos.x, pos.y - 0.5, pos.z, stack);
        item.setPickUpDelay(32767);
        level.addFreshEntity(item);
    }

    private static int countItemInInventory(ServerPlayer player, Item target) {
        int total = 0;
        for (ItemStack s : player.getInventory().items) {
            if (s.is(target)) {
                total += s.getCount();
            }
        }
        return total;
    }

    // =========================================================================
    // T5: 26 种不完整药材种植复生、完整仙圣药防复制与 5 种东方阵法 O(1) 分桶
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t5_farm_formation", timeoutTicks = 100)
    public static void t5FarmReplantAndFiveFormations(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 playerPos = helper.absoluteVec(new Vec3(7.5, 1.0, 7.5));
        ServerPlayer farmer = createSurvivalPlayer(level, "t5_farmer", playerPos);
        try {
            // 1. 校验 49 种野外/可种植药材（含 12 种珍稀灵药 SPIRIT_RARE_COMPLETE）
            helper.assertValueEqual(PenglaiHerbItems.allItems().size(), 49, "Total wild/plantable herb items (18+19+12)");
            helper.assertValueEqual(PenglaiHerbItems.commonItems().size(), 18, "Common herbs count");
            helper.assertValueEqual(PenglaiHerbItems.spiritItems().size(), 19, "Spirit herbs count");
            helper.assertValueEqual(PenglaiHerbItems.rareSpiritItems().size(), 12, "Rare spirit herbs count");
            for (var rareHolder : PenglaiHerbItems.rareSpiritItems()) {
                Item rareItem = rareHolder.get();
                helper.assertTrue(rareItem instanceof cn.star.penglai.herb.HerbItem hi
                                && hi.tier() == cn.star.penglai.farm.HerbTier.SPIRIT_RARE_COMPLETE && hi.isSpirit(),
                        "Rare spirit herb must use SPIRIT_RARE_COMPLETE: " + rareHolder.getId());
            }

            // 1b. 校验 26 种不完整药材全可种植且映射完整产出
            List<Item> incompleteAll = new ArrayList<>();
            PenglaiFarmItems.incompleteSpiritItems().forEach(h -> incompleteAll.add(h.get()));
            PenglaiFarmItems.incompleteImmortalItems().forEach(h -> incompleteAll.add(h.get()));
            PenglaiFarmItems.incompleteSaintItems().forEach(h -> incompleteAll.add(h.get()));
            helper.assertValueEqual(incompleteAll.size(), 26, "Incomplete plantable herbs count (13+7+6)");

            for (Item item : incompleteAll) {
                helper.assertTrue(item instanceof PlantableHerbItem phi && phi.isPlantable(),
                        "Incomplete herb must be plantable: " + item);
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                ItemStack harvest = PenglaiFarmItems.createHarvestStack(id);
                helper.assertFalse(harvest.isEmpty(), "Harvest output missing for " + id);
                helper.assertFalse(BuiltInRegistries.ITEM.getKey(harvest.getItem()).equals(id),
                        "Incomplete herb must revive into complete herb, not self: " + id);
            }

            // 2. 校验 13 种完整仙/圣药不可二次种植复制
            List<Item> completeRare = new ArrayList<>();
            PenglaiFarmItems.completeImmortalItems().forEach(h -> completeRare.add(h.get()));
            PenglaiFarmItems.completeSaintItems().forEach(h -> completeRare.add(h.get()));
            helper.assertValueEqual(completeRare.size(), 13, "Complete immortal+saint herbs count (7+6)");
            for (Item item : completeRare) {
                helper.assertTrue(item instanceof PlantableHerbItem phi && !phi.isPlantable(),
                        "Complete immortal/saint herb must NOT be plantable: " + item);
            }

            // 3. 实地在 spirit_farmland 上种植不完整药材、珍稀灵药并尝试种植完整圣药
            BlockPos soilPos1 = helper.absolutePos(new BlockPos(2, 1, 2));
            BlockPos soilPos2 = helper.absolutePos(new BlockPos(3, 1, 2));
            BlockPos soilPos3 = helper.absolutePos(new BlockPos(4, 1, 2));
            level.setBlock(soilPos1, PenglaiFarmBlocks.SPIRIT_FARMLAND.get().defaultBlockState(), Block.UPDATE_ALL);
            level.setBlock(soilPos2, PenglaiFarmBlocks.SPIRIT_FARMLAND.get().defaultBlockState(), Block.UPDATE_ALL);
            level.setBlock(soilPos3, PenglaiFarmBlocks.SPIRIT_FARMLAND.get().defaultBlockState(), Block.UPDATE_ALL);

            ItemStack rareLotus = new ItemStack(PenglaiHerbItems.CLOUD_SEA_SNOW_LOTUS.get());
            farmer.setItemInHand(InteractionHand.MAIN_HAND, rareLotus);
            InteractionResult rarePlantRes = rareLotus.useOn(new UseOnContext(
                    level, farmer, InteractionHand.MAIN_HAND, rareLotus,
                    new BlockHitResult(Vec3.atCenterOf(soilPos3), Direction.UP, soilPos3, false)
            ));
            helper.assertTrue(rarePlantRes.consumesAction()
                            && level.getBlockState(soilPos3.above()).is(PenglaiFarmBlocks.CULTIVATED_HERB.get()),
                    "Rare spirit herb should plant onto spirit_farmland");
            CultivatedHerbBlockEntity rareBe = (CultivatedHerbBlockEntity) level.getBlockEntity(soilPos3.above());
            helper.assertTrue(rareBe != null && rareBe.tier() == cn.star.penglai.farm.HerbTier.SPIRIT_RARE_COMPLETE,
                    "Rare planted herb BE should store SPIRIT_RARE_COMPLETE");
            CultivationService.setStage(farmer, CultivationStage.DAOGONG_HEART.index());
            int expBeforeRefine = PenglaiAttachments.get(farmer).exp();
            rareLotus = new ItemStack(PenglaiHerbItems.CLOUD_SEA_SNOW_LOTUS.get());
            rareLotus.getItem().finishUsingItem(rareLotus, level, farmer);
            helper.assertTrue(PenglaiAttachments.get(farmer).exp() > expBeforeRefine,
                    "Rare spirit herb must grant exp when refined");

            ItemStack incZhenlong = new ItemStack(PenglaiFarmItems.INCOMPLETE_ZHENLONG_HERB.get());
            farmer.setItemInHand(InteractionHand.MAIN_HAND, incZhenlong);
            InteractionResult plantRes = incZhenlong.useOn(new UseOnContext(
                    level, farmer, InteractionHand.MAIN_HAND, incZhenlong,
                    new BlockHitResult(Vec3.atCenterOf(soilPos1), Direction.UP, soilPos1, false)
            ));
            helper.assertTrue(plantRes.consumesAction(), "Incomplete herb should plant onto spirit_farmland");
            helper.assertTrue(level.getBlockState(soilPos1.above()).is(PenglaiFarmBlocks.CULTIVATED_HERB.get()),
                    "CultivatedHerbBlock should exist above spirit_farmland");
            CultivatedHerbBlockEntity herbBe = (CultivatedHerbBlockEntity) level.getBlockEntity(soilPos1.above());
            helper.assertTrue(herbBe != null && herbBe.isZhenlongHerb(), "BlockEntity should track planted zhenlong herb");

            // 尝试把完整真龙圣药种在 soilPos2 -> 绝不可生成 CultivatedHerbBlock
            ItemStack completeZhenlong = new ItemStack(PenglaiFarmItems.SAINT_ZHENLONG_HERB.get());
            farmer.setItemInHand(InteractionHand.MAIN_HAND, completeZhenlong);
            completeZhenlong.useOn(new UseOnContext(
                    level, farmer, InteractionHand.MAIN_HAND, completeZhenlong,
                    new BlockHitResult(Vec3.atCenterOf(soilPos2), Direction.UP, soilPos2, false)
            ));
            helper.assertFalse(level.getBlockState(soilPos2.above()).is(PenglaiFarmBlocks.CULTIVATED_HERB.get()),
                    "Complete saint herb must not duplicate via planting");

            // 3b. 验证 7 株仙药植株可正常放置并绑定正确的 IMMORTAL_HERB_PLANT_BE
            BlockPos plantPos = soilPos2.above();
            for (var plantHolder : PenglaiFarmBlocks.immortalPlantBlocks()) {
                var plantBlock = plantHolder.get();
                level.setBlock(plantPos, plantBlock.defaultBlockState(), Block.UPDATE_ALL);
                var be = level.getBlockEntity(plantPos);
                helper.assertTrue(be instanceof cn.star.penglai.farm.ImmortalHerbPlantBlockEntity,
                        "Expected ImmortalHerbPlantBlockEntity for " + plantHolder.getId());
                helper.assertValueEqual(be.getType(), PenglaiFarmBlocks.IMMORTAL_HERB_PLANT_BE.get(),
                        "BlockEntityType mismatch for " + plantHolder.getId());
                helper.assertTrue(be.isValidBlockState(plantBlock.defaultBlockState()),
                        "BlockEntityType must validate block state for " + plantHolder.getId());
                helper.assertValueEqual(((cn.star.penglai.herb.HerbBlockEntity) be).herbId(),
                        plantHolder.getId().getPath(), "herbId mismatch");
            }
            level.setBlock(plantPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);

            // 4. 逐一搭建并实测 5 种东方阵法 + FormationManager O(1) 空间分桶
            BlockPos corePos = helper.absolutePos(new BlockPos(7, 1, 7));
            BlockPos queryHerbPos = corePos.offset(1, 0, 1);
            farmer.setPos(corePos.getX() + 0.5, corePos.getY() + 1.0, corePos.getZ() + 0.5);

            // 4a. 聚灵阵 (2.0x 加速, +40% 吐纳)
            activateFormationAt(helper, level, corePos, FormationType.SPIRIT_GATHERING);
            assertClose(helper, FormationManager.getHerbGrowthMultiplier(level, queryHerbPos), 2.0, 1e-6, "Spirit Gathering herb mult");
            assertClose(helper, FormationManager.getPassiveExpMultiplier(farmer), 1.4, 1e-6, "Spirit Gathering passive exp mult");
            clearFormationAt(level, corePos, FormationType.SPIRIT_GATHERING);

            // 4b. 五行生机阵 (3.5x 加速, 仙药双株加成)
            activateFormationAt(helper, level, corePos, FormationType.FIVE_ELEMENTS);
            assertClose(helper, FormationManager.getHerbGrowthMultiplier(level, queryHerbPos), 3.5, 1e-6, "Five Elements herb mult");
            helper.assertTrue(FormationManager.hasDoubleImmortalHarvestBonus(level, queryHerbPos), "Five Elements double harvest flag");
            clearFormationAt(level, corePos, FormationType.FIVE_ELEMENTS);

            // 4c. 周天星辰催灵阵 (6.0x 加速, +0.20 灵气补贴, +80% 吐纳)
            activateFormationAt(helper, level, corePos, FormationType.STAR_ACCELERATING);
            assertClose(helper, FormationManager.getHerbGrowthMultiplier(level, queryHerbPos), 6.0, 1e-6, "Star Accelerating herb mult");
            assertClose(helper, FormationManager.getSpiritDensityBonus(farmer), 0.20, 1e-6, "Star Accelerating spirit density bonus");
            assertClose(helper, FormationManager.getPassiveExpMultiplier(farmer), 1.8, 1e-6, "Star Accelerating passive exp mult");
            clearFormationAt(level, corePos, FormationType.STAR_ACCELERATING);

            // 4d. 清心护道阵 (+8% 炼丹成功率)
            activateFormationAt(helper, level, corePos, FormationType.CLEARHEART_GUARD);
            helper.assertValueEqual(FormationManager.getAlchemySuccessBonusPercent(farmer), 8, "Clearheart Guard alchemy bonus");
            clearFormationAt(level, corePos, FormationType.CLEARHEART_GUARD);

            // 4e. 两仪锁灵阵 (活炼压制)
            activateFormationAt(helper, level, corePos, FormationType.LIANGYI_LOCK);
            helper.assertTrue(FormationManager.isInLiangyiLock(level, farmer.position()), "Liangyi Lock active check");
            clearFormationAt(level, corePos, FormationType.LIANGYI_LOCK);

            // 5. 拆除后无残留脏索引
            assertClose(helper, FormationManager.getHerbGrowthMultiplier(level, queryHerbPos), 1.0, 1e-6, "No stale herb mult");
            assertClose(helper, FormationManager.getSpiritDensityBonus(farmer), 0.0, 1e-6, "No stale spirit bonus");
            assertClose(helper, FormationManager.getPassiveExpMultiplier(farmer), 1.0, 1e-6, "No stale passive exp mult");
            helper.assertValueEqual(FormationManager.getAlchemySuccessBonusPercent(farmer), 0, "No stale alchemy bonus");
            helper.assertFalse(FormationManager.isInLiangyiLock(level, farmer.position()), "No stale liangyi lock");

            helper.succeed();
        } finally {
            removeTestPlayer(farmer);
        }
    }

    private static void activateFormationAt(GameTestHelper helper, ServerLevel level, BlockPos corePos, FormationType type) {
        level.setBlock(corePos, PenglaiFormationBlocks.FORMATION_CORE.get().defaultBlockState(), Block.UPDATE_ALL);
        for (int[] off : type.pillarOffsets()) {
            level.setBlock(corePos.offset(off[0], 0, off[1]), PenglaiFormationBlocks.FORMATION_PILLAR.get().defaultBlockState(), Block.UPDATE_ALL);
        }
        FormationCoreBlockEntity be = (FormationCoreBlockEntity) level.getBlockEntity(corePos);
        helper.assertTrue(be != null, "FormationCoreBlockEntity missing");
        be.setFormationType(type);
        boolean active = be.revalidateLayout(level, corePos);
        helper.assertTrue(active && be.isActive(), "Formation failed to activate: " + type.id());
    }

    private static void clearFormationAt(ServerLevel level, BlockPos corePos, FormationType type) {
        level.setBlock(corePos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        for (int[] off : type.pillarOffsets()) {
            level.setBlock(corePos.offset(off[0], 0, off[1]), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    // =========================================================================
    // T6A: 真龙双形态锁血演出与 P2 <=20% 虚神术收服门槛
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t6a_zhenlong", timeoutTicks = 140)
    public static void t6aZhenlongDualPhaseAndXushen(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 1.0, 7.5));
        ServerPlayer player = createSurvivalPlayer(level, "t6a_hero", pos.add(4.0, 0.0, 0.0));
        ZhenlongBossEntity zhenlong = PenglaiEntities.ZHENLONG_BOSS.get().create(level);
        helper.assertTrue(zhenlong != null, "Failed to create ZhenlongBossEntity");
        zhenlong.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        level.addFreshEntity(zhenlong);

        assertClose(helper, zhenlong.getMaxHealth(), 420.0, 0.01, "Zhenlong P1 MaxHP");
        helper.assertFalse(zhenlong.isDragonForm(), "Zhenlong must start in human P1 form");
        helper.assertFalse(zhenlong.canBeSubjugatedByXushen(), "Zhenlong P1 must not be subjugatable");

        // P1 承受致命伤害：必须锁 1 HP 进入化龙演出，绝不跳过 P2
        zhenlong.hurt(level.damageSources().playerAttack(player), 2000.0F);
        helper.assertTrue(zhenlong.isAlive(), "Zhenlong P1 must survive lethal blow to enter P2");
        helper.assertTrue(zhenlong.isTransforming(), "Zhenlong must enter transforming state");
        assertClose(helper, zhenlong.getHealth(), 1.0, 0.01, "Zhenlong locked at 1 HP during transform");
        helper.assertFalse(zhenlong.hurt(level.damageSources().playerAttack(player), 500.0F),
                "Zhenlong must be invulnerable during transform");
        helper.assertFalse(zhenlong.canBeSubjugatedByXushen(), "Cannot subjugate while transforming");

        helper.runAfterDelay(ZhenlongBossEntity.TRANSFORM_TICKS + 5, () -> {
            try {
                helper.assertFalse(zhenlong.isTransforming(), "Transform should finish after 60 ticks");
                helper.assertTrue(zhenlong.isDragonForm(), "Zhenlong must switch to P2 dragon form");
                assertClose(helper, zhenlong.getMaxHealth(), 560.0, 0.01, "Zhenlong P2 MaxHP");
                assertClose(helper, zhenlong.getHealth(), 560.0, 0.01, "Zhenlong P2 restored to full 560 HP");

                // 仅 P2 <= 20% HP (<=112 HP) 允许虚神术收服
                zhenlong.setHealth(140.0F); // 25%
                helper.assertFalse(zhenlong.canBeSubjugatedByXushen(), "25% HP P2 must not be subjugatable");
                zhenlong.setHealth(110.0F); // 19.6% <= 20%
                helper.assertTrue(zhenlong.canBeSubjugatedByXushen(), "<=20% HP P2 must be subjugatable");

                CultivationService.setStage(player, CultivationStage.XIANTAI_2.index());
                helper.assertTrue(zhenlong.subjugateByXushen(player), "Xushen subjugation should succeed");
                helper.assertValueEqual(PenglaiAttachments.get(player).boundSaintId(), "zhenlong", "Bound saint id should be zhenlong");
                helper.assertTrue(PenglaiWorldStateSavedData.get(level).isPalaceTrialCleared(), "Palace trial should be marked cleared");
                helper.succeed();
            } finally {
                if (!zhenlong.isRemoved()) {
                    zhenlong.discard();
                }
                removeTestPlayer(player);
            }
        });
    }

    // =========================================================================
    // T6B: 神柳全蓬莱最高面板、中立不主动攻击、单次轻伤不激怒、连击 2 次激怒
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t6b_shenliu", timeoutTicks = 80)
    public static void t6bShenliuNeutralStrongest(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 1.0, 7.5));
        ServerPlayer player = createSurvivalPlayer(level, "t6b_visitor", pos.add(4.0, 0.0, 0.0));
        ShenliuBossEntity shenliu = PenglaiEntities.SHENLIU_SHENGYAO.get().create(level);
        helper.assertTrue(shenliu != null, "Failed to create ShenliuBossEntity");
        shenliu.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        level.addFreshEntity(shenliu);

        assertClose(helper, shenliu.getMaxHealth(), 1150.0, 0.01, "Shenliu MaxHP must be 1150");
        helper.assertTrue(shenliu.getMaxHealth() > ZhenlongBossEntity.P1_MAX_HP + ZhenlongBossEntity.P2_MAX_HP,
                "Shenliu HP (1150) must strictly exceed Zhenlong P1+P2 (980)");
        assertClose(helper, shenliu.getAttributeValue(Attributes.ATTACK_DAMAGE), 31.0, 0.01, "Shenliu ATK must be 31.0");

        helper.runAfterDelay(20, () -> {
            try {
                // 未挑衅不主动攻击
                helper.assertTrue(shenliu.getTarget() == null, "Unprovoked Shenliu must remain neutral");

                // 单次轻伤 (<38) 不激怒
                boolean firstHit = shenliu.hurt(level.damageSources().playerAttack(player), 15.0F);
                helper.assertFalse(firstHit, "Single light hit (<38) must warn without enraging Shenliu");
                helper.assertTrue(shenliu.getTarget() == null, "Shenliu must still be neutral after 1 light hit");
                assertClose(helper, shenliu.getHealth(), 1150.0, 0.01, "Shenliu HP untouched on warning hit");

                // 连续第 2 次攻击激怒
                shenliu.invulnerableTime = 0;
                boolean secondHit = shenliu.hurt(level.damageSources().playerAttack(player), 15.0F);
                helper.assertTrue(secondHit, "Second hit must provoke and damage Shenliu");
                helper.assertTrue(shenliu.getTarget() == player, "Shenliu must target provoking player on 2nd hit");
                helper.assertTrue(shenliu.getHealth() < 1150.0F, "Provoked Shenliu must take damage");

                // 另测单次重击 >=38 立即激怒
                ShenliuBossEntity shenliu2 = PenglaiEntities.SHENLIU_SHENGYAO.get().create(level);
                helper.assertTrue(shenliu2 != null, "Failed to create second Shenliu");
                shenliu2.moveTo(pos.x + 2.0, pos.y, pos.z + 2.0, 0.0F, 0.0F);
                level.addFreshEntity(shenliu2);
                boolean heavyHit = shenliu2.hurt(level.damageSources().playerAttack(player), 40.0F);
                helper.assertTrue(heavyHit && shenliu2.getTarget() == player, "Heavy hit >=38 must enrage immediately");
                shenliu2.discard();

                helper.succeed();
            } finally {
                if (!shenliu.isRemoved()) {
                    shenliu.discard();
                }
                removeTestPlayer(player);
            }
        });
    }

    // =========================================================================
    // T6C: 无殇【万法不侵】90%法免、物理/概念穿透与破防窗口
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t6c_wushang", timeoutTicks = 80)
    public static void t6cWushangWardAndBreak(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 1.0, 7.5));
        ServerPlayer player = createSurvivalPlayer(level, "t6c_challenger", pos.add(3.0, 0.0, 0.0));
        WushangBossEntity wushang = PenglaiEntities.WUSHANG_SHENGYAO.get().create(level);
        try {
            helper.assertTrue(wushang != null, "Failed to create WushangBossEntity");
            wushang.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
            level.addFreshEntity(wushang);
            assertClose(helper, wushang.getMaxHealth(), 520.0, 0.01, "Wushang MaxHP");
            helper.assertFalse(wushang.isWardBroken(), "Wushang ward should start active");

            // 1. 常规 MAGIC 减伤 90% 且反震施法者
            float hpBeforeMagic = wushang.getHealth();
            float playerHpBefore = player.getHealth();
            wushang.hurt(level.damageSources().source(DamageTypes.INDIRECT_MAGIC, player, player), 20.0F);
            float magicLoss = hpBeforeMagic - wushang.getHealth();
            helper.assertTrue(magicLoss <= 2.05F, "Regular magic damage should be reduced by 90%, actual loss=" + magicLoss);
            helper.assertTrue(player.getHealth() < playerHpBefore, "Wushang ward should reflect damage onto magic caster");

            // 2. 概念仙术 SONIC_BOOM 100% 穿透
            wushang.invulnerableTime = 0;
            float hpBeforeConcept = wushang.getHealth();
            wushang.hurt(level.damageSources().source(DamageTypes.SONIC_BOOM, player, player), 30.0F);
            float conceptLoss = hpBeforeConcept - wushang.getHealth();
            assertClose(helper, conceptLoss, 30.0, 0.5, "Concept SONIC_BOOM must penetrate Wushang ward fully");

            // 3. PLAYER_ATTACK 穿透并累计 >=90 触发破防窗口
            for (int i = 0; i < 3; i++) {
                wushang.invulnerableTime = 0;
                float before = wushang.getHealth();
                wushang.hurt(level.damageSources().playerAttack(player), 35.0F);
                helper.assertTrue(before - wushang.getHealth() > 5.0F, "Physical player attack must penetrate ward");
            }
            helper.assertTrue(wushang.isWardBroken(), "Accumulating >=90 physical damage must trigger isWardBroken()");

            // 4. 破防窗口内常规 MAGIC 享 +20% 易伤
            wushang.invulnerableTime = 0;
            float hpBeforeBrokenMagic = wushang.getHealth();
            wushang.hurt(level.damageSources().source(DamageTypes.MAGIC, player, player), 20.0F);
            float brokenMagicLoss = hpBeforeBrokenMagic - wushang.getHealth();
            assertClose(helper, brokenMagicLoss, 24.0, 0.5, "Broken ward must take 1.2x magic damage");

            helper.succeed();
        } finally {
            if (wushang != null && !wushang.isRemoved()) {
                wushang.discard();
            }
            removeTestPlayer(player);
        }
    }

    // =========================================================================
    // T6D: 柔化活炼（前摇 -> 锁血 >=2 HP -> 回血 >=50% 或临阵破境炸炉脱困 + 45s 免疫）
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t6d_refining", timeoutTicks = 120)
    public static void t6dSoftenedLiveRefining(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 2.0, 7.5));
        ServerPlayer victim1 = createSurvivalPlayer(level, "t6d_victim1", pos);
        ServerPlayer victim2 = createSurvivalPlayer(level, "t6d_victim2", pos.add(4.0, 0.0, 0.0));
        WushangBossEntity caster = PenglaiEntities.WUSHANG_SHENGYAO.get().create(level);
        WushangBossEntity caster2 = PenglaiEntities.WUSHANG_SHENGYAO.get().create(level);
        helper.assertTrue(caster != null && caster2 != null, "Failed to create refining casters");

        caster.moveTo(pos.x + 2.0, pos.y, pos.z, 0.0F, 0.0F);
        caster.setNoAi(true);
        level.addFreshEntity(caster);

        caster2.moveTo(pos.x + 6.0, pos.y, pos.z, 0.0F, 0.0F);
        caster2.setNoAi(true);
        level.addFreshEntity(caster2);

        // 驱动模拟玩家的 ServerPlayer.doTick()，让真实 PlayerTickEvent.Post 每刻推进活炼状态机
        boolean[] finished = {false};
        helper.onEachTick(() -> {
            if (finished[0]) {
                return;
            }
            if (victim1.isAlive()) {
                victim1.doTick();
            }
            if (victim2.isAlive()) {
                victim2.doTick();
            }
        });

        // 场景 1: victim1 <15% HP 触发活炼 -> 保护期锁血 >=2 HP -> 回春玉露丹拉过 50% 炸炉脱困 + 45s 免疫
        CultivationService.setStage(victim1, CultivationStage.DAOGONG_HEART.index()); // 21 MaxHP
        victim1.getFoodData().setFoodLevel(14);
        victim1.getFoodData().setSaturation(0.0F);
        victim1.setHealth(2.5F); // 11.9% < 15%
        boolean started1 = RefiningManager.tryStartRefining(caster, victim1, RefiningState.Tier.SAINT, RefiningState.Style.LOTUS_BUD, 23);
        helper.assertTrue(started1, "Refining should start when victim <15% HP");
        helper.assertFalse(RefiningManager.isPlayerInActivePrison(victim1.getUUID()), "Should be in TELEGRAPH before 24 ticks");

        // 场景 2: victim2 <15% HP 触发活炼（怪等价 stage=4），随后临阵破境至 stage=5 炸炉脱困
        CultivationService.setStage(victim2, CultivationStage.LUNHAI_BIAN.index()); // stage 4, 20 MaxHP
        victim2.getFoodData().setFoodLevel(14);
        victim2.getFoodData().setSaturation(0.0F);
        victim2.setHealth(2.5F); // 12.5% < 15%
        boolean started2 = RefiningManager.tryStartRefining(caster2, victim2, RefiningState.Tier.MINOR, RefiningState.Style.FURNACE, 4);
        helper.assertTrue(started2, "Second refining session should start");

        helper.runAfterDelay(RefiningState.TELEGRAPH_TICKS + 4, () -> {
            boolean keepAlive = false;
            try {
                // 已进入 IMPRISON_PROTECT 阶段
                helper.assertTrue(RefiningManager.isPlayerInActivePrison(victim1.getUUID()), "Victim1 should be in active prison");
                helper.assertTrue(RefiningManager.isPlayerInActivePrison(victim2.getUUID()), "Victim2 should be in active prison");

                // 保护期测试锁血 >= 2.0 HP
                victim1.hurt(level.damageSources().magic(), 10.0F);
                helper.assertTrue(victim1.getHealth() >= RefiningState.PROTECT_MIN_HP - 1e-4F,
                        "IMPRISON_PROTECT must clamp HP >= 2.0, actual=" + victim1.getHealth());

                // victim1 吞服回春玉露丹把血量拉过 50%
                ItemStack pill = new ItemStack(PenglaiPillItems.REJUVENATION_JADE_PILL.get());
                pill.getItem().finishUsingItem(pill, level, victim1);
                helper.assertTrue(victim1.getHealth() >= victim1.getMaxHealth() * 0.50F, "Victim1 HP should exceed 50%");

                // victim2 临阵破境 (stage 4 -> 5 > casterEquivalentStage=4)
                float caster2HpBefore = caster2.getHealth();
                CultivationService.setStage(victim2, CultivationStage.DAOGONG_HEART.index());
                RefiningManager.onPlayerBreakthrough(victim2, CultivationStage.DAOGONG_HEART);
                helper.assertFalse(RefiningManager.isPlayerInActivePrison(victim2.getUUID()),
                        "Mid-combat breakthrough must immediately break free from refining");
                helper.assertTrue(caster2.getHealth() < caster2HpBefore,
                        "Breakthrough escape must deal backlash damage to caster");
                helper.assertTrue(RefiningManager.isCasterStunned(caster2),
                        "Breakthrough escape must stun caster");

                keepAlive = true;
                helper.runAfterDelay(3, () -> {
                    try {
                        helper.assertFalse(RefiningManager.isPlayerInActivePrison(victim1.getUUID()),
                                "Healing >=50% HP must break free from refining");
                        helper.assertTrue(RefiningManager.isCasterStunned(caster),
                                "Healing escape must stun caster");

                        // 脱困后 45s (900 ticks) 免疫再次受炼
                        victim1.setHealth(2.0F);
                        boolean reStart = RefiningManager.tryStartRefining(caster2, victim1, RefiningState.Tier.SAINT, RefiningState.Style.FURNACE, 23);
                        helper.assertFalse(reStart, "Player must be immune to live refining for 45s after escaping");
                        helper.succeed();
                    } finally {
                        finished[0] = true;
                        if (!caster.isRemoved()) caster.discard();
                        if (!caster2.isRemoved()) caster2.discard();
                        removeTestPlayer(victim1);
                        removeTestPlayer(victim2);
                    }
                });
            } finally {
                if (!keepAlive) {
                    finished[0] = true;
                    if (!caster.isRemoved()) caster.discard();
                    if (!caster2.isRemoved()) caster2.discard();
                    removeTestPlayer(victim1);
                    removeTestPlayer(victim2);
                }
            }
        });
    }

    // =========================================================================
    // T7A: 仙三九天紫霄神雷渡劫成功（含虚神术献祭保底 -> 晋升 XIANTAI_3）
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t7a_tribulation_pass", timeoutTicks = 840)
    public static void t7aTribulationSuccessWithSacrifice(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 2.0, 7.5));
        ServerPlayer player = createSurvivalPlayer(level, "t7a_ascender", pos);

        CultivationService.setStage(player, CultivationStage.XIANTAI_2.index());
        CultivationData data = PenglaiAttachments.get(player);
        data.setExp(CultivationStage.XIANTAI_2.requiredExp());
        data.setBoundSaintId("zhenlong");
        CultivationService.addLearnedArt(player, PenglaiArtRegistry.DINGXIAN_SHU);

        // 确认非蓬莱维度生产入口必须拒绝
        if (!level.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            helper.assertFalse(TribulationManager.startTribulation(player),
                    "Production startTribulation must reject non-Penglai dimension");
        }

        // 启动渡劫（存在蓬莱维度则走真实蓬莱维度；GameTestServer 平坦环境走专测入口）
        ServerLevel penglaiLevel = level.getServer().getLevel(PenglaiDimensions.PENGLAI_LEVEL);
        boolean started;
        if (penglaiLevel != null) {
            player.teleportTo(penglaiLevel, 0.5, 130.0, 0.5, 0.0F, 0.0F);
            CultivationService.refreshEnvironmentAndModifiers(player);
            started = TribulationManager.startTribulation(player);
        } else {
            started = TribulationManager.startTribulationForGameTest(player);
        }
        helper.assertTrue(started && TribulationManager.isInTribulation(player.getUUID()),
                "Tribulation must start cleanly");

        // 模拟玩家准备丹药与护道操作：前 6 波满状态抗雷，第 7 波前触发献祭保底扛过 7~9 灭仙绝雷
        for (int t = 50; t <= 470; t += 80) {
            helper.runAfterDelay(t, () -> {
                if (player.isAlive()) {
                    player.setHealth(player.getMaxHealth());
                }
            });
        }

        // 第 7 波（tick 540）前压血至残血并手动触发虚神术献祭仙二圣药
        helper.runAfterDelay(525, () -> {
            try {
                player.setHealth(6.0F);
                boolean sacrificed = TribulationManager.trySacrificeBoundSaint(player);
                helper.assertTrue(sacrificed, "trySacrificeBoundSaint must succeed during tribulation");
                TribulationManager.TribulationSession session = TribulationManager.getSession(player.getUUID());
                helper.assertTrue(session != null && session.hasSacrificed(), "Session must record sacrifice");
                helper.assertTrue(PenglaiAttachments.get(player).boundSaintId().isEmpty(), "Bound saint must be consumed");
                assertClose(helper, player.getHealth(), player.getMaxHealth(), 0.01, "Sacrifice must restore full HP");
                helper.assertTrue(player.getAbsorptionAmount() >= 24.0F - 0.01F,
                        "Sacrifice must grant 24 HP golden shield, actual=" + player.getAbsorptionAmount());
            } catch (RuntimeException e) {
                removeTestPlayer(player);
                throw e;
            }
        });

        // 9 波结束（ASCEND_END_TICK = 740）后断言晋升仙三
        helper.runAfterDelay(755, () -> {
            try {
                helper.assertFalse(TribulationManager.isInTribulation(player.getUUID()), "Tribulation should conclude");
                helper.assertTrue(player.isAlive(), "Ascender with sacrifice ward must survive all 9 waves");
                CultivationData endData = PenglaiAttachments.get(player);
                helper.assertValueEqual(endData.stage(), CultivationStage.XIANTAI_3, "Must ascend to XIANTAI_3");
                helper.assertValueEqual(endData.exp(), 0, "Xiantai-3 exp should be 0");
                assertClose(helper, player.getAttributeValue(Attributes.MAX_HEALTH), 48.0, 0.01, "Xiantai-3 24 hearts (48 HP)");
                helper.succeed();
            } finally {
                removeTestPlayer(player);
            }
        });
    }

    // =========================================================================
    // T7B: 仙三渡劫失败明确跌落 XIANTAI_1（含天雷劈死不崩服、防掉装重生还原、出界血量钳制）
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t7b_tribulation_fail", timeoutTicks = 160)
    public static void t7bTribulationFailureDropsToXiantai1(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 2.0, 7.5));
        ServerPlayer fleePlayer = createSurvivalPlayer(level, "t7b_flee", pos);
        ServerPlayer strikeDeathPlayer = createSurvivalPlayer(level, "t7b_struck", pos.add(0.0, 0.0, 60.0));
        boolean scheduled = false;
        try {
            // 玩家 1：出界失败（验证存活态血量安全钳制不死循环 + 虚弱拦截突破）
            setupXiantai2PlayerForFail(fleePlayer);
            // 玩家 2：压低至 2 HP 吃真实第 1 道紫霄神雷（tick 60）被劈死，实测 0 CME 崩服 + 地面 0 掉装 + 重生 100% 还原装备与术法
            setupXiantai2PlayerForFail(strikeDeathPlayer);
            strikeDeathPlayer.getFoodData().setFoodLevel(14);
            strikeDeathPlayer.getFoodData().setSaturation(0.0F);
            strikeDeathPlayer.setHealth(2.0F);

            CultivationData fd = PenglaiAttachments.get(fleePlayer);
            helper.assertTrue(TribulationManager.startTribulationForGameTest(fleePlayer),
                    "Flee test tribulation start (stage=" + fd.stage() + ", exp=" + fd.exp()
                            + ", weak=" + fd.tribulationWeaknessTicks() + ", sky=" + level.canSeeSky(fleePlayer.blockPosition())
                            + ", pos=" + fleePlayer.blockPosition() + ")");
            helper.assertTrue(TribulationManager.startTribulationForGameTest(strikeDeathPlayer),
                    "Strike-death test tribulation start (sky=" + level.canSeeSky(strikeDeathPlayer.blockPosition()) + ")");

            // 将 fleePlayer 移出 32 格雷域，等待 > 60 ticks 同时覆盖第 1 道雷击（tick 60）与出界判定（tick 61）
            fleePlayer.setPos(pos.x + 45.0, pos.y, pos.z);

            scheduled = true;
            helper.runAfterDelay(70, () -> {
                ServerPlayer respawned = null;
                try {
                    // 1. 校验被真实劫雷劈死：服务端未抛 CME 崩溃、无死亡复活死循环、地面 0 掉落实体、重生 100% 还原装备
                    helper.assertFalse(TribulationManager.isInTribulation(strikeDeathPlayer.getUUID()),
                            "Lightning death must conclude tribulation cleanly");
                    helper.assertTrue(strikeDeathPlayer.isDeadOrDying(),
                            "Struck player must stay dead without health-clamp revive loop");
                    List<ItemEntity> droppedGear = level.getEntitiesOfClass(
                            ItemEntity.class, new AABB(strikeDeathPlayer.blockPosition()).inflate(6.0));
                    helper.assertTrue(droppedGear.isEmpty(),
                            "Tribulation death must not drop gear onto ground, found=" + droppedGear.size());

                    respawned = level.getServer().getPlayerList().respawn(
                            strikeDeathPlayer, false, net.minecraft.world.entity.Entity.RemovalReason.KILLED);
                    assertFailurePenaltyPreservesGearAndArts(helper, respawned, true);

                    // 2. 校验存活态出界失败：血量安全钳制到 <= 30.0、20 分钟虚弱阻断突破、装备术法 100% 保留
                    helper.assertFalse(TribulationManager.isInTribulation(fleePlayer.getUUID()), "Out-of-bounds must end tribulation");
                    helper.assertTrue(fleePlayer.isAlive(), "Flee player must remain alive with safely clamped HP");
                    assertFailurePenaltyPreservesGearAndArts(helper, fleePlayer, true);

                    CultivationData data = PenglaiAttachments.get(fleePlayer);
                    data.setExp(CultivationStage.XIANTAI_1.requiredExp());
                    CultivationService.attemptBreakthrough(fleePlayer);
                    helper.assertValueEqual(data.stage(), CultivationStage.XIANTAI_1,
                            "Breakthrough must be blocked while tribulation weakness is active");

                    helper.succeed();
                } finally {
                    removeTestPlayer(fleePlayer);
                    removeTestPlayer(respawned != null ? respawned : strikeDeathPlayer);
                }
            });
        } finally {
            if (!scheduled) {
                removeTestPlayer(fleePlayer);
                removeTestPlayer(strikeDeathPlayer);
            }
        }
    }

    private static void setupXiantai2PlayerForFail(ServerPlayer player) {
        CultivationService.setStage(player, CultivationStage.XIANTAI_2.index());
        CultivationData data = PenglaiAttachments.get(player);
        data.setExp(CultivationStage.XIANTAI_2.requiredExp());
        data.setBoundSaintId("");
        CultivationService.addLearnedArt(player, PenglaiArtRegistry.YULEI_SHU);
        CultivationService.addLearnedArt(player, PenglaiArtRegistry.DOUZHAN_SHENGFA);
        CultivationService.addLearnedArt(player, PenglaiArtRegistry.DINGXIAN_SHU);
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get()));
        player.setHealth(player.getMaxHealth()); // 44.0 HP
    }

    private static void assertFailurePenaltyPreservesGearAndArts(GameTestHelper helper, ServerPlayer player, boolean checkLiveHealthClamp) {
        CultivationData data = PenglaiAttachments.get(player);
        helper.assertValueEqual(data.stage(), CultivationStage.XIANTAI_1, "Tribulation failure must drop to XIANTAI_1");
        helper.assertValueEqual(data.exp(), 0, "Tribulation failure must zero exp");
        helper.assertTrue(
                data.tribulationWeaknessTicks() >= CultivationService.TRIBULATION_WEAKNESS_DURATION_TICKS - 100
                        && data.tribulationWeaknessTicks() <= CultivationService.TRIBULATION_WEAKNESS_DURATION_TICKS,
                "Tribulation failure must apply 20-minute (24000t) weakness, actual=" + data.tribulationWeaknessTicks()
        );
        // 仙一基础 20 + 20 = 40 MaxHP，虚弱 -25% => 30.0 MaxHP
        assertClose(helper, player.getMaxHealth(), 30.0, 0.01, "Weakened Xiantai-1 MaxHP should be 30.0");
        if (checkLiveHealthClamp) {
            helper.assertTrue(player.getHealth() > 0.0F && player.getHealth() <= player.getMaxHealth() + 1e-4F,
                    "Live player HP must be safely clamped to <= 30.0, actual=" + player.getHealth());
        }
        // 装备与已学术法 100% 保留
        helper.assertTrue(player.getMainHandItem().is(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get()),
                "Equipped immortal weapon must be 100% preserved on failure");
        helper.assertTrue(data.learnedArts().contains(PenglaiArtRegistry.YULEI_SHU)
                        && data.learnedArts().contains(PenglaiArtRegistry.DOUZHAN_SHENGFA)
                        && data.learnedArts().contains(PenglaiArtRegistry.DINGXIAN_SHU),
                "Learned arts must be 100% preserved on failure");
    }

    // =========================================================================
    // T8: 蓬莱三环几何、灵气径向衰减、核心地标群系与数据包注册表完整校验
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t8_worldgen_registries", timeoutTicks = 60)
    public static void t8PenglaiRingGeometryAndRegistries(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();

        // 1. 维度类型、12 群系、18 结构集全部注册到动态注册表
        var dimTypes = access.registryOrThrow(net.minecraft.core.registries.Registries.DIMENSION_TYPE);
        helper.assertTrue(dimTypes.containsKey(Penglai.id("penglai")), "DimensionType penglai:penglai must be registered");

        var biomes = access.registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
        long penglaiBiomeCount = biomes.keySet().stream().filter(id -> Penglai.MODID.equals(id.getNamespace())).count();
        helper.assertValueEqual((int) penglaiBiomeCount, 12, "Registered Penglai biome count");

        var structureSets = access.registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE_SET);
        long penglaiStructSetCount = structureSets.keySet().stream().filter(id -> Penglai.MODID.equals(id.getNamespace())).count();
        helper.assertValueEqual((int) penglaiStructSetCount, 18, "Registered Penglai structure_set count");
        helper.assertTrue(structureSets.containsKey(Penglai.id("immortal_palace")), "immortal_palace structure_set missing");
        helper.assertTrue(structureSets.containsKey(Penglai.id("transcendence_pool")), "transcendence_pool structure_set missing");
        helper.assertTrue(structureSets.containsKey(Penglai.id("herb_garden")), "herb_garden structure_set missing");
        helper.assertTrue(structureSets.containsKey(Penglai.id("jade_cloud_altar")), "jade_cloud_altar structure_set missing");

        // 2. 三环分区与灵气浓度径向单调递减校验
        helper.assertTrue(PenglaiRingGeometry.getRingZone(0, 0) == PenglaiRingGeometry.RingZone.CORE_ISLE, "Origin must be CORE_ISLE");
        helper.assertTrue(PenglaiRingGeometry.getRingZone(560, 0) == PenglaiRingGeometry.RingZone.INNER_SEA, "r=560 must be INNER_SEA");
        helper.assertTrue(PenglaiRingGeometry.getRingZone(1100, 0) == PenglaiRingGeometry.RingZone.INNER_RING, "r=1100 must be INNER_RING");
        helper.assertTrue(PenglaiRingGeometry.getRingZone(1760, 0) == PenglaiRingGeometry.RingZone.OUTER_SEA, "r=1760 must be OUTER_SEA");
        helper.assertTrue(PenglaiRingGeometry.getRingZone(2400, 96) == PenglaiRingGeometry.RingZone.OUTER_RING, "Default spawn must be OUTER_RING");
        helper.assertTrue(PenglaiRingGeometry.getRingZone(3200, 0) == PenglaiRingGeometry.RingZone.ENDLESS_SEA, "r=3200 must be ENDLESS_SEA");

        double dCore = PenglaiRingGeometry.getSpiritDensity(0, 0);
        double dInner = PenglaiRingGeometry.getSpiritDensity(1100, 0);
        double dOuter = PenglaiRingGeometry.getSpiritDensity(2400, 96);
        double dSea = PenglaiRingGeometry.getSpiritDensity(3200, 0);
        assertClose(helper, dCore, 1.0, 1e-6, "Core center spirit density");
        helper.assertTrue(dCore > dInner && dInner > dOuter && dOuter > dSea,
                "Spirit density must decrease radially: " + dCore + " > " + dInner + " > " + dOuter + " > " + dSea);

        // 3. 四大地标平台高度与群系归属
        assertClose(helper, PenglaiRingGeometry.sampleSurfaceHeight(PenglaiRingGeometry.POOL_CENTER_X, PenglaiRingGeometry.POOL_CENTER_Z),
                PenglaiRingGeometry.POOL_PLATFORM_Y, 0.01, "Pool platform height");
        assertClose(helper, PenglaiRingGeometry.sampleSurfaceHeight(PenglaiRingGeometry.PALACE_CENTER_X, PenglaiRingGeometry.PALACE_CENTER_Z),
                PenglaiRingGeometry.PALACE_PLATFORM_Y, 0.01, "Palace platform height");
        assertClose(helper, PenglaiRingGeometry.sampleSurfaceHeight(PenglaiRingGeometry.ALTAR_CENTER_X, PenglaiRingGeometry.ALTAR_CENTER_Z),
                PenglaiRingGeometry.ALTAR_PLATFORM_Y, 0.01, "Altar platform height");
        assertClose(helper, PenglaiRingGeometry.sampleSurfaceHeight(PenglaiRingGeometry.DEFAULT_SPAWN_X, PenglaiRingGeometry.DEFAULT_SPAWN_Z),
                68.0, 0.01, "Default spawn platform height");
        helper.assertValueEqual(PenglaiRingGeometry.sampleBiomeIndex(PenglaiRingGeometry.POOL_CENTER_X, PenglaiRingGeometry.POOL_CENTER_Z),
                PenglaiRingGeometry.BIOME_CORE_TRANSCENDENCE_POOL, "Pool center biome");
        helper.assertValueEqual(PenglaiRingGeometry.sampleBiomeIndex(PenglaiRingGeometry.PALACE_CENTER_X, PenglaiRingGeometry.PALACE_CENTER_Z),
                PenglaiRingGeometry.BIOME_CORE_IMMORTAL_PALACE, "Palace center biome");

        helper.succeed();
    }

    private static Zombie spawnTargetDummy(ServerLevel level, Vec3 pos, double maxHp, boolean zeroArmor) {
        Zombie z = new Zombie(level);
        z.setPos(pos.x, pos.y, pos.z);
        z.setNoAi(true);
        z.setPersistenceRequired();
        var hpAttr = z.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(maxHp);
        }
        if (zeroArmor) {
            var armorAttr = z.getAttribute(Attributes.ARMOR);
            if (armorAttr != null) {
                armorAttr.setBaseValue(0.0);
            }
        }
        z.setHealth((float) maxHp);
        level.addFreshEntity(z);
        return z;
    }

    private static void layFlatFloor(GameTestHelper helper, int minX, int maxX, int minZ, int maxZ, int y) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                helper.setBlock(new BlockPos(x, y, z), Blocks.STONE_BRICKS);
            }
        }
    }

    private static void face(ServerPlayer player, float yaw, float pitch) {
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
        player.yRotO = yaw;
        player.xRotO = pitch;
    }

    // =========================================================================
    // T9A: 锥形软锁敌（排除和平神柳）与 A 类无目标保护（绝不白进 CD）
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t9a_targeting_cone", timeoutTicks = 100)
    public static void t9aConeSoftLockAndNoTargetGuard(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        layFlatFloor(helper, 0, 14, 0, 14, 1);
        Vec3 playerPos = helper.absoluteVec(new Vec3(7.5, 2.0, 2.5));
        ServerPlayer player = createSurvivalPlayer(level, "t9a_caster", playerPos);
        Zombie zombie = null;
        ShenliuBossEntity willow = null;
        try {
            CultivationService.setStage(player, CultivationStage.XIANTAI_3.index());
            face(player, 0.0F, 0.0F); // 面朝 +Z，右侧为 -X

            zombie = spawnTargetDummy(level, playerPos.add(-1.74, 0.0, 9.85), 400.0, true);
            willow = PenglaiEntities.SHENLIU_SHENGYAO.get().create(level);
            helper.assertTrue(willow != null, "Failed to create ShenliuBossEntity");
            willow.setPos(playerPos.x - 2.08, playerPos.y, playerPos.z + 9.78);
            willow.setNoAi(true);
            level.addFreshEntity(willow);

            // 1. 断言精准锁定僵尸，绝不误吸和平态神柳
            LivingEntity resolved = ArtTargetResolver.resolveTargetEntity(player, 24.0, 16.0);
            helper.assertTrue(resolved == zombie,
                    "Expected soft-lock to pick zombie, got=" + (resolved == null ? "null" : resolved.getType()));

            // 2. 依次施放 yulei_shu / guangri_chuanyun / dingxian_shu
            CultivationData data = PenglaiAttachments.get(player);
            CultivationService.addLearnedArt(player, PenglaiArtRegistry.YULEI_SHU);
            data.setEquippedArt(0, PenglaiArtRegistry.YULEI_SHU);
            float hp0 = zombie.getHealth();
            ArtExecutionHandler.castSlot(player, 0);
            helper.assertTrue(zombie.getHealth() < hp0, "yulei_shu must hit cone-locked zombie");

            zombie.invulnerableTime = 0;
            float hp1 = zombie.getHealth();
            ItemStack sword = new ItemStack(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get());
            sword.set(PenglaiArtDataComponents.WEAPON_ART.get(), new WeaponArtComponent(Penglai.id("guangri_chuanyun"), 0));
            player.setItemSlot(EquipmentSlot.MAINHAND, sword);
            ArtPlayerState state = PenglaiArtEntities.getState(player);
            state.setWeaponArtCooldownTicks(0);
            boolean guangriOk = ArtExecutionHandler.castWeaponArt(player, sword);
            helper.assertTrue(guangriOk && zombie.getHealth() < hp1, "guangri_chuanyun must hit cone-locked zombie");

            CultivationService.addLearnedArt(player, PenglaiArtRegistry.DINGXIAN_SHU);
            data.setEquippedArt(1, PenglaiArtRegistry.DINGXIAN_SHU);
            data.setSlotCooldown(1, 0, 0);
            ArtExecutionHandler.castSlot(player, 1);
            helper.assertTrue(zombie.getPersistentData().getLong(ArtDamageHelper.TAG_FREEZE_UNTIL) > level.getGameTime(),
                    "dingxian_shu must freeze cone-locked zombie");

            // 2b. 在和平态神柳近旁对僵尸施放碧海潮生曲（7m 牵引 AoE），断言僵尸受伤且神柳零掉血/零位移/未激怒
            zombie.invulnerableTime = 0;
            float hp2 = zombie.getHealth();
            Vec3 willowBefore = willow.position();
            ResourceLocation bihai = Penglai.id("bihai_chaosheng");
            CultivationService.addLearnedArt(player, bihai);
            data.setEquippedArt(2, bihai);
            data.setSlotCooldown(2, 0, 0);
            ArtExecutionHandler.castSlot(player, 2);
            helper.assertTrue(zombie.getHealth() < hp2, "bihai_chaosheng must hit nearby zombie");
            helper.assertTrue(!willow.isEnraged()
                    && willow.getHealth() >= willow.getMaxHealth() - 0.01F
                    && willow.position().distanceToSqr(willowBefore) < 1.0E-4
                    && willow.getDeltaMovement().lengthSqr() < 1.0E-4,
                    "Calm Shenliu next to AoE pull must suffer zero damage, zero knockback, and remain calm");

            // 3. 清除僵尸并转向背对神柳，施放斩仙飞刀绝不白进 CD 且神柳无伤未激怒
            zombie.discard();
            zombie = null;
            face(player, 180.0F, 0.0F);
            ResourceLocation zhanxian = Penglai.id("zhanxian_feidao");
            CultivationService.addLearnedArt(player, zhanxian);
            data.setEquippedArt(0, zhanxian);
            data.setSlotCooldown(0, 0, 0);
            ArtExecutionHandler.castSlot(player, 0);
            helper.assertValueEqual(data.slotCooldownTicks(0), 0, "No-target zhanxian_feidao must not enter cooldown");
            helper.assertTrue(!willow.isEnraged() && willow.getHealth() >= willow.getMaxHealth() - 0.01F,
                    "Calm Shenliu must remain unharmed and unenraged");

            helper.succeed();
        } finally {
            if (zombie != null) zombie.discard();
            if (willow != null) willow.discard();
            removeTestPlayer(player);
        }
    }

    // =========================================================================
    // T9B: 仰视天空时地面技能贴地降落并吸附敌人
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t9b_targeting_ground", timeoutTicks = 100)
    public static void t9bElevatedSkyAimGroundSnap(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        layFlatFloor(helper, 0, 14, 0, 14, 1);
        Vec3 playerPos = helper.absoluteVec(new Vec3(7.5, 2.0, 3.5));
        Vec3 zombiePos = helper.absoluteVec(new Vec3(10.0, 2.0, 11.5));
        ServerPlayer player = createSurvivalPlayer(level, "t9b_caster", playerPos);
        Zombie zombie = spawnTargetDummy(level, zombiePos, 300.0, true);
        boolean scheduled = false;
        try {
            CultivationService.setStage(player, CultivationStage.HUALONG_9.index());
            face(player, 0.0F, -22.0F); // 抬头望天

            Vec3 groundPoint = ArtTargetResolver.resolveGroundTargetPoint(player, 24.0, 5.5, 16.0);
            helper.assertTrue(Math.abs(groundPoint.y - zombiePos.y) <= 1.2,
                    "Sky-aimed ground point must stay near ground Y, got=" + groundPoint.y + " expected=" + zombiePos.y);
            double distXZ = Math.hypot(groundPoint.x - zombiePos.x, groundPoint.z - zombiePos.z);
            helper.assertTrue(distXZ <= 1.5,
                    "Ground point must snap to nearby zombie, distXZ=" + distXZ);

            CultivationData data = PenglaiAttachments.get(player);
            ResourceLocation chiyan = Penglai.id("chiyan_liuxing");
            CultivationService.addLearnedArt(player, PenglaiArtRegistry.LIANGYI_SWORD_ARRAY);
            CultivationService.addLearnedArt(player, chiyan);
            data.setEquippedArt(0, PenglaiArtRegistry.LIANGYI_SWORD_ARRAY);
            data.setEquippedArt(1, chiyan);

            ArtExecutionHandler.castSlot(player, 0);
            ArtExecutionHandler.castSlot(player, 1);

            List<ArtEffectEntity> effects = level.getEntitiesOfClass(ArtEffectEntity.class,
                    new AABB(zombiePos, zombiePos).inflate(10.0));
            helper.assertTrue(!effects.isEmpty(), "Expected ground-snapped ArtEffectEntity to spawn");
            for (ArtEffectEntity fx : effects) {
                helper.assertTrue(Math.abs(fx.getY() - zombiePos.y) <= 1.5,
                        "Spawned effect " + fx.getEffectKind() + " must sit near ground, y=" + fx.getY());
            }

            float initialHp = zombie.getHealth();
            scheduled = true;
            helper.runAfterDelay(15, () -> {
                try {
                    helper.assertTrue(zombie.getHealth() < initialHp,
                            "Zombie must take damage from sky-aimed ground-snapped arrays");
                    helper.succeed();
                } finally {
                    zombie.discard();
                    removeTestPlayer(player);
                }
            });
        } finally {
            if (!scheduled) {
                zombie.discard();
                removeTestPlayer(player);
            }
        }
    }

    // =========================================================================
    // T9C: 投射物 SLERP 微制导与连续扫掠命中高机动横走目标
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t9c_targeting_proj", timeoutTicks = 100)
    public static void t9cProjectileHomingAndSweptHitMovingTarget(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        layFlatFloor(helper, 0, 14, 0, 14, 1);
        Vec3 playerPos = helper.absoluteVec(new Vec3(7.5, 2.0, 2.5));
        Vec3 dummyStart = helper.absoluteVec(new Vec3(7.5, 2.0, 13.5));
        ServerPlayer player = createSurvivalPlayer(level, "t9c_caster", playerPos);
        Zombie dummy = spawnTargetDummy(level, dummyStart, 400.0, true);
        boolean scheduled = false;
        try {
            CultivationService.setStage(player, CultivationStage.SIJI_4.index());
            CultivationData data = PenglaiAttachments.get(player);
            CultivationService.addLearnedArt(player, PenglaiArtRegistry.SHENHUO_JUE);
            CultivationService.addLearnedArt(player, PenglaiArtRegistry.QINGFENG_REN);
            data.setEquippedArt(0, PenglaiArtRegistry.SHENHUO_JUE);
            data.setEquippedArt(1, PenglaiArtRegistry.QINGFENG_REN);

            ItemStack sword = new ItemStack(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get());
            sword.set(PenglaiArtDataComponents.WEAPON_ART.get(), new WeaponArtComponent(PenglaiArtRegistry.JIYI_ZHAN, 0));
            player.setItemSlot(EquipmentSlot.MAINHAND, sword);

            // 故意偏准星 8° 发射神火诀
            face(player, 8.0F, 0.0F);
            ArtExecutionHandler.castSlot(player, 0);

            int[] hitWaves = new int[]{0};
            float[] lastHp = new float[]{dummy.getHealth()};
            int[] tickCounter = new int[]{0};

            for (int t = 1; t <= 50; t++) {
                helper.runAfterDelay(t, () -> {
                    if (!dummy.isAlive()) return;
                    tickCounter[0]++;
                    if (tickCounter[0] <= 24) {
                        dummy.setPos(dummy.getX() + 0.26, dummy.getY(), dummy.getZ());
                    }
                    if (dummy.getHealth() < lastHp[0] - 0.01F) {
                        hitWaves[0]++;
                        lastHp[0] = dummy.getHealth();
                    }
                });
            }

            helper.runAfterDelay(15, () -> {
                if (dummy.isAlive()) {
                    dummy.invulnerableTime = 0;
                    dummy.setPos(dummyStart.x, dummyStart.y, dummyStart.z);
                    tickCounter[0] = 0;
                    face(player, -8.0F, 0.0F);
                    ArtExecutionHandler.castSlot(player, 1);
                }
            });

            helper.runAfterDelay(30, () -> {
                if (dummy.isAlive()) {
                    dummy.invulnerableTime = 0;
                    dummy.setPos(dummyStart.x, dummyStart.y, dummyStart.z);
                    tickCounter[0] = 0;
                    face(player, 8.0F, 0.0F);
                    PenglaiArtEntities.getState(player).setWeaponArtCooldownTicks(0);
                    ArtExecutionHandler.castWeaponArt(player, sword);
                }
            });

            scheduled = true;
            helper.runAfterDelay(55, () -> {
                try {
                    helper.assertTrue(dummy.getHealth() < dummy.getMaxHealth(),
                            "Moving target must lose health to homing/swept projectiles");
                    helper.assertTrue(hitWaves[0] >= 2,
                            "Expected >= 2 separate projectile hit waves, got=" + hitWaves[0]);
                    helper.succeed();
                } finally {
                    dummy.discard();
                    removeTestPlayer(player);
                }
            });
        } finally {
            if (!scheduled) {
                dummy.discard();
                removeTestPlayer(player);
            }
        }
    }

    // =========================================================================
    // T9D: 九霄引雷诀与星河倾泻 80% 智能追敌与单目标命中上限
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t9d_targeting_domain", timeoutTicks = 180)
    public static void t9dJiuxiaoAndXingheSmartDomainStrike(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 jiuxiaoBase = helper.absoluteVec(new Vec3(7.5, 2.0, 7.5));
        Vec3 xingheBase = helper.absoluteVec(new Vec3(38.5, 2.0, 7.5));
        int xcx = ((int) Math.floor(xingheBase.x)) >> 4;
        int xcz = ((int) Math.floor(xingheBase.z)) >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setChunkForced(xcx + dx, xcz + dz, true);
            }
        }
        layFlatFloor(helper, 0, 14, 0, 14, 1);
        layFlatFloor(helper, 31, 45, 0, 14, 1);

        // 等待远端隔离点区块完成实体段加载，消除任意测试坐标下的异步区块加载竞态
        runWhenChunkEntitiesLoaded(helper, level, xcx, xcz, 25, () -> {
            ServerPlayer player = createSurvivalPlayer(level, "t9d_caster", jiuxiaoBase.add(0.0, 0.0, -5.0));
            Zombie jDummy = spawnTargetDummy(level, jiuxiaoBase, 400.0, true);
            Zombie xDummy = spawnTargetDummy(level, xingheBase, 400.0, true);
            boolean scheduled = false;
            try {
                CultivationService.setStage(player, CultivationStage.XIANTAI_3.index());
                CultivationData data = PenglaiAttachments.get(player);
                CultivationService.addLearnedArt(player, PenglaiArtRegistry.JIUXIAO_THUNDER);
                CultivationService.addLearnedArt(player, PenglaiArtRegistry.XINGHE_QINGXIE);
                data.setEquippedArt(0, PenglaiArtRegistry.JIUXIAO_THUNDER);
                data.setEquippedArt(1, PenglaiArtRegistry.XINGHE_QINGXIE);

                face(player, 0.0F, -18.0F);
                float jWaveDmg = (12.0F + 0.75F * ArtDamageHelper.getPlayerTotalAttack(player)) * ArtDamageHelper.getPlayerSpellScale(player);
                ArtExecutionHandler.castSlot(player, 0);

                player.teleportTo(level, xingheBase.x, xingheBase.y, xingheBase.z - 5.0, 0.0F, -18.0F);
                face(player, 0.0F, -18.0F);
                float xWaveDmg = (10.0F + 0.65F * ArtDamageHelper.getPlayerTotalAttack(player)) * ArtDamageHelper.getPlayerSpellScale(player);
                ArtExecutionHandler.castSlot(player, 1);

                scheduled = true;
                helper.runAfterDelay(1, () -> {
                    List<ArtEffectEntity> jClouds = level.getEntitiesOfClass(ArtEffectEntity.class,
                            new AABB(jiuxiaoBase, jiuxiaoBase).inflate(15.0), e -> "jiuxiao_cloud".equals(e.getEffectKind()));
                    helper.assertTrue(!jClouds.isEmpty(), "jiuxiao_cloud must spawn");
                    helper.assertTrue(Math.abs(jClouds.get(0).getY() - jDummy.getY()) <= 1.5,
                            "jiuxiao_cloud must stay grounded, y=" + jClouds.get(0).getY());

                    List<ArtEffectEntity> xDomes = level.getEntitiesOfClass(ArtEffectEntity.class,
                            new AABB(xingheBase, xingheBase).inflate(15.0), e -> "xinghe_dome".equals(e.getEffectKind()));
                    if (xDomes.isEmpty()) {
                        StringBuilder diag = new StringBuilder();
                        diag.append("xinghe_dome missing! slot1Cd=").append(data.slotCooldownTicks(1));
                        diag.append(" xChunkStatus=").append(level.getChunkSource().getChunkNow(xcx, xcz) != null
                                ? level.getChunkSource().getChunkNow(xcx, xcz).getFullStatus() : "null");
                        diag.append(" xEntityTicking=").append(level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(xcx, xcz)));
                        diag.append(" xDummyLoaded=").append(level.getEntity(xDummy.getId()) != null);
                        diag.append(" allArtNearXinghe=").append(level.getEntitiesOfClass(ArtEffectEntity.class,
                                new AABB(xingheBase, xingheBase).inflate(60.0)).size());
                        for (ArtEffectEntity ae : level.getEntitiesOfClass(ArtEffectEntity.class,
                                new AABB(jiuxiaoBase, jiuxiaoBase).inflate(120.0))) {
                            diag.append(" [").append(ae.getEffectKind()).append("@").append(ae.blockPosition()).append("]");
                        }
                        helper.fail(diag.toString());
                    }
                    helper.assertTrue(Math.abs(xDomes.get(0).getY() - xDummy.getY()) <= 1.5,
                            "xinghe_dome must stay grounded, y=" + xDomes.get(0).getY());
                });

                helper.runAfterDelay(95, () -> {
                    try {
                        float jLost = jDummy.getMaxHealth() - jDummy.getHealth();
                        int jHits = Math.round(jLost / Math.max(1.0F, jWaveDmg));
                        float xLost = xDummy.getMaxHealth() - xDummy.getHealth();
                        int xHits = Math.round(xLost / Math.max(1.0F, xWaveDmg));
                        helper.assertTrue(jHits >= 3 && jHits <= 5,
                                "Jiuxiao hits must be in [3,5], actual=" + jHits + " (lost=" + jLost + ", wave=" + jWaveDmg + ")");
                        helper.assertTrue(xHits >= 4 && xHits <= 6,
                                "Xinghe hits must be in [4,6], actual=" + xHits + " (lost=" + xLost + ", wave=" + xWaveDmg + ")");
                        helper.succeed();
                    } finally {
                        jDummy.discard();
                        xDummy.discard();
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dz = -1; dz <= 1; dz++) {
                                level.setChunkForced(xcx + dx, xcz + dz, false);
                            }
                        }
                        removeTestPlayer(player);
                    }
                });
            } finally {
                if (!scheduled) {
                    jDummy.discard();
                    xDummy.discard();
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            level.setChunkForced(xcx + dx, xcz + dz, false);
                        }
                    }
                    removeTestPlayer(player);
                }
            }
        });
    }

    private static void runWhenChunkEntitiesLoaded(GameTestHelper helper, ServerLevel level,
                                                   int cx, int cz, int retriesLeft, Runnable action) {
        long chunkKey = net.minecraft.world.level.ChunkPos.asLong(cx, cz);
        if (level.areEntitiesLoaded(chunkKey) || retriesLeft <= 0) {
            action.run();
            return;
        }
        helper.runAfterDelay(2, () -> runWhenChunkEntitiesLoaded(helper, level, cx, cz, retriesLeft - 1, action));
    }

    // =========================================================================
    // T9E: 非蓬莱移动状态下槽位冷却与武器神通冷却逐 tick 递减并正常归零
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t9e_art_cooldown", timeoutTicks = 80)
    public static void t9eArtCooldownTickAndSecondDecrement(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        layFlatFloor(helper, 0, 14, 0, 14, 1);
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 2.0, 5.5));
        ServerPlayer player = createSurvivalPlayer(level, "t9e_caster", pos);
        Zombie dummy = spawnTargetDummy(level, pos.add(0.0, 0.0, 5.0), 400.0, true);
        boolean scheduled = false;
        try {
            CultivationService.setStage(player, CultivationStage.SIJI_4.index());
            CultivationData data = PenglaiAttachments.get(player);
            CultivationService.addLearnedArt(player, PenglaiArtRegistry.YULEI_SHU);
            data.setEquippedArt(0, PenglaiArtRegistry.YULEI_SHU);

            ItemStack sword = new ItemStack(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get());
            sword.set(PenglaiArtDataComponents.WEAPON_ART.get(), new WeaponArtComponent(PenglaiArtRegistry.JIYI_ZHAN, 0));
            player.setItemSlot(EquipmentSlot.MAINHAND, sword);

            // 模拟移动中非蓬莱场景
            player.setDeltaMovement(0.08, 0.0, 0.0);
            face(player, 0.0F, 0.0F);

            ArtExecutionHandler.castSlot(player, 0);
            ArtPlayerState state = PenglaiArtEntities.getState(player);
            helper.assertTrue(ArtExecutionHandler.castWeaponArt(player, sword), "Initial weapon art cast must succeed");

            int cd0 = data.slotCooldownTicks(0);
            int wcd0 = state.weaponArtCooldownTicks();
            helper.assertTrue(cd0 > 0 && wcd0 > 0, "Initial cooldowns must be > 0, cd0=" + cd0 + " wcd0=" + wcd0);

            scheduled = true;
            // 驱动模拟玩家的 ServerPlayer.doTick()，与 T6/T7 测试脚手架一致
            for (int t = 1; t <= 25; t++) {
                final int step = t;
                helper.runAfterDelay(step, () -> {
                    if (!player.isAlive()) return;
                    player.doTick();
                    if (step == 1) {
                        helper.assertValueEqual(data.slotCooldownTicks(0), cd0 - 1, "Slot CD after 1 tick");
                        helper.assertValueEqual(state.weaponArtCooldownTicks(), wcd0 - 1, "Weapon art CD after 1 tick");
                    } else if (step == 21) {
                        helper.assertValueEqual(data.slotCooldownTicks(0), cd0 - 21, "Slot CD after 21 ticks");
                        helper.assertValueEqual(state.weaponArtCooldownTicks(), wcd0 - 21, "Weapon art CD after 21 ticks");
                        data.setSlotCooldown(0, 3, cd0);
                    } else if (step == 24) {
                        try {
                            helper.assertValueEqual(data.slotCooldownTicks(0), 0, "Slot CD must reach 0");
                            helper.assertValueEqual(data.slotMaxCooldownTicks(0), 0, "Slot max CD must clear to 0");
                            ArtExecutionHandler.castSlot(player, 0);
                            helper.assertTrue(data.slotCooldownTicks(0) > 0, "Slot art must be castable again after cooldown clears");
                            helper.succeed();
                        } finally {
                            dummy.discard();
                            removeTestPlayer(player);
                        }
                    }
                });
            }
        } finally {
            if (!scheduled) {
                dummy.discard();
                removeTestPlayer(player);
            }
        }
    }

    // =========================================================================
    // T9F: 多段锁敌术法（剑海悬天 / 万刃归宗）击杀首个目标后无缝切锁下一敌人
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t9f_retarg_multi", timeoutTicks = 120)
    public static void t9fMultiHitReacquiresNextEnemyOnDeath(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        layFlatFloor(helper, 0, 14, 0, 14, 1);
        Vec3 playerPos = helper.absoluteVec(new Vec3(7.5, 2.0, 2.5));
        ServerPlayer player = createSurvivalPlayer(level, "t9f_caster", playerPos);
        Zombie a1 = spawnTargetDummy(level, helper.absoluteVec(new Vec3(7.5, 2.0, 8.5)), 1.0, true);
        Zombie b1 = spawnTargetDummy(level, helper.absoluteVec(new Vec3(12.5, 2.0, 10.5)), 400.0, true);
        final Zombie[] lateDummies = new Zombie[2];
        boolean scheduled = false;
        try {
            CultivationService.setStage(player, CultivationStage.XIANTAI_3.index());
            CultivationData data = PenglaiAttachments.get(player);
            ResourceLocation jianhai = Penglai.id("jianhai_xuantian");
            CultivationService.addLearnedArt(player, jianhai);
            data.setEquippedArt(0, jianhai);
            data.setSlotCooldown(0, 0, 0);

            ItemStack sword = new ItemStack(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get());
            sword.set(PenglaiArtDataComponents.WEAPON_ART.get(), new WeaponArtComponent(Penglai.id("wanren_guizong"), 0));
            player.setItemSlot(EquipmentSlot.MAINHAND, sword);

            face(player, 0.0F, 0.0F);
            ArtExecutionHandler.castSlot(player, 0);

            scheduled = true;
            helper.runAfterDelay(20, () -> {
                helper.assertTrue(!a1.isAlive() || a1.isDeadOrDying(), "jianhai_xuantian must kill 1-HP zombie A1");
                helper.assertTrue(b1.getHealth() < b1.getMaxHealth(),
                        "jianhai_xuantian must reacquire and damage zombie B1 after A1 dies");
            });

            helper.runAfterDelay(60, () -> {
                b1.discard();
                level.getEntitiesOfClass(ArtEffectEntity.class, new AABB(playerPos, playerPos).inflate(24.0))
                        .forEach(ArtEffectEntity::discard);
                lateDummies[0] = spawnTargetDummy(level, helper.absoluteVec(new Vec3(7.5, 2.0, 8.5)), 1.0, true);
                lateDummies[1] = spawnTargetDummy(level, helper.absoluteVec(new Vec3(2.5, 2.0, 10.5)), 400.0, true);
                face(player, 0.0F, 0.0F);
                PenglaiArtEntities.getState(player).setWeaponArtCooldownTicks(0);
                helper.assertTrue(ArtExecutionHandler.castWeaponArt(player, sword), "wanren_guizong cast must succeed");
            });

            helper.runAfterDelay(82, () -> {
                try {
                    Zombie a2 = lateDummies[0];
                    Zombie b2 = lateDummies[1];
                    helper.assertTrue(a2 != null && (!a2.isAlive() || a2.isDeadOrDying()),
                            "wanren_guizong must kill 1-HP zombie A2");
                    helper.assertTrue(b2 != null && b2.getHealth() < b2.getMaxHealth(),
                            "wanren_guizong must reacquire and damage out-of-AoE zombie B2 after A2 dies");
                    helper.succeed();
                } finally {
                    a1.discard();
                    b1.discard();
                    if (lateDummies[0] != null) lateDummies[0].discard();
                    if (lateDummies[1] != null) lateDummies[1].discard();
                    removeTestPlayer(player);
                }
            });
        } finally {
            if (!scheduled) {
                a1.discard();
                b1.discard();
                removeTestPlayer(player);
            }
        }
    }

    // =========================================================================
    // T9G: 穿透追踪弹道（青风刃）与领域落雷（五雷正法）杀首个目标后立刻切锁下一敌人
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t9g_retarg_homing", timeoutTicks = 120)
    public static void t9gHomingAndDomainSwitchAfterFirstDies(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        layFlatFloor(helper, 0, 14, 0, 14, 1);
        Vec3 playerPos = helper.absoluteVec(new Vec3(7.5, 2.0, 1.5));
        ServerPlayer player = createSurvivalPlayer(level, "t9g_caster", playerPos);
        Zombie a1 = spawnTargetDummy(level, helper.absoluteVec(new Vec3(7.5, 2.0, 5.5)), 1.0, true);
        Zombie b1 = spawnTargetDummy(level, helper.absoluteVec(new Vec3(10.7, 2.0, 10.0)), 400.0, true);
        final Zombie[] lateDummies = new Zombie[2];
        boolean scheduled = false;
        try {
            CultivationService.setStage(player, CultivationStage.XIANTAI_3.index());
            CultivationData data = PenglaiAttachments.get(player);
            ResourceLocation wulei = Penglai.id("wulei_zhengfa");
            CultivationService.addLearnedArt(player, PenglaiArtRegistry.QINGFENG_REN);
            CultivationService.addLearnedArt(player, wulei);
            data.setEquippedArt(0, PenglaiArtRegistry.QINGFENG_REN);
            data.setEquippedArt(1, wulei);
            data.setSlotCooldown(0, 0, 0);
            data.setSlotCooldown(1, 0, 0);

            face(player, 0.0F, 0.0F);
            ArtExecutionHandler.castSlot(player, 0);

            scheduled = true;
            helper.runAfterDelay(15, () -> {
                helper.assertTrue(!a1.isAlive() || a1.isDeadOrDying(), "qingfeng_ren must pierce and kill zombie A1");
                helper.assertTrue(b1.getHealth() < b1.getMaxHealth(),
                        "qingfeng_ren must re-steer 35 deg after killing A1 and hit zombie B1");

                a1.discard();
                b1.discard();
                level.getEntitiesOfClass(ArtEffectEntity.class, new AABB(playerPos, playerPos).inflate(24.0))
                        .forEach(ArtEffectEntity::discard);

                lateDummies[0] = spawnTargetDummy(level, helper.absoluteVec(new Vec3(7.5, 2.0, 7.5)), 1.0, true);
                lateDummies[1] = spawnTargetDummy(level, helper.absoluteVec(new Vec3(11.5, 2.0, 10.5)), 400.0, true);
                face(player, 0.0F, 0.0F);
                ArtExecutionHandler.castSlot(player, 1);
            });

            // 第 1 波在 cast+4t(t=19) 劈死 A2，第 2 波在 cast+12t(t=27) 必须 100% 切锁劈中 B2
            helper.runAfterDelay(30, () -> {
                try {
                    Zombie a2 = lateDummies[0];
                    Zombie b2 = lateDummies[1];
                    helper.assertTrue(a2 != null && (!a2.isAlive() || a2.isDeadOrDying()),
                            "wulei_zhengfa wave 1 must kill 1-HP zombie A2");
                    helper.assertTrue(b2 != null && b2.getHealth() < b2.getMaxHealth(),
                            "wulei_zhengfa wave 2 must 100% strike living zombie B2 after A2 dies");
                    helper.succeed();
                } finally {
                    a1.discard();
                    b1.discard();
                    if (lateDummies[0] != null) lateDummies[0].discard();
                    if (lateDummies[1] != null) lateDummies[1].discard();
                    removeTestPlayer(player);
                }
            });
        } finally {
            if (!scheduled) {
                a1.discard();
                b1.discard();
                removeTestPlayer(player);
            }
        }
    }

    // =========================================================================
    // T9H: 死亡倒地态跳过与 Stage 3 宽域切锁和平保护（不误锁羊与和平态神柳）
    // =========================================================================
    @GameTest(template = "empty_test", batch = "t9h_retarg_safety", timeoutTicks = 80)
    public static void t9hFallbackSkipsDyingAndProtectsCalm(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        layFlatFloor(helper, 0, 14, 0, 14, 1);
        Vec3 playerPos = helper.absoluteVec(new Vec3(7.5, 2.0, 2.5));
        ServerPlayer player = createSurvivalPlayer(level, "t9h_caster", playerPos);
        Zombie dyingA = spawnTargetDummy(level, helper.absoluteVec(new Vec3(7.5, 2.0, 7.5)), 1.0, true);
        Zombie aliveB = spawnTargetDummy(level, helper.absoluteVec(new Vec3(12.5, 2.0, 7.5)), 400.0, true);
        Sheep sheep = net.minecraft.world.entity.EntityType.SHEEP.create(level);
        ShenliuBossEntity willow = PenglaiEntities.SHENLIU_SHENGYAO.get().create(level);
        boolean scheduled = false;
        try {
            helper.assertTrue(sheep != null && willow != null, "Failed to create sheep or willow");
            sheep.setPos(helper.absoluteVec(new Vec3(9.8, 2.0, 5.2)));
            sheep.setNoAi(true);
            level.addFreshEntity(sheep);

            willow.setPos(helper.absoluteVec(new Vec3(3.5, 2.0, 5.0)));
            willow.setNoAi(true);
            level.addFreshEntity(willow);

            // 让僵尸 A 进入 20t 死亡倒地动画但仍未被 removed 的状态
            dyingA.hurt(level.damageSources().genericKill(), 100.0F);
            helper.assertTrue(dyingA.isDeadOrDying() && !dyingA.isRemoved(),
                    "Zombie A must be deadOrDying while still present in level");

            CultivationService.setStage(player, CultivationStage.XIANTAI_3.index());
            face(player, 0.0F, 0.0F);

            LivingEntity resolved = ArtTargetResolver.resolveTargetEntity(player, 32.0, 16.0);
            helper.assertTrue(resolved == aliveB,
                    "Expected Stage 3 fallback to skip dying A, sheep, and calm Shenliu to pick zombie B, got="
                            + (resolved == null ? "null" : resolved.getType()));

            CultivationData data = PenglaiAttachments.get(player);
            CultivationService.addLearnedArt(player, PenglaiArtRegistry.DUANYIN_ZHANGUO);
            data.setEquippedArt(0, PenglaiArtRegistry.DUANYIN_ZHANGUO);
            data.setSlotCooldown(0, 0, 0);
            ArtExecutionHandler.castSlot(player, 0);

            scheduled = true;
            helper.runAfterDelay(15, () -> {
                try {
                    helper.assertTrue(aliveB.getHealth() < aliveB.getMaxHealth(),
                            "duanyin_zhanguo must hit Stage-3 locked zombie B");
                    helper.assertTrue(sheep.getHealth() >= sheep.getMaxHealth() - 0.01F,
                            "Passive sheep must suffer zero damage");
                    helper.assertTrue(!willow.isEnraged() && willow.getHealth() >= willow.getMaxHealth() - 0.01F,
                            "Calm Shenliu must remain unharmed and unenraged");
                    helper.succeed();
                } finally {
                    dyingA.discard();
                    aliveB.discard();
                    sheep.discard();
                    willow.discard();
                    removeTestPlayer(player);
                }
            });
        } finally {
            if (!scheduled) {
                dyingA.discard();
                aliveB.discard();
                if (sheep != null) sheep.discard();
                if (willow != null) willow.discard();
                removeTestPlayer(player);
            }
        }
    }
}
