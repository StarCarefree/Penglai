package cn.star.penglai.equipment;

import cn.star.penglai.loot.PenglaiLootModifiers;
import net.neoforged.bus.api.IEventBus;

import java.util.function.BiConsumer;

public final class PenglaiEquipmentLootModule {
    private PenglaiEquipmentLootModule() {
    }

    public static void register(IEventBus modEventBus) {
        PenglaiArmorMaterials.register(modEventBus);
        PenglaiEquipmentItems.register(modEventBus);
        PenglaiLootModifiers.register(modEventBus);
    }

    public static void registerForgeEvents(IEventBus forgeEventBus) {
        EquipmentCombatEvents.register(forgeEventBus);
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        PenglaiEquipmentItems.addTranslations(zh, en);
    }
}
