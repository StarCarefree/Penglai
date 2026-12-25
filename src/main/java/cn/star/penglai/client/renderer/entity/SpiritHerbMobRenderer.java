package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.entity.spirit.SpiritHerbMobEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class SpiritHerbMobRenderer extends GeoEntityRenderer<SpiritHerbMobEntity> {
    public SpiritHerbMobRenderer(EntityRendererProvider.Context context) {
        super(context, new SafeEntityGeoModel<>(mob -> "spirit_mob/" + mob.modelKey()));
        this.shadowRadius = 0.55F;
    }
}
