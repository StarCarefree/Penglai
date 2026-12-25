package cn.star.penglai.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.function.Function;

public final class SaintBossRenderer<T extends LivingEntity & GeoEntity> extends GeoEntityRenderer<T> {
    public SaintBossRenderer(EntityRendererProvider.Context context, Function<T, String> modelKeyResolver) {
        super(context, new SafeEntityGeoModel<>(modelKeyResolver));
        this.shadowRadius = 0.72F;
    }
}
