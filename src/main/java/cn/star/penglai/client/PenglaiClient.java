package cn.star.penglai.client;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.PenglaiAlchemyEntities;
import cn.star.penglai.art.ArtEffectEntity;
import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.client.particle.PenglaiClientVfxEmitter;
import cn.star.penglai.client.particle.PenglaiParticleBudget;
import cn.star.penglai.client.particle.PenglaiParticleRegistration;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.HerbBlockRenderer;
import cn.star.penglai.client.renderer.PenglaiDimensionEffects;
import cn.star.penglai.client.renderer.SpaceRiftRenderer;
import cn.star.penglai.client.renderer.art.PenglaiArtRenderers;
import cn.star.penglai.client.renderer.block.CultivatedHerbBlockEntityRenderer;
import cn.star.penglai.client.renderer.block.FormationCoreBlockEntityRenderer;
import cn.star.penglai.client.renderer.entity.AlchemyCauldronPhantomRenderer;
import cn.star.penglai.client.renderer.entity.PenglaiEntityRenderers;
import cn.star.penglai.client.renderer.equipment.PenglaiEquipmentClientModels;
import cn.star.penglai.client.renderer.item.SpaceCompassClientProperties;
import cn.star.penglai.client.renderer.tribulation.PenglaiTribulationClient;
import cn.star.penglai.client.ui.PenglaiHudOverlay;
import cn.star.penglai.combat.refining.RefiningCageEntity;
import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.equipment.EquipmentClientRenderBridge;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.formation.FormationCoreBlockEntity;
import cn.star.penglai.formation.FormationType;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.herb.PenglaiHerbBlockEntities;
import cn.star.penglai.herb.PenglaiHerbBlocks;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.rift.PenglaiRiftEntities;
import cn.star.penglai.tribulation.TribulationLightningEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Penglai.MODID, dist = Dist.CLIENT)
public final class PenglaiClient {
    public PenglaiClient(IEventBus modEventBus) {
        register(modEventBus);
    }

