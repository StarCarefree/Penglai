package cn.star.penglai.alchemy;

import cn.star.penglai.Penglai;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.BiConsumer;

public final class PenglaiAlchemyEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Penglai.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<AlchemyCauldronPhantomEntity>> CAULDRON_PHANTOM =
            ENTITIES.register(
                    "alchemy_cauldron_phantom",
                    () -> EntityType.Builder.<AlchemyCauldronPhantomEntity>of(
                                    AlchemyCauldronPhantomEntity::new, MobCategory.MISC)
                            .sized(1.4F, 1.8F)
                            .clientTrackingRange(8)
                            .updateInterval(2)
                            .fireImmune()
                            .noSave()
                            .build(Penglai.id("alchemy_cauldron_phantom").toString())
            );

    private PenglaiAlchemyEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("entity.penglai.alchemy_cauldron_phantom", "金丹炉虚影");
        en.accept("entity.penglai.alchemy_cauldron_phantom", "Golden Cauldron Phantom");
    }
}
