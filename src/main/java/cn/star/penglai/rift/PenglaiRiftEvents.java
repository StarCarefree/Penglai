package cn.star.penglai.rift;

import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

public final class PenglaiRiftEvents {
    public static final String RIFT_MOB_TAG = "penglai_rift_mob";

    private PenglaiRiftEvents() {
    }

    public static void registerEvents(IEventBus forgeEventBus) {
        forgeEventBus.addListener(PenglaiRiftEvents::onLivingDrops);
    }

    private static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (!entity.getPersistentData().getBoolean(RIFT_MOB_TAG)) {
            return;
        }
        int count = 1 + entity.getRandom().nextInt(2);
        ItemStack stack = new ItemStack(PenglaiSpiritItems.VOID_SHARD.get(), count);
        event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY() + 0.25, entity.getZ(), stack));
    }
}
