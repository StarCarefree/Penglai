package cn.star.penglai.equipment;

import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class EquipmentClientRenderBridge {
    private static volatile BiConsumer<Consumer<GeoRenderProvider>, String> providerBinder = (consumer, id) -> {
    };

    private EquipmentClientRenderBridge() {
    }

    public static void bind(BiConsumer<Consumer<GeoRenderProvider>, String> binder) {
        providerBinder = binder != null ? binder : (consumer, id) -> {
        };
    }

    public static void accept(Consumer<GeoRenderProvider> consumer, @Nullable String geoModelId) {
        if (geoModelId != null) {
            providerBinder.accept(consumer, geoModelId);
        }
    }
}
