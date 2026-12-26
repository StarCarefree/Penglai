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

    private static final Map<ResourceLocation, RenderType> PIXEL_ADDITIVE = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> PIXEL_VEIL = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> VOXEL_SOLID = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> VOXEL_EMISSIVE = new ConcurrentHashMap<>();

    // LIGHTNING_TRANSPARENCY = SRC_ALPHA + ONE，保留顶点 alpha 丝滑羽化
    private static final RenderType LIGHTNING_CORE = RenderType.create(
            "penglai_vfx_lightning_core",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            2048,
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

    // V3 清晰 GL_NEAREST 像素加法发光层（blur=false + 0 discard）
    public static RenderType pixelAdditive(ResourceLocation tex) {
        return getOrCreate(PIXEL_ADDITIVE, tex, id -> RenderType.create(
                "penglai_vfx_pixel_additive",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                2048,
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

    // V3 清晰 GL_NEAREST 像素衬底/贴地覆层（blur=false + 0 discard）
    public static RenderType pixelVeil(ResourceLocation tex) {
        return getOrCreate(PIXEL_VEIL, tex, id -> RenderType.create(
                "penglai_vfx_pixel_veil",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                2048,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_EYES_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(id, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setOutputState(RenderStateShard.TRANSLUCENT_TARGET)
                        .createCompositeState(false)
        ));
    }

    // V3 Blockbench 原生体素法相主体（受世界环境光照明，真正融入 MC 光影）
    public static RenderType voxelAvatarSolid(ResourceLocation tex) {
        return getOrCreate(VOXEL_SOLID, tex, id -> RenderType.create(
                "penglai_vfx_voxel_solid",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                2048,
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

    // V3 体素法相发光符纹叠层（GL_NEAREST 加法发光）
    public static RenderType voxelAvatarEmissive(ResourceLocation tex) {
        return getOrCreate(VOXEL_EMISSIVE, tex, id -> RenderType.create(
                "penglai_vfx_voxel_emissive",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                2048,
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

    // 兼容别名：统一转发至 blur=false 的 V3 像素管线，杜绝模糊贴片残留
    public static RenderType additiveGlow(ResourceLocation tex) {
        return pixelAdditive(tex);
    }

    public static RenderType additiveCrisp(ResourceLocation tex) {
        return pixelAdditive(tex);
    }

    public static RenderType softVeil(ResourceLocation tex) {
        return pixelVeil(tex);
    }

    public static RenderType sculptTranslucent(ResourceLocation tex) {
        return voxelAvatarSolid(tex);
    }

    public static RenderType lightningCore() {
        return LIGHTNING_CORE;
    }

    public static void clearCache() {
        PIXEL_ADDITIVE.clear();
        PIXEL_VEIL.clear();
        VOXEL_SOLID.clear();
        VOXEL_EMISSIVE.clear();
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
