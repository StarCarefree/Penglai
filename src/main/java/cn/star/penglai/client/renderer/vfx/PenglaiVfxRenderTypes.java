package cn.star.penglai.client.renderer.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class PenglaiVfxRenderTypes {
    private static final int MAX_CACHE = 128;

    private static final Map<ResourceLocation, RenderType> ADDITIVE_GLOW = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> ADDITIVE_CRISP = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> SOFT_VEIL = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> SCULPT_TRANSLUCENT = new ConcurrentHashMap<>();

    // LIGHTNING_TRANSPARENCY 为 SRC_ALPHA+ONE，避免 ADDITIVE_TRANSPARENCY(ONE,ONE) 破坏顶点 alpha 羽化
    private static final RenderType LIGHTNING_CORE = RenderType.create(
            "penglai_vfx_lightning_core",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setOutputState(RenderStateShard.TRANSLUCENT_TARGET)
                    .createCompositeState(false)
    );

    private PenglaiVfxRenderTypes() {
    }

    public static RenderType additiveGlow(ResourceLocation tex) {
        return getOrCreate(ADDITIVE_GLOW, tex, id -> RenderType.create(
                "penglai_vfx_additive_glow",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                1536,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_EYES_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(id, true, false))
                        .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setOutputState(RenderStateShard.TRANSLUCENT_TARGET)
                        .createCompositeState(false)
        ));
    }

    public static RenderType additiveCrisp(ResourceLocation tex) {
        return getOrCreate(ADDITIVE_CRISP, tex, id -> RenderType.create(
                "penglai_vfx_additive_crisp",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                1536,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_EYES_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(id, false, false))
                        .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setOutputState(RenderStateShard.TRANSLUCENT_TARGET)
                        .createCompositeState(false)
        ));
    }

    public static RenderType softVeil(ResourceLocation tex) {
        return getOrCreate(SOFT_VEIL, tex, id -> RenderType.create(
                "penglai_vfx_soft_veil",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                1536,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_EYES_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(id, true, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setOutputState(RenderStateShard.TRANSLUCENT_TARGET)
                        .createCompositeState(false)
        ));
    }

    public static RenderType sculptTranslucent(ResourceLocation tex) {
        return getOrCreate(SCULPT_TRANSLUCENT, tex, id -> RenderType.create(
                "penglai_vfx_sculpt_translucent",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                1536,
                true,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(id, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .createCompositeState(false)
        ));
    }

    public static RenderType lightningCore() {
        return LIGHTNING_CORE;
    }

    public static void clearCache() {
        ADDITIVE_GLOW.clear();
        ADDITIVE_CRISP.clear();
        SOFT_VEIL.clear();
        SCULPT_TRANSLUCENT.clear();
    }

    private static RenderType getOrCreate(Map<ResourceLocation, RenderType> map,
                                          ResourceLocation tex,
                                          Function<ResourceLocation, RenderType> factory) {
        RenderType cached = map.get(tex);
        if (cached != null) {
            return cached;
        }
        if (map.size() >= MAX_CACHE) {
            map.clear();
        }
        return map.computeIfAbsent(tex, factory);
    }
}
