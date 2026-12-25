package cn.star.penglai.herb;

import cn.star.penglai.Penglai;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PenglaiHerbBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Penglai.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HerbBlockEntity>> HERB =
            BLOCK_ENTITIES.register(
                    "herb",
                    () -> BlockEntityType.Builder.of(
                            HerbBlockEntity::new,
                            PenglaiHerbBlocks.allBlockArray()
                    ).build(null)
            );

    private PenglaiHerbBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
