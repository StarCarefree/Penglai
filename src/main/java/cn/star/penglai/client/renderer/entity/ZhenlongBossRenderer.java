package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.entity.saint.ZhenlongBossEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class ZhenlongBossRenderer extends EntityRenderer<ZhenlongBossEntity> {
    private final GeoEntityRenderer<ZhenlongBossEntity> humanRenderer;
    private final GeoEntityRenderer<ZhenlongBossEntity> dragonRenderer;

    public ZhenlongBossRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.humanRenderer = new GeoEntityRenderer<>(context,
                new SafeEntityGeoModel<>(entity -> "zhenlong_shengyao_boss"));
        this.dragonRenderer = new GeoEntityRenderer<>(context,
                new SafeEntityGeoModel<>(entity -> "zhenlong_true_form"));
        this.shadowRadius = 0.85F;
    }

    @Override
    public ResourceLocation getTextureLocation(ZhenlongBossEntity entity) {
        return entity.isDragonForm()
                ? dragonRenderer.getTextureLocation(entity)
                : humanRenderer.getTextureLocation(entity);
    }

    @Override
    public void render(ZhenlongBossEntity entity,
                       float entityYaw,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight) {
        this.shadowRadius = entity.isDragonForm() ? 1.65F : 0.75F;
        if (entity.isDragonForm()) {
            dragonRenderer.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        } else {
            humanRenderer.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        }
    }
}
