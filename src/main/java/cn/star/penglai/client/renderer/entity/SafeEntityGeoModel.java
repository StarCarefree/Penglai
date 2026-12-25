package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class SafeEntityGeoModel<T extends GeoEntity> extends GeoModel<T> {
    private static final int MAX_ENTRIES = 256;
    private static final ResourceLocation FALLBACK_GEO = Penglai.id("geo/block/herb/crimson_flame_berry.geo.json");
    private static final ResourceLocation FALLBACK_TEX = Penglai.id("textures/block/herb_geo/crimson_flame_berry.png");
    private static final ResourceLocation FALLBACK_ANIM = Penglai.id("animations/block/herb/crimson_flame_berry.animation.json");

    // 跨实例按资源代际共享已解析描述符，F3+T 重载时一次性整体失效
    private static final Map<String, ResolvedAssets> SHARED_CACHE = new ConcurrentHashMap<>();

    private record ResolvedAssets(ResourceLocation geo, ResourceLocation tex, ResourceLocation anim) {
    }

    private final Function<T, String> modelKeyResolver;

    public SafeEntityGeoModel(Function<T, String> modelKeyResolver) {
        this.modelKeyResolver = modelKeyResolver;
    }

    private ResolvedAssets resolve(T animatable) {
        String key = modelKeyResolver.apply(animatable);
        ResolvedAssets cached = SHARED_CACHE.get(key);
        if (cached != null && GeckoLibCache.getBakedModels().containsKey(cached.geo())) {
            return cached;
        }
        var mc = Minecraft.getInstance();
        if (mc == null || mc.getResourceManager() == null || GeckoLibCache.getBakedModels().isEmpty()) {
            return new ResolvedAssets(FALLBACK_GEO, FALLBACK_TEX, FALLBACK_ANIM);
        }
        if (SHARED_CACHE.size() >= MAX_ENTRIES) {
            SHARED_CACHE.clear();
        }
        return SHARED_CACHE.computeIfAbsent(key, k -> {
            var rm = mc.getResourceManager();
            ResourceLocation rawGeo = Penglai.id("geo/entity/" + k + ".geo.json");
            ResourceLocation rawAnim = Penglai.id("animations/entity/" + k + ".animation.json");
            ResourceLocation geo = GeckoLibCache.getBakedModels().containsKey(rawGeo) ? rawGeo : FALLBACK_GEO;
            ResourceLocation tex = resolveOrFallback(rm, Penglai.id("textures/entity/" + k + ".png"), FALLBACK_TEX);
            ResourceLocation anim = GeckoLibCache.getBakedAnimations().containsKey(rawAnim) ? rawAnim : FALLBACK_ANIM;
            return new ResolvedAssets(geo, tex, anim);
        });
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return resolve(animatable).geo();
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return resolve(animatable).tex();
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return resolve(animatable).anim();
    }

    @Override
    public RenderType getRenderType(T animatable, ResourceLocation texture) {
        return ClientRenderCaches.cutoutNoCull(texture);
    }

    public void clearCache() {
        SHARED_CACHE.clear();
    }

    public static void clearAllCaches() {
        SHARED_CACHE.clear();
    }

    private static ResourceLocation resolveOrFallback(net.minecraft.server.packs.resources.ResourceManager rm,
                                                      ResourceLocation primary,
                                                      ResourceLocation fallback) {
        return rm.getResource(primary).isPresent() ? primary : fallback;
    }
}
