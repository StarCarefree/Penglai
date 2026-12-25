package cn.star.penglai.art;

import cn.star.penglai.Penglai;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PenglaiArtDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Penglai.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WeaponArtComponent>> WEAPON_ART =
            DATA_COMPONENTS.registerComponentType(
                    "weapon_art",
                    builder -> builder.persistent(WeaponArtComponent.CODEC)
                            .networkSynchronized(WeaponArtComponent.STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> ART_SCROLL_ID =
            DATA_COMPONENTS.registerComponentType(
                    "art_scroll_id",
                    builder -> builder.persistent(ResourceLocation.CODEC)
                            .networkSynchronized(ResourceLocation.STREAM_CODEC)
            );

    private PenglaiArtDataComponents() {
    }

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}
