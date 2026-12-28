package cn.star.penglai.client.qa;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.PenglaiPillItems;
import cn.star.penglai.art.ArtEffectEntity;
import cn.star.penglai.art.ArtTier;
import cn.star.penglai.art.PenglaiArtItems;
import cn.star.penglai.art.PenglaiArtRegistry;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.client.ArtTargetHudState;
import cn.star.penglai.client.PenglaiClientState;
import cn.star.penglai.combat.refining.PenglaiRefiningEntities;
import cn.star.penglai.combat.refining.RefiningCageEntity;
import cn.star.penglai.combat.refining.RefiningCoreOrbEntity;
import cn.star.penglai.combat.refining.RefiningState;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.entity.PenglaiEntities;
import cn.star.penglai.entity.saint.ShenliuBossEntity;
import cn.star.penglai.equipment.PenglaiEquipmentItems;
import cn.star.penglai.formation.FormationCoreBlockEntity;
import cn.star.penglai.formation.FormationType;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.registry.PenglaiCreativeTabs;
import cn.star.penglai.tribulation.PenglaiTribulationEntities;
import cn.star.penglai.tribulation.TribulationLightningEntity;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.CreativeTabsScreenPage;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public final class PenglaiDynamicVisualHarness {
    private static final Logger LOGGER = LoggerFactory.getLogger("PenglaiDynamicQA");
    private static final String WORLD_NAME = "penglai_dynamic_qa_tmp";
    private static final String DUMMY_TAG = "penglai_qa_dummy";
    private static final long WATCHDOG_TIMEOUT_SEC = 300L;
    private static final Set<String> V4_VOXEL_WEAPON_IDS = Set.of(
            "qingfeng_spirit_sword",
            "huangyan_spirit_sword",
            "zhenlong_yuangu_sword",
            "wushang_bian_blade",
            "liekong_heavy_axe",
            "liuyun_halberd",
            "shenliu_branch_staff",
            "luoxing_spirit_bow",
            "qianhe_feather_fan",
            "xuanwu_zhenyue_shield",
            "qinglian_pure_vase",
            "qingming_immortal_bell"
    );

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static PenglaiDynamicVisualHarness INSTANCE;

    private enum State {
        WAIT_TITLE,
        WAIT_WORLD_LOAD,
        BUILD_STAGE,
        STAGE_A_V4_HUD,
        STAGE_A_UI_INV,
        STAGE_A_UI_TABS,
        STAGE_A_HELD,
        STAGE_B_SETUP_LIGHTING,
        STAGE_B_WARMUP,
        STAGE_B_RUN_CASE,
        STAGE_B_CLEANUP_WAIT,
        FINALIZE,
        DONE
    }

    private record UiTabTarget(String id, CreativeModeTab tab, boolean captureBottom) {
    }

    private record CaptureRequest(String label, Path rawPath, CaptureCallback callback) {
    }

    @FunctionalInterface
    private interface CaptureCallback {
        void onCaptured(BufferedImage image, Path rawPath);
    }

    private record ManifestShot(String category, String id, String path) {
    }

    private record ManifestCaseStats(String lighting, String id, String archetype,
                                     float f0AvgFps, float minFps, float avgFps, float avgFrameMs,
                                     String particles, int debrisCount, String skyState, String sheetPath) {
    }

    private final String phase = System.getProperty("penglai.dynamicQa.phase", "all");
    private final String lightingSetting = System.getProperty("penglai.dynamicQa.lighting", "both");
    private final String filter = System.getProperty("penglai.dynamicQa.filter", "");
    private final int targetWidth = parseIntProp("penglai.dynamicQa.width", 1280, 640, 2560);
    private final int targetHeight = parseIntProp("penglai.dynamicQa.height", 720, 360, 1440);
    private final Path outDir = Path.of(System.getProperty("penglai.dynamicQa.out", "_visual_audit/dynamic_mc_v3"));

    private final List<DynamicQaScenario.LightingMode> lightingModes;
    private final List<DynamicQaScenario.VfxCase> vfxCases;
    private final List<DeferredItem<? extends Item>> heldItems = new ArrayList<>();
    private final List<UiTabTarget> uiTabs = new ArrayList<>();

    private final ExecutorService ioPool = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "penglai-qa-io");
        t.setDaemon(true);
        return t;
    });
    private final List<ManifestShot> manifestShots = new CopyOnWriteArrayList<>();
    private final List<ManifestCaseStats> manifestCases = new CopyOnWriteArrayList<>();
    private final List<String> errors = new CopyOnWriteArrayList<>();
    private final AtomicInteger capturedCount = new AtomicInteger();
    private final AtomicBoolean finalized = new AtomicBoolean(false);
    private final AtomicBoolean timedOut = new AtomicBoolean(false);
    private final CountDownLatch doneLatch = new CountDownLatch(1);
    private final long startNanos = System.nanoTime();

    private volatile State state = State.WAIT_TITLE;
    private int stateTicks = 0;
    private boolean windowConfigured = false;
    private boolean titleReady = false;
    private volatile boolean arenaBuilt = false;
    private volatile boolean stageInventoryReady = false;
    private volatile boolean worldCreateRequested = false;

    private int uiTabIndex = 0;
    private boolean uiTabSelected = false;
    private boolean uiTabScrolledBottom = false;
    private boolean invSurvivalRequested = false;
    private boolean invOpened = false;
    private boolean invCaptured = false;
    private int invOpenedTick = 0;
    private int invCreativeRequestedTick = 0;

    private int heldItemIndex = 0;
    private int heldCameraStep = 0;
    private boolean heldEquipped = false;
    private boolean heldSideAnchorReady = false;
    private int heldSideAnchorSettleTicks = 0;
    private BufferedImage heldFp;
    private BufferedImage heldTpSide;
    private BufferedImage heldTpBack;
    private BufferedImage heldTpFront;
    private volatile UUID heldSideAnchorUuid = null;
    private final List<DynamicQaSheetComposer.HeldItemEntry> heldOverviewEntries = new ArrayList<>();

    private int v4HudStep = 0;
    private boolean v4HudInitDone = false;
    private boolean v4HudStepPrepared = false;
    private int v4HudStepTicks = 0;
    private double v4HudGuiScale = 2.0;
    private volatile UUID v4HudZombieUuid = null;
    private BufferedImage[] v4HudFrames = new BufferedImage[7];
    private static final String[] V4_HUD_LABELS = {
            "T=0t · 仙三 · C=50s + 锁敌",
            "T=20t · 真实冷却 C=49s",
            "T=40t · 真实冷却 C=48s",
            "T=60t · 真实冷却 C=47s",
            "亚秒特写 · C=12t (0.6)",
            "二组技能 · 一极 · 御雷/乱古/虚神",
            "境界短名 · 苦海 (LUNHAI_KUHAI)"
    };

    private int lightingIndex = 0;
    private int caseIndex = 0;
    private boolean lightingApplied = false;
    private boolean warmupDone = false;
    private boolean caseSpawned = false;
    private boolean caseF0Ready = false;
    private int caseBaselineTicks = 0;
    private int caseServerTicks = 0;
    private int nextFrameSlot = 0;
    private int[] currentCaptureTicks = new int[0];
    private BufferedImage[] currentCaseFrames = new BufferedImage[5];
    private final List<UUID> activeOrbIds = Collections.synchronizedList(new ArrayList<>());
    private volatile Vec3 activeCageCenter = Vec3.ZERO;
    private volatile boolean activeTribulationStruck = false;
    private volatile UUID activeCageId = null;
    private final AtomicInteger activeCamAnchorEntityId = new AtomicInteger(-1);
    private volatile float activeCamAnchorYaw = 127.7F;
    private volatile float activeCamAnchorPitch = 11.0F;

    private long lastFrameNanos = 0L;
    private float f0FrameMsSum = 0.0F;
    private int f0FrameSamples = 0;
    private float caseF0AvgFps = 0.0F;
    private float caseFrameMsSum = 0.0F;
    private float caseMaxFrameMs = 0.0F;
    private int caseFrameSamples = 0;
    private String caseParticleSample = "N/A";
    private int caseDebrisSample = 0;
    private String caseSkySample = "NONE";

    private CaptureRequest pendingCapture = null;
    private int settleFramesBeforeCapture = 0;
    private boolean awaitingCaptureCompletion = false;

    private float lockedYaw = 180.0F;
    private float lockedPitch = -8.0F;
    private boolean lockCamera = false;

    private Field creativePagesField;
    private Field creativeScrollOffsField;
    private Method creativeSelectTabMethod;
    private boolean creativeReflectTried = false;
    private Field mouseXPosField;
    private Field mouseYPosField;
    private boolean mouseReflectTried = false;

    private PenglaiDynamicVisualHarness() {
        this.lightingModes = DynamicQaScenario.LightingMode.resolve(lightingSetting);
        this.vfxCases = DynamicQaScenario.selectCases(phase, filter);
        boolean v4Only = DynamicQaScenario.isV4AllPhase(phase) && (filter == null || filter.isBlank());
        for (DeferredItem<? extends Item> item : PenglaiEquipmentItems.allEquipmentItems()) {
            String path = item.getId().getPath();
            if (v4Only && !V4_VOXEL_WEAPON_IDS.contains(path)) {
                continue;
            }
            if (DynamicQaScenario.matchesItemFilter(path, filter)) {
                this.heldItems.add(item);
            }
        }
        startWatchdog();
    }

    public static void install() {
        if (!Boolean.getBoolean("penglai.dynamicQa")) {
            return;
        }
        if (!INSTALLED.compareAndSet(false, true)) {
            return;
        }
        INSTANCE = new PenglaiDynamicVisualHarness();
        NeoForge.EVENT_BUS.addListener(INSTANCE::onScreenOpening);
        NeoForge.EVENT_BUS.addListener(INSTANCE::onClientTickPost);
        NeoForge.EVENT_BUS.addListener(INSTANCE::onRenderFramePost);
        LOGGER.info("PenglaiDynamicVisualHarness activated (phase={}, lighting={}, filter='{}', out={})",
                INSTANCE.phase, INSTANCE.lightingSetting, INSTANCE.filter, INSTANCE.outDir.toAbsolutePath());
    }

    private void startWatchdog() {
        Thread watchdog = new Thread(() -> {
            try {
                boolean finished = doneLatch.await(WATCHDOG_TIMEOUT_SEC, TimeUnit.SECONDS);
                if (!finished && finalized.compareAndSet(false, true)) {
                    timedOut.set(true);
                    String msg = "Watchdog timeout after " + WATCHDOG_TIMEOUT_SEC + "s in state=" + state
                            + " caseIndex=" + caseIndex + " lightingIndex=" + lightingIndex;
                    LOGGER.error(msg);
                    errors.add(msg);
                    writeManifestSafe();
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(mc::stop);
                    Thread.sleep(5000L);
                    Runtime.getRuntime().halt(0);
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "penglai-qa-watchdog");
        watchdog.setDaemon(true);
        watchdog.start();
    }

    private void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof TitleScreen && state == State.WAIT_TITLE) {
            titleReady = true;
            stateTicks = 0;
        }
    }

    private void onClientTickPost(ClientTickEvent.Post event) {
        if (state == State.DONE) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        try {
            if (!windowConfigured && mc.getWindow() != null) {
                windowConfigured = true;
                mc.options.pauseOnLostFocus = false;
                mc.options.bobView().set(false);
                mc.options.fov().set(74);
                mc.options.renderDistance().set(12);
                if (mc.getWindow().getWidth() != targetWidth || mc.getWindow().getHeight() != targetHeight) {
                    mc.getWindow().setWindowed(targetWidth, targetHeight);
                }
                // 双重防御：DynamicQaWindowMixin 已在第 0ms 隐身创建，此处再次确保绝不显窗或抢焦点
                org.lwjgl.glfw.GLFW.glfwHideWindow(mc.getWindow().getWindow());
            }
            if (mc.mouseHandler != null && mc.mouseHandler.isMouseGrabbed()) {
                mc.mouseHandler.releaseMouse();
            }
            if (lockCamera && mc.player != null) {
                applyLockedRotation(mc.player, lockedYaw, lockedPitch);
            }
            int camId = activeCamAnchorEntityId.get();
            if (camId != -1 && mc.level != null) {
                Entity camEntity = mc.level.getEntity(camId);
                if (camEntity != null) {
                    applyLockedRotation(camEntity, activeCamAnchorYaw, activeCamAnchorPitch);
                    if (mc.getCameraEntity() != camEntity) {
                        mc.setCameraEntity(camEntity);
                    }
                }
            }
            if (awaitingCaptureCompletion || pendingCapture != null) {
                return;
            }
            stateTicks++;
            switch (state) {
                case WAIT_TITLE -> tickWaitTitle(mc);
                case WAIT_WORLD_LOAD -> tickWaitWorldLoad(mc);
                case BUILD_STAGE -> tickBuildStage(mc);
                case STAGE_A_V4_HUD -> tickStageAV4Hud(mc);
                case STAGE_A_UI_INV -> tickStageAUiInv(mc);
                case STAGE_A_UI_TABS -> tickStageAUiTabs(mc);
                case STAGE_A_HELD -> tickStageAHeld(mc);
                case STAGE_B_SETUP_LIGHTING -> tickStageBSetupLighting(mc);
                case STAGE_B_WARMUP -> tickStageBWarmup(mc);
                case STAGE_B_RUN_CASE -> tickStageBRunCase(mc);
                case STAGE_B_CLEANUP_WAIT -> tickStageBCleanupWait(mc);
                case FINALIZE -> tickFinalize(mc);
                case DONE -> {
                }
            }
        } catch (Throwable t) {
            recordError("Client tick error in state " + state, t);
            transition(State.FINALIZE);
        }
    }

    private void onRenderFramePost(RenderFrameEvent.Post event) {
        if (state == State.DONE) {
            return;
        }
        long now = System.nanoTime();
        if (state == State.STAGE_B_RUN_CASE && lastFrameNanos != 0L) {
            float ms = (now - lastFrameNanos) / 1_000_000.0F;
            if (ms > 0.05F && ms < 2000.0F) {
                if (caseSpawned) {
                    caseFrameMsSum += ms;
                    if (ms > caseMaxFrameMs) {
                        caseMaxFrameMs = ms;
                    }
                    caseFrameSamples++;
                } else if (!caseF0Ready) {
                    f0FrameMsSum += ms;
                    f0FrameSamples++;
                }
            }
        }
        lastFrameNanos = now;

        if (pendingCapture == null) {
            return;
        }
        if (settleFramesBeforeCapture > 0) {
            settleFramesBeforeCapture--;
            return;
        }
        CaptureRequest req = pendingCapture;
        pendingCapture = null;
        awaitingCaptureCompletion = true;
        Minecraft mc = Minecraft.getInstance();
        try {
            BufferedImage image = grabFramebuffer(mc);
            capturedCount.incrementAndGet();
            manifestShots.add(new ManifestShot(req.label(), req.rawPath().getFileName().toString(),
                    relativizePath(req.rawPath())));
            if (req.callback() != null) {
                req.callback().onCaptured(image, req.rawPath());
            } else {
                submitWritePng(image, req.rawPath());
            }
        } catch (Throwable t) {
            recordError("Screenshot capture failed for " + req.rawPath(), t);
        } finally {
            awaitingCaptureCompletion = false;
        }
    }

    private void tickWaitTitle(Minecraft mc) {
        if (worldCreateRequested) {
            return;
        }
        if (!(mc.screen instanceof TitleScreen) && !titleReady) {
            return;
        }
        if (mc.getOverlay() != null || stateTicks < 6) {
            return;
        }
        worldCreateRequested = true;
        deleteOldTempWorld(mc);
        GameRules rules = new GameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        rules.getRule(GameRules.RULE_DOFIRETICK).set(false, null);
        rules.getRule(GameRules.RULE_MOBGRIEFING).set(false, null);
        rules.getRule(GameRules.RULE_KEEPINVENTORY).set(true, null);

        LevelSettings settings = new LevelSettings(
                WORLD_NAME,
                GameType.CREATIVE,
                false,
                Difficulty.EASY,
                true,
                rules,
                WorldDataConfiguration.DEFAULT
        );
        WorldOptions worldOptions = new WorldOptions(1024L, false, false);
        LOGGER.info("Creating temporary superflat QA world: {}", WORLD_NAME);
        mc.createWorldOpenFlows().createFreshLevel(
                WORLD_NAME,
                settings,
                worldOptions,
                PenglaiDynamicVisualHarness::createFlatDimensions,
                null
        );
        transition(State.WAIT_WORLD_LOAD);
    }

    private static WorldDimensions createFlatDimensions(RegistryAccess registries) {
        Registry<WorldPreset> presets = registries.registryOrThrow(Registries.WORLD_PRESET);
        return presets.getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions();
    }

    private void tickWaitWorldLoad(Minecraft mc) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server != null && mc.level != null && mc.player != null && mc.screen == null && mc.getOverlay() == null) {
            if (stateTicks >= 12) {
                transition(State.BUILD_STAGE);
            }
        }
    }

    private void tickBuildStage(Minecraft mc) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null) {
            transition(State.FINALIZE);
            return;
        }
        if (stateTicks == 1 && !arenaBuilt) {
            server.execute(() -> {
                try {
                    ServerLevel level = server.overworld();
                    level.setDayTime(DynamicQaScenario.LightingMode.DAY.dayTime);
                    level.setWeatherParameters(100000, 0, false, false);
                    buildPenglaiArena(level);
                    ServerPlayer sp = firstPlayer(server);
                    if (sp != null) {
                        sp.setGameMode(GameType.CREATIVE);
                        sp.setInvulnerable(true);
                        sp.getAbilities().flying = true;
                        sp.onUpdateAbilities();
                        sp.teleportTo(level, 0.5, DynamicQaScenario.ARENA_FLOOR_Y, 1.0, 180.0F, -8.0F);
                        populateShowcaseInventory(sp);
                    }
                    arenaBuilt = true;
                } catch (Throwable t) {
                    recordError("Failed to build Penglai QA arena", t);
                    arenaBuilt = true;
                }
            });
            return;
        }
        if (arenaBuilt && stateTicks >= 16) {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            lockCamera = true;
            lockedYaw = 180.0F;
            lockedPitch = -6.0F;
            if (DynamicQaScenario.shouldRunV4Hud(phase)) {
                resetV4HudState();
                transition(State.STAGE_A_V4_HUD);
            } else if (DynamicQaScenario.shouldRunUiTabs(phase)) {
                prepareUiTabs();
                transition(State.STAGE_A_UI_INV);
            } else if (DynamicQaScenario.shouldRunItems(phase)) {
                heldItemIndex = 0;
                heldCameraStep = 0;
                heldEquipped = false;
                transition(State.STAGE_A_HELD);
            } else {
                mc.options.hideGui = true;
                transition(State.STAGE_B_SETUP_LIGHTING);
            }
        }
    }

    private void resetV4HudState() {
        v4HudStep = 0;
        v4HudInitDone = false;
        v4HudStepPrepared = false;
        v4HudStepTicks = 0;
        v4HudZombieUuid = null;
        v4HudFrames = new BufferedImage[7];
    }

    private void tickStageAV4Hud(Minecraft mc) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) {
            transition(State.FINALIZE);
            return;
        }

        if (!v4HudInitDone) {
            v4HudInitDone = true;
            v4HudStepPrepared = false;
            v4HudStepTicks = 0;
            v4HudGuiScale = Math.max(1.0, mc.getWindow().getGuiScale());
            mc.setScreen(null);
            mc.options.hideGui = false;
            mc.options.fov().set(74);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            restoreCameraEntity(mc);
            lockCamera = true;
            lockedYaw = 180.0F;
            lockedPitch = 0.0F;
            server.execute(() -> {
                ServerLevel level = server.overworld();
                clearArena(level);
                level.setDayTime(DynamicQaScenario.LightingMode.DAY.dayTime);
                level.setWeatherParameters(100000, 0, false, false);
                ServerPlayer sp = firstPlayer(server);
                if (sp != null) {
                    sp.setGameMode(GameType.SURVIVAL);
                    sp.setInvulnerable(true);
                    sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    sp.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                    sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                    sp.teleportTo(level, 0.5, DynamicQaScenario.ARENA_FLOOR_Y, 1.0, 180.0F, 0.0F);
                    sp.setHealth(sp.getMaxHealth());
                    sp.inventoryMenu.broadcastChanges();
                }
                // 在玩家正前方 9 格放置静止无敌僵尸以触发 ArtTargetHudState 灵识锁敌
                LivingEntity zombie = spawnDummy(level, EntityType.ZOMBIE,
                        new Vec3(0.5, DynamicQaScenario.ARENA_FLOOR_Y, -8.0));
                if (zombie != null) {
                    zombie.setYRot(0.0F);
                    zombie.setYHeadRot(0.0F);
                    zombie.setYBodyRot(0.0F);
                    zombie.setHealth(zombie.getMaxHealth() * 0.72F);
                    v4HudZombieUuid = zombie.getUUID();
                }
            });
            return;
        }

        if (v4HudStep >= 7) {
            BufferedImage[] snapshot = v4HudFrames;
            double gs = v4HudGuiScale;
            Path sheetPath = outDir.resolve("sheets/v4_hud_cooldown_and_reticle.png");
            manifestShots.add(new ManifestShot("sheet_v4_hud", sheetPath.getFileName().toString(), relativizePath(sheetPath)));
            submitTask(() -> {
                try {
                    BufferedImage sheet = DynamicQaSheetComposer.composeV4HudSheet(snapshot, V4_HUD_LABELS, gs);
                    DynamicQaSheetComposer.writePng(sheet, sheetPath);
                } catch (IOException e) {
                    recordError("Failed to compose V4 HUD sheet", e);
                }
            });
            server.execute(() -> {
                ServerLevel level = server.overworld();
                if (v4HudZombieUuid != null) {
                    Entity z = level.getEntity(v4HudZombieUuid);
                    if (z != null) {
                        z.discard();
                    }
                    v4HudZombieUuid = null;
                }
                ServerPlayer sp = firstPlayer(server);
                if (sp != null) {
                    sp.setGameMode(GameType.CREATIVE);
                    sp.setInvulnerable(true);
                    sp.getAbilities().flying = true;
                    sp.onUpdateAbilities();
                    sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    CultivationData data = PenglaiAttachments.get(sp);
                    data.setStageIndex(CultivationStage.MORTAL.index());
                    for (int i = 0; i < CultivationData.ART_SLOTS; i++) {
                        data.setSlotCooldown(i, 0, 0);
                    }
                    CultivationService.applyRealmModifiers(sp, data);
                    CultivationService.sync(sp, data);
                }
            });
            if (DynamicQaScenario.shouldRunItems(phase)) {
                if (DynamicQaScenario.shouldRunUiTabs(phase)) {
                    prepareUiTabs();
                    transition(State.STAGE_A_UI_INV);
                } else {
                    heldItemIndex = 0;
                    heldCameraStep = 0;
                    heldEquipped = false;
                    transition(State.STAGE_A_HELD);
                }
            } else if (!vfxCases.isEmpty()) {
                transition(State.STAGE_B_SETUP_LIGHTING);
            } else {
                transition(State.FINALIZE);
            }
            return;
        }

        v4HudStepTicks++;
        PenglaiClientState.markInteraction();
        CultivationData clientData = PenglaiClientState.snapshot();

        switch (v4HudStep) {
            case 0 -> {
                if (!v4HudStepPrepared) {
                    v4HudStepPrepared = true;
                    v4HudStepTicks = 0;
                    applyV4HudPresetOnServer(server, CultivationStage.XIANTAI_3,
                            PenglaiArtRegistry.SUSHI_GUIYUAN,
                            PenglaiArtRegistry.JIUXIAO_THUNDER,
                            PenglaiArtRegistry.CANGHAI_FUTIAN,
                            1000, 1000, false, ItemStack.EMPTY);
                    return;
                }
                boolean locked = ArtTargetHudState.isVisible() && ArtTargetHudState.lockLerp() >= 0.85F;
                if (v4HudStepTicks == 8 || (locked && clientData.slotCooldownTicks(1) < 996)) {
                    setSlotCooldownOnServer(server, 1, 1000, 1000);
                }
                if ((locked && v4HudStepTicks >= 10 && clientData.slotCooldownTicks(1) >= 995) || v4HudStepTicks >= 28) {
                    captureV4HudFrame(0, "v4_hud_f0_t0.png");
                }
            }
            case 1 -> {
                if (clientData.slotCooldownTicks(1) <= 980 || v4HudStepTicks >= 36) {
                    captureV4HudFrame(1, "v4_hud_f1_t20.png");
                }
            }
            case 2 -> {
                if (clientData.slotCooldownTicks(1) <= 960 || v4HudStepTicks >= 36) {
                    captureV4HudFrame(2, "v4_hud_f2_t40.png");
                }
            }
            case 3 -> {
                if (clientData.slotCooldownTicks(1) <= 940 || v4HudStepTicks >= 36) {
                    captureV4HudFrame(3, "v4_hud_f3_t60.png");
                }
            }
            case 4 -> {
                if (!v4HudStepPrepared) {
                    v4HudStepPrepared = true;
                    v4HudStepTicks = 0;
                    setSlotCooldownOnServer(server, 1, 14, 1000);
                    return;
                }
                int cd = clientData.slotCooldownTicks(1);
                if ((cd > 0 && cd <= 13) || v4HudStepTicks >= 16) {
                    captureV4HudFrame(4, "v4_hud_f4_subsec.png");
                }
            }
            case 5 -> {
                if (!v4HudStepPrepared) {
                    v4HudStepPrepared = true;
                    v4HudStepTicks = 0;
                    applyV4HudPresetOnServer(server, CultivationStage.SIJI_1,
                            PenglaiArtRegistry.YULEI_SHU,
                            PenglaiArtRegistry.LUANGU_AXE,
                            PenglaiArtRegistry.XUSHEN_SHU,
                            0, 0, false, ItemStack.EMPTY);
                    return;
                }
                if (v4HudStepTicks >= 6) {
                    captureV4HudFrame(5, "v4_hud_f5_group2.png");
                }
            }
            case 6 -> {
                if (!v4HudStepPrepared) {
                    v4HudStepPrepared = true;
                    v4HudStepTicks = 0;
                    applyV4HudPresetOnServer(server, CultivationStage.LUNHAI_KUHAI,
                            PenglaiArtRegistry.YULEI_SHU,
                            PenglaiArtRegistry.LUANGU_AXE,
                            PenglaiArtRegistry.XUSHEN_SHU,
                            0, 0, false, new ItemStack(PenglaiEquipmentItems.QINGFENG_SPIRIT_SWORD.get()));
                    return;
                }
                if (v4HudStepTicks >= 8) {
                    captureV4HudFrame(6, "v4_hud_f6_kuhai.png");
                }
            }
            default -> v4HudStep = 7;
        }
    }

    private void captureV4HudFrame(int index, String fileName) {
        Path rawPath = outDir.resolve("raw/v4_hud/" + fileName);
        requestCapture("v4_hud", rawPath, 0, (img, path) -> {
            v4HudFrames[index] = img;
            submitWritePng(img, path);
            v4HudStep = index + 1;
            v4HudStepPrepared = false;
            v4HudStepTicks = 0;
        });
    }

    private static void applyV4HudPresetOnServer(IntegratedServer server,
                                                 CultivationStage stage,
                                                 ResourceLocation slot0,
                                                 ResourceLocation slot1,
                                                 ResourceLocation slot2,
                                                 int cdSlot1,
                                                 int maxCdSlot1,
                                                 boolean showAlchemy,
                                                 ItemStack mainHand) {
        server.execute(() -> {
            ServerPlayer sp = firstPlayer(server);
            if (sp == null) {
                return;
            }
            CultivationData data = PenglaiAttachments.get(sp);
            data.setStageIndex(stage.index());
            data.setExp(stage.isMaxStage() ? 0 : Math.round(stage.requiredExp() * 0.65F));
            data.setEquippedArt(0, slot0);
            data.setEquippedArt(1, slot1);
            data.setEquippedArt(2, slot2);
            data.setSlotCooldown(0, 0, 0);
            data.setSlotCooldown(1, cdSlot1, maxCdSlot1);
            data.setSlotCooldown(2, 0, 0);
            data.setAlchemyCodexLearned(showAlchemy);
            sp.setItemInHand(InteractionHand.MAIN_HAND, mainHand);
            sp.inventoryMenu.broadcastChanges();
            CultivationService.applyRealmModifiers(sp, data);
            CultivationService.sync(sp, data);
        });
    }

    private static void setSlotCooldownOnServer(IntegratedServer server, int slot, int cd, int maxCd) {
        server.execute(() -> {
            ServerPlayer sp = firstPlayer(server);
            if (sp == null) {
                return;
            }
            CultivationData data = PenglaiAttachments.get(sp);
            data.setSlotCooldown(slot, cd, maxCd);
            CultivationService.sync(sp, data);
        });
    }

    private void tickStageAUiInv(Minecraft mc) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (mc.player == null || server == null) {
            transition(State.FINALIZE);
            return;
        }
        // 创造模式下打开 InventoryScreen 会被自动重定向到创造物品栏，必须临时切至生存态以抓拍真实背包与法衣 3D 预览
        if (!invSurvivalRequested) {
            invSurvivalRequested = true;
            invOpened = false;
            invCaptured = false;
            mc.options.hideGui = false;
            server.execute(() -> {
                ServerPlayer sp = firstPlayer(server);
                if (sp != null) {
                    sp.setGameMode(GameType.SURVIVAL);
                    sp.inventoryMenu.broadcastChanges();
                }
            });
            return;
        }
        if (!invCaptured) {
            boolean isSurvival = mc.gameMode != null && mc.gameMode.getPlayerMode() == GameType.SURVIVAL;
            if (!invOpened) {
                if (!isSurvival && stateTicks < 16) {
                    return;
                }
                invOpened = true;
                invOpenedTick = stateTicks;
                mc.setScreen(new InventoryScreen(mc.player));
                parkCursorAway(mc);
                return;
            }
            if (stateTicks >= invOpenedTick + 5) {
                parkCursorAway(mc);
                double guiScale = mc.getWindow().getGuiScale();
                int cropW = (int) Math.ceil((176 + 24) * guiScale);
                int cropH = (int) Math.ceil((166 + 24) * guiScale);
                requestCapture("ui", outDir.resolve("raw/ui/ui_equipment_inventory.png"), 2, (img, path) -> {
                    submitWritePng(img, path);
                    BufferedImage crop = DynamicQaSheetComposer.cropCenteredGui(img, cropW, cropH, 2);
                    Path cropPath = outDir.resolve("raw/ui/ui_equipment_inventory_crop.png");
                    manifestShots.add(new ManifestShot("ui_crop", cropPath.getFileName().toString(), relativizePath(cropPath)));
                    submitWritePng(crop, cropPath);
                    invCaptured = true;
                    invCreativeRequestedTick = stateTicks;
                    mc.setScreen(null);
                    server.execute(() -> {
                        ServerPlayer sp = firstPlayer(server);
                        if (sp != null) {
                            sp.setGameMode(GameType.CREATIVE);
                            sp.getAbilities().flying = true;
                            sp.onUpdateAbilities();
                        }
                    });
                });
            }
            return;
        }
        boolean isCreative = mc.gameMode != null && mc.gameMode.getPlayerMode() == GameType.CREATIVE;
        if (isCreative || stateTicks >= invCreativeRequestedTick + 16) {
            transition(State.STAGE_A_UI_TABS);
        }
    }

    private void prepareUiTabs() {
        uiTabs.clear();
        uiTabs.add(new UiTabTarget("artifacts", PenglaiCreativeTabs.ARTIFACTS.get(), false));
        uiTabs.add(new UiTabTarget("herbs_alchemy", PenglaiCreativeTabs.HERBS_ALCHEMY.get(), true));
        uiTabs.add(new UiTabTarget("arts", PenglaiCreativeTabs.ARTS.get(), true));
        uiTabIndex = 0;
        uiTabSelected = false;
        uiTabScrolledBottom = false;
    }

    private void tickStageAUiTabs(Minecraft mc) {
        if (mc.player == null || mc.getConnection() == null) {
            transition(State.FINALIZE);
            return;
        }
        if (uiTabIndex >= uiTabs.size()) {
            mc.setScreen(null);
            mc.options.hideGui = false;
            heldItemIndex = 0;
            heldCameraStep = 0;
            heldEquipped = false;
            if (heldItems.isEmpty()) {
                transition(State.STAGE_B_SETUP_LIGHTING);
            } else {
                transition(State.STAGE_A_HELD);
            }
            return;
        }
        if (stateTicks == 1 && !(mc.screen instanceof CreativeModeInventoryScreen)) {
            mc.setScreen(new CreativeModeInventoryScreen(mc.player, mc.getConnection().enabledFeatures(), true));
            parkCursorAway(mc);
            return;
        }
        if (!uiTabSelected && stateTicks >= 4 && mc.screen instanceof CreativeModeInventoryScreen creative) {
            UiTabTarget target = uiTabs.get(uiTabIndex);
            selectCreativeTab(creative, target.tab());
            setCreativeScroll(creative, 0.0F);
            parkCursorAway(mc);
            uiTabSelected = true;
            uiTabScrolledBottom = false;
            stateTicks = 10;
            return;
        }
        if (uiTabSelected && stateTicks >= 14) {
            if (!(mc.screen instanceof CreativeModeInventoryScreen creative)) {
                uiTabSelected = false;
                uiTabScrolledBottom = false;
                stateTicks = 0;
                return;
            }
            parkCursorAway(mc);
            UiTabTarget target = uiTabs.get(uiTabIndex);
            String suffix = uiTabScrolledBottom ? "_bottom" : "";
            double guiScale = mc.getWindow().getGuiScale();
            int cropW = (int) Math.ceil((195 + 24) * guiScale);
            int cropH = (int) Math.ceil((136 + 68) * guiScale);
            Path rawPath = outDir.resolve("raw/ui/ui_creative_tab_" + target.id() + suffix + ".png");
            requestCapture("ui_tab", rawPath, 2, (img, path) -> {
                submitWritePng(img, path);
                BufferedImage crop = DynamicQaSheetComposer.cropCenteredGui(img, cropW, cropH, 2);
                Path cropPath = outDir.resolve("raw/ui/ui_creative_tab_" + target.id() + suffix + "_crop.png");
                manifestShots.add(new ManifestShot("ui_crop", cropPath.getFileName().toString(), relativizePath(cropPath)));
                submitWritePng(crop, cropPath);
                if (target.captureBottom() && !uiTabScrolledBottom && creative.getMenu().canScroll()) {
                    setCreativeScroll(creative, 1.0F);
                    parkCursorAway(mc);
                    uiTabScrolledBottom = true;
                    stateTicks = 10;
                } else {
                    uiTabIndex++;
                    uiTabSelected = false;
                    uiTabScrolledBottom = false;
                    stateTicks = 2;
                }
            });
        }
    }

    private void tickStageAHeld(Minecraft mc) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) {
            transition(State.FINALIZE);
            return;
        }
        if (heldItemIndex >= heldItems.size()) {
            restoreCameraEntity(mc);
            discardHeldSideCameraAnchor(server);
            if (!heldOverviewEntries.isEmpty()) {
                List<DynamicQaSheetComposer.HeldItemEntry> snapshot = new ArrayList<>(heldOverviewEntries);
                heldOverviewEntries.clear();
                Path sheetPath = outDir.resolve("sheets/equipment_held_overview.png");
                manifestShots.add(new ManifestShot("sheet_equipment", sheetPath.getFileName().toString(), relativizePath(sheetPath)));
                submitTask(() -> {
                    try {
                        BufferedImage sheet = DynamicQaSheetComposer.composeEquipmentOverview(snapshot);
                        DynamicQaSheetComposer.writePng(sheet, sheetPath);
                    } catch (IOException e) {
                        recordError("Failed to compose equipment overview sheet", e);
                    }
                });
            }
            server.execute(() -> {
                ServerPlayer sp = firstPlayer(server);
                if (sp != null) {
                    sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    sp.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                    sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                    sp.inventoryMenu.broadcastChanges();
                }
            });
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (vfxCases.isEmpty()) {
                transition(State.FINALIZE);
            } else {
                transition(State.STAGE_B_SETUP_LIGHTING);
            }
            return;
        }

        DeferredItem<? extends Item> def = heldItems.get(heldItemIndex);
        Item item = def.get();
        String itemId = def.getId().getPath();
        boolean isArmor = item == PenglaiEquipmentItems.LINGCAN_ROBE.get();

        if (!heldEquipped) {
            heldEquipped = true;
            heldFp = null;
            heldTpSide = null;
            heldTpBack = null;
            heldTpFront = null;
            heldCameraStep = 0;
            heldSideAnchorReady = false;
            heldSideAnchorSettleTicks = 0;
            // 原版 hideGui=true 会跳过 renderItemInHand，第一人称手持截图必须保持 hideGui=false
            mc.options.hideGui = false;
            mc.options.fov().set(74);
            restoreCameraEntity(mc);
            lockCamera = true;
            lockedYaw = 180.0F;
            lockedPitch = 2.0F;
            server.execute(() -> {
                ServerPlayer sp = firstPlayer(server);
                if (sp != null) {
                    sp.teleportTo(server.overworld(), 0.5, DynamicQaScenario.ARENA_FLOOR_Y, 1.0, 180.0F, 2.0F);
                    sp.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                    // 拍手持武器时不穿厚宽袍，避免遮挡手臂与握柄契合度
                    if (isArmor) {
                        sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                        sp.setItemSlot(EquipmentSlot.CHEST, new ItemStack(item));
                    } else {
                        sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                        sp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                    }
                    sp.inventoryMenu.broadcastChanges();
                }
            });
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            stateTicks = 0;
            return;
        }

        // 慢攻速重兵器（如 0.95 攻速重斧）需等攻击冷却蓄满与 mainHandHeight 完整回弹至 1.0F 再拍 1P
        if (heldCameraStep == 0 && stateTicks >= 32
                && (mc.player == null || mc.player.getAttackStrengthScale(1.0F) >= 0.999F || stateTicks >= 48)) {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            Path path = outDir.resolve("raw/held/" + itemId + "_fp.png");
            requestCapture("held_fp", path, 2, (img, p) -> {
                heldFp = img;
                submitWritePng(img, p);
                heldCameraStep = 1;
                heldSideAnchorReady = false;
                heldSideAnchorSettleTicks = 0;
                mc.options.hideGui = true;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                prepareHeldSideCameraAnchor(server);
                stateTicks = 0;
            });
            return;
        }
        if (heldCameraStep == 1) {
            int anchorId = activeCamAnchorEntityId.get();
            boolean clientSeesAnchor = anchorId != -1 && mc.level != null && mc.level.getEntity(anchorId) != null;
            if (!heldSideAnchorReady) {
                if (clientSeesAnchor || stateTicks >= 10) {
                    heldSideAnchorReady = true;
                    heldSideAnchorSettleTicks = 0;
                }
                return;
            }
            heldSideAnchorSettleTicks++;
            if (heldSideAnchorSettleTicks >= 3) {
                Path path = outDir.resolve("raw/held/" + itemId + "_tp_side.png");
                requestCapture("held_tp_side", path, 2, (img, p) -> {
                    heldTpSide = img;
                    submitWritePng(img, p);
                    restoreCameraEntity(mc);
                    discardHeldSideCameraAnchor(server);
                    heldCameraStep = 2;
                    mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                    stateTicks = 0;
                });
            }
            return;
        }
        if (heldCameraStep == 2 && stateTicks >= 3) {
            Path path = outDir.resolve("raw/held/" + itemId + "_tp_front.png");
            requestCapture("held_tp_front", path, 2, (img, p) -> {
                heldTpFront = img;
                submitWritePng(img, p);
                heldCameraStep = 3;
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                stateTicks = 0;
            });
            return;
        }
        if (heldCameraStep == 3 && stateTicks >= 3) {
            Path path = outDir.resolve("raw/held/" + itemId + "_tp_back.png");
            requestCapture("held_tp_back", path, 2, (img, p) -> {
                heldTpBack = img;
                submitWritePng(img, p);
                String displayName = new ItemStack(item).getHoverName().getString();
                heldOverviewEntries.add(new DynamicQaSheetComposer.HeldItemEntry(
                        itemId,
                        displayName,
                        DynamicQaSheetComposer.downscale(heldFp, 360, 202),
                        DynamicQaSheetComposer.downscale(heldTpSide, 360, 202),
                        DynamicQaSheetComposer.downscale(heldTpFront, 360, 202),
                        DynamicQaSheetComposer.downscale(heldTpBack, 360, 202)));
                heldFp = null;
                heldTpSide = null;
                heldTpFront = null;
                heldTpBack = null;
                heldItemIndex++;
                heldEquipped = false;
                stateTicks = 0;
            });
        }
    }

    private void prepareHeldSideCameraAnchor(IntegratedServer server) {
        server.execute(() -> {
            ServerLevel level = server.overworld();
            if (heldSideAnchorUuid != null) {
                Entity old = level.getEntity(heldSideAnchorUuid);
                if (old != null) {
                    old.discard();
                }
                heldSideAnchorUuid = null;
            }
            ArmorStand camAnchor = EntityType.ARMOR_STAND.create(level);
            if (camAnchor == null) {
                return;
            }
            // 玩家位于 (0.5, floor, 1.0) 面朝 -Z(yaw=180)，正右偏前 2.4m 垂直看向持武器右臂中心
            double eyeX = 2.80;
            double eyeY = DynamicQaScenario.ARENA_FLOOR_Y + 1.25;
            double eyeZ = 0.35;
            double targetX = 0.80;
            double targetY = DynamicQaScenario.ARENA_FLOOR_Y + 1.15;
            double targetZ = 0.65;
            double dx = targetX - eyeX;
            double dy = targetY - eyeY;
            double dz = targetZ - eyeZ;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
            camAnchor.setPos(eyeX, eyeY - camAnchor.getEyeHeight(), eyeZ);
            camAnchor.setInvisible(true);
            camAnchor.setNoGravity(true);
            camAnchor.setInvulnerable(true);
            camAnchor.addTag(DUMMY_TAG);
            applyLockedRotation(camAnchor, yaw, pitch);
            level.addFreshEntity(camAnchor);
            heldSideAnchorUuid = camAnchor.getUUID();
            activeCamAnchorYaw = yaw;
            activeCamAnchorPitch = pitch;
            activeCamAnchorEntityId.set(camAnchor.getId());
        });
    }

    private void discardHeldSideCameraAnchor(IntegratedServer server) {
        UUID uuid = heldSideAnchorUuid;
        if (uuid == null) {
            return;
        }
        heldSideAnchorUuid = null;
        server.execute(() -> {
            Entity e = server.overworld().getEntity(uuid);
            if (e != null) {
                e.discard();
            }
        });
    }

    private void tickStageBSetupLighting(Minecraft mc) {
        if (vfxCases.isEmpty() || lightingIndex >= lightingModes.size()) {
            transition(State.FINALIZE);
            return;
        }
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null) {
            transition(State.FINALIZE);
            return;
        }
        DynamicQaScenario.LightingMode mode = lightingModes.get(lightingIndex);
        if (!lightingApplied) {
            lightingApplied = true;
            mc.options.hideGui = true;
            server.execute(() -> {
                ServerLevel level = server.overworld();
                level.setDayTime(mode.dayTime);
                level.setWeatherParameters(100000, 0, false, false);
                clearArena(level);
                ServerPlayer sp = firstPlayer(server);
                if (sp != null) {
                    sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    sp.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                    sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                    sp.inventoryMenu.broadcastChanges();
                }
            });
            stateTicks = 0;
            return;
        }
        if (stateTicks >= 8) {
            caseIndex = 0;
            if (!warmupDone) {
                transition(State.STAGE_B_WARMUP);
            } else {
                clearClientParticles(mc);
                transition(State.STAGE_B_RUN_CASE);
            }
        }
    }

    private void tickStageBWarmup(Minecraft mc) {
        if (stateTicks == 1 && mc.player != null) {
            DynamicQaScenario.CameraPreset cam = DynamicQaScenario.CameraPreset.COSMIC_SKY;
            mc.options.hideGui = true;
            mc.options.fov().set(cam.fov);
            mc.options.renderDistance().set(12);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            lockCamera = true;
            lockedYaw = cam.yaw;
            lockedPitch = cam.pitch;
            IntegratedServer server = mc.getSingleplayerServer();
            if (server != null) {
                server.execute(() -> {
                    ServerPlayer sp = firstPlayer(server);
                    if (sp != null) {
                        sp.getAbilities().flying = true;
                        sp.onUpdateAbilities();
                        sp.teleportTo(server.overworld(), cam.playerX,
                                DynamicQaScenario.ARENA_FLOOR_Y + cam.playerYOffset,
                                cam.playerZ, cam.yaw, cam.pitch);
                    }
                });
            }
            return;
        }
        if (stateTicks == 16) {
            clearClientParticles(mc);
            clearV3VisualManagers();
        }
        // 12 区块山水演武场预热 20 tick，确保远山区块网格与着色器就绪再采集 F0/FPS 基准
        if (stateTicks >= 20) {
            warmupDone = true;
            lastFrameNanos = 0L;
            clearClientParticles(mc);
            clearV3VisualManagers();
            transition(State.STAGE_B_RUN_CASE);
        }
    }

    private void tickStageBRunCase(Minecraft mc) {
        if (caseIndex >= vfxCases.size()) {
            lightingIndex++;
            lightingApplied = false;
            transition(State.STAGE_B_SETUP_LIGHTING);
            return;
        }
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) {
            transition(State.FINALIZE);
            return;
        }
        DynamicQaScenario.LightingMode lighting = lightingModes.get(lightingIndex);
        DynamicQaScenario.VfxCase vfxCase = vfxCases.get(caseIndex);

        if (!caseF0Ready && !caseSpawned) {
            DynamicQaScenario.CameraPreset cam = vfxCase.camera();
            if (caseBaselineTicks == 0) {
                clearClientParticles(mc);
                clearV3VisualManagers();
                caseServerTicks = 0;
                nextFrameSlot = 0;
                currentCaptureTicks = vfxCase.captureTicks();
                currentCaseFrames = new BufferedImage[5];
                activeOrbIds.clear();
                activeCageId = null;
                activeTribulationStruck = false;
                activeCamAnchorEntityId.set(-1);
                f0FrameMsSum = 0.0F;
                f0FrameSamples = 0;
                caseF0AvgFps = 0.0F;
                caseFrameMsSum = 0.0F;
                caseMaxFrameMs = 0.0F;
                caseFrameSamples = 0;
                caseParticleSample = "N/A";
                caseDebrisSample = 0;
                caseSkySample = "NONE";
                lastFrameNanos = 0L;

                mc.options.hideGui = true;
                mc.options.fov().set(cam.fov);
                mc.options.setCameraType(cam.thirdPersonBack ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
                restoreCameraEntity(mc);
                lockCamera = true;
                lockedYaw = cam.yaw;
                lockedPitch = cam.pitch;
                applyLockedRotation(mc.player, cam.yaw, cam.pitch);

                server.execute(() -> {
                    ServerLevel level = server.overworld();
                    ServerPlayer sp = firstPlayer(server);
                    if (sp == null) {
                        return;
                    }
                    sp.getAbilities().flying = true;
                    sp.onUpdateAbilities();
                    sp.teleportTo(level, cam.playerX,
                            DynamicQaScenario.ARENA_FLOOR_Y + cam.playerYOffset,
                            cam.playerZ, cam.yaw, cam.pitch);
                    prepareDetachedCameraAnchorIfNeeded(level, vfxCase);
                });
            }
            caseBaselineTicks++;
            if (caseBaselineTicks >= 6) {
                float f0Ms = f0FrameSamples > 0 ? f0FrameMsSum / f0FrameSamples : 0.0F;
                caseF0AvgFps = f0Ms > 0.001F ? 1000.0F / f0Ms : Math.max(0.0F, mc.getFps());
                Path f0Path = outDir.resolve("raw/" + lighting.id + "/" + vfxCase.id() + "_f0.png");
                requestCapture("vfx_f0_" + lighting.id, f0Path, 2, (img, path) -> {
                    currentCaseFrames[0] = img;
                    submitWritePng(img, path);
                    caseF0Ready = true;
                    caseBaselineTicks = 0;
                    lastFrameNanos = 0L;
                });
            }
            return;
        }

        if (!caseSpawned) {
            caseSpawned = true;
            caseServerTicks = 0;
            nextFrameSlot = 0;
            lastFrameNanos = 0L;
            DynamicQaScenario.CameraPreset cam = vfxCase.camera();
            server.execute(() -> {
                try {
                    ServerLevel level = server.overworld();
                    ServerPlayer sp = firstPlayer(server);
                    if (sp == null) {
                        return;
                    }
                    sp.teleportTo(level, cam.playerX,
                            DynamicQaScenario.ARENA_FLOOR_Y + cam.playerYOffset,
                            cam.playerZ, cam.yaw, cam.pitch);
                    spawnScenarioOnServer(level, sp, vfxCase);
                } catch (Throwable t) {
                    recordError("Failed to spawn QA case " + vfxCase.id(), t);
                }
            });
            return;
        }

        caseServerTicks++;
        final int tickNow = caseServerTicks;
        if (vfxCase.spawnKind() == DynamicQaScenario.SpawnKind.TRIBULATION_LIGHTNING
                || vfxCase.spawnKind() == DynamicQaScenario.SpawnKind.REFINING_CAGE) {
            server.execute(() -> tickSpecialScenarioOnServer(server.overworld(), vfxCase, tickNow));
        }

        if (nextFrameSlot < 4 && caseServerTicks >= currentCaptureTicks[nextFrameSlot]) {
            int slot = nextFrameSlot;
            if (slot == 1) {
                if (mc.particleEngine != null) {
                    caseParticleSample = mc.particleEngine.countParticles();
                }
                caseDebrisSample = queryV3DebrisCount();
                caseSkySample = queryV3SkyState();
            } else if (slot == 2 && caseDebrisSample == 0) {
                caseDebrisSample = queryV3DebrisCount();
                if ("NONE".equals(caseSkySample)) {
                    caseSkySample = queryV3SkyState();
                }
            }
            Path rawPath = outDir.resolve("raw/" + lighting.id + "/" + vfxCase.id() + "_f" + (slot + 1) + ".png");
            requestCapture("vfx_" + lighting.id, rawPath, 0, (img, path) -> {
                currentCaseFrames[slot + 1] = img;
                submitWritePng(img, path);
                nextFrameSlot++;
                if (nextFrameSlot >= 4) {
                    finalizeCurrentCase(lighting, vfxCase, mc);
                }
            });
        }
    }

    private void finalizeCurrentCase(DynamicQaScenario.LightingMode lighting,
                                     DynamicQaScenario.VfxCase vfxCase,
                                     Minecraft mc) {
        BufferedImage[] framesSnapshot = currentCaseFrames;
        currentCaseFrames = new BufferedImage[5];

        float f0Fps = caseF0AvgFps;
        float avgMs = caseFrameSamples > 0 ? caseFrameMsSum / caseFrameSamples : 0.0F;
        float avgFps = avgMs > 0.001F ? 1000.0F / avgMs : Math.max(0.0F, mc.getFps());
        float minFps = caseMaxFrameMs > 0.001F ? 1000.0F / caseMaxFrameMs : avgFps;
        String particleInfo = caseParticleSample;
        int debrisCount = caseDebrisSample;
        String skyState = caseSkySample;

        Path sheetPath = outDir.resolve("sheets/" + lighting.id + "_" + vfxCase.id() + ".png");
        manifestCases.add(new ManifestCaseStats(
                lighting.id, vfxCase.id(), vfxCase.archetypeLabel(),
                f0Fps, minFps, avgFps, avgMs, particleInfo, debrisCount, skyState, relativizePath(sheetPath)
        ));
        submitTask(() -> {
            try {
                BufferedImage sheet = DynamicQaSheetComposer.composeTimelineSheet(
                        lighting, vfxCase, framesSnapshot, f0Fps, minFps, avgFps, avgMs,
                        particleInfo, debrisCount, skyState);
                DynamicQaSheetComposer.writePng(sheet, sheetPath);
            } catch (IOException e) {
                recordError("Failed to compose timeline sheet " + sheetPath, e);
            }
        });

        restoreCameraEntity(mc);
        clearClientParticles(mc);
        clearV3VisualManagers();
        IntegratedServer server = mc.getSingleplayerServer();
        if (server != null) {
            server.execute(() -> clearArena(server.overworld()));
        }
        transition(State.STAGE_B_CLEANUP_WAIT);
    }

    private void tickStageBCleanupWait(Minecraft mc) {
        if (stateTicks == 1) {
            restoreCameraEntity(mc);
            clearClientParticles(mc);
            clearV3VisualManagers();
        }
        if (stateTicks >= 10) {
            clearClientParticles(mc);
            clearV3VisualManagers();
            caseIndex++;
            caseSpawned = false;
            caseF0Ready = false;
            caseBaselineTicks = 0;
            transition(State.STAGE_B_RUN_CASE);
        }
    }

    private static final String[] V3_MANAGER_CLASSES = {
            "cn.star.penglai.client.renderer.vfx.CelestialPhenomenonManager",
            "cn.star.penglai.client.renderer.vfx.FloatingBlockDebrisManager",
            "cn.star.penglai.client.renderer.vfx.TerrainOverlayDecalManager",
            "cn.star.penglai.client.renderer.vfx.PenglaiCameraImpulse"
    };

    private static void clearV3VisualManagers() {
        for (String className : V3_MANAGER_CLASSES) {
            try {
                Class<?> cls = Class.forName(className);
                try {
                    cls.getMethod("clearAll").invoke(null);
                } catch (NoSuchMethodException ignored) {
                    cls.getMethod("clear").invoke(null);
                }
            } catch (Throwable ignored) {
                // 并发组尚未落盘时静默跳过，联编后自动生效清空天象/浮石/贴地覆层/震动
            }
        }
    }

    private static int queryV3DebrisCount() {
        try {
            Class<?> cls = Class.forName("cn.star.penglai.client.renderer.vfx.FloatingBlockDebrisManager");
            Object res = cls.getMethod("activeCount").invoke(null);
            return res instanceof Number n ? n.intValue() : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static String queryV3SkyState() {
        try {
            Class<?> cls = Class.forName("cn.star.penglai.client.renderer.vfx.CelestialPhenomenonManager");
            try {
                Object res = cls.getMethod("debugSummary").invoke(null);
                if (res != null) {
                    return res.toString();
                }
            } catch (NoSuchMethodException ignored) {
                Object active = cls.getMethod("hasActiveSky").invoke(null);
                return Boolean.TRUE.equals(active) ? "ACTIVE" : "NONE";
            }
        } catch (Throwable ignored) {
        }
        return "NONE";
    }

    private void restoreCameraEntity(Minecraft mc) {
        activeCamAnchorEntityId.set(-1);
        if (mc.player != null && mc.getCameraEntity() != mc.player) {
            mc.setCameraEntity(mc.player);
        }
    }

    private static void clearClientParticles(Minecraft mc) {
        if (mc.particleEngine != null && mc.level != null) {
            // setLevel(同实例) 是 public API，内部直接清空 particles/particlesToAdd/trackingEmitters/trackedParticleCounts
            mc.particleEngine.setLevel(mc.level);
        }
    }

    private void tickFinalize(Minecraft mc) {
        if (finalized.compareAndSet(false, true)) {
            lockCamera = false;
            restoreCameraEntity(mc);
            LOGGER.info("Finalizing PenglaiDynamicVisualHarness: {} shots captured, {} errors",
                    capturedCount.get(), errors.size());
            ioPool.shutdown();
            try {
                ioPool.awaitTermination(30L, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            writeManifestSafe();
            doneLatch.countDown();
            transition(State.DONE);
            mc.stop();
            Thread exitGuard = new Thread(() -> {
                try {
                    Thread.sleep(8000L);
                } catch (InterruptedException ignored) {
                }
                Runtime.getRuntime().halt(0);
            }, "penglai-qa-exit-guard");
            exitGuard.setDaemon(true);
            exitGuard.start();
        }
    }

    private void spawnScenarioOnServer(ServerLevel level, ServerPlayer owner, DynamicQaScenario.VfxCase c) {
        Vec3 center = new Vec3(DynamicQaScenario.ARENA_CENTER_X,
                DynamicQaScenario.ARENA_FLOOR_Y + c.offsetY(),
                DynamicQaScenario.ARENA_CENTER_Z);

        switch (c.spawnKind()) {
            case ART_EFFECT -> spawnArtEffectCase(level, owner, c, center);
            case TRIBULATION_LIGHTNING -> {
                TribulationLightningEntity warn = PenglaiTribulationEntities.TRIBULATION_LIGHTNING.get().create(level);
                if (warn != null) {
                    warn.setPos(center.x, DynamicQaScenario.ARENA_FLOOR_Y, center.z);
                    warn.configure(12, 8, true, c.radius());
                    level.addFreshEntity(warn);
                }
            }
            case REFINING_CAGE -> {
                activeCageCenter = new Vec3(center.x, DynamicQaScenario.ARENA_FLOOR_Y, center.z);
                RefiningCageEntity cage = PenglaiRefiningEntities.REFINING_CAGE.get().create(level);
                if (cage != null) {
                    cage.setPos(activeCageCenter.x, activeCageCenter.y, activeCageCenter.z);
                    cage.setStyle(RefiningState.Style.byId(0));
                    cage.setPhaseId(0);
                    level.addFreshEntity(cage);
                    activeCageId = cage.getUUID();
                }
                double orbRadius = Math.max(2.35, RefiningState.ORB_ORBIT_RADIUS);
                for (int i = 0; i < 3; i++) {
                    RefiningCoreOrbEntity orb = PenglaiRefiningEntities.REFINING_CORE_ORB.get().create(level);
                    if (orb != null) {
                        // 配置 orbitCenter/index/style 并打上 QA 标签，配合 RefiningCoreOrbEntity 内的 QA 存活保护稳健公转
                        orb.configure(null, activeCageCenter, i, 45.0F, RefiningState.Style.byId(0));
                        double angle = i * (Math.PI * 2.0 / 3.0);
                        orb.setPos(
                                activeCageCenter.x + Math.cos(angle) * orbRadius,
                                activeCageCenter.y + 1.55,
                                activeCageCenter.z + Math.sin(angle) * orbRadius
                        );
                        orb.addTag(DUMMY_TAG);
                        level.addFreshEntity(orb);
                        activeOrbIds.add(orb.getUUID());
                    }
                }
            }
            case FORMATION_ARRAY -> {
                BlockPos corePos = new BlockPos(0, (int) DynamicQaScenario.ARENA_FLOOR_Y, -10);
                level.setBlock(corePos, PenglaiFormationBlocks.FORMATION_CORE.get().defaultBlockState(), 3);
                for (int[] off : FormationType.SPIRIT_GATHERING.pillarOffsets()) {
                    BlockPos pPos = corePos.offset(off[0], 0, off[1]);
                    level.setBlock(pPos, PenglaiFormationBlocks.FORMATION_PILLAR.get().defaultBlockState(), 3);
                }
                if (level.getBlockEntity(corePos) instanceof FormationCoreBlockEntity be) {
                    be.setFormationType(FormationType.SPIRIT_GATHERING);
                    be.addSpiritStones(16);
                    be.revalidateLayout(level, corePos);
                }
            }
        }
    }

    private void prepareDetachedCameraAnchorIfNeeded(ServerLevel level, DynamicQaScenario.VfxCase c) {
        String id = c.id();
        double eyeX, eyeY, eyeZ, targetX, targetY, targetZ;
        if (id.equals("xushen_chain")) {
            eyeX = 9.8;
            eyeY = DynamicQaScenario.ARENA_FLOOR_Y + 4.8;
            eyeZ = 5.3;
            targetX = 0.2;
            targetY = DynamicQaScenario.ARENA_FLOOR_Y + 11.5;
            targetZ = -11.5;
        } else if (id.equals("sushi_astrolabe")) {
            eyeX = 0.5;
            eyeY = DynamicQaScenario.ARENA_FLOOR_Y + 6.0;
            eyeZ = 20.0;
            targetX = 0.5;
            targetY = DynamicQaScenario.ARENA_FLOOR_Y + 14.5;
            targetZ = -10.0;
        } else {
            return;
        }
        ArmorStand camAnchor = EntityType.ARMOR_STAND.create(level);
        if (camAnchor == null) {
            return;
        }
        double dx = targetX - eyeX;
        double dy = targetY - eyeY;
        double dz = targetZ - eyeZ;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
        camAnchor.setPos(eyeX, eyeY - camAnchor.getEyeHeight(), eyeZ);
        camAnchor.setInvisible(true);
        camAnchor.setNoGravity(true);
        camAnchor.setInvulnerable(true);
        camAnchor.addTag(DUMMY_TAG);
        applyLockedRotation(camAnchor, yaw, pitch);
        level.addFreshEntity(camAnchor);
        activeCamAnchorYaw = yaw;
        activeCamAnchorPitch = pitch;
        activeCamAnchorEntityId.set(camAnchor.getId());
    }

    private void spawnArtEffectCase(ServerLevel level, ServerPlayer owner, DynamicQaScenario.VfxCase c, Vec3 center) {
        String id = c.id();
        if (id.equals("liuyun_trail")) {
            double yawRad = Math.toRadians(-72.0);
            double dx = -Math.sin(yawRad) * 6.0;
            double dz = Math.cos(yawRad) * 6.0;
            double y = DynamicQaScenario.ARENA_FLOOR_Y + 1.8;
            Vec3 start = new Vec3(DynamicQaScenario.ARENA_CENTER_X - dx, y, DynamicQaScenario.ARENA_CENTER_Z - dz);
            Vec3 end = new Vec3(DynamicQaScenario.ARENA_CENTER_X + dx, y, DynamicQaScenario.ARENA_CENTER_Z + dz);
            ArtEffectEntity e = ArtEffectEntity.spawn(level, owner, c.effectKind(), c.tier(),
                    start, c.radius(), c.length(), c.durationTicks(), c.colorHex(), 0.0F);
            e.setTargetPos(end);
            e.setYRotDeg(-72.0F);
            return;
        }
        if (id.equals("duanyin_rift")) {
            LivingEntity target = spawnDummy(level, EntityType.VILLAGER,
                    new Vec3(8.5, DynamicQaScenario.ARENA_FLOOR_Y, -12.0));
            Vec3 origin = new Vec3(-8.5, DynamicQaScenario.ARENA_FLOOR_Y + 2.6, -9.0);
            ArtEffectEntity line = ArtEffectEntity.spawn(level, owner, "duanyin_line", ArtTier.XIANTAI_IMMORTAL,
                    origin, 2.2F, 22.0F, c.durationTicks(), 0xFFE6E9F5, 0.0F);
            line.setTargetPos(new Vec3(8.5, DynamicQaScenario.ARENA_FLOOR_Y + 2.4, -12.0));
            if (target != null) {
                line.setTargetEntityUuid(target.getUUID());
            }
            ArtEffectEntity rift = ArtEffectEntity.spawn(level, owner, "suodi_rift", ArtTier.XIANTAI_IMMORTAL,
                    new Vec3(-9.0, DynamicQaScenario.ARENA_FLOOR_Y + 2.8, -12.5), 4.0F, 18.0F,
                    c.durationTicks(), 0xFF8BEAD8, 0.0F);
            rift.setTargetPos(new Vec3(7.5, DynamicQaScenario.ARENA_FLOOR_Y + 2.8, -15.5));
            return;
        }
        if (id.equals("dingxian_seal")) {
            LivingEntity target = spawnDummy(level, EntityType.VILLAGER,
                    new Vec3(DynamicQaScenario.ARENA_CENTER_X, DynamicQaScenario.ARENA_FLOOR_Y, DynamicQaScenario.ARENA_CENTER_Z));
            ArtEffectEntity seal = ArtEffectEntity.spawn(level, owner, c.effectKind(), c.tier(),
                    center, c.radius(), c.length(), c.durationTicks(), c.colorHex(), 0.0F);
            if (target != null) {
                seal.setTargetEntityUuid(target.getUUID());
            }
            return;
        }
        if (id.equals("xushen_chain")) {
            // 仅 SHENLIU_SHENGYAO / ZHENLONG_BOSS 满足 canSubjugateSaint，且 setNoAi 阻断其被动自愈
            LivingEntity saint = spawnDummy(level, PenglaiEntities.SHENLIU_SHENGYAO.get(),
                    new Vec3(5.0, DynamicQaScenario.ARENA_FLOOR_Y, -13.0));
            if (saint != null) {
                saint.setYRot(74.0F);
                saint.setYHeadRot(74.0F);
                saint.setYBodyRot(74.0F);
                saint.setHealth(Math.max(1.0F, saint.getMaxHealth() * 0.14F));
                if (saint instanceof ShenliuBossEntity sb) {
                    LOGGER.info("QA xushen_chain target ready: hp={}/{}, canSubjugate={}",
                            sb.getHealth(), sb.getMaxHealth(), sb.canBeSubjugatedByXushen());
                }
            }
            ArtEffectEntity chain = ArtEffectEntity.spawn(level, owner, c.effectKind(), c.tier(),
                    owner.position().add(0.0, 1.2, 0.0), c.radius(), c.length(), c.durationTicks(), c.colorHex(), 0.0F);
            if (saint != null) {
                chain.setTargetEntityUuid(saint.getUUID());
                chain.setTargetPos(saint.position().add(0.0, saint.getBbHeight() * 0.5, 0.0));
            }
            return;
        }

        if (id.equals("canghai_wave")) {
            Vec3 spawnPos = new Vec3(-4.0, DynamicQaScenario.ARENA_FLOOR_Y, -22.0);
            ArtEffectEntity entity = ArtEffectEntity.spawn(level, owner, c.effectKind(), c.tier(),
                    spawnPos, c.radius(), c.length(), c.durationTicks(), c.colorHex(), 0.0F);
            entity.setVelocityVec(new Vec3(c.velX(), 0.0, c.velZ()));
            entity.setYRotDeg(-30.0F);
            return;
        }
        if (id.equals("lihuo_phoenix")) {
            Vec3 spawnPos = new Vec3(-5.0, DynamicQaScenario.ARENA_FLOOR_Y + 5.0, -20.0);
            ArtEffectEntity entity = ArtEffectEntity.spawn(level, owner, c.effectKind(), c.tier(),
                    spawnPos, c.radius(), c.length(), c.durationTicks(), c.colorHex(), 0.0F);
            entity.setVelocityVec(new Vec3(c.velX(), 0.0, c.velZ()));
            entity.setYRotDeg(-42.0F);
            return;
        }

        double spawnX = c.velX() != 0.0F ? center.x - c.velX() * c.durationTicks() * 0.45 : center.x;
        Vec3 spawnPos = new Vec3(spawnX, center.y, center.z);
        ArtEffectEntity entity = ArtEffectEntity.spawn(level, owner, c.effectKind(), c.tier(),
                spawnPos, c.radius(), c.length(), c.durationTicks(), c.colorHex(), 0.0F);
        if (c.velX() != 0.0F || c.velZ() != 0.0F) {
            entity.setVelocityVec(new Vec3(c.velX(), 0.0, c.velZ()));
            entity.setYRotDeg(-90.0F);
        } else {
            entity.setYRotDeg(180.0F);
        }
    }

    private void tickSpecialScenarioOnServer(ServerLevel level, DynamicQaScenario.VfxCase c, int tickNow) {
        if (c.spawnKind() == DynamicQaScenario.SpawnKind.TRIBULATION_LIGHTNING && !activeTribulationStruck && tickNow >= 9) {
            activeTribulationStruck = true;
            TribulationLightningEntity strike = PenglaiTribulationEntities.TRIBULATION_LIGHTNING.get().create(level);
            if (strike != null) {
                strike.setPos(DynamicQaScenario.ARENA_CENTER_X, DynamicQaScenario.ARENA_FLOOR_Y, DynamicQaScenario.ARENA_CENTER_Z);
                strike.configure(34, 8, false, c.radius());
                level.addFreshEntity(strike);
            }
        } else if (c.spawnKind() == DynamicQaScenario.SpawnKind.REFINING_CAGE) {
            if (activeCageId != null) {
                Entity cageEntity = level.getEntity(activeCageId);
                if (cageEntity instanceof RefiningCageEntity cage) {
                    int desiredPhase = tickNow < 12 ? 0 : (tickNow < 30 ? 1 : 2);
                    if (cage.getPhaseId() != desiredPhase) {
                        cage.setPhaseId(desiredPhase);
                    }
                }
            }
            double orbRadius = Math.max(2.35, RefiningState.ORB_ORBIT_RADIUS);
            for (int i = 0; i < activeOrbIds.size(); i++) {
                Entity orb = level.getEntity(activeOrbIds.get(i));
                if (orb != null && orb.isAlive()) {
                    double angle = i * (Math.PI * 2.0 / 3.0) + tickNow * 0.085;
                    orb.setPos(
                            activeCageCenter.x + Math.cos(angle) * orbRadius,
                            activeCageCenter.y + 1.55 + Math.sin(tickNow * 0.14 + i * 2.1) * 0.20,
                            activeCageCenter.z + Math.sin(angle) * orbRadius
                    );
                }
            }
        }
    }

    private LivingEntity spawnDummy(ServerLevel level, EntityType<? extends LivingEntity> type, Vec3 pos) {
        LivingEntity entity = type.create(level);
        if (entity == null) {
            return null;
        }
        entity.setPos(pos.x, pos.y, pos.z);
        entity.setYRot(0.0F);
        entity.setYHeadRot(0.0F);
        entity.setInvulnerable(true);
        entity.setNoGravity(true);
        if (entity instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setPersistenceRequired();
        }
        entity.addTag(DUMMY_TAG);
        level.addFreshEntity(entity);
        return entity;
    }

    private void clearArena(ServerLevel level) {
        AABB box = new AABB(
                DynamicQaScenario.ARENA_CENTER_X - 64.0, DynamicQaScenario.ARENA_FLOOR_Y - 8.0, DynamicQaScenario.ARENA_CENTER_Z - 64.0,
                DynamicQaScenario.ARENA_CENTER_X + 64.0, DynamicQaScenario.ARENA_FLOOR_Y + 140.0, DynamicQaScenario.ARENA_CENTER_Z + 64.0
        );
        for (Entity e : level.getEntities((Entity) null, box, ent ->
                ent instanceof ArtEffectEntity
                        || ent instanceof TribulationLightningEntity
                        || ent instanceof RefiningCageEntity
                        || ent instanceof RefiningCoreOrbEntity
                        || ent.getTags().contains(DUMMY_TAG))) {
            e.discard();
        }
        activeOrbIds.clear();
        activeCageId = null;

        BlockPos corePos = new BlockPos(0, (int) DynamicQaScenario.ARENA_FLOOR_Y, -10);
        if (level.getBlockEntity(corePos) instanceof FormationCoreBlockEntity be) {
            be.clearFormation();
        }
        level.setBlock(corePos, Blocks.AIR.defaultBlockState(), 3);
        for (FormationType ft : FormationType.values()) {
            for (int[] off : ft.pillarOffsets()) {
                BlockPos p = corePos.offset(off[0], 0, off[1]);
                if (level.getBlockState(p).is(PenglaiFormationBlocks.FORMATION_PILLAR.get())) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    private void buildPenglaiArena(ServerLevel level) {
        int floorY = (int) DynamicQaScenario.ARENA_FLOOR_Y - 1;
        BlockState whiteJade = PenglaiJadeBlocks.WHITE_JADE_BRICKS.get().defaultBlockState();
        BlockState chiseledJade = PenglaiJadeBlocks.CHISELED_WHITE_JADE.get().defaultBlockState();
        BlockState celadon = PenglaiJadeBlocks.CELADON_JADE_STELE_WALL.get().defaultBlockState();
        BlockState jadeRock = PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState();
        BlockState jadeStairs = PenglaiJadeBlocks.WHITE_JADE_STAIRS.get().defaultBlockState();
        BlockState balustrade = PenglaiJadeBlocks.WHITE_JADE_BALUSTRADE.get().defaultBlockState();
        BlockState moss = PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState sand = Blocks.SAND.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState shortGrass = Blocks.SHORT_GRASS.defaultBlockState();
        BlockState pillar = PenglaiJadeBlocks.WHITE_JADE_PILLAR.get().defaultBlockState();
        BlockState lantern = PenglaiJadeBlocks.JADE_LANTERN.get().defaultBlockState();
        BlockState pineLog = PenglaiNatureBlocks.AZURE_PINE_LOG.get().defaultBlockState();
        BlockState pineLeaves = PenglaiNatureBlocks.AZURE_PINE_LEAVES.get().defaultBlockState();
        BlockState peachLog = PenglaiNatureBlocks.PENGLAI_PEACH_LOG.get().defaultBlockState();
        BlockState peachLeaves = PenglaiNatureBlocks.PENGLAI_PEACH_LEAVES.get().defaultBlockState();
        BlockState orchid = PenglaiNatureBlocks.SPIRIT_ORCHID.get().defaultBlockState();
        BlockState lily = PenglaiNatureBlocks.MIST_LILY.get().defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // 1. 广域地面基座（覆盖至 12 区块视角近景与远景山脚，杜绝广角露边）
        for (int x = -48; x <= 48; x++) {
            for (int z = -60; z <= 32; z++) {
                boolean inPlaza = x >= -6 && x <= 5 && z >= -20 && z <= -4;
                boolean onBorder = inPlaza && (x == -6 || x == 5 || z == -20 || z == -4);
                boolean isCorner = (x == -6 || x == 5) && (z == -20 || z == -4);
                boolean inPond = x >= 3 && x <= 14 && z >= -15 && z <= -6;
                if (inPond) {
                    pos.set(x, floorY - 1, z);
                    level.setBlock(pos, sand, 2);
                    pos.set(x, floorY, z);
                    level.setBlock(pos, water, 2);
                    continue;
                }
                BlockState state = (Math.abs(x) <= 18 && z >= -28 && z <= 14) ? moss : grass;
                if (isCorner) {
                    state = chiseledJade;
                } else if (onBorder) {
                    state = celadon;
                } else if (inPlaza) {
                    state = whiteJade;
                }
                pos.set(x, floorY, z);
                level.setBlock(pos, state, 2);
            }
        }

        // 2. 中央阶梯高台（检验 TerrainConformMesh 贴阶与爬坡 0 悬空）
        for (int x = -4; x <= 4; x++) {
            for (int z = -25; z <= -21; z++) {
                pos.set(x, floorY + 1, z);
                level.setBlock(pos, celadon, 2);
                pos.set(x, floorY + 2, z);
                level.setBlock(pos, whiteJade, 2);
            }
            level.setBlock(new BlockPos(x, floorY + 1, -20), jadeStairs, 2);
            level.setBlock(new BlockPos(x, floorY + 2, -21), chiseledJade, 2);
        }
        level.setBlock(new BlockPos(-4, floorY + 3, -25), balustrade, 2);
        level.setBlock(new BlockPos(4, floorY + 3, -25), balustrade, 2);

        // 3. 左侧自然草坡（高差 0 -> +4 格，检验真实草/土方块碎屑与失重浮石多样性）
        for (int x = -22; x <= -7; x++) {
            for (int z = -24; z <= -2; z++) {
                double dx = (x + 15.0) / 8.0;
                double dz = (z + 13.0) / 11.0;
                double bell = Math.max(0.0, 1.0 - (dx * dx * 0.72 + dz * dz * 0.65));
                int h = (int) Math.round(bell * 4.2);
                if (h <= 0) {
                    continue;
                }
                for (int dy = 1; dy <= h; dy++) {
                    pos.set(x, floorY + dy, z);
                    level.setBlock(pos, dy == h ? grass : dirt, 2);
                }
                if (((x * 13 + z * 7) & 3) == 0) {
                    pos.set(x, floorY + h + 1, z);
                    level.setBlock(pos, ((x + z) & 1) == 0 ? shortGrass : orchid, 2);
                }
            }
        }

        // 4. 远景青岩山脉剪影（z = -92 ~ -60，高 24~46 格，烘托 AFTER_SKY 天穹异象真实景深）
        for (int x = -48; x <= 48; x++) {
            for (int z = -92; z <= -60; z++) {
                double ridgeZ = 1.0 - Math.abs((z + 76.0) / 16.0);
                double wave = 0.52
                        + 0.28 * Math.sin(x * 0.085 + 0.6)
                        + 0.22 * Math.cos(x * 0.17 - z * 0.06)
                        + 0.14 * Math.sin(x * 0.29 + 1.9);
                int peakH = (int) Math.round(Math.max(0.0, ridgeZ) * wave * 48.0);
                if (peakH <= 1) {
                    continue;
                }
                int baseY = Math.max(floorY + 1, floorY + peakH - 9);
                for (int y = baseY; y <= floorY + peakH; y++) {
                    int rel = y - floorY;
                    BlockState bs;
                    if (rel >= 36) {
                        bs = snow;
                    } else if (rel >= 28) {
                        bs = calcite;
                    } else if (rel >= 14) {
                        bs = ((x + y + z) & 3) == 0 ? jadeRock : stone;
                    } else {
                        bs = deepslate;
                    }
                    pos.set(x, y, z);
                    level.setBlock(pos, bs, 2);
                }
            }
        }

        // 5. 玉灯柱、青松与灵桃林（体素尺度参照物）
        int[][] lampCoords = {{-6, -4}, {5, -4}, {-6, -16}, {2, -16}};
        for (int[] c : lampCoords) {
            level.setBlock(new BlockPos(c[0], floorY + 1, c[1]), pillar, 2);
            level.setBlock(new BlockPos(c[0], floorY + 2, c[1]), lantern, 2);
        }

        int[][] pineCoords = {
                {-16, -22, 8}, {16, -20, 7}, {-20, -12, 9}, {20, -12, 8},
                {-26, -34, 10}, {24, -36, 9}, {-10, -40, 8}, {12, -42, 8}
        };
        for (int[] t : pineCoords) {
            int groundY = Math.max(floorY + 1, terrainTopHint(t[0], t[1], floorY));
            buildAzurePine(level, t[0], groundY, t[1], t[2], pineLog, pineLeaves);
        }

        int[][] peachCoords = {{-12, -8, 6}, {18, -6, 6}, {-24, -18, 7}, {28, -24, 6}};
        for (int[] t : peachCoords) {
            int groundY = Math.max(floorY + 1, terrainTopHint(t[0], t[1], floorY));
            buildAzurePine(level, t[0], groundY, t[1], t[2], peachLog, peachLeaves);
        }

        int[][] flowerCoords = {{-5, -14}, {2, -6}, {-3, -2}, {4, -3}, {-9, -20}, {16, -12}};
        for (int i = 0; i < flowerCoords.length; i++) {
            int[] f = flowerCoords[i];
            int fy = terrainTopHint(f[0], f[1], floorY);
            level.setBlock(new BlockPos(f[0], fy, f[1]), i % 2 == 0 ? orchid : lily, 2);
        }
    }

    private static int terrainTopHint(int x, int z, int floorY) {
        if (x >= -22 && x <= -7 && z >= -24 && z <= -2) {
            double dx = (x + 15.0) / 8.0;
            double dz = (z + 13.0) / 11.0;
            double bell = Math.max(0.0, 1.0 - (dx * dx * 0.72 + dz * dz * 0.65));
            return floorY + 1 + (int) Math.round(bell * 4.2);
        }
        return floorY + 1;
    }

    private void buildAzurePine(ServerLevel level, int x, int y0, int z, int height,
                                BlockState log, BlockState leaves) {
        for (int y = 0; y < height; y++) {
            level.setBlock(new BlockPos(x, y0 + y, z), log, 2);
        }
        int[] radii = {2, 2, 1, 1};
        for (int layer = 0; layer < radii.length; layer++) {
            int ly = y0 + height - 3 + layer;
            int r = radii[layer];
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > r + 1) {
                        continue;
                    }
                    if (dx == 0 && dz == 0 && ly < y0 + height) {
                        continue;
                    }
                    level.setBlock(new BlockPos(x + dx, ly, z + dz), leaves, 2);
                }
            }
        }
        level.setBlock(new BlockPos(x, y0 + height + 1, z), leaves, 2);
    }

    private void populateShowcaseInventory(ServerPlayer player) {
        List<DeferredItem<? extends Item>> equip = PenglaiEquipmentItems.allEquipmentItems();
        int slot = 0;
        for (DeferredItem<? extends Item> def : equip) {
            if (slot < 24) {
                player.getInventory().setItem(slot++, new ItemStack(def.get()));
            }
        }
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(PenglaiEquipmentItems.LINGCAN_ROBE.get()));

        ItemStack[] extras = {
                new ItemStack(PenglaiPillItems.MINOR_POE_PILL.get()),
                new ItemStack(PenglaiPillItems.REJUVENATION_JADE_PILL.get()),
                new ItemStack(PenglaiPillItems.GUIYUAN_DAHUAN_PILL.get()),
                new ItemStack(PenglaiPillItems.JULING_PEIYUAN_PILL.get()),
                new ItemStack(PenglaiHerbItems.FROST_JADE_LOTUS.get()),
                new ItemStack(PenglaiHerbItems.THUNDER_PURPLE_BAMBOO.get()),
                new ItemStack(PenglaiHerbItems.EMERALD_LINGZHI.get()),
                new ItemStack(PenglaiHerbItems.PHOENIX_FEATHER_GRASS.get()),
                PenglaiArtItems.createScroll(PenglaiArtRegistry.YULEI_SHU),
                PenglaiArtItems.createScroll(PenglaiArtRegistry.LIANGYI_SWORD_ARRAY),
                PenglaiArtItems.createScroll(PenglaiArtRegistry.JIUXIAO_THUNDER),
                PenglaiArtItems.createScroll(PenglaiArtRegistry.XINGHE_QINGXIE)
        };
        for (ItemStack extra : extras) {
            if (slot < 36) {
                player.getInventory().setItem(slot++, extra);
            }
        }
        player.inventoryMenu.broadcastChanges();
    }

    @SuppressWarnings("unchecked")
    private void selectCreativeTab(CreativeModeInventoryScreen screen, CreativeModeTab tab) {
        ensureCreativeReflection();
        if (creativePagesField == null || creativeSelectTabMethod == null) {
            return;
        }
        try {
            List<CreativeTabsScreenPage> pages = (List<CreativeTabsScreenPage>) creativePagesField.get(screen);
            for (CreativeTabsScreenPage page : pages) {
                if (page.getVisibleTabs().contains(tab)) {
                    screen.setCurrentPage(page);
                    creativeSelectTabMethod.invoke(screen, tab);
                    return;
                }
            }
            LOGGER.warn("Creative tab {} not found on any page", BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab));
        } catch (Throwable t) {
            recordError("Failed to switch creative tab", t);
        }
    }

    private void setCreativeScroll(CreativeModeInventoryScreen screen, float scroll) {
        ensureCreativeReflection();
        try {
            if (creativeScrollOffsField != null) {
                creativeScrollOffsField.setFloat(screen, scroll);
            }
            screen.getMenu().scrollTo(scroll);
        } catch (Throwable t) {
            recordError("Failed to scroll creative tab to " + scroll, t);
        }
    }

    private void ensureCreativeReflection() {
        if (creativeReflectTried) {
            return;
        }
        creativeReflectTried = true;
        try {
            creativePagesField = CreativeModeInventoryScreen.class.getDeclaredField("pages");
            creativePagesField.setAccessible(true);
            creativeScrollOffsField = CreativeModeInventoryScreen.class.getDeclaredField("scrollOffs");
            creativeScrollOffsField.setAccessible(true);
            creativeSelectTabMethod = CreativeModeInventoryScreen.class.getDeclaredMethod("selectTab", CreativeModeTab.class);
            creativeSelectTabMethod.setAccessible(true);
        } catch (Throwable t) {
            recordError("Failed to reflect CreativeModeInventoryScreen helpers", t);
        }
    }

    private void parkCursorAway(Minecraft mc) {
        try {
            if (mc.mouseHandler != null) {
                if (!mouseReflectTried) {
                    mouseReflectTried = true;
                    mouseXPosField = mc.mouseHandler.getClass().getDeclaredField("xpos");
                    mouseXPosField.setAccessible(true);
                    mouseYPosField = mc.mouseHandler.getClass().getDeclaredField("ypos");
                    mouseYPosField.setAccessible(true);
                }
                if (mouseXPosField != null && mouseYPosField != null) {
                    mouseXPosField.setDouble(mc.mouseHandler, 8.0);
                    mouseYPosField.setDouble(mc.mouseHandler, 8.0);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void requestCapture(String label, Path rawPath, int settleFrames, CaptureCallback callback) {
        this.settleFramesBeforeCapture = Math.max(0, settleFrames);
        this.pendingCapture = new CaptureRequest(label, rawPath, callback);
    }

    private static BufferedImage grabFramebuffer(Minecraft mc) {
        NativeImage nativeImage = Screenshot.takeScreenshot(mc.getMainRenderTarget());
        try {
            int w = nativeImage.getWidth();
            int h = nativeImage.getHeight();
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            int[] row = new int[w];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    // MC NativeImage 在小端平台返回 ABGR，转为 Java TYPE_INT_ARGB 且主帧缓冲强制不透明
                    int abgr = nativeImage.getPixelRGBA(x, y);
                    int b = (abgr >>> 16) & 0xFF;
                    int g = (abgr >>> 8) & 0xFF;
                    int r = abgr & 0xFF;
                    row[x] = 0xFF000000 | (r << 16) | (g << 8) | b;
                }
                out.setRGB(0, y, w, 1, row, 0, w);
            }
            return out;
        } finally {
            nativeImage.close();
        }
    }

    private void submitWritePng(BufferedImage img, Path path) {
        submitTask(() -> {
            try {
                DynamicQaSheetComposer.writePng(img, path);
            } catch (IOException e) {
                recordError("Failed to write PNG " + path, e);
            }
        });
    }

    private void submitTask(Runnable task) {
        if (!ioPool.isShutdown()) {
            ioPool.submit(task);
        }
    }

    private void deleteOldTempWorld(Minecraft mc) {
        Path savesDir = mc.getLevelSource().getBaseDir().toAbsolutePath().normalize();
        Path target = savesDir.resolve(WORLD_NAME).normalize();
        if (!target.startsWith(savesDir) || !Files.exists(target)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(target)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException e) {
            recordError("Failed to delete previous temp QA world " + target, e);
        }
    }

    private static ServerPlayer firstPlayer(IntegratedServer server) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        return players.isEmpty() ? null : players.get(0);
    }

    private static void applyLockedRotation(Entity entity, float yaw, float pitch) {
        entity.setYRot(yaw);
        entity.yRotO = yaw;
        entity.setXRot(pitch);
        entity.xRotO = pitch;
        entity.setYHeadRot(yaw);
        entity.setYBodyRot(yaw);
    }

    private void transition(State next) {
        this.state = next;
        this.stateTicks = 0;
    }

    private void recordError(String message, Throwable t) {
        String full = t == null ? message : message + ": " + t.getClass().getSimpleName() + ": " + t.getMessage();
        LOGGER.error(full, t);
        errors.add(full);
    }

    private String relativizePath(Path path) {
        try {
            return outDir.toAbsolutePath().normalize().relativize(path.toAbsolutePath().normalize())
                    .toString().replace('\\', '/');
        } catch (IllegalArgumentException ignored) {
            return path.toString().replace('\\', '/');
        }
    }

    private void writeManifestSafe() {
        try {
            Files.createDirectories(outDir);
            double elapsedSec = (System.nanoTime() - startNanos) / 1_000_000_000.0;
            StringBuilder sb = new StringBuilder(4096);
            sb.append("{\n");
            sb.append("  \"timestamp\": \"").append(jsonEscape(Instant.now().toString())).append("\",\n");
            sb.append("  \"phase\": \"").append(jsonEscape(phase)).append("\",\n");
            sb.append("  \"lighting\": \"").append(jsonEscape(lightingSetting)).append("\",\n");
            sb.append("  \"filter\": \"").append(jsonEscape(filter)).append("\",\n");
            sb.append("  \"resolution\": \"").append(targetWidth).append('x').append(targetHeight).append("\",\n");
            sb.append("  \"elapsedSeconds\": ").append(String.format(Locale.ROOT, "%.2f", elapsedSec)).append(",\n");
            sb.append("  \"timedOut\": ").append(timedOut.get()).append(",\n");
            sb.append("  \"capturedCount\": ").append(capturedCount.get()).append(",\n");
            sb.append("  \"cases\": [\n");
            for (int i = 0; i < manifestCases.size(); i++) {
                ManifestCaseStats cs = manifestCases.get(i);
                sb.append("    {")
                        .append("\"lighting\":\"").append(jsonEscape(cs.lighting())).append("\",")
                        .append("\"id\":\"").append(jsonEscape(cs.id())).append("\",")
                        .append("\"archetype\":\"").append(jsonEscape(cs.archetype())).append("\",")
                        .append("\"f0AvgFps\":").append(String.format(Locale.ROOT, "%.1f", cs.f0AvgFps())).append(',')
                        .append("\"minFps\":").append(String.format(Locale.ROOT, "%.1f", cs.minFps())).append(',')
                        .append("\"avgFps\":").append(String.format(Locale.ROOT, "%.1f", cs.avgFps())).append(',')
                        .append("\"avgFrameMs\":").append(String.format(Locale.ROOT, "%.2f", cs.avgFrameMs())).append(',')
                        .append("\"particles\":\"").append(jsonEscape(cs.particles())).append("\",")
                        .append("\"debrisCount\":").append(cs.debrisCount()).append(',')
                        .append("\"skyState\":\"").append(jsonEscape(cs.skyState())).append("\",")
                        .append("\"sheet\":\"").append(jsonEscape(cs.sheetPath())).append("\"")
                        .append('}').append(i + 1 < manifestCases.size() ? ",\n" : "\n");
            }
            sb.append("  ],\n");
            sb.append("  \"shots\": [\n");
            for (int i = 0; i < manifestShots.size(); i++) {
                ManifestShot s = manifestShots.get(i);
                sb.append("    {")
                        .append("\"category\":\"").append(jsonEscape(s.category())).append("\",")
                        .append("\"id\":\"").append(jsonEscape(s.id())).append("\",")
                        .append("\"path\":\"").append(jsonEscape(s.path())).append("\"")
                        .append('}').append(i + 1 < manifestShots.size() ? ",\n" : "\n");
            }
            sb.append("  ],\n");
            sb.append("  \"errors\": [\n");
            for (int i = 0; i < errors.size(); i++) {
                sb.append("    \"").append(jsonEscape(errors.get(i))).append("\"")
                        .append(i + 1 < errors.size() ? ",\n" : "\n");
            }
            sb.append("  ]\n");
            sb.append("}\n");
            Files.writeString(outDir.resolve("qa_manifest.json"), sb.toString(), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            LOGGER.error("Failed to write qa_manifest.json", t);
        }
    }

    private static String jsonEscape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.toString();
    }

    private static int parseIntProp(String key, int def, int min, int max) {
        String raw = System.getProperty(key);
        if (raw == null || raw.isBlank()) {
            return def;
        }
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(raw.trim())));
        } catch (NumberFormatException ignored) {
            return def;
        }
    }
}
