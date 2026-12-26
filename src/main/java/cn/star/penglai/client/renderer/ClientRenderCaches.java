package cn.star.penglai.client.renderer;

import cn.star.penglai.client.renderer.art.ArtEffectRenderer;
import cn.star.penglai.client.renderer.art.ArtProceduralTextures;
import cn.star.penglai.client.renderer.entity.ImmortalHerbMobRenderer;
import cn.star.penglai.client.renderer.entity.RefiningCageRenderer;
import cn.star.penglai.client.renderer.entity.RefiningCoreOrbRenderer;
import cn.star.penglai.client.renderer.entity.SafeEntityGeoModel;
import cn.star.penglai.client.renderer.equipment.PenglaiEquipmentClientModels;
import cn.star.penglai.client.renderer.tribulation.TribulationLightningRenderer;
import cn.star.penglai.client.renderer.vfx.CelestialPhenomenonManager;
import cn.star.penglai.client.renderer.vfx.FloatingBlockDebrisManager;
import cn.star.penglai.client.renderer.vfx.PenglaiCameraImpulse;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxRenderTypes;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.TerrainConformMesh;
import cn.star.penglai.client.renderer.vfx.TerrainOverlayDecalManager;
import cn.star.penglai.client.renderer.vfx.VoxelAvatarRenderer;
import cn.star.penglai.client.ui.PenglaiHudOverlay;
import cn.star.penglai.client.ui.PenglaiUiRenderer;
import cn.star.penglai.client.renderer.block.CultivatedHerbBlockEntityRenderer;
import cn.star.penglai.client.renderer.block.FormationCoreBlockEntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class ClientRenderCaches {
    private static final int MAX_RENDER_TYPES = 128;

    private static final AtomicInteger RESOURCE_GENERATION = new AtomicInteger(1);
    private static final Map<ResourceLocation, RenderType> TRANSLUCENT_EMISSIVE_TYPES = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> CUTOUT_NO_CULL_TYPES = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> TRANSLUCENT_TYPES = new ConcurrentHashMap<>();

    private ClientRenderCaches() {
    }

    public static int resourceGeneration() {
        return RESOURCE_GENERATION.get();
    }

    public static RenderType translucentEmissive(ResourceLocation texture) {
        RenderType cached = TRANSLUCENT_EMISSIVE_TYPES.get(texture);
        if (cached != null) {
            return cached;
        }
        if (TRANSLUCENT_EMISSIVE_TYPES.size() >= MAX_RENDER_TYPES) {
            TRANSLUCENT_EMISSIVE_TYPES.clear();
        }
        return TRANSLUCENT_EMISSIVE_TYPES.computeIfAbsent(texture, RenderType::entityTranslucentEmissive);
    }

    public static RenderType cutoutNoCull(ResourceLocation texture) {
        RenderType cached = CUTOUT_NO_CULL_TYPES.get(texture);
        if (cached != null) {
            return cached;
        }
        if (CUTOUT_NO_CULL_TYPES.size() >= MAX_RENDER_TYPES) {
            CUTOUT_NO_CULL_TYPES.clear();
        }
        return CUTOUT_NO_CULL_TYPES.computeIfAbsent(texture, RenderType::entityCutoutNoCull);
    }

    public static RenderType entityTranslucent(ResourceLocation texture) {
        RenderType cached = TRANSLUCENT_TYPES.get(texture);
        if (cached != null) {
            return cached;
        }
        if (TRANSLUCENT_TYPES.size() >= MAX_RENDER_TYPES) {
            TRANSLUCENT_TYPES.clear();
        }
        return TRANSLUCENT_TYPES.computeIfAbsent(texture, RenderType::entityTranslucent);
    }

    public static void onResourceReload() {
        RESOURCE_GENERATION.incrementAndGet();
        TRANSLUCENT_EMISSIVE_TYPES.clear();
        CUTOUT_NO_CULL_TYPES.clear();
        TRANSLUCENT_TYPES.clear();

        HerbGeoModel.clearCache();
        SafeEntityGeoModel.clearAllCaches();
        ImmortalHerbMobRenderer.clearBoneCache();
        FormationCoreBlockEntityRenderer.clearTextureCache();
        ArtEffectRenderer.clearGeoCache();
        TribulationLightningRenderer.clearGeoCache();
        RefiningCageRenderer.clearGeoCache();
        RefiningCoreOrbRenderer.clearGeoCache();
        PenglaiEquipmentClientModels.clearCache();
        ArtProceduralTextures.releaseAll();
        PenglaiVfxRenderTypes.clearCache();
        PenglaiVfxTextures.releaseAll();
        VoxelAvatarRenderer.clearCache();
        TerrainConformMesh.clearCache();
        CelestialPhenomenonManager.clearAll();
        FloatingBlockDebrisManager.clearAll();
        TerrainOverlayDecalManager.clearAll();
        PenglaiCameraImpulse.clearAll();
        CultivatedHerbBlockEntityRenderer.clearCache();
        PenglaiUiRenderer.clearCache();
        PenglaiHudOverlay.clearResourceCache();
    }

    public static void onWorldUnload() {
        HerbBlockRenderer.clearWorldCache();
        FormationCoreBlockEntityRenderer.clearWorldCache();
        CultivatedHerbBlockEntityRenderer.clearCache();
        ImmortalHerbMobRenderer.clearBoneCache();
        ArtProceduralTextures.releaseAll();
        PenglaiVfxRenderTypes.clearCache();
        PenglaiVfxTextures.releaseAll();
        VoxelAvatarRenderer.clearCache();
        TerrainConformMesh.clearCache();
        CelestialPhenomenonManager.clearAll();
        FloatingBlockDebrisManager.clearAll();
        TerrainOverlayDecalManager.clearAll();
        PenglaiCameraImpulse.clearAll();
    }
}
