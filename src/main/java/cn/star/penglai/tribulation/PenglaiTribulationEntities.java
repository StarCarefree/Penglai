package cn.star.penglai.tribulation;

import cn.star.penglai.Penglai;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PenglaiTribulationEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Penglai.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<TribulationLightningEntity>> TRIBULATION_LIGHTNING =
            ENTITIES.register(
                    "tribulation_lightning",
                    () -> EntityType.Builder.<TribulationLightningEntity>of(TribulationLightningEntity::new, MobCategory.MISC)
                            .sized(1.8F, 24.0F)
                            .clientTrackingRange(16)
                            .updateInterval(1)
                            .fireImmune()
                            .noSave()
                            .build(Penglai.id("tribulation_lightning").toString())
            );

    private PenglaiTribulationEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }
}
