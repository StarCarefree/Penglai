package cn.star.penglai.art;

import net.neoforged.bus.api.IEventBus;

import java.util.function.BiConsumer;

public final class PenglaiArtModule {
    private PenglaiArtModule() {
    }

    public static void register(IEventBus modEventBus) {
        PenglaiArtDataComponents.register(modEventBus);
        PenglaiArtItems.register(modEventBus);
        PenglaiArtEntities.register(modEventBus);
    }

    public static void registerForgeEvents(IEventBus forgeBus) {
        ArtCombatEvents.register(forgeBus);
        ArtCultivationBridge.bindArtExecutor(ArtExecutionHandler::castSlot);
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        PenglaiArtRegistry.addTranslations(zh, en);
        PenglaiArtItems.addTranslations(zh, en);
    }
}
