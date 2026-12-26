package cn.star.penglai;

import cn.star.penglai.alchemy.AlchemyBuffData;
import cn.star.penglai.alchemy.AlchemySessionManager;
import cn.star.penglai.alchemy.PenglaiAlchemyFarmFormationModule;
import cn.star.penglai.art.ArtExecutionHandler;
import cn.star.penglai.art.PenglaiArtDataComponents;
import cn.star.penglai.art.PenglaiArtModule;
import cn.star.penglai.art.WeaponArtComponent;
import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.ore.PenglaiOreBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.combat.refining.RefiningManager;
import cn.star.penglai.command.PenglaiCommands;
import cn.star.penglai.config.PenglaiConfig;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationEvents;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.datagen.PenglaiDataGenerators;
import cn.star.penglai.entity.PenglaiEntities;
import cn.star.penglai.entity.PenglaiEntityEvents;
import cn.star.penglai.entity.PenglaiMobSupport;
import cn.star.penglai.equipment.AccessoryLookup;
import cn.star.penglai.equipment.PenglaiEquipmentLootModule;
import cn.star.penglai.equipment.WeaponArtBridge;
import cn.star.penglai.farm.FarmGrowthConfig;
import cn.star.penglai.formation.FormationManager;
import cn.star.penglai.herb.PenglaiHerbBlockEntities;
import cn.star.penglai.herb.PenglaiHerbBlocks;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.item.compass.PenglaiCompassItems;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import cn.star.penglai.loot.InjectArtScrollLootModifier;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.particle.PenglaiParticles;
import cn.star.penglai.registry.PenglaiCreativeTabs;
import cn.star.penglai.registry.PenglaiWorldgenRegistries;
import cn.star.penglai.rift.PenglaiRiftAttachments;
import cn.star.penglai.rift.PenglaiRiftEntities;
import cn.star.penglai.rift.PenglaiRiftEvents;
import cn.star.penglai.tribulation.PenglaiTribulationModule;
import cn.star.penglai.tribulation.PenglaiWorldStateSavedData;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(Penglai.MODID)
public class Penglai {
    public static final String MODID = "penglai";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Penglai(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, PenglaiConfig.SPEC);
        modEventBus.addListener(PenglaiConfig::onLoad);
        modEventBus.addListener(PenglaiDataGenerators::gatherData);

        PenglaiJadeBlocks.register(modEventBus);
        PenglaiTileBlocks.register(modEventBus);
        PenglaiNatureBlocks.register(modEventBus);
        PenglaiRusticBlocks.register(modEventBus);
        PenglaiTimberBlocks.register(modEventBus);
        PenglaiSlateBlocks.register(modEventBus);
        PenglaiPropBlocks.register(modEventBus);
        PenglaiFloraBlocks.register(modEventBus);
        PenglaiOreBlocks.register(modEventBus);
        PenglaiSpiritItems.register(modEventBus);
        PenglaiRiftEntities.register(modEventBus);
        PenglaiRiftAttachments.register(modEventBus);
        PenglaiHerbBlocks.register(modEventBus);
        PenglaiHerbBlockEntities.register(modEventBus);
        PenglaiHerbItems.register(modEventBus);
        PenglaiCompassItems.register(modEventBus);

        PenglaiTribulationModule.register(modEventBus);
        PenglaiEntities.register(modEventBus);
        PenglaiArtModule.register(modEventBus);
        PenglaiParticles.register(modEventBus);
        PenglaiAlchemyFarmFormationModule.register(modEventBus);
        PenglaiEquipmentLootModule.register(modEventBus);

        PenglaiWorldgenRegistries.register(modEventBus);
        PenglaiCreativeTabs.register(modEventBus);
        PenglaiAttachments.register(modEventBus);
        PenglaiNetwork.register(modEventBus);

        PenglaiRiftEvents.registerEvents(NeoForge.EVENT_BUS);
        PenglaiTribulationModule.registerForgeEvents(NeoForge.EVENT_BUS);
        PenglaiEntityEvents.registerForgeEvents(NeoForge.EVENT_BUS);
        PenglaiArtModule.registerForgeEvents(NeoForge.EVENT_BUS);
        PenglaiAlchemyFarmFormationModule.registerForgeEvents(NeoForge.EVENT_BUS);
        PenglaiEquipmentLootModule.registerForgeEvents(NeoForge.EVENT_BUS);

