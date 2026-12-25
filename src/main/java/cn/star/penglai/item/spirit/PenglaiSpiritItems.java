package cn.star.penglai.item.spirit;

import cn.star.penglai.Penglai;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiSpiritItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredItem<SpiritStoneItem> SPIRIT_STONE = ITEMS.register(
            "spirit_stone",
            () -> new SpiritStoneItem(new Item.Properties())
    );

    public static final DeferredItem<Item> VOID_SHARD = ITEMS.registerSimpleItem(
            "void_shard",
            new Item.Properties()
    );

    private static final List<DeferredItem<? extends Item>> ALL_ITEMS = List.of(
            SPIRIT_STONE,
            VOID_SHARD
    );

    private PenglaiSpiritItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> allItems() {
        return ALL_ITEMS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("item.penglai.spirit_stone", "灵石");
        en.accept("item.penglai.spirit_stone", "Spirit Stone");

        zh.accept("item.penglai.void_shard", "空灵片");
        en.accept("item.penglai.void_shard", "Void Shard");

        zh.accept("tooltip.penglai.spirit_stone", "右键吸纳灵韵（+60 修为），亦可用于扩张海洋空间裂缝");
        en.accept("tooltip.penglai.spirit_stone", "Right-click to absorb Qi (+60 Exp), or widen stable ocean rifts");

        zh.accept("notice.penglai.spirit_stone.capped", "当前小境修为已满，请先破境");
        en.accept("notice.penglai.spirit_stone.capped", "Current stage exp is full; advance first");

        zh.accept("notice.penglai.spirit_stone.max_realm", "已登当前绝巅，无需再吸纳灵石");
        en.accept("notice.penglai.spirit_stone.max_realm", "Peak realm reached; spirit stone not consumed");
    }
}
