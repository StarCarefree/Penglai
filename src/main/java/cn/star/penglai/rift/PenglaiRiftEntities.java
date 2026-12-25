package cn.star.penglai.rift;

import cn.star.penglai.Penglai;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.BiConsumer;

public final class PenglaiRiftEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Penglai.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<SpaceRiftEntity>> SPACE_RIFT =
            ENTITIES.register(
                    "space_rift",
                    () -> EntityType.Builder.<SpaceRiftEntity>of(SpaceRiftEntity::new, MobCategory.MISC)
                            .sized(1.4F, 2.8F)
                            .clientTrackingRange(12)
                            .updateInterval(10)
                            .fireImmune()
                            .build(Penglai.id("space_rift").toString())
            );

    private PenglaiRiftEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        PenglaiRiftFeatures.register(modEventBus);
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("entity.penglai.space_rift", "空间裂缝");
        en.accept("entity.penglai.space_rift", "Space Rift");

        zh.accept("entity.penglai.space_rift.unstable", "不稳定空间裂缝");
        en.accept("entity.penglai.space_rift.unstable", "Unstable Space Rift");

        zh.accept("entity.penglai.space_rift.stable", "稳定空间裂缝");
        en.accept("entity.penglai.space_rift.stable", "Stable Space Rift");

        zh.accept("entity.penglai.space_rift.return", "蓬莱返程裂缝");
        en.accept("entity.penglai.space_rift.return", "Penglai Return Rift");

        zh.accept("message.penglai.rift.narrow", "空间裂缝过于狭小，可手持右键或直接丢入灵石扩张（%s/%s）");
        en.accept("message.penglai.rift.narrow", "The space rift is too narrow; right-click or throw Spirit Stones to widen it (%s/%s)");

        zh.accept("message.penglai.rift.widening", "裂缝汲取灵石之力，裂隙渐宽（%s/%s）");
        en.accept("message.penglai.rift.widening", "The rift absorbs a Spirit Stone and widens (%s/%s)");

        zh.accept("message.penglai.rift.opened", "空间裂缝已彻底贯通，可踏入蓬莱仙境！");
        en.accept("message.penglai.rift.opened", "The space rift is now fully open to Penglai!");

        zh.accept("message.penglai.rift.enter_penglai", "穿过空间裂缝，已抵达蓬莱外岛");
        en.accept("message.penglai.rift.enter_penglai", "Stepped through the rift onto Penglai's outer shore");

        zh.accept("message.penglai.rift.return_overworld", "空间乱流偏移，已返回主世界（距原入口约 %s 格）");
        en.accept("message.penglai.rift.return_overworld", "Returned to the Overworld (~%s blocks from your entry point)");

        zh.accept("message.penglai.rift.missing_dimension", "目标维度尚未就绪，暂时无法穿梭");
        en.accept("message.penglai.rift.missing_dimension", "Target dimension is unavailable");

        zh.accept("command.penglai.rift.spawned", "已生成空间裂缝：%s（阶段 %s）于 %s");
        en.accept("command.penglai.rift.spawned", "Spawned space rift: %s (stage %s) at %s");

        zh.accept("command.penglai.rift.invalid_type", "未知裂缝类型：%s（可选 unstable / stable / return）");
        en.accept("command.penglai.rift.invalid_type", "Unknown rift type: %s (unstable / stable / return)");

        zh.accept("command.penglai.rift.list", "当前维度已索引裂缝 %s 处，附近 128 格内实体 %s 个");
        en.accept("command.penglai.rift.list", "Indexed rifts in dimension: %s | Entities within 128m: %s");
    }
}
