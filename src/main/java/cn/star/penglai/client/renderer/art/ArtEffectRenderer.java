package cn.star.penglai.client.renderer.art;

import cn.star.penglai.art.ArtEffectEntity;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxEngine;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class ArtEffectRenderer extends EntityRenderer<ArtEffectEntity> {

    public ArtEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.shadowStrength = 0.0F;
    }

    public static boolean hasCustomGeoModel(String kind) {
        return false;
    }

    public static void clearGeoCache() {
    }

    @Override
    public ResourceLocation getTextureLocation(ArtEffectEntity entity) {
        return PenglaiVfxTextures.radialAura();
    }

    @Override
    public void render(ArtEffectEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        PenglaiVfxEngine.render(entity, partialTick, poseStack, buffer, this.entityRenderDispatcher.cameraOrientation());
    }
}
