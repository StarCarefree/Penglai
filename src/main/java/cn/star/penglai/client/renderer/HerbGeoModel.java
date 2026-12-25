package cn.star.penglai.client.renderer;

import cn.star.penglai.Penglai;
import cn.star.penglai.herb.HerbBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class HerbGeoModel extends GeoModel<HerbBlockEntity> {
    private static final int MAX_ENTRIES = 256;
    private static final ResourceLocation FALLBACK_GEO = Penglai.id("geo/block/herb/crimson_flame_berry.geo.json");
    private static final ResourceLocation FALLBACK_TEX = Penglai.id("textures/block/herb_geo/crimson_flame_berry.png");
    private static final ResourceLocation FALLBACK_ANIM = Penglai.id("animations/block/herb/crimson_flame_berry.animation.json");
    private static final Map<String, HerbAssets> ASSET_CACHE = new ConcurrentHashMap<>();

    private record HerbAssets(ResourceLocation model, ResourceLocation texture, ResourceLocation animation) {
    }

    private static HerbAssets assets(HerbBlockEntity animatable) {
        String id = animatable.herbId();
        HerbAssets cached = ASSET_CACHE.get(id);
        if (cached != null && GeckoLibCache.getBakedModels().containsKey(cached.model())) {
            return cached;
        }
        var mc = Minecraft.getInstance();
        if (mc == null || mc.getResourceManager() == null || GeckoLibCache.getBakedModels().isEmpty()) {
            return new HerbAssets(FALLBACK_GEO, FALLBACK_TEX, FALLBACK_ANIM);
        }
        if (ASSET_CACHE.size() >= MAX_ENTRIES) {
            ASSET_CACHE.clear();
        }
        return ASSET_CACHE.computeIfAbsent(id, key -> {
            var rm = mc.getResourceManager();
            ResourceLocation geo = Penglai.id("geo/block/herb/" + key + ".geo.json");
            ResourceLocation tex = Penglai.id("textures/block/herb_geo/" + key + ".png");
            ResourceLocation anim = Penglai.id("animations/block/herb/" + key + ".animation.json");
            return new HerbAssets(
                    GeckoLibCache.getBakedModels().containsKey(geo) ? geo : FALLBACK_GEO,
                    rm.getResource(tex).isPresent() ? tex : FALLBACK_TEX,
                    GeckoLibCache.getBakedAnimations().containsKey(anim) ? anim : FALLBACK_ANIM
            );
        });
    }

    @Override
    public ResourceLocation getModelResource(HerbBlockEntity animatable) {
        return assets(animatable).model();
    }

    @Override
    public ResourceLocation getTextureResource(HerbBlockEntity animatable) {
        return assets(animatable).texture();
    }

    @Override
    public ResourceLocation getAnimationResource(HerbBlockEntity animatable) {
        return assets(animatable).animation();
    }

    @Override
    public RenderType getRenderType(HerbBlockEntity animatable, ResourceLocation texture) {
        // 0 厚度镂空叶瓣/花瓣需要双面硬边剔除渲染，避免背面消失或半透明排序闪烁
        return ClientRenderCaches.cutoutNoCull(texture);
    }

    public static void clearCache() {
        ASSET_CACHE.clear();
    }
}
