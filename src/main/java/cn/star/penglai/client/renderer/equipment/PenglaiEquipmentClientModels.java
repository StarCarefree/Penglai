package cn.star.penglai.client.renderer.equipment;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.equipment.PenglaiEquipmentGeoItemRenderer.DisplayProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.cache.GeckoLibCache;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class PenglaiEquipmentClientModels {
    private record EquipmentRenderSpec(DisplayProfile profile, boolean translucent) {
    }

    private static final Map<String, EquipmentRenderSpec> SPECS = Map.ofEntries(
            Map.entry("qingfeng_spirit_sword", new EquipmentRenderSpec(DisplayProfile.SWORD, false)),
            Map.entry("liekong_heavy_axe", new EquipmentRenderSpec(DisplayProfile.AXE, false)),
            Map.entry("liuyun_halberd", new EquipmentRenderSpec(DisplayProfile.HALBERD, false)),
            Map.entry("qianhe_feather_fan", new EquipmentRenderSpec(DisplayProfile.FAN, false)),
            Map.entry("huangyan_spirit_sword", new EquipmentRenderSpec(DisplayProfile.SWORD, false)),
            Map.entry("xuanwu_zhenyue_shield", new EquipmentRenderSpec(DisplayProfile.SHIELD, false)),
            Map.entry("qinglian_pure_vase", new EquipmentRenderSpec(DisplayProfile.VASE, false)),
            Map.entry("luoxing_spirit_bow", new EquipmentRenderSpec(DisplayProfile.BOW, true)),
            Map.entry("zhenlong_yuangu_sword", new EquipmentRenderSpec(DisplayProfile.SWORD, true)),
            Map.entry("wushang_bian_blade", new EquipmentRenderSpec(DisplayProfile.SWORD, true)),
            Map.entry("qingming_immortal_bell", new EquipmentRenderSpec(DisplayProfile.BELL, true)),
            Map.entry("shenliu_branch_staff", new EquipmentRenderSpec(DisplayProfile.STAFF, false))
    );

    private static final Map<String, Boolean> GEO_ASSET_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, BlockEntityWithoutLevelRenderer> RENDERER_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, BakedModel> ORIGINAL_2D_MODELS = new ConcurrentHashMap<>();
    private static volatile int cachedGeneration = -1;

    private PenglaiEquipmentClientModels() {
    }

    public static boolean hasGeoAssets(String itemId) {
        if (itemId == null || !SPECS.containsKey(itemId)) {
            return false;
        }
        int gen = ClientRenderCaches.resourceGeneration();
        if (cachedGeneration != gen) {
            GEO_ASSET_CACHE.clear();
            cachedGeneration = gen;
        }
        ResourceLocation geo = Penglai.id("geo/item/" + itemId + ".geo.json");
        ResourceLocation anim = Penglai.id("animations/item/" + itemId + ".animation.json");
        if (!GeckoLibCache.getBakedModels().containsKey(geo)
                || !GeckoLibCache.getBakedAnimations().containsKey(anim)) {
            return false;
        }
        Boolean cachedTex = GEO_ASSET_CACHE.get(itemId);
        if (cachedTex != null) {
            return cachedTex;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getResourceManager() == null) {
            return false;
        }
        return GEO_ASSET_CACHE.computeIfAbsent(itemId, id ->
                mc.getResourceManager().getResource(Penglai.id("textures/item/" + id + ".png")).isPresent());
    }

    public static void acceptGeoRenderProvider(Consumer<GeoRenderProvider> consumer, @Nullable String itemId) {
        if (itemId == null) {
            return;
        }
        consumer.accept(new GeoRenderProvider() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = getOrCreateRenderer(itemId);
                }
                return this.renderer;
            }
        });
    }

    public static BlockEntityWithoutLevelRenderer getOrCreateRenderer(String itemId) {
        return RENDERER_CACHE.computeIfAbsent(itemId, id -> {
            EquipmentRenderSpec spec = SPECS.getOrDefault(id, new EquipmentRenderSpec(DisplayProfile.SWORD, false));
            return new PenglaiEquipmentGeoItemRenderer<>(id, spec.profile(), spec.translucent());
        });
    }

    public static @Nullable BakedModel getOriginal2dModel(String itemId) {
        return ORIGINAL_2D_MODELS.get(itemId);
    }

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        ORIGINAL_2D_MODELS.clear();
        for (String itemId : SPECS.keySet()) {
            ModelResourceLocation loc = ModelResourceLocation.inventory(Penglai.id(itemId));
            BakedModel original = models.get(loc);
            if (original == null) {
                continue;
            }
            ORIGINAL_2D_MODELS.put(itemId, original);
            models.put(loc, new HybridGui2dGeo3dModel(original, itemId));
        }
    }

    public static void clearCache() {
        GEO_ASSET_CACHE.clear();
        cachedGeneration = -1;
    }

    private static final class HybridGui2dGeo3dModel extends BakedModelWrapper<BakedModel> {
        private final String itemId;

        HybridGui2dGeo3dModel(BakedModel originalModel, String itemId) {
            super(originalModel);
            this.itemId = itemId;
        }

        @Override
        public boolean isCustomRenderer() {
            return true;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext cameraTransformType,
                                         PoseStack poseStack,
                                         boolean applyLeftHandTransform) {
            // GUI 保留素雅 16x16 原版图标，缺失 3D 资源时同样无损回退原 2D 模型
            if (cameraTransformType == ItemDisplayContext.GUI || !hasGeoAssets(itemId)) {
                return originalModel.applyTransform(cameraTransformType, poseStack, applyLeftHandTransform);
            }
            return this;
        }
    }
}