    public static void register(IEventBus modEventBus) {
        EquipmentClientRenderBridge.bind(PenglaiEquipmentClientModels::acceptGeoRenderProvider);
        modEventBus.addListener(PenglaiClient::onClientSetup);
        modEventBus.addListener(PenglaiClient::onRegisterDimensionEffects);
        modEventBus.addListener(PenglaiClient::onRegisterRenderers);
        modEventBus.addListener(PenglaiClient::onRegisterReloadListeners);
        modEventBus.addListener(PenglaiEquipmentClientModels::onModifyBakingResult);
        modEventBus.addListener(PenglaiKeybinds::register);
        modEventBus.addListener(PenglaiHudOverlay::registerGuiLayers);
        modEventBus.addListener(PenglaiParticleRegistration::onRegisterParticleProviders);

        PenglaiClientVfxEmitter.registerClientHandlers();
        ArtEffectEntity.setClientTickHook(entity -> {
            if (entity.level() instanceof ClientLevel clientLevel) {
                String effectKind = entity.getEffectKind();
                String key = switch (effectKind) {
                    case "xinghe_sword" -> "FALLING_STAR_SWORD";
                    case "lihuo_trail" -> "LIHUO_TRAIL";
                    case "shenhuo_plume" -> "SHENHUO_PLUME";
                    case "xushen_chain" -> "XUSHEN_CHAIN";
                    default -> entity.getArchetype().name();
                };
                PenglaiClientVfxEmitter.emitForArchetype(
                        clientLevel,
                        key,
                        entity.position(),
                        entity.getTargetPos(),
                        entity.getRadius(),
                        entity.getLength(),
                        entity.getColorHex() & 0x00FFFFFF,
                        entity.getSecondaryColorHex() & 0x00FFFFFF,
                        entity.getTierOrdinal(),
                        entity.getProgress(0.0F),
                        entity.tickCount,
                        entity.getVfxSeed()
                );
            }
        });
        TribulationLightningEntity.setClientTickHook(entity -> {
            if (entity.level() instanceof ClientLevel clientLevel) {
                boolean warning = entity.isWarning();
                boolean enhanced = entity.getWaveIndex() >= 6;
                float progress = (float) entity.tickCount / Math.max(1, entity.getDurationTicks());
                int primary = enhanced ? 0xD69EFF : 0xB888FF;
                int secondary = enhanced ? 0x7A44B8 : 0x5B3B85;
                PenglaiClientVfxEmitter.emitTribulationStrike(
                        clientLevel,
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        entity.getEffectRadius(),
                        primary,
                        secondary,
                        warning,
                        enhanced,
                        entity.tickCount,
                        progress
                );
            }
        });
        RefiningCageEntity.setClientTickHook(entity -> {
            if (entity.level() instanceof ClientLevel clientLevel) {
                RefiningState.Style style = entity.getStyle();
                int phase = entity.getPhaseId();
                int primary = switch (style) {
                    case LOTUS_BUD -> 0x6ADDBB;
                    case WILLOW_COCOON -> 0x8CE08A;
                    default -> 0xF59F42;
                };
                int secondary = switch (style) {
                    case LOTUS_BUD -> 0x2F7E72;
                    case WILLOW_COCOON -> 0x3A6E44;
                    default -> 0xA8421C;
                };
                PenglaiClientVfxEmitter.emitRefiningAmbient(
                        clientLevel,
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        2.15F,
                        primary,
                        secondary,
                        entity.tickCount,
                        phase
                );
            }
        });
        FormationCoreBlockEntity.setClientTickHook(be -> {
            if (be.getLevel() instanceof ClientLevel clientLevel && be.formationType() != null) {
                FormationType type = be.formationType();
                BlockPos pos = be.getBlockPos();
                PenglaiClientVfxEmitter.emitFormationAmbient(
                        clientLevel,
                        pos.getX() + 0.5,
                        pos.getY() + 0.15,
                        pos.getZ() + 0.5,
                        Math.max(1.8F, type.radius() * 0.52F),
                        type.colorRgb(),
                        0x3E8A7E,
                        type.pillarOffsets(),
                        be.getClientTickCount()
                );
            }
        });

        NeoForge.EVENT_BUS.addListener(PenglaiKeybinds::onClientTickPost);
        NeoForge.EVENT_BUS.addListener(PenglaiClientState::onClientTickPost);
        NeoForge.EVENT_BUS.addListener(PenglaiClientState::onRenderGuiPre);
        NeoForge.EVENT_BUS.addListener(PenglaiClientState::onRenderBossBar);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            PenglaiClientState.clearForDisconnect();
            ClientRenderCaches.onWorldUnload();
            PenglaiParticleBudget.onWorldUnload();
        });

        if (Boolean.getBoolean("penglai.dynamicQa")) {
            cn.star.penglai.client.qa.PenglaiDynamicVisualHarness.install();
        }

        PenglaiNetwork.setClientHandler(new PenglaiNetwork.ClientPayloadHandler() {
            @Override
            public void onSyncCultivation(CultivationData snapshot) {
                PenglaiClientState.onSyncCultivation(snapshot);
            }

            @Override
            public void onNotice(PenglaiNetwork.NoticeKind kind, Component title) {
                PenglaiClientState.onNotice(kind, title);
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SpaceCompassClientProperties.register();

            ItemBlockRenderTypes.setRenderLayer(PenglaiNatureBlocks.PENGLAI_PEACH_LEAVES.get(), RenderType.cutoutMipped());
            ItemBlockRenderTypes.setRenderLayer(PenglaiNatureBlocks.AZURE_PINE_LEAVES.get(), RenderType.cutoutMipped());
            ItemBlockRenderTypes.setRenderLayer(PenglaiNatureBlocks.PENGLAI_PEACH_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiNatureBlocks.AZURE_PINE_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiNatureBlocks.SPIRIT_ORCHID.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiNatureBlocks.MIST_LILY.get(), RenderType.cutout());

            PenglaiHerbBlocks.allBlocks().forEach(block ->
                    ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutout()));
            PenglaiFarmBlocks.immortalPlantBlocks().forEach(block ->
                    ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutout()));
            ItemBlockRenderTypes.setRenderLayer(PenglaiFarmBlocks.CULTIVATED_HERB.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiFormationBlocks.FORMATION_CORE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiFormationBlocks.FORMATION_PILLAR.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(PenglaiJadeBlocks.JADE_LANTERN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiJadeBlocks.WHITE_JADE_BALUSTRADE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiTileBlocks.CELADON_FLYING_EAVE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiTileBlocks.CELADON_RIDGE_FINIAL.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(PenglaiRusticBlocks.BAMBOO_LATTICE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiRusticBlocks.BAMBOO_LANTERN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiRusticBlocks.REED_THATCH_EAVE.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(PenglaiTimberBlocks.LATTICE_WINDOW_ICE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiTimberBlocks.LATTICE_WINDOW_FRET.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiTimberBlocks.NANMU_DOUGONG.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiTimberBlocks.JADE_DOUGONG.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(PenglaiSlateBlocks.INK_TILE_EAVE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiSlateBlocks.INK_RIDGE_FINIAL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiSlateBlocks.SLATE_RIDGE_TILE.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(PenglaiPropBlocks.STONE_COURTYARD_LANTERN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiPropBlocks.JADE_INCENSE_CENSER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiPropBlocks.JADE_WIND_CHIME.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiPropBlocks.JADE_SCREEN_PANEL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiPropBlocks.LOTUS_STONE_BASIN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiPropBlocks.IMMORTAL_TRIPOD_DING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiPropBlocks.IMMORTAL_JADE_THRONE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiPropBlocks.IMMORTAL_HALL_CHAIR.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(PenglaiFloraBlocks.GINKGO_LEAVES.get(), RenderType.cutoutMipped());
            ItemBlockRenderTypes.setRenderLayer(PenglaiFloraBlocks.WILLOW_LEAVES.get(), RenderType.cutoutMipped());
            ItemBlockRenderTypes.setRenderLayer(PenglaiFloraBlocks.GINKGO_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiFloraBlocks.WILLOW_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiFloraBlocks.WILLOW_DRAPE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(PenglaiFloraBlocks.COASTAL_REED.get(), RenderType.cutout());
        });
    }

    private static void onRegisterDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(Penglai.id("penglai"), new PenglaiDimensionEffects());
    }

    private static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) rm -> ClientRenderCaches.onResourceReload());
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(PenglaiHerbBlockEntities.HERB.get(), ctx -> new HerbBlockRenderer());
        event.registerEntityRenderer(PenglaiRiftEntities.SPACE_RIFT.get(), SpaceRiftRenderer::new);
        PenglaiTribulationClient.registerRenderers(event);
        PenglaiEntityRenderers.registerRenderers(event);
        PenglaiArtRenderers.registerClientRenderers(event);
        event.registerEntityRenderer(PenglaiAlchemyEntities.CAULDRON_PHANTOM.get(), AlchemyCauldronPhantomRenderer::new);
        event.registerBlockEntityRenderer(PenglaiFormationBlocks.FORMATION_CORE_BE.get(), FormationCoreBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(PenglaiFarmBlocks.CULTIVATED_HERB_BE.get(), CultivatedHerbBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(PenglaiFarmBlocks.IMMORTAL_HERB_PLANT_BE.get(), ctx -> new HerbBlockRenderer());
    }
}
