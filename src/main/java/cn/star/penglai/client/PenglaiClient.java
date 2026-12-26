package cn.star.penglai.client;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.PenglaiAlchemyEntities;
import cn.star.penglai.art.ArtEffectEntity;
import cn.star.penglai.art.CelestialArchetype;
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
import cn.star.penglai.client.particle.TerrainFeedbackEmitter;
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
import cn.star.penglai.client.renderer.vfx.CelestialPhenomenonManager;
import cn.star.penglai.client.renderer.vfx.FloatingBlockDebrisManager;
import cn.star.penglai.client.renderer.vfx.PenglaiCameraImpulse;
import cn.star.penglai.client.renderer.vfx.TerrainOverlayDecalManager;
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
import cn.star.penglai.network.S2CCelestialEventPayload;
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
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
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
        S2CCelestialEventPayload.clientHandler = payload -> CelestialPhenomenonManager.trigger(
                CelestialArchetype.byId(payload.archetypeId()),
                payload.x(), payload.y(), payload.z(),
                payload.radius(), payload.durationTicks(),
                payload.primaryRgb(), payload.accentRgb(),
                payload.intensity()
        );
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
                int primary = entity.getColorHex() & 0x00FFFFFF;
                int secondary = entity.getSecondaryColorHex() & 0x00FFFFFF;
                int tier = entity.getTierOrdinal();
                float radius = entity.getRadius();

                if (entity.tickCount == 1) {
                    // 非子实体由此统一触发一次并置位，避免 ArtEffectRenderer 重复叠加浮石与震屏
                    boolean isChild = "jiuxiao_bolt".equals(effectKind)
                            || "xinghe_sword".equals(effectKind)
                            || "lihuo_trail".equals(effectKind);
                    if (!isChild && !entity.v3BurstTriggered) {
                        entity.v3BurstTriggered = true;
                        onArtEffectSpawnedClient(clientLevel, effectKind, key,
                                entity.getX(), entity.getY(), entity.getZ(),
                                radius, entity.getDurationTicks(), primary, secondary, tier);
                    } else if (isChild) {
                        onArtEffectSpawnedClient(clientLevel, effectKind, key,
                                entity.getX(), entity.getY(), entity.getZ(),
                                radius, entity.getDurationTicks(), primary, secondary, tier);
                    }
                }

                PenglaiClientVfxEmitter.emitForArchetype(
                        clientLevel,
                        key,
                        entity.position(),
                        entity.getTargetPos(),
                        radius,
                        entity.getLength(),
                        primary,
                        secondary,
                        tier,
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
                if (entity.tickCount == 1) {
                    float celestialR = Math.max(36.0F, entity.getEffectRadius() * 6.0F);
                    int celestialDur = warning
                            ? Math.max(18, entity.getDurationTicks() + 6)
                            : Math.max(18, entity.getDurationTicks());
                    CelestialPhenomenonManager.trigger(
                            CelestialArchetype.THUNDER_CATACLYSM,
                            entity.getX(), entity.getY(), entity.getZ(),
                            celestialR, celestialDur,
                            primary, 0xFFF5D6, enhanced ? 1.0F : 0.85F
                    );
                    if (enhanced) {
                        CelestialPhenomenonManager.trigger(
                                CelestialArchetype.XUSHEN_SOUL_ECLIPSE,
                                entity.getX(), entity.getY(), entity.getZ(),
                                celestialR, celestialDur,
                                0x6E24A8, 0xFFF5D6, 0.95F
                        );
                    }
                    TerrainFeedbackEmitter.emitTribulationSound(
                            clientLevel, entity.getX(), entity.getY(), entity.getZ(), warning, enhanced);
                    if (!warning) {
                        CelestialPhenomenonManager.triggerSkyFlash(enhanced ? 0.35F : 0.25F, 4);
                        TerrainFeedbackEmitter.emitGroundImpact(
                                clientLevel, "TRIBULATION_STORM_DOME",
                                entity.getX(), entity.getY(), entity.getZ(),
                                Math.max(4.0F, entity.getEffectRadius() * 2.0F), 3);
                        FloatingBlockDebrisManager.spawnBurst(
                                clientLevel, entity.getX(), entity.getY(), entity.getZ(),
                                Math.max(5.0F, entity.getEffectRadius() * 1.8F),
                                enhanced ? 28 : 20,
                                FloatingBlockDebrisManager.MotionMode.EXPLOSIVE_ARC,
                                42, primary);
                        TerrainOverlayDecalManager.spawnDecal(
                                entity.getX(), entity.getY(), entity.getZ(),
                                Math.max(8.0F, entity.getEffectRadius() * 2.8F),
                                TerrainOverlayDecalManager.DecalKind.SCORCH_CRACK,
                                primary, 140);
                        PenglaiCameraImpulse.addImpulse(
                                entity.getX(), entity.getY(), entity.getZ(),
                                enhanced ? 2.2F : 1.85F, 14, 96.0F);
                    }
                }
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
                if (entity.tickCount == 1) {
                    TerrainFeedbackEmitter.emitRefiningSound(
                            clientLevel, entity.getX(), entity.getY(), entity.getZ(), phase);
                    TerrainOverlayDecalManager.spawnDecal(
                            entity.getX(), entity.getY(), entity.getZ(), 5.5F,
                            style == RefiningState.Style.LOTUS_BUD
                                    ? TerrainOverlayDecalManager.DecalKind.LOTUS_BLOOM
                                    : TerrainOverlayDecalManager.DecalKind.SCORCH_CRACK,
                            primary, 140);
                    FloatingBlockDebrisManager.spawnBurst(
                            clientLevel, entity.getX(), entity.getY(), entity.getZ(),
                            4.2F, 10, FloatingBlockDebrisManager.MotionMode.ORBITAL_VORTEX, 52, primary);
                }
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
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            CelestialPhenomenonManager.onClientTick();
            FloatingBlockDebrisManager.onClientTick();
            TerrainOverlayDecalManager.onClientTick();
            PenglaiCameraImpulse.onClientTick();
        });
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            RenderLevelStageEvent.Stage stage = e.getStage();
            if (stage == RenderLevelStageEvent.Stage.AFTER_SKY) {
                CelestialPhenomenonManager.onRenderAfterSky(e);
            } else if (stage == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
                FloatingBlockDebrisManager.onRenderAfterEntities(e);
            } else if (stage == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                TerrainOverlayDecalManager.onRenderAfterTranslucent(e);
            }
        });
        NeoForge.EVENT_BUS.addListener(CelestialPhenomenonManager::onComputeFogColor);
        NeoForge.EVENT_BUS.addListener(CelestialPhenomenonManager::onRenderFog);
        NeoForge.EVENT_BUS.addListener(PenglaiCameraImpulse::onComputeCameraAngles);
        NeoForge.EVENT_BUS.addListener(PenglaiClientState::onRenderGuiPre);
        NeoForge.EVENT_BUS.addListener(PenglaiClientState::onRenderBossBar);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            PenglaiClientState.clearForDisconnect();
            ClientRenderCaches.onWorldUnload();
            PenglaiParticleBudget.onWorldUnload();
            CelestialPhenomenonManager.clearAll();
            PenglaiCameraImpulse.clearAll();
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

    private static void onArtEffectSpawnedClient(ClientLevel level,
                                                 String effectKind,
                                                 String key,
                                                 double x, double y, double z,
                                                 float radius,
                                                 int durationTicks,
                                                 int primaryRgb,
                                                 int secondaryRgb,
                                                 int tier) {
        if ("lihuo_trail".equals(effectKind) || "xinghe_sword".equals(effectKind)) {
            return;
        }
        boolean isSubBolt = "jiuxiao_bolt".equals(effectKind);

        TerrainFeedbackEmitter.emitGroundImpact(level, key, x, y, z, radius, isSubBolt ? Math.min(tier, 2) : tier);
        if (!isSubBolt) {
            TerrainFeedbackEmitter.emitCastSound(level, key, x, y, z, tier);
        }

        float shakeDeg = switch (tier) {
            case 0 -> 0.0F;
            case 1 -> 0.4F;
            case 2 -> 1.1F;
            default -> isSubBolt ? 0.9F : 1.9F;
        };
        if (shakeDeg > 0.0F) {
            int shakeTicks = tier >= 3 ? 14 : (tier == 2 ? 10 : 6);
            float shakeDist = tier >= 3 ? 84.0F : (tier == 2 ? 48.0F : 28.0F);
            PenglaiCameraImpulse.addImpulse(x, y, z, shakeDeg, shakeTicks, shakeDist);
        }

        if (!isSubBolt) {
            FloatingBlockDebrisManager.MotionMode debrisMode = resolveDebrisMode(key, tier);
            int debrisCount = switch (tier) {
                case 0 -> 4;
                case 1 -> 10;
                case 2 -> 18;
                default -> 28;
            };
            if (debrisMode != null) {
                FloatingBlockDebrisManager.spawnBurst(
                        level, x, y, z,
                        Math.min(Math.max(3.5F, radius * 0.85F), 28.0F),
                        debrisCount, debrisMode,
                        tier >= 3 ? 64 : 42,
                        primaryRgb
                );
            }

            TerrainOverlayDecalManager.DecalKind decalKind = resolveDecalKind(key, primaryRgb);
            if (decalKind != null) {
                TerrainOverlayDecalManager.spawnDecal(
                        x, y, z,
                        Math.min(Math.max(2.5F, radius * 0.95F), 32.0F),
                        decalKind,
                        secondaryRgb != 0 ? secondaryRgb : primaryRgb,
                        tier >= 3 ? 150 : 100
                );
            }

            // 客户端兜底触发天穹异象，确保单机/QA 直接 spawn 实体亦 100% 改天换地
            CelestialArchetype celestial = resolveCelestialArchetype(key, primaryRgb, tier);
            if (celestial != CelestialArchetype.NONE) {
                float intensity = tier >= 3 ? 0.98F : 0.45F;
                float skyR = Math.max(celestial.defaultRadius(), radius * 1.4F);
                int skyPrimary = switch (key) {
                    case "STASIS_CHRONO_SPHERE" -> 0x9EC2E0;
                    case "ARMILLARY_TIME_REVERSAL" -> 0xE8B952;
                    default -> primaryRgb;
                };
                int skyAccent = "STASIS_CHRONO_SPHERE".equals(key) ? 0xDCEEFF : 0xFFF5D6;
                CelestialPhenomenonManager.trigger(
                        celestial, x, y, z, skyR,
                        tier >= 3 ? Math.max(14, durationTicks - 2) : Math.max(14, durationTicks - 5),
                        skyPrimary, skyAccent, intensity
                );
                if (celestial == CelestialArchetype.THUNDER_CATACLYSM
                        || celestial == CelestialArchetype.CAUSAL_SKY_REND) {
                    CelestialPhenomenonManager.triggerSkyFlash(tier >= 3 ? 0.30F : 0.16F, 4);
                }
            }
        }
    }

    private static FloatingBlockDebrisManager.MotionMode resolveDebrisMode(String key, int tier) {
        return switch (key) {
            case "STASIS_CHRONO_SPHERE" -> FloatingBlockDebrisManager.MotionMode.GRAVITY_SUSPEND;
            case "ARMILLARY_TIME_REVERSAL" -> FloatingBlockDebrisManager.MotionMode.TIME_REWIND;
            case "CANGHAI_TIDAL_CURTAIN", "GALE_SPIRAL_VORTEX", "PHOENIX_FLAME_WINGS" ->
                    FloatingBlockDebrisManager.MotionMode.ORBITAL_VORTEX;
            case "ANCIENT_ARRAY_DOMAIN", "COLOSSAL_JADE_PILLAR", "TWELVE_PETAL_JADE_LOTUS",
                 "STAR_RIVER_SANCTUARY", "XUSHEN_CHAIN", "CAUSAL_RIFT_SEVER" ->
                    tier >= 2 ? FloatingBlockDebrisManager.MotionMode.GRAVITY_SUSPEND
                            : FloatingBlockDebrisManager.MotionMode.EXPLOSIVE_ARC;
            case "LIGHTNING_FRACTAL_BOLT", "TRIBULATION_STORM_DOME", "SUNDERING_WAVE_CLEAVE",
                 "FROST_LOTUS_CRYSTAL", "SPIRIT_ARC_SLASH", "SPEAR_STREAK_PIERCE" ->
                    FloatingBlockDebrisManager.MotionMode.EXPLOSIVE_ARC;
            default -> tier >= 2 ? FloatingBlockDebrisManager.MotionMode.GRAVITY_SUSPEND : null;
        };
    }

    private static TerrainOverlayDecalManager.DecalKind resolveDecalKind(String key, int primaryRgb) {
        return switch (key) {
            case "LIGHTNING_FRACTAL_BOLT", "TRIBULATION_STORM_DOME", "PHOENIX_FLAME_WINGS", "SHENHUO_PLUME" ->
                    TerrainOverlayDecalManager.DecalKind.SCORCH_CRACK;
            case "FROST_LOTUS_CRYSTAL" -> TerrainOverlayDecalManager.DecalKind.FROST_SHEET;
            case "TWELVE_PETAL_JADE_LOTUS", "ORBITING_SWORD_CROWN" ->
                    TerrainOverlayDecalManager.DecalKind.LOTUS_BLOOM;
            case "STAR_RIVER_SANCTUARY", "STASIS_CHRONO_SPHERE", "ARMILLARY_TIME_REVERSAL",
                 "ANCIENT_ARRAY_DOMAIN", "XUSHEN_CHAIN" ->
                    TerrainOverlayDecalManager.DecalKind.STAR_DUST;
            case "CANGHAI_TIDAL_CURTAIN" -> TerrainOverlayDecalManager.DecalKind.TIDAL_FOAM;
            case "JADE_RIPPLE_WARD" -> ((primaryRgb & 0xFF) >= ((primaryRgb >> 16) & 0xFF))
                    ? TerrainOverlayDecalManager.DecalKind.TIDAL_FOAM
                    : TerrainOverlayDecalManager.DecalKind.LOTUS_BLOOM;
            case "CAUSAL_RIFT_SEVER", "SUNDERING_WAVE_CLEAVE", "SPIRIT_ARC_SLASH" ->
                    TerrainOverlayDecalManager.DecalKind.VOID_SLASH;
            case "SOLAR_INK_VINE_REALM" -> {
                int red = (primaryRgb >> 16) & 0xFF;
                int green = (primaryRgb >> 8) & 0xFF;
                int blue = primaryRgb & 0xFF;
                if (red > 200 && green > 130 && blue < 110) {
                    yield TerrainOverlayDecalManager.DecalKind.SCORCH_CRACK;
                }
                yield (green > red + 30)
                        ? TerrainOverlayDecalManager.DecalKind.LOTUS_BLOOM
                        : TerrainOverlayDecalManager.DecalKind.STAR_DUST;
            }
            default -> null;
        };
    }

    private static CelestialArchetype resolveCelestialArchetype(String key, int primaryRgb, int tier) {
        if (tier < 2) {
            return CelestialArchetype.NONE;
        }
        return switch (key) {
            case "TRIBULATION_STORM_DOME" -> CelestialArchetype.THUNDER_CATACLYSM;
            case "LIGHTNING_FRACTAL_BOLT" -> tier >= 3 ? CelestialArchetype.THUNDER_CATACLYSM : CelestialArchetype.NONE;
            case "STAR_RIVER_SANCTUARY" -> CelestialArchetype.STAR_RIVER_DESCENT;
            case "CANGHAI_TIDAL_CURTAIN" -> CelestialArchetype.ABYSSAL_DELUGE;
            case "TWELVE_PETAL_JADE_LOTUS" -> CelestialArchetype.PURE_LOTUS_EPOCH;
            case "COLOSSAL_JADE_PILLAR" -> tier >= 3 ? CelestialArchetype.PURE_LOTUS_EPOCH : CelestialArchetype.NONE;
            case "STASIS_CHRONO_SPHERE", "ARMILLARY_TIME_REVERSAL" -> CelestialArchetype.CHRONO_STASIS_REALM;
            case "CAUSAL_RIFT_SEVER" -> CelestialArchetype.CAUSAL_SKY_REND;
            case "PHOENIX_FLAME_WINGS" -> CelestialArchetype.SOLAR_INFERNO_SKY;
            case "XUSHEN_CHAIN" -> CelestialArchetype.XUSHEN_SOUL_ECLIPSE;
            case "SOLAR_INK_VINE_REALM" -> {
                int red = (primaryRgb >> 16) & 0xFF;
                int green = (primaryRgb >> 8) & 0xFF;
                int blue = primaryRgb & 0xFF;
                yield (red > 200 && green > 130 && blue < 110)
                        ? CelestialArchetype.SOLAR_INFERNO_SKY
                        : CelestialArchetype.PURE_LOTUS_EPOCH;
            }
            default -> CelestialArchetype.NONE;
        };
    }
}
