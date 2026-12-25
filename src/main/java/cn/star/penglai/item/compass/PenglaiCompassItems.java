package cn.star.penglai.item.compass;

import cn.star.penglai.Penglai;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiCompassItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Penglai.MODID);
    public static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, Penglai.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompassTarget>> COMPASS_TARGET =
            DATA_COMPONENTS.registerComponentType(
                    "compass_target",
                    builder -> builder.persistent(CompassTarget.CODEC).networkSynchronized(CompassTarget.STREAM_CODEC)
            );

    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> MIN_REALM =
            LOOT_CONDITIONS.register("min_realm", () -> new LootItemConditionType(RealmLootCondition.CODEC));

    public static final DeferredItem<SpaceCompassItem> SPACE_COMPASS = ITEMS.register(
            "space_compass",
            () -> new SpaceCompassItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<AlchemyCodexItem> ALCHEMY_CODEX = ITEMS.register(
            "alchemy_codex",
            () -> new AlchemyCodexItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE))
    );

    private PenglaiCompassItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        LOOT_CONDITIONS.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> allItems() {
        return List.of(SPACE_COMPASS, ALCHEMY_CODEX);
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("item.penglai.space_compass", "空间指南针");
        en.accept("item.penglai.space_compass", "Space Compass");
        zh.accept("item.penglai.alchemy_codex", "《丹录》");
        en.accept("item.penglai.alchemy_codex", "Alchemy Codex");

        zh.accept("message.penglai.space_compass.found_stable", "感应到白色稳定入口裂缝（约 %s 格）");
        en.accept("message.penglai.space_compass.found_stable", "Locked onto stable entrance rift (~%s blocks)");
        zh.accept("message.penglai.space_compass.found_unstable", "感应到黑色不稳定裂缝（约 %s 格）");
        en.accept("message.penglai.space_compass.found_unstable", "Locked onto unstable space rift (~%s blocks)");
        zh.accept("message.penglai.space_compass.none", "周围 512×512 范围内未感应到空间裂缝");
        en.accept("message.penglai.space_compass.none", "No space rifts sensed within 512x512");

        zh.accept("tooltip.penglai.space_compass.idle", "右键感应 512×512 范围内的空间裂缝");
        en.accept("tooltip.penglai.space_compass.idle", "Right-click to scan space rifts within 512x512");
        zh.accept("tooltip.penglai.space_compass.target_stable", "指向稳定入口裂缝：%s, %s, %s");
        en.accept("tooltip.penglai.space_compass.target_stable", "Tracking stable entrance rift: %s, %s, %s");
        zh.accept("tooltip.penglai.space_compass.target_unstable", "指向不稳定裂缝：%s, %s, %s");
        en.accept("tooltip.penglai.space_compass.target_unstable", "Tracking unstable rift: %s, %s, %s");

        zh.accept("tooltip.penglai.alchemy_codex", "右键研习，开启蓬莱丹道炼丹之术");
        en.accept("tooltip.penglai.alchemy_codex", "Right-click to study and unlock Penglai alchemy");
        zh.accept("notice.penglai.alchemy.codex_learned", "已研习《丹录》：炼丹之术已启");
        en.accept("notice.penglai.alchemy.codex_learned", "Studied Alchemy Codex: Alchemy unlocked");
        zh.accept("notice.penglai.alchemy.codex_already", "已通晓《丹录》，无需重复研习");
        en.accept("notice.penglai.alchemy.codex_already", "Alchemy Codex already learned");
    }
}
