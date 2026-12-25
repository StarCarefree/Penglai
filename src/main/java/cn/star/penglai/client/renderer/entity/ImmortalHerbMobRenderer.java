package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.entity.immortal.ImmortalHerbMobEntity;
import cn.star.penglai.entity.immortal.ImmortalHerbTier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.IdentityHashMap;
import java.util.Map;

public final class ImmortalHerbMobRenderer extends GeoEntityRenderer<ImmortalHerbMobEntity> {
    private static final int MAX_MODELS = 128;
    // 以 BakedGeoModel 引用身份缓存三组骨骼引用，资源重载会生成新对象且会显式清空
    private static final Map<BakedGeoModel, TierBones> BONE_CACHE = new IdentityHashMap<>();

    private record TierBones(@Nullable GeoBone minorFoliage,
                             @Nullable GeoBone majorScales,
                             @Nullable GeoBone supremeCrownAura) {
    }

    public ImmortalHerbMobRenderer(EntityRendererProvider.Context context) {
        super(context, new SafeEntityGeoModel<>(mob -> "immortal/" + mob.lineage().entityId));
        this.shadowRadius = 0.72F;
    }

    @Override
    public void preRender(PoseStack poseStack,
                          ImmortalHerbMobEntity animatable,
                          BakedGeoModel model,
                          @Nullable MultiBufferSource bufferSource,
                          @Nullable VertexConsumer buffer,
                          boolean isReRender,
                          float partialTick,
                          int packedLight,
                          int packedOverlay,
                          int colour) {
        ImmortalHerbTier tier = animatable.getTier();
        if (!isReRender) {
            float scale = tier.renderScale;
            poseStack.scale(scale, scale, scale);
        }
        TierBones bones = resolveBones(model);
        if (bones.minorFoliage != null) {
            bones.minorFoliage.setHidden(tier != ImmortalHerbTier.MINOR);
        }
        if (bones.majorScales != null) {
            bones.majorScales.setHidden(tier.id < ImmortalHerbTier.MAJOR.id);
        }
        if (bones.supremeCrownAura != null) {
            bones.supremeCrownAura.setHidden(tier != ImmortalHerbTier.SUPREME);
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, colour);
    }

    private static TierBones resolveBones(BakedGeoModel model) {
        synchronized (BONE_CACHE) {
            TierBones cached = BONE_CACHE.get(model);
            if (cached != null) {
                return cached;
            }
            if (BONE_CACHE.size() >= MAX_MODELS) {
                BONE_CACHE.clear();
            }
            TierBones resolved = new TierBones(
                    model.getBone("tier_minor_foliage").orElse(null),
                    model.getBone("tier_major_scales").orElse(null),
                    model.getBone("tier_supreme_crown_aura").orElse(null)
            );
            BONE_CACHE.put(model, resolved);
            return resolved;
        }
    }

    public static void clearBoneCache() {
        synchronized (BONE_CACHE) {
            BONE_CACHE.clear();
        }
    }
}
