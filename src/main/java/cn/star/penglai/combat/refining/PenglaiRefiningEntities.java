package cn.star.penglai.combat.refining;

import cn.star.penglai.Penglai;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.BiConsumer;

public final class PenglaiRefiningEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Penglai.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<RefiningCageEntity>> REFINING_CAGE =
            ENTITIES.register(
                    "refining_cage",
                    () -> EntityType.Builder.<RefiningCageEntity>of(RefiningCageEntity::new, MobCategory.MISC)
                            .sized(2.6F, 2.8F)
                            .clientTrackingRange(10)
                            .updateInterval(2)
                            .fireImmune()
                            .noSummon()
                            .build(Penglai.id("refining_cage").toString())
            );

    public static final DeferredHolder<EntityType<?>, EntityType<RefiningCoreOrbEntity>> REFINING_CORE_ORB =
            ENTITIES.register(
                    "refining_core_orb",
                    () -> EntityType.Builder.<RefiningCoreOrbEntity>of(RefiningCoreOrbEntity::new, MobCategory.MISC)
                            .sized(0.75F, 0.75F)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .fireImmune()
                            .noSummon()
                            .build(Penglai.id("refining_core_orb").toString())
            );

    private PenglaiRefiningEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        modEventBus.addListener(PenglaiRefiningEntities::onRegisterAttributes);
    }

    private static void onRegisterAttributes(EntityAttributeCreationEvent event) {
        event.put(REFINING_CORE_ORB.get(), RefiningCoreOrbEntity.createAttributes().build());
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("entity.penglai.refining_cage", "炼妖丹炉");
        en.accept("entity.penglai.refining_cage", "Refining Furnace Cage");
        zh.accept("entity.penglai.refining_core_orb", "炼炉灵核");
        en.accept("entity.penglai.refining_core_orb", "Refining Core Orb");

        zh.accept("message.penglai.refining.telegraph", "「大药起炉！即将活炼！」（拉远至14格外或回血至25%以上可中断）");
        en.accept("message.penglai.refining.telegraph", "A great herb kindles its furnace! Pull back 14m or heal above 25% HP!");
        zh.accept("message.penglai.refining.imprisoned", "已落入炼炉（1.5s锁血保护）：回血至50%、临阵破境或击碎3枚灵核即可破炉！");
        en.accept("message.penglai.refining.imprisoned", "Trapped in the refining furnace (1.5s lethal guard): heal to 50%, break through, or shatter the 3 core orbs!");
        zh.accept("message.penglai.refining.escape_hp", "气血冲霄，丹炉崩解！已震晕施术药仙！");
        en.accept("message.penglai.refining.escape_hp", "Surging vitality shattered the furnace! The herb spirit is stunned!");
        zh.accept("message.penglai.refining.escape_breakthrough", "临阵破境！大道余威震碎炼炉，反噬药仙！");
        en.accept("message.penglai.refining.escape_breakthrough", "Breakthrough amid peril! Dao shockwave shatters the furnace!");
        zh.accept("message.penglai.refining.escape_orbs", "灵核尽碎，丹火反卷破炉而出！");
        en.accept("message.penglai.refining.escape_orbs", "All furnace cores shattered — you break free!");
        zh.accept("message.penglai.refining.timeout", "炉力耗尽，丹炉自行消散。");
        en.accept("message.penglai.refining.timeout", "The furnace exhausts its fire and fades away.");
        zh.accept("message.penglai.refining.cancelled", "已脱离活炼锁定！");
        en.accept("message.penglai.refining.cancelled", "Evaded live refining lock!");
    }
}
