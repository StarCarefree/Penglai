package cn.star.penglai.client;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.PenglaiAlchemyEntities;
import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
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
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.equipment.EquipmentClientRenderBridge;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.herb.PenglaiHerbBlockEntities;
import cn.star.penglai.herb.PenglaiHerbBlocks;
import cn.star.penglai.network.PenglaiNetwork;
import cn.star.penglai.rift.PenglaiRiftEntities;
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

        NeoForge.EVENT_BUS.addListener(PenglaiKeybinds::onClientTickPost);
        NeoForge.EVENT_BUS.addListener(PenglaiClientState::onClientTickPost);
        NeoForge.EVENT_BUS.addListener(PenglaiClientState::onRenderGuiPre);
        NeoForge.EVENT_BUS.addListener(PenglaiClientState::onRenderBossBar);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            PenglaiClientState.clearForDisconnect();
            ClientRenderCaches.onWorldUnload();
        });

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