        bindCrossModuleHooks();

        NeoForge.EVENT_BUS.addListener(PenglaiCommands::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(CultivationEvents::onPlayerTickPost);
        NeoForge.EVENT_BUS.addListener(CultivationEvents::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(CultivationEvents::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(CultivationEvents::onPlayerChangedDimension);
    }

    private static void bindCrossModuleHooks() {
        CultivationService.registerArtExecutor(ArtExecutionHandler::castSlot);
        CultivationService.registerAlchemyExecutor(AlchemySessionManager::tryStartAlchemy);
        CultivationService.registerImmortalArtAwakener(ArtExecutionHandler::awakenImmortalArt);
        CultivationService.registerFormationSpiritProvider(FormationManager::getSpiritDensityBonus);
        CultivationService.registerFormationExpMultiplierProvider(player ->
                FormationManager.getPassiveExpMultiplier(player)
                        * AlchemyBuffData.getPassiveExpMultiplier(player)
                        * AccessoryLookup.getPassiveExpMultiplier(player)
        );
        CultivationService.registerAlchemyBonusProvider(
                FormationManager::getAlchemySuccessBonusPercent,
                AlchemyBuffData::getAlchemyBonusPercent
        );
        CultivationService.registerBreakthroughListener(RefiningManager::onPlayerBreakthrough);

        AlchemyBuffData.bindCultivationPoeBuff((player, tier, expireTick) -> {
            CultivationData data = PenglaiAttachments.get(player);
            data.setPoeBuff(tier, expireTick);
            CultivationService.sync(player, data);
        });
        AlchemyBuffData.bindCultivationPity(
                (player, id) -> PenglaiAttachments.get(player).getAlchemyPity(id),
                (player, id) -> PenglaiAttachments.get(player).incrementAlchemyPity(id),
                (player, id) -> PenglaiAttachments.get(player).resetAlchemyPity(id)
        );
        AlchemyBuffData.bindCooldownShortener((player, count) -> {
            CultivationData data = PenglaiAttachments.get(player);
            int remaining = Math.max(1, count);
            boolean changed = false;
            for (int n = 0; n < remaining; n++) {
                int bestSlot = -1;
                int bestCd = Integer.MAX_VALUE;
                for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
                    int cd = data.slotCooldownTicks(i);
                    if (cd > 0 && cd < bestCd) {
                        bestCd = cd;
                        bestSlot = i;
                    }
                }
                if (bestSlot < 0) {
                    break;
                }
                data.setSlotCooldown(bestSlot, 0, 0);
                changed = true;
            }
            if (changed) {
                CultivationService.sync(player, data);
            }
        });
        FarmGrowthConfig.bind(
                () -> PenglaiConfig.herbFarmGrowthSpeedMultiplier,
                () -> PenglaiConfig.enableLoreThousandDayGrowth,
                () -> PenglaiConfig.penglaiDimensionFarmBonus
        );

        WeaponArtBridge.registerWeaponArtTrigger(ArtExecutionHandler::castWeaponArt);
        WeaponArtBridge.registerWeaponArtIdReader(stack -> {
            WeaponArtComponent comp = stack.get(PenglaiArtDataComponents.WEAPON_ART.get());
            return comp != null && !comp.isEmpty() ? comp.artId() : null;
        });
        InjectArtScrollLootModifier.setScrollWriter((stack, artId) ->
                stack.set(PenglaiArtDataComponents.ART_SCROLL_ID.get(), artId)
        );

        PenglaiMobSupport.setSaintBindHandler((player, saintId) -> {
            CultivationData data = PenglaiAttachments.get(player);
            data.setBoundSaintId(saintId);
            CultivationService.sync(player, data);
        });
        PenglaiMobSupport.setPoolUnsealHandler(level -> {
            PenglaiWorldStateSavedData.get(level).unsealPool(level.getGameTime());
            cn.star.penglai.tribulation.TranscendencePoolEvents.invalidateGuardCache();
        });
        PenglaiMobSupport.setPalaceTrialClearHandler(level ->
                PenglaiWorldStateSavedData.get(level).markPalaceTrialCleared(level.getGameTime())
        );
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
